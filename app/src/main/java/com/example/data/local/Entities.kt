package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_restaurants")
data class SavedRestaurantEntity(
    @PrimaryKey val restaurantId: String,
    val listType: String,
    val personalRating: Int,
    val personalNote: String,
    val updatedAt: Long,
)

@Entity(tableName = "user_preferences")
data class UserPrefsEntity(
    @PrimaryKey val id: Int = 1,
    val themePreference: String,
    val preferVegan: Boolean,
    val preferGlutenFree: Boolean,
    val preferExotic: Boolean,
    val defaultMaxPriceRank: Int,
)

@Entity(tableName = "tried_blog_dishes")
data class TriedBlogDishEntity(
    @PrimaryKey val dishId: String,
    val triedAt: Long,
)
