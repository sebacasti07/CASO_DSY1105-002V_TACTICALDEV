package com.example.caso_dsy1105_002v_tacticaldev.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun BoxScope.GlassBackgroundLayer(
    shape: Shape,
    isDarkTheme: Boolean = true,
    blurRadius: Dp = 16.dp
) {
    val glassSurfaceColor = GlassDarkSurface.copy(alpha = 0.55f)

    val blurModifier: Modifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(blurRadius)
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .matchParentSize()
            .then(blurModifier)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.12f),
                        glassSurfaceColor,
                        Color.Black.copy(alpha = 0.3f)
                    )
                ),
                shape = shape
            )
    )
}

/**
 * Tarjeta con efecto Deep Dark Glassmorphism.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(24.dp),
    isDarkTheme: Boolean = true,
    elevation: Dp = 10.dp,
    content: @Composable () -> Unit
) {
    val clickableModifier = if (onClick != null) {
        Modifier.glassClickable(enabled = true, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .glassmorphic(
                shape = shape,
                isDarkTheme = isDarkTheme,
                elevation = elevation
            )
            .then(clickableModifier)
    ) {
        GlassBackgroundLayer(shape = shape, isDarkTheme = isDarkTheme)
        content()
    }
}

/**
 * Botón principal con gradiente vibrante de azul eléctrico a cian.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(20.dp),
    isDarkTheme: Boolean = true,
    accentColor: Color = Color.Unspecified,
    elevation: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .glassmorphic(
                shape = shape,
                isDarkTheme = isDarkTheme,
                elevation = if (enabled) elevation else 2.dp
            )
            .glassClickable(enabled = enabled, onClick = onClick)
    ) {
        val bgBrush = if (accentColor != Color.Unspecified) {
            Brush.horizontalGradient(
                colors = if (enabled) {
                    listOf(accentColor, accentColor.copy(alpha = 0.8f))
                } else {
                    listOf(accentColor.copy(alpha = 0.4f), accentColor.copy(alpha = 0.3f))
                }
            )
        } else {
            Brush.horizontalGradient(
                colors = if (enabled) {
                    listOf(ElectricBlue, IceCyan)
                } else {
                    listOf(ElectricBlue.copy(alpha = 0.4f), IceCyan.copy(alpha = 0.4f))
                }
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(bgBrush, shape)
        )
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    GlassButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TacticalPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    GlassPrimaryButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, isLoading = isLoading)
}

@Composable
fun GlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .glassmorphic(shape = RoundedCornerShape(20.dp), elevation = 4.dp)
            .glassClickable(enabled = enabled, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(GlassDarkSurface.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
        )
        Box(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = IceCyan,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TacticalOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    GlassOutlinedButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled)
}

/**
 * Botón de icono circular con estilo Deep Dark Glassmorphic.
 */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    isDarkTheme: Boolean = true,
    elevation: Dp = 6.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .glassmorphic(
                shape = shape,
                isDarkTheme = isDarkTheme,
                elevation = elevation
            )
            .glassClickable(enabled = enabled, onClick = onClick)
    ) {
        GlassBackgroundLayer(shape = shape, isDarkTheme = isDarkTheme, blurRadius = 8.dp)
        Box(
            modifier = Modifier.padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/**
 * Barra superior Glassmorphic (Dark Mode).
 */
@Composable
fun GlassTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    isDarkTheme: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassmorphic(
                shape = RoundedCornerShape(
                    bottomStart = 28.dp,
                    bottomEnd = 28.dp,
                    topStart = 0.dp,
                    topEnd = 0.dp
                ),
                isDarkTheme = isDarkTheme,
                elevation = 12.dp
            )
    ) {
        GlassBackgroundLayer(
            shape = RoundedCornerShape(
                bottomStart = 28.dp,
                bottomEnd = 28.dp,
                topStart = 0.dp,
                topEnd = 0.dp
            ),
            isDarkTheme = isDarkTheme
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    navigationIcon?.invoke()
                    title()
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions
                )
            }
        }
      }
    }

    @Composable
    fun TacticalTopBar(
        title: String,
        modifier: Modifier = Modifier,
        navigationIcon: @Composable (() -> Unit)? = null,
        actions: @Composable RowScope.() -> Unit = {}
    ) {
        GlassTopBar(
            title = {
                Text(
                    text = title,
                    color = GlassTextPrimary,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
            },
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions
        )
    }

    /**
     * Barra de navegación inferior Glassmorphic (Dark Mode).
     */
    @Composable
    fun GlassBottomBar(
        modifier: Modifier = Modifier,
        isDarkTheme: Boolean = true,
        content: @Composable RowScope.() -> Unit
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .glassmorphic(
                    shape = RoundedCornerShape(
                        topStart = 28.dp,
                        topEnd = 28.dp,
                        bottomStart = 0.dp,
                        bottomEnd = 0.dp
                    ),
                    isDarkTheme = isDarkTheme,
                    elevation = 16.dp
                )
        ) {
            GlassBackgroundLayer(
                shape = RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                ),
                isDarkTheme = isDarkTheme
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }

    @Composable
    fun TacticalBottomBar(
        modifier: Modifier = Modifier,
        content: @Composable RowScope.() -> Unit
    ) {
        GlassBottomBar(modifier = modifier, content = content)
    }

    /**
     * Campo de texto con estilo Deep Dark Glassmorphic.
     */
    @Composable
    fun GlassTextField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        readOnly: Boolean = false,
        label: @Composable (() -> Unit)? = null,
        placeholder: @Composable (() -> Unit)? = null,
        leadingIcon: @Composable (() -> Unit)? = null,
        trailingIcon: @Composable (() -> Unit)? = null,
        singleLine: Boolean = true,
        isError: Boolean = false,
        visualTransformation: VisualTransformation = VisualTransformation.None,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
        keyboardActions: KeyboardActions = KeyboardActions.Default,
        shape: Shape = RoundedCornerShape(20.dp),
        isDarkTheme: Boolean = true
    ) {
        Box(
            modifier = modifier
                .glassmorphic(
                    shape = shape,
                    isDarkTheme = isDarkTheme,
                    elevation = 4.dp
                )
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xFF090E1A).copy(alpha = 0.6f), shape)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = readOnly,
                    label = label,
                    placeholder = placeholder,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    singleLine = singleLine,
                    isError = isError,
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    textStyle = TextStyle(
                        color = GlassTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        errorContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                        cursorColor = IceCyan,
                        focusedLabelColor = IceCyan,
                        unfocusedLabelColor = GlassTextSecondary
                    )
                )
            }
        }
    }

    @Composable
    fun TacticalTextField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier = Modifier,
        readOnly: Boolean = false,
        isError: Boolean = false,
        errorMessage: String? = null,
        leadingIcon: @Composable (() -> Unit)? = null,
        trailingIcon: @Composable (() -> Unit)? = null,
        singleLine: Boolean = true,
        visualTransformation: VisualTransformation = VisualTransformation.None,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
        keyboardActions: KeyboardActions = KeyboardActions.Default
    ) {
        Column(modifier = modifier) {
            GlassTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                readOnly = readOnly,
                label = {
                    Text(
                        text = label,
                        color = GlassTextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                singleLine = singleLine,
                isError = isError,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions
            )
            if (isError && errorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = errorMessage,
                    color = RedSemantic,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }

    @Composable
    fun StatusBadge(
        text: String,
        statusColor: Color,
        maxLines: Int = 1,
        softWrap: Boolean = false
    ) {
        Box(
            modifier = Modifier
                .glassmorphic(shape = RoundedCornerShape(12.dp), elevation = 2.dp)
                .background(statusColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = text,
                color = statusColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = maxLines,
                softWrap = softWrap
            )
        }
    }
