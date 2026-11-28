package id.quranova.app.ui.screens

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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import id.quranova.app.data.ClassInfo
import id.quranova.app.data.Gender
import id.quranova.app.data.Role
import id.quranova.app.data.Sample
import id.quranova.app.data.User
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

@Composable
fun AdminAccountsScreen() {
    val accounts = remember {
        mutableStateListOf<User>().apply {
            add(Sample.dosen)
            add(Sample.mentorIkhwan)
            add(Sample.mentorAkhwat)
            add(Sample.pjIkhwan)
            add(Sample.pjAkhwat)
            add(Sample.admin)
        }
    }
    var addOpen by remember { mutableStateOf(false) }

    PageHead("Manajemen akun", "${accounts.size} akun aktif · peran diatur Admin")
    Text(
        "Admin membuat akun Dosen, Pementor, dan PJ. Akun mahasiswa lahir otomatis dari whitelist NIM.",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = Q.text,
        modifier = Modifier.padding(top = 8.dp),
    )

    Spacer(Modifier.height(14.dp))
    QCard(padding = 0) {
        Column {
            Row(Modifier.fillMaxWidth()) {
                MiniStat("Dosen", "${accounts.count { it.role == Role.DOSEN }}", Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(52.dp).background(Q.rule))
                MiniStat("Pementor", "${accounts.count { it.role == Role.PEMENTOR }}", Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(52.dp).background(Q.rule))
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
                        Text(user.name, fontSize = 14.sp, color = Q.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${user.nimNip} · ${user.phone.ifBlank { "nomor belum diisi" }}",
                            fontSize = 11.sp,
                            color = Q.muted,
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
        color = Q.faint,
    )

    if (addOpen) {
        AddAccountDialog(
            existing = accounts.map { it.nimNip }.toSet(),
            onClose = { addOpen = false },
            onSave = {
                accounts.add(0, it)
                addOpen = false
            },
        )
    }
}

@Composable
private fun AddAccountDialog(existing: Set<String>, onClose: () -> Unit, onSave: (User) -> Unit) {
    var name by remember { mutableStateOf("") }
    var identity by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var roleLabel by remember { mutableStateOf(Role.PEMENTOR.label) }
    val role = Role.entries.first { it.label == roleLabel }
    val duplicate = identity in existing
    val valid = name.isNotBlank() && identity.isNotBlank() && !duplicate

    Dialog(onDismissRequest = onClose) {
        androidx.compose.material3.Surface(color = Q.surface, shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("Tambah akun", fontSize = 16.sp, color = Q.text)
                Spacer(Modifier.height(4.dp))
                Text("Akun aktif setelah disimpan. Bagikan akses lewat nomor WhatsApp.", fontSize = 12.sp, color = Q.muted)
                Spacer(Modifier.height(12.dp))
                AccountField("Nama lengkap", name, { name = it }, "Nama sesuai data kampus", Geist)
                Spacer(Modifier.height(10.dp))
                AccountField("NIP / NIM", identity, { identity = it }, "1926… atau 47124…", GeistMono)
                Spacer(Modifier.height(10.dp))
                AccountField("Nomor WhatsApp", phone, { phone = it }, "+62 812-…", Geist)
                Spacer(Modifier.height(12.dp))
                Text("Peran", fontSize = 12.sp, color = Q.muted)
                Spacer(Modifier.height(4.dp))
                FilterChips(Role.entries.map { it.label }, roleLabel, { roleLabel = it })
                if (duplicate) {
                    Spacer(Modifier.height(8.dp))
                    Text("NIP / NIM sudah dipakai akun lain.", fontSize = 12.sp, color = Q.negative)
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    "Simpan akun",
                    onClick = {
                        onSave(
                            User(
                                id = "u-${System.currentTimeMillis()}",
                                nimNip = identity.trim(),
                                name = name.trim(),
                                role = role,
                                gender = if (role == Role.ADMIN || role == Role.DOSEN) null else Gender.AKHWAT,
                                meta = role.label,
                                phone = phone.trim(),
                            ),
                        )
                    },
                    enabled = valid,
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
        Text(label, fontSize = 12.sp, color = Q.muted)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .border(1.dp, Q.control, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 13.dp),
        ) {
            if (value.isEmpty()) Text(placeholder, fontSize = 13.sp, color = Q.faint)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = family, fontSize = 14.sp, color = Q.text),
                cursorBrush = SolidColor(Q.ink),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AdminKelasScreen() {
    val classes = remember { mutableStateListOf<ClassInfo>().apply { addAll(Sample.classes) } }
    var addOpen by remember { mutableStateOf(false) }

    PageHead("Manajemen kelas", "${classes.size} kelas · ${Sample.classInfo.year}")
    Text(
        "Satu kelas berisi dua kelompok bimbingan (Ikhwan dan Akhwat). Pementor dan PJ ditetapkan di dalam kelas.",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = Q.text,
        modifier = Modifier.padding(top = 8.dp),
    )

    SectionHead("Kelas aktif")
    classes.forEach { info ->
        QCard(modifier = Modifier.padding(bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(info.short, fontSize = 16.sp, color = Q.text)
                    Spacer(Modifier.height(2.dp))
                    Text("${info.name} · ${info.department}", fontSize = 12.sp, lineHeight = 17.sp, color = Q.muted)
                    Spacer(Modifier.height(4.dp))
                    Text(info.code, fontFamily = GeistMono, fontSize = 11.sp, color = Q.muted)
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("2 kelompok", fontSize = 11.sp, color = Q.muted)
                    Spacer(Modifier.height(2.dp))
                    Text("24 mhs", fontFamily = GeistMono, fontSize = 12.sp, color = Q.text)
                    if (info.combined) {
                        Spacer(Modifier.height(4.dp))
                        StatusPill("Gabungan", Tone.DATA)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            DividerLine()
            Spacer(Modifier.height(8.dp))
            Text("Dosen pengampu · ${info.dosen}", fontSize = 11.sp, color = Q.muted)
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
                        Text(group.name, fontSize = 14.sp, color = Q.text)
                        Spacer(Modifier.height(2.dp))
                        Text("${group.members} mahasiswa · ${group.mentor}", fontSize = 11.sp, color = Q.muted)
                        Spacer(Modifier.height(2.dp))
                        Text("PJ ${group.pj}", fontSize = 11.sp, color = Q.muted)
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
        color = Q.faint,
    )

    Spacer(Modifier.height(6.dp))
    PrimaryButton("Tambah kelas", onClick = { addOpen = true })
    Spacer(Modifier.height(8.dp))
    Text(
        "Kelas baru langsung tersedia untuk pemilihan Dosen dan whitelist NIM.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = Q.faint,
    )

    if (addOpen) {
        AddClassDialog(
            existing = classes.map { it.short }.toSet(),
            onClose = { addOpen = false },
            onSave = {
                classes.add(it)
                addOpen = false
            },
        )
    }
}

@Composable
private fun AddClassDialog(existing: Set<String>, onClose: () -> Unit, onSave: (ClassInfo) -> Unit) {
    var short by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("Agama Islam 1") }
    var department by remember { mutableStateOf("") }
    var combined by remember { mutableStateOf(false) }
    val duplicate = short in existing
    val valid = short.isNotBlank() && name.isNotBlank() && department.isNotBlank() && !duplicate

    Dialog(onDismissRequest = onClose) {
        androidx.compose.material3.Surface(color = Q.surface, shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("Tambah kelas", fontSize = 16.sp, color = Q.text)
                Spacer(Modifier.height(12.dp))
                AccountField("Kode singkat", short, { short = it }, "Contoh: TI 1D", GeistMono)
                Spacer(Modifier.height(10.dp))
                AccountField("Nama mata kuliah", name, { name = it }, "Agama Islam 1", Geist)
                Spacer(Modifier.height(10.dp))
                AccountField("Jurusan", department, { department = it }, "Teknik Informatika", Geist)
                Spacer(Modifier.height(12.dp))
                Text("Tipe kelompok", fontSize = 12.sp, color = Q.muted)
                Spacer(Modifier.height(4.dp))
                FilterChips(
                    options = listOf("Reguler", "Gabungan lintas kelas"),
                    selected = if (combined) "Gabungan lintas kelas" else "Reguler",
                    onSelect = { label -> combined = label == "Gabungan lintas kelas" },
                )
                if (duplicate) {
                    Spacer(Modifier.height(8.dp))
                    Text("Kode kelas sudah dipakai.", fontSize = 12.sp, color = Q.negative)
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    "Simpan kelas",
                    onClick = {
                        onSave(
                            ClassInfo(
                                code = "AGI101-${short.trim().replace(" ", "")}",
                                short = short.trim(),
                                name = name.trim(),
                                department = department.trim(),
                                year = Sample.classInfo.year,
                                dosen = Sample.classInfo.dosen,
                                combined = combined,
                            ),
                        )
                    },
                    enabled = valid,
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
        color = Q.text,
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
                        color = Q.muted,
                        modifier = Modifier.width(28.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(surah.latin, fontSize = 14.sp, color = Q.text)
                        Spacer(Modifier.height(2.dp))
                        Text("${surah.ayah} ayat", fontSize = 11.sp, color = Q.muted)
                    }
                    Text(surah.arabic, fontSize = 17.sp, color = Q.text)
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        "Urutan surah tidak dapat diubah Pementor. Perubahan kurikulum berlaku untuk seluruh kelas pada semester berjalan.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = Q.faint,
    )
}
