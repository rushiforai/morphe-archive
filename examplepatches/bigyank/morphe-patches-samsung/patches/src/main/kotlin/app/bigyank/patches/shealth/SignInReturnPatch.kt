package app.bigyank.patches.shealth

import app.bigyank.patches.shared.Constants.COMPATIBILITY_SHEALTH
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Bring Health back to the front when the browser sign-in returns.
 *
 * On a re-signed build the account patch sends sign-in through Samsung's web
 * flow: the bundled sign-in SDK opens the Samsung Account page in a browser
 * tab (a Chrome / Samsung Internet custom tab) that lives in Health's own
 * task, on top of the sign-in screen. When the page is done it redirects to
 * `sasdk://samsunghealthhybridweb/login`, which Android hands to Health's
 * `ResponseReceiverActivity`. That activity only passes the URI to the
 * sign-in screen and finishes: nothing closes the browser tab or brings
 * Health forward, so the user stays in the browser on a finished page until
 * they close it. The token exchange starts the moment the URI arrives, which
 * is why closing the browser appears to complete the login. The account
 * package rename plays no part in this — the redirect URI is a literal and
 * every class on this path is Health's own.
 *
 * The fix sits in the redirect receiver. Once the URI has been handed to the
 * waiting sign-in screen, the receiver starts that screen on itself with
 * CLEAR_TOP | SINGLE_TOP and finishes: everything stacked above the screen in
 * the task (the browser tab and the receiver) is dismissed, the sign-in
 * screen resumes — its completion handling only runs while it is started —
 * and closes itself as usual when the sign-in is done.
 *
 * The sign-in screen is reached through the callback the receiver just
 * called: a Kotlin function reference whose bound receiver is the screen.
 * Names on that path are obfuscated per build, so everything is read from
 * the bytecode — the callback slot and its holder from the receiver's own
 * dispatch, the function class from the screen that registers the callback,
 * the captured receiver field from the function's body, and a public
 * accessor for that field (the field itself is protected: reading it from
 * the receiver's package would not verify).
 *
 * Fails soft, like the other convenience patches: a build where any of these
 * shapes differ skips the patch and logs why. `scripts/verify_patched.py`
 * reports such a skip as a failed check.
 */
@Suppress("unused")
val returnToAppAfterWebSignInPatch = patch(
    name = "Return to Health after browser sign-in",
    description = "After you sign in through the browser tab, Health stays behind the tab until you close it. " +
        "Brings Health back to the front as soon as the browser hands the result back, dismissing the tab. " +
        "No-ops on builds where the sign-in hand-off is shaped differently.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SHEALTH)

    execute { bringSignInScreenBackOnRedirect() }
}

private val LOG = java.util.logging.Logger.getLogger("SamsungHealth")

internal fun bringSignInScreenBackOnRedirect() {
    val plan = try {
        planSignInReturn()
    } catch (e: Drift) {
        LOG.warning("Sign-in return: ${e.message} — patch no-ops on this build")
        return
    }

    val onCreate = mutableClassDefBy(RESPONSE_ACTIVITY).findMutableMethodOf(plan.onCreate)
    // Registers keep one category each: `intRegister` only ever holds ints,
    // `function` and `objectRegister` only references. The block ends on its own
    // finish(), so the stock no-callback path (where those registers hold a
    // String and a Uri) never merges with these paths — no register may be a
    // reference on one path into a join and an int on another.
    onCreate.addInstructions(
        plan.injectIndex,
        """
            instance-of v${plan.intRegister}, v${plan.function}, ${plan.receiverClass}
            if-eqz v${plan.intRegister}, :refront_done
            invoke-virtual { v${plan.function} }, ${plan.accessor}
            move-result-object v${plan.function}
            instance-of v${plan.intRegister}, v${plan.function}, $SIGNIN_ACTIVITY
            if-eqz v${plan.intRegister}, :refront_done
            new-instance v${plan.objectRegister}, Landroid/content/Intent;
            const-class v${plan.function}, $SIGNIN_ACTIVITY
            invoke-direct { v${plan.objectRegister}, v${plan.owner}, v${plan.function} }, Landroid/content/Intent;-><init>(Landroid/content/Context; Ljava/lang/Class;)V
            const/high16 v${plan.intRegister}, 0x64000000
            invoke-virtual { v${plan.objectRegister}, v${plan.intRegister} }, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
            invoke-virtual { v${plan.owner}, v${plan.objectRegister} }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
            :refront_done
            invoke-virtual { v${plan.owner} }, Landroid/app/Activity;->finish()V
            return-void
        """.trimIndent(),
    )
    LOG.info(
        "Sign-in return: ${simpleName(RESPONSE_ACTIVITY)} brings the sign-in screen back on redirect " +
            "(${plan.accessor} for the callback's bound receiver)",
    )
}

private const val RESPONSE_ACTIVITY = "Lcom/samsung/android/app/shealth/data/accounts/ResponseReceiverActivity;"
private const val SIGNIN_ACTIVITY = "Lcom/samsung/android/app/shealth/accounts/AuthenticatorActivity;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"

/** Everything the injected block needs, all of it read from the build itself. */
private data class SignInReturnPlan(
    val onCreate: Method,
    /** Where the injected block goes: right after the callback dispatch, in front of the stock finish(). */
    val injectIndex: Int,
    /** Register of the redirect receiver (`this`). */
    val owner: Int,
    /** Register holding the callback function; the bound receiver, then the screen's class, replace it. */
    val function: Int,
    /** The two other registers of the redirect receiver: one for ints, one for the Intent. */
    val intRegister: Int,
    val objectRegister: Int,
    val receiverClass: String,
    val accessor: String,
)

/** The build's shape differs from the one this patch was written against. */
private class Drift(message: String) : RuntimeException(message)

private data class FieldKey(val definingClass: String, val name: String, val type: String)

private fun planSignInReturn(): SignInReturnPlan {
    // A. The redirect receiver: how it dispatches the callback, and where it finishes.
    val onCreate = classDefByOrNull(RESPONSE_ACTIVITY)?.findMethod("onCreate", "V", "Landroid/os/Bundle;")
        ?: throw Drift("no ${simpleName(RESPONSE_ACTIVITY)}.onCreate(Bundle)")
    val ins = onCreate.body()
    val dispatchIndex = ins.indexOfFirst {
        it.invokes(Opcode.INVOKE_INTERFACE, FUNCTION1, "invoke", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")
    }
    if (dispatchIndex == -1) {
        throw Drift("the redirect receiver no longer dispatches a Function1 callback")
    }
    // `invoke-interface {function, uri}, Function1.invoke(Object)`: the function is the receiver.
    val function = ins[dispatchIndex].receiver()
        ?: throw Drift("the callback dispatch has no function register")
    val finish = ins.getOrNull(dispatchIndex + 1)
        ?: throw Drift("the callback dispatch is not followed by finish()")
    if (!finish.invokes(Opcode.INVOKE_VIRTUAL, null, "finish", emptyList(), "V")) {
        throw Drift("the callback dispatch is no longer followed directly by finish()")
    }
    val owner = finish.receiver() ?: throw Drift("finish() has no receiver register")

    val holderIndex = (dispatchIndex - 1 downTo 0).firstOrNull { i ->
        ins[i].opcode == Opcode.IGET_OBJECT && ins[i].registerA == function
    } ?: throw Drift("the callback function is not read from a holder field")
    val holder = ins[holderIndex].field() ?: throw Drift("the callback holder read has no field reference")
    val slotIndex = (holderIndex - 1 downTo 0).firstOrNull { i ->
        ins[i].opcode == Opcode.SGET_OBJECT && ins[i].registerA == ins[holderIndex].registerB
    } ?: throw Drift("the callback holder is not read from a static slot")
    val slot = ins[slotIndex].field() ?: throw Drift("the callback slot read has no field reference")

    // Only `finish()` follows the dispatch, so every register but the owner is
    // free there.
    val registerCount = onCreate.implementation!!.registerCount
    val scratch = (0 until registerCount).filter { it != owner && it != function }
    if (scratch.size < 2) throw Drift("no two free registers after the callback dispatch")
    val (intRegister, objectRegister) = scratch[0] to scratch[1]

    // B. The sign-in screen that registers the callback, and the function it registers.
    // finish() clears the slot and sits before onCreate in the class, so the
    // registering method is the one that also builds the holder.
    val producer = classDefByOrNull(SIGNIN_ACTIVITY)?.methods?.toList().orEmpty().firstOrNull { method ->
        val body = method.body()
        body.any { it.opcode == Opcode.NEW_INSTANCE && it.type() == holder.definingClass } &&
            body.any { it.opcode == Opcode.SPUT_OBJECT && it.field() == slot }
    } ?: throw Drift("nothing in ${simpleName(SIGNIN_ACTIVITY)} registers the callback built from ${holder.definingClass}")
    val pins = producer.body()
    val newHolder = pins.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.type() == holder.definingClass }
    if (newHolder == -1) throw Drift("${simpleName(SIGNIN_ACTIVITY)} no longer builds the callback holder")
    val holderInit = (newHolder until pins.size).firstOrNull { i ->
        pins[i].invokes(Opcode.INVOKE_DIRECT, holder.definingClass, "<init>", null, "V")
    } ?: throw Drift("the callback holder is never constructed")
    val init = pins[holderInit]
    if (init.receiver() != pins[newHolder].registerA || init.argumentCount() != 1) {
        throw Drift("the callback holder is no longer built from a single function")
    }
    val functionRegister = init.firstArgument() ?: throw Drift("the callback holder constructor has no argument")
    val newFunction = (holderInit - 1 downTo 0).firstOrNull { i ->
        pins[i].opcode == Opcode.NEW_INSTANCE && pins[i].registerA == functionRegister
    } ?: throw Drift("the callback function is not created in the registering method")
    val functionType = pins[newFunction].type() ?: throw Drift("the callback function's new-instance has no type")
    val initialized = (newFunction until holderInit).any { i ->
        pins[i].invokes(Opcode.INVOKE_DIRECT, functionType, "<init>", null, "V") && pins[i].receiver() == functionRegister
    }
    val registered = ((holderInit + 1) until pins.size)
        .filter { i -> pins[i].opcode == Opcode.SPUT_OBJECT && pins[i].field() == slot }
        .firstOrNull()
        ?.let { pins[it].registerA == init.receiver() } == true
    if (!initialized || !registered) {
        throw Drift("the registered callback is not the function ${functionType} found next to it")
    }

    // C. How the function reaches the sign-in screen, and a public way to read it.
    val invoke = classDefByOrNull(functionType)?.methods?.firstOrNull {
        it.name == "invoke" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
            it.returnType == "Ljava/lang/Object;"
    } ?: throw Drift("the callback function has no invoke(Object)")
    val functionBody = invoke.body()
    val castIndex = functionBody.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.type() == SIGNIN_ACTIVITY }
    if (castIndex <= 0 || functionBody[castIndex - 1].opcode != Opcode.IGET_OBJECT) {
        throw Drift("the callback function no longer reads the sign-in screen from a field")
    }
    val captured = functionBody[castIndex - 1].field()
        ?: throw Drift("the sign-in screen read has no field reference")
    val accessor = classDefByOrNull(captured.definingClass)?.methods?.singleOrNull { it.readsField(captured) }
        ?: throw Drift("no public accessor reads the captured sign-in screen (${captured.definingClass}->${captured.name})")
    if (generateSequence(functionType) { classDefByOrNull(it)?.superclass }.none { it == captured.definingClass }) {
        throw Drift("$functionType does not extend ${captured.definingClass}")
    }

    return SignInReturnPlan(
        onCreate = onCreate,
        injectIndex = dispatchIndex + 1,
        owner = owner,
        function = function,
        intRegister = intRegister,
        objectRegister = objectRegister,
        receiverClass = captured.definingClass,
        accessor = "${accessor.definingClass}->${accessor.name}()Ljava/lang/Object;",
    )
}

/** A public instance `()Ljava/lang/Object;` whose whole body is `return <field>`. */
private fun Method.readsField(field: FieldKey): Boolean {
    if (returnType != "Ljava/lang/Object;" || parameterTypes.isNotEmpty()) return false
    if (!AccessFlags.PUBLIC.isSet(accessFlags) || AccessFlags.STATIC.isSet(accessFlags)) return false
    val body = body()
    return body.size == 2 && body[0].opcode == Opcode.IGET_OBJECT && body[0].field() == field &&
        body[1].opcode == Opcode.RETURN_OBJECT
}

private fun ClassDef.findMethod(name: String, returnType: String, vararg parameters: String): Method? =
    methods.firstOrNull {
        it.name == name && it.returnType == returnType &&
            it.parameterTypes.map(CharSequence::toString) == parameters.toList()
    }

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

private fun simpleName(type: String) = type.substringAfterLast('/').removeSuffix(";")

// ── Instruction helpers ──────────────────────────────────────────────────────

private fun Instruction.invokes(
    opcode: Opcode,
    definingClass: String?,
    name: String,
    parameters: List<String>?,
    returnType: String?,
): Boolean {
    if (!sameInvokeFamily(opcode, this.opcode)) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return (definingClass == null || reference.definingClass == definingClass) &&
        reference.name == name &&
        (parameters == null || reference.parameterTypes.map(CharSequence::toString) == parameters) &&
        (returnType == null || reference.returnType == returnType)
}

/** `invoke-x` and `invoke-x/range` are separate opcodes (`name` is the smali mnemonic) for the same call. */
private fun sameInvokeFamily(a: Opcode, b: Opcode): Boolean = a.name.removeSuffix("/range") == b.name.removeSuffix("/range")

/** `this` of an invoke: the first register of its register list. */
private fun Instruction.receiver(): Int? = when (this) {
    is FiveRegisterInstruction -> if (registerCount >= 1) registerC else null
    is RegisterRangeInstruction -> if (registerCount >= 1) startRegister else null
    else -> null
}

/** The first argument of an invoke, not counting `this`. */
private fun Instruction.firstArgument(): Int? = when (this) {
    is FiveRegisterInstruction -> if (registerCount >= 2) registerD else null
    is RegisterRangeInstruction -> if (registerCount >= 2) startRegister + 1 else null
    else -> null
}

private fun Instruction.argumentCount(): Int = when (this) {
    is FiveRegisterInstruction -> registerCount - 1
    is RegisterRangeInstruction -> registerCount - 1
    else -> 0
}

private val Instruction.registerA: Int
    get() = (this as OneRegisterInstruction).registerA

private val Instruction.registerB: Int
    get() = (this as TwoRegisterInstruction).registerB

private fun Instruction.field(): FieldKey? {
    val reference = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return null
    return FieldKey(reference.definingClass, reference.name, reference.type)
}

private fun Instruction.type(): String? = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type
