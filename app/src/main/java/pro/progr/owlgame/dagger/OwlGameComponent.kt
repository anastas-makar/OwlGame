package pro.progr.owlgame.dagger

import android.app.Application
import dagger.BindsInstance
import dagger.Component
import pro.progr.authapi.AuthInterface
import pro.progr.diamondapi.ExchangeInterface
import pro.progr.personalcrypto.PersonalCrypto
import pro.progr.owlgame.data.dagger.DatabaseModule
import pro.progr.owlgame.data.dagger.NetworkModule
import pro.progr.owlgame.data.dagger.RepositoryBindingsModule
import pro.progr.owlgame.domain.model.GameLocale
import pro.progr.owlgame.OwlGameConfig
import pro.progr.owlgame.presentation.viewmodel.dagger.AnimalViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.BuildingFacadeViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.BuildingViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.CraftViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.ExpeditionPreparationViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.ExpeditionScreenViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.FabViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.FreeMapViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.GardenZoneViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.InventoryViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.KitchenGardenViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.MapViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.PouchViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.MapsViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.MerchantShopViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.OccupiedMapViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.QuestViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.RoomViewModelFactory
import pro.progr.owlgame.presentation.viewmodel.dagger.WidgetViewModelFactory
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        NetworkModule::class,
        OwlGameModule::class,
        DatabaseModule::class,
        RepositoryBindingsModule::class,
        TimeModule::class
    ]
)
interface OwlGameComponent {

    fun pouchViewModelFactory(): PouchViewModelFactory

    fun mapViewModelFactory(): MapViewModelFactory

    fun buildingViewModelFactory(): BuildingViewModelFactory

    fun expeditionPreparationViewModelFactory(): ExpeditionPreparationViewModelFactory

    fun expeditionScreenViewModelFactory(): ExpeditionScreenViewModelFactory

    fun freeMapViewModelFactory(): FreeMapViewModelFactory

    fun gardenZoneViewModelFactory(): GardenZoneViewModelFactory

    fun craftViewModelFactory(): CraftViewModelFactory

    fun fabViewModelFactory(): FabViewModelFactory

    fun kitchenGardenViewModelFactory(): KitchenGardenViewModelFactory

    fun roomViewModelFactory(): RoomViewModelFactory

    fun animalViewModelFactory(): AnimalViewModelFactory

    fun widgetViewModelFactory(): WidgetViewModelFactory

    fun mapsViewModelFactory(): MapsViewModelFactory

    fun occupiedMapViewModelFactory(): OccupiedMapViewModelFactory

    fun buildingFacadeViewModelFactory(): BuildingFacadeViewModelFactory

    fun inventoryViewModelFactory(): InventoryViewModelFactory

    fun merchantShopViewModelFactory(): MerchantShopViewModelFactory

    fun questViewModelFactory(): QuestViewModelFactory

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun application(application: Application): Builder

        @BindsInstance
        fun auth(auth: AuthInterface): Builder

        @BindsInstance
        fun personalCrypto(personalCrypto: PersonalCrypto): Builder

        @BindsInstance
        fun gameLocale(gameLocale: GameLocale): Builder

        @BindsInstance
        fun owlGameConfig(config: OwlGameConfig): Builder

        @BindsInstance
        fun exchangeInterface(exchangeInterface: ExchangeInterface): Builder

        fun appModule(owlGameModule: OwlGameModule): Builder

        fun build(): OwlGameComponent
    }
}
