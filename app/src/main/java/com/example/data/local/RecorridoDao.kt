package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecorridoDao {
    @Query("SELECT * FROM saved_restaurants ORDER BY updatedAt DESC")
    fun observeSavedRestaurants(): Flow<List<SavedRestaurantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedRestaurant(entity: SavedRestaurantEntity)

    @Query("DELETE FROM saved_restaurants WHERE restaurantId = :restaurantId")
    suspend fun deleteSavedRestaurant(restaurantId: String)

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun observePreferences(): Flow<UserPrefsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: UserPrefsEntity)

    @Query("SELECT dishId FROM tried_blog_dishes")
    fun observeTriedBlogDishIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markBlogDishTried(entity: TriedBlogDishEntity)

    @Query("DELETE FROM tried_blog_dishes WHERE dishId = :dishId")
    suspend fun unmarkBlogDishTried(dishId: String)
}
