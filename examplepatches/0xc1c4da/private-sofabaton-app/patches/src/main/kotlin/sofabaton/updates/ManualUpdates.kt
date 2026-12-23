package sofabaton.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val POLICY = "Lorg/local/x2/FeaturePolicy;"
private const val DIALOG = "$X/ui/dialog/AppUpdateLogDialog;"
private const val BUTTON = "LoO00OO0O;"
private const val CHOOSE = "OooO0Oo($FIRMWARE)V"
private const val REMOTE_TIP = "$ACTIVITY/upgrade/X2RemoteTipActivity;"
private const val WALL_TIP = "$SETTINGS/wb/ota/WbUpradeTipActivity;"

/** Called only after the permanent polling changes and the common preferences extension. */
internal fun applyUpdates() {
    settingsActions()
    notesOnly()
    for ((click, device, destination) in listOf(
        Triple("Lcv;", "Remote", REMOTE),
        Triple("Ldv;", "Repeater", REPEATER),
        Triple("Lev;", "Wb", WALL),
    )) {
        method(click, CLICK).apply {
            val online = field(Opcode.IGET_BOOLEAN, "$BEAN->isOnline:Z")
            val launch = type(Opcode.CONST_CLASS, destination)
            val activity = "$SETTINGS/Paired${device}ListActivity;"
            anchor(instructions[online - 2].opcode == Opcode.CHECK_CAST &&
                instructions[online - 2].getReference<TypeReference>()?.type == activity &&
                reg(online - 2) == p0Register && instructions[online - 1].opcode == Opcode.SGET &&
                reg(online - 1) != p0Register &&
                instructions[online + 1].opcode == Opcode.IF_NEZ && reg(online + 1) == reg(online) &&
                target(online + 1) in online + 2 until launch, "online branch to $destination")
            gate(online, context = true)
        }
    }
    screens.forEach { it.guardLookups() }
    firmwareActions()
    lateDownloadActions()
}

/** Morphe allocates t0 by liveness, including at switch joins. Only explicit UI actions show a notice. */
internal fun MutableMethod.gate(index: Int, key: String = "firmware", context: Boolean = false) {
    // addInstructions inserts before existing labels. Reject any unexpected inbound edge that
    // would bypass a gate. At entry a method invocation always starts at instruction zero.
    anchor(index == 0 || instructions[index].location.labels.isEmpty(), "fall-through $key policy site")
    val check = if (context) "invoke-static {p0, t0}, $POLICY->allow(Landroid/content/Context;Ljava/lang/String;)Z"
        else "invoke-static {t0}, $POLICY->enabled(Ljava/lang/String;)Z"
    addInstructions(index, """
        const-string t0, "$key"
        $check
        move-result t0
        if-nez t0, :allowed
        return-void
        :allowed
    """)
}

/** Disable OkGo's implicit retry on release lookups; stock follow-up requests already use zero. */
private fun MutableMethod.guardLookup(index: Int, key: String = "firmware") {
    anchor(instructions[index].location.labels.isEmpty(), "fall-through $key dispatch")
    val receiver = (instructions[index] as FiveRegisterInstruction).registerC
    val request = if (receiver < p0Register) "v$receiver" else "p${receiver - p0Register}"
    addInstructions(index, """
        const/4 t0, 0x0
        invoke-virtual {$request, t0}, $REQUEST->retryCount(I)$REQUEST
    """)
    gate(index, key)
}

private fun settingsActions() {
    method(X2, CLICK).apply {
        val app = clickArm("tv_check")
        val firmware = clickArm("tv_hubgujian")
        val execute = post("APPUPDATELOG", "Lm5;", app)
        anchor(app.last < firmware.first && type(Opcode.CONST_CLASS, HUB) in firmware,
            "distinct app and hub update cases")
        // Descending edits leave the targets of the preceding if-ne instructions on the
        // original row loads. Never replace the method or touch the interleaved backup arm.
        gate(firmware.first, context = true)
        guardLookup(execute, "app")
        gate(app.first, "app", context = true)
    }
    method("Lm5;", "success$RESPONSE").apply {
        val cast = type(Opcode.CHECK_CAST, X2)
        val end = instructions.indices.first { it > cast && instructions[it].opcode == Opcode.RETURN_VOID }
        anchor((cast until end).any {
            instructions[it].getReference<MethodReference>()?.definingClass == DIALOG
        }, "settings result constructs app notes")
        // Before parsing, encompassing the normal, error and finally dialog paths.
        gate(cast + 1, "app")
    }
}

private fun notesOnly() {
    method(DIALOG, "onViewCreated(${VIEW}Landroid/os/Bundle;)V").apply {
        val ok = field(Opcode.SGET, "$ID->btn_queding:I")
        val cancel = field(Opcode.SGET, "$ID->btn_quxiao:I")
        val find = "$VIEW->findViewById(I)$VIEW"
        val confirm = call(Opcode.INVOKE_VIRTUAL, find, ok until cancel)
        val hide = call(Opcode.INVOKE_VIRTUAL, find, cancel..instructions.lastIndex)
        val ctor = call(Opcode.INVOKE_DIRECT, "$BUTTON-><init>(${DIALOG}I)V", ok until cancel)
        val listen = call(Opcode.INVOKE_VIRTUAL, SET_CLICK, ok until cancel)
        val button = reg(confirm + 1)
        val listener = instructions[listen] as FiveRegisterInstruction
        anchor(
            instructions[confirm + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                instructions[hide + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                reg(ok) == (instructions[confirm] as FiveRegisterInstruction).registerD &&
                reg(cancel) == (instructions[hide] as FiveRegisterInstruction).registerD &&
                confirm < ctor && ctor < listen && listener.registerC == button &&
                listener.registerD == (instructions[ctor] as FiveRegisterInstruction).registerC &&
                implementation!!.tryBlocks.isEmpty(),
            "confirm listener and terminal cancel visibility block",
        )
        val secondary = reg(hide + 1)
        removeInstructions(hide + 2, instructions.size - hide - 2)
        addInstructions(hide + 2, """
            const/16 t0, 0x8
            invoke-virtual {v$secondary, t0}, $VIEW->setVisibility(I)V
            return-void
        """)
        addInstructions(confirm + 2, """
            check-cast v$button, Landroid/widget/TextView;
            sget t0, Landroid/R${'$'}string;->ok:I
            invoke-virtual {v$button, t0}, Landroid/widget/TextView;->setText(I)V
        """)
    }
    // Both buttons use this dedicated listener. Remove the market intent and its exception
    // handler together; the stock dialog field is resolved, not assumed to have a fixed name.
    val listener = mutableClassDefBy(BUTTON)
    method(BUTTON, CLICK).apply {
        val dialog = instructions.mapNotNull { it.getReference<FieldReference>() }
            .filter { it.definingClass == BUTTON && it.type == DIALOG }.one("$this dialog field")
        val launch = call(Opcode.INVOKE_VIRTUAL, "Landroidx/fragment/app/Fragment;->startActivity(Landroid/content/Intent;)V")
        val dismiss = "Landroidx/fragment/app/DialogFragment;->dismiss()V"
        call(Opcode.INVOKE_VIRTUAL, dismiss, 0 until launch)
        call(Opcode.INVOKE_VIRTUAL, dismiss, launch..instructions.lastIndex)
        anchor(instructions.filterIsInstance<SwitchPayload>().singleOrNull()?.switchElements?.size == 1 &&
            listener.methods.remove(this), "dedicated two-action app update listener")
        listener.addMethod(
            name = name,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            parameters = listOf(VIEW),
            smali = """
                iget-object p1, p0, $dialog
                invoke-virtual {p1}, $dismiss
                return-void
            """,
        )
    }
}

private fun Screen.guardLookups() {
    // Identify the relocated release code by the stock request and screen-specific result,
    // not by a generated method name. The separate beta gesture stays user initiated.
    val click = method(owner, CLICK)
    val releases = mutableClassDefBy(owner).methods.filter { candidate ->
        candidate != click && candidate.implementation != null && candidate.instructions.any {
            it.getReference<FieldReference>()?.toString() == "$URLS->GETFIRMWARES:Ljava/lang/String;"
        }
    }.one("$owner release request")
    releases.guardLookup(releases.post("GETFIRMWARES", result))
    click.apply {
        guardLookup(post("GETFIRMWARES", result, clickArm("cv_banben")))
        gate(0, context = true)
    }
    method(result, "success$RESPONSE").apply {
        call(Opcode.INVOKE_VIRTUAL, "Lwww/thl/mvp/superadapter/SingleAdapter;->setData(Ljava/util/List;)V")
        anchor(instructions.none {
            val ref = it.getReference<MethodReference>()
            ref?.toString() == EXECUTE || ref?.definingClass == "Lzd;"
        }, "release data cannot dispatch an upgrade")
        gate(0)
    }
    method(result, "error$RESPONSE").gate(0)
}

private fun MutableMethod.guardSelection(screen: String, destination: String) {
    val cast = type(Opcode.CHECK_CAST, screen)
    val launch = type(Opcode.CONST_CLASS, destination)
    anchor(reg(cast) == p0Register && cast < launch &&
        (cast until launch).none { instructions[it].opcode == Opcode.RETURN_VOID },
        "$screen selection opens $destination")
    gate(cast + 1, context = true)
}

private fun firmwareActions() {
    method("Lso;", CHOOSE).apply {
        val cast = type(Opcode.CHECK_CAST, REMOTE)
        val execute = post("CHECKFIRMWAREUPGRADE", "LoOOO00;")
        anchor(reg(cast) == p0Register && cast < execute, "remote selection before check")
        gate(execute)
        gate(cast + 1, context = true)
        guardSelection(REPEATER, "$ACTIVITY/upgrade/X2RepeaterUpradeActivity;")
    }
    method("Lu2;", CHOOSE).guardSelection(HUB, "$ACTIVITY/upgrade/X2HubUpgradeActivity;")
    method("Li20;", CHOOSE).guardSelection(WALL, WALL_TIP)
    method(REMOTE, "OooOoO($FIRMWARE$FIRMWARE)V").apply {
        gate(post("CHECKFIRMWAREUPGRADE", "Lnz;"))
        gate(0)
    }
    method(REMOTE, "OooOoO0($REMOTE$FIRMWARE$FIRMWARE$FIRMWARE)V").apply {
        type(Opcode.CONST_CLASS, REMOTE_TIP)
        gate(0)
    }
    method(HUB, "OooOoO($FIRMWARE)V").apply {
        val url = field(Opcode.IGET_OBJECT, "$FIRMWARE->url:Ljava/lang/String;")
        val get = call(Opcode.INVOKE_STATIC, "Lcom/lzy/okgo/OkGo;->get(Ljava/lang/String;)Lcom/lzy/okgo/request/GetRequest;")
        val download = type(Opcode.NEW_INSTANCE, "Lj5;")
        val execute = call(Opcode.INVOKE_VIRTUAL, EXECUTE)
        anchor(url < get && get < download && download < execute, "selected firmware URL → GET → download")
        gate(execute)
        gate(0)
    }
    for ((screen, id, destination) in listOf(
        Triple(REMOTE_TIP, "btn_go", "$ACTIVITY/upgrade/X2RemoteUpgradeActivity;"),
        Triple(WALL_TIP, "btn_pressed", "$SETTINGS/wb/ota/WbUpradeActivity;"),
    )) {
        method(screen, CLICK).apply {
            val arm = clickArm(id)
            anchor(type(Opcode.CONST_CLASS, destination) in arm, "$id opens $destination")
            gate(arm.first, context = true)
        }
    }
}

/** The non-X2 branch of the same hub screen waits on a local reply before and after the GET. */
private fun lateDownloadActions() {
    for (signature in listOf("OooO0O0(Lr90;)V", "onFail(I)V")) {
        method("Lo00O0OO0;", signature).apply {
            val cast = type(Opcode.CHECK_CAST, HUB)
            val launch = type(Opcode.CONST_CLASS, "$ACTIVITY/upgrade/XRemoteUpgradeActivity;")
            val download = call(Opcode.INVOKE_VIRTUAL, "$HUB->OooOoO($FIRMWARE)V")
            anchor(cast < launch && launch < download, "remote launch or hub download")
            gate(cast + 1)
        }
    }
    method("Lj5;", "onSuccess$RESPONSE").apply {
        val callback = type(Opcode.NEW_INSTANCE, "Lo000O0O0;")
        val send = call(Opcode.INVOKE_VIRTUAL, "Lq90;->OooO0Oo(Ljava/util/List;)V")
        anchor(callback < send && send < type(Opcode.CHECK_CAST, HUB), "hub download continuation")
        gate(callback)
    }
    for (signature in listOf("onReceive(Lr90;)V", "onFail(I)V")) {
        method("Lo000O0O0;", signature).apply {
            // The same onReceive also refreshes the local version. Restrict this to j5's arm.
            val result = type(Opcode.CHECK_CAST, "Lj5;")
            val launch = type(Opcode.CONST_CLASS, "$ACTIVITY/upgrade/XUpgradeActivity;")
            anchor(result < launch && (result until launch).none { instructions[it].opcode == Opcode.RETURN_VOID },
                "download callback opens upgrade")
            gate(result + 1)
        }
    }
}
