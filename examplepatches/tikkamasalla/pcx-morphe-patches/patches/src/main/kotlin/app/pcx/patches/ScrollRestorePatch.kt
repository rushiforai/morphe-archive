package app.pcx.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SCROLL = "Lapp/pcx/ext/PcxScroll;"
private const val GRID_VM = "Lcom/loblaw/sdui/sdk/uicomponent/component/producttilegrid/presentation/ProductTileGridViewModel;"
private const val DOLLAR = "\$"
private const val LAYOUT = "Lcom/loblaw/sduipage/layout/"

/** The three SDUI page layouts: LaunchedEffect(scrollValue) { scrollState.scrollTo(scrollValue) } (F.O0.f), one-shot, so clamped when the page is still short. */
internal object ProductListingScrollEffectFingerprint : Fingerprint(
    definingClass = "${LAYOUT}ProductListingPageLayoutUIKt\$ProductListingPageLayoutUI\$1\$1;", name = "invokeSuspend",
)
internal object SingleColumnScrollEffectFingerprint : Fingerprint(
    definingClass = "${LAYOUT}SingleColumnPageLayoutUIKt\$SingleColumnPageLayoutUI\$1\$1;", name = "invokeSuspend",
)
internal object ProductPageScrollEffectFingerprint : Fingerprint(
    definingClass = "${LAYOUT}ProductPageLayoutUIKt\$ProductPageLayoutUI\$1\$1;", name = "invokeSuspend",
)

/** MainActivity.dispatchTouchEvent(MotionEvent): every touch ends a running re-apply. */
internal object MainActivityTouchFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/common/view/MainActivity;", name = "dispatchTouchEvent",
)

/** E.E0.b(), the dispose case that writes ProductTileGridViewModel.D = lazyGridState.firstVisibleItemIndex. */
internal object GridIndexSaveFingerprint : Fingerprint(
    definingClass = "LE/E0;", name = "b",
    custom = { m: Method, _: ClassDef -> m.instructionList().any { it.fieldRef()?.let { f -> f.definingClass == GRID_VM && f.name == "D" } == true } },
)

/** producttilegrid.ui.j.b(viewModel, composer, int): builds the grid with rememberLazyGridState(viewModel.D). */
internal object GridStateBuildFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/sdui/sdk/uicomponent/component/producttilegrid/ui/j;", name = "b",
    custom = { m: Method, _: ClassDef -> m.parameterTypes.firstOrNull() == GRID_VM },
)

/** F.H0.invoke(): case 1 = { LazyGridState(initialIndex, 0) } (the remember-init of rememberLazyGridState). */
internal object LazyGridStateInitFingerprint : Fingerprint(
    definingClass = "LF/H0;", name = "invoke",
    custom = { m: Method, _: ClassDef -> m.instructionList().any { it.methodRef()?.let { r -> r.definingClass == "LO/M;" && r.name == "<init>" } == true } },
)

private const val CLP_FRAGMENT = "Lcom/loblaw/sdui/sdk/insiders/fragments/CLPFragment;"
private const val CLP_VM = "Lcom/loblaw/sdui/sdk/insiders/viewmodels/b;"

/** insiders.fragments.h.invoke case 0 (CLPFragment content): CLPFragment.p = rememberScrollState(viewModel.B), the Browse category page's own Column scroll. */
internal object ClpScrollStateFingerprint : Fingerprint(
    definingClass = "Lcom/loblaw/sdui/sdk/insiders/fragments/h;", name = "invoke",
    custom = { m: Method, _: ClassDef ->
        m.instructionList().any { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.let { f -> f.definingClass == CLP_FRAGMENT && f.name == "p" } == true }
    },
)

@Suppress("unused")
val keepScrollPositionPatch = bytecodePatch(
    name = "Keep scroll position",
    description = "After Back, scrolls the page and product grids to where they were: re-applies the page scroll while the product grid is still growing " +
        "(never against the user's finger) and keeps the grid's half-row offset.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    extendWith("extensions/extension.mpe")
    extendWith("extensions/pcxprefs.mpe")

    execute {
        // S1: after the app's own scrollTo returns (both the direct and the resumed path reach the final `sget-object Unit`)
        for (fp in listOf(ProductListingScrollEffectFingerprint, SingleColumnScrollEffectFingerprint, ProductPageScrollEffectFingerprint)) {
            val m = fp.method
            val ins = m.instructionList()
            val at = ins.size - 2
            if (ins[at].opcode != Opcode.SGET_OBJECT || ins[at + 1].opcode != Opcode.RETURN_OBJECT)
                throw PatchException("${m.definingClass}: unexpected invokeSuspend tail")
            val cls = m.definingClass
            m.addInstructionsAtLabel(
                at,
                """
                    iget-object v1, p0, $cls->${DOLLAR}scrollState:LF/O0;
                    iget v2, p0, $cls->${DOLLAR}scrollValue:I
                    invoke-static { v1, v2 }, $SCROLL->reapply(Ljava/lang/Object;I)V
                """,
            )
        }
        // S3: Browse category page (nested product grid in the page Column): the saved value is clamped at the first layout, re-apply it
        val clp = ClpScrollStateFingerprint.method
        val cIns = clp.instructionList()
        val putState = cIns.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()?.let { f -> f.definingClass == CLP_FRAGMENT && f.name == "p" } == true }
        if (putState < 0) throw PatchException("CLP scroll state: iput p not found")
        // p2 and v3 are dead here (p2 is reassigned by the next move-result-object, v3 by the sget-object that follows the grid state)
        clp.addInstructions(
            putState + 1,
            """
                invoke-virtual { v0 }, $CLP_FRAGMENT->N()$CLP_VM
                move-result-object p2
                iget p2, p2, $CLP_VM->B:I
                iget-object v3, v0, $CLP_FRAGMENT->p:LF/O0;
                invoke-static { v3, p2 }, $SCROLL->clp(Ljava/lang/Object;I)V
            """,
        )

        MainActivityTouchFingerprint.method.addInstructions(0, "invoke-static { p0, p1 }, $SCROLL->touch(Landroid/app/Activity;Landroid/view/MotionEvent;)V")

        // S2: remember the grid's partial-row offset next to the index
        val gridSave = GridIndexSaveFingerprint.method
        val sIns = gridSave.instructionList()
        val putIdx = sIns.indexOfFirst { it.opcode == Opcode.IPUT && it.fieldRef()?.let { f -> f.definingClass == GRID_VM && f.name == "D" } == true }
        if (putIdx < 0) throw PatchException("grid index save: iput D not found")
        gridSave.addInstructions(
            putIdx + 1,
            """
                iget-object v0, v2, LO/M;->d:LN/C;
                iget-object v0, v0, LN/C;->c:Li0/m0;
                invoke-virtual { v0 }, Li0/m0;->g()I
                move-result v0
                invoke-static { v3, v0 }, $SCROLL->saveOffset(Ljava/lang/Object;I)V
            """,
        )

        val build = GridStateBuildFingerprint.method
        val bIns = build.instructionList()
        val callIdx = bIns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "LO/N;" && r.name == "a" } == true }
        if (callIdx < 0 || bIns[callIdx + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("grid build: rememberLazyGridState call not found")
        build.addInstructions(callIdx + 2, "invoke-static { }, $SCROLL->disarm()V")
        build.addInstructionsAtLabel(callIdx, "invoke-static { p0 }, $SCROLL->arm(Ljava/lang/Object;)V")

        val init = LazyGridStateInitFingerprint.method
        val iIns = init.instructionList()
        val ctor = iIns.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "LO/M;" && r.name == "<init>" } == true }
        val zero = iIns[ctor - 1]
        if (zero.opcode != Opcode.CONST_4) throw PatchException("grid init: expected const/4 v2, 0 before LO/M;-><init>")
        init.replaceInstruction(ctor - 1, "invoke-static { }, $SCROLL->takeGridOffset()I")
        init.addInstructions(ctor, "move-result v${(zero as OneRegisterInstruction).registerA}")
    }
}
