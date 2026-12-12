package com.recipebook.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.recipebook.app.data.entity.RecipeEntity
import com.recipebook.app.data.entity.RecipeIngredientEntity
import com.recipebook.app.data.entity.RecipeWithIngredients
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Transaction
    @Query("SELECT * FROM recipes ORDER BY createdAt DESC")
    fun observeAllRecipesWithIngredients(): Flow<List<RecipeWithIngredients>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    fun observeRecipeById(recipeId: Long): Flow<RecipeWithIngredients?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(ingredients: List<RecipeIngredientEntity>)

    @Query("DELETE FROM recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun deleteIngredientsByRecipeId(recipeId: Long)

    @Query("DELETE FROM recipes WHERE id = :recipeId")
    suspend fun deleteRecipeById(recipeId: Long)

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int

    @Transaction
    suspend fun saveRecipeWithIngredients(
        recipe: RecipeEntity,
        ingredients: List<Pair<String, String>>
    ): Long {
        val recipeId = if (recipe.id == 0L) {
            insertRecipe(recipe)
        } else {
            updateRecipe(recipe)
            deleteIngredientsByRecipeId(recipe.id)
            recipe.id
        }
        val ingredientEntities = ingredients
            .filter { it.first.isNotBlank() }
            .map { (name, amount) ->
                RecipeIngredientEntity(
                    recipeId = recipeId,
                    name = name.trim(),
                    amount = amount.trim().ifEmpty { "适量" }
                )
            }
        if (ingredientEntities.isNotEmpty()) {
            insertIngredients(ingredientEntities)
        }
        return recipeId
    }
}
