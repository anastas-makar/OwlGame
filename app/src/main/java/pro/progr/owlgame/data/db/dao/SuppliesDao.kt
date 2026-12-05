package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pro.progr.owlgame.data.db.entity.Supply

@Dao
interface SuppliesDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(supplies: List<Supply>) : List<Long>

    @Query("""
        UPDATE supplies
        SET amount = amount + :amount,
            deleted = CASE WHEN :amount > 0 THEN 0 ELSE deleted END
        WHERE id = :supplyId AND (:amount > 0 OR deleted=0)
    """)
    suspend fun updateAmount(supplyId : String, amount : Int)

    @Query("SELECT * FROM supplies WHERE id=:supplyId AND deleted=0")
    fun getById(supplyId : String) : Flow<Supply?>

    @Query("SELECT * FROM supplies WHERE id IN (:ids) AND deleted=0")
    suspend fun getByIds(ids: List<String>): List<Supply>

    @Query("SELECT * FROM supplies WHERE deleted=0")
    fun observeAll(): Flow<List<Supply>>

    @Query("SELECT * FROM supplies WHERE amount > 0 AND deleted=0")
    fun observeAllAvailable(): Flow<List<Supply>>

    @Query("UPDATE supplies SET deleted=1 WHERE id=:id")
    suspend fun markDeleted(id: String)

    @Query("""
        UPDATE supplies
        SET amount = amount - :amount
        WHERE id = :supplyId AND amount >= :amount AND deleted=0
    """)
    suspend fun consume(supplyId: String, amount: Int): Int
}
