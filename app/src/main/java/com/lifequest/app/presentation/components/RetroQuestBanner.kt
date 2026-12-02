package com.lifequest.app.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.lifequest.app.core.theme.LifeQuestColors
import kotlinx.coroutines.launch

@Composable
fun RetroQuestBanner(
    modifier: Modifier = Modifier
) {
    val pageCount = 3
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, LifeQuestColors.CardBorder, RoundedCornerShape(18.dp))
            .background(Color(0xFF0A1628))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (page) {
                    0 -> drawMidnightOverlookScene()
                    1 -> drawStarlightCitadelScene()
                    else -> drawCelestialForestScene()
                }
            }
        }

        // Left arrow
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xFF091424))
                .border(1.dp, LifeQuestColors.CardBorder, CircleShape)
                .clickable {
                    val prev = if (pagerState.currentPage == 0) pageCount - 1 else pagerState.currentPage - 1
                    scope.launch { pagerState.animateScrollToPage(prev) }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous scene",
                tint = LifeQuestColors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        // Right arrow
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(0xFF091424))
                .border(1.dp, LifeQuestColors.CardBorder, CircleShape)
                .clickable {
                    val next = (pagerState.currentPage + 1) % pageCount
                    scope.launch { pagerState.animateScrollToPage(next) }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Next scene",
                tint = LifeQuestColors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        // Bottom pager dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pageCount) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(if (active) 7.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) LifeQuestColors.TextPrimary else LifeQuestColors.TextMuted
                        )
                )
            }
        }
    }
}

private fun DrawScope.drawPixelRect(
    xPx: Float,
    yPx: Float,
    wPx: Float,
    hPx: Float,
    color: Color
) {
    drawRect(
        color = color,
        topLeft = Offset(xPx, yPx),
        size = Size(wPx, hPx)
    )
}

private fun DrawScope.drawStarField(seedOffset: Int) {
    val starCoords = listOf(
        0.08f to 0.16f, 0.16f to 0.28f, 0.24f to 0.12f, 0.35f to 0.22f,
        0.44f to 0.14f, 0.55f to 0.25f, 0.64f to 0.11f, 0.72f to 0.30f,
        0.88f to 0.15f, 0.94f to 0.27f, 0.12f to 0.38f, 0.51f to 0.36f
    )
    starCoords.forEachIndexed { i, (rx, ry) ->
        val px = ((rx + seedOffset * 0.13f) % 0.96f) * size.width
        val py = ry * size.height
        val s = if ((i + seedOffset) % 3 == 0) 4f else 2.5f
        val starColor = if (i % 2 == 0) Color(0xFFDCEBFF) else Color(0xFF7FA8DC)
        drawPixelRect(px, py, s, s, starColor)
    }
}

private fun DrawScope.drawMidnightOverlookScene() {
    val w = size.width
    val h = size.height

    // Sky bands (pixel sky gradient steps)
    drawRect(color = Color(0xFF091426))
    drawPixelRect(0f, h * 0.22f, w, h * 0.24f, Color(0xFF0C1C34))
    drawPixelRect(0f, h * 0.44f, w, h * 0.24f, Color(0xFF102544))
    drawPixelRect(0f, h * 0.65f, w, h * 0.35f, Color(0xFF142E54))

    drawStarField(0)

    // Glowing moon with pixel halo rings
    val moonCenter = Offset(w * 0.78f, h * 0.26f)
    drawCircle(color = Color(0xFF1B3A66), radius = h * 0.19f, center = moonCenter)
    drawCircle(color = Color(0xFF28538A), radius = h * 0.13f, center = moonCenter)
    drawCircle(color = Color(0xFFF5F8FF), radius = h * 0.085f, center = moonCenter)

    // Distant mountain range
    val farMountain = Path().apply {
        moveTo(0f, h * 0.70f)
        lineTo(w * 0.18f, h * 0.50f)
        lineTo(w * 0.36f, h * 0.62f)
        lineTo(w * 0.54f, h * 0.46f)
        lineTo(w * 0.73f, h * 0.59f)
        lineTo(w * 0.90f, h * 0.48f)
        lineTo(w, h * 0.58f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(farMountain, color = Color(0xFF0E2039))

    // Valley floor
    drawPixelRect(0f, h * 0.74f, w, h * 0.26f, Color(0xFF091425))

    // Distant warm city lights in the valley
    val lightPoints = listOf(
        0.54f to 0.78f, 0.57f to 0.79f, 0.60f to 0.77f, 0.63f to 0.80f,
        0.66f to 0.78f, 0.69f to 0.76f, 0.72f to 0.79f, 0.75f to 0.77f,
        0.79f to 0.80f, 0.83f to 0.78f, 0.86f to 0.81f, 0.90f to 0.79f
    )
    lightPoints.forEachIndexed { idx, (lx, ly) ->
        val c = if (idx % 3 == 0) Color(0xFFFDE68A) else Color(0xFFF59E0B)
        drawPixelRect(w * lx, h * ly, 5f, 3f, c)
    }

    // Foreground grassy cliff on the left
    val cliffPath = Path().apply {
        moveTo(0f, h * 0.66f)
        lineTo(w * 0.26f, h * 0.73f)
        lineTo(w * 0.44f, h * 0.87f)
        lineTo(w * 0.55f, h)
        lineTo(0f, h)
        close()
    }
    drawPath(cliffPath, color = Color(0xFF0B1927))
    drawPixelRect(0f, h * 0.66f, w * 0.22f, 5f, Color(0xFF1F473E))

    // Seated adventurer silhouette + backpack (pixel blocks)
    val bx = w * 0.20f
    val by = h * 0.52f
    // Backpack
    drawPixelRect(bx - 16f, by + 12f, 14f, 18f, Color(0xFF8C4A2F))
    drawPixelRect(bx - 14f, by + 14f, 10f, 4f, Color(0xFFA95D3D))
    // Torso & hood
    drawPixelRect(bx - 3f, by + 10f, 14f, 20f, Color(0xFF0D1B2D))
    drawPixelRect(bx - 1f, by, 11f, 11f, Color(0xFF132238))
    // Hair/head accent
    drawPixelRect(bx + 1f, by + 2f, 8f, 5f, Color(0xFF070E18))
    // Legs seated forward
    drawPixelRect(bx + 4f, by + 26f, 16f, 6f, Color(0xFF0D1B2D))
}

private fun DrawScope.drawStarlightCitadelScene() {
    val w = size.width
    val h = size.height

    drawRect(color = Color(0xFF081325))
    drawPixelRect(0f, h * 0.30f, w, h * 0.32f, Color(0xFF0E213D))
    drawPixelRect(0f, h * 0.62f, w, h * 0.38f, Color(0xFF142D52))
    drawStarField(2)

    // Twin horizon ridges
    val ridge = Path().apply {
        moveTo(0f, h * 0.76f)
        lineTo(w * 0.28f, h * 0.58f)
        lineTo(w * 0.58f, h * 0.68f)
        lineTo(w * 0.85f, h * 0.52f)
        lineTo(w, h * 0.64f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(ridge, color = Color(0xFF0B1A30))

    // Pixel RPG Citadel silhouette in center-right
    val cx = w * 0.62f
    val baseY = h * 0.72f
    drawPixelRect(cx - 38f, baseY - 34f, 76f, 34f, Color(0xFF091322))
    drawPixelRect(cx - 44f, baseY - 52f, 18f, 52f, Color(0xFF091322))
    drawPixelRect(cx + 26f, baseY - 52f, 18f, 52f, Color(0xFF091322))
    drawPixelRect(cx - 12f, baseY - 68f, 24f, 68f, Color(0xFF0D1B30))
    // Spire tip & glowing cyan crystal
    drawPixelRect(cx - 4f, baseY - 80f, 8f, 12f, Color(0xFF13294B))
    drawPixelRect(cx - 3f, baseY - 88f, 6f, 8f, Color(0xFF38BDF8))
    // Lit citadel windows
    drawPixelRect(cx - 38f, baseY - 40f, 5f, 7f, Color(0xFFF5B731))
    drawPixelRect(cx + 32f, baseY - 40f, 5f, 7f, Color(0xFFF5B731))
    drawPixelRect(cx - 3f, baseY - 52f, 6f, 9f, Color(0xFF60A5FA))

    // Foreground ground + campfire
    drawPixelRect(0f, h * 0.78f, w, h * 0.22f, Color(0xFF07101C))
    val fx = w * 0.22f
    val fy = h * 0.76f
    drawPixelRect(fx - 8f, fy + 2f, 16f, 4f, Color(0xFF5C3A21))
    drawPixelRect(fx - 5f, fy - 7f, 10f, 9f, Color(0xFFFF8A2B))
    drawPixelRect(fx - 2f, fy - 12f, 5f, 6f, Color(0xFFFDE68A))
}

private fun DrawScope.drawCelestialForestScene() {
    val w = size.width
    val h = size.height

    drawRect(color = Color(0xFF071120))
    drawPixelRect(0f, h * 0.28f, w, h * 0.34f, Color(0xFF0C1E38))
    drawPixelRect(0f, h * 0.62f, w, h * 0.38f, Color(0xFF11294A))
    drawStarField(5)

    // Shooting star streak
    drawLine(
        color = Color(0xFF60A5FA),
        start = Offset(w * 0.26f, h * 0.22f),
        end = Offset(w * 0.44f, h * 0.14f),
        strokeWidth = 3f
    )
    drawCircle(color = Color(0xFFF8FAFC), radius = 3.5f, center = Offset(w * 0.44f, h * 0.14f))

    // Pixel pine tree silhouettes across horizon
    val treePositions = listOf(0.08f, 0.18f, 0.30f, 0.45f, 0.60f, 0.74f, 0.88f)
    treePositions.forEachIndexed { idx, rx ->
        val tx = w * rx
        val treeH = if (idx % 2 == 0) 56f else 42f
        val base = h * 0.80f
        drawPixelRect(tx - 16f, base - treeH * 0.38f, 32f, treeH * 0.38f, Color(0xFF091626))
        drawPixelRect(tx - 11f, base - treeH * 0.72f, 22f, treeH * 0.36f, Color(0xFF0C1C30))
        drawPixelRect(tx - 6f, base - treeH, 12f, treeH * 0.30f, Color(0xFF10243E))
    }

    drawPixelRect(0f, h * 0.78f, w, h * 0.22f, Color(0xFF081320))

    // Quest signpost & glowing lantern
    val sx = w * 0.70f
    val sy = h * 0.78f
    drawPixelRect(sx, sy - 34f, 5f, 34f, Color(0xFF334155))
    drawPixelRect(sx - 10f, sy - 30f, 24f, 7f, Color(0xFF475569))
    drawPixelRect(sx - 12f, sy - 20f, 6f, 8f, Color(0xFFF5B731))
}
