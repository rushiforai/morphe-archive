package app.template.patches.playz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_PLAYZ_TV_26
import app.template.patches.shared.addInstructionsAfterSuperInit
import app.template.patches.shared.patching.receiverRegisterOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * PlayZ TV 2.6 - pin categories to the top of the Category section, at runtime, from the app.
 *
 * Issue #52, ported from Playfy TV. Every anchor below was read off THIS app's disassembly;
 * the notes say what was found, because two of PlayZ's shapes are different from the apps
 * before it.
 *
 * Anchors, verified against PlayZ TV 2.6 (versionCode 10):
 *
 *   1. ProApplication entry -> in 2.6 `onCreate` is native (the whole app shell moved into
 *      libmvprotect.so), so the init + useProfile(2) call goes into an ADDED
 *      `attachBaseContext(Context)` override instead: it runs on the same once-per-process
 *      window, before `onCreate`, and the base Context is already attached there.
 *      Adding a new Java method is unaffected by nativization.
 *   2. oc.b.<init>(Context,String,String) -> seeAdapter(this)
 *   3. oc.b.h(List)                    -> onSubmitList(this, list), the one place every submit
 *                                         and every filter funnels through
 *   4. oc.d.e(t4.w0;I)                 -> bindRow(holder, item) after both casts
 *   5. oc.d.e(t4.w0;I)                 -> decorate(title) after the title setText
 *
 * Why this is not a copy of SK Tech:
 *
 *   - The category model is yc.b, not yc.g. yc.g is the model of the adapter's OTHER bind
 *     branch (holder oc.l, seen first in the method) which is a different screen entirely.
 *     Getting this wrong would compile, apply, and pin nothing.
 *   - The list lives in a FINAL ArrayList that the adapter mutates in place, and the app
 *     appends a null row to it for a loading spinner. There is no field to write, so the sort
 *     goes through the app's own h(List).
 *   - There is no notifyDataSetChanged anywhere in this dex: the adapter base is a local class
 *     and the refresh is adapter.a.b(). The extension handles that by name, not from here.
 */
private const val PINS = "app/template/extension/playfy/Pins"

private fun ReferenceInstruction.methodRef() = reference as? MethodReference
private fun ReferenceInstruction.fieldRef() = reference as? FieldReference

/** Application entry. One no-argument onCreate in ProApplication — native in 2.6. */
private object PlayZAppCreateFingerprint : Fingerprint(
    definingClass = "Lcom/playz/tv/app/ProApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `oc.b.<init>(Context,String,String)V` - the adapter base's constructor.
 *
 * The hook registers the adapter itself, where `this` IS the adapter. Both oc.d constructors
 * chain here, so the category adapter and the one beside it are both registered, and the hook
 * that sorts passes the adapter it was called on anyway.
 */
private object PlayZAdapterInitFingerprint : Fingerprint(
    definingClass = "Loc/b;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

/**
 * `oc.b.h(Ljava/util/List;)V` - the adapter's own setter.
 *
 * Every submit goes through here: the category constructor calls it, the filter calls it twice,
 * and the second adapter subclass calls it too. The body clears the field, copies the argument
 * in, and appends a null loading row, which is why the sort must run on the argument and not
 * on the field afterwards.
 */
private object PlayZAdapterSetListFingerprint : Fingerprint(
    definingClass = "Loc/b;",
    name = "h",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)

/**
 * `oc.d.e(t4.w0;I)V` - the row bind of both adapter modes.
 *
 * Pinned to the defining class on purpose: `d(ViewHolder,int)` exists on every adapter in the
 * dex. The two casts below are then used to prove which branch was reached, rather than
 * trusting a switch value.
 */
private object PlayZCategoryBindFingerprint : Fingerprint(
    definingClass = "Loc/d;",
    name = "e",
    returnType = "V",
    parameters = listOf("Lt4/w0;", "I"),
)

@Suppress("unused")
val pinCategoriesPatch = bytecodePatch(
    name = "Pin favourite categories to the top",
    description = "Long-press categories to pin, reorder or unpin them. Your order is saved.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)
    extendWith("extensions/playfy.mpe")

    execute {
        check(
            packageMetadata.packageName == "com.playz.tv" &&
                packageMetadata.versionName == "2.6" && packageMetadata.versionCode == "10"
        ) { "Unsupported PlayZ TV build for the category pinning patch." }

        // ---- 0. entry point + no-op on a second application --------------------------------
        // PlayZ 2.6 builds differ in whether ProApplication.onCreate is Java or native. This
        // patch does not edit onCreate: it initializes Pins from an attachBaseContext override,
        // which runs first in either variant. Treat that exact method as the idempotency marker,
        // but only when both of our calls are present; an unrelated app override must not silently
        // turn this patch into a no-op.
        val owner = mutableClassDefBy("Lcom/playz/tv/app/ProApplication;")
        val existingEntry = owner.methods.firstOrNull {
            it.name == "attachBaseContext" && it.returnType == "V" &&
                it.parameterTypes == listOf("Landroid/content/Context;")
        }
        if (existingEntry != null) {
            val refs = existingEntry.implementation?.instructions.orEmpty().mapNotNull {
                (it as? ReferenceInstruction)?.reference as? MethodReference
            }
            val hasInit = refs.any {
                it.definingClass == "Lapp/template/extension/playfy/Pins;" &&
                    it.name == "init" && it.parameterTypes == listOf("Landroid/content/Context;")
            }
            val hasProfile = refs.any {
                it.definingClass == "Lapp/template/extension/playfy/Pins;" &&
                    it.name == "useProfile" && it.parameterTypes == listOf("I")
            }
            if (hasInit && hasProfile) return@execute
            error("ProApplication already defines attachBaseContext without the Pins marker; refusing to skip or guess.")
        }

        // ---- 1. init + profile, once per process -------------------------------------------
        val entryArgs = listOf("Landroid/content/Context;").map {
            ImmutableMethodParameter(it, emptySet(), null)
        }
        val entry = ImmutableMethod(
            owner.type, "attachBaseContext", entryArgs, "V", 0x4, emptySet(), emptySet(),
            MutableMethodImplementation(3),
        ).toMutable()
        // super first: ContextWrapper.attachBaseContext installs the base Context that every
        // later getSharedPreferences/findViewById path dereferences. The invoke carries BOTH
        // registers — this (p0) and the base Context (p1); a non-static target needs them.
        entry.addInstructionsWithLabels(0, """
            invoke-super {p0, p1}, Lcom/playz/tv/app/ProApplication;->attachBaseContext(Landroid/content/Context;)V
            invoke-static {p0}, L$PINS;->init(Landroid/content/Context;)V
            const/4 v0, 0x2
            invoke-static {v0}, L$PINS;->useProfile(I)V
            return-void
        """.trimIndent())
        check(owner.methods.add(entry)) { "Cannot add ProApplication.attachBaseContext" }

        // ---- 2. register the adapter when it is built --------------------------------------
        PlayZAdapterInitFingerprint.method.addInstructionsAfterSuperInit(
            "invoke-static {p0}, L$PINS;->seeAdapter(Ljava/lang/Object;)V",
        )

        // ---- 3. sort on the way into the adapter -------------------------------------------
        //
        // The hook sits at the very top of h(List), before the body copies the list into the
        // adapter's own ArrayList. The argument is p1 and it is replaced, so the copy the app
        // makes a few instructions later is the sorted one. `this` is p0 and is passed with it,
        // which is what makes the re-submit go to the adapter the user is looking at.
        //
        // Registers: this method declares 3 (.registers 3) and the hook writes nothing but p1,
        // so no frame is widened and no scratch register is borrowed.
        PlayZAdapterSetListFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, L$PINS;->onSubmitList(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )

        // ---- 4 + 5. the category rows ------------------------------------------------------
        val bind = PlayZCategoryBindFingerprint.method
        val row = bind.instructions.toList()

        // The category branch is the one that casts the holder to oc.c and its model to yc.b:
        // the other branch casts oc.l and yc.g. Both casts must be present before this patch
        // writes anything, because the row hook is inside that branch and nowhere else.
        val holderIdx = row.indexOfFirst { i ->
            val t = (i as? ReferenceInstruction)?.reference?.toString()
            t == "Loc/c;" && i.opcode == Opcode.CHECK_CAST
        }
        val modelIdx = row.indexOfFirst { i ->
            val t = (i as? ReferenceInstruction)?.reference?.toString()
            t == "Lyc/b;" && i.opcode == Opcode.CHECK_CAST
        }
        check(holderIdx >= 0 && modelIdx >= 0) {
            "PlayZ's category bind branch (oc.c + yc.b) was not found in oc.d;->e; " +
                "refusing to patch a screen this patch cannot name."
        }

        // The title setText in that branch: the first TextView.setText after the model cast. The
        // holder is p1 and the view is in a register; the instruction is read back for its register
        // rather than assumed.
        val setTextIdx = row.indices.firstOrNull { i ->
            if (i <= modelIdx) return@firstOrNull false
            val m = (row[i] as? ReferenceInstruction)?.methodRef()
            m != null && m.definingClass == "Landroid/widget/TextView;" && m.name == "setText" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;")
        }
        check(setTextIdx != null) {
            "Could not find the category title setText in oc.d;->e; refusing to patch."
        }
        val titleRegNo = receiverRegisterOf(row[setTextIdx!!])
            ?: error("The title setText is not a five-register invoke; refusing to guess a view.")
        check(titleRegNo <= 15) {
            "The title setText reads register v$titleRegNo; this hook stays in the low range on " +
                "purpose. Refusing to patch rather than widen a register frame."
        }
        val titleReg = "v$titleRegNo"

        // Insert the later hook first so the earlier index stays valid.
        bind.addInstructions(
            setTextIdx + 1,
            "invoke-static {$titleReg}, L$PINS;->decorate(Landroid/view/View;)V",
        )
        bind.addInstructions(
            maxOf(holderIdx, modelIdx) + 1,
            "invoke-static {p1, p2}, L$PINS;->bindRow(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
