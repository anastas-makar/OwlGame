package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pro.progr.owlgame.data.db.model.AnimalStatus
import pro.progr.owlgame.data.db.entity.Animal

@Dao
interface AnimalDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(animal: Animal): Long
    @Query("SELECT COUNT(*) FROM animals WHERE status='SEARCHING'")
    fun countSearching(): Long

    @Query("SELECT * FROM animals WHERE status='SEARCHING' LIMIT 1")
    fun getSearchingAnimal(): Animal?

    @Query("SELECT * FROM animals WHERE status='SEARCHING' LIMIT 1")
    fun observeSearchingAnimal(): Flow<Animal?>

    @Query("UPDATE animals SET status='PET' WHERE id=:animalId")
    fun setPet(animalId: String)

    @Query("UPDATE animals SET status='GONE' WHERE id=:animalId")
    fun setGone(animalId: String)

    @Query("UPDATE animals SET name=:name WHERE id=:animalId")
    fun updateAnimalName(name: String, animalId: String)

    @Query("SELECT * FROM animals WHERE id=:id")
    fun getById(id: String): Flow<Animal?>

    @Query("SELECT * FROM animals WHERE id=:id")
    fun getAnimalById(id: String): Animal?

    @Query("SELECT * FROM animals WHERE status = :status")
    fun getAnimalsByStatus(status: AnimalStatus): Flow<List<Animal>>

    @Query("SELECT * FROM animals WHERE status = :status")
    suspend fun getAnimalsByStatusOnce(status: AnimalStatus): List<Animal>

    @Query("""
        UPDATE animals
        SET status = :newStatus
        WHERE id = :animalId AND status = :expectedOldStatus
    """)
    suspend fun updateStatusIfCurrent(
        animalId: String,
        newStatus: AnimalStatus,
        expectedOldStatus: AnimalStatus
    ): Int

    @Query(
        """
    UPDATE animals
    SET status = :newStatus,
        statusExpiresAt = :statusExpiresAt
    WHERE id = :animalId AND status = :expectedOldStatus
"""
    )
    suspend fun updateStatusWithUntilIfCurrent(
        animalId: String,
        newStatus: AnimalStatus,
        expectedOldStatus: AnimalStatus,
        statusExpiresAt: Long?
    ): Int

    @Query("""
    UPDATE animals
    SET status = :newStatus,
        statusExpiresAt = NULL
    WHERE status = :oldStatus
      AND statusExpiresAt IS NOT NULL
      AND statusExpiresAt <= :now
""")
    suspend fun releaseExpiredFugitives(
        oldStatus: AnimalStatus = AnimalStatus.FUGITIVE,
        newStatus: AnimalStatus = AnimalStatus.PET,
        now: Long
    ): Int

    @Query(
        """
    SELECT DISTINCT animals.*
    FROM animals
    INNER JOIN buildings
        ON buildings.animalId = animals.id
    INNER JOIN maps
        ON maps.id = buildings.mapId
    WHERE maps.countryId = :countryId
      AND maps.type = 'TOWN'
      AND buildings.type = 'FORTRESS'
      AND buildings.deleted = 0
      AND animals.status IN ('PET', 'EXPEDITION', 'FUGITIVE')
    ORDER BY animals.name
    """
    )
    fun observeRulerCandidates(countryId: String): Flow<List<Animal>>
}
