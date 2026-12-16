package com.example.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R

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
    val checkerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = MaterialTheme.shapes.small,
                    containerColor = colorScheme.outline,
                    contentColor = colorScheme.surface,
                    modifier = Modifier
                        .padding(12.dp)
                        .border(2.dp, colorScheme.primary),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Subtle retro pixel diner checkerboard backdrop
                    val tilePx = 24.dp.toPx()
                    val cols = (size.width / tilePx).toInt() + 1
                    val rows = (size.height / tilePx).toInt() + 1
                    for (r in 0..rows) {
                        for (c in 0..cols) {
                            if ((r + c) % 2 == 0) {
                                drawRect(
                                    color = checkerColor,
                                    topLeft = Offset(c * tilePx, r * tilePx),
                                    size = Size(tilePx, tilePx),
                                )
                            }
                        }
                    }
                }
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                PixelHeaderSection(isFlipped = uiState.isFlipped)

                PixelFriedEggDialCard(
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

                PixelPermissionCard(
                    hasPermission = uiState.hasOverlayPermission,
                    onOpenSettings = onOpenOverlaySettings,
                )

                PixelQuickPanelCard(
                    supportsOneTapAdd = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    onAddTileClick = onRequestAddTile,
                )

                PixelFooter()
            }
        }
    }
}

@Composable
private fun PixelHeaderSection(isFlipped: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(colorScheme.primaryContainer)
                .border(3.dp, colorScheme.outline),
            contentAlignment = Alignment.Center,
        ) {
            PixelFriedEggSprite(
                rotationDegrees = if (isFlipped) 180f else 0f,
                modifier = Modifier.size(38.dp),
            )
        }
    }
}

@Composable
private fun PixelFriedEggDialCard(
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
        label = "pixel_egg_rotation",
    )

    val skilletContainer by animateColorAsState(
        targetValue = if (isFlipped) {
            colorScheme.primaryContainer
        } else {
            colorScheme.surfaceVariant
        },
        label = "skillet_container_color",
    )

    val dialContentDesc = stringResource(
        if (isFlipped) R.string.dial_content_desc_flipped else R.string.dial_content_desc_normal,
    )

    PixelCard(
        containerColor = colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top status badge
            PixelBadge(
                text = stringResource(
                    if (isFlipped) R.string.status_flipped_badge else R.string.status_normal_badge,
                ),
                containerColor = if (isFlipped) colorScheme.primary else colorScheme.secondaryContainer,
                contentColor = if (isFlipped) colorScheme.onPrimary else colorScheme.onSecondaryContainer,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Interactive pixel skillet square housing the 16x16 fried egg sprite
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .background(skilletContainer)
                    .border(3.dp, colorScheme.outline)
                    .clickable(role = Role.Switch, onClick = onClick)
                    .semantics { contentDescription = dialContentDesc }
                    .testTag("flip_180_dial_button"),
                contentAlignment = Alignment.Center,
            ) {
                // Pixel corner rivets & 0° / 180° orientation markers
                val cornerColor = colorScheme.outline
                val activeDotColor = colorScheme.primary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val px = 6.dp.toPx()
                    val inset = 8.dp.toPx()
                    // 4 crisp pixel corner rivets
                    drawRect(cornerColor, Offset(inset, inset), Size(px, px))
                    drawRect(cornerColor, Offset(size.width - inset - px, inset), Size(px, px))
                    drawRect(cornerColor, Offset(inset, size.height - inset - px), Size(px, px))
                    drawRect(
                        cornerColor,
                        Offset(size.width - inset - px, size.height - inset - px),
                        Size(px, px),
                    )
                    // Top & bottom active indicator bars
                    val barW = 24.dp.toPx()
                    val barH = 4.dp.toPx()
                    drawRect(
                        color = if (!isFlipped) activeDotColor else cornerColor.copy(alpha = 0.25f),
                        topLeft = Offset((size.width - barW) / 2f, inset),
                        size = Size(barW, barH),
                    )
                    drawRect(
                        color = if (isFlipped) activeDotColor else cornerColor.copy(alpha = 0.25f),
                        topLeft = Offset((size.width - barW) / 2f, size.height - inset - barH),
                        size = Size(barW, barH),
                    )
                }

                PixelFriedEggSprite(
                    rotationDegrees = rotationDegrees,
                    modifier = Modifier.size(134.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                    PixelButton(
                        text = stringResource(
                            if (isFlipped) R.string.action_reset_normal else R.string.action_flip_now,
                        ),
                        onClick = onClick,
                        containerColor = if (isFlipped) colorScheme.secondary else colorScheme.primary,
                        contentColor = if (isFlipped) colorScheme.onSecondary else colorScheme.onPrimary,
                        glyph = PixelGlyphType.FLIP,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("toggle_rotation_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun PixelPermissionCard(
    hasPermission: Boolean,
    onOpenSettings: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    PixelCard(
        containerColor = colorScheme.surface,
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
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            if (hasPermission) colorScheme.primary else colorScheme.secondaryContainer,
                        )
                        .border(2.dp, colorScheme.outline),
                    contentAlignment = Alignment.Center,
                ) {
                    PixelGlyph(
                        type = if (hasPermission) PixelGlyphType.CHECK else PixelGlyphType.LOCK,
                        color = if (hasPermission) colorScheme.onPrimary else colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.step_permission_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            PixelBadge(
                text = stringResource(
                    if (hasPermission) R.string.badge_granted else R.string.badge_required,
                ),
                containerColor = if (hasPermission) colorScheme.primaryContainer else colorScheme.errorContainer,
                contentColor = if (hasPermission) colorScheme.onPrimaryContainer else colorScheme.onErrorContainer,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.step_permission_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        PixelButton(
            text = stringResource(
                if (hasPermission) R.string.step_permission_button_manage else R.string.step_permission_button_grant,
            ),
            onClick = onOpenSettings,
            containerColor = if (hasPermission) colorScheme.secondaryContainer else colorScheme.primary,
            contentColor = if (hasPermission) colorScheme.onSecondaryContainer else colorScheme.onPrimary,
            glyph = if (hasPermission) PixelGlyphType.CHECK else PixelGlyphType.LOCK,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(if (hasPermission) "manage_permission_button" else "grant_permission_button"),
        )
    }
}

@Composable
private fun PixelQuickPanelCard(
    supportsOneTapAdd: Boolean,
    onAddTileClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    PixelCard(
        containerColor = colorScheme.surface,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(colorScheme.primaryContainer)
                    .border(2.dp, colorScheme.outline),
                contentAlignment = Alignment.Center,
            ) {
                PixelGlyph(
                    type = PixelGlyphType.PANEL,
                    color = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = stringResource(R.string.step_tile_title),
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.step_tile_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
        )

        if (supportsOneTapAdd) {
            Spacer(modifier = Modifier.height(14.dp))
            PixelButton(
                text = stringResource(R.string.step_tile_button_add),
                onClick = onAddTileClick,
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                glyph = PixelGlyphType.PLUS,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_qs_tile_button"),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorScheme.surfaceVariant)
                .border(2.dp, colorScheme.outline)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = stringResource(R.string.step_tile_manual_hint),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PixelFooter() {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(colorScheme.primary)
                .border(1.dp, colorScheme.outline),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.footer_privacy_note),
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(colorScheme.primary)
                .border(1.dp, colorScheme.outline),
        )
    }
}
