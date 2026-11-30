package com.group1.classcue.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.group1.classcue.R
import com.group1.classcue.data.Days
import com.group1.classcue.data.Occurrence
import com.group1.classcue.data.formatBreak
import com.group1.classcue.data.formatTime
import com.group1.classcue.data.occurrencesOn
import com.group1.classcue.ui.AppViewModel
import com.group1.classcue.ui.BottomNav
import com.group1.classcue.ui.Routes
import com.group1.classcue.ui.Tab
import com.group1.classcue.ui.TypePill
import com.group1.classcue.ui.goToTab
import com.group1.classcue.ui.theme.ChipGray
import com.group1.classcue.ui.theme.Cream
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.Olive
import com.group1.classcue.ui.theme.OliveDark
import com.group1.classcue.ui.theme.Sage
import com.group1.classcue.ui.theme.Yellow
import com.group1.classcue.ui.theme.YellowBright
import com.group1.classcue.ui.theme.subjectColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

private val STRIP_LABELS = listOf("M", "T", "W", "Th", "F", "St", "Sn")

@Composable
fun ScheduleScreen(vm: AppViewModel, nav: NavHostController) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    var selectedEpochDay by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selectedEpochDay)
    val weekStart = selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val dayList = occurrencesOn(classes, selected.dayOfWeek.value)

    Box(Modifier.fillMaxSize().background(Cream)) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 120.dp),
        ) {
            // Title + search
            Row(Modifier.fillMaxWidth().padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Schedule", fontSize = 44.sp, color = Ink, modifier = Modifier.weight(1f))
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(Sage).clickable { nav.navigate(Routes.SEARCH) },
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Filled.Search, "Search", tint = Ink, modifier = Modifier.size(30.dp)) }
            }

            // Month + previous / next week
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                ArrowButton(left = true) { selectedEpochDay = selected.minusWeeks(1).toEpochDay() }
                Text(
                    selected.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                    fontSize = 18.sp, color = Ink, textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
                )
                ArrowButton(left = false) { selectedEpochDay = selected.plusWeeks(1).toEpochDay() }
            }

            // Week strip
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (i in 0..6) {
                    val date = weekStart.plusDays(i.toLong())
                    val isSelected = date == selected
                    val weekend = i >= 5
                    val hasClass = occurrencesOn(classes, i + 1).isNotEmpty()
                    Column(
                        Modifier
                            .width(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Olive else Color.Transparent)
                            .clickable { selectedEpochDay = date.toEpochDay() }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val c = when {
                            isSelected -> Color.White
                            weekend -> Muted.copy(alpha = 0.6f)
                            else -> Ink
                        }
                        Text(STRIP_LABELS[i], fontSize = 17.sp, color = c)
                        Text("${date.dayOfMonth}", fontSize = 17.sp, color = c)
                        Box(
                            Modifier.size(5.dp).clip(CircleShape)
                                .background(if (hasClass && !isSelected) Olive else Color.Transparent),
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            when {
                classes.isEmpty() -> EmptySchedule(
                    title = "No classes yet",
                    message = "Add your first class and Cue will\nremind you before it starts.",
                ) { nav.navigate(Routes.ADD) }

                dayList.isEmpty() -> EmptySchedule(
                    title = "No classes on ${Days.FULL[selected.dayOfWeek.value - 1]}",
                    message = "Enjoy the free day, or add a class.",
                ) { nav.navigate(Routes.ADD) }

                else -> {
                    dayList.forEachIndexed { i, occ ->
                        if (i > 0) {
                            val gap = occ.start - dayList[i - 1].end
                            if (gap >= 15) BreakChip(gap)
                        }
                        ScheduleRow(occ, showDay = false) { nav.navigate(Routes.details(occ.subject.id)) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "+ Add", fontSize = 16.sp, color = Ink,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFDDD3C0))
                            .border(1.dp, Muted, RoundedCornerShape(50))
                            .clickable { nav.navigate(Routes.ADD) }
                            .padding(horizontal = 32.dp, vertical = 8.dp),
                    )
                }
            }
        }
        BottomNav(Tab.SCHEDULE, { nav.goToTab(it) }, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ArrowButton(left: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(ChipGray).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (left) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            if (left) "Previous week" else "Next week", tint = Ink,
        )
    }
}

@Composable
private fun BreakChip(minutes: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Spacer(Modifier.width(88.dp))
        Text(
            "${formatBreak(minutes)} BREAK",
            fontSize = 18.sp, color = OliveDark.copy(alpha = 0.8f), textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Yellow)
                .padding(vertical = 12.dp),
        )
    }
}

/** Class card with the time on the left. Used by Schedule and Search. */
@Composable
fun ScheduleRow(occ: Occurrence, showDay: Boolean, onClick: () -> Unit) {
    val colors = subjectColors(occ.subject.colorIndex)
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.width(88.dp).padding(top = 4.dp), horizontalAlignment = Alignment.End) {
            Text(formatTime(occ.start), fontSize = 16.sp, color = OliveDark)
            Text(
                if (showDay) Days.ABBR[occ.day - 1] else formatTime(occ.end),
                fontSize = 13.sp, color = Muted,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.background)
                .clickable(onClick = onClick)
                .padding(12.dp),
        ) {
            Text(
                "${occ.subject.code} - ${occ.subject.name}",
                fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = colors.title,
            )
            val sub = listOf(occ.schedule.room, occ.schedule.professor).filter { it.isNotBlank() }.joinToString(" · ")
            if (sub.isNotBlank()) Text(sub, fontSize = 14.sp, color = colors.text)
            Spacer(Modifier.height(4.dp))
            TypePill(occ.schedule.isLab)
        }
    }
}

/** Sleeping frog for empty days, from the "Empty Schedule" frame. */
@Composable
private fun EmptySchedule(title: String, message: String, onAdd: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("z Z", fontSize = 30.sp, color = Color(0xFF7A7AB8), fontWeight = FontWeight.Bold)
        Image(painterResource(R.drawable.frog_sleep), null, Modifier.size(200.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 28.sp, color = Ink, textAlign = TextAlign.Center)
        Text(message, fontSize = 17.sp, color = Muted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text(
            "+ Add Class", fontSize = 18.sp, color = Ink,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(YellowBright)
                .clickable(onClick = onAdd)
                .padding(horizontal = 48.dp, vertical = 10.dp),
        )
    }
}
