package app.zaxor.patches.maps.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Disables automatic video playback on Google Maps place sheets by returning the native
 * autoplay-OFF enum from Maps' video autoplay preference resolver.
 */
@Suppress("unused")
val disableVideoAutoplayPatch = bytecodePatch(
    name = "Disable video autoplay in places",
    description = "Prevents videos in place details from auto-playing to save mobile data and battery. " +
        "Live-toggleable in Customization and respects Master Pause.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        fun resolvePrefKey(name: String): FieldReference {
            var resolved: FieldReference? = null
            classDefForEach { cls ->
                if (resolved != null || ownExtensionClass(cls.type)) return@classDefForEach
                if (cls.staticFields.count() < 50) return@classDefForEach
                val ins = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
                    ?: return@classDefForEach
                for (i in ins.indices) {
                    if (ins[i].opcode == Opcode.CONST_STRING &&
                        ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == name
                    ) {
                        val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                        if (sput != null) {
                            resolved = (ins[sput] as ReferenceInstruction).reference as FieldReference
                            break
                        }
                    }
                }
            }
            return resolved ?: throw PatchException("Disable video autoplay: preference key '$name' not found")
        }

        val prefKey = resolvePrefKey("video_autoplay_preference")
        val optInKey = resolvePrefKey("allow_video_autoplay_opt_in")

        val matches = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == prefKey.definingClass) return@classDefForEach
            for (m in cls.methods) {
                if (m.name == "<clinit>" || m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) continue
                val ins = m.implementation?.instructions?.toList() ?: continue
                val readsPref = ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == prefKey.toString() }
                val readsOptIn = ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == optInKey.toString() }
                if (readsPref && readsOptIn) matches += cls.type to m
            }
        }
        val (ownerType, target) = matches.singleOrNull()
            ?: throw PatchException("Disable video autoplay: expected 1 autoplay resolver, found ${matches.size}")

        val mut = mutableClassDefBy(ownerType).methods.single {
            it.name == target.name && it.parameterTypes.isEmpty() && it.returnType == target.returnType
        }
        val code = mut.implementation!!.instructions.toList()
        val falseIdx = code.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString() == "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
        }
        if (falseIdx < 0) throw PatchException("Disable video autoplay: Boolean.FALSE anchor not found in $ownerType->${target.name}")
        val offEnumIdx = (falseIdx + 1 until minOf(code.size, falseIdx + 8)).firstOrNull { idx ->
            code[idx].opcode == Opcode.SGET_OBJECT &&
                ((code[idx] as ReferenceInstruction).reference as? FieldReference)?.type == mut.returnType
        } ?: throw PatchException("Disable video autoplay: OFF enum constant not found in $ownerType->${target.name}")
        val hasExpectedBranch = (falseIdx + 1 until offEnumIdx).any { code[it].opcode == Opcode.IF_EQZ }
        if (!hasExpectedBranch) {
            throw PatchException("Disable video autoplay: expected IF_EQZ between Boolean.FALSE and OFF enum in $ownerType->${target.name}")
        }
        val offEnum = (code[offEnumIdx] as ReferenceInstruction).reference as FieldReference

        if (mut.implementation!!.registerCount - 1 < 1) {
            throw PatchException("Disable video autoplay: insufficient local registers in $ownerType->${target.name}")
        }
        val first = code.first()
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $UI_TWEAKS->shouldDisableVideoAutoplay()Z
                move-result v0
                if-eqz v0, :zaxor_stock_autoplay
                sget-object v0, ${offEnum.definingClass}->${offEnum.name}:${offEnum.type}
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_stock_autoplay", first),
        )

        markZaxorPatched("disableVideoAutoplayPatched")
    }
}
