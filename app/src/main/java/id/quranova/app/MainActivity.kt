package id.quranova.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import id.quranova.app.data.AuthRepository
import id.quranova.app.data.Cloud
import id.quranova.app.data.Profile
import id.quranova.app.data.Sync
import id.quranova.app.ui.QuranovaApp
import id.quranova.app.ui.screens.LoginScreen
import id.quranova.app.ui.theme.HeroOnDarkPrimary
import id.quranova.app.ui.theme.QBrush
import id.quranova.app.ui.theme.QTheme
import id.quranova.app.ui.theme.ThemePrefs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemePrefs.init(applicationContext)
        Cloud.init(applicationContext)
        AuthRepository.init(applicationContext)

        setContent {
            val isDark = ThemePrefs.darkMode
            // Tampilkan profil cache seketika bila ada sesi sebelumnya agar startup terasa instan.
            var profile by remember { mutableStateOf<Profile?>(AuthRepository.loadCachedProfile()) }
            var checking by remember { mutableStateOf(profile == null) }

            LaunchedEffect(isDark) {
                // Header seluruh halaman (Onboarding, Login, dan Beranda) berlatar Navy gelap -> ikon status bar selalu terang.
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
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

            LaunchedEffect(Unit) {
                val restored = AuthRepository.profileOrNull()
                profile = restored
                checking = false
            }

            LaunchedEffect(profile?.id) {
                profile?.let { Sync.refresh(it) }
            }

            val signedIn = profile
            when {
                checking -> QTheme {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(QBrush.hero),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = HeroOnDarkPrimary)
                    }
                }
                signedIn != null -> QuranovaApp(
                    startRole = signedIn.role.name,
                    onSignedOut = { profile = null },
                )
                else -> LoginScreen(
                    onSignedIn = {
                        ThemePrefs.markOnboardingSeen(applicationContext)
                        profile = it
                    },
                )
            }
        }
    }
}
