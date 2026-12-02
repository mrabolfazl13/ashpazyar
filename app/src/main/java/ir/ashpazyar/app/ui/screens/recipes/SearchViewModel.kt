package ir.ashpazyar.app.ui.screens.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ashpazyar.app.data.repository.RecipeRepository
import ir.ashpazyar.app.domain.engine.RecipeFilterState
import ir.ashpazyar.app.domain.engine.SearchPage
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

data class SearchUiState(
    val query: String = "",
    val results: List<Recipe> = emptyList(),
    val suggestions: List<Recipe> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val quickOnly: Boolean = false,
    val vegetarianOnly: Boolean = false,
    val totalSearched: Int = 0,
    val totalMatches: Int = 0,
    val searching: Boolean = false,
    val canLoadMore: Boolean = false
)

private data class QueryFlags(
    val raw: String,
    val settled: String,
    val quick: Boolean,
    val vegetarian: Boolean
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val quick = MutableStateFlow(false)
    private val vegetarian = MutableStateFlow(false)
    private val page = MutableStateFlow(PAGE_SIZE)

    /** کوئری با تأخیر کوتاه؛ تایپ سریع باعث اجرای جست‌وجو در هر حرف نمی‌شود. */
    private val settledQuery = query
        .debounce(160)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    private val flags = combine(query, settledQuery, quick, vegetarian) { raw, settled, q, veg ->
        QueryFlags(raw, settled, q, veg)
    }

    val uiState: StateFlow<SearchUiState> = combine(
        repository.catalog,
        repository.favorites,
        flags,
        page
    ) { catalog, favorites, f, limit ->
        val hasFilter = f.settled.isNotBlank() || f.quick || f.vegetarian
        val result: SearchPage = if (hasFilter) {
            catalog.search(
                RecipeFilterState(query = f.settled, onlyQuick = f.quick, onlyVegetarian = f.vegetarian),
                limit
            )
        } else {
            SearchPage()
        }
        SearchUiState(
            query = f.raw,
            results = result.items,
            suggestions = if (f.raw.isBlank() && !f.quick && !f.vegetarian) catalog.featured.take(8) else emptyList(),
            favorites = favorites,
            quickOnly = f.quick,
            vegetarianOnly = f.vegetarian,
            totalSearched = catalog.size,
            totalMatches = result.total,
            searching = f.raw != f.settled,
            canLoadMore = result.items.size < result.total
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    fun setQuery(value: String) {
        query.value = value
        page.value = PAGE_SIZE
    }

    fun toggleQuick() {
        quick.value = !quick.value
        page.value = PAGE_SIZE
    }

    fun toggleVegetarian() {
        vegetarian.value = !vegetarian.value
        page.value = PAGE_SIZE
    }

    fun toggleFavorite(id: String) { viewModelScope.launch { repository.toggleFavorite(id) } }

    fun loadMore() {
        if (!uiState.value.canLoadMore) return
        page.value = page.value + PAGE_SIZE
    }

    companion object {
        const val PAGE_SIZE = 20
    }
}
