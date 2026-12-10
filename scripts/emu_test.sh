#!/bin/bash
# Jalankan emulator tanpa KVM (TCG), pasang APK, buka, ambil tangkapan layar + log.
export ANDROID_HOME=/opt/android-sdk
export PATH=$PATH:/opt/android-sdk/platform-tools:/opt/android-sdk/emulator
adb kill-server >/dev/null 2>&1; adb start-server >/dev/null 2>&1
nohup emulator -avd vidagent-test -no-window -no-audio -no-boot-anim \
  -gpu swiftshader_indirect -no-snapshot -accel off -memory 2048 \
  > /tmp/emu.log 2>&1 &
for i in $(seq 1 90); do
  b=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
  if [ "$b" = "1" ]; then echo "BOOT OK setelah $((i*10)) detik"; break; fi
  sleep 10
done
adb shell getprop sys.boot_completed | tr -d '\r'
echo "--- install"
adb install -r /root/muse-clone/app/build/outputs/apk/debug/app-debug.apk 2>&1 | tail -3
echo "--- start"
adb shell am start -n app.dnstoreid.agen/.MainActivity 2>&1 | tail -3
sleep 30
adb exec-out screencap -p > /root/muse-clone/shot_agen.png 2>/dev/null
ls -l /root/muse-clone/shot_agen.png
echo "--- crash log"
adb logcat -d 2>/dev/null | grep -iE 'FATAL|AndroidRuntime|app.dnstoreid.agen' | tail -25
echo "--- selesai"