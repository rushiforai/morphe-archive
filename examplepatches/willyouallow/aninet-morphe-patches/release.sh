#!/data/data/com.termux/files/usr/bin/bash
# Собирает .mpp и публикует релиз vX.Y.Z на GitHub.
# Требования: git, gh (авторизованный), JDK 21, токен read:packages в ~/.gradle/gradle.properties
set -euo pipefail

VER="${1:-}"
if [ -z "$VER" ]; then
  echo "usage: $0 <version>   e.g. $0 1.0.0" >&2
  exit 1
fi

cd "$(dirname "$0")"

if ! grep -q '^gpr\.key' "${HOME}/.gradle/gradle.properties" 2>/dev/null; then
  echo "!! Нет gpr.key в ~/.gradle/gradle.properties — сборка упадёт на 401 от GitHub Packages." >&2
  echo "   Добавь: gpr.user = <логин> / gpr.key = <токен read:packages>" >&2
  exit 1
fi

echo "==> Сборка"
# buildAndroid обязателен: без него в .mpp нет classes.dex и Manager его отвергает.
./gradlew :patches:buildAndroid :patches:generatePatchesList --no-daemon

MPP="patches/build/libs/patches-$VER.mpp"
[ -f "$MPP" ] || { echo "!! $MPP не найден" >&2; exit 1; }
unzip -l "$MPP" | grep -q 'classes.dex' || {
  echo "!! В $MPP нет classes.dex — используй :patches:buildAndroid" >&2
  exit 1
}
ls -l "$MPP"

echo "==> Коммит и тег v$VER"
git add -A
git commit -m "release: v$VER" || true
git push
git tag "v$VER"
git push origin "v$VER"

echo "==> Релиз"
gh release create "v$VER" "$MPP" --title "v$VER" --generate-notes

echo
echo "Готово. Бандл появится в индексах в течение ~30 минут:"
echo "  https://morphe.software/add-source?github=$(gh repo view --json nameWithOwner -q .nameWithOwner)"
