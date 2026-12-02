package com.group1.classcue.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.group1.classcue.data.Days
import com.group1.classcue.data.ScheduleEntity
import com.group1.classcue.data.SubjectEntity
import com.group1.classcue.data.formatTime
import com.group1.classcue.ui.AppViewModel
import com.group1.classcue.ui.BackTitle
import com.group1.classcue.ui.ClassTimePicker
import com.group1.classcue.ui.ConfirmDialog
import com.group1.classcue.ui.DiscardDialog
import com.group1.classcue.ui.SelectChip
import com.group1.classcue.ui.theme.AncizarSans
import com.group1.classcue.ui.theme.ChipGray
import com.group1.classcue.ui.theme.Cream
import com.group1.classcue.ui.theme.Danger
import com.group1.classcue.ui.theme.DangerLight
import com.group1.classcue.ui.theme.FieldFill
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.Olive
import com.group1.classcue.ui.theme.OliveDark
import com.group1.classcue.ui.theme.Panel
import com.group1.classcue.ui.theme.Yellow
import com.group1.classcue.ui.theme.YellowBright
import kotlinx.coroutines.launch

/** One "Schedule N" block in the form. Times are null until the user picks them. */
private data class BlockForm(
    val days: Int = 0,
    val start: Int? = null,
    val end: Int? = null,
    val room: String = "",
    val professor: String = "",
    val isLab: Boolean = false,
)

private val REMIND_PRESETS = listOf(5, 10, 15)

/** Keeps the schedule blocks when the screen rotates (6 values per block). */
private val BlocksSaver = listSaver<SnapshotStateList<BlockForm>, Any>(
    save = { list ->
        list.flatMap { listOf(it.days, it.start ?: -1, it.end ?: -1, it.room, it.professor, it.isLab) }
    },
    restore = { flat ->
        flat.chunked(6).map {
            BlockForm(
                days = it[0] as Int,
                start = (it[1] as Int).takeIf { v -> v >= 0 },
                end = (it[2] as Int).takeIf { v -> v >= 0 },
                room = it[3] as String,
                professor = it[4] as String,
                isLab = it[5] as Boolean,
            )
        }.toMutableStateList()
    },
)

/** Add Class (subjectId = 0) and Edit Class (subjectId > 0) share this screen. */
@Composable
fun EditClassScreen(vm: AppViewModel, nav: NavHostController, subjectId: Long) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val isEdit = subjectId > 0

    var code by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var remind by rememberSaveable { mutableStateOf(settings.defaultMinutes) }
    var customText by rememberSaveable { mutableStateOf(settings.defaultMinutes.toString()) }
    var useCustom by rememberSaveable { mutableStateOf(settings.defaultMinutes !in REMIND_PRESETS) }
    val blocks = rememberSaveable(saver = BlocksSaver) { mutableStateListOf(BlockForm()) }
    var loaded by rememberSaveable { mutableStateOf(!isEdit) }
    var existing by remember { mutableStateOf<SubjectEntity?>(null) }

    // Error messages shown under the fields (input checking).
    val errors = remember { mutableStateMapOf<String, String>() }
    var overlapWith by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    // Which time is being picked: (starting time, what to do with the picked time)
    var timeRequest by remember { mutableStateOf<Pair<Int, (Int) -> Unit>?>(null) }

    // Unsaved-changes check: a "fingerprint" of the form when it opened, compared with now.
    fun fingerprint() = listOf(
        code.trim(), name.trim(), notes.trim(),
        if (useCustom) "custom:$customText" else "preset:$remind",
        blocks.toList(),
    ).toString()
    var initialPrint by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { if (!isEdit && initialPrint == null) initialPrint = fingerprint() }
    val hasChanges = initialPrint != null && fingerprint() != initialPrint
    var askDiscard by remember { mutableStateOf(false) }
    // Which "Schedule N" block the user wants to remove (null = none, no popup).
    var removeIndex by remember { mutableStateOf<Int?>(null) }

    // Back gesture / Back button / green arrow: ask first if something changed.
    // (Android does not let apps stop the Home button; the form is kept instead, see rememberSaveable.)
    fun requestExit() {
        if (hasChanges) askDiscard = true else nav.popBackStack()
    }
    BackHandler(enabled = hasChanges && !saving) { askDiscard = true }

    // Edit: fill the form with the saved class.
    LaunchedEffect(subjectId) {
        if (isEdit) {
            val item = vm.load(subjectId)
            if (item != null) {
                existing = item.subject
                if (!loaded) {
                    code = item.subject.code
                    name = item.subject.name
                    notes = item.subject.notes
                    remind = item.subject.remindMinutes
                    useCustom = remind !in REMIND_PRESETS
                    customText = remind.toString()
                    blocks.clear()
                    blocks.addAll(item.schedules.map {
                        BlockForm(it.days, it.startMinute, it.endMinute, it.room, it.professor, it.isLab)
                    })
                    if (blocks.isEmpty()) blocks.add(BlockForm())
                    loaded = true
                    initialPrint = fingerprint()
                }
            }
        }
    }

    fun buildSchedules() = blocks.map {
        ScheduleEntity(
            days = it.days, startMinute = it.start ?: 0, endMinute = it.end ?: 0,
            room = it.room.trim(), professor = it.professor.trim(), isLab = it.isLab,
        )
    }

    fun buildSubject() = (existing ?: SubjectEntity(code = "", name = "")).copy(
        code = code.trim().uppercase(),
        name = name.trim(),
        notes = notes.trim(),
        remindMinutes = remind,
    )

    fun doSave() {
        saving = true
        scope.launch {
            val msg = vm.save(buildSubject(), buildSchedules())
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            nav.popBackStack()
        }
    }

    /** Input checking: required fields, valid times, then overlap warning. */
    fun validateAndSave() {
        errors.clear()
        if (code.isBlank()) errors["code"] = "Please enter the course code"
        if (name.isBlank()) errors["name"] = "Please enter the subject name"
        blocks.forEachIndexed { i, b ->
            if (b.days == 0) errors["days$i"] = "Pick at least one day"
            if (b.start == null || b.end == null) errors["time$i"] = "Pick the start and end time"
            else if (b.end <= b.start) errors["time$i"] = "End time must be after start time"
        }
        if (useCustom) {
            val n = customText.toIntOrNull()
            if (n == null || n !in 1..120) errors["remind"] = "Enter 1 to 120 minutes"
            else remind = n
        }
        if (errors.isNotEmpty()) {
            Toast.makeText(context, "Please fix the fields in red", Toast.LENGTH_SHORT).show()
            return
        }
        val overlap = vm.findOverlap(subjectId, buildSchedules())
        if (overlap != null) overlapWith = overlap else doSave()
    }

    // Outer column: the scrolling form on top, the "Save Class" button pinned at the bottom.
    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(), // the pinned button moves up above the keyboard
    ) {
    Column(
        Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        BackTitle(if (isEdit) "Edit Class" else "Add Class") { requestExit() }

        FormLabel("Course Code")
        PillField(code, { code = it; errors.remove("code") }, "e.g. IT102", errors["code"], caps = true)
        Spacer(Modifier.height(10.dp))
        FormLabel("Subject Name")
        PillField(name, { name = it; errors.remove("name") }, "e.g. Mobile App Development", errors["name"])
        Spacer(Modifier.height(16.dp))

        FormLabel("Schedule")
        blocks.forEachIndexed { i, b ->
            ScheduleBlock(
                index = i,
                block = b,
                canRemove = blocks.size > 1,
                dayError = errors["days$i"],
                timeError = errors["time$i"],
                onChange = { new ->
                    blocks[i] = new
                    if (new.days != 0) errors.remove("days$i")
                    if (new.start != null && new.end != null) errors.remove("time$i")
                },
                onRemove = { removeIndex = i }, // ask first (see dialog below)
                pickTime = { initial, onPicked -> timeRequest = (initial ?: (8 * 60)) to onPicked },
            )
            Spacer(Modifier.height(12.dp))
        }

        // "+ Add another day" (dashed button)
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(28.dp))
                .drawBehind {
                    drawRoundRect(
                        color = Muted,
                        cornerRadius = CornerRadius(28.dp.toPx()),
                        style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))),
                    )
                }
                .clickable { blocks.add(BlockForm(isLab = blocks.last().isLab)) },
            contentAlignment = Alignment.Center,
        ) { Text("+ Add another day", fontSize = 19.sp, color = Muted) }
        Spacer(Modifier.height(20.dp))

        // Notes (optional)
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Yellow)
                .padding(18.dp),
        ) {
            Text("Notes", fontSize = 14.sp, color = Muted)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                if (notes.isEmpty()) Text("Add notes here (optional)", fontSize = 16.sp, color = OliveDark.copy(alpha = 0.7f))
                BasicTextField(
                    value = notes, onValueChange = { notes = it },
                    textStyle = TextStyle(fontSize = 16.sp, color = OliveDark, fontFamily = AncizarSans),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        // Remind me
        FormLabel("Remind me")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            REMIND_PRESETS.forEach { m ->
                SelectChip("${m}m", !useCustom && remind == m, { useCustom = false; remind = m; errors.remove("remind") }, Modifier.weight(1f))
            }
            SelectChip("Custom", useCustom, { useCustom = true }, Modifier.weight(1f))
        }
        if (useCustom) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it.filter(Char::isDigit).take(3); errors.remove("remind") },
                    singleLine = true,
                    isError = errors["remind"] != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(96.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = fieldColors(),
                )
                Spacer(Modifier.width(10.dp))
                Text("minutes before (1–120)", color = Ink, fontSize = 15.sp, maxLines = 1, softWrap = false)
            }
            errors["remind"]?.let { ErrorText(it) }
        }
        if (!settings.enabled) {
            Text(
                "Reminders are off — turn them on in Reminder Settings.",
                fontSize = 13.sp, color = Muted,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    // Floating "Save Class" button: always visible, no need to scroll down.
    Box(
        Modifier
            .fillMaxWidth()
            .background(Cream)
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Button(
            onClick = { if (!saving) validateAndSave() },
            modifier = Modifier.fillMaxWidth().height(58.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Olive, contentColor = Color.White),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        ) { Text("Save Class", fontSize = 22.sp) }
    }
    }

    timeRequest?.let { (initial, onPicked) ->
        ClassTimePicker(
            title = "Select time",
            initialMinute = initial,
            onDismiss = { timeRequest = null },
            onConfirm = { onPicked(it); timeRequest = null },
        )
    }

    // "Remove Schedule N?" confirmation for the trash icon on a schedule block.
    removeIndex?.let { index ->
        val b = blocks.getOrNull(index)
        if (b == null) {
            removeIndex = null
        } else {
            val days = Days.list(b.days).joinToString(", ") { Days.ABBR[it - 1] }
            val time = if (b.start != null && b.end != null) "${formatTime(b.start)} - ${formatTime(b.end)}" else ""
            val summary = listOf(days, time).filter { it.isNotBlank() }.joinToString(" · ")
            ConfirmDialog(
                icon = Icons.Outlined.Delete,
                iconTint = Danger,
                iconBackground = DangerLight,
                title = "Remove Schedule ${index + 1}?",
                message = (if (summary.isBlank()) "This schedule" else "This schedule ($summary)") +
                    " will be removed from the class. Press Save Class to keep the change.",
                confirmText = "Remove",
                confirmDanger = true,
                onConfirm = {
                    blocks.removeAt(index)
                    errors.clear()
                    removeIndex = null
                },
                onDismiss = { removeIndex = null },
            )
        }
    }

    if (askDiscard) {
        DiscardDialog(
            message = if (isEdit) "You have unsaved changes to this class." else "This class has not been saved yet.",
            onDiscard = { askDiscard = false; nav.popBackStack() },
            onKeepEditing = { askDiscard = false },
        )
    }

    // Overlap warning: let the user decide.
    overlapWith?.let { other ->
        ConfirmDialog(
            icon = Icons.Outlined.WarningAmber,
            iconTint = OliveDark,
            iconBackground = YellowBright,
            title = "Schedule overlap",
            message = "This class overlaps with $other. Save anyway?",
            confirmText = "Save anyway",
            confirmDanger = false,
            onConfirm = { overlapWith = null; doSave() },
            onDismiss = { overlapWith = null },
        )
    }
}

@Composable
private fun ScheduleBlock(
    index: Int,
    block: BlockForm,
    canRemove: Boolean,
    dayError: String?,
    timeError: String?,
    onChange: (BlockForm) -> Unit,
    onRemove: () -> Unit,
    pickTime: (Int?, (Int) -> Unit) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Panel)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Schedule ${index + 1}", fontSize = 17.sp, color = OliveDark, modifier = Modifier.weight(1f))
            if (canRemove) {
                Icon(
                    Icons.Outlined.Delete, "Remove schedule ${index + 1}", tint = OliveDark,
                    modifier = Modifier.size(28.dp).clickable(onClick = onRemove),
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        // Day circles M T W Th F S Sn
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (d in 1..7) {
                val on = Days.has(block.days, d)
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (on) Olive else ChipGray)
                        .clickable { onChange(block.copy(days = Days.toggle(block.days, d))) },
                    contentAlignment = Alignment.Center,
                ) { Text(Days.SHORT[d - 1], color = if (on) Color.White else Ink, fontSize = 15.sp) }
            }
        }
        dayError?.let { ErrorText(it) }
        Spacer(Modifier.height(12.dp))

        // Start and end time
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimeBox("Start Time", block.start, timeError != null, Modifier.weight(1f)) {
                pickTime(block.start) { onChange(block.copy(start = it)) }
            }
            TimeBox("End Time", block.end, timeError != null, Modifier.weight(1f)) {
                pickTime(block.end ?: block.start?.plus(60)) { onChange(block.copy(end = it)) }
            }
        }
        timeError?.let { ErrorText(it) }
        Spacer(Modifier.height(10.dp))

        Text("Optional", fontSize = 14.sp, color = OliveDark)
        Spacer(Modifier.height(6.dp))
        SmallField(block.room, { onChange(block.copy(room = it)) }, "Venue / Room")
        Spacer(Modifier.height(8.dp))
        SmallField(block.professor, { onChange(block.copy(professor = it)) }, "Professor")
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)) {
            SelectChip("Lecture", !block.isLab, { onChange(block.copy(isLab = false)) }, Modifier.width(120.dp))
            SelectChip("Laboratory", block.isLab, { onChange(block.copy(isLab = true)) }, Modifier.width(120.dp))
        }
    }
}

@Composable
private fun TimeBox(placeholder: String, minute: Int?, isError: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FieldFill)
            .border(1.dp, if (isError) Danger else Muted, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            minute?.let { formatTime(it) } ?: placeholder,
            fontSize = 17.sp, color = if (minute == null) Muted else Ink,
        )
    }
}

@Composable
private fun SmallField(value: String, onChange: (String) -> Unit, placeholder: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FieldFill)
            .border(1.dp, Muted, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) Text(placeholder, fontSize = 16.sp, color = Muted)
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = TextStyle(fontSize = 16.sp, color = Ink, fontFamily = AncizarSans),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PillField(
    value: String, onChange: (String) -> Unit, placeholder: String, error: String?, caps: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, fontSize = 18.sp, color = Muted) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it, color = Danger) } },
        textStyle = TextStyle(fontSize = 18.sp, fontFamily = AncizarSans, color = Ink),
        keyboardOptions = KeyboardOptions(
            capitalization = if (caps) KeyboardCapitalization.Characters else KeyboardCapitalization.Words,
        ),
        shape = RoundedCornerShape(50),
        colors = fieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = Color.White,
    focusedBorderColor = Olive,
    unfocusedBorderColor = Muted,
    errorBorderColor = Danger,
    cursorColor = OliveDark,
)

@Composable
private fun FormLabel(text: String) {
    Text(text, fontSize = 15.sp, color = Muted, modifier = Modifier.padding(start = 6.dp, bottom = 6.dp))
}

@Composable
private fun ErrorText(text: String) {
    Text(text, color = Danger, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, start = 4.dp))
}
