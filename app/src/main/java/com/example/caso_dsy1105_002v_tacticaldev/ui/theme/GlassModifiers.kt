package com.example.caso_dsy1105_002v_tacticaldev.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Modificador Glassmorphic con estética Dark Mode (Rim Light con degradado cian #38BDF8 a blanco translúcido).
 */
fun Modifier.glassmorphic(
    shape: Shape,
    isDarkTheme: Boolean = true,
    elevation: Dp = 10.dp,
    borderWidth: Dp = 1.dp
): Modifier = composed {
    val shadowColor = Color.Black.copy(alpha = 0.6f)

    val rimStartColor = IceCyan.copy(alpha = 0.45f) // #38BDF8
    val rimEndColor = Color.White.copy(alpha = 0.08f)

    this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                colors = listOf(
                    rimStartColor,
                    rimStartColor.copy(alpha = 0.15f),
                    Color.Transparent,
                    rimEndColor
                ),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = shape
        )
}

/**
 * Modificador interactivo que da respuesta táctil sutil al presionar elementos de cristal.
 */
fun Modifier.glassClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        label = "glassScale"
    )

    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}
