package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.theme.*
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  val backgroundBrush = Brush.verticalGradient(
    colors = listOf(MuseqSecondaryBg, MuseqBackground)
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(backgroundBrush)
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxWidth()
    ) {
      // Logo Image
      AsyncImage(
        model = "file:///app/public/assets/aistudio/1798183247650_efe0a325.jpg",
        contentDescription = "MUSEQ Logo",
        modifier = Modifier
          .size(96.dp)
          .clip(RoundedCornerShape(24.dp)),
        contentScale = androidx.compose.ui.layout.ContentScale.Crop
      )

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "MUSEQ",
        style = MaterialTheme.typography.headlineLarge,
        color = MuseqTextPrimary,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Every Beat. Every Mood.",
        style = MaterialTheme.typography.bodyLarge,
        color = MuseqTextSecondary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(48.dp))

      if (isLoading) {
        CircularProgressIndicator(color = MuseqPurple)
      } else {
        Button(
          onClick = {
            scope.launch {
              isLoading = true
              errorMessage = null
              try {
                val webClientId = context.getString(R.string.default_web_client_id)
                val googleIdOption = GetSignInWithGoogleOption.Builder(webClientId)
                  .build()

                val request = GetCredentialRequest.Builder()
                  .addCredentialOption(googleIdOption)
                  .build()

                val credentialManager = CredentialManager.create(context)
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                val googleIdTokenCredential = com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.createFrom(credential.data)
                val googleIdToken = googleIdTokenCredential.idToken

                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await()
                onLoginSuccess()
              } catch (e: GetCredentialCancellationException) {
                Log.w("AuthScreen", "Sign in cancelled")
              } catch (e: Exception) {
                Log.e("AuthScreen", "Sign in error: ${e.message}", e)
                errorMessage = "Sign in failed: ${e.localizedMessage}"
              } finally {
                isLoading = false
              }
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MuseqPurple)
        ) {
          Text(
            text = "Continue with Google",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MuseqTextPrimary
          )
        }
      }

      if (errorMessage != null) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = errorMessage ?: "",
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}
