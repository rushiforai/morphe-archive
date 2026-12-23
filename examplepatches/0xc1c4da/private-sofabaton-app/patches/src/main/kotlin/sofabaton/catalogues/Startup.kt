package sofabaton.catalogues

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CHOOSER = "Lwww/romateck/com/u1/ChooseProductActivity;"
private const val SDK_INIT = "$KK->init($CTX$STRING$STRING)Z"
private const val DATA = "Lwww/thl/com/utils/DataHelper;->getStringSF($CTX$STRING)$STRING"
private const val APPLICATION = "$CTX->getApplicationContext()$CTX"
private const val REGION = "${TEC}ChooseRegionActivity;"
private const val HUB = "${X}bean/HubBean;"
private val staticFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)

/** Baseline only. All callers are UI-thread activity or click handlers. */
internal fun deferCatalogueStartup() {
    moveKookong()
    moveRemoteTec()
}

private fun moveKookong() {
    val chooser = method(CHOOSER, INIT)
    val end = chooser.site(SDK_INIT)
    val data = chooser.previous(end, DATA)
    val app = chooser.previous(end, APPLICATION)
    val start = data - 1
    val block = chooser.code.subList(start, end + 1).toList()
    val receiver = chooser.implementation!!.registerCount - 2 // this, Bundle
    val call = block.last()
    check(block.size == 7 && app == data + 2 &&
        block.first().ref is StringReference && block[5].ref is StringReference &&
        block[1].args == listOf(receiver, block.first().a) &&
        block[2].opcode == Opcode.MOVE_RESULT_OBJECT &&
        block[3].args == listOf(receiver) && block[4].opcode == Opcode.MOVE_RESULT_OBJECT &&
        call.args == listOf(block[4].a, block[5].a, block[2].a) &&
        call.args.all { it < receiver } && block.first().a < receiver
    ) { "Catalogues: $chooser unexpected Kookong initialization operands" }

    // The data lookup is shared: its result is stored immediately after SDK init.
    // Preserve the producer and store unchanged. Move only the SDK-specific slice,
    // reading the same live input when matching is first requested.
    val store = chooser.code[end + 1]
    check(store.opcode == Opcode.SPUT_OBJECT && store.a == block[2].a)
    for (i in app..end) chooser.replaceInstruction(i, "nop")
    val ready = addField(CHOOSER, "x2MatchReady", "Z", static = true)
    val helper = mutableClassDefBy(CHOOSER).addMethod(
        "x2EnsureMatch", staticFlags, "Z", listOf(CTX), """
            sget-boolean v0, $ready
            if-nez v0, :done
            move-object/from16 v$receiver, p0
            invoke-static {v$receiver, v${block.first().a}}, $DATA
            move-result-object v${block[2].a}
            move-result v0
            sput-boolean v0, $ready
            :done
            return v0
            move-exception v0
            const/4 v0, 0x0
            return v0
        """
    )
    // Relocate the exact SDK instructions. No stock literal is formatted, logged
    // or embedded in the patch or the extension.
    val input = helper.site(DATA)
    helper.addInstruction(input, BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, block.first().a, block.first().ref!!))
    helper.addInstructions(helper.code.indexOfFirst { it.opcode == Opcode.MOVE_RESULT }, block.drop(3))
    helper.implementation!!.apply {
        val handler = instructions.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
        addCatch("Ljava/lang/Exception;", newLabelForIndex(input), newLabelForIndex(handler), newLabelForIndex(handler))
    }

    // getAllRemoteIds can run before getMatchKey. The two legacy pickers also
    // depended on the chooser; they need lazy startup but never the X2 policy.
    val ee = method("Lee;", CLICK)
    check(ee.sites(IDS).size == 2) { "Catalogues: $ee expected two family-specific SDK calls" }
    ee.lazyMatch(TIP_SCREEN)
    ee.lazyMatch("Lwww/romateck/com/u/ui/activity/add/ir/IrTestTipActivity;")
    method("Lo50;", CLICK).lazyMatch("Lwww/romateck/com/u1/ui/activity/device/add/ir/test/TestTipActivity;")
    val test = method(KEY_SCREEN, INIT)
    val afterSuper = test.site("$BASE->$INIT") + 1
    check(test.site("$MATCH->getMatchKey(I${STRING}Z$RESULT)V") > afterSuper)
    test.before(afterSuper, """
        invoke-static {p0}, $CHOOSER->x2EnsureMatch($CTX)Z
        move-result t0
        if-nez t0, :ready
        invoke-virtual {p0}, $ACTIVITY->finish()V
        return-void
        :ready
    """)
}

internal fun MutableMethod.matchCall(activity: String): Int {
    val cast = code.indices.filter { code[it].opcode == Opcode.CHECK_CAST && code[it].ref?.toString() == activity }
        .unique("$this: $activity cast")
    return sites(IDS).filter { end ->
        end > cast && (cast until end).none {
            val insn = code[it]
            insn.opcode == Opcode.CHECK_CAST && it != cast &&
                insn.ref.toString().endsWith("TipActivity;")
        }
    }.unique("$this: $activity -> getAllRemoteIds")
}

private fun MutableMethod.lazyMatch(activity: String) {
    val dispatch = matchCall(activity)
    val init = previous(dispatch, "$LOADING-><init>($CTX)V")
    val dialog = previous(init, LOADING)
    check(code[dialog].opcode == Opcode.NEW_INSTANCE && code[dialog].a == code[init].args.first())
    val context = code[init].args.last()
    before(dialog, """
        invoke-static {v$context}, $CHOOSER->x2EnsureMatch($CTX)Z
        move-result t0
        if-nez t0, :ready
        return-void
        :ready
    """)
}

private fun moveRemoteTec() {
    val main = method("${X}XMainActivity;", INIT)
    val sdk = "$REMOTE->init($STRING)V"
    val hubField = "Ld5;->OooO00o:Ls10;"
    val current = "Ls10;->OooO0OO:$OBJ"
    val mac = "$HUB->mac:$STRING"
    val supported = "Ls10;->OooOOO0()Z"
    val excluded = "Ls10;->OooOOOO()Z"
    val init = main.site(sdk)
    val source = main.previous(init, mac)
    val holder = main.previous(source, current)
    val first = main.previous(init, supported)
    val second = main.previous(init, excluded)
    val state = main.code[main.previous(holder, hubField)].a
    check(source < first && first < second && main.code[holder].b == state &&
        main.code[first].args.single() == state && main.code[second].args.single() == state &&
        main.code[init].args.single() == main.code[source].a &&
        main.code[first + 2].opcode == Opcode.IF_EQZ && main.code[second + 2].opcode == Opcode.IF_NEZ
    ) { "Catalogues: $main unexpected RemoteTec eligibility" }
    main.replaceInstruction(init, "nop")

    // Keep the original eligibility and local region setup; a different hub
    // needs fresh initialization, but reopening the same picker does not.
    val last = addField(REGION, "x2InitializedHub", STRING, static = true)
    val region = method(REGION, INIT)
    region.site("$REMOTE->GetSupportedRegion($TEC_CB)V")
    region.before(0, """
        sget-object t0, $hubField
        iget-object t1, t0, $current
        check-cast t1, $HUB
        if-eqz t1, :regions
        iget-object t1, t1, $mac
        if-eqz t1, :regions
        invoke-virtual {t0}, $supported
        move-result t2
        if-eqz t2, :regions
        invoke-virtual {t0}, $excluded
        move-result t2
        if-nez t2, :regions
        sget-object t2, $last
        invoke-virtual {t1, t2}, $STRING->equals($OBJ)Z
        move-result t2
        if-nez t2, :regions
        invoke-static {t1}, $sdk
        sput-object t1, $last
        :regions
    """)
}
