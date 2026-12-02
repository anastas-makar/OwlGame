package pro.progr.owlgame.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pro.progr.diamondapi.ExchangeInterface
import pro.progr.owlgame.dagger.OwlGameComponent
import pro.progr.owlgame.presentation.ui.animal.AnimalSearchingScreen
import pro.progr.owlgame.presentation.ui.BuildingScreen
import pro.progr.owlgame.presentation.ui.map.MapScreen
import pro.progr.owlgame.presentation.ui.mapslist.MapsListScreen
import pro.progr.owlgame.presentation.ui.pouch.PouchesScreen
import pro.progr.owlgame.presentation.ui.craft.CraftScreen
import pro.progr.owlgame.presentation.ui.fab.FabViewModel
import pro.progr.owlgame.presentation.ui.inventory.InventoryScreen
import pro.progr.owlgame.presentation.ui.quest.QuestScreen
import pro.progr.owlgame.presentation.ui.route.MerchantShopRoute
import pro.progr.owlgame.presentation.viewmodel.AnimalViewModel
import pro.progr.owlgame.presentation.viewmodel.BuildingViewModel
import pro.progr.owlgame.presentation.viewmodel.CraftViewModel
import pro.progr.owlgame.presentation.viewmodel.InPouchViewModel
import pro.progr.owlgame.presentation.viewmodel.InventoryViewModel
import pro.progr.owlgame.presentation.viewmodel.MapViewModel
import pro.progr.owlgame.presentation.viewmodel.MapsViewModel
import pro.progr.owlgame.presentation.viewmodel.PouchesViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerAnimalViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerBuildingViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerCraftViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerFabViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerInventoryViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerMapViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerMapsViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerMerchantShopViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerPouchesViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerQuestViewModel

@Composable
fun OwlNavigation(startDestination : String = "towns",
                  backToMain : () -> Unit,
                  diamondDao: ExchangeInterface,
                  component: OwlGameComponent) {
    val navController = rememberNavController()
    val fabViewModel : FabViewModel = DaggerFabViewModel(component)

    val mapsViewModel: MapsViewModel = DaggerMapsViewModel(component)
    val inventoryViewModel: InventoryViewModel = DaggerInventoryViewModel(component)

    val pouchesViewModel: PouchesViewModel = DaggerPouchesViewModel(component)
    val inPouchViewModel: InPouchViewModel = DaggerPouchesViewModel(component)

    NavHost(navController = navController, startDestination = startDestination) {
        composable("towns") {
            MapsListScreen(backToMain,
                navController,
                mapsViewModel)
        }
        composable("inventory") {
            InventoryScreen(inventoryViewModel,
                backToMain)
        }
        composable("pouch") {
            PouchesScreen(backToMain,
                navController,
                pouchesViewModel,
                inPouchViewModel,
                diamondDao
            )
        }
        composable(
            route = "merchant/{templateId}",
            arguments = listOf(navArgument("templateId") { type = NavType.StringType })
        ) { backStackEntry ->
            val templateId = backStackEntry.arguments?.getString("templateId") ?: return@composable
            MerchantShopRoute (
                viewModel = DaggerMerchantShopViewModel(component, templateId),
                onBack = backToMain
            )
        }
        composable(
            route = "map/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")

            id?.let {
                val mapViewModel: MapViewModel = DaggerMapViewModel(component, id)
                MapScreen(navController,
                    diamondDao,
                    component,
                    mapViewModel)
            }
        }
        composable(
            route = "building/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")

            id?.let {
                val buildingViewModel: BuildingViewModel = DaggerBuildingViewModel(component, id)
                BuildingScreen(navController,
                    diamondDao,
                    buildingViewModel,
                    fabViewModel,
                    component)
            }
        }
        composable(
            route = "craft/{animalId}",
            arguments = listOf(navArgument("animalId") { type = NavType.StringType })) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("animalId")

            id?.let {
                val craftViewModel : CraftViewModel = DaggerCraftViewModel(component, id)
                CraftScreen(navController, craftViewModel)
            }
        }
        //animal_searching
        composable(
            route = "animal_searching/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })) { backStackEntry ->

            BackHandler {
                backToMain()
            }

            val id = backStackEntry.arguments?.getString("id")

            id?.let {
                val animalViewModel: AnimalViewModel = DaggerAnimalViewModel(component, id)
                AnimalSearchingScreen(backToMain,
                    navController,
                    id,
                    animalViewModel
                    )
            }
        }

        composable(
            route = "quest/{questId}/{sceneId}"
        ) { backStackEntry ->
            val questId = backStackEntry.arguments?.getString("questId") ?: return@composable
            val sceneId = backStackEntry.arguments?.getString("sceneId") ?: return@composable

            QuestScreen(
                navController = navController,
                questViewModel = DaggerQuestViewModel(
                    component = component,
                    questId = questId,
                    locationSceneId = sceneId
                ),
                diamondDao = diamondDao
            )
        }

    }
}
