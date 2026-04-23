package com.example.module6.presentation.detail

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.module6.domain.model.Photo
import java.net.URL

@Composable
fun PhotoDetailScreen(photo: Photo) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/jpeg")
    ) { uri ->
        uri?.let {
            downloadImage(context, photo.downloadUrl, it)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center, // Центрирует по вертикали
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))

        AsyncImage(
            model = photo.downloadUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text("Автор: ${photo.author}", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Размер: ${photo.width} x ${photo.height}")

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { launcher.launch("photo_${photo.id}.jpg") },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) {
            Text("Скачать фото")
        }
    }
}

fun downloadImage(context: Context, url: String, uri: android.net.Uri) {
    Thread {
        val input = URL(url).openStream()
        val output = context.contentResolver.openOutputStream(uri)
        input.copyTo(output!!)
        input.close()
        output.close()
    }.start()
}