package app.template.patches.sktech

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.shared.addInstructionsAfterSuperInit
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.checkCast
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_SK_TECH_TV
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.template.patches.shared.patching.alreadyPatched

/**
 * SK Tech TV 2.8 - pin categories to the top of the Category section, at runtime, from the app.
 *
 * The issue #52 feature, ported from Playfy TV. The behaviour is identical; only the anchors
 * differ, and each anchor below was read off THIS app's disassembly rather than copied from
 * Playfy. SK Tech is a different fork with different obfuscated names, and the Playfy row-move
 * defect came from assuming a structure instead of reading one.
 *
 * Anchors, verified against SK Tech TV 2.8 (versionCode 18),
 * sha256 a7999aab90edf0cda3d2175d7f4bf5eff989eed2ac1a198ef6ecf48c4110f742:
 *
 *   1. ProApplication.onCreate()V            -> init(Context) + useProfile + primeAdapter
 *   2. g4.m.<init>(Context, Llc/e, ArrayList) -> seeAdapter(this) after the super constructor
 *   3. lc.f.W(JSONArray)V                    -> onSubmitListTyped before the list is stored
 *   3b. every iput of g4.m->g (lc.f.U x2, lc.f.W, lc.e.d) -> onSubmitForWrite, so a reload sorts too
 *   3c. g4.m.<init>                          -> settle, which re-checks the order after layout
 *   4. g4.m.e(Lo4/z0;I)V                     -> bindRow + decorate in the category branch
 *
 * How this app differs from Playfy, and why this is not a copy:
 *
 *   - The model is Lmc/b. Field `a` is the display name AND the only stable identity (there is no
 *     numeric id); `b` is the logo URL. The extension is told so by the profile.
 *   - 2.8 merged the category adapter into ONE multi-view-type adapter, `g4.m`: view type 1 is the
 *     category grid (holder `gc.b`, model `Lmc/b`), view type 2 is a list of `Lmc/e`. The list it
 *     draws is `g` - not the fragment's `Llc/f;->w0`, which is only the hand-off copy - and there
 *     is no submitList(List) anywhere in this dex, so the extension writes `g` and calls
 *     notifyDataSetChanged.
 *   - 2.7's adapter (`gc.c`, list in `f`, bind `d`) no longer exists. Keeping those anchors would
 *     have failed the build loudly; guessing a replacement would have silently decorated the
 *     wrong list. Both were re-read off 2.8 instead.
 *   - The grid is 3 or 6 wide, decided by lc.f's own TV-or-not test. Nothing here hard-codes
 *     either number: the extension measures the laid-out grid and only falls back to a rule.
 */
private const val PINS = "app/template/extension/playfy/Pins"

/** The merged multi-view-type category adapter and the list field it draws from (2.8: g4.m / g). */
private const val SKTECH_ADAPTER = "g4/m"
private const val SKTECH_ADAPTER_LIST = "g"

/** One `iput-object` that replaces the adapter's list: where it is, and how to reopen it. */
private class WriteSite(
    val owner: String,
    val name: String,
    val params: List<CharSequence>,
    val index: Int,
)

private fun ReferenceInstruction.methodRef() = reference as? MethodReference
private fun ReferenceInstruction.fieldRef() = reference as? FieldReference

/** Application entry point. One `onCreate` with no arguments in ProApplication. */
private object SkTechAppCreateFingerprint : Fingerprint(
    definingClass = "Lcom/live/sktechtv/app/ProApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `lc.f.V(JSONArray)V` - the Categories fragment receives its payload and builds the list.
 *
 * The matching strings are the payload keys this method reads (`cat`, `visible`), which is what
 * separates it from the fragment's other void methods.
 */
private object SkTechCategoriesPayloadFingerprint : Fingerprint(
    definingClass = "Llc/f;",
    name = "W",
    returnType = "V",
    parameters = listOf("Lorg/json/JSONArray;"),
    filters = listOf(
        string("cat"),
        string("visible"),
    ),
)

/**
 * `g4.m.e(Lo4/z0;I)V` - the category row bind.
 *
 * 2.8 merged the category adapter into a single multi-view-type adapter (`g4.m`), so the class
 * that used to be `gc.c` no longer exists. `e` is `onBindViewHolder`, and the filter below makes
 * the match unique: the category branch is the only one that reads the model's title
 * (`Lmc/b;->a`) right after the `check-cast` of the holder to `Lgc/b`.
 *
 * Pinned to the defining class on purpose: `e(...)` with these parameters exists on every
 * RecyclerView adapter in this dex, and a fingerprint without it could land on a different
 * adapter and quietly decorate the wrong list.
 */
private object SkTechCategoryBindFingerprint : Fingerprint(
    definingClass = "Lg4/m;",
    name = "e",
    returnType = "V",
    parameters = listOf("Lo4/z0;", "I"),
    // `Lgc/b` is cast exactly once in the whole of `g4.m`, in this method, immediately before the
    // category model read - so this single filter pins both the method AND the branch.
    filters = listOf(
        checkCast("Lgc/b;"),
    ),
)

/**
 * `gc.c.<init>(Context, Llc/e, ArrayList, Z)V` - the category adapter's constructor.
 *
 * The hook here is `Pins.seeAdapter(this)`, which registers the adapter so the list hook can use
 * it later. The constructor is anchored by its exact parameter list, which no other class in this
 * dex shares with this defining class.
 */
private object SkTechCategoryAdapterInitFingerprint : Fingerprint(
    definingClass = "Lg4/m;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Llc/e;", "Ljava/util/ArrayList;"),
)

@Suppress("unused")
val pinCategoriesPatch = bytecodePatch(
    name = "Pin favourite categories to the top",
    description = "Long-press categories to pin, reorder or unpin them. Your order is saved.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SK_TECH_TV)
    extendWith("extensions/playfy.mpe")

    execute {
        check(
            packageMetadata.packageName == "com.live.sktechtv" &&
                packageMetadata.versionName == "2.8" &&
                packageMetadata.versionCode == "18"
        ) { "Unsupported SK Tech TV build for the category pinning patch." }

        // ---- 0. no-op on a second application ---------------------------------------------
          // Re-running a bundle over its own output, and adding one patch to an already-patched
          // APK, are both normal workflows: neither should abort over work that is already done.
          // The hook call is the evidence that this patch has run here before.
        val onCreate = SkTechAppCreateFingerprint.method
        if (alreadyPatched(onCreate, PINS)) {
            // Older pin builds put the typed hook before the loop-exit label, so it exists but
            // is skipped by the actual loop exit. Do not silently accept that legacy layout as
            // a repaired repeat: require the known 2.8 loop branch to enter the hook itself.
            val prior = SkTechCategoriesPayloadFingerprint.method.instructions.toList()
            val hookSites = prior.indices.filter { index ->
                val ref = (prior[index] as? ReferenceInstruction)?.methodRef()
                ref?.definingClass == "L$PINS;" && ref.name == "onSubmitListTyped" &&
                    ref.returnType == "Ljava/util/ArrayList;"
            }
            val addresses = IntArray(prior.size)
            var offset = 0
            for (index in prior.indices) {
                addresses[index] = offset
                offset += prior[index].codeUnits
            }
            val reachable = hookSites.size == 1 && prior.indices.any { index ->
                val insn = prior[index]
                insn.opcode == Opcode.IF_GE && insn is OffsetInstruction &&
                    addresses[index] + insn.codeOffset == addresses[hookSites.single()]
            }
            check(reachable) {
                "An older SK Tech category pin patch has an unreachable load hook. " +
                    "Repatch verified stock with this bundle instead of reusing this output."
            }
            return@execute
        }

        // ---- 1. tell the extension which app it is inside ---------------------------------
        //
        // One integer, no strings. The per-app names live in the extension as constants
        // (Pins.useProfile); passing them as strings from here would need six registers in a
        // method that has two, and the constants would overwrite `this` before onCreate's own
        // body ran. This costs one register and no assumptions.
        onCreate.addInstructions(
            0,
            """
                invoke-static {p0}, L$PINS;->init(Landroid/content/Context;)V
                const/4 v0, 0x1
                invoke-static {v0}, L$PINS;->useProfile(I)V
            """.trimIndent(),
        )

        // ---- 2. register the adapter when it is built --------------------------------------
        //
        // The Categories fragment writes the list into the adapter's field after the adapter
        // exists, so the list hook has no adapter to pass. Registering it here, where `this` IS
        // the adapter, costs no registers and cannot name the wrong object.
        val adapterInit = SkTechCategoryAdapterInitFingerprint.method
        adapterInit.addInstructionsAfterSuperInit(
            "invoke-static {p0}, L$PINS;->seeAdapter(Ljava/lang/Object;)V",
        )
        // Prime before the first row is drawn, the same fix CricZ needed.
        //
        // gc/c holds its rows in field `f`, a writable ArrayList (not final), and the adapter is
        // built with the list already inside. Without this, a cold open can show the app's order
        // until something writes the field again. It goes BEFORE the final return-void: appending
        // after it is legal dex that never executes, which is how the CricZ version of this call
        // was silently dead the first time it was written.
        val ctorInsns = adapterInit.instructions.toList()
        val lastReturn = ctorInsns.indexOfLast { i -> i.opcode == Opcode.RETURN_VOID }
        check(lastReturn >= 0) {
            "The category adapter constructor has no return-void; refusing to guess where to prime."
        }
        adapterInit.addInstructions(
            lastReturn,
            "invoke-static {p0}, L$PINS;->primeAdapter(Ljava/lang/Object;)V",
        )
        // Prime sorts the list the adapter is built with, but a cold open on 2.8 can still come up
        // with only the pinned cards that fit the first row until a reload fixes it. Whatever draws
        // that first screen, the order the adapter holds when it settles is the order displayed, so
        // this checks that order once the view has laid out and re-sorts if it is wrong. Posted,
        // one shot, and a no-op when nothing is pinned.
        adapterInit.addInstructions(
            lastReturn,
            "invoke-static {p0}, L$PINS;->settle(Ljava/lang/Object;)V",
        )

        // ---- 3. sort a copy on its way into the adapter ------------------------------------
        //
        // The app never calls submitList: the Categories fragment parses the payload into a local
        // ArrayList and then writes it into its own field `Llc/f;->w0`, which it later hands to the
        // adapter's constructor (`g4.m` copies it into `g`, the list it actually draws from). The
        // sorted list must be the one that reaches that field, so the hook sits immediately before
        // the write, takes the list in the register the write is about to store, and leaves the
        // sorted result in that same register. No other register is read or written.
        //
        // 2.7 wrote `Lgc/c;->f` on the adapter instead; 2.8 moved the write one class earlier
        // because the adapter is now built with the list already inside it.
        val payload = SkTechCategoriesPayloadFingerprint.method
        val insns = payload.instructions.toList()
        val writeIdx = insns.indexOfFirst { i ->
            val f = (i as? ReferenceInstruction)?.fieldRef()
            f != null && f.definingClass == "Llc/f;" && f.name == "w0" &&
                f.type == "Ljava/util/ArrayList;"
        }
        check(writeIdx > 0) {
            "Could not find the category adapter list write in Llc/f;->V; refusing to patch."
        }
        val store = insns[writeIdx] as? OneRegisterInstruction
            ?: error("The adapter list write is not a single-register store; refusing to patch a guess.")
        check(store.registerA <= 15) {
            "The adapter list write targets register ${store.registerA}; this hook keeps to the " +
                "low range on purpose. Refusing to patch rather than widen a register frame."
        }
        val listReg = "v${store.registerA}"

        // The typed overload is mandatory here, not cosmetic.
        //
        // This store targets `Lgc/c;->f`, declared Ljava/util/ArrayList;. Injecting the generic
        // onSubmitList leaves Ljava/util/List; in the register, and ART then rejects the WHOLE
        // method at class load:
        //
        //   [0x87] register v2 has type Reference: java.util.List
        //          but expected Reference: java.util.ArrayList
        //
        // which is the crash the reporter sees when opening Categories. The hook signature now
        // matches the field's own type, so the verifier has nothing to complain about.
        // The JSON-loop exit branches directly to this store. Preserve that control-flow label
        // on the injected hook; inserting before the instruction normally leaves the label on the
        // old store and makes the hook unreachable on the stock 2.8 list-loading path.
        payload.addInstructionsAtControlFlowLabel(
            writeIdx,
            """
                invoke-static {$listReg}, L$PINS;->onSubmitListTyped(Ljava/util/List;)Ljava/util/ArrayList;
                move-result-object $listReg
            """.trimIndent(),
        )

        // ---- 3b. every OTHER place that replaces the adapter's list -------------------------
        //
        // Step 3 above covers the first parse, and that alone is not enough: the screen rebuilds
        // its list on a reload without ever passing through that method. `lc.f.U(String)` is the
        // search box and the path a provider refresh lands in, and `lc.e.d(k,String)` is the
        // view-model handing over a new payload; both do exactly what step 3's site does - build a
        // fresh ArrayList and assign it straight to the adapter's field. With only step 3 hooked,
        // a reload put every pinned category back where the provider had it, which is the bug this
        // block fixes. A pin survived an app restart because a cold open DOES go through W(); it
        // only vanished on reload, which skips it.
        //
        // Rather than name two more methods and wait for the next version to add a third, this
        // walks every class in the dex and hooks each assignment to the adapter's list field. What
        // is found is checked: if the set of methods stops looking like what was audited on 2.8,
        // the patch refuses instead of silently hooking less.
        val adapterType = "L$SKTECH_ADAPTER;"
        val writes = mutableListOf<WriteSite>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val insns = runCatching { method.instructions.toList() }.getOrNull() ?: continue
                insns.forEachIndexed { index, insn ->
                    val field = (insn as? ReferenceInstruction)?.fieldRef() ?: return@forEachIndexed
                    if (insn.opcode == Opcode.IPUT_OBJECT &&
                        field.definingClass == adapterType &&
                        field.name == SKTECH_ADAPTER_LIST &&
                        field.type == "Ljava/lang/Object;"
                    ) {
                        writes += WriteSite(classDef.type, method.name, method.parameterTypes, index)
                    }
                }
            }
        }
        check(writes.isNotEmpty()) {
            "Found no writes to $adapterType->$SKTECH_ADAPTER_LIST; refusing to patch a screen " +
                "whose reload path cannot be found."
        }
        // Audited on 2.8: lc.f.U (twice), lc.f.W, lc.e.d - and g4.m.<init>, which is excluded rather
        // than hooked: the adapter assigns its own list while it is still being built, which is
        // exactly what primeAdapter() sorts once the constructor finishes. A different set means
        // this build moves its list around in ways the audit did not see.
        val audited = setOf("Llc/f;->U", "Llc/f;->W", "Llc/e;->d", "L$SKTECH_ADAPTER;-><init>")
        val hookable = writes.filterNot { it.name == "<init>" }
        val found = writes.map { "${it.owner}->${it.name}" }.distinct()
        check(found.all { it in audited }) {
            "The adapter list is written from ${found.filter { it !in audited }}, which this patch " +
                "has not been audited against (2.8 writes it from ${audited.sorted()}). Refusing to " +
                "patch rather than sort some of the reload paths and not others."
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
                mutable.addInstructions(
                    site.index,
                    """
                        invoke-static {v$adapterReg, v$valueReg}, L$PINS;->onSubmitForWrite(Ljava/lang/Object;Ljava/util/List;)Ljava/util/ArrayList;
                        move-result-object v$valueReg
                    """.trimIndent(),
                )
            }
        }

        // ---- 4 + 5. the category row -------------------------------------------------------
        val bind = SkTechCategoryBindFingerprint.method
        val row = bind.instructions.toList()

        // 4: the model read. `iget-object v0, p2, Lmc/b;->a` -> p1 is the row holder. gc.b holds
        //    u = card and v = title, which the profile tells the extension about.
        val modelIdx = row.indexOfFirst { i ->
            val f = (i as? ReferenceInstruction)?.fieldRef()
            f != null && f.definingClass == "Lmc/b;" && f.name == "a" &&
                f.type == "Ljava/lang/String;"
        }
        check(modelIdx >= 0) {
            "Could not find the category model read (Lmc/b->a) in Lgc/c;->d; refusing to patch."
        }

        // 5: the title setText, the first one after the model read. The method sets the image
        //    afterwards; anchoring after the model read is what keeps this off the wrong call.
        val setTextIdx = row.indices.firstOrNull { i ->
            if (i <= modelIdx) return@firstOrNull false
            val m = (row[i] as? ReferenceInstruction)?.methodRef()
            m != null && m.definingClass == "Landroid/widget/TextView;" && m.name == "setText" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;")
        }
        check(setTextIdx != null) {
            "Could not find the category title setText in Lgc/c;->d; refusing to patch."
        }

        // Insert the later hook first so the earlier index stays valid.
        bind.addInstructions(
            setTextIdx!! + 1,
            "invoke-static {v1}, L$PINS;->decorate(Landroid/view/View;)V",
        )
        bind.addInstructions(
            modelIdx + 1,
            "invoke-static {p1, p2}, L$PINS;->bindRow(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
