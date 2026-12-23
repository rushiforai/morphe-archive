package sofabaton.privacy

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val SALES = "toAfterSales(Landroid/app/Activity;)V"
private const val BASE = "Lwww/thl/mvp/base/BConfig;"
private const val SURVEY = "${UI}survey/"
private const val SPAN = "${X}utils/TextSpannUtils;->setSpanText(Landroid/content/Context;Landroid/widget/TextView;" +
    "$STRING${STRING}Landroid/text/style/ClickableSpan;)V"

internal fun supportScreens() {
    edit("${X}utils/IntentUtils;", TROUBLE.substringAfter("->")) {
        one("support browser") { it.opcode == Opcode.CONST_CLASS && it.type == "${UI}WebViewActivity;" }
        inert()
    }
    edit(BASE, SALES) { invoke("Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V"); inert() }
    edit("${UI}AboutUsActivity;", CLICK) {
        // This method is already inert in 167. Fail closed if a route appears in another input.
        expect(code.singleOrNull()?.opcode == Opcode.RETURN_VOID, "unexpected About action")
    }
    for (listener in listOf("Lam;", "Lc8;", "Ld50;", "Lo000000;", "Lo0000O00;")) {
        edit(listener, CLICK) {
            val route = invoke(if (listener == "Lam;") "$BASE->$SALES" else TROUBLE)
            val block = arm(route)
            expect(route + 1 == block.last && code[block.last].opcode == Opcode.RETURN_VOID,
                "support click is not isolated")
            remove(block.first..route)
        }
    }
    contactBindings()
    closeScreen("${UI}FqaActivity;", BIND) { invoke("Landroid/webkit/WebView;->loadUrl($STRING)V") }
    val keyDown = "onKeyDown(ILandroid/view/KeyEvent;)Z"
    edit("${UI}FqaActivity;", keyDown) {
        // bindUI no longer initializes the WebView. Delegate back directly to the superclass.
        val delegate = invoke("Landroidx/appcompat/app/AppCompatActivity;->$keyDown")
        expect(invoke("Landroid/webkit/WebView;->canGoBack()Z") < delegate &&
            code[delegate].opcode == Opcode.INVOKE_SUPER, "FAQ key handler")
        remove(0 until delegate)
    }
    closeScreen("${UI}WebViewActivity;", INIT) {
        invoke("Lcom/just/agentweb/AgentWeb\$PreAgentWeb;->go($STRING)Lcom/just/agentweb/AgentWeb;")
    }
    surveys()
}

private fun contactBindings() {
    edit("${UI}device/add/ir/IrTestFailActivity;", BIND) {
        val start = id("tv_contact")
        val click = "Lwww/thl/com/utils/ClickUtils;->clickWithScale(Landroid/view/View;Landroid/view/View\$OnClickListener;)V"
        invoke(click, id("btn_learning") until start)
        val end = invoke(click, start..all.last)
        expect(code[end + 1].opcode == Opcode.RETURN_VOID, "contact continuation")
        remove(start..end)
    }
    edit("${UI}net/SetupHubZeroActivity;", BIND) {
        val start = resource("string", "customer_support_tip")
        val local = resource("string", "customer_support_tip6") until start
        resource("string", "customer_support6", local)
        id("tv_tip2", local)
        invoke(SPAN, local)
        id("tv_tip3", start..all.last)
        remove(start..invoke(SPAN, start..all.last))
    }
    for ((activity, id) in listOf(
        "net/NetTroubleshootingActivity" to "tv_tip",
        "ac/AcControlTroubleshootingActivity" to "tv_tip10",
        "device/DeviceControlTroubleshootingActivity" to "tv_tip10"
    )) {
        edit("$UI$activity;", BIND) {
            val start = id(id)
            val end = invoke(SPAN, start..all.last)
            resource("string", if (id == "tv_tip") "customer_support_tip2" else "devicetroubleshooting_tip10", start..end)
            expect(code[end + 1].opcode == Opcode.RETURN_VOID, "unexpected support span continuation")
            remove(start..end)
        }
    }
}

private fun closeScreen(owner: String, signature: String, validate: Body.() -> Unit) {
    val target = method(owner, signature)
    val body = Body(target)
    body.validate()
    body.inert()
    body.commit()
    val finish = ImmutableMethodReference("${UI}TActivity;", "finish", emptyList<String>(), "V")
    target.implementation!!.addInstruction(0, BuilderInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, body.receiver, 1, finish))
}

private fun surveys() {
    val completed = "${SURVEY}CompletedActivity0;"
    val start = "${SURVEY}StartActivity;"
    val submit = "${SURVEY}SubmitActivity;"
    for ((owner, button) in listOf(completed to "btn_exit", start to "btn_start", submit to "btn_submit")) {
        edit(owner, BIND) {
            id(button)
            if (owner == completed) id("tv_retake")
            inert()
        }
        edit(owner, CLICK) {
            id(button)
            when (owner) {
                completed -> invoke(TROUBLE)
                start -> request("GETSURVEY")
                submit -> invoke("Lo50;-><init>(Ljava/lang/Object;I)V")
            }
            inert()
        }
        closeScreen(owner, INIT) {
            when (owner) {
                completed -> expect(code.singleOrNull()?.opcode == Opcode.RETURN_VOID, "survey completion")
                start -> one("survey preference") { it.string == "wenjuanxx" }
                submit -> invoke("${X}bean/survey/Survey;->getQuestions()Ljava/util/List;")
            }
        }
    }
    for ((callback, destination) in listOf("error" to start, "success" to "${SURVEY}CompletedActivity;")) {
        edit("Lm5;", "$callback$RESPONSE") {
            val cast = one("personal center result") { it.opcode == Opcode.CHECK_CAST && it.type == PERSONAL }
            val block = arm(cast)
            one(destination, block) { it.opcode == Opcode.CONST_CLASS && it.type == destination }
            expect(block.first == cast && code[block.last].opcode == Opcode.RETURN_VOID,
                "survey callback is not isolated")
            remove(block.first until block.last)
        }
    }
    edit("Lo50;", CLICK) {
        // Both U and X have PUTSURVEY in this switch. Resolve the X cast first, never by URL alone.
        val cast = one("X survey submission") { it.opcode == Opcode.CHECK_CAST && it.type == submit }
        val block = arm(cast)
        val send = request("PUTSURVEY", block)
        expect(cast < send.first && send.last + 1 == block.last && code[block.last].opcode == Opcode.RETURN_VOID,
            "survey submission is not isolated")
        remove(block.first until block.last)
    }
}
