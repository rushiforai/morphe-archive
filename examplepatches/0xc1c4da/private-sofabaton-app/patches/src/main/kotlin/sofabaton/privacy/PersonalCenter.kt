package sofabaton.privacy

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

internal const val PERSONAL = "${X}ui/fragment/PersonalCenterFragment;"
private const val FIND = "Landroid/view/View;->findViewById(I)Landroid/view/View;"
private const val LISTEN = "Lwww/thl/com/utils/ClickUtils;->click(Landroid/view/View;Landroid/view/View\$OnClickListener;)V"
private const val VISIBILITY = "Landroid/view/View;->setVisibility(I)V"
private const val SURVEY = "OooOO0O()V"

internal fun personalCenter() {
    edit(PERSONAL, "OooO0o$VIEW") {
        val hub = id("tv_hub_name")
        val settings = id("iv_setting")
        val number = id("tv_num")
        val survey = id("cv_wenjuan", 0 until hub)
        val tip = id("tv_tip")
        val badge = id("tv_num2")
        for (range in listOf(survey until hub, tip until number, badge until settings)) {
            invoke(FIND, range)
            expect(code[range.last].opcode == Opcode.IPUT_OBJECT &&
                code[range.last].field?.startsWith("$PERSONAL->") == true, "missing badge binding")
            remove(range)
        }

        for (name in listOf("tv_changjianwenti", "tv_diaoyan", "v_shouhoufankui")) {
            val action = id(name)
            expect(code[action + 1].call == FIND && code[action + 2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                code[action + 3].call == LISTEN, "unexpected $name listener")
            remove(action..action + 3)
        }

        val card = id("cv_wenjuan", settings..all.last)
        val exit = id("iv_exitwenjuan")
        val mqtt = id("v_mqtt_line")
        invoke(LISTEN, card until exit)
        invoke(LISTEN, exit until mqtt)
        // The MQTT tail consumes the singleton and BOTH visibility constants defined among the
        // survey bindings. Retain their original definitions, never guess spare registers.
        val check = invoke("Ls10;->OooOOOO()Z", mqtt..all.last)
        val singleton = (code[check] as FiveRegisterInstruction).registerC
        val state = one("MQTT state", card until mqtt) {
            it.opcode == Opcode.SGET_OBJECT && it.field == "Ld5;->OooO00o:Ls10;" && it.a == singleton
        }
        val visibility = code.drop(check).filter { it.call == VISIBILITY }
        val registers = visibility.map { (it as FiveRegisterInstruction).registerD }.distinct()
        expect(visibility.size == 4 && registers.size == 2, "unexpected MQTT visibility assignments")
        val constants = registers.map { reg ->
            one("MQTT visibility v$reg", card until mqtt) {
                it is NarrowLiteralInstruction && it.opcode in listOf(Opcode.CONST_4, Opcode.CONST_16) && it.a == reg
            }
        }
        expect(constants.map { (code[it] as NarrowLiteralInstruction).narrowLiteral }.toSet() == setOf(0, 8),
            "unexpected MQTT visibility values")
        remove(card until mqtt, (constants + state).toSet())
    }
    edit(PERSONAL, SURVEY) { request("ISSURVEY"); inert() }
    edit(PERSONAL, "handleEvent4(Lrj;)V") {
        // The event count is read once for visibility and again for the displayed value.
        val reads = code.count { it.opcode == Opcode.IGET && it.field == "Lrj;->OooO00o:I" }
        expect(reads == 2, "expected two support count reads, found $reads")
        invoke("Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V")
        inert()
    }
    edit(PERSONAL, CLICK) {
        one("X2 settings") { it.opcode == Opcode.CONST_CLASS && it.type == "${UI}x2setting/X2SettingActivity;" }
        val exit = id("iv_exitwenjuan")
        val card = id("cv_wenjuan")
        val survey = id("tv_diaoyan")
        val mqtt = id("tv_mqtt")
        val faq = id("tv_changjianwenti")
        val feedback = id("v_shouhoufankui")
        val legal = id("tv_yinsizhengce")
        for ((start, next) in listOf(exit to card, card to survey, survey to mqtt, faq to feedback, feedback to legal)) {
            expect(code[start + 1].opcode == Opcode.IF_NE && branch(start + 1) == next,
                "unexpected personal center branch at $start")
        }
        invoke("$PERSONAL->$SURVEY", card until survey)
        invoke("$PERSONAL->$SURVEY", survey until mqtt)
        invoke(TROUBLE, feedback until legal)
        remove(exit until mqtt)
        remove(faq until legal)
    }
}
