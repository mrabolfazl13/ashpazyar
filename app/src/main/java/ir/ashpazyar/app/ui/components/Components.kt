package ir.ashpazyar.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.ashpazyar.app.core.util.ClockFormat
import ir.ashpazyar.app.core.util.JalaliCalendar
import ir.ashpazyar.app.core.util.PersianText
import ir.ashpazyar.app.domain.model.Difficulty
import ir.ashpazyar.app.domain.model.Recipe
import ir.ashpazyar.app.ui.theme.AshpaTheme
import kotlinx.coroutines.flow.collect
import java.time.LocalDate


/** نام آیکن دسته در دیتاست را به گلیف قابل نمایش تبدیل می‌کند. */
fun categoryGlyph(icon: String): String = when (icon.trim().lowercase()) {
    "pot" -> "🍲"
    "timer" -> "⏱️"
    "wallet" -> "💰"
    "leaf" -> "🌿"
    "globe" -> "🌍"
    "rice" -> "🍚"
    "fire" -> "🔥"
    "sun" -> "☀️"
    "bowl" -> "🥣"
    "cake" -> "🍰"
    "cup" -> "☕"
    "home" -> "🏠"
    "fish" -> "🐟"
    else -> icon.trim().ifBlank { "🍽️" }
}

@Composable
fun AshpaBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val palette = AshpaTheme.palette
    Box(modifier = modifier.fillMaxSize().background(palette.background), content = content)
}

@Composable
fun AshpaCard(
    modifier: Modifier = Modifier,
    color: Color? = null,
    corner: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = AshpaTheme.palette
    val shape = RoundedCornerShape(corner)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.972f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 720f),
        label = "cardPress"
    )
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (pressed) 4.dp else 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.10f)
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else Modifier
            ),
        shape = shape,
        color = color ?: palette.surface,
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun AshpaTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = AshpaTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            AshpaIconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowForward, contentDescription = "بازگشت", tint = palette.ink)
            }
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = palette.ink,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        action?.invoke()
    }
}

@Composable
fun AshpaIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = AshpaTheme.palette
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (filled) palette.forest else palette.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
fun ScreenHeader(
    eyebrow: String? = null,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val palette = AshpaTheme.palette
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.terracotta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(title, style = MaterialTheme.typography.displaySmall, color = palette.ink)
            if (subtitle != null) {
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
            }
        }
        action?.invoke()
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = AshpaTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = palette.ink)
            if (caption != null) {
                Text(caption, style = MaterialTheme.typography.bodySmall, color = palette.muted)
            }
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = palette.terracotta,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val palette = AshpaTheme.palette
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.forest,
            contentColor = if (palette.isDark) Color(0xFF102018) else Color(0xFFFFFBF2),
            disabledContainerColor = palette.forest.copy(alpha = 0.35f),
            disabledContentColor = palette.ink.copy(alpha = 0.55f)
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = palette.ink
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
        if (icon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val palette = AshpaTheme.palette
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, palette.line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.ink),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun Pill(
    text: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    val palette = AshpaTheme.palette
    val background by animateColorAsState(
        targetValue = if (selected) palette.forest else palette.surface,
        label = "pillBackground"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            if (palette.isDark) Color(0xFF102018) else Color(0xFFFFFBF2)
        } else palette.muted,
        label = "pillContent"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .then(
                if (!selected) {
                    Modifier.border(1.dp, palette.line.copy(alpha = 0.7f), RoundedCornerShape(50))
                } else Modifier
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, tint = contentColor, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun TagChip(text: String, modifier: Modifier = Modifier) {
    val palette = AshpaTheme.palette
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = palette.muted,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surfaceHigh)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        maxLines = 1
    )
}

@Composable
fun AshpaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    error: String? = null,
    readOnly: Boolean = false
) {
    val palette = AshpaTheme.palette
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = palette.muted.copy(alpha = 0.7f)) } },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = palette.muted) } },
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(17.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = palette.surface,
            unfocusedContainerColor = palette.surface,
            focusedBorderColor = palette.forest,
            unfocusedBorderColor = palette.line,
            focusedTextColor = palette.ink,
            unfocusedTextColor = palette.ink,
            cursorColor = palette.terracotta,
            focusedLabelColor = palette.forest,
            unfocusedLabelColor = palette.muted,
            errorBorderColor = palette.danger,
            errorTextColor = palette.danger
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        minLines = minLines,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        readOnly = readOnly,
        textStyle = MaterialTheme.typography.bodyLarge
    )
}

@Composable
fun AshpaSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null
) {
    val palette = AshpaTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.line.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.muted, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(9.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.ink),
                cursorBrush = SolidColor(palette.terracotta),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (focusRequester != null) {
                            Modifier.focusRequester(focusRequester)
                        } else Modifier
                    )
            )
        }
        if (value.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceHigh)
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = palette.muted, modifier = Modifier.size(13.dp))
            }
        }
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    matchPercent: Int? = null,
    onClick: () -> Unit,
    onFavoriteClick: (() -> Unit)? = null
) {
    val palette = AshpaTheme.palette
    AshpaCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(width = 118.dp, height = 132.dp)) {
                FoodArt(recipe = recipe, modifier = Modifier.fillMaxSize(), corner = 20.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000))))
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 9.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFF3E8D4),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        ClockFormat.duration(recipe.totalMinutes),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFBF4E6),
                        maxLines = 1
                    )
                }
                if (onFavoriteClick != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isFavorite) palette.surface else palette.surface.copy(alpha = 0.82f))
                            .clickable(onClick = onFavoriteClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "حذف از محبوب‌ها" else "افزودن به محبوب‌ها",
                            tint = if (isFavorite) palette.terracotta else palette.muted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f).padding(vertical = 3.dp)) {
                Text(
                    recipe.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    recipe.difficulty.label + " • " + PersianText.faDigits(recipe.servings.toString()) + " نفر",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    maxLines = 1
                )
                Spacer(Modifier.height(9.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    recipe.tags.take(if (recipe.steps.isEmpty()) 1 else 2).forEach { TagChip(it) }
                    if (recipe.steps.isEmpty()) TagChip("بدون مراحل")
                    if (matchPercent != null) {
                        Text(
                            text = PersianText.faDigits(matchPercent.toString()) + "٪ مواد",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (matchPercent >= 100) palette.success else palette.terracotta,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (matchPercent >= 100) palette.sageSoft else palette.peach.copy(alpha = 0.35f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactRecipeCard(
    recipe: Recipe,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isFavorite: Boolean = false
) {
    val palette = AshpaTheme.palette
    Column(
        modifier = modifier
            .width(212.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Box {
            FoodArt(
                recipe = recipe,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                corner = 24.dp
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(9.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC14271D))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = Color(0xFFF3E8D4),
                    modifier = Modifier.size(11.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    ClockFormat.duration(recipe.totalMinutes),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFBF4E6),
                    maxLines = 1
                )
            }
            if (isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(9.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.surface.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = palette.terracotta, modifier = Modifier.size(16.dp))
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Text(
            recipe.title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            recipe.difficulty.label + " • " + PersianText.faDigits(recipe.servings.toString()) + " نفر",
            style = MaterialTheme.typography.bodySmall,
            color = palette.muted,
            maxLines = 1
        )
    }
}

@Composable
fun MetaChip(icon: ImageVector, text: String) {
    val palette = AshpaTheme.palette
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceHigh)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.forest, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = palette.ink)
    }
}

@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector? = null
) {
    val palette = AshpaTheme.palette
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(palette.sageSoft),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) Icon(icon, null, tint = palette.forest, modifier = Modifier.size(34.dp))
            else Text("🍃", style = MaterialTheme.typography.displaySmall)
        }
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = palette.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(7.dp))
        Text(description, style = MaterialTheme.typography.bodyMedium, color = palette.muted, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, palette.forest),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.forest)
            ) { Text(actionLabel) }
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier, label: String = "در حال آماده‌سازی…") {
    val palette = AshpaTheme.palette
    Column(
        modifier = modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = palette.terracotta, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
        Spacer(Modifier.height(14.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val palette = AshpaTheme.palette
    Column(
        modifier = modifier.fillMaxWidth().padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🌿", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge, color = palette.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        PrimaryButton(text = "تلاش دوباره", onClick = onRetry, modifier = Modifier.widthIn(max = 220.dp))
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "تأیید",
    dismissLabel: String = "انصراف",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = AshpaTheme.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = palette.surface,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall, color = palette.ink) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = palette.muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) palette.danger else palette.terracotta)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(dismissLabel, color = palette.muted) }
        }
    )
}

@Composable
fun QuantityStepper(
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 30
) {
    val palette = AshpaTheme.palette
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(palette.surfaceHigh)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepButton(enabled = value > min, onClick = { onChange((value - 1).coerceAtLeast(min)) }, plus = false)
        Text(
            PersianText.faDigits(value.toString()),
            style = MaterialTheme.typography.titleMedium,
            color = palette.ink,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        StepButton(enabled = value < max, onClick = { onChange((value + 1).coerceAtMost(max)) }, plus = true)
    }
}

@Composable
private fun StepButton(enabled: Boolean, onClick: () -> Unit, plus: Boolean) {
    val palette = AshpaTheme.palette
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (enabled) palette.surface else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(if (plus) "+" else "−", style = MaterialTheme.typography.titleLarge, color = if (enabled) palette.ink else palette.muted.copy(alpha = 0.4f))
    }
}

@Composable
fun AshpaSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = AshpaTheme.palette
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.ink)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.surface,
                checkedTrackColor = palette.forest,
                uncheckedThumbColor = palette.muted,
                uncheckedTrackColor = palette.surfaceHigh
            )
        )
    }
}

@Composable
fun WeekDaySelector(
    weekStart: Long,
    selected: Long,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = AshpaTheme.palette
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        for (offset in 0..6) {
            val day = weekStart + offset
            val selectedDay = day == selected
            val date = JalaliCalendar.dateOfEpochDay(day)
            val jalali = JalaliCalendar.from(date)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selectedDay) palette.forest else palette.surface)
                    .clickable { onSelect(day) }
                    .padding(vertical = 10.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    JalaliCalendar.weekdayName(JalaliCalendar.epochMillisOfEpochDay(day)).take(2),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selectedDay) palette.peach else palette.muted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    PersianText.faDigits(jalali.day.toString()),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selectedDay) Color(0xFFFFFBF2) else palette.ink
                )
            }
        }
    }
}

@Composable
fun SegmentedOptions(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = AshpaTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceHigh)
            .padding(4.dp)
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (selected) palette.surface else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    option,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) palette.ink else palette.muted,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun AshpaSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    val palette = AshpaTheme.palette
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.ink,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Check, null, tint = palette.background, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.background,
                    modifier = Modifier.weight(1f)
                )
                val actionLabel = data.visuals.actionLabel
                if (actionLabel != null) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.peach,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { data.performAction() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InlineNotice(text: String, modifier: Modifier = Modifier, tone: String = "sage") {
    val palette = AshpaTheme.palette
    val background = if (tone == "warm") palette.peach.copy(alpha = 0.35f) else palette.sageSoft
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = palette.ink,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 11.dp)
    )
}

/** بلوک بارگذاری با درخشش نرم؛ جای اسکلت کارت‌ها استفاده می‌شود. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier, corner: Dp = 14.dp) {
    val palette = AshpaTheme.palette
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.surfaceHigh, palette.surface, palette.surfaceHigh),
                    start = Offset(shift * 520f, 0f),
                    end = Offset(shift * 520f + 360f, 360f)
                )
            )
    )
}

@Composable
fun SkeletonRecipeCard(modifier: Modifier = Modifier) {
    val palette = AshpaTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.surface)
            .padding(9.dp)
    ) {
        ShimmerBox(Modifier.size(width = 118.dp, height = 132.dp), corner = 20.dp)
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
            ShimmerBox(Modifier.fillMaxWidth(0.78f).height(16.dp), corner = 8.dp)
            Spacer(Modifier.height(10.dp))
            ShimmerBox(Modifier.fillMaxWidth(0.45f).height(12.dp), corner = 6.dp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(Modifier.width(56.dp).height(20.dp), corner = 8.dp)
                ShimmerBox(Modifier.width(44.dp).height(20.dp), corner = 8.dp)
            }
        }
    }
}

/** با نزدیک‌شدن فهرست به انتها، صفحه بعدی نتایج درخواست می‌شود. */
@Composable
fun InfiniteScrollTrigger(
    listState: LazyListState,
    itemCount: Int,
    onLoadMore: () -> Unit
) {
    LaunchedEffect(listState, itemCount) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .collect { lastVisible ->
                if (itemCount > 0 && lastVisible >= itemCount - 3) onLoadMore()
            }
    }
}

/** نشان گرد با پس‌زمینه ملایم؛ برای آمار و میان‌برهای صفحه خانه. */
@Composable
fun SoftIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    background: Color? = null,
    size: Dp = 38.dp
) {
    val palette = AshpaTheme.palette
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 2.8f))
            .background(background ?: palette.sageSoft),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: palette.forest, modifier = Modifier.size(size * 0.48f))
    }
}

