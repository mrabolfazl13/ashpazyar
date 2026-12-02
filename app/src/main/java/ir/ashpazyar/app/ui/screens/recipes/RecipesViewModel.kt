package ir.ashpazyar.app.ui.screens.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ashpazyar.app.data.repository.RecipeRepository
import ir.ashpazyar.app.domain.engine.RecipeFilterState
import ir.ashpazyar.app.domain.model.Category
import ir.ashpazyar.app.domain.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipesUiState(
    val loading: Boolean = true,
    val recipes: List<Recipe> = emptyList(),
    val total: Int = 0,
    val allCount: Int = 0,
    val categories: List<Category> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val query: String = "",
    val categoryId: String? = null,
    val onlyQuick: Boolean = false,
    val onlyVegetarian: Boolean = false,
    val onlyEconomical: Boolean = false,
    val onlyFamily: Boolean = false,
    val canLoadMore: Boolean = false
)

private data class RecipeFilters(
    val rawQuery: String,
    val settledQuery: String,
    val categoryId: String?,
    val quick: Boolean,
    val vegetarian: Boolean,
    val economical: Boolean,
    val family: Boolean
)

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val categoryId = MutableStateFlow<String?>(null)
    private val onlyQuick = MutableStateFlow(false)
    private val onlyVegetarian = MutableStateFlow(false)
    private val onlyEconomical = MutableStateFlow(false)
    private val onlyFamily = MutableStateFlow(false)
    private val page = MutableStateFlow(PAGE_SIZE)

    private val settledQuery = query
        .debounce(160)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    private val filters = combine(
        query,
        settledQuery,
        categoryId,
        onlyQuick,
        onlyVegetarian
    ) { q, settled, category, quick, veg ->
        RecipeFilters(q, settled, category, quick, veg, false, false)
    }.let { first ->
        combine(first, onlyEconomical, onlyFamily) { base, eco, family ->
            base.copy(economical = eco, family = family)
        }
    }

    val uiState: StateFlow<RecipesUiState> = combine(
        repository.catalog,
        repository.categories,
        repository.favorites,
        filters,
        page
    ) { catalog, categories, favorites, filter, limit ->
        val result = catalog.search(
            RecipeFilterState(
                query = filter.settledQuery,
                categoryId = filter.categoryId,
                onlyQuick = filter.quick,
                onlyVegetarian = filter.vegetarian,
                onlyEconomical = filter.economical,
                onlyFamily = filter.family
            ),
            limit
        )
        RecipesUiState(
            loading = false,
            recipes = result.items,
            total = result.total,
            allCount = catalog.size,
            categories = categories,
            favorites = favorites,
            query = filter.rawQuery,
            categoryId = filter.categoryId,
            onlyQuick = filter.quick,
            onlyVegetarian = filter.vegetarian,
            onlyEconomical = filter.economical,
            onlyFamily = filter.family,
            canLoadMore = result.items.size < result.total
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    fun setQuery(value: String) {
        query.value = value
        page.value = PAGE_SIZE
    }

    fun setCategory(id: String?) {
        categoryId.value = if (categoryId.value == id) null else id
        page.value = PAGE_SIZE
    }

    fun toggleQuick() { onlyQuick.value = !onlyQuick.value; page.value = PAGE_SIZE }

    fun toggleVegetarian() { onlyVegetarian.value = !onlyVegetarian.value; page.value = PAGE_SIZE }

    fun toggleEconomical() { onlyEconomical.value = !onlyEconomical.value; page.value = PAGE_SIZE }

    fun toggleFamily() { onlyFamily.value = !onlyFamily.value; page.value = PAGE_SIZE }

    fun clearFilters() {
        query.value = ""
        categoryId.value = null
        onlyQuick.value = false
        onlyVegetarian.value = false
        onlyEconomical.value = false
        onlyFamily.value = false
        page.value = PAGE_SIZE
    }

    fun loadMore() {
        if (!uiState.value.canLoadMore) return
        page.value = page.value + PAGE_SIZE
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { repository.toggleFavorite(id) }
    }

    companion object {
        const val PAGE_SIZE = 20
    }
}
