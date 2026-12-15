package app.pcx.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val TIP = "Lapp/pcx/ext/PcxTip;"

/** TipFragment.onViewCreated: combineLatest(tip config, cart table) -> doOnNext -> subscribe. The cart table emits on every cart write. */
internal object TipFragmentViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/tip/view/TipFragment;", name = "onViewCreated",
)

/** rapid.view.b.invoke(Object, Object) case 27: the tip combiner (tips, cart) -> (options with `selected`, subtotal). */
internal object TipCombinerFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/rapid/view/b;", name = "invoke",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 2 && TipCombiner.find(m) != null },
)

internal object TipCombiner {
    /** Index of the `if-nez cartTip, ...` that follows `const-string "cents"` in the tip combiner (the only such pair in the method), or null. */
    fun find(m: Method): Int? {
        val ins = m.instructionList()
        val hits = ins.indices.filter { i ->
            i + 1 < ins.size && ins[i].opcode == Opcode.CONST_STRING &&
                ((ins[i] as ReferenceInstruction).reference as? StringReference)?.string == "cents" && ins[i + 1].opcode == Opcode.IF_NEZ
        }
        return hits.singleOrNull()?.plus(1)
    }
}

/** tip.dq.a.invoke(Object) case 4: Save -> OnlineCartRepository.t(UpdateDeliveryTippingModification(tip)) -> Observable<cart>. */
internal object TipSaveStepFingerprint : Fingerprint(
    definingClass = "Ldq/a;", name = "invoke",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.size == 1 && TipSaveStep.find(m) != null },
)

internal object TipSaveStep {
    /** (index of the `check-cast p1, cq.a`, index of the S.t() call) of the save case, or null. */
    fun find(m: Method): Pair<Int, Int>? {
        val ins = m.instructionList()
        val t = ins.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "Lcom/loblaw/onlinecart/S;" && r.name == "t" } == true }
        if (t < 0) return null
        val cc = (t downTo 0).firstOrNull { i ->
            ins[i].opcode == Opcode.CHECK_CAST && ((ins[i] as ReferenceInstruction).reference as? TypeReference)?.type == "Lcq/a;"
        } ?: return null
        return cc to t
    }
}

@Suppress("unused")
val safeDeliveryTipPatch = bytecodePatch(
    name = "Safe delivery tip",
    description = "The tip screen no longer resets your chosen amount when the cart refreshes, remembers the last tip you saved as the next " +
        "preselection (nothing is sent until you tap Save), and warns if the server saved a different amount.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    extendWith("extensions/extension.mpe")
    extendWith("extensions/pcxprefs.mpe")

    execute {
        // 1. Save step: remember the chosen tip (p1 = cq.a) and check the cart the server returns
        val save = TipSaveStepFingerprint.method
        val (cc, t) = TipSaveStep.find(save) ?: throw PatchException("tip save step not found")
        val sIns = save.instructionList()
        if (sIns[t + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("tip save: no move-result after S.t")
        save.addInstructions(
            t + 2,
            """
                new-instance v5, Lapp/pcx/ext/PcxTip${'$'}Save;
                invoke-direct { v5, v4 }, Lapp/pcx/ext/PcxTip${'$'}Save;-><init>(Ljava/lang/Object;)V
                invoke-virtual { p1, v5 }, Lio/reactivex/Observable;->E(Lio/reactivex/functions/Consumer;)Lio/reactivex/Observable;
                move-result-object p1
            """,
        )
        save.addInstructions(cc + 1, "move-object v4, p1")

        // 2. combiner: cart tip null -> the remembered tip of this service type, else (unchanged) the config default
        val comb = TipCombinerFingerprint.method
        val ifIdx = TipCombiner.find(comb) ?: throw PatchException("tip combiner anchor not found")
        comb.addInstructions(
            ifIdx,
            """
                move-object/from16 v6, p2
                invoke-static { v2, v6 }, $TIP->remember(Ljava/math/BigDecimal;Ljava/lang/Object;)Ljava/math/BigDecimal;
                move-result-object v2
            """,
        )

        // 3. TipFragment.onViewCreated: take(1) after the combine, and the context for prefs/toast
        val frag = TipFragmentViewCreatedFingerprint.method
        val fIns = frag.instructionList()
        val n = fIns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "Lio/reactivex/Observable;" && r.name == "n" } == true }
        if (n < 0 || fIns[n + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("TipFragment: Observable.n(...) not found")
        val outReg = (fIns[n + 1] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        if (outReg != 0) throw PatchException("TipFragment: combine result is not in v0")
        frag.addInstructions(
            n + 2,
            """
                const-wide/16 v2, 0x1
                invoke-virtual { v0, v2, v3 }, Lio/reactivex/Observable;->q0(J)Lio/reactivex/Observable;
                move-result-object v0
            """,
        )
        frag.addInstructions(0, "invoke-static { p1 }, $TIP->begin(Landroid/view/View;)V")
    }
}
