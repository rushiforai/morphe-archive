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
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object MainTabTopBarMenuFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "V",
    parameters = listOf("Lcom/zing/zalo/zview/actionbar/ActionBarMenu;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "action_bar_qrcode"),
        fieldAccess(opcode = Opcode.SGET, name = "action_bar_add_friend_btn"),
    ),
)

private object MainTabSwitchRefreshFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("tip.discoverytab"),
        string("social_tab_discovery"),
        string("social_tab_me"),
    ),
)

@Suppress("unused")
val minimalTopBarPatch = patch(
    name = "Minimal top bar",
    description = "Opt-in toggles in Zaxor Settings (Navigation) to independently hide the QR scanner icon and '+' add button on Zalo's main top action bar across all tabs.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.MINIMAL_TOP_BAR)
        check(MainTabTopBarMenuFingerprint.matchAll(1..1).size == 1)
        check(MainTabSwitchRefreshFingerprint.matchAll(1..1).size == 1)

        val menuMethod = MainTabTopBarMenuFingerprint.method
        val switchMethod = MainTabSwitchRefreshFingerprint.method
        val menuInsns = menuMethod.implementation!!.instructions.toList()

        // Extract obfuscated ActionBarMenuItem field names on MainTabView:
        // - QR button without R.id (created with icon_header_qrcode, stored to n2)
        // - Plus / Add-friend / New-post items (q2, k2, m2)
        val qrFields = LinkedHashSet<String>()
        val plusFields = LinkedHashSet<String>()
        for (i in menuInsns.indices) {
            val insn = menuInsns[i]
            if (insn.opcode != Opcode.SGET) continue
            val fieldName = ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name ?: continue
            if (fieldName == "icon_header_qrcode") {
                val putField = menuInsns.subList(i + 1, minOf(menuInsns.size, i + 8))
                    .firstOrNull { it.opcode == Opcode.IPUT_OBJECT }
                    ?.let { ((it as ReferenceInstruction).reference as? FieldReference) }
                    ?.takeIf { it.definingClass == "Lcom/zing/zalo/ui/maintab/MainTabView;" }
                // Only record dedicated QR field (skip o2 which is shared across multiple menu items).
                val hasFollowingId = menuInsns.subList(i + 1, minOf(menuInsns.size, i + 10)).any { next ->
                    next.opcode == Opcode.SGET &&
                        ((next as ReferenceInstruction).reference as? FieldReference)?.name == "action_bar_qrcode"
                }
                if (putField != null && !hasFollowingId) {
                    qrFields += putField.name
                }
            } else if (fieldName == "action_bar_plus_btn" || fieldName == "action_bar_new_post_btn") {
                val putField = menuInsns.subList(maxOf(0, i - 3), i)
                    .lastOrNull { it.opcode == Opcode.IPUT_OBJECT }
                    ?.let { ((it as ReferenceInstruction).reference as? FieldReference) }
                    ?.takeIf { it.definingClass == "Lcom/zing/zalo/ui/maintab/MainTabView;" }
                if (putField != null) plusFields += putField.name
            } else if (fieldName == "action_bar_add_friend_btn") {
                val putField = menuInsns.subList(maxOf(0, i - 3), i)
                    .lastOrNull { it.opcode == Opcode.IPUT_OBJECT }
                    ?.let { ((it as ReferenceInstruction).reference as? FieldReference) }
                    ?.takeIf { it.definingClass == "Lcom/zing/zalo/ui/maintab/MainTabView;" }
                // Dedicated Contacts add-friend item (k2) vs shared o2; exclude o2 if reused by qrcode.
                if (putField != null && i > 100) plusFields += putField.name
            }
        }
        check(qrFields.isNotEmpty()) { "Dedicated QR ActionBarMenuItem field not found in MainTabView" }
        check(plusFields.isNotEmpty()) { "Plus ActionBarMenuItem fields not found in MainTabView" }

        bakeStringStub(ZAXOR_EXTRAS, "bakedTopBarQrFields", qrFields.joinToString(","))
        bakeStringStub(ZAXOR_EXTRAS, "bakedTopBarPlusFields", plusFields.joinToString(","))

        // Entry-point capture + 0-arg RETURN_VOID exit hook so D8 p0 reuse in MainTabView.K6 never triggers VerifyError.
        for (target in listOf(menuMethod, switchMethod)) {
            target.addInstruction(
                0,
                "invoke-static/range {p0 .. p0}, $ZAXOR_EXTRAS->rememberMinimalTopBarTarget(Ljava/lang/Object;)V",
            )
            val hooked = app.zaxor.patches.shared.insertSafeReturnVoidHook(
                target,
                "invoke-static {}, $ZAXOR_EXTRAS->applyMinimalTopBarPending()V",
                "Zalo/MinimalTopBar/${target.name}",
            )
            check(hooked > 0) { "${target.name} has no return-void" }
        }

        registerHooks(PatchId.MINIMAL_TOP_BAR, menuMethod, switchMethod)
        attachZaxorSettings("attachMinimalTopBar")
    }
}
