package id.quranova.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import id.quranova.app.data.Gender
import id.quranova.app.data.Live
import id.quranova.app.data.RepoWrite
import id.quranova.app.data.Role
import id.quranova.app.data.Sample
import id.quranova.app.data.Sync
import id.quranova.app.data.User
import kotlinx.coroutines.launch
import id.quranova.app.ui.components.DividerLine
import id.quranova.app.ui.components.FilterChips
import id.quranova.app.ui.components.PageHead
import id.quranova.app.ui.components.PrimaryButton
import id.quranova.app.ui.components.QCard
import id.quranova.app.ui.components.SectionHead
import id.quranova.app.ui.components.StatusPill
import id.quranova.app.ui.components.Tone
import id.quranova.app.ui.theme.Geist
import id.quranova.app.ui.theme.GeistMono
import id.quranova.app.ui.theme.Q
import id.quranova.app.ui.theme.QuranTextStyles

@Composable
fun AdminAccountsScreen() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val accounts = Sample.usersForAdmin
    var addOpen by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    PageHead("Manajemen akun", "${accounts.size} akun aktif · peran diatur Admin")
    Text(
        "Admin membuat akun Dosen, Pementor, dan PJ. Akun mahasiswa lahir otomatis dari whitelist NIM.",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp),
    )

    Spacer(Modifier.height(14.dp))
    QCard(padding = 0) {
        Column {
            Row(Modifier.fillMaxWidth()) {
                MiniStat("Dosen", "${accounts.count { it.role == Role.DOSEN }}", Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(52.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant))
                MiniStat("Pementor", "${accounts.count { it.role == Role.PEMENTOR }}", Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(52.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant))
                MiniStat("PJ", "${accounts.count { it.role == Role.PJ }}", Modifier.weight(1f))
            }
        }
    }

    SectionHead("Daftar akun")
    QCard(padding = 0) {
        Column {
            accounts.forEachIndexed { index, user ->
                if (index > 0) Box(Modifier.padding(horizontal = 16.dp)) { DividerLine() }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(user.name, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${user.nimNip} · ${user.phone.ifBlank { "nomor belum diisi" }}",
                            fontSize = 11.sp,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(
                        user.role.label,
                        if (user.role == Role.DOSEN) Tone.DATA else Tone.NEUTRAL,
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    PrimaryButton("Tambah akun", onClick = { addOpen = true })
    Spacer(Modifier.height(8.dp))
    Text(
        "Hak akses mengikuti peran: hanya Dosen yang mengesahkan nilai, hanya Pementor yang menilai mentoring dan hafalan.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (addOpen) {
        AddAccountDialog(
            existing = accounts.map { it.nimNip }.toSet(),
            busy = busy,
            onClose = { if (!busy) addOpen = false },
            onSave = { name, identity, email, password, phone, role, gender ->
                val profile = Live.profile
                if (profile == null) {
                    Toast.makeText(context, "Masuk sebagai Admin untuk menambah akun", Toast.LENGTH_LONG).show()
                } else {
                    busy = true
                    scope.launch {
                        RepoWrite.adminCreateAccount(
                            email = email,
                            password = password,
                            fullName = name,
                            role = role.name,
                            nimNip = identity.ifBlank { null },
                            phone = phone.ifBlank { null },
                            gender = gender?.name,
                        ).onSuccess {
                            Sync.refresh(profile)
                            addOpen = false
                        }.onFailure {
                            Toast.makeText(context, it.message ?: "Gagal membuat akun", Toast.LENGTH_LONG).show()
                        }
                        busy = false
                    }
                }
            },
        )
    }
}

@Composable
private fun AddAccountDialog(
    existing: Set<String>,
    busy: Boolean,
    onClose: () -> Unit,
    onSave: (name: String, identity: String, email: String, password: String, phone: String, role: Role, gender: Gender?) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var identity by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var genderLabel by remember { mutableStateOf(Gender.IKHWAN.label) }
    var roleLabel by remember { mutableStateOf(Role.PEMENTOR.label) }
    val role = Role.entries.first { it.label == roleLabel }
    val needsGender = role == Role.PEMENTOR || role == Role.PJ
    val duplicate = identity.isNotBlank() && identity in existing
    val emailOk = email.contains("@") && email.contains(".")
    val valid = name.isNotBlank() && emailOk && password.length >= 6 && !duplicate &&
        (!needsGender || genderLabel.isNotBlank())

    Dialog(onDismissRequest = { if (!busy) onClose() }) {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.surface, shape = androidx.compose.material3.MaterialTheme.shapes.large) {
            Column(Modifier.padding(18.dp)) {
                Text("Tambah akun", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text("Akun langsung bisa login memakai email & kata sandi ini.", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                AccountField("Nama lengkap", name, { name = it }, "Nama sesuai data kampus", Geist)
                Spacer(Modifier.height(10.dp))
                AccountField("NIP / NIM (opsional)", identity, { identity = it }, "1926… atau 47124…", GeistMono)
                Spacer(Modifier.height(10.dp))
                AccountField("Email", email, { email = it.trim() }, "nama@pnup.ac.id", Geist)
                Spacer(Modifier.height(10.dp))
                AccountField("Kata sandi", password, { password = it }, "minimal 6 karakter", Geist)
                Spacer(Modifier.height(10.dp))
                AccountField("Nomor WhatsApp", phone, { phone = it }, "+62 812-…", Geist)
                Spacer(Modifier.height(12.dp))
                Text("Peran", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                FilterChips(
                    Role.entries.filter { it != Role.MAHASISWA }.map { it.label },
                    roleLabel,
                    { roleLabel = it },
                )
                if (needsGender) {
                    Spacer(Modifier.height(12.dp))
                    Text("Gender", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    FilterChips(Gender.entries.map { it.label }, genderLabel, { genderLabel = it })
                }
                if (duplicate) {
                    Spacer(Modifier.height(8.dp))
                    Text("NIP / NIM sudah dipakai akun lain.", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                }
                if (email.isNotBlank() && !emailOk) {
                    Spacer(Modifier.height(8.dp))
                    Text("Format email tidak valid.", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    if (busy) "Menyimpan…" else "Simpan akun",
                    onClick = {
                        onSave(
                            name.trim(),
                            identity.trim(),
                            email.trim(),
                            password,
                            phone.trim(),
                            role,
                            if (needsGender) Gender.entries.first { it.label == genderLabel } else null,
                        )
                    },
                    enabled = valid && !busy,
                )
            }
        }
    }
}

@Composable
private fun AccountField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    family: FontFamily,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .border(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 13.dp),
        ) {
            if (value.isEmpty()) Text(placeholder, fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = family, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(androidx.compose.material3.MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AdminKelasScreen() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val classes = Sample.classes
    var addOpen by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val dosenOptions = Sample.accounts.filter { it.role == Role.DOSEN }

    PageHead("Manajemen kelas", "${classes.size} kelas · ${Sample.classInfo.year}")
    Text(
        "Satu kelas berisi dua kelompok bimbingan (Ikhwan dan Akhwat). Pementor dan PJ ditetapkan di dalam kelas.",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp),
    )

    SectionHead("Kelas aktif")
    classes.forEach { info ->
        QCard(modifier = Modifier.padding(bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(info.short, fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(2.dp))
                    Text("${info.name} · ${info.department}", fontSize = 12.sp, lineHeight = 17.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(info.code, fontFamily = GeistMono, fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("2 kelompok", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(2.dp))
                    Text("24 mhs", fontFamily = GeistMono, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                    if (info.combined) {
                        Spacer(Modifier.height(4.dp))
                        StatusPill("Gabungan", Tone.DATA)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            DividerLine()
            Spacer(Modifier.height(8.dp))
            Text("Dosen pengampu · ${info.dosen}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    SectionHead("Kelompok bimbingan")
    QCard(padding = 0) {
        Column {
            Sample.mentorGroups.forEachIndexed { index, group ->
                if (index > 0) Box(Modifier.padding(horizontal = 16.dp)) { DividerLine() }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(group.name, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(2.dp))
                        Text("${group.members} mahasiswa · ${group.mentor}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(2.dp))
                        Text("PJ ${group.pj}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill(
                        if (group.combined) "Gabungan" else "Reguler",
                        if (group.combined) Tone.DATA else Tone.NEUTRAL,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        "Kelompok gabungan menyatukan mahasiswi lintas kelas. PJ ditetapkan Dosen di menu Kelas & PJ.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Spacer(Modifier.height(6.dp))
    PrimaryButton("Tambah kelas", onClick = { addOpen = true })
    Spacer(Modifier.height(8.dp))
    Text(
        "Kelas baru langsung tersedia untuk pemilihan Dosen dan whitelist NIM.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (addOpen) {
        AddClassDialog(
            existing = classes.map { it.short }.toSet(),
            dosenOptions = dosenOptions,
            busy = busy,
            onClose = { if (!busy) addOpen = false },
            onSave = { short, name, department, dosenId, combined ->
                val profile = Live.profile
                if (profile == null) {
                    Toast.makeText(context, "Masuk sebagai Admin untuk menambah kelas", Toast.LENGTH_LONG).show()
                } else {
                    busy = true
                    scope.launch {
                        RepoWrite.adminCreateClass(
                            code = short,
                            name = name,
                            department = department,
                            year = Sample.classInfo.year,
                            dosenId = dosenId,
                            combined = combined,
                        ).onSuccess {
                            Sync.refresh(profile)
                            addOpen = false
                        }.onFailure {
                            Toast.makeText(context, it.message ?: "Gagal membuat kelas", Toast.LENGTH_LONG).show()
                        }
                        busy = false
                    }
                }
            },
        )
    }
}

@Composable
private fun AddClassDialog(
    existing: Set<String>,
    dosenOptions: List<User>,
    busy: Boolean,
    onClose: () -> Unit,
    onSave: (short: String, name: String, department: String, dosenId: Long, combined: Boolean) -> Unit,
) {
    var short by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("Agama Islam 1") }
    var department by remember { mutableStateOf("") }
    var combined by remember { mutableStateOf(false) }
    var dosenLabel by remember { mutableStateOf(dosenOptions.firstOrNull()?.name ?: "") }
    val selectedDosen = dosenOptions.firstOrNull { it.name == dosenLabel }
    val duplicate = short in existing
    val valid = short.isNotBlank() && name.isNotBlank() && department.isNotBlank() &&
        !duplicate && selectedDosen != null

    Dialog(onDismissRequest = { if (!busy) onClose() }) {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.surface, shape = androidx.compose.material3.MaterialTheme.shapes.large) {
            Column(Modifier.padding(18.dp)) {
                Text("Tambah kelas", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(12.dp))
                AccountField("Kode kelas", short, { short = it }, "Contoh: A-3E", GeistMono)
                Spacer(Modifier.height(10.dp))
                AccountField("Nama mata kuliah", name, { name = it }, "Agama Islam 1", Geist)
                Spacer(Modifier.height(10.dp))
                AccountField("Jurusan", department, { department = it }, "Jurusan A", Geist)
                Spacer(Modifier.height(12.dp))
                Text("Dosen pengampu", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                if (dosenOptions.isEmpty()) {
                    Text("Belum ada akun Dosen. Buat dulu di Manajemen akun.", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                } else {
                    FilterChips(dosenOptions.map { it.name }, dosenLabel, { dosenLabel = it })
                }
                Spacer(Modifier.height(12.dp))
                Text("Tipe kelompok", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                FilterChips(
                    options = listOf("Reguler", "Gabungan lintas kelas"),
                    selected = if (combined) "Gabungan lintas kelas" else "Reguler",
                    onSelect = { label -> combined = label == "Gabungan lintas kelas" },
                )
                if (duplicate) {
                    Spacer(Modifier.height(8.dp))
                    Text("Kode kelas sudah dipakai.", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    if (busy) "Menyimpan…" else "Simpan kelas",
                    onClick = {
                        selectedDosen?.let { d ->
                            onSave(short.trim(), name.trim(), department.trim(), d.id.toLong(), combined)
                        }
                    },
                    enabled = valid && !busy,
                )
            }
        }
    }
}

@Composable
fun AdminSurahScreen() {
    PageHead("Surah wajib", "25 surah · urutan 90–114 · ditetapkan Admin")
    Text(
        "Daftar ini dipakai seluruh kelas. Pementor menandai lulus atau perlu perbaikan per surah saat setoran.",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp),
    )

    SectionHead("Kurikulum hafalan")
    QCard(padding = 0) {
        Column {
            Sample.surahs.forEachIndexed { index, surah ->
                if (index > 0) Box(Modifier.padding(horizontal = 16.dp)) { DividerLine() }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        surah.number.toString().padStart(2, '0'),
                        fontFamily = GeistMono,
                        fontSize = 11.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(28.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(surah.latin, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(2.dp))
                        Text("${surah.ayah} ayat", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(surah.arabic, style = QuranTextStyles.arabicSurahCompact, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        "Urutan surah tidak dapat diubah Pementor. Perubahan kurikulum berlaku untuk seluruh kelas pada semester berjalan.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
