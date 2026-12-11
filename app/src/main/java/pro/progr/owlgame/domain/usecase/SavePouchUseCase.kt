package pro.progr.owlgame.domain.usecase

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pro.progr.diamondapi.ExchangeInterface
import pro.progr.owlgame.domain.model.PouchItemsModel
import pro.progr.owlgame.domain.repository.ImageRepository
import javax.inject.Inject

class SavePouchUseCase @Inject constructor(
    private val saveMapsUseCase: SaveMapsUseCase,
    private val saveBuildingsUseCase: SaveBuildingsUseCase,
    private val savePlantsUseCase: SavePlantsUseCase,
    private val saveGardenItemsUseCase: SaveGardenItemsUseCase,
    private val saveFurnitureUseCase: SaveFurnitureUseCase,
    private val saveRecipesUseCase: SaveRecipesUseCase,
    private val saveLocationsUseCase: SaveLocationsUseCase,
    private val imageRepository: ImageRepository) {

    suspend operator fun invoke(webPouch: PouchItemsModel,
                                diamondDao: ExchangeInterface) : PouchItemsModel {
        val mapsWithLocalUrls = withContext(Dispatchers.IO) {
            if (webPouch.maps.isNotEmpty()) {
                saveMapsUseCase(webPouch.maps)
            } else emptyList()
        }

        val buildingsWithLocalUrls = withContext(Dispatchers.IO) {
            if (webPouch.buildings.isNotEmpty()) {
                saveBuildingsUseCase(webPouch.buildings)
            } else emptyList()
        }

        val plantsWithLocalUrls = withContext(Dispatchers.IO) {
            if (webPouch.plants.isNotEmpty()) {
                savePlantsUseCase(webPouch.plants)
            } else emptyList()
        }

        if (webPouch.diamonds != null) {
            val amount = webPouch.diamonds.amount
            require(amount >= 0) { "Полученное количество бриллиантов не может быть отрицательным" }
            if (amount > 0) {
                val result = withContext(Dispatchers.IO) {
                    diamondDao.add(amount)
                }
                check(result.getOrNull() == true) {
                    "Не удалось начислить полученные бриллианты: ${result.exceptionOrNull()?.message}"
                }
            }
        }

        val recipesWithLocalUrls = if (webPouch.recipes.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                saveRecipesUseCase(webPouch.recipes)
            }
        } else emptyList()

        val gardenItemsWithLocalUrls = withContext(Dispatchers.IO) {
            if (webPouch.gardenItems.isNotEmpty()) {
                saveGardenItemsUseCase(webPouch.gardenItems)
            } else emptyList()
        }

        val furnitureWithLocalUrls = withContext(Dispatchers.IO) {
            if (webPouch.furniture.isNotEmpty()) {
                saveFurnitureUseCase(webPouch.furniture)
            } else emptyList()
        }

        val locationsWithLocalUrls = withContext(Dispatchers.IO) {
            if (webPouch.locations.isNotEmpty()) {
                saveLocationsUseCase(webPouch.locations)
            } else emptyList()
        }

        imageRepository.enqueuePendingImageDownloads()

        return PouchItemsModel(
            buildings = buildingsWithLocalUrls,
            maps = mapsWithLocalUrls,
            plants = plantsWithLocalUrls,
            gardenItems = gardenItemsWithLocalUrls,
            diamonds = webPouch.diamonds,
            furniture = furnitureWithLocalUrls,
            recipes = recipesWithLocalUrls,
            locations = locationsWithLocalUrls
        )
    }
}
