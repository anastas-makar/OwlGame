package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pro.progr.owlgame.data.db.entity.GardenItem
import pro.progr.owlgame.data.db.model.GardenType

@Dao
public interface GardenItemsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(gardenItems: List<GardenItem>): List<Long>

    @Query("UPDATE garden_items SET gardenId=:gardenId " +
            " WHERE id=:itemId AND deleted=0")
    fun setToGarden(itemId: String, gardenId: String): Int

    @Query("UPDATE garden_items SET x=:x, y=:y WHERE id=:itemId AND deleted=0")
    fun updatePosition(itemId: String, x: Float, y: Float): Int

    @Query("SELECT * FROM garden_items WHERE gardenId IS NULL AND gardenType = :gardenType AND deleted=0")
    fun getAvailable(gardenType: GardenType) : Flow<List<GardenItem>>

    @Query("SELECT * FROM garden_items WHERE gardenId=:gardenId AND deleted=0")
    fun observeByGardenId(gardenId : String) : Flow<List<GardenItem>>

    @Query("""
        UPDATE garden_items
        SET readiness =
          CASE
            WHEN readiness + :delta >= 1.0 THEN 1.0
            WHEN readiness + :delta <= 0.0 THEN 0.0
            ELSE readiness + :delta
          END
        WHERE readiness < 1.0
          AND gardenId IS NOT NULL AND deleted=0
        """)
    suspend fun addReadinessToAllPlanted(delta: Float): Int

    @Query("UPDATE garden_items SET deleted=1 WHERE id=:id")
    suspend fun markDeleted(id: String)

    @Query("UPDATE garden_items SET readiness=0.0 WHERE id = :itemId AND deleted=0")
    suspend fun flushReadinessForItem(itemId: String)
}