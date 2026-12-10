#!/usr/bin/env python3
"""Buka layar browser (pemicu tangkap piksel), tunggu, tutup, lalu potret kartu."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET

ADB = "/opt/android-sdk/platform-tools/adb"


def sh(*a, t=180):
    return subprocess.run([ADB, *a], capture_output=True, text=True, timeout=t)


def dump():
    for _ in range(4):
        sh("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        s = sh("shell", "cat", "/sdcard/ui.xml").stdout
        i = s.find("<hierarchy")
        if i >= 0:
            try:
                return ET.fromstring(s[i:])
            except ET.ParseError:
                pass
        time.sleep(2)
    return None


def find(pred):
    r = dump()
    if r is None:
        return None
    for n in r.iter("node"):
        m = re.findall(r"\[(\d+),(\d+)\]", n.get("bounds") or "")
        if len(m) != 2:
            continue
        x1, y1 = map(int, m[0])
        x2, y2 = map(int, m[1])
        d = {"t": (n.get("text") or "").strip(), "d": (n.get("content-desc") or "").strip(),
             "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2}
        if pred(d):
            return d
    return None


def tap(pred, what):
    n = find(pred)
    if n:
        sh("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
        print("tap", what, n["cx"], n["cy"])
        return True
    print("tidak ketemu", what)
    return False


def shot(name):
    sh("shell", "screencap", "-p", "/sdcard/s.png")
    sh("pull", "/sdcard/s.png", f"/root/muse-clone/{name}")
    print("shot", name)


tap(lambda d: d["t"] == "buka layar penuh", "buka layar penuh")
time.sleep(10)
shot("browser_screen.png")
tap(lambda d: d["d"] == "tutup browser", "tutup browser")
time.sleep(8)
shot("card_thumb.png")
for n in (dump() or ET.Element("x")).iter("node"):
    if (n.get("text") or "").strip():
        print(" -", (n.get("text") or "").strip()[:70])