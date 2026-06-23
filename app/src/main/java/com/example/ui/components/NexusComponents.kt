package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Premium glassmorphic color design system.
 */
object GlassTheme {
    val DeepBackground = Color(0xFF0B0A0F)  // Ultra dark amethyst/charcoal black
    val DarkSurface = Color(0xFF1C1B1F)     // Secondary background
    val BrightBlue = Color(0xFFD0BCFF)      // Elegant Lavender Primary Accent
    val NeonEmerald = Color(0xFF381E72)     // Deep Purple Supporting Accent
    val NeonOrange = Color(0xFF4A4458)      // Muted Purple Tertiary Accent
    val CyberPurple = Color(0xFF8B5CF6)     // Digital Ultraviolet
    val WhiteTranslucent = Color(0x0DFFFFFF)// 5% Translucent white / Glass element
    val StrokeTranslucent = Color(0x1AFFFFFF)// 10% Translucent border / Glass border
    val PrimaryText = Color(0xFFE4E2E6)     // High-contrast grey-white text
    val SecondaryText = Color(0xFF938F99)   // Medium-contrast purple-grey text
}

/**
 * Custom Glassmorphic container with custom inner border shadows and gradient brush accents.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = GlassTheme.StrokeTranslucent,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val baseModifier = modifier
        .clip(RoundedCornerShape(20.dp))
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0x14FFFFFF),
                    Color(0x07FFFFFF)
                )
            )
        )
        .border(1.dp, borderColor, RoundedCornerShape(20.dp))
        .shadow(
            elevation = 0.dp,
            shape = RoundedCornerShape(20.dp),
            clip = false
        )

    val clickableModifier = if (onClick != null) {
        baseModifier.clickable { onClick() }
    } else {
        baseModifier
    }

    Column(
        modifier = clickableModifier.padding(20.dp),
        content = content
    )
}

/**
 * Extends basic layout elements to ensure clean building.
 */
@Composable
fun ColumnScopeContainer(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(modifier = modifier, content = content)
}

/**
 * Category-colored pill tags to improve readability of event tracks instantly.
 */
@Composable
fun CategoryPill(category: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (category.lowercase()) {
        "keynote" -> Pair(Color(0x21D0BCFF), GlassTheme.BrightBlue) // Elegant lavender Accent
        "technical" -> Pair(Color(0x218B5CF6), GlassTheme.CyberPurple) // Digital ultraviolet Accent
        "hackathon" -> Pair(Color(0x21381E72), Color(0xFFD0BCFF)) // Dark purple frame with lavender text
        "networking" -> Pair(Color(0x214A4458), GlassTheme.PrimaryText) // Slate pill with bright text
        else -> Pair(GlassTheme.WhiteTranslucent, GlassTheme.SecondaryText)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .border(1.dp, textColor.copy(alpha = 0.3f), RoundedCornerShape(50.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = category.uppercase(),
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

/**
 * Beautiful, custom Canvas-drawn Doughnut ring visualizing active workspace statistics.
 * Avoids heavy charting packages, loads instantly, looks stunning in Dark Glass style.
 */
@Composable
fun DynamicDoughnutChart(
    keynotePercent: Float = 0.20f,
    techPercent: Float = 0.45f,
    networkingPercent: Float = 0.20f,
    hackathonPercent: Float = 0.15f,
    modifier: Modifier = Modifier
) {
    var animationTriggered by remember { mutableStateOf(false) }
    val animatedFactor by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(1200),
        label = "chart_progress"
    )

    LaunchedEffect(Unit) {
        animationTriggered = true
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 14.dp.toPx()
                val sizeVal = size.minDimension - strokeWidth
                val offset = strokeWidth / 2f
                val drawSize = Size(sizeVal, sizeVal)

                var startAngle = -90f

                // Draw Keynote Segment
                val sweep1 = keynotePercent * 360f * animatedFactor
                drawArc(
                    color = GlassTheme.CyberPurple,
                    startAngle = startAngle,
                    sweepAngle = sweep1,
                    useCenter = false,
                    topLeft = Offset(offset, offset),
                    size = drawSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                startAngle += keynotePercent * 360f

                // Draw Tech Segment
                val sweep2 = techPercent * 360f * animatedFactor
                drawArc(
                    color = GlassTheme.BrightBlue,
                    startAngle = startAngle,
                    sweepAngle = sweep2,
                    useCenter = false,
                    topLeft = Offset(offset, offset),
                    size = drawSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                startAngle += techPercent * 360f

                // Draw Networking Segment
                val sweep3 = networkingPercent * 360f * animatedFactor
                drawArc(
                    color = GlassTheme.NeonEmerald,
                    startAngle = startAngle,
                    sweepAngle = sweep3,
                    useCenter = false,
                    topLeft = Offset(offset, offset),
                    size = drawSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                startAngle += networkingPercent * 360f

                // Draw Hackathon Segment
                val sweep4 = hackathonPercent * 360f * animatedFactor
                drawArc(
                    color = GlassTheme.NeonOrange,
                    startAngle = startAngle,
                    sweepAngle = sweep4,
                    useCenter = false,
                    topLeft = Offset(offset, offset),
                    size = drawSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "8.2k+",
                    color = GlassTheme.PrimaryText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Attune Rate",
                    color = GlassTheme.SecondaryText,
                    fontSize = 10.sp
                )
            }
        }

        // Legends
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(start = 12.dp)
        ) {
            LegendRow(color = GlassTheme.CyberPurple, label = "Keynotes (20%)")
            Spacer(modifier = Modifier.height(6.dp))
            LegendRow(color = GlassTheme.BrightBlue, label = "Technical (45%)")
            Spacer(modifier = Modifier.height(6.dp))
            LegendRow(color = GlassTheme.NeonEmerald, label = "Networking (20%)")
            Spacer(modifier = Modifier.height(6.dp))
            LegendRow(color = GlassTheme.NeonOrange, label = "Hackathons (15%)")
        }
    }
}

@Composable
fun LegendRow(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = GlassTheme.SecondaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Animated Radial gauge representing the matchmaking score.
 */
@Composable
fun MatchArcGauge(
    score: Int,
    modifier: Modifier = Modifier
) {
    var animationTriggered by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationTriggered) score / 100f else 0f,
        animationSpec = tween(1500),
        label = "gauge_progress"
    )

    LaunchedEffect(score) {
        animationTriggered = true
    }

    Box(
        modifier = modifier.size(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 9.dp.toPx()
            val sizeVal = size.minDimension - strokeWidth
            val offset = strokeWidth / 2f
            val drawSize = Size(sizeVal, sizeVal)

            // Draw clean background grey track
            drawArc(
                color = Color(0x1BFFFFFF),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(offset, offset),
                size = drawSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Choose color based on score level using Sophisticated Dark accents
            val arcColor = when {
                score >= 90 -> GlassTheme.BrightBlue     // Elegant lavender
                score >= 75 -> GlassTheme.CyberPurple    // Ultraviolet splash
                else -> GlassTheme.NeonOrange            // Muted slate purple
            }

            // Draw glowing progress arc
            drawArc(
                color = arcColor,
                startAngle = 135f,
                sweepAngle = 270f * animatedProgress,
                useCenter = false,
                topLeft = Offset(offset, offset),
                size = drawSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score%",
                color = GlassTheme.PrimaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif
            )
            Text(
                text = "MATCH",
                color = GlassTheme.SecondaryText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}
