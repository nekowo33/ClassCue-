package com.group1.classcue.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.group1.classcue.data.Days
import com.group1.classcue.data.formatRange
import com.group1.classcue.ui.AppViewModel
import com.group1.classcue.ui.BackTitle
import com.group1.classcue.ui.ConfirmDialog
import com.group1.classcue.ui.Routes
import com.group1.classcue.ui.theme.Cream
import com.group1.classcue.ui.theme.Danger
import com.group1.classcue.ui.theme.DangerLight
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.OliveDark
import com.group1.classcue.ui.theme.Yellow
import com.group1.classcue.ui.theme.subjectColors

@Composable
fun DetailsScreen(vm: AppViewModel, nav: NavHostController, subjectId: Long) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val item = classes.firstOrNull { it.subject.id == subjectId }
    var askDelete by remember { mutableStateOf(false) }
    var deleted by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Class no longer exists (e.g. just deleted): go back.
    LaunchedEffect(item, deleted) {
        if (deleted && item == null) nav.popBackStack()
    }
    if (item == null) {
        Column(Modifier.fillMaxSize().background(Cream)) {}
        return
    }
    val s = item.subject
    val colors = subjectColors(s.colorIndex)

    // One line per meeting, e.g. "Tuesday · 8:00 - 9:00 AM"
    val meetingLines = item.schedules.flatMap { sch ->
        Days.list(sch.days).map { d -> d to "${Days.FULL[d - 1]} · ${formatRange(sch.startMinute, sch.endMinute)}" }
    }.sortedBy { it.first }.map { it.second }

    val rooms = item.schedules.map { it.room }.filter { it.isNotBlank() }.distinct()
    val profs = item.schedules.map { it.professor }.filter { it.isNotBlank() }.distinct()
    val types = item.schedules.map { it.isLab }.distinct()
    val typeLabel = when {
        types.size > 1 -> "Lecture + Lab"
        types.firstOrNull() == true -> "Lab"
        else -> "Lecture"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        BackTitle("Class Details") { nav.popBackStack() }

        // Big colored header card
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.background)
                .padding(20.dp),
        ) {
            Text(
                typeLabel, fontSize = 13.sp, color = OliveDark,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(horizontal = 18.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text("${s.code} - ${s.name}", fontSize = 26.sp, color = colors.title)
            Spacer(Modifier.height(4.dp))
            meetingLines.forEach { Text(it, fontSize = 15.sp, color = colors.text) }
        }
        Spacer(Modifier.height(20.dp))

        InfoBox(Icons.Outlined.LocationOn, "Room", rooms.joinToString(", ").ifBlank { "No room set (find a vacant room)" })
        InfoBox(Icons.Outlined.Person, "Professor", profs.joinToString(", ").ifBlank { "Not set" })
        InfoBox(
            Icons.Outlined.NotificationsNone, "Reminder",
            "${s.remindMinutes} minute${if (s.remindMinutes == 1) "" else "s"} before class starts",
        )

        if (s.notes.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Yellow)
                    .padding(20.dp),
            ) {
                Text("Notes", fontSize = 14.sp, color = Muted)
                Spacer(Modifier.height(8.dp))
                Text(s.notes, fontSize = 17.sp, color = OliveDark)
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { nav.navigate(Routes.edit(s.id)) },
                modifier = Modifier.weight(1f).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OliveDark, contentColor = Color.White),
            ) { Text("Edit Class", fontSize = 17.sp) }
            OutlinedButton(
                onClick = { askDelete = true },
                modifier = Modifier.weight(1f).height(52.dp),
                border = BorderStroke(1.dp, Danger),
            ) { Text("Delete", fontSize = 17.sp, color = Danger) }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (askDelete) {
        ConfirmDialog(
            icon = Icons.Outlined.Delete,
            iconTint = Danger,
            iconBackground = DangerLight,
            title = "Delete this class?",
            message = "${s.code} - ${s.name} (${meetingLines.joinToString("; ")}) will be removed and its reminders will be cancelled.",
            confirmText = "Delete",
            confirmDanger = true,
            onConfirm = {
                askDelete = false
                deleted = true
                vm.delete(s.id)
                Toast.makeText(context, "${s.code} deleted", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { askDelete = false },
        )
    }
}

@Composable
private fun InfoBox(icon: ImageVector, label: String, value: String) {
    Row(
        Modifier
            .padding(vertical = 6.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Muted, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = OliveDark, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, fontSize = 14.sp, color = Muted)
            Text(value, fontSize = 17.sp, color = OliveDark)
        }
    }
}
