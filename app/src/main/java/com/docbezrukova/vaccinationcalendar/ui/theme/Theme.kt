package com.docbezrukova.vaccinationcalendar.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

object AppColors {
    val Bg = Color(0xFFFAF5EE)
    val Card = Color(0xFFFFFDF9)
    val SurfaceAlt = Color(0xFFF3EAE0)
    val HeaderBg = Color(0xFFF6EDE3)
    val Ink = Color(0xFF4E3B31)
    val InkSoft = Color(0xFF7A6356)
    val Line = Color(0xFFE5D9CE)

    val SageBg = Color(0xFFDCECD9)
    val SageDeep = Color(0xFF9FC0A0)
    val SageText = Color(0xFF274A2C)

    val BlushBg = Color(0xFFF9DCD5)
    val BlushDeep = Color(0xFFDF9E90)
    val BlushText = Color(0xFF85382B)

    val BothBorder = Color(0xFFB49A8D)
    val BothDivider = Color(0xFF8F7668)
    val DoneRing = Color(0xFF2B7A3E)
}

private val LightColors = lightColorScheme(
    primary = AppColors.Ink,
    onPrimary = AppColors.Card,
    secondary = AppColors.SageText,
    onSecondary = AppColors.Card,
    tertiary = AppColors.BlushText,
    background = AppColors.Bg,
    onBackground = AppColors.Ink,
    surface = AppColors.Card,
    onSurface = AppColors.Ink,
    surfaceVariant = AppColors.SurfaceAlt,
    onSurfaceVariant = AppColors.InkSoft,
    outline = AppColors.Line
)

@Composable
fun VaccinationCalendarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}

@Composable
fun PaymentPillBox(
    payment: String,
    isDone: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val borderColor = when {
        isDone -> AppColors.DoneRing
        payment == "free" -> AppColors.SageDeep
        payment == "paid" -> AppColors.BlushDeep
        else -> AppColors.BothBorder
    }
    val borderWidth = if (isDone) 2.dp else 1.2.dp

    val bgModifier = when (payment) {
        "free" -> Modifier.background(AppColors.SageBg, shape)
        "paid" -> Modifier.background(AppColors.BlushBg, shape)
        else -> Modifier.drawBehind {
            val w = size.width
            val h = size.height
            val topLeft = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(0f, h)
                close()
            }
            val bottomRight = Path().apply {
                moveTo(w, 0f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(topLeft, Color(0xFFD8EBD8))
            drawPath(bottomRight, Color(0xFFF8CFC6))
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .then(bgModifier)
            .border(BorderStroke(borderWidth, borderColor), shape),
        content = content
    )
}
