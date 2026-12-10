#!/usr/bin/env python3
"""Tangkap tiap tab + layar setelan sebagai bukti visual."""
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


def nodes(r):
    out = []
    if r is None:
        return out
    for n in r.iter("node"):
        m = re.findall(r"\[(\d+),(\d+)\]", n.get("bounds") or "")
        if len(m) != 2:
            continue
        x1, y1 = map(int, m[0])
        x2, y2 = map(int, m[1])
        out.append({"t": (n.get("text") or "").strip(), "d": (n.get("content-desc") or "").strip(),
                    "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2})
    return out


def tap(label):
    for n in nodes(dump()):
        hay = n["t"] or n["d"]
        if hay == label:
            sh("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
            print("tap", label, n["cx"], n["cy"])
            return True
    print("tidak ketemu:", label)
    return False


def shot(name):
    sh("shell", "screencap", "-p", "/sdcard/s.png")
    sh("pull", "/sdcard/s.png", f"/root/muse-clone/{name}")
    print("shot", name)


for tab, name in (("Feed", "v2_feed.png"), ("Ideas", "v2_ideas.png"),
                  ("Goals", "v2_goals.png"), ("Library", "v2_library.png")):
    tap(tab)
    time.sleep(7)
    shot(name)

tap("Chat")
time.sleep(4)
print("setelan:", tap("pilih model"))
time.sleep(7)
shot("v2_settings.png")
for n in nodes(dump()):
    if n["t"]:
        print(" -", n["t"][:70])