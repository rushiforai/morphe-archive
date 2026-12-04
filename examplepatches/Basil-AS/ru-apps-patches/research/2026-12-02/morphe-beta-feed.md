# Morphe показывает 1.4.0 при включённых prerelease: формат даты beta feed

**В метаданных нашего beta-источника найден воспроизводимый дефект:** `created_at`
записывался с завершающим `Z`, тогда как исследованный Morphe ожидает ISO local date-time
без обозначения часового пояса и сам интерпретирует его как UTC. Ошибка разбора prerelease
перехватывается, после чего клиент может выбрать исправно разобранный stable feed с версией 1.4.0.
Это объясняет симптом из [issue #46](https://github.com/Basil-AS/ru-apps-patches/issues/46)
для проверенного пути клиента.

## Проверенный контракт клиента

Исследован `MorpheApp/morphe-manager`, commit
`b98942d8e8a3c6abee969c1f26072eddb402eb1f`.
Локальные снимки двух первичных файлов совпали по Git blob SHA с tree этого commit.
[ReleaseAsset.kt](https://github.com/MorpheApp/morphe-manager/blob/b98942d8e8a3c6abee969c1f26072eddb402eb1f/app/src/main/java/app/morphe/manager/network/dto/ReleaseAsset.kt)
десериализует дату через `LocalDateTime.parse`; вычисление milliseconds использует `ZoneOffset.UTC`.
Поэтому отсутствие offset в строке является требованием формата, а календарные поля остаются UTC.

В [JsonPatchBundle.getLatestInfo](https://github.com/MorpheApp/morphe-manager/blob/b98942d8e8a3c6abee969c1f26072eddb402eb1f/app/src/main/java/app/morphe/manager/domain/bundles/RemotePatchBundle.kt)
ошибка получения или разбора отдельного manifest превращается в `null`.
Если prerelease manifest не получен, а stable разобран, возвращается stable.
До сравнения номеров версий некорректный beta manifest в этом случае не доходит.

## Наблюдавшиеся метаданные

Это снимок состояния 2 декабря 2026 года до исправления и последующей публикации.
Полные SHA снимков, source commit и bundle SHA приведены в
[morphe-beta-feed.json](morphe-beta-feed.json).

| Feed | Версия | `created_at` | Реальный `LocalDateTime.parse` Java 21 |
|---|---|---|---|
| `main` | `1.4.0` | `2026-10-14T20:31:57` | Принят |
| `dev` | `1.5.0-beta.2` | `2026-12-02T17:53:54Z` | Отклонён |
| `beta` | `1.5.0-beta.2` | `2026-12-02T17:53:54Z` | Отклонён; снимок побайтово совпадает с `dev` |

Сам prerelease существовал; дефект находился в поле metadata. Изменение переключателя
prerelease не исправляет формат уже опубликованного JSON.

## Воспроизведение и исправление

До изменения кода `source_timestamp` сформировал тот же реальный timestamp beta.2.
Java 21 вернул exit code 1 и `java.time.format.DateTimeParseException`:
неразобранный символ находился на позиции 19, то есть на `Z`.

Теперь `source_timestamp` по-прежнему берёт epoch точного source commit
(либо `SOURCE_DATE_EPOCH`), преобразует его в UTC и записывает ISO local date-time
без offset. Для того же epoch `1796234034` получается:

```text
2026-12-02T17:53:54
```

Реальный Java-парсер принимает строку и возвращает `1796234034000` milliseconds
при интерпретации в UTC. Момент времени не изменён; время запуска CI и локальная
таймзона машины не подставляются. Контроль выполнен также с default Java timezone
`Pacific/Honolulu`, чтобы не зависеть от UTC по умолчанию в среде тестирования.

Обновлён существующий тест детерминированного времени исходного commit и добавлен
регрессионный тест с настоящим Java-парсером: новый результат должен приниматься
и сохранять epoch, а исходная строка с `Z` должна отвергаться. Проверки офлайн,
без запроса GitHub или Morphe. Целевой набор `test_beta_release.py`: **11/11 PASS**.
[Java fixture](../../scripts/fixtures/MorpheTimestampContract.java),
[тесты](../../scripts/test_beta_release.py),
[генератор metadata](../../scripts/prepare_beta_release.py).

## Граница результата

Исправлена генерация metadata будущего проверенного CI artifact. Старые release assets
и remote feeds в ходе этой проверки не изменялись. Обновление источника на устройстве
после публикации требует отдельного наблюдения; это исследование не выдаёт локальный
Java regression за состоявшийся refresh телефона пользователя.
