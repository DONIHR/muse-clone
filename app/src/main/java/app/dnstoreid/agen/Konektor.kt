package app.dnstoreid.agen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Alur konektor meniru Muse asli (dex `com.facebook.aura/skills`):
 * katalog (`HatchConnectorCatalog*`) -> detail (`ConnectorDetails*`) ->
 * consent (`ConnectorConsentSheet`) -> auth Custom Tab (`ConnectorAuthSheet`) ->
 * izin per konektor (`HatchConnectorPermissionsScreenKt`).
 * Konektor bawaan: login di browser bersama (Muse: LocalConnectorConsent).
 * OAuth Client ID = jalur konektor kustom saja (Setelan > Konektor OAuth).
 */
data class AppKonektor(
    val nama: String, val kategori: String, val ikon: Int, val desk: String,
    val situs: String = "",
    val oauth: Boolean = OAuth.providerFor(nama) != null,
    val scopes: List<String> = OAuth.providerFor(nama)?.scopes.orEmpty()
)
/** Situs login tiap konektor bawaan (Muse asli: login di browser bersama, sesi tersimpan di WebView). */
val SITUS_KONEKTOR: Map<String, String> = mapOf(
    "Gmail" to "https://mail.google.com",
    "Google Calendar" to "https://calendar.google.com",
    "Google Drive" to "https://drive.google.com",
    "Google Docs" to "https://docs.google.com",
    "Google Sheets" to "https://sheets.google.com",
    "Google Slides" to "https://slides.google.com",
    "Google Contacts" to "https://contacts.google.com",
    "Google Tasks" to "https://tasks.google.com",
    "Google Forms" to "https://docs.google.com/forms",
    "Outlook Mail" to "https://outlook.live.com/mail/",
    "Outlook Calendar" to "https://outlook.live.com/calendar/",
    "Outlook Contacts" to "https://outlook.live.com/people/",
    "Facebook" to "https://www.facebook.com",
    "Instagram" to "https://www.instagram.com",
    "Instagram Messages" to "https://www.instagram.com/direct/inbox/",
    "Messenger" to "https://www.messenger.com",
    "Threads" to "https://www.threads.net",
    "Threads Messages" to "https://www.threads.net",
    "WhatsApp" to "https://web.whatsapp.com",
    "Telegram" to "https://web.telegram.org",
    "Slack" to "https://slack.com",
    "Notion" to "https://www.notion.so/login",
    "Zoom" to "https://zoom.us/signin",
    "Asana" to "https://app.asana.com/login",
    "Linear" to "https://linear.app/login",
    "Linear Dev" to "https://linear.app/login",
    "Dropbox" to "https://www.dropbox.com/login",
    "Box" to "https://account.box.com/login",
    "Zapier" to "https://zapier.com/login",
    "GitHub" to "https://github.com/login",
    "GitLab" to "https://gitlab.com/users/sign_in",
    "Vercel" to "https://vercel.com/login",
    "Replit" to "https://replit.com/login",
    "Discord" to "https://discord.com/login",
    "Reddit" to "https://www.reddit.com/login",
    "Canva" to "https://www.canva.com/login",
    "Figma" to "https://www.figma.com/login",
    "Shopify" to "https://accounts.shopify.com",
    "Stripe" to "https://dashboard.stripe.com/login",
    "Amazon" to "https://www.amazon.com/ap/signin",
    "Spotify" to "https://accounts.spotify.com/login",
    "YouTube" to "https://www.youtube.com",
    "Apple Music" to "https://music.apple.com",
    "Peloton" to "https://www.onepeloton.com/login",
    "Withings" to "https://account.withings.com",
    "Philips Hue" to "https://www.philips-hue.com",
    "Google Home" to "https://home.google.com",
    "OpenTable" to "https://www.opentable.com/login",
    "Ticketmaster" to "https://www.ticketmaster.com",
    "Expedia" to "https://www.expedia.com",
    "Browser (bawaan)" to "https://www.google.com",
)

fun situsUntuk(nama: String): String = SITUS_KONEKTOR[nama] ?: OAuth.providerFor(nama)?.let { when (it.id) {
    "google" -> "https://accounts.google.com"; "microsoft" -> "https://login.microsoftonline.com"
    "github" -> "https://github.com/login"; "slack" -> "https://slack.com/signin"
    "notion" -> "https://www.notion.so/login"; "figma" -> "https://www.figma.com/login"
    "spotify" -> "https://accounts.spotify.com/login"; "discord" -> "https://discord.com/login"
    "dropbox" -> "https://www.dropbox.com/login"; else -> ""
} } ?: ""


val KATALOG_KONEKTOR = listOf(
    AppKonektor("Gmail", "Google", R.drawable.ic_ms_mail, "cari & baca email; kirim butuh izin", situs = "https://mail.google.com"),
    AppKonektor("Google Calendar", "Google", R.drawable.ic_ms_calendar_month, "jadwal & pengingat", situs = "https://calendar.google.com"),
    AppKonektor("Google Drive", "Google", R.drawable.ic_ms_folder, "berkas & folder", situs = "https://drive.google.com"),
    AppKonektor("Google Docs", "Google", R.drawable.ic_ms_description, "tulis & sunting dokumen", situs = "https://docs.google.com"),
    AppKonektor("Google Sheets", "Google", R.drawable.ic_ms_table_chart, "tabel & laporan", situs = "https://sheets.google.com"),
    AppKonektor("Google Slides", "Google", R.drawable.ic_ms_slideshow, "presentasi", situs = "https://slides.google.com"),
    AppKonektor("Google Contacts", "Google", R.drawable.ic_ms_contacts, "kontak", situs = "https://contacts.google.com"),
    AppKonektor("Google Tasks", "Google", R.drawable.ic_ms_task_alt, "tugas & daftar", situs = "https://tasks.google.com"),
    AppKonektor("Google Forms", "Google", R.drawable.ic_ms_edit_note, "formulir & survei", situs = "https://docs.google.com/forms"),
    AppKonektor("Outlook Mail", "Microsoft", R.drawable.ic_ms_mail, "email Outlook", situs = "https://outlook.live.com/mail/"),
    AppKonektor("Outlook Calendar", "Microsoft", R.drawable.ic_ms_calendar_month, "kalender Outlook", situs = "https://outlook.live.com/calendar/"),
    AppKonektor("Outlook Contacts", "Microsoft", R.drawable.ic_ms_contacts, "kontak Outlook", situs = "https://outlook.live.com/people/"),
    AppKonektor("Facebook", "Meta", R.drawable.ic_ms_groups, "profil & halaman", situs = "https://www.facebook.com"),
    AppKonektor("Instagram", "Meta", R.drawable.ic_ms_photo_library, "foto & profil", situs = "https://www.instagram.com"),
    AppKonektor("Instagram Messages", "Meta", R.drawable.ic_ms_chat, "pesan Instagram", situs = "https://www.instagram.com/direct/inbox/"),
    AppKonektor("Messenger", "Meta", R.drawable.ic_ms_forum, "pesan Messenger", situs = "https://www.messenger.com"),
    AppKonektor("Threads", "Meta", R.drawable.ic_ms_chat_bubble, "posting Threads", situs = "https://www.threads.net"),
    AppKonektor("Threads Messages", "Meta", R.drawable.ic_ms_chat, "pesan Threads", situs = "https://www.threads.net"),
    AppKonektor("WhatsApp", "Pesan", R.drawable.ic_ms_forum, "chat WhatsApp", situs = "https://web.whatsapp.com"),
    AppKonektor("Telegram", "Pesan", R.drawable.ic_ms_send, "chat Telegram", situs = "https://web.telegram.org"),
    AppKonektor("Slack", "Kerja", R.drawable.ic_ms_forum, "kanal & pesan kerja", situs = "https://slack.com"),
    AppKonektor("Notion", "Kerja", R.drawable.ic_ms_description, "catatan & halaman", situs = "https://www.notion.so/login"),
    AppKonektor("Zoom", "Kerja", R.drawable.ic_ms_video_call, "rapat video", situs = "https://zoom.us/signin"),
    AppKonektor("Asana", "Kerja", R.drawable.ic_ms_task_alt, "tugas tim & proyek", situs = "https://app.asana.com/login"),
    AppKonektor("Linear", "Kerja", R.drawable.ic_ms_code, "isu & rencana produk", situs = "https://linear.app/login"),
    AppKonektor("Dropbox", "Kerja", R.drawable.ic_ms_folder, "berkas cloud", situs = "https://www.dropbox.com/login"),
    AppKonektor("Box", "Kerja", R.drawable.ic_ms_folder, "berkas tim", situs = "https://account.box.com/login"),
    AppKonektor("Zapier", "Kerja", R.drawable.ic_ms_hub, "otomasi antar aplikasi", situs = "https://zapier.com/login"),
    AppKonektor("GitHub", "Developer", R.drawable.ic_ms_code, "repo, isu & PR", situs = "https://github.com/login"),
    AppKonektor("GitLab", "Developer", R.drawable.ic_ms_code, "repo & pipeline", situs = "https://gitlab.com/users/sign_in"),
    AppKonektor("Vercel", "Developer", R.drawable.ic_ms_cloud, "deploy situs", situs = "https://vercel.com/login"),
    AppKonektor("Replit", "Developer", R.drawable.ic_ms_code, "lingkungan ngoding", situs = "https://replit.com/login"),
    AppKonektor("Linear Dev", "Developer", R.drawable.ic_ms_terminal, "deploy & insiden", situs = "https://linear.app/login"),
    AppKonektor("Discord", "Komunitas", R.drawable.ic_ms_forum, "server & pesan komunitas", situs = "https://discord.com/login"),
    AppKonektor("Reddit", "Komunitas", R.drawable.ic_ms_forum, "posting & komentar", situs = "https://www.reddit.com/login"),
    AppKonektor("Canva", "Desain", R.drawable.ic_ms_design_services, "desain grafis", situs = "https://www.canva.com/login"),
    AppKonektor("Figma", "Desain", R.drawable.ic_ms_draw, "desain UI", situs = "https://www.figma.com/login"),
    AppKonektor("Shopify", "Belanja", R.drawable.ic_ms_storefront, "toko online", situs = "https://accounts.shopify.com"),
    AppKonektor("Stripe", "Belanja", R.drawable.ic_ms_payments, "pembayaran", situs = "https://dashboard.stripe.com/login"),
    AppKonektor("Amazon", "Belanja", R.drawable.ic_ms_storefront, "belanja & pesanan", situs = "https://www.amazon.com/ap/signin"),
    AppKonektor("Spotify", "Hiburan", R.drawable.ic_ms_music_note, "musik & podcast", situs = "https://accounts.spotify.com/login"),
    AppKonektor("YouTube", "Hiburan", R.drawable.ic_ms_play_circle, "video", situs = "https://www.youtube.com"),
    AppKonektor("Apple Music", "Hiburan", R.drawable.ic_ms_music_note, "musik streaming", situs = "https://music.apple.com"),
    AppKonektor("Peloton", "Kesehatan", R.drawable.ic_ms_fitness_center, "olahraga", situs = "https://www.onepeloton.com/login"),
    AppKonektor("Withings", "Kesehatan", R.drawable.ic_ms_favorite, "kesehatan", situs = "https://account.withings.com"),
    AppKonektor("Philips Hue", "Rumah", R.drawable.ic_ms_lightbulb, "lampu pintar", situs = "https://www.philips-hue.com"),
    AppKonektor("Google Home", "Rumah", R.drawable.ic_ms_home, "perangkat rumah", situs = "https://home.google.com"),
    AppKonektor("OpenTable", "Gaya hidup", R.drawable.ic_ms_restaurant, "reservasi restoran", situs = "https://www.opentable.com/login"),
    AppKonektor("Ticketmaster", "Gaya hidup", R.drawable.ic_ms_confirmation_number, "tiket acara", situs = "https://www.ticketmaster.com"),
    AppKonektor("Expedia", "Gaya hidup", R.drawable.ic_ms_flight, "penerbangan & hotel", situs = "https://www.expedia.com"),
    AppKonektor("Browser (bawaan)", "Bawaan", R.drawable.ic_ms_web, "buka & kendalikan web di HP", situs = "https://www.google.com")
)

/** Consent sheet sebelum Custom Tab dibuka (ConnectorConsentSheetKey di asli). */
@Composable
fun ConnectorConsentSheet(app: AppKonektor, sudahKonfig: Boolean, onClose: () -> Unit, onLanjut: () -> Unit) {
    SheetList("Hubungkan ${app.nama}", onClose) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.layout.Box(
                Modifier.size(38.dp).clip(CircleShape).background(T.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(app.ikon), app.nama, colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text(app.nama, fontSize = T.body, fontWeight = FontWeight.SemiBold, color = T.text)
                Text(app.desk, fontSize = T.meta, color = T.text3)
                Text("${app.kategori} · ${if (app.situs.isNotBlank()) "login di browser bersama" else if (app.oauth) "OAuth 2.0" else "sesi situs"}", fontSize = T.meta, color = T.text3)
            }
        }
        // ponytail: konektor bawaan = login di WebView bersama (sesi = cookie situs). OAuth Client ID hanya jalur kustom di Setelan.
        Text("Cara hubungkan:", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text, modifier = Modifier.padding(bottom = 4.dp))
        Text("1. Ketuk Mulai login — situs ${app.nama} dibuka di browser HP ini.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
        Text("2. Login seperti biasa (termasuk 2FA/kode). Sesi tersimpan di browser bersama, sama seperti Muse.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
        Text("3. Setelah masuk, ketuk Selesai login di layar browser — konektor ditandai terhubung. Agen hanya bekerja lewat izin per aksi.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))
        if (app.oauth) Text(
            "Izin API (OAuth) hanya dipakai konektor kustom: " + app.scopes.take(4).joinToString(", "),
            fontSize = T.meta, color = T.text3, modifier = Modifier.padding(bottom = 10.dp)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
            PillBtn("Batal", false) { onClose() }
            Spacer(Modifier.width(8.dp))
            PillBtn("Mulai login", true, R.drawable.ic_ms_link) { onLanjut() }
        }
    }
}

/** Isi Client ID provider (tersimpan terenkripsi). */
@Composable
fun ConnectorClientIdSheet(appName: String, awal: String, onClose: () -> Unit, onSimpan: (String) -> Unit) {
    var v by remember(appName) { mutableStateOf(awal) }
    GlassModal("Client ID $appName", onClose) {
        Text(
            "Daftar aplikasi OAuth di console provider $appName, lalu tempel Client ID di sini. Redirect URI: ${OAuth.REDIRECT_URI}",
            fontSize = T.meta, color = T.text2, modifier = Modifier.padding(bottom = 10.dp)
        )
        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Pal.chipFill.value)
                .border(1.dp, T.hairlineSoft, RoundedCornerShape(14.dp)).padding(13.dp)
        ) {
            if (v.isBlank()) Text("Client ID", fontSize = T.body, color = T.text3)
            BasicTextField(
                value = v, onValueChange = { v = it },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
            PillBtn("Batal", false) { onClose() }
            Spacer(Modifier.width(8.dp))
            PillBtn("Simpan", true, R.drawable.ic_ms_check_circle) { onSimpan(v.trim()) }
        }
    }
}
