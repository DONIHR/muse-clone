package app.dnstoreid.agen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Charcoal = Color(0xFF17171B)
private val Charcoal2 = Color(0xFF202026)

data class Bullet(val prompt: String, val text: String, val at: Long)
data class Idea(val title: String, val body: String)
data class Goal(val title: String, val done: Boolean)
data class Artifact(val icon: Int, val title: String, val body: String, val at: Long)

private val Line = Color(0x1FFFFFFF)
private val Dim = Color(0xFF9A9AA6)
private val Blue = Color(0xFF0A7BEA)
private val BlueSoft = Color(0xFF3BA0FF)

@Composable
private fun SectionTitle(t: String, sub: String? = null) {
    Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 8.dp)) {
        Text(t, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        if (sub != null) Text(sub, fontSize = 9.5.sp, color = Dim, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun FeedTab(
    bullets: List<Bullet>,
    prompt: String,
    onPrompt: (String) -> Unit,
    onGenerate: () -> Unit,
    onDelete: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        SectionTitle("Feed", "ringkasan terjadwal oleh agen, ditulis dengan gaya milikmu")
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Charcoal)
                    .border(1.dp, Line, RoundedCornerShape(14.dp)).padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                var t by remember { mutableStateOf(prompt) }
                androidx.compose.foundation.text.BasicTextField(
                    value = t,
                    onValueChange = { t = it; onPrompt(it) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 10.5.sp, color = Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                if (t.isBlank()) Text("mis. ringkas email penting tiap pagi", fontSize = 10.sp, color = Dim)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Blue, BlueSoft)))
                    .clickable { onGenerate() }.padding(horizontal = 12.dp, vertical = 9.dp)
            ) { Text("Buat", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White) }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            if (bullets.isEmpty()) item {
                Text(
                    "Belum ada ringkasan. Tulis arahan di atas lalu tekan Buat — agen membuka browser,\nmembaca halaman yang kamu tentukan, lalu menulis ringkasannya di sini.",
                    fontSize = 10.sp, color = Dim, modifier = Modifier.padding(14.dp)
                )
            }
            items(bullets.withIndex().toList()) { (i, b) ->
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp)).background(Charcoal)
                        .border(1.dp, Line, RoundedCornerShape(18.dp)).padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(b.prompt.ifBlank { "ringkasan" }, fontSize = 9.sp, color = BlueSoft,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text("hapus", fontSize = 8.5.sp, color = Dim,
                            modifier = Modifier.clickable { onDelete(i) }.padding(4.dp))
                    }
                    Text(b.text, fontSize = 11.sp, lineHeight = 16.sp, color = Color(0xFFE9ECF2),
                        modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
fun IdeasTab(ideas: List<Idea>, onUse: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SectionTitle("Ideas", "kurasi ide oleh agen — pilih satu, agen mengerjakan")
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(ideas) { idea ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp)).background(Charcoal)
                        .border(1.dp, Line, RoundedCornerShape(18.dp))
                        .clickable { onUse(idea.title + ". " + idea.body) }.padding(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(idea.title, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Text(idea.body, fontSize = 10.sp, color = Dim, modifier = Modifier.padding(top = 3.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("kerjakan", fontSize = 9.sp, color = BlueSoft, modifier = Modifier.padding(4.dp))
                }
            }
        }
    }
}

@Composable
fun GoalsTab(goals: List<Goal>, draft: String, onDraft: (String) -> Unit, onAdd: () -> Unit, onToggle: (Int) -> Unit, onDelete: (Int) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SectionTitle("Goals", "target aktif dan selesai, dengan progres")
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Charcoal)
                    .border(1.dp, Line, RoundedCornerShape(14.dp)).padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = draft, onValueChange = onDraft,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 10.5.sp, color = Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                if (draft.isBlank()) Text("target baru…", fontSize = 10.sp, color = Dim)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.clip(RoundedCornerShape(16.dp)).background(Charcoal2)
                    .border(1.dp, Line, RoundedCornerShape(16.dp))
                    .clickable { onAdd() }.padding(horizontal = 12.dp, vertical = 9.dp)
            ) { Text("Tambah", fontSize = 10.sp, color = Color.White) }
        }
        val done = goals.count { it.done }
        Text("$done dari ${goals.size} selesai", fontSize = 9.sp, color = Dim,
            modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 4.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 12.dp)) {
            if (goals.isEmpty()) item {
                Text("Belum ada target.", fontSize = 10.sp, color = Dim, modifier = Modifier.padding(14.dp))
            }
            items(goals.withIndex().toList()) { (i, g) ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp)).background(Charcoal)
                        .border(1.dp, Line, RoundedCornerShape(16.dp)).padding(11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(15.dp).clip(RoundedCornerShape(5.dp))
                            .background(if (g.done) Blue else Color.Transparent)
                            .border(1.dp, if (g.done) Blue else Line, RoundedCornerShape(5.dp))
                            .clickable { onToggle(i) }
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(g.title, fontSize = 11.sp, color = if (g.done) Dim else Color.White,
                        modifier = Modifier.weight(1f))
                    Text("hapus", fontSize = 8.5.sp, color = Dim,
                        modifier = Modifier.clickable { onDelete(i) }.padding(4.dp))
                }
            }
        }
    }
}

@Composable
fun LibraryTab(items: List<Artifact>, onDelete: (Int) -> Unit, onOpen: (Artifact) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SectionTitle("Library", "artefak, media, dan file hasil kerja agen")
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 12.dp)) {
            if (items.isEmpty()) item {
                Text("Belum ada artefak. Hasil agen (halaman, ringkasan, tangkapan layar) muncul di sini.",
                    fontSize = 10.sp, color = Dim, modifier = Modifier.padding(14.dp))
            }
            items(items.withIndex().toList()) { (i, a) ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp)).background(Charcoal)
                        .border(1.dp, Line, RoundedCornerShape(16.dp))
                        .clickable { onOpen(a) }.padding(11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.Image(
                        androidx.compose.ui.res.painterResource(a.icon), null,
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(BlueSoft),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.title, fontSize = 11.sp, color = Color.White, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text(a.body.take(90), fontSize = 9.sp, color = Dim, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                    }
                    Text("hapus", fontSize = 8.5.sp, color = Dim,
                        modifier = Modifier.clickable { onDelete(i) }.padding(4.dp))
                }
            }
        }
    }
}