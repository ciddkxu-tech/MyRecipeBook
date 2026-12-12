package com.recipebook.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.recipebook.app.data.dao.RecipeDao
import com.recipebook.app.data.entity.RecipeEntity
import com.recipebook.app.data.entity.RecipeIngredientEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [RecipeEntity::class, RecipeIngredientEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "recipe_book.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { database ->
                                    seedSampleRecipes(database.recipeDao())
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedSampleRecipes(dao: RecipeDao) {
            if (dao.getRecipeCount() > 0) return

            dao.saveRecipeWithIngredients(
                RecipeEntity(
                    name = "番茄炒鸡蛋",
                    cuisine = "家常菜",
                    steps = "1. 番茄洗净切块，鸡蛋打入碗中加少许盐搅匀。\n2. 热锅倒油，倒入蛋液滑炒至凝固盛出备用。\n3. 锅留底油，放入番茄翻炒出汁，加少许白糖和盐调味。\n4. 倒回炒好的鸡蛋翻炒均匀，撒上葱花即可出锅。",
                    prepMinutes = 10,
                    difficulty = "简单"
                ),
                listOf("番茄" to "2个", "鸡蛋" to "3个", "葱" to "1根", "盐" to "适量", "糖" to "少许", "食用油" to "适量")
            )

            dao.saveRecipeWithIngredients(
                RecipeEntity(
                    name = "可乐鸡翅",
                    cuisine = "家常菜",
                    steps = "1. 鸡翅中两面划刀，冷水下锅加姜片和料酒焯水后捞出洗净。\n2. 锅中放少许油，鸡翅下锅煎至两面金黄。\n3. 倒入一罐可乐、两勺生抽和一勺老抽，大火烧开后转小火焖煮 15 分钟。\n4. 大火收汁至汤汁浓稠挂匀即可。",
                    prepMinutes = 25,
                    difficulty = "简单"
                ),
                listOf("鸡翅" to "8个", "可乐" to "1罐", "姜" to "3片", "生抽" to "2勺", "老抽" to "1勺", "料酒" to "1勺")
            )

            dao.saveRecipeWithIngredients(
                RecipeEntity(
                    name = "麻婆豆腐",
                    cuisine = "川菜",
                    steps = "1. 嫩豆腐切小块，放入加了少许盐的开水中焯烫 2 分钟捞出。\n2. 热锅凉油下猪肉末炒散，加入豆瓣酱和蒜末炒出红油。\n3. 加入适量清水烧开，放入豆腐轻推煮 3 分钟。\n4. 分两次淋入水淀粉勾芡，撒上花椒粉和葱花即可。",
                    prepMinutes = 20,
                    difficulty = "中等"
                ),
                listOf("豆腐" to "1块", "猪肉末" to "100克", "豆瓣酱" to "1大勺", "蒜" to "3瓣", "花椒粉" to "少许", "淀粉" to "1勺")
            )

            dao.saveRecipeWithIngredients(
                RecipeEntity(
                    name = "蒜蓉西兰花",
                    cuisine = "减脂餐",
                    steps = "1. 西兰花掰成小朵，用淡盐水浸泡 5 分钟后洗净。\n2. 烧开水加几滴油和盐，放入西兰花焯水 1 分钟捞出控水。\n3. 热锅下蒜末爆香，倒入西兰花大火快炒 30 秒，加盐和蚝油翻匀即可。",
                    prepMinutes = 12,
                    difficulty = "简单"
                ),
                listOf("西兰花" to "1颗", "蒜" to "4瓣", "蚝油" to "1勺", "盐" to "适量", "食用油" to "少许")
            )
        }
    }
}
