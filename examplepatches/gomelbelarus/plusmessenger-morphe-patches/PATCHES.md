# Patches

> Generated from `patches-list.json` — **v1.6.3** (`main`) · **15 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `13.4.3.0`

| Patch | Details |
|---|---|
| **1 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer): хэш подписи всегда сравнивается с пустой строкой, IsClone: True никогда не появляется. Выполняется самым первым. Автор: Айфона нет (4PDA). |
| **Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. Собственное удаление работает как обычно. Автор: EgorKon (4PDA). |
| **Anti-disappearing media** | Сохраняет секретные медиа (фото/видео с таймером) в устройстве после просмотра: callback уничтожения при закрытии проигрывателя пропускается для секретных сообщений. |
| **Anti-screenshot notification** | Прекращает отправку уведомлений об снимке автору сообщения: ветка TL_messages_sendScreenshotNotification в Lwzb.l0 обходится через общий хвост. |
| **App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: AppName и ShortAppName из res/values/strings.xml. |
| **Bypass channel restrictions** | Отключает ограничения каналов и чатов: restriction_reason пусто, sensitive-поля всегда доступны, окно запрета открытия чата не показывается, проверка открытия всегда успешна. |
| **Bypass content restrictions** | Убирает ограничения запрета пересылки (no-forwards): предикаты isChatNoForwards, isUserNoForwards, MessageObject.v5/w и прямые чтения Message.noforwards фиксируются в false. |
| **Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA). |
| **Compress graphics** | Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA). |
| **Download speed boost** | Увеличивает размер чанка загрузки до 1 МБ и максимальное число параллельных запросов до 12 в FileLoadOperation.updateParams (Lq25.r). |
| **Premium (local)** | Локальный премиум: поле TLRPC$User.premium фиксируется в true, локальный флаг блокировки премиум (premiumLocked) никогда не записывается — аккаунт считается премиумом без подключения к реальным премиум-сервисам. |
| **Remove ads** | Отключает все источники рекламы: sponsored-сообщения, промо-загрузку, рекламу в ленте/поиске и видео-рекламу. |
| **Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA). |
| **Ukrainian to Russian language** | При выбранном украинском языке загружает русский словарь: localization_uk.bin заменяется на localization_ru.bin в mgk.a(Locale). |
| **Удаление мусорных файлов** | Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config (res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). Также меняет ссылку поддержки на t.me/DroidModded, подсказку цвета в редакторе темы на синий FF2196F3 и отключает домашнюю рекламу тем Plus. Автор: Айфона нет (4PDA). |

---
