package com.bavya.learninghub.navigation

import androidx.navigation.NamedNavArgument
import com.bavya.learninghub.navigation.LearningHubDestinations.COURSE_SCREEN_ROUTE
import com.bavya.learninghub.navigation.LearningHubDestinations.TRANSCRIPTION_SCREEN_ROUTE
import com.bavya.learninghub.navigation.LearningHubScreens.COURSE_SCREEN
import com.bavya.learninghub.navigation.LearningHubScreens.TRANSCRIPTION_SCREEN

private object LearningHubScreens {
    const val COURSE_SCREEN = "course"
    const val TRANSCRIPTION_SCREEN = "transcription_screen"
}

object LearningHubDestinations {
    const val COURSE_SCREEN_ROUTE = COURSE_SCREEN
    const val TRANSCRIPTION_SCREEN_ROUTE = TRANSCRIPTION_SCREEN
}

object NavArgKeys {
    const val UNIT_ID = "unitId"
    const val DAY_ID = "dayId"
}

sealed interface LearningHubDestination {
    val routeBase: String
    val routeWithArgs: String get() = routeBase
    val arguments: List<NamedNavArgument> get() = emptyList()

    data object CourseScreen : LearningHubDestination {
        override val routeBase: String = COURSE_SCREEN_ROUTE
    }

    data object TranscriptionScreen : LearningHubDestination {
        override val routeBase: String = TRANSCRIPTION_SCREEN_ROUTE
    }
}