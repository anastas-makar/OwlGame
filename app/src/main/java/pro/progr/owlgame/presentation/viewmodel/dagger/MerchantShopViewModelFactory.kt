package pro.progr.owlgame.presentation.viewmodel.dagger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pro.progr.diagnostics.Diagnostics
import pro.progr.diamondapi.ExchangeInterface
import pro.progr.owlgame.domain.usecase.BuyMerchantItemUseCase
import pro.progr.owlgame.domain.usecase.GetMerchantShopUseCase
import pro.progr.owlgame.domain.repository.WidgetRepository
import pro.progr.owlgame.presentation.viewmodel.MerchantShopViewModel
import javax.inject.Inject

class MerchantShopViewModelFactory @Inject constructor(
    private val getMerchantShopUseCase: GetMerchantShopUseCase,
    private val widgetRepository: WidgetRepository,
    private val buyMerchantItemUseCase: BuyMerchantItemUseCase,
    private val diamondsProvider: ExchangeInterface,
    private val diagnostics: Diagnostics
): ViewModelProvider.Factory {

    var merchantTemplateId: String = ""

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MerchantShopViewModel::class.java)) {
            return MerchantShopViewModel(merchantTemplateId, getMerchantShopUseCase,
                widgetRepository,
                buyMerchantItemUseCase,
                diamondsProvider,
                diagnostics) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
