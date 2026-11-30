package com.group1.classcue.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.group1.classcue.data.ClassMode
import com.group1.classcue.data.ReminderSettings
import com.group1.classcue.reminder.Notifications
import com.group1.classcue.ui.AppViewModel
import com.group1.classcue.ui.BottomNav
import com.group1.classcue.ui.DiscardDialog
import com.group1.classcue.ui.Tab
import com.group1.classcue.ui.goToTab
import com.group1.classcue.ui.theme.Cream
import com.group1.classcue.ui.theme.Danger
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.Olive
import com.group1.classcue.ui.theme.OliveDark
import com.group1.classcue.ui.theme.Sage

private val PRESETS = listOf(5, 10, 15, 30)

@Composable
fun SettingsScreen(vm: AppViewModel, nav: NavHostController) {
    val context = LocalContext.current
    val saved by vm.settings.collectAsStateWithLifecycle()

    var enabled by rememberSaveable { mutableStateOf(saved.enabled) }
    var minutes by rememberSaveable { mutableStateOf(saved.defaultMinutes) }
    var custom by rememberSaveable { mutableStateOf(saved.defaultMinutes !in PRESETS) }
    var customText by rememberSaveable { mutableStateOf(if (saved.defaultMinutes in PRESETS) "20" else saved.defaultMinutes.toString()) }
    var mode by rememberSaveable { mutableStateOf(saved.classMode) }
    var customError by remember { mutableStateOf(false) }

    // Settings only change when "Save Settings" is pressed.
    // If the user leaves with unsaved changes, ask first; discarding puts back the saved values.
    fun resetToSaved() {
        enabled = saved.enabled
        minutes = saved.defaultMinutes
        custom = saved.defaultMinutes !in PRESETS
        customText = if (custom) saved.defaultMinutes.toString() else "20"
        mode = saved.classMode
        customError = false
    }
    val onScreen = ReminderSettings(enabled, if (custom) customText.toIntOrNull() ?: -1 else minutes, mode)
    val hasChanges = onScreen != saved
    var pendingLeave by remember { mutableStateOf<(() -> Unit)?>(null) }
    fun leave(action: () -> Unit) {
        if (hasChanges) pendingLeave = action else action()
    }
    BackHandler(enabled = hasChanges) { pendingLeave = { nav.popBackStack() } }

    // Is notification permission on? Re-check whenever the user comes back to this screen.
    var canNotify by remember { mutableStateOf(Notifications.canNotify(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) canNotify = Notifications.canNotify(context) }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canNotify = Notifications.canNotify(context)
        if (!granted) {
            // Asked before and refused: open the phone's notification settings for ClassCue.
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            )
        }
    }

    Box(Modifier.fillMaxSize().background(Cream)) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 120.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            Text("Reminder Settings", fontSize = 40.sp, color = Ink)
            Spacer(Modifier.height(16.dp))

            // Class reminders on/off
            WhiteCard {
                Row(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Class reminders", fontSize = 22.sp, color = Ink)
                        Text("Get notified before each class", fontSize = 15.sp, color = Muted)
                    }
                    Switch(enabled, { enabled = it }, colors = switchColors())
                }
            }
            if (!enabled) {
                Text(
                    "Turn on reminders to change these settings.",
                    fontSize = 14.sp, color = Muted,
                    modifier = Modifier.padding(start = 20.dp, top = 8.dp),
                )
            }

            // Everything below is greyed out and can't be changed while reminders are off.
            Column(Modifier.alpha(if (enabled) 1f else 0.4f)) {
            SectionLabel("Default Reminder Time")
            WhiteCard {
                PRESETS.forEachIndexed { i, m ->
                    RadioRow("$m minutes before", null, !custom && minutes == m, enabled) { custom = false; minutes = m }
                    if (i < PRESETS.lastIndex) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                Row(
                    Modifier.fillMaxWidth().clickable(enabled = enabled) { custom = true }.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Custom", fontSize = 18.sp, color = Ink)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = customText,
                                onValueChange = { customText = it.filter(Char::isDigit).take(3); custom = true; customError = false },
                                singleLine = true,
                                enabled = enabled,
                                isError = customError,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(84.dp),
                                shape = RoundedCornerShape(10.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("min. before (1–120)", fontSize = 15.sp, color = Ink, maxLines = 1, softWrap = false)
                        }
                        if (customError) Text("Enter 1 to 120 minutes", color = Danger, fontSize = 13.sp)
                    }
                    RadioButton(custom, { custom = true }, enabled = enabled, colors = radioColors())
                }
            }

            // Case 11: Class Mode
            SectionLabel("Class Mode")
            WhiteCard {
                RadioRow("Sound", "Ring and vibrate", mode == ClassMode.SOUND, enabled) { mode = ClassMode.SOUND }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                RadioRow("Vibrate only", "Recommended: no sound during quizzes", mode == ClassMode.VIBRATE, enabled) { mode = ClassMode.VIBRATE }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                RadioRow("Silent", "Only shows the notification", mode == ClassMode.SILENT, enabled) { mode = ClassMode.SILENT }
            }
            }
            Spacer(Modifier.height(16.dp))

            // Permission info box
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Sage)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text(
                    if (canNotify) "Notifications are allowed. Reminders also follow your phone's silent and Do Not Disturb settings."
                    else "Reminders need notification permission. They are off right now.",
                    fontSize = 15.sp, color = OliveDark,
                )
                if (!canNotify) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Allow notifications",
                        fontSize = 15.sp, color = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(OliveDark)
                            .clickable {
                                if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                else context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    var chosen = minutes
                    if (custom) {
                        val n = customText.toIntOrNull()
                        if (n == null || n !in 1..120) {
                            customError = true
                            return@Button
                        }
                        chosen = n
                    }
                    vm.saveSettings(ReminderSettings(enabled, chosen, mode))
                    Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Olive, contentColor = Color.White),
                shape = RoundedCornerShape(32.dp),
            ) { Text("Save Settings", fontSize = 26.sp) }
        }
        BottomNav(
            Tab.SETTINGS,
            { tab -> if (tab != Tab.SETTINGS) leave { nav.goToTab(tab) } },
            Modifier.align(Alignment.BottomCenter),
        )
    }

    pendingLeave?.let { go ->
        DiscardDialog(
            message = "Your changes to Reminder Settings have not been saved.",
            onDiscard = {
                resetToSaved()
                pendingLeave = null
                go()
            },
            onKeepEditing = { pendingLeave = null },
        )
    }
}

@Composable
private fun WhiteCard(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(vertical = 4.dp),
    ) { content() }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontSize = 16.sp, color = Muted, modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 8.dp))
}

@Composable
private fun RadioRow(title: String, subtitle: String?, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 19.sp, color = Ink)
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = Muted)
        }
        RadioButton(selected, onClick, enabled = enabled, colors = radioColors())
    }
}

@Composable
private fun radioColors() = RadioButtonDefaults.colors(selectedColor = Olive, unselectedColor = Muted)

@Composable
private fun switchColors() = SwitchDefaults.colors(
    checkedTrackColor = Olive, checkedThumbColor = Color.White, checkedBorderColor = Olive,
)
