package app.zaxor.patches.maps.offline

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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Overrides Maps' `offline_download_wifi_only` preference reads when enabled in Customization Hub,
 * allowing offline map regions and updates to download directly over 4G/5G cellular connections.
 */
@Suppress("unused")
val allowOfflineMobileDataPatch = bytecodePatch(
    name = "Allow offline maps over mobile data",
    description = "Adds a live Customization toggle to bypass the Wi-Fi-only lock when downloading or updating " +
        "offline map areas over 4G/5G mobile data (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        var wifiOnlyField: FieldReference? = null
        classDefForEach { cls ->
            if (wifiOnlyField != null || ownExtensionClass(cls.type)) return@classDefForEach
            if (cls.staticFields.count() < 50) return@classDefForEach
            val ins = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
                ?: return@classDefForEach
            for (i in ins.indices) {
                if (ins[i].opcode == Opcode.CONST_STRING &&
                    ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == "offline_download_wifi_only"
                ) {
                    val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                    if (sput != null) {
                        wifiOnlyField = (ins[sput] as ReferenceInstruction).reference as FieldReference
                        break
                    }
                }
            }
        }
        val keyField = wifiOnlyField
            ?: throw PatchException("Allow offline mobile data: 'offline_download_wifi_only' key not found")
        val expectedParams = listOf(keyField.type, "Z")

        val work = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == keyField.definingClass) return@classDefForEach
            for (m in cls.methods) {
                if (m.name == "<clinit>") continue
                val ins = m.implementation?.instructions?.toList() ?: continue
                val hasSite = ins.indices.any { idx ->
                    ins[idx].opcode == Opcode.SGET_OBJECT &&
                        (ins[idx] as ReferenceInstruction).reference.toString() == keyField.toString() &&
                        (idx + 1 until minOf(ins.size - 1, idx + 7)).any { j ->
                            ins[j].opcode == Opcode.INVOKE_INTERFACE &&
                                ((ins[j] as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                                    ref.returnType == "Z" && ref.parameterTypes.map(CharSequence::toString) == expectedParams
                                } == true &&
                                ins[j + 1].opcode == Opcode.MOVE_RESULT
                        }
                }
                if (hasSite) work += cls.type to m
            }
        }
        if (work.isEmpty()) {
            throw PatchException("Allow offline mobile data: no wifi-only preference readers found")
        }

        var patchedSites = 0
        for ((ownerType, raw) in work) {
            val mut = mutableClassDefBy(ownerType).methods.single {
                it.name == raw.name &&
                    it.returnType == raw.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == raw.parameterTypes.map(CharSequence::toString)
            }
            val code = mut.implementation!!.instructions.toList()
            val insertAt = mutableListOf<Pair<Int, Int>>()
            for (idx in code.indices) {
                if (code[idx].opcode != Opcode.SGET_OBJECT) continue
                if ((code[idx] as ReferenceInstruction).reference.toString() != keyField.toString()) continue
                val invokeIdx = (idx + 1 until minOf(code.size - 1, idx + 7)).firstOrNull { j ->
                    code[j].opcode == Opcode.INVOKE_INTERFACE &&
                        ((code[j] as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                            ref.returnType == "Z" && ref.parameterTypes.map(CharSequence::toString) == expectedParams
                        } == true &&
                        code[j + 1].opcode == Opcode.MOVE_RESULT
                } ?: continue
                val reg = (code[invokeIdx + 1] as OneRegisterInstruction).registerA
                insertAt += (invokeIdx + 2) to reg
            }
            for ((pos, reg) in insertAt.asReversed()) {
                mut.addInstructions(
                    pos,
                    """
                        invoke-static/range { v$reg .. v$reg }, $UI_TWEAKS->overrideOfflineWifiOnly(Z)Z
                        move-result v$reg
                    """.trimIndent(),
                )
                patchedSites++
            }
        }
        if (patchedSites == 0) {
            throw PatchException("Allow offline mobile data: zero read sites patched")
        }

        markZaxorPatched("allowOfflineMobileDataPatched")
    }
}
