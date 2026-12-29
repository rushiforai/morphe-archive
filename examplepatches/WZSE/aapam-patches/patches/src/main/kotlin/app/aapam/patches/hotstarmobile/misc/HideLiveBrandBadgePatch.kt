package app.aapam.patches.hotstarmobile.misc

import app.aapam.patches.hotstarmobile.shared.Constants
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val WATCH_CONFIG_PROTO = "Lcom/hotstar/ui/model/feature/watch/WatchConfig;"

private object MobileLiveInfoBrandToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("BffLiveInfo(liveDisplayText=", ", statusBadge="),
)

@Suppress("unused")
val hideMobileLiveBrandBadgePatch = patch(
    name = "Hide live brand badge",
    description = "Hides the JioHotstar and LIVE logo overlay during live matches on mobile.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_MOBILE)
    category("Mobile")

    execute {
        // 1. Force WatchConfig.getLiveLogoEnabled() callers to receive false.
        classDefForEach { classDef ->
            if (classDef.type.startsWith(WATCH_CONFIG_PROTO.dropLast(1))) return@classDefForEach
            val hasCall = classDef.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == WATCH_CONFIG_PROTO && ref.name == "getLiveLogoEnabled"
                } == true
            }
            if (!hasCall) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val sites = mutableListOf<Int>()
                for (idx in insns.indices) {
                    val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == WATCH_CONFIG_PROTO && ref.name == "getLiveLogoEnabled") {
                        val moveIdx = (idx + 1..minOf(idx + 3, insns.lastIndex))
                            .firstOrNull { insns[it].opcode == Opcode.MOVE_RESULT }
                        if (moveIdx != null) sites.add(moveIdx)
                    }
                }
                for (moveIdx in sites.asReversed()) {
                    val reg = method.getInstruction<OneRegisterInstruction>(moveIdx).registerA
                    val zeroInsn = if (reg < 16) {
                        BuilderInstruction11n(Opcode.CONST_4, reg, 0)
                    } else {
                        BuilderInstruction21s(Opcode.CONST_16, reg, 0)
                    }
                    method.replaceInstruction(moveIdx, zeroInsn)
                }
            }
        }

        // 2. Clear liveDisplayText (p1) and statusBadge (p8) in BffLiveInfo.<init>
        //    (concurrency/views fields stay untouched so the view counter remains visible if enabled).
        val liveInfoClass = mutableClassDefBy(MobileLiveInfoBrandToStringFingerprint.classDef)
        val liveInfoCtor = liveInfoClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes.size == 8 &&
                it.parameterTypes[0] == "Ljava/lang/String;" &&
                it.parameterTypes[7] == "Lcom/hotstar/bff/models/common/BffIllustration;"
        } ?: error("BffLiveInfo constructor not found in ${liveInfoClass.type}")

        val ctorP0 = liveInfoCtor.p0Register
        liveInfoCtor.addInstructions(
            0,
            listOf(
                BuilderInstruction21c(Opcode.CONST_STRING, ctorP0 + 1, ImmutableStringReference("")),
                BuilderInstruction11n(Opcode.CONST_4, 0, 0),
                BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, ctorP0 + 8, 0),
            ),
        )

        // 3. Force liveLogo enum arg to its default/none constant in the live-logo Compose widgets.
        classDefForEach { classDef ->
            val hasTag = classDef.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "tag_live_text_on_logo_and_concurrency_widget"
                } == true
            }
            if (!hasTag) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                if (method.returnType != "V" || method.parameterTypes.size < 5) continue
                val insns = method.implementation?.instructions?.toList() ?: continue
                val strings = insns.mapNotNull { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.toSet()
                val liveLogoType = method.parameterTypes[0]
                if (!liveLogoType.startsWith("L")) continue
                val defaultEnumField = insns.firstNotNullOfOrNull { insn ->
                    if (insn.opcode != Opcode.SGET_OBJECT) return@firstNotNullOfOrNull null
                    val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: return@firstNotNullOfOrNull null
                    if (ref.definingClass == liveLogoType && ref.type == liveLogoType) ref else null
                } ?: continue
                val p0 = method.p0Register
                val patchInsns = buildList {
                    add(
                        BuilderInstruction21c(
                            Opcode.SGET_OBJECT,
                            p0,
                            ImmutableFieldReference(
                                defaultEnumField.definingClass,
                                defaultEnumField.name,
                                defaultEnumField.type,
                            ),
                        ),
                    )
                    if ("{concurrency}" in strings && "{views}" in strings) {
                        // JioHotstar variant: p4 = liveDisplayText, p5 = statusBadge
                        if (method.parameterTypes.size >= 5 && method.parameterTypes[4] == "Ljava/lang/String;") {
                            add(BuilderInstruction21c(Opcode.CONST_STRING, p0 + 4, ImmutableStringReference("")))
                        }
                        if (method.parameterTypes.size >= 6 &&
                            method.parameterTypes[5] == "Lcom/hotstar/bff/models/common/BffIllustration;"
                        ) {
                            add(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
                            add(BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, p0 + 5, 0))
                        }
                    } else if (method.parameterTypes.size >= 3 && method.parameterTypes[2] == "Ljava/lang/String;") {
                        // Standard variant: p2 = liveDisplayText
                        add(BuilderInstruction21c(Opcode.CONST_STRING, p0 + 2, ImmutableStringReference("")))
                    }
                }
                method.addInstructions(0, patchInsns)
            }
        }
    }
}
