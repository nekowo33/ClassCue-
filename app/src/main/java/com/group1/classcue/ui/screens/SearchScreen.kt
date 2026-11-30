package com.group1.classcue.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.group1.classcue.data.Days
import com.group1.classcue.data.Occurrence
import com.group1.classcue.ui.AppViewModel
import com.group1.classcue.ui.Routes
import com.group1.classcue.ui.theme.AncizarSans
import com.group1.classcue.ui.theme.Cream
import com.group1.classcue.ui.theme.Danger
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.Sand

/** Search classes from all days by code, name, room, or professor. */
@Composable
fun SearchScreen(vm: AppViewModel, nav: NavHostController) {
    val classes by vm.classes.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    val q = query.trim()
    val results: List<Occurrence> = if (q.isEmpty()) emptyList() else classes
        .filter { c ->
            c.subject.code.contains(q, true) || c.subject.name.contains(q, true) ||
                c.schedules.any { it.room.contains(q, true) || it.professor.contains(q, true) }
        }
        .flatMap { c -> c.schedules.flatMap { s -> Days.list(s.days).map { d -> Occurrence(c.subject, s, d) } } }
        .sortedWith(compareBy({ it.day }, { it.start }))

    Column(
        Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Close, "Close search", tint = Danger,
                modifier = Modifier.size(36.dp).clickable { nav.popBackStack() },
            )
            Spacer(Modifier.width(12.dp))
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(Sand.copy(alpha = 0.6f))
                    .border(1.dp, Ink, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Search, null, tint = Ink, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Search classes", fontSize = 20.sp, color = Muted)
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 20.sp, color = Ink, fontFamily = AncizarSans),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (q.isEmpty()) {
                Text("Type a course code, subject, room, or professor.", color = Muted, fontSize = 15.sp)
            } else {
                Text(
                    "${results.size} result${if (results.size == 1) "" else "s"} for \"$q\"",
                    color = Muted, fontSize = 14.sp,
                )
                Spacer(Modifier.height(8.dp))
                results.forEach { occ ->
                    ScheduleRow(occ, showDay = true) { nav.navigate(Routes.details(occ.subject.id)) }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    "Showing classes from all days", color = Muted, fontSize = 16.sp,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
