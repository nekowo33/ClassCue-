package com.group1.classcue.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group1.classcue.R
import com.group1.classcue.ui.theme.Cream
import com.group1.classcue.ui.theme.Ink
import com.group1.classcue.ui.theme.Muted
import com.group1.classcue.ui.theme.Olive
import com.group1.classcue.ui.theme.YellowBright
import kotlinx.coroutines.delay

/** Splash: flower frog, app name, and a loading spinner. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1800)
        onDone()
    }
    Column(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(painterResource(R.drawable.frog_flower), null, Modifier.size(240.dp))
        Text("ClassCue", fontSize = 44.sp, color = Ink)
        Text("Never miss a class.", fontSize = 20.sp, color = Muted)
        Spacer(Modifier.height(40.dp))
        CircularProgressIndicator(color = Olive, trackColor = Olive.copy(alpha = 0.15f), strokeWidth = 8.dp, modifier = Modifier.size(72.dp))
    }
}

/** Welcome: waving frog and "Get started". (Sign in / Sign up removed: data is stored on the phone.) */
@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        Image(painterResource(R.drawable.frog_wave), null, Modifier.fillMaxWidth(0.75f))
        Spacer(Modifier.height(32.dp))
        Text("Welcome to ClassCue", fontSize = 32.sp, color = Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(
            "See your classes and get a reminder\nbefore each one",
            fontSize = 19.sp, color = Muted, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onGetStarted,
            modifier = Modifier.fillMaxWidth(0.8f).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Olive, contentColor = YellowBright),
        ) { Text("Get started", fontSize = 20.sp) }
        Spacer(Modifier.height(48.dp))
    }
}

/** Allow reminders: asks for notification permission (Android 13 and newer). */
@Composable
fun PermissionScreen(onDone: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onDone() // continue whether the user allowed or not
    }
    Column(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(painterResource(R.drawable.frog_heart), null, Modifier.size(220.dp))
        Spacer(Modifier.height(24.dp))
        Text("Allow reminders?", fontSize = 32.sp, color = Ink)
        Spacer(Modifier.height(12.dp))
        Text(
            "ClassCue needs notification permission to remind you before each class starts.",
            fontSize = 18.sp, color = Muted, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else onDone()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Olive, contentColor = YellowBright),
        ) { Text("Allow notifications", fontSize = 19.sp) }
        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            border = BorderStroke(1.dp, Ink),
        ) { Text("Not now", fontSize = 19.sp, color = Ink) }
        Spacer(Modifier.height(12.dp))
        Text("You can change this later in Settings.", fontSize = 14.sp, color = Muted)
    }
}
