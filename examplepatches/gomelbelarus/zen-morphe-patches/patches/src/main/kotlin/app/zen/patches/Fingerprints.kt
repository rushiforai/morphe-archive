package app.zen.patches

import app.morphe.patcher.Fingerprint

// ---------------------------------------------------------------- Реклама

/** PP/i.<init>(Map, QP/c, QP/a, QP/b) — AdsInteractorImpl, поле с картой провайдеров рекламы. */
object AdsInteractorConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Ljava/util/Map;", "L", "L", "L"),
    custom = sourceFile("AdsInteractorImpl.kt"),
)

/** HC/n.a(tv/a): IC/b — выбирает делегат instream-рекламы (pre/mid-roll) для видео. */
object AdsDelegateProviderFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("L"),
    custom = { method, classDef ->
        classDef.sourceFile == "AdsDelegateProviderImpl.kt" && method.name != "<init>"
    },
)

/** Tv/a.a(feed/v): Rv/b — AdsFilter старой ленты. */
object AdsFilterFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Lcom/yandex/zenkit/feed/v;"),
    strings = listOf("item", "ad"),
    custom = sourceFile("AdsFilter.kt"),
)

/** D70/k.b(q70/c, C70/a) — регистрация мапперов карточек новой ленты. */
object MapperRegistryPutFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    strings = listOf("feedItem", "mapper"),
    custom = sourceFile("MapperRegistryImpl.kt"),
)

// ---------------------------------------------------------------- Настройки

/** YL/x.a(...) — Compose-экран настроек, пункт «Платные подписки». */
object SettingsScreenFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("settings_paid_subscriptions_item"),
)

// ---------------------------------------------------------------- Аналитика

/** Fy/c.<init>(Application, vx/c) — MetricaImpl, активация AppMetrica. */
object MetricaImplConstructorFingerprint : Fingerprint(
    name = "<init>",
    custom = sourceFile("MetricaImpl.kt"),
)
