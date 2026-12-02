package com.lifequest.app.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifequest.app.data.remote.AuthResult
import com.lifequest.app.data.remote.AuthState
import com.lifequest.app.data.remote.CloudSyncState
import com.lifequest.app.data.remote.FirebaseConfigStatus
import com.lifequest.app.data.remote.FirestoreSyncManager
import com.lifequest.app.data.remote.GoogleAuthManager
import com.lifequest.app.data.repositories.LifeQuestRepository
import com.lifequest.app.data.repositories.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val authState: AuthState = AuthState.SignedOut,
    val configStatus: FirebaseConfigStatus = FirebaseConfigStatus(
        hasGoogleServicesConfig = false,
        hasGoogleSignInWebClient = false,
        packageName = "com.lifequest.app"
    ),
    val syncState: CloudSyncState = CloudSyncState(),
    val lastSyncMillis: Long = 0L,
    val isSigningIn: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authManager: GoogleAuthManager,
    private val syncManager: FirestoreSyncManager,
    private val repository: LifeQuestRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    private val isSigningInFlow = MutableStateFlow(false)
    private val statusFlow = MutableStateFlow<String?>(null)
    private val errorFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AuthUiState> = combine(
        authManager.authState,
        syncManager.syncState,
        prefsRepo.preferences,
        isSigningInFlow,
        statusFlow,
        errorFlow
    ) { values ->
        val auth = values[0] as AuthState
        val sync = values[1] as CloudSyncState
        val prefs = values[2] as com.lifequest.app.data.repositories.UserPreferences
        val signingIn = values[3] as Boolean
        val status = values[4] as String?
        val error = values[5] as String?

        AuthUiState(
            authState = auth,
            configStatus = authManager.getConfigStatus(),
            syncState = sync,
            lastSyncMillis = maxOf(sync.lastSyncMillis, prefs.lastCloudSyncMillis),
            isSigningIn = signingIn,
            statusMessage = status,
            errorMessage = error ?: sync.lastError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuthUiState(
            authState = authManager.authState.value,
            configStatus = authManager.getConfigStatus()
        )
    )

    fun refreshConfigCheck() {
        authManager.refreshState()
        val status = authManager.getConfigStatus()
        if (status.isReady) {
            statusFlow.value = "Firebase is connected and ready for Google Sign-In."
            errorFlow.value = null
        } else {
            errorFlow.value = if (!status.hasGoogleServicesConfig) {
                "Still missing app/google-services.json. Add it in Android Studio and rebuild the app."
            } else {
                "google-services.json detected, but default_web_client_id is missing. Enable Google Sign-In in Firebase Auth and re-download google-services.json."
            }
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        if (isSigningInFlow.value) return
        viewModelScope.launch {
            isSigningInFlow.value = true
            errorFlow.value = null
            statusFlow.value = null

            when (val res = authManager.signInWithGoogle(activityContext)) {
                is AuthResult.Success -> {
                    val currentUser = repository.user.first()
                    if (currentUser != null && currentUser.username == "Adventurer" &&
                        res.user.displayName.isNotBlank()
                    ) {
                        repository.updateProfile(res.user.displayName, currentUser.avatarIndex)
                    }
                    val syncRes = syncManager.syncAfterSignIn()
                    if (syncRes.isSuccess) {
                        statusFlow.value = "Signed in as ${res.user.email} and synced with Cloud!"
                    } else {
                        errorFlow.value = syncRes.exceptionOrNull()?.localizedMessage
                            ?: "Signed in, but cloud sync failed."
                    }
                    prefsRepo.setDismissedAuthBanner(true)
                }
                is AuthResult.Cancelled -> {
                    statusFlow.value = "Sign-in cancelled."
                }
                is AuthResult.Error -> {
                    errorFlow.value = res.message
                }
            }
            isSigningInFlow.value = false
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            errorFlow.value = null
            statusFlow.value = null
            val res = syncManager.pushLocalToCloud()
            if (res.isSuccess) {
                statusFlow.value = "Cloud backup updated."
            } else {
                errorFlow.value = res.exceptionOrNull()?.localizedMessage ?: "Sync failed."
            }
        }
    }

    fun restoreFromCloud() {
        viewModelScope.launch {
            errorFlow.value = null
            statusFlow.value = null
            val res = syncManager.pullCloudToLocal()
            if (res.isSuccess) {
                statusFlow.value = "Hero progress restored from cloud."
            } else {
                errorFlow.value = res.exceptionOrNull()?.localizedMessage ?: "Restore failed."
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            errorFlow.value = null
            statusFlow.value = null
            authManager.signOut()
            statusFlow.value = "Signed out. Local hero data remains saved on this device."
        }
    }

    fun clearMessages() {
        statusFlow.value = null
        errorFlow.value = null
    }
}
