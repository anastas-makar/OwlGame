package pro.progr.owlgame.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Local-only retry queue; it is deliberately excluded from game sync. */
@Entity(tableName = "pending_image_downloads")
data class PendingImageDownload(
    @PrimaryKey val imageKey: String,
    val imageUrl: String,
    val attempts: Int = 0,
    val lastError: String? = null,
    val lastAttemptAtEpochMs: Long? = null
)
