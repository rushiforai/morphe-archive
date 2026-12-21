package app.template.patches.falconcast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FALCONCAST
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PINS = "Lapp/template/extension/playfy/Pins;"

private object FalconCastAppCreateForPinsFingerprint : Fingerprint(
    definingClass = "Lcom/falconnew/live/app/ProApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

/** Shared list setter inherited by FalconCast's category and channel adapters. */
private object FalconCastBaseAdapterSetListFingerprint : Fingerprint(
    definingClass = "Lh7/b;",
    name = "k",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)

private object FalconCastCategoryBindFingerprint : Fingerprint(
    definingClass = "Lh7/f;",
    name = "e",
    returnType = "V",
    parameters = listOf("Lr4/z0;", "I"),
)

private fun ReferenceInstruction.methodReference() = reference as? MethodReference

/** Pin visible categories by their provider API identity. */
@Suppress("unused")
val falconCastPinCategoriesPatch = bytecodePatch(
    name = "Pin FalconCast categories",
    description = "Long-press a category to pin it, move it, or unpin it. The order is saved.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FALCONCAST)
    extendWith("extensions/playfy.mpe")

    execute {
        check(
            packageMetadata.packageName == "com.falconnew.live" &&
                packageMetadata.versionName == "4.3.4" &&
                packageMetadata.versionCode == "14",
        ) { "Category pinning is verified for FalconCast 4.3.4 (14) only." }

        val appCreate = FalconCastAppCreateForPinsFingerprint.method
        val setList = FalconCastBaseAdapterSetListFingerprint.method
        val bind = FalconCastCategoryBindFingerprint.method

        fun calls(method: com.android.tools.smali.dexlib2.iface.Method): Map<String, Int> =
            method.implementation?.instructions?.mapNotNull { instruction ->
                (instruction as? ReferenceInstruction)?.methodReference()
                    ?.takeIf { it.definingClass == PINS }
                    ?.name
            }?.groupingBy { it }?.eachCount() ?: emptyMap()

        val createCalls = calls(appCreate)
        val setterCalls = calls(setList)
        val bindCalls = calls(bind)
        val done = createCalls["init"] == 1 && createCalls["useProfile"] == 1 &&
            setterCalls["onSubmitList"] == 1 && bindCalls["bindRow"] == 1 && bindCalls["decorate"] == 1
        if (done) return@execute
        check(createCalls.isEmpty() && setterCalls.isEmpty() && bindCalls.isEmpty()) {
            "FalconCast category-pin hooks are partially present; use the stock 4.3.4 APK or a fully patched output."
        }

        // This central setter is used by the category fragment's first load, refresh, search,
        // and reset paths. It is also shared by the channel adapter, so Pins.onSubmitList's exact
        // q7.c model check is essential: non-category lists pass through unchanged.
        val setterInstructions = setList.instructions.toList()
        check(setList.implementation?.registerCount == 4 && setterInstructions.size > 20) {
            "Unexpected FalconCast shared adapter list setter; refusing to patch by offset."
        }
        val clearIndex = setterInstructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.methodReference()
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == "Ljava/util/ArrayList;" && ref.name == "clear" &&
                ref.returnType == "V" && ref.parameterTypes.isEmpty()
        }
        val addAllIndex = setterInstructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.methodReference()
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == "Ljava/util/ArrayList;" && ref.name == "addAll" &&
                ref.returnType == "Z" && ref.parameterTypes == listOf("Ljava/util/Collection;")
        }
        check(clearIndex >= 0 && addAllIndex > clearIndex) {
            "FalconCast adapter setter no longer clears/copies its list as verified."
        }
        // Give the extension both `this` and the incoming list. Using the app's own setter for
        // future reorders preserves its injected null selector row and selected-index bookkeeping.
        setList.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $PINS->onSubmitList(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )

        // Bind only real category rows. The type-2 selector holder returns before either cast;
        // q7.c.c is the verified unique API identity and q7.c.a is the displayed label.
        val bindInstructions = bind.instructions.toList()
        fun castIndex(type: String): Int {
            val found = bindInstructions.indices.filter { index ->
                val ref = (bindInstructions[index] as? ReferenceInstruction)?.reference
                bindInstructions[index].opcode == Opcode.CHECK_CAST && ref.toString() == type
            }
            check(found.size == 1) { "Expected one $type cast in FalconCast category row bind; found ${found.size}." }
            return found.single()
        }
        val modelCast = castIndex("Lq7/c;")
        val holderCast = castIndex("Lh7/e;")
        check(modelCast < holderCast) { "Unexpected FalconCast category bind order." }
        val titleTextViewLoads = bindInstructions.indices.filter { index ->
            val ref = (bindInstructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            bindInstructions[index].opcode == Opcode.IGET_OBJECT &&
                ref?.definingClass == "Lh7/e;" && ref.name == "v" &&
                ref.type == "Landroid/widget/TextView;"
        }
        check(titleTextViewLoads.size == 1) {
            "Expected one h7/e.v title-view load; found ${titleTextViewLoads.size}."
        }
        val titleViewLoad = bindInstructions[titleTextViewLoads.single()] as? TwoRegisterInstruction
            ?: throw PatchException("FalconCast category title-view load uses an unexpected instruction form.")
        val titleRegister = titleViewLoad.registerA
        val titleCalls = bindInstructions.indices.filter { index ->
            val ref = (bindInstructions[index] as? ReferenceInstruction)?.methodReference()
            val invoke = bindInstructions[index] as? Instruction35c
            bindInstructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == "Landroid/widget/TextView;" && ref.name == "setText" &&
                ref.returnType == "V" && ref.parameterTypes == listOf("Ljava/lang/CharSequence;") &&
                invoke?.registerCount == 2 && invoke.registerC == titleRegister
        }
        check(titleCalls.size == 1) {
            "Expected one setText call on FalconCast's category title view; found ${titleCalls.size}."
        }

        // Insert later hook first so the earlier bind hook retains its original instruction index.
        bind.addInstructions(
            titleCalls.single() + 1,
            "invoke-static {v$titleRegister}, $PINS->decorate(Landroid/view/View;)V",
        )
        bind.addInstructions(
            holderCast + 1,
            "invoke-static {p1, p2}, $PINS->bindRow(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // Initialize after Application.onCreate's superclass call and before FalconCast starts
        // its background checks. v0 is a free local in this verified 6-register method.
        val createInstructions = appCreate.instructions.toList()
        val superCall = createInstructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.methodReference()
            instruction.opcode == Opcode.INVOKE_SUPER && ref?.definingClass == "Landroid/app/Application;" &&
                ref.name == "onCreate" && ref.returnType == "V" && ref.parameterTypes.isEmpty()
        }
        check(superCall >= 0 && appCreate.implementation?.registerCount == 6) {
            "Unexpected FalconCast ProApplication.onCreate register/super-call shape."
        }
        appCreate.addInstructions(
            superCall + 1,
            """
                invoke-static {p0}, $PINS->init(Landroid/content/Context;)V
                const/16 v0, 0x8
                invoke-static {v0}, $PINS->useProfile(I)V
            """.trimIndent(),
        )
    }
}
