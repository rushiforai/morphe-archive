/*
 * Forked from:
 * https://github.com/hxreborn/hxreborn-tiktok-patches/blob/56a335ce780de6da2d03d2b6dd8b00b98f22e26c/patches/src/main/kotlin/app/morphe/patches/tiktok/misc/telemetry/DisableTelemetryPatch.kt
 * (GPL-3.0, a fork of tiktok-patches-for-morphe). Its header cites a ReVanced path that never
 * held this file.
 * Npth task coverage adapted from kveld9/kveld-morphe-patches at
 * fcb1768620b8f98a6dd31e801074589ce9a63356 (GPL-3.0).
 * That commit was on GitHub. The project has since moved to
 * https://codeberg.org/kveld9/kveld-morphe-patches
 * Ported from Hushfeed (SysAdminDoc/hushfeed) and modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.cloneMutable
import app.morphe.util.cloneMutableAndPreserveParameters
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.numberOfParameterRegisters
import app.morphe.util.numberOfParameterRegistersLogical
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/morphe/extension/pinedrama/telemetry/DisableTelemetryPatch;"

private fun Method.returnEarlyIfTelemetryDisabled(disabledInstructions: (register: Int) -> String) {
    val scratchRegister = implementation?.registerCount
        ?: throw PatchException("Cannot guard a method without an implementation: $this")
    val guardIndex = numberOfParameterRegistersLogical

    val guardedMethod = if (numberOfParameterRegisters == 0) {
        cloneMutable(additionalRegisters = 1).also { clonedMethod ->
            mutableClassDefBy(definingClass).methods.apply {
                remove(this@returnEarlyIfTelemetryDisabled)
                add(clonedMethod)
            }
        }
    } else {
        // Keep the original parameters intact when the guard uses a shifted parameter register
        cloneMutableAndPreserveParameters()
    }

    guardedMethod.addInstructionsWithLabels(
        guardIndex,
        """
            invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->isTelemetryDisabled()Z
            move-result v$scratchRegister
            if-eqz v$scratchRegister, :morphe_telemetry_enabled
            ${disabledInstructions(scratchRegister)}
        """,
        ExternalLabel(
            "morphe_telemetry_enabled",
            guardedMethod.getInstruction(guardIndex),
        ),
    )
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Stops PineDrama from sending usage statistics and crash reports to TikTok and the " +
        "tracking services it uses, so less of what you do in the app leaves your phone. Starts " +
        "off. Turn it on in HushPine settings > Privacy. TikTok can see this, and it might get " +
        "your PineDrama account banned.",
    default = false,
) {
    category("Privacy")
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
    )

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableDisableTelemetry()V",
        )

        // TikTok's AppLog flush, flushAsync and onActivityPause wrappers are gone from PineDrama
        // 48.3.3. Nothing new is queued with the event entry points guarded, and the pack send
        // guard below drops what was queued before.
        listOf(
            AppLogOnEventFingerprint,
            AppLogOnEventV3StringFingerprint,
            AppLogOnEventV3JsonFingerprint,
            AppLogOnEventV3BundleFingerprint,
            AppLogOnMiscEventFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }
        }

        InitAppsFlyerRunFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }

        // AppsFlyer declares its API methods as abstract, so patch the singleton's concrete overrides.
        val appsFlyerImplementationClass = AppsFlyerGetInstanceFingerprint.method.implementation
            ?.instructions
            ?.firstNotNullOfOrNull { instruction -> instruction.getReference<MethodReference>() }
            ?.definingClass
            ?: throw PatchException("Could not resolve the AppsFlyer implementation class")
        val appsFlyerClass = mutableClassDefBy(appsFlyerImplementationClass)

        listOf(
            AppsFlyerLogEventFingerprint,
            AppsFlyerLogLocationFingerprint,
        ).forEach { fingerprint ->
            appsFlyerClass.findMutableMethodOf(fingerprint.originalMethod)
                .returnEarlyIfTelemetryDisabled { "return-void" }
        }

        // TikTok's BDLocation upload switches have no class in PineDrama 48.3.3, so that part of
        // Hushfeed's patch isn't here.

        FirebaseSetCurrentScreenFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }
        MonitorCrashReportCustomErrFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }
        MonitorCrashReportEventFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }
        NpthCoreInitTaskFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }
        NpthSecondInitTaskFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }

        TELEMETRY_SEND_GUARDS.forEach { guard ->
            guard.fingerprint.method.returnEarlyIfTelemetryDisabled(guard.answer)
        }

        // The performance reports. Each upload answers whether its batch went, and the callers
        // drop a sent batch from the queue and the store, so true leaves nothing to send later.
        val monitorSends = MonitorBatchSendFingerprint.matchAllOrNull().orEmpty()
        if (monitorSends.isEmpty()) throw PatchException("Disable telemetry: no monitoring batch upload found.")
        monitorSends.forEach { match -> match.method.returnEarlyIfTelemetryDisabled(MONITOR_BATCH_ANSWER) }
        // The SDK's error report and its report about its own faults post on their own and
        // answer nothing.
        MonitorErrorSendFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }
        MonitorSelfReportFingerprint.method.returnEarlyIfTelemetryDisabled { "return-void" }

        // Orbu's log upload (Hushfeed #379). It answers Unit when it's done, and both callers
        // only compare the answer with the suspended marker, so handing Unit back drops the
        // batch quietly.
        OrbuLogSendFingerprint.method.let { send ->
            val unit = orbuUnitField(send)
                ?: throw PatchException("Orbu's log send no longer ends with Unit: $send")
            send.returnEarlyIfTelemetryDisabled { register ->
                """
                    sget-object v$register, $unit
                    return-object v$register
                """
            }
        }

        // The DNS resolver lookups (Hushfeed #379), each answered by the phone itself with the
        // switch on.
        val lookups = ResolverLookupFingerprint.matchAllOrNull().orEmpty()
        if (lookups.isEmpty()) throw PatchException("Disable telemetry: no lookup of $RESOLVER_LOOKUP_HOST found.")
        lookups.forEach { match -> match.method.redirectResolverLookups() }

        // Orbu's sampling and challenge uploads (Hushfeed #379) post to the same proxy.telemetry
        // host as its log upload. Every base URL a request is built on comes from a server type's
        // default or a server config, so both point the telemetry host at the phone with the
        // switch on.
        OrbuServerTypeBaseUrlFingerprint.method.let { getter ->
            getter.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .reversed()
                .forEach { index ->
                    val register = getter.getInstruction<OneRegisterInstruction>(index).registerA
                    getter.addInstructions(
                        index,
                        """
                            invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->orbuBaseUrl(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                        """,
                    )
                }
        }
        OrbuServerConfigInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $EXTENSION_CLASS_DESCRIPTOR->orbuBaseUrl(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )
    }
}

/** The field the method reads its Unit answer from. Its name differs per build. */
internal fun orbuUnitField(method: Method): String? = method.implementation?.instructions
    ?.firstNotNullOfOrNull { instruction ->
        instruction.getReference<FieldReference>()
            ?.takeIf { it.definingClass == "Lkotlin/Unit;" && it.type == "Lkotlin/Unit;" }
    }?.let { "${it.definingClass}->${it.name}:${it.type}" }

/** Puts the extension's host choice between each load of the name and the app's lookup. */
internal fun MutableMethod.redirectResolverLookups() {
    implementation!!.instructions.withIndex()
        .filter { it.value.getReference<StringReference>()?.string == RESOLVER_LOOKUP_HOST }
        .map { it.index }
        .reversed()
        .forEach { load ->
            val register = getInstruction<OneRegisterInstruction>(load).registerA
            addInstructions(
                load + 1,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS_DESCRIPTOR->resolverLookupHost(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
}

/** What a guarded send answers with the switch on, in place of its request. */
internal class TelemetrySendGuard(val fingerprint: Fingerprint, val answer: (register: Int) -> String)

/** What a monitoring batch upload answers with: true, sent. */
internal const val MONITOR_BATCH_SENT = 1

/** The uploads hold more than 16 registers, which is past what const/4 can name. */
internal val MONITOR_BATCH_ANSWER = { register: Int ->
    """
        const/16 v$register, $MONITOR_BATCH_SENT
        return v$register
    """
}

/** The status the AppLog pack send answers with, which both of its callers read as sent. */
internal const val PACK_SENT_STATUS = 200

/** What the install SDK's activation helper answers with: true, the job's success. */
internal const val ACTIVE_CHECK_PASSED = 1

/**
 * The sends that still reached the log hosts with every entry point above guarded (10 requests,
 * 134 KB over 20 videos on Hushfeed's TikTok with the switch on), each answered the way its
 * caller reads success so nothing is kept to retry or send later.
 */
internal val TELEMETRY_SEND_GUARDS = listOf(
    // The AppLog packs: the session's launch and terminate events, and events fed through entry
    // points the facade does not route. The worker takes a 200 as delivered and clears the pack.
    TelemetrySendGuard(AppLogSendPackFingerprint) { register ->
        """
            const/16 v$register, $PACK_SENT_STATUS
            return v$register
        """
    },
    // The forward mirrors. The forward worker deletes its rows and then posts them through the
    // SDK's network client rather than the pack send, so a pair of forward requests outlived the
    // guard above. Returning before the post leaves nothing behind.
    TelemetrySendGuard(AppLogForwardSendFingerprint) { "return-void" },
    // The install SDK's activation check: a fetch of the log host's app_alert_check path once a
    // start, with the advertising id, carrier, SIM region and time zone in the query. The job only
    // reads the reply for the word success, so the helper answers success without the fetch.
    // Device registration is a different job and is not touched.
    TelemetrySendGuard(InstallActiveCheckFingerprint) { register ->
        """
            const/4 v$register, $ACTIVE_CHECK_PASSED
            return v$register
        """
    },
    // The priority uploader posts events ahead of the pack queue through the network client too.
    // A priority config stored before the switch went on could still turn it on, and the pack
    // send's guard means no newer config arrives to turn it off.
    TelemetrySendGuard(AppLogPrioritySendFingerprint) { register ->
        """
            invoke-static {}, $EXTENSION_CLASS_DESCRIPTOR->deliveredPriorityResponse()Ljava/lang/Object;
            move-result-object v$register
            check-cast v$register, Lcom/bytedance/applog/priority/PriorityHttpResponse;
            return-object v$register
        """
    },
)
