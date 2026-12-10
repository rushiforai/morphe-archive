#!/usr/bin/env bash
# Build the independent lab bundle using the pinned Morphe Desktop 2.6.3
# API, Kotlin 2.3.20 compiler, Android platform 36, and Android Build Tools 37.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${MORPHE_ENGINE:?Path to Morphe Desktop fat JAR}"
: "${KOTLIN_CP:?Classpath for the Kotlin 2.3.20 compiler and its runtime}"
: "${ANDROID_JAR:?Path to Android platform android.jar}"
: "${D8_BIN:?Path to Android build tools d8}"
: "${ECJ_JAR:?Path to Eclipse Java compiler JAR}"
: "${KOTLIN_STDLIB:?Path to the Kotlin standard library API JAR}"
build="$PWD/build-lab"
mkdir -p "$build/dex" "$build/extension-classes" "$build/extension-dex"
mapfile -t all < <(find patches/src/main/kotlin/app -name '*.kt' | sort)
java -Xmx2g -cp "$KOTLIN_CP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -no-stdlib -no-reflect -jvm-target 17 -Xcontext-parameters \
  -classpath "$MORPHE_ENGINE:$KOTLIN_CP" -d "$build/patches-jvm.jar" "${all[@]}"
"$D8_BIN" --min-api 26 --lib "$ANDROID_JAR" --classpath "$MORPHE_ENGINE" \
  --output "$build/dex" "$build/patches-jvm.jar"
ext_work="$(mktemp -d "$build/extensions.XXXXXX")"
trap 'rm -rf -- "$ext_work"' EXIT
for extension in firefoxdials firefoxquit firefoxtoolbar; do
  mkdir -p "$ext_work/$extension/classes" "$ext_work/$extension/dex"
  mapfile -t sources < <(find "extensions/$extension/src/main/java" -name '*.java' | sort)
  java -jar "$ECJ_JAR" -1.8 -proc:none -classpath "$ANDROID_JAR:$KOTLIN_STDLIB" \
    -d "$ext_work/$extension/classes" "${sources[@]}"
  mapfile -t classes < <(find "$ext_work/$extension/classes" -name '*.class' | sort)
  "$D8_BIN" --min-api 26 --lib "$ANDROID_JAR" --classpath "$KOTLIN_STDLIB" \
    --output "$ext_work/$extension/dex" "${classes[@]}"
done
EXT_WORK="$ext_work" python3 - <<'PY'
from pathlib import Path
import os
import zipfile
b = Path('build-lab')
extensions = Path(os.environ["EXT_WORK"])
manifest = (
    "Manifest-Version: 1.0\n"
    "Name: XuXy Browser Patches\n"
    "Description: Independent Firefox 161.0.1 patches compatible with Morphe\n"
    "Version: 0.1.0\n"
    "Author: ByXuXy88, heval99, d0nj and contributors\n"
    "License: GPL-3.0\n"
    "Patcher-Version: 2.8.2\n\n"
)
with zipfile.ZipFile(b/'Firefox-Morphe-161.0.1-lab.mpp', 'w', compression=zipfile.ZIP_DEFLATED) as out:
    with zipfile.ZipFile(b/'patches-jvm.jar') as jar:
        for i in jar.namelist():
            if not i.endswith('/') and i != 'META-INF/MANIFEST.MF':
                out.writestr(i, jar.read(i))
    out.writestr('META-INF/MANIFEST.MF', manifest)
    out.write(b/'dex/classes.dex','classes.dex')
    resources = Path("patches/src/main/resources")
    for resource in sorted(resources.rglob("*")):
        if resource.is_file():
            out.write(resource, resource.relative_to(resources).as_posix())
    for name in ('firefoxdials', 'firefoxquit', 'firefoxtoolbar'):
        out.write(extensions/f'{name}/dex/classes.dex', f'extensions/{name}.mpe')
PY
