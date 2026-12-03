package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.features.levels.StageVisualTheme
import com.example.features.regions.RegionId
import com.example.features.regions.RegionInfo
import com.example.features.regions.RegionThemePalette

/**
 * Stylized vector Canvas artwork for province banners (for provinces without a pre-bundled
 * bitmap banner) and per-stage preview thumbnails in LevelSelectionScreen.
 */
@Composable
fun RegionBannerArt(region: RegionInfo, modifier: Modifier = Modifier) {
    val palette = region.palette
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(palette.skyTopColor), Color(palette.skyBottomColor))
            )
        )

        // Sun / Moon disc
        drawCircle(
            color = Color(0xFFFFE599).copy(alpha = 0.65f),
            radius = h * 0.16f,
            center = Offset(w * 0.80f, h * 0.28f)
        )

        // Far terrain silhouette
        val hill = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.68f)
            quadraticTo(w * 0.25f, h * 0.42f, w * 0.52f, h * 0.60f)
            quadraticTo(w * 0.78f, h * 0.36f, w, h * 0.62f)
            lineTo(w, h)
            close()
        }
        drawPath(hill, color = Color(palette.farMountainColor))

        when (region.id) {
            RegionId.GILAN -> {
                // Forest canopy domes + stepped Masouleh ochre roofs + waterfall stripe
                drawRect(Color(0xFF83D0C9).copy(alpha = 0.75f), Offset(w * 0.44f, h * 0.48f), Size(w * 0.08f, h * 0.52f))
                for (i in 0..2) {
                    val hx = w * (0.12f + i * 0.12f)
                    val hh = h * (0.22f + i * 0.11f)
                    drawRect(Color(0xFFD99A4E), Offset(hx, h - hh), Size(w * 0.11f, hh))
                    drawRect(Color(0xFFFFD166), Offset(hx + w * 0.03f, h - hh + h * 0.06f), Size(w * 0.05f, h * 0.08f))
                }
                drawCircle(Color(0xFF1B5E38), h * 0.22f, Offset(w * 0.72f, h * 0.74f))
                drawCircle(Color(0xFF2D7A4E), h * 0.18f, Offset(w * 0.86f, h * 0.78f))
            }

            RegionId.KHUZESTAN -> {
                // Karun river, arched Shushtar bridge, swaying palms, golden Arjan Ring glow
                drawRect(Color(0xFF1D8494), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
                drawRect(Color(0xFF8C7355), Offset(w * 0.12f, h * 0.52f), Size(w * 0.44f, h * 0.28f))
                for (a in 0..2) {
                    drawRoundRect(
                        color = Color(0xFF14384A),
                        topLeft = Offset(w * (0.16f + a * 0.13f), h * 0.60f),
                        size = Size(w * 0.09f, h * 0.20f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }
                // Arjan golden ring motif
                drawArc(
                    color = Color(0xFFFFD166),
                    startAngle = 220f,
                    sweepAngle = 280f,
                    useCenter = false,
                    topLeft = Offset(w * 0.68f, h * 0.28f),
                    size = Size(h * 0.34f, h * 0.34f),
                    style = Stroke(width = 6f)
                )
            }

            RegionId.KERMAN -> {
                // Arg-e Bam stepped adobe citadel + Shahdad Kaluts + Shazdeh cypresses
                drawRect(Color(0xFFA66942), Offset(w * 0.14f, h * 0.54f), Size(w * 0.52f, h * 0.46f))
                drawRect(Color(0xFFC48252), Offset(w * 0.26f, h * 0.38f), Size(w * 0.28f, h * 0.18f))
                drawRect(Color(0xFF8C5332), Offset(w * 0.10f, h * 0.46f), Size(w * 0.08f, h * 0.54f))
                drawRect(Color(0xFF8C5332), Offset(w * 0.62f, h * 0.46f), Size(w * 0.08f, h * 0.54f))
                drawOval(Color(0xFF2A9D8F), Offset(w * 0.78f, h * 0.44f), Size(w * 0.08f, h * 0.44f))
            }

            RegionId.HORMOZGAN -> {
                // Persian Gulf water, Hormoz red cliff, and Traditional Lenj sailboat
                drawRect(Color(0xFF0A9396), Offset(0f, h * 0.74f), Size(w, h * 0.26f))
                val cliff = Path().apply {
                    moveTo(w * 0.58f, h * 0.74f)
                    lineTo(w * 0.74f, h * 0.34f)
                    lineTo(w * 0.96f, h * 0.74f)
                    close()
                }
                drawPath(cliff, color = Color(0xFF9B2226))
                // Lenj Boat + Lateen Sail
                val hull = Path().apply {
                    moveTo(w * 0.16f, h * 0.72f)
                    lineTo(w * 0.44f, h * 0.72f)
                    lineTo(w * 0.39f, h * 0.84f)
                    lineTo(w * 0.21f, h * 0.84f)
                    close()
                }
                drawPath(hull, color = Color(0xFF6B3F22))
                val sail = Path().apply {
                    moveTo(w * 0.29f, h * 0.28f)
                    lineTo(w * 0.42f, h * 0.68f)
                    lineTo(w * 0.29f, h * 0.68f)
                    close()
                }
                drawPath(sail, color = Color(0xFFFFF8EE))
            }

            RegionId.TEHRAN -> {
                // Milad Tower + Azadi Arch + Tochal Alborz snow peaks
                drawRect(Color(0xFF48CAE4).copy(alpha = 0.28f), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
                drawRect(Color(0xFF2B4C7E), Offset(w * 0.24f, h * 0.22f), Size(w * 0.05f, h * 0.78f))
                drawOval(Color(0xFF48CAE4), Offset(w * 0.19f, h * 0.34f), Size(w * 0.15f, h * 0.10f))
                drawRect(Color(0xFFFFCA3A), Offset(w * 0.26f, h * 0.10f), Size(2.5f, h * 0.14f))
                drawRect(Color(0xFFE9EBEF), Offset(w * 0.56f, h * 0.56f), Size(w * 0.26f, h * 0.44f))
                drawCircle(Color(0xFF1A2A4A), h * 0.12f, Offset(w * 0.69f, h * 0.88f))
            }

            RegionId.ALBORZ -> {
                // Amir Kabir dam wall, Chalus winding green canyon, mountain peaks
                val dam = Path().apply {
                    moveTo(w * 0.24f, h)
                    lineTo(w * 0.34f, h * 0.44f)
                    lineTo(w * 0.66f, h * 0.44f)
                    lineTo(w * 0.76f, h)
                    close()
                }
                drawPath(dam, Color(0xFF5D534A))
                drawRect(Color(0xFF48CAE4), Offset(w * 0.44f, h * 0.46f), Size(w * 0.12f, h * 0.54f))
                drawCircle(Color(0xFF2D6A4F), h * 0.19f, Offset(w * 0.18f, h * 0.80f))
                drawCircle(Color(0xFF40916C), h * 0.20f, Offset(w * 0.84f, h * 0.78f))
            }

            RegionId.KHORASAN_RAZAVI -> {
                // Ferdowsi stone mausoleum stepped monument + turquoise bazaar arches
                drawRect(Color(0xFFC8B69A), Offset(w * 0.18f, h * 0.68f), Size(w * 0.64f, h * 0.32f))
                drawRect(Color(0xFFD8C7AC), Offset(w * 0.32f, h * 0.42f), Size(w * 0.36f, h * 0.28f))
                drawRect(Color(0xFFE6D7BE), Offset(w * 0.40f, h * 0.32f), Size(w * 0.20f, h * 0.10f))
                drawCircle(Color(0xFF00B4D8), h * 0.11f, Offset(w * 0.82f, h * 0.66f))
            }

            RegionId.KOHGILUYEH -> {
                // Dena snow-capped peaks + Margoon wide Zagros waterfall curtain
                drawRect(Color(0xFF285943), Offset(0f, h * 0.76f), Size(w, h * 0.24f))
                for (i in 0..3) {
                    drawRect(Color(0xFF90E0EF).copy(alpha = 0.82f), Offset(w * (0.28f + i * 0.12f), h * 0.34f), Size(w * 0.07f, h * 0.66f))
                }
                drawCircle(Color(0xFFFFF8EE).copy(alpha = 0.75f), h * 0.12f, Offset(w * 0.50f, h * 0.92f))
            }

            RegionId.LORESTAN -> {
                // Falak-ol-Aflak castle on hilltop + Shapouri stone arches + Bisheh cascade
                drawOval(Color(0xFF3A5A40), Offset(w * 0.18f, h * 0.56f), Size(w * 0.64f, h * 0.46f))
                drawRect(Color(0xFF8C6D4F), Offset(w * 0.30f, h * 0.34f), Size(w * 0.40f, h * 0.32f))
                drawRect(Color(0xFF70533A), Offset(w * 0.26f, h * 0.28f), Size(w * 0.09f, h * 0.38f))
                drawRect(Color(0xFF70533A), Offset(w * 0.65f, h * 0.28f), Size(w * 0.09f, h * 0.38f))
                drawRect(Color(0xFF48CAE4), Offset(w * 0.78f, h * 0.48f), Size(w * 0.09f, h * 0.52f))
            }

            else -> Unit
        }
    }
}

@Composable
fun StageThumbnailArt(
    theme: StageVisualTheme,
    palette: RegionThemePalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val (top, bot) = themeColors(theme, palette)

        drawRect(Brush.verticalGradient(listOf(top, bot)))
        drawCircle(Color(0xFFFFE599).copy(alpha = 0.55f), h * 0.14f, Offset(w * 0.82f, h * 0.24f))

        // Ground strip
        drawRect(Color(palette.platformBodyColor), Offset(0f, h * 0.80f), Size(w, h * 0.20f))
        drawRect(Color(palette.platformTopColor), Offset(0f, h * 0.76f), Size(w, h * 0.06f))

        // Individual unique miniature landmark silhouette per StageVisualTheme
        when (theme) {
            StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> {
                // Sandstone Safavid arcades, Shah Mosque turquoise dome + twin minarets & reflecting pool
                drawRect(Color(0xFF2395B0), Offset(0f, h * 0.70f), Size(w, h * 0.08f))
                drawRect(Color(0xFFD9A066), Offset(w * 0.08f, h * 0.50f), Size(w * 0.84f, h * 0.22f))
                drawCircle(Color(0xFF00A8B5), h * 0.19f, Offset(w * 0.50f, h * 0.44f))
                drawRect(Color(0xFF1A658E), Offset(w * 0.36f, h * 0.44f), Size(w * 0.28f, h * 0.28f))
                drawRect(Color(0xFF1A658E), Offset(w * 0.28f, h * 0.24f), Size(w * 0.05f, h * 0.48f))
                drawRect(Color(0xFF1A658E), Offset(w * 0.67f, h * 0.24f), Size(w * 0.05f, h * 0.48f))
                drawRect(Color(0xFFC88B52), Offset(w * 0.76f, h * 0.34f), Size(w * 0.14f, h * 0.38f))
            }
            StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> {
                // Warm Khaju Bridge terracotta arches over turquoise Zayandeh Rud water
                drawRect(Color(0xFF1E9BB5), Offset(0f, h * 0.68f), Size(w, h * 0.14f))
                drawRect(Color(0xFFD99559), Offset(w * 0.08f, h * 0.44f), Size(w * 0.84f, h * 0.28f))
                drawRect(Color(0xFFE7AE76), Offset(w * 0.40f, h * 0.34f), Size(w * 0.20f, h * 0.12f))
                for (i in 0..3) {
                    drawRoundRect(
                        color = Color(0xFF42271B),
                        topLeft = Offset(w * (0.14f + i * 0.195f), h * 0.54f),
                        size = Size(w * 0.12f, h * 0.18f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            StageVisualTheme.ISFAHAN_SIO_SE_POL -> {
                drawRect(Color(0xFF1E9BB5), Offset(0f, h * 0.66f), Size(w, h * 0.14f))
                drawRect(Color(0xFFFFD166).copy(alpha = 0.55f), Offset(w * 0.68f, h * 0.68f), Size(w * 0.18f, h * 0.04f))
                drawRect(Color(0xFFD98A52), Offset(w * 0.06f, h * 0.42f), Size(w * 0.88f, h * 0.28f))
                drawRect(Color(0xFFEBA86F), Offset(w * 0.05f, h * 0.40f), Size(w * 0.90f, h * 0.05f))
                for (i in 0..4) {
                    drawRoundRect(
                        color = Color(0xFF3E2924),
                        topLeft = Offset(w * (0.11f + i * 0.165f), h * 0.53f),
                        size = Size(w * 0.10f, h * 0.17f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRect(
                        color = Color(0xFF7D4930),
                        topLeft = Offset(w * (0.125f + i * 0.165f), h * 0.44f),
                        size = Size(w * 0.07f, h * 0.06f)
                    )
                }
            }
            StageVisualTheme.ISFAHAN_BAZAAR_ARCHES -> {
                // Vaulted Safavid brick bazaar arcades with glowing hanging lanterns
                for (i in 0..2) {
                    val cx = w * (0.24f + i * 0.26f)
                    drawCircle(Color(0xFF9C5E3B), h * 0.17f, Offset(cx, h * 0.48f))
                    drawRect(Color(0xFFFFD166).copy(alpha = 0.30f), Offset(cx - w * 0.04f, h * 0.30f), Size(w * 0.08f, h * 0.48f))
                    drawCircle(Color(0xFFFFCA3A), 4f, Offset(cx, h * 0.50f))
                }
            }
            StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> {
                // Golden-twilight covered eastern Safavid corridor with arched gallery & hanging lanterns
                drawRect(Color(0xFF4A2E22), Offset(0f, h * 0.16f), Size(w, h * 0.20f))
                for (i in 0..1) {
                    val cx = w * (0.28f + i * 0.44f)
                    drawRoundRect(
                        color = Color(0xFF8C5332),
                        topLeft = Offset(cx - w * 0.16f, h * 0.34f),
                        size = Size(w * 0.32f, h * 0.42f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawCircle(Color(0xFFFFD166).copy(alpha = 0.45f), h * 0.09f, Offset(cx, h * 0.46f))
                    drawCircle(Color(0xFFFFCA3A), 3.5f, Offset(cx, h * 0.46f))
                }
                drawRect(Color(0xFF00A8B5), Offset(w * 0.10f, h * 0.72f), Size(w * 0.80f, h * 0.05f))
            }
            StageVisualTheme.YAZD_MUD_ALLEYS -> {
                drawRect(Color(0xFF8C4626), Offset(w * 0.14f, h * 0.38f), Size(w * 0.26f, h * 0.40f))
                drawRect(Color(0xFF8C4626), Offset(w * 0.60f, h * 0.34f), Size(w * 0.26f, h * 0.44f))
                drawRect(Color(0xFFA85C34), Offset(w * 0.36f, h * 0.42f), Size(w * 0.28f, h * 0.16f))
                drawCircle(Color(0xFFE63946), 4.5f, Offset(w * 0.50f, h * 0.62f))
            }
            StageVisualTheme.YAZD_BADGIR_SKYLINE -> {
                drawRect(Color(0xFF9C5430), Offset(w * 0.22f, h * 0.26f), Size(w * 0.18f, h * 0.52f))
                drawRect(Color(0xFF9C5430), Offset(w * 0.58f, h * 0.20f), Size(w * 0.20f, h * 0.58f))
                drawRect(Color(0xFFF4A261), Offset(w * 0.26f, h * 0.32f), Size(w * 0.04f, h * 0.24f))
                drawRect(Color(0xFFF4A261), Offset(w * 0.66f, h * 0.26f), Size(w * 0.04f, h * 0.28f))
            }
            StageVisualTheme.YAZD_DESERT_MIRAGE -> {
                drawCircle(Color(0xFFB56A3E), h * 0.20f, Offset(w * 0.50f, h * 0.60f))
                drawRect(Color(0xFF8C4626), Offset(w * 0.22f, h * 0.34f), Size(w * 0.12f, h * 0.44f))
                drawRect(Color(0xFF8C4626), Offset(w * 0.66f, h * 0.34f), Size(w * 0.12f, h * 0.44f))
                drawRect(Color(0xFFFFF3B0).copy(alpha = 0.35f), Offset(0f, h * 0.68f), Size(w, h * 0.06f))
            }
            StageVisualTheme.SHIRAZ_BAGH_ERAM -> {
                drawRect(Color(0xFFD9AE7E), Offset(w * 0.30f, h * 0.46f), Size(w * 0.40f, h * 0.32f))
                drawCircle(Color(0xFF2A9D8F), h * 0.13f, Offset(w * 0.50f, h * 0.44f))
                drawOval(Color(0xFF1F6E58), Offset(w * 0.12f, h * 0.28f), Size(w * 0.10f, h * 0.50f))
                drawOval(Color(0xFF1F6E58), Offset(w * 0.78f, h * 0.28f), Size(w * 0.10f, h * 0.50f))
            }
            StageVisualTheme.SHIRAZ_HAFEZIEH -> {
                drawRect(Color(0xFFC6AEA2), Offset(w * 0.26f, h * 0.50f), Size(w * 0.48f, h * 0.28f))
                val dome = Path().apply {
                    moveTo(w * 0.28f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.22f, w * 0.72f, h * 0.50f)
                    close()
                }
                drawPath(dome, Color(0xFF2A9D8F))
                drawCircle(Color(0xFFFFCA3A), 3.5f, Offset(w * 0.50f, h * 0.32f))
            }
            StageVisualTheme.SHIRAZ_DARVAZEH_QURAN -> {
                drawRect(Color(0xFFC29870), Offset(w * 0.22f, h * 0.38f), Size(w * 0.56f, h * 0.40f))
                drawRect(Color(0xFF303E5C), Offset(w * 0.40f, h * 0.50f), Size(w * 0.20f, h * 0.28f))
                drawRect(Color(0xFF2A9D8F), Offset(w * 0.36f, h * 0.28f), Size(w * 0.28f, h * 0.10f))
            }
            StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> {
                drawRect(Color(0xFF84685E), Offset(w * 0.16f, h * 0.64f), Size(w * 0.68f, h * 0.14f))
                drawRect(Color(0xFFB89B7A), Offset(w * 0.22f, h * 0.30f), Size(w * 0.10f, h * 0.34f))
                drawRect(Color(0xFFB89B7A), Offset(w * 0.45f, h * 0.30f), Size(w * 0.10f, h * 0.34f))
                drawRect(Color(0xFFB89B7A), Offset(w * 0.68f, h * 0.30f), Size(w * 0.10f, h * 0.34f))
                drawRect(Color(0xFFD4B48C), Offset(w * 0.18f, h * 0.26f), Size(w * 0.64f, h * 0.06f))
            }
            StageVisualTheme.GILAN_HYRCANIAN_FOREST -> {
                drawCircle(Color(0xFF1B5E38), h * 0.24f, Offset(w * 0.30f, h * 0.52f))
                drawCircle(Color(0xFF2D7A4E), h * 0.26f, Offset(w * 0.68f, h * 0.50f))
                drawRect(Color(0xFF3E2C1E), Offset(w * 0.28f, h * 0.62f), Size(5f, h * 0.16f))
                drawRect(Color(0xFF3E2C1E), Offset(w * 0.66f, h * 0.60f), Size(5f, h * 0.18f))
            }
            StageVisualTheme.GILAN_WATERFALL_RIVER -> {
                drawRect(Color(0xFF374A4E), Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.54f))
                drawRect(Color(0xFF7BE0EA), Offset(w * 0.40f, h * 0.24f), Size(w * 0.20f, h * 0.54f))
                drawCircle(Color.White.copy(alpha = 0.7f), h * 0.10f, Offset(w * 0.50f, h * 0.74f))
            }
            StageVisualTheme.GILAN_MASOULEH -> {
                for (i in 0..2) {
                    val hx = w * (0.16f + i * 0.23f)
                    val hh = h * (0.24f + i * 0.12f)
                    drawRect(Color(0xFFD99A4E), Offset(hx, h * 0.78f - hh), Size(w * 0.21f, hh))
                    drawRect(Color(0xFFFFD166), Offset(hx + w * 0.06f, h * 0.78f - hh + 6f), Size(w * 0.08f, 6f))
                }
            }
            StageVisualTheme.GILAN_QALEH_RUDKHAN -> {
                drawOval(Color(0xFF1F4E3B), Offset(w * 0.04f, h * 0.52f), Size(w * 0.92f, h * 0.28f))
                drawRect(Color(0xFF6B5B4D), Offset(w * 0.24f, h * 0.32f), Size(w * 0.14f, h * 0.36f))
                drawRect(Color(0xFF6B5B4D), Offset(w * 0.62f, h * 0.34f), Size(w * 0.14f, h * 0.34f))
                drawRect(Color(0xFF7D6B5B), Offset(w * 0.36f, h * 0.40f), Size(w * 0.28f, h * 0.26f))
            }
            StageVisualTheme.GILAN_ANZALI_LAGOON -> {
                drawRect(Color(0xFF24929E), Offset(0f, h * 0.64f), Size(w, h * 0.14f))
                drawCircle(Color(0xFFF48FB1), h * 0.11f, Offset(w * 0.30f, h * 0.64f))
                drawCircle(Color(0xFFF48FB1), h * 0.11f, Offset(w * 0.70f, h * 0.64f))
                drawRect(Color(0xFF6F4529), Offset(w * 0.40f, h * 0.60f), Size(w * 0.20f, h * 0.07f))
            }
            StageVisualTheme.KHUZESTAN_PALMS -> {
                drawRect(Color(0xFF1D8494), Offset(0f, h * 0.70f), Size(w, h * 0.08f))
                drawRect(Color(0xFF6B4226), Offset(w * 0.30f, h * 0.36f), Size(4.5f, h * 0.40f))
                drawRect(Color(0xFF6B4226), Offset(w * 0.68f, h * 0.32f), Size(4.5f, h * 0.44f))
                drawCircle(Color(0xFF2D7A4E), h * 0.16f, Offset(w * 0.31f, h * 0.35f))
                drawCircle(Color(0xFF2D7A4E), h * 0.16f, Offset(w * 0.69f, h * 0.31f))
            }
            StageVisualTheme.KHUZESTAN_VILLAGE -> {
                drawRect(Color(0xFFC98C52), Offset(w * 0.14f, h * 0.48f), Size(w * 0.28f, h * 0.30f))
                drawRoundRect(
                    color = Color(0xFF8C5A32),
                    topLeft = Offset(w * 0.48f, h * 0.40f),
                    size = Size(w * 0.38f, h * 0.38f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
            }
            StageVisualTheme.KHUZESTAN_SHADEGAN -> {
                drawRect(Color(0xFF2A7D76), Offset(0f, h * 0.64f), Size(w, h * 0.14f))
                drawRoundRect(
                    color = Color(0xFFB87E3C),
                    topLeft = Offset(w * 0.18f, h * 0.44f),
                    size = Size(w * 0.32f, h * 0.20f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRect(Color(0xFF222831), Offset(w * 0.56f, h * 0.61f), Size(w * 0.24f, h * 0.06f))
            }
            StageVisualTheme.KHUZESTAN_SHUSHTAR -> {
                drawRect(Color(0xFF8C7355), Offset(w * 0.12f, h * 0.36f), Size(w * 0.76f, h * 0.42f))
                for (i in 0..2) {
                    drawRect(Color(0xFF5AD4E6), Offset(w * (0.22f + i * 0.23f), h * 0.48f), Size(w * 0.12f, h * 0.30f))
                }
            }
            StageVisualTheme.BEHBAHAN_ARJAN -> {
                drawRect(Color(0xFF8C5C3E), Offset(w * 0.22f, h * 0.56f), Size(w * 0.56f, h * 0.22f))
                drawArc(
                    color = Color(0xFFFFD166),
                    startAngle = 225f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(w * 0.38f, h * 0.22f),
                    size = Size(h * 0.36f, h * 0.36f),
                    style = Stroke(width = 5f)
                )
            }
            StageVisualTheme.BEHBAHAN_CHAHARTAQI -> {
                drawRect(Color(0xFF9C7B5C), Offset(w * 0.26f, h * 0.42f), Size(w * 0.48f, h * 0.36f))
                drawCircle(Color(0xFFB08D6A), h * 0.17f, Offset(w * 0.50f, h * 0.38f))
                drawCircle(Color(0xFFFF9F1C), h * 0.09f, Offset(w * 0.50f, h * 0.62f))
            }
            StageVisualTheme.BEHBAHAN_QALEH_MADRESEH -> {
                drawRect(Color(0xFF9E6B47), Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.34f))
                drawRect(Color(0xFF7D4E2D), Offset(w * 0.16f, h * 0.32f), Size(w * 0.10f, h * 0.46f))
                drawRect(Color(0xFF7D4E2D), Offset(w * 0.74f, h * 0.32f), Size(w * 0.10f, h * 0.46f))
            }
            StageVisualTheme.BEHBAHAN_MARUN_DAM -> {
                val dam = Path().apply {
                    moveTo(w * 0.14f, h * 0.78f)
                    lineTo(w * 0.28f, h * 0.34f)
                    lineTo(w * 0.72f, h * 0.34f)
                    lineTo(w * 0.86f, h * 0.78f)
                    close()
                }
                drawPath(dam, Color(0xFF45697D))
                drawRect(Color(0xFF38BDD4), Offset(w * 0.42f, h * 0.34f), Size(w * 0.16f, h * 0.44f))
            }
            StageVisualTheme.BEHBAHAN_NARGES -> {
                drawOval(Color(0xFF2D7A4E), Offset(w * 0.05f, h * 0.56f), Size(w * 0.90f, h * 0.24f))
                for (i in 0..2) {
                    val nx = w * (0.28f + i * 0.22f)
                    drawCircle(Color.White, 6f, Offset(nx, h * 0.54f))
                    drawCircle(Color(0xFFFFCA3A), 3f, Offset(nx, h * 0.54f))
                }
            }
            StageVisualTheme.KERMAN_ARG_BAM -> {
                drawRect(Color(0xFFA66942), Offset(w * 0.16f, h * 0.50f), Size(w * 0.68f, h * 0.28f))
                drawRect(Color(0xFFA66942), Offset(w * 0.30f, h * 0.34f), Size(w * 0.40f, h * 0.18f))
                drawRect(Color(0xFF8C5332), Offset(w * 0.42f, h * 0.22f), Size(w * 0.16f, h * 0.14f))
            }
            StageVisualTheme.KERMAN_ARG_RAYEN -> {
                drawRect(Color(0xFF8C6352), Offset(w * 0.20f, h * 0.42f), Size(w * 0.60f, h * 0.36f))
                drawRect(Color(0xFF6E4B3C), Offset(w * 0.16f, h * 0.30f), Size(w * 0.11f, h * 0.48f))
                drawRect(Color(0xFF6E4B3C), Offset(w * 0.73f, h * 0.30f), Size(w * 0.11f, h * 0.48f))
                drawCircle(Color(0xFF473026), h * 0.11f, Offset(w * 0.50f, h * 0.68f))
            }
            StageVisualTheme.KERMAN_SHAZDEH_GARDEN -> {
                drawRect(Color(0xFF1F6E58), Offset(w * 0.12f, h * 0.60f), Size(w * 0.76f, h * 0.18f))
                drawRect(Color(0xFFD9AE7E), Offset(w * 0.34f, h * 0.38f), Size(w * 0.32f, h * 0.22f))
                drawRect(Color(0xFF28A3B8), Offset(w * 0.46f, h * 0.58f), Size(w * 0.08f, h * 0.20f))
            }
            StageVisualTheme.KERMAN_KALUTS -> {
                drawRect(Color(0xFFB86B38), Offset(w * 0.20f, h * 0.34f), Size(w * 0.18f, h * 0.44f))
                drawRect(Color(0xFFA25A2C), Offset(w * 0.54f, h * 0.26f), Size(w * 0.22f, h * 0.52f))
            }
            StageVisualTheme.KERMAN_MEYMAND -> {
                drawRect(Color(0xFF7A5644), Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.50f))
                drawCircle(Color(0xFF281812), h * 0.10f, Offset(w * 0.34f, h * 0.56f))
                drawCircle(Color(0xFF281812), h * 0.10f, Offset(w * 0.64f, h * 0.56f))
            }
            StageVisualTheme.HORMOZGAN_HARBOR -> {
                drawRect(Color(0xFF088094), Offset(0f, h * 0.66f), Size(w, h * 0.14f))
                drawRect(Color(0xFFE9D8A6), Offset(w * 0.16f, h * 0.30f), Size(w * 0.10f, h * 0.38f))
                val sail = Path().apply {
                    moveTo(w * 0.50f, h * 0.24f)
                    lineTo(w * 0.72f, h * 0.64f)
                    lineTo(w * 0.50f, h * 0.64f)
                    close()
                }
                drawPath(sail, Color.White)
            }
            StageVisualTheme.HORMOZGAN_QESHM -> {
                drawRect(Color(0xFFC29B70), Offset(w * 0.14f, h * 0.26f), Size(w * 0.18f, h * 0.50f))
                drawRect(Color(0xFFD4AC7E), Offset(w * 0.68f, h * 0.32f), Size(w * 0.18f, h * 0.44f))
                drawRect(Color(0xFF109198), Offset(0f, h * 0.68f), Size(w, h * 0.10f))
                drawCircle(Color(0xFF247A53), h * 0.14f, Offset(w * 0.50f, h * 0.58f))
            }
            StageVisualTheme.HORMOZGAN_HORMOZ -> {
                val cliff = Path().apply {
                    moveTo(w * 0.14f, h * 0.78f)
                    lineTo(w * 0.44f, h * 0.26f)
                    lineTo(w * 0.82f, h * 0.78f)
                    close()
                }
                drawPath(cliff, Color(0xFF9B2226))
                drawRect(Color(0xFFEE9B00), Offset(w * 0.28f, h * 0.56f), Size(w * 0.36f, h * 0.06f))
            }
            StageVisualTheme.HORMOZGAN_KISH -> {
                drawRect(Color(0xFF14B2B8), Offset(0f, h * 0.66f), Size(w, h * 0.14f))
                val hull = Path().apply {
                    moveTo(w * 0.26f, h * 0.56f)
                    lineTo(w * 0.78f, h * 0.58f)
                    lineTo(w * 0.72f, h * 0.68f)
                    lineTo(w * 0.32f, h * 0.68f)
                    close()
                }
                drawPath(hull, Color(0xFF26303E))
                drawRect(Color(0xFF9E2A2B), Offset(w * 0.46f, h * 0.38f), Size(w * 0.10f, h * 0.18f))
            }
            StageVisualTheme.TEHRAN_MILAD_SKYLINE -> {
                drawRect(Color(0xFF334E68), Offset(w * 0.16f, h * 0.42f), Size(w * 0.18f, h * 0.36f))
                drawRect(Color(0xFF2B4C7E), Offset(w * 0.46f, h * 0.16f), Size(w * 0.08f, h * 0.62f))
                drawOval(Color(0xFF48CAE4), Offset(w * 0.38f, h * 0.26f), Size(w * 0.24f, h * 0.10f))
                drawRect(Color(0xFF3D5A73), Offset(w * 0.68f, h * 0.48f), Size(w * 0.18f, h * 0.30f))
            }
            StageVisualTheme.TEHRAN_AZADI_SQUARE -> {
                drawRect(Color(0xFFE9EBEF), Offset(w * 0.28f, h * 0.34f), Size(w * 0.44f, h * 0.44f))
                drawCircle(Color(0xFF1A2A4A), h * 0.13f, Offset(w * 0.50f, h * 0.68f))
                drawRect(Color(0xFF48CAE4), Offset(w * 0.14f, h * 0.24f), Size(w * 0.22f, h * 0.05f))
            }
            StageVisualTheme.TEHRAN_GOLESTAN_PALACE -> {
                drawRect(Color(0xFFD9AE7E), Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.36f))
                drawRect(Color(0xFF00A8B5), Offset(w * 0.22f, h * 0.42f), Size(w * 0.56f, h * 0.07f))
                drawRect(Color(0xFFFFCA3A), Offset(w * 0.42f, h * 0.54f), Size(w * 0.16f, h * 0.24f))
            }
            StageVisualTheme.TEHRAN_DARBAND -> {
                drawRect(Color(0xFF5D534A), Offset(w * 0.14f, h * 0.30f), Size(w * 0.24f, h * 0.48f))
                drawRect(Color(0xFF5D534A), Offset(w * 0.62f, h * 0.26f), Size(w * 0.24f, h * 0.52f))
                drawRect(Color(0xFF48CAE4), Offset(w * 0.44f, h * 0.48f), Size(w * 0.12f, h * 0.30f))
            }
            StageVisualTheme.TEHRAN_TOCHAL_PEAKS -> {
                val peak = Path().apply {
                    moveTo(w * 0.10f, h * 0.78f)
                    lineTo(w * 0.48f, h * 0.20f)
                    lineTo(w * 0.90f, h * 0.78f)
                    close()
                }
                drawPath(peak, Color(0xFF4A607A))
                drawRect(Color.White, Offset(w * 0.42f, h * 0.24f), Size(w * 0.14f, h * 0.08f))
                drawRect(Color(0xFFE63946), Offset(w * 0.68f, h * 0.38f), Size(w * 0.14f, h * 0.11f))
            }
            StageVisualTheme.ALBORZ_CHALOUS_ROAD -> {
                drawRect(Color(0xFF2D6A4F), Offset(w * 0.10f, h * 0.34f), Size(w * 0.30f, h * 0.44f))
                drawRect(Color(0xFF40916C), Offset(w * 0.60f, h * 0.28f), Size(w * 0.30f, h * 0.50f))
                drawRect(Color(0xFF374151), Offset(0f, h * 0.66f), Size(w, h * 0.12f))
            }
            StageVisualTheme.ALBORZ_AMIR_KABIR_DAM -> {
                drawRect(Color(0xFF5D534A), Offset(w * 0.20f, h * 0.34f), Size(w * 0.60f, h * 0.44f))
                drawRect(Color(0xFF48CAE4), Offset(w * 0.42f, h * 0.36f), Size(w * 0.16f, h * 0.42f))
            }
            StageVisualTheme.ALBORZ_SHAHRESTANAK -> {
                drawRect(Color(0xFFA47148), Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.34f))
                drawRect(Color(0xFFD4A373), Offset(w * 0.34f, h * 0.32f), Size(w * 0.32f, h * 0.14f))
            }
            StageVisualTheme.ALBORZ_TALEQAN -> {
                drawRect(Color(0xFF289CB5), Offset(0f, h * 0.64f), Size(w, h * 0.14f))
                drawCircle(Color(0xFF2D6A4F), h * 0.18f, Offset(w * 0.28f, h * 0.52f))
                drawCircle(Color(0xFF40916C), h * 0.20f, Offset(w * 0.72f, h * 0.50f))
            }
            StageVisualTheme.KHORASAN_TUS_FERDOWSI -> {
                drawRect(Color(0xFFC8B69A), Offset(w * 0.18f, h * 0.60f), Size(w * 0.64f, h * 0.18f))
                drawRect(Color(0xFFD8C7AC), Offset(w * 0.30f, h * 0.36f), Size(w * 0.40f, h * 0.24f))
                drawRect(Color(0xFFE9DEC9), Offset(w * 0.38f, h * 0.26f), Size(w * 0.24f, h * 0.10f))
            }
            StageVisualTheme.KHORASAN_KOOH_SANGI -> {
                drawCircle(Color(0xFF5D657A), h * 0.22f, Offset(w * 0.30f, h * 0.56f))
                drawCircle(Color(0xFF6E778F), h * 0.26f, Offset(w * 0.68f, h * 0.52f))
                drawRect(Color(0xFF00B4D8), Offset(w * 0.42f, h * 0.64f), Size(w * 0.16f, h * 0.14f))
            }
            StageVisualTheme.KHORASAN_MASHHAD_HERITAGE -> {
                drawRect(Color(0xFFA47148), Offset(w * 0.14f, h * 0.38f), Size(w * 0.72f, h * 0.40f))
                drawCircle(Color(0xFF00B4D8), h * 0.14f, Offset(w * 0.34f, h * 0.62f))
                drawCircle(Color(0xFF00B4D8), h * 0.14f, Offset(w * 0.66f, h * 0.62f))
            }
            StageVisualTheme.KHORASAN_KANG_VILLAGE -> {
                for (i in 0..2) {
                    val hx = w * (0.16f + i * 0.23f)
                    val hh = h * (0.24f + i * 0.11f)
                    drawRect(Color(0xFFB8926A), Offset(hx, h * 0.78f - hh), Size(w * 0.21f, hh))
                    drawRect(Color(0xFFFFD166), Offset(hx + w * 0.06f, h * 0.78f - hh + 6f), Size(w * 0.07f, 6f))
                }
            }
            StageVisualTheme.KOHGILUYEH_YASUJ -> {
                drawRect(Color(0xFF3E4A43), Offset(w * 0.22f, h * 0.26f), Size(w * 0.56f, h * 0.52f))
                drawRect(Color(0xFF90E0EF), Offset(w * 0.38f, h * 0.26f), Size(w * 0.24f, h * 0.52f))
            }
            StageVisualTheme.KOHGILUYEH_SISAKHT -> {
                drawCircle(Color(0xFF2D6A4F), h * 0.20f, Offset(w * 0.28f, h * 0.56f))
                drawCircle(Color(0xFF40916C), h * 0.22f, Offset(w * 0.70f, h * 0.54f))
                drawCircle(Color(0xFFE63946), 4.5f, Offset(w * 0.48f, h * 0.48f))
            }
            StageVisualTheme.KOHGILUYEH_DENA_RANGE -> {
                val dena = Path().apply {
                    moveTo(w * 0.10f, h * 0.78f)
                    lineTo(w * 0.38f, h * 0.24f)
                    lineTo(w * 0.60f, h * 0.46f)
                    lineTo(w * 0.80f, h * 0.22f)
                    lineTo(w * 0.94f, h * 0.78f)
                    close()
                }
                drawPath(dena, Color(0xFF43616E))
                drawRect(Color.White, Offset(w * 0.33f, h * 0.26f), Size(w * 0.11f, h * 0.07f))
            }
            StageVisualTheme.KOHGILUYEH_MARGOON -> {
                drawRect(Color(0xFF4A5859), Offset(w * 0.16f, h * 0.24f), Size(w * 0.68f, h * 0.54f))
                for (i in 0..2) {
                    drawRect(Color(0xFF90E0EF), Offset(w * (0.24f + i * 0.20f), h * 0.26f), Size(w * 0.11f, h * 0.52f))
                }
            }
            StageVisualTheme.LORESTAN_KIYU_LAKE -> {
                drawRect(Color(0xFF219EBC), Offset(0f, h * 0.62f), Size(w, h * 0.16f))
                drawCircle(Color(0xFF3A5A40), h * 0.16f, Offset(w * 0.30f, h * 0.48f))
                drawCircle(Color(0xFF588157), h * 0.18f, Offset(w * 0.70f, h * 0.46f))
            }
            StageVisualTheme.LORESTAN_SHAPOURI_BRIDGE -> {
                drawRect(Color(0xFF8C6D4F), Offset(w * 0.10f, h * 0.42f), Size(w * 0.80f, h * 0.36f))
                for (i in 0..2) {
                    drawRoundRect(
                        color = Color(0xFF48CAE4),
                        topLeft = Offset(w * (0.18f + i * 0.24f), h * 0.54f),
                        size = Size(w * 0.14f, h * 0.24f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            StageVisualTheme.LORESTAN_FALAK_OL_AFLAK -> {
                drawOval(Color(0xFF3A5A40), Offset(w * 0.14f, h * 0.56f), Size(w * 0.72f, h * 0.24f))
                drawRect(Color(0xFF8C6D4F), Offset(w * 0.28f, h * 0.32f), Size(w * 0.44f, h * 0.30f))
                drawRect(Color(0xFF6B4E35), Offset(w * 0.24f, h * 0.26f), Size(w * 0.10f, h * 0.36f))
                drawRect(Color(0xFF6B4E35), Offset(w * 0.66f, h * 0.26f), Size(w * 0.10f, h * 0.36f))
            }
            StageVisualTheme.LORESTAN_BISHEH_WATERFALL -> {
                drawRect(Color(0xFF3E4A3D), Offset(w * 0.16f, h * 0.24f), Size(w * 0.68f, h * 0.54f))
                drawRect(Color(0xFF48CAE4), Offset(w * 0.40f, h * 0.26f), Size(w * 0.20f, h * 0.52f))
                drawRect(Color(0xFF5D534A), Offset(w * 0.10f, h * 0.44f), Size(w * 0.80f, h * 0.08f))
            }
        }
    }
}

private fun themeColors(theme: StageVisualTheme, palette: RegionThemePalette): Pair<Color, Color> = when (theme) {
    StageVisualTheme.ISFAHAN_NAQSH_E_JAHAN -> Color(0xFF2B7BB2) to Color(0xFFC8E9FA)
    StageVisualTheme.ISFAHAN_BRIDGE_RIVER -> Color(0xFF1F5D82) to Color(0xFFEBAE74)
    StageVisualTheme.ISFAHAN_SIO_SE_POL -> Color(0xFF42679E) to Color(0xFFF6A564)
    StageVisualTheme.ISFAHAN_BAZAAR_ARCHES -> Color(0xFF251B28) to Color(0xFF7D4B34)
    StageVisualTheme.ISFAHAN_EASTERN_CORRIDOR -> Color(0xFF2E3A5E) to Color(0xFFD99559)
    StageVisualTheme.YAZD_MUD_ALLEYS -> Color(0xFF5D2A1F) to Color(0xFFD9874E)
    StageVisualTheme.YAZD_BADGIR_SKYLINE -> Color(0xFF6B2D26) to Color(0xFFE07A3C)
    StageVisualTheme.YAZD_DESERT_MIRAGE -> Color(0xFF8C3B22) to Color(0xFFF4BD68)
    StageVisualTheme.SHIRAZ_BAGH_ERAM -> Color(0xFF1A4B5C) to Color(0xFF76B7A7)
    StageVisualTheme.SHIRAZ_DARVAZEH_QURAN -> Color(0xFF1F3B61) to Color(0xFFE89B75)
    StageVisualTheme.SHIRAZ_HAFEZIEH -> Color(0xFF2B183D) to Color(0xFFC86D88)
    StageVisualTheme.SHIRAZ_TAKHT_E_JAMSHID -> Color(0xFF3E2232) to Color(0xFFE39C5D)
    StageVisualTheme.GILAN_HYRCANIAN_FOREST -> Color(0xFF143D32) to Color(0xFF72B592)
    StageVisualTheme.GILAN_WATERFALL_RIVER -> Color(0xFF12464D) to Color(0xFF83D0C9)
    StageVisualTheme.GILAN_MASOULEH -> Color(0xFF234D59) to Color(0xFFCDE5D7)
    StageVisualTheme.GILAN_QALEH_RUDKHAN -> Color(0xFF1A383E) to Color(0xFF5D9681)
    StageVisualTheme.GILAN_ANZALI_LAGOON -> Color(0xFF1E5266) to Color(0xFF9ED8D6)
    StageVisualTheme.KHUZESTAN_PALMS -> Color(0xFF6B3219) to Color(0xFFECA85B)
    StageVisualTheme.KHUZESTAN_VILLAGE -> Color(0xFF783E21) to Color(0xFFE9BA72)
    StageVisualTheme.KHUZESTAN_SHADEGAN -> Color(0xFF3E4A2F) to Color(0xFFE6BA70)
    StageVisualTheme.KHUZESTAN_SHUSHTAR -> Color(0xFF3E4868) to Color(0xFFE3A864)
    StageVisualTheme.BEHBAHAN_ARJAN -> Color(0xFF52231B) to Color(0xFFE69D53)
    StageVisualTheme.BEHBAHAN_CHAHARTAQI -> Color(0xFF422C38) to Color(0xFFE6A267)
    StageVisualTheme.BEHBAHAN_QALEH_MADRESEH -> Color(0xFF4C3326) to Color(0xFFDFA062)
    StageVisualTheme.BEHBAHAN_MARUN_DAM -> Color(0xFF1A4B69) to Color(0xFF76C2D4)
    StageVisualTheme.BEHBAHAN_NARGES -> Color(0xFF24576B) to Color(0xFFB8E2B8)
    StageVisualTheme.KERMAN_ARG_BAM -> Color(0xFF5E2B1E) to Color(0xFFE8A464)
    StageVisualTheme.KERMAN_ARG_RAYEN -> Color(0xFF3E3552) to Color(0xFFD99562)
    StageVisualTheme.KERMAN_SHAZDEH_GARDEN -> Color(0xFF1B4F5A) to Color(0xFF7AC2A8)
    StageVisualTheme.KERMAN_KALUTS -> Color(0xFF7A321C) to Color(0xFFF2BE6A)
    StageVisualTheme.KERMAN_MEYMAND -> Color(0xFF47332C) to Color(0xFFC78F65)
    StageVisualTheme.HORMOZGAN_HARBOR -> Color(0xFF0B4666) to Color(0xFF54B6CC)
    StageVisualTheme.HORMOZGAN_QESHM -> Color(0xFF14525B) to Color(0xFF8BD8C4)
    StageVisualTheme.HORMOZGAN_HORMOZ -> Color(0xFF6B2125) to Color(0xFFE58C65)
    StageVisualTheme.HORMOZGAN_KISH -> Color(0xFF1D4E73) to Color(0xFFF49D78)
    StageVisualTheme.TEHRAN_MILAD_SKYLINE -> Color(0xFF283E78) to Color(0xFFF4B886)
    StageVisualTheme.TEHRAN_AZADI_SQUARE -> Color(0xFF23395B) to Color(0xFFE69F66)
    StageVisualTheme.TEHRAN_GOLESTAN_PALACE -> Color(0xFF1F4E5F) to Color(0xFFD4A373)
    StageVisualTheme.TEHRAN_DARBAND -> Color(0xFF224B42) to Color(0xFF82C4B0)
    StageVisualTheme.TEHRAN_TOCHAL_PEAKS -> Color(0xFF1D3557) to Color(0xFFA8DADC)
    StageVisualTheme.ALBORZ_CHALOUS_ROAD -> Color(0xFF1B4965) to Color(0xFF7FD1AE)
    StageVisualTheme.ALBORZ_AMIR_KABIR_DAM -> Color(0xFF144552) to Color(0xFF6EC1D4)
    StageVisualTheme.ALBORZ_SHAHRESTANAK -> Color(0xFF2B4138) to Color(0xFFE0B16E)
    StageVisualTheme.ALBORZ_TALEQAN -> Color(0xFF184E77) to Color(0xFF76C893)
    StageVisualTheme.KHORASAN_TUS_FERDOWSI -> Color(0xFF1B3B5A) to Color(0xFFDFB87E)
    StageVisualTheme.KHORASAN_KOOH_SANGI -> Color(0xFF2E3A59) to Color(0xFFE29578)
    StageVisualTheme.KHORASAN_MASHHAD_HERITAGE -> Color(0xFF2B334E) to Color(0xFFCF9E6A)
    StageVisualTheme.KHORASAN_KANG_VILLAGE -> Color(0xFF2D4654) to Color(0xFFCBB89D)
    StageVisualTheme.KOHGILUYEH_YASUJ -> Color(0xFF104547) to Color(0xFF97D8B2)
    StageVisualTheme.KOHGILUYEH_SISAKHT -> Color(0xFF1D4D4F) to Color(0xFFB5E48C)
    StageVisualTheme.KOHGILUYEH_DENA_RANGE -> Color(0xFF1D3E53) to Color(0xFFA0C4D4)
    StageVisualTheme.KOHGILUYEH_MARGOON -> Color(0xFF16425B) to Color(0xFF81C3D7)
    StageVisualTheme.LORESTAN_KIYU_LAKE -> Color(0xFF1B4965) to Color(0xFF84D2C5)
    StageVisualTheme.LORESTAN_SHAPOURI_BRIDGE -> Color(0xFF3D3430) to Color(0xFFE2A76F)
    StageVisualTheme.LORESTAN_FALAK_OL_AFLAK -> Color(0xFF22333B) to Color(0xFFD9A066)
    StageVisualTheme.LORESTAN_BISHEH_WATERFALL -> Color(0xFF1B4332) to Color(0xFF74C69D)
}
