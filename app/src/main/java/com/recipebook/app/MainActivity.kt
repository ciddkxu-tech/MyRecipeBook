package com.recipebook.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.recipebook.app.ui.RecipeBookApp
import com.recipebook.app.ui.theme.MyRecipeBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyRecipeBookTheme {
                RecipeBookApp()
            }
        }
    }
}
