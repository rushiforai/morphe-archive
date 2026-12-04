package app.morphe.patches.youtube.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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

internal object ComponentTreeStateLoopFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/litho/ComponentTree;",
    returnType = "V",
    strings = listOf("State update loop during layout detected. Most recent attribution: "),
)

internal object StartupSplashAnimationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("ThemeColor"),
)

@Suppress("unused")
val stabilityAndStartupPatch = patch(
    name = "Stability and startup fixes",
    description = "Fixes ContentProvider null-map startup crashes, prevents Litho layout-loop crashes " +
        "(2026 Recap and animated Shorts), skips the launch splash animation, and bypasses forced app updates.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // 1. Strip null keys/values before ConcurrentMap.putAll during startup flag loading.
        ContentProviderPutAllFingerprint.let { match ->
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

        // 2. Prevent fatal RuntimeException on Litho 50-iteration state update loops (Recap / Shorts).
        ComponentTreeStateLoopFingerprint.let { match ->
            val m = match.method
            val insns = m.instructions.toList()
            val msgIdx = insns.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    (it as? ReferenceInstruction)
                        ?.reference?.toString()?.startsWith("State update loop during layout detected.") == true
            }
            if (msgIdx < 0) throw PatchException("Missing state loop attribution string")
            val sgetIdx = (msgIdx + 1 until insns.size).firstOrNull {
                insns[it].opcode == Opcode.SGET_BOOLEAN &&
                    insns[it].getReference<FieldReference>()?.type == "Z"
            } ?: throw PatchException("Missing state loop debug flag read")
            val flagReg = (insns[sgetIdx] as OneRegisterInstruction).registerA
            m.replaceInstruction(sgetIdx, "const/4 v$flagReg, 0x0")
        }

        // 3. Skip in-app Rive/Lottie startup splash animation for faster cold starts.
        StartupSplashAnimationFingerprint.method.returnEarly()

        // 4. Bypass forced app update routing and auto-close NewVersionAvailableActivity if launched.
        ForcedUpgradeRoutingFingerprint.method.apply {
            val stringIndex = indexOfFirstStringInstructionOrThrow("show_force_upgrade")
            val branchIndex = indexOfFirstInstructionOrThrow(stringIndex) { opcode == Opcode.IF_GEZ }
            if (branchIndex - stringIndex > 2) {
                throw PatchException("Unexpected code after the forced upgrade version check in $definingClass->$name")
            }
            val upToDate = getInstruction<BuilderOffsetInstruction>(branchIndex).target
            replaceInstruction(branchIndex, BuilderInstruction30t(Opcode.GOTO_32, upToDate))
        }

        NewVersionActivityOnCreateFingerprint.method.apply {
            val superOnCreateIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_SUPER && getReference<MethodReference>()?.name == "onCreate"
            }
            if (implementation!!.registerCount - 2 < 1) {
                throw PatchException("$definingClass->$name has no free local register")
            }
            addInstructionsWithLabels(
                superOnCreateIndex + 1,
                """
                    invoke-virtual { p0 }, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
                    move-result-object p1
                    if-eqz p1, :finish
                    const-string v0, "forward_intent"
                    invoke-virtual { p1, v0 }, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;
                    move-result-object p1
                    if-eqz p1, :finish
                    check-cast p1, Landroid/content/Intent;
                    invoke-virtual { p0, p1 }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
                    :finish
                    invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                    return-void
                """.trimIndent(),
            )
        }
    }
}
