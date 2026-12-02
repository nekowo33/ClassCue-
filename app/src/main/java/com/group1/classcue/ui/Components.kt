package com.group1.classcue.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import com.group1.classcue.ui.theme.Panel
import com.group1.classcue.ui.theme.Sage
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.group1.classcue.reminder.BackgroundHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.group1.classcue.ui.theme.ChipGray
import com.group1.classcue.ui.theme.Danger
import com.group1.classcue.ui.theme.DangerLight
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.NavDark
import com.group1.classcue.ui.theme.Olive
import com.group1.classcue.ui.theme.OliveDark
import com.group1.classcue.ui.theme.YellowBright
import kotlinx.coroutines.delay
import java.time.LocalDateTime

/** Time picker dialog in ClassCue colors. Clock dial by default; keyboard icon switches to typing. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassTimePicker(title: String, initialMinute: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val state = rememberTimePickerState(initialMinute / 60, initialMinute % 60, is24Hour = false)
    var typing by remember { mutableStateOf(false) }
    val colors = TimePickerDefaults.colors(
        clockDialColor = Panel,
        selectorColor = Olive,
        containerColor = Color.White,
        clockDialSelectedContentColor = Color.White,
        periodSelectorBorderColor = Muted,
        periodSelectorSelectedContainerColor = Sage,
        periodSelectorSelectedContentColor = OliveDark,
        timeSelectorSelectedContainerColor = Sage,
        timeSelectorSelectedContentColor = OliveDark,
        timeSelectorUnselectedContainerColor = Panel,
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, fontSize = 18.sp, color = Muted, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
                if (typing) TimeInput(state, colors = colors) else TimePicker(state, colors = colors)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { typing = !typing }) {
                        Icon(
                            if (typing) Icons.Outlined.Schedule else Icons.Outlined.Keyboard,
                            if (typing) "Use clock" else "Type the time", tint = OliveDark,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Cancel", color = Muted, fontSize = 16.sp) }
                    TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                        Text("OK", color = OliveDark, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

/** "Discard changes?" popup, shown when leaving a screen with unsaved changes. */
@Composable
fun DiscardDialog(message: String, onDiscard: () -> Unit, onKeepEditing: () -> Unit) {
    ConfirmDialog(
        icon = Icons.Outlined.WarningAmber,
        iconTint = OliveDark,
        iconBackground = YellowBright,
        title = "Discard changes?",
        message = message,
        confirmText = "Discard",
        confirmDanger = true,
        onConfirm = onDiscard,
        onDismiss = onKeepEditing,
        dismissText = "Keep editing",
    )
}

/**
 * Is ClassCue allowed to run in the background? Re-checked every time the screen comes back
 * (e.g. after the user returns from Android's popup or the phone's settings).
 */
@Composable
fun rememberBackgroundAllowed(): Boolean {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(BackgroundHelper.isAllowed(context)) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) allowed = BackgroundHelper.isAllowed(context)
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    return allowed
}

/** The current time, refreshed every 15 seconds so countdowns stay correct. */
@Composable
fun rememberNow(): LocalDateTime {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            now = LocalDateTime.now()
        }
    }
    return now
}

enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Outlined.Home),
    SCHEDULE("Schedule", Icons.Outlined.Schedule),
    SETTINGS("Reminders", Icons.Outlined.NotificationsNone),
}

/** The dark floating bottom bar from Figma: Home, Schedule, Reminder Settings (bell). */
@Composable
fun BottomNav(current: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(NavDark)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tab.entries.forEach { tab ->
            val selected = tab == current
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) YellowBright else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(horizontal = if (selected) 18.dp else 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    tab.icon, contentDescription = tab.label,
                    tint = if (selected) Ink else YellowBright,
                    modifier = Modifier.size(30.dp),
                )
                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    Text(tab.label, fontSize = 20.sp, color = Ink)
                }
            }
        }
    }
}

/** Green round back button + big title, like "Add Class" / "Class Details" in Figma. */
@Composable
fun BackTitle(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 16.dp, bottom = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Olive)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = OliveDark)
        }
        Spacer(Modifier.width(20.dp))
        Text(title, fontSize = 38.sp, color = Ink)
    }
}

/** Small white pill that says "Lecture" or "Laboratory". */
@Composable
fun TypePill(isLab: Boolean, modifier: Modifier = Modifier) {
    Text(
        if (isLab) "Laboratory" else "Lecture",
        fontSize = 10.sp,
        color = OliveDark,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .border(1.dp, OliveDark, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 1.dp),
    )
}

/** Rounded selectable chip used for days, Lecture/Lab, and "Remind me". */
@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Olive else ChipGray)
            .border(1.dp, if (selected) OliveDark.copy(alpha = 0.5f) else Muted.copy(alpha = 0.4f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        // maxLines + softWrap=false: the word never breaks into two lines (e.g. "Custo / m").
        Text(
            text,
            color = if (selected) Color.White else Ink,
            fontSize = 14.sp,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * The white rounded confirmation dialog from our "Delete Confirmation" frame.
 * Also used for the overlap warning.
 */
@Composable
fun ConfirmDialog(
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    title: String,
    message: String,
    confirmText: String,
    confirmDanger: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "Cancel",
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(56.dp).clip(CircleShape).background(iconBackground),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, null, tint = iconTint, modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.height(16.dp))
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = Ink)
                Spacer(Modifier.height(16.dp))
                Text(message, fontSize = 17.sp, textAlign = TextAlign.Center, color = Ink)
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        colors = if (confirmDanger)
                            ButtonDefaults.buttonColors(containerColor = DangerLight, contentColor = Danger)
                        else ButtonDefaults.buttonColors(containerColor = Olive, contentColor = Color.White),
                        border = if (confirmDanger) BorderStroke(1.dp, Danger) else null,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) { Text(confirmText, fontSize = 16.sp, maxLines = 1, softWrap = false) }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = ChipGray, contentColor = Muted),
                        border = BorderStroke(1.dp, Muted),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    ) { Text(dismissText, fontSize = 16.sp, maxLines = 1, softWrap = false) }
                }
            }
        }
    }
}
