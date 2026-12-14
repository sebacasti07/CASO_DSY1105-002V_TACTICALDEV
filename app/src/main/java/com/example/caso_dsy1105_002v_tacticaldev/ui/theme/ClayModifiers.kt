package com.example.caso_dsy1105_002v_tacticaldev.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
 * Modificador Claymorphic que simula volumen 3D tipo arcilla con sombras exteriores y bisel interior.
 */
fun Modifier.claymorphic(
    shape: Shape,
    backgroundColor: Color = Color(0xFFF4F3FA),
    elevation: Dp = 10.dp,
    lightShadowColor: Color = Color.White.copy(alpha = 0.9f),
    darkShadowColor: Color = Color(0xFF8B9BB4).copy(alpha = 0.3f),
    borderWidth: Dp = 1.5.dp
): Modifier = this
    // Sombra exterior difusa y tintada
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = darkShadowColor,
        spotColor = darkShadowColor
    )
    .background(backgroundColor, shape)
    // Bisel/sombra interior simulada mediante gradiente
    .border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                lightShadowColor,
                lightShadowColor.copy(alpha = 0.2f),
                Color.Transparent,
                darkShadowColor.copy(alpha = 0.1f),
                darkShadowColor
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        ),
        shape = shape
    )

/**
 * Modificador interactivo que hunde el elemento de arcilla al presionarlo (escala suave).
 */
fun Modifier.clayClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        label = "clayScale"
    )

    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null, // Sin ripple estándar para mantener la estética claymorphic limpia
            enabled = enabled,
            onClick = onClick
        )
}
