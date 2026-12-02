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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.group1.classcue.reminder.BackgroundHelper
import com.group1.classcue.ui.rememberBackgroundAllowed
import com.group1.classcue.ui.theme.OliveDark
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

/**
 * Keep reminders on time: asks Android to let ClassCue run in the background, so reminders
 * arrive even after the app is swiped away. On Oppo/Xiaomi/Vivo-type phones it also explains
 * the phone's own "Allow background activity / Auto launch" switches.
 */
@Composable
fun BackgroundScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val allowed = rememberBackgroundAllowed()
    val strictBrand = remember { BackgroundHelper.isStrictBrand() }

    // Normal phones: once allowed, there is nothing else to do.
    LaunchedEffect(allowed) { if (allowed && !strictBrand) onDone() }

    Column(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding().padding(32.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Image(painterResource(R.drawable.frog_flower), null, Modifier.size(200.dp))
        Spacer(Modifier.height(20.dp))
        Text("Keep reminders on time", fontSize = 30.sp, color = Ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(
            "Your phone may pause ClassCue to save battery. Allow it to run in the background " +
                "so reminders arrive even when the app is closed.",
            fontSize = 18.sp, color = Muted, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))

        if (!allowed) {
            Button(
                onClick = { context.startActivity(BackgroundHelper.requestIntent(context)) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Olive, contentColor = YellowBright),
            ) { Text("Allow", fontSize = 19.sp) }
        } else {
            Text("✓ ClassCue can run in the background", fontSize = 17.sp, color = OliveDark)
        }

        if (strictBrand) {
            Spacer(Modifier.height(20.dp))
            Text(
                "One more step for your phone: open App info → Battery usage, then turn on " +
                    "\"Allow background activity\" and \"Allow auto launch\" for ClassCue.",
                fontSize = 16.sp, color = Ink, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { context.startActivity(BackgroundHelper.appInfoIntent(context)) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                border = BorderStroke(1.dp, Ink),
            ) { Text("Open App info", fontSize = 19.sp, color = Ink) }
        }

        Spacer(Modifier.height(14.dp))
        if (allowed && strictBrand) {
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Olive, contentColor = YellowBright),
            ) { Text("Done", fontSize = 19.sp) }
        } else {
            OutlinedButton(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                border = BorderStroke(1.dp, Ink),
            ) { Text("Not now", fontSize = 19.sp, color = Ink) }
        }
        Spacer(Modifier.height(12.dp))
        Text("You can change this later in Reminder Settings.", fontSize = 14.sp, color = Muted)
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
