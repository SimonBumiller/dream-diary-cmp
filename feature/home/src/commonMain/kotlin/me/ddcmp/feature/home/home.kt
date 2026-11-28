package me.ddcmp.feature.home

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import me.bumiller.ddcmp.ui.common.biometric.navigateSecured
import me.bumiller.ddcmp.ui.common.biometric.securableComposable
import me.ddcmp.feature.dream.dream
import me.ddcmp.feature.dream.navigateToAddDream
import me.ddcmp.feature.dream.navigateToDreamDetail
import me.ddcmp.feature.dream.navigateToDreamList
import me.ddcmp.feature.emotion.emotion
import me.ddcmp.feature.emotion.navigateToEmotionList
import me.ddcmp.feature.home.entries.overview.OverviewEntry
import me.ddcmp.feature.home.navigation.HomeRoutes
import me.ddcmp.feature.person.navigateToPersonDetail
import me.ddcmp.feature.person.navigateToPersonList
import me.ddcmp.feature.person.person
import me.ddcmp.feature.stats.navigateToGlobalStats
import me.ddcmp.feature.stats.stats
import me.ddcmp.feature.tag.navigateToTagList
import me.ddcmp.feature.tag.tag

/**
 * Navigates to the overview route.
 */
public fun NavController.navigateToOverview(isOverviewLocked: Boolean): Unit =
    if (isOverviewLocked) navigateSecured(HomeRoutes.OverviewLocked)
    else navigate(HomeRoutes.Overview)

/**
 * Adds the home destinations to the navigation graph.
 */
public fun NavGraphBuilder.home(
    onGoToSettings: () -> Unit,
    onLoaded: () -> Unit,
    navController: NavController
) {
    stats(
        onGoToPerson = navController::navigateToPersonDetail,
        navController = navController
    )

    dream(
        goToPerson = navController::navigateToPersonDetail,
        navController = navController
    )

    person(
        goToDreamDetail = navController::navigateToDreamDetail,
        navController = navController
    )

    tag(
        navController = navController
    )

    emotion(
        navController = navController
    )

    val overviewCall = @Composable {
        OverviewEntry(
            onAddDream = navController::navigateToAddDream,
            onGoToSettings = onGoToSettings,
            onGoToEmotions = navController::navigateToEmotionList,
            onGoToStats = navController::navigateToGlobalStats,
            onGoToPersons = navController::navigateToPersonList,
            onGoToDreams = navController::navigateToDreamList,
            onGoToDreamDetail = navController::navigateToDreamDetail,
            onGoToTags = navController::navigateToTagList,
            onLoaded = onLoaded
        )
    }

    securableComposable<HomeRoutes.OverviewLocked>(navController) { overviewCall() }
    securableComposable<HomeRoutes.Overview>(navController) { overviewCall() }
}