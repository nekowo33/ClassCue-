package com.group1.classcue.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group1.classcue.ui.screens.DetailsScreen
import com.group1.classcue.ui.screens.EditClassScreen
import com.group1.classcue.ui.screens.HomeScreen
import com.group1.classcue.ui.screens.PermissionScreen
import com.group1.classcue.ui.screens.ScheduleScreen
import com.group1.classcue.ui.screens.SearchScreen
import com.group1.classcue.ui.screens.SettingsScreen
import com.group1.classcue.ui.screens.SplashScreen
import com.group1.classcue.ui.screens.WelcomeScreen

/** Screen names ("routes"). These are the arrows from our Figma prototype. */
object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val PERMISSION = "permission"
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ADD = "add"
    const val EDIT = "edit/{id}"
    const val DETAILS = "details/{id}"
    fun edit(id: Long) = "edit/$id"
    fun details(id: Long) = "details/$id"
}

/** Switch between the 3 bottom-bar tabs without piling up the back stack. */
fun NavHostController.goToTab(tab: Tab) {
    val route = when (tab) {
        Tab.HOME -> Routes.HOME
        Tab.SCHEDULE -> Routes.SCHEDULE
        Tab.SETTINGS -> Routes.SETTINGS
    }
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun ClassCueNavHost(openSubjectId: Long?, onOpenedSubject: () -> Unit) {
    val nav = rememberNavController()
    val vm: AppViewModel = viewModel()
    val start = if (vm.onboardingDone) Routes.HOME else Routes.SPLASH

    NavHost(navController = nav, startDestination = start) {
        // First launch only: Splash -> Welcome -> Allow reminders -> Home
        composable(Routes.SPLASH) {
            SplashScreen(onDone = {
                nav.navigate(Routes.WELCOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes.WELCOME) {
            WelcomeScreen(onGetStarted = { nav.navigate(Routes.PERMISSION) })
        }
        composable(Routes.PERMISSION) {
            PermissionScreen(onDone = {
                vm.finishOnboarding()
                nav.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } }
            })
        }

        // Main screens
        composable(Routes.HOME) { HomeScreen(vm, nav) }
        composable(Routes.SCHEDULE) { ScheduleScreen(vm, nav) }
        composable(Routes.SEARCH) { SearchScreen(vm, nav) }
        composable(Routes.SETTINGS) { SettingsScreen(vm, nav) }
        composable(Routes.ADD) { EditClassScreen(vm, nav, subjectId = 0L) }
        composable(Routes.EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
            EditClassScreen(vm, nav, subjectId = it.arguments!!.getLong("id"))
        }
        composable(Routes.DETAILS, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
            DetailsScreen(vm, nav, subjectId = it.arguments!!.getLong("id"))
        }
    }

    // Tapped a reminder notification -> open that class.
    LaunchedEffect(openSubjectId) {
        if (openSubjectId != null && vm.onboardingDone) {
            nav.navigate(Routes.details(openSubjectId)) { launchSingleTop = true }
            onOpenedSubject()
        }
    }
}
