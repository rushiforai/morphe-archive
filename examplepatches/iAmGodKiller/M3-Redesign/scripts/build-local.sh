#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK_DIR="${WORK_DIR:-$ROOT_DIR/.morphe-build}"
DIST_DIR="${DIST_DIR:-$ROOT_DIR/dist}"
MORPHE_REPO="${MORPHE_REPO:-https://github.com/MorpheApp/morphe-patches.git}"
MORPHE_REF="${MORPHE_REF:-main}"
BUILD_VERSION="${BUILD_VERSION:-}"
ARTIFACT_VERSION="${ARTIFACT_VERSION:-}"
INCLUDE_PRERELEASE="${INCLUDE_PRERELEASE:-false}"

echo "==> Preparing Morphe build workspace ($MORPHE_REPO @ $MORPHE_REF)"
if [[ ! -d "$WORK_DIR/.git" ]]; then
  rm -rf "$WORK_DIR"
  git clone --depth 1 --branch "$MORPHE_REF" "$MORPHE_REPO" "$WORK_DIR"
else
  git -C "$WORK_DIR" fetch --depth 1 origin "$MORPHE_REF"
  git -C "$WORK_DIR" checkout -f FETCH_HEAD
  git -C "$WORK_DIR" clean -fdx -e local.properties -e .gradle
fi

if [[ -f "$WORK_DIR/gradle/libs.versions.toml" ]]; then
  echo "==> Upstream Morphe versions:"
  grep -Ei 'morphe|patcher|patches' "$WORK_DIR/gradle/libs.versions.toml" | head -n 20 || true
fi

echo "==> Overlaying M3-Redesign, YouTube, Instagram, and Brave sources and standalone build configuration"
rm -rf \
  "$WORK_DIR/extensions/music/src/main/java/app/morphe/extension/music/patches/miniplayer" \
  "$WORK_DIR/extensions/youtube/src/main/java" \
  "$WORK_DIR/extensions/youtube/src/main/proto" \
  "$WORK_DIR/extensions/youtube/src/test" \
  "$WORK_DIR/extensions/instagram" \
  "$WORK_DIR/extensions/brave" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/music/layout/miniplayer/m3navigation" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/youtube/layout/fullscreen" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/instagram/layout" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/brave/layout/hidestatusbar" \
  "$WORK_DIR/patches/src/main/resources"

mkdir -p \
  "$WORK_DIR/extensions/music/src/main/java/app/morphe/extension/music/patches/miniplayer" \
  "$WORK_DIR/extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/fullscreen" \
  "$WORK_DIR/extensions/instagram/src/main/java/app/morphe/extension/instagram/patches/layout" \
  "$WORK_DIR/extensions/brave/src/main/java/app/morphe/extension/brave/patches/hidestatusbar" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/music/layout/miniplayer/m3navigation" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/youtube/layout/fullscreen" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/instagram/layout" \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/brave/layout/hidestatusbar" \
  "$WORK_DIR/patches/src/main/resources"

cp -r "$ROOT_DIR/extension/." \
  "$WORK_DIR/extensions/music/src/main/java/app/morphe/extension/music/patches/miniplayer/"
cp -r "$ROOT_DIR/patch/." \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/music/layout/miniplayer/m3navigation/"
cp -r "$ROOT_DIR/youtube/extension/." \
  "$WORK_DIR/extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/fullscreen/"
cp -r "$ROOT_DIR/youtube/patch/." \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/youtube/layout/fullscreen/"
cp -r "$ROOT_DIR/instagram/extension/." \
  "$WORK_DIR/extensions/instagram/src/main/java/app/morphe/extension/instagram/patches/layout/"
cp -r "$ROOT_DIR/instagram/patch/." \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/instagram/layout/"
cp -r "$ROOT_DIR/brave/extension/." \
  "$WORK_DIR/extensions/brave/src/main/java/app/morphe/extension/brave/patches/hidestatusbar/"
cp -r "$ROOT_DIR/brave/patch/." \
  "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/brave/layout/hidestatusbar/"

cat > "$WORK_DIR/extensions/instagram/src/main/AndroidManifest.xml" <<'EOF'
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:supportsRtl="true" />
</manifest>
EOF

cat > "$WORK_DIR/extensions/brave/src/main/AndroidManifest.xml" <<'EOF'
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:supportsRtl="true" />
</manifest>
EOF

if [[ "$INCLUDE_PRERELEASE" == "true" ]]; then
  echo "==> Checking for optional pre-release patches in prerelease/"
  if [[ -d "$ROOT_DIR/prerelease/extension" ]] && compgen -G "$ROOT_DIR/prerelease/extension/*" >/dev/null; then
    cp -r "$ROOT_DIR/prerelease/extension/." \
      "$WORK_DIR/extensions/music/src/main/java/app/morphe/extension/music/patches/miniplayer/"
  fi
  if [[ -d "$ROOT_DIR/prerelease/patch" ]] && compgen -G "$ROOT_DIR/prerelease/patch/*" >/dev/null; then
    cp -r "$ROOT_DIR/prerelease/patch/." \
      "$WORK_DIR/patches/src/main/kotlin/app/morphe/patches/music/layout/miniplayer/m3navigation/"
  fi
else
  echo "==> Building stable patches only (optional pre-release patches excluded)"
fi

cp "$ROOT_DIR/build-config/extensions-music-build.gradle.kts" "$WORK_DIR/extensions/music/build.gradle.kts"
cp "$ROOT_DIR/build-config/extensions-youtube-build.gradle.kts" "$WORK_DIR/extensions/youtube/build.gradle.kts"
cp "$ROOT_DIR/build-config/extensions-instagram-build.gradle.kts" "$WORK_DIR/extensions/instagram/build.gradle.kts"
cp "$ROOT_DIR/build-config/extensions-brave-build.gradle.kts" "$WORK_DIR/extensions/brave/build.gradle.kts"
cp "$ROOT_DIR/build-config/patches-build.gradle.kts" "$WORK_DIR/patches/build.gradle.kts"
cp "$ROOT_DIR/build-config/proguard-rules.pro" "$WORK_DIR/extensions/proguard-rules.pro"
cp "$ROOT_DIR/build-config/gradle.properties" "$WORK_DIR/gradle.properties"

if [[ -n "$BUILD_VERSION" ]]; then
  CLEAN_BUILD_VERSION="${BUILD_VERSION#v}"
  echo "==> Setting patch bundle manifest version to $CLEAN_BUILD_VERSION"
  sed -i.bak -E "s|^version[[:space:]]*=.*|version = ${CLEAN_BUILD_VERSION}|" "$WORK_DIR/gradle.properties"
  rm -f "$WORK_DIR/gradle.properties.bak"
fi

if [[ -n "${ANDROID_HOME:-}" && ! -f "$WORK_DIR/local.properties" ]]; then
  printf 'sdk.dir=%s\n' "$ANDROID_HOME" > "$WORK_DIR/local.properties"
elif [[ -n "${ANDROID_SDK_ROOT:-}" && ! -f "$WORK_DIR/local.properties" ]]; then
  printf 'sdk.dir=%s\n' "$ANDROID_SDK_ROOT" > "$WORK_DIR/local.properties"
fi

GRADLE_COMMON_ARGS=(
  "-x" "test"
  "--stacktrace"
  "-Dorg.gradle.internal.http.connectionTimeout=60000"
  "-Dorg.gradle.internal.http.socketTimeout=60000"
)
if [[ -n "${GITHUB_ACTOR:-}" && -n "${GITHUB_TOKEN:-}" ]]; then
  GRADLE_COMMON_ARGS+=("-Pgpr.user=${GITHUB_ACTOR}" "-Pgpr.key=${GITHUB_TOKEN}")
fi

run_gradle_with_retry() {
  local max_attempts=5
  local attempt=1
  local delays=(0 20 40 60 90)
  local log_file
  log_file="$(mktemp)"

  while (( attempt <= max_attempts )); do
    local extra_args=()
    if (( attempt > 1 )); then
      local delay="${delays[$((attempt - 1))]:-60}"
      echo "==> Transient HTTP/rate-limit error detected; waiting ${delay}s before retry ${attempt}/${max_attempts} (single-worker mode)..."
      sleep "$delay"
      extra_args+=("--no-parallel" "--max-workers=1")
    fi

    set +e
    ./gradlew "$@" ${extra_args[@]+"${extra_args[@]}"} 2>&1 | tee "$log_file"
    local rc="${PIPESTATUS[0]}"
    set -e

    if (( rc == 0 )); then
      rm -f "$log_file"
      return 0
    fi

    if (( attempt < max_attempts )) && grep -Eqi 'status code (429|502|503|504)|Too Many Requests|Read timed out|Connection reset|Could not GET' "$log_file"; then
      attempt=$((attempt + 1))
      continue
    fi

    rm -f "$log_file"
    return "$rc"
  done

  rm -f "$log_file"
  return 1
}

echo "==> Generating patches list and building Android DEX .mpp bundle (buildAndroid runs last)"
(
  cd "$WORK_DIR"
  chmod +x ./gradlew
  run_gradle_with_retry :extensions:music:clean :extensions:youtube:clean :extensions:instagram:clean :extensions:brave:clean :patches:generatePatchesList "${GRADLE_COMMON_ARGS[@]}"
  run_gradle_with_retry :patches:buildAndroid "${GRADLE_COMMON_ARGS[@]}"
)

echo "==> Selecting and verifying Android DEX .mpp bundle"
rm -rf "$DIST_DIR"
mkdir -p "$DIST_DIR"

MPP_FILE="$(python3 - <<'PY' "$WORK_DIR/patches/build/libs" "$INCLUDE_PRERELEASE"
import pathlib, sys, zipfile

root = pathlib.Path(sys.argv[1])
include_prerelease = sys.argv[2].lower() == "true"
candidates = sorted(root.rglob("*.mpp"))
if not candidates:
    raise SystemExit(f"ERROR: No .mpp files found under {root}")

chosen = None
for cand in candidates:
    if cand.name.endswith(("-javadoc.mpp", "-sources.mpp")):
        print(f"Skipping non-runtime archive: {cand.name}", file=sys.stderr)
        continue
    with zipfile.ZipFile(cand) as zf:
        names = set(zf.namelist())
    has_root_dex = "classes.dex" in names
    has_ext = "extensions/m3navigation.mpe" in names
    has_yt_ext = "extensions/ytfullscreen.mpe" in names
    has_ig_ext = "extensions/iglayout.mpe" in names
    has_brave_ext = "extensions/bravehidestatusbar.mpe" in names
    has_patch_cls = any("M3NavigationPatch" in n and n.endswith(".class") for n in names)
    has_yt_patch_cls = any("YouTubeFullscreenPatch" in n and n.endswith(".class") for n in names)
    has_yt_nav_cls = any("YouTubeNavigationPatches" in n and n.endswith(".class") for n in names)
    has_yt_tab_cls = any("YouTubeTabletWatchPatch" in n and n.endswith(".class") for n in names)
    has_yt_actionbar_cls = any("YouTubeTabletActionBarPatch" in n and n.endswith(".class") for n in names)
    has_yt_unified_cls = any("YouTubeUnifiedMenusPatch" in n and n.endswith(".class") for n in names)
    has_yt_aspect_cls = any("YouTubePlayerAspectRatioPatch" in n and n.endswith(".class") for n in names)
    has_yt_fs_layout_cls = any("YouTubeFullscreenLayoutPatch" in n and n.endswith(".class") for n in names)
    has_ig_profile_cls = any("InstagramProfileIconPatch" in n and n.endswith(".class") for n in names)
    has_ig_reels_cls = any("InstagramReelsTopHandlePatch" in n and n.endswith(".class") for n in names)
    has_brave_patch_cls = any("BraveHideStatusBarPatch" in n and n.endswith(".class") for n in names)
    has_tsb_cls = any("TransparentStatusBarPatch" in n and n.endswith(".class") for n in names)
    has_asi_cls = any("AudioStreamInfoPatch" in n and n.endswith(".class") for n in names)
    has_plb_cls = any("PlaylistLikeButtonPatch" in n and n.endswith(".class") for n in names)
    print(
        f"Candidate: {cand.name} (size={cand.stat().st_size}, "
        f"root_classes_dex={has_root_dex}, m3_ext={has_ext}, yt_ext={has_yt_ext}, ig_ext={has_ig_ext}, brave_ext={has_brave_ext}, "
        f"m3_patch_cls={has_patch_cls}, yt_patch_cls={has_yt_patch_cls}, yt_nav_cls={has_yt_nav_cls}, "
        f"yt_tab_cls={has_yt_tab_cls}, yt_actionbar_cls={has_yt_actionbar_cls}, yt_unified_cls={has_yt_unified_cls}, "
        f"yt_aspect_cls={has_yt_aspect_cls}, yt_fs_layout_cls={has_yt_fs_layout_cls}, "
        f"ig_profile_cls={has_ig_profile_cls}, ig_reels_cls={has_ig_reels_cls}, brave_patch_cls={has_brave_patch_cls}, "
        f"tsb_patch_cls={has_tsb_cls}, asi_patch_cls={has_asi_cls}, plb_patch_cls={has_plb_cls}, prerelease={include_prerelease})",
        file=sys.stderr,
    )
    if (
        has_root_dex and has_ext and has_yt_ext and has_ig_ext and has_brave_ext
        and has_patch_cls and has_yt_patch_cls and has_yt_nav_cls and has_yt_tab_cls and has_yt_actionbar_cls
        and has_yt_unified_cls and has_yt_aspect_cls and has_yt_fs_layout_cls and has_ig_profile_cls and has_ig_reels_cls
        and has_brave_patch_cls and has_tsb_cls and has_asi_cls and has_plb_cls
    ):
        chosen = cand
        break

if chosen is None:
    raise SystemExit(
        f"ERROR: Built .mpp failed verification (include_prerelease={include_prerelease})!"
    )

with zipfile.ZipFile(chosen) as zf:
    print("=== Selected .mpp verification ===", file=sys.stderr)
    for info in zf.infolist():
        if (
            info.filename == "classes.dex"
            or info.filename.startswith((
                "extensions/",
                "META-INF/MANIFEST.MF",
                "app/morphe/patches/music/",
                "app/morphe/patches/youtube/",
                "app/morphe/patches/instagram/",
                "app/morphe/patches/brave/",
            ))
        ):
            print(f"  {info.filename} ({info.file_size} bytes)", file=sys.stderr)

print(chosen)
PY
)"

DEFAULT_VERSION="$(grep -E '^version\s*=' "$WORK_DIR/gradle.properties" | head -n 1 | cut -d'=' -f2 | tr -d '[:space:]')"
VERSION_SUFFIX="${ARTIFACT_VERSION:-${BUILD_VERSION:-$DEFAULT_VERSION}}"
OUT_MPP="$DIST_DIR/M3-Redesign-${VERSION_SUFFIX}.mpp"
cp "$MPP_FILE" "$OUT_MPP"

PATCHES_LIST="$(find "$WORK_DIR" -maxdepth 3 -type f -name 'patches-list.json' | head -n 1 || true)"
if [[ -n "$PATCHES_LIST" ]]; then
  cp "$PATCHES_LIST" "$DIST_DIR/patches-list.json"
  echo "==> patches-list.json contents:"
  cat "$DIST_DIR/patches-list.json"
fi

if command -v python3 >/dev/null 2>&1; then
  echo "==> Auditing built .mpp for machine/privacy metadata"
  python3 "$ROOT_DIR/scripts/audit-mpp.py" "$OUT_MPP"
fi

echo "==> Build complete:"
ls -lh "$DIST_DIR"
