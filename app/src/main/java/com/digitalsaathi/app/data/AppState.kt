package com.digitalsaathi.app.data

/**
 * Every learning module in the app, in the fixed order they appear on
 * the dashboard. The `id` is the stable key used for DataStore persistence,
 * so do not rename existing ids once students have started using the app.
 */
enum class ModuleId(val id: String, val displayName: String, val emoji: String) {
    COMPUTER_BASICS("computer_basics", "Computer Basics", "💻"),
    MOUSE_SKILLS("mouse_skills", "Mouse Skills", "🖱"),
    KEYBOARD_SKILLS("keyboard_skills", "Keyboard Skills", "⌨"),
    DESKTOP_SKILLS("desktop_skills", "Desktop Skills", "🖥"),
    FILES_FOLDERS("files_folders", "Files & Folders", "📁"),
    WORD_PROCESSING("word_processing", "Word Processing", "📝"),
    INTERNET_BASICS("internet_basics", "Internet Basics", "🌐"),
    INTERNET_SAFETY("internet_safety", "Internet Safety", "🔐"),
    SHORTCUTS("shortcuts", "Keyboard Shortcuts", "⚡"),
    FINAL_QUIZ("final_quiz", "Final Quiz", "🏆")
}

/**
 * The 7 gamification levels, unlocked by cumulative XP.
 * Threshold = minimum total XP required to reach that level.
 *
 * Rescaled against actual earnable XP: 9 regular modules award 20 XP
 * each (180 total) and the Final Quiz awards 50 XP, for a maximum of
 * 230 XP. Thresholds are spaced across that real range so every level,
 * including the top one, is reachable through normal play.
 */
enum class AppLevel(val levelNumber: Int, val title: String, val xpThreshold: Int) {
    LEVEL_1(1, "Computer Explorer", 0),
    LEVEL_2(2, "Mouse Master", 20),
    LEVEL_3(3, "Keyboard Hero", 60),
    LEVEL_4(4, "File Manager", 100),
    LEVEL_5(5, "Internet Explorer", 140),
    LEVEL_6(6, "Cyber Safety Champion", 180),
    LEVEL_7(7, "Computer Expert", 230);

    companion object {
        fun forXp(xp: Int): AppLevel =
            values().lastOrNull { xp >= it.xpThreshold } ?: LEVEL_1

        fun next(current: AppLevel): AppLevel? =
            values().getOrNull(current.levelNumber) // levelNumber is 1-indexed, array is 0-indexed
    }
}

/**
 * Snapshot of the student's overall progress, loaded from and saved to
 * DataStore by [ProgressRepository]. Kept as one immutable object so the
 * whole UI can observe a single source of truth.
 */
data class AppState(
    val totalXp: Int = 0,
    val completedModules: Set<String> = emptySet(),
    val moduleProgressPercent: Map<String, Int> = emptyMap(),
    val earnedBadges: Set<String> = emptySet(),
    val finalQuizBestScorePercent: Int? = null
) {
    val currentLevel: AppLevel get() = AppLevel.forXp(totalXp)

    val nextLevel: AppLevel? get() = AppLevel.next(currentLevel)

    /** 0f-1f progress from the current level's threshold toward the next one. */
    val levelProgressFraction: Float
        get() {
            val next = nextLevel ?: return 1f
            val span = next.xpThreshold - currentLevel.xpThreshold
            if (span <= 0) return 1f
            return ((totalXp - currentLevel.xpThreshold).toFloat() / span).coerceIn(0f, 1f)
        }

    fun isModuleComplete(module: ModuleId): Boolean =
        completedModules.contains(module.id)

    fun progressFor(module: ModuleId): Int =
        moduleProgressPercent[module.id] ?: 0

    val overallCompletionPercent: Int
        get() {
            val total = ModuleId.values().size
            val done = completedModules.size
            return if (total == 0) 0 else (done * 100) / total
        }
}
