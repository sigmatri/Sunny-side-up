package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EggCreamShade
import com.example.ui.theme.EggCrispyBrown
import com.example.ui.theme.EggYolkBright
import com.example.ui.theme.EggYolkDeep
import com.example.ui.theme.EggYolkFlippedWarm
import com.example.ui.theme.HandleLightBrown
import com.example.ui.theme.HandleWoodBrown
import com.example.ui.theme.PanBodyBrown
import com.example.ui.theme.PanDarkBrown
import com.example.ui.theme.PanHighlightBrown
import com.example.ui.theme.PanInnerBrown
import com.example.ui.theme.PanRimBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

/**
 * Interactive 8-bit pixel-art frying pan (teflon) with a sizzling Sunny Side Up egg.
 * - Idle: subtle oil sizzle bubbles and soft rising pixel steam (no fire).
 * - Tap: chef pan-shake / wrist-flick animation that launches the egg into the air,
 *   flips it over mid-air, and catches it back in the pan with a sizzle bounce.
 */
@Composable
fun PixelSkilletEgg(
    isFlipped: Boolean,
    onFlipComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var isAnimating by remember { mutableStateOf(false) }
    var visualEggFlipped by remember { mutableStateOf(isFlipped) }

    // Sync visual face when external state changes (e.g. from Quick Settings tile)
    LaunchedEffect(isFlipped) {
        if (!isAnimating) {
            visualEggFlipped = isFlipped
        }
    }

    // Idle frying loop (oil sizzle pops + gentle steam puffs, no fire)
    val infiniteTransition = rememberInfiniteTransition(label = "frying_sizzle")
    val sizzlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sizzle_phase",
    )
    val steamPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "steam_phase",
    )

    // Pan toss & egg flip animatables
    val panOffsetX = remember { Animatable(0f) }
    val panOffsetY = remember { Animatable(0f) }
    val panTiltDeg = remember { Animatable(0f) }
    val eggJumpY = remember { Animatable(0f) }
    val eggScale = remember { Animatable(1f) }
    val eggFlipScaleY = remember { Animatable(1f) }
    val eggSpinDeg = remember { Animatable(0f) }
    val landingSplash = remember { Animatable(0f) }

    fun triggerPanToss() {
        if (isAnimating) return
        scope.launch {
            isAnimating = true
            val targetFlipped = !visualEggFlipped

            // 1. Quick chef pan shake / wind-up down-back
            launch { panOffsetX.animateTo(-10f, tween(80, easing = FastOutSlowInEasing)) }
            launch { panOffsetY.animateTo(12f, tween(80, easing = FastOutSlowInEasing)) }
            panTiltDeg.animateTo(-7f, tween(80, easing = FastOutSlowInEasing))

            // 2. Snap pan forward-up to toss the egg
            launch { panOffsetX.animateTo(10f, tween(95, easing = FastOutSlowInEasing)) }
            launch { panOffsetY.animateTo(-14f, tween(95, easing = FastOutSlowInEasing)) }
            launch { panTiltDeg.animateTo(9f, tween(95, easing = FastOutSlowInEasing)) }

            // 3. Egg launches upward & flips mid-air while pan settles ready to catch
            val eggJob = launch {
                launch {
                    eggJumpY.animateTo(-72f, tween(210, easing = FastOutSlowInEasing))
                    eggJumpY.animateTo(0f, tween(210, easing = FastOutLinearInEasing))
                }
                launch {
                    eggScale.animateTo(1.24f, tween(210, easing = FastOutSlowInEasing))
                    eggScale.animateTo(1.0f, tween(210, easing = FastOutLinearInEasing))
                }
                launch {
                    eggSpinDeg.animateTo(16f, tween(210, easing = FastOutSlowInEasing))
                    eggSpinDeg.animateTo(0f, tween(210, easing = FastOutLinearInEasing))
                }
                // Flip through 0 scaleY at apex to swap Sunny Side Up <-> Flipped face
                eggFlipScaleY.animateTo(0.06f, tween(200, easing = FastOutSlowInEasing))
                visualEggFlipped = targetFlipped
                eggFlipScaleY.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
            }

            // Return pan slightly before catch
            kotlinx.coroutines.delay(110)
            launch { panOffsetX.animateTo(0f, tween(180, easing = FastOutSlowInEasing)) }
            launch { panOffsetY.animateTo(0f, tween(180, easing = FastOutSlowInEasing)) }
            launch { panTiltDeg.animateTo(0f, tween(180, easing = FastOutSlowInEasing)) }

            eggJob.join()

            // 4. Catch bounce + pixel oil sizzle burst on landing
            val splashJob = launch {
                landingSplash.snapTo(1f)
                landingSplash.animateTo(0f, tween(280, easing = FastOutSlowInEasing))
            }
            val panYJob = launch {
                panOffsetY.animateTo(10f, tween(65, easing = FastOutSlowInEasing))
                panOffsetY.animateTo(
                    0f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            val panTiltJob = launch {
                panTiltDeg.animateTo(-3f, tween(65))
                panTiltDeg.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }

            // Wait until the skillet and flipped egg completely settle
            joinAll(splashJob, panYJob, panTiltJob)

            // 5. Brief deliberate pause after the flip finishes before rotating the screen
            delay(400L)

            isAnimating = false
            onFlipComplete()
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val contentDesc = stringResource(
        if (visualEggFlipped) R.string.dial_content_desc_flipped else R.string.dial_content_desc_normal,
    )

    // Strictly Yellow, White, and Brown palette from Theme/Color.kt
    val panDarkBrown = PanDarkBrown
    val panBodyBrown = PanBodyBrown
    val panInnerBrown = PanInnerBrown
    val panRimBrown = PanRimBrown
    val panHighlightBrown = PanHighlightBrown
    val handleWoodBrown = HandleWoodBrown
    val handleLightBrown = HandleLightBrown

    val eggOutlineBrown = colorScheme.outline
    val eggCrispyBrown = EggCrispyBrown
    val eggWhite = Color.White
    val eggCream = EggCreamShade
    val yolkYellow = EggYolkBright
    val yolkDeep = EggYolkDeep
    val yolkWarmFlipped = EggYolkFlippedWarm
    val steamWhite = Color.White

    Box(
        modifier = modifier
            .size(292.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = { triggerPanToss() },
            )
            .semantics { contentDescription = contentDesc }
            .testTag("skillet_egg_button"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(292.dp)) {
            // Crisp pixel grid unit (36x36 virtual canvas)
            val px = size.minDimension / 36f
            val panBaseOriginX = px * 2f
            val panBaseOriginY = px * 8f

            val shakeX = panOffsetX.value * (px / 6f)
            val shakeY = panOffsetY.value * (px / 6f)

            // Soft grounded shadow under skillet (stays calm while pan flicks)
            drawPixelMatrix(
                matrix = SKILLET_SHADOW_GRID,
                originX = panBaseOriginX + px * 1.5f,
                originY = panBaseOriginY + px * 2.5f,
                cellSize = px,
                palette = mapOf('S' to panDarkBrown.copy(alpha = 0.22f)),
            )

            // Animated Teflon Skillet
            translate(left = shakeX, top = shakeY) {
                rotate(
                    degrees = panTiltDeg.value,
                    pivot = Offset(panBaseOriginX + px * 13f, panBaseOriginY + px * 12f),
                ) {
                    drawPixelMatrix(
                        matrix = SKILLET_GRID,
                        originX = panBaseOriginX,
                        originY = panBaseOriginY,
                        cellSize = px,
                        palette = mapOf(
                            'D' to panDarkBrown,
                            'B' to panBodyBrown,
                            'I' to panInnerBrown,
                            'R' to panRimBrown,
                            'H' to panHighlightBrown,
                            'W' to handleWoodBrown,
                            'L' to handleLightBrown,
                        ),
                    )
                }
            }

            // Sizzle bubbles inside pan around the egg (only when egg is sitting in pan)
            val inPanFactor = (1f - (abs(eggJumpY.value) / 20f)).coerceIn(0f, 1f)
            if (inPanFactor > 0.1f) {
                drawSizzleBubbles(
                    originX = panBaseOriginX + shakeX,
                    originY = panBaseOriginY + shakeY,
                    px = px,
                    phase = sizzlePhase,
                    alpha = inPanFactor,
                    bubbleWhite = eggWhite,
                    bubbleYellow = yolkYellow,
                )
            }

            // Subtle micro-wobble while frying in pan
            val idleSizzleY = if (!isAnimating) {
                (sin(sizzlePhase * 2.0 * Math.PI) * 0.16f).toFloat() * px
            } else {
                0f
            }

            // Egg inside pan (launches & flips in mid-air when tapped!)
            val eggCenterX = panBaseOriginX + shakeX + px * 12.5f
            val eggCenterY = panBaseOriginY + shakeY + px * 11.5f +
                (eggJumpY.value * (px / 6f)) + idleSizzleY

            // Dynamic shadow on pan bottom when egg jumps up into the air
            if (eggJumpY.value < -2f) {
                val airFactor = (abs(eggJumpY.value) / 72f).coerceIn(0f, 1f)
                val shadowW = px * (10f - airFactor * 3f)
                val shadowH = px * (6f - airFactor * 2f)
                drawRect(
                    color = panDarkBrown.copy(alpha = 0.45f * (1f - airFactor * 0.4f)),
                    topLeft = Offset(
                        panBaseOriginX + shakeX + px * 12.5f - shadowW / 2f,
                        panBaseOriginY + shakeY + px * 12f - shadowH / 2f,
                    ),
                    size = Size(shadowW, shadowH),
                )
            }

            // Draw the pixelated egg (Sunny Side Up or Flipped Over-Easy)
            val eggGrid = if (visualEggFlipped) EGG_FLIPPED_GRID else EGG_SUNNY_SIDE_UP_GRID
            val eggCell = px * 0.88f
            val eggHalfW = (16 * eggCell) / 2f
            val eggHalfH = (16 * eggCell) / 2f

            rotate(degrees = eggSpinDeg.value, pivot = Offset(eggCenterX, eggCenterY)) {
                scale(
                    scaleX = eggScale.value,
                    scaleY = eggScale.value * eggFlipScaleY.value,
                    pivot = Offset(eggCenterX, eggCenterY),
                ) {
                    drawPixelMatrix(
                        matrix = eggGrid,
                        originX = eggCenterX - eggHalfW,
                        originY = eggCenterY - eggHalfH,
                        cellSize = eggCell,
                        palette = mapOf(
                            'B' to eggOutlineBrown,
                            'C' to eggCrispyBrown,
                            'W' to eggWhite,
                            'S' to eggCream,
                            'Y' to yolkYellow,
                            'D' to yolkDeep,
                            'H' to eggWhite,
                            'F' to yolkWarmFlipped,
                        ),
                    )
                }
            }

            // Impact sizzle splash pixels when egg lands back in pan
            if (landingSplash.value > 0.02f) {
                val burst = (1f - landingSplash.value) * px * 3.2f
                val alpha = landingSplash.value
                val splashOffsets = listOf(
                    Offset(-px * 6f - burst, -px * 3f - burst * 0.5f),
                    Offset(px * 6f + burst, -px * 3.5f - burst * 0.6f),
                    Offset(-px * 5.5f - burst, px * 4f + burst * 0.4f),
                    Offset(px * 5.5f + burst, px * 3.5f + burst * 0.5f),
                )
                splashOffsets.forEachIndexed { idx, offset ->
                    drawRect(
                        color = (if (idx % 2 == 0) yolkYellow else eggWhite).copy(alpha = alpha),
                        topLeft = Offset(eggCenterX + offset.x, eggCenterY + offset.y),
                        size = Size(px * 0.9f, px * 0.9f),
                    )
                }
            }

            // Gentle rising pixel steam puffs above the sizzling pan (no fire)
            drawPixelSteam(
                centerX = panBaseOriginX + px * 12.5f,
                baseY = panBaseOriginY + px * 4.5f,
                px = px,
                phase = steamPhase,
                color = steamWhite,
            )
        }
    }
}

private fun DrawScope.drawPixelMatrix(
    matrix: Array<String>,
    originX: Float,
    originY: Float,
    cellSize: Float,
    palette: Map<Char, Color>,
) {
    for (row in matrix.indices) {
        val line = matrix[row]
        for (col in line.indices) {
            val color = palette[line[col]] ?: continue
            drawRect(
                color = color,
                topLeft = Offset(originX + col * cellSize, originY + row * cellSize),
                size = Size(cellSize + 0.6f, cellSize + 0.6f),
            )
        }
    }
}

private fun DrawScope.drawSizzleBubbles(
    originX: Float,
    originY: Float,
    px: Float,
    phase: Float,
    alpha: Float,
    bubbleWhite: Color,
    bubbleYellow: Color,
) {
    // 5 crisp 1-pixel oil sizzle pops cycling gently around the egg rim
    val spots = listOf(
        Triple(5.5f, 8.5f, 0.0f),
        Triple(18.5f, 7.5f, 0.22f),
        Triple(6.0f, 15.0f, 0.46f),
        Triple(18.2f, 15.5f, 0.68f),
        Triple(12.5f, 5.2f, 0.85f),
    )
    spots.forEachIndexed { idx, (gx, gy, offsetPhase) ->
        val local = (phase + offsetPhase) % 1f
        if (local < 0.42f) {
            val popAlpha = sin((local / 0.42f) * Math.PI).toFloat() * alpha * 0.85f
            val lift = (local / 0.42f) * px * 0.6f
            val dotColor = if (idx % 2 == 0) bubbleYellow else bubbleWhite
            drawRect(
                color = dotColor.copy(alpha = popAlpha),
                topLeft = Offset(originX + gx * px, originY + gy * px - lift),
                size = Size(px * 0.85f, px * 0.85f),
            )
        }
    }
}

private fun DrawScope.drawPixelSteam(
    centerX: Float,
    baseY: Float,
    px: Float,
    phase: Float,
    color: Color,
) {
    val puffs = listOf(
        Triple(-4.2f, 0.0f, 1.1f),
        Triple(0.2f, 0.34f, 1.3f),
        Triple(4.4f, 0.67f, 1.0f),
    )
    for ((xOff, phaseOff, scaleUnit) in puffs) {
        val t = (phase + phaseOff) % 1f
        val yLift = t * px * 6.5f
        val sway = (sin(t * 2.0 * Math.PI) * 0.85f).toFloat() * px
        val alpha = (sin(t * Math.PI).toFloat() * 0.42f).coerceIn(0f, 0.42f)
        val dot = px * scaleUnit
        drawRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(centerX + xOff * px + sway, baseY - yLift),
            size = Size(dot, dot),
        )
        drawRect(
            color = color.copy(alpha = alpha * 0.7f),
            topLeft = Offset(centerX + xOff * px + sway + dot * 0.7f, baseY - yLift - dot * 0.9f),
            size = Size(dot * 0.75f, dot * 0.75f),
        )
    }
}

// 32x24 pixel-art frying pan (teflon) with right-side wooden-brown handle
private val SKILLET_GRID = arrayOf(
    ".......DDDDDDDDDDD..............",
    ".....DDRRRRRRRRRRRDD............",
    "....DRRHHHHHHHHHHHRRD...........",
    "...DRHBBBBBBBBBBBBBRRD..........",
    "..DRHBBIIIIIIIIIIIBBHRD.........",
    "..DRBBIIIIIIIIIIIIIBBRD.........",
    ".DRBBIIIIIIIIIIIIIIIBBRD........",
    ".DRBIIIIIIIIIIIIIIIIIBRD........",
    ".DRBIIIIIIIIIIIIIIIIIBRD........",
    ".DRBIIIIIIIIIIIIIIIIIBRDDDDDDDD.",
    ".DRBIIIIIIIIIIIIIIIIIBRLLLLLLWDD",
    ".DRBIIIIIIIIIIIIIIIIIBRWWWWWWDWD",
    ".DRBIIIIIIIIIIIIIIIIIBRWWWWWWDDD",
    ".DRBIIIIIIIIIIIIIIIIIBRDDDDDDDD.",
    ".DRBBIIIIIIIIIIIIIIIBBRD........",
    "..DRBBIIIIIIIIIIIIIBBRD.........",
    "..DRBBIIIIIIIIIIIIIBBRD.........",
    "...DRBBBBBBBBBBBBBBBRD..........",
    "....DDRRRRRRRRRRRRRDD...........",
    ".....DDBBBBBBBBBBBDD............",
    ".......DDDDDDDDDDD..............",
)

private val SKILLET_SHADOW_GRID = arrayOf(
    ".......SSSSSSSSSSS..............",
    ".....SSSSSSSSSSSSSSS............",
    "....SSSSSSSSSSSSSSSSS...........",
    "...SSSSSSSSSSSSSSSSSSS..........",
    "..SSSSSSSSSSSSSSSSSSSSS.........",
    "..SSSSSSSSSSSSSSSSSSSSS.........",
    ".SSSSSSSSSSSSSSSSSSSSSSS........",
    ".SSSSSSSSSSSSSSSSSSSSSSS........",
    ".SSSSSSSSSSSSSSSSSSSSSSS........",
    ".SSSSSSSSSSSSSSSSSSSSSSSSSSSSSS.",
    ".SSSSSSSSSSSSSSSSSSSSSSSSSSSSSSS",
    ".SSSSSSSSSSSSSSSSSSSSSSSSSSSSSSS",
    ".SSSSSSSSSSSSSSSSSSSSSSSSSSSSSS.",
    ".SSSSSSSSSSSSSSSSSSSSSSSSSSSSSS.",
    ".SSSSSSSSSSSSSSSSSSSSSSS........",
    "..SSSSSSSSSSSSSSSSSSSSS.........",
    "..SSSSSSSSSSSSSSSSSSSSS.........",
    "...SSSSSSSSSSSSSSSSSSS..........",
    "....SSSSSSSSSSSSSSSSS...........",
    ".....SSSSSSSSSSSSSSS............",
    ".......SSSSSSSSSSS..............",
)

// 16x16 Sunny Side Up face (bright yellow yolk with white shine)
private val EGG_SUNNY_SIDE_UP_GRID = arrayOf(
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

// 16x16 Flipped (over-easy) face: crispy seared white & toasted brown spots with warm yolk tint
private val EGG_FLIPPED_GRID = arrayOf(
    "................",
    ".....BBBBBB.....",
    "...BBCCSSCCBB...",
    "..BWWSSSSSSSSB..",
    ".BWWWSWWWWWSWWB.",
    ".BWWWSWFFFFSWWB.",
    "BWWWWBFFFFFFBWWB",
    "BWWWSFFYFFYFSWWB",
    "BWWWSFFFFFFFSWWB",
    "BWWWWBFSCFFFBWWB",
    "BWWWWWWFFFFWWWWB",
    ".BWWWCWWWWWWCWB.",
    ".BWWWWWWWWWWWWB.",
    "..BWWCWWWWWCWB..",
    "...BBWWWWWWBB...",
    ".....BBBBBB.....",
)
