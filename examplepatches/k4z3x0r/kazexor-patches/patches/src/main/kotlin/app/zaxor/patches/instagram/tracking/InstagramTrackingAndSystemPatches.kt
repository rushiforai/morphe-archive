// patches/src/main/kotlin/app/zaxor/patches/instagram/tracking/InstagramTrackingAndSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 / 5 Telemetry, Crash Diagnostics, Notification Grouping & UFI patches for Instagram X0R

package app.zaxor.patches.instagram.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_TRACKING
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensurePandoBooleanHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igDisableComponents
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igIsTypedNonConstAt
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igReadRegs
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.igStripPermissions
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// ── 98. Block Analytics2, XAnalytics & AD_ID Trackers ────────────────────────

private val telemetryManifestPurgePatch = resourcePatch {
    execute {
        val blockedPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )
        val blockedComponents = setOf(
            "com.instagram.common.analytics.fdidlite.AsyncInstagramFDIDLiteProvider",
            "com.instagram.common.analytics.phoneid.AsyncInstagramPhoneIdProvider",
            "com.instagram.contentprovider.InstallReferrerProvider",
            "com.facebook.analytics2.fabric.onefabric.FFAlarmUploadJobService",
            "com.facebook.analytics2.logger.GooglePlayUploadService",
            "com.facebook.analytics2.logger.legacy.uploader.AlarmBasedUploadService",
            "com.facebook.analytics2.logger.legacy.uploader.Analytics2UploadService",
            "com.facebook.analytics2.logger.legacy.uploader.LollipopUploadService",
            "com.facebook.analytics2.logger.service.LollipopUploadSafeService",
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.gms.analytics.AnalyticsJobService",
            "com.google.android.gms.analytics.AnalyticsService",
            "com.meta.mfa.service.MfaCrossAppServiceImpl",
            "com.meta.trusteddevice.service.TrustedDeviceFoundationServiceImpl",
            "com.meta.wearable.acdc.sdk.service.ACDCRegistrationService",
            "com.facebook.analytics2.fabric.onefabric.OneFabricUploadAlarmReceiver",
            "com.facebook.analytics2.logger.legacy.uploader.HighPriUploadRetryReceiver",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            "com.google.android.gms.analytics.AnalyticsReceiver",
            "com.instagram.analytics.uploadscheduler.AnalyticsUploadAlarmReceiver",
            "com.instagram.common.analytics.phoneid.InstagramPhoneIdRequestReceiver",
        )
        document("AndroidManifest.xml").use { doc ->
            doc.igStripPermissions(blockedPerms)
            doc.igDisableComponents(blockedComponents)
        }
    }
}

@Suppress("unused")
val blockTelemetryTrackersPatch = bytecodePatch(
    name = "Block Analytics2 and AD_ID trackers",
    description = "Strips 6 AD_ID/AdServices permissions, disables 22 analytics/FDID/PhoneId manifest components, blocks telemetry Tigon endpoints, and structurally hooks Analytics2 uploaders (zero hardcoded obfuscated method names). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch, telemetryManifestPurgePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_TELEMETRY_TRACKERS)
        ensureTigonNetworkBlockedHook()

        // Structural Analytics2 uploader hook (zero hardcoded "I7X" or LX/* types!)
        val uploaderClasses = listOf(
            "Lcom/instagram/analytics/analytics2/IgAnalytics2TaskBasedUploader;",
            "Lcom/instagram/analytics/analytics2/IGAnalytics2SimpleUploader;",
            "Lcom/facebook/analytics2/logger/legacy/uploader/PrivacyControlledUploader;",
        )
        for (clsDesc in uploaderClasses) {
            val mutCls = mutableClassDefByOrNull(clsDesc) ?: continue
            val uploadMethod = mutCls.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "<init>" &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes.all { it.toString().startsWith("L") } &&
                    m.igLocalCount() >= 1
            }
            uploadMethod?.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldBlockTelemetryUpload")
        }
    }
}

// ── 99. Disable Lacrima, Dumper, Flipper & Oxygen Preloads ───────────────────

private val crashDiagnosticsManifestPatch = resourcePatch {
    execute {
        val bloatComponents = setOf(
            "com.facebook.analytics.appstatelogger.AppStateBroadcastReceiver",
            "com.facebook.errorreporting.lacrima.detector.broadcast.LockScreenBroadcastReceiver",
            "com.facebook.errorreporting.lacrima.detector.broadcast.SecureShutdownBootBroadcastReceiver",
            "com.facebook.errorreporting.lacrima.detector.broadcast.MemoryDumpBroadcastReceiver",
            "com.facebook.dumper.DumperUploadService",
            "com.facebook.flipper.android.diagnostics.FlipperDiagnosticActivity",
            "com.facebook.oxygen.preloads.sdk.firstparty.settings.TosAcceptedFlag",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppFlag",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppReceiver",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppCacheService",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppCacheJobService",
            "com.instagram.leadads.activity.LeadAdsActivity",
        )
        document("AndroidManifest.xml").use { doc ->
            doc.igDisableComponents(bloatComponents)
        }
    }
}

@Suppress("unused")
val blockCrashDiagnosticsPatch = bytecodePatch(
    name = "Disable background diagnostics bloat",
    description = "Disables Lacrima boot/lockscreen receivers, DumperUploadService, Flipper diagnostics, and Facebook Oxygen carrier preload components to save battery and RAM. [Build-time]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch, crashDiagnosticsManifestPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_CRASH_DIAGNOSTICS)
        ensureTigonNetworkBlockedHook()
    }
}

// ── 100. Force Clean Notification Grouping (One UI & Android Fix) ────────────

private val COMPAT_NOTIF_BUILDERS = setOf(
    "Landroidx/core/app/NotificationCompat\$Builder;",
    "Landroid/support/v4/app/NotificationCompat\$Builder;",
)

private fun Instruction.invokeRegList(count: Int): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(count)
    is RegisterRangeInstruction -> (startRegister until startRegister + count).toList()
    else -> emptyList()
}

@Suppress("unused")
val forceNotificationGroupingPatch = bytecodePatch(
    name = "Force clean notification grouping",
    description = "Intercepts Notification.Builder, NotificationCompat.Builder, and NotificationManager.notify to group Instagram notifications cleanly into one stack or by category, fixing Android and One UI splitting. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FORCE_NOTIFICATION_GROUPING)

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val ref = ins.igMethodRef() ?: return@any false
                    ref.name == "build" && ref.returnType == "Landroid/app/Notification;" && ref.parameterTypes.isEmpty() &&
                        (ref.definingClass == "Landroid/app/Notification\$Builder;" || ref.definingClass in COMPAT_NOTIF_BUILDERS)
                } == true
            }
            if (!hasHit) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                val hooks = ArrayList<Pair<Int, String>>()
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    val ref = ins.igMethodRef() ?: return@forEachIndexed
                    if (ref.name == "build" && ref.returnType == "Landroid/app/Notification;" && ref.parameterTypes.isEmpty()) {
                        val bReg = ins.invokeRegList(1).firstOrNull() ?: return@forEachIndexed
                        if (ref.definingClass == "Landroid/app/Notification\$Builder;") {
                            hooks += idx to "invoke-static/range { v$bReg .. v$bReg }, $APPEARANCE_CLASS->applyNotificationBuilder(Landroid/app/Notification${'$'}Builder;)V"
                        } else if (ref.definingClass in COMPAT_NOTIF_BUILDERS) {
                            hooks += idx to "invoke-static/range { v$bReg .. v$bReg }, $APPEARANCE_CLASS->applyCompatNotificationBuilder(Ljava/lang/Object;)V"
                        }
                    }
                }
                for ((idx, smali) in hooks.asReversed()) {
                    m.igAddInstructionsAtControlFlowLabel(idx, smali)
                }
            }
        }
    }
}

// ── 101. Reduce Background Wake-Ups ──────────────────────────────────────────

@Suppress("unused")
val stopBackgroundWakeupsPatch = bytecodePatch(
    name = "Reduce background wake-ups",
    description = "Throttles non-essential background analytics/prefetch wake-ups while keeping Direct push notifications intact. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STOP_BACKGROUND_WAKEUPS)
        ensureTigonNetworkBlockedHook()
    }
}

// ── 102. Hide Repost & Clutter Action Buttons (Pando LiveTreeJNI) ────────────

@Suppress("unused")
val hideClutterUfiButtonsPatch = bytecodePatch(
    name = "Hide Repost and clutter action buttons",
    description = "Hides Repost/Reshare and clutter action bar icons cleanly at the Pando LiveTreeJNI model layer without leaving empty gaps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_CLUTTER_UFI_BUTTONS)
        ensurePandoBooleanHook()

        // 1) Feed action-row state: force isRepostButtonEnabled field writes to false when enabled
        val repostToStr = Fingerprint(
            name = "toString",
            strings = listOf(", isRepostButtonEnabled="),
        ).matchOrNull()
        if (repostToStr != null) {
            val code = repostToStr.method.instructions.toList()
            val at = code.indexOfFirst { it.igStringRef() == ", isRepostButtonEnabled=" }
            val append = if (at >= 0) (at until code.size).firstOrNull {
                code[it].igMethodRef()?.let { r -> r.name == "append" && r.parameterTypes.firstOrNull()?.toString() == "Z" } == true
            } else null
            var repostField: com.android.tools.smali.dexlib2.iface.reference.FieldReference? = null
            if (append != null) {
                var reg = when (val ins = code[append]) {
                    is FiveRegisterInstruction -> ins.registerD
                    is RegisterRangeInstruction -> ins.startRegister + 1
                    else -> -1
                }
                for (i in append - 1 downTo 0) {
                    val ins = code[i]
                    if ((ins as? OneRegisterInstruction)?.registerA != reg) continue
                    when (ins.opcode) {
                        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> reg = (ins as TwoRegisterInstruction).registerB
                        Opcode.IGET_BOOLEAN -> {
                            repostField = ins.igFieldRef()
                            break
                        }
                        else -> break
                    }
                }
            }
            if (repostField != null) {
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    val hits = cls.methods.any { m ->
                        m.implementation?.instructions?.any {
                            it.opcode == Opcode.IPUT_BOOLEAN && it.igFieldRef()?.toString() == repostField.toString()
                        } == true
                    }
                    if (!hits) return@classDefForEach
                    mutableClassDefBy(cls).methods.forEach { m ->
                        val insns = m.implementation?.instructions?.toList() ?: return@forEach
                        val writes = insns.indices.filter {
                            insns[it].opcode == Opcode.IPUT_BOOLEAN && insns[it].igFieldRef()?.toString() == repostField.toString()
                        }
                        for (idx in writes.reversed()) {
                            val valReg = (insns[idx] as TwoRegisterInstruction).registerA
                            val isSafeBool = insns.igIsTypedNonConstAt(m, idx, valReg, "Z")
                            val notReadAfter = (idx + 1 until insns.size).none { valReg in insns[it].igReadRegs() }
                            if (valReg < 256 && (isSafeBool || notReadAfter)) {
                                m.igAddInstructionsAtControlFlowLabel(
                                    idx,
                                    """
                                        invoke-static/range { v$valReg .. v$valReg }, $NETWORK_FEED_CLASS->filterRepostButtonState(Z)Z
                                        move-result v$valReg
                                    """.trimIndent(),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2) Media repost eligibility getter ("enable_media_notes_production" hashCode)
        val repostHash = "enable_media_notes_production".hashCode()
        mutableClassDefByOrNull(MEDIA_CLASS_IG)?.methods?.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/Boolean;" &&
                m.igLoadsString("enable_media_notes_production") &&
                m.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == repostHash } == true
        }?.apply {
            if (igLocalCount() >= 1 && !igBranchesToEntry()) {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $NETWORK_FEED_CLASS->shouldHideRepostAction()Z
                        move-result v0
                        if-eqz v0, :ig_orig_repost_get
                        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("ig_orig_repost_get", getInstruction(0)),
                )
            }
        }
    }
}

// ── 103. Disable In-App Haptic Feedback ──────────────────────────────────────

private val HAPTIC_TARGETS = mapOf(
    "Landroid/view/View;->performHapticFeedback(I)Z"
        to "$APPEARANCE_CLASS->performHapticBridge(Landroid/view/View;I)Z",
    "Landroid/view/View;->performHapticFeedback(II)Z"
        to "$APPEARANCE_CLASS->performHapticBridgeFlags(Landroid/view/View;II)Z",
    "Landroid/os/Vibrator;->vibrate(J)V"
        to "$APPEARANCE_CLASS->vibrateMillisBridge(Landroid/os/Vibrator;J)V",
    "Landroid/os/Vibrator;->vibrate(Landroid/os/VibrationEffect;)V"
        to "$APPEARANCE_CLASS->vibrateEffectBridge(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V",
    "Landroid/os/Vibrator;->vibrate(Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V"
        to "$APPEARANCE_CLASS->vibrateEffectAttrsBridge(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V",
)

@Suppress("unused")
val disableHapticsPatch = bytecodePatch(
    name = "Disable in-app haptic feedback",
    description = "Routes View.performHapticFeedback calls across Instagram so in-app vibration feedback can be silenced live without affecting system haptics. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_HAPTICS)

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.toString() in HAPTIC_TARGETS
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    val target = ins.igMethodRef()?.toString()?.let(HAPTIC_TARGETS::get) ?: return@forEachIndexed
                    val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $target",
                    )
                }
            }
        }
    }
}

// ── 104. Double-Back Press to Exit ───────────────────────────────────────────

@Suppress("unused")
val doubleBackExitPatch = bytecodePatch(
    name = "Double-back press to exit",
    description = "Requires pressing Back twice within two seconds on Instagram's main activity before exiting, preventing accidental closes. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DOUBLE_BACK_EXIT)

        val mainCls = mutableClassDefByOrNull(MAIN_ACTIVITY_CLASS) ?: return@execute
        val existing = mainCls.methods.firstOrNull {
            it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (existing != null && existing.igLocalCount() >= 1 && !existing.igBranchesToEntry()) {
            existing.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $APPEARANCE_CLASS->shouldConsumeBackExit(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :ig_orig_back
                    return-void
                """.trimIndent(),
                ExternalLabel("ig_orig_back", existing.getInstruction(0)),
            )
        } else if (existing == null) {
            val superType = mainCls.superclass ?: "Landroid/app/Activity;"
            val synth = ImmutableMethod(
                mainCls.type,
                "onBackPressed",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable()
            synth.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $APPEARANCE_CLASS->shouldConsumeBackExit(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :ig_super_back
                    return-void
                    :ig_super_back
                    invoke-super { p0 }, $superType->onBackPressed()V
                    return-void
                """.trimIndent(),
            )
            mainCls.methods.add(synth)
        }
    }
}

// ── 105. Fix Push Notification Registration Crash (Android 12+, GPL-3.0 Jellyfinsta/Piko) ──

private const val IG_PENDING_INTENT_CLASS = "Landroid/app/PendingIntent;"
private const val IG_FLAG_IMMUTABLE = 0x04000000

private object IgNotificationTokenRegistrationFingerprint : Fingerprint(
    returnType = "Landroid/os/Bundle;",
    strings = listOf(
        "com.google.iid.TOKEN_REQUEST",
        "com.google.example.invalidpackage",
    ),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = IG_PENDING_INTENT_CLASS,
            name = "getBroadcast",
            parameters = listOf("Landroid/content/Context;", "I", "Landroid/content/Intent;", "I"),
            returnType = IG_PENDING_INTENT_CLASS,
        ),
    ),
)

@Suppress("unused")
val fixNotificationRegistrationCrashPatch = bytecodePatch(
    name = "Fix push notification registration crash",
    description = "Ensures PendingIntent.FLAG_IMMUTABLE is set on Google IID token registration broadcasts so patched Instagram does not crash on launch on Android 12+. Adapted from Jellyfinsta/Piko (GPL-3.0). [Build-time]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        val match = IgNotificationTokenRegistrationFingerprint.matchOrNull() ?: return@execute
        val method = match.method
        val callMatch = match.instructionMatches.firstOrNull() ?: return@execute
        val callIndex = callMatch.index
        val ref = callMatch.methodReference ?: return@execute
        val registers = method.getInstruction(callIndex).registersUsed
        if (registers.size < 4 || registers.any { it >= 16 }) return@execute

        val alreadyImmutable = (callIndex - 1 downTo 0)
            .asSequence()
            .map { method.getInstruction(it) }
            .takeWhile { instr ->
                instr.opcode == Opcode.CONST ||
                    instr.opcode == Opcode.CONST_HIGH16 ||
                    instr.opcode == Opcode.CONST_16 ||
                    instr.opcode == Opcode.CONST_4 ||
                    instr.opcode == Opcode.NOP
            }.any { instr ->
                instr is OneRegisterInstruction &&
                    instr.registerA == registers[3] &&
                    instr is WideLiteralInstruction &&
                    (instr.wideLiteral.toInt() and IG_FLAG_IMMUTABLE) == IG_FLAG_IMMUTABLE
            }
        if (alreadyImmutable) {
            markInstagramFeatureApplied(InstagramFeatureId.FIX_NOTIFICATION_REGISTRATION_CRASH)
            return@execute
        }

        val flagsReg = try {
            method.getFreeRegisterProvider(
                index = callIndex,
                numberOfFreeRegistersNeeded = 1,
                *registers.toIntArray(),
            ).getFreeRegister()
        } catch (_: IllegalArgumentException) {
            return@execute
        }
        if (flagsReg >= 16) return@execute

        method.replaceInstruction(
            callIndex,
            "invoke-static {v${registers[0]}, v${registers[1]}, v${registers[2]}, v$flagsReg}, $ref",
        )
        method.igAddInstructionsAtControlFlowLabel(
            callIndex,
            """
                const v$flagsReg, 0x04000000
                or-int v$flagsReg, v${registers[3]}, v$flagsReg
            """.trimIndent(),
        )
        markInstagramFeatureApplied(InstagramFeatureId.FIX_NOTIFICATION_REGISTRATION_CRASH)
    }
}
