package id.quranova.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import id.quranova.app.data.AuthRepository
import id.quranova.app.data.Profile
import id.quranova.app.data.Sync
import id.quranova.app.ui.QuranovaApp
import id.quranova.app.ui.screens.LoginScreen
import id.quranova.app.ui.theme.QTheme
import id.quranova.app.ui.theme.ThemePrefs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemePrefs.init(applicationContext)
        val launchRole = intent.getStringExtra("role")
        val launchScreen = intent.getStringExtra("screen")
        setContent {
            val isDark = ThemePrefs.darkMode
            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
            }

            var profile by remember { mutableStateOf<Profile?>(null) }
            var checking by remember { mutableStateOf(true) }
            var demo by rememberSaveable { mutableStateOf(launchRole != null) }

            LaunchedEffect(Unit) {
                if (launchRole == null) profile = AuthRepository.profileOrNull()
                checking = false
            }

            LaunchedEffect(profile?.id) {
                profile?.let { Sync.refresh(it) }
            }

            val signedIn = profile
            when {
                checking -> QTheme { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) }
                signedIn != null -> QuranovaApp(startRole = signedIn.role.name)
                demo -> QuranovaApp(startRole = launchRole ?: "MAHASISWA", startScreen = launchScreen)
                else -> LoginScreen(
                    onSignedIn = { profile = it },
                    onDemo = { demo = true },
                )
            }
        }
    }
}
