package ir.ashpazyar.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import ir.ashpazyar.app.domain.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * بارگذاری عکس‌های واقعی غذا که به‌صورت آفلاین در assets/food بسته‌بندی شده‌اند.
 *
 * اگر عکسی برای یک نوع ظرف موجود نباشد، تصویرسازی Compose به‌عنوان جایگزین
 * استفاده می‌شود؛ بنابراین برنامه هرگز بدون تصویر نمی‌ماند.
 */
object FoodPhotos {

    private val cache = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    /** نسخهٔ کش‌شده، برای جلوگیری از پرشِ تصویر در اولین فریم. */
    fun peek(slot: String): Bitmap? = cache.get(slot)

    suspend fun load(context: Context, slot: String): Bitmap? {
        cache.get(slot)?.let { return it }
        return withContext(Dispatchers.IO) {
            cache.get(slot) ?: runCatching {
                context.assets.open("food/$slot.jpg").use { stream ->
                    BitmapFactory.decodeStream(stream)?.also { cache.put(slot, it) }
                }
            }.getOrNull()
        }
    }
}

/**
 * عکس آفلاین دستور، یا null اگر عکسی بسته‌بندی نشده باشد.
 */
@Composable
fun rememberRecipePhoto(recipe: Recipe): ImageBitmap? {
    val context = LocalContext.current
    val slot = remember(recipe.id) {
        FoodPhotoSlots.slotFor(DishArt.kindOf(recipe), recipe.id.hashCode())
    }
    var bitmap by remember(slot) {
        mutableStateOf(slot?.let { FoodPhotos.peek(it) }?.asImageBitmap())
    }
    LaunchedEffect(slot) {
        if (slot != null && bitmap == null) {
            bitmap = FoodPhotos.load(context, slot)?.asImageBitmap()
        }
    }
    return bitmap
}
