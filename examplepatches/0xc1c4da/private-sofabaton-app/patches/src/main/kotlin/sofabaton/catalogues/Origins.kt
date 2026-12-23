package sofabaton.catalogues

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val FILL = "${IR}IrFillDeviceMsgActivity;"
private const val FIX = "${EDIT}FixKeyDialog;"
private const val EDITOR = "${EDIT}KeyEditActivity;"
private const val DEVICE = "${X}bean/DeviceBean;"
private const val TYPE = "$DEVICE->codeType:I"
private const val GET_INT = "Landroid/content/Intent;->getIntExtra(${STRING}I)I"
private const val PUT_INT = "Ls00;->OooO0o0(${STRING}I)V"
private const val VIEW_CREATED = "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V"

private fun MutableMethod.constantBefore(index: Int, register: Int): Int {
    val source = code.subList(0, index).lastOrNull { it.opcode.setsRegister() && it.a == register }
    check(source is NarrowLiteralInstruction && source.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)) {
        "Catalogues: $this missing constant for codeType"
    }
    return source.narrowLiteral
}

private fun MutableMethod.producer(expected: Int) {
    val target = destination(FILL)
    val key = literal("codeType")
    val extra = sites(PUT_INT).filter { it > key && code[it].args[1] == code[key].a }
        .unique("$this: codeType extra")
    check(target < key && code[target + 1].b == code[extra].args.first() &&
        constantBefore(extra, code[extra].args.last()) == expected
    ) { "Catalogues: $this expected codeType $expected" }
    guardNavigation(FILL, if (expected == 1) "ir" else "bt")
}

/** The request remains live during temporary allocation; remove just the original invoke. */
private fun MutableMethod.dynamic(index: Int, load: String) {
    val (request, callback) = code[index].args
    val size = code.size
    before(index, """
        $load
        invoke-static {v$request, v$callback, t0}, $CAT->execute($REQUEST${CALLBACK}I)V
    """)
    val old = index + code.size - size
    check(code[old].ref?.toString() == EXECUTE)
    replaceInstruction(old, "nop")
}

internal fun downloads() {
    method(IR_CHECK, CLICK).apply {
        producer(1)
        guardNavigation(EMITTER, "ir")
    }
    method(EMITTER, CLICK).producer(1)
    method(BT_BRANDS, "OooOoO0($STRING${X}bean/BrandBean;)V").producer(3)
    method("LoOOO00o0;", "OooO0O0(${X}bean/BtDeviceBean;)V").producer(3)

    val init = method(FILL, INIT)
    val key = init.literal("codeType")
    val read = init.sites(GET_INT).filter { it > key && init.code[it].args[1] == init.code[key].a }
        .unique("$FILL: codeType read")
    val store = init.code[read + 2]
    val field = store.ref as FieldReference
    check(init.constantBefore(read, init.code[read].args.last()) == -1 &&
        init.code[read + 1].opcode == Opcode.MOVE_RESULT && store.opcode == Opcode.IPUT &&
        init.code[read + 1].a == store.a && field.definingClass == FILL && field.type == "I"
    ) { "Catalogues: $FILL invalid codeType default or field" }
    method(FILL, CLICK).apply {
        // Stock overwrites the activity register while assembling each request.
        // Read the actual presenter view used to construct its callback instead.
        for (index in dispatches(DECODE, "GETCODEMSG").asReversed()) {
            val view = previous(index, "Lpl0;->getV()Lpj;")
            val activity = (view until index).filter {
                code[it].opcode == Opcode.CHECK_CAST && code[it].ref?.toString() == ACTIVITY
            }.unique("$this: callback activity")
            check(code[activity].a in code[index - 1].args && code[index - 1].args.first() == code[index].args.last())
            val reg = code[activity].a
            dynamic(index, """
                instance-of t0, v$reg, $FILL
                if-nez t0, :valid
                return-void
                :valid
                check-cast v$reg, $FILL
                iget t0, v$reg, $field
            """)
        }
        val presenter = site("$BASE->getP()Llj;")
        before(presenter, """
            iget t0, p0, $field
            invoke-static {p0, t0}, $CAT->allow(${CTX}I)Z
            move-result t0
            if-nez t0, :download
            return-void
            :download
        """)
    }
}

internal fun repair() {
    val origin = addField(FIX, "x2CodeType", "I")
    val device = classDefBy(EDITOR).instanceFields.filter { it.type == DEVICE }.unique("$EDITOR: device")
    classDefBy(DEVICE).instanceFields.filter { it.toString() == TYPE }.unique(TYPE)
    method(EDITOR, CLICK).apply {
        val init = site("$FIX-><init>()V")
        val dialog = code[init].args.single()
        check(code[init - 1].opcode == Opcode.NEW_INSTANCE && code[init - 1].a == dialog &&
            code[init - 1].ref?.toString() == FIX
        )
        before(init + 1, """
            iget-object t0, p0, $device
            if-eqz t0, :stop
            iget t0, t0, $TYPE
            invoke-static {p0, t0}, $CAT->allow(${CTX}I)Z
            move-result t1
            if-nez t1, :repair
            :stop
            return-void
            :repair
            iput t0, v$dialog, $origin
        """)
    }
    method(FIX, VIEW_CREATED).apply {
        dynamic(dispatches("FILTERFIXCODE").single(), "iget t0, p0, $origin")
        before(site("Landroidx/fragment/app/Fragment;->$VIEW_CREATED") + 1, """
            iget t0, p0, $origin
            invoke-static {t0}, $CAT->enabled(I)Z
            move-result t0
            if-nez t0, :allowed
            invoke-virtual {p0}, Landroidx/fragment/app/DialogFragment;->dismissAllowingStateLoss()V
            return-void
            :allowed
        """)
    }
    method("Lee;", CLICK).apply {
        val dispatch = dispatches("GETFIXCODE").single()
        val listener = previous(dispatch, "$FIX->OooOO0o:Lym;")
        val dialog = code[listener].b
        check(code[listener - 1].opcode == Opcode.CHECK_CAST && code[listener - 1].a == dialog &&
            code[listener - 1].ref?.toString() == FIX
        )
        // The listener destroys the dialog reference, then reuses both parameter
        // slots for the request. Carry the original through this arm only.
        val carry = spareLocal(listener, dispatch)
        val (request, callback) = code[dispatch].args
        replaceInstruction(dispatch, "invoke-static {v$request, v$callback, v$carry}, $CAT->execute($REQUEST${CALLBACK}I)V")
        val read = previous(dispatch, device.toString())
        val context = code[read].b
        before(read, """
            iget-object t0, v$context, $device
            if-eqz t0, :stop
            iget t0, t0, $TYPE
            if-ne t0, v$carry, :stop
            invoke-static {v$context, v$carry}, $CAT->allow(${CTX}I)Z
            move-result t0
            if-nez t0, :allowed
            :stop
            return-void
            :allowed
        """)
        before(listener, "iget v$carry, v${code[listener].b}, $origin")
    }
}

private fun MutableMethod.spareLocal(start: Int, dispatch: Int): Int {
    val end = (dispatch until code.size).first { code[it].opcode == Opcode.RETURN_VOID }
    val used = mutableSetOf<Int>()
    for (insn in code.subList(start, end + 1)) {
        used.addAll(insn.registersUsed)
        check(!insn.opcode.setsWideRegister()) { "Catalogues: $this unexpected wide repair operand" }
    }
    val locals = implementation!!.registerCount - 1 - parameterTypes.size
    return (0 until minOf(locals, 16)).firstOrNull { it !in used }
        ?: throw PatchException("Catalogues: $this no free local across key repair")
}
