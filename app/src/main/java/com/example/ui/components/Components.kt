package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.DrawAmber
import com.example.ui.theme.LossCoral
import com.example.ui.theme.SteelIce
import com.example.ui.theme.VictoryEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates clean 2-letter initials from a fighter's full name.
 */
fun fighterInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "UF"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

/**
 * Regular octagon Shape for framing fighter portraits and emblems.
 */
object OctagonShape : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density,
    ): androidx.compose.ui.graphics.Outline {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val path = Path()
        for (i in 0 until 8) {
            val angle = (PI / 8.0) + (i * PI / 4.0)
            val x = center.x + radius * cos(angle).toFloat()
            val y = center.y + radius * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

/**
 * Iconic brushed-gold or slate Octagon portrait frame for fighters & officials.
 * Displays the real cached photo when available, gracefully falling back to initials.
 */
@Composable
fun OctagonMonogram(
    name: String,
    isChampion: Boolean,
    isSpecialTitle: Boolean = false,
    size: Dp = 54.dp,
    photoUrl: String = "",
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val outline = MaterialTheme.colorScheme.outline
    val ringColor = when {
        isSpecialTitle -> secondary
        isChampion -> primary
        else -> outline
    }
    val textColor = when {
        isSpecialTitle -> Color(0xFFFFB4B4)
        isChampion -> primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val bgTop = when {
        isSpecialTitle -> secondary.copy(alpha = 0.24f)
        isChampion -> primary.copy(alpha = 0.22f)
        else -> surfaceHigh
    }
    val bgBottom = MaterialTheme.colorScheme.surfaceContainerLowest

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        // Base monogram background (shows while loading or offline)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .clip(OctagonShape)
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = fighterInitials(name),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = (size.value * 0.34f).sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                ),
                color = textColor,
            )
            if (photoUrl.isNotBlank() && !LocalInspectionMode.current) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "$name photo",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        // Crisp Octagon border drawn on top of photo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f - 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val path = Path()
            for (i in 0 until 8) {
                val angle = (PI / 8.0) + (i * PI / 4.0)
                val x = center.x + radius * cos(angle).toFloat()
                val y = center.y + radius * sin(angle).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path = path,
                color = ringColor,
                style = Stroke(width = if (isChampion) 4.4f else 2.5f),
            )
        }
    }
}

/**
 * Rounded-rectangle portrait or landmark photo with TopCenter crop and monogram fallback.
 */
@Composable
fun OrgPhotoFrame(
    name: String,
    photoUrl: String,
    isLandmark: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    @DrawableRes fallbackDrawable: Int? = null,
    modifier: Modifier = Modifier,
) {
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLowest
    val previewPainter = if (fallbackDrawable != null) painterResource(fallbackDrawable) else null

    Box(
        modifier = modifier
            .background(Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.22f), surfaceLow))),
        contentAlignment = Alignment.Center,
    ) {
        if (previewPainter != null) {
            AsyncImage(
                model = fallbackDrawable,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceHigh.copy(alpha = 0.35f)),
            )
        } else {
            Text(
                text = fighterInitials(name),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
            )
        }

        if (photoUrl.isNotBlank() && !LocalInspectionMode.current) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$name photo",
                contentScale = ContentScale.Crop,
                alignment = if (isLandmark) Alignment.Center else Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun RankBeltPill(
    label: String,
    isChampion: Boolean,
    isSpecialTitle: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val container = when {
        isSpecialTitle -> MaterialTheme.colorScheme.secondary
        isChampion -> MaterialTheme.colorScheme.primary
        label == "HOF" || label == "LEGEND" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val content = when {
        isSpecialTitle -> MaterialTheme.colorScheme.onSecondary
        isChampion -> MaterialTheme.colorScheme.onPrimary
        label == "HOF" || label == "LEGEND" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (isChampion) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = if (isChampion && !isSpecialTitle) "CHAMP" else label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = content,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun MethodPill(
    resultType: String,
    modifier: Modifier = Modifier,
) {
    val color = when {
        resultType.contains("KO", ignoreCase = true) -> LossCoral
        resultType.contains("Sub", ignoreCase = true) -> SteelIce
        resultType.contains("Draw", ignoreCase = true) -> DrawAmber
        else -> VictoryEmerald
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Text(
            text = resultType.uppercase(),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
fun HeroBanner(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    height: Dp = 220.dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    val bg = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)),
    ) {
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to bg.copy(alpha = 0.25f),
                        0.45f to bg.copy(alpha = 0.55f),
                        1f to bg,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            content()
        }
    }
}

@Composable
fun RecordBreakdownBar(
    winsKo: Int,
    winsSub: Int,
    winsDec: Int,
    losses: Int,
    modifier: Modifier = Modifier,
) {
    val total = (winsKo + winsSub + winsDec + losses).coerceAtLeast(1)
    val koWeight = (winsKo.toFloat() / total).coerceAtLeast(0f)
    val subWeight = (winsSub.toFloat() / total).coerceAtLeast(0f)
    val decWeight = (winsDec.toFloat() / total).coerceAtLeast(0f)
    val lossWeight = (losses.toFloat() / total).coerceAtLeast(0f)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            if (koWeight > 0f) Box(Modifier.weight(koWeight).fillMaxSize().background(LossCoral))
            if (subWeight > 0f) Box(Modifier.weight(subWeight).fillMaxSize().background(SteelIce))
            if (decWeight > 0f) Box(Modifier.weight(decWeight).fillMaxSize().background(VictoryEmerald))
            if (lossWeight > 0f) Box(Modifier.weight(lossWeight).fillMaxSize().background(MaterialTheme.colorScheme.outline))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LegendDot("KO/TKO", winsKo, LossCoral)
            LegendDot("SUB", winsSub, SteelIce)
            LegendDot("DEC", winsDec, VictoryEmerald)
            LegendDot("LOSS", losses, MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LegendDot(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Text(
            text = "$count $label",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bg)
                    .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}
