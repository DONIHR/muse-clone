package app.dnstoreid.agen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Judul halaman dengan ikon Material Symbols (sesuai panduan bab 6). */
@Composable
private fun PageHead(title: String, sub: String, icon: Int) {
    Row(
        Modifier.fillMaxWidth().padding(start = T.edge, end = T.edge, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(12.dp)).background(T.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(icon), title,
                colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text(title, fontSize = T.hero, fontWeight = FontWeight.Bold, color = T.text)
            Text(sub, fontSize = T.meta, color = T.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InputBox(value: String, hint: String, onChange: (String) -> Unit, modifier: Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(16.dp))
            .background(Pal.chipFill.value)
            .border(1.dp, T.hairlineSoft, RoundedCornerShape(16.dp))
            .padding(horizontal = 13.dp, vertical = 14.dp)
    ) {
        if (value.isBlank()) Text(hint, fontSize = T.body, color = T.text3)
        BasicTextField(
            value = value, onValueChange = onChange,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EmptyNote(text: String) {
    GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
        Text(text, fontSize = T.body, color = T.text2, modifier = Modifier.padding(T.cardPad))
    }
}

// ---------------------------------------------------------------- KABAR (feed)

@Composable
fun KabarTab(
    bullets: List<Bullet>, prompt: String, busy: Boolean,
    onPrompt: (String) -> Unit, onGenerate: () -> Unit, onDelete: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        PageHead("Kabar", "postingan pribadi, diperbarui otomatis", R.drawable.ic_ms_newspaper)

        // kartu arahan (Muse: FEED_INSTRUCTIONS_CARD_ID)
        GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 22.dp) {
            Column(Modifier.padding(T.cardPad)) {
                Text("Arahan Kabar", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                Text(
                    "Setiap perubahan pada arahan ini berlaku untuk postingan berikutnya.",
                    fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp)
                )
                InputBox(prompt, "mis. ringkas berita teknologi pagi ini", onPrompt, Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillBtn(if (busy) "bekerja…" else "Buat sekarang", true, R.drawable.ic_ms_auto_awesome) {
                        if (!busy) onGenerate()
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("3× sehari otomatis belum aktif di versi ini", fontSize = T.meta, color = T.text3)
                }
            }
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = T.gap, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (bullets.isEmpty()) item {
                EmptyNote("Belum ada postingan Kabar. Tulis arahan di atas lalu tekan Buat sekarang — agen membuka browser, membaca halaman, lalu menulis ringkasannya di sini.")
            }
            items(bullets.withIndex().toList()) { (i, b) ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Column(Modifier.padding(T.cardPad)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(T.acc1))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                b.prompt.ifBlank { "postingan" }, fontSize = T.meta, color = T.acc3,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                            )
                            IconTap(R.drawable.ic_ms_close, "hapus postingan", T.text3, 15.dp) { onDelete(i) }
                        }
                        Text(
                            b.text, fontSize = T.body, lineHeight = 20.sp, color = T.text,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- IDE

@Composable
fun IdeTab(ideas: List<Idea>, onUse: (String) -> Unit, onOpen: (Idea) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageHead("Ide", "ketuk untuk detail, panah untuk langsung kerjakan", R.drawable.ic_ms_lightbulb)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            items(ideas) { idea ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 22.dp) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Pressable(
                            onClick = { onOpen(idea) }, radius = 22.dp, minSize = 48.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(T.cardPad),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(idea.title, fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                                    Text(
                                        idea.body, fontSize = T.meta, color = T.text2,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                        IconTap(R.drawable.ic_ms_play_arrow, "kerjakan ide", T.acc3, 18.dp) {
                            onUse(idea.title + ". " + idea.body)
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- SASARAN + GALERI (satu layar dua sub-tab; Muse: HatchLibraryTabScreen + ARTIFACTS_TAB_INDEX)

@Composable
fun GaleriPane(
    items: List<Artifact>,
    grid: Boolean,
    onMode: (Boolean) -> Unit,
    onOpen: (Artifact) -> Unit,
    onDelete: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = T.edge, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "artefak dan hasil kerja agen", fontSize = T.meta, color = T.text2,
                modifier = Modifier.weight(1f)
            )
            IconTap(
                R.drawable.ic_ms_grid_view, "tampilan grid", if (grid) T.acc3 else T.text3, 17.dp
            ) { onMode(true) }
            Spacer(Modifier.width(10.dp))
            IconTap(
                R.drawable.ic_ms_view_list, "tampilan daftar", if (!grid) T.acc3 else T.text3, 17.dp
            ) { onMode(false) }
        }
        if (grid) LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = T.edge, end = T.edge, bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(T.gap),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (items.isEmpty()) item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                EmptyNote("Belum ada artefak. Setiap hasil kerja agen (ringkasan, halaman, tangkapan layar) tersimpan di sini seperti Galeri di Muse.")
            }
            items(items.withIndex().toList()) { pair ->
                val (i, a) = pair
                GlassPanel(Modifier.fillMaxWidth(), radius = 20.dp) {
                    Column(Modifier.padding(T.cardPad)) {
                        Box(
                            Modifier.size(32.dp).clip(RoundedCornerShape(11.dp)).background(T.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painterResource(a.icon), null,
                                colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            a.title, fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text,
                            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 9.dp)
                        )
                        Text(
                            a.body.take(60), fontSize = T.meta, color = T.text2, maxLines = 2,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp)
                        )
                        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconTap(R.drawable.ic_ms_chevron_right, "buka artefak", T.acc3, 16.dp) { onOpen(a) }
                            Spacer(Modifier.weight(1f))
                            IconTap(R.drawable.ic_ms_close, "hapus artefak", T.text3, 14.dp) { onDelete(i) }
                        }
                    }
                }
            }
        } else LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (items.isEmpty()) item {
                EmptyNote("Belum ada artefak. Hasil kerja agen akan muncul di sini.")
            }
            items(items.withIndex().toList()) { pair ->
                val (i, a) = pair
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 20.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = T.cardPad, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(34.dp).clip(RoundedCornerShape(12.dp)).background(T.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painterResource(a.icon), null,
                                colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                a.title, fontSize = T.body, color = T.text,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                a.body, fontSize = T.meta, color = T.text2,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconTap(R.drawable.ic_ms_chevron_right, "buka artefak", T.acc3, 16.dp) { onOpen(a) }
                        IconTap(R.drawable.ic_ms_close, "hapus artefak", T.text3, 14.dp) { onDelete(i) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- KONEKTOR
// Katalog mengikuti Muse asli (ConnectorCatalogScreenKey): daftar aplikasi
// berkategori + pencarian, tombol Hubungkan; yang sudah terhubung pindah ke
// bagian atas. Data koneksi orang/ruang tetap lokal di HP.

data class AppKonektor(val nama: String, val kategori: String, val ikon: Int, val desk: String)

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
    AppKonektor("GitHub", "Developer", R.drawable.ic_ms_code, "repo, isu & PR"),
    AppKonektor("Vercel", "Developer", R.drawable.ic_ms_cloud, "deploy situs"),
    AppKonektor("Canva", "Desain", R.drawable.ic_ms_design_services, "desain grafis"),
    AppKonektor("Figma", "Desain", R.drawable.ic_ms_draw, "desain UI"),
    AppKonektor("Shopify", "Belanja", R.drawable.ic_ms_storefront, "toko online"),
    AppKonektor("Stripe", "Belanja", R.drawable.ic_ms_payments, "pembayaran"),
    AppKonektor("Spotify", "Hiburan", R.drawable.ic_ms_music_note, "musik & podcast"),
    AppKonektor("YouTube", "Hiburan", R.drawable.ic_ms_play_circle, "video"),
    AppKonektor("Peloton", "Kesehatan", R.drawable.ic_ms_fitness_center, "olahraga"),
    AppKonektor("Withings", "Kesehatan", R.drawable.ic_ms_favorite, "kesehatan"),
    AppKonektor("Philips Hue", "Rumah", R.drawable.ic_ms_lightbulb, "lampu pintar"),
    AppKonektor("OpenTable", "Gaya hidup", R.drawable.ic_ms_restaurant, "reservasi restoran"),
    AppKonektor("Ticketmaster", "Gaya hidup", R.drawable.ic_ms_confirmation_number, "tiket acara"),
    AppKonektor("Expedia", "Gaya hidup", R.drawable.ic_ms_flight, "penerbangan & hotel"),
    AppKonektor("Browser (bawaan)", "Bawaan", R.drawable.ic_ms_web, "buka & kendalikan web di HP")
)

@Composable
fun KonektorTab(
    conns: List<Connection>, spaces: List<Space>, activityCount: Int,
    onMenu: (Int) -> Unit, onAdd: () -> Unit, onActivity: () -> Unit, onSpaceMenu: (Int) -> Unit,
    onConnectApp: (String, String, Int) -> Unit
) {
    var cari by remember { mutableStateOf("") }
    var tampilKatalog by remember { mutableStateOf(false) }
    val q = cari.trim().lowercase()
    val terhubung: Set<String> = remember(conns.size) { conns.filter { it.connected }.map { it.name }.toSet() }
    val katalog = remember(q, terhubung) {
        KATALOG_KONEKTOR.filter {
            q.isBlank() || it.nama.lowercase().contains(q) || it.kategori.lowercase().contains(q)
        }.sortedWith(compareByDescending<AppKonektor> { it.nama in terhubung }.thenBy { it.kategori }.thenBy { it.nama })
    }
    val grup = remember(katalog) { katalog.groupBy { it.kategori } }
    Column(Modifier.fillMaxSize()) {
        PageHead("Konektor", "aplikasi yang bisa dihubungkan ke agen", R.drawable.ic_ms_hub)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = T.edge),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PillBtn("Tambah koneksi", true, R.drawable.ic_ms_person_add) { onAdd() }
                    Spacer(Modifier.width(8.dp))
                    PillBtn("Aktivitas ($activityCount)", false, R.drawable.ic_ms_history) { onActivity() }
                }
            }
            if (conns.isNotEmpty()) item { SectionCap("TERHUBUNG & KONTAK") }
            items(conns.withIndex().toList()) { pair ->
                val (i, c) = pair
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 20.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = T.cardPad, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(T.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                c.name.take(1).uppercase(), fontSize = T.label,
                                fontWeight = FontWeight.Bold, color = T.onAcc
                            )
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, fontSize = T.body, color = T.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                (c.handle.ifBlank { "belum ada nama pengguna" }) + " · izin ${c.perm}",
                                fontSize = T.meta, color = T.text2, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            Modifier.clip(RoundedCornerShape(10.dp))
                                .background(if (c.connected) T.ok.copy(alpha = 0.18f) else Pal.chipFill.value)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                if (c.connected) "tersambung" else "belum", fontSize = T.meta,
                                color = if (c.connected) T.ok else T.text3
                            )
                        }
                        IconTap(R.drawable.ic_ms_more_vert, "menu koneksi", T.text3, 17.dp) { onMenu(i) }
                    }
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = T.edge, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(1f)) { InputBox(cari, "Cari aplikasi…", { cari = it }, Modifier.fillMaxWidth()) }
                    Spacer(Modifier.width(8.dp))
                    PillBtn(if (tampilKatalog) "Tutup" else "Semua aplikasi (${katalog.size})", !tampilKatalog) { tampilKatalog = !tampilKatalog }
                }
            }
            if (tampilKatalog || q.isNotBlank()) {
                if (katalog.isEmpty()) item { EmptyNote("Tidak ada aplikasi yang cocok dengan \"$cari\".") }
                grup.forEach { (kat, apps) ->
                    item { SectionCap(kat.uppercase()) }
                    items(apps) { app ->
                        val sudah = app.nama in terhubung
                        GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 20.dp) {
                            Row(
                                Modifier.fillMaxWidth().padding(start = T.cardPad, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(38.dp).clip(CircleShape).background(T.accentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painterResource(app.ikon), app.nama,
                                        colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(app.nama, fontSize = T.body, color = T.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(app.desk, fontSize = T.meta, color = T.text3, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                PillBtn(if (sudah) "Terhubung" else "Hubungkan", !sudah) {
                                    if (!sudah) onConnectApp(app.nama, app.desk, app.ikon)
                                }
                            }
                        }
                    }
                }
                item { EmptyNote("Katalog seperti Muse asli: aplikasi terhubung naik ke atas. Menyambungkan di sini menyimpan koneksi lokal di HP — OAuth penuh mengikuti akun provider kamu.") }
            }
            if (spaces.isNotEmpty()) item { SectionCap("RUANG") }
            items(spaces.withIndex().toList()) { pair ->
                val (i, s) = pair
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 20.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = T.cardPad, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painterResource(R.drawable.ic_ms_group), null,
                            colorFilter = ColorFilter.tint(T.acc1), modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name, fontSize = T.body, color = T.text)
                            Text("status: ${s.status.lowercase()}", fontSize = T.meta, color = T.text3)
                        }
                        IconTap(R.drawable.ic_ms_more_vert, "menu ruang", T.text3, 17.dp) { onSpaceMenu(i) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- CARI

@Composable
fun CariTab(
    query: String,
    chat: List<Msg>,
    goals: List<Goal>,
    lib: List<Artifact>,
    bullets: List<Bullet>,
    onGo: (Dest) -> Unit
) {
    val q = query.trim().lowercase()
    val hasil = remember(q, chat.size, goals.size, lib.size, bullets.size) {
        if (q.isBlank()) emptyList()
        else buildList {
            chat.filter { it.text.lowercase().contains(q) }.take(4).forEach {
                add(Triple(Dest.CHAT, "Obrolan utama", it.text.take(90)))
            }
            goals.filter { it.title.lowercase().contains(q) }.take(4).forEach {
                add(Triple(Dest.SASARAN, "Sasaran", it.title))
            }
            lib.filter { it.title.lowercase().contains(q) || it.body.lowercase().contains(q) }.take(4).forEach {
                add(Triple(Dest.GALERI, "Galeri", it.title))
            }
            bullets.filter { it.text.lowercase().contains(q) }.take(4).forEach {
                add(Triple(Dest.KABAR, "Kabar", it.text.take(90)))
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        PageHead("Cari", if (q.isBlank()) "ketik di panel samping" else "${hasil.size} hasil", R.drawable.ic_ms_search)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (q.isNotBlank() && hasil.isEmpty()) item {
                EmptyNote("Tidak ada yang cocok dengan \"$query\" di obrolan, sasaran, galeri, atau kabar.")
            }
            if (q.isBlank()) item {
                EmptyNote("Buka panel samping lalu ketik di kolom Cari — Muse menaruh pencarian di bagian bawah panel, bukan sebagai tab.")
            }
            items(hasil) { row ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 18.dp) {
                    Pressable(onClick = { onGo(row.first) }, radius = 18.dp, minSize = 48.dp) {
                        Row(Modifier.fillMaxWidth().padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(row.second, fontSize = T.meta, color = T.acc3)
                                Text(
                                    row.third, fontSize = T.body, color = T.text, maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Image(
                                painterResource(R.drawable.ic_ms_chevron_right), null,
                                colorFilter = ColorFilter.tint(T.text3), modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
// ---------------------------------------------------------------- RIWAYAT (Muse: HatchSidePanelContentKey > ConversationHistory)
@Composable
fun RiwayatPane(
    sesi: List<Pair<Int, Long>>, judulAktif: () -> String,
    onPick: (Int) -> String, onNew: () -> Unit, onDelete: (Int) -> Unit, onBack: () -> Unit
) {
    val fmt = java.text.SimpleDateFormat("dd MMM HH:mm", java.util.Locale("id", "ID"))
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTap(R.drawable.ic_ms_arrow_back, "kembali", T.text, 20.dp, onBack)
            Spacer(Modifier.width(6.dp))
            Text("Riwayat obrolan", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
            Spacer(Modifier.weight(1f))
            PillBtn("Obrolan baru", true, R.drawable.ic_ms_add) { onNew() }
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = T.edge, end = T.edge, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)) {
            items(sesi) { (id, at) ->
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = T.cardPad, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Pressable(onClick = { onPick(id) }, radius = 18.dp, minSize = 48.dp, modifier = Modifier.weight(1f)) {
                            Row(Modifier.fillMaxWidth().padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                                Image(painterResource(R.drawable.ic_ms_history), null,
                                    colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(11.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(if (id == sesi.firstOrNull()?.first) judulAktif().ifBlank { "Obrolan" } else "Obrolan ${id + 1}",
                                        fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(fmt.format(java.util.Date(at)), fontSize = T.meta, color = T.text3)
                                }
                            }
                        }
                        IconTap(R.drawable.ic_ms_close, "hapus sesi", T.text3, 15.dp) { onDelete(id) }
                    }
                }
            }
        }
    }
}
