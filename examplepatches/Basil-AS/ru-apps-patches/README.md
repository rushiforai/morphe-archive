# RU Apps Patches — beta

Экспериментальные патчи [Morphe](https://morphe.software) для Android-приложений.
**Стабильная работа приложений пока не подтверждена.** Успешные сборка `.mpp`, применение патча,
подпись APK и запуск — разные этапы проверки. Поддержка указывается для конкретного APK и набора патчей.

## Текущий статус

[Статус beta и результаты проверок](docs/ru/beta-status.md) — единственная текущая сводка.
Отчёты за октябрь сохранены как архив; они не подтверждают работоспособность новых сборок.
Релиз `v1.4.0` также исторический: его наличие в GitHub Latest не является рекомендацией стабильной версии.

Публично распространяются только `.mpp`, исходный код, metadata и хеши.
Исходные и пропатченные APK в репозиторий, Issues, Actions artifacts и Releases не загружаются.

## Получить тестовую сборку

1. Добавьте [источник RU Apps Patches](https://morphe.software/add-source?github=Basil-AS/ru-apps-patches).
2. В настройках этого источника включите **Pre-release patches** и обновите источник.
3. Проверьте, что загружена версия `1.5.0-beta.*`, а выбранный APK совпадает с декларацией нужного патча.
   Сверьте версию и набор патчей с [таблицей проверок](docs/ru/beta-status.md).
4. Выбирайте небольшой набор патчей в Expert mode. Экспериментальные патчи по умолчанию выключены.

Beta публикуется отдельным GitHub prerelease после тестов. Релиз использует проверенный CI artifact
без пересборки; стабильный релиз автоматически не создаётся.
Morphe получает prerelease metadata из ветки `dev`. Также доступен прямой beta feed:
[`beta/patches-bundle.json`](https://raw.githubusercontent.com/Basil-AS/ru-apps-patches/beta/patches-bundle.json).
Он обновляется после успешной публикации. Подробности установки и split APK: [инструкция](docs/ru/usage.md).
Оригинальные версии для тестового профиля: [ссылки на скачивание и SHA-256](docs/ru/apk-sources.md).

Профиль `1.5.0-beta.2` добавляет маскировку локальных VPN-признаков по методологии
[AppPrism](https://github.com/Basil-AS/AppPrism/tree/develop): точные API-аргументы,
проверенные сравнения и отдельные поля телеметрии. [Границы защиты и проверки](docs/ru/vpn-appprism.md).
Отсутствие VPN-признака в локальном API не гарантирует, что сервер приложения не распознает адрес VPN.

## Bugs и Ideas

- [Сообщить об ошибке](https://github.com/Basil-AS/ru-apps-patches/issues/new?template=bug_report.yml): APK package/versionCode, источник и SHA-256, ABI, Android, версия Morphe и список патчей, лог ошибки.
- [Предложить идею](https://github.com/Basil-AS/ru-apps-patches/issues/new?template=feature_request.yml): приложение и конкретный сценарий.

Пожалуйста, не прикладывайте APK, ключи подписи, токены, персональные данные или полные логи аккаунта.

## Каталог патчей

Каталог генерируется из собранного `.mpp`. Ограничения версий приводятся для каждого патча отдельно;
они описывают выбор патча и не заменяют проверку на устройстве.

<!-- PATCHES_START -->
**Bundle `1.5.0-beta.2` — beta.** 89 определений патчей; 178 строк применения по пакетам. Это не число проверенных APK.

Версии ниже — ограничения выбора патча. Они не подтверждают установку, запуск или отсутствие рекламы.
Результаты реальных проверок: [статус beta](docs/ru/beta-status.md).

<details>
<summary>2GIS — ru.dublgis.dgismobile (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `7.29.1.632.4` (ARM64_V8A: 282010632, ARMEABI_V7A: 282010632, X86: 282010632, X86_64: 282010632) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `7.29.1.632.4` (ARM64_V8A: 282010632, ARMEABI_V7A: 282010632, X86: 282010632, X86_64: 282010632) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `7.29.1.632.4` (ARM64_V8A: 282010632, ARMEABI_V7A: 282010632, X86: 282010632, X86_64: 282010632) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Alfa-Bank — ru.alfabank.mobile.android (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `12.60.07` (ARM64_V8A: 2042600700, ARMEABI_V7A: 2042600700, X86: 2042600700, X86_64: 2042600700) — experimental<br>`12.63.37` (ARM64_V8A: 2042633700, ARMEABI_V7A: 2042633700, X86: 2042633700, X86_64: 2042633700) — experimental; Android API ≥ 28 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `12.60.07` (ARM64_V8A: 2042600700, ARMEABI_V7A: 2042600700, X86: 2042600700, X86_64: 2042600700) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `12.60.07` (ARM64_V8A: 2042600700, ARMEABI_V7A: 2042600700, X86: 2042600700, X86_64: 2042600700) — experimental<br>`12.63.37` (ARM64_V8A: 2042633700, ARMEABI_V7A: 2042633700, X86: 2042633700, X86_64: 2042633700) — experimental; Android API ≥ 28 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>AliExpress — ru.aliexpress.buyer (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `8.89.1.3597464` (ARM64_V8A: 844, ARMEABI_V7A: 844, X86: 844, X86_64: 844) — experimental<br>`8.93.5.3726643` (ARM64_V8A: 855, ARMEABI_V7A: 855, X86: 855, X86_64: 855) — experimental; Android API ≥ 26 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `8.89.1.3597464` (ARM64_V8A: 844, ARMEABI_V7A: 844, X86: 844, X86_64: 844) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `8.89.1.3597464` (ARM64_V8A: 844, ARMEABI_V7A: 844, X86: 844, X86_64: 844) — experimental<br>`8.93.5.3726643` (ARM64_V8A: 855, ARMEABI_V7A: 855, X86: 855, X86_64: 855) — experimental; Android API ≥ 26 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Avito — com.avito.android (12)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **AMOLED dark theme**<br>`com.avito.android:amoled-dark-theme` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Makes dark-theme page, app navigation and system bars pure black (AMOLED) while keeping elevated cards, sheets and controls gray so their boundaries remain visible. |
| **Block listings**<br>`com.avito.android:block-listings` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Hides Avito offers from blacklisted adverts or sellers and adds a blacklist manager (import/export compatible with the Ave Blacklist extension). |
| **Disable telemetry**<br>`com.avito.android:disable-telemetry` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Disables Avito first-party clickstream analytics, Avito's direct Adjust telemetry wrapper, AppMetrica, and Varioqub A/B-test reporting. |
| **Disable update prompts**<br>`com.avito.android:disable-update-prompts` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Prevents Avito's force-update screen opener from launching update screens. Toggleable in Настройки Morphe. |
| **Hide professional sellers**<br>`com.avito.android:hide-professional-sellers` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Adds a maximum seller review count to Avito search filters and hides or dims offers from sellers above that limit. |
| **Morphe settings**<br>`com.avito.android:morphe-settings` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Adds a "Настройки Morphe" entry to Avito's settings that hosts the configuration for the other Morphe patches. |
| **Remove ads**<br>`com.avito.android:remove-ads` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Disables Avito ads by removing ad SDK entry points and short-circuiting commercial banner loading. |
| **UI tweaks**<br>`com.avito.android:ui-tweaks` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental; Android API ≥ 28<br>`234.0` (ARM64_V8A: 3556, ARMEABI_V7A: 3556, X86: 3556, X86_64: 3556) — experimental; Android API ≥ 28<br>`233.5` (ARM64_V8A: 3548, ARMEABI_V7A: 3548, X86: 3548, X86_64: 3548) — experimental; Android API ≥ 28<br>`233.1` (ARM64_V8A: 3541, ARMEABI_V7A: 3541, X86: 3541, X86_64: 3541) — experimental; Android API ≥ 28<br>`232.0` (ARM64_V8A: 3517, ARMEABI_V7A: 3517, X86: 3517, X86_64: 3517) — experimental; Android API ≥ 28<br>`231.5` (ARM64_V8A: 3502, ARMEABI_V7A: 3502, X86: 3502, X86_64: 3502) — experimental; Android API ≥ 28<br>`231.0` (ARM64_V8A: 3489, ARMEABI_V7A: 3489, X86: 3489, X86_64: 3489) — experimental; Android API ≥ 28<br>`230.5` (ARM64_V8A: 3476, ARMEABI_V7A: 3476, X86: 3476, X86_64: 3476) — experimental; Android API ≥ 28<br>`230.0` (ARM64_V8A: 3472, ARMEABI_V7A: 3472, X86: 3472, X86_64: 3472) — experimental; Android API ≥ 28<br>`229.1` (ARM64_V8A: 3444, ARMEABI_V7A: 3444, X86: 3444, X86_64: 3444) — experimental; Android API ≥ 28 | Optional interface tweaks, each toggleable in Настройки Morphe: single-row home categories, hide the "Подписки" tab in Избранное, hide installments (Рассрочка) and the "Спросите у продавца" block on offers, expand descriptions by default (no "Читать далее"), hide reserved offers and offer recommendations, hide profile raffle, referral and Avito Pro promos, optionally hide profile sections (recommendations, tools, services, jobs), and hide the Avi assistant tab in the bottom navigation. |
| **Bypass RootBeer root detection**<br>`shared:bypass-rootbeer-root-detection` | Нет (opt-in) | `Версия не ограничена` | Stubs calls into the scottyab/rootbeer native root-checking library so it always reports a clean (non-rooted) result. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental<br>`238.5` (ARM64_V8A: 3653, ARMEABI_V7A: 3653, X86: 3653, X86_64: 3653) — experimental; Android API ≥ 28 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `234.5` (ARM64_V8A: 3561, ARMEABI_V7A: 3561, X86: 3561, X86_64: 3561) — experimental<br>`238.5` (ARM64_V8A: 3653, ARMEABI_V7A: 3653, X86: 3653, X86_64: 3653) — experimental; Android API ≥ 28 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Beeline — ru.beeline.services (4)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `5.48.5` (ARM64_V8A: 4391, ARMEABI_V7A: 4391, X86: 4391, X86_64: 4391) — experimental<br>`5.52.5` (ARM64_V8A: 4419, ARMEABI_V7A: 4419, X86: 4419, X86_64: 4419) — experimental; Android API ≥ 26 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `5.48.5` (ARM64_V8A: 4391, ARMEABI_V7A: 4391, X86: 4391, X86_64: 4391) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `5.48.5` (ARM64_V8A: 4391, ARMEABI_V7A: 4391, X86: 4391, X86_64: 4391) — experimental<br>`5.52.5` (ARM64_V8A: 4419, ARMEABI_V7A: 4419, X86: 4419, X86_64: 4419) — experimental; Android API ≥ 26 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |
| **Mask app VPN interface checks**<br>`shared:mask-app-vpn-interface-checks` | Нет (opt-in) | `5.52.5` (ARM64_V8A: 4419, ARMEABI_V7A: 4419, X86: 4419, X86_64: 4419) — experimental; Android API ≥ 26 | Masks fingerprinted tunnel-name comparison results in T-Bank 8.7.1, Beeline 5.52.5 and Zvuk 4.121.0rs. Preserves interface enumeration, getters, exceptions and unrelated multiplexer branches. Fails on changed bytecode; experimental until device testing. |

</details>

<details>
<summary>Gosuslugi — ru.rostel (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `27.1.0.9876-rustore` (ARM64_V8A: 9876, ARMEABI_V7A: 9876, X86: 9876, X86_64: 9876) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `27.1.0.9876-rustore` (ARM64_V8A: 9876, ARMEABI_V7A: 9876, X86: 9876, X86_64: 9876) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `27.1.0.9876-rustore` (ARM64_V8A: 9876, ARMEABI_V7A: 9876, X86: 9876, X86_64: 9876) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>MAX — ru.oneme.app (6)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Bypass VPN check**<br>`ru.oneme.app:bypass-vpn-check` | Нет (opt-in) | `26.35.0` — experimental<br>`26.34.0` — experimental<br>`26.10.1` — experimental<br>`26.11.3` — experimental | Reduces MAX's external IP-checker fallback list to a single, blockable endpoint. |
| **Disable background telemetry workers**<br>`ru.oneme.app:disable-background-telemetry-workers` | Нет (opt-in) | `26.35.0` — experimental<br>`26.34.0` — experimental<br>`26.10.1` — experimental<br>`26.11.3` — experimental | Stops MAX's SampleUploadWorker (diagnostic uploads to apptracer.ru) and DailyAnalyticsWorker (daily permission-status telemetry) from doing any work. |
| **Disable MAX advertising ID**<br>`ru.oneme.app:disable-max-advertising-id` | Нет (opt-in) | `26.35.0` — experimental<br>`26.34.0` — experimental<br>`26.10.1` — experimental<br>`26.11.3` — experimental | Removes the advertising ID permission so ad and analytics SDKs cannot read the device's real advertising identifier. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `26.35.0` (ARM64_V8A: 6861, ARMEABI_V7A: 6861, X86: 6861, X86_64: 6861) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `26.35.0` (ARM64_V8A: 6861, ARMEABI_V7A: 6861, X86: 6861, X86_64: 6861) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `26.35.0` (ARM64_V8A: 6861, ARMEABI_V7A: 6861, X86: 6861, X86_64: 6861) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>MegaFon — ru.megafon.mlk (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `4.69.0` (ARM64_V8A: 42400548, ARMEABI_V7A: 42400548, X86: 42400548, X86_64: 42400548) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `4.69.0` (ARM64_V8A: 42400548, ARMEABI_V7A: 42400548, X86: 42400548, X86_64: 42400548) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `4.69.0` (ARM64_V8A: 42400548, ARMEABI_V7A: 42400548, X86: 42400548, X86_64: 42400548) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Mir Pay — ru.nspk.mirpay (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `1.64.5.350` (ARM64_V8A: 405, ARMEABI_V7A: 405, X86: 405, X86_64: 405) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `1.64.5.350` (ARM64_V8A: 405, ARMEABI_V7A: 405, X86: 405, X86_64: 405) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `1.64.5.350` (ARM64_V8A: 405, ARMEABI_V7A: 405, X86: 405, X86_64: 405) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>MTS — ru.mts.mymts (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `6.77` (ARM64_V8A: 150770030, ARMEABI_V7A: 150770030, X86: 150770030, X86_64: 150770030) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `6.77` (ARM64_V8A: 150770030, ARMEABI_V7A: 150770030, X86: 150770030, X86_64: 150770030) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `6.77` (ARM64_V8A: 150770030, ARMEABI_V7A: 150770030, X86: 150770030, X86_64: 150770030) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Ozon — ru.ozon.app.android (13)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable checkout tips**<br>`ru.ozon.app.android:disable-checkout-tips` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Removes courier tips UI and prevents tip IDs or tip API calls from being submitted. |
| **Disable lottery and in-app pushes**<br>`ru.ozon.app.android:disable-lottery-and-in-app-pushes` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Disables lottery onboarding and the in-app push SDK used for reward popups. |
| **Disable telemetry**<br>`ru.ozon.app.android:disable-telemetry` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Disables Ozon analytics, attribution, crash reporting, and telemetry uploads. |
| **Disable tip notifications**<br>`ru.ozon.app.android:disable-tip-notifications` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Suppresses Ozon push notifications asking the user to leave a pickup-point tip. |
| **Hide account lottery and review feed**<br>`ru.ozon.app.android:hide-account-lottery-and-review-feed` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Removes the lottery entry banner and review feed shortcut from the account screen. |
| **Hide Ozon Bank ad banner**<br>`ru.ozon.app.android:hide-ozon-bank-ad-banner` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Removes the advertising banner carousel from the Ozon Bank screen. |
| **Hide seller rating prompt**<br>`ru.ozon.app.android:hide-seller-rating-prompt` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Removes the post-purchase seller rating prompt. |
| **Remove Ozon ads**<br>`ru.ozon.app.android:remove-ozon-ads` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Removes Ozon ad widgets, checkout promotions, floating promotions, banner carousels, and PDP promo blocks. |
| **Show final prices only**<br>`ru.ozon.app.android:show-final-prices-only` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental; Android API ≥ 26<br>`19.37.0` (ARM64_V8A: 2720, ARMEABI_V7A: 2720, X86: 2720, X86_64: 2720) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 2706, ARMEABI_V7A: 2706, X86: 2706, X86_64: 2706) — experimental; Android API ≥ 26 | Hides crossed-out prices, discount percentages, and redundant price rows in the cart total. |
| **Bypass RootBeer root detection**<br>`shared:bypass-rootbeer-root-detection` | Нет (opt-in) | `Версия не ограничена` | Stubs calls into the scottyab/rootbeer native root-checking library so it always reports a clean (non-rooted) result. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `19.38.0` (ARM64_V8A: 2721, ARMEABI_V7A: 2721, X86: 2721, X86_64: 2721) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Ozon Bank — ru.ozon.fintech.finance (8)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable Ozon Bank advertising ID**<br>`ru.ozon.fintech.finance:disable-ozon-bank-advertising-id` | Нет (opt-in) | `19.37.0` (ARM64_V8A: 16030352, ARMEABI_V7A: 16030352, X86: 16030352, X86_64: 16030352) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 16030335, ARMEABI_V7A: 16030335, X86: 16030335, X86_64: 16030335) — experimental; Android API ≥ 26 | Removes the advertising ID permission so AdMob and other ad SDKs cannot read the device's real advertising identifier. |
| **Disable Ozon Bank VPN warning**<br>`ru.ozon.fintech.finance:disable-ozon-bank-vpn-warning` | Нет (opt-in) | `19.37.0` (ARM64_V8A: 16030352, ARMEABI_V7A: 16030352, X86: 16030352, X86_64: 16030352) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 16030335, ARMEABI_V7A: 16030335, X86: 16030335, X86_64: 16030335) — experimental; Android API ≥ 26 | Removes the warning shown when Ozon Bank detects an active VPN connection. |
| **Hide Ozon Bank benefit sections**<br>`ru.ozon.fintech.finance:hide-ozon-bank-benefit-sections` | Нет (opt-in) | `19.37.0` (ARM64_V8A: 16030352, ARMEABI_V7A: 16030352, X86: 16030352, X86_64: 16030352) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 16030335, ARMEABI_V7A: 16030335, X86: 16030335, X86_64: 16030335) — experimental; Android API ≥ 26 | Adds options to hide selected non-advertising sections from the Benefit page. |
| **Hide Ozon Bank promotions**<br>`ru.ozon.fintech.finance:hide-ozon-bank-promotions` | Нет (opt-in) | `19.37.0` (ARM64_V8A: 16030352, ARMEABI_V7A: 16030352, X86: 16030352, X86_64: 16030352) — experimental; Android API ≥ 26<br>`19.31.0` (ARM64_V8A: 16030335, ARMEABI_V7A: 16030335, X86: 16030335, X86_64: 16030335) — experimental; Android API ≥ 26 | Uses the classic home design and removes promotional cards, sections, shortcuts, and the startup installment offer from Ozon Bank pages. |
| **Bypass RootBeer root detection**<br>`shared:bypass-rootbeer-root-detection` | Нет (opt-in) | `Версия не ограничена` | Stubs calls into the scottyab/rootbeer native root-checking library so it always reports a clean (non-rooted) result. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `19.37.0` (ARM64_V8A: 16030352, ARMEABI_V7A: 16030352, X86: 16030352, X86_64: 16030352) — experimental<br>`19.31.0` (ARM64_V8A: 16030335, ARMEABI_V7A: 16030335, X86: 16030335, X86_64: 16030335) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `19.37.0` (ARM64_V8A: 16030352, ARMEABI_V7A: 16030352, X86: 16030352, X86_64: 16030352) — experimental<br>`19.31.0` (ARM64_V8A: 16030335, ARMEABI_V7A: 16030335, X86: 16030335, X86_64: 16030335) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `19.37.0` (ARM64_V8A: 16030352, ARMEABI_V7A: 16030352, X86: 16030352, X86_64: 16030352) — experimental<br>`19.31.0` (ARM64_V8A: 16030335, ARMEABI_V7A: 16030335, X86: 16030335, X86_64: 16030335) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Perekrestok — ru.perekrestok.app (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `3.99.0` (ARM64_V8A: 4128, ARMEABI_V7A: 4128, X86: 4128, X86_64: 4128) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `3.99.0` (ARM64_V8A: 4128, ARMEABI_V7A: 4128, X86: 4128, X86_64: 4128) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `3.99.0` (ARM64_V8A: 4128, ARMEABI_V7A: 4128, X86: 4128, X86_64: 4128) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>RuStore — ru.vk.store (16)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable ads**<br>`ru.vk.store:disable-ads` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Removes advertisements and search recommendations, clears advertising identifiers, keeps advertising consent disabled, and removes the unsolicited VK ID prompt, with options for additional interface cleanup. |
| **Disable analytics**<br>`ru.vk.store:disable-analytics` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Disables analytics and tracking in RuStore. |
| **Disable background hooks**<br>`ru.vk.store:disable-background-hooks` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Disables RuStore network-state monitoring, built-in VPN sessions, and startup hooks. |
| **Disable background scan**<br>`ru.vk.store:disable-background-scan` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Disables the periodic Kaspersky background device scan. |
| **Disable gaming profile**<br>`ru.vk.store:disable-gaming-profile` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Removes the Game Profile and usage statistics access, hides both gaming cards, and blocks navigation to the profile. |
| **Disable invasive permissions**<br>`ru.vk.store:disable-invasive-permissions` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Removes privileged, phone, SMS, location, storage, billing, USB, and vendor access. |
| **Disable Mine redesign**<br>`ru.vk.store:disable-mine-redesign` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Reverts the Mine screen to the classic layout, disabling the redesigned V2/V3 interface. |
| **Disable push services**<br>`ru.vk.store:disable-push-services` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Disables RuStore and VK remote push services and background tasks. |
| **Exclude Google Play apps from updates**<br>`ru.vk.store:exclude-google-play-apps-from-updates` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Excludes Google Play installs from RuStore update checks while keeping RuStore and sideloaded apps. |
| **Replace RuStore SDK device identifier**<br>`ru.vk.store:replace-rustore-sdk-device-identifier` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.109.1.0` — experimental | Replaces the RuStore SDK device identifier sent with payment and session requests with the zero UUID. |
| **Replace VK SDK device identifier**<br>`ru.vk.store:replace-vk-sdk-device-identifier` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.109.1.0` — experimental | Replaces the VK SDK device fingerprint sent by VK ID and VK Pay request paths with the zero UUID. |
| **Restore secure-session compatibility**<br>`ru.vk.store:restore-secure-session-compatibility` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Preserves RuStore secure-session requests when the APK is re-signed. |
| **Skip update authentication**<br>`ru.vk.store:skip-update-authentication` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Skips the VK ID authorization suggestion shown during app installs and updates. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `1.111.0.3` (ARM64_V8A: 1111003, ARMEABI_V7A: 1111003, X86: 1111003, X86_64: 1111003) — experimental<br>`1.108.0.2` (ARM64_V8A: 1108002, ARMEABI_V7A: 1108002, X86: 1108002, X86_64: 1108002) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>RuTube — ru.rutube.app (10)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Custom branding icon**<br>`ru.rutube.app:custom-branding-icon` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Adds a badge to the launcher icon so the patched app is distinguishable from an unpatched install. |
| **Disable ads**<br>`ru.rutube.app:disable-ads` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Prevents the ad SDK from starting, which stops banner ads and pre-roll video ads. |
| **Disable RuTube advertising ID**<br>`ru.rutube.app:disable-rutube-advertising-id` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Removes the advertising ID permission so ad SDKs cannot read the device's real advertising identifier. |
| **Disable Segment analytics**<br>`ru.rutube.app:disable-segment-analytics` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Disables Segment (segment.com) event tracking by no-opping its event-processing entry point. |
| **Enable background playback**<br>`ru.rutube.app:enable-background-playback` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Allows playback to continue when the app is not in the foreground, which is otherwise only available with a paid subscription. |
| **Lift download restrictions**<br>`ru.rutube.app:lift-download-restrictions` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Allows downloading videos the app otherwise refuses, either because the uploader disabled downloads or because the video is longer than six hours. |
| **Unlock subscription features**<br>`ru.rutube.app:unlock-subscription-features` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Reports the account as subscribed to the app itself, which enables features gated behind a paid subscription such as background playback. Anything the server enforces is unaffected. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `31.17.2-rustore` — experimental<br>`31.14.2-rustore` — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Sberbank — ru.sberbankmobile (4)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable Sberbank advertising ID**<br>`ru.sberbankmobile:disable-sberbank-advertising-id` | Нет (opt-in) | `17.13.0` (ARM64_V8A: 2026062316, ARMEABI_V7A: 2026062316, X86: 2026062316, X86_64: 2026062316) — experimental | Removes the advertising ID permission so ad and analytics SDKs cannot read the device's real advertising identifier. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `17.13.0` (ARM64_V8A: 2026062316, ARMEABI_V7A: 2026062316, X86: 2026062316, X86_64: 2026062316) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `17.13.0` (ARM64_V8A: 2026062316, ARMEABI_V7A: 2026062316, X86: 2026062316, X86_64: 2026062316) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `17.13.0` (ARM64_V8A: 2026062316, ARMEABI_V7A: 2026062316, X86: 2026062316, X86_64: 2026062316) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>T-Bank — com.idamob.tinkoff.android (9)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Bypass anti-tamper**<br>`com.idamob.tinkoff.android:bypass-anti-tamper` | Нет (opt-in) | `8.4.2` (ARM64_V8A: 13282, ARMEABI_V7A: 13282, X86: 13282, X86_64: 13282) — experimental; Android API ≥ 28<br>`8.3.0` (ARM64_V8A: 13196, ARMEABI_V7A: 13196, X86: 13196, X86_64: 13196) — experimental; Android API ≥ 28<br>`8.2.3` (ARM64_V8A: 13126, ARMEABI_V7A: 13126, X86: 13126, X86_64: 13126) — experimental; Android API ≥ 28<br>`8.2.1` (ARM64_V8A: 13085, ARMEABI_V7A: 13085, X86: 13085, X86_64: 13085) — experimental; Android API ≥ 28<br>`8.1.0` (ARM64_V8A: 12998, ARMEABI_V7A: 12998, X86: 12998, X86_64: 12998) — experimental; Android API ≥ 28<br>`8.0.0` (ARM64_V8A: 12925, ARMEABI_V7A: 12925, X86: 12925, X86_64: 12925) — experimental; Android API ≥ 28<br>`7.40.1` (ARM64_V8A: 12861, ARMEABI_V7A: 12861, X86: 12861, X86_64: 12861) — experimental; Android API ≥ 28<br>`7.39.0` (ARM64_V8A: 12782, ARMEABI_V7A: 12782, X86: 12782, X86_64: 12782) — experimental; Android API ≥ 28 | Stubs TBank's native RASP executor calls and neutralizes tamper flag reporting. |
| **Bypass STCrypt CKey root detection**<br>`com.idamob.tinkoff.android:bypass-stcrypt-ckey-root-detection` | Нет (opt-in) | `Версия не ограничена` | Disables the STCrypt/CKey SDK's aggregate root-detection check so it always reports a clean (non-rooted) result. |
| **Disable telemetry worker**<br>`com.idamob.tinkoff.android:disable-telemetry-worker` | Нет (opt-in) | `8.4.2` (ARM64_V8A: 13282, ARMEABI_V7A: 13282, X86: 13282, X86_64: 13282) — experimental; Android API ≥ 28<br>`8.3.0` (ARM64_V8A: 13196, ARMEABI_V7A: 13196, X86: 13196, X86_64: 13196) — experimental; Android API ≥ 28<br>`8.2.3` (ARM64_V8A: 13126, ARMEABI_V7A: 13126, X86: 13126, X86_64: 13126) — experimental; Android API ≥ 28<br>`8.2.1` (ARM64_V8A: 13085, ARMEABI_V7A: 13085, X86: 13085, X86_64: 13085) — experimental; Android API ≥ 28<br>`8.1.0` (ARM64_V8A: 12998, ARMEABI_V7A: 12998, X86: 12998, X86_64: 12998) — experimental; Android API ≥ 28<br>`8.0.0` (ARM64_V8A: 12925, ARMEABI_V7A: 12925, X86: 12925, X86_64: 12925) — experimental; Android API ≥ 28<br>`7.40.1` (ARM64_V8A: 12861, ARMEABI_V7A: 12861, X86: 12861, X86_64: 12861) — experimental; Android API ≥ 28<br>`7.39.0` (ARM64_V8A: 12782, ARMEABI_V7A: 12782, X86: 12782, X86_64: 12782) — experimental; Android API ≥ 28 | Stops T-Bank's BaseTelemetryWorker-derived background jobs (disk-buffered OpenTelemetry upload) from doing any work. |
| **Remove TBank ads**<br>`com.idamob.tinkoff.android:remove-tbank-ads` | Нет (opt-in) | `8.4.2` (ARM64_V8A: 13282, ARMEABI_V7A: 13282, X86: 13282, X86_64: 13282) — experimental; Android API ≥ 28<br>`8.3.0` (ARM64_V8A: 13196, ARMEABI_V7A: 13196, X86: 13196, X86_64: 13196) — experimental; Android API ≥ 28<br>`8.2.3` (ARM64_V8A: 13126, ARMEABI_V7A: 13126, X86: 13126, X86_64: 13126) — experimental; Android API ≥ 28<br>`8.2.1` (ARM64_V8A: 13085, ARMEABI_V7A: 13085, X86: 13085, X86_64: 13085) — experimental; Android API ≥ 28<br>`8.1.0` (ARM64_V8A: 12998, ARMEABI_V7A: 12998, X86: 12998, X86_64: 12998) — experimental; Android API ≥ 28<br>`8.0.0` (ARM64_V8A: 12925, ARMEABI_V7A: 12925, X86: 12925, X86_64: 12925) — experimental; Android API ≥ 28<br>`7.40.1` (ARM64_V8A: 12861, ARMEABI_V7A: 12861, X86: 12861, X86_64: 12861) — experimental; Android API ≥ 28<br>`7.39.0` (ARM64_V8A: 12782, ARMEABI_V7A: 12782, X86: 12782, X86_64: 12782) — experimental; Android API ≥ 28 | Removes TBank stories and promotional surfaces. |
| **Bypass RootBeer root detection**<br>`shared:bypass-rootbeer-root-detection` | Нет (opt-in) | `Версия не ограничена` | Stubs calls into the scottyab/rootbeer native root-checking library so it always reports a clean (non-rooted) result. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `8.4.2` (ARM64_V8A: 13282, ARMEABI_V7A: 13282, X86: 13282, X86_64: 13282) — experimental<br>`8.7.1` (ARM64_V8A: 13463, ARMEABI_V7A: 13463, X86: 13463, X86_64: 13463) — experimental; Android API ≥ 29 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `8.4.2` (ARM64_V8A: 13282, ARMEABI_V7A: 13282, X86: 13282, X86_64: 13282) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `8.4.2` (ARM64_V8A: 13282, ARMEABI_V7A: 13282, X86: 13282, X86_64: 13282) — experimental<br>`8.7.1` (ARM64_V8A: 13463, ARMEABI_V7A: 13463, X86: 13463, X86_64: 13463) — experimental; Android API ≥ 29 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |
| **Mask app VPN interface checks**<br>`shared:mask-app-vpn-interface-checks` | Нет (opt-in) | `8.7.1` (ARM64_V8A: 13463, ARMEABI_V7A: 13463, X86: 13463, X86_64: 13463) — experimental; Android API ≥ 29 | Masks fingerprinted tunnel-name comparison results in T-Bank 8.7.1, Beeline 5.52.5 and Zvuk 4.121.0rs. Preserves interface enumeration, getters, exceptions and unrelated multiplexer branches. Fails on changed bytecode; experimental until device testing. |

</details>

<details>
<summary>VK Video — com.vk.vkvideo (21)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Block deep midroll ads**<br>`com.vk.vkvideo:block-deep-midroll-ads` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Disables the dedicated request_midroll runnable, midpoint configuration, and direct named midroll starts. |
| **Block midroll ads**<br>`com.vk.vkvideo:block-midroll-ads` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Stops the runtime MIDROLL branch before VideoAutoPlay pauses or switches the main video player to the instream ad engine. |
| **Bypass native signature check**<br>`com.vk.vkvideo:bypass-native-signature-check` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental<br>`2.0` (ARM64_V8A: 57450, ARMEABI_V7A: 57450, X86: 57450, X86_64: 57450) — experimental; Android API ≥ 28 | Patches the recognized arm64 libvkcore.so signature check in a complete VK Video APK. Experimental; startup must be verified on a device. |
| **Disable ad-free subscription promo**<br>`com.vk.vkvideo:disable-ad-free-subscription-promo` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Disables VK's VIDEO_AD_FREE_SUBSCRIPTION feature gate so profile promo items are never created. |
| **Disable ad pixel tracking**<br>`com.vk.vkvideo:disable-ad-pixel-tracking` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Stops PixelStatsTrackerImpl from sending individual and batch ad pixels. |
| **Disable in-app update**<br>`com.vk.vkvideo:disable-in-app-update` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Disables the VK Video in-app update check and update prompt. |
| **Disable OpenTelemetry APM**<br>`com.vk.vkvideo:disable-opentelemetry-apm` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Disables the ru.ok.tracer/OpenTelemetry pipeline (OkHttp request interception, CPU/network tech-stats, span/metric/log upload) by forcing its tracing-enabled gate off. |
| **Disable video ad repository**<br>`com.vk.vkvideo:disable-video-ad-repository` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Replaces the real video advertising repository with VK's built-in no-op STUB. |
| **Disable VK Video advertising ID**<br>`com.vk.vkvideo:disable-vk-video-advertising-id` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Removes the advertising ID permission so ad SDKs cannot read the device's real advertising identifier. |
| **Disable VK Video MyTarget SDK**<br>`com.vk.vkvideo:disable-vk-video-mytarget-sdk` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Disables MyTarget's auto-init content provider and ad activity so the SDK never starts. |
| **Filter clip feed ads**<br>`com.vk.vkvideo:filter-clip-feed-ads` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Removes server-provided StaticAd, MarketAd, FloatingAd, and MyTarget ad items before the VK Clips feed mapper can render them. |
| **Filter Clips SDK ads**<br>`com.vk.vkvideo:filter-clips-sdk-ads` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Drops client-side Clips SDK ad videos plus StaticAds/MarketAds before they enter the rendered feed. |
| **Fix install conflict with stock VK**<br>`com.vk.vkvideo:fix-install-conflict-with-stock-vk` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Allows the re-signed VK Video build to coexist with the official VK app. |
| **Hide ad XML surfaces**<br>`com.vk.vkvideo:hide-ad-xml-surfaces` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Collapses known catalog, video-banner, and player ad layouts while preserving their XML structure. |
| **Hide home showcase ads**<br>`com.vk.vkvideo:hide-home-showcase-ads` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Replaces the native MyTarget showcase ad card on the home catalog with VK's EmptyVh. |
| **Hide promoted banner content**<br>`com.vk.vkvideo:hide-promoted-banner-content` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Forces VideoDiscoverAdsDto.canShowAdBanner to false. |
| **Remove clip ads**<br>`com.vk.vkvideo:remove-clip-ads` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Disables VK Clips ad feature gates, ad configs, and SDK ad feature parameters. |
| **Remove video ads**<br>`com.vk.vkvideo:remove-video-ads` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Disables player ad feature gates and strips server-provided instream/mobile/sport/banner ad payloads. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental<br>`2.0` (ARM64_V8A: 57450, ARMEABI_V7A: 57450, X86: 57450, X86_64: 57450) — experimental; Android API ≥ 28 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `1.165` — experimental<br>`1.163` — experimental<br>`2.0` (ARM64_V8A: 57450, ARMEABI_V7A: 57450, X86: 57450, X86_64: 57450) — experimental; Android API ≥ 28 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>VTB Online — ru.vtb24.mobilebanking.android (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `20.18.1.3` (ARM64_V8A: 2090141585, ARMEABI_V7A: 2090141585, X86: 2090141585, X86_64: 2090141585) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `20.18.1.3` (ARM64_V8A: 2090141585, ARMEABI_V7A: 2090141585, X86: 2090141585, X86_64: 2090141585) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `20.18.1.3` (ARM64_V8A: 2090141585, ARMEABI_V7A: 2090141585, X86: 2090141585, X86_64: 2090141585) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Whoosh — com.punicapp.whoosh (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `4.0.0` (ARM64_V8A: 418060, ARMEABI_V7A: 418060, X86: 418060, X86_64: 418060) — experimental<br>`4.3.0` (ARM64_V8A: 428360, ARMEABI_V7A: 428360, X86: 428360, X86_64: 428360) — experimental; Android API ≥ 26 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `4.0.0` (ARM64_V8A: 418060, ARMEABI_V7A: 418060, X86: 418060, X86_64: 418060) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `4.0.0` (ARM64_V8A: 418060, ARMEABI_V7A: 418060, X86: 418060, X86_64: 418060) — experimental<br>`4.3.0` (ARM64_V8A: 428360, ARMEABI_V7A: 428360, X86: 428360, X86_64: 428360) — experimental; Android API ≥ 26 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Wildberries — com.wildberries.ru (4)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Remove Wildberries ads**<br>`com.wildberries.ru:remove-wildberries-ads` | Нет (opt-in) | `7.8.3002-rustore` (ARM64_V8A: 61085, ARMEABI_V7A: 61085, X86: 61085, X86_64: 61085) — experimental; Android API ≥ 26<br>`7.8.3002` (ARM64_V8A: 10061085, ARMEABI_V7A: 10061085, X86: 10061085, X86_64: 10061085) — experimental; Android API ≥ 26<br>`7.8.2002-rustore` (ARM64_V8A: 61082, ARMEABI_V7A: 61082, X86: 61082, X86_64: 61082) — experimental; Android API ≥ 26<br>`7.8.2002` (ARM64_V8A: 10061082, ARMEABI_V7A: 10061082, X86: 10061082, X86_64: 10061082) — experimental; Android API ≥ 26<br>`7.8.1002-rustore` (ARM64_V8A: 61079, ARMEABI_V7A: 61079, X86: 61079, X86_64: 61079) — experimental; Android API ≥ 26<br>`7.8.1002` (ARM64_V8A: 10061079, ARMEABI_V7A: 10061079, X86: 10061079, X86_64: 10061079) — experimental; Android API ≥ 26<br>`7.8.0002-rustore` (ARM64_V8A: 61076, ARMEABI_V7A: 61076, X86: 61076, X86_64: 61076) — experimental; Android API ≥ 26<br>`7.8.0002` (ARM64_V8A: 10061076, ARMEABI_V7A: 10061076, X86: 10061076, X86_64: 10061076) — experimental; Android API ≥ 26<br>`7.7.9003-rustore` (ARM64_V8A: 61073, ARMEABI_V7A: 61073, X86: 61073, X86_64: 61073) — experimental; Android API ≥ 26<br>`7.7.9003` (ARM64_V8A: 10061073, ARMEABI_V7A: 10061073, X86: 10061073, X86_64: 10061073) — experimental; Android API ≥ 26<br>`7.7.8001-rustore` (ARM64_V8A: 61069, ARMEABI_V7A: 61069, X86: 61069, X86_64: 61069) — experimental; Android API ≥ 26<br>`7.7.8001` (ARM64_V8A: 10061069, ARMEABI_V7A: 10061069, X86: 10061069, X86_64: 10061069) — experimental; Android API ≥ 26<br>`7.7.7001-rustore` (ARM64_V8A: 61066, ARMEABI_V7A: 61066, X86: 61066, X86_64: 61066) — experimental; Android API ≥ 26<br>`7.7.7001` (ARM64_V8A: 10061066, ARMEABI_V7A: 10061066, X86: 10061066, X86_64: 10061066) — experimental; Android API ≥ 26<br>`7.7.6003-rustore` (ARM64_V8A: 61064, ARMEABI_V7A: 61064, X86: 61064, X86_64: 61064) — experimental; Android API ≥ 26<br>`7.7.6003` (ARM64_V8A: 10061064, ARMEABI_V7A: 10061064, X86: 10061064, X86_64: 10061064) — experimental; Android API ≥ 26<br>`7.7.5003-rustore` (ARM64_V8A: 61060, ARMEABI_V7A: 61060, X86: 61060, X86_64: 61060) — experimental; Android API ≥ 26<br>`7.7.5003` (ARM64_V8A: 10061060, ARMEABI_V7A: 10061060, X86: 10061060, X86_64: 10061060) — experimental; Android API ≥ 26<br>`7.7.4003-rustore` (ARM64_V8A: 61056, ARMEABI_V7A: 61056, X86: 61056, X86_64: 61056) — experimental; Android API ≥ 26<br>`7.7.4003` (ARM64_V8A: 10061056, ARMEABI_V7A: 10061056, X86: 10061056, X86_64: 10061056) — experimental; Android API ≥ 26<br>`7.7.3001-rustore` (ARM64_V8A: 61052, ARMEABI_V7A: 61052, X86: 61052, X86_64: 61052) — experimental; Android API ≥ 26<br>`7.7.3001` (ARM64_V8A: 10061052, ARMEABI_V7A: 10061052, X86: 10061052, X86_64: 10061052) — experimental; Android API ≥ 26<br>`7.7.2001-rustore` (ARM64_V8A: 61050, ARMEABI_V7A: 61050, X86: 61050, X86_64: 61050) — experimental; Android API ≥ 26<br>`7.7.2001` (ARM64_V8A: 10061050, ARMEABI_V7A: 10061050, X86: 10061050, X86_64: 10061050) — experimental; Android API ≥ 26 | Removes Wildberries home banners, grid banners, profile banners, promo headers, product recommendations, and lottery popups. |
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `7.8.3002-rustore` (ARM64_V8A: 61085, ARMEABI_V7A: 61085, X86: 61085, X86_64: 61085) — experimental<br>`7.9.1000-rustore` (ARM64_V8A: 61101, ARMEABI_V7A: 61101, X86: 61101, X86_64: 61101) — experimental; Android API ≥ 26 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `7.8.3002-rustore` (ARM64_V8A: 61085, ARMEABI_V7A: 61085, X86: 61085, X86_64: 61085) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `7.8.3002-rustore` (ARM64_V8A: 61085, ARMEABI_V7A: 61085, X86: 61085, X86_64: 61085) — experimental<br>`7.9.1000-rustore` (ARM64_V8A: 61101, ARMEABI_V7A: 61101, X86: 61101, X86_64: 61101) — experimental; Android API ≥ 26 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Yandex Go — ru.yandex.taxi (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `5.98.0` (ARM64_V8A: 30128554, ARMEABI_V7A: 30128554, X86: 30128554, X86_64: 30128554) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `5.98.0` (ARM64_V8A: 30128554, ARMEABI_V7A: 30128554, X86: 30128554, X86_64: 30128554) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `5.98.0` (ARM64_V8A: 30128554, ARMEABI_V7A: 30128554, X86: 30128554, X86_64: 30128554) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Yandex Mail — ru.yandex.mail (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `9.30.1` (ARM64_V8A: 125935, ARMEABI_V7A: 125935, X86: 125935, X86_64: 125935) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `9.30.1` (ARM64_V8A: 125935, ARMEABI_V7A: 125935, X86: 125935, X86_64: 125935) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `9.30.1` (ARM64_V8A: 125935, ARMEABI_V7A: 125935, X86: 125935, X86_64: 125935) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Yandex Maps — ru.yandex.yandexmaps (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `31.1.3` (ARM64_V8A: 739706910, ARMEABI_V7A: 739706910, X86: 739706910, X86_64: 739706910) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `31.1.3` (ARM64_V8A: 739706910, ARMEABI_V7A: 739706910, X86: 739706910, X86_64: 739706910) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `31.1.3` (ARM64_V8A: 739706910, ARMEABI_V7A: 739706910, X86: 739706910, X86_64: 739706910) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Yandex Music — ru.yandex.music (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `2026.09.5 #167.1rur` (ARM64_V8A: 24026502, ARMEABI_V7A: 24026502, X86: 24026502, X86_64: 24026502) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `2026.09.5 #167.1rur` (ARM64_V8A: 24026502, ARMEABI_V7A: 24026502, X86: 24026502, X86_64: 24026502) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `2026.09.5 #167.1rur` (ARM64_V8A: 24026502, ARMEABI_V7A: 24026502, X86: 24026502, X86_64: 24026502) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Yandex Pay — com.yandex.bank (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `0.243.0` (ARM64_V8A: 11920, ARMEABI_V7A: 11920, X86: 11920, X86_64: 11920) — experimental<br>`0.248.2` (ARM64_V8A: 12255, ARMEABI_V7A: 12255, X86: 12255, X86_64: 12255) — experimental; Android API ≥ 26 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `0.243.0` (ARM64_V8A: 11920, ARMEABI_V7A: 11920, X86: 11920, X86_64: 11920) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `0.243.0` (ARM64_V8A: 11920, ARMEABI_V7A: 11920, X86: 11920, X86_64: 11920) — experimental<br>`0.248.2` (ARM64_V8A: 12255, ARMEABI_V7A: 12255, X86: 12255, X86_64: 12255) — experimental; Android API ≥ 26 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Yandex Rasp — ru.yandex.rasp (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `3.73.0` (ARM64_V8A: 35000063, ARMEABI_V7A: 35000063, X86: 35000063, X86_64: 35000063) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `3.73.0` (ARM64_V8A: 35000063, ARMEABI_V7A: 35000063, X86: 35000063, X86_64: 35000063) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `3.73.0` (ARM64_V8A: 35000063, ARMEABI_V7A: 35000063, X86: 35000063, X86_64: 35000063) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Yandex Weather — ru.yandex.weatherplugin (3)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `26.10.10` (ARM64_V8A: 260100010, ARMEABI_V7A: 260100010, X86: 260100010, X86_64: 260100010) — experimental | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `26.10.10` (ARM64_V8A: 260100010, ARMEABI_V7A: 260100010, X86: 260100010, X86_64: 260100010) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `26.10.10` (ARM64_V8A: 260100010, ARMEABI_V7A: 260100010, X86: 260100010, X86_64: 260100010) — experimental | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |

</details>

<details>
<summary>Zvuk — com.zvooq.openplay (4)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable analytics libraries**<br>`shared:disable-analytics-libraries` | Нет (opt-in) | `4.117.0rs` (ARM64_V8A: 511700129, ARMEABI_V7A: 511700129, X86: 511700129, X86_64: 511700129) — experimental<br>`4.121.0rs` (ARM64_V8A: 512100181, ARMEABI_V7A: 512100181, X86: 512100181, X86_64: 512100181) — experimental; Android API ≥ 28 | Disables analytics event submission while preserving AppMetrica initialization and callback APIs. Experimental; app behaviour requires device verification. |
| **Disable analytics manifest components**<br>`shared:disable-analytics-manifest-components` | Нет (opt-in) | `4.117.0rs` (ARM64_V8A: 511700129, ARMEABI_V7A: 511700129, X86: 511700129, X86_64: 511700129) — experimental | Optional removal of tracking entry points. Preserves AppMetrica lifecycle components needed by SDK initialization. |
| **Disable AppsFlyer**<br>`shared:disable-appsflyer` | Нет (opt-in) | `4.117.0rs` (ARM64_V8A: 511700129, ARMEABI_V7A: 511700129, X86: 511700129, X86_64: 511700129) — experimental<br>`4.121.0rs` (ARM64_V8A: 512100181, ARMEABI_V7A: 512100181, X86: 512100181, X86_64: 512100181) — experimental; Android API ≥ 28 | Disables AppsFlyer attribution/tracking: no-ops its SDK implementation's start() choke point (the actual activation entry point, called directly from app code — not manifest-gated in the v6+ SDK) and disables its install-referrer manifest entries. |
| **Mask app VPN interface checks**<br>`shared:mask-app-vpn-interface-checks` | Нет (opt-in) | `4.121.0rs` (ARM64_V8A: 512100181, ARMEABI_V7A: 512100181, X86: 512100181, X86_64: 512100181) — experimental; Android API ≥ 28 | Masks fingerprinted tunnel-name comparison results in T-Bank 8.7.1, Beeline 5.52.5 and Zvuk 4.121.0rs. Preserves interface enumeration, getters, exceptions and unrelated multiplexer branches. Fails on changed bytecode; experimental until device testing. |

</details>

<details>
<summary>Universal — universal (16)</summary>

| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |
|---|---|---|---|
| **Disable Adjust**<br>`universal:disable-adjust` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Disables Adjust attribution manifest entry points. |
| **Disable Firebase telemetry**<br>`universal:disable-firebase-telemetry` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Disables Firebase telemetry collection flags and DataTransport sender entry points. |
| **Disable freeRASP**<br>`universal:disable-freerasp` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Disables the freeRASP mobile security SDK startup. |
| **Disable Google Analytics**<br>`universal:disable-google-analytics` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Disables legacy Google Analytics manifest entry points. |
| **Disable Kaspersky SDK**<br>`universal:disable-kaspersky-sdk` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Disables Sberbank's bundled Kaspersky KAV SDK (background antivirus scanning) manifest entry points. |
| **Disable RuStore metrics**<br>`universal:disable-rustore-metrics` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Disables RuStore metrics manifest entry points. |
| **Disable Sentry telemetry**<br>`universal:disable-sentry-telemetry` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Disables Sentry telemetry by turning off SDK auto-init and clearing the DSN. |
| **Spoof default proxy and DNS servers**<br>`universal:spoof-default-proxy-and-dns-servers` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Makes ConnectivityManager.getDefaultProxy() return null and LinkProperties.getDnsServers() return an empty list, closing two detection checks not covered by Spoof VPN status (the system-default proxy, and loopback/private DNS server comparison). |
| **Spoof emulator status**<br>`universal:spoof-emulator-status` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Spoofs Build and system-property emulator signals and proven QEMU file probes. Leaves process and package-query contracts intact. |
| **Spoof install source**<br>`universal:spoof-install-source` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Spoofs package installer checks to report Google Play as the install source. |
| **Spoof installed VPN apps list**<br>`universal:spoof-installed-vpn-apps-list` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Makes PackageManager queries for installed VpnService-implementing apps (the android.net.VpnService intent action) return an empty list, hiding which VPN client apps are installed without affecting any other PackageManager query. |
| **Spoof network interface MTU**<br>`universal:spoof-network-interface-mtu` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Forces NetworkInterface.getMtu() to report the standard Ethernet MTU (1500) instead of a reduced tunnel-typical value, when the call site shows a VPN-detection context. |
| **Spoof system proxy properties**<br>`universal:spoof-system-proxy-properties` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Makes System.getProperty("http.proxyHost") and the other JVM-level proxy property keys return null, as if no proxy/VPN-provided proxy were configured. |
| **Spoof USB debugging status**<br>`universal:spoof-usb-debugging-status` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Spoofs USB debugging and related developer settings through common Android APIs. |
| **Spoof VPN status**<br>`universal:spoof-vpn-status` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Masks TRANSPORT_VPN and NOT_VPN through typed runtime guards, plus proven legacy/type and tunnel-name comparisons. Preserves other transports, DNS, routes, interface enumeration and callbacks. Native, reflective and server-side detection is not covered. |
| **Spoof VPN telemetry field**<br>`universal:spoof-vpn-telemetry-field` | Нет (opt-in) | Без ограничений в декларации; фактическая применимость не подтверждена | Guards proven VPN-key Map.put calls: only Boolean payloads become false. Also masks two verified boolean HTTP VPN headers. Preserves schema objects and unrelated fields; does not claim coverage of every serializer, native sender or server-side decision. |

</details>
<!-- PATCHES_END -->

## Разработка

- [Сборка и проверки](docs/ru/build.md)
- [Область поддержки](docs/ru/apps.md)
- [Участие в проекте](CONTRIBUTING.md)

Лицензия: [GNU GPL v3.0](LICENSE). Основа: [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).
Проект независим от Morphe и разработчиков патчируемых приложений.
