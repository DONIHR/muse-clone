package app.dnstoreid.agen

// ponytail: MusesAI lokal — alur login/daftar/pemulihan mengikuti struktur Muse asli
// (nativeflow landing, challenge kode, recovery chooser+code) TANPA age verification.
// Akun disimpan lokal: kontak+hash sandi di OAuth.Vault (AES-GCM Keystore), kode
// pemulihan ditampilkan sekali. Ini bukan akun Meta; tidak ada server MusesAI.

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.security.MessageDigest
import java.security.SecureRandom

object Auth {
    private const val K_ACCOUNT = "auth_account"
    private const val K_HASH = "auth_hash"
    private const val K_CODE = "auth_code"
    private const val K_SESSION = "auth_session"

    fun hash(password: String, salt: ByteArray): String {
        val d = MessageDigest.getInstance("SHA-256")
        d.update(salt); d.update(password.toByteArray(Charsets.UTF_8))
        return android.util.Base64.encodeToString(d.digest(), android.util.Base64.NO_WRAP)
    }

    private fun rand(n: Int): String {
        val cs = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789"
        val r = SecureRandom(); return buildString(n) { repeat(n) { append(cs[r.nextInt(cs.length)]) } }
    }

    fun account(ctx: Context): String? = OAuth.Vault.get(ctx, K_ACCOUNT)
    fun loggedIn(ctx: Context): Boolean = OAuth.Vault.get(ctx, K_SESSION) != null

    /** Daftar / buat akun. Mengembalikan kode pemulihan untuk ditampilkan sekali. */
    fun signUp(ctx: Context, contact: String, password: String): String? {
        if (account(ctx) != null || contact.isBlank() || password.length < 6) return null
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val code = rand(12)
        OAuth.Vault.put(ctx, K_HASH, android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP) + ":" + hash(password, salt))
        OAuth.Vault.put(ctx, K_ACCOUNT, contact.trim())
        OAuth.Vault.put(ctx, K_CODE, code)
        OAuth.Vault.put(ctx, K_SESSION, "1")
        return code
    }

    /** Login. Benar → true. Salah → false (UI tampilkan pesan asli). */
    fun logIn(ctx: Context, contact: String, password: String): Boolean {
        val stored = OAuth.Vault.get(ctx, K_HASH) ?: return false
        if (OAuth.Vault.get(ctx, K_ACCOUNT) != contact.trim()) return false
        val parts = stored.split(":", limit = 2); if (parts.size != 2) return false
        val salt = android.util.Base64.decode(parts[0], android.util.Base64.NO_WRAP)
        if (hash(password, salt) != parts[1]) return false
        OAuth.Vault.put(ctx, K_SESSION, "1"); return true
    }

    /** Kirim kode pemulihan baru (lokal: kode baru menggantikan lama, tampil sekali). */
    fun newRecoveryCode(ctx: Context, contact: String): String? {
        if (OAuth.Vault.get(ctx, K_ACCOUNT) != contact.trim()) return null
        val code = rand(12); OAuth.Vault.put(ctx, K_CODE, code); return code
    }

    /** Reset sandi pakai kode pemulihan. Benar → true. */
    fun resetPassword(ctx: Context, code: String, newPassword: String): Boolean {
        if (code.trim() != (OAuth.Vault.get(ctx, K_CODE) ?: "")) return false
        if (newPassword.length < 6) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        OAuth.Vault.put(ctx, K_HASH, android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP) + ":" + hash(newPassword, salt))
        OAuth.Vault.remove(ctx, K_CODE)
        OAuth.Vault.put(ctx, K_SESSION, "1"); return true
    }

    fun logOut(ctx: Context) { OAuth.Vault.remove(ctx, K_SESSION) }
}

// ---------------------------------------------------------------- layar auth

enum class AuthStep { LANDING, LOGIN, SIGNUP, CHALLENGE, RECOVERY, RECOVERY_CODE, DONE }

@Composable
fun AuthScreen(onDone: () -> Unit) {
    val ctx = LocalContext.current
    var step by remember { mutableStateOf(AuthStep.LANDING) }
    var contact by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var shownCode by remember { mutableStateOf<String?>(null) }
    var err by remember { mutableStateOf("") }
    var pendingNewPass by remember { mutableStateOf("") }

    fun errMsg() { err = "" }

    Column(Modifier.fillMaxSize()) {
        SetHead("MusesAI", "Masuk / Daftar — tanpa verifikasi usia", onBack = { step = AuthStep.LANDING })
        SetScroll {
            if (err.isNotBlank()) SetNote("⚠ $err")
            when (step) {
                AuthStep.LANDING -> {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(T.cardPad)) {
                            Text("Selamat datang di MusesAI", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
                            Text("Akun lokal di HP ini. Login/daftar/pemulihan seperti Muse (NativeLogin + AccountRecovery), kecuali age verification yang tidak dibuat.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                            PillBtn("Login", true, R.drawable.ic_ms_lock) { step = AuthStep.LOGIN; errMsg() }
                            Spacer(Modifier.height(8.dp))
                            PillBtn("Buat akun baru", false, R.drawable.ic_ms_person_add) { step = AuthStep.SIGNUP; errMsg() }
                            Spacer(Modifier.height(8.dp))
                            PillBtn("Lupa kata sandi?", false, R.drawable.ic_ms_lock_clock) { step = AuthStep.RECOVERY; errMsg() }
                        }
                    }
                }
                AuthStep.LOGIN -> {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(T.cardPad)) {
                            Text("Login ke MusesAI", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                            SetField("Email atau nomor ponsel", contact, "nama@contoh.id / 0812…", false) { contact = it }
                            SetField("Kata sandi", password, "kata sandi akun ini", true) { password = it }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PillBtn("Login", true, R.drawable.ic_ms_lock) {
                                    if (Auth.logIn(ctx, contact, password)) { step = AuthStep.DONE; errMsg() }
                                    else err = "Kata sandi yang Anda masukkan salah. Coba lagi."
                                }
                                PillBtn("Lupa?", false, R.drawable.ic_ms_lock_clock) { step = AuthStep.RECOVERY }
                            }
                            Spacer(Modifier.height(8.dp))
                            PillBtn("Belum punya akun? Daftar", false, R.drawable.ic_ms_person_add) { step = AuthStep.SIGNUP }
                        }
                    }
                }
                AuthStep.SIGNUP -> {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(T.cardPad)) {
                            Text("Buat akun baru", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                            Text("Satu kata sandi untuk MusesAI di HP ini.", fontSize = T.meta, color = T.text3, modifier = Modifier.padding(top = 3.dp, bottom = 8.dp))
                            SetField("Email atau nomor ponsel", contact, "nama@contoh.id / 0812…", false) { contact = it }
                            SetField("Kata sandi", password, "minimal 6 karakter", true) { password = it }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PillBtn("Daftar", true, R.drawable.ic_ms_person_add) {
                                    val c = Auth.signUp(ctx, contact, password)
                                    if (c == null) err = if (Auth.account(ctx) != null) "Akun sudah ada untuk email atau nomor ponsel ini. Login untuk melanjutkan." else "Masukkan kata sandi minimal 6 karakter."
                                    else { shownCode = c; step = AuthStep.CHALLENGE; errMsg() }
                                }
                                PillBtn("Login saja", false, R.drawable.ic_ms_lock) { step = AuthStep.LOGIN }
                            }
                        }
                    }
                }
                AuthStep.CHALLENGE -> {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(T.cardPad)) {
                            Text("Kode pemulihan Anda", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                            Text("Simpan kode ini. Dipakai bila lupa kata sandi (AccountRecovery). Ditampilkan sekali.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                            Text(shownCode.orEmpty(), fontSize = T.body, fontWeight = FontWeight.Bold, color = T.acc3)
                            Spacer(Modifier.height(10.dp))
                            PillBtn("Selesai", true, R.drawable.ic_ms_check) { step = AuthStep.DONE; errMsg() }
                        }
                    }
                }
                AuthStep.RECOVERY -> {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(T.cardPad)) {
                            Text("Pulihkan akun", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                            Text("Masukkan email/nomor ponsel akun, kami buat kode pemulihan lokal baru.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 8.dp))
                            SetField("Email atau nomor ponsel", contact, "akun yang terdaftar", false) { contact = it }
                            SetField("Kata sandi baru", pendingNewPass, "minimal 6 karakter", true) { pendingNewPass = it }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PillBtn("Kirim kode", true, R.drawable.ic_ms_key) {
                                    val c = Auth.newRecoveryCode(ctx, contact)
                                    if (c == null) err = "Kami tidak dapat mengirimkan kode ke kontak ini. Periksa kembali email/nomor ponsel Anda."
                                    else { shownCode = c; step = AuthStep.RECOVERY_CODE; errMsg() }
                                }
                                PillBtn("Batal", false, R.drawable.ic_ms_close) { step = AuthStep.LOGIN }
                            }
                        }
                    }
                }
                AuthStep.RECOVERY_CODE -> {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(T.cardPad)) {
                            Text("Masukkan kode pemulihan", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                            Text("Kode baru (lama tidak berlaku):", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 6.dp))
                            Text(shownCode.orEmpty(), fontSize = T.body, fontWeight = FontWeight.Bold, color = T.acc3)
                            SetField("Kode pemulihan", code, "tempel kode di atas", false) { code = it }
                            PillBtn("Atur ulang kata sandi", true, R.drawable.ic_ms_key) {
                                if (Auth.resetPassword(ctx, code, pendingNewPass)) { step = AuthStep.DONE; errMsg() }
                                else err = "Kode pemulihan salah atau kata sandi baru kurang dari 6 karakter."
                            }
                        }
                    }
                }
                AuthStep.DONE -> {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(T.cardPad)) {
                            Text("Selamat datang. Anda hampir masuk!", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                            Text("Akun: ${Auth.account(ctx) ?: "-"}", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
                            PillBtn("Lanjut ke MusesAI", true, R.drawable.ic_ms_check) { onDone() }
                        }
                    }
                }
            }
        }
    }
}
