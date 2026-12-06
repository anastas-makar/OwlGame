package pro.progr.owlgame.data.repository.impl

import kotlinx.coroutines.CancellationException
import androidx.room.withTransaction
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import pro.progr.owlgame.data.db.OwlGameDatabase
import pro.progr.owlgame.data.db.GAME_INSTANCE_ID_META_KEY
import pro.progr.owlgame.data.db.INITIAL_RESTORE_COMPLETED_META_KEY
import pro.progr.owlgame.data.db.dao.AppMetaDao
import pro.progr.owlgame.data.db.dao.GameSyncDao
import pro.progr.owlgame.data.db.dao.OutboxDao
import pro.progr.owlgame.data.db.entity.PendingImageDownload
import pro.progr.owlgame.data.db.dao.PendingImageDownloadDao
import pro.progr.owlgame.data.mapper.*
import pro.progr.owlgame.data.web.GameApiContract
import pro.progr.owlgame.data.web.sync.GameBackupRequest
import pro.progr.owlgame.data.web.sync.GameRestoreRequest
import pro.progr.owlgame.data.web.sync.GameSyncApiService
import pro.progr.owlgame.data.web.sync.GameSyncData
import pro.progr.owlgame.data.web.sync.GameSyncMetaData
import pro.progr.owlgame.domain.model.GameSyncResult
import pro.progr.owlgame.domain.model.GameLocale
import pro.progr.owlgame.domain.repository.GameSyncRepository
import pro.progr.owlgame.domain.repository.ImageRepository
import javax.inject.Inject
import pro.progr.personalcrypto.PersonalCrypto
import pro.progr.diagnostics.Diagnostics
import java.io.IOException

private class GameSyncHttpException(val statusCode: Int) :
    IllegalStateException("game_sync_http_$statusCode")

class GameSyncRepositoryImpl @Inject constructor(
    private val db: OwlGameDatabase,
    private val syncDao: GameSyncDao,
    private val outboxDao: OutboxDao,
    private val pendingImageDownloadDao: PendingImageDownloadDao,
    private val appMetaDao: AppMetaDao,
    private val apiService: GameSyncApiService,
    private val imageRepository: ImageRepository,
    private val personalCrypto: PersonalCrypto,
    private val gameLocale: GameLocale,
    private val diagnostics: Diagnostics
) : GameSyncRepository {

    override suspend fun sync(): GameSyncResult = syncMutex.withLock {
        diagnostics.breadcrumb("game_sync: started")
        try {
            val result = if (!isInitialRestoreCompleted()) {
                restoreInitialSnapshot()
            } else {
                backupChanges()
            }
            diagnostics.breadcrumb("game_sync: completed result=${result.name}")
            result
        } catch (e: CancellationException) {
            diagnostics.breadcrumb("game_sync: cancelled")
            throw e
        } catch (e: Exception) {
            diagnostics.breadcrumb("game_sync: failed type=${e.javaClass.simpleName}")
            val issueKey = when (e) {
                is GameSyncHttpException -> "owl_game_sync_http_${e.statusCode}"
                is IOException -> "owl_game_sync_network_failure"
                else -> "owl_game_sync_unexpected"
            }
            diagnostics.reportNonFatal(e, issueKey = issueKey)
            throw e
        }
    }

    private suspend fun restoreInitialSnapshot(): GameSyncResult {
        diagnostics.breadcrumb("game_sync: initial_restore_started")
        val response = apiService.restore(
            GameRestoreRequest(
                syncMetaData = metaData(),
                locale = gameLocale.apiValue
            )
        )

        if (!response.isSuccessful) {
            throw GameSyncHttpException(response.code())
        }

        val restore = response.body() ?: error("Empty restore body")
        val data = restore.data

        // Картинки скачиваем до Room-транзакции: транзакцию нельзя держать во время сети.
        val imageDownloads = downloadRestoreImages(data)
        imageDownloads.failed.forEach {
            diagnostics.breadcrumb("game_sync: image_deferred imageKey=${it.imageKey}")
        }
        imageDownloads.missingUrlKeys.forEach {
            diagnostics.breadcrumb("game_sync: image_missing_url imageKey=$it")
        }
        fun localImage(imageKey: String) =
            imageDownloads.localPaths[imageKey] ?: imageRepository.pendingImageUri()

        db.withTransaction {
            // Порядок важен из-за foreign keys.
            syncDao.insertCountries(data.countries.map { it.toEntity(personalCrypto) })
            syncDao.insertAnimals(data.animals.map {
                it.toEntity(localImage(it.imageKey), personalCrypto)
            })
            syncDao.insertMaps(data.maps.map {
                it.toEntity(localImage(it.imageKey), personalCrypto)
            })
            syncDao.insertStreets(data.streets.map { it.toEntity(personalCrypto) })
            syncDao.insertBuildings(data.buildings.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertRooms(data.rooms.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertGardens(data.gardens.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertSupplies(data.supplies.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertRecipes(data.recipes.map { it.toEntity() })
            syncDao.insertSupplyToRecipes(data.supplyToRecipes.map { it.toEntity() })
            syncDao.insertPlants(data.plants.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertGardenItems(data.gardenItems.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertFurniture(data.furniture.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertLocations(data.locations.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertLocationScenes(data.locationScenes.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertExpeditions(data.expeditions.map { it.toEntity() })
            syncDao.insertEnemies(data.enemies.map { it.toEntity(localImage(it.imageKey)) })
            syncDao.insertExpeditionMedals(data.expeditionMedals.map { it.toEntity(localImage(it.imageKey)) })

            if (imageDownloads.failed.isNotEmpty()) {
                pendingImageDownloadDao.insertAll(imageDownloads.failed)
            }

            // INSERT-триггеры во время restore создадут outbox. Эти записи уже есть
            // на сервере в snapshot, поэтому отправлять их обратно не надо.
            outboxDao.clearAll()
            appMetaDao.setValue(INITIAL_RESTORE_COMPLETED_META_KEY, "1")
        }

        diagnostics.breadcrumb("game_sync: initial_restore_applied")
        return GameSyncResult.RESTORED
    }

    private suspend fun backupChanges(): GameSyncResult {
        diagnostics.breadcrumb("game_sync: backup_started")
        // Фиксируем именно тот набор outbox, который будем подтверждать после HTTP 200.
        // Новые записи, появившиеся во время запроса, останутся в таблице.
        val outboxes = outboxDao.getSync()
        if (outboxes.isEmpty()) {
            diagnostics.breadcrumb("game_sync: no_changes")
            return GameSyncResult.NOTHING_TO_BACKUP
        }

        val byTable = outboxes
            .groupBy { it.tableName }
            .mapValues { (_, rows) -> rows.map { it.rowId }.distinct() }

        val data = GameSyncData(
            animals = rows(byTable, "animals") { syncDao.getAnimals(it) }.map {
                it.toSyncDto(personalCrypto)
            },
            buildings = rows(byTable, "buildings") { syncDao.getBuildings(it) }.map { it.toSyncDto() },
            countries = rows(byTable, "countries") { syncDao.getCountries(it) }.map {
                it.toSyncDto(personalCrypto)
            },
            enemies = rows(byTable, "enemies") { syncDao.getEnemies(it) }.map { it.toSyncDto() },
            expeditions = rows(byTable, "expeditions") { syncDao.getExpeditions(it) }.map { it.toSyncDto() },
            expeditionMedals = rows(byTable, "expedition_medals") { syncDao.getExpeditionMedals(it) }.map { it.toSyncDto() },
            furniture = rows(byTable, "furniture") { syncDao.getFurniture(it) }.map { it.toSyncDto() },
            gardens = rows(byTable, "gardens") { syncDao.getGardens(it) }.map { it.toSyncDto() },
            gardenItems = rows(byTable, "garden_items") { syncDao.getGardenItems(it) }.map { it.toSyncDto() },
            locations = rows(byTable, "locations") { syncDao.getLocations(it) }.map { it.toSyncDto() },
            locationScenes = rows(byTable, "location_scenes") { syncDao.getLocationScenes(it) }.map { it.toSyncDto() },
            maps = rows(byTable, "maps") { syncDao.getMaps(it) }.map {
                it.toSyncDto(personalCrypto)
            },
            plants = rows(byTable, "plants") { syncDao.getPlants(it) }.map { it.toSyncDto() },
            recipes = rows(byTable, "recipes") { syncDao.getRecipes(it) }.map { it.toSyncDto() },
            rooms = rows(byTable, "rooms") { syncDao.getRooms(it) }.map { it.toSyncDto() },
            streets = rows(byTable, "streets") { syncDao.getStreets(it) }.map {
                it.toSyncDto(personalCrypto)
            },
            supplies = rows(byTable, "supplies") { syncDao.getSupplies(it) }.map { it.toSyncDto() },
            supplyToRecipes = rows(byTable, "supply_to_recipe") { syncDao.getSupplyToRecipes(it) }.map { it.toSyncDto() }
        )

        val response = apiService.backup(
            GameBackupRequest(
                syncMetaData = metaData(),
                data = data
            )
        )

        if (!response.isSuccessful) {
            throw GameSyncHttpException(response.code())
        }

        val result = response.body() ?: error("Empty backup body")
        check(result.accepted) { "Server did not accept game backup" }

        db.withTransaction {
            outboxDao.clearSync(outboxes)
        }

        diagnostics.breadcrumb("game_sync: backup_applied")
        return GameSyncResult.BACKED_UP
    }

    private suspend fun metaData(): GameSyncMetaData = GameSyncMetaData(
        gameInstanceId = requireNotNull(appMetaDao.getValue(GAME_INSTANCE_ID_META_KEY)) {
            "Game database has no game_instance_id"
        },
        syncProtocolVersion = GameApiContract.VERSION
    )

    private suspend fun isInitialRestoreCompleted(): Boolean =
        appMetaDao.getValue(INITIAL_RESTORE_COMPLETED_META_KEY) == "1"

    private suspend fun <T> rows(
        byTable: Map<String, List<String>>,
        tableName: String,
        loader: suspend (List<String>) -> List<T>
    ): List<T> {
        val ids = byTable[tableName].orEmpty()
        return if (ids.isEmpty()) emptyList() else loader(ids)
    }

    private data class ImageDownloadResults(
        val localPaths: Map<String, String>,
        val failed: List<PendingImageDownload>,
        val missingUrlKeys: Set<String>
    )

    private suspend fun downloadRestoreImages(data: GameSyncData): ImageDownloadResults {
        val refs = linkedMapOf<String, String>()
        val missingUrlKeys = linkedSetOf<String>()

        fun add(imageKey: String, imageUrl: String?) {
            if (imageUrl == null) {
                if (imageKey !in refs) missingUrlKeys += imageKey
                return
            }
            val previous = refs.putIfAbsent(imageKey, imageUrl)
            require(previous == null || previous == imageUrl) {
                "Restore contains different URLs for imageKey=$imageKey: $previous and $imageUrl"
            }
            missingUrlKeys -= imageKey
        }

        data.animals.forEach { add(it.imageKey, it.imageUrl) }
        data.buildings.forEach { add(it.imageKey, it.imageUrl) }
        data.enemies.forEach { add(it.imageKey, it.imageUrl) }
        data.expeditionMedals.forEach { add(it.imageKey, it.imageUrl) }
        data.furniture.forEach { add(it.imageKey, it.imageUrl) }
        data.gardens.forEach { add(it.imageKey, it.imageUrl) }
        data.gardenItems.forEach { add(it.imageKey, it.imageUrl) }
        data.locations.forEach { add(it.imageKey, it.imageUrl) }
        data.locationScenes.forEach { add(it.imageKey, it.imageUrl) }
        data.maps.forEach { add(it.imageKey, it.imageUrl) }
        data.plants.forEach { add(it.imageKey, it.imageUrl) }
        data.rooms.forEach { add(it.imageKey, it.imageUrl) }
        data.supplies.forEach { add(it.imageKey, it.imageUrl) }

        val semaphore = Semaphore(4)
        val results = coroutineScope {
            refs.map { (imageKey, imageUrl) ->
                async {
                    try {
                        val path = semaphore.withPermit {
                            imageRepository.saveImageLocally(imageUrl, imageKey)
                        }
                        imageKey to Result.success(path)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        imageKey to Result.failure<String>(e)
                    }
                }
            }.awaitAll().toMap()
        }

        val localPaths = results.mapNotNull { (imageKey, result) ->
            result.getOrNull()?.let { imageKey to it }
        }.toMap()
        results.forEach { (imageKey, result) ->
            result.exceptionOrNull()?.let {
                diagnostics.reportNonFatal(
                    it,
                    issueKey = "owl_game_image_download_initial_failure"
                )
            }
        }
        val failed = refs.mapNotNull { (imageKey, imageUrl) ->
            val error = results.getValue(imageKey).exceptionOrNull() ?: return@mapNotNull null
            PendingImageDownload(
                imageKey = imageKey,
                imageUrl = imageUrl,
                attempts = 1,
                lastError = error.message?.take(500),
                lastAttemptAtEpochMs = System.currentTimeMillis()
            )
        }
        return ImageDownloadResults(localPaths, failed, missingUrlKeys)
    }

    companion object {
        private val syncMutex = Mutex()
    }
}
