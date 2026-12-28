package app.polishapps.patches.polomarket.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.singleClass
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.polomarket.shared.editDartLibrary
import app.polishapps.patches.polomarket.shared.replaceDartString
import app.polishapps.patches.shared.Constants.COMPATIBILITY_POLOMARKET
import app.polishapps.patches.shared.prependReturn
import app.polishapps.patches.shared.privacyManifestPatch

private const val APPSFLYER_PLUGIN = "Lcom/appsflyer/appsflyersdk/AppsflyerSdkPlugin;"
private const val REDLINK_EVENTS = "Lpl/redlink/push/service/EventsService;"
private const val METHOD_CALL = "Lio/flutter/plugin/common/MethodCall;"
private const val RESULT = "Lio/flutter/plugin/common/MethodChannel\$Result;"

private val manifestPatch = privacyManifestPatch(COMPATIBILITY_POLOMARKET)

/** Dart starts Sentry, also its Android part, with this address. `.invalid` never resolves. */
private val sentryPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    execute {
        editDartLibrary {
            replaceDartString(
                "https://c53016362257486e8eaf825d639e8743@sentry.appchance.shop/57",
                "https://c53016362257486e8eaf825d639e8743@sentry.nohost.invalid/57",
            )
        }
    }
}

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry",
    description = "Blocks AppsFlyer, Firebase Analytics, Sentry and the usage events sent to User.com and Redlink, " +
        "and removes the advertising ID permissions. Push notifications keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_POLOMARKET)

    dependsOn(manifestPatch, sentryPatch)

    execute {
        val success = classDefByOrNull(RESULT)?.methods
            ?.singleOrNull { it.parameterTypeNames() == listOf("Ljava/lang/Object;") }?.name
            ?: throw PatchException("$RESULT: success method not found")

        // AppsFlyer is started and used only through its Flutter plugin. Answer the way the plugin does.
        mapOf(
            "initSdk" to "const-string v0, \"success\"",
            "startSDK" to "const/4 v0, 0x0",
            "startSDKwithHandler" to "const/4 v0, 0x0",
            "logEvent" to "sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
        ).forEach { (name, answer) ->
            methodIn(APPSFLYER_PLUGIN, name) { it.name == name }.prependReturn(
                """
                    $answer
                    invoke-interface { p2, v0 }, $RESULT->$success(Ljava/lang/Object;)V
                    return-void
                """,
            )
        }

        // User.com also delivers push messages, so only the calls named "send...Event" are dropped.
        val userCom = singleClass("User.com plugin") { classDef ->
            classDef.methods.any { it.name == "onAttachedToEngine" && "user_com_flutter_sdk" in it.strings() }
        }
        val methodName = classDefByOrNull(METHOD_CALL)?.fields?.singleOrNull { it.type == "Ljava/lang/String;" }?.name
            ?: throw PatchException("$METHOD_CALL: method name not found")
        methodIn(userCom.type, "call handler") { it.name == "onMethodCall" }.apply {
            addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p1
                    iget-object v0, v0, $METHOD_CALL->$methodName:Ljava/lang/String;
                    const-string v1, "send"
                    invoke-virtual { v0, v1 }, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :original
                    move-object/from16 v0, p2
                    const/4 v1, 0x0
                    invoke-interface { v0, v1 }, $RESULT->$success(Ljava/lang/Object;)V
                    return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        // Uploads the stored events. Registering for push messages is a separate service.
        methodIn(REDLINK_EVENTS, "upload") {
            it.returnType == "V" && it.parameterTypeNames() == listOf("Landroid/content/Intent;")
        }.prependReturn("return-void")
    }
}
