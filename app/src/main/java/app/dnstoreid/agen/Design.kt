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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    var bgDeep = mutableStateOf(Color(0xFF050505))
    var bgMid = mutableStateOf(Color(0xFF0A0A0C))
    var bgTop = mutableStateOf(Color(0xFF151518))
    var surfLow = mutableStateOf(Color(0xFF101012))
    var surfMid = mutableStateOf(Color(0xFF1D1D20))
    var surfHigh = mutableStateOf(Color(0xFF2C2C30))
    var hairline = mutableStateOf(Color(0x1FFFFFFF))
    var hairlineSoft = mutableStateOf(Color(0x14FFFFFF))
    var scrim = mutableStateOf(Color(0xB3050505))
    var text = mutableStateOf(Color(0xFFF5F7FC))
    var text2 = mutableStateOf(Color(0xFFD6DCEC))
    var text3 = mutableStateOf(Color(0xFFAEB8CC))
    var onAcc = mutableStateOf(Color(0xFF0A0A16))
    var shimmerBase = mutableStateOf(Color(0x1FFFFFFF))
    var shimmerHi = mutableStateOf(Color(0x40FFFFFF))
    var topEdgeHi = mutableStateOf(Color(0x1AFFFFFF))
    var bannerBg1 = mutableStateOf(Color(0xF62A2A2A))
    var bannerBg2 = mutableStateOf(Color(0xF6141414))
    var fadeEnd = mutableStateOf(Color(0xCC050505))
    var chipFill = mutableStateOf(Color(0x14FFFFFF))
}

/** mode: 0=Sistem, 1=Terang, lainnya=Gelap. */
fun applyMode(mode: Int, systemDark: Boolean) {
    val dark = if (mode == 0) systemDark else mode != 1
    if (dark) {
        Pal.bgDeep.value = Color(0xFF050505); Pal.bgMid.value = Color(0xFF0A0A0C)
        Pal.bgTop.value = Color(0xFF151518); Pal.surfLow.value = Color(0xFF101012)
        Pal.surfMid.value = Color(0xFF1D1D20); Pal.surfHigh.value = Color(0xFF2C2C30)
        Pal.hairline.value = Color(0x1FFFFFFF); Pal.hairlineSoft.value = Color(0x14FFFFFF)
        Pal.scrim.value = Color(0xB3050505)
        Pal.text.value = Color(0xFFFFFFFF); Pal.text2.value = Color(0xFFD6DCEC); Pal.text3.value = Color(0xFFAEB8CC)
        Pal.onAcc.value = Color(0xFF0A0A16)
        Pal.shimmerBase.value = Color(0x1FFFFFFF); Pal.shimmerHi.value = Color(0x40FFFFFF)
        Pal.topEdgeHi.value = Color(0x1AFFFFFF)
        Pal.bannerBg1.value = Color(0xF61D1D20); Pal.bannerBg2.value = Color(0xF6101012)
        Pal.fadeEnd.value = Color(0xCC050505); Pal.chipFill.value = Color(0x14FFFFFF)
    } else {
        Pal.bgDeep.value = Color(0xFFF4F6FB); Pal.bgMid.value = Color(0xFFE9EEF8)
        Pal.bgTop.value = Color(0xFFFFFFFF); Pal.surfLow.value = Color(0xFFFFFFFF)
        Pal.surfMid.value = Color(0xFFF0F3FA); Pal.surfHigh.value = Color(0xFFE2E9F5)
        Pal.hairline.value = Color(0xFFC3CEDF); Pal.hairlineSoft.value = Color(0xFFD5DEEC)
        Pal.scrim.value = Color(0xB3FFFFFF)
        Pal.text.value = Color(0xFF141414); Pal.text2.value = Color(0xFF42506B); Pal.text3.value = Color(0xFF6B7A94)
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
    val surfaceBrush: Brush get() = Brush.linearGradient(listOf(surfHigh, surfMid, surfLow))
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
 * Latar classic-modern: hitam pekat gradasi tipis + garis lurus diagonal
 * dari atas-kanan ke kiri-bawah dengan gradien putih tipis mewah, tekstur
 * mikro tajam, dan watermark "Muses" (tengah-kiri) + "AI" (kanan, di garis)
 * yang memancarkan aura. Motif garis menggantikan dekorasi bulan/orb lama.
 */
@Composable
fun MeshGradient() {
    val t = rememberInfiniteTransition(label = "mesh")
    val drift by t.animateFloat(0f, 1f, infiniteRepeatable(tween(30000), RepeatMode.Restart), label = "drift")
    val dark = Pal.bgDeep.value.red + Pal.bgDeep.value.green + Pal.bgDeep.value.blue < 0.6f
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(Brush.verticalGradient(listOf(T.bgTop, T.bgMid, T.bgDeep)))

            // keluarga garis anti-diagonal: x + y = c (kanan-atas -> kiri-bawah)
            fun diagLine(c: Float, halfAlpha: Float, strokeW: Float, col: Color) {
                val p1x = minOf(c, w); val p1y = c - p1x
                val p2x = maxOf(0f, c - h); val p2y = c - p2x
                val start = Offset(p1x, p1y); val end = Offset(p2x, p2y)
                drawLine(
                    Brush.linearGradient(
                        listOf(Color.Transparent, col.copy(alpha = halfAlpha), Color.Transparent),
                        start = start, end = end
                    ), start, end, strokeW
                )
            }
            val lineCol = if (dark) Color(0xFFFFFFFF) else Color(0xFF22304D)
            var c = -h
            while (c < w + h) { diagLine(c, if (dark) 0.045f else 0.05f, 1f, lineCol); c += 22f }
            c = 40f
            while (c < w + h) { diagLine(c, if (dark) 0.13f else 0.10f, 1.3f, lineCol); c += 130f }
            val heroC = w * 0.92f + drift * w * 0.10f
            diagLine(heroC, 0.10f, 7f, lineCol)
            diagLine(heroC, 0.42f, 1.8f, lineCol)
            diagLine(w * 0.45f, 0.20f, 1.4f, lineCol)
            for (i in 0 until 90) {
                val fx = ((i * 73 + 41) % 97) / 97f
                val fy = ((i * 149 + 17) % 89) / 89f
                drawCircle(lineCol.copy(alpha = 0.05f), 1f, Offset(w * fx, h * fy))
            }
        }
        if (dark) {
            Text(
                "Muses",
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 58.dp).offset(y = (-30).dp).rotate(-40f),
                style = TextStyle(
                    fontSize = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp,
                    color = Color.White.copy(alpha = 0.15f),
                    shadow = Shadow(Color(0xFFBFE3FF).copy(alpha = 0.6f), Offset.Zero, 24f)
                )
            )
            Text(
                "AI",
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 40.dp).offset(y = (-84).dp).rotate(-40f),
                style = TextStyle(
                    fontSize = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp,
                    color = Color.White.copy(alpha = 0.24f),
                    shadow = Shadow(Color.White.copy(alpha = 0.65f), Offset.Zero, 20f)
                )
            )
        }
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
            .background(Brush.linearGradient(listOf(Pal.surfMid.value.copy(alpha = 0.97f), Pal.bgDeep.value.copy(alpha = 0.99f))))
            .border(BorderStroke(1.dp, Brush.linearGradient(listOf(Color(0x59FFFFFF), T.hairlineSoft, Color(0x26FFFFFF)))), shape)
            .drawWithContent {
                drawContent()
                // tekstur diagonal tajam di dalam kartu (terpotong rapi oleh clip panel)
                drawContext.canvas.save()
                drawContext.canvas.clipRect(0f, 0f, size.width, size.height)
                var tx = -size.height
                while (tx < size.width) {
                    drawLine(Color(0xFFFFFFFF).copy(alpha = 0.035f), Offset(tx, size.height), Offset(tx + size.height, 0f), 1f)
                    tx += 16f
                }
                drawContext.canvas.restore()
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
