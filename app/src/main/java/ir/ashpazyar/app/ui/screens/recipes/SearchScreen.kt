package ir.ashpazyar.app.ui.screens.recipes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ashpazyar.app.core.util.PersianText
import ir.ashpazyar.app.ui.components.*
import ir.ashpazyar.app.ui.theme.AshpaTheme

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = AshpaTheme.palette
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    val showingSuggestions = state.query.isBlank() && !state.quickOnly && !state.vegetarianOnly
    InfiniteScrollTrigger(
        listState = listState,
        itemCount = if (showingSuggestions) 0 else state.results.size,
        onLoadMore = viewModel::loadMore
    )

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AshpaIconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowForward, contentDescription = "بازگشت", tint = palette.ink)
            }
            Spacer(Modifier.width(10.dp))
            AshpaSearchField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                placeholder = "چه چیزی می‌خواهید بپزید؟",
                modifier = Modifier.weight(1f),
                focusRequester = focusRequester
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { Pill("سریع", state.quickOnly, onClick = viewModel::toggleQuick) }
            item { Pill("گیاهی", state.vegetarianOnly, onClick = viewModel::toggleVegetarian) }
            item { Pill("ایرانی", onClick = { viewModel.setQuery("ایرانی") }) }
            item { Pill("شام", onClick = { viewModel.setQuery("شام") }) }
            item { Pill("صبحانه", onClick = { viewModel.setQuery("صبحانه") }) }
            item { Pill("دسر", onClick = { viewModel.setQuery("دسر") }) }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            if (showingSuggestions) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Text(
                            "پیشنهادهای پرطرفدار",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink
                        )
                        Text(
                            "اگر مطمئن نیستید از کجا شروع کنید",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted
                        )
                    }
                }
                items(state.suggestions, key = { it.id }) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        isFavorite = recipe.id in state.favorites,
                        onClick = { onOpenRecipe(recipe.id) },
                        onFavoriteClick = { viewModel.toggleFavorite(recipe.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.searching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 1.6.dp,
                                color = palette.terracotta
                            )
                            Spacer(Modifier.width(7.dp))
                        }
                        Text(
                            if (state.totalMatches == 0) "نتیجه‌ای پیدا نشد"
                            else PersianText.faDigits(state.totalMatches.toString()) + " نتیجه",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.muted,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "از " + PersianText.faDigits(state.totalSearched.toString()) + " دستور",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.terracotta
                        )
                    }
                }
                if (state.results.isEmpty() && state.searching) {
                    items(count = 4) { index ->
                        SkeletonRecipeCard(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                } else if (state.results.isEmpty()) {
                    item {
                        EmptyState(
                            title = "چیزی پیدا نشد",
                            description = "املای دیگری را امتحان کنید یا به‌جای نام غذا، یکی از مواد اولیه را جست‌وجو کنید.",
                            icon = Icons.Rounded.Search
                        )
                    }
                } else {
                    items(state.results, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            isFavorite = recipe.id in state.favorites,
                            onClick = { onOpenRecipe(recipe.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(recipe.id) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    if (state.canLoadMore) {
                        item {
                            SkeletonRecipeCard(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
