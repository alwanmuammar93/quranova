package id.quranova.app.data

import android.content.Context
import android.util.Log
import id.quranova.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.json.Json

private class SharedPrefsSessionManager(context: Context) : SessionManager {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun saveSession(session: UserSession) {
        val editor = prefs.edit()
        runCatching {
            editor.putString(KEY_SESSION, json.encodeToString(UserSession.serializer(), session))
        }.onFailure { e ->
            Log.e("QAuth", "Gagal serialisasi UserSession penuh: ${e.message}")
        }
        editor.putString(KEY_ACCESS_TOKEN, session.accessToken)
        editor.putString(KEY_REFRESH_TOKEN, session.refreshToken)
        editor.putLong(KEY_EXPIRES_IN, session.expiresIn)
        editor.putString(KEY_TOKEN_TYPE, session.tokenType)
        editor.commit()
    }

    override suspend fun loadSession(): UserSession? {
        val raw = prefs.getString(KEY_SESSION, null)
        if (!raw.isNullOrBlank()) {
            val decoded = runCatching {
                json.decodeFromString(UserSession.serializer(), raw)
            }.onFailure { e ->
                Log.e("QAuth", "Gagal baca UserSession JSON: ${e.message}")
            }.getOrNull()
            if (decoded != null) return decoded
        }
        val at = prefs.getString(KEY_ACCESS_TOKEN, null)
        val rt = prefs.getString(KEY_REFRESH_TOKEN, null)
        if (!at.isNullOrBlank() && !rt.isNullOrBlank()) {
            return UserSession(
                accessToken = at,
                refreshToken = rt,
                expiresIn = prefs.getLong(KEY_EXPIRES_IN, 3600L),
                tokenType = prefs.getString(KEY_TOKEN_TYPE, "bearer") ?: "bearer",
                user = null,
            )
        }
        return null
    }

    override suspend fun deleteSession() {
        prefs.edit()
            .remove(KEY_SESSION)
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_EXPIRES_IN)
            .remove(KEY_TOKEN_TYPE)
            .commit()
    }

    companion object {
        const val PREFS_NAME = "quranova_auth_cache"
        private const val KEY_SESSION = "supabase_user_session"
        const val KEY_ACCESS_TOKEN = "supabase_access_token"
        const val KEY_REFRESH_TOKEN = "supabase_refresh_token"
        private const val KEY_EXPIRES_IN = "supabase_expires_in"
        private const val KEY_TOKEN_TYPE = "supabase_token_type"
    }
}

object Cloud {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun savedRefreshToken(): String? = appContext
        ?.getSharedPreferences(SharedPrefsSessionManager.PREFS_NAME, Context.MODE_PRIVATE)
        ?.getString(SharedPrefsSessionManager.KEY_REFRESH_TOKEN, null)

    val configured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY,
        ) {
            install(Auth) {
                appContext?.let { ctx ->
                    sessionManager = SharedPrefsSessionManager(ctx)
                }
                alwaysAutoRefresh = true
                autoLoadFromStorage = true
            }
            install(Postgrest)
            install(Storage)
        }
    }
}
