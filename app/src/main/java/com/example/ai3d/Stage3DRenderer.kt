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
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.model.FilmCameraShot
import com.example.data.model.Lesson3DScene
import com.example.data.model.TeacherExpression
import com.example.data.model.TeacherGender
import com.example.data.model.TeacherGesture
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Cinematic 3D Film Studio Renderer.
 * Drives dynamic multi-shot camera dollies, volumetric spotlights, parallax classroom props,
 * articulated Boy & Girl 3D cartoon teachers, rotating 3D educational concepts,
 * opening title slates, cross-fade transitions, and crisp Gujarati HUD subtitles.
 */
object Stage3DRenderer {

    fun drawFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        standard: String,
        subjectName: String,
        scene: Lesson3DScene,
        teacherGender: TeacherGender,
        totalTimeSec: Float,
        sceneElapsedSec: Float,
        isSpeaking: Boolean,
        showSubtitles: Boolean,
        orbitYawOffset: Float = 0f,
        orbitPitchOffset: Float = 0f
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val shot = scene.resolvedCameraShot()
        val sceneDur = scene.durationSeconds.coerceAtLeast(4).toFloat()
        val shotProgress = (sceneElapsedSec / sceneDur).coerceIn(0f, 1f)
        val smoothProg = shotProgress * shotProgress * (3f - 2f * shotProgress)

        // Compute dynamic 3D cinema camera transform (zoom + focal pan)
        val camZoom: Float
        val camPivotX: Float
        val camPivotY: Float
        val extraOrbitYaw: Float
        when (shot) {
            FilmCameraShot.WIDE_ESTABLISHING -> {
                camZoom = 0.96f + 0.08f * smoothProg
                camPivotX = w * 0.50f
                camPivotY = h * 0.48f
                extraOrbitYaw = sin(totalTimeSec * 0.35f) * 0.12f
            }
            FilmCameraShot.CONCEPT_CLOSEUP -> {
                camZoom = 1.08f + 0.16f * sin(smoothProg * PI.toFloat() * 0.5f)
                camPivotX = w * 0.65f
                camPivotY = h * 0.43f
                extraOrbitYaw = 0.35f * smoothProg
            }
            FilmCameraShot.TEACHER_MEDIUM -> {
                camZoom = 1.06f + 0.14f * smoothProg
                camPivotX = w * 0.34f
                camPivotY = h * 0.47f
                extraOrbitYaw = -0.15f
            }
            FilmCameraShot.HERO_ORBIT -> {
                camZoom = 1.10f + 0.07f * sin(totalTimeSec * 1.1f)
                camPivotX = w * (0.52f + 0.08f * sin(totalTimeSec * 0.7f))
                camPivotY = h * 0.45f
                extraOrbitYaw = totalTimeSec * 0.35f
            }
            FilmCameraShot.FINALE_CELEBRATION -> {
                camZoom = 1.05f - 0.05f * smoothProg
                camPivotX = w * 0.50f
                camPivotY = h * 0.48f
                extraOrbitYaw = smoothProg * 0.5f
            }
            FilmCameraShot.AUTO -> {
                camZoom = 1.02f
                camPivotX = w * 0.50f
                camPivotY = h * 0.48f
                extraOrbitYaw = 0f
            }
        }

        // Fill base cinema backdrop before camera zoom so edges never expose empty canvas
        paint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(9, 14, 34), Color.rgb(22, 32, 70), Color.rgb(15, 23, 42)),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // --- WORLD SPACE (Camera Transform Active) ---
        canvas.save()
        canvas.translate(camPivotX, camPivotY)
        canvas.scale(camZoom, camZoom)
        canvas.translate(-camPivotX, -camPivotY)

        // 1. 3D Classroom Back Wall, Sunlit Window Glow & Ceiling Truss
        drawCinemaEnvironment(canvas, w, h, totalTimeSec, paint)

        // 2. Smartboard on Rear-Left Wall showing verified Gujarati syllabus bullet
        drawSmartBoard(canvas, w, h, standard, subjectName, scene, paint)

        // 3. Teacher Floor Position & Walk-In Path
        val walkProgress = min(1f, sceneElapsedSec / 1.05f)
        val easedWalk = walkProgress * walkProgress * (3f - 2f * walkProgress)
        val teacherStartOffset = if (scene.sceneIndex % 2 == 0) -w * 0.09f else w * 0.07f
        val teacherCx = w * 0.27f + teacherStartOffset * (1f - easedWalk)
        val teacherBaseY = h * 0.77f
        val teacherScale = min(w, h) * 0.48f

        // 4. 3D Educational Concept Model on Right Illuminated Stage Pedestal
        val objectCx = w * 0.71f
        val objectCy = h * 0.44f
        val objectUnit = min(w, h) * 0.30f

        // Volumetric Cinema Spotlights onto Teacher and 3D Object
        drawVolumetricSpotlight(canvas, teacherCx, 0f, teacherCx, teacherBaseY, teacherScale * 0.55f, Color.argb(38, 129, 140, 248), paint)
        drawVolumetricSpotlight(canvas, objectCx, 0f, objectCx, objectCy + objectUnit * 0.9f, objectUnit * 0.95f, Color.argb(52, 56, 189, 248), paint)

        Chapter3DObjectRenderer.drawConcept(
            canvas = canvas,
            concept = scene.resolvedConcept(),
            centerX = objectCx,
            centerY = objectCy,
            unitSize = objectUnit,
            timeSec = totalTimeSec,
            orbitYawOffset = orbitYawOffset + extraOrbitYaw,
            orbitPitchOffset = orbitPitchOffset
        )

        // 5. Full-Body Articulated 3D Cartoon Teacher (Boy or Girl)
        val activeGesture = if (sceneElapsedSec < 0.95f) TeacherGesture.WALKING else scene.resolvedGesture()
        draw3DCartoonTeacher(
            canvas = canvas,
            cx = teacherCx,
            footY = teacherBaseY,
            scale = teacherScale,
            gender = teacherGender,
            gesture = activeGesture,
            expression = scene.resolvedExpression(),
            timeSec = totalTimeSec,
            isSpeaking = isSpeaking,
            pointTargetX = objectCx,
            pointTargetY = objectCy,
            paint = paint
        )

        // 6. Floating 3D Dust Bokeh & Finale Celebration Confetti
        drawFloatingCinemaParticles(
            canvas = canvas,
            w = w,
            h = h,
            t = totalTimeSec,
            isFinale = shot == FilmCameraShot.FINALE_CELEBRATION,
            paint = paint
        )

        canvas.restore()
        // --- END WORLD SPACE ---

        // 7. Subtle Film Vignette & Top Scene HUD Badge
        drawFilmVignetteAndHud(canvas, w, h, scene, paint)

        // 8. Smooth Scene Cross-Dissolve Transition Curtain (subtle 0.25s fade on scene cut >= 1)
        if (scene.sceneIndex > 0 && sceneElapsedSec < 0.25f) {
            val alpha = ((1f - (sceneElapsedSec / 0.25f)) * 145f).toInt().coerceIn(0, 160)
            paint.color = Color.argb(alpha, 9, 14, 34)
            canvas.drawRect(0f, 0f, w, h, paint)
        }

        // 9. Compact Opening Title Pill during first 1.5s of Scene 0 (does not cover speaking teacher)
        if (scene.sceneIndex == 0 && sceneElapsedSec < 1.5f) {
            val fadeAlpha = when {
                sceneElapsedSec < 1.0f -> 1f
                else -> (1f - (sceneElapsedSec - 1.0f) / 0.5f).coerceIn(0f, 1f)
            }
            drawOpeningCinemaTitleSlate(
                canvas = canvas,
                w = w,
                h = h,
                standard = standard,
                subjectName = subjectName,
                chapterTitle = scene.boardBullet,
                teacherGender = teacherGender,
                alphaFactor = fadeAlpha,
                paint = paint
            )
        }

        // 10. Crisp Gujarati Film Subtitles at Bottom (always sharp outside zoom)
        if (showSubtitles && scene.subtitleGujarati.isNotBlank()) {
            drawGujaratiSubtitle(canvas, w, h, teacherGender, scene.subtitleGujarati, paint)
        }
    }

    private fun drawCinemaEnvironment(
        canvas: Canvas,
        w: Float,
        h: Float,
        timeSec: Float,
        paint: Paint
    ) {
        // Warm studio projection arch behind the classroom
        paint.shader = RadialGradient(
            w * 0.56f, h * 0.36f, max(w, h) * 0.65f,
            intArrayOf(Color.rgb(49, 46, 129), Color.rgb(30, 41, 82), Color.rgb(15, 23, 42)),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h * 0.74f, paint)
        paint.shader = null

        // Sunlit classroom studio window on far right wall
        val winRect = RectF(w * 0.87f, h * 0.08f, w * 0.97f, h * 0.42f)
        paint.shader = LinearGradient(
            winRect.left, winRect.top, winRect.right, winRect.bottom,
            Color.argb(95, 186, 230, 253), Color.argb(25, 56, 189, 248), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(winRect, 14f, 14f, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.argb(80, 148, 163, 184)
        canvas.drawRoundRect(winRect, 14f, 14f, paint)
        paint.style = Paint.Style.FILL

        // 3D Perspective Glossy Studio Floor
        val horizonY = h * 0.72f
        paint.shader = LinearGradient(
            0f, horizonY, 0f, h,
            intArrayOf(Color.rgb(30, 41, 59), Color.rgb(15, 23, 42)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, horizonY, w, h, paint)
        paint.shader = null

        // Perspective grid lines
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = Color.argb(65, 99, 102, 241)
        for (g in -6..6) {
            val topX = w * 0.5f + g * (w * 0.075f)
            val botX = w * 0.5f + g * (w * 0.21f)
            canvas.drawLine(topX, horizonY, botX, h, paint)
        }
        for (r in 0..3) {
            val rowY = horizonY + (h - horizonY) * ((r * r) / 14f)
            canvas.drawLine(0f, rowY, w, rowY, paint)
        }
        paint.style = Paint.Style.FILL

        // Subtle subtle animated starfield outside studio window
        paint.color = Color.argb(55, 224, 242, 254)
        for (i in 0..4) {
            val sx = winRect.left + winRect.width() * (0.2f + (i % 3) * 0.28f)
            val sy = winRect.top + winRect.height() * (0.2f + i * 0.15f) + sin(timeSec + i) * 2f
            canvas.drawCircle(sx, sy, 2.2f, paint)
        }
    }

    private fun drawVolumetricSpotlight(
        canvas: Canvas,
        topX: Float,
        topY: Float,
        baseX: Float,
        baseY: Float,
        spreadRadius: Float,
        tintColor: Int,
        paint: Paint
    ) {
        val beamPath = Path().apply {
            moveTo(topX - spreadRadius * 0.18f, topY)
            lineTo(topX + spreadRadius * 0.18f, topY)
            lineTo(baseX + spreadRadius, baseY)
            lineTo(baseX - spreadRadius, baseY)
            close()
        }
        paint.shader = LinearGradient(
            topX, topY, baseX, baseY,
            tintColor, Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawPath(beamPath, paint)
        paint.shader = null
    }

    private fun drawSmartBoard(
        canvas: Canvas,
        w: Float,
        h: Float,
        standard: String,
        subjectName: String,
        scene: Lesson3DScene,
        paint: Paint
    ) {
        val boardRect = RectF(w * 0.04f, h * 0.06f, w * 0.56f, h * 0.35f)
        // Drop shadow for 3D wall separation
        paint.color = Color.argb(110, 0, 0, 0)
        canvas.drawRoundRect(
            RectF(boardRect.left - 3f, boardRect.top + 3f, boardRect.right + 8f, boardRect.bottom + 10f),
            16f, 16f, paint
        )
        // Metallic brushed bezel
        paint.shader = LinearGradient(
            boardRect.left, boardRect.top, boardRect.right, boardRect.bottom,
            Color.rgb(100, 116, 139), Color.rgb(51, 65, 85), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(
            RectF(boardRect.left - 5f, boardRect.top - 5f, boardRect.right + 5f, boardRect.bottom + 5f),
            16f, 16f, paint
        )
        // Emerald interactive glass board
        paint.shader = LinearGradient(
            boardRect.left, boardRect.top, boardRect.right, boardRect.bottom,
            Color.rgb(6, 78, 59), Color.rgb(15, 23, 42), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(boardRect, 12f, 12f, paint)
        paint.shader = null

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(110, 231, 183)
            textSize = min(w, h) * 0.032f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText("$standard • $subjectName", boardRect.left + 14f, boardRect.top + 24f, headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = min(w, h) * 0.038f
            typeface = Typeface.DEFAULT_BOLD
        }
        val titleLayout = StaticLayout.Builder
            .obtain(scene.sceneTitle, 0, scene.sceneTitle.length, titlePaint, (boardRect.width() - 28f).toInt().coerceAtLeast(80))
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(boardRect.left + 14f, boardRect.top + 33f)
        titleLayout.draw(canvas)
        canvas.restore()

        val bulletPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(253, 224, 71)
            textSize = min(w, h) * 0.033f
            typeface = Typeface.DEFAULT_BOLD
        }
        val bulletText = "• ${scene.boardBullet}"
        val bulletLayout = StaticLayout.Builder
            .obtain(bulletText, 0, bulletText.length, bulletPaint, (boardRect.width() - 28f).toInt().coerceAtLeast(80))
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(boardRect.left + 14f, boardRect.top + 39f + titleLayout.height + 5f)
        bulletLayout.draw(canvas)
        canvas.restore()
    }

    private fun draw3DCartoonTeacher(
        canvas: Canvas,
        cx: Float,
        footY: Float,
        scale: Float,
        gender: TeacherGender,
        gesture: TeacherGesture,
        expression: TeacherExpression,
        timeSec: Float,
        isSpeaking: Boolean,
        pointTargetX: Float,
        pointTargetY: Float,
        paint: Paint
    ) {
        val isWalking = gesture == TeacherGesture.WALKING
        val walkCycle = if (isWalking) sin(timeSec * 9.5f) else 0f
        val breathe = sin(timeSec * 2.6f) * (scale * 0.013f)
        val bodyYOffset = if (isWalking) abs(walkCycle) * (-scale * 0.032f) else breathe
        val subtleBodyLean = if (gesture == TeacherGesture.POINTING) scale * 0.025f else sin(timeSec * 1.4f) * scale * 0.01f

        // 3D Floor Shadow
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(115, 0, 0, 0)
        canvas.drawOval(RectF(cx - scale * 0.24f, footY - scale * 0.045f, cx + scale * 0.24f, footY + scale * 0.055f), paint)

        val hipY = footY - scale * 0.34f + bodyYOffset
        val shoulderY = hipY - scale * 0.34f
        val shoulderCx = cx + subtleBodyLean
        val headY = shoulderY - scale * 0.21f
        val headCx = shoulderCx + subtleBodyLean * 0.35f

        // 1. Articulated 3D Legs (Thigh -> Knee -> Shin) & Polished Shoes
        val legSwing = walkCycle * scale * 0.095f
        val trouserColor = if (gender == TeacherGender.BOY) Color.rgb(30, 41, 59) else Color.rgb(49, 46, 129)
        val shoeColor = if (gender == TeacherGender.BOY) Color.rgb(120, 53, 15) else Color.rgb(190, 24, 93)

        val lKneeX = cx - scale * 0.075f - legSwing * 0.45f
        val lKneeY = (hipY + footY) * 0.5f - (if (isWalking) max(0f, -walkCycle) * scale * 0.03f else 0f)
        val lFootX = cx - scale * 0.08f - legSwing
        drawLimb3D(canvas, cx - scale * 0.065f, hipY, lKneeX, lKneeY, scale * 0.074f, trouserColor, paint)
        drawLimb3D(canvas, lKneeX, lKneeY, lFootX, footY - scale * 0.03f, scale * 0.064f, trouserColor, paint)

        val rKneeX = cx + scale * 0.075f + legSwing * 0.45f
        val rKneeY = (hipY + footY) * 0.5f - (if (isWalking) max(0f, walkCycle) * scale * 0.03f else 0f)
        val rFootX = cx + scale * 0.08f + legSwing
        drawLimb3D(canvas, cx + scale * 0.065f, hipY, rKneeX, rKneeY, scale * 0.074f, trouserColor, paint)
        drawLimb3D(canvas, rKneeX, rKneeY, rFootX, footY - scale * 0.03f, scale * 0.064f, trouserColor, paint)

        paint.color = shoeColor
        canvas.drawOval(RectF(lFootX - scale * 0.06f, footY - scale * 0.06f, lFootX + scale * 0.07f, footY + scale * 0.01f), paint)
        canvas.drawOval(RectF(rFootX - scale * 0.06f, footY - scale * 0.06f, rFootX + scale * 0.07f, footY + scale * 0.01f), paint)

        // 2. Left 2-Segment Articulated Arm
        val shirtLight = if (gender == TeacherGender.BOY) Color.rgb(56, 189, 248) else Color.rgb(244, 63, 94)
        val shirtDark = if (gender == TeacherGender.BOY) Color.rgb(29, 78, 216) else Color.rgb(159, 18, 57)
        val skinLight = Color.rgb(254, 215, 170)
        val skinDark = Color.rgb(234, 179, 140)

        val lShoulderX = shoulderCx - scale * 0.13f
        val lShoulderY = shoulderY + scale * 0.03f
        val leftElbowX = shoulderCx - scale * 0.21f
        val leftElbowY = shoulderY + scale * 0.15f
        val leftHandX = when (gesture) {
            TeacherGesture.GREETING -> shoulderCx - scale * 0.25f + sin(timeSec * 6.5f) * scale * 0.035f
            TeacherGesture.CELEBRATING -> shoulderCx - scale * 0.26f
            else -> shoulderCx - scale * 0.17f + sin(timeSec * 3.1f) * scale * 0.025f
        }
        val leftHandY = when (gesture) {
            TeacherGesture.GREETING -> shoulderY - scale * 0.14f + sin(timeSec * 7f) * scale * 0.04f
            TeacherGesture.CELEBRATING -> shoulderY - scale * 0.19f
            else -> hipY - scale * 0.02f + walkCycle * scale * 0.05f
        }
        drawLimb3D(canvas, lShoulderX, lShoulderY, leftElbowX, leftElbowY, scale * 0.055f, shirtDark, paint)
        drawLimb3D(canvas, leftElbowX, leftElbowY, leftHandX, leftHandY, scale * 0.048f, shirtDark, paint)
        drawShadedSphere(canvas, leftHandX, leftHandY, scale * 0.042f, skinLight, skinDark, paint)

        // 3. Neck & 3D Shaded Torso with Rim Highlight
        drawLimb3D(canvas, shoulderCx, shoulderY + scale * 0.02f, headCx, headY + scale * 0.12f, scale * 0.08f, skinDark, paint)
        val torsoRect = RectF(
            shoulderCx - scale * 0.145f,
            shoulderY,
            shoulderCx + scale * 0.145f,
            hipY + if (gender == TeacherGender.GIRL) scale * 0.11f else 0f
        )
        paint.shader = LinearGradient(torsoRect.left, torsoRect.top, torsoRect.right, torsoRect.bottom, shirtLight, shirtDark, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(torsoRect, scale * 0.085f, scale * 0.085f, paint)
        paint.shader = null

        // Subtle rim light contour on shoulders
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        paint.color = Color.argb(115, 255, 255, 255)
        canvas.drawArc(RectF(torsoRect.left + 2f, torsoRect.top + 2f, torsoRect.right - 2f, torsoRect.top + scale * 0.18f), 195f, 150f, false, paint)
        paint.style = Paint.Style.FILL

        if (gender == TeacherGender.BOY) {
            paint.color = Color.rgb(30, 58, 138)
            val tie = Path().apply {
                moveTo(shoulderCx - scale * 0.025f, shoulderY + scale * 0.02f)
                lineTo(shoulderCx + scale * 0.025f, shoulderY + scale * 0.02f)
                lineTo(shoulderCx + scale * 0.018f, shoulderY + scale * 0.22f)
                lineTo(shoulderCx, shoulderY + scale * 0.26f)
                lineTo(shoulderCx - scale * 0.018f, shoulderY + scale * 0.22f)
                close()
            }
            canvas.drawPath(tie, paint)
        } else {
            paint.color = Color.rgb(20, 184, 166)
            val sash = Path().apply {
                moveTo(shoulderCx - scale * 0.11f, shoulderY + scale * 0.01f)
                lineTo(shoulderCx - scale * 0.03f, shoulderY + scale * 0.01f)
                lineTo(shoulderCx + scale * 0.13f, hipY + scale * 0.07f)
                lineTo(shoulderCx + scale * 0.05f, hipY + scale * 0.09f)
                close()
            }
            canvas.drawPath(sash, paint)
        }

        // 4. Right 2-Segment Articulated Arm & Laser Pointer towards 3D Concept
        val rShoulderX = shoulderCx + scale * 0.13f
        val rShoulderY = shoulderY + scale * 0.03f
        val dirX = pointTargetX - rShoulderX
        val dirY = pointTargetY - rShoulderY
        val dist = max(1f, kotlin.math.hypot(dirX.toDouble(), dirY.toDouble()).toFloat())
        val rightHandX: Float
        val rightHandY: Float
        when (gesture) {
            TeacherGesture.POINTING, TeacherGesture.EXPLAINING -> {
                val reach = scale * 0.30f + sin(timeSec * 3.5f) * scale * 0.025f
                rightHandX = rShoulderX + (dirX / dist) * reach
                rightHandY = rShoulderY + (dirY / dist) * reach
            }
            TeacherGesture.CELEBRATING -> {
                rightHandX = shoulderCx + scale * 0.26f
                rightHandY = shoulderY - scale * 0.19f
            }
            else -> {
                rightHandX = shoulderCx + scale * 0.22f
                rightHandY = shoulderY + scale * 0.15f - walkCycle * scale * 0.06f
            }
        }
        val rightElbowX = (rShoulderX + rightHandX) * 0.5f + scale * 0.02f
        val rightElbowY = (rShoulderY + rightHandY) * 0.5f + scale * 0.045f
        drawLimb3D(canvas, rShoulderX, rShoulderY, rightElbowX, rightElbowY, scale * 0.055f, shirtLight, paint)
        drawLimb3D(canvas, rightElbowX, rightElbowY, rightHandX, rightHandY, scale * 0.048f, shirtLight, paint)
        drawShadedSphere(canvas, rightHandX, rightHandY, scale * 0.042f, skinLight, skinDark, paint)

        if (gesture == TeacherGesture.POINTING || gesture == TeacherGesture.EXPLAINING) {
            // Subtle glowing pointer cue from hand toward 3D hologram
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.5f
            paint.color = Color.argb(90, 125, 211, 252)
            canvas.drawLine(rightHandX, rightHandY, pointTargetX - dist * 0.18f, pointTargetY, paint)
            paint.style = Paint.Style.FILL
        }

        // 5. 3D Head, Hair Specular Highlight, Expressive Eyebrows, Smooth Eye Blinking & Rich Lip-Sync
        val headR = scale * 0.17f
        val speakingNod = if (isSpeaking) sin(timeSec * 4.8f) * 2.2f else 0f
        val headTilt = sin(timeSec * 1.9f) * 3.2f + speakingNod
        canvas.save()
        canvas.rotate(headTilt, headCx, headY)

        if (gender == TeacherGender.GIRL) {
            paint.color = Color.rgb(30, 27, 24)
            canvas.drawCircle(headCx - headR * 0.72f, headY - headR * 0.38f, headR * 0.44f, paint)
            paint.color = Color.rgb(250, 204, 21)
            canvas.drawCircle(headCx - headR * 0.55f, headY - headR * 0.45f, headR * 0.13f, paint)
        }

        drawShadedSphere(canvas, headCx, headY, headR, skinLight, skinDark, paint)

        // Rosy Pixar-style 3D cheek shading
        paint.color = Color.argb(70, 244, 114, 182)
        canvas.drawOval(RectF(headCx - headR * 0.65f, headY + headR * 0.14f, headCx - headR * 0.30f, headY + headR * 0.34f), paint)
        canvas.drawOval(RectF(headCx + headR * 0.30f, headY + headR * 0.14f, headCx + headR * 0.65f, headY + headR * 0.34f), paint)

        // Hair crown + subtle sheen arc
        paint.color = Color.rgb(24, 24, 27)
        val hairPath = Path().apply {
            addArc(RectF(headCx - headR * 1.03f, headY - headR * 1.07f, headCx + headR * 1.03f, headY + headR * 0.18f), 175f, 190f)
        }
        canvas.drawPath(hairPath, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.argb(70, 226, 232, 240)
        canvas.drawArc(RectF(headCx - headR * 0.72f, headY - headR * 0.92f, headCx + headR * 0.52f, headY - headR * 0.25f), 205f, 95f, false, paint)
        paint.style = Paint.Style.FILL

        // Animated Expressive Eyebrows synced slightly to speech emphasis
        val speechEmphasis = if (isSpeaking) sin(timeSec * 5.2f) * headR * 0.032f else 0f
        val browRaise = when (expression) {
            TeacherExpression.AMAZED -> -headR * 0.09f
            TeacherExpression.ENCOURAGING -> -headR * 0.045f
            else -> sin(timeSec * 2.2f) * headR * 0.02f
        } - abs(speechEmphasis)
        val eyeY = headY - headR * 0.04f
        val eyeSep = headR * 0.36f
        val eyeR = headR * 0.155f * if (expression == TeacherExpression.AMAZED) 1.15f else 1f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.8f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = Color.rgb(24, 24, 27)
        canvas.drawLine(headCx - eyeSep - eyeR, eyeY - eyeR * 1.55f + browRaise, headCx - eyeSep + eyeR * 0.8f, eyeY - eyeR * 1.7f + browRaise, paint)
        canvas.drawLine(headCx + eyeSep - eyeR * 0.8f, eyeY - eyeR * 1.7f + browRaise, headCx + eyeSep + eyeR, eyeY - eyeR * 1.55f + browRaise, paint)
        paint.style = Paint.Style.FILL

        // Smooth Natural Eye Blinking (with occasional double-blink)
        val blinkCycle = timeSec % 4.1f
        val primaryBlink = if (blinkCycle in 3.72f..3.94f) {
            sin(((blinkCycle - 3.72f) / 0.22f) * PI.toFloat()).coerceIn(0f, 1f)
        } else 0f
        val doubleBlink = if ((timeSec % 11.5f) in 10.75f..10.95f) {
            sin((((timeSec % 11.5f) - 10.75f) / 0.20f) * PI.toFloat()).coerceIn(0f, 1f)
        } else 0f
        val eyeOpenFactor = (1f - max(primaryBlink, doubleBlink)).coerceIn(0.08f, 1f)

        listOf(-eyeSep, eyeSep).forEach { ex ->
            if (eyeOpenFactor < 0.22f) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                paint.color = Color.rgb(30, 27, 24)
                canvas.drawArc(
                    RectF(headCx + ex - eyeR, eyeY - eyeR * 0.35f, headCx + ex + eyeR, eyeY + eyeR * 0.45f),
                    15f, 150f, false, paint
                )
                paint.style = Paint.Style.FILL
            } else {
                val eyeH = eyeR * eyeOpenFactor
                paint.color = Color.WHITE
                canvas.drawOval(RectF(headCx + ex - eyeR, eyeY - eyeH, headCx + ex + eyeR, eyeY + eyeH), paint)
                paint.color = Color.rgb(15, 23, 42)
                val lookBiasX = if (gesture == TeacherGesture.POINTING) eyeR * 0.25f else sin(timeSec * 0.9f) * eyeR * 0.12f
                canvas.drawOval(
                    RectF(
                        headCx + ex + lookBiasX - eyeR * 0.56f,
                        eyeY - eyeH * 0.68f,
                        headCx + ex + lookBiasX + eyeR * 0.56f,
                        eyeY + eyeH * 0.68f
                    ),
                    paint
                )
                paint.color = Color.WHITE
                canvas.drawCircle(headCx + ex + lookBiasX - eyeR * 0.18f, eyeY - eyeH * 0.28f, eyeR * 0.20f, paint)
            }
        }

        if (gender == TeacherGender.BOY) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.6f
            paint.color = Color.rgb(30, 41, 59)
            canvas.drawCircle(headCx - eyeSep, eyeY, eyeR * 1.45f, paint)
            canvas.drawCircle(headCx + eyeSep, eyeY, eyeR * 1.45f, paint)
            canvas.drawLine(headCx - eyeSep + eyeR * 1.45f, eyeY, headCx + eyeSep - eyeR * 1.45f, eyeY, paint)
            paint.style = Paint.Style.FILL
        }

        // Rich Multi-Harmonic Lip-Sync Mouth (syllables, rounding, upper teeth & tongue)
        val mouthY = headY + headR * 0.44f
        if (isSpeaking) {
            val env = (0.25f + 0.75f * abs(sin(timeSec * 12.8f) * 0.68f + sin(timeSec * 7.1f) * 0.32f)).coerceIn(0.18f, 1f)
            val widthMod = (0.76f + 0.32f * abs(cos(timeSec * 5.7f))).coerceIn(0.68f, 1.08f)
            val mw = headR * 0.22f * widthMod
            val topOff = headR * 0.08f * env
            val botOff = headR * 0.20f * env
            val mouthRect = RectF(headCx - mw, mouthY - topOff, headCx + mw, mouthY + botOff)
            paint.color = Color.rgb(127, 29, 29)
            canvas.drawOval(mouthRect, paint)
            if (env > 0.38f) {
                paint.color = Color.WHITE
                canvas.drawRoundRect(
                    RectF(headCx - mw * 0.72f, mouthY - topOff + 1f, headCx + mw * 0.72f, mouthY - topOff + headR * 0.065f),
                    3f, 3f, paint
                )
            }
            paint.color = Color.rgb(251, 113, 133)
            canvas.drawOval(
                RectF(headCx - mw * 0.55f, mouthY + botOff * 0.15f, headCx + mw * 0.55f, mouthY + botOff * 0.88f),
                paint
            )
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            paint.color = Color.rgb(153, 27, 27)
            canvas.drawOval(mouthRect, paint)
            paint.style = Paint.Style.FILL
        } else {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f
            paint.strokeCap = Paint.Cap.ROUND
            paint.color = Color.rgb(153, 27, 27)
            canvas.drawArc(
                RectF(headCx - headR * 0.24f, mouthY - headR * 0.14f, headCx + headR * 0.24f, mouthY + headR * 0.14f),
                15f, 150f, false, paint
            )
            paint.style = Paint.Style.FILL
        }

        canvas.restore()

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(224, 231, 255)
            textSize = scale * 0.068f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(gender.gujaratiName, cx, footY + scale * 0.125f, tagPaint)
    }

    private fun drawFloatingCinemaParticles(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        isFinale: Boolean,
        paint: Paint
    ) {
        val count = if (isFinale) 24 else 10
        for (i in 0 until count) {
            val seedX = ((i * 137) % 100) / 100f
            val speed = 0.06f + (i % 4) * 0.025f
            val pyFrac = ((1f - ((t * speed + (i * 0.17f)) % 1f)) * 0.85f) + 0.05f
            val px = w * seedX + sin(t * 1.4f + i) * 14f
            val py = h * pyFrac
            paint.color = when {
                isFinale && i % 3 == 0 -> Color.argb(180, 250, 204, 21)
                isFinale && i % 3 == 1 -> Color.argb(170, 56, 189, 248)
                isFinale -> Color.argb(170, 244, 114, 182)
                else -> Color.argb(65, 165, 180, 252)
            }
            val radius = if (isFinale) 4.2f + (i % 3) * 1.5f else 3f + (i % 2) * 1.5f
            canvas.drawCircle(px, py, radius, paint)
        }
    }

    private fun drawFilmVignetteAndHud(
        canvas: Canvas,
        w: Float,
        h: Float,
        scene: Lesson3DScene,
        paint: Paint
    ) {
        // Soft outer cinema vignette
        paint.shader = RadialGradient(
            w * 0.5f, h * 0.48f, max(w, h) * 0.72f,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(115, 2, 6, 23)),
            floatArrayOf(0f, 0.65f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Top-right crisp scene & shot pill
        val badgeText = "દ્રશ્ય ${scene.sceneIndex + 1} • ${scene.resolvedConcept().categoryTag}"
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = min(w, h) * 0.028f
            typeface = Typeface.DEFAULT_BOLD
        }
        val tw = tp.measureText(badgeText)
        val pillRect = RectF(w - tw - 34f, 12f, w - 12f, 12f + tp.textSize * 1.85f)
        paint.color = Color.argb(165, 15, 23, 42)
        canvas.drawRoundRect(pillRect, 999f, 999f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = Color.argb(140, 56, 189, 248)
        canvas.drawRoundRect(pillRect, 999f, 999f, paint)
        paint.style = Paint.Style.FILL
        canvas.drawText(badgeText, pillRect.left + 11f, pillRect.centerY() + tp.textSize * 0.34f, tp)
    }

    private fun drawOpeningCinemaTitleSlate(
        canvas: Canvas,
        w: Float,
        h: Float,
        standard: String,
        subjectName: String,
        chapterTitle: String,
        teacherGender: TeacherGender,
        alphaFactor: Float,
        paint: Paint
    ) {
        val cardW = w * 0.72f
        val cardH = h * 0.22f
        val card = RectF((w - cardW) * 0.5f, h * 0.04f, (w + cardW) * 0.5f, h * 0.04f + cardH)
        val cardAlpha = (alphaFactor * 235f).toInt().coerceIn(0, 245)
        paint.shader = LinearGradient(
            card.left, card.top, card.right, card.bottom,
            Color.argb(cardAlpha, 30, 27, 75), Color.argb(cardAlpha, 15, 23, 42), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(card, 18f, 18f, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        paint.color = Color.argb(cardAlpha, 129, 140, 248)
        canvas.drawRoundRect(card, 18f, 18f, paint)
        paint.style = Paint.Style.FILL

        val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(cardAlpha, 56, 189, 248)
            textSize = min(w, h) * 0.030f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🎬 સારથી ૩D સિનેમા • $standard • $subjectName • ${teacherGender.badgeEmoji} ${teacherGender.gujaratiName}", card.centerX(), card.top + card.height() * 0.36f, tagPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(cardAlpha, 255, 255, 255)
            textSize = min(w, h) * 0.040f
            typeface = Typeface.DEFAULT_BOLD
        }
        val titleLayout = StaticLayout.Builder
            .obtain(chapterTitle, 0, chapterTitle.length, titlePaint, (card.width() - 28f).toInt().coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(1)
            .build()
        canvas.save()
        canvas.translate(card.left + 14f, card.top + card.height() * 0.50f)
        titleLayout.draw(canvas)
        canvas.restore()
    }

    private fun drawLimb3D(
        canvas: Canvas,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        thickness: Float,
        color: Int,
        paint: Paint
    ) {
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = thickness
        paint.color = color
        canvas.drawLine(x1, y1, x2, y2, paint)
        paint.style = Paint.Style.FILL
    }

    private fun drawShadedSphere(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        lightColor: Int,
        darkColor: Int,
        paint: Paint
    ) {
        if (r <= 0.5f) return
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(
            cx - r * 0.3f, cy - r * 0.3f, r * 1.35f,
            intArrayOf(lightColor, darkColor),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, paint)
        paint.shader = null
    }

    private fun drawGujaratiSubtitle(
        canvas: Canvas,
        w: Float,
        h: Float,
        teacherGender: TeacherGender,
        subtitle: String,
        paint: Paint
    ) {
        val boxMarginX = w * 0.05f
        val boxTop = h * 0.82f
        val boxBot = h * 0.96f
        val rect = RectF(boxMarginX, boxTop, w - boxMarginX, boxBot)

        paint.style = Paint.Style.FILL
        paint.color = Color.argb(220, 15, 23, 42)
        canvas.drawRoundRect(rect, 18f, 18f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.argb(185, 129, 140, 248)
        canvas.drawRoundRect(rect, 18f, 18f, paint)
        paint.style = Paint.Style.FILL

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = min(w, h) * 0.036f
            typeface = Typeface.DEFAULT_BOLD
        }
        val displayLine = "${teacherGender.badgeEmoji} $subtitle"
        val layout = StaticLayout.Builder
            .obtain(displayLine, 0, displayLine.length, subPaint, (rect.width() - 28f).toInt().coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(2)
            .build()
        canvas.save()
        val yOffset = rect.top + max(6f, (rect.height() - layout.height) / 2f)
        canvas.translate(rect.left + 14f, yOffset)
        layout.draw(canvas)
        canvas.restore()
    }
}
