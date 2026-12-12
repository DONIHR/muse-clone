# MusesAI — Status

## v0.8 (2026-12-12) — desain classic-modern + OAuth konektor
- Desain (perintah user): hitam pekat gradasi tipis `#050505->#0A0A0C->#151518`, garis lurus diagonal atas-kanan -> kiri-bawah (`x+y=c`) gradien putih tipis mewah (glow hero 0.42 + mikro 22dp alpha 0.045), watermark miring -40deg "Muses" tengah-kiri + "AI" kanan berpendar (shadow). Bulan/orb/bintang lama dihapus. Card: hitam gradien diagonal opak + border gradien putih + tekstur diagonal dalam panel; teks tajam (putih/#D6DCEC/#AEB8CC). Terverifikasi screenshot v14_chat (vision: garis + tulisan aura ada, tanpa bulan).
- Lampiran (+): 4 tile Foto/Kamera/Video/File sama lebar, terbukti runtime v14_plus (dump bounds + vision).
- Konektor: katalog 51 aplikasi berkategori (sebelumnya 38) + search + terhubung naik ke atas. Alur asli ditiru dari dex: katalog -> detail -> consent sheet -> Custom Tab OAuth (PKCE S256, state) -> deep link `musesai://oauth-callback` -> tukar token -> vault AES-GCM Android Keystore -> izin per konektor -> cabut/revoke. Client ID diisi di Setelan > Konektor (OAuth), tersimpan terenkripsi; TANPA client ID tidak pernah diklaim terhubung (Gmail consent terbukti berhenti di sheet Client ID, prefs Gmail=0; deep link palsu state-salah ditolak tanpa koneksi). Non-OAuth = koneksi lokal jujur berlabel.
- Kabar: teks "3x sehari otomatis" diganti jujur "dibuat manual — terjadwal otomatis belum ada"; subtitle diperbaiki.
- Skills Hermes: katalog (android-accessibility/adb/design-guidelines/fec-ui-design) + clone GitHub tervetting (claude-android-ninja, compose-kotlin kit, android-development, gh-* arsitektur/testing/permissions/edge-to-edge/adaptive) + skill lokal `android-frontier-design`. skills_list 61 -> 77.
- Belum: OAuth live butuh Client ID asli user (tidak ada di server); pinch zoom WebView; push GitHub (gh belum login, tidak ada remote).
- Commit lokal v0.8 di bawah; push menunggu token/remote user.


## v0.7 (2026-12-12) — kelengkapan batch
- Kirim pesan: SATU gelembung user per kirim (sebelumnya loop per-URI + bubble tambahan). Replay riwayat ke agent memakai role asli via `pushMessage` (mapping error→assistant). Terverifikasi runtime: teks uji muncul tepat 1× di UI dump, screenshot v11_sent.
- Persist sesi: snapshot chat aktif disimpan sebelum serialisasi; timestamp meta = waktu pesan terakhir per sesi (bukan 0L).
- Routing drawer: cabang Riwayat/Skill/Tools kini didahulukan di `when` (sebelumnya tertutup cabang CHAT/KONEKTOR). Terverifikasi runtime: Riwayat obrolan (v12_riwayat), Skill agen (v12_skill2), Tools agen (v12_tools2), Konektor katalog 38 (v12_katalog2).
- Drawer: scrim + panel dalam satu Box (pointer scrim tidak menyapu item), latar panel opak `surfHigh→bgMid` (ghosting hilang, v11_drawer vision bersih). Tile Lampiran diberi weight(1f) per item.
- Skill toggle menginstruksi agent (`skillInstruksi` → `withSkills` di `agent.step`); toggle Tools dari route DAN sheet sinkron ke `agent.toolsAktif`.
- WebView: `textZoom=80`, `loadWithOverviewMode=false`, `displayZoomControls=false`.
- Tanpa emoji di UI pesan: lampiran ikon vektor `ic_ms_attach_file`; reaksi ikon vektor berlabel.
- Alpha blob MeshGradient diturunkan agar teks tidak tenggelam.
- Belum terverifikasi runtime: tile Lampiran 4 item (Foto/Kamera/Video/File) setelah weight — emulator OOM mati sebelum screenshot ulang; OAuth sungguhan ke provider katalog belum (koneksi lokal); pinch zoom WebView.
- Push GitHub: belum ada remote/token (`gh` belum login) — commit lokal saja.

# Agen (klon Muse) — status & rencana

Target: APK Android yang meniru alur kerja Muse (chat + kartu Browser + ambil alih),
TAPI: model dari provider sendiri (base URL + API key), semua dijalankan di HP
(tidak ada server Meta).

## Keputusan
- Stack: Kotlin + Compose (cache: AGP 8.5.2, Kotlin 1.9.23, compiler ext 1.5.11,
  BOM 2024.10.01, material3 1.3.1, activity-compose 1.9.3). Tanpa OkHttp (tidak
  ada di cache) → `HttpURLConnection` + `org.json` (bawaan Android).
- Browser = `WebView` di HP (bukan VNC/VM seperti Muse). Ambil alih = user sentuh
  WebView langsung; agent berhenti saat mode `human`.
- Provider: OpenAI-compatible. `GET {base}/models` untuk daftar model otomatis,
  `POST {base}/chat/completions` untuk chat + tool calling.
- Tools agent: `open_url`, `read_page`, `click_text`, `click_xy`, `type_text`,
  `press_key`, `screenshot` (untuk model vision).
- API key disimpan di SharedPreferences (catatan: belum EncryptedSharedPreferences,
  karena androidx.security tidak ada di cache).

## Langkah
- [x] Bongkar APK Muse: label "Muse", package `com.facebook.aura`, signer Meta.
      Ada `assets/vmvnc/novnc-rfb.js` + `vnc.html` → Muse memakai VM browser di
      server mereka, di-stream VNC. Itu bagian yang kita ganti dengan WebView lokal.
- [x] Probe SDK: /opt/android-sdk (platform android-35, build-tools 34/35), Java 17.
- [x] Scaffold Gradle + Compose
- [x] Api.kt (models, chat completions + tools, fallback tanpa tools)
- [x] Agent.kt (loop tool ↔ WebView, mode agent/human)
- [x] MainActivity.kt (chat + kartu Browser + sheet setelan)
- [x] Build APK + verifikasi badging & signature (8.4MB, label Agen)
- [x] Riset UI Muse di web (Play Store, ai.meta.com, about.fb.com, panduan pemakaian):
      5 tab = Chat, Feed, Ideas, Goals, Library; setelan bergrup kartu (Subscription,
      Connectors, Wallet, Credentials, Permissions, Channels, Devices, Notifications,
      Appearance, App lock, Default assistant, Data controls). Tersimpan sebagai skill
      `muse-app-reference`.
- [x] Tampilan v2: 5 tab + nav bawah, header identitas + kapsul status, kartu Browser
      (ikon amber "Perlu tindakan" + pratinjau + Ambil alih), composer kapsul
      (plus / mic / kirim biru), latar aurora bergerak, ikon garis vector.
- [x] Tampilan v3 (Material 3 Expressive, sesuai PDF panduan pengguna): sistem desain di
      `Design.kt` — tonal surface stepping + hairline 12%, mesh gradient muted, sudut
      konsentris (T.inner), grid 8dp (margin 16, gap 12, card pad 16), spring
      MediumBouncy+StiffnessLow + tekan 0.96f + haptic, shimmer skeleton, waveform
      progress, nav kapsul melayang (label melebar saat aktif), banner dalam alur.
- [x] Struktur asli dibaca dari kode APK (bukan screenshot): lihat `MUSE-STRUKTUR.md`.
      7 dex → `dexdump` (78.559 kelas, 290 navigation key) + 491.720 baris resource.
      Hasil: navigasi Muse = **drawer kiri** dengan bagian TAB (Obrolan utama, Kabar, Ide,
      Sasaran, Galeri) + LAINNYA (Konektor, Buat ruang) + kolom Cari di bawah.
      Kelas layar asli: `header/view/HatchTabScreenKt`, `feed/view/FeedTabScreenKt`,
      `ideas/view/HatchIdeasTabScreenKt`, `library/view/HatchGoalsTabScreenKt`,
      `library/view/HatchLibraryTabScreenKt` (ARTIFACTS_TAB_INDEX = Galeri),
      `pairs/ConnectionsTabScreenKt`.
- [x] APK v4: drawer sesuai Muse + label Indonesia asli + ikon Material Symbols asli
      (diunduh dari google/material-design-icons, 20 ikon → `ic_ms_*.xml`), 7 tujuan
      (Obrolan utama/Kabar/Ide/Sasaran/Galeri/Konektor/Cari), floating nav 5 TAB
      (panduan bab 1.3), semua layar berisi (Kabar: kartu arahan + postingan; Ide: baris
      swipe/chevron; Sasaran: bagian SASARAN/SELESAI + progres; Galeri: grid 2 kolom;
      Konektor: baris koneksi + ruang; Cari: filter lintas data).
- [x] Uji emulator ulang (emulator mati → dijalankan TCG lagi; stub provider yang macet
      dimatikan lalu dijalankan ulang): drawer muncul benar, agen menyelesaikan tugas,
      kartu Browser + Ambil alih tampil, kelima ikon nav terlihat, tanpa crash.
- [ ] Uji jalan di emulator (system-image android-29 tersedia; TANPA KVM → pakai
      `scripts/emu_test.sh`, TCG lambat). Hasil: shot_agen.png
- [x] v5 (11 Des 2026): Muse murni — drawer saja (FloatingNav dihapus), ikon lama diganti Material Symbols (6 ikon baru: language/web/touch_app/keyboard/close/open_in_full), 8 ikon rusak format `d=` diperbaiki (crash Galeri), mode Terang/Gelap/Sistem jalan (palet `Pal`+`applyMode`), gradle wrapper 8.9 ditambah.
- [x] Uji emulator v5: chat, drawer TAB/LAINNYA+Cari, Kabar, Galeri (+Sasaran), Setelan+Tampilan Terang/Gelap — terverifikasi screenshot+UI dump, tanpa crash (setelah fix ikon).
- [x] v6 (11 Des 2026): latar langit malam mode gelap — gradasi + bulan sabit bercorona + 90 bintang kecil (berkelip) + 8 orb melayang di `MeshGradient`; Terang tetap gradasi biru muda.
- [x] v7 (11 Des 2026): tampilan modern padat — tipografi kecil (hero 15/title 12.5/body 11/label 10/meta 9sp), spacing rapat (edge 12/gap 8/pad 12, radius 18), drawer 300dp glass transparan item 40dp, GlassPanel transparan 88-92%, PillBtn/IconTap 40dp.
- [ ] Uji sungguhan dengan provider user (butuh base URL + key)
- [ ] Repo git + push (belum ada remote/token di server)

## Catatan desain (selera user)
Gelap + gradien, teks kecil, kartu rapat, animasi halus, tanpa emoji, tanpa card
besar-besar. Tombol pil gradien.

## Berkas
- Proyek: /root/muse-clone
- APK: app/build/outputs/apk/debug/app-debug.apk