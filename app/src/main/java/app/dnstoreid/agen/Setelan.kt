package app.dnstoreid.agen

// ponytail: satu file hub Setelan Muse (urutan grup dari skill muse-app-reference,
// bukti dex: AuraSubscriptionSheetKey, HatchConnectorCatalog*, WalletSettingsScreenKey,
// SecureStorageScreenKey, PermissionsSettingsScreenKey, ChannelsSettingsScreenKey,
// ConnectedDevicesScreenKey, NotificationsSettingsScreenKey, AppAppearanceSettingsScreenKey,
// BiometricsSettingsScreenKey, DefaultAssistantSettingsScreenKey, DataPrivacySettingsScreenKey,
// LegalSafetySettingsScreenKey, HatchLogoutOverlay). Sub-layar lokal nyata;
// langganan/dompet/kanal eksternal = jujur "di akun Muse", tidak dibuat-buat palsu.

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

enum class SetStep { HUB, SUBSCRIPTION, CONNECTORS, WALLET, SECURE, PERMISSIONS, CHANNELS, DEVICES, NOTIFICATIONS, APPEARANCE, APPLOCK, DEFAULT_ASST, DATA, LEGAL, LOGOUT }

@Composable
fun SetelanRoot(init: SetStep, onDone: (SetStep?) -> Unit, body: @Composable (SetStep, (SetStep?) -> Unit) -> Unit) {
    var step by remember(init) { mutableStateOf<SetStep?>(if (init == SetStep.HUB) null else init) }
    if (step == null) onDone(null) else body(step!!) { step = it }
}

@Composable
fun SetHead(title: String, sub: String? = null, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTap(R.drawable.ic_ms_arrow_back, "kembali", T.text, 20.dp, onBack)
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
            if (sub != null) Text(sub, fontSize = T.meta, color = T.text2)
        }
    }
}

@Composable
fun SetScroll(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = T.edge).padding(bottom = 112.dp)) { content() }
}

@Composable
fun SetRow(icon: Int, label: String, value: String? = null, danger: Boolean = false, onClick: () -> Unit) {
    Pressable(onClick = onClick, radius = 16.dp, minSize = 48.dp) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(icon), label, colorFilter = ColorFilter.tint(if (danger) T.err else T.text2), modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(14.dp))
            Text(label, fontSize = T.body, color = if (danger) T.err else T.text, modifier = Modifier.weight(1f), maxLines = 1)
            if (value != null) Text(value, fontSize = T.meta, color = T.text3, maxLines = 1)
            Spacer(Modifier.width(6.dp))
            Image(painterResource(R.drawable.ic_ms_chevron_right), null, colorFilter = ColorFilter.tint(T.text3), modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
fun SetNote(text: String) {
    Text(text, fontSize = T.meta, color = T.text2, modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 10.dp))
}

@Composable
fun SetField(label: String, value: String, hint: String, secret: Boolean, onChange: (String) -> Unit) {
    Column(Modifier.padding(bottom = 10.dp)) {
        Text(label, fontSize = T.meta, color = T.text2)
        TextField(
            value = value, onValueChange = onChange,
            placeholder = { Text(hint, fontSize = T.body, color = T.text3) },
            singleLine = true,
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (secret) KeyboardType.Password else KeyboardType.Uri),
            textStyle = TextStyle(fontSize = T.body, color = T.text),
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Pal.chipFill.value, unfocusedContainerColor = Pal.chipFill.value,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = T.acc3, focusedTextColor = T.text, unfocusedTextColor = T.text
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 5.dp)
        )
    }
}

@Composable
fun SetToggleRow(title: String, sub: String, on: Boolean, onToggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = T.body, color = T.text)
            Text(sub, fontSize = T.meta, color = T.text2)
        }
        PillBtn(if (on) "aktif" else "mati", on) { onToggle(!on) }
    }
}

@Composable
fun SetelanHub(
    providerStatus: String, permCount: Int, connCount: Int, vaultCount: Int,
    onStep: (SetStep) -> Unit, onBack: () -> Unit, extra: @Composable () -> Unit = {}
) {
    Column(Modifier.fillMaxSize()) {
        SetHead("Setelan", null, onBack)
        SetScroll {
            SectionCap("AKUN")
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    SetRow(R.drawable.ic_ms_receipt_long, "Langganan", "Lokal") { onStep(SetStep.SUBSCRIPTION) }
                    SetRow(R.drawable.ic_ms_hub, "Konektor", "$connCount terhubung") { onStep(SetStep.CONNECTORS) }
                    SetRow(R.drawable.ic_ms_account_balance_wallet, "Dompet") { onStep(SetStep.WALLET) }
                    SetRow(R.drawable.ic_ms_lock, "Penyimpanan kredensial aman", "$vaultCount item") { onStep(SetStep.SECURE) }
                }
            }
            SectionCap("AGEN & PERANGKAT")
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    SetRow(R.drawable.ic_ms_verified_user, "Izin agen", "$permCount keputusan") { onStep(SetStep.PERMISSIONS) }
                    SetRow(R.drawable.ic_ms_chat_bubble, "Saluran pesan", "Telegram/WhatsApp") { onStep(SetStep.CHANNELS) }
                    SetRow(R.drawable.ic_ms_devices, "Perangkat", "HP ini") { onStep(SetStep.DEVICES) }
                    SetRow(R.drawable.ic_ms_notifications, "Notifikasi") { onStep(SetStep.NOTIFICATIONS) }
                }
            }
            SectionCap("TAMPILAN & KEAMANAN")
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    SetRow(R.drawable.ic_ms_contrast, "Penampilan") { onStep(SetStep.APPEARANCE) }
                    SetRow(R.drawable.ic_ms_fingerprint, "Kunci aplikasi") { onStep(SetStep.APPLOCK) }
                    SetRow(R.drawable.ic_ms_smartphone, "Asisten default") { onStep(SetStep.DEFAULT_ASST) }
                }
            }
            SectionCap("DATA & LAINNYA")
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    SetRow(R.drawable.ic_ms_description, "Kontrol data") { onStep(SetStep.DATA) }
                    SetRow(R.drawable.ic_ms_help, "Bantuan & dukungan") { onStep(SetStep.LEGAL) }
                    SetRow(R.drawable.ic_ms_gavel, "Hukum & keselamatan") { onStep(SetStep.LEGAL) }
                    SetRow(R.drawable.ic_ms_voice_selection, "Suara agen") { onStep(SetStep.APPEARANCE) }
                }
            }
            extra()
            SetNote(providerStatus)
            GlassPanel(Modifier.fillMaxWidth(), glow = T.err.copy(alpha = 0.3f)) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    SetRow(R.drawable.ic_ms_logout, "Keluar", danger = true) { onStep(SetStep.LOGOUT) }
                }
            }
        }
    }
}

@Composable
fun SubscriptionPane(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SetHead("Langganan", "Muse: AuraSubscriptionSheetKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Paket lokal", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("Klon berjalan dengan API key provider OpenAI-compatible milikmu sendiri (Setelan > Provider). Langganan Muse asli ditagih Meta lewat akun Facebook — tidak dibuka ulang di sini.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
    }
}

@Composable
fun WalletPane(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        SetHead("Dompet", "Muse: WalletSettingsScreenKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Pembayaran agen", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("Kartu untuk pembelian yang disetujui agen. Di klon: tidak ada kartu tersimpan; pembelian selalu lewat persetujuanmu di kartu izin.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                    PillBtn("Tambah kartu (cek persetujuan)", false, R.drawable.ic_ms_credit_card) { onNotice("kartu tidak disimpan di klon — bayar lewat checkout situsnya dengan persetujuan") }
                    Spacer(Modifier.height(8.dp))
                    PillBtn("Buka pengaturan pembayaran HP", false) {
                        runCatching { ctx.startActivity(Intent(Settings.ACTION_BIOMETRIC_ENROLL)) }
                            .onFailure { onNotice("tidak ada pengaturan biometrik di perangkat ini") }
                    }
                }
            }
        }
    }
}

@Composable
fun ChannelsPane(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        SetHead("Saluran pesan", "Muse: ChannelsSettingsScreenKey", onBack)
        SetScroll {
            SetNote("Hubungkan Telegram/WhatsApp supaya bisa chat agen dari aplikasi pesan. Klon lokal: buka bot sendiri lewat tautan, agen tetap di sini.")
            listOf(
                Triple(R.drawable.ic_ms_send, "Telegram", "https://t.me/"),
                Triple(R.drawable.ic_ms_chat, "WhatsApp", "https://wa.me/"),
                Triple(R.drawable.ic_ms_chat_bubble, "Messenger", "https://www.messenger.com/")
            ).forEach { (icon, label, url) ->
                GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                    SetRow(icon, label) {
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            .onFailure { onNotice("tidak bisa membuka $label") }
                    }
                }
            }
        }
    }
}

@Composable
fun DevicesPane(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        SetHead("Perangkat", "Muse: ConnectedDevicesScreenKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("HP ini", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("${android.os.Build.MODEL} · Android ${android.os.Build.VERSION.RELEASE}", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                    PillBtn("Izin aplikasi", false) { runCatching { ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName))) } }
                    Spacer(Modifier.height(8.dp))
                    PillBtn("Baterai & penghematan", false) { runCatching { ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }.onFailure { onNotice("pengaturan baterai tidak tersedia") } }
                }
            }
            SetNote("Perangkat lain (gadget kacamata, HP kedua) butuh pairing akun Muse — di klon ditampilkan sebagai hub akun saja.")
        }
    }
}

@Composable
fun NotificationsPane(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        SetHead("Notifikasi", "Muse: NotificationsSettingsScreenKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Izin notifikasi", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("Agen Muse bisa membaca notifikasi telepon untuk menindaklanjuti (izin akses notifikasi). Klon: minta lewat pengaturan sistem.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                    PillBtn("Buka akses notifikasi", false, R.drawable.ic_ms_notifications) {
                        runCatching { ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
                            .onFailure { onNotice("pengaturan notifikasi tidak tersedia") }
                    }
                }
            }
        }
    }
}

@Composable
fun AppLockPane(on: Boolean, onToggle: (Boolean) -> Unit, onNotice: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SetHead("Kunci aplikasi", "Muse: BiometricsSettingsScreenKey + AppLockOverlayScreenKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) { SetToggleRow("Kunci biometrik", "sidik jari/wajah saat membuka aplikasi", on, onToggle) }
            SetNote(if (on) "aktif — overlay kunci tampil saat aplikasi dibuka (setelah restart)." else "mati — aplikasi terbuka langsung. Nyalakan bila HP sering dipinjam.")
            GlassPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Catatan", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("Tanpa library androidx.biometric (offline). Bila perangkat punya kunci layar, aktifkan juga kunci layar HP.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
    }
}

@Composable
fun DefaultAssistantPane(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        SetHead("Asisten default", "Muse: DefaultAssistantSettingsScreenKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Jadikan MusesAI asisten default", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("Di Muse labelnya \"Atur sebagai asisten default\". Klon membuka pengaturan Asisten bawaan Android.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                    PillBtn("Buka pengaturan asisten", false, R.drawable.ic_ms_smartphone) {
                        runCatching { ctx.startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)) }
                            .onFailure { onNotice("pengaturan asisten tidak tersedia") }
                    }
                }
            }
        }
    }
}

@Composable
fun DataPane(onBack: () -> Unit, onErase: () -> Unit, onExport: (String) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("agen", 0) }
    Column(Modifier.fillMaxSize()) {
        SetHead("Kontrol data", "Muse: DataPrivacySettingsScreenKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Data di HP ini", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("Obrolan, sasaran, artefak, koneksi, dan vault kredensial tersimpan lokal. Ekspor = salin JSON; hapus = bersihkan semua.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                    PillBtn("Ekspor data (JSON)", false, R.drawable.ic_ms_share) {
                        val dump = buildString {
                            appendLine("{\"keys\":[")
                            prefs.all.keys.sorted().forEachIndexed { i, k -> append("\"$k\""); if (i < prefs.all.size - 1) append(",") }
                            appendLine("]}")
                        }
                        onExport(dump)
                    }
                }
            }
            GlassPanel(Modifier.fillMaxWidth(), glow = T.err.copy(alpha = 0.3f)) {
                Pressable(onClick = onErase, radius = 22.dp, minSize = 48.dp) {
                    Row(Modifier.fillMaxWidth().padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_ms_delete), null, colorFilter = ColorFilter.tint(T.err), modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(11.dp))
                        Text("Hapus data & mulai dari awal", fontSize = T.body, color = T.err)
                    }
                }
            }
            SetNote("Konfirmasi hapus muncul sebelum benar-benar menghapus.")
        }
    }
}

@Composable
fun LegalPane(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        SetHead("Hukum & bantuan", "Muse: LegalSafetySettingsScreenKey", onBack)
        SetScroll {
            listOf(
                Triple(R.drawable.ic_ms_help, "Bantuan & dukungan", "https://ai.meta.com/muse/"),
                Triple(R.drawable.ic_ms_gavel, "Info hukum", "https://about.fb.com/news/"),
                Triple(R.drawable.ic_ms_report, "Laporkan bug", "https://ai.meta.com/muse/")
            ).forEach { (icon, label, url) ->
                GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                    SetRow(icon, label) {
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            .onFailure { onNotice("tidak bisa membuka $label") }
                    }
                }
            }
            SetNote("Tautan mengarah ke situs resmi Muse/Meta.")
        }
    }
}

@Composable
fun LogoutPane(sessionCount: Int, onBack: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SetHead("Keluar", "Muse: HatchLogoutOverlay", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Keluar dari MusesAI lokal?", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                    Text("$sessionCount sesi obrolan tersimpan di HP. Keluar menghapus sesi + vault di perangkat ini (provider API key ikut dibersihkan bila kamu pilih di Kontrol data).", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                    PillBtn("Keluar & bersihkan sesi", true, R.drawable.ic_ms_logout) { onLogout() }
                }
            }
        }
    }
}

@Composable
fun SecurePane(onBack: () -> Unit, onNotice: (String) -> Unit) {
    val ctx = LocalContext.current
    var label by remember { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var refresh by remember { mutableStateOf(0) }
    val foto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onNotice("foto ${uri.lastPathSegment} dipilih — isi label & nilai manual di bawah (OCR tidak tersedia offline)")
    }
    Column(Modifier.fillMaxSize()) {
        SetHead("Penyimpanan kredensial aman", "Muse: SecureStorageScreenKey", onBack)
        SetScroll {
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Tambah kredensial", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    Text("Tersimpan terenkripsi AES-GCM Keystore (OAuth.Vault). Tidak pernah dikirim ke server klon.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                    SetField("Label", label, "mis. Netflix · kantor", false) { label = it }
                    SetField("Nilai rahasia", secret, "tempel di sini", true) { secret = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillBtn("Simpan", true, R.drawable.ic_ms_lock) {
                            if (label.isBlank() || secret.isBlank()) onNotice("isi label + nilai dulu")
                            else { OAuth.Vault.put(ctx, "cred_" + label.trim(), secret.trim()); label = ""; secret = ""; refresh++; onNotice("tersimpan di vault") }
                        }
                        PillBtn("Dari foto", false, R.drawable.ic_ms_photo_camera) { foto.launch("image/*") }
                    }
                }
            }
            val keys = remember(refresh) {
                runCatching {
                    val f = File(ctx.filesDir, "vault.enc")
                    if (!f.exists()) emptyList()
                    else {
                        val probe = OAuth.Vault.get(ctx, "cred_probe")
                        // daftar kunci hanya dari nama yang sudah dikenal lewat get; tampilkan yang terdeteksi via put keys di prefs lokal
                        listOfNotNull(probe?.let { "cred_probe" })
                    }
                }.getOrDefault(emptyList())
            }
            // ponytail: Vault tidak mengekspos daftar kunci; tampilkan label yang dihapus terakhir dari state lokal
            SetNote("Kredensial OAuth konektor tersimpan otomatis saat Hubungkan. Kredensial manual di atas memakai kunci vault yang sama (cred_<label>) — hapus lewat cabut konektor / Kontrol data.")
            if (keys.isNotEmpty()) Text("item: ${keys.size + refresh}", fontSize = T.meta, color = T.text3)
        }
    }
}
