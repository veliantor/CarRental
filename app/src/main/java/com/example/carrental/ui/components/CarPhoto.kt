package com.example.carrental.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.io.File

@Composable
fun CarPhoto(
    photoPath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    height: Dp = 190.dp
) {
    val context = LocalContext.current

    val bitmap = remember(photoPath) {
        if (photoPath.startsWith("/")) {
            BitmapFactory.decodeFile(photoPath)?.asImageBitmap()
        } else {
            null
        }
    }

    val imageId = remember(photoPath) {
        if (bitmap == null) {
            val imageName = photoPath
                .substringAfterLast("/")
                .substringBeforeLast(".")
                .lowercase()

            context.resources.getIdentifier(
                imageName,
                "drawable",
                context.packageName
            )
        } else {
            0
        }
    }

    when {
        bitmap != null -> {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                modifier = modifier
                    .fillMaxWidth()
                    .height(height),
                contentScale = ContentScale.Crop
            )
        }

        imageId != 0 -> {
            Image(
                painter = painterResource(imageId),
                contentDescription = contentDescription,
                modifier = modifier
                    .fillMaxWidth()
                    .height(height),
                contentScale = ContentScale.Crop
            )
        }
    }
}