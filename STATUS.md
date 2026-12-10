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
- [x] Edge-to-edge (bar sistem transparan + inset status bar).
- [x] Uji emulator: chat + kartu Browser + Setelan ter-render, tanpa crash.
- [ ] Uji jalan di emulator (system-image android-29 tersedia; TANPA KVM → pakai
      `scripts/emu_test.sh`, TCG lambat). Hasil: shot_agen.png
- [ ] Uji sungguhan dengan provider user (butuh base URL + key)
- [ ] Repo git + push (menunggu /root/.github-token)

## Catatan desain (selera user)
Gelap + gradien, teks kecil, kartu rapat, animasi halus, tanpa emoji, tanpa card
besar-besar. Tombol pil gradien.

## Berkas
- Proyek: /root/muse-clone
- APK: app/build/outputs/apk/debug/app-debug.apk