package com.example.data.model

import androidx.annotation.DrawableRes

enum class CuisineCategory(val label: String) {
    ALTA_COCINA("Alta cocina"),
    ANTOJITOS("Antojitos y tacos"),
    MERCADOS("Mercados y fondas"),
    EXOTICA("Sabores exóticos"),
    MARISCOS("Mariscos y costa"),
    FUSION("Fusión y vinos"),
    CAFE_PAN("Café y panadería"),
}

enum class DiningOccasion(val label: String) {
    ANTOJO("Ruta de antojos"),
    CITA("Cita especial"),
    AMIGOS("Con amigos"),
    MERCADO("Explorar mercado"),
    EXOTICO("Probar algo exótico"),
    SOBREMESA("Sobremesa y café"),
}

enum class CulinaryZone(val label: String, val city: String) {
    ZONA_ROMANTICA("Zona Romántica", "Puerto Vallarta, Jal."),
    CENTRO_MALECON("Centro y Malecón", "Puerto Vallarta, Jal."),
    VERSALLES("Versalles", "Puerto Vallarta, Jal."),
    ZONA_HOTELERA("Zona Hotelera", "Puerto Vallarta, Jal."),
    MARINA_VALLARTA("Marina Vallarta", "Puerto Vallarta, Jal."),
    EL_PITILLAL("El Pitillal", "Puerto Vallarta, Jal."),
    COSTA_SUR("Mismaloya y Boca", "Sur de Vallarta, Jal."),
}

enum class PriceTier(val symbol: String, val label: String, val rank: Int) {
    ECONOMICO("$", "Económico ($120–$260)", 1),
    MODERADO("$$", "Moderado ($300–$620)", 2),
    ESPECIAL("$$$", "Especial ($750+)", 3),
}

enum class SavedListType {
    NONE,
    FAVORITE,
    WANT_TO_TRY,
    VISITED,
}

enum class SortOption(val label: String) {
    RECOMMENDED("Recomendados"),
    RATING("Mejor calificación"),
    DISTANCE("Más cercanos"),
    PRICE("Menor precio"),
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AppLanguage(val code: String, val badgeLabel: String) {
    ES("es", "ES"),
    EN("en", "EN"),
}

data class SignatureDish(
    val name: String,
    val description: String,
    val priceMxn: String,
)

data class Restaurant(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: CuisineCategory,
    val zone: CulinaryZone,
    val addressReference: String,
    val avgTicketMxn: String,
    val priceTier: PriceTier,
    val rating: Double,
    val reviewCount: Int,
    val distanceMeters: Int,
    val isOpenNow: Boolean,
    val hoursLabel: String,
    @DrawableRes val imageRes: Int,
    val occasions: List<DiningOccasion>,
    val keyIngredients: List<String>,
    val editorialReview: String,
    val signatureDishes: List<SignatureDish>,
    val hasTerrace: Boolean = false,
    val hasVeganOptions: Boolean = false,
    val hasGlutenFreeOptions: Boolean = false,
    val isExotic: Boolean = false,
    val hasCocktailsOrMezcal: Boolean = false,
    val isFeaturedToday: Boolean = false,
    val mapQuery: String,
)

data class SavedEntry(
    val restaurantId: String,
    val listType: SavedListType = SavedListType.NONE,
    val personalRating: Int = 0,
    val personalNote: String = "",
    val updatedAt: Long = 0L,
)

data class ScoredRestaurant(
    val restaurant: Restaurant,
    val matchScore: Int,
    val savedEntry: SavedEntry,
    val matchReason: String,
)

data class UserPreferencesState(
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val preferVegan: Boolean = false,
    val preferGlutenFree: Boolean = false,
    val preferExotic: Boolean = false,
    val defaultMaxPriceRank: Int = 3,
)
