package sofabaton.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethodParameter
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val UPGRADE = "$X/utils/upgrade2"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val INIT = "initData($BUNDLE)V"
private const val BIND = "invoke-static {p0, p0}, $HUB->bindManualCheck(Landroid/app/Activity;$LISTENER)V"

/** Permanent, including when no preferences or other extension was merged. */
internal fun suppressFirmwarePolling() {
    startStopped()
    skipListCheck("Lfv;", "Remote")
    skipListCheck("Lgv;", "Repeater")
    skipListCheck("Lo0Oo0oo;", "Wb")
    method(X2, "onResume()V").apply {
        anchor(instructions.none {
            it.getReference<FieldReference>()?.definingClass == URLS ||
                it.getReference<MethodReference>()?.let { ref ->
                    ref.definingClass.startsWith(UPGRADE) || ref.toString() == EXECUTE
                } == true
        }, "no automatic checks on resume")
    }
    addCheckButton()
    screens.forEach { it.routeManualCheck() }
}

private fun startStopped() {
    val owner = "$UPGRADE/CheckUpgradeX2Utils;"
    val stop = "$owner->isStop:Z"
    method(owner, "continueUpdate()V").apply {
        val read = field(Opcode.IGET_BOOLEAN, stop)
        val resume = call(Opcode.INVOKE_VIRTUAL, "$owner->checkRemoteAndRepeater()V")
        anchor(
            read == 0 && instructions[read + 1].opcode == Opcode.IF_EQZ && reg(read + 1) == reg(read) &&
                target(read + 1) == resume && instructions[read + 2].opcode == Opcode.RETURN_VOID,
            "stopped scan exits before checkRemoteAndRepeater",
        )
    }
    method(owner, "<init>()V").apply {
        val store = field(Opcode.IPUT_BOOLEAN, stop)
        val write = instructions[store] as TwoRegisterInstruction
        // The same false value initializes the three counters; change only the final store.
        anchor(write.registerB == p0Register && write.registerA != p0Register &&
            instructions[store + 1].opcode == Opcode.RETURN_VOID, "terminal this.isStop store")
        addInstruction(store, "const/16 v${write.registerA}, 0x1")
    }
}

private fun skipListCheck(listener: String, device: String) {
    method(listener, "onFinish(Ljava/util/List;)V").apply {
        val loop = call(Opcode.INVOKE_INTERFACE, "Ljava/util/Iterator;->hasNext()Z")
        val add = call(Opcode.INVOKE_VIRTUAL, "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z")
        val check = call(Opcode.INVOKE_VIRTUAL, "$UPGRADE/Check${device}X2Upgrade;->check($BEAN)V")
        val id = field(Opcode.IGET, "$BEAN->id:I")
        val item = (instructions[add] as FiveRegisterInstruction).registerD
        anchor(
            loop < add && add < id && id < check && (instructions[id] as TwoRegisterInstruction).registerB == item &&
                (instructions[check] as FiveRegisterInstruction).registerD == item &&
                instructions[check + 1].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16) && target(check + 1) == loop,
            "iterator → add → $device check → same iterator",
        )
        // Keep the iterator exit and the normal local adapter refresh, including switch siblings.
        addInstructions(add + 1, "goto/32 :next", ExternalLabel("next", loop))
    }
}

private fun addCheckButton() {
    val strings = "Landroidx/appcompat/R\$string;"
    classDefBy(strings).fields.filter { it.name == "search_menu_title" && it.type == "I" }
        .one("$strings search_menu_title")
    // These locals belong to the new method. No assumption about any host register file.
    mutableClassDefBy(HUB).addMethod(
        name = "bindManualCheck",
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        parameters = listOf("Landroid/app/Activity;", LISTENER),
        smali = """
            sget v0, $ID->tv_check:I
            invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)$VIEW
            move-result-object v1
            if-nez v1, :done
            new-instance v1, Landroid/widget/Button;
            invoke-direct {v1, p0}, Landroid/widget/Button;-><init>(Landroid/content/Context;)V
            invoke-virtual {v1, v0}, $VIEW->setId(I)V
            sget v0, $strings->search_menu_title:I
            invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(I)V
            invoke-virtual {v1, p1}, $SET_CLICK
            sget v0, $ID->cv_banben:I
            invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)$VIEW
            move-result-object v0
            invoke-virtual {v0}, $VIEW->getParent()Landroid/view/ViewParent;
            move-result-object v2
            check-cast v2, Landroid/view/ViewGroup;
            invoke-virtual {v2, v0}, Landroid/view/ViewGroup;->indexOfChild($VIEW)I
            move-result v3
            add-int/lit8 v3, v3, 0x1
            invoke-virtual {v2, v1, v3}, Landroid/view/ViewGroup;->addView(${VIEW}I)V
            :done
            return-void
        """,
    )
}

private fun Screen.routeManualCheck() {
    method(owner, "getLayoutId()I").field(Opcode.SGET, "$X/R\$layout;->x_activity_firmware:I")
    method(owner, "bindUI($VIEW)V").apply {
        val action = type(Opcode.NEW_INSTANCE, selection)
        val callback = field(Opcode.IPUT_OBJECT, "$ADAPTER->OooO0O0:Lzd;")
        val card = field(Opcode.SGET, "$ID->cv_banben:I")
        val listen = call(Opcode.INVOKE_VIRTUAL, SET_CLICK)
        anchor(action < callback && reg(callback) == reg(action) && card < listen &&
            (instructions[listen] as FiveRegisterInstruction).registerD == p0Register,
            "separate adapter selection and version card click")
    }
    val hub = owner == HUB
    val source = method(owner, if (hub) "OooOoO0()V" else INIT)
    source.post("GETFIRMWARES", result)
    val host = mutableClassDefBy(owner)
    val originalName = source.name
    val manual = if (hub) "requestReleases" else "initializeOrCheck"
    source.anchor(host.methods.none { it.name == manual }, "unmodified firmware screen")
    // Move the implementation in place, without copying host instructions, labels or try blocks.
    // Remove before changing its signature: the method set hashes on that signature.
    source.anchor(host.methods.remove(source), "registered stock implementation")
    source.setName(manual)
    source.setAccessFlags(AccessFlags.PRIVATE.value)
    if (!hub) source.separateInitialization()
    source.anchor(host.methods.add(source), "unique manual implementation")
    host.addMethod(
        name = originalName,
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        parameters = if (hub) emptyList() else listOf(BUNDLE),
        smali = if (hub) "$BIND\nreturn-void" else """
            const/4 p1, 0x0
            invoke-direct {p0, p1}, $owner->$manual(Z)V
            return-void
        """,
    )
    method(owner, CLICK).apply {
        val beta = clickArm("cv_banben")
        post("GETFIRMWARES", result, beta)
        val card = field(Opcode.SGET, "$ID->cv_banben:I")
        val id = reg(call(Opcode.INVOKE_VIRTUAL, GET_ID) + 1)
        val temp = reg(card)
        anchor(id != temp, "independent ID registers")
        val invoke = if (hub) "invoke-direct {p0}, $owner->$manual()V" else
            "const/4 v$temp, 0x1\ninvoke-direct {p0, v$temp}, $owner->$manual(Z)V"
        addInstructions(card, """
            sget v$temp, $ID->tv_check:I
            if-ne v$id, v$temp, :version
            $invoke
            return-void
            :version
        """)
    }
}

/**
 * Stock never reads the incoming Bundle: getIntent overwrites it. Reuse that parameter slot
 * for an explicit boolean in the private implementation. Only a click passes true; neither
 * saved state nor a pending callback can manufacture a request.
 */
private fun MutableMethod.separateInitialization() {
    val intent = call(Opcode.INVOKE_VIRTUAL, "Landroid/app/Activity;->getIntent()Landroid/content/Intent;")
    val text = call(Opcode.INVOKE_VIRTUAL, "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V")
    val start = field(Opcode.SGET_BOOLEAN, "$URLS->isOtaTest:Z")
    val end = instructions.lastIndex
    anchor(intent == 0 && instructions[1].opcode == Opcode.MOVE_RESULT_OBJECT && reg(1) == p0Register + 1 &&
        text + 1 == start && instructions[end].opcode == Opcode.RETURN_VOID, "unused Bundle and isolated release tail")
    val nullChecks = instructions.take(start).filterIsInstance<BuilderOffsetInstruction>()
    anchor(nullChecks.size == 2 && nullChecks.all {
        it.opcode == Opcode.IF_EQZ && it.target.location.index in setOf(start, end)
    }, "two null exits from local initialization")
    // On the remote screen both null branches originally jumped straight to the request.
    val done = implementation!!.newLabelForIndex(end)
    for (branch in nullChecks) {
        val index = branch.location.index
        replaceInstruction(index, BuilderInstruction21t(Opcode.IF_EQZ, reg(index), done))
    }
    parameterTypes[0] = "Z"
    parameters[0] = MutableMethodParameter(ImmutableMethodParameter("Z", null, null))
    val release = instructions[start]
    addInstructions(start, "$BIND\nreturn-void")
    addInstructions(0, "if-nez p1, :release", ExternalLabel("release", release))
}
