package local.ozon

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val DECORATION = APP +
    "universalwidgets/widgets/uw/sku/tileGrid2/presentation/decorator/TileGrid2MarginsDecoration;"
private const val RV = "Landroidx/recyclerview/widget/RecyclerView;"
private const val GRID_MANAGER = "Landroidx/recyclerview/widget/GridLayoutManager;"
private const val VIEW = "Landroid/view/View;"

// Resolve the two AndroidX layout-param getters by their field initializers. R8 renames
// the class and accessors, but spanIndex starts at -1 and spanSize starts at 0.
private fun gridSpans(): Triple<String, String, String> {
    val grid = checkNotNull(classDefByOrNull(GRID_MANAGER))
    val factory = grid.methods.single { it.name == "generateDefaultLayoutParams" }
    val params = factory.implementation!!.instructions.first { it.opcode == Opcode.NEW_INSTANCE }
        .let { (it as ReferenceInstruction).reference.toString() }
    val owner = checkNotNull(classDefByOrNull(params))
    val init = owner.methods.single {
        it.name == "<init>" && it.parameterTypes.map { t -> t.toString() } == listOf("I", "I")
    }.implementation!!.instructions.toList()
    fun getter(initial: Int): String {
        val store = init.indices.single { i ->
            init[i].opcode == Opcode.IPUT &&
                (init[i - 1] as? NarrowLiteralInstruction)?.narrowLiteral == initial
        }
        val field = (init[store] as ReferenceInstruction).reference
        val read = owner.methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "I" &&
                (it.implementation?.instructions?.firstOrNull() as? ReferenceInstruction)?.reference == field
        }
        return read.name
    }
    return Triple(params, getter(-1), getter(0))
}

internal fun installTileMargins() {
    val (params, index, size) = gridSpans()
    val spanCount = checkNotNull(classDefByOrNull(GRID_MANAGER)).methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "I"
    }.name
    val managerType = checkNotNull(classDefByOrNull(RV)).methods.single {
        it.name == "getLayoutManager" && it.parameterTypes.isEmpty()
    }.returnType
    val offsets = target(
        DECORATION, "getItemOffsets", "V", "Landroid/graphics/Rect;", VIEW, RV, null,
        filters = listOf(
            methodCall(definingClass = RV, name = "getChildAdapterPosition"),
            methodCall(definingClass = TILES + "data/TileGrid2VO;", name = "getTopMargin"),
        ),
    )
    val pos = offsets.referenceIndex("$RV->getChildAdapterPosition($VIEW)I")
    val top = offsets.referenceIndex("${TILES}data/TileGrid2VO;->getTopMargin()I")
    val code = offsets.instructions
    fun ref(i: Int) = (code[i] as? ReferenceInstruction)?.reference.toString()
    val position = code[pos] as? FiveRegisterInstruction
    check(offsets.implementation!!.registerCount == 7 && position?.registerC == 5 && position.registerD == 4 &&
        code[pos + 1].opcode == Opcode.MOVE_RESULT && (code[pos + 1] as OneRegisterInstruction).registerA == 4 &&
        top == pos + 9 && ref(top + 2) == "Landroid/graphics/Rect;->top:I" &&
        ref(top + 3) == "${TILES}data/TileGrid2VO;->getIndex()I" &&
        ref(top + 5) == "$DECORATION->getLeftMargin(I)I" &&
        ref(top + 10) == "$DECORATION->getRightMargin(I)I" &&
        code[top + 13].opcode == Opcode.RETURN_VOID
    ) { "Unexpected Ozon tile decoration" }

    // Only the two-column product branch changes. Leave vertical spacing and the
    // original fallback intact for other grids and for views not yet laid out.
    offsets.addInstructions(
        top + 3,
        """
            invoke-virtual {v0}, $RV->getLayoutManager()$managerType
            move-result-object v0
            instance-of p3, v0, $MANAGER
            if-eqz p3, :original
            check-cast v0, $GRID_MANAGER
            invoke-virtual {v0}, $GRID_MANAGER->$spanCount()I
            move-result v0
            invoke-virtual {v1}, ${VIEW}->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
            move-result-object v1
            instance-of p3, v1, $params
            if-eqz p3, :original
            check-cast v1, $params
            invoke-virtual {v1}, $params->$size()I
            move-result p3
            if-lez p3, :original
            add-int p4, p3, p3
            if-ne p4, v0, :original
            invoke-virtual {v1}, $params->$index()I
            move-result p4
            if-eqz p4, :column
            if-ne p4, p3, :original
            const/4 p4, 0x1
            :column
            invoke-direct {p0, p4}, $DECORATION->getLeftMargin(I)I
            move-result p3
            iput p3, p1, Landroid/graphics/Rect;->left:I
            invoke-direct {p0, p4}, $DECORATION->getRightMargin(I)I
            move-result p3
            iput p3, p1, Landroid/graphics/Rect;->right:I
            return-void
            :original
            nop
        """,
    )
    // Ozon overwrites p2 with the adapter position and p3 with the model type flag.
    // Save the view and RecyclerView in the two free locals before the lookup.
    offsets.replaceInstruction(pos + 1, "move-result v0")
    offsets.addInstructions(pos + 2, "move-object v1, p2\nmove p2, v0\nmove-object v0, p3")
}
