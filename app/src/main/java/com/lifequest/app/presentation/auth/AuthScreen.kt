package com.lifequest.app.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.data.remote.AuthState
import com.lifequest.app.presentation.components.PillChip
import com.lifequest.app.presentation.components.QuestCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        topBar = {
            TopAppBar(
                title = { Text("Google Account & Cloud Sync", color = LifeQuestColors.TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = LifeQuestColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LifeQuestColors.BgCharcoal)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                QuestCard(
                    borderColor = LifeQuestColors.BluePrimary,
                    contentPadding = 18.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(LifeQuestColors.BluePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = LifeQuestColors.GoldPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "LifeQuest Cloud Save",
                                style = MaterialTheme.typography.titleLarge,
                                color = LifeQuestColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Back up your Hero, XP, Gold, Quests, Habits & Skills via Google Sign-In + Firebase.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LifeQuestColors.TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                GoogleAccountSyncCard(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun GoogleAccountSyncCard(
    state: AuthUiState,
    viewModel: AuthViewModel
) {
    val context = LocalContext.current

    QuestCard(
        borderColor = when (state.authState) {
            is AuthState.SignedIn -> LifeQuestColors.NeonGreen
            AuthState.NotConfigured -> LifeQuestColors.GoldPrimary
            AuthState.SignedOut -> LifeQuestColors.BluePrimary
        }
    ) {
        when (val auth = state.authState) {
            is AuthState.SignedIn -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(LifeQuestColors.GreenSurface)
                                .border(1.dp, LifeQuestColors.NeonGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = LifeQuestColors.NeonGreen
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = auth.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = LifeQuestColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (auth.email.isNotBlank()) {
                                Text(
                                    text = auth.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LifeQuestColors.TextSecondary
                                )
                            }
                        }
                    }
                    PillChip(label = "Authorized", color = LifeQuestColors.NeonGreen)
                }

                Spacer(modifier = Modifier.height(10.dp))
                val lastSyncedText = if (state.lastSyncMillis > 0L) {
                    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                    "Last synced: ${fmt.format(Date(state.lastSyncMillis))}"
                } else {
                    "Not synced yet"
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = LifeQuestColors.InfoCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = lastSyncedText,
                        style = MaterialTheme.typography.labelMedium,
                        color = LifeQuestColors.TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.syncNow() },
                        enabled = !state.syncState.isSyncing,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = LifeQuestColors.BluePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (state.syncState.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Now", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = { viewModel.restoreFromCloud() },
                        enabled = !state.syncState.isSyncing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restore", color = LifeQuestColors.TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { viewModel.signOut() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = LifeQuestColors.DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out", color = LifeQuestColors.DangerRed)
                }
            }

            AuthState.SignedOut -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CloudSync,
                        contentDescription = null,
                        tint = LifeQuestColors.BlueLight,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sign in with Google",
                            style = MaterialTheme.typography.titleMedium,
                            color = LifeQuestColors.TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Authorize with your Google account to sync RPG progress across devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LifeQuestColors.TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { viewModel.signInWithGoogle(context) },
                    enabled = !state.isSigningIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF1F1F1F)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (state.isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF1F1F1F)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Authorizing...", fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Continue with Google", fontWeight = FontWeight.Bold)
                    }
                }
            }

            AuthState.NotConfigured -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = LifeQuestColors.GoldPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Firebase Config Checklist",
                            style = MaterialTheme.typography.titleMedium,
                            color = LifeQuestColors.GoldLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Package: ${state.configStatus.packageName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LifeQuestColors.TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                ConfigCheckRow(
                    done = state.configStatus.hasGoogleServicesConfig,
                    title = "1. Add app/google-services.json",
                    subtitle = "Create/open your Firebase project, add Android app (${state.configStatus.packageName}) + SHA-1, and save google-services.json into app/."
                )
                Spacer(modifier = Modifier.height(8.dp))
                ConfigCheckRow(
                    done = state.configStatus.hasGoogleSignInWebClient,
                    title = "2. Enable Google Sign-In & Firestore",
                    subtitle = "In Firebase Console → Authentication → Sign-in method, enable Google; create Firestore Database and deploy firestore.rules. Re-download google-services.json & rebuild."
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { viewModel.refreshConfigCheck() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = LifeQuestColors.BlueLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Recheck Firebase Connection", color = LifeQuestColors.BlueLight)
                }
            }
        }

        state.statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = LifeQuestColors.NeonGreen
            )
        }
        state.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = LifeQuestColors.DangerRed
            )
        }
    }
}

@Composable
private fun ConfigCheckRow(
    done: Boolean,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LifeQuestColors.CardSurfaceAlt)
            .border(
                width = 1.dp,
                color = if (done) LifeQuestColors.NeonGreen else LifeQuestColors.CardBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) LifeQuestColors.NeonGreen else LifeQuestColors.GoldPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = LifeQuestColors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = LifeQuestColors.TextSecondary
            )
        }
    }
}
