package pro.progr.owlgame.presentation.ui.model

data class InventoryItemUi(
    val id: String,
    val entityId: String,
    val kind: InventoryItemKind,
    val title: String,
    val imageUrl: String,
    val description: String? = null,
    val amount: Int? = null
)

enum class InventoryItemKind {
    BUILDING, LOCATION, FURNITURE, PLANT, GARDEN_ITEM, RECIPE, SUPPLY
}
