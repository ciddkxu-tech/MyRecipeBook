package com.recipebook.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageStorageHelper {

    fun copyUriToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val imageDir = File(context.filesDir, "recipe_images")
            if (!imageDir.exists()) {
                imageDir.mkdirs()
            }
            val fileName = "recipe_${UUID.randomUUID()}.jpg"
            val destFile = File(imageDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteImageIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }
}
