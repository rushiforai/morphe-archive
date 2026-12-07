#!/usr/bin/env bash
set -euo pipefail

revision=$(cd "$(dirname "$0")" && pwd -P)
scratch=$(realpath -m "$1")
mkdir -p "$scratch"
output=$(realpath -m "$2")
version=${3:-2.4.1-dev.1}

get_input() {
    local url=$1 digest=$2 file=$3
    if [[ ! -f "$file" ]]; then
        curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 "$url" -o "$file.part"
        echo "$digest  $file.part" | sha256sum -c -
        mv "$file.part" "$file"
    fi
    echo "$digest  $file" | sha256sum -c -
}

get_input https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.4.0/patches-2.4.0.mpp \
    1a7522b45ca9a7007cd7409d9d926a08b88a85202e0b834a767c78507ebdb639 "$scratch/patches-2.4.0.mpp"
get_input https://repo.maven.apache.org/maven2/org/robolectric/android-all/9-robolectric-4913185-2/android-all-9-robolectric-4913185-2.jar \
    cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32 "$scratch/android.jar"
get_input https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar \
    01f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948 "$scratch/ecj.jar"
get_input https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar \
    f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3 "$scratch/r8.jar"
python3 "$revision/../v2.3.0-release/tools/prepare_ci.py" "$scratch" --smali-only

temp=$(mktemp -d "$scratch/compile.XXXXXX")
trap 'rm -rf "$temp"' EXIT
mkdir -p "$temp/classes"
source="$revision/PlayerActions281.java"
compile_only=()
if [[ "$version" == 2.4.1-dev.4 || "$version" == 2.4.1-dev.5 || "$version" == 2.4.1-dev.6 || "$version" == 2.4.1-dev.7 || "$version" == 2.4.1-dev.8 || "$version" == 2.4.1-dev.9 || "$version" == 2.4.1-dev.10 ]]; then
    source="$revision/../v2.4.1-dev.4/PlayerActions281.java"
    compile_only=("$revision/../v2.4.1-dev.4/compile-only/"*.java)
fi
if [[ "$version" == 2.4.1-dev.6 ]]; then
    source="$revision/../v2.4.1-dev.6/PlayerActions281.java"
fi
if [[ "$version" == 2.4.1-dev.7 || "$version" == 2.4.1-dev.8 || "$version" == 2.4.1-dev.9 || "$version" == 2.4.1-dev.10 ]]; then
    source="$revision/../v2.4.1-dev.7/PlayerActions281.java"
    compile_only=(
        "$revision/../v2.4.1-dev.4/compile-only/"{NicoidCastRoutes,PanelUi,UiDialogs}.java
        "$revision/../v2.4.1-dev.7/compile-only/"*.java
    )
fi
java -jar "$scratch/ecj.jar" -8 -g:none -proc:none -cp "$scratch/android.jar" \
    -d "$temp/classes" "$source" "${compile_only[@]}"
mkdir -p "$temp/tests"
java -jar "$scratch/ecj.jar" -8 -proc:none -cp "$scratch/android.jar:$temp/classes" \
    -d "$temp/tests" "$revision/PlayerActions281Test.java"
java -cp "$scratch/android.jar:$temp/classes:$temp/tests" e.e.a.PlayerActions281Test
if [[ "$version" == 2.4.1-dev.4 || "$version" == 2.4.1-dev.5 || "$version" == 2.4.1-dev.6 || "$version" == 2.4.1-dev.7 || "$version" == 2.4.1-dev.8 || "$version" == 2.4.1-dev.9 || "$version" == 2.4.1-dev.10 ]]; then
    java -jar "$scratch/ecj.jar" -8 -proc:none -cp "$scratch/android.jar:$temp/classes" \
        -d "$temp/tests" "$revision/../v2.4.1-dev.4/PlayerCastOrderTest.java"
    java -cp "$scratch/android.jar:$temp/classes:$temp/tests" e.e.a.PlayerCastOrderTest
fi
glyph_classes=()
if [[ "$version" == 2.4.1-dev.5 || "$version" == 2.4.1-dev.6 || "$version" == 2.4.1-dev.7 || "$version" == 2.4.1-dev.8 || "$version" == 2.4.1-dev.9 || "$version" == 2.4.1-dev.10 ]]; then
    java -jar "$scratch/ecj.jar" -8 -g:none -proc:none -cp "$scratch/android.jar" \
        -d "$temp/classes" "$revision/../v2.4.1-dev.5/CastGlyph282.java"
    glyph_classes=("$temp/classes/e/e/a/CastGlyph282.class")
fi
motion_classes=()
if [[ "$version" == 2.4.1-dev.8 || "$version" == 2.4.1-dev.9 || "$version" == 2.4.1-dev.10 ]]; then
    motion_source="$revision/../v$version/FloatingInertia.java"
    java -jar "$scratch/ecj.jar" -8 -g:none -proc:none -cp "$scratch/android.jar:$temp/classes" \
        -d "$temp/classes" "$motion_source" "$revision/../v2.4.1-dev.8/compile-only/"*.java
    java -jar "$scratch/ecj.jar" -8 -proc:none -cp "$scratch/android.jar:$temp/classes" \
        -d "$temp/tests" "$revision/../v2.4.1-dev.8/FloatingInertiaTest.java"
    java -cp "$scratch/android.jar:$temp/classes:$temp/tests" e.e.a.FloatingInertiaTest
    motion_classes=("$temp"/classes/e/e/a/FloatingInertia*.class)
fi
java -cp "$scratch/r8.jar" com.android.tools.r8.D8 --min-api 28 --no-desugaring \
    --lib "$scratch/android.jar" --output "$temp" "$temp"/classes/e/e/a/PlayerActions281*.class "${glyph_classes[@]}" "${motion_classes[@]}"
python3 "$revision/build_candidate.py" "$scratch/patches-2.4.0.mpp" "$scratch/smali" "$temp/classes.dex" "$temp/candidate.mpp" --version "$version"
mkdir -p "$(dirname "$output")"
root=$(cd "$revision/../../.." && pwd -P)
python3 "$root/.github/scripts/verify_android_mpp.py" "$temp/candidate.mpp" "$version"
python3 "$root/.github/scripts/verify_runtime_inventory.py" "$temp/candidate.mpp" "$version"
test ! -e "$output"
mv "$temp/candidate.mpp" "$output"
