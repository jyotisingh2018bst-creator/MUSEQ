package com.example.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.*

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeMusicPlayer(
  videoId: String,
  title: String,
  channelTitle: String,
  onClose: () -> Unit
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .height(300.dp)
      .padding(8.dp),
    shape = RoundedCornerShape(16.dp),
    color = MuseqCardBg,
    tonalElevation = 12.dp
  ) {
    Column(
      modifier = Modifier.fillMaxSize()
    ) {
      // Header with title and close button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MuseqTextPrimary,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            maxLines = 1
          )
          Text(
            text = "YouTube • $channelTitle",
            style = MaterialTheme.typography.bodySmall,
            color = MuseqPurple,
            maxLines = 1
          )
        }
        IconButton(onClick = onClose) {
          Icon(Icons.Default.Close, contentDescription = "Close", tint = MuseqTextSecondary)
        }
      }

      // WebView embedding official YouTube IFrame Player
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(horizontal = 8.dp)
          .clip(RoundedCornerShape(12.dp))
      ) {
        AndroidView(
          factory = { context ->
            WebView(context).apply {
              layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
              )
              settings.javaScriptEnabled = true
              settings.domStorageEnabled = true
              settings.loadWithOverviewMode = true
              settings.useWideViewPort = true
              webViewClient = WebViewClient()
              val embedHtml = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;background-color:#000000;">
                  <iframe width="100%" height="100%" src="https://www.youtube.com/embed/$videoId?autoplay=1&enablejsapi=1" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe>
                </body>
                </html>
              """.trimIndent()
              loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "UTF-8", null)
            }
          },
          modifier = Modifier.fillMaxSize(),
          update = { webView ->
            val embedHtml = """
              <!DOCTYPE html>
              <html>
              <body style="margin:0;background-color:#000000;">
                <iframe width="100%" height="100%" src="https://www.youtube.com/embed/$videoId?autoplay=1&enablejsapi=1" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe>
              </body>
              </html>
            """.trimIndent()
            webView.loadDataWithBaseURL("https://www.youtube.com", embedHtml, "text/html", "UTF-8", null)
          }
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}
