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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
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

        // Supports single-method resolver (26.44/26.47) AND split 2-method resolver (26.49+: M() -> L(account))
        data class ResolvedAutoplay(val ownerType: String, val syncMethod: Method, val optInMethod: Method)

        val singleMatches = mutableListOf<ResolvedAutoplay>()
        val splitMatches = mutableListOf<ResolvedAutoplay>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type) || cls.type == prefKey.definingClass) return@classDefForEach
            for (m in cls.methods) {
                if (m.name == "<clinit>" || m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) continue
                val ins = m.implementation?.instructions?.toList() ?: continue
                val readsPref = ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == prefKey.toString() }
                if (!readsPref) continue
                val readsOptIn = ins.any { it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString() == optInKey.toString() }
                if (readsOptIn) {
                    singleMatches += ResolvedAutoplay(cls.type, m, m)
                } else {
                    val helperCalls = ins.mapNotNull { i ->
                        val ref = (i as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                        if (ref.definingClass == cls.type && ref.returnType == m.returnType && ref.parameterTypes.size == 1) {
                            cls.methods.singleOrNull { hm ->
                                hm.name == ref.name && hm.returnType == ref.returnType &&
                                    hm.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString) &&
                                    hm.implementation?.instructions?.any { hi ->
                                        hi.opcode == Opcode.SGET_OBJECT &&
                                            (hi as ReferenceInstruction).reference.toString() == optInKey.toString()
                                    } == true
                            }
                        } else null
                    }.distinctBy { "${it.name}:${it.parameterTypes}" }
                    if (helperCalls.size == 1) {
                        splitMatches += ResolvedAutoplay(cls.type, m, helperCalls.single())
                    }
                }
            }
        }
        val resolved = singleMatches.singleOrNull()
            ?: splitMatches.singleOrNull()
            ?: throw PatchException("Disable video autoplay: expected 1 autoplay resolver, found single=${singleMatches.size} split=${splitMatches.size}")

        val mutClass = mutableClassDefBy(resolved.ownerType)
        val mutSync = mutClass.methods.single {
            it.name == resolved.syncMethod.name && it.parameterTypes.isEmpty() && it.returnType == resolved.syncMethod.returnType
        }
        val mutOptIn = mutClass.methods.single {
            it.name == resolved.optInMethod.name &&
                it.parameterTypes.map(CharSequence::toString) == resolved.optInMethod.parameterTypes.map(CharSequence::toString) &&
                it.returnType == resolved.optInMethod.returnType
        }
        val optInCode = mutOptIn.implementation!!.instructions.toList()
        val falseIdx = optInCode.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                (it as ReferenceInstruction).reference.toString() == "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
        }
        if (falseIdx < 0) throw PatchException("Disable video autoplay: Boolean.FALSE anchor not found in ${resolved.ownerType}->${mutOptIn.name}")
        val offEnumIdx = (falseIdx + 1 until minOf(optInCode.size, falseIdx + 8)).firstOrNull { idx ->
            optInCode[idx].opcode == Opcode.SGET_OBJECT &&
                ((optInCode[idx] as ReferenceInstruction).reference as? FieldReference)?.type == mutSync.returnType
        } ?: throw PatchException("Disable video autoplay: OFF enum constant not found in ${resolved.ownerType}->${mutOptIn.name}")
        val hasExpectedBranch = (falseIdx + 1 until offEnumIdx).any { optInCode[it].opcode == Opcode.IF_EQZ }
        if (!hasExpectedBranch) {
            throw PatchException("Disable video autoplay: expected IF_EQZ between Boolean.FALSE and OFF enum in ${resolved.ownerType}->${mutOptIn.name}")
        }
        val offEnum = (optInCode[offEnumIdx] as ReferenceInstruction).reference as FieldReference

        fun hookReturnOff(m: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
            val paramSlots = 1 + m.parameterTypes.sumOf { s -> if (s.toString() == "J" || s.toString() == "D") 2 else 1 }
            if (m.implementation!!.registerCount - paramSlots < 1) {
                throw PatchException("Disable video autoplay: insufficient local registers in ${resolved.ownerType}->${m.name}")
            }
            val first = m.implementation!!.instructions.first()
            m.addInstructionsWithLabels(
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
        }

        hookReturnOff(mutSync)
        if (mutOptIn !== mutSync) {
            hookReturnOff(mutOptIn)
        }

        markZaxorPatched("disableVideoAutoplayPatched")
    }
}
