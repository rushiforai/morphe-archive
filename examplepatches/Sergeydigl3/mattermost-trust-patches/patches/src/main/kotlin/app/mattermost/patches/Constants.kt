package app.mattermost.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Стратегия версий: AppTarget(version = null) — патч объявляется совместимым
 * с ЛЮБОЙ версией приложения. Semantics Morphe (проверено по байткоду
 * AppTarget.supports): версия сравнивается СТРОГИМ равенством (areEqual),
 * НЕ как regex; null означает «любая версия».
 *
 * Почему null, а не список/диапазон:
 * - якоря патча эмпирически проверены на 2.41.3, 2.42.3, 2.43.1, 2.45.0,
 *   2.46.1, 2.46.2, 2.47.0 — все на месте, патч применяется и проходит
 *   верификацию (CLI + verify-модуль + устройство);
 * - на 2.40.0 и раньше архитектура TLS-стека иная (нет класса
 *   TrustManagerHelper / метода configureSsl) — там патч НЕ применяется
 *   молча: Morphe завершается с явной ошибкой «Could not find class...»
 *   и битый APK не собирается (проверено экспериментально);
 * - значит, «любая версия» + громкий отказ на несовместимых = максимальный
 *   охват без риска тихого сломанного APK.
 *
 * Два пакета: основной листинг Google Play («Mattermost», com.mattermost.rn)
 * и бета-листинг/F-Droid («Mattermost Beta», com.mattermost.rnbeta) — одна и та
 * же кодовая база из mattermost/mattermost-mobile, внутренние имена классов
 * (com.mattermost.networkclient.*) не зависят от applicationId.
 */
val COMPATIBILITY_MATTERMOST_RNBETA = Compatibility(
    name = "Mattermost Beta",
    packageName = "com.mattermost.rnbeta",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x5865F2,
    targets = listOf(AppTarget(version = null)),
)

val COMPATIBILITY_MATTERMOST_RN = Compatibility(
    name = "Mattermost",
    packageName = "com.mattermost.rn",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x5865F2,
    targets = listOf(AppTarget(version = null)),
)
