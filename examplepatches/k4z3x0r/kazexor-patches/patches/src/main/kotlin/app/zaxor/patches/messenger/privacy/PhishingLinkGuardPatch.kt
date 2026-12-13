/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/PhishingLinkGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room offline Phishing & Punycode Link Guard

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.PHISHING_GUARD_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BROWSER_LAUNCHER = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;"
private const val LAUNCH_SYSTEM_BROWSER_ANCHOR = "Start launchSystemBrowser"

@Suppress("unused")
val phishingLinkGuardPatch = bytecodePatch(
    name = "Phishing & punycode link guard",
    description = "Inspects clicked URLs offline after unwrapping link shims and warns before opening Punycode (xn--), Cyrillic homographs, raw IP links, shorteners, or bank/Meta lookalike domains. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PHISHING_LINK_GUARD)
        val voidTargets = LinkedHashSet<Pair<String, String>>()
        val suspendTargets = LinkedHashSet<Triple<String, String, Pair<Int, Int>>>()
        var systemBrowserIntentTarget: Pair<String, String>? = null

        classDefByOrNull(BROWSER_LAUNCHER)?.let { cls ->
            for (m in cls.methods) {
                if (m.implementation == null || m.localRegisterCount() < 1) continue
                val pts = m.parameterTypes.map { it.toString() }
                val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
                if (m.returnType == "V" && pts.size >= 3 &&
                    pts[0] == "Landroid/content/Context;" &&
                    pts[1] == "Landroid/net/Uri;" &&
                    pts[2] == FB_USER_SESSION
                ) {
                    voidTargets.add(cls.type to m.hookId())
                } else if (m.returnType == "Ljava/lang/Object;" && m.localRegisterCount() >= 2) {
                    val ctxIdx = pts.indexOf("Landroid/content/Context;")
                    val uriIdx = pts.indexOf("Landroid/net/Uri;")
                    if (ctxIdx >= 0 && uriIdx >= 0 && FB_USER_SESSION in pts) {
                        val offset = if (isStatic) 0 else 1
                        suspendTargets.add(Triple(cls.type, m.hookId(), (ctxIdx + offset) to (uriIdx + offset)))
                    }
                    // Structurally locate SecureContextHelper external browser launcher right after "Start launchSystemBrowser"
                    if (systemBrowserIntentTarget == null && LAUNCH_SYSTEM_BROWSER_ANCHOR in m.stringConstants()) {
                        val insns = m.implementation!!.instructions.toList()
                        val strIdx = insns.indexOfFirst { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == LAUNCH_SYSTEM_BROWSER_ANCHOR
                        }
                        if (strIdx >= 0) {
                            for (i in (strIdx + 1) until minOf(insns.size, strIdx + 12)) {
                                val ins = insns[i]
                                if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                                if (ref.returnType == "Z" &&
                                    ref.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
                                    !ref.definingClass.startsWith(EXTENSION_PREFIX)
                                ) {
                                    val helperCls = classDefByOrNull(ref.definingClass)
                                    val helperM = helperCls?.methods?.firstOrNull { hm ->
                                        AccessFlags.STATIC.isSet(hm.accessFlags) &&
                                            hm.name == ref.name &&
                                            hm.returnType == "Z" &&
                                            hm.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
                                            hm.implementation != null &&
                                            hm.localRegisterCount() >= 1
                                    }
                                    if (helperCls != null && helperM != null) {
                                        systemBrowserIntentTarget = helperCls.type to helperM.hookId()
                                        break
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V" || m.localRegisterCount() < 1) continue
                if (m.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;", "Landroid/net/Uri;")) continue
                val strs = m.stringConstants()
                if ("InstagramLinkLauncher" in strs && "com.instagram.android" in strs) {
                    voidTargets.add(cls.type to m.hookId())
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in voidTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
            val ctxReg = m.parameterRegister(if (isStatic) 0 else 1)
            val uriReg = m.parameterRegister(if (isStatic) 1 else 2)
            if (uriReg != ctxReg + 1) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {v$ctxReg .. v$uriReg}, $PHISHING_GUARD_CLASS->interceptUnsafeUrl(Landroid/content/Context;Landroid/net/Uri;)Z
                    move-result v0
                    if-eqz v0, :proceed_phishing_guard
                    return-void
                """.trimIndent(),
                ExternalLabel("proceed_phishing_guard", m.getInstruction(0)),
            )
            hooked++
        }

        for ((clsType, methodId, paramPair) in suspendTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val ctxReg = m.parameterRegister(paramPair.first)
            val uriReg = m.parameterRegister(paramPair.second)
            m.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, v$ctxReg
                    move-object/from16 v1, v$uriReg
                    invoke-static {v0, v1}, $PHISHING_GUARD_CLASS->interceptUnsafeUrl(Landroid/content/Context;Landroid/net/Uri;)Z
                    move-result v0
                    if-eqz v0, :proceed_phishing_suspend
                    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                    return-object v0
                """.trimIndent(),
                ExternalLabel("proceed_phishing_suspend", m.getInstruction(0)),
            )
            hooked++
        }

        systemBrowserIntentTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val p0 = m.parameterRegister(0)
            val p1 = m.parameterRegister(1)
            if (p1 == p0 + 1) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range {v$p0 .. v$p1}, $PHISHING_GUARD_CLASS->interceptUnsafeIntent(Landroid/content/Context;Landroid/content/Intent;)Z
                        move-result v0
                        if-eqz v0, :proceed_phishing_intent
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("proceed_phishing_intent", m.getInstruction(0)),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger phishingLinkGuard: Failed to hook any link launcher method")
        }
    }
}
