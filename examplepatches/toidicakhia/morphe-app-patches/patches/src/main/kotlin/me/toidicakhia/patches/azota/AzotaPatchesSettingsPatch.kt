package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.gms.FirebaseCertDigestFingerprint

private const val USER_CONTENT_CONTROLLER_TYPE =
    "Lcom/pichillilorenzo/flutter_inappwebview_android/types/UserContentController;"
private const val PLUGIN_SCRIPT_TYPE =
    "Lcom/pichillilorenzo/flutter_inappwebview_android/types/PluginScript;"
private const val USER_SCRIPT_INJECTION_TIME_TYPE =
    "Lcom/pichillilorenzo/flutter_inappwebview_android/types/UserScriptInjectionTime;"
private const val CONTENT_WORLD_TYPE =
    "Lcom/pichillilorenzo/flutter_inappwebview_android/types/ContentWorld;"
private const val SETTINGS_SCRIPT_HELPER_NAME = "azotaAddSettingsScript"
private const val BUILD_FLAG_PAIRIP = 1
private const val BUILD_FLAG_FIREBASE_CERT_SPOOF = 1 shl 1
private const val BUILD_FLAG_PATCHES_SETTINGS = 1 shl 2

@Suppress("unused")
val azotaPatchesSettingsPatch = patch(
    name = "Patches settings",
    description = "Adds an in-app Patches Settings screen inside Azota Student's settings to toggle runtime patches, clear exam logs, switch UI language, and view build-time patch status and credits.",
    default = true,
) {
    compatibleWith(AzotaConstants.COMPATIBILITY)
    dependsOn(azotaPairIpBypassPatch, azotaSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Attach the __azotaPatches JS bridge right after InAppWebView registers its own bridge.
        val prepareMethod = InAppWebViewPrepareFingerprint.match().method
        val addJsIdx = prepareMethod.indexOfFirstInstructionOrThrow {
            opcode == Opcode.INVOKE_VIRTUAL &&
                ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Landroid/webkit/WebView;" &&
                        ref.name == "addJavascriptInterface" &&
                        ref.parameterTypes.map { it.toString() } ==
                        listOf("Ljava/lang/Object;", "Ljava/lang/String;") &&
                        ref.returnType == "V"
                } == true
        }
        prepareMethod.addInstructions(
            addJsIdx + 1,
            "invoke-static {p0}, Lme/toidicakhia/extension/azota/AzotaWebViewBridge;->attach(Landroid/webkit/WebView;)V",
        )

        // 2. Inject the Settings DOM injector via an 8-register static helper called before p0 is clobbered.
        val prepareScriptsMethod = InAppWebViewPrepareAndAddUserScriptsFingerprint.match().method
        injectSettingsUserScriptHelper(
            mutableClassDefBy(prepareScriptsMethod.definingClass),
            prepareScriptsMethod,
        )

        // 3. Intercept azotastudent://open?patches_settings=1 deep links in FlutterFragmentActivity.onNewIntent.
        val onNewIntentMethod = FlutterFragmentActivityOnNewIntentFingerprint.match().method
        onNewIntentMethod.addInstructions(
            0,
            """
                invoke-static {p0, p1}, Lme/toidicakhia/extension/azota/AzotaRuntime;->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :azota_orig_new_intent
                return-void
                :azota_orig_new_intent
                nop
            """.trimIndent(),
        )
    }

    finalize {
        val firebaseSpoofApplied =
            FirebaseCertDigestFingerprint.matchOrNull()?.method?.let(::isFirebaseCertSpoofPresent) == true
        AzotaRuntimeGetBuildPatchFlagsFingerprint.match().method.returnEarly(azotaSettingsBuildFlags(firebaseSpoofApplied))
    }
}

internal fun azotaSettingsBuildFlags(firebaseSpoofApplied: Boolean): Int =
    BUILD_FLAG_PAIRIP or BUILD_FLAG_PATCHES_SETTINGS or
        (if (firebaseSpoofApplied) BUILD_FLAG_FIREBASE_CERT_SPOOF else 0)

internal fun injectSettingsUserScriptHelper(
    webViewClass: MutableClass,
    prepareAndAddUserScriptsMethod: MutableMethod,
) {
    val uccField = webViewClass.fields.singleOrNull { it.type == USER_CONTENT_CONTROLLER_TYPE }
        ?: throw PatchException("Could not resolve UserContentController field on ${webViewClass.type}")

    val helper = ImmutableMethod(
        webViewClass.type,
        SETTINGS_SCRIPT_HELPER_NAME,
        listOf(ImmutableMethodParameter(webViewClass.type, null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(8),
    ).toMutable()

    helper.addInstructions(
        0,
        """
            invoke-static {}, Lme/toidicakhia/extension/azota/AzotaWebViewBridge;->getSettingsInjectorJs()Ljava/lang/String;
            move-result-object v2
            if-eqz v2, :azota_done
            iget-object p0, p0, ${uccField.definingClass}->${uccField.name}:${uccField.type}
            if-eqz p0, :azota_done
            new-instance v6, Ljava/util/HashSet;
            invoke-direct {v6}, Ljava/util/HashSet;-><init>()V
            const-string v1, "https://azota.vn"
            invoke-virtual {v6, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
            const-string v1, "https://*.azota.vn"
            invoke-virtual {v6, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
            new-instance v0, $PLUGIN_SCRIPT_TYPE
            const-string v1, "AZOTA_PATCHES_SETTINGS_JS"
            sget-object v3, $USER_SCRIPT_INJECTION_TIME_TYPE->AT_DOCUMENT_START:$USER_SCRIPT_INJECTION_TIME_TYPE
            const/4 v4, 0x0
            const/4 v5, 0x0
            invoke-direct/range {v0 .. v6}, $PLUGIN_SCRIPT_TYPE-><init>(Ljava/lang/String;Ljava/lang/String;${USER_SCRIPT_INJECTION_TIME_TYPE}${CONTENT_WORLD_TYPE}ZLjava/util/Set;)V
            invoke-virtual {p0, v0}, $USER_CONTENT_CONTROLLER_TYPE->addPluginScript($PLUGIN_SCRIPT_TYPE)Z
            :azota_done
            return-void
        """.trimIndent(),
    )
    webViewClass.methods.add(helper)

    prepareAndAddUserScriptsMethod.addInstructions(
        0,
        "invoke-static {p0}, ${webViewClass.type}->$SETTINGS_SCRIPT_HELPER_NAME(${webViewClass.type})V",
    )
}

internal fun isFirebaseCertSpoofPresent(method: Method): Boolean {
    val first = method.implementation?.instructions?.firstOrNull() ?: return false
    return (first.opcode == Opcode.CONST_STRING || first.opcode == Opcode.CONST_STRING_JUMBO) &&
        ((first as? ReferenceInstruction)?.reference as? StringReference)?.string == AzotaConstants.PACKAGE_NAME
}
