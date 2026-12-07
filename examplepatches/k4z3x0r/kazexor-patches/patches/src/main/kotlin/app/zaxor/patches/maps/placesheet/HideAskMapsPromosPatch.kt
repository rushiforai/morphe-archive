package app.zaxor.patches.maps.placesheet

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
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val UI_TWEAKS = "Lapp/zaxor/extension/maps/MapsMapUiTweaks;"

/**
 * Disables Ask Maps / GenAI search opt-in promos by gating the `gen_ai_search_opt_in`
 * eligibility getter structurally across Google Maps releases.
 */
@Suppress("unused")
val hideAskMapsPromosPatch = bytecodePatch(
    name = "Hide Ask Maps & Gemini search promos",
    description = "Disables Ask Maps and generative AI search opt-in prompts inside Google Maps. " +
        "Live-toggleable in Customization and respects Master Pause.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        var optInField: FieldReference? = null
        classDefForEach { cls ->
            if (optInField != null || ownExtensionClass(cls.type)) return@classDefForEach
            if (cls.staticFields.count() < 50) return@classDefForEach
            val ins = cls.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
                ?: return@classDefForEach
            for (i in ins.indices) {
                if (ins[i].opcode == Opcode.CONST_STRING &&
                    ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == "gen_ai_search_opt_in"
                ) {
                    val sput = (i + 1 until minOf(ins.size, i + 6)).firstOrNull { ins[it].opcode == Opcode.SPUT_OBJECT }
                    if (sput != null) {
                        optInField = (ins[sput] as ReferenceInstruction).reference as FieldReference
                        break
                    }
                }
            }
        }
        val keyField = optInField
            ?: throw PatchException("Hide Ask Maps: 'gen_ai_search_opt_in' preference key not found")

        val matches = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == keyField.definingClass) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || m.returnType != "Z") continue
                val ins = m.implementation?.instructions ?: continue
                if (ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == keyField.toString() }) {
                    matches += cls.type to m
                }
            }
        }
        val (ownerType, target) = matches.singleOrNull()
            ?: throw PatchException("Hide Ask Maps: expected 1 gen_ai_search_opt_in getter, found ${matches.size}")

        val mut = mutableClassDefBy(ownerType).methods.single {
            it.name == target.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val impl = mut.implementation!!
        if (impl.registerCount - 1 < 1) {
            throw PatchException("Hide Ask Maps: insufficient local registers in $ownerType->${target.name}")
        }
        val first = impl.instructions.first()
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $UI_TWEAKS->shouldHideAskMaps()Z
                move-result v0
                if-eqz v0, :zaxor_stock_ask_maps
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_stock_ask_maps", first),
        )

        markZaxorPatched("hideAskMapsPatched")
    }
}
