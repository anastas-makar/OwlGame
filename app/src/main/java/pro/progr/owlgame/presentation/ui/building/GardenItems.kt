package pro.progr.owlgame.presentation.ui.building

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import pro.progr.owlgame.R
import pro.progr.owlgame.dagger.OwlGameComponent
import pro.progr.owlgame.domain.model.GardenItemModel
import pro.progr.owlgame.domain.model.GardenModel
import pro.progr.owlgame.presentation.ui.SelectGardenItemScreen
import pro.progr.owlgame.presentation.ui.fab.FabAction
import pro.progr.owlgame.presentation.ui.fab.FabViewModel
import pro.progr.owlgame.presentation.ui.mapicon.DraggableImageOverlay
import pro.progr.owlgame.presentation.ui.mapicon.gardenItemIconRes
import pro.progr.owlgame.presentation.viewmodel.GardenZoneViewModel
import pro.progr.owlgame.presentation.viewmodel.dagger.DaggerGardenZoneViewModel
import kotlin.math.roundToInt

@Composable
fun GardenItems(
    garden: GardenModel,
    component: OwlGameComponent,
    fabViewModel: FabViewModel,
    snackbarHostState: SnackbarHostState,
    onMap: Boolean = false
) {
    val vm = DaggerGardenZoneViewModel<GardenZoneViewModel>(component, garden.id, garden.gardenType)
    val items = vm.gardenItems.collectAsState(initial = emptyList())
    val availableItems = vm.availableGardenItems.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val unavailableMessage = stringResource(
        if (garden.gardenType == pro.progr.owlgame.domain.model.GardenType.POOL)
            R.string.inventory_no_pool_items_available
        else R.string.inventory_no_garden_items_available
    )
    fabViewModel.fabActions.value = listOf(
        FabAction(
            text = stringResource(R.string.plant),
            color = Color.DarkGray,
            available = availableItems.value.isNotEmpty(),
            onUnavailableClick = { scope.launch { snackbarHostState.showSnackbar(unavailableMessage) } },
            onClick = {
                vm.selectGardenItemsState.value = true
            }
        )
    )

    fabViewModel.showFab.value = onMap

    var harvestGardenItem by remember { mutableStateOf<GardenItemModel?>(null) }

    harvestGardenItem?.let { gItem ->
        HarvestGardenItemDialog (
            gardenItem = gItem,
            supplyFlow = vm.observeSupply(gItem.supplyId),
            onHarvestSupply = {
                vm.harvestSupply(gItem)
                harvestGardenItem = null
            },
            onDismiss = { harvestGardenItem = null }
        )
    }


    val sorted = remember(items.value) {
        items.value
            .sortedWith(compareBy<GardenItemModel>({ it.x }, { it.id }))
    }
    val rows = remember(sorted) { sorted.chunked(3) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                DraggableImageOverlay(
                    backgroundModel = garden.imageUrl,
                    items = sorted,
                    keyOf = { it.id },
                    x01Of = { it.x },
                    y01Of = { it.y },
                    isNewOf = { it.x == 0f && it.y == 0f},
                    iconPainterOf = { painterResource(gardenItemIconRes(it.itemType)) },
                    onCommit01 = { item, x, y -> vm.updateGardenItemPos(item.id, x, y) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(rows.size) { ind ->
            val row = rows[ind]
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { gi -> GardenItemCard(item = gi,
                    onReadyClick = { harvestGardenItem = gi },
                    modifier = Modifier.weight(1f)) }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }

    if (vm.selectGardenItemsState.value) {
        SelectGardenItemScreen(vm, fabViewModel, availableItems)
    }
}

@Composable
private fun GardenItemCard(item: GardenItemModel,
                           onReadyClick: (GardenItemModel) -> Unit, modifier: Modifier = Modifier) {
    val r = item.readiness.coerceIn(0f, 1f)
    val ready = r >= 0.999f
    val pct = (r * 100f).roundToInt()

    Card(
        modifier = modifier
            .clickable(enabled = ready) { onReadyClick(item) }
    ) {
        Column {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
            )

            Column(Modifier.padding(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.name, modifier = Modifier.weight(1f))

                    if (ready) {
                        Text(
                            text = stringResource(R.string.ready),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32) // зелёный
                        )
                    } else {
                        Text(
                            text = "$pct%",
                            color = Color.Gray
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Полоска прогресса (свой, чтобы выглядеть аккуратнее стандартного)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(r)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (ready) Color(0xFF2E7D32) else Color.DarkGray)
                    )
                }
            }
        }
    }
}
