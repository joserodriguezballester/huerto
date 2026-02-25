

package com.example.jardineria2025.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.jardineria2025.BuildConfig // Importante para applicationId
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun createImageUri(context: Context): Uri? {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val imageFileName = "JPEG_${timeStamp}_"
    // Usaremos el directorio caché externo para las imágenes de la cámara
    // Alternativamente, puedes usar context.cacheDir si prefieres el caché interno
    val storageDir = File(context.cacheDir, "images") // Asegúrate que coincida con file_paths.xml <cache-path ... path="images/" />
    if (!storageDir.exists()) {
        storageDir.mkdirs()
    }
    val imageFile = File.createTempFile(
        imageFileName,  /* prefix */
        ".jpg",         /* suffix */
        storageDir      /* directory */
    )
    return FileProvider.getUriForFile(
        context,
        "${BuildConfig.APPLICATION_ID}.fileprovider", // Debe coincidir con android:authorities en Manifest
        imageFile
    )
}
