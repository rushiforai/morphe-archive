// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.Fingerprint

private const val PLUS_SUPPORT_GROUP_LINK = "https://t.me/+uufT4kle-OU0ZTJk"
private const val THEMES_PLAY_LINK = "https://play.google.com/store/apps/details?id=es.rafalense.telegram.themes"
private const val THEMES_PACKAGE = "es.rafalense.telegram.themes"
private const val APP_STORE_LINK = "https://play.google.com/store/apps/details?id=org.telegram.plus"

/** org.telegram.messenger.a.c(String) — ссылка на группу поддержки Plus. */
internal object SupportLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(PLUS_SUPPORT_GROUP_LINK),
)

/**
 * org.telegram.messenger.a.c(String) — ссылка на страницу приложения в Google Play.
 * Очищается до пустой строки (обновление приложения из Play Store отключено).
 */
internal object AppStoreLinkFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(APP_STORE_LINK),
)

/**
 * onClick(View) — клик по «домашней» рекламе приложения тем Plus.
 * (В сборке 13.4.6.0 класс переименован: Lop2 → Lwp2; поэтому фингерпринт
 * не привязывается к конкретному классу — ищет onClick(View)V по строковым
 * фингерпринтам, что робусно к дрейфу имён классов.)
 */
internal object ThemesHouseAdClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    strings = listOf("OnHouseNativeAdClicked", THEMES_PLAY_LINK, THEMES_PACKAGE),
)

/** Components.i0.<init> — редактор цвета темы, подсказка (hint) поля HEX-цвета. */
internal object ThemeEditorColorHintFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("FF009688"),
)
