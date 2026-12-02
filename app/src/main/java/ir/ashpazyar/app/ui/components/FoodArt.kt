package ir.ashpazyar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.ashpazyar.app.domain.model.Recipe
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * نوع ظرف/بافت غذا برای انتخاب تصویر اختصاصی هر دستور.
 *
 * ترتیب کار: نخست عکس واقعیِ بسته‌بندی‌شده در assets/food (بدون نیاز به اینترنت)
 * و اگر عکسی برای آن نوع موجود نباشد، تصویرسازی Compose کشیده می‌شود.
 */
enum class DishKind {
    RICE, STEW, KABAB, SOUP, SALAD, DESSERT, DRINK, BREAKFAST,
    APPETIZER, BREAD, PASTA, PIZZA, SEAFOOD, GENERIC
}

object DishArt {
    fun kindOf(recipe: Recipe): DishKind {
        val cats = recipe.categoryIds
        val text = recipe.title + " " + recipe.tags.joinToString(" ")
        fun has(vararg words: String) = words.any { text.contains(it) }
        return when {
            "drink" in cats || has("نوشیدنی", "شربت", "اسموتی", "دوغ", "چای", "قهوه", "فالوده", "آبمیوه") -> DishKind.DRINK
            "dessert" in cats || has("حلوا", "شله زرد", "شیر برنج", "بستنی", "باقلوا", "زولبیا", "کیک", "دسر", "کارامل", "موس") -> DishKind.DESSERT
            "kabab" in cats || has("کباب", "جوجه", "شیشلیک", "چنجه") -> DishKind.KABAB
            "salad" in cats || has("سالاد", "تبوله") -> DishKind.SALAD
            "soup" in cats || has("آش ", "آش", "سوپ", "شله", "حلیم") -> DishKind.SOUP
            "rice" in cats || has("پلو", "چلو", "ته‌چین", "ته چین", "استامبولی") -> DishKind.RICE
            "stew" in cats || has("خورش", "قیمه", "فسنجان", "آبگوشت", "دیزی") -> DishKind.STEW
            "breakfast" in cats || has("املت", "نیمرو", "عدسی", "پنکیک", "شکشوکا", "نان تست") -> DishKind.BREAKFAST
            has("پیتزا") -> DishKind.PIZZA
            has("پاستا", "ماکارونی", "اسپاگتی", "لازانیا", "نودل") -> DishKind.PASTA
            has("ماهی", "میگو", "قزل‌آلا") -> DishKind.SEAFOOD
            "appetizer" in cats || has("دلمه", "کوکو", "کتلت", "شامی", "ماست و خیار", "حمص", "میرزاقاسمی", "کشک بادمجان") -> DishKind.APPETIZER
            has("نان", "بربری", "لواش", "سنگک", "تافتون") -> DishKind.BREAD
            else -> DishKind.GENERIC
        }
    }
}

@Composable
fun FoodArt(recipe: Recipe, modifier: Modifier = Modifier, corner: Dp = 28.dp) {
    val photo = rememberRecipePhoto(recipe)
    if (photo != null) {
        Image(
            bitmap = photo,
            contentDescription = recipe.title,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(corner))
        )
    } else {
        DishArtCanvas(
            kind = DishArt.kindOf(recipe),
            style = recipe.heroStyle,
            seed = recipe.id.hashCode(),
            modifier = modifier,
            corner = corner
        )
    }
}

@Composable
fun FoodArt(style: String, seed: Int, modifier: Modifier = Modifier, corner: Dp = 28.dp) {
    DishArtCanvas(kind = DishKind.GENERIC, style = style, seed = seed, modifier = modifier, corner = corner)
}

private data class DishScene(
    val bg: List<Color>,
    val plate: Color,
    val plateShade: Color,
    val accent: Color,
    val deep: Color,
    val green: Color,
    val steam: Color
)

private fun sceneFor(style: String): DishScene = when (style.uppercase()) {
    "PEACH" -> DishScene(
        listOf(Color(0xFFFBE7D3), Color(0xFFEEC29B)),
        Color(0xFFFFFCF5), Color(0xFFE7D5BB), Color(0xFFD2764F), Color(0xFF8A4A2C),
        Color(0xFF6E8F63), Color(0x66FFFFFF)
    )
    "TERRACOTTA" -> DishScene(
        listOf(Color(0xFFE3936C), Color(0xFFB75E3D)),
        Color(0xFFFCF1E3), Color(0xFFE3CDB4), Color(0xFFFFDFC0), Color(0xFF6B3220),
        Color(0xFF7C8F55), Color(0x55FFF7EB)
    )
    "SAGE" -> DishScene(
        listOf(Color(0xFFE4EDDC), Color(0xFFA8C0A0)),
        Color(0xFFFFFDF7), Color(0xFFE2E7D5), Color(0xFFC97A50), Color(0xFF4A6340),
        Color(0xFF5E7F51), Color(0x66FFFFFF)
    )
    "CREAM" -> DishScene(
        listOf(Color(0xFFF6EAD5), Color(0xFFDECAA8)),
        Color(0xFFFFFEF9), Color(0xFFE8DCC4), Color(0xFFC98B4F), Color(0xFF7A5535),
        Color(0xFF74854F), Color(0x66FFFFFF)
    )
    "DARK" -> DishScene(
        listOf(Color(0xFF2B3D31), Color(0xFF121E16)),
        Color(0xFFEDE4CE), Color(0xFFD3C6AC), Color(0xFFD08A5A), Color(0xFF1A120C),
        Color(0xFF9AB77C), Color(0x33F2E9D5)
    )
    else -> DishScene(
        listOf(Color(0xFF2F4C39), Color(0xFF152618)),
        Color(0xFFF5EBD7), Color(0xFFDCD0B6), Color(0xFFD08A5A), Color(0xFF1A120C),
        Color(0xFF9AB77C), Color(0x44F8F0DE)
    )
}

@Composable
private fun DishArtCanvas(kind: DishKind, style: String, seed: Int, modifier: Modifier, corner: Dp) {
    val scene = sceneFor(style)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(scene.bg.first())
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val u = min(w, h * 1.55f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = scene.bg,
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = u * 0.55f,
                center = Offset(w * 0.82f, h * 0.12f)
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.05f),
                radius = u * 0.40f,
                center = Offset(w * 0.10f, h * 0.92f)
            )
            when (kind) {
                DishKind.RICE -> drawRiceScene(w, h, u, seed, scene)
                DishKind.STEW -> drawStewScene(w, h, u, seed, scene)
                DishKind.KABAB -> drawKababScene(w, h, u, seed, scene)
                DishKind.SOUP -> drawSoupScene(w, h, u, seed, scene)
                DishKind.SALAD -> drawSaladScene(w, h, u, seed, scene)
                DishKind.DESSERT -> drawDessertScene(w, h, u, seed, scene)
                DishKind.DRINK -> drawDrinkScene(w, h, u, seed, scene)
                DishKind.BREAKFAST -> drawBreakfastScene(w, h, u, seed, scene)
                DishKind.APPETIZER -> drawAppetizerScene(w, h, u, seed, scene)
                DishKind.BREAD -> drawBreadScene(w, h, u, seed, scene)
                DishKind.PASTA -> drawPastaScene(w, h, u, seed, scene)
                DishKind.PIZZA -> drawPizzaScene(w, h, u, seed, scene)
                DishKind.SEAFOOD -> drawSeafoodScene(w, h, u, seed, scene)
                DishKind.GENERIC -> drawGenericScene(w, h, u, seed, scene)
            }
            repeat(10) { index ->
                val x = w * (0.08f + ((seed + index * 37) and 0x7fffffff) % 84 / 100f)
                val y = h * (0.12f + ((seed + index * 53) and 0x7fffffff) % 76 / 100f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.09f),
                    radius = u * (0.003f + (index % 3) * 0.002f),
                    center = Offset(x, y)
                )
            }
        }
    }
}

/* ---------------------------------------------------------------- helpers */

private fun DrawScope.oval(cx: Float, cy: Float, rx: Float, ry: Float, color: Color, alpha: Float = 1f) {
    drawOval(
        color = color,
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f),
        alpha = alpha
    )
}

private fun DrawScope.rrect(cx: Float, cy: Float, w: Float, h: Float, r: Float, color: Color, alpha: Float = 1f) {
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - w / 2f, cy - h / 2f),
        size = Size(w, h),
        cornerRadius = CornerRadius(r, r),
        alpha = alpha
    )
}

private fun DrawScope.steam(cx: Float, topY: Float, height: Float, u: Float, color: Color, seed: Int, strands: Int = 3) {
    for (i in 0 until strands) {
        val x = cx + (i - (strands - 1) / 2f) * u * 0.085f
        val sway = if ((seed + i) % 2 == 0) 1f else -1f
        val path = Path().apply {
            moveTo(x, topY + height)
            cubicTo(
                x + sway * u * 0.05f, topY + height * 0.66f,
                x - sway * u * 0.05f, topY + height * 0.30f,
                x, topY
            )
        }
        drawPath(path, color, style = Stroke(width = u * 0.013f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.leaf(cx: Float, cy: Float, len: Float, color: Color, angle: Float) {
    rotate(degrees = angle, pivot = Offset(cx, cy)) {
        val path = Path().apply {
            moveTo(cx, cy - len)
            cubicTo(
                cx + len * 0.62f, cy - len * 0.34f,
                cx + len * 0.44f, cy + len * 0.40f,
                cx, cy + len * 0.62f
            )
            cubicTo(
                cx - len * 0.44f, cy + len * 0.40f,
                cx - len * 0.62f, cy - len * 0.34f,
                cx, cy - len
            )
            close()
        }
        drawPath(path, color)
        drawLine(
            color = Color.White.copy(alpha = 0.30f),
            start = Offset(cx, cy - len * 0.65f),
            end = Offset(cx, cy + len * 0.5f),
            strokeWidth = len * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.bowl(
    cx: Float,
    rimY: Float,
    bottomY: Float,
    halfWidth: Float,
    bodyColor: Color,
    rimColor: Color,
    surfaceColor: Color,
    surfaceRy: Float
) {
    val body = Path().apply {
        moveTo(cx - halfWidth, rimY)
        quadraticBezierTo(cx - halfWidth * 0.93f, bottomY, cx, bottomY + (bottomY - rimY) * 0.06f)
        quadraticBezierTo(cx + halfWidth * 0.93f, bottomY, cx + halfWidth, rimY)
        close()
    }
    drawPath(body, bodyColor)
    oval(cx, rimY, halfWidth, surfaceRy * 1.28f, rimColor)
    oval(cx, rimY, halfWidth * 0.90f, surfaceRy, surfaceColor)
}

/* ---------------------------------------------------------------- scenes */

private fun DrawScope.drawRiceScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.74f
    val rnd = Random(seed)
    oval(cx, baseY + u * 0.03f, u * 0.42f, u * 0.12f, Color.Black.copy(alpha = 0.16f))
    oval(cx, baseY, u * 0.42f, u * 0.12f, s.plate)
    oval(cx, baseY, u * 0.33f, u * 0.088f, s.plateShade.copy(alpha = 0.55f))
    val moundY = baseY - u * 0.09f
    oval(cx, moundY + u * 0.022f, u * 0.28f, u * 0.128f, Color(0xFFE6D6B9))
    oval(cx, moundY, u * 0.28f, u * 0.128f, Color(0xFFFCF5E6))
    oval(cx - u * 0.07f, moundY - u * 0.042f, u * 0.13f, u * 0.052f, Color.White.copy(alpha = 0.55f))
    oval(cx + u * 0.02f, moundY - u * 0.068f, u * 0.115f, u * 0.048f, Color(0xFFE9A93D))
    oval(cx, moundY - u * 0.082f, u * 0.07f, u * 0.026f, Color(0xFFF7CD72))
    repeat(13) {
        val a = rnd.nextFloat() * 6.2832f
        val rr = sqrt(rnd.nextFloat()) * 0.80f
        drawCircle(
            color = Color(0xFFB3372F),
            radius = u * 0.0125f,
            center = Offset(cx + cos(a) * rr * u * 0.23f, moundY + sin(a) * rr * u * 0.10f)
        )
    }
    repeat(5) {
        val x = cx + (rnd.nextFloat() - 0.5f) * u * 0.42f
        val y = moundY + (rnd.nextFloat() - 0.5f) * u * 0.15f
        rotate(degrees = -30f + rnd.nextFloat() * 60f, pivot = Offset(x, y)) {
            oval(x, y, u * 0.026f, u * 0.0095f, Color(0xFFF4E5C6))
        }
    }
    leaf(cx - u * 0.35f, baseY - u * 0.03f, u * 0.052f, s.green, -42f)
    steam(cx, baseY - u * 0.46f, u * 0.24f, u, s.steam, seed)
}

private fun DrawScope.drawStewScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val rimY = h * 0.60f
    val rnd = Random(seed)
    val variant = (seed and 0x7fffffff) % 3
    val stew = when (variant) {
        0 -> Color(0xFF4F6B33)
        1 -> Color(0xFF9A4526)
        else -> Color(0xFF6B4326)
    }
    val stewLight = when (variant) {
        0 -> Color(0xFF74914A)
        1 -> Color(0xFFBC6236)
        else -> Color(0xFF8C5E38)
    }
    oval(cx, h * 0.88f, u * 0.28f, u * 0.045f, Color.Black.copy(alpha = 0.14f))
    bowl(cx, rimY, h * 0.855f, u * 0.335f, s.plate, s.plate, stew, u * 0.075f)
    oval(cx - u * 0.08f, rimY - u * 0.018f, u * 0.15f, u * 0.028f, stewLight.copy(alpha = 0.6f))
    repeat(7) {
        val a = rnd.nextFloat() * 6.2832f
        val rr = sqrt(rnd.nextFloat()) * 0.82f
        drawCircle(
            color = Color(0xFFE8B85A).copy(alpha = 0.55f),
            radius = u * 0.011f,
            center = Offset(cx + cos(a) * rr * u * 0.27f, rimY + sin(a) * rr * u * 0.058f)
        )
    }
    repeat(4) {
        val a = rnd.nextFloat() * 6.2832f
        val rr = sqrt(rnd.nextFloat()) * 0.7f
        val x = cx + cos(a) * rr * u * 0.24f
        val y = rimY + sin(a) * rr * u * 0.05f
        oval(x, y, u * 0.032f, u * 0.021f, Color(0xFFE0CFA0))
    }
    repeat(3) {
        val x = cx - u * 0.16f + it * u * 0.17f
        val y = rimY + if (it % 2 == 0) u * 0.012f else -u * 0.016f
        rrect(x, y, u * 0.07f, u * 0.05f, u * 0.015f, Color(0xFF6B3B22))
    }
    if (variant != 1) {
        drawCircle(Color(0xFF4A4326), u * 0.034f, Offset(cx + u * 0.19f, rimY - u * 0.012f))
        drawCircle(Color(0xFF6F6739).copy(alpha = 0.7f), u * 0.018f, Offset(cx + u * 0.185f, rimY - u * 0.022f))
    }
    // spoon
    rotate(degrees = -28f, pivot = Offset(cx + u * 0.34f, rimY)) {
        rrect(cx + u * 0.42f, rimY - u * 0.10f, u * 0.10f, u * 0.018f, u * 0.009f, Color(0xFFD9D2C4))
        oval(cx + u * 0.35f, rimY - u * 0.055f, u * 0.045f, u * 0.028f, Color(0xFFEFE8DA))
    }
    steam(cx, rimY - u * 0.34f, u * 0.22f, u, s.steam, seed)
}

private fun DrawScope.drawKababScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.73f
    oval(cx, baseY + u * 0.02f, u * 0.47f, u * 0.14f, Color.Black.copy(alpha = 0.18f))
    oval(cx, baseY, u * 0.46f, u * 0.135f, Color(0xFF2B2723))
    oval(cx, baseY - u * 0.008f, u * 0.40f, u * 0.11f, Color(0xFF3C352C))
    for (i in 0 until 5) {
        val y = baseY - u * 0.085f + i * u * 0.043f
        drawLine(
            color = Color.White.copy(alpha = 0.06f),
            start = Offset(cx - u * 0.36f, y),
            end = Offset(cx + u * 0.36f, y),
            strokeWidth = u * 0.010f
        )
    }
    repeat(3) { i ->
        rotate(degrees = -7f + i * 7f, pivot = Offset(cx, baseY)) {
            val y = baseY - u * 0.10f + i * u * 0.092f
            drawLine(
                color = Color(0xFFD9D2C4),
                start = Offset(cx - u * 0.52f, y),
                end = Offset(cx + u * 0.52f, y),
                strokeWidth = u * 0.008f,
                cap = StrokeCap.Round
            )
            rrect(cx, y, u * 0.56f, u * 0.072f, u * 0.036f, Color(0xFF6F3520))
            rrect(cx, y - u * 0.011f, u * 0.52f, u * 0.042f, u * 0.021f, Color(0xFF8E4A2B))
            for (b in 0 until 4) {
                rrect(cx - u * 0.20f + b * u * 0.132f, y, u * 0.034f, u * 0.058f, u * 0.016f, Color(0xFF43200F), alpha = 0.5f)
            }
            rrect(cx - u * 0.12f, y - u * 0.026f, u * 0.16f, u * 0.012f, u * 0.006f, Color(0xFFFFD9A8), alpha = 0.5f)
        }
    }
    val tx = cx + u * 0.30f
    val ty = baseY + u * 0.035f
    drawCircle(Color(0xFFB2352A), u * 0.055f, Offset(tx, ty))
    drawCircle(Color(0xFFD95B45), u * 0.040f, Offset(tx, ty))
    drawLine(Color(0xFF7E2A20).copy(alpha = 0.6f), Offset(tx - u * 0.03f, ty), Offset(tx + u * 0.03f, ty), strokeWidth = u * 0.008f)
    steam(cx, baseY - u * 0.46f, u * 0.22f, u, Color(0x44FFFFFF), seed, 2)
}

private fun DrawScope.drawSoupScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val rimY = h * 0.60f
    val rnd = Random(seed)
    oval(cx, h * 0.88f, u * 0.28f, u * 0.045f, Color.Black.copy(alpha = 0.14f))
    bowl(cx, rimY, h * 0.855f, u * 0.335f, s.plate, s.plate, Color(0xFFEFE1C4), u * 0.075f)
    val swirl = Path().apply {
        moveTo(cx - u * 0.15f, rimY + u * 0.012f)
        cubicTo(cx - u * 0.05f, rimY - u * 0.038f, cx + u * 0.08f, rimY + u * 0.040f, cx + u * 0.16f, rimY - u * 0.010f)
    }
    drawPath(swirl, Color(0xFFFFFDF5).copy(alpha = 0.55f), style = Stroke(width = u * 0.014f, cap = StrokeCap.Round))
    repeat(9) {
        val a = rnd.nextFloat() * 6.2832f
        val rr = sqrt(rnd.nextFloat()) * 0.85f
        val x = cx + cos(a) * rr * u * 0.24f
        val y = rimY + sin(a) * rr * u * 0.05f
        drawCircle(
            color = if (it % 3 == 0) Color(0xFF6E8F4E) else Color(0xFFD98B3C),
            radius = u * 0.011f,
            center = Offset(x, y)
        )
    }
    repeat(3) {
        val x = cx - u * 0.12f + it * u * 0.12f
        rrect(x, rimY + u * 0.016f, u * 0.032f, u * 0.032f, u * 0.008f, Color(0xFFE39B4B))
    }
    leaf(cx + u * 0.22f, rimY - u * 0.02f, u * 0.045f, s.green, 32f)
    steam(cx, rimY - u * 0.34f, u * 0.22f, u, s.steam, seed)
}

private fun DrawScope.drawSaladScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.72f
    val rnd = Random(seed)
    oval(cx, baseY + u * 0.03f, u * 0.40f, u * 0.11f, Color.Black.copy(alpha = 0.14f))
    oval(cx, baseY, u * 0.41f, u * 0.125f, s.plate)
    oval(cx, baseY, u * 0.36f, u * 0.10f, Color(0xFFE9EFDF))
    val greens = listOf(Color(0xFF5F8C46), Color(0xFF7FAE5B), Color(0xFF4C7539), Color(0xFF9BC06A))
    repeat(7) { i ->
        val a = i / 7f * 6.2832f + 0.4f
        val x = cx + cos(a) * u * 0.16f
        val y = baseY + sin(a) * u * 0.055f
        leaf(x, y, u * (0.075f + (i % 3) * 0.012f), greens[i % greens.size], -40f + i * 27f)
    }
    repeat(3) { i ->
        val x = cx + (-0.14f + i * 0.14f) * u
        val y = baseY - u * 0.015f + (i % 2) * u * 0.03f
        drawCircle(Color(0xFFCF3B33), u * 0.040f, Offset(x, y))
        drawCircle(Color(0xFFE9705F), u * 0.028f, Offset(x, y))
    }
    repeat(2) { i ->
        val x = cx + (-0.06f + i * 0.13f) * u
        val y = baseY + u * 0.035f
        drawCircle(Color(0xFFC9DFA6), u * 0.032f, Offset(x, y))
        drawCircle(Color(0xFF9CBE78), u * 0.022f, Offset(x, y))
    }
    repeat(5) {
        drawCircle(
            color = Color(0xFFFFFDF5).copy(alpha = 0.7f),
            radius = u * 0.008f,
            center = Offset(cx + (rnd.nextFloat() - 0.5f) * u * 0.5f, baseY + (rnd.nextFloat() - 0.5f) * u * 0.12f)
        )
    }
    leaf(cx + u * 0.30f, baseY - u * 0.06f, u * 0.05f, s.green, 20f)
}

private fun DrawScope.drawDessertScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.75f
    val rnd = Random(seed)
    oval(cx, baseY + u * 0.02f, u * 0.38f, u * 0.10f, Color.Black.copy(alpha = 0.14f))
    oval(cx, baseY, u * 0.38f, u * 0.11f, s.plate)
    oval(cx, baseY, u * 0.29f, u * 0.078f, s.plateShade.copy(alpha = 0.45f))
    val moundY = baseY - u * 0.085f
    oval(cx, moundY + u * 0.02f, u * 0.20f, u * 0.095f, Color(0xFFD9B463))
    oval(cx, moundY, u * 0.20f, u * 0.095f, Color(0xFFF6D98A))
    oval(cx - u * 0.05f, moundY - u * 0.035f, u * 0.09f, u * 0.035f, Color(0xFFFFF0C4).copy(alpha = 0.75f))
    val drizzle = Path().apply {
        moveTo(cx - u * 0.16f, moundY - u * 0.01f)
        cubicTo(cx - u * 0.06f, moundY - u * 0.07f, cx + u * 0.06f, moundY + u * 0.03f, cx + u * 0.16f, moundY - u * 0.02f)
    }
    drawPath(drizzle, Color(0xFFB4652A), style = Stroke(width = u * 0.012f, cap = StrokeCap.Round))
    repeat(8) {
        val a = rnd.nextFloat() * 6.2832f
        val rr = sqrt(rnd.nextFloat()) * 0.85f
        drawCircle(
            color = if (it % 3 == 0) Color(0xFF7C9E4C) else Color(0xFF9C6B3E),
            radius = u * 0.0105f,
            center = Offset(cx + cos(a) * rr * u * 0.16f, moundY + sin(a) * rr * u * 0.07f)
        )
    }
    leaf(cx + u * 0.17f, moundY - u * 0.07f, u * 0.045f, s.green, 28f)
    steam(cx, moundY - u * 0.30f, u * 0.20f, u, s.steam, seed, 2)
}

private fun DrawScope.drawDrinkScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val topY = h * 0.30f
    val bottomY = h * 0.84f
    val halfTop = u * 0.155f
    val halfBottom = u * 0.125f
    val rnd = Random(seed)
    val liquidTop = Color(0xFFD9832F)
    val liquidBottom = Color(0xFF9E4A1E)
    oval(cx, bottomY + u * 0.012f, u * 0.18f, u * 0.04f, Color.Black.copy(alpha = 0.18f))
    val glass = Path().apply {
        moveTo(cx - halfTop, topY)
        lineTo(cx + halfTop, topY)
        lineTo(cx + halfBottom, bottomY - u * 0.02f)
        quadraticBezierTo(cx + halfBottom, bottomY, cx, bottomY)
        quadraticBezierTo(cx - halfBottom, bottomY, cx - halfBottom, bottomY - u * 0.02f)
        close()
    }
    drawPath(glass, Color.White.copy(alpha = 0.22f))
    val liquid = Path().apply {
        moveTo(cx - halfTop * 0.94f, topY + u * 0.075f)
        lineTo(cx + halfTop * 0.94f, topY + u * 0.075f)
        lineTo(cx + halfBottom * 0.9f, bottomY - u * 0.03f)
        quadraticBezierTo(cx + halfBottom * 0.9f, bottomY - u * 0.012f, cx, bottomY - u * 0.012f)
        quadraticBezierTo(cx - halfBottom * 0.9f, bottomY - u * 0.012f, cx - halfBottom * 0.9f, bottomY - u * 0.03f)
        close()
    }
    drawPath(
        path = liquid,
        brush = Brush.verticalGradient(listOf(liquidTop, liquidBottom), startY = topY, endY = bottomY)
    )
    oval(cx, topY + u * 0.075f, halfTop * 0.94f, u * 0.022f, Color(0xFFF3B25F).copy(alpha = 0.75f))
    repeat(3) { i ->
        rotate(degrees = -12f + i * 16f, pivot = Offset(cx, bottomY - u * 0.10f)) {
            rrect(cx + (i - 1) * u * 0.055f, bottomY - u * 0.10f - i * u * 0.03f, u * 0.085f, u * 0.085f, u * 0.018f, Color.White, alpha = 0.28f)
        }
    }
    rotate(degrees = 16f, pivot = Offset(cx + u * 0.06f, topY)) {
        rrect(cx + u * 0.06f, topY - u * 0.10f, u * 0.028f, u * 0.34f, u * 0.014f, s.accent)
    }
    drawLine(Color.White.copy(alpha = 0.35f), Offset(cx - halfTop * 0.7f, topY + u * 0.10f), Offset(cx - halfBottom * 0.6f, bottomY - u * 0.06f), strokeWidth = u * 0.012f, cap = StrokeCap.Round)
    leaf(cx - halfTop * 0.9f, topY - u * 0.02f, u * 0.05f, s.green, -30f)
    repeat(5) {
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = u * 0.007f,
            center = Offset(cx + (rnd.nextFloat() - 0.5f) * halfTop * 1.6f, topY + rnd.nextFloat() * (bottomY - topY) * 0.7f)
        )
    }
}

private fun DrawScope.drawBreakfastScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.74f
    oval(cx, baseY + u * 0.02f, u * 0.42f, u * 0.12f, Color.Black.copy(alpha = 0.14f))
    oval(cx, baseY, u * 0.42f, u * 0.125f, s.plate)
    oval(cx, baseY, u * 0.35f, u * 0.098f, s.plateShade.copy(alpha = 0.4f))
    // toast
    rotate(degrees = -8f, pivot = Offset(cx - u * 0.17f, baseY - u * 0.02f)) {
        rrect(cx - u * 0.17f, baseY - u * 0.02f, u * 0.26f, u * 0.26f, u * 0.05f, Color(0xFFC98B4A))
        rrect(cx - u * 0.17f, baseY - u * 0.02f, u * 0.21f, u * 0.21f, u * 0.04f, Color(0xFFEBC98E))
    }
    // egg white
    oval(cx + u * 0.10f, baseY - u * 0.01f, u * 0.17f, u * 0.115f, Color(0xFFFDF9EF))
    oval(cx + u * 0.02f, baseY + u * 0.03f, u * 0.09f, u * 0.06f, Color(0xFFFDF9EF))
    oval(cx + u * 0.18f, baseY - u * 0.05f, u * 0.08f, u * 0.055f, Color(0xFFFDF9EF))
    drawCircle(Color(0xFFF0A72C), u * 0.052f, Offset(cx + u * 0.10f, baseY - u * 0.005f))
    drawCircle(Color(0xFFFFC95E), u * 0.034f, Offset(cx + u * 0.09f, baseY - u * 0.015f))
    // tomato
    drawCircle(Color(0xFFC93E33), u * 0.042f, Offset(cx + u * 0.29f, baseY + u * 0.055f))
    drawCircle(Color(0xFFE9705F), u * 0.030f, Offset(cx + u * 0.29f, baseY + u * 0.055f))
    leaf(cx - u * 0.28f, baseY + u * 0.03f, u * 0.045f, s.green, -25f)
    steam(cx + u * 0.08f, baseY - u * 0.42f, u * 0.20f, u, s.steam, seed, 2)
}

private fun DrawScope.drawAppetizerScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.74f
    val rnd = Random(seed)
    oval(cx, baseY + u * 0.02f, u * 0.40f, u * 0.11f, Color.Black.copy(alpha = 0.14f))
    oval(cx, baseY, u * 0.40f, u * 0.115f, s.plate)
    // dip bowl
    val bowlY = baseY - u * 0.03f
    oval(cx - u * 0.04f, bowlY + u * 0.06f, u * 0.15f, u * 0.05f, Color.Black.copy(alpha = 0.10f))
    oval(cx - u * 0.04f, bowlY, u * 0.155f, u * 0.115f, s.plate)
    oval(cx - u * 0.04f, bowlY - u * 0.03f, u * 0.135f, u * 0.09f, Color(0xFFFBF6EA))
    oval(cx - u * 0.04f, bowlY - u * 0.035f, u * 0.115f, u * 0.07f, Color(0xFFF2E7CF))
    val swirl = Path().apply {
        moveTo(cx - u * 0.14f, bowlY - u * 0.035f)
        cubicTo(cx - u * 0.06f, bowlY - u * 0.075f, cx + u * 0.01f, bowlY - u * 0.005f, cx + u * 0.08f, bowlY - u * 0.04f)
    }
    drawPath(swirl, Color(0xFFE8B85A), style = Stroke(width = u * 0.011f, cap = StrokeCap.Round))
    repeat(4) {
        drawCircle(
            color = Color(0xFF6E8F4E),
            radius = u * 0.008f,
            center = Offset(cx - u * 0.04f + (rnd.nextFloat() - 0.5f) * u * 0.18f, bowlY - u * 0.04f + (rnd.nextFloat() - 0.5f) * u * 0.05f)
        )
    }
    // pita triangles
    repeat(3) { i ->
        val x = cx + u * (0.16f + i * 0.075f)
        val y = baseY - u * (0.02f + i * 0.012f)
        rotate(degrees = -18f + i * 14f, pivot = Offset(x, y)) {
            val p = Path().apply {
                moveTo(x - u * 0.06f, y + u * 0.05f)
                lineTo(x + u * 0.06f, y + u * 0.03f)
                lineTo(x, y - u * 0.075f)
                close()
            }
            drawPath(p, Color(0xFFE4C083))
            drawPath(p, Color(0xFFC79A5A), style = Stroke(width = u * 0.008f, join = StrokeJoin.Round))
        }
    }
    leaf(cx + u * 0.30f, baseY - u * 0.10f, u * 0.045f, s.green, 30f)
}

private fun DrawScope.drawBreadScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.73f
    val rnd = Random(seed)
    oval(cx, baseY + u * 0.02f, u * 0.45f, u * 0.12f, Color.Black.copy(alpha = 0.16f))
    oval(cx, baseY, u * 0.45f, u * 0.13f, Color(0xFF8A5B37))
    oval(cx, baseY - u * 0.005f, u * 0.42f, u * 0.115f, Color(0xFFA9744A))
    // flatbread
    oval(cx, baseY - u * 0.02f, u * 0.36f, u * 0.115f, Color(0xFFE7C088))
    oval(cx - u * 0.04f, baseY - u * 0.03f, u * 0.26f, u * 0.075f, Color(0xFFF2D6A5))
    repeat(7) {
        val x = cx + (rnd.nextFloat() - 0.5f) * u * 0.52f
        val y = baseY - u * 0.02f + (rnd.nextFloat() - 0.5f) * u * 0.13f
        drawCircle(Color(0xFFB9834C).copy(alpha = 0.55f), u * (0.008f + rnd.nextFloat() * 0.010f), Offset(x, y))
    }
    for (i in 0 until 4) {
        val x = cx - u * 0.20f + i * u * 0.13f
        drawLine(
            color = Color(0xFFC89A63).copy(alpha = 0.8f),
            start = Offset(x, baseY - u * 0.09f),
            end = Offset(x + u * 0.03f, baseY + u * 0.04f),
            strokeWidth = u * 0.010f,
            cap = StrokeCap.Round
        )
    }
    steam(cx, baseY - u * 0.40f, u * 0.20f, u, s.steam, seed, 2)
}

private fun DrawScope.drawPastaScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.74f
    oval(cx, baseY + u * 0.02f, u * 0.40f, u * 0.11f, Color.Black.copy(alpha = 0.14f))
    oval(cx, baseY, u * 0.40f, u * 0.115f, s.plate)
    oval(cx, baseY, u * 0.32f, u * 0.088f, Color(0xFFF6ECD6))
    val noodleY = baseY - u * 0.03f
    repeat(3) { i ->
        drawArc(
            color = Color(0xFFE9C46A).copy(alpha = if (i == 0) 1f else 0.85f),
            startAngle = 20f + i * 30f,
            sweepAngle = 280f,
            useCenter = false,
            topLeft = Offset(cx - u * (0.20f - i * 0.045f), noodleY - u * (0.085f - i * 0.02f)),
            size = Size(u * (0.40f - i * 0.09f), u * (0.17f - i * 0.04f)),
            style = Stroke(width = u * 0.022f, cap = StrokeCap.Round)
        )
    }
    oval(cx + u * 0.02f, noodleY - u * 0.02f, u * 0.075f, u * 0.045f, Color(0xFFB33B28))
    oval(cx + u * 0.01f, noodleY - u * 0.028f, u * 0.045f, u * 0.026f, Color(0xFFD9573C))
    leaf(cx - u * 0.13f, noodleY - u * 0.05f, u * 0.05f, s.green, -35f)
    leaf(cx + u * 0.15f, noodleY + u * 0.02f, u * 0.042f, s.green, 25f)
    steam(cx, baseY - u * 0.40f, u * 0.20f, u, s.steam, seed, 2)
}

private fun DrawScope.drawPizzaScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.72f
    val r = u * 0.30f
    oval(cx, baseY + u * 0.03f, u * 0.42f, u * 0.12f, Color.Black.copy(alpha = 0.14f))
    oval(cx, baseY, u * 0.42f, u * 0.125f, s.plate)
    drawCircle(Color(0xFFD9A45F), r, Offset(cx, baseY - u * 0.02f))
    drawCircle(Color(0xFFF2CE8A), r * 0.86f, Offset(cx, baseY - u * 0.02f))
    drawCircle(Color(0xFFE9B84E), r * 0.78f, Offset(cx, baseY - u * 0.02f))
    repeat(6) { i ->
        val a = i / 6f * 6.2832f
        val x = cx + cos(a) * r * 0.45f
        val y = baseY - u * 0.02f + sin(a) * r * 0.45f
        drawCircle(Color(0xFFB33B28), u * 0.045f, Offset(x, y))
        drawCircle(Color(0xFFD9573C), u * 0.030f, Offset(x, y))
    }
    repeat(3) { i ->
        val a = i * 2.1f + 0.6f
        leaf(cx + cos(a) * r * 0.30f, baseY - u * 0.02f + sin(a) * r * 0.30f, u * 0.042f, Color(0xFF4C7539), -20f + i * 30f)
    }
    for (i in 0 until 4) {
        val a = i / 4f * 6.2832f + 0.4f
        drawLine(
            color = Color(0xFFC98B4A).copy(alpha = 0.55f),
            start = Offset(cx, baseY - u * 0.02f),
            end = Offset(cx + cos(a) * r * 0.9f, baseY - u * 0.02f + sin(a) * r * 0.9f),
            strokeWidth = u * 0.007f
        )
    }
}

private fun DrawScope.drawSeafoodScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.72f
    oval(cx, baseY + u * 0.02f, u * 0.42f, u * 0.12f, Color.Black.copy(alpha = 0.14f))
    oval(cx, baseY, u * 0.42f, u * 0.125f, s.plate)
    oval(cx, baseY, u * 0.34f, u * 0.10f, Color(0xFFF7EEDA))
    val fy = baseY - u * 0.01f
    // body
    oval(cx + u * 0.02f, fy, u * 0.24f, u * 0.10f, Color(0xFFC08A4E))
    oval(cx + u * 0.02f, fy - u * 0.01f, u * 0.21f, u * 0.075f, Color(0xFFD9A868))
    // tail
    val tail = Path().apply {
        moveTo(cx - u * 0.21f, fy)
        lineTo(cx - u * 0.31f, fy - u * 0.075f)
        lineTo(cx - u * 0.30f, fy + u * 0.07f)
        close()
    }
    drawPath(tail, Color(0xFFC08A4E))
    for (i in 0 until 4) {
        val x = cx - u * 0.08f + i * u * 0.075f
        drawArc(
            color = Color(0xFF8E5A2C).copy(alpha = 0.6f),
            startAngle = 100f, sweepAngle = 160f, useCenter = false,
            topLeft = Offset(x - u * 0.04f, fy - u * 0.075f),
            size = Size(u * 0.08f, u * 0.15f),
            style = Stroke(width = u * 0.008f)
        )
    }
    drawCircle(Color(0xFF3A2A1C), u * 0.012f, Offset(cx + u * 0.20f, fy - u * 0.02f))
    // lemon
    val lx = cx + u * 0.27f
    val ly = fy + u * 0.07f
    drawCircle(Color(0xFFE9C74A), u * 0.055f, Offset(lx, ly))
    drawCircle(Color(0xFFF7E8A0), u * 0.044f, Offset(lx, ly))
    for (i in 0 until 4) {
        val a = i / 4f * 6.2832f
        drawLine(Color(0xFFD9B93E), Offset(lx, ly), Offset(lx + cos(a) * u * 0.040f, ly + sin(a) * u * 0.040f), strokeWidth = u * 0.005f)
    }
    leaf(cx - u * 0.30f, baseY - u * 0.10f, u * 0.05f, s.green, -30f)
}

private fun DrawScope.drawGenericScene(w: Float, h: Float, u: Float, seed: Int, s: DishScene) {
    val cx = w / 2f
    val baseY = h * 0.73f
    val rnd = Random(seed)
    val food = listOf(Color(0xFFC77A46), Color(0xFF91A76F), Color(0xFFE5C480), Color(0xFFB65337))
    oval(cx, baseY + u * 0.03f, u * 0.40f, u * 0.11f, Color.Black.copy(alpha = 0.16f))
    oval(cx, baseY, u * 0.40f, u * 0.115f, s.plate)
    oval(cx, baseY, u * 0.31f, u * 0.085f, s.plateShade.copy(alpha = 0.45f))
    repeat(8) { index ->
        val jitter = ((seed + index * 13) and 0x7fffffff) % 100 / 100f
        val angle = index / 8f * 6.2832f + jitter * 0.5f
        val radius = u * (0.10f + jitter * 0.08f)
        val x = cx + cos(angle) * radius
        val y = baseY - u * 0.02f + sin(angle) * radius * 0.42f
        val fr = u * (0.035f + jitter * 0.022f)
        drawCircle(food[index % food.size].copy(alpha = 0.95f), fr, Offset(x, y))
        if (index % 3 == 0) {
            drawCircle(Color.White.copy(alpha = 0.22f), fr * 0.36f, Offset(x + fr * 0.25f, y - fr * 0.25f))
        }
        if (jitter > 0.55f) {
            drawCircle(s.green.copy(alpha = 0.85f), fr * 0.28f, Offset(x - fr * 0.9f, y - fr * 0.35f))
        }
    }
    leaf(cx + u * 0.21f, baseY - u * 0.13f, u * 0.05f, s.green, 22f)
    steam(cx, baseY - u * 0.46f, u * 0.24f, u, s.steam, seed)
}
