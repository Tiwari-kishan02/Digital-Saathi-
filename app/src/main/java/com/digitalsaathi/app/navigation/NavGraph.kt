package com.digitalsaathi.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.screens.AchievementsScreen
import com.digitalsaathi.app.ui.screens.ComputerBasicsScreen
import com.digitalsaathi.app.ui.screens.DashboardScreen
import com.digitalsaathi.app.ui.screens.DesktopSkillsScreen
import com.digitalsaathi.app.ui.screens.FilesFoldersScreen
import com.digitalsaathi.app.ui.screens.FinalQuizScreen
import com.digitalsaathi.app.ui.screens.HelpScreen
import com.digitalsaathi.app.ui.screens.InternetBasicsScreen
import com.digitalsaathi.app.ui.screens.InternetSafetyScreen
import com.digitalsaathi.app.ui.screens.KeyboardSkillsScreen
import com.digitalsaathi.app.ui.screens.MouseSkillsScreen
import com.digitalsaathi.app.ui.screens.ProgressScreen
import com.digitalsaathi.app.ui.screens.ShortcutsScreen
import com.digitalsaathi.app.ui.screens.SplashScreen
import com.digitalsaathi.app.ui.screens.WordProcessingScreen

/**
 * Route names. All 10 modules, the Dashboard, and the Progress /
 * Achievements / Help screens are wired up -- the app is feature-complete
 * per the CEP brief.
 */
object Routes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val COMPUTER_BASICS = "module/computer_basics"
    const val MOUSE_SKILLS = "module/mouse_skills"
    const val KEYBOARD_SKILLS = "module/keyboard_skills"
    const val DESKTOP_SKILLS = "module/desktop_skills"
    const val FILES_FOLDERS = "module/files_folders"
    const val WORD_PROCESSING = "module/word_processing"
    const val INTERNET_BASICS = "module/internet_basics"
    const val INTERNET_SAFETY = "module/internet_safety"
    const val SHORTCUTS = "module/shortcuts"
    const val FINAL_QUIZ = "module/final_quiz"
    const val PROGRESS = "progress"
    const val ACHIEVEMENTS = "achievements"
    const val HELP = "help"
}

@Composable
fun DigitalSaathiNavGraph(progressRepository: ProgressRepository) {
    val navController: NavHostController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(
                onStartClick = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                progressRepository = progressRepository,
                onModuleClick = { moduleId ->
                    when (moduleId) {
                        "computer_basics" -> navController.navigate(Routes.COMPUTER_BASICS)
                        "mouse_skills" -> navController.navigate(Routes.MOUSE_SKILLS)
                        "keyboard_skills" -> navController.navigate(Routes.KEYBOARD_SKILLS)
                        "desktop_skills" -> navController.navigate(Routes.DESKTOP_SKILLS)
                        "files_folders" -> navController.navigate(Routes.FILES_FOLDERS)
                        "word_processing" -> navController.navigate(Routes.WORD_PROCESSING)
                        "internet_basics" -> navController.navigate(Routes.INTERNET_BASICS)
                        "internet_safety" -> navController.navigate(Routes.INTERNET_SAFETY)
                        "shortcuts" -> navController.navigate(Routes.SHORTCUTS)
                        "final_quiz" -> navController.navigate(Routes.FINAL_QUIZ)
                    }
                },
                onProgressClick = { navController.navigate(Routes.PROGRESS) },
                onAchievementsClick = { navController.navigate(Routes.ACHIEVEMENTS) },
                onHelpClick = { navController.navigate(Routes.HELP) }
            )
        }

        composable(Routes.COMPUTER_BASICS) {
            ComputerBasicsScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.MOUSE_SKILLS) {
            MouseSkillsScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.KEYBOARD_SKILLS) {
            KeyboardSkillsScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.DESKTOP_SKILLS) {
            DesktopSkillsScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.FILES_FOLDERS) {
            FilesFoldersScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.WORD_PROCESSING) {
            WordProcessingScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.INTERNET_BASICS) {
            InternetBasicsScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.INTERNET_SAFETY) {
            InternetSafetyScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.SHORTCUTS) {
            ShortcutsScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.FINAL_QUIZ) {
            FinalQuizScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.PROGRESS) {
            ProgressScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.ACHIEVEMENTS) {
            AchievementsScreen(
                progressRepository = progressRepository,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.HELP) {
            HelpScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
