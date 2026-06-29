package com.example.project_spalab.ui

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.ImageView
import coil.load
import java.io.ByteArrayInputStream

object ImageLoaderHelper {

    fun loadImage(imageView: ImageView, imageRes: Int, imageUrl: String? = null, imageData: String? = null) {
        when {
            !imageData.isNullOrBlank() -> {
                val bytes = decodeDataUri(imageData)
                if (bytes != null) {
                    val bitmap = BitmapFactory.decodeStream(ByteArrayInputStream(bytes))
                    if (bitmap != null) {
                        imageView.setImageBitmap(bitmap)
                        return
                    }
                }
                fallback(imageView, imageRes, imageUrl)
            }
            !imageUrl.isNullOrBlank() -> {
                fallback(imageView, imageRes, imageUrl)
            }
            else -> imageView.setImageResource(imageRes)
        }
    }

    private fun fallback(imageView: ImageView, imageRes: Int, imageUrl: String?) {
        if (!imageUrl.isNullOrBlank()) {
            imageView.load(imageUrl) {
                crossfade(true)
                placeholder(imageRes)
                error(imageRes)
            }
        } else {
            imageView.setImageResource(imageRes)
        }
    }

    private fun decodeDataUri(data: String): ByteArray? {
        return try {
            val base64Part = if (data.startsWith("data:")) data.substringAfter(",") else data
            Base64.decode(base64Part, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }
}
