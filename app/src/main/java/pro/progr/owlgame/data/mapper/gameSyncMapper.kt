package pro.progr.owlgame.data.mapper

import pro.progr.owlgame.data.db.entity.*
import pro.progr.owlgame.data.web.sync.*
import pro.progr.owlgame.data.db.model.MapType
import pro.progr.personalcrypto.PersonalCrypto

fun Animal.toSyncDto(personalCrypto: PersonalCrypto) = AnimalSyncDto(
    id, kind, name?.let { personalCrypto.encryptGameValue(it) }, initialDisplayName, status, statusExpiresAt,
    templateId, imageKey
)

fun AnimalSyncDto.toEntity(localImagePath: String, personalCrypto: PersonalCrypto) = Animal(
    id = id,
    kind = kind,
    name = name?.let { personalCrypto.decryptGameValue(it) },
    initialDisplayName = initialDisplayName,
    imagePath = localImagePath,
    status = status,
    statusExpiresAt = statusExpiresAt,
    templateId = templateId,
    imageKey = imageKey
)

fun Building.toSyncDto() = BuildingSyncDto(
    id = id,
    name = name,
    mapId = mapId,
    price = price,
    animalId = animalId,
    streetId = streetId,
    x = x,
    y = y,
    type = type,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun BuildingSyncDto.toEntity(localImagePath: String) = Building(
    id = id,
    name = name,
    imageUrl = localImagePath,
    mapId = mapId,
    price = price,
    animalId = animalId,
    streetId = streetId,
    x = x,
    y = y,
    type = type,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun Country.toSyncDto(personalCrypto: PersonalCrypto) =
    CountrySyncDto(id, personalCrypto.encryptGameValue(name), rulerAnimalId, deleted)

fun CountrySyncDto.toEntity(personalCrypto: PersonalCrypto) =
    Country(id, personalCrypto.decryptGameValue(name), rulerAnimalId, deleted)

fun Enemy.toSyncDto() = EnemySyncDto(
    id, expeditionId, name, description, healAmount, damageAmount,
    maxHealAmount, maxDamageAmount, x, y, isDefeated, templateId, imageKey
)

fun EnemySyncDto.toEntity(localImagePath: String) = Enemy(
    id = id,
    expeditionId = expeditionId,
    name = name,
    description = description,
    imageUrl = localImagePath,
    healAmount = healAmount,
    damageAmount = damageAmount,
    maxHealAmount = maxHealAmount,
    maxDamageAmount = maxDamageAmount,
    x = x,
    y = y,
    isDefeated = isDefeated,
    templateId = templateId,
    imageKey = imageKey
)

fun Expedition.toSyncDto() = ExpeditionSyncDto(
    id, title, description, mapId, animalId, healAmount, damageAmount,
    maxHealAmount, maxDamageAmount, lastBattleUpdateTime, status
)

fun ExpeditionSyncDto.toEntity() = Expedition(
    id, title, description, mapId, animalId, healAmount, damageAmount,
    maxHealAmount, maxDamageAmount, lastBattleUpdateTime, status
)

fun ExpeditionMedal.toSyncDto() = ExpeditionMedalSyncDto(
    id, animalId, expeditionId, mapId, title, description, templateId, imageKey
)

fun ExpeditionMedalSyncDto.toEntity(localImagePath: String) = ExpeditionMedal(
    id = id,
    animalId = animalId,
    expeditionId = expeditionId,
    mapId = mapId,
    title = title,
    description = description,
    imageUrl = localImagePath,
    templateId = templateId,
    imageKey = imageKey
)

fun Furniture.toSyncDto() = FurnitureSyncDto(
    id = id,
    name = name,
    price = price,
    roomId = roomId,
    x = x,
    y = y,
    height = height,
    width = width,
    type = type,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun FurnitureSyncDto.toEntity(localImagePath: String) = Furniture(
    id = id,
    name = name,
    price = price,
    imageUrl = localImagePath,
    roomId = roomId,
    x = x,
    y = y,
    height = height,
    width = width,
    type = type,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun Garden.toSyncDto() = GardenSyncDto(
    id, name, buildingId, gardenNumber, gardenType, templateId, imageKey
)

fun GardenSyncDto.toEntity(localImagePath: String) = Garden(
    id = id,
    name = name,
    imageUrl = localImagePath,
    buildingId = buildingId,
    gardenNumber = gardenNumber,
    gardenType = gardenType,
    templateId = templateId,
    imageKey = imageKey
)

fun GardenItem.toSyncDto() = GardenItemSyncDto(
    id, name, description, gardenId, x, y, supplyId, supplyAmount,
    itemType, gardenType, readiness, deleted, templateId, imageKey
)

fun GardenItemSyncDto.toEntity(localImagePath: String) = GardenItem(
    id = id,
    name = name,
    description = description,
    imageUrl = localImagePath,
    gardenId = gardenId,
    x = x,
    y = y,
    supplyId = supplyId,
    supplyAmount = supplyAmount,
    itemType = itemType,
    gardenType = gardenType,
    readiness = readiness,
    deleted = deleted,
    templateId = templateId,
    imageKey = imageKey
)

fun Location.toSyncDto() = LocationSyncDto(
    id = id,
    name = name,
    description = description,
    mapId = mapId,
    price = price,
    x = x,
    y = y,
    type = type,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun LocationSyncDto.toEntity(localImagePath: String) = Location(
    id = id,
    name = name,
    description = description,
    imageUrl = localImagePath,
    mapId = mapId,
    price = price,
    x = x,
    y = y,
    type = type,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun LocationScene.toSyncDto() = LocationSceneSyncDto(
    id, name, description, locationId, sceneNumber, questId, questButtonText,
    templateId, imageKey
)

fun LocationSceneSyncDto.toEntity(localImagePath: String) = LocationScene(
    id = id,
    name = name,
    description = description,
    imageUrl = localImagePath,
    locationId = locationId,
    sceneNumber = sceneNumber,
    questId = questId,
    questButtonText = questButtonText,
    templateId = templateId,
    imageKey = imageKey
)

fun MapEntity.toSyncDto(personalCrypto: PersonalCrypto) = MapSyncDto(
    id,
    name = if (type == MapType.TOWN) {
        personalCrypto.encryptGameValue(name)
    } else {
        name
    }, type, countryId, mayorAnimalId, templateId, imageKey
)

fun MapSyncDto.toEntity(localImagePath: String, personalCrypto: PersonalCrypto) = MapEntity(
    id = id,
    name = if (type ==  MapType.TOWN) personalCrypto.decryptGameValue(name) else name,
    imagePath = localImagePath,
    type = type,
    countryId = countryId,
    mayorAnimalId = mayorAnimalId,
    templateId = templateId,
    imageKey = imageKey
)

fun Plant.toSyncDto() = PlantSyncDto(
    id, name, description, gardenId, x, y, supplyId, supplyAmount, seedAmount,
    readiness, deleted, templateId, imageKey
)

fun PlantSyncDto.toEntity(localImagePath: String) = Plant(
    id = id,
    name = name,
    description = description,
    imageUrl = localImagePath,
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

fun Recipe.toSyncDto() = RecipeSyncDto(
    id = id,
    resSupplyId = resSupplyId,
    description = description,
    templateId = templateId,
    deleted = deleted
)
fun RecipeSyncDto.toEntity() = Recipe(id, resSupplyId, description, templateId, deleted)

fun RoomEntity.toSyncDto() = RoomSyncDto(
    id, name, buildingId, roomNumber, templateId, imageKey
)

fun RoomSyncDto.toEntity(localImagePath: String) = RoomEntity(
    id = id,
    name = name,
    imageUrl = localImagePath,
    buildingId = buildingId,
    roomNumber = roomNumber,
    templateId = templateId,
    imageKey = imageKey
)

fun Street.toSyncDto(personalCrypto: PersonalCrypto) =
    StreetSyncDto(id, mapId, personalCrypto.encryptGameValue(name), direction, deleted)

fun StreetSyncDto.toEntity(personalCrypto: PersonalCrypto) =
    Street(id, mapId, personalCrypto.decryptGameValue(name), direction, deleted)

fun Supply.toSyncDto() = SupplySyncDto(
    id = id,
    name = name,
    description = description,
    amount = amount,
    effectType = effectType,
    effectAmount = effectAmount,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun SupplySyncDto.toEntity(localImagePath: String) = Supply(
    id = id,
    imageUrl = localImagePath,
    name = name,
    description = description,
    amount = amount,
    effectType = effectType,
    effectAmount = effectAmount,
    templateId = templateId,
    imageKey = imageKey,
    deleted = deleted
)

fun SupplyToRecipe.toSyncDto() = SupplyToRecipeSyncDto(
    id, supplyId, recipeId, amount, deleted
)

fun SupplyToRecipeSyncDto.toEntity() = SupplyToRecipe(
    id, supplyId, recipeId, amount, deleted
)
