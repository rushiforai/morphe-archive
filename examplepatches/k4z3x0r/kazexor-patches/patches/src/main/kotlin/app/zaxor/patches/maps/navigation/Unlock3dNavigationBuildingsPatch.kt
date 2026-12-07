package app.zaxor.patches.maps.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Unlocks 3D buildings during turn-by-turn navigation by overriding the server-controlled
 * feature-flag gate in both the map layer provider and Navigation Settings fragment.
 */
@Suppress("unused")
val unlock3dNavigationBuildingsPatch = bytecodePatch(
    name = "Unlock 3D buildings in navigation",
    description = "Unlocks the 3D buildings layer and Navigation Settings toggle during turn-by-turn navigation " +
        "even when disabled by server-side flags. Toggleable in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        // 1. Resolve the static preference key field for "three_dimensional_buildings".
        var buildingsPrefField: FieldReference? = null
        classDefForEach { cls ->
            if (buildingsPrefField != null || ownExtensionClass(cls.type)) return@classDefForEach
            val ins = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
                ?: return@classDefForEach
            for (i in ins.indices) {
                if (ins[i].opcode == Opcode.CONST_STRING &&
                    ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == "three_dimensional_buildings"
                ) {
                    val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                    if (sput != null) {
                        buildingsPrefField = (ins[sput] as ReferenceInstruction).reference as FieldReference
                        break
                    }
                }
            }
        }
        val prefKey = buildingsPrefField
            ?: throw PatchException("Unlock 3D nav buildings: 'three_dimensional_buildings' key not found")

        // 2. Find the unique map layer builder method referencing prefKey, and extract its server boolean flag field.
        val layerProviders = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == prefKey.definingClass) return@classDefForEach
            for (m in cls.methods) {
                val ins = m.implementation?.instructions ?: continue
                if (ins.any {
                        it.opcode == Opcode.SGET_OBJECT &&
                            (it as ReferenceInstruction).reference.toString() == prefKey.toString()
                    }
                ) {
                    layerProviders += cls.type to m
                }
            }
        }
        val (layerOwner, layerMethod) = layerProviders.singleOrNull()
            ?: throw PatchException("Unlock 3D nav buildings: expected 1 3D layer provider method, found ${layerProviders.size}")

        val layerMut = mutableClassDefBy(layerOwner).methods.single {
            it.name == layerMethod.name && it.returnType == layerMethod.returnType &&
                it.parameterTypes.map(CharSequence::toString) == layerMethod.parameterTypes.map(CharSequence::toString)
        }
        val layerCode = layerMut.implementation!!.instructions.toList()
        val flagIgetIdx = layerCode.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
        if (flagIgetIdx < 0) {
            throw PatchException("Unlock 3D nav buildings: server flag IGET_BOOLEAN not found in $layerOwner->${layerMethod.name}")
        }
        val serverFlagRef = (layerCode[flagIgetIdx] as ReferenceInstruction).reference as FieldReference
        val layerReg = (layerCode[flagIgetIdx] as TwoRegisterInstruction).registerA
        layerMut.addInstructions(
            flagIgetIdx + 1,
            """
                invoke-static/range { v$layerReg .. v$layerReg }, $UI_TWEAKS->override3dNavBuildingsFlag(Z)Z
                move-result v$layerReg
            """.trimIndent(),
        )

        // 3. Also override the matching serverFlagRef check inside Navigation Settings (which contains "navigation_3d_setting").
        var navSettingsPair: Pair<String, Method>? = null
        classDefForEach { cls ->
            if (navSettingsPair != null || ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.map(CharSequence::toString) != listOf("Landroid/os/Bundle;", "Ljava/lang/String;")) continue
                val ins = m.implementation?.instructions ?: continue
                if (ins.any {
                        it.opcode == Opcode.CONST_STRING &&
                            ((it as ReferenceInstruction).reference as? StringReference)?.string == "navigation_3d_setting"
                    }
                ) {
                    navSettingsPair = cls.type to m
                    break
                }
            }
        }
        val (navOwner, navMethod) = navSettingsPair
            ?: throw PatchException("Unlock 3D nav buildings: Navigation Settings method not found")
        val navMut = mutableClassDefBy(navOwner).methods.single {
            it.name == navMethod.name &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;", "Ljava/lang/String;")
        }
        val navCode = navMut.implementation!!.instructions.toList()
        val navFlagIndices = navCode.indices.filter { idx ->
            navCode[idx].opcode == Opcode.IGET_BOOLEAN &&
                (navCode[idx] as ReferenceInstruction).reference.toString() == serverFlagRef.toString()
        }
        if (navFlagIndices.isEmpty()) {
            throw PatchException("Unlock 3D nav buildings: server flag ${serverFlagRef} not read in Navigation Settings")
        }
        for (idx in navFlagIndices.asReversed()) {
            val reg = (navCode[idx] as TwoRegisterInstruction).registerA
            navMut.addInstructions(
                idx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $UI_TWEAKS->override3dNavBuildingsFlag(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        markZaxorPatched("unlock3dNavPatched")
    }
}
