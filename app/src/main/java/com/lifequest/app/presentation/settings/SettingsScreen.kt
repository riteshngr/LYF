package com.lifequest.app.presentation.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifequest.app.core.theme.LifeQuestColors
import com.lifequest.app.presentation.auth.AuthViewModel
import com.lifequest.app.presentation.auth.GoogleAccountSyncCard
import com.lifequest.app.presentation.components.AvatarBadge
import com.lifequest.app.presentation.components.QuestCard
import com.lifequest.app.presentation.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var username by remember(state.user.username) { mutableStateOf(state.user.username) }
    var avatarIndex by remember(state.user.avatarIndex) { mutableIntStateOf(state.user.avatarIndex) }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    Scaffold(
        containerColor = LifeQuestColors.BgCharcoal,
        topBar = {
            TopAppBar(
                title = { Text("Settings & Profile", color = LifeQuestColors.TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = LifeQuestColors.TextPrimary)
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
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            item {
                GoogleAccountSyncCard(state = authUiState, viewModel = authViewModel)
            }

            item {
                QuestCard {
                    SectionHeader(title = "Hero Profile")
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        (0..3).forEach { idx ->
                            AvatarBadge(
                                avatarIndex = idx,
                                level = state.user.level,
                                size = if (avatarIndex == idx) 62.dp else 48.dp,
                                modifier = Modifier.clickable { avatarIndex = idx }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Hero Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.updateProfile(username, avatarIndex) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = LifeQuestColors.BluePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Profile", color = LifeQuestColors.TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                QuestCard {
                    SectionHeader(title = "Notifications & Reminders")
                    Spacer(modifier = Modifier.height(8.dp))

                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            colors = ButtonDefaults.buttonColors(containerColor = LifeQuestColors.GoldPrimary),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Grant Notification Permission", color = LifeQuestColors.BgCharcoal, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Planning Reminder", color = LifeQuestColors.TextPrimary)
                            Text("Get reminded to plan your daily quests", style = MaterialTheme.typography.bodySmall, color = LifeQuestColors.TextSecondary)
                        }
                        Switch(
                            checked = state.prefs.dailyPlanningReminderEnabled,
                            onCheckedChange = viewModel::setDailyReminderEnabled,
                            colors = SwitchDefaults.colors(checkedTrackColor = LifeQuestColors.BluePrimary)
                        )
                    }

                    if (state.prefs.dailyPlanningReminderEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val times = listOf(8 to "8:00 AM", 9 to "9:00 AM", 12 to "12:00 PM", 20 to "8:00 PM")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            times.forEach { (hr, label) ->
                                FilterChip(
                                    selected = state.prefs.dailyReminderHour == hr,
                                    onClick = { viewModel.setDailyReminderTime(hr, 0) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Quest Due Reminders", color = LifeQuestColors.TextPrimary)
                        Switch(
                            checked = state.prefs.taskRemindersEnabled,
                            onCheckedChange = viewModel::setTaskRemindersEnabled,
                            colors = SwitchDefaults.colors(checkedTrackColor = LifeQuestColors.BluePrimary)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Habit Reminders", color = LifeQuestColors.TextPrimary)
                        Switch(
                            checked = state.prefs.habitRemindersEnabled,
                            onCheckedChange = viewModel::setHabitRemindersEnabled,
                            colors = SwitchDefaults.colors(checkedTrackColor = LifeQuestColors.BluePrimary)
                        )
                    }
                }
            }

            item {
                QuestCard {
                    SectionHeader(title = "About LifeQuest")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("LifeQuest v1.0.0", style = MaterialTheme.typography.titleSmall, color = LifeQuestColors.TextPrimary)
                    Text("Level Up Your Real Life.", style = MaterialTheme.typography.bodySmall, color = LifeQuestColors.BlueLight)
                }
            }
        }
    }
}
