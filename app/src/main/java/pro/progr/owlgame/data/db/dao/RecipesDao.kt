package pro.progr.owlgame.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import pro.progr.owlgame.data.db.entity.Recipe

@Dao
interface RecipesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(recipes: List<Recipe>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recipe: Recipe)

    @Query("SELECT * FROM recipes WHERE id = :recipeId AND deleted=0")
    fun getById(recipeId: String): Flow<Recipe?>

    @Query("SELECT * FROM recipes WHERE id = :recipeId AND deleted=0 LIMIT 1")
    suspend fun getRecipeById(recipeId: String): Recipe?

    @Query("SELECT * FROM recipes WHERE id = :recipeId LIMIT 1")
    suspend fun getRecipeIncludingDeleted(recipeId: String): Recipe?

    @Query("UPDATE recipes SET deleted=1 WHERE id=:id")
    suspend fun markDeleted(id: String)

    @Query("SELECT * FROM recipes WHERE deleted=0")
    fun observeAll(): Flow<List<Recipe>>
}
