package app.dnstoreid.agen

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.RecognizerIntent
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.sin

private val Ink = Color(0xFF050507)
private val Charcoal = Color(0xFF17171B)
private val Charcoal2 = Color(0xFF202026)
private val Line = Color(0x1FFFFFFF)
private val Dim = Color(0xFF9A9AA6)
private val Blue = Color(0xFF0A7BEA)
private val BlueSoft = Color(0xFF3BA0FF)
private val Amber = Color(0xFFF5A000)
private val Mint = Color(0xFF54E0A0)

data class Msg(val role: String, val text: String)
data class Act(val icon: Int, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Konfigurasi bisa dibawa lewat intent (berguna untuk QR/link & pengujian):
        //   adb shell am start -n app.dnstoreid.musesai/app.dnstoreid.agen.MainActivity \
        //     -e base http://host/v1 -e key sk-xxx -e model namamu -e run "buka example.com"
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
            primary = Blue, background = Ink, surface = Charcoal,
            onPrimary = Color.White, onBackground = Color.White, onSurface = Color.White
        )
    ) { Home(autoRun) }
}

@Composable
private fun Aurora() {
    val t = rememberInfiniteTransition(label = "aurora")
    val p by t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart), label = "p"
    )
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Ink)
        fun blob(cx: Float, cy: Float, r: Float, c: Color) = drawCircle(
            brush = Brush.radialGradient(listOf(c, Color.Transparent), Offset(cx, cy), r),
            radius = r, center = Offset(cx, cy)
        )
        val w = size.width
        val h = size.height
        val a = sin(p * 6.2832f)
        blob(w * (0.18f + 0.07f * a), h * 0.1f, w * 1.05f, Color(0x2E3B82F6))
        blob(w * (0.9f - 0.05f * a), h * 0.4f, w * 0.8f, Color(0x2322D3EE))
        blob(w * 0.45f, h * (0.96f + 0.03f * a), w * 0.9f, Color(0x1A0A7BEA))
    }
}

private val IDEAS = listOf(
    Idea("Cek harga & bandingkan", "Buka satu toko, catat harga produk, bandingkan dengan toko lain."),
    Idea("Kerjakan tugas like/follow", "Buka pr.social, masuk, lalu kerjakan tugas yang tersedia."),
    Idea("Isi formulir pendaftaran", "Buka halaman formulir, isi kolom yang ada, lalu kirim."),
    Idea("Rangkum berita", "Buka satu portal berita, ambil 5 judul teratas, rangkum jadi 3 kalimat."),
    Idea("Cari akun & follow", "Buka instagram.com, cari akun yang kamu sebut, klik follow."),
    Idea("Pantau halaman", "Buka halaman tertentu dan laporkan apakah ada perubahan teks.")
)

@Composable
private fun Home(autoRun: String? = null) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("agen", 0) }

    var screen by remember { mutableStateOf(0) }          // 0 utama, 1 setelan, 2 browser
    var tab by remember { mutableStateOf(0) }             // 0 chat 1 feed 2 ide 3 target 4 pustaka
    var base by remember { mutableStateOf(prefs.getString("base", "").orEmpty()) }
    var key by remember { mutableStateOf(prefs.getString("key", "").orEmpty()) }
    var model by remember { mutableStateOf(prefs.getString("model", "").orEmpty()) }
    var models by remember { mutableStateOf(listOf<String>()) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var human by remember { mutableStateOf(false) }
    var thumb by remember { mutableStateOf<Bitmap?>(null) }
    var input by remember { mutableStateOf("") }

    val chat = remember { mutableStateListOf<Msg>() }
    val acts = remember { mutableStateListOf<Act>() }
    val bullets = remember { mutableStateListOf<Bullet>() }
    val goals = remember { mutableStateListOf<Goal>() }
    val lib = remember { mutableStateListOf<Artifact>() }
    var feedPrompt by remember { mutableStateOf(prefs.getString("feedPrompt", "").orEmpty()) }

    val agent = remember { Agent() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var job by remember { mutableStateOf<Job?>(null) }

    fun persist() {
        fun arr(): JSONArray = JSONArray()
        val b = arr(); bullets.forEach { b.put(JSONObject().put("p", it.prompt).put("t", it.text).put("a", it.at)) }
        val g = arr(); goals.forEach { g.put(JSONObject().put("t", it.title).put("d", it.done)) }
        val l = arr(); lib.forEach { l.put(JSONObject().put("i", it.icon).put("t", it.title).put("b", it.body).put("a", it.at)) }
        prefs.edit().putString("bullets", b.toString()).putString("goals", g.toString())
            .putString("lib", l.toString()).putString("feedPrompt", feedPrompt).apply()
    }

    fun save() {
        prefs.edit().putString("base", base).putString("key", key)
            .putString("model", model).putBoolean("approval", agent.approvalRequired).apply()
    }

    suspend fun refreshModels() {
        if (base.isBlank() || key.isBlank()) {
            status = "isi base URL + API key dulu"
            return
        }
        status = "memuat daftar model…"
        runCatching { Api.models(base.trim(), key.trim()) }
            .onSuccess {
                models = it
                if (model.isBlank() || model !in it) model = it.firstOrNull().orEmpty()
                save()
                status = "${it.size} model tersedia"
            }
            .onFailure { status = "gagal: ${it.message}" }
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
        status = "dihentikan"
        acts.add(Act(R.drawable.ic_close, "tugas dihentikan"))
    }

    fun run(instruction: String, toFeed: Boolean) {
        if (instruction.isBlank() || busy) return
        if (model.isBlank()) {
            status = "pilih model dulu"
            screen = 1
            return
        }
        busy = true
        status = "bekerja…"
        job = scope.launch {
            try {
                val reply = agent.step(base.trim(), key.trim(), model) { ev ->
                    status = ev
                    val icon = when {
                        ev.startsWith("open_url") || ev.contains("membuka") -> R.drawable.ic_globe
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
                    } else {
                        chat.add(Msg("assistant", reply))
                        lib.add(
                            0,
                            Artifact(
                                R.drawable.ic_book,
                                reply.lineSequence().firstOrNull()?.take(48)?.ifBlank { "hasil agen" } ?: "hasil agen",
                                reply, System.currentTimeMillis()
                            )
                        )
                    }
                    persist()
                }
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    chat.add(Msg("error", e.javaClass.simpleName + ": " + (e.message ?: "tanpa pesan")))
                    acts.add(Act(R.drawable.ic_alert, "galat: " + e.javaClass.simpleName + " " + (e.message ?: "")))
                }
            } finally {
                busy = false
                if (status == "bekerja…") status = ""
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
        kotlinx.coroutines.delay(450)
        runCatching {
            val total = listState.layoutInfo.totalItemsCount
            if (total > 0) listState.animateScrollToItem(total - 1)
        }
    }

    val activity = ctx as? android.app.Activity
    LaunchedEffect(screen, agent.lastUrl) {
        if (screen == 2 && activity != null) {
            while (true) {
                kotlinx.coroutines.delay(1500)
                val b = agent.captureWindow(activity)
                if (b != null) thumb = b
            }
        }
    }

    Box(Modifier.fillMaxSize()) {

        // WebView dasar: tetap dirender (alpha 1) supaya bisa ditangkap jadi pratinjau.
        // Chatbox menutupinya dengan latar opak + aurora di dalamnya.
        AndroidView(
            factory = { c -> WebView(c).apply { setBackgroundColor(0xFF050507.toInt()); agent.attach(this) } },
            modifier = Modifier.fillMaxSize()
        )

        if (screen != 2) Box(Modifier.fillMaxSize().background(Ink)) {
            Aurora()
            Column(Modifier.fillMaxSize().imePadding()) {

            // ---------------- header ----------------
            Row(
                Modifier.fillMaxWidth().padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(11.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF14304F), Color(0xFF0A1626))))
                        .border(1.dp, Color(0x333BA0FF), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(R.drawable.ic_spark), null,
                        colorFilter = ColorFilter.tint(BlueSoft), modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text("MusesAI", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(5.dp).clip(CircleShape)
                                .background(if (human) Amber else if (busy) BlueSoft else Mint)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (human) "kamu yang pegang kendali" else if (busy) "bekerja…" else "siap",
                            fontSize = 9.sp, color = Dim, maxLines = 1
                        )
                    }
                }
                Row(
                    Modifier.clip(RoundedCornerShape(18.dp)).background(Charcoal)
                        .border(1.dp, Line, RoundedCornerShape(18.dp))
                        .clickable { screen = 1 }.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        model.ifBlank { "pilih model" }, fontSize = 9.sp, color = Color(0xFFD8E3F8),
                        maxLines = 1, modifier = Modifier.width(84.dp), overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(5.dp))
                    Image(painterResource(R.drawable.ic_sliders), null,
                        colorFilter = ColorFilter.tint(Dim), modifier = Modifier.size(12.dp))
                }
            }

            // ---------------- isi ----------------
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    screen == 2 -> BrowserScreen(agent.lastUrl, human, { human = !human; agent.human.set(human) }, {
                        scope.launch { thumb = agent.capture(); screen = 0 }
                    })
                    screen == 1 -> SettingsScreen(
                        base, key, model, models, status, agent.approvalRequired,
                        onBase = { base = it }, onKey = { key = it }, onModel = { model = it; save() },
                        onLoad = { loadModels() },
                        onApproval = { agent.approvalRequired = it; save() },
                        onBack = { screen = 0; save() },
                        onReset = { agent.reset(); chat.clear(); acts.clear(); status = "" }
                    )
                    tab == 0 -> ChatTab(
                        chat, acts, thumb, human, agent.pendingAction, agent.lastUrl, agent.lastTitle, agent.human.get(),
                        listState, busy,
                        onOpenBrowser = { screen = 2 },
                        onTakeOver = { screen = 2; human = true; agent.human.set(true) },
                        onUse = { input = it; tab = 0 }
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
                        chat.add(Msg("assistant", "Siap. Saya jalankan: " + text.take(70)))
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
                        onToggle = { i ->
                            goals[i] = goals[i].copy(done = !goals[i].done)
                            persist()
                        },
                        onDelete = { i -> goals.removeAt(i); persist() }
                    )
                    else -> LibraryTab(lib, onDelete = { i -> lib.removeAt(i); persist() }, onOpen = { a ->
                        chat.add(Msg("assistant", a.body))
                        tab = 0
                    })
                }
            }

            // ---------------- composer (hanya chat) ----------------
            if (screen == 0 && tab == 0) {
                agent.pendingAction?.let { pending ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp)).background(Color(0x1FF5A000))
                            .border(1.dp, Color(0x4DF5A000), RoundedCornerShape(16.dp)).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(painterResource(R.drawable.ic_alert), null,
                            colorFilter = ColorFilter.tint(Amber), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("minta izin", fontSize = 8.5.sp, color = Amber)
                            Text(pending, fontSize = 10.5.sp, color = Color.White, maxLines = 2)
                        }
                        Pill("Setujui", true) { agent.decide(true) }
                        Spacer(Modifier.width(6.dp))
                        Pill("Tolak", false) { agent.decide(false) }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).background(Charcoal)
                            .border(1.dp, Line, RoundedCornerShape(24.dp))
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(painterResource(R.drawable.ic_plus), null,
                            colorFilter = ColorFilter.tint(Dim), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(8.dp))
                        TextField(
                            value = input, onValueChange = { input = it },
                            placeholder = { Text("Kirim pesan", fontSize = 11.5.sp, color = Dim) },
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = Color.White),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { send(input); input = "" }),
                            shape = RoundedCornerShape(24.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = BlueSoft, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Image(painterResource(R.drawable.ic_mic), null,
                            colorFilter = ColorFilter.tint(Dim), modifier = Modifier.size(16.dp).clickable {
                                val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                                }
                                runCatching { recognizer.launch(i) }.onFailure { status = "tidak ada pengenal suara" }
                            })
                        Spacer(Modifier.width(6.dp))
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(Blue)
                                .clickable { if (busy) stop() else { send(input); input = "" } },
                            contentAlignment = Alignment.Center
                        ) {
                            if (busy) Box(Modifier.size(9.dp).clip(RoundedCornerShape(2.dp)).background(Color.White))
                            else Image(painterResource(R.drawable.ic_send), null,
                                colorFilter = ColorFilter.tint(Color.White), modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (status.isNotBlank()) Text(
                    status, fontSize = 8.5.sp, color = Dim, maxLines = 1,
                    modifier = Modifier.padding(start = 16.dp, bottom = 6.dp)
                )
            }

            // ---------------- nav 5 tab ----------------
            Row(
                Modifier.fillMaxWidth().background(Color(0xE60A0A0E)).padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NavItem(R.drawable.ic_spark, "Chat", tab == 0 && screen == 0) { tab = 0; screen = 0 }
                NavItem(R.drawable.ic_log, "Feed", tab == 1 && screen == 0) { tab = 1; screen = 0 }
                NavItem(R.drawable.ic_idea, "Ideas", tab == 2 && screen == 0) { tab = 2; screen = 0 }
                NavItem(R.drawable.ic_target, "Goals", tab == 3 && screen == 0) { tab = 3; screen = 0 }
                NavItem(R.drawable.ic_book, "Library", tab == 4 && screen == 0) { tab = 4; screen = 0 }
            }
            }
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
private fun NavItem(icon: Int, label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable { onClick() }.padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(icon), null,
            colorFilter = ColorFilter.tint(if (active) Color.White else Color(0xFF6A6A76)),
            modifier = Modifier.size(17.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 8.sp, color = if (active) Color.White else Color(0xFF6A6A76))
    }
}

@Composable
private fun Pill(label: String, primary: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (primary) Blue else Charcoal2)
            .border(1.dp, if (primary) Color.Transparent else Line, RoundedCornerShape(20.dp))
            .clickable { onClick() }.padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold,
            color = if (primary) Color.White else Color(0xFFE2E2EA))
    }
}

@Composable
private fun ChatTab(
    chat: List<Msg>, acts: List<Act>, thumb: Bitmap?, human: Boolean, pending: String?,
    lastUrl: String, lastTitle: String, agentHuman: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    busy: Boolean, onOpenBrowser: () -> Unit, onTakeOver: () -> Unit, onUse: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(), state = listState,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (chat.isEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF12233F), Color(0xFF0A1220))))
                        .border(1.dp, Color(0x223BA0FF), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(painterResource(R.drawable.ic_spark), null,
                        colorFilter = ColorFilter.tint(BlueSoft), modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("Ada yang bisa saya kerjakan?", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text("Saya buka browser di HP ini, baca halaman,\nklik, dan isi formulir untukmu.",
                    fontSize = 9.5.sp, color = Dim,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(top = 3.dp))
                Spacer(Modifier.height(12.dp))
                IDEAS.take(3).forEach { s ->
                    Box(
                        Modifier.padding(vertical = 3.dp).clip(RoundedCornerShape(14.dp)).background(Charcoal)
                            .border(1.dp, Line, RoundedCornerShape(14.dp)).clickable { onUse(s.title + ". " + s.body) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) { Text(s.title, fontSize = 10.sp, color = Color(0xFFCFD6E4)) }
                }
            }
        }
        items(chat) { m ->
            val mine = m.role == "user"
            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                Text(
                    m.text, fontSize = 12.sp, lineHeight = 17.sp,
                    color = if (m.role == "error") Color(0xFFFFA0A0) else Color(0xFFF1F1F4),
                    modifier = Modifier.fillMaxWidth(if (mine) 0.82f else 0.92f)
                        .clip(RoundedCornerShape(if (mine) 20.dp else 22.dp))
                        .background(if (mine) Blue else Charcoal)
                        .then(if (mine) Modifier else Modifier.border(1.dp, Line, RoundedCornerShape(22.dp)))
                        .padding(horizontal = 13.dp, vertical = 9.dp)
                )
            }
        }
        if (acts.isNotEmpty()) item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x0FFFFFFF))
                    .border(1.dp, Line, RoundedCornerShape(16.dp)).padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("aktivitas", fontSize = 8.5.sp, color = Dim)
                    Spacer(Modifier.weight(1f))
                    if (busy) Text("berjalan", fontSize = 8.5.sp, color = BlueSoft)
                }
                acts.takeLast(4).forEach { a ->
                    Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(a.icon), null,
                            colorFilter = ColorFilter.tint(BlueSoft), modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(a.text, fontSize = 9.5.sp, color = Color(0xFFC8CDD8), maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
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
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Charcoal2)
            .border(1.dp, Line, RoundedCornerShape(24.dp)).padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(26.dp).clip(CircleShape)
                    .background(if (human) Color(0x33F5A000) else Color(0x223BA0FF)),
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(if (human) R.drawable.ic_alert else R.drawable.ic_globe), null,
                    colorFilter = ColorFilter.tint(if (human) Amber else BlueSoft), modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text("Browser", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text(if (human) "Perlu tindakan" else "sedang dipakai agen",
                    fontSize = 9.5.sp, color = if (human) Amber else Dim)
            }
            Text(url.replace("https://", "").take(22), fontSize = 8.5.sp, color = Dim, maxLines = 1)
        }
        if (thumb != null) Image(
            thumb.asImageBitmap(), null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(104.dp)
                .clip(RoundedCornerShape(14.dp))
        ) else Box(
            Modifier.fillMaxWidth().padding(top = 8.dp).height(62.dp)
                .clip(RoundedCornerShape(14.dp)).background(Color(0xFF111116)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Image(
                    painterResource(R.drawable.ic_globe), null,
                    colorFilter = ColorFilter.tint(Color(0xFF3B3B46)), modifier = Modifier.size(18.dp)
                )
                Text(
                    title.ifBlank { "belum ada judul halaman" },
                    fontSize = 9.5.sp, color = Color(0xFF8A8A96), maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp)
                )
                Text(
                    "buka layar penuh untuk melihat agen bekerja",
                    fontSize = 8.sp, color = Color(0xFF5E5E6A), modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Box(
            Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF2A2A31)).clickable { onTake() }.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) { Text("Ambil alih", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White) }
        Text("buka layar penuh", fontSize = 9.sp, color = BlueSoft,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable { onOpen() }
                .padding(top = 8.dp, bottom = 2.dp))
    }
}

@Composable
private fun BrowserScreen(url: String, human: Boolean, onToggle: () -> Unit, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xF00A0A0E)).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(R.drawable.ic_close), contentDescription = "tutup browser",
            colorFilter = ColorFilter.tint(Color.White), modifier = Modifier.size(16.dp).clickable { onBack() })
        Spacer(Modifier.width(10.dp))
        Text(url.ifBlank { "belum ada halaman" }, fontSize = 9.sp, color = Dim, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Pill(if (human) "Kamu" else "Agen", true) { onToggle() }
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
            .padding(horizontal = 12.dp).padding(bottom = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_close), null, colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(16.dp).clickable { onBack() })
            Spacer(Modifier.width(10.dp))
            Text("Setelan", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }

        Group("Provider") {
            Text("Base URL + API key OpenAI-compatible. Daftar model diambil otomatis.",
                fontSize = 9.sp, color = Dim, modifier = Modifier.padding(bottom = 8.dp))
            Field("Base URL", base, "https://api.provider.com/v1", false, onBase)
            Spacer(Modifier.height(8.dp))
            Field("API key", key, "sk-…", true, onKey)
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Pill("Muat model", true) { onLoad() }
                Spacer(Modifier.width(10.dp))
                Text(status.ifBlank { if (models.isEmpty()) "" else "${models.size} model" },
                    fontSize = 9.sp, color = Dim, maxLines = 2)
            }
            models.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { m ->
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                .background(if (m == model) Color(0x330A7BEA) else Charcoal)
                                .border(1.dp, if (m == model) Color(0x800A7BEA) else Line, RoundedCornerShape(12.dp))
                                .clickable { onModel(m) }.padding(horizontal = 9.dp, vertical = 9.dp)
                        ) {
                            Text(m, fontSize = 9.5.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        Group("Izin & keamanan") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Minta izin sebelum klik/ketik", fontSize = 11.sp, color = Color.White)
                    Text("kartu izin sebelum agen bertindak", fontSize = 8.5.sp, color = Dim)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(20.dp)).background(if (approval) Blue else Charcoal2)
                        .clickable { onApproval(!approval) }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) { Text(if (approval) "aktif" else "mati", fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White) }
            }
        }

        Group("Data") {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Charcoal2)
                    .clickable { onReset() }.padding(11.dp)
            ) { Text("Mulai percakapan baru", fontSize = 11.sp, color = Color(0xFFFFB4B4)) }
        }
    }
}

@Composable
private fun Group(title: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp).clip(RoundedCornerShape(18.dp)).background(Charcoal)
            .border(1.dp, Line, RoundedCornerShape(18.dp)).padding(12.dp)
    ) {
        Text(title, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = BlueSoft,
            modifier = Modifier.padding(bottom = 8.dp))
        content()
    }
}

@Composable
private fun Field(label: String, value: String, hint: String, secret: Boolean, onChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 9.sp, color = Dim)
        TextField(
            value = value, onValueChange = onChange,
            placeholder = { Text(hint, fontSize = 10.sp, color = Dim) },
            singleLine = true,
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (secret) KeyboardType.Password else KeyboardType.Uri),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, color = Color.White),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Charcoal2, unfocusedContainerColor = Charcoal2,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = BlueSoft, focusedTextColor = Color.White, unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}