package sofabaton.privacy

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference

private const val CHAT = "Lcom/hyphenate/chat/EMClient;"
private const val INSTANCE = "$CHAT->getInstance()$CHAT"
private const val OPTIONS = "Lcom/hyphenate/chat/EMOptions;"
private const val FORWARD = "$CHAT->sendFCMTokenToServer($STRING)V"
private const val FIREBASE = "Lcom/google/firebase/messaging/FirebaseMessaging;"
private const val TASK = "Lcom/google/android/gms/tasks/Task;"
private const val LOG = "Lcom/lzy/okgo/interceptor/HttpLoggingInterceptor"
private const val LEVEL = "$LOG\$Level;"
internal const val LEGACY = "${APP}u/ui/activity/MainActivity;"
internal const val TROUBLE = "${X}utils/IntentUtils;->toTroubleshooting(Landroid/app/Activity;$STRING)V"

internal fun applyPrivacy() {
    privacyResources()
    edit("${U1}SofabatonApp;", "onCreate()V") {
        quietLogging()
        val options = one("EMOptions") { it.opcode == Opcode.NEW_INSTANCE && it.type == OPTIONS }
        val init = invoke("$CHAT->init(Landroid/content/Context;$OPTIONS)V")
        expect(invoke(INSTANCE) in options until init &&
            (code[init] as FiveRegisterInstruction).registerE == code[options].a, "EM initialization")
        remove(options..init)
    }
    edit("Ll5;", "onSuccess(Looo0o;)V") { quietLogging() }
    mainScreens()
    supportSdk()
    suppressReports()
    connectionChecks()
    personalCenter()
    supportScreens()
}

private fun Body.quietLogging() {
    val body = one("logging BODY") { it.opcode == Opcode.SGET_OBJECT && it.field == "$LEVEL->BODY:$LEVEL" }
    val set = invoke("$LOG;->setPrintLevel($LEVEL)V")
    expect(set == body + 1 && (code[set] as FiveRegisterInstruction).registerD == code[body].a,
        "BODY must feed setPrintLevel")
    replace(body, BuilderInstruction21c(Opcode.SGET_OBJECT, code[body].a,
        ImmutableFieldReference(LEVEL, "NONE", LEVEL)))
}

private fun mainScreens() {
    for ((owner, signature) in listOf("${X}XMainActivity;" to BIND, "${U1}ui/UMainActivity;" to BIND, LEGACY to INIT)) {
        edit(owner, signature) {
            val unread = request("GETUNREADNUM")
            val start = invoke("$FIREBASE->getInstance()$FIREBASE")
            val token = invoke("$FIREBASE->getToken()$TASK")
            val end = invoke("$TASK->addOnCompleteListener(Lcom/google/android/gms/tasks/OnCompleteListener;)$TASK")
            expect(unread.last < start && token in start..end && code[end + 1].opcode == Opcode.RETURN_VOID,
                "unexpected token callback continuation")
            remove(unread)
            remove(start..end)
        }
    }
    // Only X's hub activation report. Do not touch similarly named endpoints in other screens.
    edit("${X}XMainActivity;", INIT) {
        val report = request("LOGIN")
        val hub = "${X}bean/HubBean;"
        val start = report.first
        expect(code[start - 3].opcode == Opcode.CHECK_CAST && code[start - 3].type == hub &&
            code[start - 2].opcode == Opcode.IF_NEZ && branch(start - 2) == start &&
            code[start - 1].opcode == Opcode.GOTO && branch(start - 1) == report.last + 1,
            "activation branch must join the no-hub path")
        for (field in listOf("mac:$STRING", "firmware_version:I", "hardware_version:I", "production_batch:$STRING")) {
            one(field, report) { it.field == "$hub->$field" }
        }
        val activation = one("activation", report) { it.string == "activation" }
        val params = "Lcom/lzy/okgo/request/base/Request;"
        expect(code[activation + 1].call == "$params->params($STRING$STRING[Z)$params" &&
            (code[activation + 1] as FiveRegisterInstruction).registerD == code[activation].a &&
            invoke("Lgj;-><init>(I)V", report) > activation, "not the hub activation callback")
        remove(report)
    }
}

private fun supportSdk() {
    for ((owner, count) in listOf("Lm1;" to 1, "Lc00;" to 2, "${U1}MyFirebaseMessagingService;" to 1)) {
        edit(owner, if (owner.startsWith(U1)) "onNewToken($STRING)V" else "onComplete($TASK)V") {
            val forwards = code.count { it.call == FORWARD }
            expect(forwards == count, "expected $count FCM forwards, found $forwards")
            inert()
        }
    }
    val notification = "Lcom/hyphenate/notification/EMNotificationMessage;"
    val receiver = "${U1}EasemobReceiver;"
    val args = "(Landroid/content/Context;$notification)V"
    edit(receiver, "onNotificationClick$args") { invoke(TROUBLE); inert() }
    edit(receiver, "onNotifyMessageArrived$args") { invoke("$notification->getExtras()$STRING"); inert() }
    edit("Ljm0;", "OooOOOO()V") {
        expect(invoke(INSTANCE) < invoke("$CHAT->logout(Z)I"), "chat cleanup")
        inert()
    }
    edit("Ljm0;", "OooOoO0()V") { request("SETREAD"); inert() }
    edit("LoOo00o00;", "run()V") {
        val push = all.filter { code[it].field == "$URLS->GETPUSHLOGINMSG:$STRING" }
        expect(push.size == 2, "expected two push dispatches, found ${push.size}")
        for (anchor in push) {
            val block = arm(anchor)
            val request = request("GETPUSHLOGINMSG", block)
            expect(request.last == block.last - 1 && code[block.last].opcode == Opcode.RETURN_VOID,
                "unexpected push continuation")
            remove(block.first..request.last)
        }
    }
    edit("Lgj;", "success$RESPONSE") {
        val sdk = invoke(INSTANCE)
        val block = arm(sdk)
        val send = one("chat SDK callback", block) {
            val ref = it.ref as? MethodReference
            ref?.definingClass == CHAT && ref.parameterTypes.lastOrNull()?.toString() == "Lcom/hyphenate/EMCallBack;"
        }
        expect(sdk < send && code[block.first].call == "Lcom/lzy/okgo/model/Response;->body()Ljava/lang/Object;",
            "unexpected SDK case")
        // This case alone contains a protected JSON parse. Keep its try range and catch target
        // nonempty, and the other event-bus and no-op cases intact.
        replace(block.first, BuilderInstruction10x(Opcode.RETURN_VOID))
        for (i in block.first + 1..send) replace(i, BuilderInstruction10x(Opcode.NOP))
    }
}

private fun connectionChecks() {
    edit("Lio;", "onAccept()V") {
        for ((path, listener) in listOf("upgrade2/CheckUpgradeX2Utils" to "Lj20;", "upgrade/CheckUpgradeXUtils" to "Lk20;")) {
            val checker = "${X}utils/$path"
            val make = invoke("$listener-><init>(Ll20;)V")
            val set = invoke("$checker;->setListener($checker\$Listener;)V")
            val check = invoke("$checker;->check(Landroid/app/Activity;)V")
            val arg = (code[set] as FiveRegisterInstruction).registerD
            val reload = code[set + 1]
            val ok = method(listener, "ok()V")
            expect(set == make + 1 && (code[make] as FiveRegisterInstruction).registerC == arg &&
                check == set + 2 && reload.opcode == Opcode.IGET_OBJECT && reload.a != arg &&
                reload.field?.endsWith(":$checker;") == true &&
                reload.a == (code[check] as FiveRegisterInstruction).registerC &&
                code.none { it.call == ok.toString() }, "listener does not reach $path.check")
            replace(check, BuilderInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, arg, 1, ok))
        }
    }
}
