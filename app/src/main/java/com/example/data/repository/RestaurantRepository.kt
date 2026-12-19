package com.example.data.repository

import com.example.data.catalog.RestaurantCatalog
import com.example.data.local.RecorridoDao
import com.example.data.local.SavedRestaurantEntity
import com.example.data.local.TriedBlogDishEntity
import com.example.data.local.UserPrefsEntity
import com.example.data.model.DiningOccasion
import com.example.data.model.Restaurant
import com.example.data.model.SavedEntry
import com.example.data.model.SavedListType
import com.example.data.model.ScoredRestaurant
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferencesState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.min

class RestaurantRepository(private val dao: RecorridoDao) {

    val catalog: List<Restaurant> = RestaurantCatalog.all

    val savedEntries: Flow<Map<String, SavedEntry>> = dao.observeSavedRestaurants().map { rows ->
        rows.associate { row ->
            val type = runCatching { SavedListType.valueOf(row.listType) }
                .getOrDefault(SavedListType.NONE)
            row.restaurantId to SavedEntry(
                restaurantId = row.restaurantId,
                listType = type,
                personalRating = row.personalRating,
                personalNote = row.personalNote,
                updatedAt = row.updatedAt,
            )
        }
    }

    val userPreferences: Flow<UserPreferencesState> = dao.observePreferences().map { row ->
        if (row == null) {
            UserPreferencesState()
        } else {
            val theme = runCatching { ThemePreference.valueOf(row.themePreference) }
                .getOrDefault(ThemePreference.SYSTEM)
            UserPreferencesState(
                themePreference = theme,
                preferVegan = row.preferVegan,
                preferGlutenFree = row.preferGlutenFree,
                preferExotic = row.preferExotic,
                defaultMaxPriceRank = row.defaultMaxPriceRank.coerceIn(1, 3),
            )
        }
    }

    val triedBlogDishIds: Flow<Set<String>> = dao.observeTriedBlogDishIds().map { it.toSet() }

    suspend fun toggleBlogDishTried(dishId: String, currentlyTried: Boolean) {
        if (currentlyTried) {
            dao.unmarkBlogDishTried(dishId)
        } else {
            dao.markBlogDishTried(TriedBlogDishEntity(dishId = dishId, triedAt = System.currentTimeMillis()))
        }
    }

    suspend fun setListType(restaurantId: String, current: SavedEntry, targetType: SavedListType) {
        val hasNote = current.personalNote.isNotBlank() || current.personalRating > 0
        if (targetType == SavedListType.NONE && !hasNote) {
            dao.deleteSavedRestaurant(restaurantId)
        } else {
            dao.upsertSavedRestaurant(
                SavedRestaurantEntity(
                    restaurantId = restaurantId,
                    listType = targetType.name,
                    personalRating = current.personalRating,
                    personalNote = current.personalNote,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun saveNote(restaurantId: String, current: SavedEntry, rating: Int, note: String) {
        val trimmed = note.trim()
        val effectiveType = if (current.listType == SavedListType.NONE && (trimmed.isNotEmpty() || rating > 0)) {
            SavedListType.VISITED
        } else {
            current.listType
        }
        if (effectiveType == SavedListType.NONE && trimmed.isEmpty() && rating == 0) {
            dao.deleteSavedRestaurant(restaurantId)
        } else {
            dao.upsertSavedRestaurant(
                SavedRestaurantEntity(
                    restaurantId = restaurantId,
                    listType = effectiveType.name,
                    personalRating = rating.coerceIn(0, 5),
                    personalNote = trimmed,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun updatePreferences(prefs: UserPreferencesState) {
        dao.upsertPreferences(
            UserPrefsEntity(
                id = 1,
                themePreference = prefs.themePreference.name,
                preferVegan = prefs.preferVegan,
                preferGlutenFree = prefs.preferGlutenFree,
                preferExotic = prefs.preferExotic,
                defaultMaxPriceRank = prefs.defaultMaxPriceRank.coerceIn(1, 3),
            ),
        )
    }

    fun scoreRestaurant(
        restaurant: Restaurant,
        savedMap: Map<String, SavedEntry>,
        prefs: UserPreferencesState,
        selectedOccasion: DiningOccasion? = null,
    ): ScoredRestaurant {
        val savedEntry = savedMap[restaurant.id] ?: SavedEntry(restaurant.id)

        // Start from restaurant quality
        var score = ((restaurant.rating - 4.0) * 38.0).toInt() + 48

        val likedCategories = savedMap.values
            .filter { it.listType == SavedListType.FAVORITE || it.personalRating >= 4 }
            .mapNotNull { RestaurantCatalog.byId(it.restaurantId)?.category }
            .toSet()

        val reasons = mutableListOf<String>()

        if (restaurant.category in likedCategories) {
            score += 9
            reasons += "Afinidad con tus favoritos"
        }
        if (selectedOccasion != null && selectedOccasion in restaurant.occasions) {
            score += 12
            reasons += "Ideal para ${selectedOccasion.label.lowercase()}"
        }
        if (prefs.preferVegan && restaurant.hasVeganOptions) {
            score += 8
            reasons += "Opciones veganas"
        }
        if (prefs.preferGlutenFree && restaurant.hasGlutenFreeOptions) {
            score += 6
            reasons += "Sin gluten"
        }
        if (prefs.preferExotic && restaurant.isExotic) {
            score += 10
            reasons += "Ingredientes tradicionales exóticos"
        }
        if (restaurant.priceTier.rank <= prefs.defaultMaxPriceRank) {
            score += 5
        } else {
            score -= 6
        }
        if (restaurant.isOpenNow) {
            score += 4
        }
        if (restaurant.distanceMeters < 1000) {
            score += 4
            reasons += "Muy cerca de tu zona"
        }

        val clamped = score.coerceIn(72, 99)
        val reason = if (reasons.isNotEmpty()) {
            reasons.take(2).joinToString(" · ")
        } else {
            "${restaurant.category.label} · ${restaurant.priceTier.symbol} · ${restaurant.zone.label}"
        }

        return ScoredRestaurant(
            restaurant = restaurant,
            matchScore = min(99, clamped),
            savedEntry = savedEntry,
            matchReason = reason,
        )
    }
}
