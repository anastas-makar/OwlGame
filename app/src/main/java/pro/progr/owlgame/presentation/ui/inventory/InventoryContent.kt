package pro.progr.owlgame.presentation.ui.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.ScrollableTabRow
import androidx.compose.material.Tab
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import pro.progr.owlgame.R
import pro.progr.owlgame.presentation.ui.model.InventoryCategoryType
import pro.progr.owlgame.presentation.ui.model.InventoryCategoryUi
import pro.progr.owlgame.presentation.ui.model.InventoryItemUi

@Composable
fun InventoryContent(
    categories: List<InventoryCategoryUi>,
    onDelete: (InventoryItemUi) -> Unit
) {
    if (categories.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = stringResource(R.string.inventory_empty))
        }
        return
    }

    var selectedCategoryType by rememberSaveable {
        mutableStateOf(InventoryCategoryType.BUILDINGS)
    }
    var selectedItem by remember { mutableStateOf<InventoryItemUi?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val selectedIndex = categories
        .indexOfFirst { it.type == selectedCategoryType }
        .takeIf { it >= 0 }
        ?: 0

    val selectedCategory = categories[selectedIndex]

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedIndex,
            edgePadding = 12.dp,
            backgroundColor = Color.Transparent
        ) {
            categories.forEachIndexed { index, category ->
                Tab(
                    selected = index == selectedIndex,
                    onClick = {
                        selectedCategoryType = category.type
                    },
                    text = {
                        Text(text = stringResource(category.titleRes))
                    }
                )
            }
        }

        InventoryCategoryHeader(category = selectedCategory)

        if (selectedCategory.items.isEmpty()) {
            InventoryEmptyCategory()
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 116.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = selectedCategory.items,
                    key = { it.id }
                ) { item ->
                    InventoryItemCard(item = item, onClick = { selectedItem = item })
                }
            }
        }
    }

    selectedItem?.let { item ->
        Dialog(
            onDismissRequest = { selectedItem = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 440.dp)
                    .heightIn(max = 680.dp)
                    .background(MaterialTheme.colors.surface, MaterialTheme.shapes.medium)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp)
                )
                Text(item.title, style = MaterialTheme.typography.h6, modifier = Modifier.padding(top = 16.dp))
                item.description?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.body1, modifier = Modifier.padding(top = 8.dp))
                }
                item.amount?.let {
                    Text("×$it", style = MaterialTheme.typography.body2, modifier = Modifier.padding(top = 8.dp))
                }
                Button(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) { Text(stringResource(R.string.inventory_delete_item)) }
                OutlinedButton(
                    onClick = { selectedItem = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.cancel)) }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.inventory_delete_title)) },
            text = { Text(stringResource(R.string.inventory_delete_confirmation)) },
            confirmButton = {
                Button(onClick = {
                    selectedItem?.let(onDelete)
                    confirmDelete = false
                    selectedItem = null
                }) { Text(stringResource(R.string.inventory_delete_item)) }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
