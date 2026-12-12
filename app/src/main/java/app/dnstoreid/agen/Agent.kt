package app.dnstoreid.agen

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Agen yang menggerakkan WebView lewat JavaScript. Satu permukaan untuk agent dan
 * manusia, seperti Muse.
 *
 * Bagian yang diambil dari Muse (nama kelas aslinya):
 *  - AgentBrowserSurface / AgentBrowserLiveViewer -> satu WebView + pratinjau
 *  - AgentPermissionDecisionSheet                -> kartu izin sebelum aksi
 *  - agentActivityCancelToken                    -> tombol hentikan
 *  - agentWorking                                -> status bekerja
 */
class Agent {

    @Volatile
    var web: WebView? = null
        private set

    /** true = manusia memegang kendali; agent menolak semua aksi. */
    val human = AtomicBoolean(false)

    /** Aksi yang mengubah keadaan minta izin dulu (bisa dimatikan di setelan). */
    var approvalRequired by mutableStateOf(true)

    /** Deskripsi aksi yang sedang menunggu izin (null = tidak ada). */
    var pendingAction by mutableStateOf<String?>(null)
        private set

    private var approvalDeferred: CompletableDeferred<Boolean>? = null
    private var loaded = CompletableDeferred<Unit>()

    var history = JSONArray()
        private set

    var lastUrl: String = ""
        private set

    /** Judul halaman terakhir, dipakai sebagai pratinjau teks di kartu Browser. */
    var lastTitle: String = ""
        private set

    fun decide(ok: Boolean) {
        pendingAction = null
        approvalDeferred?.complete(ok)
        approvalDeferred = null
    }

    fun reset() {
        history = JSONArray()
        pendingAction = null
        approvalDeferred?.cancel()
        approvalDeferred = null
    }

    fun attach(w: WebView) {
        if (web != null) return
        web = w
        w.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = false
            textZoom = 80
            setSupportZoom(true)
            builtInZoomControls = false
            displayZoomControls = false
        }
        w.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                lastUrl = url ?: view?.url ?: lastUrl
                view?.evaluateJavascript("document.title") { r ->
                    val t = r?.trim('"')
                    if (!t.isNullOrBlank() && t != "null") lastTitle = t.take(80)
                }
                if (!loaded.isCompleted) loaded.complete(Unit)
            }
        }
    }

    // ---------- primitif ----------

    @SuppressLint("SetJavaScriptEnabled")
    suspend fun js(expr: String): String = withContext(Dispatchers.Main) {
        val w = web ?: return@withContext ""
        suspendCancellableCoroutine { cont ->
            w.evaluateJavascript(
                "(function(){try{return ($expr)}catch(e){return 'ERR '+e.message}})()"
            ) { r ->
                val v = if (r == null || r == "null") "" else runCatching {
                    org.json.JSONTokener(r).nextValue().toString()
                }.getOrDefault(r)
                if (cont.isActive) cont.resume(v)
            }
        }
    }

    suspend fun load(url: String): String {
        val w = web ?: return "browser belum siap"
        loaded = CompletableDeferred()
        withContext(Dispatchers.Main) {
            val u = if (url.startsWith("http")) url else "https://$url"
            w.loadUrl(u)
            lastUrl = u
        }
        val ok = withTimeoutOrNull(45_000) { loaded.await() }
        return if (ok == null) "halaman lambat dimuat: $url" else "dimuat: $lastUrl"
    }

    suspend fun capture(): Bitmap? = withContext(Dispatchers.Main) {
        val w = web ?: return@withContext null
        if (w.width <= 0 || w.height <= 0) return@withContext null
        runCatching {
            val full = Bitmap.createBitmap(w.width, w.height, Bitmap.Config.ARGB_8888)
            w.draw(Canvas(full))
            if (isBlank(full)) {
                full.recycle()
                return@withContext null
            }
            cropTop(full, w.width)
        }.getOrNull()
    }

    /** Tangkap piksel jendela (dipakai saat WebView benar-benar tampil di layar). */
    suspend fun captureWindow(activity: android.app.Activity): Bitmap? =
        withContext(Dispatchers.Main) {
            val w = web ?: return@withContext null
            if (w.width <= 0 || w.height <= 0) return@withContext null
            suspendCancellableCoroutine { cont ->
                val bmp = Bitmap.createBitmap(w.width, w.height, Bitmap.Config.ARGB_8888)
                val loc = IntArray(2)
                w.getLocationInWindow(loc)
                val src = android.graphics.Rect(loc[0], loc[1], loc[0] + w.width, loc[1] + w.height)
                runCatching {
                    android.view.PixelCopy.request(
                        activity.window, src, bmp,
                        { r ->
                            if (cont.isActive) {
                                cont.resume(if (r == android.view.PixelCopy.SUCCESS && !isBlank(bmp)) cropTop(bmp, w.width) else null)
                            }
                        },
                        android.os.Handler(android.os.Looper.getMainLooper())
                    )
                }.onFailure { if (cont.isActive) cont.resume(null) }
            }
        }

    private fun isBlank(b: Bitmap): Boolean {
        var dark = 0
        var samples = 0
        var x = 0
        while (x < b.width) {
            var y = 0
            while (y < b.height) {
                val c = b.getPixel(x, y)
                if ((c and 0xFFFFFF) < 0x101010) dark++
                samples++
                y += (b.height / 12).coerceAtLeast(1)
            }
            x += (b.width / 12).coerceAtLeast(1)
        }
        return samples == 0 || dark * 100 / samples > 92
    }

    private fun cropTop(full: Bitmap, w: Int): Bitmap {
        val cropH = (full.height * 0.62f).toInt().coerceIn(1, full.height)
        val cropped = Bitmap.createBitmap(full, 0, 0, w, cropH)
        full.recycle()
        return Bitmap.createScaledBitmap(cropped, 640, (cropH * 640 / w).coerceAtLeast(1), true)
    }

    // ---------- tool ----------

    private fun schema(): JSONArray {
        fun fn(name: String, desc: String, props: JSONObject, req: JSONArray) = JSONObject()
            .put("type", "function")
            .put(
                "function", JSONObject()
                    .put("name", name)
                    .put("description", desc)
                    .put(
                        "parameters", JSONObject()
                            .put("type", "object")
                            .put("properties", props)
                            .put("required", req)
                    )
            )

        fun str(d: String) = JSONObject().put("type", "string").put("description", d)
        fun num(d: String) = JSONObject().put("type", "number").put("description", d)

        return JSONArray()
            .put(
                fn(
                    "open_url", "Buka sebuah URL di browser.",
                    JSONObject().put("url", str("URL lengkap, mis. https://instagram.com")),
                    JSONArray().put("url")
                )
            )
            .put(
                fn(
                    "read_page", "Baca halaman: judul, teks, dan daftar elemen yang bisa diklik/diisi.",
                    JSONObject(), JSONArray()
                )
            )
            .put(
                fn(
                    "click_text", "Klik elemen yang teks/aria-label-nya cocok.",
                    JSONObject().put("text", str("teks tombol/link")), JSONArray().put("text")
                )
            )
            .put(
                fn(
                    "click_xy", "Klik pada koordinat CSS piksel (untuk captcha/kanvas).",
                    JSONObject().put("x", num("x piksel")).put("y", num("y piksel")),
                    JSONArray().put("x").put("y")
                )
            )
            .put(
                fn(
                    "type_text", "Isi kolom input, opsional tekan Enter.",
                    JSONObject().put("text", str("teks yang diketik"))
                        .put("field", str("placeholder/label kolom (opsional)"))
                        .put(
                            "submit",
                            JSONObject().put("type", "boolean").put("description", "kirim dengan Enter")
                        ),
                    JSONArray().put("text")
                )
            )
            .put(
                fn(
                    "press_key", "Tekan tombol: back atau enter.",
                    JSONObject().put("key", str("back | enter")), JSONArray().put("key")
                )
            )
    }

    @Volatile var toolsAktif: Set<String> = setOf("open_url", "read_page", "click_text", "click_xy", "type_text", "press_key")
    val tools: JSONArray get() {
        val all = schema(); val out = JSONArray()
        for (i in 0 until all.length()) {
            val o = all.optJSONObject(i) ?: continue
            val n = o.optJSONObject("function")?.optString("name").orEmpty()
            if (n in toolsAktif) out.put(o)
        }
        return out
    }

    private fun guard(): String? =
        if (human.get()) "DIBATALKAN: pengguna sedang memegang kendali (ambil alih)." else null

    private suspend fun askApproval(label: String): Boolean {
        if (!approvalRequired) return true
        pendingAction = label
        val d = CompletableDeferred<Boolean>()
        approvalDeferred = d
        val ok = withTimeoutOrNull(180_000) { d.await() } ?: false
        if (pendingAction != null) pendingAction = null
        return ok
    }

    suspend fun exec(name: String, args: JSONObject): String {
        guard()?.let { return it }
        val mutating = name == "click_text" || name == "click_xy" || name == "type_text" || name == "press_key"
        if (mutating) {
            val label = when (name) {
                "click_text" -> "klik \"${args.optString("text")}\""
                "click_xy" -> "klik di (${args.optInt("x")}, ${args.optInt("y")})"
                "type_text" -> "ketik \"${args.optString("text").take(40)}\""
                else -> "tekan ${args.optString("key")}"
            }
            if (!askApproval(label)) return "DITOLAK pengguna: $label"
            guard()?.let { return it }
        }
        return when (name) {
            "open_url" -> load(args.optString("url"))
            "read_page" -> readPage()
            "click_text" -> clickText(args.optString("text"))
            "click_xy" -> js(
                """(()=>{const el=document.elementFromPoint(${args.optDouble("x")},${args.optDouble("y")});
                   if(!el)return 'tidak ada elemen';
                   const t=(el.innerText||el.getAttribute('aria-label')||el.tagName);
                   el.scrollIntoView({block:'center'});el.click();return 'klik: '+t.slice(0,80)})()"""
            )
            "type_text" -> typeText(args)
            "press_key" -> when (args.optString("key")) {
                "back" -> {
                    withContext(Dispatchers.Main) { web?.goBack() }
                    "kembali"
                }
                else -> js(
                    """(()=>{const f=document.activeElement||document.body;
                       f.dispatchEvent(new KeyboardEvent('keydown',{key:'Enter',keyCode:13,bubbles:true}));
                       if(f.form&&f.form.requestSubmit)f.form.requestSubmit();
                       return 'enter ditekan'})()"""
                )
            }
            else -> "tool tidak dikenal: $name"
        }
    }

    private suspend fun readPage(): String {
        val title = js("document.title")
        val text = js("(document.body?document.body.innerText:'').replace(/\\n{3,}/g,'\\n\\n').slice(0,4000)")
        val els = js(
            """(()=>{const out=[];
               const els=[...document.querySelectorAll('a,button,[role=button],input,textarea,select,[aria-label]')];
               for(const e of els){
                 const r=e.getBoundingClientRect();
                 if(r.width<6||r.height<6)continue;
                 if(r.bottom<0||r.top>innerHeight*3)continue;
                 let t=(e.innerText||'').trim().replace(/\s+/g,' ');
                 if(!t)t=e.getAttribute('aria-label')||e.getAttribute('placeholder')||e.getAttribute('name')||'';
                 if(!t)continue;
                 if(t.length>70)t=t.slice(0,70);
                 out.push((e.tagName.toLowerCase()==='input'?'FIELD':'BTN')+' ['+Math.round(r.left+r.width/2)+','+Math.round(r.top+r.height/2)+'] '+t);
                 if(out.length>=45)break;
               }
               return out.join('\n')})()"""
        )
        return "URL: $lastUrl\nJUDUL: $title\n\nTEKS:\n$text\n\nELEMEN:\n$els"
    }

    private suspend fun clickText(text: String): String {
        val t = text.replace("'", "\\'").take(80)
        return js(
            """(()=>{const q='$t'.toLowerCase();
               const els=[...document.querySelectorAll('a,button,[role=button],input[type=submit],div,span')];
               for(const e of els){
                 const s=((e.innerText||'')+' '+(e.getAttribute('aria-label')||'')).toLowerCase();
                 if(!s.includes(q))continue;
                 const r=e.getBoundingClientRect();
                 if(r.width<4||r.height<4)continue;
                 e.scrollIntoView({block:'center'});e.click();
                 return 'klik: '+(e.innerText||e.getAttribute('aria-label')||e.tagName).slice(0,60);
               }
               return 'tidak ditemukan elemen dengan teks: '+q})()"""
        )
    }

    private suspend fun typeText(a: JSONObject): String {
        val txt = a.optString("text").replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n")
        val field = a.optString("field").replace("'", "\\'")
        val submit = a.optBoolean("submit", false)
        return js(
            """(()=>{const want='$field'.toLowerCase();
               let el=null;
               if(want){
                 const cands=[...document.querySelectorAll('input,textarea,[contenteditable=true]')];
                 el=cands.find(e=>{
                   const s=((e.getAttribute('placeholder')||'')+' '+(e.getAttribute('aria-label')||'')+' '+(e.getAttribute('name')||'')+' '+(e.id||'')).toLowerCase();
                   return s.includes(want)})||null;
               }
               if(!el)el=document.querySelector('input:not([type=hidden]),textarea,[contenteditable=true]');
               if(!el)return 'tidak ada kolom input';
               el.focus();
               if(el.isContentEditable){el.innerText='$txt'}else{
                 const proto=el.tagName==='TEXTAREA'?HTMLTextAreaElement.prototype:HTMLInputElement.prototype;
                 Object.getOwnPropertyDescriptor(proto,'value').set.call(el,'$txt');
               }
               el.dispatchEvent(new Event('input',{bubbles:true}));
               el.dispatchEvent(new Event('change',{bubbles:true}));
               ${if (submit) "el.dispatchEvent(new KeyboardEvent('keydown',{key:'Enter',keyCode:13,bubbles:true}));if(el.form&&el.form.requestSubmit)el.form.requestSubmit();" else ""}
               return 'diketik ke '+(el.getAttribute('placeholder')||el.tagName)})()"""
        )
    }

    // ---------- loop ----------

    fun pushUser(text: String) = pushMessage("user", text)

    fun pushMessage(role: String, text: String) {
        if (text.isBlank()) return
        val apiRole = if (role == "error") "assistant" else role
        history.put(JSONObject().put("role", apiRole).put("content", text))
    }

    /** Kalau tugas dihentikan di tengah tool_call, riwayat harus ditutup rapi. */
    fun closeDanglingCalls() {
        if (history.length() == 0) return
        val last = history.optJSONObject(history.length() - 1) ?: return
        val calls = last.optJSONArray("tool_calls") ?: return
        for (i in 0 until calls.length()) {
            val id = calls.optJSONObject(i)?.optString("id") ?: continue
            history.put(
                JSONObject().put("role", "tool").put("tool_call_id", id)
                    .put("content", "dihentikan pengguna")
            )
        }
    }

    suspend fun step(
        base: String, key: String, model: String,
        systemExtra: String = "", onEvent: (String) -> Unit
    ): String {
        var final = ""
        var i = 0
        val requestHistory = JSONArray()
        if (systemExtra.isNotBlank()) {
            requestHistory.put(JSONObject().put("role", "system").put("content", systemExtra))
        }
        for (j in 0 until history.length()) history.opt(j)?.let { requestHistory.put(it) }
        while (i < 10) {
            i++
            val msg = Api.chat(base, key, model, requestHistory, tools)
            val calls = msg.optJSONArray("tool_calls")
            val content = msg.optString("content")
            if (calls == null || calls.length() == 0) {
                if (content.isNotBlank()) {
                    final = content
                    val assistantMsg = JSONObject().put("role", "assistant").put("content", content)
                    history.put(assistantMsg); requestHistory.put(assistantMsg)
                }
                break
            }
            val assistantMsg = JSONObject().put("role", "assistant")
                .put("content", content)
                .put("tool_calls", calls)
            history.put(assistantMsg); requestHistory.put(assistantMsg)
            for (k in 0 until calls.length()) {
                val c = calls.getJSONObject(k)
                val id = c.optString("id")
                val fn = c.optJSONObject("function") ?: continue
                val name = fn.optString("name")
                val raw = fn.optString("arguments").ifBlank { "{}" }
                val args = runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
                onEvent(
                    if (name == "open_url") "membuka ${args.optString("url")}"
                    else "$name ${raw.take(60)}"
                )
                val result = runCatching { exec(name, args) }
                    .getOrElse { "ERROR: ${it.message}" }
                val toolMsg = JSONObject().put("role", "tool").put("tool_call_id", id)
                    .put("content", result.take(6000))
                history.put(toolMsg); requestHistory.put(toolMsg)
            }
        }
        return final
    }
}