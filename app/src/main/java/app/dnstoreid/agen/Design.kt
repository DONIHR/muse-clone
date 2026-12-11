package app.dnstoreid.agen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sistem desain mengikuti "Panduan Lengkap Desain & Kustomisasi Android Modern
 * (Material 3 Expressive)" — lihat skill mobile-app-design-mastery,
 * references/material3-expressive-android.md. Aturan yang dipakai di sini:
 *  - mode gelap: tonal surface stepping + hairline border 8–12% (bukan bayangan hitam)
 *  - R_dalam = R_luar − Padding  (sudut konsentris, T.inner)
 *  - grid 8dp: margin tepi ≥16dp, gap kartu 12–16dp, padding kartu 16–20dp, target ≥48dp
 *  - motion spring (DampingRatioMediumBouncy + StiffnessLow), tekan mengecil 0.96f + haptic
 *  - shimmer saat memuat, waveform progress saat bekerja (bukan spinner)
 *  - satu warna aksen utama (violet→biru), blur/glow hanya pada elemen melayang
 *  - tipografi kecil (selera user): hero 15sp, title 12.5sp, body 11sp, label 10sp, meta 9sp
 */
/**
 * Palet mutable: mode Terang/Gelap/Sistem mengganti nilai di sini, seluruh UI
 * membaca ulang. Default = gelap (diatur lewat [applyMode]).
 */
object Pal {
    var bgDeep = mutableStateOf(Color(0xFF0A0F1E))
    var bgMid = mutableStateOf(Color(0xFF101A33))
    var bgTop = mutableStateOf(Color(0xFF16203A))
    var surfLow = mutableStateOf(Color(0xFF16203A))
    var surfMid = mutableStateOf(Color(0xFF1E293B))
    var surfHigh = mutableStateOf(Color(0xFF26324A))
    var hairline = mutableStateOf(Color(0x1FFFFFFF))
    var hairlineSoft = mutableStateOf(Color(0x14FFFFFF))
    var scrim = mutableStateOf(Color(0xB3070B16))
    var text = mutableStateOf(Color(0xFFF5F7FC))
    var text2 = mutableStateOf(Color(0xFFBCC3D6))
    var text3 = mutableStateOf(Color(0xFF8F97AD))
    var onAcc = mutableStateOf(Color(0xFF0A0A16))
    var shimmerBase = mutableStateOf(Color(0x1FFFFFFF))
    var shimmerHi = mutableStateOf(Color(0x40FFFFFF))
    var topEdgeHi = mutableStateOf(Color(0x1AFFFFFF))
    var bannerBg1 = mutableStateOf(Color(0xF226324A))
    var bannerBg2 = mutableStateOf(Color(0xF216203A))
    var fadeEnd = mutableStateOf(Color(0xCC0A0F1E))
    var chipFill = mutableStateOf(Color(0x14FFFFFF))
}

/** mode: 0=Sistem, 1=Terang, lainnya=Gelap. */
fun applyMode(mode: Int, systemDark: Boolean) {
    val dark = if (mode == 0) systemDark else mode != 1
    if (dark) {
        Pal.bgDeep.value = Color(0xFF0A0F1E); Pal.bgMid.value = Color(0xFF101A33)
        Pal.bgTop.value = Color(0xFF16203A); Pal.surfLow.value = Color(0xFF16203A)
        Pal.surfMid.value = Color(0xFF1E293B); Pal.surfHigh.value = Color(0xFF26324A)
        Pal.hairline.value = Color(0x1FFFFFFF); Pal.hairlineSoft.value = Color(0x14FFFFFF)
        Pal.scrim.value = Color(0xB3070B16)
        Pal.text.value = Color(0xFFF5F7FC); Pal.text2.value = Color(0xFFBCC3D6); Pal.text3.value = Color(0xFF8F97AD)
        Pal.onAcc.value = Color(0xFF0A0A16)
        Pal.shimmerBase.value = Color(0x1FFFFFFF); Pal.shimmerHi.value = Color(0x40FFFFFF)
        Pal.topEdgeHi.value = Color(0x1AFFFFFF)
        Pal.bannerBg1.value = Color(0xF226324A); Pal.bannerBg2.value = Color(0xF216203A)
        Pal.fadeEnd.value = Color(0xCC0A0F1E); Pal.chipFill.value = Color(0x14FFFFFF)
    } else {
        Pal.bgDeep.value = Color(0xFFF4F6FB); Pal.bgMid.value = Color(0xFFE9EEF8)
        Pal.bgTop.value = Color(0xFFFFFFFF); Pal.surfLow.value = Color(0xFFFFFFFF)
        Pal.surfMid.value = Color(0xFFF0F3FA); Pal.surfHigh.value = Color(0xFFE2E9F5)
        Pal.hairline.value = Color(0xFFC3CEDF); Pal.hairlineSoft.value = Color(0xFFD5DEEC)
        Pal.scrim.value = Color(0xB3FFFFFF)
        Pal.text.value = Color(0xFF16203A); Pal.text2.value = Color(0xFF42506B); Pal.text3.value = Color(0xFF6B7A94)
        Pal.onAcc.value = Color(0xFFFFFFFF)
        Pal.shimmerBase.value = Color(0xFFDCE4F2); Pal.shimmerHi.value = Color(0xA6FFFFFF)
        Pal.topEdgeHi.value = Color(0x66FFFFFF)
        Pal.bannerBg1.value = Color(0xFFFFFFFF); Pal.bannerBg2.value = Color(0xFFF0F3FA)
        Pal.fadeEnd.value = Color(0xCCF4F6FB); Pal.chipFill.value = Color(0xFFD5DEEC)
    }
}

object T {
    // --- permukaan (tonal stepping, makin tinggi makin terang) ---
    val bgDeep: Color get() = Pal.bgDeep.value
    val bgMid: Color get() = Pal.bgMid.value
    val bgTop: Color get() = Pal.bgTop.value
    val surfLow: Color get() = Pal.surfLow.value
    val surfMid: Color get() = Pal.surfMid.value
    val surfHigh: Color get() = Pal.surfHigh.value
    val hairline: Color get() = Pal.hairline.value      // hairline sepermukaan
    val hairlineSoft: Color get() = Pal.hairlineSoft.value
    val scrim: Color get() = Pal.scrim.value

    // --- satu aksen utama + status ---
    val acc1 = Color(0xFFA78BFA)
    val acc2 = Color(0xFF60A5FA)
    val acc3 = Color(0xFF22D3EE)
    val onAcc: Color get() = Pal.onAcc.value
    val warn = Color(0xFFF5A524)
    val ok = Color(0xFF34D399)
    val err = Color(0xFFF87171)

    val text: Color get() = Pal.text.value
    val text2: Color get() = Pal.text2.value
    val text3: Color get() = Pal.text3.value

    // --- tipografi (bab 3 panduan) ---
    val hero = 15.sp
    val title = 12.5.sp
    val body = 11.sp
    val label = 10.sp
    val meta = 9.sp

    val accent = Brush.linearGradient(listOf(acc1, acc2))
    val accentSoft = Brush.linearGradient(listOf(Color(0x4DA78BFA), Color(0x2E22D3EE)))
    val surfaceBrush: Brush get() = Brush.verticalGradient(listOf(surfMid, surfLow))
    val bannerBrush: Brush get() = Brush.verticalGradient(listOf(Pal.bannerBg1.value, Pal.bannerBg2.value))

    // alias supaya pemanggilan lama tetap sah (satu aksen + warna status)
    val ink: Color get() = bgDeep
    val violet = acc1
    val cyan = acc3
    val mint = ok
    val amber = warn
    val danger = err
    val glassHi: Color get() = hairline
    val glassLo: Color get() = hairlineSoft
    val lineHi: Color get() = hairline
    val lineLo: Color get() = hairlineSoft

    /** Rumus sudut konsentris: R_dalam = R_luar − Padding. */
    fun inner(outer: Dp, padding: Dp): Dp = (outer - padding).coerceAtLeast(0.dp)

    val cardOuter = 18.dp
    val gap = 8.dp
    val edge = 12.dp
    val cardPad = 12.dp
}

/**
 * Latar "langit malam" (mode gelap): gradasi atas→bawah + blob nebula + bulan
 * sabit bercorona + bintang kecil (loop 90 titik tetap, sebagian berkelip).
 * Terang fallback: gradasi biru muda + blob tipis dalam Pal.
 */
@Composable
fun MeshGradient() {
    val t = rememberInfiniteTransition(label = "mesh")
    val a by t.animateFloat(0f, 1f, infiniteRepeatable(tween(34000), RepeatMode.Restart), label = "a")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(21000), RepeatMode.Reverse), label = "b")
    val tw by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2400), RepeatMode.Reverse), label = "tw")
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(T.bgTop, T.bgMid, T.bgDeep)))
        fun blob(cx: Float, cy: Float, r: Float, c: Color) = drawCircle(
            Brush.radialGradient(listOf(c, Color.Transparent), Offset(cx, cy), r), r, Offset(cx, cy)
        )
        val s1 = sin(a * 6.2832f)
        val c1 = cos(a * 6.2832f)
        blob(w * (0.25f + 0.08f * s1), h * (0.12f + 0.03f * c1), w * 1.05f, Color(0x4D8B5CF6))
        blob(w * (0.85f - 0.07f * c1), h * (0.30f + 0.04f * b), w * 0.8f, Color(0x3D60A5FA))
        blob(w * (0.35f + 0.05f * c1), h * (0.88f - 0.03f * b), w * 0.95f, Color(0x3D937FDE))
        blob(w * (0.72f + 0.04f * b), h * 0.60f, w * 0.5f, Color(0x26F0ABFC))

        val dark = Pal.bgDeep.value.red + Pal.bgDeep.value.green + Pal.bgDeep.value.blue < 0.6f

        // bola-bola melayang (orb): lingkaran gradasi radial, sebagian berkilau.
        // posisi tetap + hanyutan sin/cos dari a/b
        val orbs = listOf(
            floatArrayOf(0.14f, 0.18f, 0.055f), floatArrayOf(0.88f, 0.10f, 0.04f),
            floatArrayOf(0.78f, 0.42f, 0.07f), floatArrayOf(0.10f, 0.55f, 0.045f),
            floatArrayOf(0.92f, 0.74f, 0.06f), floatArrayOf(0.30f, 0.82f, 0.035f),
            floatArrayOf(0.62f, 0.20f, 0.03f), floatArrayOf(0.52f, 0.66f, 0.028f)
        )
        val orbCols = if (dark) listOf(
            Color(0xFFC4B5FD), Color(0xFF93C5FD), Color(0xFFF0ABFC), Color(0xFF67E8F9)
        ) else listOf(
            Color(0xFFA78BFA), Color(0xFF60A5FA), Color(0xFFF0ABFC), Color(0xFF22D3EE)
        )
        orbs.forEachIndexed { i, o ->
            val cx = w * (o[0] + 0.015f * sin(a * 6.2832f + i * 1.7f))
            val cy = h * (o[1] + 0.012f * cos(b * 6.2832f + i * 2.3f))
            val r = w * o[2]
            val col = orbCols[i % orbCols.size]
            drawCircle(
                Brush.radialGradient(
                    listOf(col.copy(alpha = if (dark) 0.5f else 0.32f), col.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(cx - r * 0.3f, cy - r * 0.3f), radius = r * 1.6f
                ), r * 1.6f, Offset(cx, cy)
            )
            drawCircle(col.copy(alpha = if (dark) 0.75f else 0.45f), r * 0.55f, Offset(cx, cy))
        }

        if (dark) {
            // bintang kecil: 90 titik semi-pseudo-acak tetap, 1/3 berkelip (tw)
            val star = Color(0xFFFFFFFF)
            for (i in 0 until 90) {
                val fx = ((i * 73 + 41) % 97) / 97f
                val fy = ((i * 149 + 17) % 89) / 89f * 0.92f
                val r = 1.1f + ((i * 31) % 3) * 0.7f
                val alpha = when (i % 3) {
                    0 -> 0.85f
                    1 -> 0.35f + 0.45f * tw
                    else -> 0.55f
                }
                drawCircle(star.copy(alpha = alpha), r, Offset(w * fx, h * fy))
                if (i % 9 == 0) { // bintang besar: salib kecil
                    val cx = w * fx; val cy = h * fy; val s = r * 3.2f
                    drawLine(star.copy(alpha = alpha * 0.7f), Offset(cx - s, cy), Offset(cx + s, cy), 1.2f)
                    drawLine(star.copy(alpha = alpha * 0.7f), Offset(cx, cy - s), Offset(cx, cy + s), 1.2f)
                }
            }
            // bulan sabit + corona di kanan atas
            val mc = Offset(w * 0.80f, h * 0.11f)
            val mr = w * 0.085f
            drawCircle(
                Brush.radialGradient(listOf(Color(0x33FDE68A), Color.Transparent), mc, mr * 3.2f),
                mr * 3.2f, mc
            )
            drawCircle(Color(0xFFFDE68A), mr, mc)
            drawContext.canvas.save()
            drawContext.canvas.clipRect(mc.x - mr * 1.05f, mc.y - mr * 1.05f, mc.x + mr * 1.05f, mc.y + mr * 1.05f)
            drawCircle(T.bgMid, mr * 0.92f, Offset(mc.x + mr * 0.55f, mc.y - mr * 0.18f))
            drawContext.canvas.restore()
        }

        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, Color(0x12FFFFFF), Color.Transparent),
                start = Offset(-w + a * 3f * w, 0f), end = Offset(w * 0.5f + a * 3f * w, h)
            )
        )
    }
}

/** Panel kaca: tonal surface + hairline 1dp + sorot tepi atas (bab 2.2). */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    radius: Dp = T.cardOuter,
    glow: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier
            .then(
                if (glow != null) Modifier.shadow(16.dp, shape, ambientColor = glow, spotColor = glow)
                else Modifier
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Pal.surfMid.value.copy(alpha = 0.88f), Pal.surfLow.value.copy(alpha = 0.92f))))
            .border(BorderStroke(1.dp, T.hairline), shape)
            .drawWithContent {
                drawContent()
                drawRect(
                    Brush.verticalGradient(listOf(Pal.topEdgeHi.value, Color.Transparent)),
                    size = androidx.compose.ui.geometry.Size(size.width, 1.5f)
                )
            },
        content = content
    )
}

/** Tekan → 0.96f dengan spring fisika + haptic tick (bab 2.4). Target ≥48dp. */
@Composable
fun Pressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minSize: Dp = 48.dp,
    radius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val inter = remember { MutableInteractionSource() }
    val pressed by inter.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "press"
    )
    Box(
        modifier
            .scale(scale)
            .defaultMinSize(minSize, minSize)
            .clip(RoundedCornerShape(radius))
            .clickable(interactionSource = inter, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun PillBtn(label: String, primary: Boolean = false, icon: Int? = null, onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    val pressed by inter.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "pill"
    )
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier
            .scale(scale)
            .defaultMinSize(40.dp, 40.dp)
            .then(
                if (primary) Modifier.shadow(12.dp, shape, ambientColor = T.acc1, spotColor = T.acc2)
                else Modifier
            )
            .clip(shape)
            .background(if (primary) T.accent else T.surfaceBrush)
            .border(1.dp, T.hairline, shape)
            .clickable(interactionSource = inter, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Image(
                painterResource(icon), null,
                colorFilter = ColorFilter.tint(if (primary) T.onAcc else T.text),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(label, fontSize = T.label, fontWeight = FontWeight.SemiBold, color = if (primary) T.onAcc else T.text)
    }
}

@Composable
fun IconTap(
    icon: Int,
    contentDescription: String?,
    tint: Color = T.text2,
    size: Dp = 20.dp,
    onClick: () -> Unit
) {
    Pressable(onClick = onClick, radius = 20.dp, minSize = 40.dp) {
        Image(painterResource(icon), contentDescription, colorFilter = ColorFilter.tint(tint), modifier = Modifier.size(size))
    }
}

/** Waveform progress (bab 1.3) — pengganti spinner saat agen bekerja. */
@Composable
fun Waveform(color: Color = T.acc3, bars: Int = 5) {
    val t = rememberInfiniteTransition(label = "wave")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(bars) { i ->
            val h by t.animateFloat(
                0.3f, 1f,
                infiniteRepeatable(tween(620, delayMillis = i * 95, easing = LinearEasing), RepeatMode.Reverse),
                label = "w$i"
            )
            Box(
                Modifier.width(3.dp).height(14.dp).scale(1f, h).clip(CircleShape).background(color)
            )
        }
    }
}

/** Skeleton shimmer (bab 2.3 / 4.5): kilau diagonal menyapu di atas blok abu-abu. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier, radius: Dp = 12.dp, base: Color = Pal.shimmerBase.value) {
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(-1.2f, 2.2f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "x")
    Box(
        modifier
            .clip(RoundedCornerShape(radius))
            .background(base)
            .drawWithContent {
                drawContent()
                drawRect(
                    Brush.linearGradient(
                        listOf(Color.Transparent, Pal.shimmerHi.value, Color.Transparent),
                        start = Offset(size.width * x, 0f),
                        end = Offset(size.width * (x + 0.7f), size.height)
                    )
                )
            }
    )
}

/** Kerangka kartu saat menunggu data — bentuk menyerupai konten asli. */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    GlassPanel(modifier.fillMaxWidth()) {
        Row(Modifier.padding(T.cardPad), verticalAlignment = Alignment.CenterVertically) {
            ShimmerBox(Modifier.size(48.dp), T.inner(T.cardOuter, T.cardPad))
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBox(Modifier.fillMaxWidth(0.55f).height(16.dp), 8.dp)
                ShimmerBox(Modifier.fillMaxWidth(0.9f).height(12.dp), 6.dp)
                ShimmerBox(Modifier.fillMaxWidth(0.72f).height(12.dp), 6.dp)
            }
        }
    }
}

/** Titik status; berdenyut lembut saat aktif. */
@Composable
fun StatusDot(color: Color, pulse: Boolean) {
    val t = rememberInfiniteTransition(label = "dot")
    val s by t.animateFloat(
        1f, if (pulse) 2f else 1f,
        infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "s"
    )
    val a by t.animateFloat(
        1f, if (pulse) 0.35f else 1f,
        infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "a"
    )
    Box(Modifier.size(10.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(10.dp).scale(s).clip(CircleShape)
                .background(color.copy(alpha = if (pulse) a * 0.3f else 0.18f))
        )
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
    }
}

/** Banner status bertema sendiri (bukan Toast), glass + garis aksen. */
@Composable
fun FloatingBanner(text: String, accent: Color = T.acc3, onDismiss: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(T.bannerBrush)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusDot(accent, true)
        Spacer(Modifier.width(10.dp))
        Text(text, fontSize = T.meta, color = T.text, maxLines = 2, modifier = Modifier.weight(1f))
        IconTap(R.drawable.ic_ms_close, "tutup pesan", T.text3, 15.dp, onDismiss)
    }
}
