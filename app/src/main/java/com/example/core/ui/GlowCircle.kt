package com.example.core.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * High-performance Glassmorphic background modifier.
 * Uses hardware-accelerated blur on API 31+ (Android 12) with immediate fallback to a high-fidelity
 * semi-transparent dark gradient glass styling for older/low-end devices.
 */
fun Modifier.glassmorphic(
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.dp
): Modifier = composed {
    val isHardwareBlurred = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    
    val modifier = if (isHardwareBlurred) {
        Modifier
            .graphicsLayer {
                try {
                    renderEffect = android.graphics.RenderEffect.createBlurEffect(
                        25f, 25f, android.graphics.Shader.TileMode.CLAMP
                    ).asComposeRenderEffect()
                } catch (e: Exception) {
                    // Fallback if rendering effect fails on specific emulator versions
                }
            }
            .background(
                Color(0xFF0F1115).copy(alpha = 0.60f),
                shape = RoundedCornerShape(cornerRadius)
            )
    } else {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1A1D24).copy(alpha = 0.90f),
                    Color(0xFF0D0F12).copy(alpha = 0.95f)
                )
            ),
            shape = RoundedCornerShape(cornerRadius)
        )
    }

    this.then(modifier)
        .border(
            width = borderWidth,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.03f)
                )
            ),
            shape = RoundedCornerShape(cornerRadius)
        )
}

/**
 * GlowCircle: Reusable Design System component.
 * Features a massive interactive circular item that reacts dynamically to focus (TV D-Pad), hover, and pressed states.
 * Under 200ms animation timings are strictly enforced for premium snappy feels (150ms transitions).
 *
 * @param title The main category title.
 * @param icon The category vector icon.
 * @param onClick Triggered when the element is clicked or selected.
 * @param modifier Custom modifiers.
 * @param accentColor Primary glowing color (default to deep blue #0066FF).
 * @param size The size of the inner circle.
 */
@Composable
fun GlowCircle(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFF0066FF),
    size: Dp = 140.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val isActive = isFocused || isHovered || isPressed

    // Timings strictly under 200ms for high-end luxury responsiveness
    val animationSpec = tween<Float>(durationMillis = 150)
    val dpAnimationSpec = tween<Dp>(durationMillis = 150)
    val colorAnimationSpec = tween<Color>(durationMillis = 150)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else if (isActive) 1.12f else 1.0f,
        animationSpec = animationSpec,
        label = "GlowCircleScale"
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else if (isActive) 0.7f else 0.0f,
        animationSpec = animationSpec,
        label = "GlowCircleGlowAlpha"
    )

    val borderThickness by animateDpAsState(
        targetValue = if (isActive) 3.5.dp else 1.5.dp,
        animationSpec = dpAnimationSpec,
        label = "GlowCircleBorder"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isActive) accentColor else Color.White.copy(alpha = 0.15f),
        animationSpec = colorAnimationSpec,
        label = "GlowCircleBorderColor"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isActive) Color.White else Color.White.copy(alpha = 0.7f),
        animationSpec = colorAnimationSpec,
        label = "GlowCircleContentColor"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = if (isActive) 24.dp else 0.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = accentColor,
                    spotColor = accentColor
                )
                .drawWithContent {
                    if (glowAlpha > 0f) {
                        // Drawing an elegant outer glowing halo ring
                        val glowRadius = size.toPx() * 0.12f
                        drawCircle(
                            color = accentColor.copy(alpha = glowAlpha * 0.25f),
                            radius = (size.toPx() / 2f) + glowRadius,
                            center = center
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = glowAlpha * 0.10f),
                            radius = (size.toPx() / 2f) + (glowRadius * 2f),
                            center = center
                        )
                    }
                    drawContent()
                }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (isActive) {
                            listOf(
                                accentColor.copy(alpha = 0.25f),
                                Color(0xFF161920)
                            )
                        } else {
                            listOf(
                                Color(0xFF222632),
                                Color(0xFF12141C)
                            )
                        }
                    )
                )
                .border(
                    width = borderThickness,
                    color = borderColor,
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null, // Disable default ripple to keep custom snappy transition intact
                    role = Role.Button,
                    onClick = onClick
                )
                .hoverable(interactionSource)
                .focusable(interactionSource = interactionSource),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(size * 0.35f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            fontSize = if (isActive) 17.sp else 15.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp,
            modifier = Modifier.graphicsLayer {
                scaleX = if (isActive) 1.05f else 1.0f
                scaleY = if (isActive) 1.05f else 1.0f
            }
        )
    }
}
