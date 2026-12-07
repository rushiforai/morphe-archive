// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/StopNearbyScansPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FOREGROUND_LOC_CONTROLLER =
    "Lcom/facebook/location/foreground/ForegroundLocationFrameworkController;"

@Suppress("unused")
val stopNearbyScansPatch = bytecodePatch(
    name = "Stop nearby Wi-Fi & Bluetooth scans",
    description = "Stops Messenger's background Wi-Fi, Bluetooth, and location scan timers and masks SSID/BSSID reads outside WebRTC calls. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.STOP_NEARBY_SCANS)
        var hooked = 0

        // 1) ForegroundLocationFrameworkController scheduler
        val locCls = classDefByOrNull(FOREGROUND_LOC_CONTROLLER)
        val sched = locCls?.methods?.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf(
                    "Landroid/content/Context;",
                    FB_USER_SESSION,
                    FOREGROUND_LOC_CONTROLLER,
                    "J",
                ) &&
                "ForegroundLocationFrameworkController_scheduleRequestLocationWithDelay" in m.stringConstants()
        }
        if (sched != null && sched.localRegisterCount() >= 1) {
            val mut = mutableClassDefBy(locCls).methods.first { it.hookId() == sched.hookId() }
            mut.injectStaticGuard(PRIVACY_SAFETY_CLASS, "shouldStopNearbyScans", "return-void")
            hooked++
        }

        // 2) WifiManager.getScanResults() reader
        val scanReaders = mutableListOf<Pair<String, String>>()
        // 3) Non-WebRTC WifiInfo.getSSID / getBSSID readers
        val wifiIdMethods = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isWebRtc = cls.type.startsWith("Lorg/webrtc/")
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/util/ArrayList;" &&
                    m.parameterTypes.map { it.toString() } == listOf("Z") &&
                    code.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                            "Landroid/net/wifi/WifiManager;->getScanResults()Ljava/util/List;"
                    }
                ) {
                    scanReaders.add(cls.type to m.hookId())
                }
                if (!isWebRtc && code.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Landroid/net/wifi/WifiInfo;" &&
                            (ref.name == "getSSID" || ref.name == "getBSSID")
                    }
                ) {
                    wifiIdMethods.add(cls.type to m.hookId())
                }
            }
        }

        for ((clsType, methodId) in scanReaders) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                m.injectStaticGuard(PRIVACY_SAFETY_CLASS, "shouldStopNearbyScans", "const/4 v0, 0x0\nreturn-object v0")
                hooked++
            }
        }

        for ((clsType, methodId) in wifiIdMethods) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val sites = code.indices.mapNotNull { idx ->
                val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                if (ref.definingClass != "Landroid/net/wifi/WifiInfo;") return@mapNotNull null
                val helper = when (ref.name) {
                    "getSSID" -> "filterWifiSsid"
                    "getBSSID" -> "filterWifiBssid"
                    else -> return@mapNotNull null
                }
                if (code.getOrNull(idx + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapNotNull null
                idx to helper
            }
            for ((idx, helper) in sites.sortedByDescending { it.first }) {
                val reg = (code[idx + 1] as OneRegisterInstruction).registerA
                m.addInstructions(
                    idx + 2,
                    """
                        invoke-static/range {v$reg .. v$reg}, $PRIVACY_SAFETY_CLASS->$helper(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$reg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        if (hooked < 3) {
            throw PatchException("Messenger stopNearbyScans: Expected >= 3 nearby scan hooks, applied $hooked")
        }
    }
}
