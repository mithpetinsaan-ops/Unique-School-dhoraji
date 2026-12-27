package com.example.ai3d

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.data.model.SceneHeroProp
import com.example.data.model.SceneWorldTheme
import com.example.data.model.SkyMood
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders 10 distinct, subject- and chapter-matched 3D bold-outline worlds + animated hero props
 * so every GSEB Std 1–12 subject & chapter gets its OWN unique visual environment and motion
 * while preserving the cohesive 9:16 bold-outline storybook editing format.
 */
object ChapterWorldRenderer {

    private val INK = Color.parseColor("#1E1B4B")
    private val GOLD = Color.parseColor("#FACC15")
    private val CREAM = Color.parseColor("#FEF3C7")
    private val BROWN = Color.parseColor("#78350F")

    data class CharacterThemePalette(
        val teacherMaleColor: Int,
        val teacherFemaleColor: Int,
        val teacherAccent: Int,
        val studentColor: Int,
        val studentAccent: Int
    )

    fun getCharacterPalette(world: SceneWorldTheme): CharacterThemePalette = when (world) {
        SceneWorldTheme.CHEMISTRY_LAB -> CharacterThemePalette(
            Color.parseColor("#F8FAFC"), Color.parseColor("#F1F5F9"),
            Color.parseColor("#14B8A6"), Color.parseColor("#0EA5E9"), Color.parseColor("#FEF08A")
        )
        SceneWorldTheme.PHYSICS_TECH_STUDIO -> CharacterThemePalette(
            Color.parseColor("#1D4ED8"), Color.parseColor("#7C3AED"),
            Color.parseColor("#38BDF8"), Color.parseColor("#0EA5E9"), Color.parseColor("#FDE047")
        )
        SceneWorldTheme.BIOLOGY_NATURE_LAB -> CharacterThemePalette(
            Color.parseColor("#059669"), Color.parseColor("#10B981"),
            Color.parseColor("#FEF08A"), Color.parseColor("#84CC16"), Color.WHITE
        )
        SceneWorldTheme.MATH_GEOMETRY_STUDIO -> CharacterThemePalette(
            Color.parseColor("#312E81"), Color.parseColor("#6D28D9"),
            Color.parseColor("#FACC15"), Color.parseColor("#0284C7"), Color.WHITE
        )
        SceneWorldTheme.GEOGRAPHY_EARTH_WORLD -> CharacterThemePalette(
            Color.parseColor("#0369A1"), Color.parseColor("#0D9488"),
            Color.parseColor("#FDE047"), Color.parseColor("#65A30D"), Color.parseColor("#FEF08A")
        )
        SceneWorldTheme.HISTORY_HERITAGE_PALACE -> CharacterThemePalette(
            Color.parseColor("#B45309"), Color.parseColor("#BE123C"),
            Color.parseColor("#FDE047"), Color.parseColor("#EA580C"), Color.parseColor("#FEF3C7")
        )
        SceneWorldTheme.COMMERCE_CITY_ECONOMY -> CharacterThemePalette(
            Color.parseColor("#0F766E"), Color.parseColor("#0369A1"),
            Color.parseColor("#FACC15"), Color.parseColor("#2563EB"), Color.WHITE
        )
        SceneWorldTheme.ROBOTICS_CYBER_LAB -> CharacterThemePalette(
            Color.parseColor("#0E7490"), Color.parseColor("#4F46E5"),
            Color.parseColor("#22D3EE"), Color.parseColor("#64748B"), Color.parseColor("#38BDF8")
        )
        SceneWorldTheme.VILLAGE_RAILWAY -> CharacterThemePalette(
            Color.parseColor("#0EA5E9"), Color.parseColor("#EC4899"),
            Color.parseColor("#FDE047"), Color.parseColor("#22C55E"), Color.WHITE
        )
        SceneWorldTheme.LITERATURE_LIBRARY -> CharacterThemePalette(
            Color.parseColor("#9A3412"), Color.parseColor("#DB2777"),
            Color.parseColor("#FDE047"), Color.parseColor("#F59E0B"), Color.WHITE
        )
    }

    /**
     * Draws a rich sky/atmosphere gradient customized for BOTH the world theme and scene mood.
     */
    fun drawAtmosphere(
        canvas: Canvas,
        w: Float,
        h: Float,
        unit: Float,
        world: SceneWorldTheme,
        mood: SkyMood,
        timeSec: Float
    ) {
        val colors = if (mood == SkyMood.NIGHT_STARS) {
            intArrayOf(
                Color.parseColor("#0F172A"),
                Color.parseColor("#1E1B4B"),
                Color.parseColor("#312E81"),
                Color.parseColor("#1E1B4B")
            )
        } else when (world) {
            SceneWorldTheme.MATH_GEOMETRY_STUDIO -> when (mood) {
                SkyMood.DUSK -> intArrayOf(Color.parseColor("#1E1B4B"), Color.parseColor("#3730A3"), Color.parseColor("#6366F1"), Color.parseColor("#E0E7FF"))
                SkyMood.SUNSET -> intArrayOf(Color.parseColor("#0F766E"), Color.parseColor("#14B8A6"), Color.parseColor("#99F6E4"), Color.parseColor("#FEF9C3"))
                else -> intArrayOf(Color.parseColor("#1E3A8A"), Color.parseColor("#2563EB"), Color.parseColor("#60A5FA"), Color.parseColor("#DBEAFE"))
            }
            SceneWorldTheme.CHEMISTRY_LAB -> intArrayOf(
                Color.parseColor("#134E4A"), Color.parseColor("#0F766E"), Color.parseColor("#2DD4BF"), Color.parseColor("#CCFBF1")
            )
            SceneWorldTheme.PHYSICS_TECH_STUDIO -> intArrayOf(
                Color.parseColor("#0F172A"), Color.parseColor("#1E3A8A"), Color.parseColor("#0284C7"), Color.parseColor("#7DD3FC")
            )
            SceneWorldTheme.BIOLOGY_NATURE_LAB -> when (mood) {
                SkyMood.SUNSET -> intArrayOf(Color.parseColor("#065F46"), Color.parseColor("#16A34A"), Color.parseColor("#BEF264"), Color.parseColor("#FEF08A"))
                else -> intArrayOf(Color.parseColor("#047857"), Color.parseColor("#34D399"), Color.parseColor("#BBF7D0"), Color.parseColor("#FEF9C3"))
            }
            SceneWorldTheme.HISTORY_HERITAGE_PALACE -> when (mood) {
                SkyMood.DUSK -> intArrayOf(Color.parseColor("#7C2D12"), Color.parseColor("#9A3412"), Color.parseColor("#EA580C"), Color.parseColor("#FDE68A"))
                else -> intArrayOf(Color.parseColor("#92400E"), Color.parseColor("#D97706"), Color.parseColor("#FBBF24"), Color.parseColor("#FEF3C7"))
            }
            SceneWorldTheme.COMMERCE_CITY_ECONOMY -> when (mood) {
                SkyMood.DUSK -> intArrayOf(Color.parseColor("#1E293B"), Color.parseColor("#0F766E"), Color.parseColor("#F59E0B"), Color.parseColor("#FDE68A"))
                else -> intArrayOf(Color.parseColor("#0369A1"), Color.parseColor("#0EA5E9"), Color.parseColor("#BAE6FD"), Color.parseColor("#FEF9C3"))
            }
            SceneWorldTheme.ROBOTICS_CYBER_LAB -> intArrayOf(
                Color.parseColor("#020617"), Color.parseColor("#0F172A"), Color.parseColor("#0E7490"), Color.parseColor("#22D3EE")
            )
            SceneWorldTheme.LITERATURE_LIBRARY -> when (mood) {
                SkyMood.DUSK -> intArrayOf(Color.parseColor("#581C87"), Color.parseColor("#9333EA"), Color.parseColor("#F472B6"), Color.parseColor("#FDE68A"))
                SkyMood.MORNING -> intArrayOf(Color.parseColor("#B45309"), Color.parseColor("#F59E0B"), Color.parseColor("#FDE68A"), Color.parseColor("#FFFBEB"))
                else -> intArrayOf(Color.parseColor("#7C2D12"), Color.parseColor("#C2410C"), Color.parseColor("#F59E0B"), Color.parseColor("#FEF3C7"))
            }
            SceneWorldTheme.GEOGRAPHY_EARTH_WORLD -> when (mood) {
                SkyMood.SUNSET -> intArrayOf(Color.parseColor("#0C4A6E"), Color.parseColor("#EA580C"), Color.parseColor("#F59E0B"), Color.parseColor("#FEF08A"))
                else -> intArrayOf(Color.parseColor("#0284C7"), Color.parseColor("#38BDF8"), Color.parseColor("#BAE6FD"), Color.parseColor("#FEF9C3"))
            }
            SceneWorldTheme.VILLAGE_RAILWAY -> when (mood) {
                SkyMood.SUNSET -> intArrayOf(Color.parseColor("#7C2D12"), Color.parseColor("#EA580C"), Color.parseColor("#F59E0B"), Color.parseColor("#FEF08A"))
                SkyMood.DUSK -> intArrayOf(Color.parseColor("#312E81"), Color.parseColor("#6D28D9"), Color.parseColor("#EC4899"), Color.parseColor("#FDBA74"))
                else -> intArrayOf(Color.parseColor("#0284C7"), Color.parseColor("#38BDF8"), Color.parseColor("#BAE6FD"), Color.parseColor("#FEF9C3"))
            }
        }

        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h * 0.88f, colors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bg)

        if (mood == SkyMood.NIGHT_STARS) {
            drawNightSkyDetails(canvas, w, h, unit, timeSec)
            return
        }

        // World-matched floating atmosphere accents
        when (world) {
            SceneWorldTheme.MATH_GEOMETRY_STUDIO,
            SceneWorldTheme.PHYSICS_TECH_STUDIO,
            SceneWorldTheme.ROBOTICS_CYBER_LAB -> {
                drawSubtleGridOverlay(canvas, w, h, unit, world, timeSec)
            }
            SceneWorldTheme.CHEMISTRY_LAB -> drawFloatingBubbles(canvas, w, h, unit, timeSec, Color.parseColor("#99F6E4"))
            SceneWorldTheme.BIOLOGY_NATURE_LAB -> drawFloatingLeavesAndSpores(canvas, w, h, unit, timeSec)
            SceneWorldTheme.LITERATURE_LIBRARY -> drawFloatingWarmMotes(canvas, w, h, unit, timeSec)
            SceneWorldTheme.HISTORY_HERITAGE_PALACE -> drawSunWithHalo(canvas, w * 0.50f, h * 0.44f, unit * 0.16f)
            else -> {
                drawSunWithHalo(canvas, w * 0.78f, h * 0.25f, unit * 0.13f)
                drawSoftCloud(canvas, ((w * 0.15f + timeSec * unit * 0.025f) % (w + unit * 0.4f)) - unit * 0.2f, h * 0.19f, unit * 0.22f)
                drawSoftCloud(canvas, ((w * 0.65f + timeSec * unit * 0.018f) % (w + unit * 0.4f)) - unit * 0.2f, h * 0.29f, unit * 0.18f)
            }
        }
    }

    /**
     * Draws the chapter-specific 3D illustrated architectural/natural world backdrop + ground plane.
     */
    fun drawEnvironment(
        canvas: Canvas,
        w: Float,
        h: Float,
        unit: Float,
        strokeW: Float,
        world: SceneWorldTheme,
        timeSec: Float
    ) {
        when (world) {
            SceneWorldTheme.MATH_GEOMETRY_STUDIO -> drawMathStudioWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.CHEMISTRY_LAB -> drawChemistryLabWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.PHYSICS_TECH_STUDIO -> drawPhysicsStudioWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.BIOLOGY_NATURE_LAB -> drawBiologyWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.GEOGRAPHY_EARTH_WORLD -> drawGeographyWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.HISTORY_HERITAGE_PALACE -> drawHeritagePalaceWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.COMMERCE_CITY_ECONOMY -> drawCommerceCityWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.LITERATURE_LIBRARY -> drawLiteratureLibraryWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.ROBOTICS_CYBER_LAB -> drawRoboticsLabWorld(canvas, w, h, unit, strokeW, timeSec)
            SceneWorldTheme.VILLAGE_RAILWAY -> drawVillageWorld(canvas, w, h, unit, strokeW, timeSec)
        }
    }

    /**
     * Draws the chapter-matched animated hero prop in the midground (NO train unless chapter is actually about railways!).
     */
    fun drawHeroProp(
        canvas: Canvas,
        w: Float,
        h: Float,
        unit: Float,
        strokeW: Float,
        prop: SceneHeroProp,
        timeSec: Float,
        progress: Float
    ) {
        when (prop) {
            SceneHeroProp.TRAIN -> drawAnimatedTrain(canvas, w, h * 0.725f, unit * 0.96f, strokeW, timeSec, progress)
            SceneHeroProp.ROBOT -> drawFriendlyRobotProp(canvas, w, h * 0.74f, unit, strokeW, timeSec, progress)
            SceneHeroProp.FIREWORKS -> drawFireworksBurst(canvas, w, h * 0.44f, unit, strokeW, timeSec)
            SceneHeroProp.SOLAR_ORBIT -> drawSolarOrbitProp(canvas, w * 0.50f, h * 0.58f, unit * 0.34f, strokeW, timeSec)
            SceneHeroProp.MOLECULE_FLASK -> drawBubblingFlaskProp(canvas, w * 0.50f, h * 0.73f, unit * 0.28f, strokeW, timeSec)
            SceneHeroProp.DNA_LEAF -> drawDnaAndLeafProp(canvas, w * 0.50f, h * 0.62f, unit * 0.30f, strokeW, timeSec)
            SceneHeroProp.ELECTRIC_WAVE -> drawEnergyWaveProp(canvas, w, h * 0.63f, unit, strokeW, timeSec)
            SceneHeroProp.GEOMETRY_SHAPES -> drawFloatingGeometryProp(canvas, w, h * 0.61f, unit, strokeW, timeSec)
            SceneHeroProp.WATER_RIVER -> drawFlowingBoatRiverProp(canvas, w, h * 0.73f, unit, strokeW, timeSec, progress)
            SceneHeroProp.HERITAGE_ARCH -> drawFloatingDiyaLampsProp(canvas, w, h * 0.71f, unit, strokeW, timeSec)
            SceneHeroProp.RISING_CHART -> drawRisingBarsProp(canvas, w, h * 0.73f, unit, strokeW, progress, timeSec)
            SceneHeroProp.OPEN_BOOK_PAGES -> drawFloatingBookPagesProp(canvas, w * 0.50f, h * 0.62f, unit * 0.36f, strokeW, timeSec)
        }
    }

    // --- INDIVIDUAL WORLD ENVIRONMENTS ---

    private fun drawMathStudioWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val symPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(60, 255, 255, 255)
            textSize = unit * 0.14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            textAlign = Paint.Align.CENTER
        }
        val syms = listOf("π", "Δ", "∑", "√", "∞", "∠")
        syms.forEachIndexed { i, sym ->
            val sx = w * (0.14f + (i % 3) * 0.36f)
            val sy = h * (0.28f + (i / 3) * 0.20f) + sin(timeSec * 1.4f + i) * unit * 0.025f
            canvas.drawText(sym, sx, sy, symPaint)
        }
        // Perspective geometric studio floor
        val floorTop = h * 0.72f
        canvas.drawRect(0f, floorTop, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, floorTop, 0f, h, Color.parseColor("#1E3A8A"), Color.parseColor("#0F172A"), Shader.TileMode.CLAMP)
        })
        val gridP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(90, 96, 165, 250); strokeWidth = strokeW * 0.45f }
        for (i in -3..3) {
            canvas.drawLine(w * 0.5f + i * w * 0.12f, floorTop, w * 0.5f + i * w * 0.28f, h, gridP)
        }
        for (r in 0..4) {
            val ry = floorTop + (h - floorTop) * (r / 4f)
            canvas.drawLine(0f, ry, w, ry, gridP)
        }
        canvas.drawLine(0f, floorTop, w, floorTop, strokePaint(strokeW))
    }

    private fun drawChemistryLabWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = strokePaint(strokeW * 0.8f)
        // Wall shelves with colorful reagent bottles
        val shelfY = h * 0.54f
        canvas.drawRect(w * 0.06f, shelfY, w * 0.36f, shelfY + unit * 0.03f, fill.apply { color = BROWN })
        canvas.drawRect(w * 0.06f, shelfY, w * 0.36f, shelfY + unit * 0.03f, stroke)
        canvas.drawRect(w * 0.64f, shelfY, w * 0.94f, shelfY + unit * 0.03f, fill)
        canvas.drawRect(w * 0.64f, shelfY, w * 0.94f, shelfY + unit * 0.03f, stroke)

        val bottleColors = intArrayOf(Color.parseColor("#F43F5E"), Color.parseColor("#FACC15"), Color.parseColor("#38BDF8"), Color.parseColor("#A855F7"))
        for (i in 0 until 3) {
            val bx = w * (0.11f + i * 0.09f)
            val bh = unit * (0.12f + (i % 2) * 0.04f)
            val br = RectF(bx - unit * 0.032f, shelfY - bh, bx + unit * 0.032f, shelfY)
            canvas.drawRoundRect(br, unit * 0.015f, unit * 0.015f, fill.apply { color = bottleColors[i] })
            canvas.drawRoundRect(br, unit * 0.015f, unit * 0.015f, stroke)
            val rbx = w * (0.70f + i * 0.09f)
            val rbr = RectF(rbx - unit * 0.032f, shelfY - bh * 0.9f, rbx + unit * 0.032f, shelfY)
            canvas.drawRoundRect(rbr, unit * 0.015f, unit * 0.015f, fill.apply { color = bottleColors[(i + 1) % 4] })
            canvas.drawRoundRect(rbr, unit * 0.015f, unit * 0.015f, stroke)
        }
        // Subtle hexagonal tile accent above bench
        val benchTop = h * 0.72f
        canvas.drawRect(0f, benchTop, w, h, fill.apply {
            shader = LinearGradient(0f, benchTop, 0f, h, Color.parseColor("#1E293B"), Color.parseColor("#0F172A"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        canvas.drawRect(0f, benchTop, w, benchTop + unit * 0.045f, fill.apply { color = Color.parseColor("#94A3B8") })
        canvas.drawLine(0f, benchTop, w, benchTop, strokePaint(strokeW))
    }

    private fun drawPhysicsStudioWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        // Diagonal spotlight beams
        val beam = Path().apply {
            moveTo(w * 0.15f, 0f); lineTo(w * 0.42f, 0f); lineTo(w * 0.65f, h * 0.74f); lineTo(w * 0.25f, h * 0.74f); close()
        }
        canvas.drawPath(beam, fill.apply { color = Color.argb(32, 56, 189, 248) })
        // Floor platform
        val floorTop = h * 0.72f
        canvas.drawRect(0f, floorTop, w, h, fill.apply {
            shader = LinearGradient(0f, floorTop, 0f, h, Color.parseColor("#0F172A"), Color.parseColor("#1E3A8A"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 56, 189, 248); style = Paint.Style.STROKE; strokeWidth = strokeW * 0.7f }
        canvas.drawOval(w * 0.12f, floorTop + unit * 0.04f, w * 0.88f, floorTop + unit * 0.26f, ringP)
        canvas.drawLine(0f, floorTop, w, floorTop, strokePaint(strokeW))
    }

    private fun drawBiologyWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.85f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        // Sunlit garden/botanical rolling leaves on edges
        val sway = sin(timeSec * 1.9f) * unit * 0.02f
        val leftBush = Path().apply {
            moveTo(0f, h * 0.74f)
            quadTo(w * 0.18f + sway, h * 0.46f, w * 0.34f, h * 0.74f)
            close()
        }
        canvas.drawPath(leftBush, fill.apply { color = Color.parseColor("#15803D") })
        canvas.drawPath(leftBush, stroke)
        val rightBush = Path().apply {
            moveTo(w, h * 0.74f)
            quadTo(w * 0.82f - sway, h * 0.45f, w * 0.66f, h * 0.74f)
            close()
        }
        canvas.drawPath(rightBush, fill.apply { color = Color.parseColor("#16A34A") })
        canvas.drawPath(rightBush, stroke)
        // Fresh emerald meadow floor
        val floorTop = h * 0.72f
        canvas.drawRect(0f, floorTop, w, h, fill.apply {
            shader = LinearGradient(0f, floorTop, 0f, h, Color.parseColor("#22C55E"), Color.parseColor("#14532D"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        canvas.drawLine(0f, floorTop, w, floorTop, strokePaint(strokeW))
    }

    private fun drawGeographyWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.9f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        // Snow-capped majestic mountain peaks
        val peak1 = Path().apply {
            moveTo(-10f, h * 0.73f); lineTo(w * 0.24f, h * 0.43f); lineTo(w * 0.56f, h * 0.73f); close()
        }
        canvas.drawPath(peak1, fill.apply { color = Color.parseColor("#475569") })
        canvas.drawPath(peak1, stroke)
        val snow1 = Path().apply {
            moveTo(w * 0.16f, h * 0.51f); lineTo(w * 0.24f, h * 0.43f); lineTo(w * 0.33f, h * 0.52f); lineTo(w * 0.24f, h * 0.49f); close()
        }
        canvas.drawPath(snow1, fill.apply { color = Color.WHITE })

        val peak2 = Path().apply {
            moveTo(w * 0.40f, h * 0.73f); lineTo(w * 0.76f, h * 0.40f); lineTo(w + 10f, h * 0.73f); close()
        }
        canvas.drawPath(peak2, fill.apply { color = Color.parseColor("#334155") })
        canvas.drawPath(peak2, stroke)
        val snow2 = Path().apply {
            moveTo(w * 0.65f, h * 0.50f); lineTo(w * 0.76f, h * 0.40f); lineTo(w * 0.87f, h * 0.51f); lineTo(w * 0.76f, h * 0.47f); close()
        }
        canvas.drawPath(snow2, fill.apply { color = Color.WHITE })

        // Winding shimmering river bank floor
        val floorTop = h * 0.71f
        canvas.drawRect(0f, floorTop, w, h, fill.apply {
            shader = LinearGradient(0f, floorTop, 0f, h, Color.parseColor("#0EA5E9"), Color.parseColor("#0369A1"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        val shore = Path().apply {
            moveTo(0f, h * 0.81f); quadTo(w * 0.5f, h * 0.75f, w, h * 0.83f); lineTo(w, h); lineTo(0f, h); close()
        }
        canvas.drawPath(shore, fill.apply { color = Color.parseColor("#65A30D") })
        canvas.drawPath(shore, stroke)
        // Animated water ripple lines
        val ripP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(140, 224, 242, 254); strokeWidth = strokeW * 0.6f; strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 5) {
            val rx = ((w * 0.15f + i * w * 0.22f + timeSec * unit * 0.08f) % (w + unit * 0.2f)) - unit * 0.1f
            val ry = floorTop + unit * (0.04f + (i % 2) * 0.045f)
            canvas.drawLine(rx, ry, rx + unit * 0.10f, ry, ripP)
        }
    }

    private fun drawHeritagePalaceWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.9f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val baseY = h * 0.72f

        // Distant grand sandstone dome silhouette (stepwell/temple/monument aesthetic)
        fill.color = Color.parseColor("#B45309")
        canvas.drawArc(w * 0.28f, baseY - unit * 0.56f, w * 0.72f, baseY - unit * 0.10f, 180f, 180f, true, fill)
        canvas.drawArc(w * 0.28f, baseY - unit * 0.56f, w * 0.72f, baseY - unit * 0.10f, 180f, 180f, true, stroke)
        // Top finial
        canvas.drawLine(w * 0.50f, baseY - unit * 0.56f, w * 0.50f, baseY - unit * 0.68f, stroke)
        canvas.drawCircle(w * 0.50f, baseY - unit * 0.68f, unit * 0.028f, fill.apply { color = GOLD })
        canvas.drawCircle(w * 0.50f, baseY - unit * 0.68f, unit * 0.028f, stroke)

        // Sandstone colonnade arches left & right
        val archColor = Color.parseColor("#D97706")
        listOf(0.08f, 0.26f, 0.74f, 0.92f).forEach { fx ->
            val px = w * fx
            val pw = unit * 0.085f
            canvas.drawRect(px - pw * 0.5f, baseY - unit * 0.44f, px + pw * 0.5f, baseY, fill.apply { color = archColor })
            canvas.drawRect(px - pw * 0.5f, baseY - unit * 0.44f, px + pw * 0.5f, baseY, stroke)
            canvas.drawRoundRect(px - pw * 0.72f, baseY - unit * 0.48f, px + pw * 0.72f, baseY - unit * 0.42f, unit * 0.01f, unit * 0.01f, fill.apply { color = CREAM })
            canvas.drawRoundRect(px - pw * 0.72f, baseY - unit * 0.48f, px + pw * 0.72f, baseY - unit * 0.42f, unit * 0.01f, unit * 0.01f, stroke)
        }

        // Warm royal sandstone courtyard floor
        canvas.drawRect(0f, baseY, w, h, fill.apply {
            shader = LinearGradient(0f, baseY, 0f, h, Color.parseColor("#F59E0B"), Color.parseColor("#92400E"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        canvas.drawLine(0f, baseY, w, baseY, strokePaint(strokeW))
    }

    private fun drawCommerceCityWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.8f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val baseY = h * 0.72f
        val towers = listOf(0.06f to 0.34f, 0.20f to 0.48f, 0.36f to 0.28f, 0.62f to 0.38f, 0.78f to 0.52f, 0.92f to 0.32f)
        val towerColors = intArrayOf(
            Color.parseColor("#0F766E"), Color.parseColor("#0369A1"),
            Color.parseColor("#1D4ED8"), Color.parseColor("#0E7490")
        )
        towers.forEachIndexed { idx, (fx, fh) ->
            val tw = w * 0.12f
            val r = RectF(w * fx - tw * 0.5f, baseY - h * fh * 0.6f, w * fx + tw * 0.5f, baseY)
            canvas.drawRoundRect(r, unit * 0.015f, unit * 0.015f, fill.apply { color = towerColors[idx % towerColors.size] })
            canvas.drawRoundRect(r, unit * 0.015f, unit * 0.015f, stroke)
            // Warm glowing office windows
            fill.color = Color.parseColor("#FEF08A")
            var wy = r.top + unit * 0.04f
            while (wy < baseY - unit * 0.05f) {
                canvas.drawRect(r.left + tw * 0.22f, wy, r.left + tw * 0.42f, wy + unit * 0.025f, fill)
                canvas.drawRect(r.left + tw * 0.58f, wy, r.left + tw * 0.78f, wy + unit * 0.025f, fill)
                wy += unit * 0.055f
            }
        }
        canvas.drawRect(0f, baseY, w, h, fill.apply {
            shader = LinearGradient(0f, baseY, 0f, h, Color.parseColor("#334155"), Color.parseColor("#0F172A"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        canvas.drawLine(0f, baseY, w, baseY, strokePaint(strokeW))
    }

    private fun drawLiteratureLibraryWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.8f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val baseY = h * 0.73f

        // Warm arched library window glow in center
        val archR = RectF(w * 0.22f, baseY - unit * 0.58f, w * 0.78f, baseY)
        canvas.drawRoundRect(archR, w * 0.28f, w * 0.28f, fill.apply { color = Color.parseColor("#FEF3C7") })
        canvas.drawRoundRect(archR, w * 0.28f, w * 0.28f, stroke)

        // Side bookshelves filled with colorful spines
        listOf(0.02f, 0.80f).forEachIndexed { side, fx ->
            val bw = w * 0.18f
            val bx = w * fx
            val sr = RectF(bx, baseY - unit * 0.62f, bx + bw, baseY)
            canvas.drawRect(sr, fill.apply { color = BROWN })
            canvas.drawRect(sr, stroke)
            val spineColors = intArrayOf(Color.parseColor("#DC2626"), Color.parseColor("#2563EB"), Color.parseColor("#16A34A"), Color.parseColor("#FACC15"))
            for (row in 0..2) {
                val ry = sr.top + (row + 1) * (sr.height() / 3.2f)
                canvas.drawLine(sr.left, ry, sr.right, ry, stroke)
                for (b in 0..2) {
                    val bRect = RectF(sr.left + bw * (0.1f + b * 0.28f), ry - unit * 0.11f, sr.left + bw * (0.32f + b * 0.28f), ry)
                    canvas.drawRect(bRect, fill.apply { color = spineColors[(b + row + side) % 4] })
                    canvas.drawRect(bRect, stroke)
                }
            }
        }
        // Polished wooden library floor
        canvas.drawRect(0f, baseY, w, h, fill.apply {
            shader = LinearGradient(0f, baseY, 0f, h, Color.parseColor("#92400E"), Color.parseColor("#451A03"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        canvas.drawLine(0f, baseY, w, baseY, strokePaint(strokeW))
    }

    private fun drawRoboticsLabWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.85f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val baseY = h * 0.72f
        // Glowing circuit traces on back wall
        val traceP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(140, 34, 211, 238); strokeWidth = strokeW * 0.7f; style = Paint.Style.STROKE }
        canvas.drawPath(Path().apply { moveTo(0f, h * 0.35f); lineTo(w * 0.25f, h * 0.35f); lineTo(w * 0.35f, h * 0.45f) }, traceP)
        canvas.drawPath(Path().apply { moveTo(w, h * 0.30f); lineTo(w * 0.76f, h * 0.30f); lineTo(w * 0.66f, h * 0.42f) }, traceP)
        canvas.drawCircle(w * 0.35f, h * 0.45f, unit * 0.018f, fill.apply { color = Color.parseColor("#22D3EE") })
        canvas.drawCircle(w * 0.66f, h * 0.42f, unit * 0.018f, fill)

        // Metallic holographic lab floor
        canvas.drawRect(0f, baseY, w, h, fill.apply {
            shader = LinearGradient(0f, baseY, 0f, h, Color.parseColor("#0F172A"), Color.parseColor("#083344"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        canvas.drawLine(0f, baseY, w, baseY, traceP)
        val pulse = 0.4f + 0.6f * abs(sin(timeSec * 3f))
        canvas.drawOval(w * 0.20f, baseY + unit * 0.03f, w * 0.80f, baseY + unit * 0.22f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((pulse * 120).toInt(), 34, 211, 238); style = Paint.Style.STROKE; strokeWidth = strokeW * 0.8f
        })
    }

    private fun drawVillageWorld(canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.9f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val farHill = Path().apply {
            moveTo(0f, h * 0.65f); quadTo(w * 0.30f, h * 0.51f, w * 0.58f, h * 0.61f); quadTo(w * 0.82f, h * 0.50f, w, h * 0.63f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        canvas.drawPath(farHill, fill.apply { color = Color.parseColor("#9A3412") })
        canvas.drawPath(farHill, stroke)

        val midHill = Path().apply {
            moveTo(0f, h * 0.68f); quadTo(w * 0.35f, h * 0.58f, w * 0.66f, h * 0.66f); quadTo(w * 0.88f, h * 0.60f, w, h * 0.68f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        canvas.drawPath(midHill, fill.apply { color = Color.parseColor("#65A30D") })
        canvas.drawPath(midHill, stroke)

        val groundTop = h * 0.72f
        canvas.drawRect(0f, groundTop, w, h, fill.apply {
            shader = LinearGradient(0f, groundTop, 0f, h, Color.parseColor("#65A30D"), Color.parseColor("#3F6212"), Shader.TileMode.CLAMP)
        })
        fill.shader = null
        canvas.drawRect(0f, h * 0.79f, w, h * 0.92f, fill.apply { color = Color.parseColor("#D97706") })
        canvas.drawLine(0f, groundTop, w, groundTop, stroke)
    }

    // --- UNIQUE ANIMATED HERO PROPS ---

    private fun drawFloatingGeometryProp(canvas: Canvas, w: Float, cy: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.95f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        // Spinning triangle on left
        val lx = w * 0.28f
        val ly = cy + sin(timeSec * 2.2f) * unit * 0.03f
        canvas.save(); canvas.rotate(timeSec * 28f, lx, ly)
        val tri = Path().apply {
            moveTo(lx, ly - unit * 0.09f); lineTo(lx + unit * 0.09f, ly + unit * 0.07f); lineTo(lx - unit * 0.09f, ly + unit * 0.07f); close()
        }
        canvas.drawPath(tri, fill.apply { color = GOLD }); canvas.drawPath(tri, stroke)
        canvas.restore()

        // Bobbing cube/diamond center
        val cx = w * 0.50f
        val my = cy - unit * 0.03f + cos(timeSec * 2.5f) * unit * 0.03f
        canvas.save(); canvas.rotate(-timeSec * 20f, cx, my)
        val sq = RectF(cx - unit * 0.07f, my - unit * 0.07f, cx + unit * 0.07f, my + unit * 0.07f)
        canvas.drawRoundRect(sq, unit * 0.015f, unit * 0.015f, fill.apply { color = Color.parseColor("#38BDF8") }); canvas.drawRoundRect(sq, unit * 0.015f, unit * 0.015f, stroke)
        canvas.restore()

        // Circle/sphere right
        val rx = w * 0.72f
        val ry = cy + sin(timeSec * 2.8f + 1f) * unit * 0.03f
        canvas.drawCircle(rx, ry, unit * 0.075f, fill.apply { color = Color.parseColor("#EC4899") })
        canvas.drawCircle(rx, ry, unit * 0.075f, stroke)
        canvas.drawCircle(rx - unit * 0.025f, ry - unit * 0.025f, unit * 0.02f, fill.apply { color = Color.argb(180, 255, 255, 255) })
    }

    private fun drawBubblingFlaskProp(canvas: Canvas, cx: Float, baseY: Float, size: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val flask = Path().apply {
            moveTo(cx - size * 0.14f, baseY - size * 0.72f)
            lineTo(cx + size * 0.14f, baseY - size * 0.72f)
            lineTo(cx + size * 0.14f, baseY - size * 0.44f)
            lineTo(cx + size * 0.44f, baseY)
            lineTo(cx - size * 0.44f, baseY)
            lineTo(cx - size * 0.14f, baseY - size * 0.44f)
            close()
        }
        canvas.drawPath(flask, fill.apply { color = Color.argb(180, 224, 242, 254) })
        val liquid = Path().apply {
            moveTo(cx - size * 0.28f, baseY - size * 0.26f)
            lineTo(cx + size * 0.28f, baseY - size * 0.26f)
            lineTo(cx + size * 0.42f, baseY - strokeW * 0.5f)
            lineTo(cx - size * 0.42f, baseY - strokeW * 0.5f)
            close()
        }
        canvas.drawPath(liquid, fill.apply { color = Color.parseColor("#14B8A6") })
        canvas.drawPath(flask, stroke)
        // Rising bubbles
        for (i in 0 until 4) {
            val bp = ((timeSec * 0.9f + i * 0.25f) % 1f)
            val bx = cx + sin(bp * 6f + i) * size * 0.10f
            val by = baseY - size * (0.28f + bp * 0.65f)
            canvas.drawCircle(bx, by, size * (0.04f + (1f - bp) * 0.03f), fill.apply { color = Color.parseColor("#99F6E4") })
        }
    }

    private fun drawDnaAndLeafProp(canvas: Canvas, cx: Float, cy: Float, size: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.8f)
        for (i in 0 until 8) {
            val y = cy - size * 0.45f + i * (size * 0.12f)
            val phase = timeSec * 3.0f + i * 0.7f
            val x1 = cx + sin(phase) * size * 0.22f
            val x2 = cx - sin(phase) * size * 0.22f
            canvas.drawLine(x1, y, x2, y, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF08A"); strokeWidth = strokeW * 0.9f })
            canvas.drawCircle(x1, y, size * 0.055f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22C55E") })
            canvas.drawCircle(x2, y, size * 0.055f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0EA5E9") })
            canvas.drawCircle(x1, y, size * 0.055f, stroke)
            canvas.drawCircle(x2, y, size * 0.055f, stroke)
        }
    }

    private fun drawEnergyWaveProp(canvas: Canvas, w: Float, cy: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val path = Path()
        val steps = 36
        for (i in 0..steps) {
            val x = w * 0.08f + (w * 0.84f) * (i / steps.toFloat())
            val y = cy + sin(i * 0.45f - timeSec * 5f) * unit * 0.08f
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 56, 189, 248); style = Paint.Style.STROKE; strokeWidth = strokeW * 2.8f; strokeCap = Paint.Cap.ROUND })
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD; style = Paint.Style.STROKE; strokeWidth = strokeW * 1.1f; strokeCap = Paint.Cap.ROUND })
    }

    private fun drawSolarOrbitProp(canvas: Canvas, cx: Float, cy: Float, r: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.7f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawCircle(cx, cy, r * 0.28f, fill.apply { color = GOLD })
        canvas.drawCircle(cx, cy, r * 0.28f, stroke)
        val orbitP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(130, 255, 255, 255); style = Paint.Style.STROKE; strokeWidth = strokeW * 0.55f }
        canvas.drawOval(cx - r * 0.75f, cy - r * 0.28f, cx + r * 0.75f, cy + r * 0.28f, orbitP)
        canvas.drawOval(cx - r * 1.12f, cy - r * 0.42f, cx + r * 1.12f, cy + r * 0.42f, orbitP)
        val p1x = cx + cos(timeSec * 1.8f) * r * 0.75f; val p1y = cy + sin(timeSec * 1.8f) * r * 0.28f
        val p2x = cx + cos(-timeSec * 1.1f + 1.2f) * r * 1.12f; val p2y = cy + sin(-timeSec * 1.1f + 1.2f) * r * 0.42f
        canvas.drawCircle(p1x, p1y, r * 0.11f, fill.apply { color = Color.parseColor("#38BDF8") }); canvas.drawCircle(p1x, p1y, r * 0.11f, stroke)
        canvas.drawCircle(p2x, p2y, r * 0.13f, fill.apply { color = Color.parseColor("#F97316") }); canvas.drawCircle(p2x, p2y, r * 0.13f, stroke)
    }

    private fun drawFlowingBoatRiverProp(canvas: Canvas, w: Float, waterY: Float, unit: Float, strokeW: Float, timeSec: Float, progress: Float) {
        val stroke = strokePaint(strokeW * 0.9f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val bx = w * (0.18f + (progress * 0.64f))
        val by = waterY + sin(timeSec * 4f) * unit * 0.015f
        val hull = Path().apply {
            moveTo(bx - unit * 0.13f, by); lineTo(bx + unit * 0.13f, by); lineTo(bx + unit * 0.08f, by + unit * 0.06f); lineTo(bx - unit * 0.08f, by + unit * 0.06f); close()
        }
        canvas.drawPath(hull, fill.apply { color = BROWN }); canvas.drawPath(hull, stroke)
        val sail = Path().apply {
            moveTo(bx, by); lineTo(bx, by - unit * 0.17f); lineTo(bx + unit * 0.11f, by - unit * 0.03f); close()
        }
        canvas.drawPath(sail, fill.apply { color = CREAM }); canvas.drawPath(sail, stroke)
    }

    private fun drawFloatingDiyaLampsProp(canvas: Canvas, w: Float, baseY: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.7f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        listOf(0.22f, 0.50f, 0.78f).forEachIndexed { idx, fx ->
            val dx = w * fx
            val dy = baseY - unit * 0.04f + sin(timeSec * 2.5f + idx) * unit * 0.01f
            val flicker = 0.85f + 0.25f * sin(timeSec * 12f + idx * 2f)
            canvas.drawCircle(dx, dy - unit * 0.06f, unit * 0.07f * flicker, fill.apply {
                shader = RadialGradient(dx, dy - unit * 0.06f, unit * 0.07f * flicker, Color.argb(180, 253, 224, 71), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            })
            fill.shader = null
            canvas.drawArc(dx - unit * 0.055f, dy - unit * 0.03f, dx + unit * 0.055f, dy + unit * 0.04f, 0f, 180f, true, fill.apply { color = Color.parseColor("#B45309") })
            canvas.drawArc(dx - unit * 0.055f, dy - unit * 0.03f, dx + unit * 0.055f, dy + unit * 0.04f, 0f, 180f, true, stroke)
            canvas.drawOval(dx - unit * 0.016f, dy - unit * 0.085f * flicker, dx + unit * 0.016f, dy - unit * 0.025f, fill.apply { color = GOLD })
        }
    }

    private fun drawRisingBarsProp(canvas: Canvas, w: Float, baseY: Float, unit: Float, strokeW: Float, progress: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.85f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val barColors = intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#22C55E"), Color.parseColor("#FACC15"), Color.parseColor("#F97316"))
        for (i in 0 until 4) {
            val bx = w * (0.25f + i * 0.165f)
            val targetH = unit * (0.10f + i * 0.065f)
            val curH = targetH * (0.25f + 0.75f * ((progress * 1.4f - i * 0.12f).coerceIn(0f, 1f)))
            val r = RectF(bx - unit * 0.052f, baseY - curH, bx + unit * 0.052f, baseY)
            canvas.drawRoundRect(r, unit * 0.015f, unit * 0.015f, fill.apply { color = barColors[i] })
            canvas.drawRoundRect(r, unit * 0.015f, unit * 0.015f, stroke)
        }
    }

    private fun drawFloatingBookPagesProp(canvas: Canvas, cx: Float, cy: Float, size: Float, strokeW: Float, timeSec: Float) {
        val stroke = strokePaint(strokeW * 0.9f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val bob = sin(timeSec * 2.5f) * size * 0.06f
        val y = cy + bob
        // Left & right glowing open book pages
        val lPage = Path().apply {
            moveTo(cx, y + size * 0.16f); quadTo(cx - size * 0.25f, y + size * 0.02f, cx - size * 0.45f, y + size * 0.12f)
            lineTo(cx - size * 0.45f, y - size * 0.20f); quadTo(cx - size * 0.25f, y - size * 0.28f, cx, y - size * 0.14f); close()
        }
        val rPage = Path().apply {
            moveTo(cx, y + size * 0.16f); quadTo(cx + size * 0.25f, y + size * 0.02f, cx + size * 0.45f, y + size * 0.12f)
            lineTo(cx + size * 0.45f, y - size * 0.20f); quadTo(cx + size * 0.25f, y - size * 0.28f, cx, y - size * 0.14f); close()
        }
        canvas.drawPath(lPage, fill.apply { color = CREAM }); canvas.drawPath(lPage, stroke)
        canvas.drawPath(rPage, fill.apply { color = Color.WHITE }); canvas.drawPath(rPage, stroke)
    }

    private fun drawFriendlyRobotProp(canvas: Canvas, w: Float, baseY: Float, unit: Float, strokeW: Float, timeSec: Float, progress: Float) {
        val stroke = strokePaint(strokeW)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val rx = w * (0.34f + 0.32f * sin(timeSec * 0.9f))
        val bob = abs(sin(timeSec * 6f)) * unit * 0.02f
        val y = baseY - bob
        // Body
        val body = RectF(rx - unit * 0.11f, y - unit * 0.28f, rx + unit * 0.11f, y - unit * 0.06f)
        canvas.drawRoundRect(body, unit * 0.03f, unit * 0.03f, fill.apply { color = Color.parseColor("#CBD5E1") })
        canvas.drawRoundRect(body, unit * 0.03f, unit * 0.03f, stroke)
        // Chest LED screen
        val led = RectF(rx - unit * 0.07f, y - unit * 0.23f, rx + unit * 0.07f, y - unit * 0.13f)
        canvas.drawRoundRect(led, unit * 0.015f, unit * 0.015f, fill.apply { color = Color.parseColor("#0EA5E9") })
        // Head
        val head = RectF(rx - unit * 0.085f, y - unit * 0.42f, rx + unit * 0.085f, y - unit * 0.29f)
        canvas.drawRoundRect(head, unit * 0.028f, unit * 0.028f, fill.apply { color = Color.parseColor("#E2E8F0") })
        canvas.drawRoundRect(head, unit * 0.028f, unit * 0.028f, stroke)
        canvas.drawCircle(rx - unit * 0.035f, y - unit * 0.355f, unit * 0.018f, fill.apply { color = Color.parseColor("#22D3EE") })
        canvas.drawCircle(rx + unit * 0.035f, y - unit * 0.355f, unit * 0.018f, fill)
        // Antenna
        canvas.drawLine(rx, y - unit * 0.42f, rx, y - unit * 0.48f, stroke)
        canvas.drawCircle(rx, y - unit * 0.49f, unit * 0.018f, fill.apply { color = GOLD })
    }

    private fun drawFireworksBurst(canvas: Canvas, w: Float, cy: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val colors = intArrayOf(GOLD, Color.parseColor("#F43F5E"), Color.parseColor("#38BDF8"), Color.parseColor("#22C55E"))
        listOf(0.24f, 0.50f, 0.76f).forEachIndexed { b, fx ->
            val phase = (timeSec * 0.85f + b * 0.33f) % 1f
            val r = unit * (0.04f + phase * 0.16f)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors[b % colors.size]
                alpha = ((1f - phase) * 255).toInt().coerceIn(0, 255)
                strokeWidth = strokeW * 0.9f; strokeCap = Paint.Cap.ROUND
            }
            val cx = w * fx; val by = cy - (if (b == 1) unit * 0.09f else 0f)
            for (k in 0 until 10) {
                val a = (k * (PI * 2.0 / 10.0)).toFloat()
                canvas.drawLine(cx + cos(a) * r * 0.35f, by + sin(a) * r * 0.35f, cx + cos(a) * r, by + sin(a) * r, p)
            }
        }
    }

    // ONLY used when a chapter actually mentions railway / train / Taj Nagar!
    private fun drawAnimatedTrain(canvas: Canvas, w: Float, railY: Float, scale: Float, strokeW: Float, timeSec: Float, progress: Float) {
        val stroke = strokePaint(strokeW * 0.9f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawRect(0f, railY - scale * 0.015f, w, railY + scale * 0.015f, fill.apply { color = Color.parseColor("#334155") })
        val trainLen = scale * 0.82f
        val headX = (-trainLen * 0.85f) + (w + scale * 1.15f) * ((progress * 0.9f + 0.15f) % 1f)
        val baseY = railY - scale * 0.03f - abs(sin(timeSec * 14f)) * scale * 0.008f
        for (c in 1..2) {
            val left = headX - scale * (0.28f + c * 0.27f)
            val r = RectF(left, baseY - scale * 0.19f, left + scale * 0.24f, baseY)
            canvas.drawRoundRect(r, scale * 0.02f, scale * 0.02f, fill.apply { color = if (c == 1) Color.parseColor("#2563EB") else Color.parseColor("#0D9488") })
            canvas.drawRoundRect(r, scale * 0.02f, scale * 0.02f, stroke)
        }
        val eng = RectF(headX - scale * 0.25f, baseY - scale * 0.22f, headX + scale * 0.04f, baseY)
        canvas.drawRoundRect(eng, scale * 0.025f, scale * 0.025f, fill.apply { color = Color.parseColor("#DC2626") })
        canvas.drawRoundRect(eng, scale * 0.025f, scale * 0.025f, stroke)
        canvas.drawRect(eng.left, baseY - scale * 0.09f, eng.right, baseY - scale * 0.05f, fill.apply { color = GOLD })
    }

    // --- ATMOSPHERE HELPERS ---

    private fun drawNightSkyDetails(canvas: Canvas, w: Float, h: Float, unit: Float, timeSec: Float) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        for (i in 0 until 32) {
            val sx = ((i * 73.7f) % 94f + 3f) / 100f * w
            val sy = ((i * 41.3f) % 58f + 3f) / 100f * h
            starPaint.alpha = ((0.45f + 0.55f * abs(sin(timeSec * 2.1f + i * 1.3f))) * 235).toInt()
            canvas.drawCircle(sx, sy, unit * (0.004f + (i % 3) * 0.0026f), starPaint)
        }
        val mx = w * 0.82f; val my = h * 0.14f; val mr = unit * 0.09f
        canvas.drawCircle(mx, my, mr * 2.3f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(mx, my, mr * 2.3f, Color.argb(120, 254, 249, 195), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(mx, my, mr, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF08A") })
        canvas.drawCircle(mx - mr * 0.34f, my - mr * 0.16f, mr * 0.82f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#252360") })
    }

    private fun drawSunWithHalo(canvas: Canvas, x: Float, y: Float, r: Float) {
        canvas.drawCircle(x, y, r * 2.3f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(x, y, r * 2.3f, Color.argb(160, 254, 240, 138), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(x, y, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF08A") })
    }

    private fun drawSoftCloud(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 255, 251, 235) }
        canvas.drawCircle(cx, cy, size * 0.24f, fill)
        canvas.drawCircle(cx - size * 0.20f, cy + size * 0.06f, size * 0.18f, fill)
        canvas.drawCircle(cx + size * 0.22f, cy + size * 0.05f, size * 0.19f, fill)
    }

    private fun drawSubtleGridOverlay(canvas: Canvas, w: Float, h: Float, unit: Float, world: SceneWorldTheme, timeSec: Float) {
        val step = unit * 0.13f
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (world == SceneWorldTheme.ROBOTICS_CYBER_LAB) Color.argb(42, 34, 211, 238) else Color.argb(36, 255, 255, 255)
            strokeWidth = 1.5f
        }
        val offset = (timeSec * unit * 0.015f) % step
        var x = -offset
        while (x < w + step) { canvas.drawLine(x, 0f, x, h * 0.72f, p); x += step }
        var y = 0f
        while (y < h * 0.72f) { canvas.drawLine(0f, y, w, y, p); y += step }
    }

    private fun drawFloatingBubbles(canvas: Canvas, w: Float, h: Float, unit: Float, timeSec: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.STROKE; strokeWidth = 2.5f }
        for (i in 0 until 10) {
            val bx = ((i * 29.7f + 8f) % 90f) / 100f * w
            val by = h * 0.70f - ((timeSec * (0.08f + (i % 3) * 0.03f) + i * 0.2f) % 0.65f) * h
            p.alpha = 110 + (i % 3) * 35
            canvas.drawCircle(bx, by, unit * (0.016f + (i % 3) * 0.008f), p)
        }
    }

    private fun drawFloatingLeavesAndSpores(canvas: Canvas, w: Float, h: Float, unit: Float, timeSec: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(150, 190, 242, 100) }
        for (i in 0 until 10) {
            val lx = ((i * 33f + sin(timeSec * 1.4f + i) * 6f) % 92f + 4f) / 100f * w
            val ly = ((timeSec * 0.06f + i * 0.14f) % 0.68f) * h
            canvas.drawOval(lx - unit * 0.015f, ly - unit * 0.008f, lx + unit * 0.015f, ly + unit * 0.008f, p)
        }
    }

    private fun drawFloatingWarmMotes(canvas: Canvas, w: Float, h: Float, unit: Float, timeSec: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF08A") }
        for (i in 0 until 14) {
            val mx = ((i * 41.3f + sin(timeSec + i) * 5f) % 92f + 4f) / 100f * w
            val my = ((i * 23.7f + timeSec * 12f) % 68f) / 100f * h
            p.alpha = (80 + 110 * abs(sin(timeSec * 2f + i))).toInt()
            canvas.drawCircle(mx, my, unit * 0.008f, p)
        }
    }

    private fun strokePaint(width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = INK
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
}
