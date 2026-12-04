# Яндекс Погода 26.11.32: проверка гипотезы AppsFlyer callback

**Исторический статический снимок.** В [последующем контроле переподписи](weather-resigning-startup.md) блокер воспроизведён без патчей, Morphe rebuild и Музыки. Конкретный механизм не установлен; остальные шесть подготовленных кандидатов не запускались. Ниже сохранены исходные статические наблюдения для указанных APK, без переноса на них чужого runtime-результата.

**Гипотеза, что legacy-патч AppsFlyer подавил callback и оставил Погоду на
Splash, не подтверждается: этот патч не изменял данный APK.** Проверен
оригинальный `ru.yandex.weatherplugin-26.11.32.apk`, versionCode `260110032`,
SHA-256 `3688b6b119e4e9e380f2cc7e00b3092e89d37328c19d4ab605baa902d57d9fbf`.

Машинное доказательство с хешами каждого DEX, patch log, build receipt и
выходного APK: [weather-appsflyer-callback-audit.json](weather-appsflyer-callback-audit.json).

## Что проверено

Прочитаны таблицы class definitions, type IDs и method IDs всех четырёх
упакованных DEX. Method IDs включают определения и ссылки на методы;
они не равны числу методов с реализацией. Структура таблиц описана в
[формате DEX AOSP](https://source.android.com/docs/core/runtime/dex-format).

| Наблюдение | Результат |
|---|---:|
| Просмотрено DEX | 4 |
| Class definitions | 57 698 |
| Method ID entries | 239 341 |
| Классы, type references и method references `com.appsflyer` | 0 |
| Подклассы `AppsFlyerLib` | 0 |
| References на `AppsFlyerRequestListener` | 0 |
| References на `AppsFlyerConversionListener` | 0 |
| Прямые app-owned вызовы AppsFlyer `start` | 0 |

Следовательно, в этом APK нет найденных прямых вызовов с ненулевым listener
или ожидания такого AppsFlyer callback. Искомой реализации `start(Context,
String, AppsFlyerRequestListener)` для вставки `return-void` также нет.

## Фактическое выполнение патча

Журнал именно проверяемой сборки содержит:

```text
Disable AppsFlyer: disabled 0 manifest components.
INFO: AppsFlyer: SDK not present — nothing to disable
INFO: Applied: Disable AppsFlyer
```

В receipt списки отключённых AppsFlyer-компонентов и удалённых permissions
пусты. `Applied` здесь означает успешное завершение выбранного патча в
режиме no-op. Его legacy-ветка не вставляла `return-void` и не удаляла
callback. Источник bundle — commit
`31284f954a57913df07caa4dc8f55b91aa314b57`, standalone SHA
`afb8920d59b423ad8b725071f79e801cb52792930ec1f06292fd624c47b4f475`;
выходной APK — SHA
`9614ec413a1bd0d40822333cb8a237835b1cfceeeb7b55b408215f710a4521e2`.

## Граница вывода

Проверка исключает конкретное объяснение через изменение AppsFlyer `start`
этим патчем. Она не устанавливает причину наблюдения Splash и не заменяет
контрольный запуск оригинала. Динамически загружаемый код и другие SDK в
этом узком исследовании не анализировались. APK и патчи не изменялись;
приложение в ходе этой проверки не запускалось.
