package pro.progr.owlgame.presentation.mapper

import pro.progr.owlgame.domain.model.*
import pro.progr.owlgame.presentation.ui.model.InventoryItemKind
import pro.progr.owlgame.presentation.ui.model.InventoryItemUi

fun BuildingModel.toInventoryItemUi() = InventoryItemUi("building_$id", id, InventoryItemKind.BUILDING, name, imageUrl)
fun LocationWithScenesModel.toInventoryItemUi() = InventoryItemUi("location_$id", id, InventoryItemKind.LOCATION, name, imageUrl, description)
fun FurnitureModel.toInventoryItemUi() = InventoryItemUi("furniture_$id", id, InventoryItemKind.FURNITURE, name, imageUrl)
fun PlantModel.toInventoryItemUi() = InventoryItemUi("plant_$id", id, InventoryItemKind.PLANT, name, imageUrl, description)
fun GardenItemModel.toInventoryItemUi() = InventoryItemUi("garden_item_$id", id, InventoryItemKind.GARDEN_ITEM, name, imageUrl, description)
fun RecipeModel.toInventoryItemUi() = InventoryItemUi("recipe_$recipeId", recipeId, InventoryItemKind.RECIPE, resultName, resultImageUrl, description)
fun SupplyModel.toInventoryItemUi() = InventoryItemUi("supply_$id", id, InventoryItemKind.SUPPLY, name, imageUrl, description, amount)
