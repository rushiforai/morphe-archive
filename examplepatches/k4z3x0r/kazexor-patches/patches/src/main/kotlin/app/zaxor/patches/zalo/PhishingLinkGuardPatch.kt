/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val PHISH_STRING = "Ljava/lang/String;"
private const val PHISH_ZALO_WEB_VIEW = "Lcom/zing/zalo/ui/zviews/ZaloWebView;"

private object PhishJumpLinkOpenFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", PHISH_STRING, "I", PHISH_STRING, "I", "Landroid/os/Bundle;"),
    filters = listOf(
        string("JUMP_LINK_MODE_SETTING_\${UserID}"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(PHISH_STRING), returnType = PHISH_STRING,
            location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("I", PHISH_STRING, "Z"), returnType = "I"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(PHISH_STRING), returnType = "Z"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Landroid/content/Context;", PHISH_STRING), returnType = "V"),
        string("EXTRA_WEB_URL"),
        string("EXTRA_SOURCE_LINK"),
    ),
)

private object PhishBoardLinkOpenFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "Landroid/content/Context;", PHISH_STRING),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = PHISH_ZALO_WEB_VIEW, name = "Companion"),
        fieldAccess(opcode = Opcode.SGET, name = "str_msg_link_not_found"),
        methodCall(definingClass = "Lcom/zing/zalo/utils/ToastUtils;", name = "n"),
    ),
)

private object PhishFeedSpanClickFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(PHISH_STRING, "Landroid/content/Context;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = PHISH_ZALO_WEB_VIEW, name = "Companion"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(PHISH_STRING), returnType = "Landroid/os/Bundle;"),
        string("EXTRA_SOURCE_LINK"),
        string("EXTRA_SOURCE_PARAM"),
        string("ENABLE_CALL_VIA_ZALO_IN_PHONE_NUMBER_POPUP%s"),
    ),
)

private fun MutableMethod.injectEntryLinkGuard(invokeSmali: String, labelName: String) {
    val impl = checkNotNull(implementation) { "$definingClass->$name has no implementation" }
    val paramRegs = (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { val t = it.toString(); if (t == "J" || t == "D") 2.toInt() else 1.toInt() }
    check(impl.registerCount > paramRegs) { "$definingClass->$name lacks 1 local register v0 for link guard" }
    val first = impl.instructions.first()
    addInstructionsWithLabels(
        0,
        """
            $invokeSmali
            move-result v0
            if-eqz v0, :$labelName
            return-void
        """.trimIndent(),
        ExternalLabel(labelName, first),
    )
}

@Suppress("unused")
val phishingLinkGuardPatch = patch(
    name = "Phishing and punycode link guard",
    description = "100% client-side anti-phishing shield that intercepts Punycode/IDN homoglyphs, '@' spoofing, direct .apk downloads, Vietnamese bank/VNeID/Zalo lookalikes, and shortened URLs (with SSRF-hardened HEAD-only destination preview) before opening.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(version = "26.12.01", minSdk = 32),
            AppTarget(version = null, minSdk = 26, isExperimental = true),
        ),
    ))

    dependsOn(nativeSignaturePatch, browserQueriesPatch)
    extendWith("extensions/zalo.mpe")

    lateinit var feedSpanMethod: MutableMethod

    execute {
        registerApplied(PatchId.PHISHING_AND_PUNYCODE_LINK_GUARD, selfReportedHook = true)

        // Flip PhishingLinkGuard.isPatchApplied() to true so ExternalLinks delegates to it too.
        val guardCls = mutableClassDefBy(PHISHING_LINK_GUARD)
        val flagMethod = guardCls.methods.single {
            it.name == "isPatchApplied" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        flagMethod.replaceInstruction(0, "const/4 v0, 0x1")

        // 1. Main chat/OA/menu link opener: (Object host, String url, ...)
        check(PhishJumpLinkOpenFingerprint.matchAll(1..1).size == 1)
        val jumpOpen = PhishJumpLinkOpenFingerprint.method
        jumpOpen.injectEntryLinkGuard(
            "invoke-static/range {p0 .. p1}, $PHISHING_LINK_GUARD->shouldInterceptLink(Ljava/lang/Object;Ljava/lang/String;)Z",
            "zaxor_phish_jump_continue",
        )
        registerTouched(PatchId.PHISHING_AND_PUNYCODE_LINK_GUARD, jumpOpen)

        // 2. Group board / pinned messages / My Cloud link opener: (Object, Context, String url)
        check(PhishBoardLinkOpenFingerprint.matchAll(1..1).size == 1)
        val boardOpen = PhishBoardLinkOpenFingerprint.method
        boardOpen.injectEntryLinkGuard(
            "invoke-static/range {p1 .. p2}, $PHISHING_LINK_GUARD->shouldInterceptLink(Ljava/lang/Object;Ljava/lang/String;)Z",
            "zaxor_phish_board_continue",
        )
        registerTouched(PatchId.PHISHING_AND_PUNYCODE_LINK_GUARD, boardOpen)

        // 3. Resolve Feed/comment span click in execute; inject in finalize after OpenLinksExternallyPatch's index scan.
        check(PhishFeedSpanClickFingerprint.matchAll(1..1).size == 1)
        feedSpanMethod = PhishFeedSpanClickFingerprint.method
        registerTouched(PatchId.PHISHING_AND_PUNYCODE_LINK_GUARD, feedSpanMethod)

        attachZaxorSettings("attachPhishingLinkGuard")
    }

    finalize {
        feedSpanMethod.injectEntryLinkGuard(
            "invoke-static/range {p1 .. p2}, $PHISHING_LINK_GUARD->shouldInterceptUrlFirst(Ljava/lang/String;Landroid/content/Context;)Z",
            "zaxor_phish_feed_continue",
        )
    }
}
