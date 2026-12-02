package pro.progr.owlgame.presentation.viewmodel

import android.net.Uri
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pro.progr.diagnostics.Diagnostics
import pro.progr.owlgame.R
import pro.progr.owlgame.domain.model.AnimalModel
import pro.progr.owlgame.domain.model.MerchantIdentityModel
import pro.progr.owlgame.domain.repository.WidgetRepository
import pro.progr.owlgame.diagnostics.reportOwlGameFailure
import pro.progr.owlgame.presentation.resources.StringProvider
import pro.progr.owlgame.presentation.ui.model.OwlMenuModel
import pro.progr.owlgame.presentation.ui.model.WidgetMenuUiState

class WidgetViewModel(
    private val widgetRepository: WidgetRepository,
    private val stringProvider: StringProvider,
    private val diagnostics: Diagnostics
) : ViewModel() {

    val uiState = mutableStateOf(WidgetMenuUiState())
    val isLoading = derivedStateOf { uiState.value.isLoading }
    val menuItems = derivedStateOf { uiState.value.menuItems }
    private val refresh = MutableStateFlow(0L)

    init {
        viewModelScope.launch {
            combine(
                widgetRepository.observeInitialRestoreCompleted(),
                widgetRepository.observeSearchingAnimal(),
                refresh
            ) { restoreCompleted, searchingAnimal, _ ->
                restoreCompleted to searchingAnimal
            }.collect { (restoreCompleted, searchingAnimal) ->
                if (!restoreCompleted) {
                    uiState.value = WidgetMenuUiState(isLoading = true)
                    return@collect
                }

                val pouchAvailable = withContext(Dispatchers.IO) {
                    widgetRepository.isPouchAvailable()
                }
                val menuWrapper = MenuListWrapper(
                        widgetRepository = widgetRepository,
                        stringProvider = stringProvider,
                        searchingAnimal = searchingAnimal,
                        pouchAvailable = pouchAvailable
                    )
                val baseMenuItems = withContext(Dispatchers.IO) { menuWrapper.menuItems }
                uiState.value = WidgetMenuUiState(
                    isLoading = false,
                    menuItems = baseMenuItems,
                    hasNotification = searchingAnimal != null || pouchAvailable
                )

                val identity = withContext(Dispatchers.IO) {
                    try {
                        widgetRepository.getAvailableMerchantIdentity()
                    } catch (error: Throwable) {
                        diagnostics.reportOwlGameFailure("owl_game_merchant_identity_failure", error)
                        null
                    }
                }
                val menuItems = withContext(Dispatchers.IO) {
                    menuWrapper.menuItemsWithMerchant(identity)
                }

                uiState.value = WidgetMenuUiState(
                    isLoading = false,
                    menuItems = menuItems,
                    hasNotification = searchingAnimal != null || pouchAvailable || identity != null
                )
            }
        }
    }

    fun updateMenuList() {
        refresh.update { it + 1L }
    }

    class MenuListWrapper(
        private val widgetRepository: WidgetRepository,
        private val stringProvider: StringProvider,
        private val searchingAnimal: AnimalModel?,
        private val pouchAvailable: Boolean
    ) {
        val menuItems: ArrayList<OwlMenuModel>
            get() {
                return ArrayList<OwlMenuModel>()
                    .withAnimalSearching(searchingAnimal)
                    .withPouch()
                    .withMaps()
                    .withInventory()
            }

        fun menuItemsWithMerchant(identity: MerchantIdentityModel?): List<OwlMenuModel> {
            if (identity == null) return menuItems
            val items = menuItems
            val merchantItem = OwlMenuModel(
                text = identity.previewDescription,
                navigateTo = "owl_navigation/merchant/${identity.templateId}",
                imageUri = Uri.parse(identity.imageUrl),
                isRemoteImage = true
            )
            items.add(if (searchingAnimal != null) 1 else 0, merchantItem)
            return items
        }

        private fun ArrayList<OwlMenuModel>.withAnimalSearching(
            animal: AnimalModel?
        ): ArrayList<OwlMenuModel> {
            if (animal != null) {
                add(
                    OwlMenuModel(
                        text = stringProvider.getString(
                            R.string.widget_menu_animal_searching_home,
                            animal.initialDisplayName
                        ),
                        navigateTo = "animal?id=${animal.id}",
                        imageUri = widgetRepository.getUri(animal.imagePath)
                    )
                )
            }

            return this
        }

        private fun ArrayList<OwlMenuModel>.withMaps(): ArrayList<OwlMenuModel> {
            val randomMap = widgetRepository.getRandomMap()

            if (randomMap != null) {
                add(
                    OwlMenuModel(
                        text = stringProvider.getString(R.string.widget_menu_visit_lands),
                        navigateTo = "owl_navigation",
                        imageUri = widgetRepository.getUri(randomMap.imageUrl)
                    )
                )
            }

            return this
        }

        private fun ArrayList<OwlMenuModel>.withPouch(): ArrayList<OwlMenuModel> {
            if (pouchAvailable) {
                add(
                    OwlMenuModel(
                        text = stringProvider.getString(R.string.widget_menu_open_pouch),
                        navigateTo = "owl_navigation/pouch",
                        imageUri = widgetRepository.getUri(R.drawable.pouch)
                    )
                )
            }

            return this
        }

        private fun ArrayList<OwlMenuModel>.withInventory(): ArrayList<OwlMenuModel> {
            add(
                OwlMenuModel(
                    text = stringProvider.getString(R.string.widget_menu_open_inventory),
                    navigateTo = "owl_navigation/inventory",
                    imageUri = widgetRepository.getUri(R.drawable.inventory)
                )
            )

            return this
        }

    }
}
