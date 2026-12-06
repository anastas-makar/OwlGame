package pro.progr.owlgame.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import pro.progr.owlgame.data.db.dao.AnimalDao
import pro.progr.owlgame.data.db.dao.AppMetaDao
import pro.progr.owlgame.data.db.dao.GameSyncDao
import pro.progr.owlgame.data.db.dao.OutboxDao
import pro.progr.owlgame.data.db.dao.PendingImageDownloadDao
import pro.progr.owlgame.data.db.dao.BuildingWithAnimalDao
import pro.progr.owlgame.data.db.dao.BuildingWithDataDao
import pro.progr.owlgame.data.db.dao.BuildingsDao
import pro.progr.owlgame.data.db.dao.CountriesDao
import pro.progr.owlgame.data.db.dao.EnemyDao
import pro.progr.owlgame.data.db.dao.ExpeditionDao
import pro.progr.owlgame.data.db.dao.ExpeditionMedalDao
import pro.progr.owlgame.data.db.dao.ExpeditionWithDataDao
import pro.progr.owlgame.data.db.dao.FurnitureDao
import pro.progr.owlgame.data.db.dao.GardenItemsDao
import pro.progr.owlgame.data.db.dao.GardensDao
import pro.progr.owlgame.data.db.dao.LocationsDao
import pro.progr.owlgame.data.db.dao.LocationScenesDao
import pro.progr.owlgame.data.db.dao.MapDao
import pro.progr.owlgame.data.db.dao.MapWithDataDao
import pro.progr.owlgame.data.db.dao.PlantsDao
import pro.progr.owlgame.data.db.dao.RecipesDao
import pro.progr.owlgame.data.db.dao.RoomsDao
import pro.progr.owlgame.data.db.dao.StreetsDao
import pro.progr.owlgame.data.db.dao.SuppliesDao
import pro.progr.owlgame.data.db.dao.SupplyToRecipeDao
import pro.progr.owlgame.data.db.entity.Animal
import pro.progr.owlgame.data.db.entity.AppMeta
import pro.progr.owlgame.data.db.entity.Outbox
import pro.progr.owlgame.data.db.entity.PendingImageDownload
import pro.progr.owlgame.data.db.entity.ExpeditionMedal
import pro.progr.owlgame.data.db.entity.Building
import pro.progr.owlgame.data.db.entity.Country
import pro.progr.owlgame.data.db.entity.Enemy
import pro.progr.owlgame.data.db.entity.Expedition
import pro.progr.owlgame.data.db.entity.Furniture
import pro.progr.owlgame.data.db.entity.Garden
import pro.progr.owlgame.data.db.entity.GardenItem
import pro.progr.owlgame.data.db.entity.Location
import pro.progr.owlgame.data.db.entity.LocationScene
import pro.progr.owlgame.data.db.entity.MapEntity
import pro.progr.owlgame.data.db.entity.Plant
import pro.progr.owlgame.data.db.entity.Recipe
import pro.progr.owlgame.data.db.entity.RoomEntity
import pro.progr.owlgame.data.db.entity.Street
import pro.progr.owlgame.data.db.entity.Supply
import pro.progr.owlgame.data.db.entity.SupplyToRecipe
import java.util.UUID

@Database(entities = [
    Building::class,
    MapEntity::class,
    Animal::class,
    ExpeditionMedal::class,
    Street::class,
    Garden::class,
    GardenItem::class,
    Plant::class,
    Recipe::class,
    Furniture::class,
    Expedition::class,
    Enemy::class,
    RoomEntity::class,
    Supply::class,
    SupplyToRecipe::class,
    Location::class,
    LocationScene::class,
    Country::class,
    Outbox::class,
    AppMeta::class,
    PendingImageDownload::class],
    version = 2, exportSchema = false)
abstract class OwlGameDatabase : RoomDatabase() {

    abstract fun townWithDataDao(): MapWithDataDao

    abstract fun buildingsDao(): BuildingsDao

    abstract fun buildingWithAnimalDao(): BuildingWithAnimalDao

    abstract fun buildingWithDataDao(): BuildingWithDataDao

    abstract fun expeditionWithDataDao(): ExpeditionWithDataDao

    abstract fun mapDao(): MapDao

    abstract fun streetsDao(): StreetsDao

    abstract fun animalDao(): AnimalDao

    abstract fun gardensDao(): GardensDao

    abstract fun roomsDao(): RoomsDao

    abstract fun gardenItemsDao(): GardenItemsDao

    abstract fun plantsDao(): PlantsDao

    abstract fun furnitureDao(): FurnitureDao
    
    abstract fun expeditionDao(): ExpeditionDao
    
    abstract fun enemyDao(): EnemyDao

    abstract fun suppliesDao(): SuppliesDao

    abstract fun recipesDao(): RecipesDao

    abstract fun supplyToRecipesDao(): SupplyToRecipeDao
    abstract fun expeditionMedalDao(): ExpeditionMedalDao

    abstract fun locationDao(): LocationsDao

    abstract fun locationSceneDao(): LocationScenesDao

    abstract fun countriesDao(): CountriesDao

    abstract fun outboxDao(): OutboxDao

    abstract fun appMetaDao(): AppMetaDao

    abstract fun gameSyncDao(): GameSyncDao

    abstract fun pendingImageDownloadDao(): PendingImageDownloadDao

    companion object {

        private val SYNC_TABLES = listOf(
            "animals",
            "buildings",
            "countries",
            "enemies",
            "expeditions",
            "expedition_medals",
            "furniture",
            "gardens",
            "garden_items",
            "locations",
            "location_scenes",
            "maps",
            "plants",
            "recipes",
            "rooms",
            "streets",
            "supplies",
            "supply_to_recipe"
        )

        private fun createOutboxTriggers(db: SupportSQLiteDatabase) {
            SYNC_TABLES.forEach { table ->
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS trg_${table}_ins_outbox
                    AFTER INSERT ON `$table` BEGIN
                        INSERT INTO outbox(table_name, row_id)
                        VALUES('$table', NEW.id);
                    END;
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS trg_${table}_upd_outbox
                    AFTER UPDATE ON `$table` BEGIN
                        INSERT INTO outbox(table_name, row_id)
                        VALUES('$table', NEW.id);
                    END;
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `pending_image_downloads` (
                        `imageKey` TEXT NOT NULL,
                        `imageUrl` TEXT NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `lastError` TEXT,
                        `lastAttemptAtEpochMs` INTEGER,
                        PRIMARY KEY(`imageKey`)
                    )""".trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: OwlGameDatabase? = null

        fun getDatabase(context: Context): OwlGameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    OwlGameDatabase::class.java,
                    "owl_game_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL(
                                "INSERT OR IGNORE INTO app_meta(`key`, value) VALUES('$GAME_INSTANCE_ID_META_KEY', ?)",
                                arrayOf(UUID.randomUUID().toString())
                            )
                            db.execSQL(
                                "INSERT OR IGNORE INTO app_meta(`key`, value) VALUES('$INITIAL_RESTORE_COMPLETED_META_KEY', '0')"
                            )
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)

                            // Страховка на случай ручной правки/старой dev-базы.
                            db.execSQL(
                                "INSERT OR IGNORE INTO app_meta(`key`, value) VALUES('$GAME_INSTANCE_ID_META_KEY', ?)",
                                arrayOf(UUID.randomUUID().toString())
                            )
                            db.execSQL(
                                "INSERT OR IGNORE INTO app_meta(`key`, value) VALUES('$INITIAL_RESTORE_COMPLETED_META_KEY', '0')"
                            )

                            createOutboxTriggers(db)
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
