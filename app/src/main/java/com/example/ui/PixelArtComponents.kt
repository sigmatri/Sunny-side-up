package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Sharp 8-bit retro card with crisp pixel border and hard offset brown shadow.
 */
@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    shadowColor: Color = MaterialTheme.colorScheme.outline,
    borderWidth: Dp = 3.dp,
    shadowOffset: Dp = 4.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                val offsetPx = shadowOffset.toPx()
                drawRect(
                    color = shadowColor,
                    topLeft = Offset(offsetPx, offsetPx),
                    size = size,
                )
            }
            .background(containerColor)
            .border(width = borderWidth, color = borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content,
        )
    }
}

/**
 * Tactile 8-bit pixel button enforcing >= 48.dp touch target, pixel bevel highlight,
 * dark brown border, and hard block drop shadow.
 */
@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    glyph: PixelGlyphType? = null,
) {
    val shadowOffset = 3.dp
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                val offsetPx = shadowOffset.toPx()
                drawRect(
                    color = borderColor,
                    topLeft = Offset(offsetPx, offsetPx),
                    size = size,
                )
            }
            .background(containerColor)
            .border(width = 3.dp, color = borderColor)
            .drawBehind {
                // Crisp 8-bit inner top & left specular bevel highlight
                val bevel = 3.dp.toPx()
                val highlight = Color.White.copy(alpha = 0.35f)
                drawRect(
                    color = highlight,
                    topLeft = Offset(bevel, bevel),
                    size = Size(size.width - bevel * 2f, bevel),
                )
                drawRect(
                    color = highlight,
                    topLeft = Offset(bevel, bevel),
                    size = Size(bevel, size.height - bevel * 2f),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (glyph != null) {
                PixelGlyph(
                    type = glyph,
                    color = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

/**
 * Crisp sharp-cornered pixel tag badge.
 */
@Composable
fun PixelBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(containerColor)
            .border(width = 2.dp, color = borderColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}

/**
 * Handcrafted 16x16 pixel-art sunny-side-up fried egg ("Telor Ceplok") sprite.
 * Uses strictly yellow, white, and brown pixel blocks with zero blur.
 */
@Composable
fun PixelFriedEggSprite(
    rotationDegrees: Float,
    modifier: Modifier = Modifier,
) {
    val outlineBrown = MaterialTheme.colorScheme.outline
    val crispyCaramel = MaterialTheme.colorScheme.secondary
    val yolkYellow = MaterialTheme.colorScheme.primary
    val yolkDeep = MaterialTheme.colorScheme.tertiary
    val eggWhite = Color.White
    val eggCreamShadow = MaterialTheme.colorScheme.secondaryContainer

    // 16x16 pixel art grid:
    // '.' transparent, 'B' dark brown outline, 'C' crispy brown edge,
    // 'W' egg white, 'S' soft cream shadow, 'Y' sunny yolk, 'D' deep yolk, 'H' white shine
    val sprite = arrayOf(
        ".....BBBBBB.....",
        "...BBWWWWWWBB...",
        "..BWWWWWWWWWWB..",
        ".BWWWWWWWWWWWWB.",
        ".BWWWWBBBBWWWWB.",
        "BWWWWBYYYYBWWWWB",
        "BWWWBYYHHYYBWWWB",
        "BWWWBYYHYYYBWWWB",
        "BWWWBYDYYYYBWWWB",
        "BWWWBYYDYYDBWWWB",
        ".BWWWSBYYDBSWWB.",
        ".BWWWSWBBBBWSWB.",
        "..BWWSSSSSSSSB..",
        "...BBCCSSCCBB...",
        ".....BBBBBB.....",
        "................",
    )

    Canvas(modifier = modifier) {
        val gridSize = 16
        val cell = size.minDimension / gridSize
        val startX = (size.width - cell * gridSize) / 2f
        val startY = (size.height - cell * gridSize) / 2f

        rotate(degrees = rotationDegrees, pivot = center) {
            for (row in 0 until gridSize) {
                val line = sprite[row]
                for (col in 0 until gridSize) {
                    val pixelColor = when (line[col]) {
                        'B' -> outlineBrown
                        'C' -> crispyCaramel
                        'W' -> eggWhite
                        'S' -> eggCreamShadow
                        'Y' -> yolkYellow
                        'D' -> yolkDeep
                        'H' -> eggWhite
                        else -> null
                    }
                    if (pixelColor != null) {
                        // +0.5f overlap eliminates hairline seams during animated rotation
                        drawRect(
                            color = pixelColor,
                            topLeft = Offset(startX + col * cell, startY + row * cell),
                            size = Size(cell + 0.6f, cell + 0.6f),
                        )
                    }
                }
            }
        }
    }
}

enum class PixelGlyphType {
    CHECK,
    LOCK,
    PANEL,
    FLIP,
    PLUS,
}

/**
 * Crisp 8x8 monochrome pixel icons so every icon in the menu stays authentically pixelated.
 */
@Composable
fun PixelGlyph(
    type: PixelGlyphType,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val pattern = when (type) {
        PixelGlyphType.CHECK -> arrayOf(
            "........",
            ".......#",
            "......##",
            ".#...##.",
            ".##.##..",
            "..###...",
            "...#....",
            "........",
        )
        PixelGlyphType.LOCK -> arrayOf(
            "..####..",
            ".#....#.",
            ".#....#.",
            "########",
            "###..###",
            "###..###",
            "########",
            "........",
        )
        PixelGlyphType.PANEL -> arrayOf(
            "###..###",
            "###..###",
            "###..###",
            "........",
            "###..###",
            "###..###",
            "###..###",
            "........",
        )
        PixelGlyphType.FLIP -> arrayOf(
            "..####..",
            ".#...##.",
            "#...###.",
            "........",
            ".###...#",
            ".##...#.",
            "..####..",
            "........",
        )
        PixelGlyphType.PLUS -> arrayOf(
            "...##...",
            "...##...",
            "...##...",
            "########",
            "########",
            "...##...",
            "...##...",
            "...##...",
        )
    }

    Canvas(modifier = modifier) {
        val grid = 8
        val cell = size.minDimension / grid
        val ox = (size.width - cell * grid) / 2f
        val oy = (size.height - cell * grid) / 2f
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                if (pattern[r][c] == '#') {
                    drawRect(
                        color = color,
                        topLeft = Offset(ox + c * cell, oy + r * cell),
                        size = Size(cell + 0.5f, cell + 0.5f),
                    )
                }
            }
        }
    }
}
