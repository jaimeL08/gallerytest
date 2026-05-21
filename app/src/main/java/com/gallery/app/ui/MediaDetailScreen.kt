package com.gallery.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gallery.app.data.MediaItem
import java.io.File
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailScreen(
    mediaItem: MediaItem,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showInfo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(mediaItem.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                },
                actions = {
                    IconButton(onClick = { showInfo = !showInfo }) {
                        Icon(Icons.Default.Info, contentDescription = "情報")
                    }
                    IconButton(onClick = {
                        // Share intent
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = mediaItem.mimeType
                            putExtra(Intent.EXTRA_STREAM, mediaItem.uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "共有"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "共有")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.7f),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                )
            )
        },
        containerColor = Color.Black,
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            if (mediaItem.isVideo) {
                VideoPlayer(mediaItem = mediaItem)
            } else {
                ZoomableImage(mediaItem = mediaItem)
            }

            // Info panel overlay
            if (showInfo) {
                MediaInfoPanel(
                    mediaItem = mediaItem,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ZoomableImage(mediaItem: MediaItem) {
    val context = LocalContext.current
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(mediaItem.uri)
            .crossfade(true)
            .build(),
        contentDescription = mediaItem.name,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offsetX,
                translationY = offsetY,
            )
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 5f)
                    offsetX += pan.x * scale
                    offsetY += pan.y * scale
                }
            }
    )
}

@Composable
private fun VideoPlayer(mediaItem: MediaItem) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val exoMediaItem = ExoMediaItem.fromUri(mediaItem.uri)
            setMediaItem(exoMediaItem)
            prepare()
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun MediaInfoPanel(mediaItem: MediaItem, modifier: Modifier = Modifier) {
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.JAPAN)
    val date = dateFormat.format(Date(mediaItem.dateAdded * 1000L))
    val sizeFormatted = formatFileSize(mediaItem.size)

    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.8f),
        contentColor = Color.White,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            InfoRow("ファイル名", mediaItem.name)
            InfoRow("フォルダ", mediaItem.bucketName.ifBlank { "不明" })
            InfoRow("種類", mediaItem.mimeType)
            if (mediaItem.width > 0 && mediaItem.height > 0) {
                InfoRow("サイズ", "${mediaItem.width} × ${mediaItem.height} px")
            }
            InfoRow("ファイルサイズ", sizeFormatted)
            InfoRow("追加日時", date)
            if (mediaItem.isVideo && mediaItem.duration > 0) {
                InfoRow("再生時間", formatDurationDetail(mediaItem.duration))
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = Color.White, style = MaterialTheme.typography.bodySmall)
    }
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB")
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
    return "${DecimalFormat("#,##0.#").format(bytes / Math.pow(1024.0, digitGroups.toDouble()))} ${units[digitGroups]}"
}

private fun formatDurationDetail(durationMs: Long): String {
    val hours = durationMs / 3_600_000
    val minutes = (durationMs % 3_600_000) / 60_000
    val seconds = (durationMs % 60_000) / 1000
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%d:%02d".format(minutes, seconds)
}
