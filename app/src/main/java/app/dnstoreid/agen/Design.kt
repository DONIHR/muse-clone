package app.dnstoreid.agen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
 *  - tipografi kontras: judul 22sp Bold, isi 14sp, label 12.5sp, meta 11sp
 */
object T {
    // --- permukaan (tonal stepping, makin tinggi makin terang) ---
    val bgDeep = Color(0xFF0A0F1E)
    val bgMid = Color(0xFF101A33)
    val bgTop = Color(0xFF16203A)
    val surfLow = Color(0xFF16203A)
    val surfMid = Color(0xFF1E293B)
    val surfHigh = Color(0xFF26324A)
    val hairline = Color(0x1FFFFFFF)      // 12% putih
    val hairlineSoft = Color(0x14FFFFFF)  // 8% putih
    val scrim = Color(0xB3070B16)

    // --- satu aksen utama + status ---
    val acc1 = Color(0xFFA78BFA)
    val acc2 = Color(0xFF60A5FA)
    val acc3 = Color(0xFF22D3EE)
    val onAcc = Color(0xFF0A0A16)
    val warn = Color(0xFFF5A524)
    val ok = Color(0xFF34D399)
    val err = Color(0xFFF87171)

    val text = Color(0xFFF5F7FC)
    val text2 = Color(0xFFBCC3D6)
    val text3 = Color(0xFF8F97AD)

    // --- tipografi (bab 3 panduan) ---
    val hero = 22.sp
    val title = 17.sp
    val body = 14.sp
    val label = 12.5.sp
    val meta = 11.sp

    val accent = Brush.linearGradient(listOf(acc1, acc2))
    val accentSoft = Brush.linearGradient(listOf(Color(0x4DA78BFA), Color(0x2E22D3EE)))
    val surfaceBrush = Brush.verticalGradient(listOf(surfMid, surfLow))

    // alias supaya pemanggilan lama tetap sah (satu aksen + warna status)
    val ink = bgDeep
    val violet = acc1
    val cyan = acc3
    val mint = ok
    val amber = warn
    val danger = err
    val glassHi = hairline
    val glassLo = hairlineSoft
    val lineHi = hairline
    val lineLo = hairlineSoft

    /** Rumus sudut konsentris: R_dalam = R_luar − Padding. */
    fun inner(outer: Dp, padding: Dp): Dp = (outer - padding).coerceAtLeast(0.dp)

    val cardOuter = 24.dp
    val gap = 12.dp
    val edge = 16.dp
    val cardPad = 16.dp
}

/** Mesh gradient (bab 2.5): beberapa titik warna muted yang melebur, bergerak pelan. */
@Composable
fun MeshGradient() {
    val t = rememberInfiniteTransition(label = "mesh")
    val a by t.animateFloat(0f, 1f, infiniteRepeatable(tween(34000), RepeatMode.Restart), label = "a")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(21000), RepeatMode.Reverse), label = "b")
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
            .background(T.surfaceBrush)
            .border(BorderStroke(1.dp, T.hairline), shape)
            .drawWithContent {
                drawContent()
                drawRect(
                    Brush.verticalGradient(listOf(Color(0x1AFFFFFF), Color.Transparent)),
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
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier
            .scale(scale)
            .defaultMinSize(48.dp, 48.dp)
            .then(
                if (primary) Modifier.shadow(12.dp, shape, ambientColor = T.acc1, spotColor = T.acc2)
                else Modifier
            )
            .clip(shape)
            .background(if (primary) T.accent else T.surfaceBrush)
            .border(1.dp, if (primary) Color(0x40FFFFFF) else T.hairline, shape)
            .clickable(interactionSource = inter, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Image(
                painterResource(icon), null,
                colorFilter = ColorFilter.tint(if (primary) T.onAcc else T.text),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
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
    Pressable(onClick = onClick, radius = 24.dp, minSize = 48.dp) {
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
fun ShimmerBox(modifier: Modifier = Modifier, radius: Dp = 12.dp, base: Color = Color(0x1FFFFFFF)) {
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
                        listOf(Color.Transparent, Color(0x40FFFFFF), Color.Transparent),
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

/** Floating bar kapsul, terpisah dari tepi bawah (bab 1.3) + bentuk melebar saat aktif. */
@Composable
fun FloatingNav(tab: Int, enabled: Boolean, onPick: (Int) -> Unit) {
    val icons = listOf(
        R.drawable.ic_spark to "Chat",
        R.drawable.ic_log to "Feed",
        R.drawable.ic_idea to "Ideas",
        R.drawable.ic_target to "Goals",
        R.drawable.ic_book to "Library"
    )
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = T.edge, vertical = 10.dp)
            .shadow(18.dp, shape, ambientColor = Color(0x66000000), spotColor = T.scrim)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xE626324A), Color(0xE616203A))))
            .border(1.dp, Color(0x40FFFFFF), shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icons.forEachIndexed { i, (icon, label) ->
            val active = tab == i && enabled
            val extra by animateDpAsState(if (active) 26.dp else 0.dp, spring(), label = "wide")
            val a by animateFloatAsState(if (active) 1f else 0f, tween(200), label = "nav")
            Pressable(onClick = { onPick(i) }, radius = 24.dp, minSize = 48.dp) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (active) T.accentSoft else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painterResource(icon), label,
                        colorFilter = ColorFilter.tint(if (active) T.text else T.text3),
                        modifier = Modifier.size(22.dp).scale(1f + 0.1f * a)
                    )
                    if (extra > 0.dp) {
                        Spacer(Modifier.width(extra))
                        Text(label, fontSize = T.meta, fontWeight = FontWeight.SemiBold, color = T.text)
                    }
                }
            }
        }
    }
}

/** Banner status bertema sendiri (bukan Toast), glass + garis aksen. */
@Composable
fun FloatingBanner(text: String, accent: Color = T.acc3, onDismiss: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color(0xF226324A), Color(0xF216203A))))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusDot(accent, true)
        Spacer(Modifier.width(10.dp))
        Text(text, fontSize = T.meta, color = T.text, maxLines = 2, modifier = Modifier.weight(1f))
        IconTap(R.drawable.ic_close, "tutup pesan", T.text3, 15.dp, onDismiss)
    }
}
