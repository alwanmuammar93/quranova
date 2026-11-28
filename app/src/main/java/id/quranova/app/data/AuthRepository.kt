package id.quranova.app.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class UserRow(
    val id: Long,
    @SerialName("full_name") val fullName: String,
    @SerialName("nim_nip") val nimNip: String? = null,
    val email: String,
    @SerialName("phone_number") val phone: String? = null,
    val role: String,
    val gender: String? = null,
)

@Serializable
private data class NewStudent(
    @SerialName("auth_user_id") val authUserId: String,
    @SerialName("nim_nip") val nimNip: String,
    @SerialName("full_name") val fullName: String,
    val email: String,
    val role: String = "MAHASISWA",
)

data class Profile(
    val id: Long,
    val name: String,
    val email: String,
    val nim: String?,
    val phone: String?,
    val role: Role,
    val gender: Gender?,
)

object AuthRepository {
    suspend fun hasSession(): Boolean = runCatching {
        Cloud.client.auth.currentSessionOrNull() != null
    }.getOrDefault(false)

    suspend fun signIn(email: String, password: String): Result<Profile> = runCatching {
        Cloud.client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        requireProfile()
    }

    suspend fun signUpStudent(
        nim: String,
        name: String,
        email: String,
        password: String,
    ): Result<Profile> = runCatching {
        Cloud.client.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        val uid = Cloud.client.auth.currentUserOrNull()?.id
            ?: error("Akun dibuat. Konfirmasi email Anda, lalu masuk.")
        Cloud.client.from("users").insert(
            NewStudent(
                authUserId = uid,
                nimNip = nim.trim(),
                fullName = name.trim(),
                email = email.trim(),
            ),
        )
        requireProfile()
    }

    suspend fun profileOrNull(): Profile? = runCatching { requireProfile() }.getOrNull()

    suspend fun signOut() {
        runCatching { Cloud.client.auth.signOut() }
    }

    private suspend fun requireProfile(): Profile {
        val uid = Cloud.client.auth.currentUserOrNull()?.id
            ?: error("Sesi berakhir. Silakan masuk kembali.")
        val row = Cloud.client.from("users")
            .select { filter { eq("auth_user_id", uid) } }
            .decodeSingleOrNull<UserRow>()
            ?: error("Akun ini belum terdaftar sebagai pengguna QURANOVA.")
        return Profile(
            id = row.id,
            name = row.fullName,
            email = row.email,
            nim = row.nimNip,
            phone = row.phone,
            role = Role.entries.firstOrNull { it.name == row.role } ?: Role.MAHASISWA,
            gender = Gender.entries.firstOrNull { it.name == row.gender },
        )
    }
}
