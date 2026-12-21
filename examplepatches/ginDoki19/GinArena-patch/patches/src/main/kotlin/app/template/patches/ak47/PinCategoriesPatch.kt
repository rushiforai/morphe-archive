package app.template.patches.ak47

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.template.patches.shared.Constants.COMPATIBILITY_AK47
import app.template.patches.shared.addInstructionsAfterSuperInit
import app.template.patches.shared.patching.alreadyPatched
import app.template.patches.shared.patching.receiverRegisterOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * AK47 Sports 1.7 (versionCode 8) - pin categories to the top of the Category section,
 * at runtime, from the app.
 *
 * The issue #52 feature, ported through the SK Tech shape because AK47's Categories screen
 * has the same defining trait: the fragment writes the list straight into the adapter's
 * field, there is no submitList anywhere, and the adapter is built with a copy of the list
 * already inside it. Every anchor below was read off THIS app's disassembly:
 *
 *   1. ProApplication.onCreate()V        -> init(Context) + useProfile(7)
 *   2. p5/b.<init>(Context, Lv5/d, ArrayList, Z) -> seeAdapter after super, prime + settle
 *      before the final return (the ctor copies the list into field `f`, so prime sorts
 *      what the first screen draws).
 *   3. every iput of p5/b->f:Ljava/util/ArrayList; (v5/d.d x1, v5/e.f x2, v5/e.i x1;
 *      p5/b.<init> excluded and covered by prime) -> onSubmitForWrite, so a reload sorts too.
 *   4. p5/b.d(Lt4/z0;I)V               -> bindRow after the model read, decorate after the
 *      title setText.
 *
 * Profile 7 in Pins.useProfile carries this app's names: model `w5.b` (field `a` is the
 * display name and the only stable identity, `b` is the logo URL), list field `f`, holder
 * `p5/a` with card `u` and title `v`.
 */
private const val PINS = "app/template/extension/playfy/Pins"

/** The category adapter and the list field it draws from. */
private const val AK47_ADAPTER = "p5/b"
private const val AK47_ADAPTER_LIST = "f"

/** One `iput-object` that replaces the adapter's list: where it is, and how to reopen it. */
private class WriteSite(
    val owner: String,
    val name: String,
    val params: List<CharSequence>,
    val index: Int,
)

private fun ReferenceInstruction.methodRef() = reference as? MethodReference
private fun ReferenceInstruction.fieldRef() = reference as? FieldReference

/** Application entry point. One `onCreate` with a Java body in ProApplication. */
private object Ak47AppCreateFingerprint : Fingerprint(
    definingClass = "Lapp/aksports/live/app/ProApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `p5/b.<init>(Context, Lv5/d, ArrayList, Z)V` - the category adapter's constructor.
 *
 * The hook registers the adapter itself (`seeAdapter`) and primes the list it was built
 * with. The constructor copies its ArrayList argument into field `f`, so the copy - not
 * the argument - is what the first screen draws, and prime runs after that write.
 */
private object Ak47CategoryAdapterInitFingerprint : Fingerprint(
    definingClass = "Lp5/b;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lv5/d;", "Ljava/util/ArrayList;", "Z"),
)

/**
 * `p5/b.d(Lt4/z0;I)V` - the category row bind.
 *
 * The filter casts the holder to `p5/a` exactly once in this method, which pins both the
 * method (a `d(ViewHolder,int)` exists on every adapter in the dex) and the branch.
 */
private object Ak47CategoryBindFingerprint : Fingerprint(
    definingClass = "Lp5/b;",
    name = "d",
    returnType = "V",
    parameters = listOf("Lt4/z0;", "I"),
    filters = listOf(
        checkCast("Lp5/a;"),
    ),
)

@Suppress("unused")
val pinCategoriesPatch = bytecodePatch(
    name = "Pin favourite categories to the top",
    description = "Long-press categories to pin, reorder or unpin them. Your order is saved.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AK47)
    extendWith("extensions/playfy.mpe")

    execute {
        check(
                packageMetadata.packageName == "app.aksports.live" &&
                packageMetadata.versionName == "1.7" && packageMetadata.versionCode == "8"
        ) { "Unsupported AK47 build for the category pinning patch." }

        // ---- 0. no-op on a second application ---------------------------------------------
        // Re-running a bundle over its own output, and adding one patch to an already-patched
        // APK, are both normal workflows: neither should abort over work that is already done.
        val onCreate = Ak47AppCreateFingerprint.method
        if (alreadyPatched(onCreate, PINS)) return@execute

        // ---- 1. tell the extension which app it is inside ---------------------------------
        //
        // One integer, no strings. The per-app names live in the extension as constants
        // (Pins.useProfile); profile 7 is AK47's. ProApplication.onCreate declares
        // `.registers 2` with only `this` as a parameter, so v0 is the one local and is free
        // here; onCreate's own body redefines it with move-result-object afterwards.
        onCreate.addInstructions(
            0,
            """
                invoke-static {p0}, L$PINS;->init(Landroid/content/Context;)V
                const/4 v0, 0x7
                invoke-static {v0}, L$PINS;->useProfile(I)V
            """.trimIndent(),
        )

        // ---- 2. register the adapter when it is built --------------------------------------
        //
        // The Categories fragment writes the list into the adapter's field after the adapter
        // exists, so the list hook has no adapter to pass. Registering it here, where `this`
        // IS the adapter, costs no registers and cannot name the wrong object.
        val adapterInit = Ak47CategoryAdapterInitFingerprint.method
        adapterInit.addInstructionsAfterSuperInit(
            "invoke-static {p0}, L$PINS;->seeAdapter(Ljava/lang/Object;)V",
        )
        // Prime sorts the list the constructor copied into `f` before the first row is drawn.
        // It goes BEFORE the final return-void: appending after it is legal dex that never
        // executes, which is how this call has been silently dead in a earlier port.
        val ctorInsns = adapterInit.instructions.toList()
        val lastReturn = ctorInsns.indexOfLast { i -> i.opcode == Opcode.RETURN_VOID }
        check(lastReturn >= 0) {
            "The category adapter constructor has no return-void; refusing to guess where to prime."
        }
        adapterInit.addInstructions(
            lastReturn,
            "invoke-static {p0}, L$PINS;->primeAdapter(Ljava/lang/Object;)V",
        )
        // Settle re-checks the order once the view has laid out and re-sorts if it is wrong.
        // Posted, one shot, and a no-op when nothing is pinned.
        adapterInit.addInstructions(
            lastReturn,
            "invoke-static {p0}, L$PINS;->settle(Ljava/lang/Object;)V",
        )

        // ---- 3. hook every place that replaces the adapter's list --------------------------
        //
        // There is no setter: the fragment and the view-model build a fresh ArrayList and
        // assign it straight to `Lp5/b;->f`. Hooking only the initial parse would sort a cold
        // open and leave every reload - search, provider refresh, view-model hand-off - back
        // in the provider's order. Rather than name each method and wait for the next version
        // to add one, this walks every class in the dex and hooks each assignment to the
        // field. What is found is checked against the audit below; a different set means this
        // build moves its list around in ways the audit did not see, and the patch refuses.
        val adapterType = "L$AK47_ADAPTER;"
        val writes = mutableListOf<WriteSite>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val insns = runCatching { method.instructions.toList() }.getOrNull() ?: continue
                insns.forEachIndexed { index, insn ->
                    val field = (insn as? ReferenceInstruction)?.fieldRef() ?: return@forEachIndexed
                    if (insn.opcode == Opcode.IPUT_OBJECT &&
                        field.definingClass == adapterType &&
                        field.name == AK47_ADAPTER_LIST &&
                        field.type == "Ljava/util/ArrayList;"
                    ) {
                        writes += WriteSite(classDef.type, method.name, method.parameterTypes, index)
                    }
                }
            }
        }
        check(writes.isNotEmpty()) {
            "Found no writes to $adapterType->$AK47_ADAPTER_LIST; refusing to patch a screen " +
                "whose reload path cannot be found."
        }
        // Audited on 1.7: v5/d.d (view-model hand-off), v5/e.f twice (reload/search), v5/e.i
        // (the JSON payload parse) - and p5/b.<init>, which is excluded rather than hooked:
        // the adapter assigns its own list while it is still being built, which is exactly
        // what primeAdapter() sorts once the constructor finishes.
        val audited = setOf("Lp5/b;-><init>", "Lv5/d;->d", "Lv5/e;->f", "Lv5/e;->i")
        val hookable = writes.filterNot { it.name == "<init>" }
        val found = writes.map { "${it.owner}->${it.name}" }.distinct()
        check(found.all { it in audited }) {
            "The adapter list is written from ${found.filter { it !in audited }}, which this patch " +
                "has not been audited against (1.7 writes it from ${audited.sorted()}). Refusing " +
                "to patch rather than sort some of the reload paths and not others."
        }
        // One pass per method, deepest index first so an insertion cannot move a site still to do.
        hookable.groupBy { Triple(it.owner, it.name, it.params) }.forEach { (key, sites) ->
            val (owner, name, params) = key
            val mutable = mutableClassDefBy(owner).methods.firstOrNull {
                it.name == name && it.parameterTypes.toList() == params
            } ?: error("Could not reopen $owner->$name; refusing to patch a guess.")
            for (site in sites.sortedByDescending { it.index }) {
                val store = mutable.instructions.toList()[site.index] as? TwoRegisterInstruction
                    ?: error(
                        "The adapter list write in $owner->$name is not a plain two-register store; " +
                            "refusing to patch a guess.",
                    )
                val valueReg = store.registerA
                val adapterReg = store.registerB
                check(valueReg <= 15 && adapterReg <= 15) {
                    "The adapter list write in $owner->$name uses registers v$valueReg/v$adapterReg; " +
                        "this hook keeps to the low range on purpose."
                }
                // The typed overload is mandatory: the field is declared Ljava/util/ArrayList;,
                // and the generic onSubmitList would leave Ljava/util/List; in the register,
                // which ART rejects at class load.
                mutable.addInstructionsAtControlFlowLabel(
                    site.index,
                    """
                        invoke-static {v$adapterReg, v$valueReg}, L$PINS;->onSubmitForWrite(Ljava/lang/Object;Ljava/util/List;)Ljava/util/ArrayList;
                        move-result-object v$valueReg
                    """.trimIndent(),
                )
            }
        }

        // ---- 4. the category row -----------------------------------------------------------
        val bind = Ak47CategoryBindFingerprint.method
        val row = bind.instructions.toList()

        // 4a: the model read. `iget-object v0, p2, Lw5/b;->a` - p2 already holds the model
        //     (the position int was overwritten by ArrayList.get) and p1 the row holder.
        val modelIdx = row.indexOfFirst { i ->
            val f = (i as? ReferenceInstruction)?.fieldRef()
            f != null && f.definingClass == "Lw5/b;" && f.name == "a" &&
                f.type == "Ljava/lang/String;"
        }
        check(modelIdx >= 0) {
            "Could not find the category model read (Lw5/b->a) in Lp5/b;->d; refusing to patch."
        }

        // 4b: the title setText, the first one after the model read. The method sets the icon
        //     image afterwards; anchoring after the model read keeps this off the wrong call.
        val setTextIdx = row.indices.firstOrNull { i ->
            if (i <= modelIdx) return@firstOrNull false
            val m = (row[i] as? ReferenceInstruction)?.methodRef()
            m != null && m.definingClass == "Landroid/widget/TextView;" && m.name == "setText" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;")
        }
        check(setTextIdx != null) {
            "Could not find the category title setText in Lp5/b;->d; refusing to patch."
        }
        val titleRegNo = receiverRegisterOf(row[setTextIdx!!])
            ?: error("The title setText is not a five-register invoke; refusing to guess a view.")
        check(titleRegNo <= 15) {
            "The title setText reads register v$titleRegNo; this hook stays in the low range on " +
                "purpose. Refusing to patch rather than widen a register frame."
        }

        // Insert the later hook first so the earlier index stays valid.
        bind.addInstructions(
            setTextIdx + 1,
            "invoke-static {v$titleRegNo}, L$PINS;->decorate(Landroid/view/View;)V",
        )
        bind.addInstructions(
            modelIdx + 1,
            "invoke-static {p1, p2}, L$PINS;->bindRow(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
