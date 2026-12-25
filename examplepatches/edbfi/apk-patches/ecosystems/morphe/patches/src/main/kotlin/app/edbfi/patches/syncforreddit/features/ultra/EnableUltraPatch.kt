// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.behaviour.syncforreddit.app.UltraMembers
import app.edbfi.behaviour.syncforreddit.ultra.PurchaseSite
import app.edbfi.behaviour.syncforreddit.ultra.RemoteFlag
import app.edbfi.behaviour.syncforreddit.ultra.TranslationCredit
import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.edbfi.patches.shared.alwaysReturn
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.checkNoBranchTo
import app.edbfi.patches.shared.each
import app.edbfi.patches.shared.editXml
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.insertOnEveryPath
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.returnUnless
import app.edbfi.patches.shared.rewriteStrings
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.extensionPatch
import app.edbfi.patches.syncforreddit.facade
import app.edbfi.patches.syncforreddit.imageClientHookPatch
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

private const val SETTINGS = "Landroid/content/SharedPreferences;"

@Suppress("unused")
val enableUltraPatch =
    catalogPatch(Catalog.ULTRA) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(extensionPatch, imageClientHookPatch)

        execute {
            val hasPurchase = UltraMembers.HAS_PURCHASE.smali()
            // Every Ultra feature asks isUltra(); the purchase check keeps meaning "bought", for what needs Sync's servers.
            UltraMembers.IS_ULTRA.mutable().alwaysReturn(true)
            RemoteFlag.ALL.forEach { it.getter.mutable().alwaysReturn(it.value) }
            for (site in PurchaseSite.ALL) {
                val method = site.method.mutable()
                val calls = method.each(callOf(UltraMembers.IS_ULTRA))
                if (calls.size != site.checks) throw PatchException("Expected ${site.checks} Ultra checks in ${site.method}, found ${calls.size}")
                // Replacing the call keeps any label on it, and the move-result after it reads the new call's result.
                calls.forEach { method.replace(it, "invoke-static {}, $hasPurchase") }
            }
            // An empty image fails in Glide without a request; new translations end in plain text.
            SyncMembers.RENDER_HTML.mutable()
                .rewriteStrings(TranslationCredit.BADGES.size, "Translate badges") { if (it in TranslationCredit.BADGES) "" else null }
            fixMlKit()

            UltraMembers.SUBSCRIPTION_REQUEST.mutable().returnUnless(0, locals = 1, "invoke-static {}, $hasPurchase")
            val ultraSettings = UltraMembers.SET_UP_ULTRA.mutable()
            showOnlyIfBought(ultraSettings, hasPurchase)
            removeCloudShortcut(ultraSettings)
            // Cloud backup keeps settings on Sync's servers. Its rows go from the backup screen, so its setup stops before
            // it looks them up, and the check whether a backup exists, also run on a backup status event, does nothing.
            val backupSettings = UltraMembers.SET_UP_BACKUP.mutable()
            val cloud = backupSettings.only("cloud backup setup", string(UltraScreens.CLOUD_BACKUP.first()))
            if (UltraScreens.LOCAL_BACKUP.any { backupSettings.only("setup of $it", string(it)) > cloud }) throw PatchException("The cloud backup is set up before the local one")
            backupSettings.insert(cloud, "return-void")
            UltraMembers.CHECK_CLOUD_BACKUP.mutable().alwaysReturn()

            skipRowsInSearch()
            // Website previews: the app shows them for Ultra, from this URL, which the image client answers from the linked page.
            addToImageClient("WebsitePreviews")
            askForWebsitePreviews(UltraMembers.LOAD_SETTINGS.mutable())

            for (name in UltraScreens.SCREENS) editXml("res/xml/$name.xml") { UltraScreens.edit(name, it) }
        }
    }

/** Reads the Website previews setting, `settings.getBoolean(key, true)`, through the extension: off until turned on. */
private fun askForWebsitePreviews(method: MutableMethod) {
    val read = 1 + method.only(
        "read of the website previews setting",
        string(UltraScreens.WEBSITE_PREVIEWS),
        methodCall(smali = "$SETTINGS->getBoolean(Ljava/lang/String;Z)Z"),
    )
    val arguments = method.registers(read).joinToString { "v$it" }
    method.replace(read, "invoke-static { $arguments }, ${facade("WebsitePreviews")["on"]}")
}

/**
 * The Ultra page's setup shows the Manage card and the debug Reset button to every Ultra user. At its end, this shows them
 * only after a purchase: the card names a subscription, and the button would revoke a purchase.
 */
private fun showOnlyIfBought(
    method: MutableMethod,
    hasPurchase: String,
) {
    val lookups = listOf("const-string v1, \"${UltraScreens.MANAGE_CARD}\"", "sget-object v1, ${UltraMembers.RESET_KEY.smali()}")
    val show = lookups.joinToString("\n") {
        """
            $it
            invoke-virtual { p0, v1 }, ${UltraMembers.FIND_PREFERENCE.smali()}
            move-result-object v1
            invoke-virtual { v1, v0 }, ${UltraMembers.SET_VISIBLE.smali()}
        """
    }
    method.insertOnEveryPath(method.only("return", opcode(Opcode.RETURN_VOID)), "invoke-static {}, $hasPurchase\nmove-result v0\n$show", locals = 2)
}

/**
 * Removes the Ultra page's registration of a click listener on its Settings cloud backup shortcut, which the layout
 * edit removes: `findPreference("ultra_cloud").setOnPreferenceClickListener(new …(this))`.
 */
private fun removeCloudShortcut(method: MutableMethod) {
    val registration = arrayOf(
        string(UltraScreens.CLOUD_SHORTCUT),
        callOf(UltraMembers.FIND_PREFERENCE),
        opcode(Opcode.MOVE_RESULT_OBJECT),
        opcode(Opcode.NEW_INSTANCE),
        opcode(Opcode.INVOKE_DIRECT),
        callOf(UltraMembers.SET_CLICK_LISTENER),
    )
    val start = method.only("listener on the cloud backup shortcut", *registration)
    for (index in registration.indices) method.checkNoBranchTo(start + index)
    method.removeInstructions(start, registration.size)
}
