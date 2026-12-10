package app.dnstoreid.agen

import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sistem desain — mengikuti panduan skill `mobile-app-design-mastery`:
 * latar gradien (tidak pernah solid), permukaan glass semi-transparan, satu animasi
 * ambien yang selalu jalan, motion di setiap perubahan keadaan, ikon garis (bukan
 * glyph/emoji), target sentuh >= 48dp, dan tidak ada teks di bawah 11sp.
 */
object T {
    // keluarga warna baru (violet–indigo–cyan) supaya tidak mengulang gaya sesi lalu
    val ink = Color(0xFF07050F)
    val bgTop = Color(0xFF171034)
    val bgMid = Color(0xFF0D0A20)
    val bgBot = Color(0xFF05040C)
    val violet = Color(0xFF8B5CF6)
    val indigo = Color(0xFF6366F1)
    val cyan = Color(0xFF22D3EE)
    val magenta = Color(0xFFE879F9)
    val amber = Color(0xFFF5A524)
    val mint = Color(0xFF34D399)
    val danger = Color(0xFFF87171)

    val text = Color(0xFFF5F6FB)
    val text2 = Color(0xFFB8BED2)
    val text3 = Color(0xFF8D93A8)

    val glassHi = Color(0x1FFFFFFF)
    val glassLo = Color(0x08FFFFFF)
    val lineHi = Color(0x2EFFFFFF)
    val lineLo = Color(0x0AFFFFFF)

    val accent = Brush.linearGradient(listOf(violet, cyan))
    val accentSoft = Brush.linearGradient(listOf(Color(0x558B5CF6), Color(0x3322D3EE)))

    // ukuran huruf: tidak ada yang di bawah 11sp
    val meta = 11.sp
    val body = 12.5.sp
    val label = 13.sp
    val title = 15.sp
    val hero = 20.sp
}

/** Gradien latar + aurora bergerak + kilau yang menyapu pelan. */
@Composable
fun AmbientBackground() {
    val t = rememberInfiniteTransition(label = "ambient")
    val drift by t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(26000), RepeatMode.Restart), label = "drift"
    )
    val sheen by t.animateFloat(
        0f, 1f, infiniteRepeatable(tween(9000), RepeatMode.Reverse), label = "sheen"
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(T.bgTop, T.bgMid, T.bgBot)))
        fun blob(cx: Float, cy: Float, r: Float, c: Color) = drawCircle(
            brush = Brush.radialGradient(listOf(c, Color.Transparent), Offset(cx, cy), r),
            radius = r, center = Offset(cx, cy)
        )
        val a = sin(drift * 6.2832f)
        val b = cos(drift * 6.2832f)
        blob(w * (0.22f + 0.10f * a), h * (0.10f + 0.04f * b), w * 1.15f, Color(0x5A6D28D9))
        blob(w * (0.88f - 0.08f * b), h * (0.34f + 0.05f * a), w * 0.85f, Color(0x3D22D3EE))
        blob(w * (0.40f + 0.06f * b), h * (0.92f - 0.04f * a), w * 1.0f, Color(0x4A4F46E5))
        blob(w * (0.70f + 0.05f * a), h * 0.62f, w * 0.55f, Color(0x2EE879F9))
        // kilau diagonal tipis
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, Color(0x14FFFFFF), Color.Transparent),
                start = Offset(-w + sheen * 3f * w, 0f),
                end = Offset(w * 0.6f + sheen * 3f * w, h)
            )
        )
    }
}

/** Permukaan glass: isian gradien + garis tepi gradien + sorot atas. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 22.dp,
    glow: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    androidx.compose.foundation.layout.Column(
        modifier
            .then(
                if (glow != null) Modifier.shadow(14.dp, shape, ambientColor = glow, spotColor = glow)
                else Modifier
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(T.glassHi, T.glassLo)))
            .border(BorderStroke(1.dp, Brush.verticalGradient(listOf(T.lineHi, T.lineLo))), shape)
            .drawBehind {
                // sorot tipis di tepi atas
                drawRect(
                    Brush.verticalGradient(listOf(Color(0x1AFFFFFF), Color.Transparent)),
                    size = androidx.compose.ui.geometry.Size(size.width, 1.5f)
                )
            },
        content = content
    )
}

/** Semua yang bisa disentuh: mengecil saat ditekan (target >= 48dp). */
@Composable
fun Pressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minSize: Dp = 48.dp,
    radius: Dp = 20.dp,
    glow: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val inter = remember { MutableInteractionSource() }
    val pressed by inter.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.94f else 1f,
        spring(dampingRatio = 0.6f, stiffness = 700f), label = "press"
    )
    Box(
        modifier
            .scale(scale)
            .defaultMinSize(minSize, minSize)
            .clip(RoundedCornerShape(radius))
            .clickable(interactionSource = inter, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Tombol utama (gradien + glow) atau sekunder (glass). */
@Composable
fun PillBtn(
    label: String,
    primary: Boolean = false,
    icon: Int? = null,
    onClick: () -> Unit
) {
    val inter = remember { MutableInteractionSource() }
    val pressed by inter.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.95f else 1f, spring(dampingRatio = 0.6f, stiffness = 700f), label = "pill"
    )
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier
            .scale(scale)
            .defaultMinSize(48.dp, 48.dp)
            .then(
                if (primary) Modifier.shadow(12.dp, shape, ambientColor = T.violet, spotColor = T.cyan)
                else Modifier
            )
            .clip(shape)
            .then(if (primary) Modifier.background(T.accent) else Modifier.background(Brush.verticalGradient(listOf(T.glassHi, T.glassLo))))
            .then(if (primary) Modifier else Modifier.border(1.dp, T.lineHi, shape))
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Image(
                painterResource(icon), null,
                colorFilter = ColorFilter.tint(if (primary) Color(0xFF0B0716) else T.text),
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            label,
            fontSize = T.label,
            fontWeight = FontWeight.SemiBold,
            color = if (primary) Color(0xFF0B0716) else T.text
        )
    }
}

/** Ikon garis dengan area sentuh 48dp. */
@Composable
fun IconTap(
    icon: Int,
    contentDescription: String?,
    tint: Color = T.text2,
    size: Dp = 19.dp,
    onClick: () -> Unit
) {
    Pressable(onClick = onClick, radius = 24.dp, minSize = 48.dp) {
        Image(
            painterResource(icon), contentDescription,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(size)
        )
    }
}

/** Titik status yang berdenyut saat agen bekerja. */
@Composable
fun PulseDot(color: Color, pulse: Boolean) {
    val t = rememberInfiniteTransition(label = "dot")
    val s by t.animateFloat(
        1f, if (pulse) 2.1f else 1f,
        infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "s"
    )
    val alpha by t.animateFloat(
        1f, if (pulse) 0.35f else 1f,
        infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "a"
    )
    Box(
        Modifier.size(9.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(9.dp).scale(s).clip(CircleShape)
                .background(color.copy(alpha = if (pulse) alpha * 0.35f else 0.18f))
        )
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
    }
}

/** Banner melayang di atas (bukan toast sistem), tema gelap glass. */
@Composable
fun FloatingBanner(text: String, accent: Color = T.cyan, onDismiss: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
            .shadow(18.dp, RoundedCornerShape(18.dp), ambientColor = accent, spotColor = accent)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color(0xE61A1430), Color(0xE6100C22))))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PulseDot(accent, true)
        Spacer(Modifier.width(9.dp))
        Text(text, fontSize = T.meta, color = T.text, maxLines = 2, modifier = Modifier.weight(1f))
        IconTap(R.drawable.ic_close, "tutup pesan", T.text3, 15.dp, onDismiss)
    }
}
