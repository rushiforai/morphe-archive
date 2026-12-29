# Контекст проекта

Единственный источник истины по текущему подтверждённому состоянию репозитория. Остальные документы ссылаются на этот файл.

- **Репозиторий:** https://github.com/AlexRahvalov/VibeGram-Patches
- **Целевой клиент:** Telegram Android (`org.telegram.messenger`), версия **`13.4.6`**, build **`74211`** (на других версиях патчи считаются непроверенными).
- **Актуальный стабильный релиз (`main`):** **`v1.2.0`** (`2026-12-28`, синхронизирован в `dev`; архив прежних тегов до сброса — в [legacy-releases-archive.md](./reports/legacy-releases-archive.md)).
- **Инструментарий:** Morphe (`software.morphe.patches` `2.3.1`, `morphe-patcher` `2.9.0`), сборки только в GitHub Actions.

## Подтверждённое состояние патчей (`v1.2.0`)

| Патч | Включён в бандл | Тумблер по умолчанию | Таргет | Уровень готовности | Отчёт |
|---|---|---|---|---|---|
| `VibeGram Settings` | Да | — | `13.4.6 (74211)` | **`работает на телефоне`** (`1.2.0-dev.6`: экспорт/импорт JSON, «О патче» с фактической версией Telegram) | [1.4.0](./reports/1.4.0_settings-reorg-and-architecture.md), [1.6.0](./reports/1.6.0_edit-history.md) |
| `AMOLED Theme` | Да | Вкл (`true`) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.1.0-dev.3`: тёмная заставка `#000000` в `values-night-v29`) | [1.0.0](./reports/1.0.0_full-patch-system.md), [1.4.0](./reports/1.4.0_settings-reorg-and-architecture.md) |
| `Ghost Mode` | Да | Выкл (`false`, все подтумблеры синхронизированы) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.4.0-dev.1`) | [1.3.1](./reports/1.3.1_stabilization-and-hardening.md), [1.4.0](./reports/1.4.0_settings-reorg-and-architecture.md) |
| `Ghost Mode Indicator` | Да | Вкл (`true`, в «Оформлении», активен при Ghost Mode) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.3.2-dev.2`) | [1.3.0](./reports/1.3.0_ghost-mode-badge.md), [1.3.2](./reports/1.3.2_appearance-badge-and-ghost-cascade.md) |
| `Hide Sponsored Messages` | Да | Вкл (`true`) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.3.1-dev.1` / `1.4.0-dev.1`) | [1.0.0](./reports/1.0.0_full-patch-system.md), [1.4.0](./reports/1.4.0_settings-reorg-and-architecture.md) |
| `Unlock Content Restrictions` | Да | Выкл (`false`) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.3.1-dev.1`; защита код-пароля и секретных чатов подтверждена в DEX) | [1.3.1](./reports/1.3.1_stabilization-and-hardening.md) |
| `Hide Stories` | Да | Выкл (`false`) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.1.0-dev.2`: скрыты и полка историй, и кружки на аватарах) | [1.0.0](./reports/1.0.0_full-patch-system.md), [1.4.0](./reports/1.4.0_settings-reorg-and-architecture.md) |
| `Anti-Delete` | Да | Выкл (`false`) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.5.0-dev.1` / `1.6.0-dev.1`; фикс `MESSAGE_ID_INVALID` — `CI прошёл` в `1.1.0-dev.11` / `v1.1.0`) | [1.5.0](./reports/1.5.0_anti-delete.md), [1.6.0](./reports/1.6.0_edit-history.md) |
| `Edit History` | Да | Выкл (`false`) | `13.4.6 (74211)` | **`работает на телефоне`** (`1.1.0-dev.11`: пункт «История», нативный экран с пузырями, `putMessagesInternal`, чистый `logcat`) | [1.6.0](./reports/1.6.0_edit-history.md), [1.6.2](./reports/1.6.2_edit-history-menu-fix.md) |
| `Custom API Credentials` | Нет | — | `13.4.6 (74211)` | `APK пропатчился` (сценарий входа не проверялся) | [0.1.0-dev.1](./reports/0.1.0-dev.1_custom-api-id-option.md) |
| `VibeGram Build Check` | Нет | — | universal | `MPP загрузился` | [0.1.0-dev.0](./reports/0.1.0-dev.0_slice0-ci-skeleton.md) |

## Каналы обновлений Morphe Manager

- **Стабильный (`main`):** `patches-bundle.json`, `patches-list.json`, `CHANGELOG.md` — версия **`1.2.0`**.
- **Предрелизный (`dev`):** `patches-bundle.json`, `patches-list.json`, `CHANGELOG.md` — синхронизирован с `main` (`1.2.0`).

Архитектура и точки перехвата описаны в [ARCHITECTURE.md](./ARCHITECTURE.md); этапы развития — в [ROADMAP.md](./ROADMAP.md).
