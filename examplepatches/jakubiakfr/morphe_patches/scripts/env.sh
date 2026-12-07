# Sourced by the other scripts. Selects JDK 21 (the version CI uses) and the Android SDK.
if [ -z "${JAVA_HOME:-}" ] || ! "$JAVA_HOME/bin/java" -version 2>&1 | grep -q '"21\.'; then
  for jdk in "$HOME"/.gradle/jdks/*-21-*/ /home/linuxbrew/.linuxbrew/opt/openjdk@21/libexec; do
    if [ -x "$jdk/bin/java" ]; then JAVA_HOME="${jdk%/}"; break; fi
  done
fi
export JAVA_HOME
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
# Everything copyrighted or generated lives next to the repository, never inside it.
WORKSPACE="$(dirname "$REPO")"
