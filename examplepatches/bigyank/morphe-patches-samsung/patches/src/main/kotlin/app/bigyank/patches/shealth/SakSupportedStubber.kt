package app.bigyank.patches.shealth

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Stub obfuscated SAK helpers (`c6r` on 6.x, `dc`/`qsv` on 7.x).
 *
 * Health 7.x ships an empty `c6r` shell, so the legacy fingerprint hard-fails there.
 * Stable `SakChecker.isSupported` stays fingerprinted separately.
 */
internal fun stubObfuscatedSakCheckers() = stubMatches(
    classGate = { !it.type.contains("service/health/security/sak/SakChecker") },
    match = { _, method -> if (isObfuscatedSakSupported(method)) StubReturn.ZERO else null },
)

private fun isObfuscatedSakSupported(method: Method): Boolean {
    if (method.name != "isSakSupported") return false
    if (method.returnType != "Z" || method.parameterTypes.isNotEmpty()) return false
    if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) return false
    return method.implementation != null
}
