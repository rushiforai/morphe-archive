/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.misc.cookies

import app.morphe.patcher.patch.patch
import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shared.callBeforeReturnVoid
import app.roveridev.patches.shared.replaceExtensionStub
import app.roveridev.patches.shopee.misc.settings.patchesMenuPatch
import app.roveridev.patches.shopee.misc.settings.registerWithPatchesMenu
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val EXTENSION_CLASS = "Lapp/roveridev/extension/shopee/cookies/RejectAllCookies;"
private const val REJECT_ALL_METHOD = "rejectAll"

@Suppress("unused")
val rejectCookiesPatch = patch(
    name = "Reject cookies",
    description = "Rejects all optional cookies (analytics and advertising) every time the app starts, " +
        "the same as tapping Reject all in Shopee's cookie settings. Takes effect while logged in.",
) {
    compatibleWith(SHOPEE_BR)

    dependsOn(patchesMenuPatch)

    execute {
        // Rebuild Shopee's reject-all request inside the extension, from the references
        // the interactor uses, so the obfuscated names are resolved for each app version.
        val matches = RejectAllCookiesRequestFingerprint.instructionMatches
        fun line(index: Int, registers: String): String {
            val instruction = matches[index].instruction
            val opcode = instruction.opcode.name.lowercase().replace('_', '-')
            return "$opcode $registers, ${(instruction as ReferenceInstruction).reference}"
        }

        val rejectAll = """
            ${line(0, "v0")}
            ${line(1, "{ v0 }")}
            move-result-object v0
            const-string v1, "KEY_RN_CONFIG_VALUE"
            const/4 v2, 0x0
            ${line(3, "{ v0, v1, v2 }")}
            move-result v0
            ${line(4, "v1")}
            ${line(5, "{ v1 }")}
            move-result-object v1
            ${line(6, "{ v1, v0 }")}
            move-result-object v0
            return-object v0
        """

        replaceExtensionStub(EXTENSION_CLASS, REJECT_ALL_METHOD, registers = 3, smali = rejectAll)

        // Call the extension once the cookie flags are set. Each return-void is replaced in place,
        // which keeps the branch labels on it, and a new return-void follows the call.
        registerWithPatchesMenu(EXTENSION_CLASS)
        CookiePrefsLoaderFingerprint.method.callBeforeReturnVoid(
            "invoke-static { }, $EXTENSION_CLASS->onCookiePrefsLoaded()V",
        )
    }
}
