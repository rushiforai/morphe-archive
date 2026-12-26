package app.morphe.patches.music.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STRIP_HELPER_NAME = "patchlab_music_stripNullEntries"

internal object MusicContentProviderPutAllFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/ContentResolver;", "[Ljava/lang/String;"),
    strings = listOf(
        "Cursor read incomplete (ContentProvider dead?)",
        "ContentProvider query returned null cursor",
    ),
)

internal object MusicComponentTreeStateLoopFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/litho/ComponentTree;",
    returnType = "V",
    strings = listOf("State update loop during layout detected. Most recent attribution: "),
)

@Suppress("unused")
val musicStabilityFixesPatch = patch(
    name = "Stability and startup fixes",
    description = "Fixes ContentProvider null-map ConcurrentMap.putAll crashes on startup (critical with " +
        "Morphe MicroG) and prevents Litho layout state-update loop crashes.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtubeMusic())

    execute {
        // 1. Strip null keys/values before ConcurrentMap.putAll during startup GServices/Phenotype loading.
        MusicContentProviderPutAllFingerprint.let { match ->
            val method = match.method
            val ownerClass = match.classDef
            val putAllIdx = method.indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_INTERFACE &&
                    getReference<MethodReference>()?.let {
                        it.definingClass == "Ljava/util/concurrent/ConcurrentMap;" && it.name == "putAll"
                    } == true
            }
            val putAllInstr = method.implementation?.instructions?.get(putAllIdx) as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected ConcurrentMap.putAll instruction in ${ownerClass.type}")
            val mapReg = putAllInstr.registerD

            if (ownerClass.methods.none { it.name == STRIP_HELPER_NAME }) {
                val helper = ImmutableMethod(
                    ownerClass.type,
                    STRIP_HELPER_NAME,
                    listOf(ImmutableMethodParameter("Ljava/util/Map;", null, null)),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(5),
                ).toMutable()
                helper.addInstructionsWithLabels(
                    0,
                    """
                        if-eqz p0, :cond_ret
                        invoke-interface { p0 }, Ljava/util/Map;->entrySet()Ljava/util/Set;
                        move-result-object v0
                        invoke-interface { v0 }, Ljava/util/Set;->iterator()Ljava/util/Iterator;
                        move-result-object v0
                        :loop
                        invoke-interface { v0 }, Ljava/util/Iterator;->hasNext()Z
                        move-result v1
                        if-eqz v1, :cond_ret
                        invoke-interface { v0 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                        move-result-object v1
                        check-cast v1, Ljava/util/Map${'$'}Entry;
                        invoke-interface { v1 }, Ljava/util/Map${'$'}Entry;->getKey()Ljava/lang/Object;
                        move-result-object v2
                        if-eqz v2, :remove
                        invoke-interface { v1 }, Ljava/util/Map${'$'}Entry;->getValue()Ljava/lang/Object;
                        move-result-object v2
                        if-nez v2, :loop
                        :remove
                        invoke-interface { v0 }, Ljava/util/Iterator;->remove()V
                        goto :loop
                        :cond_ret
                        return-void
                    """.trimIndent(),
                )
                ownerClass.methods.add(helper)
            }

            method.addInstructionsWithLabels(
                putAllIdx,
                "invoke-static/range { v$mapReg .. v$mapReg }, ${ownerClass.type}->$STRIP_HELPER_NAME(Ljava/util/Map;)V",
            )
        }

        // 2. Prevent fatal RuntimeException on Litho 50-iteration state update loops if debug flag is present.
        MusicComponentTreeStateLoopFingerprint.methodOrNull?.let { m ->
            val insns = m.instructions.toList()
            val msgIdx = insns.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    (it as? ReferenceInstruction)
                        ?.reference?.toString()?.startsWith("State update loop during layout detected.") == true
            }
            if (msgIdx >= 0) {
                val sgetIdx = (msgIdx + 1 until insns.size).firstOrNull {
                    insns[it].opcode == Opcode.SGET_BOOLEAN &&
                        insns[it].getReference<FieldReference>()?.type == "Z"
                }
                if (sgetIdx != null) {
                    val flagReg = (insns[sgetIdx] as OneRegisterInstruction).registerA
                    m.replaceInstruction(sgetIdx, "const/4 v$flagReg, 0x0")
                }
            }
        }
    }
}
