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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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

/**
 * Layar-layar lanjutan yang meniru komponen Muse (lihat MUSE-FITUR.md):
 * Sasaran+Galeri satu layar dua sub-tab (ARTIFACTS_TAB_INDEX), detail sasaran +
 * sub-sasaran (GoalSubgoalRow), sasaran selesai per bulan (CompletedGoalsMonthHeader),
 * detail artefak (ArtifactsDetailScreen), izin agen (ActivePermissionsScreen),
 * riwayat izin (AgentPermissionHistoryDetailsSheet), konektor (ConnectionsAdd /
 * Permission / Share / RemoveDialog / Activity), menu ruang (PeerSpaceMenuSheet),
 * tampilan aplikasi (AppAppearanceModeSection).
 */

// --------------------------------------------------------------- komponen bersama

@Composable
fun SubTabs(labels: List<String>, index: Int, onPick: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = T.edge)
            .clip(RoundedCornerShape(20.dp))
            .background(Pal.chipFill.value)
            .border(1.dp, T.hairlineSoft, RoundedCornerShape(20.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { i, s ->
            val on = i == index
            Pressable(onClick = { onPick(i) }, radius = 16.dp, minSize = 44.dp, modifier = Modifier.weight(1f)) {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (on) T.accent else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        s, fontSize = T.label, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (on) T.onAcc else T.text2
                    )
                }
            }
        }
    }
}

@Composable
fun RowAction(icon: Int, label: String, tint: Color = T.text, danger: Boolean = false, onClick: () -> Unit) {
    Pressable(onClick = onClick, radius = 16.dp, minSize = 48.dp) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painterResource(icon), label,
                colorFilter = ColorFilter.tint(if (danger) T.err else tint), modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(14.dp))
            Text(
                label, fontSize = T.body, color = if (danger) T.err else T.text,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SheetList(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    GlassModal(title, onDismiss) {
        Column(Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
fun SectionCap(text: String) {
    Text(
        text, fontSize = T.meta, color = T.text3, letterSpacing = 1.4.sp,
        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, top = 10.dp, bottom = 4.dp)
    )
}

// --------------------------------------------------------------- SASARAN: daftar & detail

@Composable
fun GoalsPane(
    goals: List<Goal>,
    onAdd: (String) -> Unit,
    onToggle: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onRename: (Int, String) -> Unit,
    onOpen: (Int) -> Unit,
    onCompleted: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var menuFor by remember { mutableStateOf<Int?>(null) }
    var renameFor by remember { mutableStateOf<Int?>(null) }
    var deleteFor by remember { mutableStateOf<Int?>(null) }
    val aktif = goals.withIndex().filter { !it.value.done }
    val selesai = goals.withIndex().filter { it.value.done }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = T.edge), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Pal.chipFill.value)
                    .border(1.dp, T.hairlineSoft, RoundedCornerShape(16.dp))
                    .padding(horizontal = 13.dp, vertical = 14.dp)
            ) {
                if (draft.isBlank()) Text("sasaran baru…", fontSize = T.body, color = T.text3)
                BasicTextField(
                    value = draft, onValueChange = { draft = it },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.width(8.dp))
            PillBtn("Tambah", true, R.drawable.ic_ms_add) {
                if (draft.isNotBlank()) {
                    onAdd(draft.trim())
                    draft = ""
                }
            }
        }

        if (goals.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = T.edge, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Pal.hairlineSoft.value)) {
                    Box(
                        Modifier.fillMaxWidth(selesai.size.toFloat() / goals.size)
                            .height(6.dp).clip(RoundedCornerShape(3.dp)).background(T.accent)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text("${selesai.size}/${goals.size}", fontSize = T.meta, color = T.text2)
            }
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (goals.isEmpty()) item {
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Text(
                        "Belum ada sasaran. Tulis di atas lalu Tambah. Semua tersimpan di HP ini.",
                        fontSize = T.body, color = T.text2, modifier = Modifier.padding(T.cardPad)
                    )
                }
            }
            if (aktif.isNotEmpty()) item { SectionCap("SASARAN") }
            items(aktif) { pair ->
                GoalCard(
                    index = pair.index, g = pair.value,
                    onToggle = { onToggle(pair.index) },
                    onOpen = { onOpen(pair.index) },
                    onMenu = { menuFor = pair.index },
                    done = false
                )
            }
            if (selesai.isNotEmpty()) item {
                Row(
                    Modifier.fillMaxWidth().padding(start = T.edge, end = T.edge, top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionCap("SELESAI")
                    Spacer(Modifier.weight(1f))
                    Pressable(onClick = onCompleted, radius = 16.dp, minSize = 44.dp) {
                        Text("lihat semua", fontSize = T.meta, color = T.acc3, modifier = Modifier.padding(8.dp))
                    }
                }
            }
            items(selesai) { pair ->
                GoalCard(
                    index = pair.index, g = pair.value,
                    onToggle = { onToggle(pair.index) },
                    onOpen = { onOpen(pair.index) },
                    onMenu = { menuFor = pair.index },
                    done = true
                )
            }
        }
    }

    menuFor?.let { i ->
        val g = goals[i]
        SheetList("Sasaran", { menuFor = null }) {
            RowAction(R.drawable.ic_ms_edit, "Ubah nama") { menuFor = null; renameFor = i }
            RowAction(R.drawable.ic_ms_check_circle, if (g.done) "Tandai belum selesai" else "Tandai selesai") {
                menuFor = null; onToggle(i)
            }
            RowAction(R.drawable.ic_ms_schedule, "Jadwalkan ulang (cron)") { menuFor = null }
            RowAction(R.drawable.ic_ms_delete, "Hapus sasaran", danger = true) { menuFor = null; deleteFor = i }
        }
    }
    renameFor?.let { i ->
        var text by remember(i) { mutableStateOf(goals[i].title) }
        GlassModal("Ubah nama sasaran", { renameFor = null }) {
            BasicTextField(
                value = text, onValueChange = { text = it },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Pal.chipFill.value).padding(14.dp)
            )
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.End) {
                PillBtn("Batal", false) { renameFor = null }
                Spacer(Modifier.width(8.dp))
                PillBtn("Simpan", true) { if (text.isNotBlank()) onRename(i, text.trim()); renameFor = null }
            }
        }
    }
    deleteFor?.let { i ->
        GlassModal("Hapus sasaran?", { deleteFor = null }) {
            Text(
                "Sasaran \"${goals[i].title}\" akan dihapus permanen. Ini tidak bisa dibatalkan.",
                fontSize = T.body, color = T.text2
            )
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
                PillBtn("Batal", false) { deleteFor = null }
                Spacer(Modifier.width(8.dp))
                PillBtn("Hapus", true, R.drawable.ic_ms_delete) { onDelete(i); deleteFor = null }
            }
        }
    }
}

@Composable
private fun GoalCard(index: Int, g: Goal, done: Boolean, onToggle: () -> Unit, onOpen: () -> Unit, onMenu: () -> Unit) {
    GlassPanel(
        Modifier.fillMaxWidth().padding(horizontal = T.edge),
        radius = 20.dp,
        glow = if (done) T.ok.copy(alpha = 0.22f) else null
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Pressable(onClick = onToggle, radius = 16.dp, minSize = 48.dp) {
                Box(
                    Modifier.size(22.dp).clip(RoundedCornerShape(8.dp))
                        .background(if (done) T.accent else Brush.linearGradient(listOf(T.hairlineSoft, T.hairlineSoft)))
                        .border(1.dp, if (done) Color.Transparent else T.hairline, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) Image(
                        painterResource(R.drawable.ic_ms_check_circle), null,
                        colorFilter = ColorFilter.tint(T.onAcc), modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Pressable(onClick = onOpen, radius = 16.dp, minSize = 48.dp, modifier = Modifier.weight(1f)) {
                Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                    Text(
                        g.title, fontSize = T.body,
                        color = if (done) T.text2 else T.text, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (g.subs.isEmpty()) "ketuk untuk detail" else "${g.subs.count { it.second }} dari ${g.subs.size} sub-sasaran",
                        fontSize = T.meta, color = T.text3, modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            IconTap(R.drawable.ic_ms_more_vert, "menu sasaran", T.text3, 17.dp, onMenu)
        }
    }
}

@Composable
fun GoalDetailPane(
    goal: Goal,
    artifacts: List<Artifact>,
    onBack: () -> Unit,
    onAddSub: (String) -> Unit,
    onToggleSub: (Int) -> Unit,
    onDeleteSub: (Int) -> Unit,
    onOpenArtifact: (Artifact) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTap(R.drawable.ic_ms_arrow_back, "kembali", T.text, 20.dp, onBack)
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(goal.title, fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text, maxLines = 2)
                Text(
                    if (goal.done) "selesai" else "berjalan", fontSize = T.meta,
                    color = if (goal.done) T.ok else T.acc3
                )
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 112.dp)) {
            GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Sub-sasaran", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    if (goal.subs.isEmpty()) {
                        Text(
                            "Belum ada sub-sasaran. Pecah sasaran ini menjadi langkah kecil.",
                            fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    goal.subs.forEachIndexed { i, (title, done) ->
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Pressable(onClick = { onToggleSub(i) }, radius = 12.dp, minSize = 44.dp) {
                                Box(
                                    Modifier.size(18.dp).clip(RoundedCornerShape(6.dp))
                                        .background(if (done) T.accent else Brush.linearGradient(listOf(T.hairlineSoft, T.hairlineSoft)))
                                        .border(1.dp, if (done) Color.Transparent else T.hairline, RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) Image(
                                        painterResource(R.drawable.ic_ms_check), null,
                                        colorFilter = ColorFilter.tint(T.onAcc), modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                title, fontSize = T.body, color = if (done) T.text2 else T.text,
                                modifier = Modifier.weight(1f).padding(vertical = 8.dp)
                            )
                            IconTap(R.drawable.ic_ms_close, "hapus sub-sasaran", T.text3, 14.dp) { onDeleteSub(i) }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Pal.chipFill.value)
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            if (draft.isBlank()) Text("sub-sasaran baru…", fontSize = T.meta, color = T.text3)
                            BasicTextField(
                                value = draft, onValueChange = { draft = it },
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.meta, color = T.text),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        PillBtn("Tambah", true, R.drawable.ic_ms_add) {
                            if (draft.isNotBlank()) { onAddSub(draft.trim()); draft = "" }
                        }
                    }
                }
            }

            Spacer(Modifier.height(T.gap))
            GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                Column(Modifier.padding(T.cardPad)) {
                    Text("Artefak terkait", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                    if (artifacts.isEmpty()) {
                        Text(
                            "Belum ada artefak. Hasil kerja agen tersimpan di Galeri dan bisa dikaitkan ke sasaran.",
                            fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    artifacts.take(5).forEach { a ->
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painterResource(R.drawable.ic_ms_description), null,
                                colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(9.dp))
                            Text(
                                a.title, fontSize = T.meta, color = T.text,
                                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            IconTap(R.drawable.ic_ms_chevron_right, "buka artefak", T.text3, 15.dp) { onOpenArtifact(a) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoalsCompletedPane(goals: List<Goal>, onBack: () -> Unit) {
    val selesai = goals.filter { it.done }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTap(R.drawable.ic_ms_arrow_back, "kembali", T.text, 20.dp, onBack)
            Spacer(Modifier.width(6.dp))
            Text("Sasaran yang selesai", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (selesai.isEmpty()) item {
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Text(
                        "Belum ada sasaran yang selesai.", fontSize = T.body, color = T.text2,
                        modifier = Modifier.padding(T.cardPad)
                    )
                }
            }
            val bulan = selesai.groupBy { bulanDari(it.doneAt) }
            bulan.forEach { (label, list) ->
                item {
                    Text(
                        label, fontSize = T.meta, color = T.text3, letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = T.edge, top = 10.dp)
                    )
                }
                items(list) { g ->
                    GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge), radius = 18.dp) {
                        Row(Modifier.padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painterResource(R.drawable.ic_ms_done_all), null,
                                colorFilter = ColorFilter.tint(T.ok), modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(g.title, fontSize = T.body, color = T.text2, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private fun bulanDari(at: Long): String {
    if (at <= 0L) return "Lebih awal"
    val sdf = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale("id", "ID"))
    return sdf.format(java.util.Date(at))
}

// --------------------------------------------------------------- GALERI: detail artefak

@Composable
fun ArtifactDetailPane(a: Artifact, onBack: () -> Unit, onDelete: () -> Unit, onShare: () -> Unit) {
    var copied by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTap(R.drawable.ic_ms_arrow_back, "kembali", T.text, 20.dp, onBack)
            Spacer(Modifier.width(6.dp))
            Text(
                a.title, fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = T.edge).padding(bottom = 112.dp)
        ) {
            GlassPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(T.cardPad)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(T.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painterResource(R.drawable.ic_ms_description), null,
                                colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "teks · ${a.body.length} karakter", fontSize = T.meta, color = T.text2,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        a.body, fontSize = T.body, lineHeight = 21.sp, color = T.text,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
            Spacer(Modifier.height(T.gap))
            GlassPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    RowAction(R.drawable.ic_ms_content_copy, if (copied) "Tersalin" else "Salin teks") { copied = true }
                    RowAction(R.drawable.ic_ms_share, "Bagikan") { onShare() }
                    RowAction(R.drawable.ic_ms_delete, "Hapus artefak", danger = true) { onDelete() }
                }
            }
        }
    }
}

// --------------------------------------------------------------- IDE: detail & menu

@Composable
fun IdeaDetailSheet(idea: Idea, onClose: () -> Unit, onRun: () -> Unit, onHide: () -> Unit) {
    var masuk by remember { mutableStateOf(true) }
    GlassModal("Ide", onClose) {
        Text(idea.title, fontSize = T.title, fontWeight = FontWeight.SemiBold, color = T.text)
        Text(idea.body, fontSize = T.body, color = T.text2, modifier = Modifier.padding(top = 6.dp))
        Row(
            Modifier.fillMaxWidth().padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sertakan di percakapan", fontSize = T.meta, color = T.text2, modifier = Modifier.weight(1f))
            PillBtn(if (masuk) "ya" else "tidak", masuk) { masuk = !masuk }
        }
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.End) {
            PillBtn("Tidak tertarik", false) { onHide() }
            Spacer(Modifier.width(8.dp))
            PillBtn("Kerjakan", true, R.drawable.ic_ms_play_arrow) { onRun() }
        }
    }
}

@Composable
fun IdeaMenuSheet(onClose: () -> Unit, onMore: () -> Unit, onHide: () -> Unit, onReport: () -> Unit) {
    SheetList("Ide ini", onClose) {
        RowAction(R.drawable.ic_ms_thumb_up, "Lebih seperti ini") { onMore(); onClose() }
        RowAction(R.drawable.ic_ms_block, "Tidak tertarik") { onHide(); onClose() }
        RowAction(R.drawable.ic_ms_flag, "Laporkan", danger = true) { onReport() }
    }
}

@Composable
fun IdeaReportSheet(onClose: () -> Unit, onSend: (String) -> Unit) {
    val alasan = listOf(
        "Tidak relevan dengan saya", "Informasi salah atau menyesatkan",
        "Tidak sopan atau berbahaya", "Melanggar hak orang lain"
    )
    SheetList("Laporkan ide", onClose) {
        alasan.forEach { a -> RowAction(R.drawable.ic_ms_flag, a) { onSend(a) } }
    }
}

// --------------------------------------------------------------- OBROLAN: aksi pesan & sumber

@Composable
fun MessageActionSheet(
    isUser: Boolean, onClose: () -> Unit,
    onCopy: () -> Unit, onReact: (String) -> Unit, onUnsend: () -> Unit, onSources: () -> Unit
) {
    val reaksi = listOf(
        R.drawable.ic_ms_favorite to "Suka",
        R.drawable.ic_ms_thumb_up to "Setuju",
        R.drawable.ic_ms_star to "Luar biasa",
        R.drawable.ic_ms_check to "Siap"
    )
    SheetList("Pesan", onClose) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            reaksi.forEach { (ikon, label) ->
                Pressable(onClick = { onReact(label) }, radius = 20.dp, minSize = 44.dp) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(Pal.hairlineSoft.value)
                            .border(1.dp, T.hairline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painterResource(ikon), label,
                            colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        RowAction(R.drawable.ic_ms_content_copy, "Salin pesan") { onCopy(); onClose() }
        if (!isUser) RowAction(R.drawable.ic_ms_description, "Lihat sumber & langkah") { onSources(); onClose() }
        if (isUser) RowAction(R.drawable.ic_ms_delete, "Batalkan kirim", danger = true) { onUnsend(); onClose() }
    }
}

@Composable
fun SourcesSheet(url: String, acts: List<Act>, onClose: () -> Unit) {
    SheetList("Sumber & langkah", onClose) {
        if (url.isNotBlank()) {
            Text("Halaman", fontSize = T.meta, color = T.text3)
            Text(
                url, fontSize = T.meta, color = T.acc3, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        if (acts.isEmpty()) Text("Belum ada langkah tercatat.", fontSize = T.body, color = T.text2)
        acts.takeLast(8).reversed().forEach { a ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(a.icon), null,
                    colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(a.text, fontSize = T.meta, color = T.text2, modifier = Modifier.weight(1f))
            }
        }
    }
}

// --------------------------------------------------------------- AGEN: izin aktif, riwayat, tugas

val IZIN_DOMAIN = listOf(
    "Browser" to "buka halaman, klik, isi formulir",
    "Konektor" to "baca/kirim lewat koneksi",
    "Checkout" to "isi data pembayaran (butuh izin tiap kali)",
    "Kalender" to "baca & buat jadwal",
    "Kontak" to "baca kontak untuk mengisi data"
)

@Composable
fun PermissionsPane(
    modes: Map<String, String>,
    history: List<Triple<String, String, Long>>,
    task: String,
    approvalOn: Boolean,
    onMode: (String, String) -> Unit,
    onApproval: (Boolean) -> Unit,
    onHistory: () -> Unit,
    onTask: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTap(R.drawable.ic_ms_arrow_back, "kembali", T.text, 20.dp, onBack)
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text("Izin agen", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
                Text("apa yang boleh dilakukan agen", fontSize = T.meta, color = T.text2)
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = T.edge).padding(bottom = 112.dp)
        ) {
            GlassPanel(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Minta izin sebelum bertindak", fontSize = T.body, color = T.text)
                        Text(
                            "kalau mati, agen langsung jalan tanpa kartu izin",
                            fontSize = T.meta, color = T.text2
                        )
                    }
                    PillBtn(if (approvalOn) "aktif" else "mati", approvalOn) { onApproval(!approvalOn) }
                }
            }

            SectionCap("IZIN PER DOMAIN")
            IZIN_DOMAIN.forEach { (domain, ket) ->
                val mode = modes[domain] ?: "Tanya"
                GlassPanel(Modifier.fillMaxWidth().padding(bottom = T.gap)) {
                    Column(Modifier.padding(T.cardPad)) {
                        Text(domain, fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                        Text(ket, fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 2.dp))
                        Row(
                            Modifier.fillMaxWidth().padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Tanya", "Izinkan", "Selalu").forEach { m ->
                                val on = m == mode
                                Pressable(
                                    onClick = { onMode(domain, m) },
                                    radius = 14.dp, minSize = 44.dp, modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                            .background(if (on) T.accentSoft else Brush.linearGradient(listOf(T.hairlineSoft, T.hairlineSoft)))
                                            .border(1.dp, if (on) T.acc3.copy(alpha = 0.6f) else T.hairlineSoft, RoundedCornerShape(14.dp))
                                            .padding(vertical = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            m, fontSize = T.meta, color = if (on) T.text else T.text2,
                                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            GlassPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    RowAction(R.drawable.ic_ms_history, "Riwayat izin (${history.size})") { onHistory() }
                    RowAction(R.drawable.ic_ms_smart_toy, "Tugas yang sedang berjalan") { onTask() }
                }
            }
        }
    }
}

@Composable
fun PermHistorySheet(history: List<Triple<String, String, Long>>, onClose: () -> Unit) {
    SheetList("Riwayat izin", onClose) {
        if (history.isEmpty()) Text("Belum ada keputusan izin.", fontSize = T.body, color = T.text2)
        history.takeLast(20).reversed().forEach { (label, keputusan, at) ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(
                        if (keputusan == "Disetujui") R.drawable.ic_ms_check_circle else R.drawable.ic_ms_block
                    ), null,
                    colorFilter = ColorFilter.tint(if (keputusan == "Disetujui") T.ok else T.err),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(label, fontSize = T.body, color = T.text, maxLines = 2)
                    Text(
                        "$keputusan · ${jamDari(at)}", fontSize = T.meta, color = T.text3
                    )
                }
            }
        }
    }
}

@Composable
fun TaskSheet(task: String, acts: List<Act>, onClose: () -> Unit) {
    SheetList("Tugas agen", onClose) {
        Text(
            task.ifBlank { "tidak ada tugas yang berjalan" },
            fontSize = T.body, color = T.text, modifier = Modifier.padding(bottom = 8.dp)
        )
        SectionCap("LANGKAH TERAKHIR")
        if (acts.isEmpty()) Text("belum ada langkah", fontSize = T.meta, color = T.text2)
        acts.takeLast(6).reversed().forEach { a ->
            Text("• ${a.text}", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(vertical = 3.dp))
        }
    }
}

private fun jamDari(at: Long): String =
    java.text.SimpleDateFormat("HH:mm", java.util.Locale("id", "ID")).format(java.util.Date(at))

// --------------------------------------------------------------- KONEKTOR: tambah, izin, bagikan, aktivitas

@Composable
fun ConnAddSheet(onClose: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }
    var perm by remember { mutableStateOf("Tanya") }
    GlassModal("Tambah koneksi", onClose) {
        Text(
            "Di Muse koneksi dibuat lewat akun pr.social. Di sini koneksi disimpan lokal di HP.",
            fontSize = T.meta, color = T.text2, modifier = Modifier.padding(bottom = 10.dp)
        )
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Pal.chipFill.value).padding(13.dp)
        ) {
            if (name.isBlank()) Text("nama", fontSize = T.body, color = T.text3)
            BasicTextField(
                value = name, onValueChange = { name = it },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Pal.chipFill.value).padding(13.dp)
        ) {
            if (handle.isBlank()) Text("@nama-pengguna", fontSize = T.body, color = T.text3)
            BasicTextField(
                value = handle, onValueChange = { handle = it },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
                modifier = Modifier.fillMaxWidth()
            )
        }
        SectionCap("IZIN SAAT MENAMBAH")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Tanya", "Izinkan", "Selalu").forEach { m ->
                val on = m == perm
                Pressable(onClick = { perm = m }, radius = 14.dp, minSize = 44.dp, modifier = Modifier.weight(1f)) {
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (on) T.accentSoft else Brush.linearGradient(listOf(T.hairlineSoft, T.hairlineSoft)))
                            .border(1.dp, if (on) T.acc3.copy(alpha = 0.6f) else T.hairlineSoft, RoundedCornerShape(14.dp))
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(m, fontSize = T.meta, color = if (on) T.text else T.text2) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
            PillBtn("Batal", false) { onClose() }
            Spacer(Modifier.width(8.dp))
            PillBtn("Simpan", true, R.drawable.ic_ms_person_add) {
                if (name.isNotBlank()) onAdd(name.trim(), handle.trim(), perm)
            }
        }
    }
}

@Composable
fun ConnMenuSheet(
    c: Connection, onClose: () -> Unit,
    onToggle: () -> Unit, onPerm: () -> Unit, onShare: () -> Unit, onRemove: () -> Unit
) {
    SheetList(c.name, onClose) {
        RowAction(
            R.drawable.ic_ms_link,
            if (c.connected) "Putuskan sambungan" else "Sambungkan"
        ) { onToggle(); onClose() }
        RowAction(R.drawable.ic_ms_verified_user, "Izin: ${c.perm}") { onPerm(); onClose() }
        RowAction(R.drawable.ic_ms_share, "Bagikan sesuatu") { onShare(); onClose() }
        RowAction(R.drawable.ic_ms_delete, "Hapus koneksi", danger = true) { onRemove() }
    }
}

@Composable
fun ConnPermSheet(c: Connection, onClose: () -> Unit, onPick: (String) -> Unit) {
    SheetList("Izin untuk ${c.name}", onClose) {
        Text(
            "Muse menyimpan izin per koneksi: apa yang boleh agen lihat dan bagikan.",
            fontSize = T.meta, color = T.text2, modifier = Modifier.padding(bottom = 6.dp)
        )
        listOf("Tanya", "Izinkan", "Selalu").forEach { m ->
            RowAction(
                if (m == c.perm) R.drawable.ic_ms_check_circle else R.drawable.ic_ms_verified_user, m
            ) { onPick(m); onClose() }
        }
    }
}

@Composable
fun ConnShareSheet(c: Connection, link: String, onClose: () -> Unit, onCopy: () -> Unit) {
    SheetList("Bagikan ke ${c.name}", onClose) {
        Text("Tautan undangan", fontSize = T.meta, color = T.text3)
        Text(
            link, fontSize = T.meta, color = T.acc3, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        RowAction(R.drawable.ic_ms_content_copy, "Salin tautan") { onCopy() }
        RowAction(R.drawable.ic_ms_share, "Kirim lewat aplikasi lain") { onCopy() }
    }
}

@Composable
fun ConnActivitySheet(activity: List<Pair<String, Long>>, onClose: () -> Unit) {
    SheetList("Aktivitas koneksi", onClose) {
        if (activity.isEmpty()) Text("Belum ada aktivitas.", fontSize = T.body, color = T.text2)
        activity.takeLast(20).reversed().forEach { (text, at) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(T.acc1))
                Spacer(Modifier.width(10.dp))
                Text(text, fontSize = T.meta, color = T.text2, modifier = Modifier.weight(1f))
                Text(jamDari(at), fontSize = T.meta, color = T.text3)
            }
        }
    }
}

// --------------------------------------------------------------- RUANG: menu

@Composable
fun SpaceMenuSheet(
    s: Space, onClose: () -> Unit,
    onRename: () -> Unit, onShare: () -> Unit, onLeave: () -> Unit
) {
    SheetList(s.name, onClose) {
        Text(
            "status: ${s.status.lowercase()}", fontSize = T.meta, color = T.text3,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        RowAction(R.drawable.ic_ms_edit, "Ubah nama") { onRename(); onClose() }
        RowAction(R.drawable.ic_ms_share, "Bagikan tautan ruang") { onShare(); onClose() }
        RowAction(R.drawable.ic_ms_group_add, "Kelola kolaborator") { onClose() }
        RowAction(R.drawable.ic_ms_delete, "Keluar dari ruang", danger = true) { onLeave() }
    }
}

// --------------------------------------------------------------- TAMPILAN APLIKASI

@Composable
fun AppearanceSection(
    mode: Int,
    theme: Int,
    onMode: (Int) -> Unit,
    onTheme: (Int) -> Unit
) {
    val modes = listOf("Sistem", "Terang", "Gelap")
    val themes = listOf("Violet", "Biru", "Mint")
    GlassPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(T.cardPad)) {
            Text("Tampilan", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
            Text(
                "Mode warna dan tema obrolan (di Muse: AppAppearanceModeSection + ChatThemeSection).",
                fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                modes.forEachIndexed { i, m ->
                    val on = i == mode
                    Pressable(onClick = { onMode(i) }, radius = 14.dp, minSize = 44.dp, modifier = Modifier.weight(1f)) {
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(if (on) T.accentSoft else Brush.linearGradient(listOf(T.hairlineSoft, T.hairlineSoft)))
                                .border(1.dp, if (on) T.acc3.copy(alpha = 0.6f) else T.hairlineSoft, RoundedCornerShape(14.dp))
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painterResource(
                                        when (i) {
                                            0 -> R.drawable.ic_ms_contrast
                                            1 -> R.drawable.ic_ms_light_mode
                                            else -> R.drawable.ic_ms_dark_mode
                                        }
                                    ), null,
                                    colorFilter = ColorFilter.tint(if (on) T.text else T.text2),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(m, fontSize = T.meta, color = if (on) T.text else T.text2)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Tema obrolan", fontSize = T.meta, color = T.text2)
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                themes.forEachIndexed { i, t ->
                    val on = i == theme
                    Pressable(onClick = { onTheme(i) }, radius = 14.dp, minSize = 44.dp, modifier = Modifier.weight(1f)) {
                        Box(
                            Modifier.fillMaxWidth().height(38.dp).clip(RoundedCornerShape(14.dp))
                                .background(
                                    when (i) {
                                        0 -> Brush.linearGradient(listOf(T.acc1, T.acc2))
                                        1 -> Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB)))
                                        else -> Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF10B981)))
                                    }
                                )
                                .border(2.dp, if (on) Color(0xFFFFFFFF) else Color.Transparent, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Image(
                                painterResource(R.drawable.ic_ms_check), null,
                                colorFilter = ColorFilter.tint(Color(0xFF0A0A16)), modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun bubbleBrush(theme: Int): Brush = when (theme) {
    1 -> Brush.horizontalGradient(listOf(Color(0xFF0A7BEA), Color(0xFF0A5BC7)))
    2 -> Brush.horizontalGradient(listOf(Color(0xFF34D399), Color(0xFF0E9F6E)))
    else -> Brush.horizontalGradient(listOf(Color(0xFF0A7BEA), Color(0xFF0A5BC7)))
}