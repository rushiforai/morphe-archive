package biz.kushan.ltkey.patches

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import biz.kushan.ltkey.patches.shared.Constants.COMPATIBILITY_SMARTTHINGS

/**
 * SmartThings' remote telemetry endpoint — the Samsung Analytics (SA / DMA "Atlas") collector that
 * every in-app analytics facade ultimately uploads usage/clickstream events to. Appears as the
 * `https://dc.di.atlas.samsung.com` (data collection) / `https://regi.di.atlas.samsung.com`
 * (registration) host strings in the SA SDK's `Domain` enum.
 */
private const val SA_ENDPOINT_HOST = "di.atlas.samsung.com"

/**
 * Appended to the SA endpoint host to null-route it. `.invalid` is reserved (RFC 2606) and never
 * resolves, so `dc.di.atlas.samsung.com` -> `dc.di.atlas.samsung.com.invalid` makes every SA upload
 * fail DNS and go nowhere, without removing any code path (the SDK already tolerates a dead network).
 */
private const val DEAD_SUFFIX = ".invalid"

/**
 * The Samsung DiagMonAgent diagnostic/crash-telemetry sink. The SA SDK (and the app) report to it by
 * inserting into the DiagMonAgent app's content provider at this authority; the writer is a `void`
 * method (`...samsunganalytics.internal.util.Utils.h(Context, ...)`).
 */
private const val DIAGMON_AUTHORITY = "com.sec.android.log.diagmonagent"

/**
 * EXPERIMENTAL — opt-in, off by default. Stops the patched app's Samsung telemetry from leaving the
 * device, for users who want a quieter SmartThings. Covers the two Samsung telemetry channels that
 * are actually present in the app (there is no Google/Firebase/Crashlytics/Adjust/Amplitude SDK in
 * it; those were ruled out by disassembly):
 *
 *  1. Samsung Analytics (SA / DMA) usage + clickstream — every in-app analytics facade funnels into
 *     the SA SDK, which uploads to `*.di.atlas.samsung.com`. The SA SDK is R8-minified and routes its
 *     HTTP through an app-provided network adapter, so there is no stable method to no-op; instead
 *     this null-routes the collector by rewriting its endpoint host const-strings to a reserved,
 *     non-resolving `.invalid` host. Events are still buffered locally but can never be uploaded. The
 *     SDK already handles network failure, so nothing crashes.
 *  2. DiagMonAgent diagnostic/crash telemetry — the SA SDK bridges to Samsung's DiagMonAgent app by
 *     inserting into its `content://com.sec.android.log.diagmonagent...` provider. This no-ops the
 *     `void` writer(s) that reference that authority (early `return-void`), so nothing is written.
 *     (Redirecting the authority instead would make an unresolved `insert` throw "Unknown URL".)
 *
 * Both steps are anchored on stable strings (the endpoint host / the provider authority), not on
 * obfuscated class or method names, so they survive R8's per-build renaming. Each step is guarded and
 * fails closed: if a build no longer contains these strings, that step simply does nothing and the
 * rest of the app is untouched.
 *
 * Off by default and flagged experimental: SmartThings uses some of its own log pipeline for support
 * diagnostics, so this is opt-in and wants on-device confirmation that the app still behaves normally.
 * A more thorough block is better done at the network level (DNS/firewall) where it needs no
 * per-version maintenance; this is the in-APK best effort.
 */
@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block Samsung telemetry (experimental)",
    description = "EXPERIMENTAL — opt-in. Stops the app's Samsung analytics and diagnostic telemetry " +
        "from leaving the device: null-routes the Samsung Analytics (di.atlas.samsung.com) collector " +
        "and no-ops the DiagMonAgent diagnostic writer. Events are no longer uploaded. Off by " +
        "default; network-level blocking is more thorough. Please report whether the app still works.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SMARTTHINGS)

    execute {
        // 1. Null-route Samsung Analytics: rewrite every const-string carrying the SA collector host
        //    so uploads resolve nowhere. Always emit const-string/jumbo so any string-pool index is
        //    valid. The host substring is distinctive (only the SA endpoints contain it).
        for (classDef in classDefByStrings(SA_ENDPOINT_HOST, StringComparisonType.CONTAINS)) {
            try {
                mutableClassDefBy(classDef).methods.forEach { method ->
                    val implementation = method.implementation ?: return@forEach
                    implementation.instructions.toList().forEachIndexed { index, instruction ->
                        if (instruction.opcode != Opcode.CONST_STRING &&
                            instruction.opcode != Opcode.CONST_STRING_JUMBO
                        ) return@forEachIndexed
                        val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                            ?.string ?: return@forEachIndexed
                        if (!value.contains(SA_ENDPOINT_HOST) || value.endsWith(DEAD_SUFFIX)) {
                            return@forEachIndexed
                        }
                        val register = (instruction as OneRegisterInstruction).registerA
                        implementation.replaceInstruction(
                            index,
                            BuilderInstruction31c(
                                Opcode.CONST_STRING_JUMBO,
                                register,
                                ImmutableStringReference(value + DEAD_SUFFIX),
                            ),
                        )
                    }
                }
            } catch (_: Throwable) {
                // This build's SA endpoint holder has an unexpected shape — leave it alone.
            }
        }

        // 2. Silence DiagMonAgent: no-op the void writer(s) that insert into its content provider.
        //    Only methods that both reference the authority string and return void are neutralized,
        //    so a plain early return-void can never leave a caller expecting a result empty-handed.
        for (classDef in classDefByStrings(DIAGMON_AUTHORITY, StringComparisonType.CONTAINS)) {
            try {
                mutableClassDefBy(classDef).methods.forEach { method ->
                    if (method.returnType != "V") return@forEach
                    val implementation = method.implementation ?: return@forEach
                    val referencesDiagmon = implementation.instructions.any { instruction ->
                        if (instruction.opcode != Opcode.CONST_STRING &&
                            instruction.opcode != Opcode.CONST_STRING_JUMBO
                        ) return@any false
                        ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                            ?.string?.contains(DIAGMON_AUTHORITY) == true
                    }
                    if (referencesDiagmon) method.addInstructions(0, "return-void")
                }
            } catch (_: Throwable) {
                // This build's DiagMon writer has an unexpected shape — leave it alone.
            }
        }
    }
}
