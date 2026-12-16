package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun Flip180Screen(
    uiState: Flip180UiState,
    onToggleFlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val checkerColor = colorScheme.surfaceVariant.copy(alpha = 0.5f)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    // Same retro pixel checkerboard background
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
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // 1. Top center title only: "Sunny Side Up"
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )

                // 2. Center interactive pixelated teflon + sunny side up egg
                PixelSkilletEgg(
                    isFlipped = uiState.isFlipped,
                    onFlipComplete = onToggleFlip,
                )

                // 3. Subtle, small footer credit at the very bottom
                Text(
                    text = stringResource(R.string.footer_credit),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                )
            }
        }
    }
}
