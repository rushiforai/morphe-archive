// patches/src/main/kotlin/app/zaxor/patches/messenger/tracking/BlockAnalyticsUploadsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Split Analytics2/XAnalytics upload blocker (with wakelock release) & Attribution upload blocker

package app.zaxor.patches.messenger.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.allResolvedStrings
import app.zaxor.patches.messenger.shared.entrySignature
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.redexStringTables
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LOGGER_PKG = "Lcom/facebook/analytics2/logger"
private const val UPLOADER_PKG = "$LOGGER_PKG/legacy/uploader"
private const val ANALYTICS2_UPLOAD_SERVICE = "$UPLOADER_PKG/Analytics2UploadService;"
private const val GOOGLE_PLAY_UPLOAD_SERVICE = "$LOGGER_PKG/GooglePlayUploadService;"
private const val START_COMMAND = "onStartCommand(Landroid/content/Intent;II)I"
private const val START_JOB = "onStartJob(Landroid/app/job/JobParameters;)Z"
private const val RECEIVE = "onReceive(Landroid/content/Context;Landroid/content/Intent;)V"
private const val XANALYTICS_FLUSH = "Lcom/facebook/xanalytics/XAnalyticsHolder;->flush()V"
private const val XANALYTICS_UPLOAD = "Lcom/facebook/xanalytics/XAnalyticsNative;->kickOffUpload()V"
private const val ATTRIBUTION_SEND_MARK =
    "Failure while creating and sending attribution state through AttributionIdUpdate."
private const val AD_ID_SERVICE = "com.google.android.gms.ads.identifier.internal.IAdvertisingIdService"

private val ANALYTICS_UPLOAD_ENTRIES = mapOf(
    "$UPLOADER_PKG/AlarmBasedUploadService;" to setOf(START_COMMAND),
    "$UPLOADER_PKG/LollipopUploadService;" to setOf(START_COMMAND, START_JOB),
    "$LOGGER_PKG/service/LollipopUploadSafeService;" to setOf(START_COMMAND, START_JOB),
    GOOGLE_PLAY_UPLOAD_SERVICE to setOf(START_COMMAND),
    "$UPLOADER_PKG/HighPriUploadRetryReceiver;" to setOf(RECEIVE),
)

@Suppress("unused")
val blockAnalyticsUploadsPatch = bytecodePatch(
    name = "Stop analytics uploads",
    description = "Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.BLOCK_ANALYTICS)
        val tables = redexStringTables()
        val startCommandTargets = LinkedHashMap<String, String>() // methodId -> clsType
        val simpleTargets = LinkedHashMap<String, Pair<String, String>>() // methodId -> (clsType, earlyReturnSmali)

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            ANALYTICS_UPLOAD_ENTRIES[cls.type]?.let { entries ->
                for (m in cls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                    val sig = m.entrySignature()
                    if (sig in entries && m.localRegisterCount() >= 1) {
                        when (sig) {
                            START_COMMAND -> startCommandTargets[m.hookId()] = cls.type
                            START_JOB -> simpleTargets[m.hookId()] = cls.type to "const/4 v0, 0x0\nreturn v0"
                            else -> simpleTargets[m.hookId()] = cls.type to "return-void"
                        }
                    }
                }
            }

            if ("Ljava/lang/Runnable;" in cls.interfaces) {
                for (m in cls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.entrySignature() != "run()V" || m.implementation == null) {
                        continue
                    }
                    val calls = m.implementation!!.instructions
                        .filter { it.opcode.name.startsWith("INVOKE") }
                        .mapNotNull { ((it as ReferenceInstruction).reference as? MethodReference)?.toString() }
                    if (XANALYTICS_FLUSH in calls && XANALYTICS_UPLOAD in calls &&
                        calls.indexOf(XANALYTICS_FLUSH) < calls.indexOf(XANALYTICS_UPLOAD) &&
                        m.localRegisterCount() >= 1
                    ) {
                        simpleTargets[m.hookId()] = cls.type to "return-void"
                    }
                }
            }

            // In-process Analytics2 upload dispatcher ("Unknown action=" + UPLOAD_NOW + USER_LOGOUT)
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V" || m.localRegisterCount() < 1) continue
                if (m.parameterTypes.size !in 2..3) continue
                if (m.parameterTypes.lastOrNull()?.toString() != "Ljava/lang/String;") continue
                val strs = m.allResolvedStrings(tables)
                if ("com.facebook.analytics2.logger.UPLOAD_NOW" in strs &&
                    "com.facebook.analytics2.logger.USER_LOGOUT" in strs
                ) {
                    simpleTargets[m.hookId()] = cls.type to "return-void"
                }
            }
        }

        classDefByOrNull(ANALYTICS2_UPLOAD_SERVICE)?.superclass?.let { baseType ->
            val baseCls = classDefByOrNull(baseType)
            if (baseCls != null && AccessFlags.ABSTRACT.isSet(baseCls.accessFlags) &&
                baseCls.superclass == "Landroid/app/job/JobService;"
            ) {
                var subCount = 0
                classDefForEach { if (it.superclass == baseType) subCount++ }
                if (subCount == 1) {
                    for (m in baseCls.methods) {
                        if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                        val sig = m.entrySignature()
                        if (sig == START_COMMAND && m.localRegisterCount() >= 1) {
                            startCommandTargets[m.hookId()] = baseCls.type
                        } else if (sig == START_JOB && m.localRegisterCount() >= 1) {
                            simpleTargets[m.hookId()] = baseCls.type to "const/4 v0, 0x0\nreturn v0"
                        }
                    }
                }
            }
        }

        if (startCommandTargets.isEmpty() && simpleTargets.isEmpty()) {
            throw PatchException("Messenger blockAnalyticsUploads: Could not locate Analytics2/XAnalytics upload targets")
        }

        for ((methodId, clsType) in startCommandTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val selfReg = m.parameterRegister(0)
            val intentReg = m.parameterRegister(1)
            val startIdReg = m.parameterRegister(3)
            val stopLine = when {
                selfReg < 16 && startIdReg < 16 ->
                    "invoke-virtual {v$selfReg, v$startIdReg}, Landroid/app/Service;->stopSelf(I)V"
                m.localRegisterCount() >= 2 ->
                    """
                        move-object/from16 v0, v$selfReg
                        move/from16 v1, v$startIdReg
                        invoke-virtual {v0, v1}, Landroid/app/Service;->stopSelf(I)V
                    """.trimIndent()
                else -> ""
            }
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldBlockAnalytics()Z
                    move-result v0
                    if-eqz v0, :stock_analytics_start
                    invoke-static/range {v$intentReg .. v$intentReg}, $RUNTIME_CLASS->releaseUploadStarter(Landroid/content/Intent;)V
                    $stopLine
                    const/4 v0, 0x2
                    return v0
                """.trimIndent().lines().filter { it.isNotBlank() }.joinToString("\n"),
                ExternalLabel("stock_analytics_start", m.getInstruction(0)),
            )
        }

        for ((methodId, pair) in simpleTargets) {
            val (clsType, earlyRet) = pair
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectRuntimeGuard("shouldBlockAnalytics", earlyRet)
        }
    }
}

@Suppress("unused")
val stopAttributionUploadsPatch = bytecodePatch(
    name = "Stop ad attribution uploads",
    description = "Stops LatStatusJob from reading Google Advertising ID and uploading attribution state to Meta. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.STOP_ATTRIBUTION_UPLOADS)
        val targets = LinkedHashMap<String, String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V") continue
                if (m.parameterTypes.none { it.toString() == FB_USER_SESSION }) continue
                val strs = m.stringConstants()
                if (ATTRIBUTION_SEND_MARK in strs && AD_ID_SERVICE in strs && m.localRegisterCount() >= 1) {
                    targets[m.hookId()] = cls.type
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Messenger stopAttributionUploads: Could not locate LatStatusJob AttributionIdUpdate worker")
        }
        for ((methodId, clsType) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectRuntimeGuard("shouldBlockAttributionUploads", "return-void")
        }
    }
}
