package pro.progr.owlgame.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.Scaffold
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import pro.progr.diamondapi.ExchangeInterface
import pro.progr.owlgame.dagger.OwlGameComponent
import pro.progr.owlgame.presentation.ui.building.InBuilding
import pro.progr.owlgame.presentation.ui.fab.ExpandableFloatingActionButton
import pro.progr.owlgame.presentation.ui.fab.FabViewModel
import pro.progr.owlgame.presentation.viewmodel.BuildingViewModel

@Composable
fun BuildingScreen(
    navController: NavHostController,
    diamondDao: ExchangeInterface,
    buildingViewModel: BuildingViewModel,
    fabViewModel: FabViewModel,
    component: OwlGameComponent
) {
    val data by buildingViewModel.observe().collectAsStateWithLifecycle(initialValue = null)
    val snackbarHostState = remember { SnackbarHostState() }


    data?.let { bWithData ->
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Box(modifier = Modifier.statusBarsPadding()) {
                    BuildingBar(navController, bWithData)
                }
            },
            floatingActionButton = {
                if (fabViewModel.showFab.value) {
                    ExpandableFloatingActionButton(
                        expanded = fabViewModel.fabExpanded.value,
                        onExpandedChange = { fabViewModel.fabExpanded.value = it },
                        actions = fabViewModel.fabActions.value,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            },
            content = { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    InBuilding(bWithData,
                        component,
                        fabViewModel,
                        diamondDao,
                        navController,
                        snackbarHostState = snackbarHostState)

                    if (fabViewModel.fabExpanded.value) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f))
                                .pointerInput(Unit) {
                                    detectTapGestures(onTap = { fabViewModel.fabExpanded.value = false })
                                }
                        )
                    }
                }
            }
        )

    }
}
