package com.example.flashcards.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost

import androidx.navigation.compose.rememberNavController
import com.example.flashcards.common.Constants
import com.example.flashcards.ui.coin_detail.ui_elements.CoinDetailScreen
import com.example.flashcards.ui.coin_list.ui_elements.CoinListScreen
import com.example.flashcards.ui.question_creation.ui_elements.QuestionCreationScreen
import com.example.flashcards.ui.theme.CryptoTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.compose.composable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CryptoTheme {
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
                            QuestionCreationScreen()
                        }
                        composable(
                            route = Screen.CoinListScreen.route
                        ) {
                            CoinListScreen(onItemClick = {
                                    navController.navigate(Screen.CoinDetailScreen.route + "/${it.id}")
                                }
                            )
                        }
                        composable(
                            route = Screen.CoinDetailScreen.route + "/{${Constants.PARAM_COIN_ID}}"
                        ) {
                            CoinDetailScreen()
                        }
                    }
                }
            }
        }
    }
}