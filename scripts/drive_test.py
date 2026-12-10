#!/usr/bin/env python3
"""Kendalikan aplikasi MusesAI di emulator lewat adb: isi provider, muat model, kirim perintah.

Bukti bahwa alur agent benar-benar jalan (bukan hanya UI tampil).
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ADB = "/opt/android-sdk/platform-tools/adb"
PKG = "app.dnstoreid.musesai"
ACT = "app.dnstoreid.agen.MainActivity"
BASE = "http://10.0.2.2:8123/v1"


def sh(*args, timeout=120):
    return subprocess.run([ADB, *args], capture_output=True, text=True, timeout=timeout)


def dump():
    for _ in range(3):
        sh("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        t = sh("shell", "cat", "/sdcard/ui.xml").stdout
        if "<hierarchy" in t:
            return ET.fromstring(t[t.index("<hierarchy"):])
        time.sleep(2)
    raise RuntimeError("dump UI gagal")


def nodes(root):
    out = []
    for n in root.iter("node"):
        b = n.get("bounds") or ""
        m = re.findall(r"\[(\d+),(\d+)\]", b)
        if len(m) == 2:
            x1, y1 = map(int, m[0])
            x2, y2 = map(int, m[1])
            out.append({
                "text": n.get("text") or "",
                "cls": n.get("class") or "",
                "hint": (n.get("content-desc") or ""),
                "cx": (x1 + x2) // 2,
                "cy": (y1 + y2) // 2,
            })
    return out


def tap_text(sub, exact=False, cls=None):
    r = dump()
    for n in nodes(r):
        hay = (n["text"] + " " + n["hint"]).strip()
        if not hay:
            continue
        ok = hay == sub if exact else sub.lower() in hay.lower()
        if ok and (cls is None or cls in n["cls"]):
            sh("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
            print(f"tap '{hay[:40]}' @ {n['cx']},{n['cy']}")
            return True
    return False


def type_into(text, index=0):
    r = dump()
    edits = [n for n in nodes(r) if "EditText" in n["cls"]]
    if len(edits) <= index:
        print("tidak ketemu EditText", index)
        return False
    e = edits[index]
    sh("shell", "input", "tap", str(e["cx"]), str(e["cy"]))
    time.sleep(1)
    sh("shell", "input", "text", text.replace(" ", "%s"))
    time.sleep(1)
    return True


def main():
    sh("shell", "am", "force-stop", PKG)
    time.sleep(2)
    sh("shell", "am", "start", "-n", f"{PKG}/{ACT}")
    time.sleep(12)
    print("== buka setelan")
    print("chip:", tap_text("pilih model"))
    time.sleep(3)
    print("base url:", type_into(BASE, 0))
    print("api key:", type_into("stubkey", 1))
    time.sleep(1)
    print("muat model:", tap_text("Muat model"))
    time.sleep(6)
    print("pilih model:", tap_text("musesai-test"))
    time.sleep(2)
    print("tutup:", tap_text("tutup"))
    time.sleep(3)
    print("== kirim perintah")
    print("input:", type_into("buka example.com", 0))
    sh("shell", "input", "keyevent", "66")
    print("kirim via Enter")
    time.sleep(30)
    sh("shell", "screencap", "-p", "/sdcard/v3.png")
    sh("pull", "/sdcard/v3.png", "/root/muse-clone/shot_v3.png")
    r = dump()
    texts = [n["text"] for n in nodes(r) if n["text"].strip()]
    print("TEXT DI LAYAR:")
    for t in texts[:25]:
        print("  -", t[:90])


if __name__ == "__main__":
    sys.exit(main())