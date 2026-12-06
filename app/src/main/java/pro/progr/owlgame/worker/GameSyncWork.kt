package pro.progr.owlgame.worker

import android.content.Context
import android.util.Log
import androidx.work.ListenableWorker
import kotlinx.coroutines.CancellationException
import pro.progr.diagnostics.Diagnostics
import pro.progr.diagnostics.NoOpDiagnostics
import pro.progr.authapi.AuthInterface
import pro.progr.owlgame.OwlGameConfig
import pro.progr.owlgame.data.db.OwlGameDatabase
import pro.progr.owlgame.data.repository.impl.GameSyncRepositoryImpl
import pro.progr.owlgame.data.repository.impl.ImageRepositoryImpl
import pro.progr.owlgame.data.web.RetrofitProvider
import pro.progr.owlgame.data.web.sync.GameSyncApiService
import pro.progr.owlgame.domain.model.GameSyncResult
import pro.progr.owlgame.domain.model.GameLocale
import pro.progr.personalcrypto.PersonalCrypto

/**
 * Performs one game backup/restore pass immediately in the current coroutine.
 * Authorization is checked by the application before this function is called.
 */
suspend fun runGameSync(
    applicationContext: Context,
    auth: AuthInterface,
    personalCrypto: PersonalCrypto,
    gameLocale: GameLocale,
    config: OwlGameConfig
): GameSyncResult = runGameSync(
    applicationContext = applicationContext,
    auth = auth,
    personalCrypto = personalCrypto,
    gameLocale = gameLocale,
    config = config,
    diagnostics = NoOpDiagnostics
)

suspend fun runGameSync(
    applicationContext: Context,
    auth: AuthInterface,
    personalCrypto: PersonalCrypto,
    gameLocale: GameLocale,
    config: OwlGameConfig,
    diagnostics: Diagnostics
): GameSyncResult {
    val db = OwlGameDatabase.getDatabase(applicationContext)
    val api = RetrofitProvider.provideRetrofit(
        config.apiBaseUrl,
        auth,
        db.appMetaDao()
    ).create(GameSyncApiService::class.java)

    val syncRepository = GameSyncRepositoryImpl(
        db = db,
        syncDao = db.gameSyncDao(),
        outboxDao = db.outboxDao(),
        pendingImageDownloadDao = db.pendingImageDownloadDao(),
        appMetaDao = db.appMetaDao(),
        apiService = api,
        imageRepository = ImageRepositoryImpl(applicationContext),
        personalCrypto = personalCrypto,
        gameLocale = gameLocale,
        diagnostics = diagnostics
    )

    val result = syncRepository.sync()
    if (db.pendingImageDownloadDao().hasPending()) {
        GameWorkerSetup.enqueuePendingImageDownloads(applicationContext)
    }
    return result
}

suspend fun doGameSyncWork(
    applicationContext: Context,
    auth: AuthInterface,
    personalCrypto: PersonalCrypto,
    gameLocale: GameLocale,
    config: OwlGameConfig
): ListenableWorker.Result = doGameSyncWork(
    applicationContext = applicationContext,
    auth = auth,
    personalCrypto = personalCrypto,
    gameLocale = gameLocale,
    config = config,
    diagnostics = NoOpDiagnostics
)

suspend fun doGameSyncWork(
    applicationContext: Context,
    auth: AuthInterface,
    personalCrypto: PersonalCrypto,
    gameLocale: GameLocale,
    config: OwlGameConfig,
    diagnostics: Diagnostics
): ListenableWorker.Result = try {
    val result = runGameSync(applicationContext, auth, personalCrypto, gameLocale, config, diagnostics)
    Log.d("GameSync", "Sync result: $result")
    ListenableWorker.Result.success()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Log.e("GameSync", "Game sync failed", e)
    // A temporary network/server failure must keep the outbox intact.
    ListenableWorker.Result.retry()
}
