package app.aapam.patches.hotstarmobile.misc

import app.aapam.patches.hotstarmobile.shared.Constants
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private object MobileLiveInfoToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("BffLiveInfo(liveDisplayText=", ", concurrencyDisplayText="),
)

private object MobileCompactConcurrencyComposableFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroidx/compose/runtime/b;", "I"),
    strings = listOf("concurrencyDisplayText", "liveDisplayText", "eye"),
)

@Suppress("unused")
val hideMobileLiveViewCounterPatch = patch(
    name = "Hide live view counter",
    description = "Hides the live viewer count during live matches on mobile.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_MOBILE)
    category("Mobile")

    execute {
        // 1. Clear concurrency/views text and pattern fields in BffLiveInfo.<init>
        //    (liveDisplayText p1 and statusBadge p8 stay untouched so LIVE badge remains visible).
        val liveInfoClass = mutableClassDefBy(MobileLiveInfoToStringFingerprint.classDef)
        val liveInfoCtor = liveInfoClass.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes.size == 8 &&
                it.parameterTypes[0] == "Ljava/lang/String;" &&
                it.parameterTypes[1] == "Ljava/lang/String;" &&
                it.parameterTypes[2] == "I" &&
                it.parameterTypes[4] == "Ljava/lang/String;" &&
                it.parameterTypes[5] == "Ljava/lang/String;" &&
                it.parameterTypes[6] == "Ljava/lang/String;"
        } ?: error("BffLiveInfo constructor not found in ${liveInfoClass.type}")

        val ctorP0 = liveInfoCtor.p0Register
        val emptyStr = ImmutableStringReference("")
        liveInfoCtor.addInstructions(
            0,
            listOf(
                BuilderInstruction21c(Opcode.CONST_STRING, ctorP0 + 2, emptyStr),
                BuilderInstruction21c(Opcode.CONST_STRING, ctorP0 + 5, emptyStr),
                BuilderInstruction21c(Opcode.CONST_STRING, ctorP0 + 6, emptyStr),
                BuilderInstruction21c(Opcode.CONST_STRING, ctorP0 + 7, emptyStr),
            ),
        )

        // 2. Skip rendering the compact eye + viewer-count composable.
        MobileCompactConcurrencyComposableFingerprint.matchOrNull()?.method?.returnEarly()

        // 3. Also ensure standalone view-counter display helpers receiving concurrency strings
        //    don't leak formatted "{concurrency}" / "{views}" text when invoked outside BffLiveInfo.
        classDefForEach { classDef ->
            val hasTag = classDef.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "tag_views_count"
                } == true
            }
            if (!hasTag) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                if (method.returnType != "V" || method.parameterTypes.size < 9) continue
                val strings = method.implementation?.instructions?.mapNotNull { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                }?.toSet() ?: continue
                if ("{concurrency}" in strings && "{views}" in strings) {
                    // Verified parameter mapping for the JioHotstar live logo + concurrency composable:
                    // p0 = liveLogo, p1 = concurrencyDisplayText, p2 = concurrencyPattern,
                    // p3 = viewsDisplayText/viewsPattern, p4 = liveDisplayText, p5 = statusBadge
                    val p0 = method.p0Register
                    val clearExtra = buildList {
                        if (method.parameterTypes[1] == "Ljava/lang/String;") {
                            add(BuilderInstruction21c(Opcode.CONST_STRING, p0 + 1, emptyStr))
                        }
                        if (method.parameterTypes[2] == "Ljava/lang/String;") {
                            add(BuilderInstruction21c(Opcode.CONST_STRING, p0 + 2, emptyStr))
                        }
                        if (method.parameterTypes[3] == "Ljava/lang/String;") {
                            add(BuilderInstruction21c(Opcode.CONST_STRING, p0 + 3, emptyStr))
                        }
                    }
                    if (clearExtra.isNotEmpty()) {
                        method.addInstructions(0, clearExtra)
                    }
                }
            }
        }
    }
}
