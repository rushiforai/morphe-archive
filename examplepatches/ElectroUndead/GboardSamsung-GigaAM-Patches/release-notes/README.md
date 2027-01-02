# GboardSamsung Release Automation

## Генерация текстов релиза

1. Скопируй `release-notes/template.json` в `release-notes/current.json` и заполни на основе живого журнала `dev`.
2. Запусти генератор:

```bash
python3 scripts/build_release_texts.py \
  --input release-notes/current.json \
  --out-dir build/release-texts \
  --patches-bundle patches-bundle.json \
  --changelog CHANGELOG.md
```

Сгенерируются:
- `build/release-texts/bundle-description.md` (EN-only для Morphe Manager)
- `build/release-texts/github-release.md` (EN+RU для `gh release edit`)
- `build/release-texts/telegram-en.txt` и `telegram-ru.txt`

## Проверка перед сборкой и релизом

- Мягкий режим (для `dev` / PR):

```bash
python3 scripts/verify_release.py --dev
```

- Жёсткий режим (перед публикацией в `main`):

```bash
python3 scripts/verify_release.py \
  --notes-file build/release-texts/github-release.md \
  --tg-file build/release-texts/telegram-en.txt \
  --tg-file build/release-texts/telegram-ru.txt
```

## Стиль ченджлогов

- Пиши ченджлоги и описания релизов (GitHub Releases, `CHANGELOG.md`, `patches-bundle.json`, Telegram) **простым и понятным для обычных пользователей языком**.
- Описывай **видимый результат и пользу** («кнопка `↑ В поле` больше не обрезается», «подписи в узких рядах не сокращаются до многоточия», «фон редактора больше не просвечивает»), а не внутреннюю реализацию.
- **Не упоминай** в пользовательских описаниях названия классов, функций, методов, переменных, флагов, типов единиц или внутренних констант (например, `HorizontalScrollView`, `setSingleLine`, `COMPLEX_UNIT_PX`, `finishComposingText` и т.п.).
