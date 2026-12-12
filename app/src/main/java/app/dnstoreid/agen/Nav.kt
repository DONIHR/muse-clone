package app.dnstoreid.agen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Struktur navigasi mengikuti Muse asli (lihat MUSE-STRUKTUR.md):
 * panel samping (drawer) dengan dua bagian TAB dan LAINNYA, plus Cari di bawah.
 * Bukti kode Muse: header/view/HatchTabScreenKt (rememberSidePanelLeadingButtonClick),
 * navigation/HatchSidePanelContentKey, label resource Obrolan utama/Kabar/Ide/Sasaran/
 * Galeri/Konektor/Buat ruang/Cari.
 */
enum class Dest(val label: String, val icon: Int) {
    CHAT("Obrolan utama", R.drawable.ic_ms_forum),
    KABAR("Kabar", R.drawable.ic_ms_newspaper),
    IDE("Ide", R.drawable.ic_ms_lightbulb),
    SASARAN("Sasaran", R.drawable.ic_ms_track_changes),
    RIWAYAT("Riwayat", R.drawable.ic_ms_history),
    SKILL("Skill", R.drawable.ic_ms_auto_awesome),
    TOOLS("Tools", R.drawable.ic_ms_terminal),
    GALERI("Galeri", R.drawable.ic_ms_photo_library),
    KONEKTOR("Konektor", R.drawable.ic_ms_hub),
    CARI("Cari", R.drawable.ic_ms_search)
}

val TAB_SECTION = listOf(Dest.CHAT, Dest.KABAR, Dest.IDE, Dest.SASARAN, Dest.GALERI)
val OTHER_SECTION = listOf(Dest.KONEKTOR, Dest.RIWAYAT, Dest.SKILL, Dest.TOOLS)

@Composable
private fun SectionLabel(text: String) {
    Text(
        text, fontSize = T.meta, color = T.text3, letterSpacing = 1.2.sp,
        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 5.dp)
    )
}

@Composable
private fun DrawerItem(label: String, icon: Int, active: Boolean, onClick: () -> Unit) {
    Pressable(onClick = onClick, radius = 14.dp, minSize = 40.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (active) T.accentSoft else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painterResource(icon), label,
                colorFilter = ColorFilter.tint(if (active) T.acc3 else T.text2),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                label, fontSize = T.label, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                color = if (active) T.text else T.text2
            )
        }
    }
}

/** Panel samping kiri — persis model navigasi Muse (drawer), bukan bottom bar. */
@Composable
fun SidePanel(
    open: Boolean,
    current: Dest,
    query: String,
    onQuery: (String) -> Unit,
    onPick: (Dest) -> Unit,
    onCreateSpace: () -> Unit,
    onClose: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        // Scrim dan panel dalam satu Box: pointer scrim tidak menyapu item drawer.
        AnimatedVisibility(visible = open, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxSize().background(T.scrim).clickable(onClick = onClose)
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = slideInHorizontally { -it },
            exit = slideOutHorizontally { -it }
        ) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .widthIn(max = 300.dp)
                    .fillMaxWidth(0.84f)
                    .background(Brush.verticalGradient(listOf(T.surfHigh, T.bgMid)))
                    .border(1.dp, T.hairline, RoundedCornerShape(0.dp))
                    .padding(top = 10.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("MusesAI", fontSize = T.title, fontWeight = FontWeight.Bold, color = T.text)
                    Spacer(Modifier.weight(1f))
                    IconTap(R.drawable.ic_ms_close, "tutup panel", T.text2, 18.dp, onClose)
                }

                SectionLabel("TAB")
                TAB_SECTION.forEach { d ->
                    Box(Modifier.padding(horizontal = 8.dp)) {
                        DrawerItem(d.label, d.icon, d == current) { onPick(d) }
                    }
                }

                SectionLabel("LAINNYA")
                OTHER_SECTION.forEach { d ->
                    Box(Modifier.padding(horizontal = 8.dp)) {
                        DrawerItem(d.label, d.icon, d == current) { onPick(d) }
                    }
                }
                Box(Modifier.padding(horizontal = 8.dp)) {
                    DrawerItem("Buat ruang", R.drawable.ic_ms_group_add, false, onCreateSpace)
                }

                Spacer(Modifier.weight(1f))

                TextField(
                    value = query,
                    onValueChange = {
                        onQuery(it)
                        if (it.isNotBlank()) onPick(Dest.CARI)
                    },
                    placeholder = { Text("Cari", fontSize = T.label, color = T.text3) },
                    leadingIcon = {
                        Image(
                            painterResource(R.drawable.ic_ms_search), null,
                            colorFilter = ColorFilter.tint(T.text3), modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.label, color = T.text),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onPick(Dest.CARI) }),
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Pal.hairlineSoft.value, unfocusedContainerColor = Pal.chipFill.value,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = T.acc3, focusedTextColor = T.text, unfocusedTextColor = T.text
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp)
                )
            }
        }
    }
}

/** Modal glass untuk aksi (bukan AlertDialog bawaan sistem, sesuai panduan bab 2.2). */
@Composable
fun GlassModal(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(T.scrim).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.padding(24.dp).clickable(onClick = {})) {
            GlassPanel(Modifier.fillMaxWidth(), radius = 26.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontSize = T.title, fontWeight = FontWeight.SemiBold, color = T.text)
                    Spacer(Modifier.weight(1f))
                    IconTap(R.drawable.ic_ms_close, "tutup", T.text2, 16.dp, onDismiss)
                }
                Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp)) { content() }
            }
        }
    }
}

/** Dialog "Buat ruang" — Muse: spaces/view + SpaceRenameDialogKt, SpaceShareLinkSheetKt. */
@Composable
fun CreateSpaceDialog(onCreate: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    GlassModal("Buat ruang", onDismiss) {
        Text(
            "Ruang dipakai untuk mengerjakan sesuatu bersama orang lain — seperti di Muse.",
            fontSize = T.meta, color = T.text2, modifier = Modifier.padding(bottom = 12.dp)
        )
        TextField(
            value = name, onValueChange = { name = it },
            placeholder = { Text("nama ruang", fontSize = T.body, color = T.text3) },
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = T.body, color = T.text),
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Pal.chipFill.value, unfocusedContainerColor = Pal.chipFill.value,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = T.acc3, focusedTextColor = T.text, unfocusedTextColor = T.text
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.End) {
            PillBtn("Batal", false) { onDismiss() }
            Spacer(Modifier.width(8.dp))
            PillBtn("Buat", true, R.drawable.ic_ms_add) {
                if (name.isNotBlank()) onCreate(name.trim())
            }
        }
    }
}