package id.quranova.app.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.quranova.app.data.AuthRepository
import id.quranova.app.data.Profile
import id.quranova.app.ui.components.PrimaryButton
import id.quranova.app.ui.components.QCard
import id.quranova.app.ui.theme.Geist
import id.quranova.app.ui.theme.Q
import id.quranova.app.ui.theme.QTheme
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onSignedIn: (Profile) -> Unit, onDemo: () -> Unit) {
    var register by remember { mutableStateOf(false) }
    var nim by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submit() {
        error = null
        if (email.isBlank() || password.isBlank()) {
            error = "Email dan kata sandi wajib diisi."
            return
        }
        if (register && (nim.isBlank() || name.isBlank())) {
            error = "NIM dan nama lengkap wajib diisi."
            return
        }
        busy = true
        scope.launch {
            val result = if (register) {
                AuthRepository.signUpStudent(nim, name, email, password)
            } else {
                AuthRepository.signIn(email, password)
            }
            busy = false
            result.onSuccess(onSignedIn).onFailure { error = it.message?.take(180) ?: "Gagal terhubung ke server." }
        }
    }

    QTheme {
        Surface(Modifier.fillMaxSize(), color = Q.ground) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 40.dp),
            ) {
                Text("QURANOVA", fontFamily = Geist, fontSize = 30.sp, color = Q.text)
                Spacer(Modifier.height(6.dp))
                Text("Mentoring Al-Qur'an kampus", fontSize = 13.sp, color = Q.muted)
                Spacer(Modifier.height(28.dp))

                Row(Modifier.fillMaxWidth()) {
                    TabLabel("Masuk", !register, Modifier.weight(1f)) { register = false; error = null }
                    TabLabel("Daftar", register, Modifier.weight(1f)) { register = true; error = null }
                }
                Spacer(Modifier.height(16.dp))

                QCard {
                    if (register) {
                        Field("NIM", nim, { nim = it }, placeholder = "Contoh: 2405011", keyboard = KeyboardType.Number)
                        Field("Nama lengkap", name, { name = it }, placeholder = "Sesuai data akademik")
                    }
                    Field("Email", email, { email = it }, placeholder = "nama@kampus.ac.id", keyboard = KeyboardType.Email)
                    Field("Kata sandi", password, { password = it }, placeholder = "Minimal 6 karakter", password = true)

                    if (error != null) {
                        Text(error!!, fontSize = 12.sp, lineHeight = 17.sp, color = Q.negative)
                        Spacer(Modifier.height(10.dp))
                    }

                    PrimaryButton(
                        text = when {
                            busy -> "Memproses..."
                            register -> "Daftar sebagai mahasiswa"
                            else -> "Masuk"
                        },
                        onClick = { if (!busy) submit() },
                        enabled = !busy,
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    if (register) {
                        "Pendaftaran memakai NIM yang sudah di-whitelist dosen. Akun baru berperan mahasiswa; peran lain diatur admin."
                    } else {
                        "Gunakan email dan kata sandi akun QURANOVA Anda."
                    },
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Q.faint,
                )

                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .background(Q.surface, RoundedCornerShape(6.dp))
                        .border(1.dp, Q.border, RoundedCornerShape(6.dp))
                        .clickable { onDemo() }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Masuk mode demo (data contoh)", fontSize = 13.sp, color = Q.text)
                }
            }
        }
    }
}

@Composable
private fun TabLabel(text: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clickable { onClick() }) {
        Text(
            text,
            fontFamily = Geist,
            fontSize = 15.sp,
            color = if (active) Q.text else Q.muted,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (active) Q.ink else Q.rule),
        )
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    keyboard: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, color = Q.muted)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .background(Q.white, RoundedCornerShape(6.dp))
                .border(1.dp, Q.control, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            if (value.isEmpty()) Text(placeholder, fontSize = 14.sp, color = Q.faint)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = Geist, fontSize = 14.sp, color = Q.text),
                cursorBrush = SolidColor(Q.ink),
                keyboardOptions = KeyboardOptions(keyboardType = keyboard),
                visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
