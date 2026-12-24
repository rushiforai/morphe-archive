#!/bin/bash
# Fetches the pinned third-party pieces into vendor/, where CMakeLists.txt and
# hulu_mpd_filter.cpp expect them:
#   TinyXML-2 10.0.0 (zlib license), compiled into libhuluhook.so
#   ShadowHook 1.1.1 (MIT), header plus the prebuilt armeabi-v7a libshadowhook.so
#   from the official Maven Central AAR (the same file the patches ship)
set -euo pipefail
cd "$(dirname "$0")"
TX_REV=321ea883b7190d4e85cae5512a12e5eaa8f8731f   # tag 10.0.0
mkdir -p vendor/tinyxml2 vendor/shadowhook/include vendor/shadowhook/lib/armeabi-v7a
for f in tinyxml2.h tinyxml2.cpp LICENSE.txt; do
  curl -fsSL -o "vendor/tinyxml2/$f" "https://raw.githubusercontent.com/leethomason/tinyxml2/$TX_REV/$f"
done
AAR=$(mktemp -d)/shadowhook-1.1.1.aar
curl -fsSL -o "$AAR" https://repo1.maven.org/maven2/com/bytedance/android/shadowhook/1.1.1/shadowhook-1.1.1.aar
shasum -a 256 -c <<SUMS
cc1545a950ee42d28862ea1ac49a478a60204a562b7559ae44585423ec8721a3  $AAR
02f2389feb67fbb3efe42aaa6942034bc7d54695f357c5aac3cbd2f78a06ca4a  vendor/tinyxml2/tinyxml2.h
d5a7fd2ad255d716c4d2a64d5686f90c7e27a8285c49c59a5d105cb400bdf703  vendor/tinyxml2/tinyxml2.cpp
SUMS
unzip -o -j -q "$AAR" prefab/modules/shadowhook/include/shadowhook.h -d vendor/shadowhook/include
unzip -o -j -q "$AAR" jni/armeabi-v7a/libshadowhook.so jni/armeabi-v7a/libshadowhook_nothing.so \
  -d vendor/shadowhook/lib/armeabi-v7a
rm -f "$AAR"
