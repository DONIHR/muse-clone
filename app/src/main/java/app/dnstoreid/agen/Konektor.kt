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
 * OAuth sungguhan hanya bila client ID provider terisi (Setelan > Konektor);
 * tanpa itu Hubungkan membuka consent yang menjelaskan — tidak pernah palsu "terhubung".
 */
data class AppKonektor(
    val nama: String, val kategori: String, val ikon: Int, val desk: String,
    val oauth: Boolean = OAuth.providerFor(nama) != null,
    val scopes: List<String> = OAuth.providerFor(nama)?.scopes.orEmpty()
)

val KATALOG_KONEKTOR = listOf(
    AppKonektor("Gmail", "Google", R.drawable.ic_ms_mail, "cari & baca email; kirim butuh izin"),
    AppKonektor("Google Calendar", "Google", R.drawable.ic_ms_calendar_month, "jadwal & pengingat"),
    AppKonektor("Google Drive", "Google", R.drawable.ic_ms_folder, "berkas & folder"),
    AppKonektor("Google Docs", "Google", R.drawable.ic_ms_description, "tulis & sunting dokumen"),
    AppKonektor("Google Sheets", "Google", R.drawable.ic_ms_table_chart, "tabel & laporan"),
    AppKonektor("Google Slides", "Google", R.drawable.ic_ms_slideshow, "presentasi"),
    AppKonektor("Google Contacts", "Google", R.drawable.ic_ms_contacts, "kontak"),
    AppKonektor("Google Tasks", "Google", R.drawable.ic_ms_task_alt, "tugas & daftar"),
    AppKonektor("Google Forms", "Google", R.drawable.ic_ms_edit_note, "formulir & survei"),
    AppKonektor("Outlook Mail", "Microsoft", R.drawable.ic_ms_mail, "email Outlook"),
    AppKonektor("Outlook Calendar", "Microsoft", R.drawable.ic_ms_calendar_month, "kalender Outlook"),
    AppKonektor("Outlook Contacts", "Microsoft", R.drawable.ic_ms_contacts, "kontak Outlook"),
    AppKonektor("Facebook", "Meta", R.drawable.ic_ms_groups, "profil & halaman"),
    AppKonektor("Instagram", "Meta", R.drawable.ic_ms_photo_library, "foto & profil"),
    AppKonektor("Instagram Messages", "Meta", R.drawable.ic_ms_chat, "pesan Instagram"),
    AppKonektor("Messenger", "Meta", R.drawable.ic_ms_forum, "pesan Messenger"),
    AppKonektor("Threads", "Meta", R.drawable.ic_ms_chat_bubble, "posting Threads"),
    AppKonektor("Threads Messages", "Meta", R.drawable.ic_ms_chat, "pesan Threads"),
    AppKonektor("WhatsApp", "Pesan", R.drawable.ic_ms_forum, "chat WhatsApp"),
    AppKonektor("Telegram", "Pesan", R.drawable.ic_ms_send, "chat Telegram"),
    AppKonektor("Slack", "Kerja", R.drawable.ic_ms_forum, "kanal & pesan kerja"),
    AppKonektor("Notion", "Kerja", R.drawable.ic_ms_description, "catatan & halaman"),
    AppKonektor("Zoom", "Kerja", R.drawable.ic_ms_video_call, "rapat video"),
    AppKonektor("Asana", "Kerja", R.drawable.ic_ms_task_alt, "tugas tim & proyek"),
    AppKonektor("Linear", "Kerja", R.drawable.ic_ms_code, "isu & rencana produk"),
    AppKonektor("Dropbox", "Kerja", R.drawable.ic_ms_folder, "berkas cloud"),
    AppKonektor("Box", "Kerja", R.drawable.ic_ms_folder, "berkas tim"),
    AppKonektor("Zapier", "Kerja", R.drawable.ic_ms_hub, "otomasi antar aplikasi"),
    AppKonektor("GitHub", "Developer", R.drawable.ic_ms_code, "repo, isu & PR"),
    AppKonektor("GitLab", "Developer", R.drawable.ic_ms_code, "repo & pipeline"),
    AppKonektor("Vercel", "Developer", R.drawable.ic_ms_cloud, "deploy situs"),
    AppKonektor("Replit", "Developer", R.drawable.ic_ms_code, "lingkungan ngoding"),
    AppKonektor("Linear Dev", "Developer", R.drawable.ic_ms_terminal, "deploy & insiden"),
    AppKonektor("Discord", "Komunitas", R.drawable.ic_ms_forum, "server & pesan komunitas"),
    AppKonektor("Reddit", "Komunitas", R.drawable.ic_ms_forum, "posting & komentar"),
    AppKonektor("Canva", "Desain", R.drawable.ic_ms_design_services, "desain grafis"),
    AppKonektor("Figma", "Desain", R.drawable.ic_ms_draw, "desain UI"),
    AppKonektor("Shopify", "Belanja", R.drawable.ic_ms_storefront, "toko online"),
    AppKonektor("Stripe", "Belanja", R.drawable.ic_ms_payments, "pembayaran"),
    AppKonektor("Amazon", "Belanja", R.drawable.ic_ms_storefront, "belanja & pesanan"),
    AppKonektor("Spotify", "Hiburan", R.drawable.ic_ms_music_note, "musik & podcast"),
    AppKonektor("YouTube", "Hiburan", R.drawable.ic_ms_play_circle, "video"),
    AppKonektor("Apple Music", "Hiburan", R.drawable.ic_ms_music_note, "musik streaming"),
    AppKonektor("Peloton", "Kesehatan", R.drawable.ic_ms_fitness_center, "olahraga"),
    AppKonektor("Withings", "Kesehatan", R.drawable.ic_ms_favorite, "kesehatan"),
    AppKonektor("Philips Hue", "Rumah", R.drawable.ic_ms_lightbulb, "lampu pintar"),
    AppKonektor("Google Home", "Rumah", R.drawable.ic_ms_home, "perangkat rumah"),
    AppKonektor("OpenTable", "Gaya hidup", R.drawable.ic_ms_restaurant, "reservasi restoran"),
    AppKonektor("Ticketmaster", "Gaya hidup", R.drawable.ic_ms_confirmation_number, "tiket acara"),
    AppKonektor("Expedia", "Gaya hidup", R.drawable.ic_ms_flight, "penerbangan & hotel"),
    AppKonektor("Browser (bawaan)", "Bawaan", R.drawable.ic_ms_web, "buka & kendalikan web di HP")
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
                Text("${app.kategori} · ${if (app.oauth) "OAuth 2.0" else "tanpa OAuth langsung"}", fontSize = T.meta, color = T.text3)
            }
        }
        if (app.oauth) {
            Text("Agen akan bisa:", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text, modifier = Modifier.padding(bottom = 4.dp))
            app.scopes.take(8).forEach { s -> Text("• $s", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)) }
            Text(
                "Persetujuan di browser provider. Token disimpan terenkripsi (Android Keystore) di HP ini, bisa dicabut kapan saja dari menu koneksi.",
                fontSize = T.meta, color = T.text3, modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
            )
        } else {
            Text(
                "Konektor ini belum punya jalur OAuth langsung di versi ini. Hubungkan akan menyimpan koneksi lokal berizin — agen tidak akan mengklaim bisa mengakses akunmu.",
                fontSize = T.meta, color = T.text2, modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        if (!sudahKonfig && app.oauth) {
            Text(
                "Butuh Client ID provider sekali: isi di Setelan > Konektor (OAuth), atau tombol lanjut akan membuka penjelasan. Tanpa itu tidak ada yang dikirim.",
                fontSize = T.meta, color = T.warn, modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
            PillBtn("Batal", false) { onClose() }
            Spacer(Modifier.width(8.dp))
            PillBtn(if (app.oauth) "Lanjut ke browser" else "Hubungkan lokal", true, R.drawable.ic_ms_link) { onLanjut() }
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
