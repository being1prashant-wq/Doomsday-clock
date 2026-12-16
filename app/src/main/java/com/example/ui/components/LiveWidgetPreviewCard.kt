package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.CountdownSnapshot
import com.example.model.TimeUnitAnimation
import com.example.model.WidgetFont
import com.example.model.WidgetSizeTier
import com.example.model.WidgetTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

@Composable
fun LiveWidgetPreviewCard(
    config: CountdownConfig,
    snapshot: CountdownSnapshot,
    sizeTier: WidgetSizeTier,
    modifier: Modifier = Modifier,
) {
    val accentColor by animateColorAsState(
        targetValue = Color(config.effectiveAccentArgb()),
        animationSpec = spring(),
        label = "accentColor"
    )
    val primaryText = Color(config.theme.primaryTextArgb)
    val secondaryText = Color(config.theme.secondaryTextArgb)
    val fontFamily = resolveComposeFont(config.font)

    val cornerRadius = when (config.theme) {
        WidgetTheme.GLASSMORPHISM -> 24.dp
        WidgetTheme.AMOLED_BLACK -> 22.dp
        WidgetTheme.NEON_DIGITAL -> 18.dp
        WidgetTheme.MINIMAL_WHITE -> 24.dp
    }

    val backgroundBrush = when (config.theme) {
        WidgetTheme.GLASSMORPHISM -> Brush.linearGradient(
            colors = listOf(Color(0xD910192D), Color(0xC417243E), Color(0xB51E2E4D))
        )
        WidgetTheme.AMOLED_BLACK -> Brush.linearGradient(
            colors = listOf(Color(0xFF000000), Color(0xFF000000))
        )
        WidgetTheme.NEON_DIGITAL -> Brush.linearGradient(
            colors = listOf(Color(0xF2070A16), Color(0xF20B1024), Color(0xF2160A28))
        )
        WidgetTheme.MINIMAL_WHITE -> Brush.linearGradient(
            colors = listOf(Color(0xFFFAFAFA), Color(0xFFFFFFFF))
        )
    }

    val borderColor = when (config.theme) {
        WidgetTheme.GLASSMORPHISM -> Color(0x59E2F1FF)
        WidgetTheme.AMOLED_BLACK -> Color(0xFF262626)
        WidgetTheme.NEON_DIGITAL -> Color(0xCC00F5D4)
        WidgetTheme.MINIMAL_WHITE -> Color(0xFFE2E8F0)
    }

    val daysCardBg = when (config.theme) {
        WidgetTheme.GLASSMORPHISM -> Color(0x2EFFFFFF)
        WidgetTheme.AMOLED_BLACK -> Color(0xFF0E0E10)
        WidgetTheme.NEON_DIGITAL -> Color(0x1F00F5D4)
        WidgetTheme.MINIMAL_WHITE -> Color(0xFFF1F5F9)
    }

    val daysCardBorder = when (config.theme) {
        WidgetTheme.GLASSMORPHISM -> Color(0x40FFFFFF)
        WidgetTheme.AMOLED_BLACK -> Color(0xFF262626)
        WidgetTheme.NEON_DIGITAL -> Color(0x6600F5D4)
        WidgetTheme.MINIMAL_WHITE -> Color(0xFFE2E8F0)
    }

    val formattedChronometer = if (snapshot.isExpired) {
        "00:00:00"
    } else {
        String.format(
            java.util.Locale.ENGLISH,
            "%02d:%02d:%02d",
            snapshot.totalHours,
            snapshot.minutesOfHour,
            snapshot.secondsOfMinute
        )
    }

    val cardWidthFraction = if (sizeTier == WidgetSizeTier.COMPACT) 0.68f else 1f
    val cardPadding = when (sizeTier) {
        WidgetSizeTier.COMPACT -> 14.dp
        WidgetSizeTier.MEDIUM -> 16.dp
        WidgetSizeTier.EXPANDED -> 20.dp
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(cardWidthFraction)
                .clip(RoundedCornerShape(cornerRadius))
                .background(backgroundBrush)
                .border(
                    width = if (config.theme == WidgetTheme.NEON_DIGITAL) 1.5.dp else 1.2.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(cornerRadius)
                )
                .padding(cardPadding)
                .testTag("widget_live_preview_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = config.title.ifBlank { CountdownCalculator.DEFAULT_TITLE },
                            color = primaryText,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = when (sizeTier) {
                                WidgetSizeTier.COMPACT -> 14.sp
                                WidgetSizeTier.MEDIUM -> 16.sp
                                WidgetSizeTier.EXPANDED -> 20.sp
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (sizeTier == WidgetSizeTier.EXPANDED) {
                            Text(
                                text = CountdownCalculator.formatTargetShort(
                                    config.targetTimeMillis,
                                    config.timezoneId
                                ),
                                color = secondaryText,
                                fontFamily = fontFamily,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (sizeTier == WidgetSizeTier.COMPACT) {
                        val badgeText = if (snapshot.isExpired) "EXP" else "${snapshot.days.toString().padStart(2, '0')}D"
                        val badgeColor = if (snapshot.isExpired) Color(0xFFFDA4AF) else accentColor
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(badgeColor.copy(alpha = 0.16f))
                                .border(0.8.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            RollingDigitsText(
                                text = badgeText,
                                color = badgeColor,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                animation = config.animation
                            )
                        }
                    } else {
                        val statusText = if (snapshot.isExpired) "EXPIRED" else "LIVE"
                        val statusColor = if (snapshot.isExpired) Color(0xFFFDA4AF) else accentColor
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(statusColor.copy(alpha = 0.16f))
                                .border(0.8.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = statusText,
                                color = statusColor,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Configure widget icon",
                            tint = secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (sizeTier == WidgetSizeTier.COMPACT) 8.dp else 12.dp))

                AnimatedContent(
                    targetState = snapshot.isExpired,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = spring())) togetherWith
                            fadeOut(tween(180))
                    },
                    label = "expiredStateTransition"
                ) { isExpired ->
                if (isExpired) {
                    // Bold Expired Banner with Clear Status Badge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xE69F1239), Color(0xE6DC2626))
                                )
                            )
                            .border(1.dp, Color(0x99FDA4AF), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("expired_banner_preview")
                    ) {
                        if (sizeTier == WidgetSizeTier.EXPANDED) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = Color(0xFFFFE4E6),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ZERO HOUR REACHED",
                                        color = Color(0xFFFFE4E6),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "00:00:00",
                                    color = Color.White,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp
                                )
                                Text(
                                    text = "Countdown complete · Tap to reset target",
                                    color = Color(0xFFFECDD3),
                                    fontFamily = PlusJakartaFamily,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ZERO HOUR REACHED",
                                        color = Color(0xFFFFE4E6),
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                    if (sizeTier == WidgetSizeTier.MEDIUM) {
                                        Text(
                                            text = "Countdown complete · Tap to reset",
                                            color = Color(0xFFFECDD3),
                                            fontFamily = PlusJakartaFamily,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = "00:00:00",
                                    color = Color.White,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (sizeTier == WidgetSizeTier.COMPACT) 17.sp else 21.sp
                                )
                            }
                        }
                    }
                } else {
                    // Active Running Chronometer Preview
                    when (sizeTier) {
                        WidgetSizeTier.COMPACT -> {
                            RollingDigitsText(
                                text = formattedChronometer,
                                color = primaryText,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                animation = config.animation
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = CountdownCalculator.formatTargetShort(
                                    config.targetTimeMillis,
                                    config.timezoneId
                                ),
                                color = secondaryText,
                                fontFamily = PlusJakartaFamily,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        WidgetSizeTier.MEDIUM, WidgetSizeTier.EXPANDED -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(daysCardBg)
                                        .border(0.8.dp, daysCardBorder, RoundedCornerShape(14.dp))
                                        .padding(
                                            horizontal = if (sizeTier == WidgetSizeTier.EXPANDED) 18.dp else 14.dp,
                                            vertical = if (sizeTier == WidgetSizeTier.EXPANDED) 12.dp else 8.dp
                                        ),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    RollingDigitsText(
                                        text = snapshot.days.toString().padStart(2, '0'),
                                        color = accentColor,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (sizeTier == WidgetSizeTier.EXPANDED) 32.sp else 26.sp,
                                        animation = config.animation
                                    )
                                    Text(
                                        text = if (snapshot.days == 1L) "DAY LEFT" else "DAYS LEFT",
                                        color = secondaryText,
                                        fontFamily = PlusJakartaFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    RollingDigitsText(
                                        text = formattedChronometer,
                                        color = primaryText,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (sizeTier == WidgetSizeTier.EXPANDED) 34.sp else 28.sp,
                                        animation = config.animation
                                    )
                                    Text(
                                        text = "HH:MM:SS · LIVE CHRONOMETER",
                                        color = secondaryText.copy(alpha = 0.85f),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 9.sp,
                                        maxLines = 1
                                    )
                                    if (sizeTier == WidgetSizeTier.MEDIUM) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = CountdownCalculator.formatTargetShort(
                                                config.targetTimeMillis,
                                                config.timezoneId
                                            ),
                                            color = secondaryText,
                                            fontFamily = PlusJakartaFamily,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
fun LiveBreakdownStrip(
    snapshot: CountdownSnapshot,
    accentArgb: Int,
    animation: TimeUnitAnimation,
    modifier: Modifier = Modifier,
) {
    val accent = Color(accentArgb)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_dhms_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BreakdownUnitCard(
            value = snapshot.days.toString().padStart(2, '0'),
            label = "DAYS",
            accent = accent,
            animation = animation,
            modifier = Modifier.weight(1f)
        )
        BreakdownUnitCard(
            value = snapshot.hoursOfDay.toString().padStart(2, '0'),
            label = "HOURS",
            accent = accent,
            animation = animation,
            modifier = Modifier.weight(1f)
        )
        BreakdownUnitCard(
            value = snapshot.minutesOfHour.toString().padStart(2, '0'),
            label = "MINS",
            accent = accent,
            animation = animation,
            modifier = Modifier.weight(1f)
        )
        BreakdownUnitCard(
            value = snapshot.secondsOfMinute.toString().padStart(2, '0'),
            label = "SECS",
            accent = accent,
            animation = animation,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BreakdownUnitCard(
    value: String,
    label: String,
    accent: Color,
    animation: TimeUnitAnimation,
    modifier: Modifier = Modifier,
) {
    var previousValue by remember { mutableStateOf<String?>(null) }
    var isTicking by remember { mutableStateOf(false) }

    LaunchedEffect(value, animation) {
        if (animation != TimeUnitAnimation.NONE && previousValue != null && previousValue != value) {
            isTicking = true
            delay(if (animation == TimeUnitAnimation.QUICK_DRUM_ROLL_DOWN) 140L else 240L)
            isTicking = false
        } else {
            isTicking = false
        }
        previousValue = value
    }

    val borderColor by animateColorAsState(
        targetValue = if (isTicking) accent.copy(alpha = 0.85f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "unitBorderColor"
    )
    val surfaceColor by animateColorAsState(
        targetValue = if (isTicking) accent.copy(alpha = 0.14f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "unitSurfaceColor"
    )
    val targetPulse = when {
        !isTicking -> 1.0f
        animation == TimeUnitAnimation.PULSE_SCALE -> 1.05f
        animation == TimeUnitAnimation.NONE -> 1.0f
        else -> 1.025f
    }
    val pulseScale by animateFloatAsState(
        targetValue = targetPulse,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "unitPulseScale"
    )

    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = pulseScale
            scaleY = pulseScale
        },
        shape = RoundedCornerShape(14.dp),
        color = surfaceColor,
        border = androidx.compose.foundation.BorderStroke(
            width = if (isTicking) 1.4.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RollingDigitsText(
                text = value,
                color = accent,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                animation = animation
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RollingDigitsText(
    text: String,
    color: Color,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: TextUnit,
    animation: TimeUnitAnimation = TimeUnitAnimation.QUICK_DRUM_ROLL_DOWN,
    modifier: Modifier = Modifier,
) {
    val style = TextStyle(
        color = color,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        fontFeatureSettings = "tnum"
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEachIndexed { index, ch ->
            // Key from the right so growing/shrinking hour counts keep digit places stable
            val placeKey = text.length - 1 - index
            key(placeKey) {
                if (ch.isDigit()) {
                    AnimatedContent(
                        targetState = ch,
                        transitionSpec = {
                            val spec = when (animation) {
                                TimeUnitAnimation.QUICK_DRUM_ROLL_DOWN -> {
                                    (slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessHigh
                                        )
                                    ) { height -> -height } + fadeIn(tween(90))) togetherWith
                                        (slideOutVertically(
                                            animationSpec = tween(110)
                                        ) { height -> height } + fadeOut(tween(80)))
                                }
                                TimeUnitAnimation.VERTICAL_ROLL -> {
                                    (slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { height -> height } + fadeIn(tween(180))) togetherWith
                                        (slideOutVertically(
                                            animationSpec = tween(180)
                                        ) { height -> -height } + fadeOut(tween(140)))
                                }
                                TimeUnitAnimation.FLIP_DOWN -> {
                                    (slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    ) { height -> -height } + scaleIn(
                                        initialScale = 0.88f,
                                        animationSpec = tween(180)
                                    ) + fadeIn(tween(160))) togetherWith
                                        (slideOutVertically(
                                            animationSpec = tween(170)
                                        ) { height -> height } + fadeOut(tween(130)))
                                }
                                TimeUnitAnimation.PULSE_SCALE -> {
                                    (scaleIn(
                                        initialScale = 0.68f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    ) + fadeIn(tween(170))) togetherWith
                                        (scaleOut(
                                            targetScale = 1.2f,
                                            animationSpec = tween(150)
                                        ) + fadeOut(tween(130)))
                                }
                                TimeUnitAnimation.GLIDE_CROSSFADE -> {
                                    fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                                }
                                TimeUnitAnimation.NONE -> {
                                    EnterTransition.None togetherWith ExitTransition.None
                                }
                            }
                            spec using SizeTransform(clip = true)
                        },
                        label = "rollingDigit_${animation.storageKey}_$placeKey"
                    ) { digit ->
                        Text(
                            text = digit.toString(),
                            style = style,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = ch.toString(),
                        style = style,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

fun resolveComposeFont(font: WidgetFont): FontFamily {
    return when (font) {
        WidgetFont.JETBRAINS_MONO -> JetBrainsMonoFamily
        WidgetFont.SPACE_GROTESK -> SpaceGroteskFamily
        WidgetFont.PLUS_JAKARTA -> PlusJakartaFamily
    }
}
