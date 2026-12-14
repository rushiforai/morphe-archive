# Patches

> Generated from `patches-list.json` — **v2.7.8** (`main`) · **14 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `13.4.6.0`

| Patch | Details |
|---|---|
| **01 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer): хэш подписи всегда сравнивается с пустой строкой, IsClone: True никогда не появляется. Выполняется самым первым. Автор: Айфона нет (4PDA). |
| **02 Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. Собственное удаление работает как обычно. Автор: EgorKon (4PDA). |
| **03 Anti-screenshot** | Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSecure) и прекращает отправку уведомлений об снимке автору сообщения. |
| **04 App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: AppName и ShortAppName из res/values/strings.xml. |
| **05 Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA). |
| **06 Clean resources** | Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config (res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). Также очищает строки брендинга: ссылку поддержки на t.me/DroidModded, строку ссылки канала Ln0a.r() (убирает https://t.me/plusmsgr, оставляет ChannelLink), подсказку цвета в редакторе темы на синий FF2196F3 и отключает домашнюю рекламу тем Plus. Автор: Айфона нет (4PDA). |
| **07 Compress graphics** | Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA). |
| **08 Remove VideoAds** | Комментирует вызовы VideoAds.load() и VideoAds.show() — видео-реклама не загружается и не показывается. |
| **09 Remove ads** | Отключает загрузку и отправку спонсорских сообщений: getPromoData (to8.W) и отправка (to8.U3) переписываются в return-void, спонсорские сообщения не запрашиваются и не отправляются; ответ TL_messages_sponsoredMessages всегда игнорируется (проверка isEmpty → const 0x1). |
| **10 Disable root &amp; update checks** | Отключает проверку root-доступа (строка «su» → «/no_su» в 6 местах: b33.m, gae.&lt;clinit&gt;, wff.&lt;init&gt; ×2, uy5.&lt;init&gt; ×2) и проверку обновления приложения (qac.I → всегда «обновление не нужно»). |
| **11 Restore forwarding** | Восстанавливает пересылку сообщений и снимает ограничения: поля noforwards, restricted, contact_require_premium, sponsored_enabled, premium_required, restricted_sponsored всегда считаются ложными (const/4 0x0 после каждого iget-boolean); секретные сообщения не блокируют пересылку (ag8.q4 → 0). |
| **12 Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA). |
| **13 Ukrainian to Russian language** | При выбранном украинском языке загружает русский словарь: localization_uk.bin заменяется на localization_ru.bin в mgk.a(Locale). |
| **14 Premium (local)** | Локальный премиум: поле TLRPC$User.premium фиксируется в true, локальный флаг блокировки премиум (premiumLocked) никогда не записывается — аккаунт считается премиумом без подключения к реальным премиум-сервисам. |

---
