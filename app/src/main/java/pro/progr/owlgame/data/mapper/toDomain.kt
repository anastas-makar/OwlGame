package pro.progr.owlgame.data.mapper

import pro.progr.owlgame.data.db.embedded.BuildingWithAnimal
import pro.progr.owlgame.data.db.embedded.BuildingWithData
import pro.progr.owlgame.data.db.embedded.ExpeditionWithData
import pro.progr.owlgame.data.db.embedded.LocationWithScenes
import pro.progr.owlgame.data.db.embedded.MapWithData
import pro.progr.owlgame.data.db.entity.Animal
import pro.progr.owlgame.data.db.entity.Building
import pro.progr.owlgame.data.db.entity.Country
import pro.progr.owlgame.data.db.entity.Enemy
import pro.progr.owlgame.data.db.entity.Expedition
import pro.progr.owlgame.data.db.entity.ExpeditionMedal
import pro.progr.owlgame.data.db.entity.Furniture
import pro.progr.owlgame.data.db.entity.Garden
import pro.progr.owlgame.data.db.entity.GardenItem
import pro.progr.owlgame.data.db.entity.LocationScene
import pro.progr.owlgame.data.db.entity.MapEntity
import pro.progr.owlgame.data.db.entity.Plant
import pro.progr.owlgame.data.db.entity.RoomEntity
import pro.progr.owlgame.data.db.entity.Street
import pro.progr.owlgame.data.db.entity.Supply
import pro.progr.owlgame.data.web.PouchOffer
import pro.progr.owlgame.domain.model.AnimalModel
import pro.progr.owlgame.domain.model.BuildingModel
import pro.progr.owlgame.domain.model.BuildingWithAnimalModel
import pro.progr.owlgame.domain.model.BuildingWithDataModel
import pro.progr.owlgame.domain.model.CountryModel
import pro.progr.owlgame.domain.model.EnemyModel
import pro.progr.owlgame.domain.model.EnemyStatus
import pro.progr.owlgame.domain.model.ExpeditionMedalModel
import pro.progr.owlgame.domain.model.ExpeditionModel
import pro.progr.owlgame.domain.model.ExpeditionWithDataModel
import pro.progr.owlgame.domain.model.FurnitureModel
import pro.progr.owlgame.domain.model.GardenItemModel
import pro.progr.owlgame.domain.model.GardenModel
import pro.progr.owlgame.domain.model.LocationSceneModel
import pro.progr.owlgame.domain.model.LocationWithScenesModel
import pro.progr.owlgame.domain.model.MapModel
import pro.progr.owlgame.domain.model.MapWithBuildingsModel
import pro.progr.owlgame.domain.model.PlantModel
import pro.progr.owlgame.domain.model.PouchOfferModel
import pro.progr.owlgame.domain.model.RoomModel
import pro.progr.owlgame.domain.model.StreetModel
import pro.progr.owlgame.domain.model.SupplyModel
import pro.progr.owlgame.data.db.model.AnimalStatus as DbAnimalStatus
import pro.progr.owlgame.data.db.model.BuildingType as DbBuildingType
import pro.progr.owlgame.data.db.model.EffectType as DbEffectType
import pro.progr.owlgame.data.db.model.FurnitureType as DbFurnitureType
import pro.progr.owlgame.data.db.model.GardenType as DbGardenType
import pro.progr.owlgame.data.db.model.ItemType as DbItemType
import pro.progr.owlgame.data.db.model.MapType as DbMapType
import pro.progr.owlgame.data.db.model.StreetDirection as DbStreetDirection
import pro.progr.owlgame.data.model.ExpeditionStatus as DbExpeditionStatus
import pro.progr.owlgame.data.model.LocationType as DbLocationType
import pro.progr.owlgame.domain.model.AnimalStatus as DomainAnimalStatus
import pro.progr.owlgame.domain.model.BuildingType as DomainBuildingType
import pro.progr.owlgame.domain.model.EffectType as DomainEffectType
import pro.progr.owlgame.domain.model.ExpeditionStatus as DomainExpeditionStatus
import pro.progr.owlgame.domain.model.FurnitureType as DomainFurnitureType
import pro.progr.owlgame.domain.model.GardenType as DomainGardenType
import pro.progr.owlgame.domain.model.ItemType as DomainItemType
import pro.progr.owlgame.domain.model.LocationType as DomainLocationType
import pro.progr.owlgame.domain.model.MapType as DomainMapType
import pro.progr.owlgame.domain.model.StreetDirection as DomainStreetDirection

fun DbMapType.toDomain(): DomainMapType =
    when (this) {
        DbMapType.FREE -> DomainMapType.FREE
        DbMapType.OCCUPIED -> DomainMapType.OCCUPIED
        DbMapType.EXPEDITION -> DomainMapType.EXPEDITION
        DbMapType.TOWN -> DomainMapType.TOWN
    }

fun DbBuildingType.toDomain(): DomainBuildingType =
    when (this) {
        DbBuildingType.FORTRESS -> DomainBuildingType.FORTRESS
        DbBuildingType.HOUSE -> DomainBuildingType.HOUSE
    }

fun DbAnimalStatus.toDomain(): DomainAnimalStatus =
    when (this) {
        DbAnimalStatus.EXPEDITION -> DomainAnimalStatus.EXPEDITION
        DbAnimalStatus.FUGITIVE -> DomainAnimalStatus.FUGITIVE
        DbAnimalStatus.PET -> DomainAnimalStatus.PET
        DbAnimalStatus.SEARCHING -> DomainAnimalStatus.SEARCHING
        DbAnimalStatus.GONE -> DomainAnimalStatus.GONE
    }

fun DbGardenType.toDomain(): DomainGardenType =
    when (this) {
        DbGardenType.KITCHEN_GARDEN -> DomainGardenType.KITCHEN_GARDEN
        DbGardenType.GARDEN -> DomainGardenType.GARDEN
        DbGardenType.POOL -> DomainGardenType.POOL
    }

fun DbEffectType.toDomain() : DomainEffectType =
    when (this) {
        DbEffectType.NO_EFFECT -> DomainEffectType.NO_EFFECT
        DbEffectType.HEAL -> DomainEffectType.HEAL
        DbEffectType.DAMAGE -> DomainEffectType.DAMAGE
    }

fun DbExpeditionStatus.toDomain() : DomainExpeditionStatus =
    when (this) {
        DbExpeditionStatus.ACTIVE -> DomainExpeditionStatus.ACTIVE
        DbExpeditionStatus.WON -> DomainExpeditionStatus.WON
        DbExpeditionStatus.LOST -> DomainExpeditionStatus.LOST
        DbExpeditionStatus.ESCAPED -> DomainExpeditionStatus.ESCAPED
        DbExpeditionStatus.LOOT_AVAILABLE -> DomainExpeditionStatus.LOOT_AVAILABLE
    }

fun DbFurnitureType.toDomain(): DomainFurnitureType =
    when (this) {
        DbFurnitureType.REFRIGERATOR -> DomainFurnitureType.REFRIGERATOR
        DbFurnitureType.OTHER -> DomainFurnitureType.OTHER
    }

fun DbItemType.toDomain(): DomainItemType =
    when (this) {
        DbItemType.TREE -> DomainItemType.TREE
        DbItemType.FISH -> DomainItemType.FISH
        DbItemType.WATER_PLANT -> DomainItemType.WATER_PLANT
        DbItemType.HIVE -> DomainItemType.HIVE
        DbItemType.ANIMAL_HOUSE -> DomainItemType.ANIMAL_HOUSE
        DbItemType.NEST -> DomainItemType.NEST
        DbItemType.MUSHROOM -> DomainItemType.MUSHROOM
    }

fun DbLocationType.toDomain(): DomainLocationType =
    when (this) {
        DbLocationType.WATER_LOCATION -> DomainLocationType.WATER_LOCATION
        DbLocationType.FOUNTAIN -> DomainLocationType.FOUNTAIN
        DbLocationType.WATERFALL -> DomainLocationType.WATERFALL
        DbLocationType.LANDMARK -> DomainLocationType.LANDMARK
        DbLocationType.MONUMENT -> DomainLocationType.MONUMENT
        DbLocationType.CAVE -> DomainLocationType.CAVE
        DbLocationType.PARK -> DomainLocationType.PARK
        DbLocationType.PAVILION -> DomainLocationType.PAVILION
        DbLocationType.RESORT -> DomainLocationType.RESORT
        DbLocationType.RUINS -> DomainLocationType.RUINS
    }

fun DbStreetDirection.toDomain() : DomainStreetDirection =
    when (this) {
        DbStreetDirection.WEST_TO_EAST -> DomainStreetDirection.WEST_TO_EAST
        DbStreetDirection.NORTH_TO_SOUTH -> DomainStreetDirection.NORTH_TO_SOUTH
    }

fun MapEntity.toDomain(): MapModel =
    MapModel(
        id = id,
        name = name,
        imageUrl = imagePath,
        type = type.toDomain(),
        countryId = countryId,
        mayorAnimalId = mayorAnimalId,
        templateId = templateId,
        imageKey = imageKey
    )

fun MapWithData.toDomain(): MapWithBuildingsModel =
    MapWithBuildingsModel(
        id = mapEntity.id,
        name = mapEntity.name,
        imageUrl = mapEntity.imagePath,
        mayorAnimalId = mapEntity.mayorAnimalId,
        type = mapEntity.type.toDomain(),
        templateId = mapEntity.templateId,
        imageKey = mapEntity.imageKey,
        buildings = buildings.filterNot { it.deleted }.map {
            it.toDomain()
        }
    )

fun Building.toDomain(): BuildingModel =
    BuildingModel(
        id = id,
        name = name,
        imageUrl = imageUrl,
        mapId = mapId,
        price = price,
        animalId = animalId,
        x = x,
        y = y,
        type = type.toDomain(),
        templateId = templateId,
        imageKey = imageKey,
        deleted = deleted
    )

fun Animal.toDomain(): AnimalModel =
    AnimalModel(
        id = id,
        kind = kind,
        name = name,
        imagePath = imagePath,
        initialDisplayName = initialDisplayName,
        status = status.toDomain(),
        templateId = templateId,
        imageKey = imageKey
    )

fun RoomEntity.toDomain(): RoomModel =
    RoomModel(
        id = id,
        name = name,
        imageUrl = imageUrl,
        buildingId = buildingId,
        roomNumber = roomNumber,
        templateId = templateId,
        imageKey = imageKey
    )

fun Garden.toDomain(): GardenModel =
    GardenModel(
        id = id,
        name = name,
        imageUrl = imageUrl,
        buildingId = buildingId,
        gardenNumber = gardenNumber,
        gardenType = gardenType.toDomain(),
        templateId = templateId,
        imageKey = imageKey
    )

fun BuildingWithAnimal.toDomain(): BuildingWithAnimalModel =
    BuildingWithAnimalModel(
        id = building.id,
        name = building.name,
        imageUrl = building.imageUrl,
        mapId = building.mapId,
        price = building.price,
        streetId = building.streetId,
        animal = animal?.toDomain(),
        x = building.x,
        y = building.y,
        type = building.type.toDomain(),
        templateId = building.templateId,
        imageKey = building.imageKey
    )

fun BuildingWithData.toDomain(): BuildingWithDataModel =
    BuildingWithDataModel(
        id = building.id,
        name = building.name,
        imageUrl = building.imageUrl,
        mapId = building.mapId,
        price = building.price,
        animal = animal?.toDomain(),
        x = building.x,
        y = building.y,
        type = building.type.toDomain(),
        rooms = rooms.map { it.toDomain() },
        gardens = gardens.map { it.toDomain() },
        templateId = building.templateId,
        imageKey = building.imageKey)

fun Supply.toDomain(): SupplyModel =
    SupplyModel(
        id = id,
        imageUrl = imageUrl,
        name = name,
        description = description,
        amount = amount,
        effectType = effectType.toDomain(),
        effectAmount = effectAmount,
        templateId = templateId,
        imageKey = imageKey,
        deleted = deleted
    )

fun Expedition.toDomain(): ExpeditionModel =
    ExpeditionModel(
        id = id,
        title = title,
        description = description,
        mapId = mapId,
        animalId = animalId,
        healAmount = healAmount,
        damageAmount = damageAmount,
        maxHealAmount = maxHealAmount,
        maxDamageAmount = maxDamageAmount,
        status = status.toDomain()
    )

private fun Enemy.toDomain(activeEnemyId: String?): EnemyModel =
    EnemyModel(
        id = id,
        expeditionId = expeditionId,
        name = name,
        description = description,
        imageUrl = imageUrl,
        healAmount = healAmount,
        damageAmount = damageAmount,
        maxHealAmount = maxHealAmount,
        maxDamageAmount = maxDamageAmount,
        x = x,
        y = y,
        status = when {
            isDefeated -> EnemyStatus.DEFEATED
            id == activeEnemyId -> EnemyStatus.ACTIVE
            else -> EnemyStatus.UNTOUCHED
        },
        templateId = templateId,
        imageKey = imageKey
    )

fun ExpeditionMedal.toDomain() =
    ExpeditionMedalModel(
        id = id,
        expeditionId = expeditionId,
        mapId = mapId,
        title = title,
        description = description,
        imageUrl = imageUrl,
        animalId = animalId,
        templateId = templateId,
        imageKey = imageKey
    )

fun ExpeditionWithData.toDomain(): ExpeditionWithDataModel {
    val sortedEnemies = enemies.sortedWith(compareBy<Enemy>({ it.x }, { it.id }))

    val activeEnemyId = sortedEnemies
        .firstOrNull { !it.isDefeated }
        ?.id

    return ExpeditionWithDataModel(
        id = expedition.id,
        title = expedition.title,
        description = expedition.description,
        mapId = expedition.mapId,
        animalId = expedition.animalId,
        healAmount = expedition.healAmount,
        damageAmount = expedition.damageAmount,
        maxHealAmount = expedition.maxHealAmount,
        maxDamageAmount = expedition.maxDamageAmount,
        status = expedition.status.toDomain(),
        enemies = sortedEnemies.map { it.toDomain(activeEnemyId) },
        medal = medal.toDomain()
    )
}

fun Furniture.toDomain() : FurnitureModel =
    FurnitureModel(
        id = id,
        name = name,
        price = price,
        imageUrl = imageUrl,
        roomId = roomId,
        x = x,
        y = y,
        height = height,
        width = width,
        type = type.toDomain(),
        templateId = templateId,
        imageKey = imageKey,
        deleted = deleted
    )

fun GardenItem.toDomain(): GardenItemModel =
    GardenItemModel(
        id = id,
        name = name,
        description = description,
        imageUrl = imageUrl,
        gardenId = gardenId,
        x = x,
        y = y,
        supplyId = supplyId,
        supplyAmount = supplyAmount,
        itemType = itemType.toDomain(),
        gardenType = gardenType.toDomain(),
        readiness = readiness,
        deleted = deleted,
        templateId = templateId,
        imageKey = imageKey
    )

fun Plant.toDomain(): PlantModel =
    PlantModel(
        id = id,
        name = name,
        description = description,
        imageUrl = imageUrl,
        gardenId = gardenId,
        x = x,
        y = y,
        supplyId = supplyId,
        supplyAmount = supplyAmount,
        seedAmount = seedAmount,
        readiness = readiness,
        deleted = deleted,
        templateId = templateId,
        imageKey = imageKey
    )

fun PouchOffer.toDomain() : PouchOfferModel =
    PouchOfferModel(
        pouchId = pouchId,
        imageUrls = imageUrls
    )

fun Street.toDomain() : StreetModel =
    StreetModel(
        id = id,
        mapId = mapId,
        name = name,
        direction = direction.toDomain()
    )

fun LocationScene.toDomain() =
    LocationSceneModel(
        id = id,
        name = name,
        description = description,
        imageUrl = imageUrl,
        locationId = locationId,
        sceneNumber = sceneNumber,
        questId = questId,
        questButtonText = questButtonText,
        templateId = templateId,
        imageKey = imageKey
    )

fun LocationWithScenes.toDomain() =
    LocationWithScenesModel(
        id = location.id,
        name = location.name,
        description = location.description,
        imageUrl = location.imageUrl,
        mapId = location.mapId,
        price = location.price,
        x = location.x,
        y = location.y,
        type =  location.type.toDomain(),
        scenes = scenes.map { it.toDomain()},
        templateId = location.templateId,
        imageKey = location.imageKey,
        deleted = location.deleted
    )

fun Country.toDomain() =
    CountryModel(
        id = id,
        name = name,
        rulerAnimalId = rulerAnimalId
    )
