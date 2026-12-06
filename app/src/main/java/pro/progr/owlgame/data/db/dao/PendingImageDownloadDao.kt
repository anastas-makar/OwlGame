package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pro.progr.owlgame.data.db.entity.PendingImageDownload

@Dao
interface PendingImageDownloadDao {
    @Query("SELECT * FROM pending_image_downloads ORDER BY attempts, imageKey")
    suspend fun getAll(): List<PendingImageDownload>

    @Query("SELECT EXISTS(SELECT 1 FROM pending_image_downloads)")
    suspend fun hasPending(): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PendingImageDownload>)

    @Query("UPDATE pending_image_downloads SET attempts = attempts + 1, lastError = :error, lastAttemptAtEpochMs = :attemptedAt WHERE imageKey = :imageKey")
    suspend fun recordFailure(imageKey: String, error: String, attemptedAt: Long)

    @Query("DELETE FROM pending_image_downloads WHERE imageKey = :imageKey")
    suspend fun delete(imageKey: String)
}
