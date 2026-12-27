package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "PratishthanAuth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  val listener = FirebaseAuth.AuthStateListener { auth ->
    trySend(auth.currentUser)
  }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onUnauthenticated: () -> Unit,
  scope: CoroutineScope
) {
  if (Firebase.auth.currentUser != null) {
    onAuthSuccess()
    return
  }
  val activity = context.findActivity() ?: run {
    onUnauthenticated()
    return
  }
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (e: Exception) {
    Log.w(AUTH_TAG, "default_web_client_id missing for auto sign-in: ${e.message}")
    onUnauthenticated()
    return
  }

  val googleIdOption = GetGoogleIdOption.Builder()
    .setFilterByAuthorizedAccounts(true)
    .setServerClientId(clientId)
    .setAutoSelectEnabled(true)
    .build()

  val request = GetCredentialRequest.Builder()
    .addCredentialOption(googleIdOption)
    .build()

  scope.launch {
    try {
      val credential = credentialManager.getCredential(activity, request).credential
      if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onUnauthenticated()
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(AUTH_TAG, "Auto sign-in unavailable: ${e.javaClass.simpleName}: ${e.message}")
      onUnauthenticated()
    }
  }
}

fun openAddGoogleAccountSettings(context: Context) {
  val addGoogleIntent = Intent(Settings.ACTION_ADD_ACCOUNT).apply {
    putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  val fallbackIntents = listOf(
    addGoogleIntent,
    Intent(Settings.ACTION_SYNC_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  )
  for (intent in fallbackIntents) {
    try {
      context.startActivity(intent)
      return
    } catch (e: Exception) {
      Log.w(AUTH_TAG, "Unable to launch settings intent ${intent.action}: ${e.message}")
    }
  }
}

fun onGoogleSignInClicked(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  onNoCredential: (String) -> Unit = onAuthError,
  onAuthCancelled: () -> Unit,
  scope: CoroutineScope
) {
  val activity = context.findActivity() ?: run {
    onAuthError("साइन इन सुरू करण्यासाठी कृपया पुन्हा प्रयत्न करा.")
    return
  }
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (e: Exception) {
    Log.e(AUTH_TAG, "default_web_client_id missing", e)
    onAuthError("Google साइन-इन कॉन्फिगरेशन आढळले नाही (default_web_client_id).")
    return
  }

  if (clientId.isBlank()) {
    onAuthError("Google साइन-इन client ID रिक्त आहे.")
    return
  }

  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  val request = GetCredentialRequest.Builder()
    .addCredentialOption(signInOption)
    .build()

  scope.launch {
    try {
      val credential = credentialManager.getCredential(activity, request).credential
      if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onAuthError("अपेक्षित Google ओळखपत्र प्राप्त झाले नाही (${credential.type}).")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled()
    } catch (e: NoCredentialException) {
      val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
      Log.e(AUTH_TAG, "No Google credential available on device: type=${e.type}, message=$detail", e)
      val message = buildString {
        append("या डिव्हाइसवर Google खाते सापडले नाही (NoCredentialException).")
        append("\n")
        append("कृपया डिव्हाइस Settings मध्ये Google खाते जोडून पुन्हा प्रयत्न करा. जर खाते आधीच जोडलेले असेल, तर APK चा SHA-1 / Firebase मधील Google Sign-In सेटिंग तपासा.")
        if (detail != null) {
          append("\n")
          append("तपशील: $detail")
        }
      }
      onNoCredential(message)
    } catch (e: GetCredentialException) {
      Log.e(AUTH_TAG, "CredentialManager error (${e.type}): ${e.errorMessage}", e)
      val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() } ?: "कृपया पुन्हा प्रयत्न करा."
      onAuthError("Google साइन-इन त्रुटी (${e.type}): $detail")
    } catch (e: FirebaseNetworkException) {
      Log.e(AUTH_TAG, "Network error during Firebase sign-in", e)
      onAuthError("इंटरनेट कनेक्शन उपलब्ध नाही. कृपया नेटवर्क तपासून पुन्हा प्रयत्न करा.")
    } catch (e: FirebaseAuthException) {
      Log.e(AUTH_TAG, "FirebaseAuthException (${e.errorCode}): ${e.message}", e)
      val msg = when (e.errorCode) {
        "ERROR_OPERATION_NOT_ALLOWED" ->
          "Firebase Console मध्ये Google Sign-In बंद आहे (ERROR_OPERATION_NOT_ALLOWED). कृपया Authentication → Sign-in method मध्ये Google चालू करा."
        "ERROR_INVALID_CREDENTIAL" ->
          "Google ओळखपत्र अवैध आहे (ERROR_INVALID_CREDENTIAL). कृपया Firebase मधील SHA-1 / Web Client ID तपासा."
        else ->
          "Firebase साइन-इन त्रुटी (${e.errorCode}): ${e.localizedMessage ?: "कृपया पुन्हा प्रयत्न करा."}"
      }
      onAuthError(msg)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(AUTH_TAG, "Google Sign-In failed unexpectedly", e)
      val reason = e.localizedMessage?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
      onAuthError("साइन इन अयशस्वी झाले: $reason")
    }
  }
}

fun signOutUser(
  credentialManager: CredentialManager,
  scope: CoroutineScope,
  onSignOutComplete: () -> Unit = {}
) {
  scope.launch {
    withContext(NonCancellable) {
      try {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
      } finally {
        Firebase.auth.signOut()
        onSignOutComplete()
      }
    }
  }
}
