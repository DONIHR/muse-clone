#!/usr/bin/env python3
"""Uji alur MusesAI end-to-end dengan polling (emulator lambat, jangan pakai sleep tetap)."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET

ADB = "/opt/android-sdk/platform-tools/adb"
PKG = "app.dnstoreid.musesai"
ACT = "app.dnstoreid.agen.MainActivity"
BASE = "http://10.0.2.2:8123/v1"


def sh(*args, timeout=180):
    return subprocess.run([ADB, *args], capture_output=True, text=True, timeout=timeout)


def dump():
    for _ in range(4):
        sh("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        t = sh("shell", "cat", "/sdcard/ui.xml").stdout
        i = t.find("<hierarchy")
        if i >= 0:
            try:
                return ET.fromstring(t[i:])
            except ET.ParseError:
                pass
        time.sleep(2)
    return None


def nodes(root):
    out = []
    for n in root.iter("node"):
        b = n.get("bounds") or ""
        m = re.findall(r"\[(\d+),(\d+)\]", b)
        if len(m) != 2:
            continue
        x1, y1 = map(int, m[0])
        x2, y2 = map(int, m[1])
        out.append({
            "text": (n.get("text") or "").strip(),
            "cls": n.get("class") or "",
            "desc": (n.get("content-desc") or "").strip(),
            "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2,
        })
    return out


def screen_texts():
    r = dump()
    return [n["text"] for n in nodes(r) if n["text"]] if r is not None else []


def wait_for(pred, label, seconds=120):
    t0 = time.time()
    while time.time() - t0 < seconds:
        if pred():
            print(f"OK  {label} ({int(time.time()-t0)}s)")
            return True
        time.sleep(4)
    print(f"GAGAL {label} setelah {seconds}s")
    return False


def tap(sub, exact=False):
    r = dump()
    if r is None:
        return False
    for n in nodes(r):
        hay = n["text"] or n["desc"]
        if not hay:
            continue
        if (hay == sub) if exact else (sub.lower() in hay.lower()):
            sh("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
            print(f"tap {hay[:40]!r} @{n['cx']},{n['cy']}")
            return True
    return False


def fill(text, offset_y=0, nth=0, verify=None):
    """Isi EditText ke-n. Kosongkan dulu, ketik, lalu verifikasi lewat dump."""
    r = dump()
    edits = [n for n in nodes(r) if "EditText" in n["cls"]] if r is not None else []
    if len(edits) <= nth:
        print(f"tidak ada EditText #{nth} (ada {len(edits)})")
        return False
    e = edits[nth]
    sh("shell", "input", "tap", str(e["cx"]), str(e["cy"] + offset_y))
    time.sleep(2)
    # hapus isi lama
    for _ in range(40):
        sh("shell", "input", "keyevent", "67")
    sh("shell", "input", "text", text.replace(" ", "%s"))
    time.sleep(2)
    want = verify or text.split("//")[-1][:12]
    ok = wait_for(lambda: any(want in t for t in screen_texts()), f"isi kolom {nth} = {want}", 30)
    sh("shell", "input", "keyevent", "4")   # tutup keyboard
    time.sleep(1)
    return ok


def shot(name):
    sh("shell", "screencap", "-p", "/sdcard/s.png")
    sh("pull", "/sdcard/s.png", f"/root/muse-clone/{name}")
    print("shot:", name)


def main():
    sh("shell", "am", "force-stop", PKG)
    time.sleep(2)
    sh("shell", "am", "start", "-n", f"{PKG}/{ACT}")
    wait_for(lambda: any("MusesAI" in t for t in screen_texts()), "aplikasi terbuka", 90)

    print("== setelan")
    tap("pilih model")
    time.sleep(3)
    fill(BASE, verify="8123")
    fill("stubkey", nth=1, verify="stubkey")
    tap("Muat model")
    wait_for(lambda: any("musesai-test" in t or "tersedia" in t for t in screen_texts()),
             "daftar model muncul", 150)
    shot("shot_settings.png")
    tap("musesai-test")
    time.sleep(2)
    tap("tutup")
    time.sleep(2)

    print("== kirim perintah")
    r = dump()
    edits = [n for n in nodes(r) if "EditText" in n["cls"]] if r is not None else []
    if not edits:
        print("kolom chat tidak ketemu")
        return 1
    e = edits[0]
    sh("shell", "input", "tap", str(e["cx"]), str(e["cy"]))
    time.sleep(2)
    sh("shell", "input", "text", "buka%scontoh")
    sh("shell", "input", "keyevent", "66")
    print("perintah dikirim")

    ok = wait_for(lambda: any("Example Domain" in t or "Selesai" in t or "Browser" in t
                              for t in screen_texts()), "jawaban / kartu browser muncul", 240)
    shot("shot_hasil.png")
    print("TEXT:")
    for t in screen_texts()[:20]:
        print("  -", t[:90])
    return 0 if ok else 2


if __name__ == "__main__":
    raise SystemExit(main())