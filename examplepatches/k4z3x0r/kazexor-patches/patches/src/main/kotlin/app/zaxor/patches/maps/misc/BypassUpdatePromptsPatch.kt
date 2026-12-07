package app.zaxor.patches.maps.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UPDATE_GUARD = "Lapp/zaxor/extension/maps/MapsUpdateGuard;"
private const val BIND_UPDATE_SERVICE = "com.google.android.play.core.install.BIND_UPDATE_SERVICE"

/**
 * Suppresses Play Core In-App Update checks and forced upgrade prompts inside Google Maps.
 * Short-circuits AppUpdateManager.getAppUpdateInfo() to Play Core's own graceful unavailable Task
 * and gates update-availability / start-update triggers behind MapsUpdateGuard (live-toggleable).
 */
@Suppress("unused")
val bypassUpdatePromptsPatch = bytecodePatch(
    name = "Bypass in-app update prompts",
    description = "Suppresses Google Play Core in-app update checks and forced upgrade banners " +
        "so patched Maps stays quiet without Play Store update nag loops. Live-toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        // 1. Locate Play Core's AppUpdateService client class by its stable BIND_UPDATE_SERVICE action.
        var updateServiceClass: ClassDef? = null
        classDefForEach { cls ->
            if (updateServiceClass != null || ownExtensionClass(cls.type)) return@classDefForEach
            val hasAction = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.CONST_STRING &&
                        ((ins as ReferenceInstruction).reference as? StringReference)?.string == BIND_UPDATE_SERVICE
                } == true
            }
            if (hasAction) updateServiceClass = cls
        }
        val serviceCls = updateServiceClass
            ?: throw PatchException("Bypass in-app update: Play Core AppUpdateService class not found")

        // Static zero-arg factory returning Play Core's failed Task (InstallException -9).
        val unavailableFactory = serviceCls.methods.singleOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                m.returnType != "Landroid/os/Bundle;"
        } ?: throw PatchException("Bypass in-app update: unavailable Task factory not found in ${serviceCls.type}")
        val taskType = unavailableFactory.returnType

        // 2. Locate AppUpdateManager.getAppUpdateInfo() calling Context.getPackageName() and serviceCls->unavailableFactory.
        val infoGetters = mutableListOf<Pair<String, Method>>()
        val gateMethods = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == serviceCls.type) return@classDefForEach
            for (m in cls.methods) {
                val ins = m.implementation?.instructions ?: continue
                var callsUnavailable = false
                var callsGetPkg = false
                for (i in ins) {
                    val mr = (i as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (mr.definingClass == serviceCls.type && mr.name == unavailableFactory.name && mr.returnType == taskType) {
                        callsUnavailable = true
                    }
                    if (mr.definingClass == "Landroid/content/Context;" && mr.name == "getPackageName") {
                        callsGetPkg = true
                    }
                }
                if (callsUnavailable && callsGetPkg) {
                    if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.isEmpty() && m.returnType == taskType) {
                        infoGetters += cls.type to m
                    } else if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 1 && m.returnType == "Z") {
                        gateMethods += cls.type to m
                    }
                }
            }
        }
        if (infoGetters.isEmpty()) {
            throw PatchException("Bypass in-app update: AppUpdateManager.getAppUpdateInfo() not found")
        }

        for ((clsType, found) in infoGetters) {
            val method = mutableClassDefBy(clsType).methods.single {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val impl = method.implementation!!
            val locals = impl.registerCount - 1
            if (locals < 1) throw PatchException("Bypass in-app update: no free local register in $clsType->${method.name}")
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $UPDATE_GUARD->shouldBlockUpdates()Z
                    move-result v0
                    if-eqz v0, :zaxor_stock_update_info
                    invoke-static {}, ${serviceCls.type}->${unavailableFactory.name}()$taskType
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zaxor_stock_update_info", impl.instructions.first()),
            )
        }

        // Also gate update-trigger boolean methods in the Maps update coordinator class (e.g. Lahwh;->d and sibling c),
        // deduplicated and strictly scoped to Play Core's update-info class parameter (never Object/primitives/equals).
        val patchedGateKeys = LinkedHashSet<String>()
        for ((clsType, found) in gateMethods) {
            val paramType = found.parameterTypes.first().toString()
            if (!paramType.startsWith("L") || paramType == "Ljava/lang/Object;") continue
            val cls = mutableClassDefBy(clsType)
            val targets = cls.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "equals" &&
                    m.returnType == "Z" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes.first().toString() == paramType &&
                    m.implementation != null
            }
            for (m in targets) {
                val key = "$clsType->${m.name}($paramType)Z"
                if (!patchedGateKeys.add(key)) continue
                val paramSlots = 1 + m.parameterTypes.sumOf { t ->
                    val ts = t.toString()
                    if (ts == "J" || ts == "D") 2 else 1
                }
                if (m.implementation!!.registerCount - paramSlots < 1) continue
                val first = m.implementation!!.instructions.first()
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $UPDATE_GUARD->shouldBlockUpdates()Z
                        move-result v0
                        if-eqz v0, :zaxor_stock_update_gate
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_stock_update_gate", first),
                )
            }
        }

        markZaxorPatched("updateBypassPatched")
    }
}
