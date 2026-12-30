import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"

/**
 * [method], UMP's loadAndShowConsentFormIfRequired(activity, listener), first makes the call that is its own stock answer
 * when no form is required, listener.onConsentFormDismissed(null), and returns. The stock code behind it is unchanged.
 */
internal fun assertRequiredConsentFormSkipped(method: Method) {
    val label = "${method.definingClass}->${method.name}"
    val stock = stockOf(method)
    val code = stock.instructions()
    assertTrue(stock.isStatic() && stock.returnType == "V" && stock.params().size == 2, "$label: static void (activity, listener)")
    val registers = stock.implementation!!.registerCount
    val listener = registers - 1
    assertTrue(registers > 2, "$label: v0 is the activity, not a local register")

    val at = code.indices.single { code[it].methodRef()?.definingClass == stock.params()[1] }
    val answer = code[at] as FiveRegisterInstruction
    assertEquals(listener, answer.registerC, "$label: the stock answer goes to the listener")
    assertEquals("const/4 v${answer.registerD} #0", code[at - 1].code(), "$label: the stock answer is \"no error\"")
    assertEquals(Opcode.RETURN_VOID, code[at + 1].opcode, "$label: the stock answer ends the method")

    val ref = code[at].methodRef()!!
    assertEquals(
        listOf("const/4 v0 #0", "${code[at].opcode.name}[$listener, 0] $ref", "return-void") + stock.code(),
        method.code(), "$label: more or less than the early answer changed",
    )
}

/**
 * The boolean that the stock `if-eqz` at [branch] of [method] tests is false now, and nothing else changed. Returns the
 * stock index the app then always goes on at.
 */
internal fun assertGoesOnWithoutForm(label: String, method: Method, branch: Int): Int {
    val stock = stockOf(method).instructions()
    assertEquals(Opcode.IF_EQZ, stock[branch].opcode, "$label: the check for a form")
    val answer = stock[branch].registerOf()
    assertEquals("move-result v$answer", stock[branch - 1].code(), "$label: the check tests another register than the answer")
    assertInserted(label, method, mapOf(branch to listOf("const/4 v$answer #0")), takesJumps = false)
    return branchTargetOf(stock, branch)
}

/** The method [ref] names calls its Function0 parameter in exactly one place, and is stock. */
internal fun assertCallsBackOnce(label: String, classes: List<ClassDef>, ref: MethodReference) {
    val method = classes.single { it.type == ref.definingClass }.method(ref.name, ref.params())
    assertEquals(stockOf(method).code(), method.code(), "$label: ${ref.name} changed")
    val calls = method.instructions().filter { it.methodRef()?.let { call -> call.definingClass == FUNCTION0 && call.name == "invoke" } == true }
    val callback = method.implementation!!.registerCount - ref.params().drop(ref.params().indexOf(FUNCTION0)).size
    assertEquals(listOf(callback), calls.map { (it as FiveRegisterInstruction).registerC }, "$label: calls of the callback")
}
