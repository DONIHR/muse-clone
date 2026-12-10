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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun Head(title: String, sub: String, icon: Int) {
    Row(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(30.dp).clip(RoundedCornerShape(11.dp)).background(T.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(icon), null,
                colorFilter = ColorFilter.tint(T.cyan), modifier = Modifier.size(15.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, fontSize = T.title, fontWeight = FontWeight.SemiBold, color = T.text)
            Text(sub, fontSize = T.meta, color = T.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InputBox(value: String, hint: String, onChange: (String) -> Unit, modifier: Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(16.dp))
            .background(Color(0x14000000))
            .border(1.dp, T.lineLo, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        BasicTextField(
            value = value, onValueChange = onChange,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )
        if (value.isBlank()) Text(hint, fontSize = T.body, color = T.text3)
    }
}

@Composable
fun FeedTab(
    bullets: List<Bullet>, prompt: String,
    onPrompt: (String) -> Unit, onGenerate: () -> Unit, onDelete: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Head("Feed", "ringkasan terjadwal oleh agen", R.drawable.ic_log)
        Row(Modifier.fillMaxWidth().padding(horizontal = T.edge), verticalAlignment = Alignment.CenterVertically) {
            InputBox(prompt, "mis. ringkas email penting tiap pagi", onPrompt, Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            PillBtn("Buat", true, R.drawable.ic_spark) { onGenerate() }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (bullets.isEmpty()) item {
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Text(
                        "Belum ada ringkasan. Tulis arahan di atas lalu tekan Buat — agen membuka browser, " +
                            "membaca halaman yang kamu tentukan, dan menulis ringkasannya di sini.",
                        fontSize = T.body, color = T.text2, modifier = Modifier.padding(14.dp)
                    )
                }
            }
            items(bullets.withIndex().toList()) { (i, b) ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Column(Modifier.padding(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(T.violet))
                            Spacer(Modifier.width(7.dp))
                            Text(
                                b.prompt.ifBlank { "ringkasan" }, fontSize = T.meta, color = T.cyan,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                            )
                            IconTap(R.drawable.ic_close, "hapus ringkasan", T.text3, 14.dp) { onDelete(i) }
                        }
                        Text(
                            b.text, fontSize = T.body, lineHeight = 18.sp, color = T.text,
                            modifier = Modifier.padding(top = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IdeasTab(ideas: List<Idea>, onUse: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Head("Ideas", "kurasi ide oleh agen — pilih satu untuk dikerjakan", R.drawable.ic_idea)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            items(ideas) { idea ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Pressable(onClick = { onUse(idea.title + ". " + idea.body) }, radius = 22.dp, minSize = 48.dp) {
                        Row(
                            Modifier.fillMaxWidth().padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(idea.title, fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                                Text(idea.body, fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                Modifier.size(28.dp).clip(CircleShape).background(T.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painterResource(R.drawable.ic_cursor), null,
                                    colorFilter = ColorFilter.tint(T.cyan), modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoalsTab(
    goals: List<Goal>, draft: String,
    onDraft: (String) -> Unit, onAdd: () -> Unit, onToggle: (Int) -> Unit, onDelete: (Int) -> Unit
) {
    val done = goals.count { it.done }
    Column(Modifier.fillMaxSize()) {
        Head("Goals", "$done dari ${goals.size} selesai", R.drawable.ic_target)
        Row(Modifier.fillMaxWidth().padding(horizontal = T.edge), verticalAlignment = Alignment.CenterVertically) {
            InputBox(draft, "target baru…", onDraft, Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            PillBtn("Tambah", true, R.drawable.ic_plus) { onAdd() }
        }
        if (goals.isNotEmpty()) {
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
                    .height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0x1AFFFFFF))
            ) {
                Box(
                    Modifier.fillMaxWidth(if (goals.isEmpty()) 0f else done.toFloat() / goals.size)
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
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Text(
                        "Belum ada target. Tambahkan satu di atas.",
                        fontSize = T.body, color = T.text2, modifier = Modifier.padding(14.dp)
                    )
                }
            }
            items(goals.withIndex().toList()) { (i, g) ->
                GlassPanel(
                    Modifier.fillMaxWidth().padding(horizontal = T.edge),
                    glow = if (g.done) T.mint.copy(alpha = 0.3f) else null
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Pressable(onClick = { onToggle(i) }, radius = 14.dp, minSize = 48.dp) {
                            Box(
                                Modifier.size(20.dp).clip(RoundedCornerShape(7.dp))
                                    .background(if (g.done) T.accent else Brush.verticalGradient(listOf(T.glassLo, T.glassLo)))
                                    .border(
                                        1.dp,
                                        if (g.done) Color.Transparent else T.lineHi,
                                        RoundedCornerShape(7.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (g.done) Image(
                                    painterResource(R.drawable.ic_target), null,
                                    colorFilter = ColorFilter.tint(Color(0xFF0B0716)), modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            g.title, fontSize = T.body, color = if (g.done) T.text2 else T.text,
                            modifier = Modifier.weight(1f)
                        )
                        IconTap(R.drawable.ic_close, "hapus target", T.text3, 14.dp) { onDelete(i) }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryTab(items: List<Artifact>, onDelete: (Int) -> Unit, onOpen: (Artifact) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Head("Library", "artefak dan hasil kerja agen", R.drawable.ic_book)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)
        ) {
            if (items.isEmpty()) item {
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Text(
                        "Belum ada artefak. Hasil agen (halaman, ringkasan, tangkapan layar) muncul di sini.",
                        fontSize = T.body, color = T.text2, modifier = Modifier.padding(14.dp)
                    )
                }
            }
            items(items.withIndex().toList()) { (i, a) ->
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = T.edge)) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(30.dp).clip(RoundedCornerShape(11.dp)).background(T.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painterResource(a.icon), null,
                                colorFilter = ColorFilter.tint(T.cyan), modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                a.title, fontSize = T.body, color = T.text, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                a.body.take(80), fontSize = T.meta, color = T.text2, maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconTap(R.drawable.ic_spark, "buka di chat", T.cyan, 15.dp) { onOpen(a) }
                        IconTap(R.drawable.ic_close, "hapus artefak", T.text3, 14.dp) { onDelete(i) }
                    }
                }
            }
        }
    }
}
