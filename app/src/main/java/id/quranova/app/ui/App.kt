package id.quranova.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.quranova.app.data.Role
import id.quranova.app.data.Sample
import id.quranova.app.ui.components.NavItem
import id.quranova.app.ui.components.QBottomBar
import id.quranova.app.ui.components.QMenuSheet
import id.quranova.app.ui.components.QTopBar
import id.quranova.app.ui.screens.AdminAccountsScreen
import id.quranova.app.ui.screens.AdminBobotScreen
import id.quranova.app.ui.screens.AdminKelasScreen
import id.quranova.app.ui.screens.AdminOverviewScreen
import id.quranova.app.ui.screens.AdminSurahScreen
import id.quranova.app.ui.screens.AdminWhitelistScreen
import id.quranova.app.ui.screens.DosenBankSoalScreen
import id.quranova.app.ui.screens.DosenKelasScreen
import id.quranova.app.ui.screens.DosenNilaiScreen
import id.quranova.app.ui.screens.DosenOverviewScreen
import id.quranova.app.ui.screens.MahasiswaBelajarScreen
import id.quranova.app.ui.screens.MahasiswaBerandaScreen
import id.quranova.app.ui.screens.MahasiswaHafalanScreen
import id.quranova.app.ui.screens.MahasiswaNilaiScreen
import id.quranova.app.ui.screens.MentorBimbinganScreen
import id.quranova.app.ui.screens.MentorForumScreen
import id.quranova.app.ui.screens.MentorHafalanScreen
import id.quranova.app.ui.screens.MentorPresensiScreen
import id.quranova.app.ui.screens.MentorProfileDialog
import id.quranova.app.ui.screens.MentorSlotScreen
import id.quranova.app.ui.screens.PjBookingScreen
import id.quranova.app.ui.screens.PjRiwayatScreen
import id.quranova.app.ui.theme.Q
import id.quranova.app.ui.theme.QTheme

data class ScreenDef(val key: String, val label: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val mahasiswaScreens = listOf(
    ScreenDef("beranda", "Beranda", "Beranda", Icons.Outlined.Home),
    ScreenDef("belajar", "Belajar", "Materi & tugas", Icons.Outlined.List),
    ScreenDef("hafalan", "Hafalan", "Hafalan wajib", Icons.Outlined.Star),
    ScreenDef("nilai", "Nilai", "Nilai saya", Icons.Outlined.CheckCircle),
)

private val pjScreens = listOf(
    ScreenDef("booking", "Booking", "War Booking", Icons.Outlined.DateRange),
    ScreenDef("riwayat", "Riwayat", "Riwayat booking", Icons.Outlined.List),
)

private val mentorScreens = listOf(
    ScreenDef("bimbingan", "Bimbingan", "List Pementoring", Icons.Outlined.List),
    ScreenDef("presensi", "Presensi", "Presensi", Icons.Outlined.CheckCircle),
    ScreenDef("hafalan", "Hafalan", "Setoran hafalan", Icons.Outlined.Star),
    ScreenDef("forum", "Forum", "Forum & tugas", Icons.Outlined.Home),
)

private val dosenScreens = listOf(
    ScreenDef("ringkasan", "Ringkasan", "Ringkasan kelas", Icons.Outlined.Home),
    ScreenDef("kelas", "Kelas & PJ", "Kelas & PJ", Icons.Outlined.Person),
    ScreenDef("nilai", "Nilai", "Rekap nilai", Icons.Outlined.CheckCircle),
    ScreenDef("soal", "Bank soal", "Bank soal", Icons.Outlined.List),
)

private val adminScreens = listOf(
    ScreenDef("ringkasan", "Ringkasan", "Ringkasan sistem", Icons.Outlined.Home),
    ScreenDef("whitelist", "Whitelist", "Whitelist NIM", Icons.Outlined.Person),
    ScreenDef("akun", "Akun", "Manajemen akun", Icons.Outlined.AccountCircle),
    ScreenDef("kelas", "Kelas", "Manajemen kelas", Icons.Outlined.DateRange),
    ScreenDef("bobot", "Bobot", "Bobot penilaian", Icons.Outlined.Settings),
)

private val adminExtra = listOf(
    ScreenDef("surah", "Surah wajib", "Surah wajib", Icons.Outlined.Star),
)

private val pementorExtra = listOf(
    ScreenDef("jadwal", "Atur jadwal", "Atur jadwal", Icons.Outlined.DateRange),
)

private val pjExtra = listOf(
    ScreenDef("m-belajar", "Belajar", "Materi & tugas", Icons.Outlined.List),
    ScreenDef("m-hafalan", "Hafalan", "Hafalan wajib", Icons.Outlined.Star),
    ScreenDef("m-nilai", "Nilai", "Nilai saya", Icons.Outlined.CheckCircle),
)

private fun screensFor(role: Role): List<ScreenDef> = when (role) {
    Role.MAHASISWA -> mahasiswaScreens
    Role.PJ -> pjScreens
    Role.PEMENTOR -> mentorScreens
    Role.DOSEN -> dosenScreens
    Role.ADMIN -> adminScreens
}

@Composable
fun QuranovaApp(startRole: String? = null, startScreen: String? = null) {
    val openingRole = Role.entries.firstOrNull { it.name.equals(startRole, true) } ?: Role.MAHASISWA
    var role by rememberSaveable { mutableStateOf(openingRole) }
    var screenKey by rememberSaveable {
        mutableStateOf(startScreen ?: screensFor(openingRole).first().key)
    }
    var belajarTab by rememberSaveable { mutableStateOf("Tugas") }
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var classShort by rememberSaveable { mutableStateOf(Sample.classInfo.short) }
    var groupName by rememberSaveable { mutableStateOf(Sample.mentorGroups.firstOrNull()?.name ?: "") }
    var classPicker by rememberSaveable { mutableStateOf(false) }
    var groupPicker by rememberSaveable { mutableStateOf(false) }
    var profileOpen by rememberSaveable { mutableStateOf(false) }

    val screens = screensFor(role)
    val current = screens.firstOrNull { it.key == screenKey }
    val user = Sample.userFor(role)
    val activeClass = Sample.classes.firstOrNull { it.short == classShort } ?: Sample.classInfo
    val activeGroup = Sample.mentorGroups.firstOrNull { it.name == groupName }
        ?: Sample.mentorGroups.firstOrNull()
        ?: id.quranova.app.data.Group(
            id = "0",
            name = "Belum ada kelompok",
            gender = Sample.demoStudent.gender,
            mentor = user.name,
            mentorPhone = "",
            pj = "",
            members = 0,
        )

    val subtitle = when (role) {
        Role.MAHASISWA -> "${Sample.classInfo.name} · ${Sample.classInfo.short}"
        Role.PJ -> "Akhwat 1 · PJ Kelas"
        Role.PEMENTOR -> activeGroup.name
        Role.DOSEN -> "${Sample.classInfo.name} · ${activeClass.short}"
        Role.ADMIN -> "Panel Admin · ${Sample.classInfo.year}"
    }
    val contextLine = when (role) {
        Role.MAHASISWA -> "${Sample.classInfo.name} · ${Sample.classInfo.short} · ${Sample.classInfo.year}"
        Role.PJ -> "PJ Kelas · ${Sample.classInfo.short} · ${Sample.classInfo.year}"
        Role.PEMENTOR -> "Pementor · ${activeGroup.name} · ${Sample.classInfo.year}"
        Role.DOSEN -> "Dosen Pengampu · ${activeClass.short} · ${Sample.classInfo.year}"
        Role.ADMIN -> "Admin · KWU Mentoring · ${Sample.classInfo.year}"
    }
    val subtitleClick: (() -> Unit)? = when (role) {
        Role.DOSEN -> ({ classPicker = true })
        Role.PEMENTOR -> ({ groupPicker = true })
        else -> null
    }
    val extraItems = when (role) {
        Role.PJ -> pjExtra
        Role.ADMIN -> adminExtra
        Role.PEMENTOR -> pementorExtra
        else -> emptyList()
    }
    val footerAction: Pair<String, () -> Unit>? =
        if (role == Role.PEMENTOR) "Profil & nomor WhatsApp" to ({ profileOpen = true }) else null

    QTheme {
        Surface(Modifier.fillMaxSize(), color = Q.ground) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                QTopBar(
                    subtitle = subtitle,
                    onMenu = { menuOpen = true },
                    onSubtitleClick = subtitleClick,
                )
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    when (role) {
                        Role.MAHASISWA -> when (screenKey) {
                            "belajar" -> MahasiswaBelajarScreen(initialTab = belajarTab)
                            "hafalan" -> MahasiswaHafalanScreen()
                            "nilai" -> MahasiswaNilaiScreen()
                            else -> MahasiswaBerandaScreen(
                                onOpenBelajar = { tab -> belajarTab = tab; screenKey = "belajar" },
                                onOpenHafalan = { screenKey = "hafalan" },
                                onOpenNilai = { screenKey = "nilai" },
                            )
                        }
                        Role.PJ -> when (screenKey) {
                            "riwayat" -> PjRiwayatScreen()
                            "m-belajar" -> MahasiswaBelajarScreen(initialTab = belajarTab)
                            "m-hafalan" -> MahasiswaHafalanScreen()
                            "m-nilai" -> MahasiswaNilaiScreen()
                            else -> PjBookingScreen(onOpenRiwayat = { screenKey = "riwayat" })
                        }
                        Role.PEMENTOR -> when (screenKey) {
                            "presensi" -> MentorPresensiScreen(activeGroup.name)
                            "hafalan" -> MentorHafalanScreen(activeGroup.name)
                            "forum" -> MentorForumScreen(activeGroup.name)
                            "jadwal" -> MentorSlotScreen(activeGroup.name)
                            else -> MentorBimbinganScreen(
                                groupName = activeGroup.name,
                                onOpenPresensi = { screenKey = "presensi" },
                                onOpenHafalan = { screenKey = "hafalan" },
                                onOpenJadwal = { screenKey = "jadwal" },
                            )
                        }
                        Role.DOSEN -> when (screenKey) {
                            "kelas" -> DosenKelasScreen(activeClass.short)
                            "nilai" -> DosenNilaiScreen(activeClass.short)
                            "soal" -> DosenBankSoalScreen(activeClass.short)
                            else -> DosenOverviewScreen(
                                classShort = activeClass.short,
                                onOpenNilai = { screenKey = "nilai" },
                                onOpenSoal = { screenKey = "soal" },
                                onOpenKelas = { screenKey = "kelas" },
                            )
                        }
                        Role.ADMIN -> when (screenKey) {
                            "whitelist" -> AdminWhitelistScreen()
                            "akun" -> AdminAccountsScreen()
                            "kelas" -> AdminKelasScreen()
                            "bobot" -> AdminBobotScreen()
                            "surah" -> AdminSurahScreen()
                            else -> AdminOverviewScreen(
                                onOpenWhitelist = { screenKey = "whitelist" },
                                onOpenBobot = { screenKey = "bobot" },
                                onOpenAkun = { screenKey = "akun" },
                                onOpenKelas = { screenKey = "kelas" },
                                onOpenSurah = { screenKey = "surah" },
                            )
                        }
                    }
                    Text(
                        "Data contoh · QURANOVA 0.1",
                        fontSize = 11.sp,
                        color = Q.faint,
                        modifier = Modifier.padding(top = 28.dp, bottom = 24.dp),
                    )
                }
                QBottomBar(
                    items = screens.map { NavItem(it.key, it.label, it.icon) },
                    selectedKey = current?.key ?: "",
                    onSelect = { screenKey = it.key },
                )
            }

            QMenuSheet(
                visible = menuOpen,
                onClose = { menuOpen = false },
                userName = user.name,
                userMeta = "${user.role.label} · ${user.meta}",
                contextLine = contextLine,
                navItems = screens.map { NavItem(it.key, it.label, it.icon) },
                selectedKey = current?.key ?: "",
                onSelect = { screenKey = it.key },
                roles = Role.entries.map { it.label },
                currentRole = role.label,
                onRoleSelected = { label ->
                    val next = Role.entries.first { it.label == label }
                    role = next
                    screenKey = screensFor(next).first().key
                },
                onSignOut = { menuOpen = false },
                extraTitle = when (role) {
                    Role.PJ -> "Menu mahasiswa"
                    Role.PEMENTOR -> "Jadwal bimbingan"
                    else -> "Master data"
                },
                extraItems = extraItems.map { NavItem(it.key, it.label, it.icon) },
                onExtraSelect = { screenKey = it.key },
                footerAction = footerAction,
            )

            if (classPicker) {
                PickerDialog(
                    title = "Pilih kelas",
                    options = Sample.classes.map { "${it.short} · ${it.department}" },
                    selected = "${activeClass.short} · ${activeClass.department}",
                    onSelect = { label ->
                        Sample.classes.firstOrNull { label.startsWith(it.short) }?.let { classShort = it.short }
                        classPicker = false
                    },
                    onDismiss = { classPicker = false },
                )
            }
            if (groupPicker) {
                PickerDialog(
                    title = "Pilih kelompok bimbingan",
                    options = Sample.mentorGroups.map { it.name },
                    selected = activeGroup.name,
                    onSelect = { groupName = it; groupPicker = false },
                    onDismiss = { groupPicker = false },
                )
            }
            if (profileOpen) {
                MentorProfileDialog(
                    user = Sample.mentorAkhwat,
                    group = activeGroup,
                    onClose = { profileOpen = false },
                )
            }
        }
    }
}

@Composable
private fun PickerDialog(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Q.surface,
        shape = RoundedCornerShape(12.dp),
        title = { Text(title, fontSize = 16.sp, color = Q.text) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                            .background(if (option == selected) Q.raised else Q.surface, RoundedCornerShape(6.dp))
                            .clickable { onSelect(option) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(option, fontSize = 14.sp, color = Q.text, modifier = Modifier.weight(1f))
                        if (option == selected) {
                            Icon(Icons.Outlined.Check, contentDescription = null, tint = Q.ink, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", fontSize = 14.sp, color = Q.ink)
            }
        },
    )
}
