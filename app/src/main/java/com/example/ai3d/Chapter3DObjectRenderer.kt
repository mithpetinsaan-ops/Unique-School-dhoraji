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
import com.example.data.model.Scene3DConcept
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float)

data class ProjPoint(val sx: Float, val sy: Float, val depth: Float, val scale: Float)

object Projection3D {
    fun project(
        p: Vec3,
        yawRad: Float,
        pitchRad: Float,
        centerX: Float,
        centerY: Float,
        focalLength: Float,
        cameraDist: Float = 420f
    ): ProjPoint {
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val x1 = p.x * cosY + p.z * sinY
        val z1 = -p.x * sinY + p.z * cosY

        val cosP = cos(pitchRad)
        val sinP = sin(pitchRad)
        val y2 = p.y * cosP - z1 * sinP
        val z2 = p.y * sinP + z1 * cosP

        val denom = max(60f, cameraDist + z2)
        val scale = focalLength / denom
        return ProjPoint(
            sx = centerX + x1 * scale,
            sy = centerY + y2 * scale,
            depth = z2,
            scale = scale
        )
    }
}

/**
 * Renders 13 distinct, chapter-matched educational 3D objects using perspective projection,
 * painter's depth sorting, diffuse face shading, and Gujarati educational labels.
 */
object Chapter3DObjectRenderer {

    private data class DepthFace(
        val depth: Float,
        val draw: (Canvas) -> Unit
    )

    fun drawConcept(
        canvas: Canvas,
        concept: Scene3DConcept,
        centerX: Float,
        centerY: Float,
        unitSize: Float,
        timeSec: Float,
        orbitYawOffset: Float = 0f,
        orbitPitchOffset: Float = 0f
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = unitSize * 0.13f
            color = Color.WHITE
        }

        // Illuminated 3D hologram/lab pedestal base under every concept
        drawPedestal(canvas, centerX, centerY + unitSize * 0.92f, unitSize, timeSec, paint)

        val yaw = timeSec * 0.85f + orbitYawOffset
        val pitch = 0.28f + orbitPitchOffset

        when (concept) {
            Scene3DConcept.ATOM -> drawAtom3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.CELL -> drawCell3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.HEART -> drawHeart3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.PLANT_PHOTOSYNTHESIS -> drawPlant3D(canvas, centerX, centerY, unitSize, timeSec, yaw, paint, labelPaint)
            Scene3DConcept.CIRCUIT_ELECTRICITY -> drawCircuit3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.OPTICS_PRISM -> drawPrism3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.PYTHAGORAS_MATH -> drawPythagoras3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.GEOMETRY_3D -> drawGeometrySolids3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.GRAPH_ALGEBRA -> drawGraph3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.EARTH_GLOBE -> drawEarth3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.MOUNTAIN_RIVER -> drawMountainRiver3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.HERITAGE_MONUMENT -> drawMonument3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
            Scene3DConcept.BOOK_STORY -> drawBookStory3D(canvas, centerX, centerY, unitSize, timeSec, yaw, pitch, paint, labelPaint)
        }
    }

    private fun drawPedestal(canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, p: Paint) {
        val pulse = 1f + 0.04f * sin(t * 3f)
        val rx = u * 0.85f * pulse
        val ry = u * 0.22f * pulse
        p.style = Paint.Style.FILL
        p.shader = RadialGradient(
            cx, cy, rx,
            intArrayOf(Color.argb(140, 56, 189, 248), Color.argb(30, 56, 189, 248), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(RectF(cx - rx * 1.2f, cy - ry * 1.3f, cx + rx * 1.2f, cy + ry * 1.3f), p)
        p.shader = null

        p.color = Color.argb(170, 30, 58, 138)
        canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.5f
        p.color = Color.rgb(125, 211, 252)
        canvas.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), p)
        p.style = Paint.Style.FILL
    }

    private fun drawShadedSphere(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        lightColor: Int,
        darkColor: Int,
        paint: Paint
    ) {
        if (radius <= 0.5f) return
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(
            cx - radius * 0.32f,
            cy - radius * 0.32f,
            radius * 1.35f,
            intArrayOf(Color.WHITE, lightColor, darkColor),
            floatArrayOf(0f, 0.35f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius, paint)
        paint.shader = null
    }

    private fun drawAtom3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val focal = u * 3.1f
        val drawables = mutableListOf<DepthFace>()

        // Nucleus protons & neutrons
        val nucOffsets = listOf(
            Vec3(0f, 0f, 0f) to true,
            Vec3(12f, 8f, 6f) to false,
            Vec3(-11f, 7f, -7f) to true,
            Vec3(7f, -10f, -6f) to false,
            Vec3(-8f, -9f, 9f) to true,
            Vec3(0f, 11f, -9f) to false
        )
        nucOffsets.forEach { (off, isProton) ->
            val v = Vec3(off.x * (u / 95f), off.y * (u / 95f), off.z * (u / 95f))
            val pr = Projection3D.project(v, yaw, pitch, cx, cy, focal, u * 3.2f)
            drawables.add(DepthFace(pr.depth) {
                drawShadedSphere(
                    it, pr.sx, pr.sy, u * 0.12f * pr.scale,
                    if (isProton) Color.rgb(248, 113, 113) else Color.rgb(96, 165, 250),
                    if (isProton) Color.rgb(153, 27, 27) else Color.rgb(30, 58, 138),
                    p
                )
            })
        }

        // 3 tilted 3D electron orbits + orbiting electrons
        val ringTilts = listOf(0.45f, -0.55f, 1.15f)
        ringTilts.forEachIndexed { rIdx, tilt ->
            val orbitR = u * 0.72f
            val path = Path()
            var avgZ = 0f
            val steps = 36
            for (s in 0..steps) {
                val a = (s.toFloat() / steps) * (2f * PI.toFloat())
                val ox = orbitR * cos(a)
                val oy = orbitR * sin(a) * cos(tilt)
                val oz = orbitR * sin(a) * sin(tilt)
                val pr = Projection3D.project(Vec3(ox, oy, oz), yaw * 0.5f, pitch, cx, cy, focal, u * 3.2f)
                avgZ += pr.depth
                if (s == 0) path.moveTo(pr.sx, pr.sy) else path.lineTo(pr.sx, pr.sy)
            }
            path.close()
            drawables.add(DepthFace(avgZ / steps + 5f) {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 2.5f
                p.color = Color.argb(175, 56, 189, 248)
                it.drawPath(path, p)
                p.style = Paint.Style.FILL
            })

            // Electron particle
            val eAngle = t * (2.6f + rIdx * 0.5f) + rIdx * 2.1f
            val ex = orbitR * cos(eAngle)
            val ey = orbitR * sin(eAngle) * cos(tilt)
            val ez = orbitR * sin(eAngle) * sin(tilt)
            val eProj = Projection3D.project(Vec3(ex, ey, ez), yaw * 0.5f, pitch, cx, cy, focal, u * 3.2f)
            drawables.add(DepthFace(eProj.depth) {
                drawShadedSphere(
                    it, eProj.sx, eProj.sy, u * 0.085f * eProj.scale,
                    Color.rgb(250, 204, 21), Color.rgb(202, 138, 4), p
                )
            })
        }

        drawables.sortedByDescending { it.depth }.forEach { it.draw(canvas) }
        canvas.drawText("પ્રોટોન (+) • ન્યુટ્રોન • ઈલેક્ટ્રોન (-)", cx, cy + u * 1.15f, lp)
    }

    private fun drawCell3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val focal = u * 3.2f
        val r = u * 0.68f
        // Translucent outer 3D cell wall & membrane
        p.style = Paint.Style.FILL
        p.shader = RadialGradient(
            cx - r * 0.25f, cy - r * 0.25f, r * 1.3f,
            intArrayOf(Color.argb(170, 167, 243, 208), Color.argb(200, 16, 185, 129), Color.argb(230, 6, 95, 70)),
            floatArrayOf(0f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = Color.rgb(110, 231, 183)
        canvas.drawCircle(cx, cy, r, p)

        // Orbiting 3D organelles inside cell
        val parts = listOf(
            Triple(Vec3(0f, 0f, 0f), u * 0.22f, Color.rgb(139, 92, 246) to Color.rgb(76, 29, 149)), // Nucleus
            Triple(Vec3(u * 0.35f, -u * 0.15f, u * 0.18f), u * 0.10f, Color.rgb(251, 146, 60) to Color.rgb(154, 52, 18)), // Mitochondria
            Triple(Vec3(-u * 0.32f, u * 0.20f, -u * 0.18f), u * 0.11f, Color.rgb(52, 211, 153) to Color.rgb(6, 78, 59)),
            Triple(Vec3(u * 0.12f, u * 0.34f, u * 0.24f), u * 0.08f, Color.rgb(96, 165, 250) to Color.rgb(30, 58, 138))
        )
        parts.map { (pos, rad, cols) ->
            val pr = Projection3D.project(pos, yaw, pitch, cx, cy, focal, u * 3.3f)
            DepthFace(pr.depth) {
                drawShadedSphere(it, pr.sx, pr.sy, rad * pr.scale, cols.first, cols.second, p)
            }
        }.sortedByDescending { it.depth }.forEach { it.draw(canvas) }

        canvas.drawText("કોષરસપટલ • કોષકેન્દ્ર • કણાભસૂત્ર", cx, cy + u * 1.15f, lp)
    }

    private fun drawHeart3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val beat = 1f + 0.09f * max(0f, sin(t * 4.2f))
        val hr = u * 0.56f * beat
        // 3D Aorta & pulmonary vessels at top
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = u * 0.14f
        p.color = Color.rgb(220, 38, 38)
        canvas.drawLine(cx - hr * 0.18f, cy - hr * 0.5f, cx - hr * 0.18f, cy - hr * 1.05f, p)
        p.color = Color.rgb(37, 99, 235)
        canvas.drawLine(cx + hr * 0.22f, cy - hr * 0.45f, cx + hr * 0.30f, cy - hr * 0.98f, p)

        // Heart chambers 3D path
        val path = Path().apply {
            moveTo(cx, cy + hr * 0.92f)
            cubicTo(cx - hr * 1.25f, cy + hr * 0.15f, cx - hr * 1.1f, cy - hr * 0.95f, cx, cy - hr * 0.35f)
            cubicTo(cx + hr * 1.1f, cy - hr * 0.95f, cx + hr * 1.25f, cy + hr * 0.15f, cx, cy + hr * 0.92f)
            close()
        }
        p.style = Paint.Style.FILL
        p.shader = RadialGradient(
            cx - hr * 0.25f, cy - hr * 0.2f, hr * 1.35f,
            intArrayOf(Color.rgb(252, 165, 165), Color.rgb(220, 38, 38), Color.rgb(127, 29, 29)),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        // Animated O2 (red) & CO2 (blue) blood flow dots
        for (i in 0..3) {
            val phase = ((t * 1.1f + i * 0.25f) % 1f)
            val bx = cx - hr * 0.22f
            val by = cy - hr * 0.3f - phase * hr * 0.7f
            drawShadedSphere(canvas, bx, by, u * 0.055f, Color.rgb(254, 202, 202), Color.rgb(220, 38, 38), p)
        }
        canvas.drawText("માનવ હૃદય (૪ ખંડો) • O₂ અને રુધિર પ્રવાહ", cx, cy + u * 1.15f, lp)
    }

    private fun drawPlant3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, p: Paint, lp: Paint
    ) {
        // Shining 3D Sun top-right emitting photon rays
        val sunX = cx + u * 0.58f
        val sunY = cy - u * 0.58f
        drawShadedSphere(canvas, sunX, sunY, u * 0.20f, Color.rgb(254, 240, 138), Color.rgb(234, 179, 8), p)

        // Sunlight photon beams toward leaf
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.5f
        p.color = Color.argb(190, 253, 224, 71)
        val rayOffset = (t * 40f) % 24f
        canvas.drawLine(sunX - u * 0.1f, sunY + u * 0.15f, cx + u * 0.15f, cy - u * 0.1f, p)
        drawShadedSphere(canvas, sunX - rayOffset * 1.1f, sunY + rayOffset * 0.9f, u * 0.045f, Color.WHITE, Color.YELLOW, p)

        // 3D Stem
        p.style = Paint.Style.STROKE
        p.strokeWidth = u * 0.11f
        p.strokeCap = Paint.Cap.ROUND
        p.color = Color.rgb(22, 163, 74)
        canvas.drawLine(cx, cy + u * 0.72f, cx, cy - u * 0.35f, p)

        // Swaying 3D Leaves
        val sway = sin(t * 2f) * u * 0.06f
        p.style = Paint.Style.FILL
        listOf(-1f to 0.15f, 1f to -0.05f, -0.8f to -0.28f).forEach { (dir, yOff) ->
            val lx = cx + dir * u * 0.38f + sway
            val ly = cy + u * yOff
            val leafPath = Path().apply {
                moveTo(cx, cy + u * (yOff + 0.08f))
                quadTo(cx + dir * u * 0.24f, ly - u * 0.22f, lx, ly)
                quadTo(cx + dir * u * 0.22f, ly + u * 0.20f, cx, cy + u * (yOff + 0.08f))
                close()
            }
            p.shader = LinearGradient(cx, ly - u * 0.2f, lx, ly + u * 0.2f, Color.rgb(74, 222, 128), Color.rgb(21, 128, 61), Shader.TileMode.CLAMP)
            canvas.drawPath(leafPath, p)
            p.shader = null
        }

        // Rising O2 bubbles
        for (i in 0..2) {
            val rise = ((t * 0.55f + i * 0.33f) % 1f)
            drawShadedSphere(
                canvas,
                cx - u * 0.35f + i * u * 0.25f,
                cy - rise * u * 0.65f,
                u * 0.055f,
                Color.rgb(186, 230, 253),
                Color.rgb(14, 165, 233),
                p
            )
        }
        canvas.drawText("સૂર્યપ્રકાશ + CO₂ + H₂O → ગ્લુકોઝ + O₂", cx, cy + u * 1.15f, lp)
    }

    private fun drawCircuit3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val focal = u * 3.2f
        val hw = u * 0.65f
        val hh = u * 0.38f
        val corners = listOf(
            Vec3(-hw, -hh, 0f),
            Vec3(hw, -hh, 0f),
            Vec3(hw, hh, 0f),
            Vec3(-hw, hh, 0f)
        ).map { Projection3D.project(it, sin(yaw) * 0.45f, pitch, cx, cy, focal, u * 3.2f) }

        // 3D Wire loop
        p.style = Paint.Style.STROKE
        p.strokeWidth = u * 0.06f
        p.color = Color.rgb(251, 191, 36)
        val wirePath = Path().apply {
            moveTo(corners[0].sx, corners[0].sy)
            lineTo(corners[1].sx, corners[1].sy)
            lineTo(corners[2].sx, corners[2].sy)
            lineTo(corners[3].sx, corners[3].sy)
            close()
        }
        canvas.drawPath(wirePath, p)

        // Glowing 3D Bulb at top center
        val bulbTop = Projection3D.project(Vec3(0f, -hh, 0f), sin(yaw) * 0.45f, pitch, cx, cy, focal, u * 3.2f)
        val glowPulse = 0.85f + 0.15f * sin(t * 5f)
        p.style = Paint.Style.FILL
        p.shader = RadialGradient(
            bulbTop.sx, bulbTop.sy, u * 0.36f * glowPulse,
            intArrayOf(Color.argb(230, 254, 240, 138), Color.argb(120, 250, 204, 21), Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(bulbTop.sx, bulbTop.sy, u * 0.36f * glowPulse, p)
        p.shader = null
        drawShadedSphere(canvas, bulbTop.sx, bulbTop.sy, u * 0.16f, Color.WHITE, Color.rgb(234, 179, 8), p)

        // Battery block at bottom
        val bat = Projection3D.project(Vec3(0f, hh, 0f), sin(yaw) * 0.45f, pitch, cx, cy, focal, u * 3.2f)
        p.color = Color.rgb(37, 99, 235)
        canvas.drawRoundRect(RectF(bat.sx - u * 0.22f, bat.sy - u * 0.10f, bat.sx, bat.sy + u * 0.10f), 8f, 8f, p)
        p.color = Color.rgb(220, 38, 38)
        canvas.drawRoundRect(RectF(bat.sx, bat.sy - u * 0.10f, bat.sx + u * 0.22f, bat.sy + u * 0.10f), 8f, 8f, p)

        // Flowing charge electrons around the 3D circuit
        for (i in 0..5) {
            val frac = (t * 0.45f + i / 6f) % 1f
            val idx = (frac * 4).toInt().coerceIn(0, 3)
            val nextIdx = (idx + 1) % 4
            val local = (frac * 4) - idx
            val ex = corners[idx].sx + (corners[nextIdx].sx - corners[idx].sx) * local
            val ey = corners[idx].sy + (corners[nextIdx].sy - corners[idx].sy) * local
            drawShadedSphere(canvas, ex, ey, u * 0.055f, Color.rgb(125, 211, 252), Color.rgb(2, 132, 199), p)
        }
        canvas.drawText("V = I × R (ઓહ્મનો નિયમ & વિદ્યુત પ્રવાહ)", cx, cy + u * 1.15f, lp)
    }

    private fun drawPrism3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val focal = u * 3.2f
        val prismYaw = sin(t * 0.6f) * 0.35f
        val h = u * 0.55f
        val d = u * 0.30f
        val verts = listOf(
            Vec3(0f, -h, d), Vec3(-h * 0.85f, h * 0.6f, d), Vec3(h * 0.85f, h * 0.6f, d),
            Vec3(0f, -h, -d), Vec3(-h * 0.85f, h * 0.6f, -d), Vec3(h * 0.85f, h * 0.6f, -d)
        ).map { Projection3D.project(it, prismYaw, pitch, cx, cy, focal, u * 3.2f) }

        // Incoming white light beam
        p.style = Paint.Style.STROKE
        p.strokeWidth = u * 0.06f
        p.color = Color.WHITE
        canvas.drawLine(cx - u * 0.95f, cy + u * 0.08f, cx - u * 0.25f, cy - u * 0.05f, p)

        // 7 Rainbow refracted rays (VIBGYOR)
        val rainbow = listOf(
            Color.rgb(239, 68, 68),
            Color.rgb(249, 115, 22),
            Color.rgb(234, 179, 8),
            Color.rgb(34, 197, 94),
            Color.rgb(59, 130, 246),
            Color.rgb(99, 102, 241),
            Color.rgb(168, 85, 247)
        )
        rainbow.forEachIndexed { idx, col ->
            p.color = col
            p.strokeWidth = u * 0.032f
            val dy = (idx - 3) * u * 0.085f
            canvas.drawLine(cx + u * 0.20f, cy - u * 0.02f, cx + u * 0.95f, cy + u * 0.16f + dy, p)
        }

        // Translucent 3D glass prism faces
        p.style = Paint.Style.FILL
        p.color = Color.argb(120, 186, 230, 253)
        val front = Path().apply {
            moveTo(verts[0].sx, verts[0].sy)
            lineTo(verts[1].sx, verts[1].sy)
            lineTo(verts[2].sx, verts[2].sy)
            close()
        }
        canvas.drawPath(front, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = Color.rgb(224, 242, 254)
        canvas.drawPath(front, p)
        canvas.drawLine(verts[0].sx, verts[0].sy, verts[3].sx, verts[3].sy, p)
        canvas.drawLine(verts[2].sx, verts[2].sy, verts[5].sx, verts[5].sy, p)
        canvas.drawLine(verts[3].sx, verts[3].sy, verts[5].sx, verts[5].sy, p)
        p.style = Paint.Style.FILL

        canvas.drawText("જાનીવાલીપીનારા • પ્રકાશનું વિભાજન (Prism)", cx, cy + u * 1.15f, lp)
    }

    private fun drawPythagoras3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val focal = u * 3.3f
        val yRot = sin(t * 0.7f) * 0.45f
        val a = u * 0.55f
        val b = u * 0.42f
        val tri = listOf(
            Vec3(-b * 0.5f, a * 0.5f, 0f),
            Vec3(b * 0.5f, a * 0.5f, 0f),
            Vec3(-b * 0.5f, -a * 0.5f, 0f)
        ).map { Projection3D.project(it, yRot, pitch, cx, cy, focal, u * 3.3f) }

        // Extruded shaded triangle
        p.style = Paint.Style.FILL
        p.color = Color.argb(220, 56, 189, 248)
        val path = Path().apply {
            moveTo(tri[0].sx, tri[0].sy)
            lineTo(tri[1].sx, tri[1].sy)
            lineTo(tri[2].sx, tri[2].sy)
            close()
        }
        canvas.drawPath(path, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3.5f
        p.color = Color.WHITE
        canvas.drawPath(path, p)

        // Proof Square a^2 (left) and b^2 (bottom)
        p.style = Paint.Style.FILL
        p.color = Color.argb(170, 250, 204, 21)
        canvas.drawRect(tri[2].sx - a * 0.6f, tri[2].sy, tri[0].sx, tri[0].sy, p)
        p.color = Color.argb(170, 74, 222, 128)
        canvas.drawRect(tri[0].sx, tri[0].sy, tri[1].sx, tri[1].sy + b * 0.6f, p)

        p.style = Paint.Style.FILL
        canvas.drawText("પાયથાગોરસ પ્રમેય: AC² = AB² + BC²", cx, cy + u * 1.15f, lp)
    }

    private fun drawGeometrySolids3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        // Rotating 3D shaded Cube with full painter's algorithm depth sorting!
        val focal = u * 3.2f
        val s = u * 0.42f
        val v = arrayOf(
            Vec3(-s, -s, -s), Vec3(s, -s, -s), Vec3(s, s, -s), Vec3(-s, s, -s),
            Vec3(-s, -s, s), Vec3(s, -s, s), Vec3(s, s, s), Vec3(-s, s, s)
        ).map { Projection3D.project(it, yaw, pitch + 0.15f * sin(t), cx, cy, focal, u * 3.2f) }

        val faces = listOf(
            intArrayOf(0, 1, 2, 3) to Color.rgb(59, 130, 246),
            intArrayOf(4, 5, 6, 7) to Color.rgb(96, 165, 250),
            intArrayOf(0, 1, 5, 4) to Color.rgb(147, 197, 253),
            intArrayOf(2, 3, 7, 6) to Color.rgb(30, 64, 175),
            intArrayOf(0, 3, 7, 4) to Color.rgb(37, 99, 235),
            intArrayOf(1, 2, 6, 5) to Color.rgb(125, 211, 252)
        )

        faces.map { (idx, col) ->
            val avgDepth = idx.sumOf { v[it].depth.toDouble() }.toFloat() / 4f
            DepthFace(avgDepth) {
                val poly = Path().apply {
                    moveTo(v[idx[0]].sx, v[idx[0]].sy)
                    lineTo(v[idx[1]].sx, v[idx[1]].sy)
                    lineTo(v[idx[2]].sx, v[idx[2]].sy)
                    lineTo(v[idx[3]].sx, v[idx[3]].sy)
                    close()
                }
                p.style = Paint.Style.FILL
                p.color = col
                it.drawPath(poly, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 2.5f
                p.color = Color.WHITE
                it.drawPath(poly, p)
            }
        }.sortedByDescending { it.depth }.forEach { it.draw(canvas) }
        p.style = Paint.Style.FILL

        canvas.drawText("૩D સમઘન, ઘનફળ (a³) & પૃષ્ઠફળ (6a²)", cx, cy + u * 1.15f, lp)
    }

    private fun drawGraph3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val focal = u * 3.2f
        val yRot = sin(t * 0.6f) * 0.4f
        val ax = u * 0.72f
        val origin = Projection3D.project(Vec3(0f, u * 0.25f, 0f), yRot, pitch, cx, cy, focal, u * 3.2f)
        val xEnd = Projection3D.project(Vec3(ax, u * 0.25f, 0f), yRot, pitch, cx, cy, focal, u * 3.2f)
        val xNeg = Projection3D.project(Vec3(-ax, u * 0.25f, 0f), yRot, pitch, cx, cy, focal, u * 3.2f)
        val yTop = Projection3D.project(Vec3(0f, -ax * 0.85f, 0f), yRot, pitch, cx, cy, focal, u * 3.2f)

        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = Color.rgb(148, 163, 184)
        canvas.drawLine(xNeg.sx, xNeg.sy, xEnd.sx, xEnd.sy, p)
        canvas.drawLine(origin.sx, origin.sy + u * 0.25f, yTop.sx, yTop.sy, p)

        // Plotted 3D Parabola curve y = a x^2
        val curve = Path()
        val steps = 28
        for (i in 0..steps) {
            val nx = -1f + 2f * (i.toFloat() / steps)
            val px = nx * ax * 0.75f
            val py = u * 0.25f - (nx * nx) * ax * 0.85f
            val pr = Projection3D.project(Vec3(px, py, 0f), yRot, pitch, cx, cy, focal, u * 3.2f)
            if (i == 0) curve.moveTo(pr.sx, pr.sy) else curve.lineTo(pr.sx, pr.sy)
        }
        p.strokeWidth = 5f
        p.color = Color.rgb(250, 204, 21)
        canvas.drawPath(curve, p)

        // Glowing root point moving along parabola
        val animX = sin(t * 1.8f)
        val pt = Projection3D.project(
            Vec3(animX * ax * 0.75f, u * 0.25f - (animX * animX) * ax * 0.85f, 0f),
            yRot, pitch, cx, cy, focal, u * 3.2f
        )
        drawShadedSphere(canvas, pt.sx, pt.sy, u * 0.08f, Color.WHITE, Color.rgb(239, 68, 68), p)
        p.style = Paint.Style.FILL
        canvas.drawText("p(x) = ax² + bx + c • આલેખ અને શૂન્યો", cx, cy + u * 1.15f, lp)
    }

    private fun drawEarth3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val r = u * 0.60f
        drawShadedSphere(canvas, cx, cy, r, Color.rgb(56, 189, 248), Color.rgb(29, 78, 216), p)

        // Rotating 3D Latitude/Longitude meridian rings & continent patches
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        p.color = Color.argb(110, 224, 242, 254)
        for (m in 0..3) {
            val angle = yaw + m * (PI.toFloat() / 4f)
            val rx = max(4f, kotlin.math.abs(cos(angle)) * r)
            canvas.drawOval(RectF(cx - rx, cy - r, cx + rx, cy + r), p)
        }
        canvas.drawOval(RectF(cx - r, cy - r * 0.32f, cx + r, cy + r * 0.32f), p)

        // Green continent patch rotating across front face
        val contAngle = (yaw % (2f * PI.toFloat()))
        val contX = cx + sin(contAngle) * r * 0.55f
        if (cos(contAngle) > -0.2f) {
            p.style = Paint.Style.FILL
            p.color = Color.rgb(34, 197, 94)
            canvas.drawOval(RectF(contX - r * 0.25f, cy - r * 0.28f, contX + r * 0.28f, cy + r * 0.22f), p)
        }

        // Orbiting Moon
        val mx = cx + cos(t * 1.4f) * u * 0.88f
        val my = cy + sin(t * 1.4f) * u * 0.22f
        drawShadedSphere(canvas, mx, my, u * 0.11f, Color.rgb(241, 245, 249), Color.rgb(100, 116, 139), p)
        canvas.drawText("પૃથ્વી • અક્ષાંશ-રેખાંશ અને સૌરમંડળ", cx, cy + u * 1.15f, lp)
    }

    private fun drawMountainRiver3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        // 3D layered mountain peaks + snow caps
        val peakBack = Path().apply {
            moveTo(cx - u * 0.85f, cy + u * 0.55f)
            lineTo(cx - u * 0.22f, cy - u * 0.45f)
            lineTo(cx + u * 0.35f, cy + u * 0.55f)
            close()
        }
        p.style = Paint.Style.FILL
        p.color = Color.rgb(71, 85, 105)
        canvas.drawPath(peakBack, p)

        val peakFront = Path().apply {
            moveTo(cx - u * 0.15f, cy + u * 0.55f)
            lineTo(cx + u * 0.38f, cy - u * 0.58f)
            lineTo(cx + u * 0.88f, cy + u * 0.55f)
            close()
        }
        p.color = Color.rgb(51, 65, 85)
        canvas.drawPath(peakFront, p)

        // Snow cap
        val snow = Path().apply {
            moveTo(cx + u * 0.38f, cy - u * 0.58f)
            lineTo(cx + u * 0.22f, cy - u * 0.25f)
            lineTo(cx + u * 0.54f, cy - u * 0.25f)
            close()
        }
        p.color = Color.WHITE
        canvas.drawPath(snow, p)

        // Flowing 3D River
        p.style = Paint.Style.STROKE
        p.strokeWidth = u * 0.11f
        p.strokeCap = Paint.Cap.ROUND
        p.color = Color.rgb(56, 189, 248)
        val river = Path().apply {
            moveTo(cx + u * 0.18f, cy - u * 0.05f)
            cubicTo(cx - u * 0.25f, cy + u * 0.15f, cx + u * 0.28f, cy + u * 0.35f, cx - u * 0.45f, cy + u * 0.62f)
        }
        canvas.drawPath(river, p)

        // Falling raindrops (Water cycle)
        p.style = Paint.Style.FILL
        for (i in 0..3) {
            val dropY = cy - u * 0.65f + ((t * u * 0.8f + i * u * 0.22f) % (u * 0.65f))
            drawShadedSphere(canvas, cx - u * 0.48f + i * u * 0.22f, dropY, u * 0.038f, Color.WHITE, Color.rgb(56, 189, 248), p)
        }
        canvas.drawText("પર્વત • નદી પ્રવાહ અને જળચક્ર", cx, cy + u * 1.15f, lp)
    }

    private fun drawMonument3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        // 3D Heritage Stepped Base + Pillars + Dome + Rotating Ashoka Chakra
        p.style = Paint.Style.FILL
        p.color = Color.rgb(217, 119, 6)
        canvas.drawRoundRect(RectF(cx - u * 0.68f, cy + u * 0.42f, cx + u * 0.68f, cy + u * 0.62f), 8f, 8f, p)
        p.color = Color.rgb(245, 158, 11)
        canvas.drawRoundRect(RectF(cx - u * 0.52f, cy + u * 0.25f, cx + u * 0.52f, cy + u * 0.42f), 6f, 6f, p)

        // Pillars
        p.color = Color.rgb(253, 224, 71)
        listOf(-0.38f, -0.13f, 0.13f, 0.38f).forEach { px ->
            canvas.drawRect(cx + px * u - u * 0.05f, cy - u * 0.15f, cx + px * u + u * 0.05f, cy + u * 0.25f, p)
        }

        // Heritage Dome
        p.color = Color.rgb(217, 119, 6)
        canvas.drawArc(RectF(cx - u * 0.45f, cy - u * 0.62f, cx + u * 0.45f, cy + u * 0.08f), 180f, 180f, true, p)

        // Rotating Ashoka Chakra / Heritage Wheel at top center
        val wheelY = cy - u * 0.45f
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = Color.rgb(56, 189, 248)
        canvas.drawCircle(cx, wheelY, u * 0.15f, p)
        for (k in 0..7) {
            val a = t * 1.6f + k * (PI.toFloat() / 4f)
            canvas.drawLine(cx, wheelY, cx + cos(a) * u * 0.14f, wheelY + sin(a) * u * 0.14f, p)
        }
        p.style = Paint.Style.FILL
        canvas.drawText("ભારતનો સાંસ્કૃતિક અને ઐતિહાસિક વારસો", cx, cy + u * 1.15f, lp)
    }

    private fun drawBookStory3D(
        canvas: Canvas, cx: Float, cy: Float, u: Float, t: Float, yaw: Float, pitch: Float, p: Paint, lp: Paint
    ) {
        val bob = sin(t * 2.2f) * u * 0.05f
        val by = cy + bob
        // Open 3D Book cover & glowing pages
        p.style = Paint.Style.FILL
        p.color = Color.rgb(79, 70, 229)
        canvas.drawRoundRect(RectF(cx - u * 0.72f, by - u * 0.35f, cx + u * 0.72f, by + u * 0.46f), 14f, 14f, p)

        p.color = Color.rgb(248, 250, 252)
        val leftPage = Path().apply {
            moveTo(cx, by - u * 0.28f)
            lineTo(cx - u * 0.64f, by - u * 0.38f)
            lineTo(cx - u * 0.64f, by + u * 0.36f)
            lineTo(cx, by + u * 0.42f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(cx, by - u * 0.28f)
            lineTo(cx + u * 0.64f, by - u * 0.38f)
            lineTo(cx + u * 0.64f, by + u * 0.36f)
            lineTo(cx, by + u * 0.42f)
            close()
        }
        canvas.drawPath(leftPage, p)
        p.color = Color.rgb(241, 245, 249)
        canvas.drawPath(rightPage, p)

        // Turning center page flap
        val flapX = cos(t * 2.5f) * u * 0.56f
        p.color = Color.argb(210, 224, 231, 255)
        val flap = Path().apply {
            moveTo(cx, by - u * 0.28f)
            lineTo(cx + flapX, by - u * 0.44f)
            lineTo(cx + flapX, by + u * 0.32f)
            lineTo(cx, by + u * 0.42f)
            close()
        }
        canvas.drawPath(flap, p)

        // Floating Gujarati letters
        val charPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(67, 56, 202)
            textSize = u * 0.22f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ક", cx - u * 0.32f, by + u * 0.08f, charPaint)
        canvas.drawText("જ્ઞ", cx + u * 0.32f, by + u * 0.08f, charPaint)

        canvas.drawText("પાઠ્યપુસ્તક વાચન • વ્યાકરણ અને સાહિત્ય", cx, cy + u * 1.15f, lp)
    }
}
