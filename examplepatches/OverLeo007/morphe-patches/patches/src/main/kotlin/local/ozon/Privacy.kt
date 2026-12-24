package local.ozon

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val CONTEXT = "Landroid/content/Context;"
private const val AF = "Lcom/appsflyer/AppsFlyerLib;"
private const val STORAGE = APP + "analytics/plugins/af/AppsFlyerConversionStorageImpl"
private const val LISTENER = "$STORAGE\$start\$1\$1;"

@Suppress("unused")
val attributionPatch = patch(
    name = "Limit AppsFlyer attribution",
    description = "Останавливает AppsFlyer после инициализации. Переходы по некоторым рекламным ссылкам могут измениться.",
) {
    compatibleWith(ozon)
    execute {
        check(classDefByOrNull(AF)?.methods?.any {
            it.name == "stop" && it.returnType == "V" &&
                it.parameterTypes.map { arg -> arg.toString() } == listOf("Z", CONTEXT)
        } == true) { "Missing AppsFlyer stop(boolean, Context)" }
        val start = target(
            "$STORAGE;", "start", "V",
            filters = listOf(
                methodCall(definingClass = AF, name = "init"),
                methodCall(definingClass = AF, name = "subscribeForDeepLink"),
                methodCall(definingClass = AF, name = "registerSessionReadyListener"),
            ),
        )
        val init = start.referenceIndex(
            "$AF->init(Ljava/lang/String;Lcom/appsflyer/share/AppsFlyerConversionListener;$CONTEXT)$AF",
        )
        val call = start.instructions[init] as? FiveRegisterInstruction
        check(call?.opcode == Opcode.INVOKE_VIRTUAL && call.registerC == 2 && call.registerF == 3 &&
            start.implementation!!.registerCount == 5 && start.implementation!!.tryBlocks.isEmpty()
        ) { "AppsFlyer init changed" }
        val register = start.referenceIndex(
            "$AF->registerSessionReadyListener(Lcom/appsflyer/share/SessionReadyListener;)V",
        )
        check(register == init + 8 && register == start.instructions.lastIndex - 1 &&
            start.instructions.last().opcode == Opcode.RETURN_VOID &&
            start.referenceIndex("$AF->subscribeForDeepLink(Lcom/appsflyer/share/deeplink/DeepLinkListener;)V") == init + 4
        ) { "AppsFlyer session setup changed" }
        target(LISTENER, "<init>", "V", "$STORAGE;")
        target(LISTENER, "onError", "V", "I", "Ljava/lang/String;")
        // Retain init, opt out through the SDK and resolve the app's deferred-link listener
        // through its original failure branch. Do not start a session or change OzonTracker.
        start.removeInstructions(init + 1, start.instructions.size - init - 1)
        start.addInstructions(
            init + 1,
            """
                const/4 v1, 0x1
                invoke-virtual {v2, v1, v3}, $AF->stop(Z$CONTEXT)V
                new-instance v0, $LISTENER
                invoke-direct {v0, p0}, $LISTENER-><init>($STORAGE;)V
                const/4 v1, -0x1
                const-string v2, "Attribution disabled"
                invoke-virtual {v0, v1, v2}, $LISTENER->onError(ILjava/lang/String;)V
                return-void
            """,
        )
    }
}

@Suppress("unused")
val crashReportsPatch = patch(
    name = "Disable Ozon Sentry reports",
    description = "Отключает отправку отчётов об ошибках и трассировок через Sentry. События рекомендаций Ozon остаются включены.",
) {
    compatibleWith(ozon)
    execute {
        val reporter = APP + "initializers/sentry/CrashReporterInitializer;"
        val dsn = target(
            reporter, "getDsnKey", "Ljava/lang/String;", CONTEXT,
            filters = listOf(methodCall(definingClass = APP + "utils/ContextUtilsKt;", name = "isOzonSelectApplication")),
        )
        dsn.referenceIndex(APP + "utils/ContextUtilsKt;->isOzonSelectApplication($CONTEXT)Z")
        // An empty DSN tells Sentry not to send events. Keep the app's init sequence intact.
        dsn.addInstructions(0, "const-string v0, \"\"\nreturn-object v0")
    }
}
