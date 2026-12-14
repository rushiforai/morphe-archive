#!/bin/sh
# Build classic GTA: SA 2.11's mod loader and mods (arm64-v8a) into the patches' resources
# (patches/src/main/resources/sa/). Their sources are their own repos (defaults under ../../../../../sa211/):
#   MODLOADER      github.com/RAZORRZR0/modloader-android                 (git/modloader-android)
#   PERFOVERLAY    PerfOverlay-Android                                    (git/PerfOverlay-Android)
#   PERFBOOST      PerfBoost-Android                                      (git/PerfBoost-Android)
#   LIMITADJUSTER  github.com/RAZORRZR0/III.VC.SA.LimitAdjuster-Android   (git/III.VC.SA.LimitAdjuster-Android)
#   PROJECT2DFX    Project2DFX-Android                                    (git/Project2DFX-Android)
#   SKYGFX         skygfx-android                                         (skygfx-android)
#   PCLOADINGSCREEN PCLoadingScreen-Android                               (git/PCLoadingScreen-Android)
#   PROJECTPROPS   github.com/RAZORRZR0/Project-Props-Android             (git/Project-Props-Android)
#   CLEO           github.com/RAZORRZR0/CLEO-ANDROID                      (git/CLEO-ANDROID)
#   REALTRAFFICFIX github.com/RAZORRZR0/real-traffic-fix                  (git/real-traffic-fix-Android)
# PS2Timecyc/ (the PS2 time cycle in the mobile format, and the PS2 seabed) is kept in the resources as it is.
set -e
HERE="$(cd "$(dirname "$0")" && pwd)"
OUT="$HERE/../../patches/src/main/resources/sa"
ROOT="$HERE/../../../../.."
MODLOADER="${MODLOADER:-$ROOT/sa211/git/modloader-android}"
PERFOVERLAY="${PERFOVERLAY:-$ROOT/sa211/git/PerfOverlay-Android}"
PERFBOOST="${PERFBOOST:-$ROOT/sa211/git/PerfBoost-Android}"
mkdir -p "$OUT/modloader"

echo "== modloader ($MODLOADER)"
"$MODLOADER/build.sh"
rm -f "$OUT"/modloader/*.so
cp "$MODLOADER"/build/libmodloader.so "$MODLOADER"/build/libstd.*.so "$MODLOADER"/build/libshadowhook_nothing.so "$OUT/modloader/"

plugin() {  # plugin <repo> <name>: builds lib<name>.so and its default <name>.ini
    echo "== $2 ($1)"
    (cd "$1" && ML="$MODLOADER" ./build.sh)
    cp "$1/build/lib$2.so" "$OUT/"
    # Its default settings, as the plugin writes them when there is no ini (kDefaultIni in src/main.cpp)
    python3 - "$1/src/main.cpp" "$OUT/$2.ini" <<'PY'
import re, sys
src = open(sys.argv[1]).read()
body = re.search(r'kDefaultIni\s*=\s*(.*?);\n', src, re.S).group(1)
text = "".join(bytes(m, "utf-8").decode("unicode_escape") for m in re.findall(r'"((?:[^"\\]|\\.)*)"', body))
open(sys.argv[2], "w").write(text)
PY
}
plugin "$PERFOVERLAY" PerfOverlay
plugin "$PERFBOOST" PerfBoost
# The other mods, each built from its last commit (uncommitted work in a checkout stays out of the patches)
NDK="${ANDROID_NDK:-$HOME/Library/Android/sdk/ndk/27.3.13750724}"
TMP="$(mktemp -d)"
trap 'rm -rf "${TMP:?}"' EXIT
mod() {  # mod <repo> <dir in it with CMakeLists.txt> <library>
    echo "== $3 ($1)"
    mkdir -p "$TMP/$3" && git -C "$1" archive HEAD | tar -x -C "$TMP/$3"
    cmake -S "$TMP/$3/$2" -B "$TMP/$3/build" -G Ninja -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
        -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-28 -DANDROID_STL=c++_static -DCMAKE_BUILD_TYPE=Release \
        -DML="$MODLOADER" >/dev/null
    cmake --build "$TMP/$3/build" >/dev/null
    cp "$TMP/$3/build/$3" "$OUT/"
}
mod "${LIMITADJUSTER:-$ROOT/sa211/git/III.VC.SA.LimitAdjuster-Android}" . libIII.VC.SA.LimitAdjuster.so
mod "${PROJECT2DFX:-$ROOT/sa211/git/Project2DFX-Android}" . libSALodLights.so
git -C "${PROJECT2DFX:-$ROOT/sa211/git/Project2DFX-Android}" show HEAD:data/SALodLights.dat > "$OUT/SALodLights.dat"
mod "${SKYGFX:-$ROOT/sa211/skygfx-android}" . libskygfx.so
# Its default skygfx.ini (kDefaults in src/main.cpp, as the plugin writes it), so the patch can set keys in it
git -C "${SKYGFX:-$ROOT/sa211/skygfx-android}" show HEAD:src/main.cpp | python3 -c '
import re, sys
body = re.search(r"kDefaults\[\]\s*=\s*\{(.*?)\n\s*\};", sys.stdin.read(), re.S).group(1)
text = "[SkyGfx]\n"
for e in re.findall(r"\{\s*\"\w+\",\s*((?:\"(?:[^\"\\]|\\.)*\"\s*)+)\}", body):
    text += "".join(bytes(m, "utf-8").decode("unicode_escape") for m in re.findall(r"\"((?:[^\"\\]|\\.)*)\"", e))
open(sys.argv[1], "w").write(text)' "$OUT/skygfx.ini"
mod "${PCLOADINGSCREEN:-$ROOT/sa211/git/PCLoadingScreen-Android}" . libPCLoadingScreen.so
mod "${CLEO:-$ROOT/sa211/git/CLEO-ANDROID}" . libCLEO.so
mod "${REALTRAFFICFIX:-$ROOT/sa211/git/real-traffic-fix-Android}" android libRealTrafficFix.so
PROPS="${PROJECTPROPS:-$ROOT/sa211/git/Project-Props-Android}"
mod "$PROPS" android libProjectProps.so
# The props themselves are downloaded while patching, from upstream at the commit ProjectPropsData pins: list them
# (git blob id, path in the mod folder) so the patch can check each download. The fork's data is upstream's.
COMMIT=$(sed -n 's/.*COMMIT = "\([0-9a-f]*\)".*/\1/p' "$HERE/../../patches/src/main/kotlin/gtade/patches/ProjectPropsData.kt")
git -C "$PROPS" -c core.quotePath=false ls-tree -r "$COMMIT" "modloader/Project Props 4/Project Props 4/" |
    sed 's#^[0-9]* blob \([0-9a-f]*\)	modloader/Project Props 4/Project Props 4/#\1 #' > "$OUT/ProjectProps.list"
echo "Project Props: $(wc -l < "$OUT/ProjectProps.list") files at $COMMIT"

# RelWithDebInfo builds: keep the symbols tombstones need, drop the debug info (libstd.data.so is 300 MB with it)
STRIP="${ANDROID_NDK:-$HOME/Library/Android/sdk/ndk/27.3.13750724}/toolchains/llvm/prebuilt/darwin-x86_64/bin/llvm-strip"
"$STRIP" --strip-debug "$OUT"/*.so "$OUT"/modloader/*.so
(cd "$OUT/modloader" && ls *.so > libs.list)   # the patch adds these to lib/arm64-v8a/
ls -l "$OUT" "$OUT/modloader"
