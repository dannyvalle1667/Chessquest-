package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

private object DrawableBitmapCache {
    private val cache = ConcurrentHashMap<Int, ImageBitmap>()

    fun get(resId: Int): ImageBitmap? = cache[resId]

    fun put(resId: Int, bitmap: ImageBitmap) {
        if (cache.size > 16) cache.clear()
        cache[resId] = bitmap
    }
}

@Composable
fun AsyncDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(
        initialValue = DrawableBitmapCache.get(resId),
        key1 = resId
    ) {
        if (value != null) return@produceState
        val decoded = withContext(Dispatchers.IO) {
            BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
        }
        if (decoded != null) {
            DrawableBitmapCache.put(resId, decoded)
            value = decoded
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(placeholderColor))
    }
}
