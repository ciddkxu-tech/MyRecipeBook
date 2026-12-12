package com.recipebook.app.ui.screens

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.recipebook.app.data.entity.RecipeWithIngredients
import com.recipebook.app.ui.theme.InkMuted
import com.recipebook.app.ui.theme.WarmTerracotta
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val WHEEL_COLORS = listOf(
    Color(0xFFF4A261),
    Color(0xFFE76F51),
    Color(0xFFE9C46A),
    Color(0xFF2A9D8F),
    Color(0xFFF28482),
    Color(0xFF84A59D)
)

@Composable
fun LuckyWheelScreen(
    recipes: List<RecipeWithIngredients>,
    onOpenRecipe: (Long) -> Unit
) {
    var selectedCuisine by remember { mutableStateOf("全部") }
    var isSpinning by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf<RecipeWithIngredients?>(null) }

    val cuisines = remember(recipes) {
        listOf("全部") + recipes.map { it.recipe.cuisine }.distinct()
    }

    val candidates = remember(recipes, selectedCuisine) {
        val list = if (selectedCuisine == "全部") recipes else recipes.filter { it.recipe.cuisine == selectedCuisine }
        if (list.size > 12) list.shuffled().take(12) else list
    }

    val rotationAnim = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    fun spinWheel() {
        if (isSpinning || candidates.isEmpty()) return
        isSpinning = true
        coroutineScope.launch {
            val extraSpins = 360f * Random.nextInt(5, 8)
            val randomOffset = Random.nextFloat() * 360f
            val targetAngle = rotationAnim.value + extraSpins + randomOffset
            rotationAnim.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(durationMillis = 3200, easing = FastOutSlowInEasing)
            )
            val normalized = ((270f - (rotationAnim.value % 360f)) + 360f) % 360f
            val sliceAngle = 360f / candidates.size
            val index = (normalized / sliceAngle).toInt().coerceIn(0, candidates.lastIndex)
            winner = candidates[index]
            isSpinning = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "今天吃什么？",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "按菜系筛选后转动转盘，帮你快速做决定",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(cuisines) { cuisine ->
                FilterChip(
                    selected = selectedCuisine == cuisine,
                    onClick = { if (!isSpinning) selectedCuisine = cuisine },
                    label = { Text(cuisine) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (candidates.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("当前分类下还没有菜谱，先去菜谱库录入几道吧", color = InkMuted)
            }
        } else {
            Canvas(modifier = Modifier.size(width = 28.dp, height = 22.dp)) {
                val path = Path().apply {
                    moveTo(size.width / 2f, size.height)
                    lineTo(0f, 0f)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(path, color = WarmTerracotta)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val sliceAngle = 360f / candidates.size

                    rotate(degrees = rotationAnim.value, pivot = center) {
                        candidates.forEachIndexed { index, item ->
                            val startAngle = index * sliceAngle
                            val sliceColor = WHEEL_COLORS[index % WHEEL_COLORS.size]

                            drawArc(
                                color = sliceColor,
                                startAngle = startAngle,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2f, radius * 2f)
                            )

                            val midAngleRad = Math.toRadians((startAngle + sliceAngle / 2f).toDouble())
                            val textRadius = radius * 0.62f
                            val tx = center.x + (textRadius * cos(midAngleRad)).toFloat()
                            val ty = center.y + (textRadius * sin(midAngleRad)).toFloat()

                            val label = item.recipe.name.let {
                                if (it.length > 5) it.take(4) + "…" else it
                            }

                            drawContext.canvas.nativeCanvas.apply {
                                save()
                                translate(tx, ty)
                                rotate(startAngle + sliceAngle / 2f)
                                val paint = Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    textSize = 36f
                                    isAntiAlias = true
                                    textAlign = Paint.Align.CENTER
                                    isFakeBoldText = true
                                }
                                drawText(label, 0f, 12f, paint)
                                restore()
                            }
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(74.dp),
                    onClick = { spinWheel() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isSpinning) "抽取中" else "开始!",
                            color = WarmTerracotta,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = { spinWheel() },
                enabled = !isSpinning,
                colors = ButtonDefaults.buttonColors(containerColor = WarmTerracotta),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(50.dp)
            ) {
                Text(
                    text = if (isSpinning) "转盘转动中..." else "随机选一道菜",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (winner != null) {
        val result = winner!!
        AlertDialog(
            onDismissRequest = { winner = null },
            title = { Text("今天就吃：${result.recipe.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val imgPath = result.recipe.imagePath
                    if (!imgPath.isNullOrBlank() && File(imgPath).exists()) {
                        AsyncImage(
                            model = File(imgPath),
                            contentDescription = result.recipe.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Text("菜系：${result.recipe.cuisine} · 约 ${result.recipe.prepMinutes} 分钟")
                    Text(
                        text = "主要食材：" + result.ingredients.joinToString("、") { it.name },
                        color = InkMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Row {
                    TextButton(
                        onClick = {
                            winner = null
                            spinWheel()
                        }
                    ) {
                        Text("再转一次")
                    }
                    Button(
                        onClick = {
                            val id = result.recipe.id
                            winner = null
                            onOpenRecipe(id)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarmTerracotta)
                    ) {
                        Text("去看看做法")
                    }
                }
            }
        )
    }
}
