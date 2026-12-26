package app.bigyank.patches.shealth

import app.bigyank.patches.shared.Constants.COMPATIBILITY_SHEALTH
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.iface.Method

/**
 * The Samsung Analytics (SA / DMA "Atlas") collector every in-app analytics
 * facade uploads usage events to. Appears as `https://dc.di.atlas.samsung.com`
 * (collection), `https://regi.di.atlas.samsung.com` (registration) and the
 * `dls`/`dlstb` `di.atlas.samsung.com` streaming hosts as const-strings.
 */
private const val SA_ENDPOINT_HOST = "di.atlas.samsung.com"

/**
 * Appended to the SA endpoint host to null-route it. `.invalid` is reserved
 * (RFC 2606) and never resolves, so `dc.di.atlas.samsung.com` becomes
 * `dc.di.atlas.samsung.com.invalid` and every SA upload fails DNS — without
 * removing any code path (the SDK already tolerates a dead network).
 */
private const val DEAD_SUFFIX = ".invalid"

/**
 * The DiagMonAgent diagnostic/crash-telemetry sink (bundled in-app). Its
 * report path builds `content://com.sec.android.log.diagmonagent…` URIs from
 * this authority const-string.
 */
private const val DIAGMON_AUTHORITY = "com.sec.android.log.diagmonagent"

/**
 * Stop Samsung Health's diagnostics from leaving the device.
 *
 * Both channels are anchored on stable strings (endpoint host / provider
 * authority), not on obfuscated class or method names, so they survive R8's
 * per-build renaming. Each step no-ops on a build that no longer carries its
 * anchor — same policy as the promotion and OOBE scans — rather than failing
 * the whole patch run on an unconfirmed build.
 *
 * Ported from smortthings (neoKushan/smortthings `BlockTelemetryPatch.kt`,
 * GPLv3), where the same pattern is proven against Samsung's SA SDK.
 */
@Suppress("unused")
val disableSamsungDiagnosticsPatch = patch(
    name = "Disable Samsung diagnostics",
    description = "Stops Samsung analytics and diagnostic telemetry from leaving the device: " +
        "null-routes the Samsung Analytics (di.atlas.samsung.com) collector and no-ops the " +
        "DiagMonAgent report writers. Events are no longer uploaded. No-ops on builds " +
        "without these telemetry anchors.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SHEALTH)

    execute {
        disableDiagnosticsInDex()
    }
}

internal fun disableDiagnosticsInDex() {
    // 1. Null-route Samsung Analytics. replaceStrings does the whole dex in one
    //    pass (incl. jumbo), keeping the unmatched prefix/suffix — so both
    //    `dc.…` and `https://…/v3/sdk/stream` hosts get the dead suffix.
    replaceStrings(string(SA_ENDPOINT_HOST, StringComparisonType.CONTAINS) to SA_ENDPOINT_HOST + DEAD_SUFFIX)

    // 2. Silence DiagMonAgent: early return-void in the void methods that
    //    reference the provider authority, so nothing is written to it.
    //    Only void methods are neutralized — a plain early return can never
    //    leave a caller expecting a result empty-handed. Constructors and
    //    static initializers are exempt: returning from <init> before the
    //    superclass call is a VerifyError.
    classDefForEach { classDef ->
        val writers = classDef.methods.filter { method ->
            isDiagMonWriter(method)
        }
        if (writers.isEmpty()) return@classDefForEach

        val mutableClass = mutableClassDefBy(classDef)
        writers.forEach { method ->
            // Prepend the early exit; the original body stays as dead code and
            // the try blocks keep covering their original ranges.
            mutableClass.findMutableMethodOf(method).addInstructions(0, "return-void")
        }
    }
}

private fun isDiagMonWriter(method: Method): Boolean {
    if (method.returnType != "V") return false
    if (method.name == "<init>" || method.name == "<clinit>") return false
    if (method.implementation == null) return false
    return method.stringConstants().any { DIAGMON_AUTHORITY in it }
}
