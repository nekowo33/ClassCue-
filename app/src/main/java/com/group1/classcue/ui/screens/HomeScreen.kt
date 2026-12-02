package com.group1.classcue.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.WarningAmber
import com.group1.classcue.ui.rememberBackgroundAllowed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.group1.classcue.data.Days
import com.group1.classcue.data.Occurrence
import com.group1.classcue.data.formatRange
import com.group1.classcue.data.formatTime
import com.group1.classcue.data.minuteOfDay
import com.group1.classcue.data.occurrencesOn
import com.group1.classcue.ui.AppViewModel
import com.group1.classcue.ui.BottomNav
import com.group1.classcue.ui.Routes
import com.group1.classcue.ui.Tab
import com.group1.classcue.ui.TypePill
import com.group1.classcue.ui.goToTab
import com.group1.classcue.ui.rememberNow
import com.group1.classcue.ui.theme.Brown
import com.group1.classcue.ui.theme.Cream
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.Olive
import com.group1.classcue.ui.theme.OliveDark
import com.group1.classcue.ui.theme.Sand
import com.group1.classcue.ui.theme.YellowBright
import com.group1.classcue.ui.theme.subjectColors
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(vm: AppViewModel, nav: NavHostController) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    val now = rememberNow()
    val nowMin = minuteOfDay(now)
    val today = now.dayOfWeek.value
    var showTomorrow by rememberSaveable { mutableStateOf(false) }
    val backgroundAllowed = rememberBackgroundAllowed()

    val todays = occurrencesOn(classes, today)
    val current = todays.firstOrNull { nowMin >= it.start && nowMin < it.end }

    // Up Next: the next class that has not started yet (today, or a later day this week).
    val upNext: Pair<Occurrence, Int>? = run {
        todays.firstOrNull { it.start > nowMin }?.let { return@run it to 0 }
        for (offset in 1..7) {
            val day = (today - 1 + offset) % 7 + 1
            occurrencesOn(classes, day).firstOrNull()?.let { return@run it to offset }
        }
        null
    }

    val greeting = when (now.hour) {
        in 0..11 -> "Good Morning,"
        in 12..17 -> "Good Afternoon,"
        else -> "Good Evening,"
    }
    val shownDate = if (showTomorrow) now.toLocalDate().plusDays(1) else now.toLocalDate()
    val shownList = occurrencesOn(classes, shownDate.dayOfWeek.value)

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
            Text(greeting, fontSize = 44.sp, color = Ink)
            Text(
                when (todays.size) {
                    0 -> "No classes today"
                    1 -> "1 class today"
                    else -> "${todays.size} classes today"
                },
                fontSize = 20.sp, color = Ink,
            )
            Spacer(Modifier.height(16.dp))

            // Shown until ClassCue may run in the background (otherwise reminders can be late).
            if (!backgroundAllowed) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(YellowBright)
                        .clickable { nav.navigate(Routes.BACKGROUND) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.WarningAmber, null, tint = OliveDark)
                    Spacer(Modifier.width(10.dp))
                    Text("Reminders may be late — tap to fix", fontSize = 16.sp, color = OliveDark, modifier = Modifier.weight(1f))
                    Text("Fix", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = OliveDark)
                }
                Spacer(Modifier.height(16.dp))
            }

            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CurrentClassCard(current, nowMin, Modifier.weight(1f).fillMaxHeight()) {
                    current?.let { nav.navigate(Routes.details(it.subject.id)) }
                }
                UpNextCard(upNext, Modifier.weight(1f).fillMaxHeight()) {
                    upNext?.let { nav.navigate(Routes.details(it.first.subject.id)) }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Today", fontSize = 30.sp,
                    color = if (!showTomorrow) Ink else Muted,
                    modifier = Modifier.clickable { showTomorrow = false },
                )
                Text("  ‖  ", fontSize = 26.sp, color = Muted)
                Text(
                    "Tomorrow", fontSize = 30.sp,
                    color = if (showTomorrow) Ink else Muted,
                    modifier = Modifier.clickable { showTomorrow = true },
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "+ Add", fontSize = 16.sp, color = Ink,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(YellowBright)
                        .clickable { nav.navigate(Routes.ADD) }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
            Text(shownDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")), fontSize = 17.sp, color = Ink)
            Spacer(Modifier.height(20.dp))

            if (shownList.isEmpty()) {
                Text(
                    if (showTomorrow) "No classes tomorrow. Enjoy your free day!" else "No classes today. Enjoy your free day!",
                    color = Muted, fontSize = 17.sp,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    textAlign = TextAlign.Center,
                )
            } else {
                shownList.forEachIndexed { i, occ ->
                    val done = !showTomorrow && nowMin >= occ.end
                    val active = !showTomorrow && occ == current
                    TimelineRow(
                        occ = occ, done = done, active = active,
                        isFirst = i == 0, isLast = i == shownList.lastIndex,
                        onClick = { nav.navigate(Routes.details(occ.subject.id)) },
                    )
                }
            }
        }
        BottomNav(Tab.HOME, { nav.goToTab(it) }, Modifier.align(Alignment.BottomCenter))
    }
}

/** Left green card: countdown ring for the class happening right now. */
@Composable
private fun CurrentClassCard(current: Occurrence?, nowMin: Int, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Olive)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (current != null) {
            val total = (current.end - current.start).coerceAtLeast(1)
            val left = current.end - nowMin
            Text(
                "${current.subject.code} (${formatRange(current.start, current.end)})",
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Ring(progress = left / total.toFloat()) {
                Text("$left", fontSize = 30.sp, color = Color.White)
                Text("mins", fontSize = 12.sp, color = Color.White)
            }
            Spacer(Modifier.height(4.dp))
            Text("Left until\nclass ends", fontSize = 12.sp, color = Color.White, textAlign = TextAlign.Center, lineHeight = 14.sp)
        } else {
            Text("Right now", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Ring(progress = 0f) {
                Text("Free", fontSize = 24.sp, color = Color.White)
            }
            Spacer(Modifier.height(4.dp))
            Text("No class\nright now", fontSize = 12.sp, color = Color.White, textAlign = TextAlign.Center, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun Ring(progress: Float, content: @Composable () -> Unit) {
    Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(Sand.copy(alpha = 0.7f), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            drawArc(
                Cream, -90f, 360f * progress.coerceIn(0f, 1f), false, Offset(inset, inset), arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) { content() }
    }
}

/** Right brown card: the next class and when its reminder will ring. */
@Composable
private fun UpNextCard(upNext: Pair<Occurrence, Int>?, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Brown)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val label = when (upNext?.second) {
            null, 0 -> "Up Next"
            1 -> "Up Next · Tomorrow"
            7 -> "Up Next · Next " + Days.ABBR[upNext.first.day - 1]
            else -> "Up Next · " + Days.ABBR[upNext.first.day - 1]
        }
        Text(
            label, fontSize = 11.sp, color = Ink,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(YellowBright)
                .padding(horizontal = 12.dp, vertical = 2.dp),
        )
        Spacer(Modifier.height(10.dp))
        if (upNext == null) {
            Spacer(Modifier.height(16.dp))
            Text("No upcoming\nclasses", fontSize = 20.sp, color = Color.White, textAlign = TextAlign.Center)
        } else {
            val occ = upNext.first
            Text(occ.subject.code, fontSize = 30.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(formatTime(occ.start) + " - " + formatTime(occ.end), fontSize = 13.sp, color = Color.White)
            if (occ.schedule.room.isNotBlank()) {
                Text(occ.schedule.room, fontSize = 11.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.NotificationsNone, null, tint = OliveDark, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("${occ.subject.remindMinutes} mins. before", fontSize = 11.sp, color = OliveDark)
            }
        }
    }
}

/** One row of the Today/Tomorrow timeline: time, dot on the line, and class card. */
@Composable
private fun TimelineRow(occ: Occurrence, done: Boolean, active: Boolean, isFirst: Boolean, isLast: Boolean, onClick: () -> Unit) {
    val colors = subjectColors(occ.subject.colorIndex)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
        Text(formatTime(occ.start), fontSize = 17.sp, color = Ink, modifier = Modifier.width(84.dp))
        Box(Modifier.width(28.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.width(3.dp).weight(1f).background(if (isFirst) Color.Transparent else Sand))
                Box(Modifier.width(3.dp).weight(1f).background(if (isLast) Color.Transparent else Sand))
            }
            Box(
                Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (done || active) Olive else Color.White)
                    .border(2.dp, Sand, CircleShape),
            )
        }
        Spacer(Modifier.width(12.dp))
        Row(
            Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.background.copy(alpha = if (done) 0.6f else 1f))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(occ.subject.code, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = colors.title, maxLines = 1)
                Text(
                    occ.schedule.room.ifBlank { formatRange(occ.start, occ.end) },
                    fontSize = 11.sp, color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            if (done) {
                Icon(Icons.Filled.Check, "Done", tint = OliveDark)
            } else {
                TypePill(occ.schedule.isLab)
            }
        }
    }
}
