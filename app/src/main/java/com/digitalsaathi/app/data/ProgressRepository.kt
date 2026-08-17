package com.digitalsaathi.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "digital_saathi_progress")

/**
 * All reads/writes of student progress go through here. Everything is
 * stored on-device via Jetpack DataStore — no network calls, no server,
 * so progress survives app restarts with zero internet dependency.
 */
class ProgressRepository(private val context: Context) {

    private object Keys {
        val TOTAL_XP = intPreferencesKey("total_xp")
        val COMPLETED_MODULES = stringSetPreferencesKey("completed_modules")
        val EARNED_BADGES = stringSetPreferencesKey("earned_badges")
        val FINAL_QUIZ_BEST = intPreferencesKey("final_quiz_best_score")
        // Per-module percent is stored as "moduleId:percent" strings inside
        // a string set, since DataStore Preferences has no native map type.
        val MODULE_PROGRESS = stringSetPreferencesKey("module_progress")
    }

    val stateFlow: Flow<AppState> = context.dataStore.data.map { prefs ->
        val moduleProgress = (prefs[Keys.MODULE_PROGRESS] ?: emptySet())
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
            }
            .toMap()

        AppState(
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            completedModules = prefs[Keys.COMPLETED_MODULES] ?: emptySet(),
            moduleProgressPercent = moduleProgress,
            earnedBadges = prefs[Keys.EARNED_BADGES] ?: emptySet(),
            finalQuizBestScorePercent = prefs[Keys.FINAL_QUIZ_BEST]
        )
    }

    suspend fun addXp(amount: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_XP] ?: 0
            prefs[Keys.TOTAL_XP] = current + amount
        }
    }

    suspend fun setModuleProgress(module: ModuleId, percent: Int) {
        context.dataStore.edit { prefs ->
            val existing = (prefs[Keys.MODULE_PROGRESS] ?: emptySet())
                .filterNot { it.startsWith("${module.id}:") }
                .toMutableSet()
            existing.add("${module.id}:${percent.coerceIn(0, 100)}")
            prefs[Keys.MODULE_PROGRESS] = existing
        }
    }

    suspend fun markModuleComplete(module: ModuleId, xpReward: Int) {
        context.dataStore.edit { prefs ->
            val completed = (prefs[Keys.COMPLETED_MODULES] ?: emptySet()).toMutableSet()
            val alreadyComplete = completed.contains(module.id)
            completed.add(module.id)
            prefs[Keys.COMPLETED_MODULES] = completed

            val progress = (prefs[Keys.MODULE_PROGRESS] ?: emptySet())
                .filterNot { it.startsWith("${module.id}:") }
                .toMutableSet()
            progress.add("${module.id}:100")
            prefs[Keys.MODULE_PROGRESS] = progress

            // Only award XP the first time a module is completed, so
            // replaying a finished module for practice doesn't inflate XP.
            if (!alreadyComplete) {
                val currentXp = prefs[Keys.TOTAL_XP] ?: 0
                prefs[Keys.TOTAL_XP] = currentXp + xpReward
            }
        }
    }

    suspend fun awardBadge(badgeId: String) {
        context.dataStore.edit { prefs ->
            val badges = (prefs[Keys.EARNED_BADGES] ?: emptySet()).toMutableSet()
            badges.add(badgeId)
            prefs[Keys.EARNED_BADGES] = badges
        }
    }

    suspend fun recordFinalQuizScore(percent: Int) {
        context.dataStore.edit { prefs ->
            val best = prefs[Keys.FINAL_QUIZ_BEST] ?: 0
            if (percent > best) {
                prefs[Keys.FINAL_QUIZ_BEST] = percent
            }
        }
    }
}
