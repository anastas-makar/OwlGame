package pro.progr.owlgame.domain.repository

interface ImageRepository {
    suspend fun saveImageLocally(
        imageUrl: String,
        imageKey: String
    ): String

    /** Downloads immediately, or stores a placeholder and queues a retry. */
    suspend fun saveImageLocallyOrDefer(
        imageUrl: String,
        imageKey: String
    ): String

    /** Starts the retry worker after the referring game rows have been saved. */
    suspend fun enqueuePendingImageDownloads()

    fun pendingImageUri(): String

}

