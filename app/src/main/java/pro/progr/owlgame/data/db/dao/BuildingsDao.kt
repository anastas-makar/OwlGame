package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pro.progr.owlgame.data.db.entity.Building

@Dao
public interface BuildingsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(buildings: List<Building>): List<Long>

    @Query("UPDATE buildings SET mapId=:mapId," +
            "x=:x, y=:y WHERE id=:buildingId AND deleted=0")
    fun setToMap(buildingId: String, mapId: String, x: Float, y: Float): Int


    @Query("UPDATE buildings SET x=:x, y=:y WHERE id=:buildingId AND deleted=0")
    fun updateOnMap(buildingId: String, x: Float, y: Float): Int

    @Query("UPDATE buildings SET animalId=:animalId WHERE id=:buildingId AND deleted=0")
    fun updateAnimalId(buildingId: String, animalId: String): Int

    @Query("SELECT * FROM buildings WHERE mapId IS NULL AND deleted=0")
    fun getAvailable() : Flow<List<Building>>


    @Query("SELECT COUNT(*) FROM buildings WHERE animalId IS NULL AND mapId IS NOT NULL AND deleted=0")
    fun countUninhabited() : Long

    @Query("UPDATE buildings SET deleted=1 WHERE id=:id")
    suspend fun markDeleted(id: String)

    @Query("UPDATE buildings SET streetId = NULL WHERE streetId = :streetId")
    suspend fun clearStreetForBuildings(streetId: String)

    @Query("UPDATE buildings SET streetId = :streetId WHERE id = :buildingId")
    suspend fun updateStreetId(buildingId: String, streetId: String?)
}
