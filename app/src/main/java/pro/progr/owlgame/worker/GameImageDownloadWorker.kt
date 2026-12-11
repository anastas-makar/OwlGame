package pro.progr.owlgame.worker

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import pro.progr.owlgame.data.db.OwlGameDatabase
import pro.progr.owlgame.data.repository.impl.ImageRepositoryImpl

class GameImageDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): ListenableWorker.Result {
        val db = OwlGameDatabase.getDatabase(applicationContext)
        val queueDao = db.pendingImageDownloadDao()
        val pending = queueDao.getAll()
        if (pending.isEmpty()) return ListenableWorker.Result.success()

        val imageRepository = ImageRepositoryImpl(applicationContext)
        val semaphore = Semaphore(4)
        val outcomes = coroutineScope {
            pending.map { item ->
                async {
                    try {
                        val path = semaphore.withPermit {
                            imageRepository.saveImageLocally(item.imageUrl, item.imageKey)
                        }
                        item.imageKey to kotlin.Result.success(path)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        item.imageKey to kotlin.Result.failure<String>(e)
                    }
                }
            }.awaitAll().toMap()
        }

        var failureCount = 0
        outcomes.forEach { (imageKey, outcome) ->
            val path = outcome.getOrNull()
            if (path == null) {
                val error = outcome.exceptionOrNull()
                failureCount++
                queueDao.recordFailure(
                    imageKey = imageKey,
                    error = error?.message?.take(500) ?: "Unknown image download error",
                    attemptedAt = System.currentTimeMillis()
                )
                Log.w(TAG, "Image download deferred for imageKey=$imageKey", error)
            } else {
                val updated = applyDownloadedImage(db, imageKey, path)
                if (!updated) {
                    failureCount++
                    queueDao.recordFailure(
                        imageKey = imageKey,
                        error = "No saved game row references this image yet",
                        attemptedAt = System.currentTimeMillis()
                    )
                    Log.d(TAG, "Image ready; waiting for game row imageKey=$imageKey")
                }
            }
        }

        return if (failureCount == 0) ListenableWorker.Result.success()
        else ListenableWorker.Result.retry()
    }

    private suspend fun applyDownloadedImage(
        db: OwlGameDatabase,
        imageKey: String,
        localPath: String
    ): Boolean {
        return db.withTransaction {
            val syncDao = db.gameSyncDao()
            if (!syncDao.hasImageReference(imageKey)) return@withTransaction false

            val outboxBefore = db.outboxDao().getSync()
                .mapTo(HashSet()) { it.id }
            syncDao.updateAnimalImage(imageKey, localPath)
            syncDao.updateMapImage(imageKey, localPath)
            syncDao.updateBuildingImage(imageKey, localPath)
            syncDao.updateEnemyImage(imageKey, localPath)
            syncDao.updateExpeditionMedalImage(imageKey, localPath)
            syncDao.updateFurnitureImage(imageKey, localPath)
            syncDao.updateGardenImage(imageKey, localPath)
            syncDao.updateGardenItemImage(imageKey, localPath)
            syncDao.updateLocationImage(imageKey, localPath)
            syncDao.updateLocationSceneImage(imageKey, localPath)
            syncDao.updatePlantImage(imageKey, localPath)
            syncDao.updateRoomImage(imageKey, localPath)
            syncDao.updateSupplyImage(imageKey, localPath)

            // Room's table triggers also see imageUrl changes. Remove only the
            // rows created by these local cache updates, not older game edits.
            val outboxCreatedByImageUpdate = db.outboxDao()
                .getSync()
                .filterNot { it.id in outboxBefore }
            if (outboxCreatedByImageUpdate.isNotEmpty()) {
                db.outboxDao().clearSync(outboxCreatedByImageUpdate)
            }
            db.pendingImageDownloadDao().delete(imageKey)
            true
        }
    }

    companion object {
        private const val TAG = "GameImageDownload"
    }
}
