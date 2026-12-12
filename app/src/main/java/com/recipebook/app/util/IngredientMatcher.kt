package com.recipebook.app.util

import com.recipebook.app.data.entity.RecipeWithIngredients

data class RecipeMatchResult(
    val recipeWithIngredients: RecipeWithIngredients,
    val matchedIngredients: List<String>,
    val missingIngredients: List<String>,
    val matchRatio: Float
)

object IngredientMatcher {

    val DEFAULT_CUISINES = listOf(
        "家常菜", "川菜", "粤菜", "湘菜", "东北菜", "减脂餐", "日韩料理", "西餐", "甜品饮品", "其他"
    )

    private val BASE_SEASONINGS = setOf(
        "油", "食用油", "色拉油", "植物油", "橄榄油",
        "盐", "食盐", "糖", "白糖", "冰糖",
        "生抽", "老抽", "酱油", "醋", "陈醋", "米醋",
        "料酒", "淀粉", "水淀粉", "胡椒粉", "白胡椒", "黑胡椒",
        "鸡精", "味精", "水", "清水", "开水", "冷水"
    )

    private val SYNONYM_MAP = mapOf(
        "西红柿" to "番茄",
        "马铃薯" to "土豆",
        "洋芋" to "土豆",
        "柿子椒" to "青椒",
        "甜椒" to "青椒",
        "包菜" to "卷心菜",
        "圆白菜" to "卷心菜",
        "大蒜" to "蒜",
        "蒜瓣" to "蒜",
        "蒜末" to "蒜",
        "生姜" to "姜",
        "姜片" to "姜",
        "小葱" to "葱",
        "香葱" to "葱",
        "大葱" to "葱",
        "葱花" to "葱",
        "鸡翅中" to "鸡翅",
        "猪五花" to "五花肉",
        "肉末" to "猪肉末",
        "肉馅" to "猪肉末",
        "嫩豆腐" to "豆腐",
        "老豆腐" to "豆腐",
        "北豆腐" to "豆腐"
    )

    fun normalize(raw: String): String {
        val trimmed = raw.trim().lowercase()
        return SYNONYM_MAP[trimmed] ?: trimmed
    }

    fun matchRecipes(
        recipes: List<RecipeWithIngredients>,
        availableIngredients: List<String>,
        assumeBaseSeasonings: Boolean = true
    ): List<RecipeMatchResult> {
        val normalizedAvailable = availableIngredients
            .map { normalize(it) }
            .filter { it.isNotBlank() }
            .toSet()

        if (normalizedAvailable.isEmpty()) return emptyList()

        return recipes.mapNotNull { item ->
            val required = item.ingredients
            if (required.isEmpty()) return@mapNotNull null

            val effectiveRequired = if (assumeBaseSeasonings) {
                required.filterNot { BASE_SEASONINGS.contains(normalize(it.name)) }
            } else {
                required
            }

            if (effectiveRequired.isEmpty()) return@mapNotNull null

            val matched = mutableListOf<String>()
            val missing = mutableListOf<String>()

            for (ing in effectiveRequired) {
                val normIng = normalize(ing.name)
                val isHit = normalizedAvailable.any { avail ->
                    normIng == avail || normIng.contains(avail) || avail.contains(normIng)
                }
                if (isHit) {
                    matched.add(ing.name)
                } else {
                    missing.add(ing.name)
                }
            }

            if (matched.isEmpty()) return@mapNotNull null

            val ratio = matched.size.toFloat() / effectiveRequired.size.toFloat()
            RecipeMatchResult(
                recipeWithIngredients = item,
                matchedIngredients = matched,
                missingIngredients = missing,
                matchRatio = ratio
            )
        }.sortedWith(
            compareBy<RecipeMatchResult> { it.missingIngredients.size }
                .thenByDescending { it.matchRatio }
                .thenByDescending { it.matchedIngredients.size }
        )
    }
}
