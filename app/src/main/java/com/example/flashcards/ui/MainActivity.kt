package com.example.flashcards.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost

import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flashcards.common.Constants
import com.example.flashcards.ui.community_decks.ui_elements.CommunityDecksScreen
import com.example.flashcards.ui.question_creation.ui_elements.QuestionCreationScreen
import com.example.flashcards.ui.study.ui_elements.StudyScreen
import com.example.flashcards.ui.theme.FlashcardsTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.compose.composable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlashcardsTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = Screen.QuestionCreationScreen.route
                    ) {
                        composable(
                            route = Screen.QuestionCreationScreen.route
                        ) {
                            QuestionCreationScreen(
                                onStudySubject = { subjectId ->
                                    navController.navigate(
                                        Screen.StudyScreen.route + "/$subjectId"
                                    )
                                },
                                onBrowseSharedDecks = {
                                    navController.navigate(
                                        Screen.CommunityDecksScreen.route
                                    )
                                }
                            )
                        }
                        composable(
                            route = Screen.CommunityDecksScreen.route
                        ) {
                            CommunityDecksScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = Screen.StudyScreen.route + "/{${Constants.PARAM_SUBJECT_ID}}",
                            arguments = listOf(
                                navArgument(Constants.PARAM_SUBJECT_ID) { type = NavType.LongType }
                            )
                        ) { backStackEntry ->
                            val subjectId = backStackEntry.arguments
                                ?.getLong(Constants.PARAM_SUBJECT_ID) ?: 0L
                            StudyScreen(
                                subjectId = subjectId,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}