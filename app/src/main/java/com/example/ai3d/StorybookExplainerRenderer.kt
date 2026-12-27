package com.example.ai3d

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.model.Lesson3DScene
import com.example.data.model.SceneHeroProp
import com.example.data.model.SceneWorldTheme
import com.example.data.model.SkyMood
import com.example.data.model.StorySceneTemplate
import com.example.data.model.TeacherGender
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * 9:16 Bold-Outline Illustrated Storytelling & 3D Concept Reel Renderer.
 * Keeps the crisp kinetic editing format (word-by-word captions, bouncy golden hero callouts,
 * pill badges, smooth transitions, confetti finale, and "યાદ રાખજો!" starry checklist recap)
 * while dynamically swapping the ENTIRE visual world, architecture, animated hero props,
 * and character outfits to match EACH specific GSEB Standard, Subject, and Chapter.
 */
object StorybookExplainerRenderer {

    private val INK_COLOR = Color.parseColor("#1E1B4B")
    private val GOLD_FILL = Color.parseColor("#FACC15")
    private val ORANGE_BADGE = Color.parseColor("#F97316")
    private val GREEN_CHECK = Color.parseColor("#22C55E")

    fun drawFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        standard: String,
        subjectName: String,
        chapterTitle: String,
        scene: Lesson3DScene,
        teacherGender: TeacherGender,
        totalTimeSec: Float,
        sceneElapsedSec: Float,
        isSpeaking: Boolean,
        showSubtitles: Boolean,
        orbitYawOffset: Float = 0f,
        orbitPitchOffset: Float = 0f
    ) {
        val w = width.toFloat().coerceAtLeast(2f)
        val h = height.toFloat().coerceAtLeast(2f)
        val unit = min(w, h * 0.5625f)
        val strokeW = (unit * 0.0085f).coerceIn(2.0f, 5.5f)
        val template = scene.resolvedStoryTemplate()
        val world = scene.resolvedWorldTheme()
        val heroProp = scene.resolvedHeroProp()
        val palette = ChapterWorldRenderer.getCharacterPalette(world)
        val teacherColor = if (teacherGender == TeacherGender.GIRL) palette.teacherFemaleColor else palette.teacherMaleColor

        val skyMood = when (template) {
            StorySceneTemplate.RECAP_CHECKLIST -> SkyMood.NIGHT_STARS
            StorySceneTemplate.CELEBRATION_FINALE -> SkyMood.CELEBRATION
            else -> scene.resolvedSkyMood()
        }

        val duration = scene.durationSeconds.coerceAtLeast(4).toFloat()
        val progress = (sceneElapsedSec / duration).coerceIn(0f, 1f)

        canvas.save()
        // Smooth cinematic camera dolly zoom & gentle pan per scene template
        val camZoom = when (template) {
            StorySceneTemplate.TITLE_INTRO -> 1.06f - 0.06f * (progress * 1.4f).coerceIn(0f, 1f)
            StorySceneTemplate.SCIENCE_MATH_DIAGRAM -> 1.00f + 0.055f * progress
            StorySceneTemplate.CELEBRATION_FINALE -> 1.04f - 0.04f * progress
            StorySceneTemplate.RECAP_CHECKLIST -> 1.00f
            else -> 1.00f + 0.048f * progress
        }
        val camPanX = when (template) {
            StorySceneTemplate.MOVEMENT_JOURNEY -> (0.5f - progress) * w * 0.032f
            StorySceneTemplate.RECAP_CHECKLIST -> 0f
            else -> sin(progress * 3.14159f) * w * 0.012f
        }
        val camPanY = if (template == StorySceneTemplate.RECAP_CHECKLIST) 0f else (0.5f - progress) * h * 0.014f
        canvas.translate(camPanX, camPanY)
        canvas.scale(camZoom, camZoom, w * 0.5f, h * 0.52f)

        // 1. Dynamic world-matched atmosphere + sky gradient
        ChapterWorldRenderer.drawAtmosphere(canvas, w, h, unit, world, skyMood, totalTimeSec)

        // 2. Scene layout & world-matched animated hero props
        when (template) {
            StorySceneTemplate.TITLE_INTRO -> {
                ChapterWorldRenderer.drawEnvironment(canvas, w, h, unit, strokeW, world, totalTimeSec)
                ChapterWorldRenderer.drawHeroProp(canvas, w, h, unit, strokeW, heroProp, totalTimeSec, progress)
                drawCartoonCharacter(
                    canvas, w * 0.20f, h * 0.88f, unit * 0.30f, strokeW, totalTimeSec,
                    isFemale = teacherGender == TeacherGender.GIRL,
                    tunicColor = teacherColor, accentColor = palette.teacherAccent,
                    pose = CharacterPose.WAVING, isSpeaking = isSpeaking
                )
                drawCartoonCharacter(
                    canvas, w * 0.80f, h * 0.88f, unit * 0.24f, strokeW, totalTimeSec + 0.7f,
                    isFemale = false,
                    tunicColor = palette.studentColor, accentColor = palette.studentAccent,
                    pose = CharacterPose.HOLDING_BOOK, isSpeaking = false
                )
                drawHeroTitlePop(
                    canvas, w * 0.50f, h * 0.32f, w * 0.86f, unit, strokeW,
                    badge = scene.pillBadge.ifBlank { "$standard • $subjectName" },
                    heroText = scene.heroCallout.ifBlank { chapterTitle },
                    sceneElapsedSec = sceneElapsedSec
                )
            }

            StorySceneTemplate.LOCATION_SETTING -> {
                ChapterWorldRenderer.drawEnvironment(canvas, w, h, unit, strokeW, world, totalTimeSec)
                ChapterWorldRenderer.drawHeroProp(canvas, w, h, unit, strokeW, heroProp, totalTimeSec, progress)
                drawCartoonCharacter(
                    canvas, w * 0.28f, h * 0.88f, unit * 0.30f, strokeW, totalTimeSec,
                    isFemale = teacherGender == TeacherGender.GIRL,
                    tunicColor = teacherColor, accentColor = palette.teacherAccent,
                    pose = CharacterPose.POINTING_RIGHT, isSpeaking = isSpeaking
                )
                drawCartoonCharacter(
                    canvas, w * 0.70f, h * 0.88f, unit * 0.24f, strokeW, totalTimeSec + 0.9f,
                    isFemale = true,
                    tunicColor = palette.studentColor, accentColor = palette.studentAccent,
                    pose = CharacterPose.LISTENING, isSpeaking = false
                )
                if (scene.heroCallout.isNotBlank()) {
                    drawHeroStatCard(
                        canvas, w * 0.50f, h * 0.33f, w * 0.84f, unit, strokeW,
                        callout = scene.heroCallout, subText = scene.boardBullet,
                        progress = progress, sceneElapsedSec = sceneElapsedSec, showProgressBar = false
                    )
                } else {
                    drawBoardNoteCard(canvas, w * 0.50f, h * 0.35f, w * 0.84f, unit, strokeW, scene.boardBullet, sceneElapsedSec)
                }
            }

            StorySceneTemplate.MOVEMENT_JOURNEY -> {
                ChapterWorldRenderer.drawEnvironment(canvas, w, h, unit, strokeW, world, totalTimeSec)
                // Always renders the chapter's OWN moving hero prop (boat, wave, shapes, robot, train ONLY for rail!)
                ChapterWorldRenderer.drawHeroProp(canvas, w, h, unit, strokeW, heroProp, totalTimeSec, progress)
                drawHeroStatCard(
                    canvas, w * 0.50f, h * 0.35f, w * 0.86f, unit, strokeW,
                    callout = scene.heroCallout.ifBlank { scene.sceneTitle.take(18) },
                    subText = scene.boardBullet,
                    progress = progress, sceneElapsedSec = sceneElapsedSec, showProgressBar = true
                )
                drawCartoonCharacter(
                    canvas, w * 0.25f, h * 0.89f, unit * 0.26f, strokeW, totalTimeSec,
                    isFemale = teacherGender == TeacherGender.GIRL,
                    tunicColor = teacherColor, accentColor = palette.teacherAccent,
                    pose = CharacterPose.WALKING, isSpeaking = isSpeaking
                )
                drawCartoonCharacter(
                    canvas, w * 0.74f, h * 0.89f, unit * 0.24f, strokeW, totalTimeSec + 0.5f,
                    isFemale = false,
                    tunicColor = palette.studentColor, accentColor = palette.studentAccent,
                    pose = CharacterPose.WALKING, isSpeaking = false
                )
            }

            StorySceneTemplate.COMMUNITY_ACTION -> {
                ChapterWorldRenderer.drawEnvironment(canvas, w, h, unit, strokeW, world, totalTimeSec)
                ChapterWorldRenderer.drawHeroProp(canvas, w, h, unit, strokeW, heroProp, totalTimeSec, progress)
                drawPillBanner(
                    canvas, w * 0.50f, h * 0.28f, w * 0.86f, unit, strokeW,
                    bgColor = Color.parseColor("#FEF3C7"), textColor = INK_COLOR,
                    text = scene.pillBadge.ifBlank { scene.sceneTitle },
                    sceneElapsedSec = sceneElapsedSec
                )
                drawBoardNoteCard(canvas, w * 0.50f, h * 0.41f, w * 0.84f, unit, strokeW, scene.boardBullet, sceneElapsedSec)
                drawCartoonCharacter(
                    canvas, w * 0.21f, h * 0.89f, unit * 0.25f, strokeW, totalTimeSec + 0.2f,
                    isFemale = true, tunicColor = palette.studentColor, accentColor = palette.studentAccent,
                    pose = CharacterPose.HOLDING_BOOK, isSpeaking = false
                )
                drawCartoonCharacter(
                    canvas, w * 0.50f, h * 0.90f, unit * 0.30f, strokeW, totalTimeSec,
                    isFemale = teacherGender == TeacherGender.GIRL,
                    tunicColor = teacherColor, accentColor = palette.teacherAccent,
                    pose = CharacterPose.WAVING, isSpeaking = isSpeaking
                )
                drawCartoonCharacter(
                    canvas, w * 0.79f, h * 0.89f, unit * 0.25f, strokeW, totalTimeSec + 0.8f,
                    isFemale = false, tunicColor = palette.studentColor, accentColor = GOLD_FILL,
                    pose = CharacterPose.POINTING_LEFT, isSpeaking = false
                )
            }

            StorySceneTemplate.BUILDING_PROGRESS -> {
                ChapterWorldRenderer.drawEnvironment(canvas, w, h, unit, strokeW, world, totalTimeSec)
                drawProgressBuildingScene(canvas, w, h, unit, strokeW, progress, totalTimeSec, scene, heroProp)
                drawCartoonCharacter(
                    canvas, w * 0.19f, h * 0.89f, unit * 0.26f, strokeW, totalTimeSec,
                    isFemale = teacherGender == TeacherGender.GIRL,
                    tunicColor = teacherColor, accentColor = palette.teacherAccent,
                    pose = CharacterPose.POINTING_RIGHT, isSpeaking = isSpeaking
                )
                drawCartoonCharacter(
                    canvas, w * 0.82f, h * 0.89f, unit * 0.24f, strokeW, totalTimeSec + 0.6f,
                    isFemale = false, tunicColor = palette.studentColor, accentColor = palette.studentAccent,
                    pose = CharacterPose.CHEERING, isSpeaking = false
                )
            }

            StorySceneTemplate.SCIENCE_MATH_DIAGRAM -> {
                ChapterWorldRenderer.drawEnvironment(canvas, w, h, unit, strokeW, world, totalTimeSec)
                val cardW = w * 0.88f
                val cardH = h * 0.40f
                val cardLeft = (w - cardW) * 0.5f
                val cardTop = h * 0.26f
                val cardRect = RectF(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH)
                val popScale = easeOutBack((sceneElapsedSec / 0.45f).coerceIn(0f, 1f))
                canvas.save()
                canvas.scale(popScale, popScale, cardRect.centerX(), cardRect.centerY())

                // 3D extruded bevel shadow
                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(95, 15, 23, 42) }
                canvas.drawRoundRect(
                    cardLeft + strokeW * 1.8f, cardTop + strokeW * 2.4f,
                    cardRect.right + strokeW * 1.8f, cardRect.bottom + strokeW * 2.4f,
                    unit * 0.06f, unit * 0.06f, shadowPaint
                )

                val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        cardLeft, cardTop, cardLeft, cardRect.bottom,
                        Color.parseColor("#0F172A"), Color.parseColor("#1E293B"), Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(cardRect, unit * 0.06f, unit * 0.06f, cardBg)
                canvas.drawRoundRect(cardRect, unit * 0.06f, unit * 0.06f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = strokeW * 1.3f; color = INK_COLOR
                })

                drawPillBanner(
                    canvas, cardRect.centerX(), cardTop, cardW * 0.80f, unit * 0.82f, strokeW,
                    bgColor = GOLD_FILL, textColor = INK_COLOR,
                    text = scene.pillBadge.ifBlank { scene.resolvedConcept().gujaratiTitle },
                    sceneElapsedSec = sceneElapsedSec
                )

                // Depth-sorted 3D educational model matched to the exact chapter
                canvas.save()
                canvas.clipPath(Path().apply { addRoundRect(cardRect, unit * 0.06f, unit * 0.06f, Path.Direction.CW) })
                Chapter3DObjectRenderer.drawConcept(
                    canvas = canvas,
                    concept = scene.resolvedConcept(),
                    centerX = cardRect.centerX(),
                    centerY = cardRect.centerY() + unit * 0.03f,
                    unitSize = min(cardW, cardH) * 0.68f,
                    timeSec = totalTimeSec,
                    orbitYawOffset = orbitYawOffset,
                    orbitPitchOffset = orbitPitchOffset
                )
                canvas.restore()
                canvas.restore()

                drawAnimatedDiagramFlowStrip(
                    canvas = canvas,
                    cx = w * 0.50f,
                    cy = h * 0.675f,
                    stripW = w * 0.88f,
                    unit = unit,
                    strokeW = strokeW,
                    concept = scene.resolvedConcept(),
                    timeSec = totalTimeSec,
                    progress = progress
                )
                drawBoardNoteCard(canvas, w * 0.50f, h * 0.765f, w * 0.86f, unit * 0.90f, strokeW, scene.boardBullet, sceneElapsedSec)
                drawCartoonCharacter(
                    canvas, w * 0.22f, h * 0.90f, unit * 0.24f, strokeW, totalTimeSec,
                    isFemale = teacherGender == TeacherGender.GIRL,
                    tunicColor = teacherColor, accentColor = palette.teacherAccent,
                    pose = CharacterPose.POINTING_RIGHT, isSpeaking = isSpeaking
                )
                drawCartoonCharacter(
                    canvas, w * 0.79f, h * 0.90f, unit * 0.21f, strokeW, totalTimeSec + 0.5f,
                    isFemale = false, tunicColor = palette.studentColor, accentColor = palette.studentAccent,
                    pose = CharacterPose.HOLDING_BOOK, isSpeaking = false
                )
            }

            StorySceneTemplate.CELEBRATION_FINALE -> {
                ChapterWorldRenderer.drawEnvironment(canvas, w, h, unit, strokeW, world, totalTimeSec)
                drawBuntingFlags(canvas, w, h * 0.24f, unit, strokeW, totalTimeSec)
                drawHeroTitlePop(
                    canvas, w * 0.50f, h * 0.36f, w * 0.86f, unit, strokeW,
                    badge = scene.pillBadge.ifBlank { "શાબાશ! 🎉" },
                    heroText = scene.heroCallout.ifBlank { "અભ્યાસ પૂર્ણ!" },
                    sceneElapsedSec = sceneElapsedSec
                )
                drawCartoonCharacter(
                    canvas, w * 0.20f, h * 0.89f, unit * 0.25f, strokeW, totalTimeSec + 0.1f,
                    isFemale = true, tunicColor = palette.studentColor, accentColor = palette.studentAccent,
                    pose = CharacterPose.CHEERING, isSpeaking = false
                )
                drawCartoonCharacter(
                    canvas, w * 0.50f, h * 0.90f, unit * 0.30f, strokeW, totalTimeSec,
                    isFemale = teacherGender == TeacherGender.GIRL,
                    tunicColor = teacherColor, accentColor = palette.teacherAccent,
                    pose = CharacterPose.CHEERING, isSpeaking = isSpeaking
                )
                drawCartoonCharacter(
                    canvas, w * 0.80f, h * 0.89f, unit * 0.25f, strokeW, totalTimeSec + 0.6f,
                    isFemale = false, tunicColor = palette.studentColor, accentColor = GOLD_FILL,
                    pose = CharacterPose.CHEERING, isSpeaking = false
                )
                drawConfettiBurst(canvas, w, h, unit, totalTimeSec, sceneElapsedSec)
            }

            StorySceneTemplate.RECAP_CHECKLIST -> {
                drawRecapChecklistScene(canvas, w, h, unit, strokeW, scene, totalTimeSec, sceneElapsedSec)
            }
        }

        canvas.restore()

        // Screen-space overlays stay razor sharp during camera zoom/pan
        if (showSubtitles && scene.subtitleGujarati.isNotBlank() && template != StorySceneTemplate.RECAP_CHECKLIST) {
            drawKineticTopCaption(canvas, w, h * 0.085f, unit, scene.subtitleGujarati, progress, strokeW)
        }

        drawBottomStoryProgress(canvas, w, h, progress, unit)
        drawCompactChapterBadge(canvas, w, h, unit, standard, subjectName, world, strokeW)

        // Smooth diagonal curtain wipe + soft golden glow transition on scene entry
        if (sceneElapsedSec < 0.34f) {
            val t = (sceneElapsedSec / 0.34f).coerceIn(0f, 1f)
            val eased = 1f - (1f - t) * (1f - t)
            val fadeAlpha = ((1f - eased) * 115f).toInt().coerceIn(0, 115)
            val wipeLeft = eased * w * 1.15f
            val wipePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(fadeAlpha, 30, 27, 75)
            }
            canvas.drawRect(wipeLeft, 0f, w, h, wipePaint)
            canvas.drawColor(Color.argb(((1f - eased) * 55f).toInt().coerceIn(0, 55), 254, 243, 199))
        }
    }

    private enum class CharacterPose {
        WAVING, POINTING_RIGHT, POINTING_LEFT, HOLDING_BOOK, WALKING, LISTENING, CHEERING
    }

    private fun drawCartoonCharacter(
        canvas: Canvas,
        cx: Float,
        footY: Float,
        scale: Float,
        strokeW: Float,
        timeSec: Float,
        isFemale: Boolean,
        tunicColor: Int,
        accentColor: Int,
        pose: CharacterPose,
        isSpeaking: Boolean
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.95f
            strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        val skinColor = Color.parseColor("#F5C29B")
        val bounce = when (pose) {
            CharacterPose.CHEERING -> abs(sin(timeSec * 8f)) * scale * 0.09f
            CharacterPose.WALKING -> abs(sin(timeSec * 7f)) * scale * 0.05f
            else -> sin(timeSec * 3.2f) * scale * 0.018f
        }
        val yBase = footY - bounce

        // Shadow
        canvas.drawOval(cx - scale * 0.22f, footY - scale * 0.03f, cx + scale * 0.22f, footY + scale * 0.03f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(75, 15, 23, 42) })

        // Legs
        val legSwing = if (pose == CharacterPose.WALKING) sin(timeSec * 7f) * scale * 0.11f else 0f
        fill.color = Color.parseColor("#1E293B")
        val legW = scale * 0.09f
        val hipY = yBase - scale * 0.30f
        canvas.drawRoundRect(cx - scale * 0.12f + legSwing * 0.3f, hipY, cx - scale * 0.12f + legW + legSwing * 0.3f, yBase, legW * 0.4f, legW * 0.4f, fill)
        canvas.drawRoundRect(cx + scale * 0.03f - legSwing * 0.3f, hipY, cx + scale * 0.03f + legW - legSwing * 0.3f, yBase, legW * 0.4f, legW * 0.4f, fill)

        // Torso
        val torsoTop = yBase - scale * 0.66f
        val torsoPath = Path().apply {
            moveTo(cx - scale * 0.16f, torsoTop); lineTo(cx + scale * 0.16f, torsoTop)
            lineTo(cx + scale * 0.22f, hipY + scale * 0.04f); lineTo(cx - scale * 0.22f, hipY + scale * 0.04f); close()
        }
        canvas.drawPath(torsoPath, fill.apply { color = tunicColor })
        canvas.drawPath(torsoPath, stroke)

        val scarfPath = Path().apply {
            moveTo(cx - scale * 0.12f, torsoTop); lineTo(cx + scale * 0.06f, torsoTop)
            lineTo(cx + scale * 0.19f, hipY); lineTo(cx + scale * 0.04f, hipY); close()
        }
        canvas.drawPath(scarfPath, fill.apply { color = accentColor })

        // Arms
        val armPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = skinColor; style = Paint.Style.STROKE; strokeWidth = scale * 0.078f; strokeCap = Paint.Cap.ROUND }
        val armOutline = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = scale * 0.078f + strokeW * 1.3f; strokeCap = Paint.Cap.ROUND }
        val shoulderY = torsoTop + scale * 0.06f
        val waveAngle = sin(timeSec * 6.5f) * scale * 0.08f
        val (lx, ly) = when (pose) {
            CharacterPose.CHEERING -> (cx - scale * 0.30f) to (shoulderY - scale * 0.28f + waveAngle * 0.5f)
            CharacterPose.POINTING_LEFT -> (cx - scale * 0.38f) to (shoulderY - scale * 0.10f)
            CharacterPose.HOLDING_BOOK -> (cx - scale * 0.22f) to (shoulderY + scale * 0.14f)
            else -> (cx - scale * 0.26f) to (shoulderY + scale * 0.18f + waveAngle * 0.25f)
        }
        val (rx, ry) = when (pose) {
            CharacterPose.WAVING -> (cx + scale * 0.33f) to (shoulderY - scale * 0.24f + waveAngle)
            CharacterPose.CHEERING -> (cx + scale * 0.30f) to (shoulderY - scale * 0.28f - waveAngle * 0.5f)
            CharacterPose.POINTING_RIGHT -> (cx + scale * 0.40f) to (shoulderY - scale * 0.14f + waveAngle * 0.2f)
            CharacterPose.HOLDING_BOOK -> (cx + scale * 0.22f) to (shoulderY + scale * 0.14f)
            else -> (cx + scale * 0.26f) to (shoulderY + scale * 0.18f - waveAngle * 0.25f)
        }
        canvas.drawLine(cx - scale * 0.15f, shoulderY, lx, ly, armOutline); canvas.drawLine(cx - scale * 0.15f, shoulderY, lx, ly, armPaint)
        canvas.drawLine(cx + scale * 0.15f, shoulderY, rx, ry, armOutline); canvas.drawLine(cx + scale * 0.15f, shoulderY, rx, ry, armPaint)

        if (pose == CharacterPose.HOLDING_BOOK) {
            val bk = RectF(cx - scale * 0.16f, shoulderY + scale * 0.06f, cx + scale * 0.16f, shoulderY + scale * 0.27f)
            canvas.drawRoundRect(bk, scale * 0.02f, scale * 0.02f, fill.apply { color = Color.parseColor("#2563EB") })
            canvas.drawRoundRect(bk, scale * 0.02f, scale * 0.02f, stroke)
            canvas.drawLine(cx, bk.top, cx, bk.bottom, stroke)
        }

        // Head
        val headR = scale * 0.18f
        val headCy = torsoTop - headR * 0.92f
        val headNod = if (isSpeaking) sin(timeSec * 4.8f) * 2.8f else sin(timeSec * 1.8f) * 1.4f
        canvas.save()
        canvas.rotate(headNod, cx, headCy)

        if (isFemale) {
            fill.color = INK_COLOR
            canvas.drawCircle(cx, headCy - headR * 0.05f, headR * 1.12f, fill)
            canvas.drawCircle(cx + headR * 0.72f, headCy + headR * 0.55f, headR * 0.42f, fill)
        }
        canvas.drawCircle(cx, headCy, headR, fill.apply { color = skinColor })
        canvas.drawCircle(cx, headCy, headR, stroke)

        val hair = Path().apply {
            addArc(cx - headR * 1.02f, headCy - headR * 1.05f, cx + headR * 1.02f, headCy + headR * 0.65f, 180f, 180f); close()
        }
        canvas.drawPath(hair, fill.apply { color = INK_COLOR })

        val cheekP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(95, 244, 63, 94) }
        canvas.drawCircle(cx - headR * 0.50f, headCy + headR * 0.24f, headR * 0.17f, cheekP)
        canvas.drawCircle(cx + headR * 0.50f, headCy + headR * 0.24f, headR * 0.17f, cheekP)

        // Subtle expressive eyebrows lifted during active speech
        val browOff = if (isSpeaking) -abs(sin(timeSec * 4.2f)) * headR * 0.07f else 0f
        val browP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.65f; strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx - headR * 0.44f, headCy - headR * 0.18f + browOff, cx - headR * 0.22f, headCy - headR * 0.21f + browOff, browP)
        canvas.drawLine(cx + headR * 0.22f, headCy - headR * 0.21f + browOff, cx + headR * 0.44f, headCy - headR * 0.18f + browOff, browP)

        // Smooth natural blinking with occasional double-blink
        val blinkPhase = timeSec % 4.0f
        val primaryBlink = if (blinkPhase in 3.65f..3.88f) sin(((blinkPhase - 3.65f) / 0.23f) * 3.14159f).coerceIn(0f, 1f) else 0f
        val eyeOpen = (1f - primaryBlink).coerceIn(0.1f, 1f)
        val eyeP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK_COLOR; strokeWidth = strokeW * 0.8f; strokeCap = Paint.Cap.ROUND }
        if (eyeOpen < 0.25f) {
            canvas.drawLine(cx - headR * 0.44f, headCy + headR * 0.04f, cx - headR * 0.22f, headCy + headR * 0.04f, eyeP)
            canvas.drawLine(cx + headR * 0.22f, headCy + headR * 0.04f, cx + headR * 0.44f, headCy + headR * 0.04f, eyeP)
        } else {
            val er = headR * 0.12f
            val eh = er * eyeOpen
            canvas.drawOval(cx - headR * 0.33f - er, headCy + headR * 0.03f - eh, cx - headR * 0.33f + er, headCy + headR * 0.03f + eh, eyeP)
            canvas.drawOval(cx + headR * 0.33f - er, headCy + headR * 0.03f - eh, cx + headR * 0.33f + er, headCy + headR * 0.03f + eh, eyeP)
            fill.color = Color.WHITE
            canvas.drawCircle(cx - headR * 0.36f, headCy - headR * 0.01f * eyeOpen, headR * 0.045f, fill)
            canvas.drawCircle(cx + headR * 0.30f, headCy - headR * 0.01f * eyeOpen, headR * 0.045f, fill)
        }
        if (isFemale) {
            canvas.drawCircle(cx, headCy - headR * 0.28f, headR * 0.08f, fill.apply { color = Color.parseColor("#DC2626") })
        }

        // Rich multi-harmonic lip-sync mouth
        val mouthCy = headCy + headR * 0.42f
        if (isSpeaking) {
            val env = (0.28f + 0.72f * abs(sin(timeSec * 12.6f) * 0.65f + sin(timeSec * 6.8f) * 0.35f)).coerceIn(0.2f, 1f)
            val mw = headR * (0.19f + 0.08f * env)
            val openH = headR * (0.10f + 0.22f * env)
            val mr = RectF(cx - mw, mouthCy - openH * 0.45f, cx + mw, mouthCy + openH * 0.72f)
            canvas.drawOval(mr, fill.apply { color = Color.parseColor("#881337") })
            if (env > 0.4f) {
                canvas.drawRoundRect(
                    RectF(cx - mw * 0.65f, mr.top + strokeW * 0.35f, cx + mw * 0.65f, mr.top + openH * 0.28f),
                    strokeW * 0.5f, strokeW * 0.5f, fill.apply { color = Color.WHITE }
                )
            }
            canvas.drawOval(
                RectF(cx - mw * 0.52f, mouthCy + openH * 0.14f, cx + mw * 0.52f, mr.bottom - strokeW * 0.25f),
                fill.apply { color = Color.parseColor("#FB7185") }
            )
            canvas.drawOval(mr, stroke)
        } else {
            val smile = Path().apply {
                moveTo(cx - headR * 0.24f, mouthCy - headR * 0.02f)
                quadTo(cx, mouthCy + headR * 0.20f, cx + headR * 0.24f, mouthCy - headR * 0.02f)
            }
            canvas.drawPath(smile, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.85f; strokeCap = Paint.Cap.ROUND
            })
        }
        canvas.restore()
    }

    private fun drawProgressBuildingScene(
        canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float,
        progress: Float, timeSec: Float, scene: Lesson3DScene, heroProp: SceneHeroProp
    ) {
        if (heroProp == SceneHeroProp.RISING_CHART) {
            ChapterWorldRenderer.drawHeroProp(canvas, w, h, unit, strokeW, heroProp, timeSec, progress)
        } else {
            val fill = Paint(Paint.ANTI_ALIAS_FLAG)
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW; strokeJoin = Paint.Join.ROUND }
            val towerCx = w * 0.50f
            val towerBaseY = h * 0.76f
            val totalBlocks = 5
            val visibleFloat = ((progress * 1.25f) * totalBlocks).coerceIn(0.4f, totalBlocks.toFloat())
            val blockW = unit * 0.50f
            val blockH = unit * 0.088f
            val blockColors = intArrayOf(
                Color.parseColor("#F97316"), Color.parseColor("#EAB308"),
                Color.parseColor("#22C55E"), Color.parseColor("#0EA5E9"), Color.parseColor("#8B5CF6")
            )
            for (i in 0 until totalBlocks) {
                val reveal = (visibleFloat - i).coerceIn(0f, 1f)
                if (reveal <= 0.01f) continue
                val sc = easeOutBack(reveal)
                val bw = blockW * (1f - i * 0.06f) * sc
                val bh = blockH * sc
                val top = towerBaseY - (i + 1) * (blockH + strokeW * 0.6f)
                val r = RectF(towerCx - bw * 0.5f, top, towerCx + bw * 0.5f, top + bh)
                canvas.drawRoundRect(r, unit * 0.02f, unit * 0.02f, fill.apply { color = blockColors[i % 5] })
                canvas.drawRoundRect(r, unit * 0.02f, unit * 0.02f, stroke)
            }
            val sparkleY = towerBaseY - visibleFloat * (blockH + strokeW * 0.6f) - unit * 0.09f + sin(timeSec * 6f) * unit * 0.02f
            canvas.drawCircle(towerCx, sparkleY, unit * 0.055f, fill.apply { color = GOLD_FILL })
            canvas.drawCircle(towerCx, sparkleY, unit * 0.055f, stroke)
        }
        drawHeroStatCard(
            canvas, w * 0.50f, h * 0.34f, w * 0.86f, unit, strokeW,
            callout = scene.heroCallout.ifBlank { "${(progress * 100).toInt().coerceIn(10, 100)}%" },
            subText = scene.boardBullet,
            progress = progress, sceneElapsedSec = progress * 2.5f, showProgressBar = true
        )
    }

    private fun drawBuntingFlags(canvas: Canvas, w: Float, yTop: Float, unit: Float, strokeW: Float, timeSec: Float) {
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.75f }
        canvas.drawPath(Path().apply { moveTo(-10f, yTop); quadTo(w * 0.5f, yTop + unit * 0.14f, w + 10f, yTop) }, stroke)
        val colors = intArrayOf(Color.parseColor("#EF4444"), GOLD_FILL, GREEN_CHECK, Color.parseColor("#3B82F6"), Color.parseColor("#EC4899"))
        for (i in 0 until 9) {
            val t = (i + 0.5f) / 9f
            val x = t * w
            val y = yTop + 4f * t * (1f - t) * unit * 0.14f
            val sway = sin(timeSec * 4.5f + i) * unit * 0.015f
            val tri = Path().apply { moveTo(x - unit * 0.045f, y); lineTo(x + unit * 0.045f, y); lineTo(x + sway, y + unit * 0.09f); close() }
            canvas.drawPath(tri, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors[i % 5] })
            canvas.drawPath(tri, stroke)
        }
    }

    private fun drawConfettiBurst(canvas: Canvas, w: Float, h: Float, unit: Float, totalTimeSec: Float, sceneElapsedSec: Float) {
        val palette = intArrayOf(Color.parseColor("#EF4444"), GOLD_FILL, GREEN_CHECK, Color.parseColor("#3B82F6"), Color.parseColor("#EC4899"), Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 28) {
            val cy = ((sceneElapsedSec * (0.22f + (i % 5) * 0.055f) + (i * 0.17f)) % 1.0f) * h
            val cx = ((i * 37.3f + sin(totalTimeSec * 2.5f + i) * 6f) % 96f + 2f) / 100f * w
            p.color = palette[i % palette.size]
            canvas.save(); canvas.rotate(totalTimeSec * 120f + i * 27f, cx, cy)
            canvas.drawRect(cx - unit * 0.015f, cy - unit * 0.008f, cx + unit * 0.015f, cy + unit * 0.008f, p)
            canvas.restore()
        }
    }

    private fun drawRecapChecklistScene(
        canvas: Canvas, w: Float, h: Float, unit: Float, strokeW: Float,
        scene: Lesson3DScene, totalTimeSec: Float, sceneElapsedSec: Float
    ) {
        val headerPop = easeOutBack((sceneElapsedSec / 0.45f).coerceIn(0f, 1f))
        canvas.save(); canvas.scale(headerPop, headerPop, w * 0.5f, h * 0.145f)
        drawOutlinedCenteredText(canvas, scene.heroCallout.ifBlank { "યાદ રાખજો!" }, w * 0.5f, h * 0.145f, unit * 0.125f, GOLD_FILL, INK_COLOR, strokeW * 2.6f)
        canvas.restore()

        val items = if (scene.checklistItems.isNotEmpty()) scene.checklistItems.take(4) else listOf(scene.boardBullet.ifBlank { scene.sceneTitle })
        val rowH = unit * 0.175f; val rowGap = unit * 0.055f; val rowW = w * 0.88f
        val left = (w - rowW) * 0.5f; val startY = h * 0.255f
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#818CF8"); style = Paint.Style.STROKE; strokeWidth = strokeW }

        items.forEachIndexed { idx, rawItem ->
            val rowAnim = ((sceneElapsedSec - (0.25f + idx * 0.55f)) / 0.45f).coerceIn(0f, 1f)
            if (rowAnim <= 0.01f) return@forEachIndexed
            val slideX = (1f - easeOutBack(rowAnim)) * (-w * 0.35f)
            val ry = startY + idx * (rowH + rowGap)
            val rect = RectF(left + slideX, ry, left + rowW + slideX, ry + rowH)
            canvas.drawRoundRect(rect, unit * 0.045f, unit * 0.045f, fill.apply { color = Color.argb(232, 49, 46, 129) })
            canvas.drawRoundRect(rect, unit * 0.045f, unit * 0.045f, stroke)

            val tagRect = RectF(rect.left + unit * 0.025f, rect.top + unit * 0.025f, rect.left + unit * 0.145f, rect.bottom - unit * 0.025f)
            canvas.drawRoundRect(tagRect, unit * 0.03f, unit * 0.03f, fill.apply { color = if (idx % 2 == 0) ORANGE_BADGE else GOLD_FILL })
            val numP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (idx % 2 == 0) Color.WHITE else INK_COLOR; textSize = unit * 0.068f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER
            }
            val gujNum = listOf("૧", "૨", "૩", "૪").getOrElse(idx) { "${idx + 1}" }
            canvas.drawText(gujNum, tagRect.centerX(), tagRect.centerY() + numP.textSize * 0.34f, numP)

            val chkR = unit * 0.055f; val chkCx = rect.right - chkR - unit * 0.035f; val chkCy = rect.centerY()
            val checkPop = easeOutBack(((rowAnim - 0.35f) / 0.65f).coerceIn(0f, 1f))
            canvas.save(); canvas.scale(checkPop, checkPop, chkCx, chkCy)
            canvas.drawCircle(chkCx, chkCy, chkR, fill.apply { color = GREEN_CHECK })
            canvas.drawPath(Path().apply {
                moveTo(chkCx - chkR * 0.42f, chkCy + chkR * 0.02f)
                lineTo(chkCx - chkR * 0.10f, chkCy + chkR * 0.34f)
                lineTo(chkCx + chkR * 0.44f, chkCy - chkR * 0.28f)
            }, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = strokeW * 1.1f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND })
            canvas.restore()

            val textLeft = tagRect.right + unit * 0.03f
            val availW = (chkCx - chkR - unit * 0.03f - textLeft).toInt().coerceAtLeast(40)
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = unit * 0.044f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            val layout = StaticLayout.Builder.obtain(rawItem, 0, rawItem.length, tp, availW).setAlignment(Layout.Alignment.ALIGN_NORMAL).setMaxLines(2).setEllipsize(android.text.TextUtils.TruncateAt.END).build()
            canvas.save(); canvas.translate(textLeft, rect.centerY() - layout.height * 0.5f); layout.draw(canvas); canvas.restore()
        }

        if (((sceneElapsedSec - 0.8f) / 0.5f).coerceIn(0f, 1f) > 0.05f) {
            drawPillBanner(canvas, w * 0.5f, h * 0.84f, w * 0.84f, unit, strokeW, GOLD_FILL, INK_COLOR, "⭐ હવે મહાવરા કસોટી આપીને તૈયારી ચકાસો!", totalTimeSec)
        }
    }

    private fun drawHeroTitlePop(canvas: Canvas, cx: Float, cy: Float, maxW: Float, unit: Float, strokeW: Float, badge: String, heroText: String, sceneElapsedSec: Float) {
        val pop = easeOutBack((sceneElapsedSec / 0.45f).coerceIn(0f, 1f))
        canvas.save(); canvas.scale(pop, pop, cx, cy)
        if (badge.isNotBlank()) {
            drawPillBanner(canvas, cx, cy - unit * 0.16f, maxW * 0.88f, unit * 0.85f, strokeW, ORANGE_BADGE, Color.WHITE, badge, 1f)
        }
        val cleanText = heroText.take(46)
        val wInt = maxW.toInt().coerceAtLeast(80)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = unit * 0.092f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.LEFT }
        val strokeTp = TextPaint(tp).apply { color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW * 3.0f; strokeJoin = Paint.Join.ROUND }
        val fillTp = TextPaint(tp).apply { color = GOLD_FILL }
        val sLayout = StaticLayout.Builder.obtain(cleanText, 0, cleanText.length, strokeTp, wInt).setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(3).setLineSpacing(0f, 1.08f).build()
        val fLayout = StaticLayout.Builder.obtain(cleanText, 0, cleanText.length, fillTp, wInt).setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(3).setLineSpacing(0f, 1.08f).build()
        canvas.save(); canvas.translate(cx - wInt * 0.5f, cy - fLayout.height * 0.35f); sLayout.draw(canvas); fLayout.draw(canvas); canvas.restore()
        canvas.restore()
    }

    private fun drawHeroStatCard(canvas: Canvas, cx: Float, cy: Float, maxW: Float, unit: Float, strokeW: Float, callout: String, subText: String, progress: Float, sceneElapsedSec: Float, showProgressBar: Boolean) {
        val pop = easeOutBack((sceneElapsedSec / 0.42f).coerceIn(0f, 1f))
        canvas.save(); canvas.scale(pop, pop, cx, cy)
        drawOutlinedCenteredText(canvas, callout.take(22), cx, cy - unit * 0.04f, unit * 0.145f, GOLD_FILL, INK_COLOR, strokeW * 3.1f)
        if (showProgressBar) {
            val barW = maxW * 0.80f; val barH = unit * 0.042f
            val barRect = RectF(cx - barW * 0.5f, cy + unit * 0.03f, cx + barW * 0.5f, cy + unit * 0.03f + barH)
            canvas.drawRoundRect(barRect, barH * 0.5f, barH * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(210, 30, 27, 75) })
            val fillW = (barW * (0.15f + 0.85f * progress)).coerceIn(barH, barW)
            canvas.drawRoundRect(barRect.left, barRect.top, barRect.left + fillW, barRect.bottom, barH * 0.5f, barH * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GREEN_CHECK })
            canvas.drawRoundRect(barRect, barH * 0.5f, barH * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.7f })
        }
        if (subText.isNotBlank()) {
            drawPillBanner(canvas, cx, cy + unit * (if (showProgressBar) 0.135f else 0.09f), maxW, unit * 0.88f, strokeW, Color.argb(240, 255, 255, 255), INK_COLOR, subText.take(48), 1f)
        }
        canvas.restore()
    }

    private fun drawBoardNoteCard(canvas: Canvas, cx: Float, cy: Float, cardW: Float, unit: Float, strokeW: Float, text: String, sceneElapsedSec: Float) {
        if (text.isBlank()) return
        val pop = easeOutBack((sceneElapsedSec / 0.35f).coerceIn(0f, 1f))
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = INK_COLOR; textSize = unit * 0.048f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val innerW = (cardW - unit * 0.10f).toInt().coerceAtLeast(60)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, innerW).setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(2).setEllipsize(android.text.TextUtils.TruncateAt.END).build()
        val cardH = max(unit * 0.12f, layout.height + unit * 0.065f)
        val rect = RectF(cx - cardW * 0.5f, cy - cardH * 0.5f, cx + cardW * 0.5f, cy + cardH * 0.5f)
        canvas.save(); canvas.scale(pop, pop, cx, cy)
        canvas.drawRoundRect(rect.left + strokeW, rect.top + strokeW * 1.4f, rect.right + strokeW, rect.bottom + strokeW * 1.4f, unit * 0.04f, unit * 0.04f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(75, 15, 23, 42) })
        canvas.drawRoundRect(rect, unit * 0.04f, unit * 0.04f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFBEB") })
        canvas.drawRoundRect(rect, unit * 0.04f, unit * 0.04f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW })
        canvas.save(); canvas.translate(cx - innerW * 0.5f, rect.centerY() - layout.height * 0.5f); layout.draw(canvas); canvas.restore()
        canvas.restore()
    }

    private fun drawPillBanner(canvas: Canvas, cx: Float, cy: Float, maxW: Float, unit: Float, strokeW: Float, bgColor: Int, textColor: Int, text: String, sceneElapsedSec: Float) {
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColor; textSize = unit * 0.045f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        val clean = if (text.length > 34) text.take(32) + "…" else text
        val textW = tp.measureText(clean)
        val pillW = min(maxW, textW + unit * 0.11f)
        val pillH = unit * 0.095f
        val pop = easeOutBack((sceneElapsedSec / 0.35f).coerceIn(0f, 1f))
        canvas.save(); canvas.scale(pop, pop, cx, cy)
        val rect = RectF(cx - pillW * 0.5f, cy - pillH * 0.5f, cx + pillW * 0.5f, cy + pillH * 0.5f)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.85f })
        val scaledText = TextPaint(tp)
        val avail = (pillW - unit * 0.06f).coerceAtLeast(30f)
        if (textW > avail) scaledText.textSize *= (avail / textW)
        canvas.drawText(clean, cx, cy + scaledText.textSize * 0.34f, scaledText)
        canvas.restore()
    }

    private fun drawAnimatedDiagramFlowStrip(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        stripW: Float,
        unit: Float,
        strokeW: Float,
        concept: com.example.data.model.Scene3DConcept,
        timeSec: Float,
        progress: Float
    ) {
        val (formula, steps) = Ai3dConceptKnowledge.getDiagramFormulaRibbon(concept)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK_COLOR; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.75f
        }
        // Formula ribbon pill
        val formH = unit * 0.072f
        val formRect = RectF(cx - stripW * 0.48f, cy - unit * 0.088f, cx + stripW * 0.48f, cy - unit * 0.088f + formH)
        canvas.drawRoundRect(formRect, formH * 0.5f, formH * 0.5f, fill.apply { color = Color.argb(235, 15, 23, 42) })
        canvas.drawRoundRect(formRect, formH * 0.5f, formH * 0.5f, stroke.apply { color = GOLD_FILL })
        val formTp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD_FILL; textSize = unit * 0.036f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val safeFormula = if (formula.length > 38) formula.take(36) + "…" else formula
        canvas.drawText(safeFormula, cx, formRect.centerY() + formTp.textSize * 0.34f, formTp)

        // 3 animated pulsing flow nodes connected with arrows
        if (steps.size >= 3) {
            val activeStep = ((progress * 3.2f).toInt()).coerceIn(0, 2)
            val nodeW = stripW * 0.27f
            val nodeH = unit * 0.068f
            val nodeY = cy + unit * 0.01f
            val xs = floatArrayOf(cx - stripW * 0.33f, cx, cx + stripW * 0.33f)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = unit * 0.034f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val arrowP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = GOLD_FILL; style = Paint.Style.STROKE; strokeWidth = strokeW * 0.85f
                strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
            }
            for (i in 0..2) {
                val isLit = i == activeStep
                val pulse = if (isLit) 1.06f + 0.03f * sin(timeSec * 8f) else 1f
                canvas.save()
                canvas.scale(pulse, pulse, xs[i], nodeY + nodeH * 0.5f)
                val nr = RectF(xs[i] - nodeW * 0.5f, nodeY, xs[i] + nodeW * 0.5f, nodeY + nodeH)
                canvas.drawRoundRect(nr, unit * 0.025f, unit * 0.025f, fill.apply {
                    color = if (isLit) GOLD_FILL else Color.argb(235, 241, 245, 249)
                })
                canvas.drawRoundRect(nr, unit * 0.025f, unit * 0.025f, stroke.apply {
                    color = if (isLit) INK_COLOR else Color.parseColor("#64748B")
                })
                tp.color = if (isLit) INK_COLOR else Color.parseColor("#0F172A")
                val label = steps[i].take(12)
                canvas.drawText(label, xs[i], nr.centerY() + tp.textSize * 0.35f, tp)
                canvas.restore()

                if (i < 2) {
                    val ax1 = xs[i] + nodeW * 0.52f
                    val ax2 = xs[i + 1] - nodeW * 0.52f
                    val ay = nodeY + nodeH * 0.5f
                    canvas.drawLine(ax1, ay, ax2, ay, arrowP)
                    canvas.drawLine(ax2 - unit * 0.014f, ay - unit * 0.012f, ax2, ay, arrowP)
                    canvas.drawLine(ax2 - unit * 0.014f, ay + unit * 0.012f, ax2, ay, arrowP)
                }
            }
        }
    }

    private fun drawKineticTopCaption(canvas: Canvas, w: Float, topY: Float, unit: Float, text: String, progress: Float, strokeW: Float) {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return
        val visibleCount = max(2, ((progress * 1.18f + 0.14f) * words.size).toInt()).coerceAtMost(words.size)
        val activeWordIdx = (progress * words.size).toInt().coerceIn(0, visibleCount - 1)
        val visibleWords = words.take(visibleCount)
        val joined = visibleWords.joinToString(" ")
        val maxW = (w * 0.88f).toInt().coerceAtLeast(80)

        val spannable = android.text.SpannableString(joined)
        var cursor = 0
        visibleWords.forEachIndexed { idx, word ->
            val end = cursor + word.length
            if (idx == activeWordIdx) {
                spannable.setSpan(
                    android.text.style.ForegroundColorSpan(GOLD_FILL),
                    cursor, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            cursor = end + 1
        }

        val strokeTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK_COLOR; textSize = unit * 0.064f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            style = Paint.Style.STROKE; strokeWidth = strokeW * 2.5f; strokeJoin = Paint.Join.ROUND
        }
        val fillTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = unit * 0.064f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sLayout = StaticLayout.Builder.obtain(joined, 0, joined.length, strokeTp, maxW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(3).setLineSpacing(0f, 1.08f).build()
        val fLayout = StaticLayout.Builder.obtain(spannable, 0, spannable.length, fillTp, maxW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(3).setLineSpacing(0f, 1.08f).build()
        canvas.save(); canvas.translate((w - maxW) * 0.5f, topY); sLayout.draw(canvas); fLayout.draw(canvas); canvas.restore()
    }

    private fun drawOutlinedCenteredText(canvas: Canvas, text: String, cx: Float, cy: Float, textSize: Float, fillColor: Int, strokeColor: Int, strokeWidth: Float) {
        canvas.drawText(text, cx, cy, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = strokeColor; this.textSize = textSize; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER; style = Paint.Style.STROKE; this.strokeWidth = strokeWidth; strokeJoin = Paint.Join.ROUND
        })
        canvas.drawText(text, cx, cy, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor; this.textSize = textSize; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER
        })
    }

    private fun drawCompactChapterBadge(canvas: Canvas, w: Float, h: Float, unit: Float, standard: String, subjectName: String, world: SceneWorldTheme, strokeW: Float) {
        val label = "$standard • $subjectName"
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = unit * 0.032f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val rect = RectF(w * 0.04f, h * 0.025f, min(w * 0.78f, w * 0.04f + tp.measureText(label) + unit * 0.07f), h * 0.025f + unit * 0.068f)
        canvas.drawRoundRect(rect, unit * 0.034f, unit * 0.034f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(190, 15, 23, 42) })
        canvas.drawRoundRect(rect, unit * 0.034f, unit * 0.034f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(180, 250, 204, 21); style = Paint.Style.STROKE; strokeWidth = strokeW * 0.55f })
        canvas.drawText(label, rect.left + unit * 0.035f, rect.centerY() + tp.textSize * 0.34f, tp)
    }

    private fun drawBottomStoryProgress(canvas: Canvas, w: Float, h: Float, progress: Float, unit: Float) {
        val barH = max(4f, unit * 0.012f)
        canvas.drawRect(0f, h - barH, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(110, 255, 255, 255) })
        canvas.drawRect(0f, h - barH, w * progress.coerceIn(0f, 1f), h, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD_FILL })
    }

    private fun easeOutBack(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return (1f + 2.70158f * (t - 1f).pow(3) + 1.70158f * (t - 1f).pow(2)).coerceAtLeast(0.05f)
    }
}
