package app.dnstoreid.agen

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.io.File
import java.io.FileOutputStream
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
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

data class Msg(val role: String, val text: String, val at: Long = System.currentTimeMillis(), val uri: String? = null)
data class Act(val icon: Int, val text: String)
data class Idea(val title: String, val body: String)
data class Goal(
    val title: String,
    val done: Boolean,
    val subs: List<Pair<String, Boolean>> = emptyList(),
    val doneAt: Long = 0L
)
data class Bullet(val prompt: String, val text: String, val at: Long)
data class Artifact(val icon: Int, val title: String, val body: String, val at: Long)
data class Connection(val name: String, val handle: String, val connected: Boolean, val perm: String = "Tanya")
data class Space(val name: String, val status: String = "Rencana")

/** Ide awal (Muse: Ide dikirim server; di sini seed lokal yang bisa langsung dipakai). */
private val SEED_IDEAS = listOf(
    Idea("Cek harga & bandingkan", "Buka satu toko, catat harga produk, bandingkan dengan toko lain."),
    Idea("Kerjakan tugas like/follow", "Buka pr.social, masuk, lalu kerjakan tugas yang tersedia."),
    Idea("Isi formulir pendaftaran", "Buka halaman formulir, isi kolomnya, lalu kirim."),
    Idea("Rangkum berita", "Buka portal berita, ambil 5 judul teratas, rangkum 3 kalimat."),
    Idea("Cari akun & follow", "Buka instagram.com, cari akun yang kamu sebut, klik follow."),
    Idea("Pantau halaman", "Buka halaman tertentu dan laporkan apakah teksnya berubah.")
)

private fun bagikan(ctx: android.content.Context, title: String, text: String) {
    runCatching {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        ctx.startActivity(Intent.createChooser(i, "Bagikan"))
    }
}

private fun salin(ctx: android.content.Context, text: String) {
    runCatching {
        val cm = ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        cm.setPrimaryClip(android.content.ClipData.newPlainText("musesai", text))
    }
}

private fun tautanUndangan(nama: String) = "https://musesai.local/u/" +
    nama.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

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
    val ctx = LocalContext.current
    val mode = remember { mutableStateOf(ctx.getSharedPreferences("agen", 0).getInt("appMode", 2)) }
    val sysDark = isSystemInDarkTheme()
    LaunchedEffect(mode.value, sysDark) { applyMode(mode.value, sysDark) }
    val dark = if (mode.value == 0) sysDark else mode.value != 1
    // ponytail: material scheme hanya untuk komponen bawaan; palet UI utama dari Pal (applyMode)
    val scheme = if (dark) darkColorScheme(
        primary = T.acc1, secondary = T.acc2, background = T.bgDeep, surface = T.bgMid,
        onPrimary = T.onAcc, onBackground = T.text, onSurface = T.text
    ) else lightColorScheme(
        primary = T.acc1, secondary = T.acc2, background = T.bgDeep, surface = T.bgMid,
        onPrimary = T.onAcc, onBackground = T.text, onSurface = T.text
    )
    val density = LocalDensity.current
    val fixedDensity = androidx.compose.ui.unit.Density(density.density, 1f)
    CompositionLocalProvider(LocalDensity provides fixedDensity) {
        MaterialTheme(colorScheme = scheme) { Home(autoRun, mode, onModeChange = { mode.value = it }) }
    }
}

@Composable
private fun Home(autoRun: String? = null, modeState: androidx.compose.runtime.MutableState<Int>? = null, onModeChange: ((Int) -> Unit)? = null) {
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
    var linkName by remember { mutableStateOf(prefs.getString("linkName", "musesai-lokal").orEmpty()) }
    var appMode by remember { mutableStateOf(modeState?.value ?: prefs.getInt("appMode", 2)) }
    LaunchedEffect(appMode) { onModeChange?.invoke(appMode) }
    var chatTheme by remember { mutableStateOf(prefs.getInt("chatTheme", 0)) }
    var riwayatOpen by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<String?>(null) } // "skill" | "tools" | "riwayat" | "lampiran"
    val sessions = remember { mutableStateListOf<Int>() }
    var sessionId by remember { mutableStateOf(0) }
    val chatBySession = remember { mutableStateMapOf<Int, List<Msg>>() }
    val skillAktif = remember { mutableStateListOf("Browser") }
    var skillInstruksi by remember { mutableStateOf("") }
    val toolsAktif = remember { mutableStateListOf("open_url", "read_page", "click_text", "click_xy", "type_text", "press_key") }
    val lampiran = remember { mutableStateListOf<Uri>() }
    var avatarBmp by remember { mutableStateOf<Bitmap?>(null) }
    var agentAvatar by remember { mutableStateOf(prefs.getInt("agentAvatar", 1)) }
    val ctx2 = LocalContext.current
    val chat = remember { mutableStateListOf<Msg>() }
    val acts = remember { mutableStateListOf<Act>() }
    fun persistSesi() {
        chatBySession[sessionId] = chat.toList()
        val o = org.json.JSONObject()
        chatBySession.forEach { (id, msgs) ->
            val arr = org.json.JSONArray()
            msgs.forEach { arr.put(org.json.JSONObject().put("r", it.role).put("t", it.text).put("a", it.at).put("u", it.uri.orEmpty())) }
            o.put("s$id", arr.toString())
        }
        val meta = org.json.JSONArray()
        sessions.forEach { id ->
            val at = chatBySession[id]?.maxOfOrNull { it.at } ?: 0L
            meta.put(org.json.JSONObject().put("id", id).put("at", at))
        }
        prefs.edit().putString("chatSessions", o.toString()).putString("sessionMeta", meta.toString())
            .putInt("sessionId", sessionId).putInt("agentAvatar", agentAvatar).apply()
    }
    val perms = remember { androidx.compose.runtime.mutableStateMapOf<String, String>() }
    val permHistory = remember { mutableStateListOf<Triple<String, String, Long>>() }
    val connActivity = remember { mutableStateListOf<Pair<String, Long>>() }

    // navigasi dalam layar (mengikuti layar-layar Muse di MUSE-FITUR.md)
    var libSub by remember { mutableStateOf(0) }
    var openGoal by remember { mutableStateOf<Int?>(null) }
    var completedOpen by remember { mutableStateOf(false) }
    var openArtifact by remember { mutableStateOf<Artifact?>(null) }
    var galeriGrid by remember { mutableStateOf(true) }
    var ideaOpen by remember { mutableStateOf<Idea?>(null) }
    var ideaMenu by remember { mutableStateOf(false) }
    var ideaReport by remember { mutableStateOf(false) }
    var msgIdx by remember { mutableStateOf<Int?>(null) }
    var sourcesOpen by remember { mutableStateOf(false) }
    var permScreen by remember { mutableStateOf(false) }
    var setStep by remember { mutableStateOf<SetStep?>(null) }
    var appLockOn by remember { mutableStateOf(prefs.getBoolean("appLock", false)) }
    var confirmErase by remember { mutableStateOf(false) }
    var histOpen by remember { mutableStateOf(false) }
    var taskOpen by remember { mutableStateOf(false) }
    var connAdd by remember { mutableStateOf(false) }
    var consentApp by remember { mutableStateOf<AppKonektor?>(null) }
    var loginApp by remember { mutableStateOf<String?>(null) } // konektor yang sedang login di browser bersama
    var authDone by remember { mutableStateOf(Auth.loggedIn(ctx)) } // gate login lokal (NativeLogin/AccountRecovery, tanpa age verification)
    var browserBig by remember { mutableStateOf(false) } // false=kecil (sheet bawah), true=besar (hampir layar penuh)
    var clientIdFor by remember { mutableStateOf("") }
    var connMenuIdx by remember { mutableStateOf<Int?>(null) }
    var connPermIdx by remember { mutableStateOf<Int?>(null) }
    var connShareIdx by remember { mutableStateOf<Int?>(null) }
    var connActOpen by remember { mutableStateOf(false) }
    var spaceMenuIdx by remember { mutableStateOf<Int?>(null) }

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
        val b = JSONArray(); bullets.forEach { o -> b.put(JSONObject().put("p", o.prompt).put("t", o.text).put("a", o.at)) }
        val g = JSONArray(); goals.forEach { o ->
            val sub = JSONArray(); o.subs.forEach { (t, d) -> sub.put(JSONObject().put("t", t).put("d", d)) }
            g.put(JSONObject().put("t", o.title).put("d", o.done).put("s", sub).put("at", o.doneAt))
        }
        val l = JSONArray(); lib.forEach { o -> l.put(JSONObject().put("i", o.icon).put("t", o.title).put("b", o.body).put("a", o.at)) }
        val c = JSONArray(); conns.forEach { o ->
            c.put(JSONObject().put("n", o.name).put("h", o.handle).put("c", o.connected).put("p", o.perm))
        }
        val s = JSONArray(); spaces.forEach { o -> s.put(JSONObject().put("n", o.name).put("st", o.status)) }
        val pz = JSONObject(); perms.forEach { (k, v) -> pz.put(k, v) }
        val ph = JSONArray(); permHistory.forEach { (a, b2, c2) ->
            ph.put(JSONObject().put("l", a).put("k", b2).put("a", c2))
        }
        val ca = JSONArray(); connActivity.forEach { (t, a) -> ca.put(JSONObject().put("t", t).put("a", a)) }
        prefs.edit().putString("bullets", b.toString()).putString("goals", g.toString())
            .putString("lib", l.toString()).putString("conns", c.toString())
            .putString("spaces", s.toString()).putString("perms", pz.toString())
            .putString("permHistory", ph.toString()).putString("connActivity", ca.toString())
            .putString("feedPrompt", feedPrompt).putString("linkName", linkName)
            .putInt("appMode", appMode).putInt("chatTheme", chatTheme).putBoolean("approval", agent.approvalRequired)
            .apply()
        persistSesi()
    }

    // callback OAuth: musesai://oauth-callback?code=..&state=.. (deep link di manifest)
    LaunchedEffect(Unit) {
        val act = ctx as? android.app.Activity
        val data = act?.intent?.data
        if (data != null && data.scheme == "musesai" && data.host == "oauth-callback") {
            val code = data.getQueryParameter("code").orEmpty()
            val st = data.getQueryParameter("state").orEmpty()
            val err = data.getQueryParameter("error").orEmpty()
            val vault = ctx.getSharedPreferences("oauth_vault", 0)
            val pending = vault.getString("pending_app", "").orEmpty()
            val savedState = vault.getString("state_$pending", "").orEmpty()
            if (err.isNotBlank()) {
                banner = "OAuth dibatalkan: $err"
            } else if (pending.isBlank() || code.isBlank()) {
                banner = "callback OAuth kosong — mulai dari Hubungkan"
            } else if (savedState.isBlank() || st != savedState) {
                banner = "state OAuth tidak cocok — abaikan, ulangi Hubungkan"
            } else {
                val verifier = vault.getString("verifier_$pending", "").orEmpty()
                val provId = OAuth.providerFor(pending)?.id ?: pending
                val cid = OAuth.clientIdProvider(ctx, provId).ifBlank { OAuth.clientId(ctx, pending) }
                dest = Dest.KONEKTOR
                banner = "menukar kode OAuth $pending…"
                OAuth.exchange(ctx, pending, cid, code, verifier)
                    .onSuccess {
                        if (conns.none { it.name == pending }) {
                            val desk = KATALOG_KONEKTOR.firstOrNull { it.nama == pending }?.desk.orEmpty()
                            conns.add(Connection(pending, desk, true))
                        } else {
                            val ix = conns.indexOfFirst { it.name == pending }
                            if (ix >= 0) conns[ix] = conns[ix].copy(connected = true)
                        }
                        connActivity.add("tersambung dengan $pending via OAuth" to System.currentTimeMillis())
                        persist()
                        banner = "tersambung dengan $pending"
                    }
                    .onFailure { banner = "OAuth gagal: ${it.message}" }
            }
            vault.edit().remove("pending_app").remove("state_$pending").remove("verifier_$pending").apply()
            act?.intent?.data = null
        }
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
                val reply = agent.step(base.trim(), key.trim(), model, withSkills("", skillInstruksi)) { ev ->
                    banner = ev
                    val icon = when {
                        ev.contains("membuka") -> R.drawable.ic_ms_language
                        ev.startsWith("click") -> R.drawable.ic_ms_touch_app
                        ev.startsWith("type_text") -> R.drawable.ic_ms_keyboard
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
        if ((text.isBlank() && lampiran.isEmpty()) || busy) return
        val uris = lampiran.toList(); lampiran.clear()
        val isi = text.ifBlank { if (uris.isNotEmpty()) "(terlampir ${uris.size} file)" else text }
        val lampiranTeks = uris.joinToString("\n") { "\n[lampiran: $it]" }
        // ponytail: satu gelembung user; URI pertama untuk label lampiran
        chat.add(Msg("user", isi, uri = uris.firstOrNull()?.toString()))
        agent.pushUser(isi + lampiranTeks)
        chatBySession[sessionId] = chat.toList()
        persistSesi()
        run(isi, false)
    }

    fun switchSession(id: Int) {
        chatBySession[sessionId] = chat.toList()
        sessionId = id
        chat.clear(); chat.addAll(chatBySession.getOrPut(id) { emptyList() })
        agent.reset()
        // ponytail: riwayat model dimuat ulang dari pesan sesi ini (tanpa tool_calls)
        chat.forEach { agent.pushMessage(it.role, it.text) }
        persistSesi()
    }
    fun newSession() {
        val id = (sessions.maxOrNull() ?: -1) + 1
        sessions.add(id)
        switchSession(id)
        dest = Dest.CHAT; riwayatOpen = false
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
                val subArr = o.optJSONArray("s")
                val subs = buildList {
                    if (subArr != null) for (j in 0 until subArr.length()) {
                        val s = subArr.getJSONObject(j)
                        add(s.optString("t") to s.optBoolean("d"))
                    }
                }
                goals.add(Goal(o.optString("t"), o.optBoolean("d"), subs, o.optLong("at")))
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
                conns.add(Connection(o.optString("n"), o.optString("h"), o.optBoolean("c"), o.optString("p", "Tanya")))
            }
        }
        runCatching {
            val s = JSONArray(prefs.getString("spaces", "[]"))
            for (i in 0 until s.length()) {
                val o = s.getJSONObject(i)
                spaces.add(Space(o.optString("n"), o.optString("st", "Rencana")))
            }
        }
        runCatching {
            val pz = JSONObject(prefs.getString("perms", "{}"))
            pz.keys().forEach { k -> perms[k] = pz.optString(k, "Tanya") }
        }
        runCatching {
            val ph = JSONArray(prefs.getString("permHistory", "[]"))
            for (i in 0 until ph.length()) {
                val o = ph.getJSONObject(i)
                permHistory.add(Triple(o.optString("l"), o.optString("k"), o.optLong("a")))
            }
        }
        runCatching {
            val ca = JSONArray(prefs.getString("connActivity", "[]"))
            for (i in 0 until ca.length()) {
                val o = ca.getJSONObject(i)
                connActivity.add(o.optString("t") to o.optLong("a"))
            }
        }
        runCatching {
            val all = JSONObject(prefs.getString("chatSessions", "{}"))
            all.keys().forEach { k ->
                val arr = JSONArray(all.optString(k, "[]"))
                val list = mutableListOf<Msg>()
                for (i in 0 until arr.length()) { val o = arr.getJSONObject(i)
                    list.add(Msg(o.optString("r"), o.optString("t"), o.optLong("a"), o.optString("u").ifBlank { null })) }
                val id = k.removePrefix("s").toIntOrNull() ?: 0
                chatBySession[id] = list
            }
            val meta = JSONArray(prefs.getString("sessionMeta", "[]"))
            for (i in 0 until meta.length()) sessions.add(meta.getJSONObject(i).optInt("id"))
            sessionId = prefs.getInt("sessionId", 0)
            if (sessions.isEmpty()) { sessions.add(sessionId); chatBySession.getOrPut(sessionId) { emptyList() } }
            val cur = chatBySession[sessionId]
            if (cur != null) { chat.clear(); chat.addAll(cur) }
        }
        runCatching {
            val f = File(ctx2.filesDir, "user_avatar.png")
            if (f.exists()) avatarBmp = BitmapFactory.decodeFile(f.absolutePath)
        }
        agent.approvalRequired = prefs.getBoolean("approval", agent.approvalRequired)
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

    if (!authDone) {
        Box(Modifier.fillMaxSize().background(T.bgDeep).windowInsetsPadding(WindowInsets.statusBars)) {
            AuthScreen { authDone = true }
        }
        return
    }
    if (appLockOn) {
        var unlocked by remember { mutableStateOf(false) }
        if (!unlocked) {
            Box(Modifier.fillMaxSize().background(T.bgDeep), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.ic_ms_fingerprint), null, colorFilter = ColorFilter.tint(T.text2), modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("MusesAI terkunci", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
                    Text("ketuk untuk membuka (kunci biometrik sistem menyusul)", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                    PillBtn("Buka kunci", true, R.drawable.ic_ms_lock) { unlocked = true }
                }
            }
            return
        }
    }
    Box(Modifier.fillMaxSize()) {
        // Browser: di bawah status bar, di atas tombol bawah. Kecil = 62% tinggi dengan handle; besar = hampir penuh (tetap hormati inset).
        val browserMod = if (screen == 2 && !browserBig) Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.62f)
            else Modifier.fillMaxSize()
        AndroidView(
            factory = { c -> WebView(c).apply { setBackgroundColor(0xFF05040C.toInt()); agent.attach(this) } },
            modifier = browserMod.windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)
        )

        if (screen != 2) Box(Modifier.fillMaxSize().background(T.ink)) {
            MeshGradient()
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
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
                        // --- layar bertumpuk (mengikuti layar Muse) ---
                        riwayatOpen -> RiwayatPane(
                            sesi = sessions.map { id -> id to (chatBySession[id]?.maxOfOrNull { it.at } ?: 0L) },
                            judulAktif = { chat.lastOrNull { it.role == "user" }?.text.orEmpty() },
                            onPick = { id -> riwayatOpen = false; switchSession(id); "" },
                            onNew = { newSession() },
                            onDelete = { id ->
                                chatBySession.remove(id); sessions.remove(id)
                                if (id == sessionId) { val n = sessions.firstOrNull() ?: 0; if (sessions.isEmpty()) sessions.add(0); switchSession(n) }
                                persistSesi()
                            },
                            onBack = { riwayatOpen = false }
                        )
                        dest == Dest.SKILL -> SkillPane(skillAktif.toList(), onToggle = { n ->
                            if (n in skillAktif) skillAktif.remove(n) else skillAktif.add(n)
                            skillInstruksi = skillInstruction(skillAktif.toList())
                        })
                        dest == Dest.TOOLS -> ToolsPane(toolsAktif.toList(), onToggle = { n ->
                            if (n in toolsAktif) toolsAktif.remove(n) else toolsAktif.add(n)
                            agent.toolsAktif = toolsAktif.toSet()
                        })
                        permScreen -> PermissionsPane(
                            modes = perms,
                            history = permHistory,
                            task = chat.lastOrNull { it.role == "user" }?.text.orEmpty(),
                            approvalOn = agent.approvalRequired,
                            onMode = { d, m -> perms[d] = m; persist() },
                            onApproval = { agent.approvalRequired = it; save() },
                            onHistory = { histOpen = true },
                            onTask = { taskOpen = true },
                            onBack = { permScreen = false }
                        )
                        openArtifact != null -> ArtifactDetailPane(
                            openArtifact!!,
                            onBack = { openArtifact = null },
                            onDelete = {
                                val idx = lib.indexOf(openArtifact)
                                if (idx >= 0) lib.removeAt(idx)
                                openArtifact = null
                                persist()
                                banner = "artefak dihapus"
                            },
                            onShare = { bagikan(ctx, openArtifact!!.title, openArtifact!!.body) }
                        )
                        completedOpen -> GoalsCompletedPane(goals) { completedOpen = false }
                        openGoal != null && openGoal!! < goals.size -> GoalDetailPane(
                            goal = goals[openGoal!!],
                            artifacts = lib,
                            onBack = { openGoal = null },
                            onAddSub = { t ->
                                val i = openGoal!!
                                goals[i] = goals[i].copy(subs = goals[i].subs + (t to false))
                                persist()
                            },
                            onToggleSub = { s ->
                                val i = openGoal!!
                                val subs = goals[i].subs.toMutableList()
                                subs[s] = subs[s].first to !subs[s].second
                                goals[i] = goals[i].copy(subs = subs)
                                persist()
                            },
                            onDeleteSub = { s ->
                                val i = openGoal!!
                                goals[i] = goals[i].copy(subs = goals[i].subs.filterIndexed { k, _ -> k != s })
                                persist()
                            },
                            onOpenArtifact = { a -> openArtifact = a }
                        )
                        screen == 1 -> SettingsScreen(
                            base, key, model, models, banner ?: "", agent.approvalRequired,
                            appMode, chatTheme, permHistory.size, conns.count { it.connected }, 0,
                            appLockOn, setStep, confirmErase,
                            onBase = { base = it }, onKey = { key = it },
                            onModel = { model = it; save() }, onLoad = { loadModels() },
                            onApproval = { agent.approvalRequired = it; save() },
                            onMode = { appMode = it; persist() },
                            onTheme = { chatTheme = it; persist() },
                            onPerms = { permScreen = true },
                    onStep = { s ->
                        when (s) {
                            SetStep.PERMISSIONS -> permScreen = true
                            SetStep.CONNECTORS -> { screen = 0; dest = Dest.KONEKTOR }
                            else -> {}
                        }
                    },
                    onSetStep = { setStep = it },
                            onLock = { b -> appLockOn = b; prefs.edit().putBoolean("appLock", b).apply(); banner = if (b) "kunci aplikasi aktif (berlaku setelah restart)" else "kunci aplikasi mati" },
                            onNotice = { banner = it },
                            onConfirmErase = { confirmErase = it },
                            onErase = {
                                prefs.edit().clear().apply(); ctx.getSharedPreferences("oauth_vault", 0).edit().clear().apply()
                                runCatching { File(ctx.filesDir, "vault.enc").delete() }
                                chat.clear(); acts.clear(); bullets.clear(); goals.clear(); lib.clear(); conns.clear(); spaces.clear()
                                sessions.clear(); chatBySession.clear(); perms.clear(); permHistory.clear(); connActivity.clear()
                                base = ""; key = ""; model = ""; confirmErase = false; setStep = null; screen = 0; dest = Dest.CHAT; banner = "data dihapus — mulai baru"
                            },
                            onLogout = {
                                Auth.logOut(ctx); authDone = false
                                chatBySession.clear(); sessions.clear(); sessions.add(0); sessionId = 0; chat.clear(); acts.clear(); agent.reset(); persistSesi()
                                setStep = null; screen = 0; dest = Dest.CHAT; banner = "keluar — sesi lokal dibersihkan"
                            },
                            onExport = { txt -> salin(ctx, txt); banner = "data diekspor (JSON disalin)" },
                            onClientId = { provId -> clientIdFor = provId },
                            onBack = { screen = 0; save() },
                            onReset = { agent.reset(); chat.clear(); acts.clear(); chatBySession[sessionId] = emptyList(); persistSesi(); banner = "percakapan baru" }
                        )
                        dest == Dest.CHAT -> ChatTab(
                            chat, acts, thumb, human, agent.pendingAction, agent.lastUrl, agent.lastTitle,
                            listState, busy, chatTheme, avatarBmp, agentAvatar,
                            onOpenBrowser = { screen = 2 },
                            onTakeOver = { screen = 2; human = true; agent.human.set(true) },
                            onUse = { input = it; dest = Dest.CHAT },
                            onApprove = { agent.decide(true) },
                            onReject = { agent.decide(false) },
                            onMsgMenu = { i -> msgIdx = i },
                            onSources = { sourcesOpen = true }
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
                        dest == Dest.IDE -> IdeTab(
                            SEED_IDEAS,
                            onUse = { text -> input = text; dest = Dest.CHAT },
                            onOpen = { idea -> ideaOpen = idea }
                        )
                        dest == Dest.SASARAN || dest == Dest.GALERI -> Column(Modifier.fillMaxSize()) {
                            if (dest == Dest.SASARAN || dest == Dest.GALERI) {
                                SubTabs(listOf("Sasaran", "Galeri"), if (dest == Dest.SASARAN) 0 else 1) { i ->
                                    dest = if (i == 0) Dest.SASARAN else Dest.GALERI
                                }
                            }
                            Box(Modifier.weight(1f).fillMaxWidth().padding(top = 10.dp)) {
                                if (dest == Dest.SASARAN) GoalsPane(
                                    goals = goals,
                                    onAdd = { t -> goals.add(Goal(t, false)); persist() },
                                    onToggle = { i ->
                                        val g = goals[i]
                                        goals[i] = g.copy(
                                            done = !g.done,
                                            doneAt = if (!g.done) System.currentTimeMillis() else 0L
                                        )
                                        persist()
                                    },
                                    onDelete = { i -> goals.removeAt(i); persist() },
                                    onRename = { i, t -> goals[i] = goals[i].copy(title = t); persist() },
                                    onOpen = { i -> openGoal = i },
                                    onCompleted = { completedOpen = true }
                                ) else GaleriPane(
                                    lib, galeriGrid,
                                    onMode = { galeriGrid = it },
                                    onOpen = { a -> openArtifact = a },
                                    onDelete = { i -> lib.removeAt(i); persist() }
                                )
                            }
                        }
                        dest == Dest.KONEKTOR -> KonektorTab(
                            conns, spaces, connActivity.size,
                            onMenu = { i -> connMenuIdx = i },
                            onAdd = { connAdd = true },
                            onActivity = { connActOpen = true },
                            onSpaceMenu = { i -> spaceMenuIdx = i },
                            onConnectApp = { nama, desk, _ ->
                                val app = KATALOG_KONEKTOR.firstOrNull { it.nama == nama }
                                if (app == null) {
                                    banner = "aplikasi tidak dikenal: $nama"
                                } else if (nama == "Browser (bawaan)") {
                                    if (conns.none { it.name == nama }) conns.add(Connection(nama, desk, true))
                                    else { val ix = conns.indexOfFirst { it.name == nama }; if (ix >= 0) conns[ix] = conns[ix].copy(connected = true) }
                                    connActivity.add("tersambung dengan $nama" to System.currentTimeMillis())
                                    persist(); banner = "tersambung dengan $nama"
                                } else {
                                    consentApp = app
                                }
                            }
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
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().imePadding()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Pal.fadeEnd.value)))
            ) {
                if (dest == Dest.CHAT && screen == 0) {
                    Composer(
                        input = input,
                        onInput = { input = it },
                        busy = busy,
                        lampiran = lampiran.toList(),
                        onLampiran = { ku -> lampiran.add(ku) },
                        onHapusLampiran = { u -> lampiran.remove(u) },
                        onSend = { send(input); input = "" },
                        onStop = { stop() },
                        onAvatar = { avatarBmp = it },
                        agentAvatarKiri = agentAvatar,
                        onMic = {
                            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                            }
                            runCatching { recognizer.launch(i) }.onFailure { banner = "tidak ada pengenal suara" }
                        }
                    )
                }
            }


            // --- OAuth konektor: consent -> Custom Tab / client ID (tidak pernah klaim palsu) ---
            consentApp?.let { app ->
                ConnectorConsentSheet(
                    app = app,
                    sudahKonfig = OAuth.clientIdProvider(ctx, OAuth.providerFor(app.nama)?.id ?: app.nama).isNotBlank(),
                    onClose = { consentApp = null },
                    onLanjut = {
                        // ponytail: konektor bawaan = login di WebView bersama (LocalConnectorConsent asli). OAuth Client ID hanya kustom.
                        val target = app
                        consentApp = null
                        val site = situsUntuk(target.nama).ifBlank { target.situs }
                        loginApp = target.nama
                        human = true; agent.human.set(true)
                        screen = 2
                        scope.launch { agent.load(site.ifBlank { "https://www.google.com" }) }
                        banner = "login ${target.nama} — masuk di browser, lalu Selesai login"
                    }
                )
            }
            if (clientIdFor.isNotBlank()) {
                val provId = clientIdFor
                ConnectorClientIdSheet(provId, OAuth.clientIdProvider(ctx, provId), onClose = { clientIdFor = "" }, onSimpan = { v ->
                    OAuth.saveClientId(ctx, provId, v)
                    clientIdFor = ""
                    banner = if (v.isBlank()) "Client ID $provId dihapus" else "Client ID $provId tersimpan"
                })
            }

            // --- sheet-sheet Muse (ide, pesan, sumber, izin, konektor, ruang) ---
            ideaOpen?.let { idea ->
                IdeaDetailSheet(
                    idea,
                    onClose = { ideaOpen = null },
                    onRun = {
                        ideaOpen = null
                        input = idea.title + ". " + idea.body
                        dest = Dest.CHAT
                        send(input)
                        input = ""
                    },
                    onHide = {
                        ideaOpen = null
                        banner = "ide disembunyikan"
                    }
                )
            }
            if (ideaMenu) IdeaMenuSheet(
                onClose = { ideaMenu = false },
                onMore = { banner = "akan menampilkan lebih banyak ide seperti ini" },
                onHide = { ideaMenu = false; banner = "ide disembunyikan" },
                onReport = { ideaReport = true }
            )
            if (ideaReport) IdeaReportSheet(
                onClose = { ideaReport = false; ideaMenu = false },
                onSend = { alasan -> ideaReport = false; ideaMenu = false; banner = "laporan terkirim: $alasan" }
            )

            msgIdx?.let { i ->
                val m = chat.getOrNull(i)
                if (m == null) msgIdx = null else MessageActionSheet(
                    isUser = m.role == "user",
                    onClose = { msgIdx = null },
                    onCopy = { salin(ctx, m.text); banner = "pesan disalin" },
                    onReact = { r -> banner = "reaksi $r dikirim" },
                    onUnsend = {
                        if (i < chat.size) chat.removeAt(i)
                        persistSesi()
                        banner = "pesan dibatalkan"
                    },
                    onSources = { sourcesOpen = true }
                )
            }
            if (sourcesOpen) SourcesSheet(agent.lastUrl, acts) { sourcesOpen = false }
            if (histOpen) PermHistorySheet(permHistory) { histOpen = false }
            if (taskOpen) TaskSheet(chat.lastOrNull { it.role == "user" }?.text.orEmpty(), acts) { taskOpen = false }

            if (connAdd) ConnAddSheet(
                onClose = { connAdd = false },
                onAdd = { n, h, p ->
                    conns.add(Connection(n, h, false, p))
                    connActivity.add("menambahkan koneksi $n (izin $p)" to System.currentTimeMillis())
                    persist()
                    connAdd = false
                    banner = "koneksi $n ditambahkan"
                }
            )
            connMenuIdx?.let { i ->
                val c = conns.getOrNull(i)
                if (c == null) connMenuIdx = null else ConnMenuSheet(
                    c,
                    onClose = { connMenuIdx = null },
                    onToggle = {
                        val nowConnected = !conns[i].connected
                        conns[i] = conns[i].copy(connected = nowConnected)
                        if (!nowConnected) {
                            scope.launch { OAuth.revoke(ctx, c.name) }
                            connActivity.add("memutuskan ${c.name} (token OAuth dicabut)" to System.currentTimeMillis())
                        } else {
                            connActivity.add("tersambung dengan ${c.name}" to System.currentTimeMillis())
                        }
                        persist()
                    },
                    onPerm = { connPermIdx = i },
                    onShare = { connShareIdx = i },
                    onRemove = {
                        scope.launch { OAuth.revoke(ctx, c.name) }
                        conns.removeAt(i)
                        connMenuIdx = null
                        permHistory.add(Triple("Hapus koneksi ${c.name}", "Disetujui", System.currentTimeMillis()))
                        persist()
                        banner = "koneksi dihapus"
                    }
                )
            }
            connPermIdx?.let { i ->
                val c = conns.getOrNull(i)
                if (c == null) connPermIdx = null else ConnPermSheet(
                    c,
                    onClose = { connPermIdx = null },
                    onPick = { m ->
                        conns[i] = conns[i].copy(perm = m)
                        connActivity.add("izin ${c.name} diubah ke $m" to System.currentTimeMillis())
                        persist()
                    }
                )
            }
            connShareIdx?.let { i ->
                val c = conns.getOrNull(i)
                if (c == null) connShareIdx = null else ConnShareSheet(
                    c, tautanUndangan(c.name),
                    onClose = { connShareIdx = null },
                    onCopy = {
                        salin(ctx, tautanUndangan(c.name))
                        connActivity.add("membagikan tautan undangan ke ${c.name}" to System.currentTimeMillis())
                        persist()
                        banner = "tautan disalin"
                    }
                )
            }
            if (connActOpen) ConnActivitySheet(connActivity) { connActOpen = false }

            spaceMenuIdx?.let { i ->
                val s = spaces.getOrNull(i)
                if (s == null) spaceMenuIdx = null else SpaceMenuSheet(
                    s,
                    onClose = { spaceMenuIdx = null },
                    onRename = { banner = "ubah nama ruang (tahan lama: ${s.name})" },
                    onShare = {
                        salin(ctx, tautanUndangan(s.name))
                        banner = "tautan ruang disalin"
                    },
                    onLeave = {
                        spaces.removeAt(i)
                        persist()
                        banner = "keluar dari ruang ${s.name}"
                    }
                )
            }

            sheet?.let { kind ->
                when (kind) {
                    "skill" -> SkillPane(skillAktif.toList(), onToggle = { n ->
                        if (n in skillAktif) skillAktif.remove(n) else skillAktif.add(n)
                        skillInstruksi = skillInstruction(skillAktif.toList())
                        sheet = null
                    }) { sheet = null }
                    "tools" -> ToolsPane(toolsAktif.toList(), onToggle = { n ->
                        if (n in toolsAktif) toolsAktif.remove(n) else toolsAktif.add(n)
                        agent.toolsAktif = toolsAktif.toSet(); sheet = null
                    }) { sheet = null }
                }
            }

            SidePanel(
                open = drawer,
                current = dest,
                query = query,
                onQuery = { query = it },
                onPick = { d ->
                    if (d == Dest.RIWAYAT) { riwayatOpen = true; drawer = false }
                    else { dest = d; screen = 0; drawer = false; if (d == Dest.CHAT) riwayatOpen = false }
                },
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
            Box(Modifier.fillMaxWidth().align(if (browserBig) Alignment.TopCenter else Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.statusBars).windowInsetsPadding(WindowInsets.navigationBars)) {
                BrowserScreen(
                    agent.lastUrl, human,
                    loginApp, browserBig,
                    { browserBig = !browserBig },
                    { human = !human; agent.human.set(human) },
                    { scope.launch { thumb = agent.capture(); screen = 0 } },
                    {
                        val done = loginApp
                        loginApp = null; human = false; agent.human.set(false)
                        if (done != null) {
                            if (conns.none { it.name == done }) conns.add(Connection(done, KATALOG_KONEKTOR.firstOrNull { it.nama == done }?.desk.orEmpty(), true))
                            else { val ix = conns.indexOfFirst { it.name == done }; if (ix >= 0) conns[ix] = conns[ix].copy(connected = true) }
                            connActivity.add("login selesai: $done (sesi browser bersama)" to System.currentTimeMillis())
                            persist(); banner = "terhubung dengan $done"
                        }
                        screen = 0
                    }
                )
            }
        }
    }
}

@Composable
private fun Header(model: String, human: Boolean, busy: Boolean, onMenu: () -> Unit, onModel: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(T.surfLow.copy(alpha = 0.55f), Color.Transparent)))
            .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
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
                    modifier = Modifier.width(64.dp), overflow = TextOverflow.Ellipsis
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


private fun skillInstruction(aktif: List<String>): String {
    if (aktif.isEmpty()) return ""
    val bagian = aktif.mapNotNull {
        when (it) {
            "Browser" -> "gunakan browser HP untuk membuka halaman, membaca, klik, dan mengisi"
            "Riset" -> "baca halaman sumber sebelum menyimpulkan; kutip URL dan judul"
            "Formulir" -> "isi formulir hanya dengan data dari prompt, lalu minta izin sebelum mengirim"
            "Banding Harga" -> "bandingkan harga dari halaman yang benar-benar dibuka, jangan menebak"
            "Media" -> "ambil tangkapan layar halaman dan jadikan hasil di Galeri bila relevan"
            else -> null
        }
    }
    return "Skill aktif: " + bagian.joinToString("; ") + "."
}

private fun withSkills(instruction: String, skills: String): String =
    if (skills.isBlank()) instruction else instruction.trimEnd() + "\n\n" + skills

// ---------------------------------------------------------------- SKILL & TOOLS (Muse: skill/tools agen)
@Composable
fun SkillPane(aktif: List<String>, onToggle: (String) -> Unit, onClose: (() -> Unit)? = null) {
    val semua = listOf(
        "Browser" to "buka halaman, klik, isi formulir",
        "Riset" to "baca halaman lalu rangkum",
        "Formulir" to "isi & kirim formulir web",
        "Banding Harga" to "cek harga di beberapa toko",
        "Media" to "ambil tangkapan layar & pratinjau"
    )
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onClose != null) IconTap(R.drawable.ic_ms_close, "tutup", T.text, 18.dp) { onClose() }
            Spacer(Modifier.width(6.dp))
            Text("Skill agen", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = T.edge, end = T.edge, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)) {
            items(semua) { (nama, desk) ->
                val on = nama in aktif
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = T.cardPad, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_ms_auto_awesome), null,
                            colorFilter = ColorFilter.tint(if (on) T.ok else T.text3), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(nama, fontSize = T.body, fontWeight = FontWeight.SemiBold, color = T.text)
                            Text(desk, fontSize = T.meta, color = T.text2)
                        }
                        PillBtn(if (on) "aktif" else "mati", on) { onToggle(nama) }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolsPane(aktif: List<String>, onToggle: (String) -> Unit, onClose: (() -> Unit)? = null) {
    val semua = listOf("open_url", "read_page", "click_text", "click_xy", "type_text", "press_key")
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onClose != null) IconTap(R.drawable.ic_ms_close, "tutup", T.text, 18.dp) { onClose() }
            Spacer(Modifier.width(6.dp))
            Text("Tools agen", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = T.edge, end = T.edge, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(T.gap)) {
            items(semua) { nama ->
                val on = nama in aktif
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = T.cardPad, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.ic_ms_terminal), null,
                            colorFilter = ColorFilter.tint(if (on) T.ok else T.text3), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(11.dp))
                        Text(nama, fontSize = T.body, fontWeight = FontWeight.SemiBold, color = T.text, modifier = Modifier.weight(1f))
                        PillBtn(if (on) "aktif" else "mati", on) { onToggle(nama) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Composer(
    input: String, onInput: (String) -> Unit, busy: Boolean,
    lampiran: List<Uri>, onLampiran: (Uri) -> Unit, onHapusLampiran: (Uri) -> Unit,
    onSend: () -> Unit, onStop: () -> Unit,
    onAvatar: (Bitmap) -> Unit, agentAvatarKiri: Int,
    onMic: () -> Unit
) {
    val ctx = LocalContext.current
    var sheetLampiran by remember { mutableStateOf(false) }
    val pemilih = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onLampiran(uri)
    }
    val kamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            runCatching {
                val u = Uri.fromFile(File(ctx.cacheDir, "kamera_${System.currentTimeMillis()}.jpg"))
                FileOutputStream(File(u.path!!)).use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                onLampiran(u)
            }
        }
    }
    val avatarPemilih = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) runCatching {
            ctx.contentResolver.openInputStream(uri)?.use { ins ->
                val bmp = BitmapFactory.decodeStream(ins)
                if (bmp != null) {
                    val out = File(ctx.filesDir, "user_avatar.png")
                    FileOutputStream(out).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    onAvatar(BitmapFactory.decodeFile(out.absolutePath))
                }
            }
        }
    }
    Column(Modifier.fillMaxWidth()) {
        if (lampiran.isNotEmpty()) Row(
            Modifier.fillMaxWidth().padding(horizontal = T.edge, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            lampiran.forEach { u ->
                Row(Modifier.clip(RoundedCornerShape(14.dp)).background(Pal.chipFill.value)
                    .border(1.dp, T.hairlineSoft, RoundedCornerShape(14.dp)).padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(u.lastPathSegment?.take(18) ?: "file", fontSize = T.meta, color = T.text2,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp))
                    IconTap(R.drawable.ic_ms_close, "hapus lampiran", T.err, 13.dp) { onHapusLampiran(u) }
                }
            }
        }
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
                // tombol (+) : lampiran sungguhan (foto/kamera/video/file)
                Box {
                    IconTap(R.drawable.ic_ms_add, "lampiran", T.text3, 18.dp) { sheetLampiran = true }
                    if (sheetLampiran) LampiranSheet(
                        onFoto = { sheetLampiran = false; pemilih.launch("image/*") },
                        onKamera = { sheetLampiran = false; kamera.launch(null) },
                        onVideo = { sheetLampiran = false; pemilih.launch("video/*") },
                        onFile = { sheetLampiran = false; pemilih.launch("*/*") },
                        onAvatarSaya = { sheetLampiran = false; avatarPemilih.launch("image/*") },
                        onDismiss = { sheetLampiran = false }
                    )
                }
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
                    Box(Modifier.size(40.dp).clip(CircleShape).background(T.accent), contentAlignment = Alignment.Center) {
                        if (busy) Box(Modifier.size(11.dp).clip(RoundedCornerShape(3.dp)).background(T.onAcc))
                        else Image(painterResource(R.drawable.ic_ms_arrow_upward), "kirim",
                            colorFilter = ColorFilter.tint(T.onAcc), modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}


@Composable
private fun LampiranSheet(
    onFoto: () -> Unit, onKamera: () -> Unit, onVideo: () -> Unit,
    onFile: () -> Unit, onAvatarSaya: () -> Unit, onDismiss: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(T.scrim).clickable(onClick = onDismiss), contentAlignment = Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp).clickable(onClick = {})
                .clip(RoundedCornerShape(26.dp)).background(T.bannerBrush)
                .border(1.dp, T.hairline, RoundedCornerShape(26.dp)).padding(14.dp)
        ) {
            Text("Lampiran", fontSize = T.title, fontWeight = FontWeight.SemiBold, color = T.text)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LampiranTile(R.drawable.ic_ms_photo_library, "Foto", onFoto, Modifier.weight(1f))
                LampiranTile(R.drawable.ic_ms_photo_camera, "Kamera", onKamera, Modifier.weight(1f))
                LampiranTile(R.drawable.ic_ms_videocam, "Video", onVideo, Modifier.weight(1f))
                LampiranTile(R.drawable.ic_ms_folder, "File", onFile, Modifier.weight(1f))
            }
            RowAction(R.drawable.ic_ms_person, "Ganti avatar saya") { onAvatarSaya() }
            RowAction(R.drawable.ic_ms_close, "Tutup") { onDismiss() }
        }
    }
}

@Composable
private fun LampiranTile(icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Pressable(onClick = onClick, modifier = modifier, radius = 18.dp, minSize = 64.dp) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Pal.chipFill.value)
            .border(1.dp, T.hairlineSoft, RoundedCornerShape(18.dp)).padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(icon), label, colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = T.meta, color = T.text)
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
private fun AvatarSaya(bmp: Bitmap?) {
    Box(
        Modifier.size(30.dp).clip(CircleShape)
            .background(if (bmp == null) Brush.linearGradient(listOf(Color(0xFF0A7BEA), Color(0xFF0A5BC7))) else Brush.linearGradient(listOf(Color(0xFF202020), Color(0xFF141414))))
            .border(1.dp, T.hairline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) Image(bmp.asImageBitmap(), "avatar saya", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Image(painterResource(R.drawable.ic_ms_person), "avatar saya",
            colorFilter = ColorFilter.tint(Color.White), modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun AvatarAgent(kind: Int) {
    Box(
        Modifier.size(30.dp).clip(CircleShape)
            .background(T.accentSoft).border(1.dp, T.hairline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val icon = when (kind) { 2 -> R.drawable.ic_ms_smart_toy; 3 -> R.drawable.ic_ms_language; else -> R.drawable.ic_ms_auto_awesome }
        Image(painterResource(icon), "avatar agen", colorFilter = ColorFilter.tint(T.acc3), modifier = Modifier.size(17.dp))
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ChatTab(
    chat: List<Msg>, acts: List<Act>, thumb: Bitmap?, human: Boolean, pending: String?,
    lastUrl: String, lastTitle: String, listState: androidx.compose.foundation.lazy.LazyListState,
    busy: Boolean, chatTheme: Int, avatarBmp: Bitmap?, agentAvatar: Int,
    onOpenBrowser: () -> Unit, onTakeOver: () -> Unit,
    onUse: (String) -> Unit, onApprove: () -> Unit, onReject: () -> Unit,
    onMsgMenu: (Int) -> Unit, onSources: () -> Unit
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
                    "Ada yang bisa saya kerjakan?", fontSize = T.title,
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
            val fmt = java.text.SimpleDateFormat("HH:mm", java.util.Locale("id", "ID"))
            val jam = fmt.format(java.util.Date(m.at))
            Appear(keys = idx) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Top
                ) {
                    if (!mine) {
                        AvatarAgent(agentAvatar)
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(
                        Modifier.fillMaxWidth(if (mine) 0.82f else 0.75f),
                        horizontalAlignment = if (mine) Alignment.End else Alignment.Start
                    ) {
                        Row(
                            Modifier.combinedClickable(
                                onClick = {},
                                onLongClick = { onMsgMenu(idx) }
                            )
                            .clip(if (mine) RoundedCornerShape(22.dp, 22.dp, 8.dp, 22.dp) else RoundedCornerShape(22.dp))
                            .background(
                                if (m.role == "error") Brush.linearGradient(listOf(T.err, T.warn))
                                else if (mine) bubbleBrush(chatTheme)
                                else Brush.verticalGradient(listOf(Color(0xFF202020), Color(0xFF161616)))
                            )
                            .border(1.dp, if (mine) Color.Transparent else T.hairlineSoft,
                                if (mine) RoundedCornerShape(22.dp, 22.dp, 8.dp, 22.dp) else RoundedCornerShape(22.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f, fill = false)) {
                                if (m.uri != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painterResource(R.drawable.ic_ms_attach_file), "lampiran",
                                            colorFilter = ColorFilter.tint(if (mine) Color.White.copy(alpha = 0.9f) else T.acc3),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            m.uri.substringAfterLast('/').take(40),
                                            fontSize = T.meta,
                                            color = if (mine) Color.White.copy(alpha = 0.9f) else T.acc3
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                                Text(
                                    m.text,
                                    fontSize = T.body,
                                    lineHeight = 20.sp,
                                    color = when {
                                        m.role == "error" -> Color(0xFF2A0A0A)
                                        mine -> Color.White
                                        else -> T.text
                                    }
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                jam, fontSize = T.meta,
                                color = if (mine) Color.White.copy(alpha = 0.75f) else T.text3
                            )
                        }
                        Text(
                            if (mine) "Kamu · $jam" else "MusesAI · $jam",
                            fontSize = T.meta, color = T.text3,
                            modifier = Modifier.padding(top = 3.dp, start = if (mine) 0.dp else 4.dp)
                        )
                    }
                    if (mine) {
                        Spacer(Modifier.width(8.dp))
                        AvatarSaya(avatarBmp)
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
                        painterResource(if (human) R.drawable.ic_ms_warning else R.drawable.ic_ms_language), null,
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
                        painterResource(R.drawable.ic_ms_web), null,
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
                PillBtn("Ambil alih", true, R.drawable.ic_ms_touch_app) { onTake() }
                Spacer(Modifier.width(8.dp))
                PillBtn("Layar penuh", false, R.drawable.ic_ms_open_in_full) { onOpen() }
            }
        }
    }
}

@Composable
private fun BrowserScreen(url: String, human: Boolean, loginApp: String? = null, big: Boolean = false, onExpand: () -> Unit = {}, onToggle: () -> Unit, onBack: () -> Unit, onLoginDone: () -> Unit = {}) {
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xF21E293B), Color(0xD9101A33))))
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
    if (!big) Box(Modifier.fillMaxWidth().padding(bottom = 4.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.width(36.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(T.text3.copy(alpha = 0.6f)))
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconTap(R.drawable.ic_ms_close, "tutup browser", T.text, 18.dp) { onBack() }
        Text(
            url.ifBlank { "belum ada halaman" }, fontSize = T.meta, color = T.text2,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        IconTap(if (big) R.drawable.ic_ms_close_fullscreen else R.drawable.ic_ms_open_in_full, if (big) "perkecil browser" else "perbesar browser", T.text, 18.dp) { onExpand() }
        Spacer(Modifier.width(4.dp))
        if (loginApp != null) PillBtn("Selesai", true, R.drawable.ic_ms_check) { onLoginDone() }
        Spacer(Modifier.width(4.dp))
        PillBtn(if (human) "Kamu" else "Agen", true) { onToggle() }
    }
    }
}

@Composable
private fun SettingsScreen(
    base: String, key: String, model: String, models: List<String>, status: String, approval: Boolean,
    appMode: Int, chatTheme: Int, permCount: Int, connCount: Int, vaultCount: Int,
    appLockOn: Boolean, setStep: SetStep?, confirmErase: Boolean,
    onBase: (String) -> Unit, onKey: (String) -> Unit, onModel: (String) -> Unit,
    onLoad: () -> Unit, onApproval: (Boolean) -> Unit, onMode: (Int) -> Unit,
    onTheme: (Int) -> Unit, onPerms: () -> Unit, onStep: (SetStep) -> Unit, onSetStep: (SetStep?) -> Unit,
    onLock: (Boolean) -> Unit, onNotice: (String) -> Unit, onErase: () -> Unit, onConfirmErase: (Boolean) -> Unit,
    onLogout: () -> Unit, onExport: (String) -> Unit,
    onBack: () -> Unit, onReset: () -> Unit,
    onClientId: (String) -> Unit
) {
    when (setStep) {
        SetStep.SUBSCRIPTION -> SubscriptionPane { onSetStep(null) }
        SetStep.WALLET -> WalletPane(onBack = { onSetStep(null) }, onNotice = onNotice)
        SetStep.SECURE -> SecurePane(onBack = { onSetStep(null) }, onNotice = onNotice)
        SetStep.CHANNELS -> ChannelsPane(onBack = { onSetStep(null) }, onNotice = onNotice)
        SetStep.DEVICES -> DevicesPane(onBack = { onSetStep(null) }, onNotice = onNotice)
        SetStep.NOTIFICATIONS -> NotificationsPane(onBack = { onSetStep(null) }, onNotice = onNotice)
        SetStep.APPLOCK -> AppLockPane(appLockOn, onLock, onNotice) { onSetStep(null) }
        SetStep.DEFAULT_ASST -> DefaultAssistantPane(onBack = { onSetStep(null) }, onNotice = onNotice)
        SetStep.DATA -> DataPane(onBack = { onSetStep(null) }, onErase = { onConfirmErase(true) }, onExport = onExport)
        SetStep.LEGAL -> LegalPane(onBack = { onSetStep(null) }, onNotice = onNotice)
        SetStep.LOGOUT -> LogoutPane(sessionsCountVault(LocalContext.current), onBack = { onSetStep(null) }, onLogout = onLogout)
        SetStep.APPEARANCE -> appearancePane(appMode, chatTheme, onMode, onTheme) { onSetStep(null) }
        SetStep.CONNECTORS, SetStep.PERMISSIONS -> { onStep(setStep); onSetStep(null) }
        null, SetStep.HUB -> SetelanHub(
            providerStatus = status.ifBlank { if (models.isEmpty()) "Provider belum dimuat" else "${models.size} model · $model" },
            permCount = permCount, connCount = connCount, vaultCount = vaultCount,
            onStep = { s ->
                when (s) {
                    SetStep.PERMISSIONS -> onPerms()
                    SetStep.CONNECTORS -> onStep(s)
                    else -> onSetStep(s)
                }
            },
            onBack = onBack,
            extra = { ProviderSection(base, key, model, models, status, approval, onBase, onKey, onModel, onLoad, onApproval, onClientId); Spacer(Modifier.height(12.dp)) }
        )
    }
    if (confirmErase) {
        GlassModal("Hapus semua data?", onDismiss = { onConfirmErase(false) }) {
            Text("Obrolan, sasaran, artefak, koneksi, kunci, sesi, dan vault kredensial di HP ini dihapus. Tindakan ini tidak bisa dibatalkan.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(bottom = 12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                PillBtn("Batal", false) { onConfirmErase(false) }
                Spacer(Modifier.width(8.dp))
                PillBtn("Hapus", true, R.drawable.ic_ms_delete) { onErase() }
            }
        }
    }
}

@Composable
private fun ProviderSection(
    base: String, key: String, model: String, models: List<String>, status: String, approval: Boolean,
    onBase: (String) -> Unit, onKey: (String) -> Unit, onModel: (String) -> Unit,
    onLoad: () -> Unit, onApproval: (Boolean) -> Unit, onClientId: (String) -> Unit, modifier: Modifier = Modifier
) {
    Column(modifier.padding(bottom = 12.dp)) {
        Spacer(Modifier.height(4.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(T.cardPad)) {
                Text("Provider", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                Text("Base URL + API key OpenAI-compatible. Daftar model diambil otomatis.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 12.dp))
                Field("Base URL", base, "https://api.provider.com/v1", false, onBase)
                Spacer(Modifier.height(10.dp))
                Field("API key", key, "sk-…", true, onKey)
                Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillBtn("Muat model", true, R.drawable.ic_ms_refresh) { onLoad() }
                    Spacer(Modifier.width(10.dp))
                    Text(status.ifBlank { if (models.isEmpty()) "" else "${models.size} model" }, fontSize = T.meta, color = T.text2, maxLines = 2)
                }
                models.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { m ->
                            val on = m == model
                            Pressable(onClick = { onModel(m) }, radius = 14.dp, minSize = 48.dp, modifier = Modifier.weight(1f)) {
                                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (on) T.accentSoft else Brush.verticalGradient(listOf(T.hairlineSoft, T.hairlineSoft))).border(1.dp, if (on) T.acc3.copy(alpha = 0.6f) else T.hairlineSoft, RoundedCornerShape(14.dp)).padding(horizontal = 11.dp, vertical = 12.dp)) {
                                    Text(m, fontSize = T.meta, color = if (on) T.text else T.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        GlassPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(T.cardPad)) {
                Text("Konektor (OAuth)", fontSize = T.label, fontWeight = FontWeight.SemiBold, color = T.acc3)
                Text("Client ID provider untuk OAuth konektor (Gmail, GitHub, Slack, dll). Redirect URI: musesai://oauth-callback. Token tersimpan terenkripsi di HP.", fontSize = T.meta, color = T.text2, modifier = Modifier.padding(top = 3.dp, bottom = 10.dp))
                val ctxS = LocalContext.current
                listOf("google" to "Google", "microsoft" to "Microsoft", "github" to "GitHub", "slack" to "Slack", "notion" to "Notion", "figma" to "Figma", "spotify" to "Spotify", "discord" to "Discord", "dropbox" to "Dropbox").forEach { (pid, label) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, fontSize = T.body, color = T.text, modifier = Modifier.weight(1f))
                        val terisi = OAuth.clientIdProvider(ctxS, pid).isNotBlank()
                        PillBtn(if (terisi) "terisi — ubah" else "isi Client ID", terisi, R.drawable.ic_ms_link) { onClientId(pid) }
                    }
                }
            }
        }
    }
}

@Composable
private fun appearancePane(appMode: Int, chatTheme: Int, onMode: (Int) -> Unit, onTheme: (Int) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        SetHead("Penampilan", "Muse: AppAppearanceSettingsScreenKey", onBack)
        SetScroll { AppearanceSection(appMode, chatTheme, onMode, onTheme) }
    }
}

private fun sessionsCountVault(ctx: android.content.Context): Int {
    val raw = ctx.getSharedPreferences("agen", 0).getString("chatSessions", "{}").orEmpty()
    return runCatching { org.json.JSONObject(raw).length() }.getOrDefault(0)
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
                focusedContainerColor = Pal.chipFill.value, unfocusedContainerColor = Pal.chipFill.value,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = T.acc3, focusedTextColor = T.text, unfocusedTextColor = T.text
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 5.dp)
        )
    }
}