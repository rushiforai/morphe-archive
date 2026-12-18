# Patches

> Generated from `patches-list.json` — **v2.8.1** (`main`) · **12 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `13.4.6.1`

| Patch | Details |
|---|---|
| **01 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer): строка-подпись в String.contains переписывается в пустую строку, проверка клона «7907B891941A» всегда ложна, IsClone: True никогда не появляется. Выполняется самым первым. Робустно к обновлению хэша клона. Автор: Айфона нет (4PDA). |
| **02 Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. Собственное удаление работает как обычно. Автор: EgorKon (4PDA). |
| **03 Anti-screenshot** | Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSecure). |
| **04 App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: AppName и ShortAppName из res/values/strings.xml. |
| **05 Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA). |
| **06 Clean resources** | Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config (res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). Также очищает строки брендинга: ссылку поддержки на t.me/DroidModded, строку ссылки канала Ln0a.r() (обе строки — ChannelLink и https://t.me/plusmsgr — очищаются), ссылку на приложение в Play Store, подсказку цвета в редакторе темы на синий FF2196F3 и отключает домашнюю рекламу тем Plus. Автор: Айфона нет (4PDA). |
| **07 Compress graphics** | Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA). |
| **08 Remove VideoAds** | Комментирует вызовы VideoAds.load(), VideoAds.show() и VideoAds.showPremium() — видео-реклама не загружается и не показывается. |
| **09 Remove ads** | Удаляет спонсорскую рекламу и рекламу в каналах: getPromoData (wo8.W) переписывается в return-void, ответ TL_messages_sponsoredMessages всегда игнорируется (проверка isEmpty → const 0x1), запрос TL_feed_getSponsoredMessages (s09.H1) не отправляется. |
| **10 Disable root &amp; update checks** | Отключает проверку root-доступа (строка «su» → «/no_su» во всех константах: b33.m + все const-string «su» в сборке) и проверку обновления приложения (tac.I → всегда «обновление не нужно»). |
| **11 Premium** | Локальный премиум: центральная проверка премиум wo8.b3(User) всегда возвращает true для ненулевого пользователя и премиум-флаг в конструкторе ConnectionsManager форсится в true — все премиум-функции доступны локально без подписки. |
| **12 Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA). |

---
