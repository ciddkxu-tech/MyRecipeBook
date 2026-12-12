package com.recipebook.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.recipebook.app.data.entity.RecipeEntity
import com.recipebook.app.data.entity.RecipeWithIngredients
import com.recipebook.app.ui.theme.InkMuted
import com.recipebook.app.ui.theme.WarmTerracotta
import com.recipebook.app.util.ImageStorageHelper
import com.recipebook.app.util.IngredientMatcher
import java.io.File

private data class IngredientRowState(
    var name: String = "",
    var amount: String = ""
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeEditScreen(
    existingRecipe: RecipeWithIngredients?,
    onBack: () -> Unit,
    onSave: (RecipeEntity, List<Pair<String, String>>) -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var cuisine by remember { mutableStateOf("家常菜") }
    var imagePath by remember { mutableStateOf<String?>(null) }
    var prepMinutesText by remember { mutableStateOf("20") }
    var difficulty by remember { mutableStateOf("简单") }
    var steps by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val ingredients = remember { mutableStateListOf(IngredientRowState()) }

    LaunchedEffect(existingRecipe?.recipe?.id) {
        if (existingRecipe != null) {
            name = existingRecipe.recipe.name
            cuisine = existingRecipe.recipe.cuisine
            imagePath = existingRecipe.recipe.imagePath
            prepMinutesText = existingRecipe.recipe.prepMinutes.toString()
            difficulty = existingRecipe.recipe.difficulty
            steps = existingRecipe.recipe.steps
            ingredients.clear()
            if (existingRecipe.ingredients.isEmpty()) {
                ingredients.add(IngredientRowState())
            } else {
                existingRecipe.ingredients.forEach {
                    ingredients.add(IngredientRowState(it.name, it.amount))
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = ImageStorageHelper.copyUriToInternalStorage(context, uri)
            if (savedPath != null) {
                imagePath = savedPath
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existingRecipe == null) "录入新菜谱" else "编辑菜谱") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!imagePath.isNullOrBlank() && File(imagePath!!).exists()) {
                    AsyncImage(
                        model = File(imagePath!!),
                        contentDescription = "菜谱图片",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { imagePath = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                RoundedCornerShape(50)
                            )
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "移除图片")
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = WarmTerracotta,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("点击上传成品图片（可选）", color = InkMuted)
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMsg = null
                },
                label = { Text("菜名 *") },
                placeholder = { Text("例如：红烧排骨") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("所属菜系", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IngredientMatcher.DEFAULT_CUISINES.forEach { item ->
                    FilterChip(
                        selected = cuisine == item,
                        onClick = { cuisine = item },
                        label = { Text(item) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = prepMinutesText,
                    onValueChange = { prepMinutesText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("耗时(分钟)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                Column(modifier = Modifier.weight(1.5f)) {
                    Text("难度", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("简单", "中等", "挑战").forEach { diff ->
                            FilterChip(
                                selected = difficulty == diff,
                                onClick = { difficulty = diff },
                                label = { Text(diff) }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("所需食材 *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                OutlinedButton(
                    onClick = { ingredients.add(IngredientRowState()) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("加一项")
                }
            }

            ingredients.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = row.name,
                        onValueChange = {
                            ingredients[index] = row.copy(name = it)
                            errorMsg = null
                        },
                        placeholder = { Text("食材名，如 鸡蛋") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = row.amount,
                        onValueChange = { ingredients[index] = row.copy(amount = it) },
                        placeholder = { Text("用量，如 2个") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    if (ingredients.size > 1) {
                        IconButton(onClick = { ingredients.removeAt(index) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "删除食材")
                        }
                    }
                }
            }

            OutlinedTextField(
                value = steps,
                onValueChange = { steps = it },
                label = { Text("制作步骤") },
                placeholder = { Text("1. 备菜...\n2. 下锅翻炒...") },
                minLines = 4,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val validIngredients = ingredients
                        .filter { it.name.isNotBlank() }
                        .map { it.name.trim() to it.amount.trim() }

                    if (trimmedName.isEmpty()) {
                        errorMsg = "请填写菜名"
                        return@Button
                    }
                    if (validIngredients.isEmpty()) {
                        errorMsg = "请至少填写一项食材"
                        return@Button
                    }

                    val entity = RecipeEntity(
                        id = existingRecipe?.recipe?.id ?: 0L,
                        name = trimmedName,
                        cuisine = cuisine,
                        imagePath = imagePath,
                        steps = steps.trim(),
                        prepMinutes = prepMinutesText.toIntOrNull() ?: 20,
                        difficulty = difficulty,
                        createdAt = existingRecipe?.recipe?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(entity, validIngredients)
                },
                colors = ButtonDefaults.buttonColors(containerColor = WarmTerracotta),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("保存菜谱", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
