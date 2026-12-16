package app.saketh.patches.webnovel.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.saketh.patches.webnovel.controls.hookAt
import app.saketh.patches.webnovel.controls.patchControlsRuntime
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val CONTENT_CLASS = "app.saketh.extension.navigation.FloatingContent"
private const val CONTENT = "Lapp/saketh/extension/navigation/FloatingContent;"
private const val MAIN = "Lcom/qidian/Int/reader/MainActivity;"
private const val VIEW = "Landroid/view/View;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val LAYOUT_PARAMS = "Landroid/view/ViewGroup\$LayoutParams;"
private const val MARGIN_PARAMS = "Landroid/view/ViewGroup\$MarginLayoutParams;"
private const val CONSTRAINT_LAYOUT = "Landroidx/constraintlayout/widget/ConstraintLayout;"
private const val CONSTRAINT_PARAMS = "Landroidx/constraintlayout/widget/ConstraintLayout\$LayoutParams;"
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val RECYCLER_MANAGER = "Landroidx/recyclerview/widget/RecyclerView\$LayoutManager;"
private const val FLUTTER = "Lio/flutter/embedding/android/FlutterView;"
private const val METRICS = "Lio/flutter/embedding/engine/renderer/FlutterRenderer\$ViewportMetrics;"
private const val INSETS = "Landroid/view/WindowInsets;"

internal val floatingContentPatch = patch {
    dependsOn(patchControlsRuntime)

    execute {
        resourceXml("res/layout/activity_main_page.xml").use { layout ->
            val children = layout.root.children
            val content = children.filter { it.attribute("android:id") == "@id/main_container" }
            val bar = children.filter { it.attribute("android:id") == "@id/llBottomNav" }
            check(content.size == 1 && bar.size == 1) { "Expected one home container and one bottom bar" }
            val container = content.single()
            check(container.tag == "FrameLayout" && children.indexOf(container) < children.indexOf(bar.single()))
            check(container.attribute("app:layout_constraintBottom_toTopOf") == "@id/llBottomNav")
            // Leave the stock constraint and sibling draw order in the XML.
            container.tag = CONTENT_CLASS
        }

        val (bottomToTop, bottomToBottom) = bottomConstraintFields()
        // Use the host's LayoutParams and leave the stock call to setLayoutParams in place.
        replaceNative("setBottomAnchor", listOf(LAYOUT_PARAMS, "I", "Z"), "V", 4, """
            check-cast p0, $CONSTRAINT_PARAMS
            const/4 v0, -0x1
            if-eqz p2, :to_bar
            iput v0, p0, $bottomToTop
            const/4 v0, 0x0
            iput v0, p0, $bottomToBottom
            return-void
            :to_bar
            iput p1, p0, $bottomToTop
            iput v0, p0, $bottomToBottom
            return-void
        """)
        replaceNative("viewKind", listOf(VIEW_GROUP), "I", 2, """
            instance-of v0, p0, $FLUTTER
            if-eqz v0, :scroll
            const/4 v0, 0x2
            return v0
            :scroll
            instance-of v0, p0, Landroid/widget/ScrollView;
            if-nez v0, :done
            instance-of v0, p0, Landroidx/core/widget/NestedScrollView;
            if-nez v0, :done
            instance-of v0, p0, $RECYCLER
            if-eqz v0, :done
            check-cast p0, $RECYCLER
            invoke-virtual { p0 }, $RECYCLER->getLayoutManager()$RECYCLER_MANAGER
            move-result-object p0
            const/4 v0, 0x0
            if-eqz p0, :done
            invoke-virtual { p0 }, $RECYCLER_MANAGER->canScrollVertically()Z
            move-result v0
            :done
            return v0
        """)

        // RecyclerView keeps getScrollY() at zero, but passes the consumed delta to View's listener.
        val dispatches = mutableClassDefBy(RECYCLER).methods.filter { method ->
            method.parameterTypes == listOf("I", "I") && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any { it.referenceText() == "$VIEW->onScrollChanged(IIII)V" }
        }
        check(dispatches.size == 1) { "Expected one RecyclerView scroll dispatcher" }
        val dispatch = dispatches.single().implementation!!
        val callbacks = dispatch.instructions.indices.filter {
            dispatch.instructions[it].opcode == Opcode.INVOKE_VIRTUAL &&
                dispatch.instructions[it].referenceText() == "$VIEW->onScrollChanged(IIII)V"
        }
        check(callbacks.size == 1 && callbacks.single() > 0) { "Expected one View scroll notification" }
        val callback = callbacks.single()
        val previousY = dispatch.instructions[callback - 1]
        check(previousY.opcode == Opcode.SUB_INT)
        val delta = previousY as ThreeRegisterInstruction
        check(delta.registerC == dispatch.registerCount - 1 &&
            delta.registerA == (dispatch.instructions[callback] as FiveRegisterInstruction).registerG
        ) { "Expected RecyclerView to forward its vertical delta to View.OnScrollChangeListener" }

        val geometry = mutableClassDefBy(MAIN).methods.filter { method ->
            method.parameterTypes == listOf("Z") && method.returnType == "V" &&
                method.implementation?.instructions.orEmpty().any { it.stringValue() == "llBottomNav" }
        }
        check(geometry.size == 1) { "Expected one home geometry method" }
        val code = geometry.single().implementation!!.instructions
        val markers = code.indices.filter { code[it].stringValue() == "mainContainer" }
        check(markers.size == 1) { "Expected one main container layout block" }
        val stores = code.indices.drop(markers.single() + 1).takeWhile { code[it].stringValue() == null }.filter {
            code[it].opcode == Opcode.INVOKE_VIRTUAL && code[it].referenceText() == "$VIEW->setLayoutParams($LAYOUT_PARAMS)V"
        }
        check(stores.size == 1) { "Expected one main container layout write" }
        val store = stores.single()
        val call = code[store] as FiveRegisterInstruction
        val margin = code[store - 1]
        check(call.registerCount == 2 && margin.opcode == Opcode.IPUT &&
            margin.referenceText() == "$MARGIN_PARAMS->bottomMargin:I" &&
            (margin as TwoRegisterInstruction).registerB == call.registerD)
        geometry.single().hookAt(store, "invoke-static { v${call.registerC}, v${call.registerD} }, $CONTENT->updateAnchor($VIEW$LAYOUT_PARAMS)V")

        val insets = mutableClassDefBy(FLUTTER).methods.filter {
            it.name == "onApplyWindowInsets" && it.parameterTypes == listOf(INSETS) && it.returnType == INSETS
        }
        check(insets.size == 1) { "Expected one FlutterView window insets override" }
        val viewport = insets.single().implementation!!
        val send = viewport.instructions.indices.filter {
            viewport.instructions[it].opcode == Opcode.INVOKE_DIRECT &&
                viewport.instructions[it].referenceText() == "$FLUTTER->sendViewportMetricsToFlutter()V"
        }
        check(send.size == 1 && viewport.instructions[send.single() + 1].opcode == Opcode.RETURN_OBJECT)
        check(viewport.registerCount <= 16)
        val writes = viewport.instructions.take(send.single()).filter { it.opcode == Opcode.IPUT }
        check(writes.count { it.referenceText() == "$METRICS->viewPaddingBottom:I" } == 3)
        check(writes.count { it.referenceText() == "$METRICS->viewInsetBottom:I" } == 2)
        // Both API branches have separated safe-area padding from keyboard insets at this point.
        insets.single().hookAt(send.single(), """
            invoke-virtual/range { p0 .. p0 }, $FLUTTER->getViewportMetrics()$METRICS
            move-result-object t0
            iget t1, t0, $METRICS->viewPaddingBottom:I
            iget t2, t0, $METRICS->viewInsetBottom:I
            invoke-static { p0, t1, t2 }, $CONTENT->flutterBottomPadding(${VIEW}II)I
            move-result t1
            iput t1, t0, $METRICS->viewPaddingBottom:I
        """)
    }
}

private fun bottomConstraintFields(): List<FieldReference> {
    val methods = mutableClassDefBy(CONSTRAINT_LAYOUT).methods.filter {
        it.name == "applyConstraintsFromLayoutParams" && it.returnType == "V" && CONSTRAINT_PARAMS in it.parameterTypes
    }
    check(methods.size == 1) { "Expected one ConstraintLayout anchor application method" }
    val code = methods.single().implementation!!.instructions
    // Each bottom connection reads bottomMargin and then the gone margin. The fallback writes neither.
    val margins = code.indices.filter { index ->
        code[index].opcode == Opcode.IGET && code[index].referenceText() == "$MARGIN_PARAMS->bottomMargin:I" &&
            code.getOrNull(index + 1)?.let { it.opcode == Opcode.IGET && it.referenceText()?.startsWith("$CONSTRAINT_PARAMS->") == true } == true
    }
    check(margins.size == 2) { "Expected bottom-to-top and bottom-to-bottom connections" }
    val (toTop, toBottom) = margins
    // Bottom-to-top loads two anchor enum values. Bottom-to-bottom loads the bottom enum once.
    check(code[toTop - 2].opcode == Opcode.SGET_OBJECT && code[toTop - 1].opcode == Opcode.SGET_OBJECT &&
        code[toBottom - 1].opcode == Opcode.SGET_OBJECT && code[toTop - 2].referenceText() == code[toBottom - 1].referenceText() &&
        code[toTop - 2].referenceText() != code[toTop - 1].referenceText())
    return listOf(toTop - 9, toBottom - 8).map { index ->
        check(code[index].opcode == Opcode.IGET && code[index + 1].opcode == Opcode.IF_EQ &&
            code[index + 2].referenceText() == "Landroid/util/SparseArray;->get(I)Ljava/lang/Object;")
        val field = (code[index] as ReferenceInstruction).reference as FieldReference
        check(field.definingClass == CONSTRAINT_PARAMS && field.type == "I")
        field
    }.also { check(it.distinct().size == 2) }
}

private fun replaceNative(name: String, parameters: List<String>, returnType: String, registers: Int, body: String) {
    val hooks = mutableClassDefBy(CONTENT)
    val declarations = hooks.methods.filter { it.name == name && it.parameterTypes == parameters && it.returnType == returnType }
    check(declarations.size == 1) { "Expected one FloatingContent.$name bridge" }
    val declaration = declarations.single()
    check(AccessFlags.NATIVE.isSet(declaration.accessFlags) && AccessFlags.STATIC.isSet(declaration.accessFlags))
    val bridge = MutableMethod(ImmutableMethod(
        CONTENT, name, declaration.parameters, returnType,
        declaration.accessFlags and AccessFlags.NATIVE.value.inv(),
        declaration.annotations, declaration.hiddenApiRestrictions, MutableMethodImplementation(registers),
    ))
    bridge.addInstructions(0, body)
    check(hooks.methods.remove(declaration))
    hooks.methods.add(bridge)
}

private fun Instruction.referenceText() = (this as? ReferenceInstruction)?.reference?.toString()
private fun Instruction.stringValue() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
