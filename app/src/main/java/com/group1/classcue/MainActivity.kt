package com.group1.classcue

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.group1.classcue.ui.ClassCueNavHost
import com.group1.classcue.ui.theme.ClassCueTheme

/** The only Activity. Every screen is a Composable inside it (see ui/Navigation.kt). */
class MainActivity : ComponentActivity() {

    /** Set when the user taps a reminder notification: open that class's details. */
    private val openSubjectId = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readNotificationTap(intent)
        setContent {
            ClassCueTheme {
                ClassCueNavHost(
                    openSubjectId = openSubjectId.value,
                    onOpenedSubject = { openSubjectId.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readNotificationTap(intent)
    }

    private fun readNotificationTap(intent: Intent?) {
        val id = intent?.getLongExtra(EXTRA_OPEN_SUBJECT, -1L) ?: -1L
        if (id > 0) openSubjectId.value = id
        intent?.removeExtra(EXTRA_OPEN_SUBJECT)
    }

    companion object {
        const val EXTRA_OPEN_SUBJECT = "open_subject_id"
    }
}
