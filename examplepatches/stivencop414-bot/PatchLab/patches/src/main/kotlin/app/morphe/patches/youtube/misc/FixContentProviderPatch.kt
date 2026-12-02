package app.morphe.patches.youtube.misc

import app.morphe.patcher.Fingerprint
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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STRIP_HELPER_NAME = "patchlab_stripNullEntries"

internal object ContentProviderPutAllFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/ContentResolver;", "[Ljava/lang/String;"),
    strings = listOf(
        "Cursor read incomplete (ContentProvider dead?)",
        "ContentProvider query returned null cursor",
    ),
)

@Suppress("unused")
val fixContentProviderNullCrashPatch = patch(
    name = "Fix ContentProvider null map crash",
    description = "Strips null keys and values from ContentProvider flag maps before `ConcurrentMap.putAll` " +
        "to avoid startup `NullPointerException` crashes on some ROMs.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        val method = ContentProviderPutAllFingerprint.method
        val ownerClass = ContentProviderPutAllFingerprint.classDef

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
}
