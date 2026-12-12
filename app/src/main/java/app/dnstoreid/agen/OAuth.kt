package app.dnstoreid.agen

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.withContext

/**
 * OAuth 2.0 Authorization Code + PKCE untuk konektor, meniru alur Muse asli
 * (ConnectorAuthSheetKey / ConnectorConsentSheetKey / ConnectorPermissionsScreenKey
 * dari dex `com.facebook.aura`): detail -> consent sheet -> Custom Tab ->
 * deep link balik `musesai://oauth-callback` -> tukar kode -> token terenkripsi
 * Android Keystore -> consent/izin per konektor bisa dicabut kapan saja.
 *
 * Client ID per provider TIDAK di-hardcode: user menaruhnya di Setelan >
 * Konektor (disimpan terenkripsi di Keystore). Tanpa client ID, tombol
 * Hubungkan membuka consent yang menjelaskan langkah itu — TIDAK pernah
 * mengklaim terhubung.
 */
object OAuth {
    const val REDIRECT_URI = "musesai://oauth-callback"

    private const val ALIAS = "musesai_oauth_master"
    private const val PREFS = "oauth_vault"
    private const val FILE = "vault.enc"

    data class Provider(
        val id: String, val authUrl: String, val tokenUrl: String,
        val scopes: List<String>, val revokeUrl: String? = null
    )

    private const val GOOGLE_SCOPES = "openid email profile https://www.googleapis.com/auth/gmail.readonly https://www.googleapis.com/auth/calendar https://www.googleapis.com/auth/drive.metadata.readonly"
    private const val MS_SCOPES = "openid profile offline_access Mail.Read Calendars.Read Contacts.Read"

    val PROVIDERS: Map<String, Provider> = mapOf(
        "Gmail" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Calendar" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Drive" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Docs" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Sheets" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Slides" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Contacts" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Tasks" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Google Forms" to Provider("google", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token", GOOGLE_SCOPES.split(" "), "https://oauth2.googleapis.com/revoke"),
        "Outlook Mail" to Provider("microsoft", "https://login.microsoftonline.com/common/oauth2/v2.0/authorize", "https://login.microsoftonline.com/common/oauth2/v2.0/token", MS_SCOPES.split(" ")),
        "Outlook Calendar" to Provider("microsoft", "https://login.microsoftonline.com/common/oauth2/v2.0/authorize", "https://login.microsoftonline.com/common/oauth2/v2.0/token", MS_SCOPES.split(" ")),
        "Outlook Contacts" to Provider("microsoft", "https://login.microsoftonline.com/common/oauth2/v2.0/authorize", "https://login.microsoftonline.com/common/oauth2/v2.0/token", MS_SCOPES.split(" ")),
        "GitHub" to Provider("github", "https://github.com/login/oauth/authorize", "https://github.com/login/oauth/access_token", listOf("repo", "read:user")),
        "Slack" to Provider("slack", "https://slack.com/oauth/v2/authorize", "https://slack.com/api/oauth.v2.access", listOf("channels:read", "chat:write", "users:read")),
        "Notion" to Provider("notion", "https://api.notion.com/v1/oauth/authorize", "https://api.notion.com/v1/oauth/token", listOf("read_content", "insert_content")),
        "Figma" to Provider("figma", "https://www.figma.com/oauth", "https://api.figma.com/v1/oauth/token", listOf("files:read")),
        "Spotify" to Provider("spotify", "https://accounts.spotify.com/authorize", "https://accounts.spotify.com/api/token", listOf("user-read-email", "playlist-read-private")),
        "Discord" to Provider("discord", "https://discord.com/oauth2/authorize", "https://discord.com/api/oauth2/token", listOf("identify", "guilds")),
        "Dropbox" to Provider("dropbox", "https://www.dropbox.com/oauth2/authorize", "https://api.dropboxapi.com/oauth2/token", listOf("files.metadata.read", "files.content.read"))
    )

    fun providerFor(appName: String): Provider? = PROVIDERS[appName]

    // ---------- PKCE ----------
    fun codeVerifier(): String {
        val b = ByteArray(32); SecureRandom().nextBytes(b)
        return Base64.encodeToString(b, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun codeChallenge(verifier: String): String {
        val d = java.security.MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(StandardCharsets.UTF_8))
        return Base64.encodeToString(d, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun state(nonce: String): String {
        val b = ByteArray(24); SecureRandom().nextBytes(b)
        return nonce + "." + Base64.encodeToString(b, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun authIntent(ctx: Context, appName: String, clientId: String, verifier: String, st: String): Intent? {
        val p = providerFor(appName) ?: return null
        val url = Uri.parse(p.authUrl).buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", p.scopes.joinToString(" "))
            .appendQueryParameter("state", st)
            .appendQueryParameter("code_challenge", codeChallenge(verifier))
            .appendQueryParameter("code_challenge_method", "S256")
            .apply {
                if (p.id == "google") appendQueryParameter("access_type", "offline").appendQueryParameter("prompt", "consent")
                if (p.id == "microsoft") appendQueryParameter("response_mode", "query")
            }.build()
        return try {
            CustomTabsIntent.Builder().build().intent.apply { data = url }
        } catch (e: Exception) {
            Intent(Intent.ACTION_VIEW, url)
        }
    }

    // ---------- token exchange / revoke (IO) ----------
    suspend fun exchange(ctx: Context, appName: String, clientId: String, code: String, verifier: String): Result<Unit> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val p = providerFor(appName) ?: error("provider OAuth tidak dikenal untuk $appName")
                val body = form(mapOf(
                    "grant_type" to "authorization_code", "code" to code,
                    "redirect_uri" to REDIRECT_URI, "client_id" to clientId,
                    "code_verifier" to verifier
                ))
                val (status, text) = post(p.tokenUrl, body, null)
                if (status !in 200..299) error("token HTTP $status: ${text.take(220)}")
                val o = JSONObject(text)
                val tok = o.optString("access_token").ifBlank { error("access_token kosong") }
                val refresh = o.optString("refresh_token")
                val expires = o.optLong("expires_in", 3600)
                Vault.put(ctx, "token_$appName", tok)
                if (refresh.isNotBlank()) Vault.put(ctx, "refresh_$appName", refresh)
                ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putLong("exp_$appName", System.currentTimeMillis() + expires * 1000)
                    .apply()
            }
        }

    suspend fun revoke(ctx: Context, appName: String) {
        withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val p = providerFor(appName) ?: return@runCatching
                val tok = Vault.get(ctx, "token_$appName") ?: return@runCatching
                if (p.revokeUrl != null) post(p.revokeUrl, form(mapOf("token" to tok)), null)
            }
        }
        disconnect(ctx, appName)
    }

    fun disconnect(ctx: Context, appName: String) {
        Vault.remove(ctx, "token_$appName"); Vault.remove(ctx, "refresh_$appName")
        Vault.remove(ctx, "client_$appName")
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("exp_$appName").remove("state_$appName").remove("verifier_$appName").apply()
    }

    fun hasToken(ctx: Context, appName: String): Boolean = Vault.get(ctx, "token_$appName") != null

    fun clientId(ctx: Context, appName: String): String =
        Vault.get(ctx, "client_$appName").orEmpty()

    fun saveClientId(ctx: Context, appName: String, clientId: String) {
        if (clientId.isBlank()) Vault.remove(ctx, "client_$appName")
        else Vault.put(ctx, "client_$appName", clientId.trim())
    }

    fun clientIdProvider(ctx: Context, appName: String): String {
        val p = providerFor(appName) ?: return ""
        return Vault.get(ctx, "client_${p.id}").orEmpty().ifBlank { clientId(ctx, appName) }
    }

    private fun form(params: Map<String, String>): ByteArray =
        params.entries.joinToString("&") { (k, v) ->
            Uri.encode(k) + "=" + Uri.encode(v)
        }.toByteArray(StandardCharsets.UTF_8)

    private fun post(url: String, body: ByteArray, bearer: String?): Pair<Int, String> {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = "POST"
        c.connectTimeout = 20_000; c.readTimeout = 60_000
        c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        c.setRequestProperty("Accept", "application/json")
        if (bearer != null) c.setRequestProperty("Authorization", "Bearer $bearer")
        c.doOutput = true; c.setFixedLengthStreamingMode(body.size)
        c.outputStream.use { it.write(body) }
        val s = if (c.responseCode in 200..299) c.inputStream else (c.errorStream ?: c.inputStream)
        val t = try { s.bufferedReader().use { it.readText() } } catch (e: Exception) { "" }
        return c.responseCode to t
    }

    // ---------- vault terenkripsi Android Keystore (AES-GCM) ----------
    object Vault {
        private fun masterKey(): SecretKey {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            (ks.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            gen.init(
                KeyGenParameterSpec.Builder(
                    ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256).build()
            )
            return gen.generateKey()
        }

        private fun cipher(mode: Int, iv: ByteArray? = null): Cipher =
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                if (iv == null) init(mode, masterKey())
                else init(mode, masterKey(), GCMParameterSpec(128, iv))
            }

        private fun readAll(ctx: Context): MutableMap<String, String> {
            val f = java.io.File(ctx.filesDir, FILE)
            if (!f.exists() || f.length() == 0L) return mutableMapOf()
            return runCatching {
                val raw = f.readBytes()
                val iv = raw.copyOfRange(0, 12)
                val data = raw.copyOfRange(12, raw.size)
                val plain = cipher(Cipher.DECRYPT_MODE, iv).doFinal(data)
                val o = JSONObject(String(plain, StandardCharsets.UTF_8))
                val m = mutableMapOf<String, String>()
                o.keys().forEach { m[it] = o.optString(it) }
                m
            }.getOrDefault(mutableMapOf())
        }

        private fun writeAll(ctx: Context, m: Map<String, String>) {
            val c = cipher(Cipher.ENCRYPT_MODE)
            val plain = JSONObject(m as Map<*, *>).toString().toByteArray(StandardCharsets.UTF_8)
            val enc = c.doFinal(plain)
            val f = java.io.File(ctx.filesDir, FILE)
            f.parentFile?.mkdirs()
            f.writeBytes(c.iv + enc)
        }

        @Synchronized fun put(ctx: Context, key: String, value: String) {
            val m = readAll(ctx); m[key] = value; writeAll(ctx, m)
        }
        @Synchronized fun get(ctx: Context, key: String): String? = readAll(ctx)[key]?.takeIf { it.isNotBlank() }
        @Synchronized fun remove(ctx: Context, key: String) {
            val m = readAll(ctx); if (m.remove(key) != null) writeAll(ctx, m)
        }
    }
}
