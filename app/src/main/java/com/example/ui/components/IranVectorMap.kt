package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.features.regions.RegionId
import com.example.features.regions.RegionInfo
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SandCream
import kotlin.math.hypot

data class IranMapTransform(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
) {
    fun toScreen(nx: Float, ny: Float): Offset =
        Offset(left + nx * width, top + ny * height)

    fun toNormalized(x: Float, y: Float): Offset =
        Offset(
            x = ((x - left) / width.coerceAtLeast(1f)),
            y = ((y - top) / height.coerceAtLeast(1f))
        )
}

object IranVectorMapData {
    // Aspect ratio of Iran bounding box (lon ~44.0..63.3, lat ~25.0..39.8 adjusted for mid-latitude cos(32°))
    private const val MAP_ASPECT_RATIO = 1.12f

    fun computeTransform(canvasWidth: Float, canvasHeight: Float): IranMapTransform {
        val padX = canvasWidth * 0.045f
        val padY = canvasHeight * 0.055f
        val availW = (canvasWidth - padX * 2f).coerceAtLeast(1f)
        val availH = (canvasHeight - padY * 2f).coerceAtLeast(1f)
        val drawW: Float
        val drawH: Float
        if (availW / availH > MAP_ASPECT_RATIO) {
            drawH = availH
            drawW = drawH * MAP_ASPECT_RATIO
        } else {
            drawW = availW
            drawH = drawW / MAP_ASPECT_RATIO
        }
        val left = (canvasWidth - drawW) * 0.5f
        val top = (canvasHeight - drawH) * 0.5f
        return IranMapTransform(left, top, drawW, drawH)
    }

    // Accurate geographic silhouette of Iran in normalized [0..1, 0..1] map coordinates
    val iranOutline: List<Pair<Float, Float>> = listOf(
        0.04f to 0.04f, // Maku / NW Bazargan
        0.10f to 0.03f, // Aras river bend
        0.17f to 0.04f, // Jolfa / Parsabad
        0.22f to 0.08f, // Mughan / Astara
        0.25f to 0.14f, // Talesh / Anzali coast
        0.31f to 0.19f, // Rasht / Rudsar
        0.38f to 0.21f, // Sari / Babolsar
        0.47f to 0.20f, // Gorgan bay
        0.51f to 0.14f, // Turkmen Sahra / Incheh Borun
        0.58f to 0.14f, // Bojnurd / Quchan border
        0.68f to 0.15f, // Kalat / Sarakhs NE corner
        0.79f to 0.21f, // Sarakhs / Torbat-e Jam
        0.80f to 0.30f, // Taybad / Khaf
        0.82f to 0.39f, // Qaen / Birjand
        0.84f to 0.48f, // Nehbandan
        0.86f to 0.54f, // Zabol / Hamun
        0.84f to 0.62f, // Zahedan
        0.89f to 0.69f, // Mirjaveh / Khash
        0.94f to 0.77f, // Saravan
        0.96f to 0.88f, // Pishin / Chabahar east
        0.88f to 0.92f, // Chabahar bay
        0.78f to 0.91f, // Konarak / Jask
        0.69f to 0.92f, // Jask / Sirik
        0.64f to 0.84f, // Bandar Abbas / Strait of Hormuz
        0.57f to 0.85f, // Bandar Lengeh
        0.49f to 0.81f, // Parsian / Asaluyeh
        0.42f to 0.77f, // Kangan / Bushehr coast
        0.37f to 0.69f, // Bushehr / Genaveh
        0.30f to 0.64f, // Mahshahr / Hendijan
        0.21f to 0.64f, // Abadan / Arvand Rud
        0.18f to 0.57f, // Ahvaz / Susangerd
        0.16f to 0.49f, // Dehloran / Mehran
        0.12f to 0.42f, // Ilam / Qasr-e Shirin
        0.10f to 0.34f, // Kermanshah / Sanandaj
        0.07f to 0.25f, // Marivan / Sardasht
        0.05f to 0.16f, // Piranshahr / Urmia west
        0.03f to 0.09f  // Salmas / Khoy
    )

    // Caspian Sea south basin (above Gilan/Mazandaran/Golestan)
    val caspianSea: List<Pair<Float, Float>> = listOf(
        0.22f to 0.01f,
        0.52f to 0.01f,
        0.53f to 0.08f,
        0.51f to 0.14f,
        0.46f to 0.19f,
        0.38f to 0.21f,
        0.31f to 0.19f,
        0.25f to 0.14f,
        0.22f to 0.07f
    )

    // Lake Urmia in NW Iran
    val lakeUrmia: List<Pair<Float, Float>> = listOf(
        0.10f to 0.10f,
        0.13f to 0.11f,
        0.14f to 0.17f,
        0.12f to 0.21f,
        0.09f to 0.19f,
        0.09f to 0.13f
    )

    // Persian Gulf, Strait of Hormuz & Sea of Oman southern maritime basin
    val southernWaters: List<Pair<Float, Float>> = listOf(
        0.19f to 0.65f,
        0.24f to 0.65f,
        0.31f to 0.65f,
        0.37f to 0.70f,
        0.43f to 0.78f,
        0.50f to 0.82f,
        0.58f to 0.86f,
        0.64f to 0.84f,
        0.69f to 0.92f,
        0.79f to 0.92f,
        0.90f to 0.93f,
        0.98f to 0.90f,
        0.99f to 0.99f,
        0.18f to 0.99f
    )

    // Major Iranian islands in Persian Gulf (Qeshm, Kish, Hormoz)
    val qeshmIsland: List<Pair<Float, Float>> = listOf(
        0.58f to 0.87f,
        0.63f to 0.86f,
        0.64f to 0.875f,
        0.59f to 0.885f
    )
    val kishIsland: Pair<Float, Float> = 0.52f to 0.855f
    val hormozIsland: Pair<Float, Float> = 0.65f to 0.865f

    // Highlightable polygons for the 7 active provinces (geographically situated within Iran)
    val provincePolygons: Map<RegionId, List<Pair<Float, Float>>> = mapOf(
        RegionId.GILAN to listOf(
            0.22f to 0.08f,
            0.25f to 0.14f,
            0.31f to 0.19f,
            0.32f to 0.22f,
            0.26f to 0.23f,
            0.22f to 0.18f
        ),
        RegionId.KHUZESTAN to listOf(
            0.16f to 0.49f,
            0.26f to 0.49f,
            0.31f to 0.56f,
            0.30f to 0.64f,
            0.21f to 0.64f,
            0.18f to 0.57f
        ),
        RegionId.ISFAHAN to listOf(
            0.30f to 0.37f,
            0.46f to 0.36f,
            0.50f to 0.46f,
            0.45f to 0.57f,
            0.34f to 0.56f,
            0.29f to 0.47f
        ),
        RegionId.YAZD to listOf(
            0.46f to 0.39f,
            0.59f to 0.42f,
            0.62f to 0.55f,
            0.55f to 0.61f,
            0.46f to 0.57f,
            0.48f to 0.47f
        ),
        RegionId.SHIRAZ to listOf(
            0.32f to 0.57f,
            0.46f to 0.57f,
            0.53f to 0.64f,
            0.51f to 0.77f,
            0.42f to 0.77f,
            0.37f to 0.69f,
            0.31f to 0.64f
        ),
        RegionId.KERMAN to listOf(
            0.58f to 0.52f,
            0.76f to 0.53f,
            0.78f to 0.69f,
            0.71f to 0.80f,
            0.60f to 0.79f,
            0.55f to 0.66f
        ),
        RegionId.HORMOZGAN to listOf(
            0.49f to 0.79f,
            0.61f to 0.79f,
            0.72f to 0.81f,
            0.73f to 0.91f,
            0.64f to 0.84f,
            0.57f to 0.85f,
            0.49f to 0.81f
        ),
        RegionId.TEHRAN to listOf(
            0.34f to 0.25f,
            0.45f to 0.24f,
            0.46f to 0.33f,
            0.35f to 0.34f
        ),
        RegionId.ALBORZ to listOf(
            0.26f to 0.22f,
            0.34f to 0.22f,
            0.34f to 0.29f,
            0.26f to 0.29f
        ),
        RegionId.KHORASAN_RAZAVI to listOf(
            0.63f to 0.16f,
            0.79f to 0.21f,
            0.81f to 0.37f,
            0.66f to 0.38f,
            0.62f to 0.26f
        ),
        RegionId.KOHGILUYEH to listOf(
            0.27f to 0.58f,
            0.36f to 0.58f,
            0.37f to 0.69f,
            0.29f to 0.68f
        ),
        RegionId.LORESTAN to listOf(
            0.14f to 0.37f,
            0.28f to 0.36f,
            0.29f to 0.48f,
            0.16f to 0.49f
        )
    )

    // Subtle internal regional divider lines for cartographic depth
    val internalBorders: List<List<Pair<Float, Float>>> = listOf(
        listOf(0.10f to 0.24f, 0.24f to 0.24f, 0.34f to 0.29f, 0.48f to 0.28f),
        listOf(0.16f to 0.48f, 0.29f to 0.47f, 0.34f to 0.36f, 0.46f to 0.36f),
        listOf(0.46f to 0.36f, 0.59f to 0.41f, 0.72f to 0.38f, 0.82f to 0.40f),
        listOf(0.58f to 0.52f, 0.76f to 0.53f, 0.85f to 0.54f),
        listOf(0.71f to 0.80f, 0.79f to 0.76f, 0.88f to 0.72f)
    )

    fun buildPath(points: List<Pair<Float, Float>>, t: IranMapTransform, close: Boolean = true): Path {
        return Path().apply {
            points.forEachIndexed { idx, (nx, ny) ->
                val pt = t.toScreen(nx, ny)
                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
            if (close) close()
        }
    }

    fun pointInPolygon(nx: Float, ny: Float, poly: List<Pair<Float, Float>>): Boolean {
        var inside = false
        var j = poly.lastIndex
        for (i in poly.indices) {
            val (xi, yi) = poly[i]
            val (xj, yj) = poly[j]
            val intersect = ((yi > ny) != (yj > ny)) &&
                (nx < (xj - xi) * (ny - yi) / ((yj - yi).takeIf { kotlin.math.abs(it) > 1e-6f } ?: 1e-6f) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    fun findTappedProvince(
        tapOffset: Offset,
        transform: IranMapTransform,
        regions: List<RegionInfo>
    ): RegionInfo? {
        val norm = transform.toNormalized(tapOffset.x, tapOffset.y)
        // Check nearest pin within tap radius first
        val nearestPin = regions
            .map { it to hypot((norm.x - it.mapXFraction).toDouble(), (norm.y - it.mapYFraction).toDouble()) }
            .filter { it.second <= 0.085 }
            .minByOrNull { it.second }
            ?.first
        if (nearestPin != null) return nearestPin

        // Fall back to province polygon hit test
        return regions.firstOrNull { region ->
            val poly = provincePolygons[region.id] ?: return@firstOrNull false
            pointInPolygon(norm.x, norm.y, poly)
        }
    }
}

fun DrawScope.drawIranVectorMap(
    transform: IranMapTransform,
    regions: List<RegionInfo>,
    selectedRegionId: RegionId,
    unlockedRegionIds: Set<RegionId>
) {
    val waterFill = Color(0xFF0A4F63).copy(alpha = 0.72f)
    val waterBorder = Color(0xFF38A3B8).copy(alpha = 0.65f)

    // 1. Seas & Lakes
    val caspianPath = IranVectorMapData.buildPath(IranVectorMapData.caspianSea, transform)
    drawPath(caspianPath, color = waterFill)
    drawPath(caspianPath, color = waterBorder, style = Stroke(width = 2.2f))

    val southSeaPath = IranVectorMapData.buildPath(IranVectorMapData.southernWaters, transform)
    drawPath(southSeaPath, color = waterFill)
    drawPath(southSeaPath, color = waterBorder, style = Stroke(width = 2.2f))

    // Subtle sea wave arcs
    for (i in 0..3) {
        val wy = 0.90f + i * 0.024f
        val leftPt = transform.toScreen(0.24f + i * 0.05f, wy)
        val rightPt = transform.toScreen(0.76f - i * 0.04f, wy)
        drawLine(
            color = Color(0xFF6AD4E4).copy(alpha = 0.25f),
            start = leftPt,
            end = rightPt,
            strokeWidth = 2f
        )
    }

    // 2. Country landmass silhouette
    val iranPath = IranVectorMapData.buildPath(IranVectorMapData.iranOutline, transform)
    drawPath(
        path = iranPath,
        brush = androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(Color(0xFF1F4B5E), Color(0xFF2D6472), Color(0xFF6B5338))
        )
    )

    // 3. Internal cartographic province dividers
    IranVectorMapData.internalBorders.forEach { border ->
        val borderPath = IranVectorMapData.buildPath(border, transform, close = false)
        drawPath(
            path = borderPath,
            color = SandCream.copy(alpha = 0.16f),
            style = Stroke(width = 1.6f)
        )
    }

    // 4. Active 7 provinces highlight fills
    regions.forEach { region ->
        val poly = IranVectorMapData.provincePolygons[region.id] ?: return@forEach
        val pPath = IranVectorMapData.buildPath(poly, transform)
        val isSelected = region.id == selectedRegionId
        val isUnlocked = unlockedRegionIds.contains(region.id)
        val baseColor = Color(region.palette.badgeColorHex)
        val fillColor = when {
            isSelected -> baseColor.copy(alpha = 0.56f)
            isUnlocked -> baseColor.copy(alpha = 0.28f)
            else -> Color(0xFF163242).copy(alpha = 0.35f)
        }
        drawPath(pPath, color = fillColor)
        drawPath(
            path = pPath,
            color = if (isSelected) SaffronGold else SandCream.copy(alpha = 0.35f),
            style = Stroke(width = if (isSelected) 3.4f else 1.5f)
        )
    }

    // 5. Lake Urmia inside NW Iran
    val urmiaPath = IranVectorMapData.buildPath(IranVectorMapData.lakeUrmia, transform)
    drawPath(urmiaPath, color = Color(0xFF288FA3).copy(alpha = 0.85f))
    drawPath(urmiaPath, color = Color(0xFF7BE3F5).copy(alpha = 0.5f), style = Stroke(width = 1.5f))

    // 6. Persian Gulf Islands (Qeshm, Hormoz, Kish)
    val qeshmPath = IranVectorMapData.buildPath(IranVectorMapData.qeshmIsland, transform)
    drawPath(qeshmPath, color = Color(0xFF8C6239))
    drawPath(qeshmPath, color = SaffronGold.copy(alpha = 0.7f), style = Stroke(width = 1.4f))

    val kishCenter = transform.toScreen(IranVectorMapData.kishIsland.first, IranVectorMapData.kishIsland.second)
    drawCircle(color = Color(0xFF8C6239), radius = transform.width * 0.011f, center = kishCenter)
    drawCircle(color = SaffronGold.copy(alpha = 0.7f), radius = transform.width * 0.011f, center = kishCenter, style = Stroke(width = 1.2f))

    val hormozCenter = transform.toScreen(IranVectorMapData.hormozIsland.first, IranVectorMapData.hormozIsland.second)
    drawCircle(color = Color(0xFFAE2012), radius = transform.width * 0.009f, center = hormozCenter)

    // 7. Crisp national border stroke on top
    drawPath(
        path = iranPath,
        color = SaffronGold.copy(alpha = 0.88f),
        style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // 8. Journey caravan dashed route connecting ONLY the 7 active provinces
    val routePath = Path()
    regions.sortedBy { it.order }.forEachIndexed { idx, r ->
        val pt = transform.toScreen(r.mapXFraction, r.mapYFraction)
        if (idx == 0) routePath.moveTo(pt.x, pt.y) else routePath.lineTo(pt.x, pt.y)
    }
    drawPath(
        path = routePath,
        color = SandCream.copy(alpha = 0.72f),
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f))
        )
    )
}
