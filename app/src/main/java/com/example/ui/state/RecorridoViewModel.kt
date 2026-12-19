package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LanguageStore
import com.example.data.model.AppLanguage
import com.example.data.model.CuisineCategory
import com.example.data.model.CulinaryZone
import com.example.data.model.DiningOccasion
import com.example.data.model.PriceTier
import com.example.data.model.SavedEntry
import com.example.data.model.SavedListType
import com.example.data.model.ScoredRestaurant
import com.example.data.model.SortOption
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferencesState
import com.example.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppTab {
    EXPLORE,
    MATCHER,
    BLOG,
    SAVED,
    REWARDS,
}

data class FilterState(
    val searchQuery: String = "",
    val selectedCategory: CuisineCategory? = null,
    val selectedOccasion: DiningOccasion? = null,
    val selectedZone: CulinaryZone? = null,
    val selectedPriceTier: PriceTier? = null,
    val openNowOnly: Boolean = false,
    val terraceOnly: Boolean = false,
    val veganOnly: Boolean = false,
    val exoticOnly: Boolean = false,
    val glutenFreeOnly: Boolean = false,
    val sortOption: SortOption = SortOption.RECOMMENDED,
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedCategory != null ||
            selectedOccasion != null ||
            selectedZone != null ||
            selectedPriceTier != null ||
            openNowOnly ||
            terraceOnly ||
            veganOnly ||
            exoticOnly ||
            glutenFreeOnly
}

data class MatcherState(
    val occasion: DiningOccasion? = null,
    val maxPrice: PriceTier? = null,
    val category: CuisineCategory? = null,
    val resultIndex: Int = 0,
    val hasRevealed: Boolean = false,
    val revealPulse: Int = 0,
)

data class RecorridoUiState(
    val currentTab: AppTab = AppTab.EXPLORE,
    val selectedRestaurantId: String? = null,
    val showPreferences: Boolean = false,
    val savedTab: SavedListType = SavedListType.FAVORITE,
    val filters: FilterState = FilterState(),
    val matcher: MatcherState = MatcherState(),
    val preferences: UserPreferencesState = UserPreferencesState(),
    val allScored: List<ScoredRestaurant> = emptyList(),
    val filteredResults: List<ScoredRestaurant> = emptyList(),
    val homeRecommendations: List<ScoredRestaurant> = emptyList(),
    val featuredRestaurant: ScoredRestaurant? = null,
    val matcherCandidates: List<ScoredRestaurant> = emptyList(),
    val matcherPick: ScoredRestaurant? = null,
    val favoriteItems: List<ScoredRestaurant> = emptyList(),
    val wantToTryItems: List<ScoredRestaurant> = emptyList(),
    val visitedItems: List<ScoredRestaurant> = emptyList(),
    val visitedZoneCount: Int = 0,
    val visitedZones: Set<CulinaryZone> = emptySet(),
    val totalZoneCount: Int = CulinaryZone.entries.size,
    val triedBlogDishIds: Set<String> = emptySet(),
    val language: AppLanguage = AppLanguage.ES,
    val showTours: Boolean = false,
    val showMercados: Boolean = false,
    val showExperiencias: Boolean = false,
)

private data class NavState(
    val currentTab: AppTab = AppTab.EXPLORE,
    val selectedRestaurantId: String? = null,
    val showPreferences: Boolean = false,
    val showTours: Boolean = false,
    val showMercados: Boolean = false,
    val showExperiencias: Boolean = false,
    val savedTab: SavedListType = SavedListType.FAVORITE,
)

class RecorridoViewModel(
    private val repository: RestaurantRepository,
    private val languageStore: LanguageStore,
) : ViewModel() {

    private val navState = MutableStateFlow(NavState())
    private val filterState = MutableStateFlow(FilterState())
    private val matcherState = MutableStateFlow(MatcherState())
    private val homeSeed = MutableStateFlow(Random.nextInt())

    private val filterAndMatcher = combine(filterState, matcherState) { f, m -> f to m }
    private val repoData = combine(
        repository.savedEntries,
        repository.userPreferences,
        repository.triedBlogDishIds,
    ) { saved, prefs, tried -> Triple(saved, prefs, tried) }
    private val langAndSeed = combine(languageStore.language, homeSeed) { lang, seed -> lang to seed }

    val uiState: StateFlow<RecorridoUiState> = combine(
        navState,
        filterAndMatcher,
        repoData,
        langAndSeed,
    ) { nav, fm, rd, ls ->
        val (filters, matcher) = fm
        val (savedMap, prefs, triedBlogDishes) = rd
        val (language, seed) = ls
        val allScored = repository.catalog.map { restaurant ->
            repository.scoreRestaurant(
                restaurant = restaurant,
                savedMap = savedMap,
                prefs = prefs,
                selectedOccasion = filters.selectedOccasion,
                language = language,
            )
        }

        val query = filters.searchQuery.trim().lowercase()
        val filtered = allScored.filter { scored ->
            val r = scored.restaurant
            val matchesQuery = query.isEmpty() ||
                r.name.lowercase().contains(query) ||
                r.subtitle.lowercase().contains(query) ||
                r.zone.label.lowercase().contains(query) ||
                r.zone.city.lowercase().contains(query) ||
                r.category.label.lowercase().contains(query) ||
                r.keyIngredients.any { it.lowercase().contains(query) } ||
                r.signatureDishes.any { it.name.lowercase().contains(query) }

            val matchesCategory = filters.selectedCategory == null || r.category == filters.selectedCategory
            val matchesOccasion = filters.selectedOccasion == null || filters.selectedOccasion in r.occasions
            val matchesZone = filters.selectedZone == null || r.zone == filters.selectedZone
            val matchesPrice = filters.selectedPriceTier == null || r.priceTier == filters.selectedPriceTier
            val matchesOpen = !filters.openNowOnly || r.isOpenNow
            val matchesTerrace = !filters.terraceOnly || r.hasTerrace
            val matchesVegan = !filters.veganOnly || r.hasVeganOptions
            val matchesExotic = !filters.exoticOnly || r.isExotic
            val matchesGlutenFree = !filters.glutenFreeOnly || r.hasGlutenFreeOptions

            matchesQuery && matchesCategory && matchesOccasion && matchesZone &&
                matchesPrice && matchesOpen && matchesTerrace && matchesVegan &&
                matchesExotic && matchesGlutenFree
        }

        val sorted = when (filters.sortOption) {
            SortOption.RECOMMENDED -> filtered.sortedWith(
                compareByDescending<ScoredRestaurant> { it.matchScore }
                    .thenByDescending { it.restaurant.rating },
            )
            SortOption.RATING -> filtered.sortedWith(
                compareByDescending<ScoredRestaurant> { it.restaurant.rating }
                    .thenByDescending { it.restaurant.reviewCount },
            )
            SortOption.DISTANCE -> filtered.sortedBy { it.restaurant.distanceMeters }
            SortOption.PRICE -> filtered.sortedWith(
                compareBy<ScoredRestaurant> { it.restaurant.priceTier.rank }
                    .thenByDescending { it.restaurant.rating },
            )
        }

        val featured = allScored.firstOrNull { it.restaurant.isFeaturedToday }
            ?: allScored.maxByOrNull { it.matchScore }

        val matcherCandidates = repository.catalog
            .filter { r ->
                val occOk = matcher.occasion == null || matcher.occasion in r.occasions
                val priceOk = matcher.maxPrice == null || r.priceTier.rank <= matcher.maxPrice.rank
                val catOk = matcher.category == null || r.category == matcher.category
                occOk && priceOk && catOk
            }
            .map { r ->
                repository.scoreRestaurant(
                    restaurant = r,
                    savedMap = savedMap,
                    prefs = prefs,
                    selectedOccasion = matcher.occasion,
                    language = language,
                )
            }
            .sortedWith(
                compareByDescending<ScoredRestaurant> { it.matchScore }
                    .thenByDescending { it.restaurant.rating },
            )

        val matcherPick = if (matcher.hasRevealed && matcherCandidates.isNotEmpty()) {
            matcherCandidates[matcher.resultIndex % matcherCandidates.size]
        } else {
            null
        }

        val favorites = allScored
            .filter { it.savedEntry.listType == SavedListType.FAVORITE }
            .sortedByDescending { it.savedEntry.updatedAt }
        val wantToTry = allScored
            .filter { it.savedEntry.listType == SavedListType.WANT_TO_TRY }
            .sortedByDescending { it.savedEntry.updatedAt }
        val visited = allScored
            .filter { it.savedEntry.listType == SavedListType.VISITED }
            .sortedByDescending { it.savedEntry.updatedAt }

        val visitedZonesSet = visited.map { it.restaurant.zone }.toSet()
        val visitedZones = visitedZonesSet.size

        val featuredId = featured?.restaurant?.id
        val homeRecommendations = allScored
            .filter { it.restaurant.id != featuredId }
            .shuffled(Random(seed))
            .take(HOME_SAMPLE_SIZE)

        RecorridoUiState(
            currentTab = nav.currentTab,
            selectedRestaurantId = nav.selectedRestaurantId,
            showPreferences = nav.showPreferences,
            savedTab = nav.savedTab,
            filters = filters,
            matcher = matcher,
            preferences = prefs,
            allScored = allScored,
            filteredResults = sorted,
            homeRecommendations = homeRecommendations,
            featuredRestaurant = featured,
            matcherCandidates = matcherCandidates,
            matcherPick = matcherPick,
            favoriteItems = favorites,
            wantToTryItems = wantToTry,
            visitedItems = visited,
            visitedZoneCount = visitedZones,
            visitedZones = visitedZonesSet,
            triedBlogDishIds = triedBlogDishes,
            language = language,
            showTours = nav.showTours,
            showMercados = nav.showMercados,
            showExperiencias = nav.showExperiencias,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RecorridoUiState(),
    )

    fun selectTab(tab: AppTab) {
        navState.update {
            it.copy(
                currentTab = tab,
                selectedRestaurantId = null,
                showTours = false,
                showMercados = false,
                showExperiencias = false,
            )
        }
    }

    fun openRestaurant(restaurantId: String) {
        navState.update { it.copy(selectedRestaurantId = restaurantId, showTours = false) }
    }

    fun closeRestaurant() {
        navState.update { it.copy(selectedRestaurantId = null) }
    }

    fun openTours() {
        navState.update {
            it.copy(showTours = true, showMercados = false, showExperiencias = false, selectedRestaurantId = null)
        }
    }

    fun closeTours() {
        navState.update { it.copy(showTours = false) }
    }

    fun openMercados() {
        navState.update {
            it.copy(showMercados = true, showTours = false, showExperiencias = false, selectedRestaurantId = null)
        }
    }

    fun closeMercados() {
        navState.update { it.copy(showMercados = false) }
    }

    fun openExperiencias() {
        navState.update {
            it.copy(showExperiencias = true, showTours = false, showMercados = false, selectedRestaurantId = null)
        }
    }

    fun closeExperiencias() {
        navState.update { it.copy(showExperiencias = false) }
    }

    fun exploreZone(zone: CulinaryZone) {
        filterState.value = FilterState(selectedZone = zone)
        navState.update {
            it.copy(
                currentTab = AppTab.EXPLORE,
                selectedRestaurantId = null,
                showTours = false,
                showMercados = false,
                showExperiencias = false,
            )
        }
    }

    fun exploreExperience(zone: CulinaryZone, category: CuisineCategory?) {
        filterState.value = FilterState(selectedZone = zone, selectedCategory = category)
        navState.update {
            it.copy(
                currentTab = AppTab.EXPLORE,
                selectedRestaurantId = null,
                showTours = false,
                showMercados = false,
                showExperiencias = false,
            )
        }
    }

    fun setPreferencesVisible(visible: Boolean) {
        navState.update { it.copy(showPreferences = visible) }
    }

    fun selectSavedTab(type: SavedListType) {
        navState.update { it.copy(savedTab = type) }
    }

    fun updateSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun toggleCategory(category: CuisineCategory?) {
        filterState.update {
            it.copy(selectedCategory = if (it.selectedCategory == category) null else category)
        }
    }

    fun toggleOccasion(occasion: DiningOccasion) {
        filterState.update {
            it.copy(selectedOccasion = if (it.selectedOccasion == occasion) null else occasion)
        }
    }

    fun toggleZone(zone: CulinaryZone?) {
        filterState.update {
            it.copy(selectedZone = if (it.selectedZone == zone) null else zone)
        }
    }

    fun togglePriceTier(tier: PriceTier) {
        filterState.update {
            it.copy(selectedPriceTier = if (it.selectedPriceTier == tier) null else tier)
        }
    }

    fun toggleOpenNow() = filterState.update { it.copy(openNowOnly = !it.openNowOnly) }
    fun toggleTerrace() = filterState.update { it.copy(terraceOnly = !it.terraceOnly) }
    fun toggleVegan() = filterState.update { it.copy(veganOnly = !it.veganOnly) }
    fun toggleExotic() = filterState.update { it.copy(exoticOnly = !it.exoticOnly) }
    fun toggleGlutenFree() = filterState.update { it.copy(glutenFreeOnly = !it.glutenFreeOnly) }
    fun setSortOption(option: SortOption) = filterState.update { it.copy(sortOption = option) }

    fun clearFilters() {
        filterState.value = FilterState()
    }

    fun shuffleHomeRecommendations() {
        homeSeed.value = Random.nextInt()
    }

    fun surpriseMe() {
        val pool = uiState.value.allScored.ifEmpty { return }
        val openPool = pool.filter { it.restaurant.isOpenNow }.ifEmpty { pool }
        val pick = openPool.random()
        navState.update { it.copy(selectedRestaurantId = pick.restaurant.id) }
    }

    // Matcher controls
    fun setMatcherOccasion(occasion: DiningOccasion?) {
        matcherState.update {
            it.copy(
                occasion = if (it.occasion == occasion) null else occasion,
                resultIndex = 0,
                hasRevealed = false,
            )
        }
    }

    fun setMatcherBudget(priceTier: PriceTier?) {
        matcherState.update {
            it.copy(
                maxPrice = if (it.maxPrice == priceTier) null else priceTier,
                resultIndex = 0,
                hasRevealed = false,
            )
        }
    }

    fun setMatcherCategory(category: CuisineCategory?) {
        matcherState.update {
            it.copy(
                category = if (it.category == category) null else category,
                resultIndex = 0,
                hasRevealed = false,
            )
        }
    }

    fun revealMatcherPick() {
        matcherState.update {
            it.copy(
                hasRevealed = true,
                resultIndex = 0,
                revealPulse = it.revealPulse + 1,
            )
        }
    }

    fun nextMatcherPick() {
        val size = uiState.value.matcherCandidates.size
        if (size == 0) return
        matcherState.update {
            it.copy(
                hasRevealed = true,
                resultIndex = (it.resultIndex + 1) % size,
                revealPulse = it.revealPulse + 1,
            )
        }
    }

    // Persistence actions
    fun toggleFavorite(scored: ScoredRestaurant) {
        val target = if (scored.savedEntry.listType == SavedListType.FAVORITE) {
            SavedListType.NONE
        } else {
            SavedListType.FAVORITE
        }
        setListType(scored.restaurant.id, scored.savedEntry, target)
    }

    fun setListType(restaurantId: String, current: SavedEntry, target: SavedListType) {
        viewModelScope.launch {
            repository.setListType(restaurantId, current, target)
        }
    }

    fun savePersonalNote(restaurantId: String, current: SavedEntry, rating: Int, note: String) {
        viewModelScope.launch {
            repository.saveNote(restaurantId, current, rating, note)
        }
    }

    fun updateTheme(theme: ThemePreference) {
        val current = uiState.value.preferences
        viewModelScope.launch {
            repository.updatePreferences(current.copy(themePreference = theme))
        }
    }

    fun togglePrefVegan() {
        val current = uiState.value.preferences
        viewModelScope.launch {
            repository.updatePreferences(current.copy(preferVegan = !current.preferVegan))
        }
    }

    fun togglePrefGlutenFree() {
        val current = uiState.value.preferences
        viewModelScope.launch {
            repository.updatePreferences(current.copy(preferGlutenFree = !current.preferGlutenFree))
        }
    }

    fun togglePrefExotic() {
        val current = uiState.value.preferences
        viewModelScope.launch {
            repository.updatePreferences(current.copy(preferExotic = !current.preferExotic))
        }
    }

    fun updateDefaultMaxPrice(maxRank: Int) {
        val current = uiState.value.preferences
        viewModelScope.launch {
            repository.updatePreferences(current.copy(defaultMaxPriceRank = maxRank))
        }
    }

    fun resetPreferences() {
        viewModelScope.launch {
            repository.updatePreferences(UserPreferencesState())
        }
    }

    fun toggleBlogDishTried(dishId: String) {
        val currentlyTried = dishId in uiState.value.triedBlogDishIds
        viewModelScope.launch {
            repository.toggleBlogDishTried(dishId, currentlyTried)
        }
    }

    fun setLanguage(language: AppLanguage) {
        languageStore.setLanguage(language)
    }

    fun toggleLanguage() {
        languageStore.toggleLanguage()
    }

    fun similarRestaurantsFor(scored: ScoredRestaurant): List<ScoredRestaurant> {
        return uiState.value.allScored
            .filter { it.restaurant.id != scored.restaurant.id }
            .sortedByDescending { candidate ->
                var sim = 0
                if (candidate.restaurant.category == scored.restaurant.category) sim += 4
                if (candidate.restaurant.zone == scored.restaurant.zone) sim += 2
                if (candidate.restaurant.priceTier == scored.restaurant.priceTier) sim += 1
                sim * 10 + candidate.matchScore
            }
            .take(4)
    }

    class Factory(
        private val repository: RestaurantRepository,
        private val languageStore: LanguageStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecorridoViewModel(repository, languageStore) as T
        }
    }

    companion object {
        private const val HOME_SAMPLE_SIZE = 3
    }
}
