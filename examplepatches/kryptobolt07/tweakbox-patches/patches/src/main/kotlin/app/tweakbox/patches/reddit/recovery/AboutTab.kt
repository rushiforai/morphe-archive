package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ABOUT_TAB = "Lapp/tweakbox/extension/reddit/AboutTab;"
private const val ABOUT_SCREEN = "Lcom/reddit/screens/profile/about/UserAccountScreen;"

/** Builds the About page's views and keeps them on the screen, and forgets them when they go away. */
internal object AboutViewsFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT_OBJECT, definingClass = ABOUT_SCREEN),
        methodCall(definingClass = "Landroidx/recyclerview/widget/RecyclerView;", name = "setNestedScrollingEnabled"),
    ),
)

/** Lets the About page forget only the views that went away, never the ones built to replace them. */
internal fun installAboutTab() {
    val method = AboutViewsFingerprint.match().method
    val instructions = method.instructions.toList()
    val stores = instructions.indices.filter { index ->
        val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
        instructions[index].opcode == Opcode.IPUT_OBJECT && field?.definingClass == ABOUT_SCREEN
    }
    val field = stores.map { (instructions[it] as ReferenceInstruction).reference as FieldReference }.distinct().single()
    val views = field.type
    // One store keeps the views just built. The other clears the field, right before the method returns.
    val built = instructions.indexOfFirst {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == views
    }
    check(stores.size == 2 && built >= 0) { "About page views changed shape" }
    val clear = stores.single { index -> index != stores.first { it > built } }
    val store = instructions[clear] as TwoRegisterInstruction
    val self = method.body.registerCount - 2
    check(method.parameterTypes.size == 1 && store.registerB == self &&
        instructions[clear + 1].opcode == Opcode.SGET_OBJECT && instructions[clear + 2].opcode == Opcode.RETURN_OBJECT) {
        "About page release changed shape"
    }
    replaceSignedOutBridge(ABOUT_TAB, "views", locals = 1) {
        """
            check-cast p0, $ABOUT_SCREEN
            iget-object v0, p0, $field
            return-object v0
        """
    }
    replaceSignedOutBridge(ABOUT_TAB, "root", locals = 1) {
        """
            check-cast p0, $views
            invoke-virtual {p0}, $views->getRoot()Landroid/view/View;
            move-result-object v0
            return-object v0
        """
    }
    method.addInstructions(
        clear,
        """
            invoke-static/range { p0 .. p1 }, $ABOUT_TAB->released(Ljava/lang/Object;Landroid/view/View;)Ljava/lang/Object;
            move-result-object v${store.registerA}
            check-cast v${store.registerA}, $views
        """,
    )
}
