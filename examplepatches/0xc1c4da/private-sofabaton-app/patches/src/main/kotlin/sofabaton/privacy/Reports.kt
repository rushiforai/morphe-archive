package sofabaton.privacy

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

private const val INPUT = "${UI}device/edit/input/"
private const val CHAT = "Lcom/hyphenate/chat/EMClient;"
private const val GET_EXTRA = "Landroid/content/Intent;->getIntExtra(${STRING}I)I"

internal fun suppressReports() {
    edit("${U1}ChooseProductActivity;", INIT) {
        val update = request("APPUPDATELOG")
        invoke("Lwww/thl/com/utils/AppUtils;->getAppVersionCode()I", update)
        val variant = one("app channel") { it.field == "$URLS->isOtaTest:Z" }
        expect(variant < update.first, "unexpected chooser channel")
        removeKeepingDefault(variant..update.last, 1)
        // The adjacent account assignment is not SDK work. Leave it and the try handler alone.
        val sdk = invoke("$CHAT->getInstance()$CHAT")
        val logout = invoke("$CHAT->logout(ZLcom/hyphenate/EMCallBack;)V")
        expect(update.last < sdk && sdk < logout && code[sdk - 1].field == "Lwww/thl/mvp/base/BConfig;->account:$STRING",
            "unexpected chooser SDK block")
        remove(sdk..logout)
    }
    edit("${UI}ScanActivity;", INIT) {
        val message = request("SYSTEMMESSAGE")
        expect(code[message.last + 1].call == "Landroid/app/Activity;->getIntent()Landroid/content/Intent;",
            "missing scan intent join")
        removeKeepingDefault(message, 3)
    }
    edit(LEGACY, "OooOoO0()V") { request("ISSURVEY"); inert() }
    edit("${UI}net/ReportChannelActivity;", CLICK) { remove(request("REPORTCHANNEL")) }
    edit("Lg3;", "onCheckedChanged(${X}ui/views/SwitchButton;Z)V") { remove(request("SETAPISTATE")) }
    edit("${APP}u/ui/activity/add/learn/LearnThirdStepActivity;", INIT) { remove(request("ADDLOG")) }
    val macro = "${X}bean/MacroBean;"
    edit("${UI}device/add/rf/RfLearnFillDeviceMsgActivity;",
        "OooOoO(${STRING}IILjava/util/ArrayList;Ljava/util/ArrayList;I$macro$macro)V") {
        remove(request("ADDLOG"))
    }
    for (vendor in listOf("Hue", "Roku", "Sonos")) {
        edit("${UI}device/add/wifi/${vendor}SetDeviceMsgActivity;", CLICK) {
            val log = request("ADDLOG")
            // Hue also passes this zero as the power type in the subsequent local save.
            if (vendor == "Hue") {
                val power = one("power type") { it.string == "power_type" }
                val save = code[power + 1] as FiveRegisterInstruction
                expect(power > log.last && code[power + 1].call == "Ls00;->OooO0o0(${STRING}I)V",
                    "missing Hue continuation")
                remove(log, setOf(zero(log, save.registerE)))
            } else {
                remove(log)
            }
        }
    }
    inputSharing()
}

private fun Body.zero(range: IntRange, register: Int) = one("zero for v$register", range) {
    it.opcode == Opcode.CONST_4 && it.a == register && (it as NarrowLiteralInstruction).narrowLiteral == 0
}

private fun Body.removeKeepingDefault(range: IntRange, count: Int) {
    val extras = code.drop(range.last + 1).filter { it.call == GET_EXTRA }
    expect(extras.size == count, "expected $count intent defaults, found ${extras.size}")
    val default = extras.map { (it as FiveRegisterInstruction).registerE }.distinct().unique("intent default")
    remove(range, setOf(zero(range, default)))
}

private fun inputSharing() {
    for ((callback, screen) in listOf("LoO00Oo00;" to "AskInputStateActivity", "Ltk;" to "InputDirectActivity")) {
        val owner = "$INPUT$screen;"
        edit(callback, "success(Ljava/util/List;)V") {
            val share = request("SHAREINPUTCONFIG")
            val load = one("input activity") { it.opcode == Opcode.IGET_OBJECT && it.field == "$callback->OooO00o:$owner" }
            val finish = invoke("$owner->OooOoO0($owner)V")
            expect(load < share.first && share.last + 1 == finish &&
                code[load].a == (code[finish] as FiveRegisterInstruction).registerC,
                "local input completion missing")
            // Keep the original captured activity and the exact same local completion as fail().
            remove(0 until finish, setOf(load))
        }
    }
    edit("${INPUT}SourceConfigurationActivity;", CLICK) {
        val local = invoke("Lq90;->OooO0Oo(Ljava/util/List;)V")
        val share = request("SHAREINPUTCONFIG")
        expect(local < share.first && code[share.last + 1].opcode == Opcode.RETURN_VOID, "input save continuation")
        remove(local + 1..share.last)
    }
}
