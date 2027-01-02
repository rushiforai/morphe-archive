#!/usr/bin/env bash
# Installs (or checks) the local toolchain for developing these patches.
#
#   scripts/setup-dev-env.sh          install anything missing, then print status
#   scripts/setup-dev-env.sh --check  only print status; exit 1 if something is missing
#
# Tools live under $TOOLS (default ~/.local/share/android-tools), which survives
# container restarts, unlike /tmp. Small wrapper commands are written to
# ~/.local/bin, which is already on PATH for every agent shell. The script is
# idempotent and fast when everything is installed, so run it at the start of any
# thread or in a new worktree (it also writes the gitignored local.properties).
set -euo pipefail

TOOLS="${ANDROID_TOOLS_HOME:-$HOME/.local/share/android-tools}"
BIN="$HOME/.local/bin"
PYTOOLS="$TOOLS/pytools"
SEED=/tmp/tools # legacy, non-persistent location used by early threads
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CRED="$HOME/.config/git/slyakot-gitlab-credentials"

JADX_VERSION=1.5.7
APKTOOL_VERSION=3.0.3
APKEDITOR_VERSION=1.4.9
GLAB_VERSION=1.140.0
RG_VERSION=16.0.0
FD_VERSION=10.5.2
APKEEP_VERSION=1.1.0
BUILD_TOOLS=35.0.0
PLATFORM=android-35
CMDLINE_TOOLS_ZIP=commandlinetools-linux-11076708_latest.zip
FRIDA_VERSION=17.32.3
FRIDA_TOOLS_VERSION=14.13.2

JDK="$TOOLS/jdk-21"
SDK="$TOOLS/android-sdk"
MARK="# managed by slyakot-patches/scripts/setup-dev-env.sh"

CHECK_ONLY=0
[[ "${1:-}" == "--check" ]] && CHECK_ONLY=1

log() { printf '==> %s\n' "$*" >&2; }

download() { # url dest
  curl -fsSL --retry 3 -o "$2" "$1"
}

install_tools() {
  mkdir -p "$TOOLS" "$BIN"
  tmp="$(mktemp -d)"
  trap 'rm -rf "$tmp"' EXIT

  if [[ ! -x "$JDK/bin/java" ]]; then
    if [[ -x "$SEED/jdk-21/bin/java" ]]; then
      log "Copying JDK 21 from $SEED"
      cp -a "$SEED/jdk-21" "$JDK"
    else
      log "Downloading Temurin JDK 21"
      download "https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse" "$tmp/jdk.tar.gz"
      mkdir -p "$JDK" && tar -xzf "$tmp/jdk.tar.gz" -C "$JDK" --strip-components=1
    fi
  fi
  export JAVA_HOME="$JDK" PATH="$JDK/bin:$PATH"

  if [[ ! -d "$SDK/platforms/$PLATFORM" || ! -x "$SDK/build-tools/$BUILD_TOOLS/apksigner" || ! -x "$SDK/platform-tools/adb" ]]; then
    if [[ -d "$SEED/android-sdk/platforms/$PLATFORM" && ! -d "$SDK" ]]; then
      log "Copying Android SDK from $SEED"
      cp -a "$SEED/android-sdk" "$SDK"
    fi
    if [[ ! -x "$SDK/cmdline-tools/latest/bin/sdkmanager" ]]; then
      log "Downloading Android command-line tools"
      download "https://dl.google.com/android/repository/$CMDLINE_TOOLS_ZIP" "$tmp/cmdtools.zip"
      mkdir -p "$SDK/cmdline-tools"
      unzip -q "$tmp/cmdtools.zip" -d "$tmp/cmdtools"
      rm -rf "$SDK/cmdline-tools/latest"
      mv "$tmp/cmdtools/cmdline-tools" "$SDK/cmdline-tools/latest"
    fi
    log "Installing SDK packages ($PLATFORM, build-tools $BUILD_TOOLS, platform-tools)"
    yes | "$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" --licenses >/dev/null 2>&1 || true
    "$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" \
      "platforms;$PLATFORM" "build-tools;$BUILD_TOOLS" "platform-tools" >/dev/null
  fi

  if [[ ! -f "$TOOLS/apktool/apktool.jar" ]]; then
    mkdir -p "$TOOLS/apktool"
    if [[ -f "$SEED/apktool.jar" ]]; then
      log "Copying apktool from $SEED"
      cp "$SEED/apktool.jar" "$TOOLS/apktool/apktool.jar"
    else
      log "Downloading apktool $APKTOOL_VERSION"
      download "https://github.com/iBotPeaches/Apktool/releases/download/v$APKTOOL_VERSION/apktool_$APKTOOL_VERSION.jar" "$TOOLS/apktool/apktool.jar"
    fi
  fi

  if [[ ! -x "$TOOLS/jadx/bin/jadx" ]]; then
    log "Downloading jadx $JADX_VERSION"
    download "https://github.com/skylot/jadx/releases/download/v$JADX_VERSION/jadx-$JADX_VERSION.zip" "$tmp/jadx.zip"
    rm -rf "$TOOLS/jadx" && mkdir -p "$TOOLS/jadx"
    unzip -q "$tmp/jadx.zip" -d "$TOOLS/jadx"
    chmod +x "$TOOLS/jadx/bin/"*
  fi

  # morphe-data/ next to the jar holds Morphe Desktop's signing keystore. Keep it:
  # APKs patched on this machine must keep the same key to update over each other.
  if [[ ! -f "$TOOLS/morphe/morphe-desktop.jar" ]]; then
    mkdir -p "$TOOLS/morphe"
    if [[ -f "$SEED/morphe/morphe-desktop.jar" ]]; then
      log "Copying Morphe Desktop (and its keystore) from $SEED"
      cp -a "$SEED/morphe/." "$TOOLS/morphe/"
      rm -rf "$TOOLS/morphe/morphe-data/tmp"
    else
      log "Downloading the latest stable Morphe Desktop"
      local url
      url="$(curl -fsSL https://api.github.com/repos/MorpheApp/morphe-desktop/releases/latest |
        python3 -c 'import json,sys; print(next(a["browser_download_url"] for a in json.load(sys.stdin)["assets"] if a["name"].endswith("-all.jar")))')"
      download "$url" "$TOOLS/morphe/morphe-desktop.jar"
    fi
  fi

  if [[ ! -x "$TOOLS/glab/bin/glab" ]]; then
    log "Downloading glab $GLAB_VERSION"
    download "https://gitlab.com/gitlab-org/cli/-/releases/v$GLAB_VERSION/downloads/glab_${GLAB_VERSION}_linux_amd64.tar.gz" "$tmp/glab.tar.gz"
    rm -rf "$TOOLS/glab" && mkdir -p "$TOOLS/glab"
    tar -xzf "$tmp/glab.tar.gz" -C "$TOOLS/glab"
  fi

  if [[ ! -f "$TOOLS/apkeditor/APKEditor.jar" ]]; then
    log "Downloading APKEditor $APKEDITOR_VERSION"
    mkdir -p "$TOOLS/apkeditor"
    download "https://github.com/REAndroid/APKEditor/releases/download/V$APKEDITOR_VERSION/APKEditor-$APKEDITOR_VERSION.jar" "$TOOLS/apkeditor/APKEditor.jar"
  fi

  if [[ ! -x "$TOOLS/ripgrep/rg" ]]; then
    log "Downloading ripgrep $RG_VERSION"
    download "https://github.com/BurntSushi/ripgrep/releases/download/$RG_VERSION/ripgrep-$RG_VERSION-x86_64-unknown-linux-musl.tar.gz" "$tmp/rg.tar.gz"
    rm -rf "$TOOLS/ripgrep" && mkdir -p "$TOOLS/ripgrep"
    tar -xzf "$tmp/rg.tar.gz" -C "$TOOLS/ripgrep" --strip-components=1
    chmod +x "$TOOLS/ripgrep/rg"
  fi

  if [[ ! -x "$TOOLS/fd/fd" ]]; then
    log "Downloading fd $FD_VERSION"
    download "https://github.com/sharkdp/fd/releases/download/v$FD_VERSION/fd-v$FD_VERSION-x86_64-unknown-linux-musl.tar.gz" "$tmp/fd.tar.gz"
    rm -rf "$TOOLS/fd" && mkdir -p "$TOOLS/fd"
    tar -xzf "$tmp/fd.tar.gz" -C "$TOOLS/fd" --strip-components=1
    chmod +x "$TOOLS/fd/fd"
  fi

  if [[ ! -x "$TOOLS/apkeep/apkeep" ]]; then
    log "Downloading apkeep $APKEEP_VERSION"
    mkdir -p "$TOOLS/apkeep"
    download "https://github.com/EFForg/apkeep/releases/download/$APKEEP_VERSION/apkeep-x86_64-unknown-linux-gnu" "$TOOLS/apkeep/apkeep"
    chmod +x "$TOOLS/apkeep/apkeep"
  fi

  if [[ ! -x "$TOOLS/ffmpeg/ffmpeg" ]]; then
    log "Downloading static ffmpeg (with libx264)"
    download "https://johnvansickle.com/ffmpeg/releases/ffmpeg-release-amd64-static.tar.xz" "$tmp/ffmpeg.tar.xz"
    rm -rf "$TOOLS/ffmpeg" && mkdir -p "$TOOLS/ffmpeg"
    tar -xJf "$tmp/ffmpeg.tar.xz" -C "$TOOLS/ffmpeg" --strip-components=1
    chmod +x "$TOOLS/ffmpeg/ffmpeg" "$TOOLS/ffmpeg/ffprobe"
  fi

  # Frida bindings + frida-tools' Java bridge + cached x86_64 frida-server for scripts/pairip-capture.py.
  if [[ ! -f "$PYTOOLS/frida_tools/bridges/java.js" ]]; then
    log "Installing frida $FRIDA_VERSION and frida-tools $FRIDA_TOOLS_VERSION into $PYTOOLS"
    if ! python3 -m pip install --quiet --disable-pip-version-check --target "$PYTOOLS" \
      "frida==$FRIDA_VERSION" "frida-tools==$FRIDA_TOOLS_VERSION"; then
      log "WARNING: could not install frida/frida-tools; pairip-capture.py needs them"
    fi
  fi

  local frida_bin="$TOOLS/frida/frida-server-$FRIDA_VERSION-android-x86_64"
  if [[ ! -x "$frida_bin" ]]; then
    log "Downloading frida-server $FRIDA_VERSION (android-x86_64)"
    mkdir -p "$TOOLS/frida"
    if download "https://github.com/frida/frida/releases/download/$FRIDA_VERSION/frida-server-$FRIDA_VERSION-android-x86_64.xz" "$tmp/frida-server.xz"; then
      python3 -c 'import lzma, pathlib, sys; pathlib.Path(sys.argv[2]).write_bytes(lzma.decompress(pathlib.Path(sys.argv[1]).read_bytes()))' \
        "$tmp/frida-server.xz" "$frida_bin"
      chmod +x "$frida_bin"
    else
      log "WARNING: could not download frida-server $FRIDA_VERSION; pairip-capture.py will need --frida-binary"
    fi
  fi
}

# Writes a wrapper to ~/.local/bin, never replacing a command this script did not write.
wrap() { # name command...
  local name="$1"; shift
  local target="$BIN/$name"
  if [[ -e "$target" ]] && ! grep -qF "$MARK" "$target" 2>/dev/null; then
    log "Skipping $target: it exists and was not written by this script"
    return
  fi
  local body
  body="$(printf '#!/bin/sh\n%s\nexport JAVA_HOME="%s" ANDROID_HOME="%s"\nexec %s "$@"\n' "$MARK" "$JDK" "$SDK" "$*")"
  if [[ ! -f "$target" ]] || [[ "$(cat "$target")" != "$body" ]]; then
    printf '%s\n' "$body" >"$target"
    chmod +x "$target"
  fi
}

write_wrappers() {
  local t
  for t in java javac jar keytool jarsigner; do wrap "$t" "\"$JDK/bin/$t\""; done
  for t in adb fastboot; do wrap "$t" "\"$SDK/platform-tools/$t\""; done
  for t in aapt2 apksigner zipalign d8 dexdump; do wrap "$t" "\"$SDK/build-tools/$BUILD_TOOLS/$t\""; done
  wrap sdkmanager "\"$SDK/cmdline-tools/latest/bin/sdkmanager\" --sdk_root=\"$SDK\""
  wrap apktool "\"$JDK/bin/java\" -jar \"$TOOLS/apktool/apktool.jar\""
  wrap apkeditor "\"$JDK/bin/java\" -jar \"$TOOLS/apkeditor/APKEditor.jar\""
  wrap jadx "\"$TOOLS/jadx/bin/jadx\""
  wrap morphe-desktop "\"$JDK/bin/java\" -jar \"$TOOLS/morphe/morphe-desktop.jar\""
  wrap glab "\"$TOOLS/glab/bin/glab\""
  wrap rg "\"$TOOLS/ripgrep/rg\""
  wrap fd "\"$TOOLS/fd/fd\""
  wrap apkeep "\"$TOOLS/apkeep/apkeep\""
  wrap ffmpeg "\"$TOOLS/ffmpeg/ffmpeg\""
  wrap ffprobe "\"$TOOLS/ffmpeg/ffprobe\""
}

write_local_properties() {
  local want="sdk.dir=$SDK"
  if [[ ! -f "$REPO/local.properties" ]] || ! grep -qxF "$want" "$REPO/local.properties"; then
    printf '# Written by scripts/setup-dev-env.sh (gitignored)\n%s\n' "$want" >"$REPO/local.properties"
  fi
}

# Uses the GitLab token stored once in $CRED, so no thread needs to ask for it again.
setup_gitlab_auth() {
  [[ -f "$CRED" ]] || { log "No GitLab credential file at $CRED; see AGENTS.md (GitLab access)"; return; }
  git config --global "credential.https://gitlab.com.helper" "store --file=$CRED"
  if ! "$BIN/glab" auth status --hostname gitlab.com >/dev/null 2>&1; then
    log "Logging glab in to gitlab.com with the stored token"
    sed -E 's#^https://[^:]+:([^@]+)@.*#\1#' "$CRED" |
      "$BIN/glab" auth login --hostname gitlab.com --stdin >/dev/null 2>&1 ||
      log "glab login failed: the token in $CRED may have expired"
    "$BIN/glab" config set git_protocol https --host gitlab.com >/dev/null 2>&1 || true
  fi
}

status() {
  local missing=0 t
  printf '\nToolchain (%s):\n' "$TOOLS"
  for t in java adb aapt2 apksigner zipalign d8 apktool apkeditor jadx morphe-desktop glab rg fd apkeep ffmpeg; do
    if command -v "$t" >/dev/null 2>&1 && [[ -x "$(command -v "$t")" ]]; then
      printf '  %-15s ok\n' "$t"
    else
      printf '  %-15s MISSING\n' "$t"; missing=1
    fi
  done
  if [[ -f "$REPO/local.properties" ]] && grep -q '^sdk.dir=' "$REPO/local.properties"; then
    printf '  %-15s ok\n' "local.properties"
  else
    printf '  %-15s MISSING\n' "local.properties"; missing=1
  fi
  if [[ -f "$PYTOOLS/frida_tools/bridges/java.js" ]]; then
    printf '  %-15s ok\n' "frida-capture"
  else
    printf '  %-15s MISSING (only needed for PairIP capture)\n' "frida-capture"
  fi
  if [[ -x "$TOOLS/frida/frida-server-$FRIDA_VERSION-android-x86_64" ]]; then
    printf '  %-15s ok\n' "frida-server"
  else
    printf '  %-15s MISSING (cached x86_64 binary for PairIP capture)\n' "frida-server"
  fi
  printf '\nGitLab access:\n'
  if [[ -f "$CRED" ]] && timeout 20 git -C "$REPO" ls-remote origin HEAD >/dev/null 2>&1; then
    printf '  %-15s ok\n' "git (origin)"
  else
    printf '  %-15s FAILING\n' "git (origin)"; missing=1
  fi
  if command -v glab >/dev/null 2>&1 && glab auth status --hostname gitlab.com >/dev/null 2>&1; then
    printf '  %-15s ok\n' "glab"
  else
    printf '  %-15s FAILING\n' "glab"; missing=1
  fi
  return $missing
}

if (( ! CHECK_ONLY )); then
  install_tools
  write_wrappers
  write_local_properties
  setup_gitlab_auth
fi
status
