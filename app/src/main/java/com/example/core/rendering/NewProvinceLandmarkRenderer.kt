package com.example.core.rendering

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.features.levels.StageVisualTheme
import kotlin.math.sin

/**
 * Renders distinct Iranian cultural skies, mountain ridges, iconic landmarks,
 * and subtle ambient atmosphere for the 5 expansion provinces:
 * Tehran, Alborz, Khorasan Razavi, Kohgiluyeh & Boyer-Ahmad, and Lorestan.
 */
class NewProvinceLandmarkRenderer {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val rect = RectF()
    private val path = Path()

    fun skyColorsForTheme(theme: StageVisualTheme): Pair<Int, Int>? = when (theme) {
        StageVisualTheme.TEHRAN_MILAD_SKYLINE -> 0xFF1A2A4A.toInt() to 0xFF5FA8D3.toInt()
        StageVisualTheme.TEHRAN_AZADI_SQUARE -> 0xFF23395B.toInt() to 0xFFE69F66.toInt()
        StageVisualTheme.TEHRAN_GOLESTAN_PALACE -> 0xFF1F4E5F.toInt() to 0xFFD4A373.toInt()
        StageVisualTheme.TEHRAN_DARBAND -> 0xFF224B42.toInt() to 0xFF82C4B0.toInt()
        StageVisualTheme.TEHRAN_TOCHAL_PEAKS -> 0xFF1D3557.toInt() to 0xFFA8DADC.toInt()
        StageVisualTheme.ALBORZ_CHALOUS_ROAD -> 0xFF1B4965.toInt() to 0xFF7FD1AE.toInt()
        StageVisualTheme.ALBORZ_AMIR_KABIR_DAM -> 0xFF144552.toInt() to 0xFF6EC1D4.toInt()
        StageVisualTheme.ALBORZ_SHAHRESTANAK -> 0xFF2B4138.toInt() to 0xFFE0B16E.toInt()
        StageVisualTheme.ALBORZ_TALEQAN -> 0xFF184E77.toInt() to 0xFF76C893.toInt()
        StageVisualTheme.KHORASAN_TUS_FERDOWSI -> 0xFF1B3B5A.toInt() to 0xFFDFB87E.toInt()
        StageVisualTheme.KHORASAN_KOOH_SANGI -> 0xFF2E3A59.toInt() to 0xFFE29578.toInt()
        StageVisualTheme.KHORASAN_MASHHAD_HERITAGE -> 0xFF2B334E.toInt() to 0xFFCF9E6A.toInt()
        StageVisualTheme.KHORASAN_KANG_VILLAGE -> 0xFF2D4654.toInt() to 0xFFCBB89D.toInt()
        StageVisualTheme.KOHGILUYEH_YASUJ -> 0xFF104547.toInt() to 0xFF97D8B2.toInt()
        StageVisualTheme.KOHGILUYEH_SISAKHT -> 0xFF1D4D4F.toInt() to 0xFFB5E48C.toInt()
        StageVisualTheme.KOHGILUYEH_DENA_RANGE -> 0xFF1D3E53.toInt() to 0xFFA0C4D4.toInt()
        StageVisualTheme.KOHGILUYEH_MARGOON -> 0xFF16425B.toInt() to 0xFF81C3D7.toInt()
        StageVisualTheme.LORESTAN_KIYU_LAKE -> 0xFF1B4965.toInt() to 0xFF84D2C5.toInt()
        StageVisualTheme.LORESTAN_SHAPOURI_BRIDGE -> 0xFF3D3430.toInt() to 0xFFE2A76F.toInt()
        StageVisualTheme.LORESTAN_FALAK_OL_AFLAK -> 0xFF22333B.toInt() to 0xFFD9A066.toInt()
        StageVisualTheme.LORESTAN_BISHEH_WATERFALL -> 0xFF1B4332.toInt() to 0xFF74C69D.toInt()
        else -> null
    }

    fun farMountainColor(theme: StageVisualTheme): Int? = when (theme) {
        StageVisualTheme.TEHRAN_MILAD_SKYLINE,
        StageVisualTheme.TEHRAN_AZADI_SQUARE -> 0xFF334E68.toInt()
        StageVisualTheme.TEHRAN_GOLESTAN_PALACE -> 0xFF2F5D62.toInt()
        StageVisualTheme.TEHRAN_DARBAND -> 0xFF2D5E4E.toInt()
        StageVisualTheme.TEHRAN_TOCHAL_PEAKS -> 0xFF3C5A75.toInt()
        StageVisualTheme.ALBORZ_CHALOUS_ROAD,
        StageVisualTheme.ALBORZ_TALEQAN -> 0xFF2D6A4F.toInt()
        StageVisualTheme.ALBORZ_AMIR_KABIR_DAM -> 0xFF265D6E.toInt()
        StageVisualTheme.ALBORZ_SHAHRESTANAK -> 0xFF475C4E.toInt()
        StageVisualTheme.KHORASAN_TUS_FERDOWSI,
        StageVisualTheme.KHORASAN_MASHHAD_HERITAGE -> 0xFF4A586E.toInt()
        StageVisualTheme.KHORASAN_KOOH_SANGI,
        StageVisualTheme.KHORASAN_KANG_VILLAGE -> 0xFF545E73.toInt()
        StageVisualTheme.KOHGILUYEH_YASUJ,
        StageVisualTheme.KOHGILUYEH_SISAKHT -> 0xFF285943.toInt()
        StageVisualTheme.KOHGILUYEH_DENA_RANGE,
        StageVisualTheme.KOHGILUYEH_MARGOON -> 0xFF365563.toInt()
        StageVisualTheme.LORESTAN_KIYU_LAKE,
        StageVisualTheme.LORESTAN_BISHEH_WATERFALL -> 0xFF2F523A.toInt()
        StageVisualTheme.LORESTAN_SHAPOURI_BRIDGE,
        StageVisualTheme.LORESTAN_FALAK_OL_AFLAK -> 0xFF4E4842.toInt()
        else -> null
    }

    fun drawLandmark(
        canvas: Canvas,
        theme: StageVisualTheme,
        x: Float,
        worldH: Float,
        worldTime: Float,
        ambient: Boolean
    ): Boolean {
        when (theme) {
            StageVisualTheme.TEHRAN_MILAD_SKYLINE -> drawTehranMiladSkyline(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.TEHRAN_AZADI_SQUARE -> drawTehranAzadiSquare(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.TEHRAN_GOLESTAN_PALACE -> drawTehranGolestan(canvas, x, worldH)
            StageVisualTheme.TEHRAN_DARBAND -> drawTehranDarband(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.TEHRAN_TOCHAL_PEAKS -> drawTehranTochal(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.ALBORZ_CHALOUS_ROAD -> drawAlborzChalous(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.ALBORZ_AMIR_KABIR_DAM -> drawAlborzDam(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.ALBORZ_SHAHRESTANAK -> drawAlborzShahrestanak(canvas, x, worldH)
            StageVisualTheme.ALBORZ_TALEQAN -> drawAlborzTaleqan(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KHORASAN_TUS_FERDOWSI -> drawFerdowsiMausoleum(canvas, x, worldH)
            StageVisualTheme.KHORASAN_KOOH_SANGI -> drawKoohSangi(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KHORASAN_MASHHAD_HERITAGE -> drawMashhadHeritage(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KHORASAN_KANG_VILLAGE -> drawKangVillage(canvas, x, worldH)
            StageVisualTheme.KOHGILUYEH_YASUJ -> drawYasujWaterfall(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.KOHGILUYEH_SISAKHT -> drawSisakhtOrchards(canvas, x, worldH)
            StageVisualTheme.KOHGILUYEH_DENA_RANGE -> drawDenaPeaks(canvas, x, worldH)
            StageVisualTheme.KOHGILUYEH_MARGOON -> drawMargoonWaterfall(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.LORESTAN_KIYU_LAKE -> drawKiyuLake(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.LORESTAN_SHAPOURI_BRIDGE -> drawShapouriBridge(canvas, x, worldH, worldTime, ambient)
            StageVisualTheme.LORESTAN_FALAK_OL_AFLAK -> drawFalakOlAflak(canvas, x, worldH)
            StageVisualTheme.LORESTAN_BISHEH_WATERFALL -> drawBishehWaterfall(canvas, x, worldH, worldTime, ambient)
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
            StageVisualTheme.TEHRAN_AZADI_SQUARE -> {
                // Distant passenger plane approaching Mehrabad airport across the skyline
                val px = ((worldTime * 72f - cameraX * 0.15f) % (viewWorldW + 240f) + (viewWorldW + 240f)) % (viewWorldW + 240f) - 120f
                val py = 74f + sin((worldTime * 1.1f).toDouble()).toFloat() * 5f
                fillPaint.color = 0xFFEFF6FF.toInt()
                rect.set(px - 28f, py - 4f, px + 28f, py + 4f)
                canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
                path.reset()
                path.moveTo(px - 6f, py)
                path.lineTo(px - 22f, py - 14f)
                path.lineTo(px + 6f, py)
                path.close()
                canvas.drawPath(path, fillPaint)
                fillPaint.color = 0xFF0077B6.toInt()
                canvas.drawRect(px - 28f, py - 11f, px - 20f, py, fillPaint)
            }
            StageVisualTheme.TEHRAN_TOCHAL_PEAKS,
            StageVisualTheme.KOHGILUYEH_DENA_RANGE -> {
                // Crisp alpine snow flurries & soaring mountain bird silhouettes
                fillPaint.color = Color.argb(145, 255, 255, 255)
                for (i in 0..8) {
                    val sx = ((i * 150f + worldTime * 22f - cameraX * 0.22f) % (viewWorldW + 80f) + (viewWorldW + 80f)) % (viewWorldW + 80f) - 40f
                    val sy = (i * 58f + worldTime * 28f) % (worldH - 70f)
                    canvas.drawCircle(sx, sy, 2.2f, fillPaint)
                }
            }
            StageVisualTheme.KOHGILUYEH_YASUJ,
            StageVisualTheme.KOHGILUYEH_MARGOON,
            StageVisualTheme.LORESTAN_BISHEH_WATERFALL -> {
                // Rising cool waterfall mist clouds
                fillPaint.color = Color.argb(54, 218, 248, 255)
                for (i in 0..5) {
                    val mx = ((i * 190f + sin((worldTime + i).toDouble()).toFloat() * 18f - cameraX * 0.28f) % (viewWorldW + 120f) + (viewWorldW + 120f)) % (viewWorldW + 120f) - 60f
                    canvas.drawCircle(mx, worldH - 42f, 28f, fillPaint)
                }
            }
            else -> Unit
        }
    }

    // --- TEHRAN ---

    private fun drawTehranMiladSkyline(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Modern high-rise apartment & office towers
        val heights = floatArrayOf(130f, 175f, 115f, 155f, 120f)
        val xs = floatArrayOf(20f, 105f, 200f, 365f, 450f)
        for (i in heights.indices) {
            val bx = x + xs[i]
            val bh = heights[i]
            fillPaint.color = if (i % 2 == 0) Color.argb(190, 38, 59, 82) else Color.argb(190, 50, 74, 100)
            canvas.drawRect(bx, baseY - bh, bx + 68f, baseY, fillPaint)
            // Illuminated window grid
            fillPaint.color = Color.argb(150, 255, 224, 140)
            var wy = baseY - bh + 14f
            while (wy < baseY - 18f) {
                for (col in 0..2) {
                    canvas.drawRect(bx + 10f + col * 18f, wy, bx + 20f + col * 18f, wy + 8f, fillPaint)
                }
                wy += 20f
            }
        }
        // Iconic Milad Tower shaft, basket head & pulsing red aviation beacon
        val mx = x + 305f
        fillPaint.color = Color.argb(215, 42, 68, 98)
        canvas.drawRect(mx - 12f, baseY - 220f, mx + 12f, baseY, fillPaint)
        fillPaint.color = 0xFF48CAE4.toInt()
        canvas.drawOval(mx - 38f, baseY - 246f, mx + 38f, baseY - 208f, fillPaint)
        fillPaint.color = Color.argb(220, 232, 244, 250)
        canvas.drawRect(mx - 2.5f, baseY - 295f, mx + 2.5f, baseY - 244f, fillPaint)
        if (ambient && sin((worldTime * 4f).toDouble()) > 0.0) {
            fillPaint.color = 0xFFFF3B30.toInt()
            canvas.drawCircle(mx, baseY - 296f, 4f, fillPaint)
        }
    }

    private fun drawTehranAzadiSquare(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Wide manicured green square & reflecting pool
        fillPaint.color = 0xFF2A7B5B.toInt()
        canvas.drawRect(x + 15f, baseY - 18f, x + 520f, baseY, fillPaint)
        fillPaint.color = 0xFF38A3B8.toInt()
        canvas.drawRect(x + 95f, baseY - 12f, x + 435f, baseY - 3f, fillPaint)

        // Azadi Tower Marble Inverted-Y Silhouette
        val cx = x + 265f
        fillPaint.color = 0xFFE9ECEF.toInt()
        path.reset()
        path.moveTo(cx - 72f, baseY - 18f)
        path.lineTo(cx - 32f, baseY - 115f)
        path.lineTo(cx - 24f, baseY - 210f)
        path.lineTo(cx + 24f, baseY - 210f)
        path.lineTo(cx + 32f, baseY - 115f)
        path.lineTo(cx + 72f, baseY - 18f)
        path.lineTo(cx + 38f, baseY - 18f)
        path.quadTo(cx, baseY - 96f, cx - 38f, baseY - 18f)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Turquoise tile ribs inside Azadi crown
        fillPaint.color = 0xFF0096C7.toInt()
        canvas.drawRect(cx - 16f, baseY - 196f, cx + 16f, baseY - 135f, fillPaint)
        fillPaint.color = 0xFF1D3557.toInt()
        canvas.drawRect(cx - 6f, baseY - 184f, cx + 6f, baseY - 146f, fillPaint)

        // Airport approach lights along distant runway
        if (ambient) {
            val blink = if (sin((worldTime * 5f).toDouble()) > 0.0) 220 else 95
            fillPaint.color = Color.argb(blink, 255, 202, 58)
            for (i in 0..4) {
                canvas.drawCircle(x + 40f + i * 24f, baseY - 22f, 2.5f, fillPaint)
            }
        }
    }

    private fun drawTehranGolestan(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        // Shams-ol-Emareh twin towers & tiled courtyard facade
        fillPaint.color = Color.argb(200, 206, 174, 134)
        canvas.drawRect(x + 70f, baseY - 125f, x + 465f, baseY, fillPaint)
        canvas.drawRect(x + 175f, baseY - 195f, x + 235f, baseY - 125f, fillPaint)
        canvas.drawRect(x + 295f, baseY - 195f, x + 355f, baseY - 125f, fillPaint)
        // Turquoise & ochre Qajar tile frieze
        fillPaint.color = 0xFF00A8B5.toInt()
        canvas.drawRect(x + 74f, baseY - 120f, x + 461f, baseY - 104f, fillPaint)
        fillPaint.color = 0xFFFFCA3A.toInt()
        canvas.drawRect(x + 245f, baseY - 210f, x + 285f, baseY - 175f, fillPaint)
        // Arched courtyard windows
        fillPaint.color = 0xFF264653.toInt()
        for (i in 0..4) {
            rect.set(x + 102f + i * 74f, baseY - 84f, x + 138f + i * 74f, baseY - 24f)
            canvas.drawRoundRect(rect, 18f, 18f, fillPaint)
        }
    }

    private fun drawTehranDarband(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Steep rocky canyon walls & cascading Darband stream
        fillPaint.color = Color.argb(205, 76, 70, 62)
        canvas.drawRect(x + 15f, baseY - 185f, x + 165f, baseY, fillPaint)
        canvas.drawRect(x + 360f, baseY - 195f, x + 520f, baseY, fillPaint)
        // Riverside mountain stream
        fillPaint.color = Color.argb(175, 72, 202, 228)
        canvas.drawRect(x + 215f, baseY - 175f, x + 295f, baseY, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(180, 230, 252, 255)
            val off = (worldTime * 65f) % 40f
            for (k in 0..3) {
                canvas.drawCircle(x + 255f, baseY - 160f + k * 40f + off, 7f, fillPaint)
            }
        }
        // Wooden mountain tea-house terrace & glowing lanterns
        fillPaint.color = 0xFF7B4B2A.toInt()
        canvas.drawRect(x + 95f, baseY - 78f, x + 215f, baseY - 58f, fillPaint)
        fillPaint.color = 0xFFFFCA3A.toInt()
        canvas.drawCircle(x + 135f, baseY - 88f, 5f, fillPaint)
        canvas.drawCircle(x + 185f, baseY - 88f, 5f, fillPaint)
    }

    private fun drawTehranTochal(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Jagged snowy Alborz peak
        fillPaint.color = 0xFF435B73.toInt()
        path.reset()
        path.moveTo(x + 20f, baseY)
        path.lineTo(x + 185f, baseY - 215f)
        path.lineTo(x + 320f, baseY - 125f)
        path.lineTo(x + 440f, baseY - 195f)
        path.lineTo(x + 530f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Snow cap
        fillPaint.color = 0xFFF1FAEE.toInt()
        path.reset()
        path.moveTo(x + 145f, baseY - 165f)
        path.lineTo(x + 185f, baseY - 215f)
        path.lineTo(x + 225f, baseY - 165f)
        path.close()
        canvas.drawPath(path, fillPaint)
        // Telecabin cable & passing gondola cabin
        strokePaint.color = 0xFF1D3557.toInt()
        strokePaint.strokeWidth = 2.4f
        canvas.drawLine(x + 30f, baseY - 140f, x + 510f, baseY - 210f, strokePaint)
        if (ambient) {
            val t = ((worldTime * 0.12f) % 1f)
            val gx = x + 40f + t * 440f
            val gy = baseY - 140f - t * 68f
            fillPaint.color = 0xFFE63946.toInt()
            rect.set(gx - 12f, gy + 6f, gx + 12f, gy + 24f)
            canvas.drawRoundRect(rect, 4f, 4f, fillPaint)
            canvas.drawLine(gx, gy, gx, gy + 6f, strokePaint)
        }
    }

    // --- ALBORZ ---

    private fun drawAlborzChalous(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Lush forest cliffs + winding stone tunnel portal + mountain river
        fillPaint.color = 0xFF2D6A4F.toInt()
        canvas.drawCircle(x + 95f, baseY - 82f, 64f, fillPaint)
        canvas.drawCircle(x + 425f, baseY - 92f, 70f, fillPaint)
        fillPaint.color = 0xFF495057.toInt()
        canvas.drawRect(x + 165f, baseY - 110f, x + 345f, baseY, fillPaint)
        fillPaint.color = 0xFF1B263B.toInt()
        rect.set(x + 210f, baseY - 80f, x + 300f, baseY)
        canvas.drawRoundRect(rect, 42f, 42f, fillPaint)
        // Guardrail ribbon
        if (ambient) {
            strokePaint.color = 0xFFFFCA3A.toInt()
            strokePaint.strokeWidth = 2f
            canvas.drawLine(x + 25f, baseY - 14f, x + 515f, baseY - 14f, strokePaint)
        }
    }

    private fun drawAlborzDam(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Arch concrete wall of Amir Kabir Dam + turquoise reservoir spillway
        fillPaint.color = 0xFF6C757D.toInt()
        path.reset()
        path.moveTo(x + 95f, baseY)
        path.lineTo(x + 145f, baseY - 188f)
        path.lineTo(x + 395f, baseY - 188f)
        path.lineTo(x + 445f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)
        fillPaint.color = 0xFF48CAE4.toInt()
        canvas.drawRect(x + 230f, baseY - 178f, x + 310f, baseY, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(180, 230, 252, 255)
            val spray = sin((worldTime * 6f).toDouble()).toFloat() * 5f
            canvas.drawCircle(x + 270f + spray, baseY - 8f, 22f, fillPaint)
        }
    }

    private fun drawAlborzShahrestanak(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        // Historic mountain timber lodge + orchard trees
        fillPaint.color = 0xFFA47148.toInt()
        canvas.drawRect(x + 135f, baseY - 118f, x + 405f, baseY, fillPaint)
        fillPaint.color = 0xFF6B4226.toInt()
        canvas.drawRect(x + 120f, baseY - 134f, x + 420f, baseY - 116f, fillPaint)
        fillPaint.color = 0xFF40916C.toInt()
        canvas.drawCircle(x + 68f, baseY - 65f, 44f, fillPaint)
        canvas.drawCircle(x + 465f, baseY - 72f, 48f, fillPaint)
    }

    private fun drawAlborzTaleqan(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        fillPaint.color = 0xFF219EBC.toInt()
        canvas.drawRect(x, baseY - 26f, x + 540f, baseY + 12f, fillPaint)
        if (ambient) {
            strokePaint.color = Color.argb(120, 220, 250, 255)
            strokePaint.strokeWidth = 2f
            val shift = sin((worldTime * 2f).toDouble()).toFloat() * 8f
            canvas.drawLine(x + 80f + shift, baseY - 12f, x + 165f + shift, baseY - 12f, strokePaint)
            canvas.drawLine(x + 320f - shift, baseY - 8f, x + 410f - shift, baseY - 8f, strokePaint)
        }
        fillPaint.color = 0xFF2D6A4F.toInt()
        canvas.drawCircle(x + 120f, baseY - 58f, 48f, fillPaint)
        canvas.drawCircle(x + 390f, baseY - 66f, 54f, fillPaint)
    }

    // --- KHORASAN RAZAVI ---

    private fun drawFerdowsiMausoleum(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        // Reflecting courtyard pool & cypresses of Tus
        fillPaint.color = 0xFF1D8494.toInt()
        canvas.drawRect(x + 85f, baseY - 14f, x + 455f, baseY, fillPaint)
        // Stepped white-ochre stone mausoleum monument
        fillPaint.color = 0xFFD8C7AC.toInt()
        canvas.drawRect(x + 140f, baseY - 52f, x + 400f, baseY - 14f, fillPaint)
        canvas.drawRect(x + 185f, baseY - 148f, x + 355f, baseY - 52f, fillPaint)
        canvas.drawRect(x + 215f, baseY - 176f, x + 325f, baseY - 148f, fillPaint)
        // Fluted pilasters & frieze
        fillPaint.color = 0xFF9C886B.toInt()
        canvas.drawRect(x + 240f, baseY - 126f, x + 300f, baseY - 52f, fillPaint)
        fillPaint.color = 0xFF2D6A4F.toInt()
        canvas.drawOval(x + 54f, baseY - 154f, x + 84f, baseY - 14f, fillPaint)
        canvas.drawOval(x + 456f, baseY - 154f, x + 486f, baseY - 14f, fillPaint)
    }

    private fun drawKoohSangi(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Iconic dark granite hills of Kooh Sangi + terraced stone fountain
        fillPaint.color = 0xFF5D657A.toInt()
        canvas.drawCircle(x + 115f, baseY - 72f, 76f, fillPaint)
        canvas.drawCircle(x + 425f, baseY - 84f, 82f, fillPaint)
        fillPaint.color = 0xFF00B4D8.toInt()
        canvas.drawRect(x + 205f, baseY - 24f, x + 335f, baseY, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(175, 210, 248, 255)
            val jet = 20f + sin((worldTime * 4f).toDouble()).toFloat() * 8f
            canvas.drawRect(x + 266f, baseY - 24f - jet, x + 274f, baseY - 24f, fillPaint)
        }
    }

    private fun drawMashhadHeritage(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        // Traditional brick & turquoise tiled bazaar / caravanserai heritage facade
        fillPaint.color = Color.argb(195, 138, 96, 62)
        canvas.drawRect(x + 24f, baseY - 135f, x + 516f, baseY, fillPaint)
        for (i in 0..3) {
            val ax = x + 65f + i * 112f
            fillPaint.color = 0xFF0096C7.toInt()
            canvas.drawCircle(ax, baseY - 82f, 34f, fillPaint)
            fillPaint.color = Color.argb(165, 36, 48, 68)
            rect.set(ax - 24f, baseY - 78f, ax + 24f, baseY)
            canvas.drawRoundRect(rect, 22f, 22f, fillPaint)
            if (ambient) {
                fillPaint.color = 0xFFFFCA3A.toInt()
                canvas.drawCircle(ax, baseY - 62f + sin((worldTime * 2f + i).toDouble()).toFloat() * 2f, 4.5f, fillPaint)
            }
        }
    }

    private fun drawKangVillage(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        // Historic terraced hillside houses of Kang village
        for (i in 0..3) {
            val hx = x + 45f + i * 115f
            val hh = 64f + i * 28f
            fillPaint.color = 0xFFB8926A.toInt()
            canvas.drawRect(hx, baseY - hh, hx + 96f, baseY, fillPaint)
            fillPaint.color = 0xFF6B4226.toInt()
            canvas.drawRect(hx - 4f, baseY - hh - 6f, hx + 100f, baseY - hh + 4f, fillPaint)
            fillPaint.color = 0xFFFFD166.toInt()
            canvas.drawRect(hx + 22f, baseY - hh + 16f, hx + 44f, baseY - hh + 34f, fillPaint)
        }
    }

    // --- KOHGILUYEH & BOYER-AHMAD ---

    private fun drawYasujWaterfall(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        fillPaint.color = 0xFF3E4A43.toInt()
        canvas.drawRect(x + 90f, baseY - 195f, x + 440f, baseY, fillPaint)
        fillPaint.color = 0xFF48CAE4.toInt()
        canvas.drawRect(x + 210f, baseY - 195f, x + 310f, baseY, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(185, 232, 252, 255)
            val off = (worldTime * 90f) % 45f
            for (k in 0..3) {
                canvas.drawCircle(x + 260f, baseY - 180f + k * 45f + off, 12f, fillPaint)
            }
        }
        fillPaint.color = 0xFF2D6A4F.toInt()
        canvas.drawCircle(x + 64f, baseY - 64f, 48f, fillPaint)
        canvas.drawCircle(x + 474f, baseY - 68f, 52f, fillPaint)
    }

    private fun drawSisakhtOrchards(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        // Lush mountain vineyards & red apple/pomegranate orchard canopies
        fillPaint.color = 0xFF2D6A4F.toInt()
        for (i in 0..3) {
            val tx = x + 68f + i * 124f
            fillPaint.color = 0xFF5C4033.toInt()
            canvas.drawRect(tx - 6f, baseY - 58f, tx + 6f, baseY, fillPaint)
            fillPaint.color = if (i % 2 == 0) 0xFF2D6A4F.toInt() else 0xFF40916C.toInt()
            canvas.drawCircle(tx, baseY - 82f, 40f, fillPaint)
            fillPaint.color = 0xFFE63946.toInt()
            canvas.drawCircle(tx - 14f, baseY - 86f, 4f, fillPaint)
            canvas.drawCircle(tx + 12f, baseY - 72f, 4f, fillPaint)
        }
    }

    private fun drawDenaPeaks(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        fillPaint.color = 0xFF3E5C6E.toInt()
        path.reset()
        path.moveTo(x, baseY)
        path.lineTo(x + 140f, baseY - 225f)
        path.lineTo(x + 255f, baseY - 118f)
        path.lineTo(x + 390f, baseY - 240f)
        path.lineTo(x + 540f, baseY)
        path.close()
        canvas.drawPath(path, fillPaint)
        // High Dena snow caps
        fillPaint.color = 0xFFF8F9FA.toInt()
        path.reset()
        path.moveTo(x + 106f, baseY - 172f)
        path.lineTo(x + 140f, baseY - 225f)
        path.lineTo(x + 176f, baseY - 172f)
        path.close()
        canvas.drawPath(path, fillPaint)
        path.reset()
        path.moveTo(x + 350f, baseY - 182f)
        path.lineTo(x + 390f, baseY - 240f)
        path.lineTo(x + 428f, baseY - 182f)
        path.close()
        canvas.drawPath(path, fillPaint)
    }

    private fun drawMargoonWaterfall(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        fillPaint.color = 0xFF49585A.toInt()
        canvas.drawRect(x + 40f, baseY - 200f, x + 500f, baseY, fillPaint)
        // Wide multi-ribbon spring wall pouring from cliff face
        for (i in 0..4) {
            val wx = x + 85f + i * 82f
            fillPaint.color = Color.argb(190, 144, 224, 239)
            canvas.drawRect(wx, baseY - 175f, wx + 42f, baseY, fillPaint)
            if (ambient) {
                fillPaint.color = Color.argb(210, 240, 252, 255)
                val pulse = sin((worldTime * 4f + i).toDouble()).toFloat() * 5f
                canvas.drawCircle(wx + 21f, baseY - 6f + pulse, 16f, fillPaint)
            }
        }
    }

    // --- LORESTAN ---

    private fun drawKiyuLake(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        fillPaint.color = 0xFF219EBC.toInt()
        canvas.drawRect(x, baseY - 28f, x + 540f, baseY + 14f, fillPaint)
        fillPaint.color = 0xFF3A5A40.toInt()
        canvas.drawCircle(x + 100f, baseY - 56f, 44f, fillPaint)
        canvas.drawCircle(x + 435f, baseY - 62f, 48f, fillPaint)
        if (ambient) {
            strokePaint.color = Color.argb(120, 225, 250, 255)
            strokePaint.strokeWidth = 2f
            val r = sin((worldTime * 2f).toDouble()).toFloat() * 10f
            canvas.drawLine(x + 170f + r, baseY - 14f, x + 280f + r, baseY - 14f, strokePaint)
        }
    }

    private fun drawShapouriBridge(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        fillPaint.color = 0xFF8C6D4F.toInt()
        canvas.drawRect(x + 18f, baseY - 122f, x + 522f, baseY - 14f, fillPaint)
        fillPaint.color = 0xFF219EBC.toInt()
        canvas.drawRect(x, baseY - 16f, x + 540f, baseY + 16f, fillPaint)
        fillPaint.color = Color.argb(150, 72, 202, 228)
        for (a in 0..4) {
            val ax = x + 48f + a * 96f
            rect.set(ax, baseY - 82f, ax + 56f, baseY - 14f)
            canvas.drawRoundRect(rect, 28f, 28f, fillPaint)
        }
        if (ambient) {
            strokePaint.color = Color.argb(115, 220, 248, 255)
            strokePaint.strokeWidth = 2f
            canvas.drawLine(x + 120f + sin((worldTime * 2.5f).toDouble()).toFloat() * 8f, baseY - 6f, x + 210f, baseY - 6f, strokePaint)
        }
    }

    private fun drawFalakOlAflak(canvas: Canvas, x: Float, worldH: Float) {
        val baseY = worldH - 22f
        // Green mound + Falak-ol-Aflak brick towers
        fillPaint.color = 0xFF3A5A40.toInt()
        canvas.drawOval(x + 55f, baseY - 96f, x + 485f, baseY + 26f, fillPaint)
        fillPaint.color = 0xFF9C724E.toInt()
        canvas.drawRect(x + 135f, baseY - 178f, x + 405f, baseY - 72f, fillPaint)
        // Cylindrical citadel corner towers
        fillPaint.color = 0xFF7D5839.toInt()
        for (tx in listOf(122f, 215f, 305f, 388f)) {
            canvas.drawRect(x + tx, baseY - 196f, x + tx + 32f, baseY - 72f, fillPaint)
        }
        // Crenellations
        for (m in 0..8) {
            canvas.drawRect(x + 140f + m * 30f, baseY - 186f, x + 156f + m * 30f, baseY - 178f, fillPaint)
        }
    }

    private fun drawBishehWaterfall(canvas: Canvas, x: Float, worldH: Float, worldTime: Float, ambient: Boolean) {
        val baseY = worldH - 22f
        fillPaint.color = 0xFF344E41.toInt()
        canvas.drawRect(x + 35f, baseY - 205f, x + 495f, baseY, fillPaint)
        // Wide foaming Bisheh waterfall
        fillPaint.color = 0xFF48CAE4.toInt()
        canvas.drawRect(x + 190f, baseY - 195f, x + 340f, baseY, fillPaint)
        // Historic arched stone Zagros railway viaduct across upper background
        fillPaint.color = 0xFF5D534A.toInt()
        canvas.drawRect(x + 10f, baseY - 155f, x + 530f, baseY - 134f, fillPaint)
        if (ambient) {
            fillPaint.color = Color.argb(185, 232, 252, 255)
            val off = (worldTime * 80f) % 40f
            for (k in 0..3) {
                canvas.drawCircle(x + 265f, baseY - 175f + k * 40f + off, 14f, fillPaint)
            }
        }
    }
}
