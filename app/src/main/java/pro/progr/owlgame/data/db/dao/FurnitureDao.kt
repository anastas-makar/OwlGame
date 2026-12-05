package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pro.progr.owlgame.data.db.entity.Furniture

@Dao
public interface FurnitureDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(furniture: List<Furniture>): List<Long>

    @Query("UPDATE furniture SET roomId=:roomId " +
            " WHERE id=:itemId AND deleted=0")
    fun setToRoom(itemId: String, roomId: String): Int

    @Query("UPDATE furniture SET x=:x, y=:y WHERE id=:itemId AND deleted=0")
    fun updatePosition(itemId: String, x: Float, y: Float): Int

    @Query("SELECT * FROM furniture WHERE roomId IS NULL AND deleted=0")
    fun getAvailable() : Flow<List<Furniture>>

    @Query("SELECT * FROM furniture WHERE roomId=:roomId AND deleted=0")
    fun observeByRoomId(roomId : String) : Flow<List<Furniture>>

    @Query("UPDATE furniture SET deleted=1 WHERE id=:id")
    suspend fun markDeleted(id: String)

    @Query("UPDATE furniture SET roomId = NULL, price = 0, x = 0, y = 0 WHERE id = :itemId AND deleted=0")
    fun removeFromRoom(itemId: String): Int
}
