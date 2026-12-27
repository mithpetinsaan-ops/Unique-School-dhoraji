package com.example.data.model

import com.squareup.moshi.JsonClass

enum class TeacherGender(
    val id: String,
    val gujaratiName: String,
    val roleLabel: String,
    val badgeEmoji: String
) {
    BOY(
        id = "BOY",
        gujaratiName = "સર",
        roleLabel = "Sir (Boy Teacher)",
        badgeEmoji = "👨‍🏫"
    ),
    GIRL(
        id = "GIRL",
        gujaratiName = "મેડમ",
        roleLabel = "Madam (Girl Teacher)",
        badgeEmoji = "👩‍🏫"
    );

    companion object {
        fun fromId(id: String): TeacherGender {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: BOY
        }
    }
}

enum class Scene3DConcept(
    val gujaratiTitle: String,
    val categoryTag: String
) {
    ATOM("૩D અણુ અને ઈલેક્ટ્રોન મોડેલ", "વિજ્ઞાન • રસાયણ"),
    CELL("૩D સજીવ કોષ અને અંગિકાઓ", "જીવવિજ્ઞાન"),
    HEART("૩D માનવ હૃદય અને રુધિરાભિસરણ", "જીવવિજ્ઞાન"),
    PLANT_PHOTOSYNTHESIS("૩D પ્રકાશસંશ્લેષણ અને વનસ્પતિ", "વનસ્પતિ વિજ્ઞાન"),
    CIRCUIT_ELECTRICITY("૩D વિદ્યુત પરિપથ અને ચુંબકત્વ", "ભૌતિક વિજ્ઞાન"),
    OPTICS_PRISM("૩D પ્રકાશ વક્રીભવન અને પ્રિઝમ", "પ્રકાશશાસ્ત્ર"),
    PYTHAGORAS_MATH("૩D પાયથાગોરસ અને ત્રિકોણ સાબિતી", "ગણિત • ભૂમિતિ"),
    GEOMETRY_3D("૩D ઘન, ગોલક અને નળાકાર આકારો", "ગણિત • ક્ષેત્રફળ-ઘનફળ"),
    GRAPH_ALGEBRA("૩D બહુપદી અને સમીકરણ આલેખ", "ગણિત • બીજગણિત"),
    EARTH_GLOBE("૩D પૃથ્વી ગોળો અને ભૂગોળ નકશો", "સામાજિક વિજ્ઞાન • ભૂગોળ"),
    MOUNTAIN_RIVER("૩D પર્વત, નદી અને જળચક્ર", "પર્યાવરણ • ભૂગોળ"),
    HERITAGE_MONUMENT("૩D ઐતિહાસિક સ્મારક અને વારસો", "ઇતિહાસ • વારસો"),
    BOOK_STORY("૩D સ્માર્ટ પાઠ્યપુસ્તક અને ભાષા", "ભાષા • સાહિત્ય")
}

enum class TeacherGesture {
    GREETING,
    POINTING,
    EXPLAINING,
    WALKING,
    CELEBRATING
}

enum class TeacherExpression {
    HAPPY,
    EXPLAINING,
    AMAZED,
    ENCOURAGING
}

enum class FilmCameraShot {
    AUTO,
    WIDE_ESTABLISHING,
    TEACHER_MEDIUM,
    CONCEPT_CLOSEUP,
    HERO_ORBIT,
    FINALE_CELEBRATION
}

enum class VideoVisualStyle(
    val id: String,
    val gujaratiLabel: String,
    val badgeEmoji: String,
    val aspectRatio: Float,
    val exportWidth: Int,
    val exportHeight: Int
) {
    STORYBOOK_REEL_9_16(
        id = "story916",
        gujaratiLabel = "સ્ટોરીબુક રીલ (9:16)",
        badgeEmoji = "📖",
        aspectRatio = 9f / 16f,
        exportWidth = 360,
        exportHeight = 640
    ),
    CLASSROOM_3D_16_9(
        id = "class3d169",
        gujaratiLabel = "3D ક્લાસરૂમ (16:9)",
        badgeEmoji = "🎬",
        aspectRatio = 16f / 9f,
        exportWidth = 640,
        exportHeight = 360
    );

    companion object {
        fun fromName(value: String?): VideoVisualStyle {
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) || it.id.equals(value, ignoreCase = true)
            } ?: STORYBOOK_REEL_9_16
        }
    }
}

enum class StorySceneTemplate {
    TITLE_INTRO,
    LOCATION_SETTING,
    MOVEMENT_JOURNEY,
    COMMUNITY_ACTION,
    BUILDING_PROGRESS,
    SCIENCE_MATH_DIAGRAM,
    CELEBRATION_FINALE,
    RECAP_CHECKLIST
}

enum class SkyMood {
    SUNSET,
    MORNING,
    DUSK,
    NIGHT_STARS,
    CELEBRATION
}

enum class SceneWorldTheme(
    val gujaratiLabel: String
) {
    MATH_GEOMETRY_STUDIO("ગણિત • ભૂમિતિ સ્ટુડિયો"),
    CHEMISTRY_LAB("રસાયણશાસ્ત્ર લેબ"),
    PHYSICS_TECH_STUDIO("ભૌતિક • સાયન્સ સ્ટુડિયો"),
    BIOLOGY_NATURE_LAB("જીવવિજ્ઞાન • પ્રકૃતિ લેબ"),
    GEOGRAPHY_EARTH_WORLD("ભૂગોળ • પૃથ્વી અને નદી"),
    HISTORY_HERITAGE_PALACE("ઇતિહાસ • સ્મારક વારસો"),
    COMMERCE_CITY_ECONOMY("અર્થશાસ્ત્ર • બજાર અને શહેર"),
    LITERATURE_LIBRARY("ભાષા • સાહિત્ય લાઇબ્રેરી"),
    ROBOTICS_CYBER_LAB("ટેક્નોલોજી • રોબોટિક્સ લેબ"),
    VILLAGE_RAILWAY("ગ્રામ્ય • રેલવે અને મુસાફરી");

    companion object {
        fun fromName(value: String?): SceneWorldTheme {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
                ?: LITERATURE_LIBRARY
        }
    }
}

enum class SceneHeroProp {
    GEOMETRY_SHAPES,
    MOLECULE_FLASK,
    ELECTRIC_WAVE,
    DNA_LEAF,
    SOLAR_ORBIT,
    WATER_RIVER,
    HERITAGE_ARCH,
    RISING_CHART,
    OPEN_BOOK_PAGES,
    ROBOT,
    FIREWORKS,
    TRAIN;

    companion object {
        fun fromName(value: String?): SceneHeroProp {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
                ?: OPEN_BOOK_PAGES
        }
    }
}

@JsonClass(generateAdapter = true)
data class Lesson3DScene(
    val sceneIndex: Int,
    val sceneTitle: String,
    val narrationGujarati: String,
    val subtitleGujarati: String,
    val boardBullet: String,
    val conceptType: String,
    val gesture: String = TeacherGesture.EXPLAINING.name,
    val expression: String = TeacherExpression.HAPPY.name,
    val cameraShot: String = FilmCameraShot.AUTO.name,
    val durationSeconds: Int = 5,
    val storyTemplate: String = StorySceneTemplate.LOCATION_SETTING.name,
    val heroCallout: String = "",
    val pillBadge: String = "",
    val skyMood: String = SkyMood.SUNSET.name,
    val checklistItems: List<String> = emptyList(),
    val worldTheme: String = SceneWorldTheme.LITERATURE_LIBRARY.name,
    val heroProp: String = SceneHeroProp.OPEN_BOOK_PAGES.name
) {
    fun resolvedConcept(): Scene3DConcept {
        return Scene3DConcept.entries.firstOrNull { it.name == conceptType } ?: Scene3DConcept.BOOK_STORY
    }

    fun resolvedGesture(): TeacherGesture {
        return TeacherGesture.entries.firstOrNull { it.name == gesture } ?: TeacherGesture.EXPLAINING
    }

    fun resolvedExpression(): TeacherExpression {
        return TeacherExpression.entries.firstOrNull { it.name == expression } ?: TeacherExpression.HAPPY
    }

    fun resolvedCameraShot(): FilmCameraShot {
        val explicit = FilmCameraShot.entries.firstOrNull { it.name == cameraShot } ?: FilmCameraShot.AUTO
        if (explicit != FilmCameraShot.AUTO) return explicit
        return when (sceneIndex) {
            0 -> FilmCameraShot.WIDE_ESTABLISHING
            1 -> FilmCameraShot.CONCEPT_CLOSEUP
            2 -> FilmCameraShot.TEACHER_MEDIUM
            3 -> FilmCameraShot.HERO_ORBIT
            else -> FilmCameraShot.FINALE_CELEBRATION
        }
    }

    fun resolvedStoryTemplate(): StorySceneTemplate {
        return StorySceneTemplate.entries.firstOrNull { it.name == storyTemplate }
            ?: when (sceneIndex) {
                0 -> StorySceneTemplate.TITLE_INTRO
                else -> StorySceneTemplate.LOCATION_SETTING
            }
    }

    fun resolvedSkyMood(): SkyMood {
        return SkyMood.entries.firstOrNull { it.name == skyMood } ?: SkyMood.SUNSET
    }

    fun resolvedWorldTheme(): SceneWorldTheme {
        return SceneWorldTheme.fromName(worldTheme)
    }

    fun resolvedHeroProp(): SceneHeroProp {
        return SceneHeroProp.fromName(heroProp)
    }
}

@JsonClass(generateAdapter = true)
data class Ai3dLessonPlan(
    val lessonKey: String,
    val standard: String,
    val subjectId: String,
    val subjectName: String,
    val chapterId: String,
    val chapterTitle: String,
    val teacherGender: String,
    val primaryConcept: String,
    val verifiedSourceSummary: String,
    val scenes: List<Lesson3DScene>,
    val aiBackendUsed: String,
    val remoteVideoUrl: String = "",
    val hasBakedVoice: Boolean = false,
    val videoStyle: String = VideoVisualStyle.STORYBOOK_REEL_9_16.name,
    val worldTheme: String = SceneWorldTheme.LITERATURE_LIBRARY.name
) {
    val totalDurationSeconds: Int
        get() = scenes.sumOf { it.durationSeconds.coerceAtLeast(3) }.coerceAtLeast(1)

    fun resolvedVideoStyle(): VideoVisualStyle {
        return VideoVisualStyle.fromName(videoStyle)
    }

    fun resolvedWorldTheme(): SceneWorldTheme {
        return SceneWorldTheme.fromName(worldTheme)
    }
}
