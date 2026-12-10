/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/BlockTelemetryPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Disable telemetry, AD_ID & analytics

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block telemetry & analytics",
    description = "Strips Advertising ID / Install Referrer permissions, disables Firebase Analytics collection, and suppresses non-essential CL/Bugsnag telemetry uploads. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val stripAdId by booleanOption(
        key = "stripAdId",
        default = true,
        title = "Strip AD_ID & Install Referrer permissions",
        description = "Removes com.google.android.gms.permission.AD_ID and Play Install Referrer permissions from AndroidManifest.xml.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BLOCK_TELEMETRY)

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix: AndroidManifest.xml missing <application> element.")

            if (stripAdId == true) {
                val perms = root.getElementsByTagName("uses-permission")
                val toRemove = mutableListOf<Element>()
                for (i in 0 until perms.length) {
                    val el = perms.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name == "com.google.android.gms.permission.AD_ID" ||
                        name == "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"
                    ) {
                        toRemove += el
                    }
                }
                toRemove.forEach { it.parentNode?.removeChild(it) }
            }

            fun upsertMetaData(name: String, value: String) {
                val metas = application.getElementsByTagName("meta-data")
                for (i in 0 until metas.length) {
                    val el = metas.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") == name) {
                        el.setAttribute("android:value", value)
                        return
                    }
                }
                application.appendChild(
                    manifest.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        setAttribute("android:value", value)
                    },
                )
            }

            upsertMetaData("firebase_analytics_collection_deactivated", "true")
            upsertMetaData("google_analytics_adid_collection_enabled", "false")
        }

        var hooked = 0

        // 1. Guard @Keep ErrorLogger$Companion.log(LogBlob) and MonitoringLogger$Companion.log(LogBlob)
        //    (all public @Keep overloads funnel into this single 1-arg non-String non-Throwable method).
        for (companionType in listOf(
            "Lcom/netflix/mediaclient/log/api/ErrorLogger\$Companion;",
            "Lcom/netflix/mediaclient/log/api/MonitoringLogger\$Companion;",
        )) {
            val compDef = classDefByOrNull(companionType) ?: continue
            val mutComp = mutableClassDefBy(compDef)
            for (method in mutComp.methods) {
                if (method.name != "log" || method.returnType != "V" || method.parameterTypes.size != 1) continue
                val param = method.paramTypeStrings()[0]
                if (param == "Ljava/lang/String;" || param == "Ljava/lang/Throwable;") continue
                val impl = method.implementation ?: continue
                if (impl.registerCount <= 2) continue
                method.addInstructions(
                    0,
                    """
                        invoke-static {}, $RUNTIME_CLASS->shouldBlockTelemetry()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_log
                        return-void
                        :zaxor_allow_log
                        nop
                    """.trimIndent(),
                )
                hooked++
            }
        }

        // 2. Guard Netflix CLv2 Logger (o.EnumC10835ekp on 9.95.0, structurally matched via
        //    "Event used before: " enum string constant) flush() method (0-arg V calling flush helper).
        val clv2Owners = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.type == "Lcom/netflix/cl/Logger;" ||
                cls.methods.any { "Event used before: " in it.stringConstants() }
            ) {
                clv2Owners += cls.type
            }
        }
        for (owner in clv2Owners) {
            val mutLogger = mutableClassDefBy(owner)
            for (method in mutLogger.methods) {
                if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V") continue
                val impl = method.implementation ?: continue
                if (impl.registerCount <= method.parameterTypes.size + 1) continue
                val isFlushOrLog = method.name == "flush" || method.name == "logEvent" ||
                    (method.parameterTypes.isEmpty() && impl.instructions.any { ins ->
                        ins.opcode == Opcode.MONITOR_ENTER
                    } && impl.instructions.any { ins ->
                        (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.size == 1
                    })
                if (!isFlushOrLog) continue
                // Return early at index 0 before any MONITOR_ENTER executes (jumping to return-void past MONITOR_ENTER would corrupt monitor balance).
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $RUNTIME_CLASS->shouldBlockTelemetry()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_cl
                        return-void
                        :zaxor_allow_cl
                        nop
                    """.trimIndent(),
                )
                hooked++
            }
        }

        // 3. Silence Bugsnag RootDetector.isRooted() telemetry probe cleanly when blocking telemetry.
        val bugsnagRoot = classDefByOrNull("Lcom/bugsnag/android/RootDetector;")
        if (bugsnagRoot != null) {
            mutableClassDefBy(bugsnagRoot).methods.firstOrNull {
                it.name == "isRooted" && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
            }?.let {
                it.wrapBooleanReturn("shouldReportRooted")
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Netflix BlockTelemetryPatch found 0 telemetry sinks to hook")
        }
    }
}
