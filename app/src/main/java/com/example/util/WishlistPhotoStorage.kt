package com.example.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

object WishlistPhotoStorage {
    private const val DIR_NAME = "wishlist_photos"

    fun copyFromUri(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val destFile = File(dir, "wish_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            if (destFile.length() > 0L) destFile.absolutePath else null
        }.getOrNull()
    }

    fun createCameraTempUri(context: Context): Pair<Uri, File> {
        val cacheDir = File(context.cacheDir, "camera_temp").apply { mkdirs() }
        val tempFile = File(cacheDir, "cam_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile,
        )
        return uri to tempFile
    }

    fun persistCameraFile(context: Context, tempFile: File): String? {
        if (!tempFile.exists() || tempFile.length() == 0L) return null
        val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
        val destFile = File(dir, "wish_${UUID.randomUUID()}.jpg")
        tempFile.copyTo(destFile, overwrite = true)
        tempFile.delete()
        return destFile.absolutePath
    }

    fun deletePhotoIfManaged(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val f = File(path)
            if (f.exists() && f.parentFile?.name == DIR_NAME) {
                f.delete()
            }
        }
    }
}
