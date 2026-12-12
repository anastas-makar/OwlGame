package pro.progr.owlgame.data.db

import android.content.Context
import java.io.File
import java.util.UUID
import pro.progr.owlgame.data.preferences.PREFS_NAME
import pro.progr.owlgame.worker.GameWorkerSetup

/** Clears the local world and account-bound state while keeping the Room instance usable. */
object OwlGameLocalAccountData {
    fun clear(context: Context) {
        val appContext = context.applicationContext
        GameWorkerSetup.cancelAccountWork(appContext)

        val database = OwlGameDatabase.getDatabase(appContext)
        database.clearAllTables()
        database.runInTransaction {
            val sqlite = database.openHelper.writableDatabase
            sqlite.execSQL(
                "INSERT OR REPLACE INTO app_meta(`key`, value) VALUES(?, ?)",
                arrayOf(GAME_INSTANCE_ID_META_KEY, UUID.randomUUID().toString())
            )
            sqlite.execSQL(
                "INSERT OR REPLACE INTO app_meta(`key`, value) VALUES(?, '0')",
                arrayOf(INITIAL_RESTORE_COMPLETED_META_KEY)
            )
        }

        check(
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit()
        ) { "Could not clear OwlGame preferences" }

        val imagesDirectory = File(appContext.filesDir, "images")
        check(!imagesDirectory.exists() || imagesDirectory.deleteRecursively()) {
            "Could not clear cached OwlGame images"
        }
    }
}
