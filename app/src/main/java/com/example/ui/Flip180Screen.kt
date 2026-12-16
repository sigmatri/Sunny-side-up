package com.example.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Flip180Screen(
    uiState: Flip180UiState,
    onToggleFlip: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onRequestAddTile: () -> Unit,
    onFeedbackShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.tileFeedbackMessage) {
        val message = uiState.tileFeedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onFeedbackShown()
    }

    val colorScheme = MaterialTheme.colorScheme
    val atmosphereColor = if (uiState.isFlipped) {
        colorScheme.primary.copy(alpha = 0.16f)
    } else {
        colorScheme.primary.copy(alpha = 0.08f)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(atmosphereColor, Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.18f),
                            radius = size.maxDimension * 0.65f,
                        ),
                    )
                }
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                HeaderSection()

                RotationDialCard(
                    isFlipped = uiState.isFlipped,
                    hasPermission = uiState.hasOverlayPermission,
                    onClick = {
                        if (uiState.hasOverlayPermission) {
                            onToggleFlip()
                        } else {
                            onOpenOverlaySettings()
                        }
                    },
                )

                PermissionSetupCard(
                    hasPermission = uiState.hasOverlayPermission,
                    onOpenSettings = onOpenOverlaySettings,
                )

                QuickPanelTileCard(
                    supportsOneTapAdd = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    onAddTileClick = onRequestAddTile,
                )

                PrivacyFooter()
            }
        }
    }
}

@Composable
private fun HeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            tonalElevation = 2.dp,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tile_flip_180),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(12.dp)
                    .size(22.dp),
            )
        }
    }
}

@Composable
private fun RotationDialCard(
    isFlipped: Boolean,
    hasPermission: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val rotationDegrees by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "phone_rotation_degrees",
    )

    val dialAccent by animateColorAsState(
        targetValue = if (isFlipped) colorScheme.primary else colorScheme.outline,
        label = "dial_accent_color",
    )

    val cardContainer by animateColorAsState(
        targetValue = if (isFlipped) {
            colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            colorScheme.surface
        },
        label = "dial_card_container",
    )

    val dialContentDesc = stringResource(
        if (isFlipped) R.string.dial_content_desc_flipped else R.string.dial_content_desc_normal,
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = cardContainer,
        tonalElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isFlipped) colorScheme.primary.copy(alpha = 0.5f) else colorScheme.outline.copy(alpha = 0.35f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Live angle pill
            Surface(
                shape = CircleShape,
                color = if (isFlipped) colorScheme.primary else colorScheme.surfaceVariant,
            ) {
                Text(
                    text = stringResource(
                        if (isFlipped) R.string.status_flipped_badge else R.string.status_normal_badge,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFlipped) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Interactive 180-degree mechanical dial
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colorScheme.primary.copy(alpha = if (isFlipped) 0.22f else 0.08f),
                                colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            ),
                        ),
                    )
                    .clickable(
                        role = Role.Switch,
                        onClick = onClick,
                    )
                    .semantics { contentDescription = dialContentDesc }
                    .testTag("flip_180_dial_button"),
                contentAlignment = Alignment.Center,
            ) {
                val tickActiveColor = colorScheme.primary
                val tickIdleColor = colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                val phoneOutlineColor = if (isFlipped) colorScheme.primary else colorScheme.onSurface
                val phoneScreenColor = if (isFlipped) {
                    colorScheme.primary.copy(alpha = 0.16f)
                } else {
                    colorScheme.surface.copy(alpha = 0.85f)
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer subtle ring
                    drawCircle(
                        color = dialAccent.copy(alpha = 0.45f),
                        radius = radius - 4.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // 24 precision degree ticks around dial
                    val tickCount = 24
                    for (i in 0 until tickCount) {
                        val angleDeg = i * (360f / tickCount) - 90f
                        val rad = angleDeg * (PI / 180.0)
                        val isCardinal = i % 6 == 0
                        val outerR = radius - 12.dp.toPx()
                        val innerR = outerR - (if (isCardinal) 11.dp.toPx() else 5.dp.toPx())
                        val start = Offset(
                            x = center.x + (cos(rad) * innerR).toFloat(),
                            y = center.y + (sin(rad) * innerR).toFloat(),
                        )
                        val end = Offset(
                            x = center.x + (cos(rad) * outerR).toFloat(),
                            y = center.y + (sin(rad) * outerR).toFloat(),
                        )
                        drawLine(
                            color = if (isCardinal && (i == 0 || i == 12)) tickActiveColor else tickIdleColor,
                            start = start,
                            end = end,
                            strokeWidth = if (isCardinal) 2.5.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Smoothly rotating phone silhouette
                    rotate(degrees = rotationDegrees, pivot = center) {
                        val phoneW = 54.dp.toPx()
                        val phoneH = 98.dp.toPx()
                        val topLeft = Offset(center.x - phoneW / 2f, center.y - phoneH / 2f)
                        val corner = CornerRadius(12.dp.toPx(), 12.dp.toPx())

                        // Phone body fill
                        drawRoundRect(
                            color = phoneScreenColor,
                            topLeft = topLeft,
                            size = Size(phoneW, phoneH),
                            cornerRadius = corner,
                        )
                        // Phone frame
                        drawRoundRect(
                            color = phoneOutlineColor,
                            topLeft = topLeft,
                            size = Size(phoneW, phoneH),
                            cornerRadius = corner,
                            style = Stroke(width = 3.dp.toPx()),
                        )
                        // Top punch-hole camera dot (S24 Ultra cue)
                        drawCircle(
                            color = tickActiveColor,
                            radius = 3.5.dp.toPx(),
                            center = Offset(center.x, topLeft.y + 11.dp.toPx()),
                        )
                        // Bottom gesture bar
                        drawLine(
                            color = phoneOutlineColor.copy(alpha = 0.65f),
                            start = Offset(center.x - 10.dp.toPx(), topLeft.y + phoneH - 9.dp.toPx()),
                            end = Offset(center.x + 10.dp.toPx(), topLeft.y + phoneH - 9.dp.toPx()),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(
                    when {
                        !hasPermission -> R.string.dial_hint_need_permission
                        isFlipped -> R.string.dial_hint_ready_flipped
                        else -> R.string.dial_hint_ready_normal
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            AnimatedVisibility(
                visible = hasPermission,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onClick,
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("toggle_rotation_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (isFlipped) R.string.action_reset_normal else R.string.action_flip_now,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionSetupCard(
    hasPermission: Boolean,
    onOpenSettings: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (hasPermission) {
                colorScheme.tertiary.copy(alpha = 0.4f)
            } else {
                colorScheme.primary.copy(alpha = 0.45f)
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (hasPermission) colorScheme.tertiaryContainer else colorScheme.primaryContainer,
                    ) {
                        Icon(
                            imageVector = if (hasPermission) Icons.Filled.Check else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (hasPermission) colorScheme.onTertiaryContainer else colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(18.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.step_permission_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = if (hasPermission) colorScheme.tertiaryContainer else colorScheme.errorContainer,
                ) {
                    Text(
                        text = stringResource(
                            if (hasPermission) R.string.badge_granted else R.string.badge_required,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasPermission) colorScheme.onTertiaryContainer else colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = stringResource(R.string.step_permission_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )

            if (hasPermission) {
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manage_permission_button"),
                    contentPadding = PaddingValues(vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.step_permission_button_manage))
                }
            } else {
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grant_permission_button"),
                    contentPadding = PaddingValues(vertical = 14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.step_permission_button_grant))
                }
            }
        }
    }
}

@Composable
private fun QuickPanelTileCard(
    supportsOneTapAdd: Boolean,
    onAddTileClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.secondaryContainer,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tile_flip_180),
                        contentDescription = null,
                        tint = colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.step_tile_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                )
            }

            Text(
                text = stringResource(R.string.step_tile_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )

            if (supportsOneTapAdd) {
                FilledTonalButton(
                    onClick = onAddTileClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_qs_tile_button"),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.step_tile_button_add))
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = colorScheme.surfaceVariant.copy(alpha = 0.65f),
            ) {
                Text(
                    text = stringResource(R.string.step_tile_manual_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun PrivacyFooter() {
    Text(
        text = stringResource(R.string.footer_privacy_note),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
    )
}
