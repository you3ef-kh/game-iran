package com.example.core.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.features.levels.StageVisualTheme
import com.example.features.regions.RegionInfo
import kotlin.math.abs
import kotlin.math.sin

/**
 * Renders distinct Iranian cultural skies, terrain silhouettes, iconic landmarks,
 * and living ambient effects for Gilan, Khuzestan (including Behbahan's 5 stages),
 * Kerman, and Hormozgan.
 */
class ProvinceLandmarkRenderer {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val rect = RectF()
    private val path = Path()

    fun skyColorsForNewThemes(theme: StageVisualTheme, region: RegionInfo): Pair<Int, Int>? = when (theme) {
        StageVisualTheme.GILAN_HYRCANIAN_FOREST -> 0xFF143D32.toInt() to 0xFF72B592.toInt()
        StageVisualTheme.GILAN_WATERFALL_RIVER -> 0xFF12464D.toInt() to 0xFF83D0C9.toInt()
        StageVisualTheme.GILAN_MASOULEH -> 0xFF234D59.toInt() to 0xFFCDE5D7.toInt()
        StageVisualTheme.GILAN_QALEH_RUDKHAN -> 0xFF1A383E.toInt() to 0xFF5D9681.toInt()
        StageVisualTheme.GILAN_ANZALI_LAGOON -> 0xFF1E5266.toInt() to 0xFF9ED8D6.toInt()
        StageVisualTheme.KHUZESTAN_PALMS -> 0xFF6B3219.toInt() to 0xFFECA85B.toInt()
        StageVisualTheme.KHUZESTAN_VILLAGE -> 0xFF783E21.toInt() to 0xFFE9BA72.toInt()
        StageVisualTheme.KHUZESTAN_SHADEGAN -> 0xFF3E4A2F.toInt() to 0xFFE6BA70.toInt()
        StageVisualTheme.KHUZESTAN_SHUSHTAR -> 0xFF3E4868.toInt() to 0xFFE3A864.toInt()
        StageVisualTheme.BEHBAHAN_ARJAN -> 0xFF52231B.toInt() to 0xFFE69D53.toInt()
        StageVisualTheme.BEHBAHAN_CHAHARTAQI -> 0xFF422C38.toInt() to 0xFFE6A267.toInt()
        StageVisualTheme.BEHBAHAN_QALEH_MADRESEH -> 0xFF4C3326.toInt() to 0xFFDFA062.toInt()
        StageVisualTheme.BEHBAHAN_MARUN_DAM -> 0xFF1A4B69.toInt() to 0xFF76C2D4.toInt()
        StageVisualTheme.BEHBAHAN_NARGES -> 0xFF24576B.toInt() to 0xFFB8E2B8.toInt()
        StageVisualTheme.KERMAN_ARG_BAM -> 0xFF5E2B1E.toInt() to 0xFFE8A464.toInt()
        StageVisualTheme.KERMAN_ARG_RAYEN -> 0xFF3E3552.toInt() to 0xFFD99562.toInt()
        StageVisualTheme.KERMAN_SHAZDEH_GARDEN -> 0xFF1B4F5A.toInt() to 0xFF7AC2A8.toInt()
        StageVisualTheme.KERMAN_KALUTS -> 0xFF7A321C.toInt() to 0xFFF2BE6A.toInt()
        StageVisualTheme.KERMAN_MEYMAND -> 0xFF47332C.toInt() to 0xFFC78F65.toInt()
        StageVisualTheme.HORMOZGAN_HARBOR -> 0xFF0B4666.toInt() to 0xFF54B6CC.toInt()
        StageVisualTheme.HORMOZGAN_QESHM -> 0xFF14525B.toInt() to 0xFF8BD8C4.toInt()
        StageVisualTheme.HORMOZGAN_HORMOZ -> 0xFF6B2125.toInt() to 0xFFE58C65.toInt()
        StageVisualTheme.HORMOZGAN_KISH -> 0xFF1D4E73.toInt() to 0xFFF49D78.toInt()
        else -> null
    }

    fun farMountainColor(theme: StageVisualTheme): Int? = when (theme) {
        StageVisualTheme.GILAN_HYRCANIAN_FOREST,
        StageVisualTheme.GILAN_WATERFALL_RIVER,
        StageVisualTheme.GILAN_QALEH_RUDKHAN -> 0xFF1E5242.toInt()
        StageVisualTheme.GILAN_MASOULEH -> 0xFF396163.toInt()
        StageVisualTheme.GILAN_ANZALI_LAGOON -> 0xFF2D6570.toInt()
        StageVisualTheme.KHUZESTAN_SHADEGAN -> 0xFF6E5E36.toInt()
        StageVisualTheme.BEHBAHAN_MARUN_DAM -> 0xFF2E5B78.toInt()
        StageVisualTheme.BEHBAHAN_NARGES -> 0xFF3E7065.toInt()
        StageVisualTheme.KERMAN_SHAZDEH_GARDEN -> 0xFF3B6A66.toInt()
        StageVisualTheme.HORMOZGAN_HARBOR -> 0xFF155D75.toInt()
        StageVisualTheme.HORMOZGAN_QESHM -> 0xFF2A6F68.toInt()
        StageVisualTheme.HORMOZGAN_HORMOZ -> 0xFF7A2D28.toInt()
        StageVisualTheme.HORMOZGAN_KISH -> 0xFF355C7D.toInt()
        else -> null
    }

    fun isCoastalOrLagoon(theme: StageVisualTheme): Boolean = theme in setOf(
        StageVisualTheme.GILAN_ANZALI_LAGOON,
        StageVisualTheme.KHUZESTAN_SHADEGAN,
        StageVisualTheme.HORMOZGAN_HARBOR,
        StageVisualTheme.HORMOZGAN_QESHM,
        StageVisualTheme.HORMOZGAN_HORMOZ,
        StageVisualTheme.HORMOZGAN_KISH
    )

    fun drawLandmark(
        canvas: Canvas,
        theme: StageVisualTheme,
        x: Float,
        worldH: Float,
        worldTime: Float,
        ambient: Boolean
    ): Boolean {
        when (theme) {
            StageVisualTheme.GILAN_HYRCANIAN_FOREST -> drawHyrcanianForest(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.GILAN_WATERFALL_RIVER -> drawGilanWaterfall(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.GILAN_MASOULEH -> drawMasoulehVillage(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.GILAN_QALEH_RUDKHAN -> drawQalehRudkhan(canvas, x, worldH)
            StageVisualTheme.GILAN_ANZALI_LAGOON -> drawAnzaliLagoon(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KHUZESTAN_PALMS -> drawKhuzestanPalms(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KHUZESTAN_VILLAGE -> drawKhuzestanVillage(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KHUZESTAN_SHADEGAN -> drawShadeganWetland(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KHUZESTAN_SHUSHTAR -> drawShushtarHydraulic(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.BEHBAHAN_ARJAN -> drawBehbahanArjan(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.BEHBAHAN_CHAHARTAQI -> drawBehbahanChahartaqi(canvas, x, worldH)
            StageVisualTheme.BEHBAHAN_QALEH_MADRESEH -> drawBehbahanQalehMadreseh(canvas, x, worldH)
            StageVisualTheme.BEHBAHAN_MARUN_DAM -> drawBehbahanMarunDam(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.BEHBAHAN_NARGES -> drawBehbahanNarges(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KERMAN_ARG_BAM -> drawArgEBam(canvas, x, worldH)
            StageVisualTheme.KERMAN_ARG_RAYEN -> drawArgERayen(canvas, x, worldH)
            StageVisualTheme.KERMAN_SHAZDEH_GARDEN -> drawShazdehGarden(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KERMAN_KALUTS -> drawShahdadKaluts(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KERMAN_MEYMAND -> drawMeymandCaves(canvas, x, worldH)
            StageVisualTheme.HORMOZGAN_HARBOR -> drawHormozganHarbor(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.HORMOZGAN_QESHM -> drawQeshmIsland(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.HORMOZGAN_HORMOZ -> drawHormozRedIsland(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.HORMOZGAN_KISH -> drawKishCoast(canvas, x, worldH, worldTime, ambient)
            else -> return false
        }
        return true
    }

    fun drawExtraAmbient(
        canvas: Canvas,
        theme: StageVisualTheme,
        cameraX: Float,
        viewWorldW: Float,
        worldH: Float,
        worldTime: Float
    ) {
        when (theme) {
            StageVisualTheme.GILAN_HYRCANIAN_FOREST,
            StageVisualTheme.GILAN_WATERFALL_RIVER,
            StageVisualTheme.GILAN_MASOULEH,
            StageVisualTheme.GILAN_QALEH_RUDKHAN,
            StageVisualTheme.GILAN_ANZALI_LAGOON -> {
                // Mist drift + forest birds + yellow/white butterflies
                fillPaint.color = Color.argb(30, 235, 250, 245)
                for (m in 0..2) {
                    val mx = ((m * 310f + worldTime * 16f - cameraX * 0.1f) % (viewWorldW + 220f)) - 110f
                    canvas.drawOval(mx, worldH - 135f - m * 22f, mx + 220f, worldH - 85f - m * 22f, fillPaint)
                }
                strokePaint.color = Color.argb(145, 22, 40, 32)
                strokePaint.strokeWidth = 2f
                for (b in 0..3) {
                    val bx = ((b * 250f + worldTime * (32f + b * 4f) - cameraX * 0.16f) % (viewWorldW + 120f)) - 60f
                    val by = 74f + (b % 3) * 32f
                    val flap = sin((worldTime * 9f + b).toDouble()).toFloat() * 5f
                    canvas.drawLine(bx - 7f, by + flap, bx, by, strokePaint)
                    canvas.drawLine(bx, by, bx + 7f, by + flap, strokePaint)
                }
            }

            StageVisualTheme.BEHBAHAN_NARGES -> {
                // Drifting white & golden narcissus petals
                for (i in 0..7) {
                    val px = ((i * 155f + worldTime * 22f - cameraX * 0.22f) % (viewWorldW + 90f)) - 45f
                    val py = 120f + (i * 48f) % (worldH - 170f) + sin((worldTime * 2.5f + i).toDouble()).toFloat() * 14f
                    fillPaint.color = if (i % 2 == 0) Color.argb(185, 255, 252, 238) else Color.argb(185, 255, 214, 70)
                    canvas.drawOval(px - 3.5f, py - 2f, px + 3.5f, py + 2f, fillPaint)
                }
            }

            StageVisualTheme.KERMAN_ARG_BAM,
            StageVisualTheme.KERMAN_ARG_RAYEN,
            StageVisualTheme.KERMAN_KALUTS,
            StageVisualTheme.KERMAN_MEYMAND -> {
                // Desert warm dust motes
                fillPaint.color = Color.argb(72, 255, 214, 152)
                for (d in 0..7) {
                    val dx = ((d * 150f - worldTime * 42f - cameraX * 0.18f) % (viewWorldW + 90f) + (viewWorldW + 90f)) % (viewWorldW + 90f) - 45f
                    val dy = 100f + (d * 46f) % (worldH - 140f)
                    canvas.drawCircle(dx, dy, 2.2f, fillPaint)
                }
            }

            StageVisualTheme.HORMOZGAN_HARBOR,
            StageVisualTheme.HORMOZGAN_QESHM,
            StageVisualTheme.HORMOZGAN_HORMOZ,
            StageVisualTheme.HORMOZGAN_KISH -> {
                // Seagulls over Persian Gulf
                strokePaint.color = Color.argb(175, 255, 250, 240)
                strokePaint.strokeWidth = 2f
                for (g in 0..4) {
                    val gx = ((g * 220f + worldTime * (36f + g * 4f) - cameraX * 0.14f) % (viewWorldW + 130f)) - 65f
                    val gy = 68f + (g % 3) * 30f + sin((worldTime * 2.4f + g).toDouble()).toFloat() * 8f
                    val flap = sin((worldTime * 8.5f + g).toDouble()).toFloat() * 5.5f
                    canvas.drawLine(gx - 9f, gy + flap, gx, gy, strokePaint)
                    canvas.drawLine(gx, gy, gx + 9f, gy + flap, strokePaint)
                }
            }
            else -> Unit
        }
    }

    fun drawWaterCurrentOverlay(
        canvas: Canvas,
        cameraX: Float,
        cameraY: Float,
        viewWorldW: Float,
        viewWorldH: Float,
        forceX: Float,
        worldTime: Float
    ) {
        val dir = if (forceX >= 0f) 1f else -1f
        strokePaint.color = Color.argb(140, 128, 240, 255)
        strokePaint.strokeWidth = 2.6f
        for (i in 0..8) {
            val offset = ((worldTime * 360f * dir + i * 145f) % (viewWorldW + 140f) + (viewWorldW + 140f)) % (viewWorldW + 140f)
            val sx = cameraX + offset - 70f
            val sy = cameraY + viewWorldH - 175f + (i % 4) * 38f
            canvas.drawLine(sx, sy, sx + 48f * dir, sy + sin((worldTime * 4f + i).toDouble()).toFloat() * 4f, strokePaint)
        }
    }

    fun drawSandstormOverlay(
        canvas: Canvas,
        cameraX: Float,
        cameraY: Float,
        viewWorldW: Float,
        viewWorldH: Float,
        forceX: Float,
        worldTime: Float
    ) {
        val dir = if (forceX >= 0f) 1f else -1f
        fillPaint.color = Color.argb(38, 244, 178, 92)
        canvas.drawRect(cameraX - 20f, cameraY - 20f, cameraX + viewWorldW + 20f, cameraY + viewWorldH + 20f, fillPaint)
        strokePaint.color = Color.argb(145, 255, 214, 145)
        strokePaint.strokeWidth = 2.4f
        for (i in 0..10) {
            val offset = ((worldTime * 480f * dir + i * 125f) % (viewWorldW + 150f) + (viewWorldW + 150f)) % (viewWorldW + 150f)
            val sx = cameraX + offset - 75f
            val sy = cameraY + 50f + (i * 52f) % (viewWorldH - 100f)
            canvas.drawLine(sx, sy, sx + 68f * dir, sy + 5f, strokePaint)
        }
    }

    // --- GILAN ---

    private fun drawHyrcanianForest(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        val sway = if (ambient) sin((worldTime * 1.8f).toDouble()).toFloat() * 5f else 0f
        for (t in 0..3) {
            val tx = x + 55f + t * 135f
            fillPaint.color = 0xFF3E2C1E.toInt()
            canvas.drawRect(tx - 10f, baseY - 120f, tx + 10f, baseY, fillPaint)
            fillPaint.color = if (t % 2 == 0) 0xFF1D5C43.toInt() else 0xFF28724E.toInt()
            canvas.drawCircle(tx + sway, baseY - 148f, 44f, fillPaint)
            canvas.drawCircle(tx - 24f + sway, baseY - 122f, 32f, fillPaint)
            canvas.drawCircle(tx + 26f + sway, baseY - 124f, 32f, fillPaint)
        }
        // Misty emerald fern hillside
        fillPaint.color = Color.argb(120, 45, 106, 79)
        canvas.drawOval(x - 20f, baseY - 46f, x + 560f, baseY + 26f, fillPaint)
    }

    private fun drawGilanWaterfall(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Rocky cliff + foaming mountain cascade
        fillPaint.color = 0xFF374A4E.toInt()
        canvas.drawRect(x + 170f, baseY - 220f, x + 360f, baseY, fillPaint)
        fillPaint.color = Color.argb(190, 96, 208, 224)
        canvas.drawRect(x + 218f, baseY - 220f, x + 306f, baseY, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(180, 232, 254, 255)
            for (s in 0..5) {
                val sy = baseY - 210f + ((worldTime * 190f + s * 38f) % 205f)
                canvas.drawRect(x + 224f + s * 13f, sy, x + 231f + s * 13f, sy + 20f, fillPaint)
            }
            val foamPulse = 24f + sin((worldTime * 6f).toDouble()).toFloat() * 5f
            canvas.drawCircle(x + 262f, baseY - 8f, foamPulse, fillPaint)
        }
        fillPaint.color = 0xFF1F6E58.toInt()
        canvas.drawCircle(x + 95f, baseY - 80f, 52f, fillPaint)
        canvas.drawCircle(x + 435f, baseY - 92f, 56f, fillPaint)
    }

    private fun drawMasoulehVillage(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Terraced stepped Masouleh ochre mud houses whose roofs form walkways
        val tiers = listOf(0f to 62f, 125f to 112f, 250f to 162f, 375f to 118f)
        tiers.forEachIndexed { idx, (dx, h) ->
            val hx = x + 25f + dx
            fillPaint.color = if (idx % 2 == 0) 0xFFD99A4E.toInt() else 0xFFC88642.toInt()
            canvas.drawRect(hx, baseY - h, hx + 114f, baseY, fillPaint)
            // Dark timber balcony & geranium flower boxes
            fillPaint.color = 0xFF4A2E1B.toInt()
            canvas.drawRect(hx - 4f, baseY - h - 8f, hx + 118f, baseY - h, fillPaint)
            // Glowing wooden lattice windows
            fillPaint.color = 0xFFFFD166.toInt()
            canvas.drawRect(hx + 22f, baseY - h + 16f, hx + 46f, baseY - h + 42f, fillPaint)
            canvas.drawRect(hx + 68f, baseY - h + 16f, hx + 92f, baseY - h + 42f, fillPaint)
            fillPaint.color = 0xFFE63946.toInt()
            canvas.drawRect(hx + 18f, baseY - h + 42f, hx + 50f, baseY - h + 49f, fillPaint)
        }
        if (ambient) {
            fillPaint.color = Color.argb(45, 255, 255, 255)
            val drift = sin((worldTime * 1.1f).toDouble()).toFloat() * 18f
            canvas.drawOval(x + 40f + drift, baseY - 190f, x + 260f + drift, baseY - 145f, fillPaint)
        }
    }

    private fun drawQalehRudkhan(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 18f
        fillPaint.color = 0xFF1F4E3B.toInt()
        path.reset()
        path.moveTo(x, baseY)
        path.lineTo(x + 180f, baseY - 140f)
        path.lineTo(x + 420f, baseY - 120f)
        path.lineTo(x + 540f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Stone fortress walls & crenellated watchtowers nestled in green peaks
        fillPaint.color = 0xFF6B5B4D.toInt()
        canvas.drawRect(x + 145f, baseY - 178f, x + 385f, baseY - 108f, fillPaint)
        canvas.drawRect(x + 135f, baseY - 216f, x + 195f, baseY - 108f, fillPaint)
        canvas.drawRect(x + 345f, baseY - 210f, x + 405f, baseY - 108f, fillPaint)
        for (m in 0..7) {
            canvas.drawRect(x + 140f + m * 34f, baseY - 226f, x + 158f + m * 34f, baseY - 210f, fillPaint)
        }
    }

    private fun drawAnzaliLagoon(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Lagoon shimmering water + reed beds + pink Caspian lotus blossoms + wooden boat
        fillPaint.color = Color.argb(165, 36, 146, 158)
        canvas.drawRect(x, baseY - 26f, x + 540f, baseY + 22f, fillPaint)
        // Reeds
        strokePaint.color = 0xFF2D6A4F.toInt()
        strokePaint.strokeWidth = 3f
        for (r in 0..10) {
            val rx = x + 35f + r * 46f
            val sway = if (ambient) sin((worldTime * 2.2f + r).toDouble()).toFloat() * 5f else 0f
            canvas.drawLine(rx, baseY - 18f, rx + sway, baseY - 68f, strokePaint)
        }
        // Pink Caspian Lotus flowers
        for (f in 0..3) {
            val fx = x + 95f + f * 118f
            fillPaint.color = 0xFF2A9D8F.toInt()
            canvas.drawOval(fx - 18f, baseY - 26f, fx + 18f, baseY - 16f, fillPaint)
            fillPaint.color = 0xFFF48FB1.toInt()
            canvas.drawCircle(fx, baseY - 28f, 9f, fillPaint)
        }
        // Traditional wooden lagoon boat
        val bob = if (ambient) sin((worldTime * 2f).toDouble()).toFloat() * 3f else 0f
        fillPaint.color = 0xFF6F4529.toInt()
        path.reset()
        path.moveTo(x + 210f, baseY - 24f + bob)
        path.lineTo(x + 310f, baseY - 24f + bob)
        path.lineTo(x + 292f, baseY - 10f + bob)
        path.lineTo(x + 228f, baseY - 10f + bob)
        path.close()
        canvas.drawPath(path, fillPaint)
    }

    // --- KHUZESTAN ---

    private fun drawKhuzestanPalms(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Karun river band
        fillPaint.color = Color.argb(145, 29, 132, 148)
        canvas.drawRect(x, baseY - 20f, x + 540f, baseY + 20f, fillPaint)
        val sway = if (ambient) sin((worldTime * 2.1f).toDouble()).toFloat() * 6f else 0f
        for (p in 0..3) {
            val px = x + 75f + p * 125f
            val h = 155f + (p % 2) * 32f
            strokePaint.color = 0xFF6B4226.toInt()
            strokePaint.strokeWidth = 9f
            canvas.drawLine(px, baseY - 16f, px + sway * 0.5f, baseY - h, strokePaint)
            fillPaint.color = 0xFF2D7A4E.toInt()
            for (frond in -2..2) {
                path.reset()
                path.moveTo(px + sway * 0.5f, baseY - h)
                path.quadTo(px + frond * 26f + sway, baseY - h - 22f, px + frond * 44f + sway, baseY - h + 12f)
                path.lineTo(px + sway * 0.5f, baseY - h + 6f)
                path.close()
                canvas.drawPath(path, fillPaint)
            }
        }
    }

    private fun drawKhuzestanVillage(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Traditional southern mud-and-reed houses + Mudhif arched reed guest hall + swaying palms
        fillPaint.color = 0xFFC98C52.toInt()
        canvas.drawRect(x + 40f, baseY - 94f, x + 190f, baseY, fillPaint)
        fillPaint.color = 0xFF8C5A32.toInt()
        // Mudhif arched reed pavilion
        rect.set(x + 250f, baseY - 115f, x + 430f, baseY + 20f)
        canvas.drawRoundRect(rect, 72f, 72f, fillPaint)
        fillPaint.color = 0xFF4A2E1A.toInt()
        rect.set(x + 318f, baseY - 64f, x + 362f, baseY)
        canvas.drawRoundRect(rect, 20f, 20f, fillPaint)
        drawKhuzestanPalms(canvas, x + 30f, worldH - 14f, worldTime, ambient)
    }

    private fun drawShadeganWetland(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Warm sun-baked southern Shadegan marsh waters (completely distinct from Anzali's cool misty lagoon)
        fillPaint.color = Color.argb(175, 42, 125, 118)
        canvas.drawRect(x, baseY - 24f, x + 540f, baseY + 24f, fillPaint)
        // Golden sunset shimmer across marsh water
        fillPaint.color = Color.argb(95, 244, 180, 92)
        canvas.drawRect(x + 20f, baseY - 20f, x + 520f, baseY - 12f, fillPaint)

        // Elevated reed stilt houses (Kapoor / Mudhif marsh dwellings)
        fillPaint.color = 0xFF6B4226.toInt()
        canvas.drawRect(x + 70f, baseY - 62f, x + 78f, baseY - 16f, fillPaint)
        canvas.drawRect(x + 150f, baseY - 62f, x + 158f, baseY - 16f, fillPaint)
        fillPaint.color = 0xFFB87E3C.toInt()
        rect.set(x + 56f, baseY - 118f, x + 172f, baseY - 56f)
        canvas.drawRoundRect(rect, 34f, 34f, fillPaint)
        fillPaint.color = 0xFF472A16.toInt()
        rect.set(x + 98f, baseY - 92f, x + 130f, baseY - 56f)
        canvas.drawRoundRect(rect, 14f, 14f, fillPaint)

        // Tall golden-olive Shadegan cattails / southern reeds
        strokePaint.color = 0xFF7D7B38.toInt()
        strokePaint.strokeWidth = 3f
        for (r in 0..8) {
            val rx = x + 210f + r * 36f
            val sway = if (ambient) sin((worldTime * 2.0f + r).toDouble()).toFloat() * 5f else 0f
            canvas.drawLine(rx, baseY - 14f, rx + sway, baseY - 76f, strokePaint)
            fillPaint.color = 0xFF5C3A21.toInt()
            canvas.drawOval(rx + sway - 3f, baseY - 78f, rx + sway + 3f, baseY - 62f, fillPaint)
        }

        // Sleek black pointed Mashhouf southern marsh canoe
        val bob = if (ambient) sin((worldTime * 2.2f).toDouble()).toFloat() * 2.5f else 0f
        fillPaint.color = 0xFF222831.toInt()
        path.reset()
        path.moveTo(x + 285f, baseY - 22f + bob)
        path.quadTo(x + 350f, baseY - 8f + bob, x + 425f, baseY - 28f + bob)
        path.lineTo(x + 402f, baseY - 10f + bob)
        path.lineTo(x + 305f, baseY - 10f + bob)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Distant southern date palm silhouette on warm marsh bank
        strokePaint.color = 0xFF5E3A22.toInt()
        strokePaint.strokeWidth = 7f
        canvas.drawLine(x + 475f, baseY - 14f, x + 480f, baseY - 146f, strokePaint)
        fillPaint.color = 0xFF4B7F3F.toInt()
        for (f in -2..2) {
            path.reset()
            path.moveTo(x + 480f, baseY - 146f)
            path.quadTo(x + 480f + f * 22f, baseY - 166f, x + 480f + f * 38f, baseY - 134f)
            path.lineTo(x + 480f, baseY - 140f)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
    }

    private fun drawShushtarHydraulic(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Iconic Shushtar stone watermills, arched sluice bridges & pouring cascades
        fillPaint.color = 0xFF8C7355.toInt()
        canvas.drawRect(x + 24f, baseY - 165f, x + 505f, baseY, fillPaint)
        fillPaint.color = 0xFF1D4E66.toInt()
        for (a in 0..4) {
            val ax = x + 48f + a * 94f
            rect.set(ax, baseY - 118f, ax + 56f, baseY - 12f)
            canvas.drawRoundRect(rect, 28f, 28f, fillPaint)
            // Cascade water pouring through each stone mill arch
            fillPaint.color = Color.argb(190, 90, 212, 230)
            canvas.drawRect(ax + 12f, baseY - 96f, ax + 44f, baseY, fillPaint)
            if (ambient) {
                val splash = 10f + sin((worldTime * 7f + a).toDouble()).toFloat() * 4f
                fillPaint.color = Color.argb(175, 224, 250, 255)
                canvas.drawCircle(ax + 28f, baseY - 6f, splash, fillPaint)
            }
            fillPaint.color = 0xFF1D4E66.toInt()
        }
    }

    // --- BEHBAHAN (5 Dedicated Sub-Stages inside Khuzestan) ---

    private fun drawBehbahanArjan(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Ancient Elamite-Persian stone terrace & monumental Arjan Golden Ring backdrop
        fillPaint.color = 0xFF8C5C3E.toInt()
        canvas.drawRect(x + 45f, baseY - 56f, x + 485f, baseY, fillPaint)
        canvas.drawRect(x + 115f, baseY - 102f, x + 415f, baseY - 56f, fillPaint)
        val glow = if (ambient) 0.85f + sin((worldTime * 2.5f).toDouble()).toFloat() * 0.15f else 1f
        strokePaint.color = Color.argb((195 * glow).toInt(), 255, 209, 102)
        strokePaint.strokeWidth = 9f
        canvas.drawArc(x + 215f, baseY - 210f, x + 315f, baseY - 110f, 35f, 290f, false, strokePaint)
    }

    private fun drawBehbahanChahartaqi(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 18f
        // Historic Chahartaqi (Four-Arched Sassanid Stone Fire Temple)
        fillPaint.color = 0xFF9C7B5C.toInt()
        canvas.drawRect(x + 115f, baseY - 135f, x + 165f, baseY, fillPaint)
        canvas.drawRect(x + 365f, baseY - 135f, x + 415f, baseY, fillPaint)
        canvas.drawRect(x + 115f, baseY - 165f, x + 415f, baseY - 132f, fillPaint)
        // Central Sassanid dome on squinches
        fillPaint.color = 0xFFB08D6A.toInt()
        canvas.drawCircle(x + 265f, baseY - 165f, 58f, fillPaint)
        // Glowing arch opening + eternal hearth amber glow
        fillPaint.color = Color.argb(120, 255, 168, 76)
        canvas.drawCircle(x + 265f, baseY - 46f, 26f, fillPaint)
    }

    private fun drawBehbahanQalehMadreseh(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 18f
        // Qaleh Madreseh Behbahan historic fort-school courtyard & twin towers
        fillPaint.color = 0xFF9E6B47.toInt()
        canvas.drawRect(x + 65f, baseY - 140f, x + 465f, baseY, fillPaint)
        canvas.drawRect(x + 48f, baseY - 178f, x + 102f, baseY, fillPaint)
        canvas.drawRect(x + 428f, baseY - 178f, x + 482f, baseY, fillPaint)
        fillPaint.color = 0xFF5D3A24.toInt()
        for (i in 0..3) {
            val ax = x + 135f + i * 74f
            rect.set(ax, baseY - 96f, ax + 44f, baseY)
            canvas.drawRoundRect(rect, 22f, 22f, fillPaint)
        }
    }

    private fun drawBehbahanMarunDam(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Marun Dam massive reservoir wall & spillway cascade
        fillPaint.color = 0xFF45697D.toInt()
        path.reset()
        path.moveTo(x + 40f, baseY)
        path.lineTo(x + 120f, baseY - 190f)
        path.lineTo(x + 410f, baseY - 190f)
        path.lineTo(x + 500f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Turquoise reservoir water crest & white spillway foam
        fillPaint.color = Color.argb(190, 56, 189, 212)
        canvas.drawRect(x + 215f, baseY - 190f, x + 315f, baseY, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(180, 232, 254, 255)
            val pulse = 18f + sin((worldTime * 5.5f).toDouble()).toFloat() * 5f
            canvas.drawCircle(x + 265f, baseY - 6f, pulse, fillPaint)
        }
    }

    private fun drawBehbahanNarges(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Lush green Behbahan Narcissus (Narges-zar) rolling meadows & blooming clusters
        fillPaint.color = 0xFF2D7A4E.toInt()
        canvas.drawOval(x - 20f, baseY - 58f, x + 560f, baseY + 26f, fillPaint)
        val sway = if (ambient) sin((worldTime * 2.4f).toDouble()).toFloat() * 3f else 0f
        for (n in 0..8) {
            val nx = x + 36f + n * 58f
            strokePaint.color = 0xFF1B5E38.toInt()
            strokePaint.strokeWidth = 2.6f
            canvas.drawLine(nx, baseY - 14f, nx + sway, baseY - 56f, strokePaint)
            fillPaint.color = Color.WHITE
            canvas.drawCircle(nx + sway, baseY - 58f, 7.5f, fillPaint)
            fillPaint.color = 0xFFFFCA3A.toInt()
            canvas.drawCircle(nx + sway, baseY - 58f, 3.6f, fillPaint)
        }
    }

    // --- KERMAN ---

    private fun drawArgEBam(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 18f
        // Iconic Arg-e Bam multi-tier earthen citadel towers & stepped ramparts
        fillPaint.color = 0xFFA66942.toInt()
        canvas.drawRect(x + 35f, baseY - 98f, x + 505f, baseY, fillPaint)
        canvas.drawRect(x + 145f, baseY - 165f, x + 395f, baseY - 98f, fillPaint)
        // Central Governor's House & Round Watchtowers
        canvas.drawRect(x + 215f, baseY - 216f, x + 325f, baseY - 165f, fillPaint)
        canvas.drawRect(x + 75f, baseY - 142f, x + 125f, baseY, fillPaint)
        canvas.drawRect(x + 415f, baseY - 142f, x + 465f, baseY, fillPaint)
        fillPaint.color = 0xFF7D492B.toInt()
        for (m in 0..9) {
            canvas.drawRect(x + 40f + m * 48f, baseY - 108f, x + 62f + m * 48f, baseY - 98f, fillPaint)
        }
    }

    private fun drawArgERayen(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 18f
        // Arg-e Rayen fortress walls framed beneath snowy Mt. Hezar peak
        fillPaint.color = 0xFF8C6352.toInt()
        canvas.drawRect(x + 55f, baseY - 118f, x + 485f, baseY, fillPaint)
        canvas.drawRect(x + 45f, baseY - 156f, x + 98f, baseY, fillPaint)
        canvas.drawRect(x + 442f, baseY - 156f, x + 495f, baseY, fillPaint)
        canvas.drawRect(x + 215f, baseY - 178f, x + 325f, baseY - 118f, fillPaint)
        fillPaint.color = 0xFF473026.toInt()
        rect.set(x + 245f, baseY - 82f, x + 295f, baseY)
        canvas.drawRoundRect(rect, 25f, 25f, fillPaint)
    }

    private fun drawShazdehGarden(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Terraced green garden pavilion & central fountain pool inside desert
        fillPaint.color = 0xFF1F6E58.toInt()
        canvas.drawRect(x + 20f, baseY - 46f, x + 520f, baseY, fillPaint)
        fillPaint.color = 0xFF28A3B8.toInt()
        canvas.drawRect(x + 170f, baseY - 34f, x + 370f, baseY - 6f, fillPaint)
        // Upper Kooshk pavilion
        fillPaint.color = 0xFFD9AE7E.toInt()
        canvas.drawRect(x + 195f, baseY - 142f, x + 345f, baseY - 46f, fillPaint)
        fillPaint.color = 0xFF2A9D8F.toInt()
        canvas.drawRect(x + 225f, baseY - 166f, x + 315f, baseY - 142f, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(190, 210, 250, 255)
            val h = 38f + sin((worldTime * 5f).toDouble()).toFloat() * 14f
            canvas.drawRect(x + 266f, baseY - 34f - h, x + 274f, baseY - 34f, fillPaint)
        }
    }

    private fun drawShahdadKaluts(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Sculpted Lut Desert Kaluts wind-carved clay yardangs
        fillPaint.color = 0xFFB86B38.toInt()
        path.reset()
        path.moveTo(x + 25f, baseY)
        path.lineTo(x + 65f, baseY - 178f)
        path.lineTo(x + 135f, baseY - 164f)
        path.lineTo(x + 175f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(x + 235f, baseY)
        path.lineTo(x + 275f, baseY - 210f)
        path.lineTo(x + 365f, baseY - 192f)
        path.lineTo(x + 415f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)

        if (ambient) {
            val shimmer = (32 + sin((worldTime * 3.1f).toDouble()).toFloat() * 14f).toInt()
            fillPaint.color = Color.argb(shimmer, 255, 226, 170)
            canvas.drawRect(x, baseY - 24f, x + 540f, baseY - 8f, fillPaint)
        }
    }

    private fun drawMeymandCaves(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 18f
        // Hand-carved volcanic cliff dwellings of Meymand
        fillPaint.color = 0xFF7A5644.toInt()
        path.reset()
        path.moveTo(x, baseY)
        path.lineTo(x + 45f, baseY - 195f)
        path.lineTo(x + 495f, baseY - 185f)
        path.lineTo(x + 540f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Multi-level hand-carved cave doorways
        fillPaint.color = 0xFF281812.toInt()
        for (row in 0..1) {
            for (c in 0..3) {
                val cx = x + 95f + c * 105f
                val cy = baseY - 46f - row * 72f
                rect.set(cx - 20f, cy - 36f, cx + 20f, cy)
                canvas.drawRoundRect(rect, 18f, 18f, fillPaint)
            }
        }
    }

    // --- HORMOZGAN ---

    private fun drawHormozganHarbor(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Deep Persian Gulf harbor water + stone jetty + Lenj fishing dhow + drying net rack + lighthouse
        fillPaint.color = Color.argb(185, 8, 128, 148)
        canvas.drawRect(x, baseY - 30f, x + 540f, baseY + 24f, fillPaint)

        // Harbor stone quay + lighthouse tower on far pier
        fillPaint.color = 0xFF7B6D5D.toInt()
        canvas.drawRect(x + 25f, baseY - 54f, x + 155f, baseY, fillPaint)
        fillPaint.color = 0xFFE9D8A6.toInt()
        canvas.drawRect(x + 46f, baseY - 168f, x + 78f, baseY - 54f, fillPaint)
        fillPaint.color = 0xFFEE9B00.toInt()
        canvas.drawRect(x + 44f, baseY - 182f, x + 80f, baseY - 164f, fillPaint)
        if (ambient) {
            val glow = (85 + sin((worldTime * 3.5f).toDouble()).toFloat() * 45f).toInt().coerceIn(30, 140)
            fillPaint.color = Color.argb(glow, 255, 232, 140)
            canvas.drawCircle(x + 62f, baseY - 174f, 24f, fillPaint)
        }

        // Fishing net drying rack on timber poles
        strokePaint.color = 0xFF5C4028.toInt()
        strokePaint.strokeWidth = 4f
        canvas.drawLine(x + 360f, baseY - 18f, x + 360f, baseY - 112f, strokePaint)
        canvas.drawLine(x + 475f, baseY - 18f, x + 475f, baseY - 112f, strokePaint)
        canvas.drawLine(x + 356f, baseY - 110f, x + 479f, baseY - 110f, strokePaint)
        fillPaint.color = Color.argb(120, 224, 198, 140)
        path.reset()
        path.moveTo(x + 364f, baseY - 108f)
        path.lineTo(x + 471f, baseY - 108f)
        path.quadTo(x + 418f, baseY - 46f, x + 364f, baseY - 108f)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Traditional Lenj Wooden Dhow Boat with Lateen Sail
        val bob = if (ambient) sin((worldTime * 2.1f).toDouble()).toFloat() * 4f else 0f
        fillPaint.color = 0xFF6B3F22.toInt()
        path.reset()
        path.moveTo(x + 175f, baseY - 36f + bob)
        path.lineTo(x + 325f, baseY - 36f + bob)
        path.lineTo(x + 298f, baseY - 14f + bob)
        path.lineTo(x + 198f, baseY - 14f + bob)
        path.close()
        canvas.drawPath(path, fillPaint)
        fillPaint.color = 0xFFFFF8EE.toInt()
        path.reset()
        path.moveTo(x + 248f, baseY - 146f + bob)
        path.lineTo(x + 310f, baseY - 46f + bob)
        path.lineTo(x + 248f, baseY - 46f + bob)
        path.close()
        canvas.drawPath(path, fillPaint)
    }

    private fun drawQeshmIsland(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Iconic Qeshm: Sculpted Chahkooh Canyon cliffs + Valley of Stars rock pillars + Hara sea mangrove forest
        fillPaint.color = 0xFFC29B70.toInt()
        path.reset()
        path.moveTo(x + 24f, baseY)
        path.lineTo(x + 46f, baseY - 188f)
        path.lineTo(x + 110f, baseY - 165f)
        path.lineTo(x + 138f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Valley of Stars sculpted sandstone hoodoo on right
        fillPaint.color = 0xFFD4AC7E.toInt()
        canvas.drawRect(x + 408f, baseY - 172f, x + 488f, baseY, fillPaint)
        canvas.drawOval(x + 392f, baseY - 196f, x + 502f, baseY - 156f, fillPaint)

        // Turquoise Hara lagoon waters
        fillPaint.color = Color.argb(165, 16, 145, 152)
        canvas.drawRect(x, baseY - 26f, x + 540f, baseY + 24f, fillPaint)

        // Hara submerged sea-mangroves with arched aerial prop roots
        val sway = if (ambient) sin((worldTime * 2f).toDouble()).toFloat() * 4f else 0f
        strokePaint.color = 0xFF5C3E24.toInt()
        strokePaint.strokeWidth = 3.2f
        for (m in listOf(215f, 305f)) {
            canvas.drawLine(x + m, baseY - 56f, x + m - 22f, baseY - 14f, strokePaint)
            canvas.drawLine(x + m, baseY - 56f, x + m, baseY - 14f, strokePaint)
            canvas.drawLine(x + m, baseY - 56f, x + m + 22f, baseY - 14f, strokePaint)
        }
        fillPaint.color = 0xFF247A53.toInt()
        canvas.drawCircle(x + 215f + sway, baseY - 78f, 38f, fillPaint)
        canvas.drawCircle(x + 265f + sway, baseY - 92f, 42f, fillPaint)
        canvas.drawCircle(x + 312f + sway, baseY - 76f, 36f, fillPaint)
    }

    private fun drawHormozRedIsland(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Hormoz Island: Rainbow mineral Gelak red/gold/violet cliffs + historic Portuguese Fort silhouette
        fillPaint.color = 0xFF9B2226.toInt()
        path.reset()
        path.moveTo(x, baseY)
        path.lineTo(x + 95f, baseY - 175f)
        path.lineTo(x + 230f, baseY - 128f)
        path.lineTo(x + 360f, baseY - 195f)
        path.lineTo(x + 510f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Rainbow ochre & violet mineral bands
        fillPaint.color = 0xFFEE9B00.toInt()
        canvas.drawRect(x + 70f, baseY - 94f, x + 430f, baseY - 80f, fillPaint)
        fillPaint.color = 0xFF6D3B47.toInt()
        canvas.drawRect(x + 95f, baseY - 122f, x + 395f, baseY - 108f, fillPaint)

        // Portuguese Castle stone bastion on rocky headland
        fillPaint.color = 0xFFB08968.toInt()
        canvas.drawRect(x + 205f, baseY - 154f, x + 285f, baseY - 96f, fillPaint)
        for (c in 0..3) {
            canvas.drawRect(x + 208f + c * 20f, baseY - 164f, x + 218f + c * 20f, baseY - 154f, fillPaint)
        }

        // Crimson-tinted Persian Gulf shore wave
        fillPaint.color = Color.argb(175, 10, 147, 150)
        canvas.drawRect(x, baseY - 22f, x + 540f, baseY + 22f, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(140, 255, 224, 210)
            val foam = sin((worldTime * 3.5f).toDouble()).toFloat() * 8f
            canvas.drawRect(x + 60f + foam, baseY - 24f, x + 480f + foam, baseY - 18f, fillPaint)
        }
    }

    private fun drawKishCoast(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 18f
        // Kish Island: Coral-sand shore, historic Harireh coral arches, and iconic stranded Greek Ship at sunset
        fillPaint.color = Color.argb(185, 20, 178, 184)
        canvas.drawRect(x, baseY - 28f, x + 540f, baseY + 24f, fillPaint)

        // Harireh ancient coral-stone coastal arches on left shore
        fillPaint.color = 0xFFE2C9A4.toInt()
        canvas.drawRect(x + 42f, baseY - 118f, x + 178f, baseY - 20f, fillPaint)
        fillPaint.color = Color.argb(170, 32, 92, 118)
        for (i in 0..1) {
            rect.set(x + 58f + i * 56f, baseY - 94f, x + 98f + i * 56f, baseY - 20f)
            canvas.drawRoundRect(rect, 18f, 18f, fillPaint)
        }

        // Iconic stranded Greek Ship (Keshti-ye Yoonani) silhouette in shallow surf
        fillPaint.color = Color.argb(200, 38, 48, 62)
        path.reset()
        path.moveTo(x + 270f, baseY - 54f)
        path.lineTo(x + 485f, baseY - 46f)
        path.lineTo(x + 462f, baseY - 20f)
        path.lineTo(x + 292f, baseY - 20f)
        path.close()
        canvas.drawPath(path, fillPaint)
        canvas.drawRect(x + 345f, baseY - 92f, x + 412f, baseY - 50f, fillPaint)
        // Twin ship masts & funnel
        fillPaint.color = 0xFF9E2A2B.toInt()
        canvas.drawRect(x + 368f, baseY - 116f, x + 388f, baseY - 92f, fillPaint)
        strokePaint.color = Color.argb(190, 26, 36, 48)
        strokePaint.strokeWidth = 3f
        canvas.drawLine(x + 320f, baseY - 52f, x + 320f, baseY - 122f, strokePaint)
        canvas.drawLine(x + 438f, baseY - 48f, x + 438f, baseY - 116f, strokePaint)

        // Sparkling coral wave highlight
        if (ambient) {
            fillPaint.color = Color.argb(145, 255, 245, 224)
            val shimmer = sin((worldTime * 2.8f).toDouble()).toFloat() * 10f
            canvas.drawRect(x + 40f + shimmer, baseY - 26f, x + 230f + shimmer, baseY - 20f, fillPaint)
        }
    }
}
