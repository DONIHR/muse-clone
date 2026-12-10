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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.draw.clip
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
data class Connection(val name: String, val handle: String, val connected: Boolean)
data class Space(val name: String)

/** Ide awal (Muse: Ide dikirim server; di sini seed lokal yang bisa langsung dipakai). */
private val SEED_IDEAS = listOf(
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
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        @Suppress("DEPRECATION")
        run {
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
        }
        val p = getSharedPreferences("agen", 0)
        intent?.let { i ->
            val e = p.edit()
            i.getStringExtra("base")?.let { e.putString("base", it) }
            i.getStringExtra("key")?.let { e.putString("key", it) }
            i.getStringExtra("model")?.let { e.putString("model", it) }
            e.apply()
        }
        setContent { Shell(intent?.getStringExtra("run")) }
    }
}

@Composable
fun Shell(autoRun: String? = null) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = T.acc1, secondary = T.acc2, background = T.ink, surface = T.bgMid,
            onPrimary = T.onAcc, onBackground = T.text, onSurface = T.text
        )
    ) { Home(autoRun) }
}

@Composable
private fun Home(autoRun: String? = null) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("agen", 0) }

    var screen by remember { mutableStateOf(0) }        // 0 isi, 1 setelan, 2 browser
    var dest by remember { mutableStateOf(Dest.CHAT) }
    var drawer by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var spaceDialog by remember { mutableStateOf(false) }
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
    val conns = remember { mutableStateListOf<Connection>() }
    val spaces = remember { mutableStateListOf<Space>() }

    val agent = remember { Agent() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var job by remember { mutableStateOf<Job?>(null) }

    fun persist() {
        val b = JSONArray(); bullets.forEach { b.put(JSONObject().put("p", it.prompt).put("t", it.text).put("a", it.at)) }
        val g = JSONArray(); goals.forEach { g.put(JSONObject().put("t", it.title).put("d", it.done)) }
        val l = JSONArray(); lib.forEach { l.put(JSONObject().put("i", it.icon).put("t", it.title).put("b", it.body).put("a", it.at)) }
        val c = JSONArray(); conns.forEach { c.put(JSONObject().put("n", it.name).put("h", it.handle).put("c", it.connected)) }
        val s = JSONArray(); spaces.forEach { s.put(JSONObject().put("n", it.name)) }
        prefs.edit().putString("bullets", b.toString()).putString("goals", g.toString())
            .putString("lib", l.toString()).putString("conns", c.toString())
            .putString("spaces", s.toString()).putString("feedPrompt", feedPrompt).apply()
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
        acts.add(Act(R.drawable.ic_ms_close, "tugas dihentikan"))
    }

    fun run(instruction: String, toKabar: Boolean) {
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
                        else -> R.drawable.ic_ms_auto_awesome
                    }
                    acts.add(Act(icon, ev))
                    scope.launch { thumb = agent.capture() }
                }
                if (reply.isNotBlank()) {
                    if (toKabar) {
                        bullets.add(0, Bullet(feedPrompt.ifBlank { instruction.take(40) }, reply, System.currentTimeMillis()))
                        dest = Dest.KABAR
                        banner = "postingan Kabar baru"
                    } else {
                        chat.add(Msg("assistant", reply))
                        lib.add(
                            0,
                            Artifact(
                                R.drawable.ic_ms_auto_awesome,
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
        runCatching {
            val c = JSONArray(prefs.getString("conns", "[]"))
            for (i in 0 until c.length()) {
                val o = c.getJSONObject(i)
                conns.add(Connection(o.optString("n"), o.optString("h"), o.optBoolean("c")))
            }
        }
        runCatching {
            val s = JSONArray(prefs.getString("spaces", "[]"))
            for (i in 0 until s.length()) spaces.add(Space(s.getJSONObject(i).optString("n")))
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
            MeshGradient()
            Column(Modifier.fillMaxSize().imePadding().windowInsetsPadding(WindowInsets.statusBars)) {
                Header(
                    model = model,
                    human = human,
                    busy = busy,
                    onMenu = { drawer = true },
                    onModel = { screen = 1 }
                )

                AnimatedVisibility(
                    visible = banner != null,
                    enter = slideInVertically { -it / 2 } + fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    if (banner != null) Box(Modifier.padding(horizontal = T.edge, vertical = 4.dp)) {
                        FloatingBanner(
                            banner.orEmpty(),
                            accent = when {
                                banner!!.startsWith("galat") || banner!!.startsWith("gagal") -> T.err
                                banner!!.contains("dihentikan") -> T.warn
                                busy -> T.acc3
                                else -> T.ok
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
                        dest == Dest.CHAT -> ChatTab(
                            chat, acts, thumb, human, agent.pendingAction, agent.lastUrl, agent.lastTitle,
                            listState, busy,
                            onOpenBrowser = { screen = 2 },
                            onTakeOver = { screen = 2; human = true; agent.human.set(true) },
                            onUse = { input = it; dest = Dest.CHAT },
                            onApprove = { agent.decide(true) },
                            onReject = { agent.decide(false) }
                        )
                        dest == Dest.KABAR -> KabarTab(
                            bullets, feedPrompt, busy,
                            onPrompt = { feedPrompt = it; prefs.edit().putString("feedPrompt", it).apply() },
                            onGenerate = {
                                run(
                                    "Buat postingan Kabar. Arahan pengguna: " +
                                        (feedPrompt.ifBlank { "ringkas berita terbaru di satu portal berita" }) +
                                        ". Buka halaman yang perlu, baca, lalu tulis ringkasan singkat dalam bahasa Indonesia.",
                                    true
                                )
                            },
                            onDelete = { i -> bullets.removeAt(i); persist() }
                        )
                        dest == Dest.IDE -> IdeTab(SEED_IDEAS) { text -> input = text; dest = Dest.CHAT }
                        dest == Dest.SASARAN -> SasaranTab(
                            goals,
                            onAdd = { t -> goals.add(Goal(t, false)); persist() },
                            onToggle = { i -> goals[i] = goals[i].copy(done = !goals[i].done); persist() },
                            onDelete = { i -> goals.removeAt(i); persist() }
                        )
                        dest == Dest.GALERI -> GaleriTab(
                            lib,
                            onDelete = { i -> lib.removeAt(i); persist() },
                            onOpen = { a -> chat.add(Msg("assistant", a.body)); dest = Dest.CHAT }
                        )
                        dest == Dest.KONEKTOR -> KonektorTab(
                            conns, spaces,
                            onToggle = { i -> conns[i] = conns[i].copy(connected = !conns[i].connected); persist() },
                            onAdd = { n, h -> conns.add(Connection(n, h, false)); persist() },
                            onDelete = { i -> conns.removeAt(i); persist() }
                        )
                        else -> CariTab(query, chat, goals, lib, bullets) { d -> dest = d }
                    }
                }

                if (dest == Dest.CHAT && screen == 0) {
                    agent.pendingAction?.let { pending ->
                        Row(Modifier.padding(horizontal = T.edge, vertical = 4.dp)) {
                            GlassPanel(Modifier.fillMaxWidth(), radius = 20.dp, glow = T.warn.copy(alpha = 0.5f)) {
                                Row(
                                    Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painterResource(R.drawable.ic_ms_warning), null,
                                        colorFilter = ColorFilter.tint(T.warn), modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("minta izin", fontSize = T.meta, color = T.warn)
                                        Text(pending, fontSize = T.body, color = T.text, maxLines = 2)
                                    }
                                    PillBtn("Setujui", true) { agent.decide(true) }
                                    Spacer(Modifier.width(6.dp))
                                    PillBtn("Tolak", false) { agent.decide(false) }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0A0F1E))))
            ) {
                if (dest == Dest.CHAT && screen == 0) {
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
                if (screen == 0 || dest in TAB_SECTION) {
                    FloatingNav(if (screen == 1) Dest.CHAT else dest) { d ->
                        dest = d
                        screen = 0
                    }
                }
            }

            SidePanel(
                open = drawer,
                current = dest,
                query = query,
                onQuery = { query = it },
                onPick = { d -> dest = d; screen = 0; drawer = false },
                onCreateSpace = { drawer = false; spaceDialog = true },
                onClose = { drawer = false }
            )

            if (spaceDialog) CreateSpaceDialog(
                onCreate = { name ->
                    spaces.add(Space(name))
                    persist()
                    spaceDialog = false
                    dest = Dest.KONEKTOR
                    banner = "ruang \"$name\" dibuat"
                },
                onDismiss = { spaceDialog = false }
            )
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
private fun Header(model: String, human: Boolean, busy: Boolean, onMenu: () -> Unit, onModel: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTap(R.drawable.ic_ms_menu, "buka panel", T.text, 22.dp, onMenu)
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(T.accent),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(R.drawable.ic_ms_auto_awesome), null,
                colorFilter = ColorFilter.tint(T.onAcc), modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("MusesAI", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (busy) Waveform() else StatusDot(if (human) T.warn else T.ok, false)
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
                    .background(Brush.verticalGradient(listOf(T.hairline, T.hairlineSoft)))
                    .border(1.dp, T.hairline, RoundedCornerShape(22.dp))
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    model.ifBlank { "pilih model" }, fontSize = T.meta, color = T.text, maxLines = 1,
                    modifier = Modifier.width(84.dp), overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(6.dp))
                Image(
                    painterResource(R.drawable.ic_ms_settings), null,
                    colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(14.dp)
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
        Modifier.fillMaxWidth().padding(start = T.edge, end = T.edge, top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(T.hairline, T.hairlineSoft)))
                .border(1.dp, T.hairline, RoundedCornerShape(28.dp))
                .padding(start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTap(R.drawable.ic_ms_add, "tambah lampiran", T.text3, 18.dp) { }
            TextField(
                value = input, onValueChange = onInput,
                placeholder = { Text("Kirim pesan ke Muse", fontSize = T.body, color = T.text3) },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = T.acc3, focusedTextColor = T.text, unfocusedTextColor = T.text
                ),
                modifier = Modifier.weight(1f)
            )
            IconTap(R.drawable.ic_ms_mic, "dikte suara", T.text3, 18.dp, onMic)
            Pressable(onClick = { if (busy) onStop() else onSend() }, radius = 24.dp, minSize = 46.dp) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(T.accent),
                    contentAlignment = Alignment.Center
                ) {
                    if (busy) Box(
                        Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(T.onAcc)
                    ) else Image(
                        painterResource(R.drawable.ic_ms_arrow_upward), "kirim",
                        colorFilter = ColorFilter.tint(T.onAcc), modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

/** Gelembung masuk dengan animasi pegas. */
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
        contentPadding = PaddingValues(start = T.edge, end = T.edge, top = 4.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(T.gap)
    ) {
        if (chat.isEmpty()) item {
            Column(
                Modifier.fillMaxWidth().padding(top = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(T.accentSoft)
                        .border(1.dp, T.hairline, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(R.drawable.ic_ms_auto_awesome), null,
                        colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "Ada yang bisa saya kerjakan?", fontSize = T.hero,
                    fontWeight = FontWeight.Bold, color = T.text, textAlign = TextAlign.Center
                )
                Text(
                    "Saya membuka browser di HP ini, membaca halaman,\nklik, dan mengisi formulir untukmu.",
                    fontSize = T.body, color = T.text2, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(Modifier.height(16.dp))
                SEED_IDEAS.take(3).forEach { s ->
                    GlassPanel(Modifier.fillMaxWidth().padding(vertical = 4.dp), radius = 20.dp) {
                        Pressable(onClick = { onUse(s.title + ". " + s.body) }, radius = 20.dp, minSize = 48.dp) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painterResource(R.drawable.ic_ms_lightbulb), null,
                                    colorFilter = ColorFilter.tint(T.acc1), modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(11.dp))
                                Text(s.title, fontSize = T.body, color = T.text, modifier = Modifier.weight(1f))
                                Image(
                                    painterResource(R.drawable.ic_ms_chevron_right), null,
                                    colorFilter = ColorFilter.tint(T.text3), modifier = Modifier.size(16.dp)
                                )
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
                            .clip(RoundedCornerShape(22.dp, 22.dp, 8.dp, 22.dp))
                            .background(if (m.role == "error") Brush.linearGradient(listOf(T.err, T.warn)) else T.accent)
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Text(
                            m.text, fontSize = T.body, lineHeight = 20.sp,
                            color = if (m.role == "error") Color(0xFF2A0A0A) else T.onAcc
                        )
                    } else GlassPanel(Modifier.fillMaxWidth(0.94f), radius = 22.dp) {
                        Text(
                            m.text, fontSize = T.body, lineHeight = 20.sp, color = T.text,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        if (busy && chat.lastOrNull()?.role == "user") item { SkeletonCard() }

        if (acts.isNotEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(start = 4.dp, top = 2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AKTIVITAS", fontSize = T.meta, color = T.text3, letterSpacing = 1.3.sp)
                    Spacer(Modifier.width(9.dp))
                    if (busy) {
                        Waveform(T.acc3)
                        Spacer(Modifier.width(6.dp))
                        Text("berjalan", fontSize = T.meta, color = T.acc3)
                    }
                }
                Column(
                    Modifier.padding(top = 9.dp, start = 3.dp).fillMaxWidth()
                ) {
                    acts.takeLast(4).forEach { a ->
                        Row(
                            Modifier.padding(bottom = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(25.dp).clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(Color(0x44A78BFA), Color(0x2260A5FA))))
                                    .border(1.dp, T.hairline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painterResource(a.icon), null,
                                    colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(12.dp)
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
            BrowserCard(lastUrl, lastTitle, thumb, human, onOpenBrowser, onTakeOver, busy)
        }
    }
}

@Composable
private fun BrowserCard(
    url: String, title: String, thumb: Bitmap?, human: Boolean,
    onOpen: () -> Unit, onTake: () -> Unit, busy: Boolean
) {
    GlassPanel(
        Modifier.fillMaxWidth(),
        radius = 26.dp,
        glow = (if (human) T.warn else T.acc1).copy(alpha = 0.4f)
    ) {
        Column(Modifier.padding(T.cardPad)) {
            Box(Modifier.fillMaxWidth().height(2.dp).clip(RoundedCornerShape(1.dp)).background(T.accent))
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape)
                        .background(
                            if (human) Brush.linearGradient(listOf(Color(0x44F5A524), Color(0x22F5A524)))
                            else T.accentSoft
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(if (human) R.drawable.ic_ms_warning else R.drawable.ic_globe), null,
                        colorFilter = ColorFilter.tint(if (human) T.warn else T.acc3),
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("Browser", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.text)
                    Text(
                        when {
                            human -> "Perlu tindakan"
                            busy -> "sedang dipakai agen"
                            else -> "terakhir dibuka agen"
                        },
                        fontSize = T.meta, color = if (human) T.warn else T.text2
                    )
                }
            }
            Text(
                url.replace("https://", ""), fontSize = T.meta, color = T.text2, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 7.dp)
            )

            if (thumb != null) Image(
                thumb.asImageBitmap(), null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(118.dp)
                    .clip(RoundedCornerShape(T.inner(26.dp, T.cardPad)))
            ) else Box(Modifier.fillMaxWidth().padding(top = 12.dp).height(78.dp)) {
                ShimmerBox(Modifier.fillMaxSize(), T.inner(26.dp, T.cardPad))
                Column(
                    Modifier.align(Alignment.Center).padding(horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painterResource(R.drawable.ic_globe), null,
                        colorFilter = ColorFilter.tint(T.text2), modifier = Modifier.size(19.dp)
                    )
                    Text(
                        title.ifBlank { "menunggu halaman…" },
                        fontSize = T.meta, color = T.text, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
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
            .background(Brush.verticalGradient(listOf(Color(0xF21E293B), Color(0xD9101A33))))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTap(R.drawable.ic_ms_close, "tutup browser", T.text, 18.dp) { onBack() }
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
            .padding(horizontal = T.edge).padding(bottom = 112.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTap(R.drawable.ic_ms_close, "kembali", T.text, 18.dp) { onBack() }
            Spacer(Modifier.width(8.dp))
            Text("Setelan", fontSize = T.hero, fontWeight = FontWeight.Bold, color = T.text)
        }

        GlassPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(T.cardPad)) {
                Text("Provider", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                Text(
                    "Base URL + API key OpenAI-compatible. Daftar model diambil otomatis.",
                    fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 12.dp)
                )
                Field("Base URL", base, "https://api.provider.com/v1", false, onBase)
                Spacer(Modifier.height(10.dp))
                Field("API key", key, "sk-…", true, onKey)
                Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillBtn("Muat model", true, R.drawable.ic_ms_refresh) { onLoad() }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        status.ifBlank { if (models.isEmpty()) "" else "${models.size} model" },
                        fontSize = T.meta, color = T.text2, maxLines = 2
                    )
                }
                models.chunked(2).forEach { pair ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { m ->
                            val on = m == model
                            Pressable(onClick = { onModel(m) }, radius = 14.dp, minSize = 48.dp, modifier = Modifier.weight(1f)) {
                                Box(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                        .background(if (on) T.accentSoft else Brush.verticalGradient(listOf(T.hairlineSoft, T.hairlineSoft)))
                                        .border(1.dp, if (on) T.acc3.copy(alpha = 0.6f) else T.hairlineSoft, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 11.dp, vertical = 12.dp)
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

        Spacer(Modifier.height(12.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Minta izin sebelum klik/ketik", fontSize = T.body, color = T.text)
                    Text("kartu izin muncul sebelum agen bertindak", fontSize = T.meta, color = T.text2)
                }
                PillBtn(if (approval) "aktif" else "mati", approval) { onApproval(!approval) }
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassPanel(Modifier.fillMaxWidth(), glow = T.err.copy(alpha = 0.3f)) {
            Pressable(onClick = onReset, radius = 22.dp, minSize = 48.dp) {
                Row(Modifier.fillMaxWidth().padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painterResource(R.drawable.ic_ms_warning), null,
                        colorFilter = ColorFilter.tint(T.err), modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(11.dp))
                    Text("Mulai percakapan baru", fontSize = T.body, color = T.err)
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
                focusedContainerColor = Color(0x14FFFFFF), unfocusedContainerColor = Color(0x14FFFFFF),
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = T.acc3, focusedTextColor = T.text, unfocusedTextColor = T.text
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 5.dp)
        )
    }
}