package me.toidicakhia.patches.azota

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/**
 * Single-line ASCII JavaScript shim injected at `AT_DOCUMENT_START` across all
 * origins (`*`) via `OnWindowBlurEventJS`. Contains no double quotes, newlines,
 * or backslashes so it embeds safely into a smali `const-string` instruction.
 */
internal const val ANTI_WATCHER_JS =
    "(function(){if(window.__azotaPatches&&!window.__azotaPatches.isWebAntiWatcherEnabled()){" +
        "window.addEventListener('blur',function(e){window.flutter_inappwebview.callHandler('onWindowBlur');});return;}" +
        "if(window.__aztNoLeaveWatch)return;window.__aztNoLeaveWatch=true;" +
        "var d=function(o,p,g){try{Object.defineProperty(o,p,{get:g,set:function(){},configurable:true});}catch(_){}};" +
        "var lockNull=function(o,ks){for(var i=0;i<ks.length;i++)d(o,ks[i],function(){return null;});};" +
        "var evHandlers=['onvisibilitychange','onwebkitvisibilitychange','onblur','onfocusout','onpagehide','onfreeze'];" +
        "var dp=typeof Document!=='undefined'&&Document.prototype;" +
        "if(dp){d(dp,'hidden',function(){return false;});d(dp,'visibilityState',function(){return 'visible';});" +
        "d(dp,'webkitHidden',function(){return false;});d(dp,'webkitVisibilityState',function(){return 'visible';});" +
        "try{dp.hasFocus=function(){return true;};}catch(_){}lockNull(dp,evHandlers);}" +
        "d(document,'hidden',function(){return false;});d(document,'visibilityState',function(){return 'visible';});" +
        "d(document,'webkitHidden',function(){return false;});d(document,'webkitVisibilityState',function(){return 'visible';});" +
        "try{document.hasFocus=function(){return true;};}catch(_){}lockNull(document,evHandlers);" +
        "lockNull(window,evHandlers);" +
        "var stop=function(e){if(e&&typeof e.stopImmediatePropagation==='function')e.stopImmediatePropagation();};" +
        "var stopWinBlur=function(e){if(!e||e.target===window||e.target===document)stop(e);};" +
        "var origAdd=EventTarget.prototype.addEventListener;" +
        "var blocked={visibilitychange:1,webkitvisibilitychange:1,pagehide:1,freeze:1};" +
        "try{origAdd.call(document,'visibilitychange',stop,true);origAdd.call(document,'webkitvisibilitychange',stop,true);" +
        "origAdd.call(document,'pagehide',stop,true);origAdd.call(document,'freeze',stop,true);" +
        "origAdd.call(document,'blur',stopWinBlur,true);origAdd.call(document,'focusout',stopWinBlur,true);" +
        "origAdd.call(window,'visibilitychange',stop,true);origAdd.call(window,'webkitvisibilitychange',stop,true);" +
        "origAdd.call(window,'pagehide',stop,true);origAdd.call(window,'freeze',stop,true);" +
        "origAdd.call(window,'blur',stopWinBlur,true);origAdd.call(window,'focusout',stopWinBlur,true);}catch(_){}" +
        "EventTarget.prototype.addEventListener=function(t,l,o){var k=typeof t==='string'?t.toLowerCase():'';" +
        "if(blocked[k])return;if((k==='blur'||k==='focusout')&&(this===window||this===document))return;" +
        "return origAdd.call(this,t,l,o);};})();"

internal const val WINDOW_FOCUS_JS =
    "(function(){if(window.__azotaPatches&&!window.__azotaPatches.isWebAntiWatcherEnabled()){" +
        "window.addEventListener('focus',function(e){window.flutter_inappwebview.callHandler('onWindowFocus');});return;}})();"

internal const val EXAM_PREFS_PREFIX = "flutter.exam_"

internal val EXTRA_EXAM_PREFS_KEYS = listOf(
    "flutter.pending_test_logs",
    "flutter.dead_test_logs"
)

private const val INPUT_AWARE_WEBVIEW_CLASS =
    "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/in_app_webview/InputAwareWebView;"
private const val CLEAR_EXAM_LOGS_HELPER_NAME = "azotaClearExamLogs"

@Suppress("unused")
val removeAppLeaveWatcherPatch = bytecodePatch(
    name = "Remove app-leave watcher",
    description = "Prevents Azota Student from detecting when you leave the app, switch apps, lose window focus, or reopen after background termination.",
    default = true
) {
    compatibleWith(AzotaConstants.COMPATIBILITY)
    dependsOn(azotaPairIpBypassPatch, azotaSettingsInitPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 0. Record that this patch is applied at build time so Patches Settings reflects live status.
        val appAttachMethod = PairIpApplicationAttachBaseContextFingerprint.match().method
        val appAttachReturnIdx = appAttachMethod.indexOfFirstInstructionOrThrow(Opcode.RETURN_VOID)
        appAttachMethod.addInstructions(
            appAttachReturnIdx,
            "invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->markAppLeaveWatcherPatchApplied()V"
        )

        // 1. Neutralize Flutter LifecycleChannel.sendState(AppLifecycleState, boolean):
        //    only deliver RESUMED (with hasFocus forced true) when enabled.
        val sendStateMethod = LifecycleChannelSendStateFingerprint.match().method
        val stateEnum = sendStateMethod.parameterTypes[0]
        sendStateMethod.addInstructions(
            0,
            """
                invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->isKeepAppResumedActive()Z
                move-result v0
                if-eqz v0, :azota_send_state_orig
                sget-object v0, $stateEnum->RESUMED:$stateEnum
                if-eq p1, v0, :azota_keep_resumed
                return-void
                :azota_keep_resumed
                const/4 p2, 0x1
                :azota_send_state_orig
                nop
            """.trimIndent()
        )

        // 2. Keep InAppWebView window visibility reported as VISIBLE (0), skip GONE (8),
        //    and suppress onWindowFocusChanged(false) while keeping focus-gain intact when enabled.
        val onWindowVisibilityMethod = InAppWebViewOnWindowVisibilityChangedFingerprint.match().method
        onWindowVisibilityMethod.addInstructions(
            0,
            """
                invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->isKeepWebViewVisibleActive()Z
                move-result v0
                if-eqz v0, :azota_vis_orig
                const/16 v0, 0x8
                if-eq p1, v0, :azota_skip_gone
                const/4 p1, 0x0
                invoke-super {p0, p1}, Landroid/webkit/WebView;->onWindowVisibilityChanged(I)V
                :azota_skip_gone
                return-void
                :azota_vis_orig
                nop
            """.trimIndent()
        )

        val webViewClass = mutableClassDefBy(onWindowVisibilityMethod.definingClass)
        val existingFocusMethod = webViewClass.methods.singleOrNull {
            it.name == "onWindowFocusChanged" &&
                it.parameterTypes.map { param -> param.toString() } == listOf("Z") &&
                it.returnType == "V"
        }
        if (existingFocusMethod == null) {
            val focusOverride = ImmutableMethod(
                webViewClass.type,
                "onWindowFocusChanged",
                listOf(ImmutableMethodParameter("Z", null, null)),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3)
            ).toMutable()
            focusOverride.addInstructions(
                0,
                """
                    invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->isKeepWebViewVisibleActive()Z
                    move-result v0
                    if-eqz v0, :azota_focus_orig
                    if-eqz p1, :azota_skip_unfocus
                    :azota_focus_orig
                    invoke-super {p0, p1}, $INPUT_AWARE_WEBVIEW_CLASS->onWindowFocusChanged(Z)V
                    :azota_skip_unfocus
                    return-void
                """.trimIndent()
            )
            webViewClass.methods.add(focusOverride)
        } else {
            injectIgnoreWindowFocusLoss(existingFocusMethod)
        }

        // 3. Replace OnWindowBlurEventJS with gated anti-watcher JS shim and OnWindowFocusEventJS with gated wrapper.
        replacePluginScriptConstString(
            OnWindowBlurEventJsClinitFingerprint.match().method,
            "onWindowBlur",
            ANTI_WATCHER_JS
        )
        replacePluginScriptConstString(
            OnWindowFocusEventJsClinitFingerprint.match().method,
            "onWindowFocus",
            WINDOW_FOCUS_JS
        )

        // 4. Clear stale exam recovery/log keys on cold start via an isolated helper.
        val prefsAttach = SharedPreferencesPluginOnAttachedFingerprint.match().method
        val prefsClass = mutableClassDefBy(prefsAttach.definingClass)
        val clearMethod = prefsClass.findSharedPreferencesClearMethod()
        injectClearExamLogsHelper(prefsClass, prefsAttach, clearMethod)
    }
}

internal fun injectClearExamLogsHelper(
    prefsClass: MutableClass,
    prefsAttach: MutableMethod,
    clearMethod: MutableMethod,
) {
    val iputIdx = prefsAttach.indexOfFirstInstructionOrThrow {
        opcode == Opcode.IPUT_OBJECT &&
            ((this as? ReferenceInstruction)?.reference as? FieldReference)
                ?.type == "Landroid/content/SharedPreferences;"
    }
    val impl = prefsAttach.implementation
        ?: throw PatchException("Method ${prefsAttach.definingClass}->${prefsAttach.name} has no implementation")
    val iputInsn = impl.instructions.elementAt(iputIdx) as TwoRegisterInstruction
    val prefsReg = iputInsn.registerA
    val thisReg = iputInsn.registerB

    val removeExtraKeysSmali = EXTRA_EXAM_PREFS_KEYS.joinToString("\n") { key ->
        """
            const-string v1, "$key"
            invoke-interface {v0, v1}, Landroid/content/SharedPreferences${'$'}Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
        """.trimIndent()
    }
    val helper = ImmutableMethod(
        prefsClass.type,
        CLEAR_EXAM_LOGS_HELPER_NAME,
        listOf(
            ImmutableMethodParameter(prefsClass.type, null, null),
            ImmutableMethodParameter("Landroid/content/SharedPreferences;", null, null),
        ),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable()
    helper.addInstructions(
        0,
        """
            invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->isClearExamLogsOnStartupActive()Z
            move-result v0
            if-eqz v0, :azota_skip_clear_exam_logs
            if-eqz p1, :azota_skip_clear_exam_logs
            invoke-interface {p1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            $removeExtraKeysSmali
            invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            const-string v0, "$EXAM_PREFS_PREFIX"
            const/4 v1, 0x0
            invoke-virtual {p0, v0, v1}, ${clearMethod.definingClass}->${clearMethod.name}(Ljava/lang/String;Ljava/util/List;)Z
            :azota_skip_clear_exam_logs
            return-void
        """.trimIndent(),
    )
    prefsClass.methods.add(helper)

    val helperRef = ImmutableMethodReference(
        prefsClass.type,
        CLEAR_EXAM_LOGS_HELPER_NAME,
        listOf(prefsClass.type, "Landroid/content/SharedPreferences;"),
        "V",
    )
    if (thisReg !in 0..15 || prefsReg !in 0..15) {
        throw PatchException(
            "Cannot invoke $CLEAR_EXAM_LOGS_HELPER_NAME with registers " +
                "(this=v$thisReg, prefs=v$prefsReg) in ${prefsAttach.definingClass}->${prefsAttach.name}",
        )
    }
    impl.addInstruction(
        iputIdx + 1,
        BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, thisReg, prefsReg, 0, 0, 0, helperRef),
    )
}

internal fun injectIgnoreWindowFocusLoss(method: MutableMethod) {
    method.addInstructions(
        0,
        """
            invoke-static {}, Lme/toidicakhia/extension/azota/AzotaSettings;->isKeepWebViewVisibleActive()Z
            move-result v0
            if-eqz v0, :azota_has_focus
            if-nez p1, :azota_has_focus
            return-void
            :azota_has_focus
            nop
        """.trimIndent()
    )
}

private fun replacePluginScriptConstString(
    method: MutableMethod,
    needle: String,
    replacement: String
) {
    val stringIdx = method.indexOfFirstInstructionOrThrow {
        opcode == Opcode.CONST_STRING &&
            ((this as? ReferenceInstruction)?.reference as? StringReference)
                ?.string?.contains(needle) == true
    }
    val reg = (method.implementation!!.instructions.elementAt(stringIdx) as OneRegisterInstruction).registerA
    method.replaceInstruction(
        stringIdx,
        "const-string v$reg, \"$replacement\""
    )
}
