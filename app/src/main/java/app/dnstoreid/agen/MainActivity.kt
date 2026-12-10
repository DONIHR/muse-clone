package app.dnstoreid.agen

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.RecognizerIntent
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class Msg(val role: String, val text: String)
data class Act(val icon: Int, val text: String)
data class Idea(val title: String, val body: String)
data class Goal(val title: String, val done: Boolean)
data class Bullet(val prompt: String, val text: String, val at: Long)
data class Artifact(val icon: Int, val title: String, val body: String, val at: Long)

private val IDEAS = listOf(
    Idea("Cek harga & bandingkan", "Buka satu toko, catat harga produk, bandingkan dengan toko lain."),
    Idea("Kerjakan tugas like/follow", "Buka pr.social, masuk, lalu kerjakan tugas yang tersedia."),
    Idea("Isi formulir pendaftaran", "Buka halaman formulir, isi kolomnya, lalu kirim."),
    Idea("Rangkum berita", "Buka portal berita, ambil 5 judul teratas, rangkum 3 kalimat."),
    Idea("Cari akun & follow", "Buka instagram.com, cari akun yang kamu sebut, klik follow."),
    Idea("Pantau halaman", "Buka halaman tertentu dan laporkan apakah teksnya berubah.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = getSharedPreferences("agen", 0)
        intent?.let { i ->
            val e = p.edit()
            i.getStringExtra("base")?.let { e.putString("base", it) }
            i.getStringExtra("key")?.let { e.putString("key", it) }
            i.getStringExtra("model")?.let { e.putString("model", it) }
            e.apply()
        }
        val autoRun = intent?.getStringExtra("run")
        setContent { Shell(autoRun) }
    }
}

@Composable
fun Shell(autoRun: String? = null) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = T.violet, secondary = T.cyan, background = T.ink, surface = T.bgMid,
            onPrimary = Color(0xFF0B0716), onBackground = T.text, onSurface = T.text
        )
    ) { Home(autoRun) }
}

@Composable
private fun Home(autoRun: String? = null) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("agen", 0) }

    var screen by remember { mutableStateOf(0) }   // 0 isi tab, 1 setelan, 2 browser
    var tab by remember { mutableStateOf(0) }
    var base by remember { mutableStateOf(prefs.getString("base", "").orEmpty()) }
    var key by remember { mutableStateOf(prefs.getString("key", "").orEmpty()) }
    var model by remember { mutableStateOf(prefs.getString("model", "").orEmpty()) }
    var models by remember { mutableStateOf(listOf<String>()) }
    var status by remember { mutableStateOf("") }
    var banner by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var human by remember { mutableStateOf(false) }
    var thumb by remember { mutableStateOf<Bitmap?>(null) }
    var input by remember { mutableStateOf("") }
    var feedPrompt by remember { mutableStateOf(prefs.getString("feedPrompt", "").orEmpty()) }

    val chat = remember { mutableStateListOf<Msg>() }
    val acts = remember { mutableStateListOf<Act>() }
    val bullets = remember { mutableStateListOf<Bullet>() }
    val goals = remember { mutableStateListOf<Goal>() }
    val lib = remember { mutableStateListOf<Artifact>() }

    val agent = remember { Agent() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var job by remember { mutableStateOf<Job?>(null) }

    fun persist() {
        val b = JSONArray(); bullets.forEach { b.put(JSONObject().put("p", it.prompt).put("t", it.text).put("a", it.at)) }
        val g = JSONArray(); goals.forEach { g.put(JSONObject().put("t", it.title).put("d", it.done)) }
        val l = JSONArray(); lib.forEach { l.put(JSONObject().put("i", it.icon).put("t", it.title).put("b", it.body).put("a", it.at)) }
        prefs.edit().putString("bullets", b.toString()).putString("goals", g.toString())
            .putString("lib", l.toString()).putString("feedPrompt", feedPrompt).apply()
    }

    fun save() {
        prefs.edit().putString("base", base).putString("key", key)
            .putString("model", model).putBoolean("approval", agent.approvalRequired).apply()
    }

    suspend fun refreshModels() {
        if (base.isBlank() || key.isBlank()) {
            banner = "isi base URL + API key dulu"
            return
        }
        banner = "memuat daftar model…"
        runCatching { Api.models(base.trim(), key.trim()) }
            .onSuccess {
                models = it
                if (model.isBlank() || model !in it) model = it.firstOrNull().orEmpty()
                save()
                banner = "${it.size} model ditemukan"
            }
            .onFailure { banner = "gagal: ${it.message}" }
    }

    fun loadModels() {
        scope.launch { refreshModels() }
    }

    fun stop() {
        job?.cancel()
        job = null
        agent.decide(false)
        agent.closeDanglingCalls()
        busy = false
        banner = "tugas dihentikan"
        acts.add(Act(R.drawable.ic_close, "tugas dihentikan"))
    }

    fun run(instruction: String, toFeed: Boolean) {
        if (instruction.isBlank() || busy) return
        if (model.isBlank()) {
            banner = "pilih model dulu"
            screen = 1
            return
        }
        busy = true
        banner = "agen bekerja…"
        job = scope.launch {
            try {
                val reply = agent.step(base.trim(), key.trim(), model) { ev ->
                    banner = ev
                    val icon = when {
                        ev.contains("membuka") -> R.drawable.ic_globe
                        ev.startsWith("click") -> R.drawable.ic_cursor
                        ev.startsWith("type_text") -> R.drawable.ic_keyboard
                        else -> R.drawable.ic_spark
                    }
                    acts.add(Act(icon, ev))
                    scope.launch { thumb = agent.capture() }
                }
                if (reply.isNotBlank()) {
                    if (toFeed) {
                        bullets.add(0, Bullet(feedPrompt.ifBlank { instruction.take(40) }, reply, System.currentTimeMillis()))
                        tab = 1
                        banner = "ringkasan baru masuk Feed"
                    } else {
                        chat.add(Msg("assistant", reply))
                        lib.add(
                            0,
                            Artifact(
                                R.drawable.ic_book,
                                reply.lineSequence().firstOrNull()?.take(46)?.ifBlank { "hasil agen" } ?: "hasil agen",
                                reply, System.currentTimeMillis()
                            )
                        )
                    }
                    persist()
                }
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    chat.add(Msg("error", e.javaClass.simpleName + ": " + (e.message ?: "tanpa pesan")))
                    banner = "galat: " + e.javaClass.simpleName
                }
            } finally {
                busy = false
            }
        }
    }

    fun send(text: String) {
        if (text.isBlank() || busy) return
        chat.add(Msg("user", text))
        agent.pushUser(text)
        run(text, false)
    }

    val recognizer = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val said = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!said.isNullOrBlank()) input = said
    }

    LaunchedEffect(Unit) {
        runCatching {
            val b = JSONArray(prefs.getString("bullets", "[]"))
            for (i in 0 until b.length()) {
                val o = b.getJSONObject(i)
                bullets.add(Bullet(o.optString("p"), o.optString("t"), o.optLong("a")))
            }
        }
        runCatching {
            val g = JSONArray(prefs.getString("goals", "[]"))
            for (i in 0 until g.length()) {
                val o = g.getJSONObject(i)
                goals.add(Goal(o.optString("t"), o.optBoolean("d")))
            }
        }
        runCatching {
            val l = JSONArray(prefs.getString("lib", "[]"))
            for (i in 0 until l.length()) {
                val o = l.getJSONObject(i)
                lib.add(Artifact(o.optInt("i"), o.optString("t"), o.optString("b"), o.optLong("a")))
            }
        }
        if (base.isNotBlank() && key.isNotBlank()) loadModels()
    }

    var autoDone by remember { mutableStateOf(false) }
    LaunchedEffect(autoRun, model, base, key) {
        if (!autoDone && !autoRun.isNullOrBlank() && model.isNotBlank() && base.isNotBlank() && key.isNotBlank()) {
            autoDone = true
            send(autoRun)
        }
    }

    LaunchedEffect(chat.size, acts.size) {
        delay(420)
        runCatching {
            val total = listState.layoutInfo.totalItemsCount
            if (total > 0) listState.animateScrollToItem(total - 1)
        }
    }

    // banner melayang sembuh sendiri
    LaunchedEffect(banner) {
        if (banner != null) {
            delay(if (busy) 2400 else 4000)
            if (!busy && banner != null && banner != "agen bekerja…") banner = null
        }
    }

    val activity = ctx as? android.app.Activity
    LaunchedEffect(screen, agent.lastUrl) {
        if (screen == 2 && activity != null) {
            while (true) {
                delay(1500)
                val b = agent.captureWindow(activity)
                if (b != null) thumb = b
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { c -> WebView(c).apply { setBackgroundColor(0xFF05040C.toInt()); agent.attach(this) } },
            modifier = Modifier.fillMaxSize()
        )

        if (screen != 2) Box(Modifier.fillMaxSize().background(T.ink)) {
            AmbientBackground()
            Column(Modifier.fillMaxSize().imePadding()) {

                Header(
                    model = model,
                    human = human,
                    busy = busy,
                    onModel = { screen = 1 }
                )

                    AnimatedVisibility(
                        visible = banner != null,
                        enter = slideInVertically { -it / 2 } + fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        if (banner != null) Box(Modifier.padding(top = 4.dp)) {
                            FloatingBanner(
                                banner.orEmpty(),
                                accent = when {
                                    banner!!.startsWith("galat") || banner!!.startsWith("gagal") -> T.danger
                                    banner!!.contains("dihentikan") -> T.amber
                                    busy -> T.cyan
                                    else -> T.mint
                                }
                            ) { banner = null }
                        }
                    }

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        screen == 1 -> SettingsScreen(
                            base, key, model, models, banner ?: "", agent.approvalRequired,
                            onBase = { base = it }, onKey = { key = it },
                            onModel = { model = it; save() }, onLoad = { loadModels() },
                            onApproval = { agent.approvalRequired = it; save() },
                            onBack = { screen = 0; save() },
                            onReset = { agent.reset(); chat.clear(); acts.clear(); banner = "percakapan baru" }
                        )
                        tab == 0 -> ChatTab(
                            chat, acts, thumb, human, agent.pendingAction, agent.lastUrl, agent.lastTitle,
                            listState, busy,
                            onOpenBrowser = { screen = 2 },
                            onTakeOver = { screen = 2; human = true; agent.human.set(true) },
                            onUse = { input = it; tab = 0 },
                            onApprove = { agent.decide(true) },
                            onReject = { agent.decide(false) }
                        )
                        tab == 1 -> FeedTab(
                            bullets, feedPrompt,
                            onPrompt = { feedPrompt = it; prefs.edit().putString("feedPrompt", it).apply() },
                            onGenerate = {
                                run(
                                    "Buat ringkasan terjadwal. Arahan pengguna: " +
                                        (feedPrompt.ifBlank { "ringkas berita terbaru di satu portal berita" }) +
                                        ". Buka halaman yang perlu, baca, lalu tulis ringkasan singkat dalam bahasa Indonesia.",
                                    true
                                )
                            },
                            onDelete = { i -> bullets.removeAt(i); persist() }
                        )
                        tab == 2 -> IdeasTab(IDEAS) { text ->
                            input = text
                            tab = 0
                        }
                        tab == 3 -> GoalsTab(
                            goals, input,
                            onDraft = { input = it },
                            onAdd = {
                                if (input.isNotBlank()) {
                                    goals.add(Goal(input.trim(), false))
                                    input = ""
                                    persist()
                                }
                            },
                            onToggle = { i -> goals[i] = goals[i].copy(done = !goals[i].done); persist() },
                            onDelete = { i -> goals.removeAt(i); persist() }
                        )
                        else -> LibraryTab(
                            lib,
                            onDelete = { i -> lib.removeAt(i); persist() },
                            onOpen = { a -> chat.add(Msg("assistant", a.body)); tab = 0 }
                        )
                    }
                }

                if (screen == 0 && tab == 0) {
                    agent.pendingAction?.let { pending ->
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                            GlassCard(Modifier.fillMaxWidth(), radius = 18.dp, glow = T.amber.copy(alpha = 0.5f)) {
                                Row(
                                    Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painterResource(R.drawable.ic_alert), null,
                                        colorFilter = ColorFilter.tint(T.amber), modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("minta izin", fontSize = T.meta, color = T.amber)
                                        Text(pending, fontSize = T.body, color = T.text, maxLines = 2)
                                    }
                                    PillBtn("Setujui", true) { agent.decide(true) }
                                    Spacer(Modifier.width(6.dp))
                                    PillBtn("Tolak", false) { agent.decide(false) }
                                }
                            }
                        }
                    }

                    Composer(
                        input = input,
                        onInput = { input = it },
                        busy = busy,
                        onSend = { send(input); input = "" },
                        onStop = { stop() },
                        onMic = {
                            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                            }
                            runCatching { recognizer.launch(i) }.onFailure { banner = "tidak ada pengenal suara" }
                        }
                    )
                }

                NavBar(tab, screen == 0) { i -> tab = i; screen = 0 }
            }

            // banner melayang di atas, tema gelap (bukan toast sistem)
        }

        if (screen == 2) {
            Box(Modifier.fillMaxWidth().align(Alignment.TopCenter)) {
                BrowserScreen(
                    agent.lastUrl, human,
                    { human = !human; agent.human.set(human) },
                    { scope.launch { thumb = agent.capture(); screen = 0 } }
                )
            }
        }
    }
}

@Composable
private fun Header(model: String, human: Boolean, busy: Boolean, onModel: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(T.accent),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(R.drawable.ic_spark), null,
                colorFilter = ColorFilter.tint(Color(0xFF0B0716)), modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("MusesAI", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
            Row(verticalAlignment = Alignment.CenterVertically) {
                PulseDot(if (human) T.amber else if (busy) T.cyan else T.mint, busy)
                Spacer(Modifier.width(7.dp))
                Text(
                    if (human) "kamu yang pegang kendali" else if (busy) "bekerja…" else "siap",
                    fontSize = T.meta, color = T.text2, maxLines = 1
                )
            }
        }
        Pressable(onClick = onModel, radius = 22.dp, minSize = 48.dp) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(T.glassHi, T.glassLo)))
                    .border(1.dp, T.lineHi, RoundedCornerShape(22.dp))
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    model.ifBlank { "pilih model" }, fontSize = T.meta, color = T.text, maxLines = 1,
                    modifier = Modifier.width(86.dp), overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(6.dp))
                Image(
                    painterResource(R.drawable.ic_sliders), null,
                    colorFilter = ColorFilter.tint(T.cyan), modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun Composer(
    input: String,
    onInput: (String) -> Unit,
    busy: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onMic: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(T.glassHi, T.glassLo)))
                .border(1.dp, T.lineHi, RoundedCornerShape(26.dp))
                .padding(start = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTap(R.drawable.ic_plus, "lampiran", T.text3, 16.dp) { }
            TextField(
                value = input, onValueChange = onInput,
                placeholder = { Text("Kirim pesan", fontSize = T.body, color = T.text3) },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                shape = RoundedCornerShape(26.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = T.cyan, focusedTextColor = T.text, unfocusedTextColor = T.text
                ),
                modifier = Modifier.weight(1f)
            )
            IconTap(R.drawable.ic_mic, "suara", T.text3, 16.dp, onMic)
            Spacer(Modifier.width(2.dp))
            Pressable(onClick = { if (busy) onStop() else onSend() }, radius = 24.dp, minSize = 46.dp) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(T.accent),
                    contentAlignment = Alignment.Center
                ) {
                    if (busy) Box(
                        Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF0B0716))
                    ) else Image(
                        painterResource(R.drawable.ic_send), null,
                        colorFilter = ColorFilter.tint(Color(0xFF0B0716)), modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NavBar(tab: Int, enabled: Boolean, onPick: (Int) -> Unit) {
    val icons = listOf(
        R.drawable.ic_spark to "Chat",
        R.drawable.ic_log to "Feed",
        R.drawable.ic_idea to "Ideas",
        R.drawable.ic_target to "Goals",
        R.drawable.ic_book to "Library"
    )
    Row(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xCC0B0820), Color(0xE6060410))))
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        icons.forEachIndexed { i, (icon, label) ->
            val active = tab == i && enabled
            val a by animateFloatAsState(if (active) 1f else 0f, tween(220), label = "nav")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) T.accentSoft else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                    .clickable { onPick(i) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painterResource(icon), null,
                        colorFilter = ColorFilter.tint(if (active) T.text else T.text3),
                        modifier = Modifier.size(20.dp).scale(1f + 0.12f * a)
                    )
                    if (active) Box(
                        Modifier.size(5.dp).offset(y = 17.dp).clip(CircleShape)
                            .background(T.cyan).alpha(0.9f)
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(label, fontSize = T.meta, color = if (active) T.text else T.text3)
            }
        }
    }
}

/** Gelembung masuk dengan animasi lembut. */
@Composable
private fun Appear(keys: Any? = Unit, content: @Composable () -> Unit) {
    var shown by remember(keys) { mutableStateOf(false) }
    LaunchedEffect(keys) { shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(240), label = "ap")
    val y by animateFloatAsState(if (shown) 0f else 16f, tween(240), label = "ay")
    Box(Modifier.alpha(a).offset(y = y.dp)) { content() }
}

@Composable
private fun ChatTab(
    chat: List<Msg>, acts: List<Act>, thumb: Bitmap?, human: Boolean, pending: String?,
    lastUrl: String, lastTitle: String, listState: androidx.compose.foundation.lazy.LazyListState,
    busy: Boolean, onOpenBrowser: () -> Unit, onTakeOver: () -> Unit,
    onUse: (String) -> Unit, onApprove: () -> Unit, onReject: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(), state = listState,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (chat.isEmpty()) item {
            Column(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(74.dp).clip(RoundedCornerShape(26.dp)).background(T.accentSoft)
                        .border(1.dp, T.lineHi, RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(R.drawable.ic_spark), null,
                        colorFilter = ColorFilter.tint(T.cyan), modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Ada yang bisa saya kerjakan?", fontSize = T.title, fontWeight = FontWeight.SemiBold, color = T.text)
                Text(
                    "Saya membuka browser di HP ini, membaca halaman,\nklik, dan mengisi formulir untukmu.",
                    fontSize = T.body, color = T.text2, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 5.dp)
                )
                Spacer(Modifier.height(14.dp))
                IDEAS.take(3).forEach { s ->
                    GlassCard(Modifier.fillMaxWidth().padding(vertical = 3.dp), radius = 18.dp) {
                        Pressable(onClick = { onUse(s.title + ". " + s.body) }, radius = 18.dp, minSize = 48.dp) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painterResource(R.drawable.ic_idea), null,
                                    colorFilter = ColorFilter.tint(T.violet), modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(s.title, fontSize = T.body, color = T.text, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        items(chat.size) { idx ->
            val m = chat[idx]
            val mine = m.role == "user"
            Appear(keys = idx) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
                ) {
                    if (mine) Box(
                        Modifier
                            .fillMaxWidth(0.84f)
                            .clip(RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                            .background(if (m.role == "error") Brush.linearGradient(listOf(T.danger, T.amber)) else T.accent)
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Text(
                            m.text, fontSize = T.body, lineHeight = 18.sp,
                            color = if (m.role == "error") Color(0xFF2A0A0A) else Color(0xFF0B0716)
                        )
                    } else GlassCard(Modifier.fillMaxWidth(0.94f), radius = 22.dp) {
                        Text(
                            m.text, fontSize = T.body, lineHeight = 18.sp, color = T.text,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
            }
        }

        if (acts.isNotEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(start = 4.dp, top = 2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AKTIVITAS", fontSize = T.meta, color = T.text3, letterSpacing = 1.3.sp)
                    Spacer(Modifier.width(9.dp))
                    if (busy) {
                        PulseDot(T.cyan, true)
                        Spacer(Modifier.width(6.dp))
                        Text("berjalan", fontSize = T.meta, color = T.cyan)
                    }
                }
                Column(
                    Modifier.padding(top = 9.dp, start = 3.dp).fillMaxWidth().drawBehind {
                        val x = 12.dp.toPx()
                        drawLine(
                            Brush.verticalGradient(
                                listOf(T.violet.copy(alpha = 0.6f), T.cyan.copy(alpha = 0.1f))
                            ),
                            Offset(x, 4.dp.toPx()), Offset(x, size.height - 8.dp.toPx()),
                            strokeWidth = 1.6.dp.toPx()
                        )
                    }
                ) {
                    acts.takeLast(4).forEach { a ->
                        Row(
                            Modifier.padding(bottom = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(25.dp).clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(Color(0x448B5CF6), Color(0x2222D3EE))))
                                    .border(1.dp, T.lineHi, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painterResource(a.icon), null,
                                    colorFilter = ColorFilter.tint(T.cyan), modifier = Modifier.size(12.dp)
                                )
                            }
                            Spacer(Modifier.width(11.dp))
                            Text(
                                a.text, fontSize = T.meta, color = T.text2, maxLines = 2,
                                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (lastUrl.isNotBlank()) item {
            BrowserCard(lastUrl, lastTitle, thumb, human, onOpenBrowser, onTakeOver)
        }
    }
}

@Composable
private fun BrowserCard(url: String, title: String, thumb: Bitmap?, human: Boolean, onOpen: () -> Unit, onTake: () -> Unit) {
    GlassCard(
        Modifier.fillMaxWidth(),
        radius = 26.dp,
        glow = (if (human) T.amber else T.violet).copy(alpha = 0.45f)
    ) {
        Column(Modifier.padding(13.dp)) {
            Box(
                Modifier.fillMaxWidth().height(2.dp).clip(RoundedCornerShape(1.dp)).background(T.accent)
            )
            Row(Modifier.padding(top = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(30.dp).clip(CircleShape)
                        .background(
                            if (human) Brush.linearGradient(listOf(Color(0x44F5A524), Color(0x22F5A524)))
                            else T.accentSoft
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(if (human) R.drawable.ic_alert else R.drawable.ic_globe), null,
                        colorFilter = ColorFilter.tint(if (human) T.amber else T.cyan),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Browser", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                    Text(
                        if (human) "Perlu tindakan" else "sedang dipakai agen",
                        fontSize = T.meta, color = if (human) T.amber else T.text2
                    )
                }
                Text(url.replace("https://", ""), fontSize = T.meta, color = T.text2, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 7.dp))
            }

            if (thumb != null) Image(
                thumb.asImageBitmap(), null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(112.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) else Box(
                Modifier.fillMaxWidth().padding(top = 10.dp).height(72.dp)
                    .clip(RoundedCornerShape(16.dp)).background(Color(0x14000000))
                    .border(1.dp, T.lineLo, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Image(
                        painterResource(R.drawable.ic_globe), null,
                        colorFilter = ColorFilter.tint(T.text3), modifier = Modifier.size(19.dp)
                    )
                    Text(
                        title.ifBlank { "belum ada judul halaman" },
                        fontSize = T.meta, color = T.text2, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillBtn("Ambil alih", true, R.drawable.ic_cursor) { onTake() }
                Spacer(Modifier.width(8.dp))
                PillBtn("Layar penuh", false, R.drawable.ic_globe) { onOpen() }
            }
        }
    }
}

@Composable
private fun BrowserScreen(url: String, human: Boolean, onToggle: () -> Unit, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xF20B0820), Color(0xD9060410))))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTap(R.drawable.ic_close, "tutup browser", T.text, 17.dp) { onBack() }
        Text(
            url.ifBlank { "belum ada halaman" }, fontSize = T.meta, color = T.text2,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        PillBtn(if (human) "Kamu" else "Agen", true) { onToggle() }
    }
}

@Composable
private fun SettingsScreen(
    base: String, key: String, model: String, models: List<String>, status: String, approval: Boolean,
    onBase: (String) -> Unit, onKey: (String) -> Unit, onModel: (String) -> Unit,
    onLoad: () -> Unit, onApproval: (Boolean) -> Unit, onBack: () -> Unit, onReset: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp).padding(bottom = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTap(R.drawable.ic_close, "kembali", T.text, 17.dp) { onBack() }
            Spacer(Modifier.width(6.dp))
            Text("Setelan", fontSize = T.title, fontWeight = FontWeight.SemiBold, color = T.text)
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Provider", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.cyan)
                Text(
                    "Base URL + API key OpenAI-compatible. Daftar model diambil otomatis.",
                    fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp)
                )
                Field("Base URL", base, "https://api.provider.com/v1", false, onBase)
                Spacer(Modifier.height(9.dp))
                Field("API key", key, "sk-…", true, onKey)
                Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillBtn("Muat model", true, R.drawable.ic_spark) { onLoad() }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        status.ifBlank { if (models.isEmpty()) "" else "${models.size} model" },
                        fontSize = T.meta, color = T.text2, maxLines = 2
                    )
                }
                models.chunked(2).forEach { pair ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        pair.forEach { m ->
                            val on = m == model
                            Pressable(onClick = { onModel(m) }, radius = 14.dp, minSize = 48.dp, modifier = Modifier.weight(1f)) {
                                Box(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                        .background(if (on) T.accentSoft else Brush.verticalGradient(listOf(T.glassLo, T.glassLo)))
                                        .border(1.dp, if (on) T.cyan.copy(alpha = 0.6f) else T.lineLo, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 10.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        m, fontSize = T.meta, color = if (on) T.text else T.text2,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Minta izin sebelum klik/ketik", fontSize = T.body, color = T.text)
                    Text("kartu izin sebelum agen bertindak", fontSize = T.meta, color = T.text2)
                }
                PillBtn(if (approval) "aktif" else "mati", approval) { onApproval(!approval) }
            }
        }

        Spacer(Modifier.height(10.dp))
        GlassCard(Modifier.fillMaxWidth(), glow = T.danger.copy(alpha = 0.35f)) {
            Pressable(onClick = onReset, radius = 20.dp, minSize = 48.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painterResource(R.drawable.ic_alert), null,
                        colorFilter = ColorFilter.tint(T.danger), modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Mulai percakapan baru", fontSize = T.body, color = T.danger)
                }
            }
        }
    }
}

@Composable
private fun Field(label: String, value: String, hint: String, secret: Boolean, onChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = T.meta, color = T.text2)
        TextField(
            value = value, onValueChange = onChange,
            placeholder = { Text(hint, fontSize = T.body, color = T.text3) },
            singleLine = true,
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (secret) KeyboardType.Password else KeyboardType.Uri),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0x14000000), unfocusedContainerColor = Color(0x14000000),
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = T.cyan, focusedTextColor = T.text, unfocusedTextColor = T.text
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
    }
}
