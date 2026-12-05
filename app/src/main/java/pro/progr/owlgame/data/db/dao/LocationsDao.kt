package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import pro.progr.owlgame.data.db.embedded.LocationWithScenes
import pro.progr.owlgame.data.db.entity.Location

@Dao
interface LocationsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(locations: List<Location>): List<Long>

    @Transaction
    @Query("SELECT * FROM locations WHERE mapId = :mapId AND deleted=0")
    fun getWithScenesByMapId(mapId: String): Flow<List<LocationWithScenes>>

    @Transaction
    @Query("SELECT * FROM locations WHERE mapId IS NULL AND deleted=0")
    fun getAvailableWithScenes(): Flow<List<LocationWithScenes>>

    @Query("""
        UPDATE locations 
        SET mapId = :mapId, x = :x, y = :y 
        WHERE id = :locationId AND deleted=0
    """)
    suspend fun placeLocationOnMap(
        locationId: String,
        mapId: String,
        x: Float,
        y: Float
    )

    @Query("UPDATE locations SET deleted=1 WHERE id=:id")
    suspend fun markDeleted(id: String)

    @Query("""
        UPDATE locations 
        SET x = :x, y = :y 
        WHERE id = :locationId AND deleted=0
    """)
    suspend fun updateLocationSlot(
        locationId: String,
        x: Float,
        y: Float
    )
}