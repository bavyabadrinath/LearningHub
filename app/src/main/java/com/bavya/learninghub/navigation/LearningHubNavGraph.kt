package com.bavya.learninghub.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bavya.learninghub.navigation.LearningHubDestinations.COURSE_SCREEN_ROUTE
import com.bavya.learninghub.ui.course.CourseScreen
import com.bavya.learninghub.ui.transcription.TranscriptionScreen

@Composable
fun LearningHubNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = COURSE_SCREEN_ROUTE,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(LearningHubDestination.CourseScreen.routeWithArgs) {
            CourseScreen(
                onNavigateToTranscription = {
                    navController.navigate(LearningHubDestination.TranscriptionScreen.routeBase)
                }
            )
        }
        composable(
            route = LearningHubDestination.TranscriptionScreen.routeWithArgs,
            arguments = LearningHubDestination.TranscriptionScreen.arguments
        ) {
            TranscriptionScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }

}