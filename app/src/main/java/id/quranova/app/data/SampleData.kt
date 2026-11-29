package id.quranova.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import id.quranova.app.ui.components.AttendanceKind

/** Data contoh bawaan. Dipakai sebagai isi awal sebelum Supabase termuat. */
object Demo {

    val classInfo = ClassInfo(
        code = "AGI101-TI1A",
        short = "TI 1A",
        name = "Agama Islam 1",
        department = "Teknik Komputer dan Jaringan",
        year = "2026/2027 Ganjil",
        dosen = "Dr. Iin Karmila Yusri, S.ST., M.Eng., Ph.D.",
    )

    val classes: List<ClassInfo> = listOf(
        classInfo,
        ClassInfo("AGI101-TI1B", "TI 1B", "Agama Islam 1", "Teknik Informatika", "2026/2027 Ganjil", classInfo.dosen),
        ClassInfo("AGI101-TI1C", "TI 1C", "Agama Islam 1", "Teknik Komputer dan Jaringan", "2026/2027 Ganjil", classInfo.dosen),
        ClassInfo("AGI101-SI1A", "SI 1A", "Agama Islam 1", "Sistem Informasi", "2026/2027 Ganjil", classInfo.dosen),
        ClassInfo("AGI101-TE1A", "TE 1A", "Agama Islam 1", "Teknik Elektro", "2026/2027 Ganjil", classInfo.dosen),
    )

    val groups = listOf(
        Group("g-ikhwan", "Ikhwan 1", Gender.IKHWAN, "Ust. Fadhil Ramadhan", "+62 812-3456-7890", "Muhammad Alwan Muammar", 12),
        Group("g-akhwat", "Akhwat 1", Gender.AKHWAT, "Usth. Nurul Aisyah", "+62 813-9876-5432", "Anastasyah Anjeli", 12),
    )

    val mentorGroups = listOf(
        groups[1],
        Group("g-akhwat-2", "Akhwat 2 · Gabungan", Gender.AKHWAT, "Usth. Nurul Aisyah", "+62 813-9876-5432", "Salma Haniyah", 7, combined = true),
    )

    val dosen = User("u-dosen", "192604032002122001", "Dr. Iin Karmila Yusri", Role.DOSEN, Gender.AKHWAT, "Jurusan Teknik Elektro · NIP 192604032002122001", "+62 811-2000-1122")
    val mentorIkhwan = User("u-mentor-i", "MTR-001", "Ust. Fadhil Ramadhan", Role.PEMENTOR, Gender.IKHWAN, "Ikhwan 1 · 0812-3456-7890", "+62 812-3456-7890")
    val mentorAkhwat = User("u-mentor-a", "MTR-002", "Usth. Nurul Aisyah", Role.PEMENTOR, Gender.AKHWAT, "Akhwat 1 · 0813-9876-5432", "+62 813-9876-5432")
    val admin = User("u-admin", "ADM-001", "Admin KWU Mentoring", Role.ADMIN, null, "KWU Mentoring · 2026/2027 Ganjil")
    val pjIkhwan = User("u-pj-i", "47124079", "Muhammad Alwan Muammar", Role.PJ, Gender.IKHWAN, "Ikhwan 1 · NIM 47124079")
    val pjAkhwat = User("u-pj-a", "47124080", "Anastasyah Anjeli", Role.PJ, Gender.AKHWAT, "Akhwat 1 · NIM 47124080")
    val mahasiswa = User("u-mhs", "47124084", "Rafaella Nova Paramma", Role.MAHASISWA, Gender.AKHWAT, "Akhwat 1 · NIM 47124084")

    fun userFor(role: Role): User = when (role) {
        Role.ADMIN -> admin
        Role.DOSEN -> dosen
        Role.PEMENTOR -> mentorAkhwat
        Role.PJ -> pjAkhwat
        Role.MAHASISWA -> mahasiswa
    }

    private fun ikhwan(id: Int, nim: String, name: String, pj: Boolean = false) =
        Student("i-$id", nim, name, Gender.IKHWAN, "Ikhwan 1", pj)

    private fun akhwat(id: Int, nim: String, name: String, pj: Boolean = false) =
        Student("a-$id", nim, name, Gender.AKHWAT, "Akhwat 1", pj)

    val students: List<Student> = listOf(
        ikhwan(1, "47124079", "Muhammad Alwan Muammar", pj = true),
        ikhwan(2, "47124089", "Muhammad Hamzah"),
        ikhwan(3, "47124091", "Ahmad Fauzan"),
        ikhwan(4, "47124092", "Rizky Pratama"),
        ikhwan(5, "47124093", "Fadhil Akbar"),
        ikhwan(6, "47124094", "Ilham Maulana"),
        ikhwan(7, "47124095", "Yusuf Ramadhan"),
        ikhwan(8, "47124096", "Farhan Abdillah"),
        ikhwan(9, "47124097", "Zaid Alfarizi"),
        ikhwan(10, "47124098", "Arif Hidayat"),
        ikhwan(11, "47124099", "Naufal Hakim"),
        ikhwan(12, "47124100", "Syahrul Gunawan"),
        akhwat(1, "47124080", "Anastasyah Anjeli", pj = true),
        akhwat(2, "47124084", "Rafaella Nova Paramma"),
        akhwat(3, "47124101", "Nurhaliza Salsabila"),
        akhwat(4, "47124102", "Aisyah Putri"),
        akhwat(5, "47124103", "Siti Rahmah"),
        akhwat(6, "47124104", "Zahra Amelia"),
        akhwat(7, "47124105", "Fatimah Azzahra"),
        akhwat(8, "47124106", "Nabila Syafira"),
        akhwat(9, "47124107", "Dewi Anggraini"),
        akhwat(10, "47124108", "Intan Permata"),
        akhwat(11, "47124109", "Salma Haniyah"),
        akhwat(12, "47124110", "Khusnul Khatimah"),
    )

    val demoStudent: Student = students.first { it.nim == "47124084" }

    fun attendance(hadir: Int, izin: Int = 0, sakit: Int = 0, alpa: Int = 0): List<AttendanceKind> {
        val out = mutableListOf<AttendanceKind>()
        repeat(hadir) { out += AttendanceKind.HADIR }
        repeat(izin) { out += AttendanceKind.IZIN }
        repeat(sakit) { out += AttendanceKind.SAKIT }
        repeat(alpa) { out += AttendanceKind.ALPA }
        while (out.size < 16) out += AttendanceKind.BELUM
        return out
    }

    // Akhwat 1 — hand-written so the Pementor screen has a real spread.
    private data class Seed(
        val student: Student,
        val hadir: Int, val izin: Int, val sakit: Int, val alpa: Int,
        val tugasDone: Int, val avgAssignment: Double,
        val quizDone: Int, val avgQuiz: Double,
        val surah: Int, val avgHafalan: Double, val mentor: Double,
    )

    private val akhwatSeeds = listOf(
        Seed(students[12], 7, 0, 0, 0, 3, 90.0, 2, 88.0, 16, 91.0, 90.0),
        Seed(students[13], 6, 1, 0, 0, 2, 86.5, 1, 80.0, 11, 88.5, 85.0),
        Seed(students[14], 5, 1, 0, 1, 1, 70.0, 1, 72.0, 8, 80.0, 78.0),
        Seed(students[15], 6, 1, 0, 0, 2, 82.0, 1, 76.0, 12, 86.0, 84.0),
        Seed(students[16], 7, 0, 0, 0, 3, 88.0, 2, 84.0, 15, 90.0, 88.0),
        Seed(students[17], 4, 2, 1, 0, 1, 65.0, 0, 0.0, 5, 75.0, 70.0),
        Seed(students[18], 6, 0, 0, 1, 2, 84.0, 1, 80.0, 10, 84.0, 82.0),
        Seed(students[19], 7, 0, 0, 0, 2, 78.0, 2, 86.0, 13, 87.0, 85.0),
        Seed(students[20], 5, 1, 1, 0, 2, 80.0, 1, 78.0, 9, 82.0, 80.0),
        Seed(students[21], 6, 1, 0, 0, 3, 86.0, 2, 82.0, 14, 89.0, 86.0),
        Seed(students[22], 5, 0, 0, 2, 1, 68.0, 1, 70.0, 7, 78.0, 75.0),
        Seed(students[23], 7, 0, 0, 0, 3, 92.0, 2, 90.0, 17, 92.0, 90.0),
    )

    private fun ikhwanSeed(i: Int, s: Student): Seed {
        val izin = if (i % 5 == 0) 1 else 0
        val alpa = if (i % 7 == 6) 1 else 0
        val hadir = 7 - (if (i % 4 == 3) 2 else 0) - izin - alpa
        return Seed(
            s, hadir, izin, 0, alpa,
            3 - (i % 3),
            (70 + (i * 3) % 25).toDouble(),
            2 - if (i % 3 == 0) 1 else 0,
            (68 + (i * 5) % 30).toDouble(),
            6 + (i * 2) % 14,
            (78 + (i * 2) % 16).toDouble(),
            (75 + (i * 2) % 18).toDouble(),
        )
    }

    private fun progressOf(seed: Seed): Progress = Progress(
        student = seed.student,
        attendance = attendance(seed.hadir, seed.izin, seed.sakit, seed.alpa),
        tugasDone = seed.tugasDone,
        tugasTotal = 4,
        avgAssignment = seed.avgAssignment,
        quizDone = seed.quizDone,
        quizTotal = 2,
        avgQuiz = seed.avgQuiz,
        surahPassed = seed.surah,
        avgHafalan = seed.avgHafalan,
        mentorScore = seed.mentor,
    )

    val progress: List<Progress> = buildList {
        for (i in 0 until 12) add(progressOf(ikhwanSeed(i, students[i])))
        for (seed in akhwatSeeds) add(progressOf(seed))
    }

    val akhwatProgress: List<Progress> = progress.filter { it.student.gender == Gender.AKHWAT }

    val surahs: List<Surah> = listOf(
        Surah(90, "Al-Balad", "البلد", 20),
        Surah(91, "Asy-Syams", "الشمس", 15),
        Surah(92, "Al-Lail", "الليل", 21),
        Surah(93, "Ad-Dhuha", "الضحى", 11),
        Surah(94, "Asy-Syarh", "الشرح", 8),
        Surah(95, "At-Tin", "التين", 8),
        Surah(96, "Al-'Alaq", "العلق", 19),
        Surah(97, "Al-Qadr", "القدر", 5),
        Surah(98, "Al-Bayyinah", "البينة", 8),
        Surah(99, "Az-Zalzalah", "الزلزلة", 8),
        Surah(100, "Al-'Adiyat", "العاديات", 11),
        Surah(101, "Al-Qari'ah", "القارعة", 11),
        Surah(102, "At-Takatsur", "التكاثر", 8),
        Surah(103, "Al-'Ashr", "العصر", 3),
        Surah(104, "Al-Humazah", "الهمزة", 9),
        Surah(105, "Al-Fil", "الفيل", 5),
        Surah(106, "Quraisy", "قريش", 4),
        Surah(107, "Al-Ma'un", "الماعون", 7),
        Surah(108, "Al-Kautsar", "الكوثر", 3),
        Surah(109, "Al-Kafirun", "الكافرون", 6),
        Surah(110, "An-Nashr", "النصر", 3),
        Surah(111, "Al-Lahab", "المسد", 5),
        Surah(112, "Al-Ikhlas", "الإخلاص", 4),
        Surah(113, "Al-Falaq", "الفلق", 5),
        Surah(114, "An-Nas", "الناس", 6),
    )

    /** Checklist setoran demo: 11 lulus, satu perlu perbaikan, sisanya belum setor. */
    val memorizations: List<Memorization> = surahs.mapIndexed { index, surah ->
        when {
            index < 11 -> Memorization(
                surah.number,
                MemorizationStatus.LULUS,
                (87 + index % 3).toDouble(),
                when (index) {
                    0 -> "Makhraj huruf qaf perlu lebih tebal."
                    4 -> "Panjang mad thabi'i sudah konsisten."
                    9 -> "Kelancaran baik, tajwid terjaga."
                    else -> null
                },
            )
            index == 11 -> Memorization(
                surah.number,
                MemorizationStatus.PERLU_PERBAIKAN,
                74.0,
                "Idgham bighunnah pada ayat 3 perlu diulang.",
            )
            else -> Memorization(surah.number, MemorizationStatus.BELUM_SETOR)
        }
    }

    val attendanceSessions: List<AttendanceSession> = listOf(
        AttendanceSession(1, "7 Okt 2026", "Orientasi & kontrak belajar", AttendanceKind.HADIR),
        AttendanceSession(2, "14 Okt 2026", "Tajwid dasar: makhraj", AttendanceKind.HADIR),
        AttendanceSession(3, "21 Okt 2026", "Adab Tilawah", AttendanceKind.HADIR),
        AttendanceSession(4, "28 Okt 2026", "Makhraj & Sifat Huruf", AttendanceKind.HADIR),
        AttendanceSession(5, "4 Nov 2026", "Sirah: Periode Makkah", AttendanceKind.HADIR),
        AttendanceSession(6, "11 Nov 2026", "Hukum Nun Sukun", AttendanceKind.HADIR),
        AttendanceSession(7, "18 Nov 2026", "Akhlak: Birrul Walidain", AttendanceKind.IZIN, "Izin acara keluarga, tugas menyusul."),
    )

    val materials: List<Material> = listOf(
        Material(4, "Adab Tilawah", "Adab sebelum dan saat membaca Al-Qur'an.", "21 Okt 2026", "adab-tilawah.pdf"),
        Material(5, "Makhraj & Sifat Huruf", "Latihan makhraj huruf hijaiyah.", "28 Okt 2026", "makhraj-huruf.pdf"),
        Material(6, "Sirah: Periode Makkah", "Dakwah Rasulullah saw. sebelum hijrah.", "4 Nov 2026", "sirah-makkah.pdf"),
        Material(7, "Hukum Nun Sukun", "Idgham, iqlab, ikhfa, dan izhar.", "11 Nov 2026", "nun-sukun.pdf"),
        Material(8, "Akhlak: Birrul Walidain", "Berbakti kepada orang tua.", "18 Nov 2026", "birrul-walidain.pdf"),
    )

    val assignments: List<Assignment> = listOf(
        Assignment(
            id = "t-1", title = "Rangkuman Adab Tilawah", meeting = 4,
            due = "25 Okt 2026, 23.59", dueNote = "Selesai",
            instructions = "Tulis rangkuman 300–500 kata tentang adab tilawah beserta dua dalil.",
            submitted = true, version = 2, score = 86.0,
            feedback = "Rapi dan lengkap. Tambahkan rujukan hadis pada bagian adab mendengarkan.",
            summary = "Adab tilawah mencakup bersuci, menghadap kiblat, membaca dengan tartil, dan menyimak dengan tenang.",
        ),
        Assignment(
            id = "t-2", title = "Rangkuman Sirah: Periode Makkah", meeting = 6,
            due = "15 Nov 2026, 23.59", dueNote = "Terlambat",
            instructions = "Ringkas tiga tahap dakwah periode Makkah dan tantangan yang dihadapi.",
            submitted = true, version = 1, score = 87.0,
            feedback = "Isi baik. Perbaiki penulisan tahun dan urutan peristiwa.",
            summary = "Dakwah sirriyah, dakwah terang-terangan, dan tahun kesedihan.",
        ),
        Assignment(
            id = "t-3", title = "Rangkuman Tajwid: Nun Sukun", meeting = 7,
            due = "22 Nov 2026, 23.59", dueNote = "Hari ini",
            instructions = "Buat tabel hukum nun sukun beserta satu contoh dari surah 90–114.",
            submitted = false,
        ),
        Assignment(
            id = "t-4", title = "Rangkuman Akhlak: Birrul Walidain", meeting = 8,
            due = "29 Nov 2026, 23.59", dueNote = "11 hari lagi",
            instructions = "Tulis refleksi singkat tentang penerapan birrul walidain di kehidupan kampus.",
            submitted = false,
        ),
    )

    val quizQuestions = listOf(
        QuizQuestion(
            "Berapa jumlah surah dalam Al-Qur'an?",
            listOf("110 surah", "112 surah", "114 surah", "116 surah"),
            2,
        ),
        QuizQuestion(
            "Surah pertama dalam Al-Qur'an adalah…",
            listOf("Al-Baqarah", "Al-Fatihah", "An-Nas", "Al-Ikhlas"),
            1,
        ),
        QuizQuestion(
            "Idgham bighunnah terjadi ketika nun sukun bertemu…",
            listOf("huruf ba", "huruf ya, nun, mim, dan wau", "huruf lam dan ra", "huruf hamzah"),
            1,
        ),
        QuizQuestion(
            "Rukun Islam yang kelima adalah…",
            listOf("Zakat", "Puasa", "Haji", "Syahadat"),
            2,
        ),
        QuizQuestion(
            "Surah Makkiyah adalah surah yang diturunkan…",
            listOf("di Madinah", "sebelum hijrah", "setelah hijrah", "khusus tentang hukum"),
            1,
        ),
    )

    val quizzes: List<Quiz> = listOf(
        Quiz(
            "q-1", "Kuis Tajwid — Hukum Nun Sukun", quizQuestions, 15,
            "17–21 Nov 2026", done = true, score = 80.0,
        ),
        Quiz(
            "q-2", "Kuis Sirah — Periode Makkah", quizQuestions, 20,
            "24–28 Nov 2026", done = false,
        ),
    )

    val slots: MutableList<Slot> = mutableStateListOf(
        Slot("s-1", "Usth. Nurul Aisyah", "Senin", "23 Nov 2026", "04.30–06.00", true),
        Slot("s-2", "Usth. Nurul Aisyah", "Selasa", "24 Nov 2026", "16.00–17.30", false),
        Slot("s-3", "Usth. Nurul Aisyah", "Rabu", "25 Nov 2026", "19.30–21.00", false, "TI 1A · Akhwat 1"),
        Slot("s-4", "Ust. Fadhil Ramadhan", "Senin", "23 Nov 2026", "16.00–17.30", false),
        Slot("s-5", "Ust. Fadhil Ramadhan", "Kamis", "26 Nov 2026", "04.30–06.00", true),
        Slot("s-6", "Ust. Fadhil Ramadhan", "Jumat", "27 Nov 2026", "16.00–17.30", false, "TI 1C · Ikhwan"),
    )

    val akhwatBookedSlot: Slot get() = slots.first { it.id == "s-3" }

    val bookings: List<Booking> = listOf(
        Booking("b-1", "Usth. Nurul Aisyah", "10 Nov 2026", "16.00–17.30", "Selesai", "Pertemuan ke-7"),
        Booking("b-2", "Usth. Nurul Aisyah", "3 Nov 2026", "19.30–21.00", "Dibatalkan", "Bentrok jadwal kelas"),
        Booking("b-3", "Usth. Nurul Aisyah", "27 Okt 2026", "04.30–06.00", "Selesai", "Pertemuan ke-5 · sesi subuh"),
    )

    val questionBank: List<QuestionItem> = listOf(
        QuestionItem("Tajwid", "Idgham bighunnah terjadi ketika nun sukun bertemu huruf…", true, "B"),
        QuestionItem("Tajwid", "Iqlab terjadi ketika nun sukun bertemu huruf…", true, "B"),
        QuestionItem("Tajwid", "Panjang bacaan mad thabi'i adalah…", true, "A"),
        QuestionItem("Sirah", "Peristiwa hijrah terjadi pada tahun…", true, "A"),
        QuestionItem("Fikih", "Syarat sah puasa Ramadan adalah…", true, "C"),
        QuestionItem("Akhlak", "Birrul walidain berarti…", true, "B"),
        QuestionItem("Tauhid", "Rukun iman berjumlah…", false, "D"),
    )

    val questionTopics: List<Pair<String, Int>> =
        questionBank.groupBy { it.topic }
            .map { it.key to it.value.size }
            .sortedByDescending { it.second }

    val whitelist: List<WhitelistEntry> =
        students.map {
            WhitelistEntry(
                it.nim,
                it.name,
                it.gender,
                registered = true,
                isPj = it.isPj,
                classCode = classInfo.short,
                groupName = it.group,
            )
        } +
            listOf(
                WhitelistEntry("47124111", "Muhammad Rafi Alfarizi", Gender.IKHWAN, registered = false),
                WhitelistEntry("47124112", "Aisyah Nur Fadilah", Gender.AKHWAT, registered = false),
                WhitelistEntry("47124113", "Hafizh Arkan Nabil", Gender.IKHWAN, registered = false),
            )

    private val demoProgress get() = progress.first { it.student.id == demoStudent.id }

    init {
        check(progress.size == 24) { "24 mahasiswa" }
        check(akhwatProgress.size == 12) { "12 mahasiswa Akhwat" }
        check(Weights().total == 100) { "bobot berjumlah 100" }
        check(surahs.size == 25) { "25 surah wajib" }
        check(questionTopics.sumOf { it.second } == questionBank.size) { "topik menjumlah ke bank soal" }
        check(whitelist.count { it.registered } == students.size) { "whitelist terdaftar = mahasiswa" }
        check(assignments.count { it.submitted } == demoProgress.tugasDone) { "tugas terkumpul demo" }
        check(memorizations.size == 25) { "checklist hafalan 25 surah" }
        check(memorizations.count { it.passed } == demoProgress.surahPassed) { "surah lulus demo = checklist" }
        check(akhwatBookedSlot.takenBy == "TI 1A · Akhwat 1") { "slot demo milik Akhwat 1" }
        check(classes.all { it.dosen == classInfo.dosen }) { "kelas diampu dosen yang sama" }
        val graded = assignments.mapNotNull { it.score }
        check(kotlin.math.abs(graded.average() - demoProgress.avgAssignment) < 0.05) {
            "rata-rata tugas demo = nilai tersimpan"
        }
        check(demoProgress.hadir == demoProgress.attendance.count { it == AttendanceKind.HADIR })
        check(progress.all { p -> p.attendance.count { it != AttendanceKind.BELUM } <= 7 }) {
            "presensi tidak melebihi pertemuan 7"
        }
    }
}

/**
 * State yang dibaca layar. Isi awalnya [Demo], lalu ditimpa hasil sinkronisasi Supabase
 * oleh [Sync]. Semua properti observable supaya layar ikut berubah saat data masuk.
 */
object Live {
    var classInfo by mutableStateOf(Demo.classInfo)
    var classes by mutableStateOf(Demo.classes)
    var groups by mutableStateOf(Demo.groups)
    var mentorGroups by mutableStateOf(Demo.mentorGroups)
    var students by mutableStateOf(Demo.students)
    var progress by mutableStateOf(Demo.progress)
    var memorizations by mutableStateOf(Demo.memorizations)
    var attendanceSessions by mutableStateOf(Demo.attendanceSessions)
    var materials by mutableStateOf(Demo.materials)
    var assignments by mutableStateOf(Demo.assignments)
    var quizzes by mutableStateOf(Demo.quizzes)
    var bookings by mutableStateOf(Demo.bookings)
    var questionBank by mutableStateOf(Demo.questionBank)
    var whitelist by mutableStateOf(Demo.whitelist)
    var surahs by mutableStateOf(Demo.surahs)
    /** Seluruh akun pengelola dari tabel users (diisi [Sync]). */
    var accounts by mutableStateOf<List<User>>(emptyList())
    /** Bobot penilaian aktif dari DB; null = pakai default [Weights]. */
    var weights by mutableStateOf<Weights?>(null)
    var weightVersion by mutableStateOf(1)
    var weightMinSurah by mutableStateOf(20)
    var weightSiakad by mutableStateOf(20)
    /** studentId -> sudah disahkan (APPROVED) di student_final_grades. */
    var approvedGrades by mutableStateOf<Set<Long>>(emptySet())

    var mentorAkhwat by mutableStateOf(Demo.mentorAkhwat)
    var mentorIkhwan by mutableStateOf(Demo.mentorIkhwan)
    var dosen by mutableStateOf(Demo.dosen)
    var admin by mutableStateOf(Demo.admin)
    var pjAkhwat by mutableStateOf(Demo.pjAkhwat)
    var pjIkhwan by mutableStateOf(Demo.pjIkhwan)
    var mahasiswa by mutableStateOf(Demo.mahasiswa)
    var demoStudent by mutableStateOf(Demo.demoStudent)

    val slots = mutableStateListOf<Slot>().apply { addAll(Demo.slots) }
    val availability = mutableStateListOf<Availability>()

    var myGroupId by mutableStateOf<Long?>(null)
    var myGroupName by mutableStateOf("")
    var myGender by mutableStateOf<Gender?>(null)
    var pendingSetoran by mutableStateOf<List<PendingSetoran>>(emptyList())
    var pendingSubmissions by mutableStateOf<List<PendingSubmission>>(emptyList())

    val akhwatProgress: List<Progress> get() = progress.filter { it.student.gender == Gender.AKHWAT }

    /** Profil akun yang sedang login; null saat mode demo. */
    var profile by mutableStateOf<Profile?>(null)
    var synced by mutableStateOf(false)
    var syncing by mutableStateOf(false)
    var lastError by mutableStateOf<String?>(null)

    fun userFor(role: Role): User = when (role) {
        Role.ADMIN -> admin
        Role.DOSEN -> dosen
        Role.PEMENTOR -> mentorAkhwat
        Role.PJ -> pjAkhwat
        Role.MAHASISWA -> mahasiswa
    }

    fun applyProfile(p: Profile?) {
        profile = p
        if (p == null) return
        val me = User(
            id = p.id.toString(),
            nimNip = p.nim ?: "",
            name = p.name,
            role = p.role,
            gender = p.gender,
            meta = p.email,
            phone = p.phone ?: "",
        )
        when (p.role) {
            Role.ADMIN -> admin = me
            Role.DOSEN -> dosen = me
            Role.PEMENTOR -> if (p.gender == Gender.IKHWAN) mentorIkhwan = me else mentorAkhwat = me
            Role.PJ -> if (p.gender == Gender.IKHWAN) pjIkhwan = me else pjAkhwat = me
            Role.MAHASISWA -> {
                mahasiswa = me
                demoStudent = Student(
                    id = me.id,
                    nim = me.nimNip,
                    name = me.name,
                    gender = p.gender ?: Gender.AKHWAT,
                    group = demoStudent.group,
                )
            }
        }
    }
}

/** Nama lama yang dipakai seluruh layar; sekarang membaca [Live]. */
object Sample {
    val classInfo get() = Live.classInfo
    val classes get() = Live.classes
    val groups get() = Live.groups
    val mentorGroups get() = Live.mentorGroups
    val students get() = Live.students
    val progress get() = Live.progress
    val akhwatProgress get() = Live.akhwatProgress
    val memorizations get() = Live.memorizations
    val attendanceSessions get() = Live.attendanceSessions
    val materials get() = Live.materials
    val assignments get() = Live.assignments
    val quizzes get() = Live.quizzes
    val bookings get() = Live.bookings
    val questionBank get() = Live.questionBank
    val whitelist get() = Live.whitelist
    val surahs get() = Live.surahs
    val accounts get() = Live.accounts
    val weights get() = Live.weights
    val weightVersion get() = Live.weightVersion
    val weightMinSurah get() = Live.weightMinSurah
    val weightSiakad get() = Live.weightSiakad
    val approvedGrades get() = Live.approvedGrades
    /** Akun pengelola (bukan mahasiswa); fallback ke demo bila belum tersinkron. */
    val usersForAdmin: List<User>
        get() = Live.accounts.filter { it.role != Role.MAHASISWA }
            .ifEmpty {
                listOf(Live.dosen, Live.mentorIkhwan, Live.mentorAkhwat, Live.pjIkhwan, Live.pjAkhwat, Live.admin)
            }
    val slots get() = Live.slots
    val availability get() = Live.availability
    val myGroupId get() = Live.myGroupId
    val myGroupName get() = Live.myGroupName
    val myGender get() = Live.myGender
    val pendingSetoran get() = Live.pendingSetoran
    val pendingSubmissions get() = Live.pendingSubmissions
    val mentorAkhwat get() = Live.mentorAkhwat
    val mentorIkhwan get() = Live.mentorIkhwan
    val dosen get() = Live.dosen
    val admin get() = Live.admin
    val pjAkhwat get() = Live.pjAkhwat
    val pjIkhwan get() = Live.pjIkhwan
    val mahasiswa get() = Live.mahasiswa
    val demoStudent get() = Live.demoStudent
    val quizQuestions get() = Demo.quizQuestions
    val questionTopics get() = Live.questionBank.groupBy { it.topic }
        .map { it.key to it.value.size }
        .sortedByDescending { it.second }

    fun userFor(role: Role): User = Live.userFor(role)

    fun myProgress(): Progress =
        progress.firstOrNull { it.student.id == demoStudent.id }
            ?: progress.firstOrNull()
            ?: Demo.progress.first()
}
