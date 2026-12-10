/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Portado de FTL-Patches (VideoDownLoader/PopupBlockerPatch.kt; GPL-3.0, repositório
 * removido do GitHub). Alvos reconferidos no bytecode do 2.7.9 (nomes ofuscados só para
 * referência): Ley3.shouldOverrideUrlLoading(WebView, WebResourceRequest),
 * Lox3.onCreateWindow(WebView, Z, Z, Message), BrowserActivity.onCreateOptionsMenu(Menu) e
 * BrowserActivity.onNewIntent(Intent).
 * Diferença em relação ao FTL: no 2.7.9 o onCreateWindow não tem "const/4 p1; if-nez p4"
 * seguidos, então o ponto de inserção é o primeiro "if-nez p4" depois do String.split e o
 * retorno usa v0 (que vale 0 em todo o método) em vez de p1.
 */
package app.morphe.patches.videodownloader

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val BROWSER_ACTIVITY = "Lvideo/downloader/videodownloader/activity/BrowserActivity;"
private const val EXT = "Lapp/morphe/extension/videodownloader"

// Ley3 (2.7.9): getUrl() -> toString() -> this.q(WebView, String)Z -> invoke-super do
// WebViewClient. É a única classe com essa combinação (as de SDK de anúncio não têm a chamada
// em "this").
private object PopupShouldOverrideUrlLoadingFingerprint : Fingerprint(
    name = "shouldOverrideUrlLoading",
    returnType = "Z",
    parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/WebResourceRequest;"),
    filters = listOf(
        methodCall(
            smali = "Landroid/webkit/WebResourceRequest;->getUrl()Landroid/net/Uri;",
            opcode = Opcode.INVOKE_INTERFACE,
        ),
        methodCall(
            definingClass = "this",
            parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
            returnType = "Z",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        methodCall(
            smali = "Landroid/webkit/WebViewClient;->shouldOverrideUrlLoading(" +
                "Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Z",
            opcode = Opcode.INVOKE_SUPER,
        ),
    ),
)

// Lox3 (2.7.9): WebChromeClient.onCreateWindow do navegador do app. Âncoras: o split da lista
// de hosts e o setWebView do WebViewTransport (as versões de SDK de anúncio não chamam
// String.split antes).
private object PopupOnCreateWindowFingerprint : Fingerprint(
    name = "onCreateWindow",
    returnType = "Z",
    parameters = listOf("Landroid/webkit/WebView;", "Z", "Z", "Landroid/os/Message;"),
    filters = listOf(
        methodCall(
            smali = "Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        methodCall(
            smali = "Landroid/webkit/WebView\$WebViewTransport;->setWebView(Landroid/webkit/WebView;)V",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

private object PopupOnCreateOptionsMenuFingerprint : Fingerprint(
    definingClass = BROWSER_ACTIVITY,
    name = "onCreateOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
)

// BrowserActivity.onNewIntent: iget-object this.m0 (Lme0;, o gerenciador de abas) seguido de
// me0.h(String, Z)Z, que abre uma URL numa aba.
private object PopupOnNewIntentFingerprint : Fingerprint(
    definingClass = BROWSER_ACTIVITY,
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        methodCall(
            parameters = listOf("Ljava/lang/String;", "Z"),
            returnType = "Z",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

@Suppress("unused")
val videoDownloaderPopupBlockerPatch = bytecodePatch(
    name = "Video Downloader Popup blocker",
    description = "Blocks popups and popunder redirects in the in-app browser with Allow / Block / " +
        "Always Block prompts. Adds \"Manage popup rules\" as the last item of the 3-dot menu.",
    default = false,
) {
    compatibleWith(VIDEODOWNLOADER_COMPATIBILITY)

    dependsOn(videoDownloaderSpoofSignaturePatch)

    extendWith("extensions/extension.mpe")

    execute {
        PopupShouldOverrideUrlLoadingFingerprint.method.apply {
            // .registers 4, ins 3: v0 é local e está livre no índice 0.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1, p2 }, $EXT/PopupGate;->intercept(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Z
                    move-result v0
                    if-eqz v0, :wagg_continue
                    return v0
                """,
                ExternalLabel("wagg_continue", getInstruction(0)),
            )
        }

        PopupOnCreateWindowFingerprint.let { fingerprint ->
            val method = fingerprint.method
            val registerCount = method.implementation!!.registerCount
            if (registerCount != 12) {
                throw PatchException("onCreateWindow layout changed: expected 12 registers, found $registerCount")
            }
            val p4 = registerCount - 1 // v11: Message

            val splitIndex = fingerprint.instructionMatches[0].index
            val ifIndex = method.implementation!!.instructions
                .withIndex()
                .firstOrNull { (index, instruction) ->
                    index > splitIndex &&
                        instruction.opcode == Opcode.IF_NEZ &&
                        (instruction as OneRegisterInstruction).registerA == p4
                }?.index
                ?: throw PatchException("onCreateWindow layout changed: no if-nez p4 after String.split")

            // v2 está morto aqui (reatribuído antes de qualquer leitura) e v0 vale 0 em todo o
            // método (const/4 v0, 0x0 no início, nunca reescrito), então "return v0" = false.
            method.addInstructionsWithLabels(
                ifIndex,
                """
                    invoke-static { p4 }, $EXT/PopupWindowGate;->shouldBlock(Landroid/os/Message;)Z
                    move-result v2
                    if-eqz v2, :wagg_continue
                    return v0
                """,
                ExternalLabel("wagg_continue", method.getInstruction(ifIndex)),
            )

            method.addInstructions(
                0,
                "invoke-static { p1 }, $EXT/PopupWindowGate;->captureOpener(Landroid/webkit/WebView;)V",
            )
        }

        PopupOnCreateOptionsMenuFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $EXT/PopupMenuHook;->addPopupRulesItem(Landroid/app/Activity;Landroid/view/Menu;)V",
        )

        PopupOnNewIntentFingerprint.let { fingerprint ->
            val tabsField = (fingerprint.instructionMatches[0].instruction as ReferenceInstruction)
                .reference as FieldReference
            val openTab = (fingerprint.instructionMatches[1].instruction as ReferenceInstruction)
                .reference as MethodReference

            if (openTab.definingClass != tabsField.type) {
                throw PatchException("onNewIntent layout changed: tab opener is not called on the tabs field")
            }

            val classDef = fingerprint.classDef
            val bridge = ImmutableMethod(
                classDef.type,
                "openPopupTab",
                listOf(ImmutableMethodParameter("Ljava/lang/String;", null, null)),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ).toMutable()
            classDef.methods.add(bridge)

            bridge.addInstructions(
                0,
                """
                    iget-object v0, p0, ${tabsField.definingClass}->${tabsField.name}:${tabsField.type}
                    if-eqz v0, :wagg_done
                    const/4 v1, 0x1
                    invoke-virtual { v0, p1, v1 }, ${openTab.definingClass}->${openTab.name}(${openTab.parameterTypes.joinToString("")})${openTab.returnType}
                    :wagg_done
                    return-void
                """,
            )

            classDef.interfaces.add("$EXT/PopupTabOpener;")
        }
    }
}
