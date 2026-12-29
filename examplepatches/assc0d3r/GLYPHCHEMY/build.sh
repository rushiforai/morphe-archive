#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DIST_DIR="${SCRIPT_DIR}/dist"
BUILD_DIR="${SCRIPT_DIR}/build/classes"
LIBS_DIR="${SCRIPT_DIR}/libs"

echo "=== Building Glyphchemy Patches Suite ==="

# 1. Resolve Version from gradle.properties
VERSION="$(grep -m1 '^version=' "${SCRIPT_DIR}/gradle.properties" | cut -d'=' -f2 | tr -d ' ')"
echo "Target Patch Version: ${VERSION}"

# 2. Resolve Java
if [ -n "${JAVA_HOME:-}" ] && [ -x "${JAVA_HOME}/bin/java" ]; then
    JAVA="${JAVA_HOME}/bin/java"
elif [ -x "${HOME}/.local/jdk-21/bin/java" ]; then
    JAVA="${HOME}/.local/jdk-21/bin/java"
elif command -v java >/dev/null 2>&1; then
    JAVA="$(command -v java)"
else
    echo "Error: Java 21+ is required but not found." >&2
    exit 1
fi
echo "Using Java: $("${JAVA}" -version 2>&1 | head -n 1)"

# 3. Resolve Kotlin compiler
# The ported NL patches use Kotlin 2.2 context parameters, so the compiler is pinned to 2.2.20.
KOTLIN_VERSION="2.2.20"
mkdir -p "${LIBS_DIR}"
fetch_jar() {
    local target="${LIBS_DIR}/$1"
    if [ ! -f "${target}" ]; then
        echo "Downloading $1..."
        curl -fsSL -o "${target}" "$2"
    fi
}
fetch_jar "kotlin-compiler-embeddable-${KOTLIN_VERSION}.jar" "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-compiler-embeddable/${KOTLIN_VERSION}/kotlin-compiler-embeddable-${KOTLIN_VERSION}.jar"
fetch_jar "kotlin-stdlib-${KOTLIN_VERSION}.jar" "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/${KOTLIN_VERSION}/kotlin-stdlib-${KOTLIN_VERSION}.jar"
fetch_jar "kotlin-reflect-${KOTLIN_VERSION}.jar" "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-reflect/${KOTLIN_VERSION}/kotlin-reflect-${KOTLIN_VERSION}.jar"
fetch_jar "kotlin-script-runtime-${KOTLIN_VERSION}.jar" "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-script-runtime/${KOTLIN_VERSION}/kotlin-script-runtime-${KOTLIN_VERSION}.jar"
fetch_jar "kotlin-daemon-embeddable-${KOTLIN_VERSION}.jar" "https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-daemon-embeddable/${KOTLIN_VERSION}/kotlin-daemon-embeddable-${KOTLIN_VERSION}.jar"
fetch_jar "kotlinx-coroutines-core-jvm-1.10.2.jar" "https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-coroutines-core-jvm/1.10.2/kotlinx-coroutines-core-jvm-1.10.2.jar"
fetch_jar "trove4j.jar" "https://repo1.maven.org/maven2/org/jetbrains/intellij/deps/trove4j/1.0.20200330/trove4j-1.0.20200330.jar"
fetch_jar "annotations-26.0.2.jar" "https://repo1.maven.org/maven2/org/jetbrains/annotations/26.0.2/annotations-26.0.2.jar"
KOTLIN_COMPILER_JARS=(
    "kotlin-compiler-embeddable-${KOTLIN_VERSION}.jar"
    "kotlin-stdlib-${KOTLIN_VERSION}.jar"
    "kotlin-reflect-${KOTLIN_VERSION}.jar"
    "kotlin-script-runtime-${KOTLIN_VERSION}.jar"
    "kotlin-daemon-embeddable-${KOTLIN_VERSION}.jar"
    "kotlinx-coroutines-core-jvm-1.10.2.jar"
    "trove4j.jar"
    "annotations-26.0.2.jar"
)
echo "Using Kotlin Compiler: ${KOTLIN_VERSION}"

# 4. Resolve Morphe CLI / Patcher Framework
mkdir -p "${LIBS_DIR}"
MORPHE_JAR="${LIBS_DIR}/morphe-cli.jar"
if [ ! -f "${MORPHE_JAR}" ]; then
    if [ -n "${MORPHE_CLI_JAR:-}" ] && [ -f "${MORPHE_CLI_JAR}" ]; then
        cp "${MORPHE_CLI_JAR}" "${MORPHE_JAR}"
    elif [ -f "${HOME}/.local/morphe/morphe-cli.jar" ]; then
        cp "${HOME}/.local/morphe/morphe-cli.jar" "${MORPHE_JAR}"
    else
        echo "Downloading morphe-desktop jar..."
        curl -fSL -o "${MORPHE_JAR}" "https://github.com/MorpheApp/morphe-desktop/releases/download/v2.1.1/morphe-desktop-2.1.1-all.jar"
    fi
fi
echo "Using Morphe Framework: ${MORPHE_JAR}"

# 4b. Resolve Gson (used by the ported NL patches for version bindings)
GSON_JAR="${LIBS_DIR}/gson.jar"
if [ ! -f "${GSON_JAR}" ]; then
    echo "Downloading Gson..."
    curl -fSL -o "${GSON_JAR}" "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
fi
if [[ "${OSTYPE:-}" == msys* || "${OSTYPE:-}" == cygwin* || "${OS:-}" == Windows_NT ]]; then
    CLASSPATH_SEP=";"
else
    CLASSPATH_SEP=":"
fi
if [ "${CLASSPATH_SEP}" = ";" ]; then
    # Native java.exe needs Windows paths; MSYS would mangle a ';' separated POSIX list.
    # BUILD_DIR is added so cross-group Kotlin references (e.g. dev.jason.* importing
    # app.morphe.patches.gboard.*) resolve when groups are compiled separately.
    PATCH_CLASSPATH="$(cygpath -w "${MORPHE_JAR}");$(cygpath -w "${GSON_JAR}");$(cygpath -w "${BUILD_DIR}")"
else
    PATCH_CLASSPATH="${MORPHE_JAR}${CLASSPATH_SEP}${GSON_JAR}${CLASSPATH_SEP}${BUILD_DIR}"
fi

# Prepare folders
rm -rf "${BUILD_DIR}"
mkdir -p "${BUILD_DIR}"
mkdir -p "${DIST_DIR}"

# 5. Compile Kotlin sources (relative paths keep the command line under the Windows limit)
echo "Compiling Kotlin sources..."
cd "${SCRIPT_DIR}"
# Fail if a feature is implemented twice in different source groups: only one copy is
# wired into the bundle, so edits to the other would be silently ignored.
bash "${SCRIPT_DIR}/tools/check-duplicate-sources.sh"
# Fail when the committed extension dex predates the Java sources it is built from: Gradle can
# leave dexing up to date after new sources land, so the bundle would ship without those classes.
echo "Checking extension dex coverage..."
EXTENSION_COVERAGE_MODULES=(
    "extension/extensions/extension/src/main/java:gboard-patches.rve"
    "extension/extensions/rambler-enhancements/src/main/java:rambler-enhancements.rve"
    "extension/extensions/gintype/src/main/java:gintype.rve"
    "extension/extensions/panta-mozkey/src/main/java:panta-mozkey.rve"
)
for mapping in "${EXTENSION_COVERAGE_MODULES[@]}"; do
    "${JAVA}" "${SCRIPT_DIR}/tools/bindings/ExtensionDexCoverage.java" \
        "${SCRIPT_DIR}/${mapping%%:*}" \
        "${SCRIPT_DIR}/src/main/extensions/${mapping##*:}"
done
# Compile per package group: a single invocation for the whole tree
# exceeds the Windows command-line limit once both ported suites exist.
KT_GROUPS=()
for group_dir in src/main/kotlin/*/; do
    [ -d "${group_dir}" ] && KT_GROUPS+=("${group_dir%/}")
done
KOTLINC_CP=""
for compiler_jar in "${KOTLIN_COMPILER_JARS[@]}"; do
    if [ "${CLASSPATH_SEP}" = ";" ]; then
        compiler_jar_path="$(cygpath -w "${LIBS_DIR}/${compiler_jar}")"
    else
        compiler_jar_path="${LIBS_DIR}/${compiler_jar}"
    fi
    if [ -z "${KOTLINC_CP}" ]; then
        KOTLINC_CP="${compiler_jar_path}"
    else
        KOTLINC_CP="${KOTLINC_CP}${CLASSPATH_SEP}${compiler_jar_path}"
    fi
done
for kt_group in "${KT_GROUPS[@]}"; do
    mapfile -t KT_SOURCES < <(find "${kt_group}" -name "*.kt" | sort)
    printf '%s
' "${KT_SOURCES[@]}" > "${BUILD_DIR}/kotlin-sources.txt"
    echo "  ${kt_group} (${#KT_SOURCES[@]} files)"
    # Write sources to an argument file to avoid the Windows command-line length
    # limit when a group contains hundreds of Kotlin files.
    ARG_FILE="$(mktemp)"
    printf '%s\n' "${KT_SOURCES[@]}" > "${ARG_FILE}"
    "${JAVA}" -cp "${KOTLINC_CP}" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
        -cp "${PATCH_CLASSPATH}" \
        -d "${BUILD_DIR}" \
        -jvm-target 11 \
        -Xskip-metadata-version-check \
        -Xcontext-parameters \
        @"${ARG_FILE}"
    rm -f "${ARG_FILE}"
done

# 5c. Compile and run every patch contract test under src/test/kotlin.
# These are plain JUnit 4 classes that assert on the patch definitions themselves
# (enum entries, RuntimeCallIds, registry entries, dependency order, default flags),
# so they need no Gradle or Android setup. Every source is compiled, so a test that
# stops compiling fails the build instead of rotting unnoticed. The classes to run
# come from the compiled output, not from the file names: a file may hold a second
# test class, and a class may be named differently from its file, so a name guess
# would skip tests. The run list is printed, and every source that holds no @Test is
# named as not run, so the step never hides what it skipped.
# JUnit 4 + hamcrest are fetched on demand.
TEST_JUNIT_JAR="${LIBS_DIR}/junit-4.13.2.jar"
TEST_HAMCREST_JAR="${LIBS_DIR}/hamcrest-core-1.3.jar"
if [ ! -f "${TEST_JUNIT_JAR}" ]; then
    echo "Downloading JUnit 4.13.2 for patch shape test..."
    curl -fsSL -o "${TEST_JUNIT_JAR}" "https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar"
fi
if [ ! -f "${TEST_HAMCREST_JAR}" ]; then
    echo "Downloading Hamcrest 1.3 for patch shape test..."
    curl -fsSL -o "${TEST_HAMCREST_JAR}" "https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar"
fi
TEST_OUT_DIR="${BUILD_DIR}/test-classes"
rm -rf "${TEST_OUT_DIR}"
mkdir -p "${TEST_OUT_DIR}"
if [ "${CLASSPATH_SEP}" = ";" ]; then
    TEST_CP="$(cygpath -w "${BUILD_DIR}");$(cygpath -w "${TEST_JUNIT_JAR}");$(cygpath -w "${TEST_HAMCREST_JAR}");$(cygpath -w "${LIBS_DIR}/kotlin-stdlib-${KOTLIN_VERSION}.jar");$(cygpath -w "${LIBS_DIR}/morphe-cli.jar");$(cygpath -w "${LIBS_DIR}/gson.jar")"
    TEST_OUT_WIN="$(cygpath -w "${TEST_OUT_DIR}")"
else
    TEST_CP="${BUILD_DIR}${CLASSPATH_SEP}${TEST_JUNIT_JAR}${CLASSPATH_SEP}${TEST_HAMCREST_JAR}${CLASSPATH_SEP}${LIBS_DIR}/kotlin-stdlib-${KOTLIN_VERSION}.jar${CLASSPATH_SEP}${LIBS_DIR}/morphe-cli.jar${CLASSPATH_SEP}${LIBS_DIR}/gson.jar"
    TEST_OUT_WIN="${TEST_OUT_DIR}"
fi
# Relative paths: the argument file below is whitespace-separated, and this workspace path
# can contain a space, so no source path may itself contain one.
mapfile -t KT_TEST_SOURCES < <(cd "${SCRIPT_DIR}" && find src/test/kotlin -name "*.kt" | sort)
if [ "${#KT_TEST_SOURCES[@]}" -eq 0 ]; then
    echo "No Kotlin patch tests found, skipping."
else
    KT_TEST_WITH_TEST=()
    KT_TEST_WITHOUT_TEST=()
    for kt_test_source in "${KT_TEST_SOURCES[@]}"; do
        if grep -q "@Test" "${kt_test_source}"; then
            KT_TEST_WITH_TEST+=("${kt_test_source}")
        else
            KT_TEST_WITHOUT_TEST+=("${kt_test_source}")
        fi
    done
    echo "Kotlin patch test sources: ${#KT_TEST_SOURCES[@]}"
    echo "  with @Test: ${#KT_TEST_WITH_TEST[@]}"
    echo "  without @Test: ${#KT_TEST_WITHOUT_TEST[@]}"
    for kt_test_source in "${KT_TEST_WITHOUT_TEST[@]}"; do
        echo "  not run (no @Test): ${kt_test_source}"
    done
    if [ "${#KT_TEST_WITH_TEST[@]}" -eq 0 ]; then
        echo "No Kotlin patch test classes found, skipping."
    else
        echo "Compiling ${#KT_TEST_SOURCES[@]} Kotlin patch test source(s)..."
        KT_TEST_ARG_FILE="$(mktemp)"
        printf '%s\n' "${KT_TEST_SOURCES[@]}" > "${KT_TEST_ARG_FILE}"
        "${JAVA}" -cp "${KOTLINC_CP}" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
            -cp "${TEST_CP}" -d "${TEST_OUT_WIN}" -jvm-target 11 \
            -Xskip-metadata-version-check -Xcontext-parameters \
            -Xfriend-paths="${BUILD_DIR}" @"${KT_TEST_ARG_FILE}"
        rm -f "${KT_TEST_ARG_FILE}"
        # Take the run list from the compiled classes: a class file that references the annotation
        # type holds a @Test method. This finds a second class in a file, a class whose name differs
        # from its file, and a nested class, none of which a file-name guess would run.
        mapfile -t KT_TEST_CLASSES < <(cd "${TEST_OUT_DIR}" &&
            find . -name "*.class" -exec grep -al "Lorg/junit/Test;" {} + |
            sed -e 's|^\./||' -e 's|\.class$||' -e 's|/|.|g' | sort)
        if [ "${#KT_TEST_CLASSES[@]}" -eq 0 ]; then
            echo "Error: ${#KT_TEST_WITH_TEST[@]} source(s) mention @Test, but no compiled class" >&2
            echo "       carries the annotation, so nothing would run." >&2
            exit 1
        fi
        echo "Running ${#KT_TEST_CLASSES[@]} Kotlin patch test class(es):"
        for kt_test_class in "${KT_TEST_CLASSES[@]}"; do
            echo "  ${kt_test_class}"
        done
        "${JAVA}" -cp "${TEST_OUT_WIN}${CLASSPATH_SEP}${TEST_CP}" \
            org.junit.runner.JUnitCore "${KT_TEST_CLASSES[@]}"
        echo "Kotlin patch tests passed: ${#KT_TEST_CLASSES[@]} class(es) from ${#KT_TEST_WITH_TEST[@]} source(s) with @Test."
    fi
fi

# 4c. Verify the published capability wiring against the product catalog. This runs on every build
# so a published patch cannot silently bypass GboardContributionWiring/admission again (Samsung
# Spacebar Gestures shipped that way once). See GboardCapabilityWiringVerifier.
echo "Verifying Gboard capability wiring..."
if [ "${CLASSPATH_SEP}" = ";" ]; then
    VERIFIER_CLASSPATH="$(cygpath -w "${BUILD_DIR}");$(cygpath -w "${LIBS_DIR}/morphe-cli.jar");$(cygpath -w "${LIBS_DIR}/gson.jar");$(cygpath -w "${LIBS_DIR}/kotlin-stdlib-${KOTLIN_VERSION}.jar")"
else
    VERIFIER_CLASSPATH="${BUILD_DIR}${CLASSPATH_SEP}${LIBS_DIR}/morphe-cli.jar${CLASSPATH_SEP}${LIBS_DIR}/gson.jar${CLASSPATH_SEP}${LIBS_DIR}/kotlin-stdlib-${KOTLIN_VERSION}.jar"
fi
"${JAVA}" -cp "${VERIFIER_CLASSPATH}" \
    dev.jason.gboardpatches.patches.gboard.registry.GboardCapabilityWiringVerifier \
    "${SCRIPT_DIR}/src/main/resources/gboard/gboard-port-product-catalog.json"
echo "Capability wiring verified."

# 4d. Verify the Suggested Settings preference ids. Gboard reads a preference by key string but the
# runtime can only hold the resource id, so a build that renumbers one of the seven strings turns a
# seed into a write to a key nothing reads, with no error at runtime. The check also fails when the
# ids in SuggestedSettings.java and tools/suggested-settings-keys.tsv disagree, so neither the source
# nor the table can drift alone. Without a target APK it checks the source half and says so.
echo "Checking Suggested Settings resource keys..."
PYTHON_BIN=""
for python_candidate in python3 python; do
    # The Windows Store ships a python3 alias that resolves but cannot run, so try it once.
    if command -v "${python_candidate}" >/dev/null 2>&1 \
        && "${python_candidate}" -c "import sys" >/dev/null 2>&1; then
        PYTHON_BIN="${python_candidate}"
        break
    fi
done
if [ -z "${PYTHON_BIN}" ]; then
    echo "warning: no Python interpreter found, so the Suggested Settings key check was skipped." >&2
else
    "${PYTHON_BIN}" "${SCRIPT_DIR}/tools/check-suggested-settings-keys.py"
fi

# 4e. Fail when a settings-text key has no reference in the extension module. The English
# authority carries every settings label, and a key that nothing reads still ships in the resource
# table and still needs a hand translation in nineteen locale files, so dead text accumulates
# silently: 190 keys went that way once, when six screens were rewritten. The check reads
# R.string/R.plurals and @string/@plurals references from the module's Java and resource files,
# so a key with no reader turns the next change red instead of needing another manual audit.
echo "Checking settings-text references..."
if [ -z "${PYTHON_BIN}" ]; then
    echo "warning: no Python interpreter found, so the settings-text reference check was skipped." >&2
else
    "${PYTHON_BIN}" "${SCRIPT_DIR}/tools/check-settings-text-references.py"
fi

# 4f. Verify every settings preview asset exists before packaging. GboardPatchesPreviewAssetsPatch
# copies each line of settings-previews/index.txt into the target APK and only then stops with
# "Preview asset resource ... not found", after the bundle is built and the APK is being patched.
echo "Checking settings preview assets..."
bash "${SCRIPT_DIR}/tools/check-settings-preview-assets.sh"

# 5a. Verify the Smart bar case swipe hook before anything is packaged: the invoke it injects
# must pass the commit funnel's CharSequence parameter, never the flags int. Shipping the wrong
# register builds and patches fine, then crashes the keyboard on every input field (VerifyError).
echo "Checking Smart bar case swipe hook register..."
bash "${SCRIPT_DIR}/tools/check-case-swipe-hook.sh" \
    "${SCRIPT_DIR}" \
    "${JAVA}" \
    "${JAVA//java/javac}" \
    "${BUILD_DIR}" \
    "${LIBS_DIR}/kotlin-stdlib-${KOTLIN_VERSION}.jar" \
    "${BUILD_DIR}/case-swipe-check"

# 5b. Compile Java extension sources (injected into target APK)
# Prefer the local SDK's android-36 platform stubs so the Java sources are checked
# against the API level Gboard actually targets. Fall back to the pinned 4.1.1
# stubs (API 16) only when no SDK platform is installed.
ANDROID_JAR=""
ANDROID_PLATFORM_JAR="platforms/android-36/android.jar"
if [ -n "${ANDROID_HOME:-}" ] && [ -f "${ANDROID_HOME}/${ANDROID_PLATFORM_JAR}" ]; then
    ANDROID_JAR="${ANDROID_HOME}/${ANDROID_PLATFORM_JAR}"
else
    for local_properties in "${SCRIPT_DIR}/local.properties" "${SCRIPT_DIR}/extension/local.properties"; do
        [ -f "${local_properties}" ] || continue
        SDK_DIR="$(sed -n 's/^sdk\.dir=//p' "${local_properties}" | tail -n 1 | tr -d '')"
        [ -n "${SDK_DIR}" ] || continue
        if [ -f "${SDK_DIR}/${ANDROID_PLATFORM_JAR}" ]; then
            ANDROID_JAR="${SDK_DIR}/${ANDROID_PLATFORM_JAR}"
            break
        fi
    done
fi
if [ -n "${ANDROID_JAR}" ]; then
    echo "Using Android framework stubs from the SDK: ${ANDROID_JAR}"
else
    ANDROID_JAR="${LIBS_DIR}/android.jar"
    if [ ! -f "${ANDROID_JAR}" ]; then
        echo "Downloading android framework stubs (android.jar, API 16 fallback)..."
        curl -fSL -o "${ANDROID_JAR}" "https://repo1.maven.org/maven2/com/google/android/android/4.1.1.4/android-4.1.1.4.jar"
    else
        echo "Using Android framework stubs from ${ANDROID_JAR} (API 16 fallback)"
    fi
fi

R8_JAR="${LIBS_DIR}/r8.jar"
if [ ! -f "${R8_JAR}" ]; then
    echo "Downloading D8 compiler (r8)..."
    curl -fSL -o "${R8_JAR}" "https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.2.42/r8-8.2.42.jar"
fi

JAVAC_BIN="${JAVA//java/javac}"

# Compile only the custom runtime sources (dev/custom/) that don't need the
# gboard-patches.rve settings package. These produce the colorwheel.dex extension
# needed by colorwheel-dependent patches (theme builder, glide trail, etc.).
STUB_JAVA_DIR="src/main/java/com/google"
STUB_BUILD_DIR="${BUILD_DIR}/stub_output"
mkdir -p "${STUB_BUILD_DIR}"
mapfile -t STUB_JAVA_SOURCES < <(find "${STUB_JAVA_DIR}" -name "*.java" 2>/dev/null | sort)
if [ ${#STUB_JAVA_SOURCES[@]} -gt 0 ]; then
    echo "Compiling stub classes (${#STUB_JAVA_SOURCES[@]} files)..."
    "${JAVAC_BIN}" -cp "${ANDROID_JAR}" -d "${STUB_BUILD_DIR}" "${STUB_JAVA_SOURCES[@]}" 2>/dev/null || {
        echo "warning: stub classes could not be compiled."
        rm -rf "${STUB_BUILD_DIR}"
    }
fi

CUSTOM_JAVA_DIR="src/main/java/dev/custom"
JAVA_BUILD_DIR="${BUILD_DIR}/java_output"
mkdir -p "${JAVA_BUILD_DIR}"
mapfile -t CUSTOM_JAVA_SOURCES < <(find "${CUSTOM_JAVA_DIR}" -name "*.java" 2>/dev/null | sort)
if [ ${#CUSTOM_JAVA_SOURCES[@]} -gt 0 ]; then
    echo "Compiling custom Java runtime sources (${#CUSTOM_JAVA_SOURCES[@]} files)..."
    STUB_CP="$(cygpath -w "${ANDROID_JAR}" 2>/dev/null || echo "${ANDROID_JAR}")"
    if [ -d "${STUB_BUILD_DIR}" ]; then
        STUB_WIN_DIR="$(cygpath -w "${STUB_BUILD_DIR}" 2>/dev/null || echo "${STUB_BUILD_DIR}")"
        STUB_CP="${STUB_WIN_DIR}${CLASSPATH_SEP}$(cygpath -w "${ANDROID_JAR}" 2>/dev/null || echo "${ANDROID_JAR}")"
    fi
    "${JAVAC_BIN}" -cp "${STUB_CP}" -d "${JAVA_BUILD_DIR}" "${CUSTOM_JAVA_SOURCES[@]}" || {
        echo "warning: custom Java sources could not be compiled standalone."
        rm -rf "${JAVA_BUILD_DIR}"
    }
fi

# Attempt extension sources (dev/jason/gboardpatches/extension/) separately;
# these need the gboard-patches.rve settings contract and may fail standalone.
EXTENSION_JAVA_DIR="src/main/java/dev/jason/gboardpatches/extension"
EXTENSION_BUILD_DIR="${BUILD_DIR}/java_extension_output"
mkdir -p "${EXTENSION_BUILD_DIR}"
mapfile -t EXTENSION_JAVA_SOURCES < <(find "${EXTENSION_JAVA_DIR}" -name "*.java" 2>/dev/null | sort)
if [ ${#EXTENSION_JAVA_SOURCES[@]} -gt 0 ]; then
    echo "Compiling extension Java sources (${#EXTENSION_JAVA_SOURCES[@]} files)..."
    "${JAVAC_BIN}" -cp "${ANDROID_JAR}" -d "${EXTENSION_BUILD_DIR}" "${EXTENSION_JAVA_SOURCES[@]}" 2>/dev/null || {
        echo "warning: extension Java sources could not be compiled standalone (missing Android R class / settings contract)."
        echo "         The prebuilt gboard-patches.rve already contains these classes."
        rm -rf "${EXTENSION_BUILD_DIR}"
    }
fi

if [ -d "${JAVA_BUILD_DIR}" ]; then
    echo "Compiling colorwheel.dex with D8..."
    CW_DEX_DIR="${BUILD_DIR}/dex_cw"
    rm -rf "${CW_DEX_DIR}"
    mkdir -p "${CW_DEX_DIR}"
    mapfile -t JAVA_CLASSES < <(find "${JAVA_BUILD_DIR}" -name "*.class")
    echo "Found ${#JAVA_CLASSES[@]} class files for D8"
    for cls in "${JAVA_CLASSES[@]}"; do
        echo "  $cls"
    done
    "${JAVA}" -cp "${R8_JAR}" com.android.tools.r8.D8 \
        --release \
        --min-api 26 \
        --output "${CW_DEX_DIR}" \
        "${JAVA_CLASSES[@]}" \
        --lib "${ANDROID_JAR}"
    cp "${CW_DEX_DIR}/classes.dex" "${BUILD_DIR}/colorwheel.dex"
    # Also copy to extensions folder so it's included in classpath resources
    mkdir -p "${BUILD_DIR}/extensions"
    cp "${BUILD_DIR}/colorwheel.dex" "${BUILD_DIR}/extensions/colorwheel.dex"
    # rm -rf "${CW_DEX_DIR}" "${JAVA_BUILD_DIR}"  # Keep for debugging
fi

# 6. Create Manifest
MANIFEST_FILE="${BUILD_DIR}/MANIFEST.MF"
TIMESTAMP="$(date +%s000)"
cat << EOF > "${MANIFEST_FILE}"
Manifest-Version: 1.0
Name: Glyphchemy
Description: Glyphchemy, a bespoke Morphe patch collection for Gboard: typing and gesture improvements, themes and visual effects, voice typing, clipboard and toolbar tools, layouts, privacy switches and settings screens.
Version: ${VERSION}
Timestamp: ${TIMESTAMP}
Source: https://github.com/assc0d3r/GLYPHCHEMY
Author: assc0d3r
Contact: https://github.com/assc0d3r/GLYPHCHEMY/issues
Website: https://github.com/assc0d3r/GLYPHCHEMY
License: GPLv3
Patcher-Version: 1.8.0
EOF

# 7. Package temporary jar for D8 dexing
JAR_BIN="${JAVA//java/jar}"

TEMP_CLASSES_JAR="${BUILD_DIR}/classes-temp.jar"
CLASS_DIRS=()
for class_root in app dev patches; do
    [ -d "${BUILD_DIR}/${class_root}" ] && CLASS_DIRS+=(-C "${BUILD_DIR}" "${class_root}")
done
"${JAR_BIN}" -cfm "${TEMP_CLASSES_JAR}" "${MANIFEST_FILE}" ${CLASS_DIRS[@]+"${CLASS_DIRS[@]}"}

# 8. Run D8 to generate classes.dex for Android ART/Dalvik runtime
echo "Compiling Dalvik executable (classes.dex) with D8..."
DEX_DIR="${BUILD_DIR}/dex_output"
rm -rf "${DEX_DIR}"
mkdir -p "${DEX_DIR}"

"${JAVA}" -cp "${R8_JAR}" com.android.tools.r8.D8 \
    --release \
    --min-api 26 \
    --output "${DEX_DIR}" \
    "${TEMP_CLASSES_JAR}" \
    --classpath "${MORPHE_JAR}"

cp "${DEX_DIR}/classes.dex" "${BUILD_DIR}/classes.dex"
rm -f "${TEMP_CLASSES_JAR}"
rm -rf "${DEX_DIR}"

# 8b. Copy patch resource trees into the bundle
RESOURCE_ROOTS=()
if [ -d "${SCRIPT_DIR}/src/main/resources" ]; then
    for resource_dir in "${SCRIPT_DIR}/src/main/resources"/*/; do
        resource_name="$(basename "${resource_dir}")"
        cp -r "${resource_dir}" "${BUILD_DIR}/"
        RESOURCE_ROOTS+=("${resource_name}")
        echo "Bundling resources: ${resource_name}"
    done
fi
# Morphe extension artefacts (.rve) live at the bundle root under extensions/.
if [ -d "${SCRIPT_DIR}/src/main/extensions" ]; then
    cp -r "${SCRIPT_DIR}/src/main/extensions" "${BUILD_DIR}/"
    RESOURCE_ROOTS+=("extensions")
    echo "Bundling resources: extensions"
fi

# 8c. Unpack Gson for bundling. Patch code uses com.google.gson at finalize time (language model
# bindings, capability wiring, registry metadata) and the host CLI jar does not export it on the
# parent classloader, so a run that selects those patches dies with NoClassDefFoundError while
# writing the APK. Carrying the classes inside the bundle keeps it self-contained for the CLI and
# for Morphe Manager (which resolves its own copy first).
GSON_UNPACK="${BUILD_DIR}/gson-classes"
rm -rf "${GSON_UNPACK}"
mkdir -p "${GSON_UNPACK}"
( cd "${GSON_UNPACK}" && "${JAR_BIN}" -xf "${GSON_JAR}" )
rm -rf "${GSON_UNPACK}/META-INF" "${GSON_UNPACK}/module-info.class"
echo "Bundling Gson runtime classes"

# 9. Package final .mpp and .jar
MPP_OUTPUT="${DIST_DIR}/patches-${VERSION}.mpp"
JAR_OUTPUT="${DIST_DIR}/gboard-backspace-haptics.jar"

echo "Packaging final patch bundle ${MPP_OUTPUT}..."
rm -f "${MPP_OUTPUT}" "${JAR_OUTPUT}"
JAR_RESOURCE_ARGS=()
for resource_name in ${RESOURCE_ROOTS[@]+"${RESOURCE_ROOTS[@]}"}; do
    JAR_RESOURCE_ARGS+=(-C "${BUILD_DIR}" "${resource_name}")
done
"${JAR_BIN}" -cfm "${MPP_OUTPUT}" "${MANIFEST_FILE}" ${CLASS_DIRS[@]+"${CLASS_DIRS[@]}"} -C "${BUILD_DIR}" classes.dex ${JAR_RESOURCE_ARGS[@]+"${JAR_RESOURCE_ARGS[@]}"}
if [ -f "${BUILD_DIR}/colorwheel.dex" ]; then
    echo "Adding colorwheel.dex to patch bundle (under extensions/)..."
    # colorwheel.dex is already in BUILD_DIR/extensions/ from earlier step
    "${JAR_BIN}" -uf "${MPP_OUTPUT}" -C "${BUILD_DIR}" extensions/colorwheel.dex
fi
if [ -d "${BUILD_DIR}/META-INF" ]; then
    "${JAR_BIN}" -uf "${MPP_OUTPUT}" -C "${BUILD_DIR}" META-INF
fi
if [ -d "${GSON_UNPACK}/com" ]; then
    "${JAR_BIN}" -uf "${MPP_OUTPUT}" -C "${GSON_UNPACK}" com
fi
cp "${MPP_OUTPUT}" "${JAR_OUTPUT}"

# 10. Verify using Morphe CLI
echo "Validating patch package with Morphe CLI..."
"${JAVA}" -jar "${MORPHE_JAR}" list-patches --patches="${MPP_OUTPUT}"

# 10b. Rebuild the published custom theme preview bundle from its own preview images and compare
# the bytes with the committed archive. The archive cannot be regenerated from upstream (the packs
# hold full-size images, the bundle resized JPEGs), so this round trip is the only guard that it
# still matches the SHA-256 pinned in release-assets/custom-theme-previews/v1/. The zip is built
# with Python's zipfile for byte-identical output on Windows and Linux; a machine without Python
# skips the check and says so.
echo "Checking the custom theme preview bundle..."
if command -v python >/dev/null 2>&1 || command -v python3 >/dev/null 2>&1; then
    bash "${SCRIPT_DIR}/tools/custom-theme-previews/build-bundle.sh" --from-zip
else
    echo "warning: Python not found, so the custom theme preview bundle was not rebuilt." >&2
fi

# 11. Apply the patches that advertise the 18.8.3 release to a real 18.8.3 APK when one is
# supplied. A published patch can advertise 18.8.3 while a bytecode patch it depends on stops at
# 18.8.1 (the shared SoftKey composer did), and nothing above catches it: this build compares
# sources, dexes and names, never whether a target resolves on the build it is offered for.
# Opt-in, because the APK is Google's build and cannot live in this repository.
if [ -n "${GBOARD_1883_APK:-}" ]; then
    echo "Checking 18.8.3 target resolution..."
    bash "${SCRIPT_DIR}/tools/check-18-8-3-targets.sh" --require-apk
else
    echo "18.8.3 apply check skipped (set GBOARD_1883_APK=<apk> to run it)."
fi

echo "=== Build Complete ==="
echo "Morphe Release Asset : ${MPP_OUTPUT}"
echo "Local Convenience JAR : ${JAR_OUTPUT}"
