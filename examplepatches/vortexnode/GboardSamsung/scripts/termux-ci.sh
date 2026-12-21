#!/usr/bin/env bash
set -u

GREEN='\033[1;32m'
RED='\033[1;31m'
YELLOW='\033[1;33m'
CYAN='\033[1;36m'
RESET='\033[0m'

RUN_LABEL="${1:-}"
BRANCH="${2:-dev}"

if [ -z "$RUN_LABEL" ]; then
  printf '%b\n' "${RED}[ОШИБКА] Использование: bash scripts/termux-ci.sh <RUN_LABEL> [ветка]${RESET}"
  printf '%s\n' 'Пример: bash scripts/termux-ci.sh 4.26.0-rc3'
  return 1 2>/dev/null || exit 1
fi

REPO_SLUG="vortexnode/GboardSamsung"
WORK="/storage/emulated/0/Download/GboardSamsung-work"
REPO="$HOME/.cache/gboardsamsung-repo"
ZIP_NAME="gboardsamsung-${RUN_LABEL}.zip"
FINAL_MPP="$WORK/patches-${RUN_LABEL}.mpp"
DL=""

cleanup_tmp() {
  if [ -n "$DL" ] && [ -d "$DL" ]; then
    rm -rf "$DL"
  fi
}
trap cleanup_tmp EXIT

mkdir -p "$WORK" "$HOME/.cache"

printf '%b\n' "${CYAN}=== GboardSamsung CI: ${RUN_LABEL} (${BRANCH}) ===${RESET}"

ZIP_FILE="$(find -L /storage/emulated/0/Download "$HOME/storage/downloads" -type f -name "$ZIP_NAME" -print -quit 2>/dev/null)"
if [ -z "$ZIP_FILE" ]; then
  printf '%b\n' "${RED}[ОШИБКА] Архив не найден в Download: ${ZIP_NAME}${RESET}"
  return 1 2>/dev/null || exit 1
fi
printf '%b\n' "${GREEN}[OK] Архив найден:${RESET} ${ZIP_FILE}"

if [ ! -d "$REPO/.git" ]; then
  printf '%b\n' "${CYAN}[GIT] Клонирую ${REPO_SLUG} (${BRANCH})...${RESET}"
  gh repo clone "$REPO_SLUG" "$REPO" -- --branch "$BRANCH" --single-branch --depth=1 || {
    printf '%b\n' "${RED}[ОШИБКА] Не удалось клонировать ${REPO_SLUG}${RESET}"
    return 1 2>/dev/null || exit 1
  }
fi

cd "$REPO" || {
  printf '%b\n' "${RED}[ОШИБКА] Не удалось перейти в ${REPO}${RESET}"
  return 1 2>/dev/null || exit 1
}

FETCH_OK=0
for ATTEMPT in 1 2 3; do
  printf '%b\n' "${CYAN}[GIT] Получаю ветку ${BRANCH} (попытка ${ATTEMPT}/3)...${RESET}"
  if git -c http.lowSpeedLimit=1000 -c http.lowSpeedTime=30 fetch origin "$BRANCH" --depth=1; then
    FETCH_OK=1
    break
  fi
  sleep 5
done

if [ "$FETCH_OK" -ne 1 ]; then
  printf '%b\n' "${RED}[ОШИБКА] git fetch не удался после 3 попыток${RESET}"
  return 1 2>/dev/null || exit 1
fi

git checkout -f -B "$BRANCH" FETCH_HEAD && git clean -fdx || {
  printf '%b\n' "${RED}[ОШИБКА] Не удалось сбросить репозиторий${RESET}"
  return 1 2>/dev/null || exit 1
}

printf '%b\n' "${CYAN}[ZIP] Распаковываю ${ZIP_NAME}...${RESET}"
unzip -o "$ZIP_FILE" -d "$REPO" || {
  printf '%b\n' "${RED}[ОШИБКА] Не удалось распаковать ${ZIP_FILE}${RESET}"
  return 1 2>/dev/null || exit 1
}

git status -s
git add -A
if git diff --cached --quiet; then
  printf '%b\n' "${YELLOW}[ИНФО] Изменений нет, отслеживаю текущий коммит${RESET}"
else
  git commit -m "chore(${RUN_LABEL}): apply overlay from ${ZIP_NAME}" || {
    printf '%b\n' "${RED}[ОШИБКА] Не удалось создать коммит${RESET}"
    return 1 2>/dev/null || exit 1
  }

  PUSH_OK=0
  for ATTEMPT in 1 2 3; do
    printf '%b\n' "${CYAN}[GIT] Отправляю в ${BRANCH} (попытка ${ATTEMPT}/3)...${RESET}"
    if git -c http.lowSpeedLimit=1000 -c http.lowSpeedTime=30 push origin "$BRANCH"; then
      PUSH_OK=1
      break
    fi
    sleep 5
  done

  if [ "$PUSH_OK" -ne 1 ]; then
    printf '%b\n' "${RED}[ОШИБКА] git push не удался после 3 попыток${RESET}"
    return 1 2>/dev/null || exit 1
  fi
fi

HEAD_SHA="$(git rev-parse HEAD)"
printf '%b\n' "${CYAN}[CI] Целевой коммит: ${HEAD_SHA}${RESET}"

if [ "$BRANCH" = "feat/upstream-sync" ]; then
  printf '%b\n' "${CYAN}[CI] Запускаю ci.yml вручную для ${BRANCH}...${RESET}"
  gh workflow run ci.yml -R "$REPO_SLUG" --ref "$BRANCH" || true
fi

RUN_ID=""
for i in $(seq 1 36); do
  RUN_ID="$(gh run list -R "$REPO_SLUG" --workflow ci.yml --branch "$BRANCH" --commit "$HEAD_SHA" --limit 1 --json databaseId -q '.[0].databaseId' 2>/dev/null || true)"
  if [ -n "$RUN_ID" ]; then
    break
  fi
  printf '%b\n' "${YELLOW}[CI] Жду запуска ci.yml (${i}/36)...${RESET}"
  sleep 5
done

if [ -z "$RUN_ID" ]; then
  printf '%b\n' "${RED}[ОШИБКА] Запуск ci.yml не появился за 3 минуты для ${HEAD_SHA}${RESET}"
  return 1 2>/dev/null || exit 1
fi

printf '%b\n' "${CYAN}[CI] Слежу за сборкой #${RUN_ID}...${RESET}"
if gh run watch -R "$REPO_SLUG" "$RUN_ID" --exit-status; then
  DL="$(mktemp -d)"
  printf '%b\n' "${CYAN}[CI] Скачиваю артефакты сборки #${RUN_ID}...${RESET}"
  gh run download -R "$REPO_SLUG" "$RUN_ID" -D "$DL" || {
    printf '%b\n' "${RED}[ОШИБКА] Не удалось скачать артефакты сборки #${RUN_ID}${RESET}"
    return 1 2>/dev/null || exit 1
  }

  MPP_SRC="$(find -L "$DL" -type f -name '*.mpp' -print -quit 2>/dev/null)"
  if [ -z "$MPP_SRC" ]; then
    printf '%b\n' "${RED}[ОШИБКА] Файл .mpp не найден в артефактах сборки #${RUN_ID}${RESET}"
    return 1 2>/dev/null || exit 1
  fi

  printf '%b\n' "${CYAN}[ЧИСТКА] Удаляю старые файлы из GboardSamsung-work (KeysCafe-Sounds.zip сохраняю)...${RESET}"
  find "$WORK" -maxdepth 1 -type f \( -name '*.mpp' -o -name 'SHA256SUMS*' -o -name 'build-failed.log' \) -delete 2>/dev/null || true
  find "$WORK" -mindepth 1 -maxdepth 1 -type d -exec rm -rf {} + 2>/dev/null || true

  cp -f "$MPP_SRC" "$FINAL_MPP" || {
    printf '%b\n' "${RED}[ОШИБКА] Не удалось скопировать .mpp в ${FINAL_MPP}${RESET}"
    return 1 2>/dev/null || exit 1
  }

  rm -f "$ZIP_FILE"
  printf '%b\n' "${GREEN}==========================================${RESET}"
  printf '%b\n' "${GREEN}[УСПЕХ] ${FINAL_MPP}${RESET}"
  printf '%b\n' "${GREEN}Run ID: #${RUN_ID} | Коммит: ${HEAD_SHA}${RESET}"
  printf '%b\n' "${GREEN}==========================================${RESET}"
else
  gh run view -R "$REPO_SLUG" "$RUN_ID" --log-failed > "$WORK/build-failed.log" 2>&1 || true
  printf '%b\n' "${RED}==========================================${RESET}"
  printf '%b\n' "${RED}[ОШИБКА] Сборка #${RUN_ID} завершилась с ошибкой${RESET}"
  printf '%b\n' "${RED}Лог сохранён: ${WORK}/build-failed.log${RESET}"
  printf '%b\n' "${RED}==========================================${RESET}"
  tail -n 30 "$WORK/build-failed.log" 2>/dev/null || true
  return 1 2>/dev/null || exit 1
fi