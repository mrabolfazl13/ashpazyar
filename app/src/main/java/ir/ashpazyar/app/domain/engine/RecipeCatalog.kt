package ir.ashpazyar.app.domain.engine

import ir.ashpazyar.app.core.util.PersianText
import ir.ashpazyar.app.domain.model.Recipe

/**
 * صفحه‌ای از نتیجه جست‌وجو. کل تعداد نتایج جدا از آیتم‌های صفحه برگردانده می‌شود
 * تا رابط کاربری بتواند فقط همان مقدار لازم را رندر کند.
 */
data class SearchPage(
    val total: Int = 0,
    val items: List<Recipe> = emptyList()
)

/**
 * کاتالوگ جست‌وجوی آماده. متن نرمال‌شده هر دستور فقط یک‌بار ساخته می‌شود و
 * هر جست‌وجو تنها روی همان رشته‌های آماده مقایسه انجام می‌دهد؛ بنابراین تایپ
 * در جست‌وجو دیگر باعث ساخت هزاران رشته و هنگ‌کردن رابط نمی‌شود.
 */
class RecipeCatalog private constructor(
    val recipes: List<Recipe>,
    private val haystacks: List<String>
) {
    val size: Int get() = recipes.size

    /** پیشنهادهای صفحه جست‌وجو؛ یک‌بار در زمان ساخت کاتالوگ محاسبه می‌شود. */
    val featured: List<Recipe> = recipes
        .sortedWith(compareByDescending<Recipe> { it.isFamilyFriendly }.thenBy { it.editorialOrder })
        .take(12)

    fun search(state: RecipeFilterState, limit: Int): SearchPage {
        val tokens = PersianText.normalize(state.query)
            .split(" ")
            .filter { it.isNotBlank() }
        val page = ArrayList<Recipe>(limit.coerceIn(0, 48))
        var total = 0
        for (index in recipes.indices) {
            val recipe = recipes[index]
            if (!passesFilters(recipe, state)) continue
            if (tokens.isNotEmpty()) {
                val haystack = haystacks[index]
                var matched = true
                for (token in tokens) {
                    if (!haystack.contains(token)) {
                        matched = false
                        break
                    }
                }
                if (!matched) continue
            }
            total++
            if (page.size < limit) page.add(recipe)
        }
        return SearchPage(total = total, items = page)
    }

    fun byId(id: String): Recipe? = recipes.firstOrNull { it.id == id }

    private fun passesFilters(recipe: Recipe, state: RecipeFilterState): Boolean {
        if (state.categoryId != null && state.categoryId !in recipe.categoryIds) return false
        if (state.maxMinutes != null && recipe.totalMinutes > state.maxMinutes) return false
        if (state.difficulty != null && recipe.difficulty != state.difficulty) return false
        if (state.budgetLevel != null && recipe.budgetLevel != state.budgetLevel) return false
        if (state.onlyVegetarian && !recipe.isVegetarian) return false
        if (state.onlyQuick && !recipe.isQuick) return false
        if (state.onlyEconomical && !recipe.isEconomical) return false
        if (state.onlyFamily && !recipe.isFamilyFriendly) return false
        if (state.onlyAvailable && state.availableIngredientIds.isNotEmpty()) {
            val required = recipe.ingredients.filter { !it.optional }
            if (required.any { it.ingredientId !in state.availableIngredientIds }) return false
        }
        return true
    }

    companion object {
        val Empty = RecipeCatalog(emptyList(), emptyList())

        fun build(recipes: List<Recipe>): RecipeCatalog {
            val sorted = recipes.sortedWith(compareBy<Recipe> { it.editorialOrder }.thenBy { it.title })
            val haystacks = sorted.map { recipe ->
                PersianText.normalize(
                    buildString {
                        append(recipe.title).append(' ')
                        recipe.titleEn?.let { append(it).append(' ') }
                        append(recipe.description).append(' ')
                        append(recipe.tags.joinToString(" ")).append(' ')
                        append(recipe.categoryIds.joinToString(" ")).append(' ')
                        append(recipe.ingredients.joinToString(" ") { it.ingredientName })
                    }
                )
            }
            return RecipeCatalog(sorted, haystacks)
        }
    }
}
