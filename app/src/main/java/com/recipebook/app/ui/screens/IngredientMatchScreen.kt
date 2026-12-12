package com.recipebook.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.recipebook.app.data.entity.RecipeWithIngredients
import com.recipebook.app.ui.theme.HerbGreen
import com.recipebook.app.ui.theme.InkMuted
import com.recipebook.app.ui.theme.WarmAmber
import com.recipebook.app.ui.theme.WarmCardSurface
import com.recipebook.app.ui.theme.WarmTerracotta
import com.recipebook.app.util.IngredientMatcher
import com.recipebook.app.util.RecipeMatchResult
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngredientMatchScreen(
    recipes: List<RecipeWithIngredients>,
    onOpenRecipe: (Long) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var assumeBaseSeasonings by remember { mutableStateOf(true) }
    val selectedIngredients = remember { mutableStateListOf<String>() }

    val quickSuggestions = remember(recipes, selectedIngredients.size) {
        val defaults = listOf("鸡蛋", "番茄", "土豆", "鸡翅", "豆腐", "西兰花", "猪肉末", "蒜", "葱")
        val fromDb = recipes.flatMap { it.ingredients }.map { it.name }
        (fromDb + defaults)
            .distinct()
            .filterNot { selectedIngredients.contains(it) }
            .take(10)
    }

    val matchResults = remember(recipes, selectedIngredients.toList(), assumeBaseSeasonings) {
        IngredientMatcher.matchRecipes(
            recipes = recipes,
            availableIngredients = selectedIngredients,
            assumeBaseSeasonings = assumeBaseSeasonings
        )
    }

    fun addFromInput() {
        val parts = inputText.split("[,，、\\s]+".toRegex())
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        parts.forEach { item ->
            if (!selectedIngredients.contains(item)) {
                selectedIngredients.add(item)
            }
        }
        inputText = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "现有食材找菜",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "输入家里现有的材料，智能匹配你能做的菜",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("输入食材，如：番茄 鸡蛋") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { addFromInput() },
                colors = ButtonDefaults.buttonColors(containerColor = WarmTerracotta),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(54.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加")
            }
        }

        if (selectedIngredients.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                selectedIngredients.forEach { ing ->
                    InputChip(
                        selected = true,
                        onClick = { selectedIngredients.remove(ing) },
                        label = { Text(ing) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "移除",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }

        if (quickSuggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("快捷点选：", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                quickSuggestions.forEach { item ->
                    SuggestionChip(
                        onClick = {
                            if (!selectedIngredients.contains(item)) {
                                selectedIngredients.add(item)
                            }
                        },
                        label = { Text(item) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "默认已有基础调料（油盐酱醋等）",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
            Switch(
                checked = assumeBaseSeasonings,
                onCheckedChange = { assumeBaseSeasonings = it }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (selectedIngredients.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Kitchen,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("添加或点选食材后，立即为你推荐菜谱", color = InkMuted)
                }
            }
        } else if (matchResults.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂未匹配到包含这些食材的菜谱", color = InkMuted)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(matchResults, key = { it.recipeWithIngredients.recipe.id }) { result ->
                    MatchResultCard(
                        result = result,
                        onClick = { onOpenRecipe(result.recipeWithIngredients.recipe.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchResultCard(
    result: RecipeMatchResult,
    onClick: () -> Unit
) {
    val recipe = result.recipeWithIngredients.recipe
    val canCookNow = result.missingIngredients.isEmpty()

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = WarmCardSurface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imgPath = recipe.imagePath
            if (!imgPath.isNullOrBlank() && File(imgPath).exists()) {
                AsyncImage(
                    model = File(imgPath),
                    contentDescription = recipe.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = recipe.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (canCookNow) HerbGreen.copy(alpha = 0.15f) else WarmAmber.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            if (canCookNow) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = HerbGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "可直接做",
                                    color = HerbGreen,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = "还差 ${result.missingIngredients.size} 样",
                                    color = WarmTerracotta,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "已有：${result.matchedIngredients.joinToString("、")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = HerbGreen
                )
                if (!canCookNow) {
                    Text(
                        text = "缺少：${result.missingIngredients.joinToString("、")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }
        }
    }
}
