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
            .background(Color(0x14FFFFFF))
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
fun IdeTab(ideas: List<Idea>, onUse: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageHead("Ide", "pilih satu untuk dikerjakan agen", R.drawable.ic_ms_lightbulb)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            items(ideas) { idea ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 22.dp) {
                    Pressable(onClick = { onUse(idea.title + ". " + idea.body) }, radius = 22.dp, minSize = 48.dp) {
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
                            Spacer(Modifier.width(10.dp))
                            Image(
                                painterResource(R.drawable.ic_ms_chevron_right), null,
                                colorFilter = ColorFilter.tint(T.text3), modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- SASARAN (goals)

@Composable
fun SasaranTab(
    goals: List<Goal>,
    onAdd: (String) -> Unit,
    onToggle: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val aktif = goals.withIndex().filter { !it.value.done }
    val selesai = goals.withIndex().filter { it.value.done }

    Column(Modifier.fillMaxSize()) {
        PageHead("Sasaran", "${selesai.size} dari ${goals.size} selesai", R.drawable.ic_ms_track_changes)
        Row(Modifier.fillMaxWidth().padding(horizontal = T.edge), verticalAlignment = Alignment.CenterVertically) {
            InputBox(draft, "sasaran baru…", { draft = it }, Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            PillBtn("Tambah", true, R.drawable.ic_ms_add) {
                if (draft.isNotBlank()) {
                    onAdd(draft.trim())
                    draft = ""
                }
            }
        }
        if (goals.isNotEmpty()) {
            Box(
                Modifier.fillMaxWidth().padding(horizontal = T.edge, vertical = 12.dp)
                    .height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0x1FFFFFFF))
            ) {
                Box(
                    Modifier.fillMaxWidth(selesai.size.toFloat() / goals.size)
                        .height(6.dp).clip(RoundedCornerShape(3.dp)).background(T.accent)
                )
            }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (goals.isEmpty()) item {
                EmptyNote("Belum ada sasaran. Tambahkan satu di atas — sama seperti tab Sasaran di Muse, sasaran bisa dicentang dan dihapus.")
            }
            if (aktif.isNotEmpty()) item {
                Text(
                    "SASARAN", fontSize = T.meta, color = T.text3, letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(start = T.edge, top = 4.dp, bottom = 2.dp)
                )
            }
            items(aktif) { pair ->
                GoalRow(pair.index, pair.value, onToggle = { onToggle(pair.index) }, onDelete = { onDelete(pair.index) })
            }
            if (selesai.isNotEmpty()) item {
                Text(
                    "SELESAI", fontSize = T.meta, color = T.text3, letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(start = T.edge, top = 10.dp, bottom = 2.dp)
                )
            }
            items(selesai) { pair ->
                GoalRow(pair.index, pair.value, onToggle = { onToggle(pair.index) }, onDelete = { onDelete(pair.index) })
            }
        }
    }
}

@Composable
private fun GoalRow(index: Int, g: Goal, onToggle: () -> Unit, onDelete: () -> Unit) {
    GlassPanel(
        Modifier.fillMaxWidth().padding(horizontal = T.edge),
        radius = 20.dp,
        glow = if (g.done) T.ok.copy(alpha = 0.25f) else null
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Pressable(onClick = onToggle, radius = 16.dp, minSize = 48.dp) {
                Box(
                    Modifier.size(22.dp).clip(RoundedCornerShape(8.dp))
                        .background(if (g.done) T.accent else Brush.linearGradient(listOf(T.hairlineSoft, T.hairlineSoft)))
                        .border(1.dp, if (g.done) Color.Transparent else T.hairline, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (g.done) Image(
                        painterResource(R.drawable.ic_ms_check_circle), null,
                        colorFilter = ColorFilter.tint(T.onAcc), modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                g.title, fontSize = T.body, color = if (g.done) T.text2 else T.text,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp)
            )
            IconTap(R.drawable.ic_ms_close, "hapus sasaran", T.text3, 15.dp, onDelete)
        }
    }
}

// ---------------------------------------------------------------- GALERI (artifacts)

@Composable
fun GaleriTab(items: List<Artifact>, onDelete: (Int) -> Unit, onOpen: (Artifact) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageHead("Galeri", "artefak dan hasil kerja agen", R.drawable.ic_ms_photo_library)
        LazyVerticalGrid(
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
                            IconTap(R.drawable.ic_ms_chevron_right, "buka di obrolan", T.acc3, 16.dp) { onOpen(a) }
                            Spacer(Modifier.weight(1f))
                            IconTap(R.drawable.ic_ms_close, "hapus artefak", T.text3, 14.dp) { onDelete(i) }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- KONEKTOR

@Composable
fun KonektorTab(
    conns: List<Connection>, spaces: List<Space>,
    onToggle: (Int) -> Unit, onAdd: (String, String) -> Unit, onDelete: (Int) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        PageHead("Konektor", "orang & ruang yang tersambung", R.drawable.ic_ms_hub)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = T.edge), verticalAlignment = Alignment.CenterVertically) {
                    PillBtn(if (showAdd) "Tutup" else "Tambah koneksi", !showAdd, R.drawable.ic_ms_add) {
                        showAdd = !showAdd
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("Koneksi Muse memakai akun pr.social; di sini disimpan lokal", fontSize = T.meta, color = T.text3)
                }
            }
            if (showAdd) item {
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Column(Modifier.padding(T.cardPad)) {
                        InputBox(name, "nama", { name = it }, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        InputBox(handle, "@nama-pengguna", { handle = it }, Modifier.fillMaxWidth())
                        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.End) {
                            PillBtn("Simpan", true, R.drawable.ic_ms_check_circle) {
                                if (name.isNotBlank()) {
                                    onAdd(name.trim(), handle.trim())
                                    name = ""
                                    handle = ""
                                    showAdd = false
                                }
                            }
                        }
                    }
                }
            }
            if (conns.isEmpty()) item {
                EmptyNote("Belum ada koneksi. Tambahkan orang yang ingin kamu hubungkan — di Muse ini memakai akun pr.social, di sini data disimpan di HP.")
            }
            items(conns.withIndex().toList()) { pair ->
                val (i, c) = pair
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 20.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = T.cardPad, end = 4.dp, top = 8.dp, bottom = 8.dp),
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
                                c.handle.ifBlank { "belum ada nama pengguna" }, fontSize = T.meta,
                                color = T.text2, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        PillBtn(if (c.connected) "Tersambung" else "Sambungkan", !c.connected) { onToggle(i) }
                        IconTap(R.drawable.ic_ms_close, "hapus koneksi", T.text3, 14.dp) { onDelete(i) }
                    }
                }
            }
            if (spaces.isNotEmpty()) item {
                Text(
                    "RUANG", fontSize = T.meta, color = T.text3, letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(start = T.edge, top = 10.dp)
                )
            }
            items(spaces) { s ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 20.dp) {
                    Row(Modifier.padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(R.drawable.ic_ms_group_add), null,
                            colorFilter = ColorFilter.tint(T.acc1), modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(s.name, fontSize = T.body, color = T.text, modifier = Modifier.weight(1f))
                        Text("ruang", fontSize = T.meta, color = T.text3)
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