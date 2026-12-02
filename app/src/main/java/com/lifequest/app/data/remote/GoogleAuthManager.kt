package com.lifequest.app.data.remote

import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

data class FirebaseConfigStatus(
    val hasGoogleServicesConfig: Boolean,
    val hasGoogleSignInWebClient: Boolean,
    val packageName: String
) {
    val isReady: Boolean get() = hasGoogleServicesConfig && hasGoogleSignInWebClient
}

sealed interface AuthState {
    data object NotConfigured : AuthState
    data object SignedOut : AuthState
    data class SignedIn(
        val uid: String,
        val displayName: String,
        val email: String,
        val photoUrl: String?
    ) : AuthState
}

sealed interface AuthResult {
    data class Success(val user: AuthState.SignedIn) : AuthResult
    data object Cancelled : AuthResult
    data class Error(val message: String) : AuthResult
}

@Singleton
class GoogleAuthManager @Inject constructor(
    @ApplicationContext private val appContext: Context
) {
    private val _authState = MutableStateFlow(readInitialState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private var listenerRegistered = false

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _authState.value = mapFirebaseUser(firebaseAuth.currentUser)
    }

    init {
        ensureFirebaseListener()
    }

    fun getConfigStatus(): FirebaseConfigStatus {
        val hasApp = ensureFirebaseAppInitialized()
        val hasWebClient = getWebClientId() != null
        return FirebaseConfigStatus(
            hasGoogleServicesConfig = hasApp,
            hasGoogleSignInWebClient = hasWebClient,
            packageName = appContext.packageName
        )
    }

    fun refreshState() {
        ensureFirebaseListener()
        _authState.value = readInitialState()
    }

    fun isFirebaseConfigured(): Boolean {
        return getConfigStatus().isReady
    }

    fun currentUid(): String? {
        if (!isFirebaseConfigured()) return null
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    suspend fun signInWithGoogle(activityContext: Context): AuthResult {
        val status = getConfigStatus()
        if (!status.hasGoogleServicesConfig) {
            return AuthResult.Error(
                "Missing app/google-services.json for ${status.packageName}. Add it from Firebase Console and rebuild."
            )
        }
        val webClientId = getWebClientId()
        if (webClientId == null) {
            return AuthResult.Error(
                "Google Sign-In is not enabled yet in Firebase Authentication (missing default_web_client_id). Enable Google provider, re-download google-services.json, and rebuild."
            )
        }

        val credentialManager = CredentialManager.create(activityContext)
        val wrappedContext = ContextWrapper(activityContext)

        return try {
            val credential = trySignIn(
                credentialManager = credentialManager,
                context = wrappedContext,
                webClientId = webClientId
            )
            handleCredential(credential)
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (e: GetCredentialException) {
            val raw = e.errorMessage?.toString() ?: e.localizedMessage ?: "Google sign-in failed."
            val friendly = when {
                raw.contains("10:") || raw.contains("DEVELOPER_ERROR", ignoreCase = true) ->
                    "Google Sign-In configuration mismatch (Error 10). Add your debug SHA-1 fingerprint in Firebase Console → Project Settings → Your Android App, then re-download google-services.json."
                raw.contains("16:") || raw.contains("cancel", ignoreCase = true) ->
                    "Sign-in cancelled."
                raw.contains("7:") || raw.contains("network", ignoreCase = true) ->
                    "Network error while contacting Google Play Services."
                else -> raw
            }
            AuthResult.Error(friendly)
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Unexpected sign-in error.")
        }
    }

    private suspend fun trySignIn(
        credentialManager: CredentialManager,
        context: Context,
        webClientId: String
    ): Credential {
        val authorizedOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setAutoSelectEnabled(true)
            .setServerClientId(webClientId)
            .setNonce(generateNonce())
            .build()

        return try {
            credentialManager.getCredential(
                request = GetCredentialRequest.Builder()
                    .addCredentialOption(authorizedOption)
                    .build(),
                context = context
            ).credential
        } catch (_: NoCredentialException) {
            val allAccountsOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setNonce(generateNonce())
                .build()

            try {
                credentialManager.getCredential(
                    request = GetCredentialRequest.Builder()
                        .addCredentialOption(allAccountsOption)
                        .build(),
                    context = context
                ).credential
            } catch (_: NoCredentialException) {
                val buttonOption = GetSignInWithGoogleOption.Builder(webClientId)
                    .setNonce(generateNonce())
                    .build()

                credentialManager.getCredential(
                    request = GetCredentialRequest.Builder()
                        .addCredentialOption(buttonOption)
                        .build(),
                    context = context
                ).credential
            }
        }
    }

    private suspend fun handleCredential(credential: Credential): AuthResult {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val result = FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
            val signedIn = mapFirebaseUser(result.user)
            _authState.value = signedIn
            return if (signedIn is AuthState.SignedIn) {
                AuthResult.Success(signedIn)
            } else {
                AuthResult.Error("Firebase authentication returned no user.")
            }
        }
        return AuthResult.Error("Unsupported credential type returned by Google.")
    }

    suspend fun signOut() {
        if (ensureFirebaseAppInitialized()) {
            FirebaseAuth.getInstance().signOut()
            _authState.value = readInitialState()
        }
        runCatching {
            CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    private fun ensureFirebaseAppInitialized(): Boolean {
        if (FirebaseApp.getApps(appContext).isNotEmpty()) return true
        return runCatching { FirebaseApp.initializeApp(appContext) != null }.getOrDefault(false)
    }

    private fun ensureFirebaseListener() {
        if (!listenerRegistered && isFirebaseConfigured()) {
            FirebaseAuth.getInstance().addAuthStateListener(authListener)
            listenerRegistered = true
        }
    }

    private fun readInitialState(): AuthState {
        if (!isFirebaseConfigured()) return AuthState.NotConfigured
        return mapFirebaseUser(FirebaseAuth.getInstance().currentUser)
    }

    private fun mapFirebaseUser(user: FirebaseUser?): AuthState {
        if (!isFirebaseConfigured()) return AuthState.NotConfigured
        if (user == null) return AuthState.SignedOut
        return AuthState.SignedIn(
            uid = user.uid,
            displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Adventurer",
            email = user.email.orEmpty(),
            photoUrl = user.photoUrl?.toString()
        )
    }

    private fun getWebClientId(): String? {
        val resId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName
        )
        if (resId == 0) return null
        return appContext.getString(resId).takeIf { it.isNotBlank() }
    }

    private fun generateNonce(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }
}
