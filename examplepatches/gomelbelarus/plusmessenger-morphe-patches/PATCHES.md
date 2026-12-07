# Patches

> Generated from `patches-list.json` — **v2.4.0** (`main`) · **15 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `experimental 13.4.3.0`

| Patch | Details |
|---|---|
| **01 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer): хэш подписи всегда сравнивается с пустой строкой, IsClone: True никогда не появляется. Выполняется самым первым. Автор: Айфона нет (4PDA). |
| **02 Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. Собственное удаление работает как обычно. Автор: EgorKon (4PDA). |
| **03 Anti-disappearing media** | Сохраняет секретные медиа (фото/видео с таймером) в устройстве после просмотра: callback уничтожения при закрытии проигрывателя пропускается для секретных сообщений. |
| **04 Anti-screenshot** | Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSystemUiVisibility) и прекращает отправку уведомлений об снимке автору сообщения. |
| **05 App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: AppName и ShortAppName из res/values/strings.xml. |
| **06 Bypass channel restrictions** | Отключает ограничения каналов и чатов: restriction_reason пусто, sensitive-поля всегда доступны, окно запрета открытия чата не показывается, проверка открытия всегда успешна. |
| **07 Bypass content restrictions** | Убирает ограничения запрета пересылки (no-forwards): предикаты isChatNoForwards, isUserNoForwards, MessageObject.v5/w и прямые чтения Message.noforwards фиксируются в false. |
| **08 Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA). |
| **09 Clean resources** | Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config (res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). Также меняет ссылку поддержки на t.me/DroidModded, подсказку цвета в редакторе темы на синий FF2196F3 и отключает домашнюю рекламу тем Plus. Автор: Айфона нет (4PDA). |
| **10 Compress graphics** | Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA). |
| **11 Remove VideoAds** | Комментирует вызовы VideoAds.load() и VideoAds.show() — видео-реклама не загружается и не показывается. |
| **12 Remove ads** | Отключает загрузку промо-данных: getPromoData (Lco8.W) переписывается в return-void, спонсорские сообщения не запрашиваются. |
| **13 Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA). |
| **14 Ukrainian to Russian language** | При выбранном украинском языке загружает русский словарь: localization_uk.bin заменяется на localization_ru.bin в mgk.a(Locale). |
| **15 Premium (local)** | Локальный премиум: поле TLRPC\$User.premium фиксируется в true, локальный флаг блокировки премиум (premiumLocked) никогда не записывается — аккаунт считается премиумом без подключения к реальным премиум-сервисам. |

---
