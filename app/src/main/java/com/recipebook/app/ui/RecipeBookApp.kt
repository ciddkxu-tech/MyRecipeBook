package com.recipebook.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.recipebook.app.data.database.AppDatabase
import com.recipebook.app.ui.screens.IngredientMatchScreen
import com.recipebook.app.ui.screens.LuckyWheelScreen
import com.recipebook.app.ui.screens.RecipeDetailScreen
import com.recipebook.app.ui.screens.RecipeEditScreen
import com.recipebook.app.ui.screens.RecipeListScreen
import com.recipebook.app.util.ImageStorageHelper
import kotlinx.coroutines.launch

private sealed class BottomTab(val route: String, val label: String) {
    data object Recipes : BottomTab("recipes", "菜谱库")
    data object Wheel : BottomTab("wheel", "随机转盘")
    data object Match : BottomTab("match", "食材找菜")
}

@Composable
fun RecipeBookApp() {
    val context = LocalContext.current
    val dao = AppDatabase.getInstance(context).recipeDao()
    val allRecipes by dao.observeAllRecipesWithIngredients().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomTabs = listOf(BottomTab.Recipes, BottomTab.Wheel, BottomTab.Match)
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val icon = when (tab) {
                            BottomTab.Recipes -> Icons.Default.MenuBook
                            BottomTab.Wheel -> Icons.Default.Casino
                            BottomTab.Match -> Icons.Default.Kitchen
                        }
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(BottomTab.Recipes.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.Recipes.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.Recipes.route) {
                RecipeListScreen(
                    recipes = allRecipes,
                    onRecipeClick = { id -> navController.navigate("detail/$id") },
                    onAddClick = { navController.navigate("edit/0") }
                )
            }

            composable(BottomTab.Wheel.route) {
                LuckyWheelScreen(
                    recipes = allRecipes,
                    onOpenRecipe = { id -> navController.navigate("detail/$id") }
                )
            }

            composable(BottomTab.Match.route) {
                IngredientMatchScreen(
                    recipes = allRecipes,
                    onOpenRecipe = { id -> navController.navigate("detail/$id") }
                )
            }

            composable(
                route = "detail/{recipeId}",
                arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getLong("recipeId") ?: 0L
                val recipe by dao.observeRecipeById(recipeId).collectAsState(initial = null)
                RecipeDetailScreen(
                    recipeWithIngredients = recipe,
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate("edit/$id") },
                    onDelete = { item ->
                        coroutineScope.launch {
                            ImageStorageHelper.deleteImageIfExists(item.recipe.imagePath)
                            dao.deleteRecipeById(item.recipe.id)
                            navController.popBackStack()
                        }
                    }
                )
            }

            composable(
                route = "edit/{recipeId}",
                arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getLong("recipeId") ?: 0L
                val existingRecipe = if (recipeId > 0L) {
                    allRecipes.find { it.recipe.id == recipeId }
                } else {
                    null
                }
                RecipeEditScreen(
                    existingRecipe = existingRecipe,
                    onBack = { navController.popBackStack() },
                    onSave = { entity, ingredients ->
                        coroutineScope.launch {
                            dao.saveRecipeWithIngredients(entity, ingredients)
                            navController.popBackStack()
                        }
                    }
                )
            }
        }
    }
}
