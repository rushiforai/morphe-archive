# Patches

> Generated from `patches-list.json` — **v2.9.1** (`main`) · **12 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `13.5.0.0`

| Patch | Details |
|---|---|
| **01 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer): строка-подпись в String.contains переписывается в пустую строку, проверка клона «7907B891941A» всегда ложна, IsClone: True никогда не появляется. Выполняется самым первым. Робустно к обновлению хэша клона. Автор: Айфона нет (4PDA). |
| **02 Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · » на сером фоне. Лимит 3000 ID. Собственное удаление работает как обычно. Автор: EgorKon (4PDA). |
| **03 Anti-screenshot** | Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSecure). |
| **04 App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: AppName и ShortAppName из res/values/strings.xml. |
| **05 Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA). |
| **06 Clean resources** | Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config (res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). Также очищает строки брендинга: ссылку поддержки на t.me/DroidModded, строку ссылки канала l3a.u() (обе строки — ChannelLink и https://t.me/plusmsgr — очищаются), подсказку цвета в редакторе темы на синий FF2196F3 и отключает домашнюю рекламу тем Plus. Автор: Айфона нет (4PDA). |
| **07 Compress graphics** | Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA). |
| **08 Remove VideoAds** | Комментирует вызовы VideoAds.load() и VideoAds.show() — видео-реклама не загружается и не показывается. |
| **09 Remove ads** | Удаляет рекламу и блокирует anti-TTL (новый способ для 13.5.0.0): прокси-спонсоры (xp8.X) переписываются в return-void, рекламные посты в каналах/ботах всегда игнорируются (isEmpty → const 0x1), отчёт об удалении TTL-медиа не отправляется (xp8.a4), anti-TTL-проверка (gh8.C4) всегда возвращает false. |
| **10 Disable root checks** | Отключает проверку root-доступа (строка «su» → «/no_su» во всех константах: i33.o + все const-string «su» в сборке). |
| **11 Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA). |
| **12 No-forwards off** | Подавляет флаг noforwards: после каждого чтения полей TLRPC Message, TL_stories StoryItem, TL_messages_sendMedia и TL_messages_sendMessage вставляется const/4 0x0 — сообщения всегда считаются пересылаемыми. |

---
