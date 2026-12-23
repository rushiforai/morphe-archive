package sofabaton.catalogues

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val TYPE = "${X}bean/TypeBean;"
private const val POWER = "${LEARN}LearnPowerActivity;"

internal fun MutableMethod.offlineLearning() {
    val brand = "$LEARN_TYPE->OooO0oO:${X}bean/BrandBean;"
    val start = site("$BASE->getP()Llj;")
    check(site(brand) < start && code[site(brand)].opcode == Opcode.IPUT_OBJECT)
    val id = "$TYPE->etype_id:$STRING"
    method(TYPE, "<init>($STRING$STRING)V").site(id)
    method("${LEARN}LearnListActivity;", CLICK).apply {
        val fallback = site(id)
        check(code[fallback].opcode == Opcode.IPUT_OBJECT && code[fallback].a == code[fallback - 1].a &&
            (code[fallback - 1].ref as? StringReference)?.string == "1"
        ) { "Catalogues: $this changed learning fallback" }
    }
    method("Lfe;", CLICK).apply {
        val power = destination(POWER)
        check(previous(power, NAV) > previous(power, LEARN_TYPE))
    }
    // This is also the null-intent branch target. Run before the presenter,
    // including its database and cached-list fast paths.
    before(start, """
        const-string t0, "ir"
        invoke-static {t0}, $POLICY->enabled($STRING)Z
        move-result t0
        if-nez t0, :online
        new-instance t0, $TYPE
        const-string t1, "1"
        invoke-static {p0}, $POLICY->genericName($CTX)$STRING
        move-result-object t2
        invoke-direct {t0, t1, t2}, $TYPE-><init>($STRING$STRING)V
        invoke-static {p0}, $NAV
        move-result-object t1
        const-class t2, $POWER
        iput-object t2, t1, Ls00;->OooO0OO:Ljava/lang/Class;
        const-string t2, "TypeBean"
        invoke-virtual {t1, t2, t0}, Ls00;->OooO0oO(${STRING}Ljava/io/Serializable;)V
        const-string t2, "BrandBean"
        iget-object t0, p0, $brand
        invoke-virtual {t1, t2, t0}, Ls00;->OooO0oO(${STRING}Ljava/io/Serializable;)V
        invoke-virtual {t1}, Ls00;->OooO0O0()V
        invoke-virtual {p0}, $ACTIVITY->finish()V
        return-void
        :online
    """)
}

private fun MutableMethod.cast(type: String) = code.indices.filter {
    code[it].opcode == Opcode.CHECK_CAST && code[it].ref?.toString() == type
}.unique("$this: $type cast")

private fun MutableMethod.matchStep(signature: String) {
    val manager = site("$KEY_SCREEN->OooOOO0:$MATCH")
    val call = sites("$MATCH->$signature").filter { it > manager }.unique("$this: X2 $signature")
    check(code[manager].opcode == Opcode.IGET_OBJECT && code[call].args.first() == code[manager].a)
    gate(manager, "ir", "v${code[manager].b}")
}

internal fun gateMatching() {
    method(KEY_SCREEN, INIT).active("ir")
    method("Lee;", CLICK).apply {
        val ids = matchCall(TIP_SCREEN)
        val dialog = code[previous(ids, "$LOADING->show()V")].args.single()
        val handler = implementation!!.tryBlocks.filter {
            ids in it.start.location.index until it.end.location.index &&
                it.exceptionHandler.exceptionType == "Ljava/lang/Exception;"
        }.unique("$this: X2 matching exception handler").exceptionHandler.handler.location.index
        check(code[handler].opcode == Opcode.MOVE_EXCEPTION && code[handler].a != dialog)
        before(handler + 1, "invoke-virtual {v$dialog}, $LOADING->dismiss()V")
        // Check at the typed activity cast, before even the baseline's lazy initializer.
        val tip = cast(TIP_SCREEN)
        gate(tip + 1, "ir", "v${code[tip].a}")
        matchStep("groupKeyNotWork(Ljava/util/List;$RESULT)V")
    }
    method("Lfe;", CLICK).matchStep("keyIsWorking(Lcom/kookong/app/data/RcTestRemoteKeyV3;$RESULT)V")

    // Kookong is not an OkGo request. Dismiss the stock loading UI, then
    // suppress late navigation and key-group callbacks in just the X2 arms.
    method("Ls10;", "onSuccess($STRING$OBJ)V").apply {
        val tip = cast(TIP_SCREEN)
        val dismiss = previous(destination(KEY_SCREEN), "$LOADING->dismiss()V")
        check(tip < dismiss)
        gate(dismiss + 1, "ir", "v${code[tip].a}", active = true)
    }
    method("Ls10;", "onFail(Ljava/lang/Integer;$STRING)V").apply {
        val tip = cast(TIP_SCREEN)
        previous(tip, "$LOADING->dismiss()V")
        gate(tip + 1, "ir", "v${code[tip].a}", active = true)
    }
    for (callback in listOf("onError()V", "onMatchedIR($STRING)V", "onNextGroupKey(Ljava/util/List;)V", "onNotMatchIR()V")) {
        method("Lu2;", callback).apply {
            val activity = cast(KEY_SCREEN)
            gate(activity + 1, "ir", "v${code[activity].a}", active = true)
        }
    }
}
