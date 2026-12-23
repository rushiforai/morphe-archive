package app.hexain99.patches.newx.composer.accountselector

import app.hexain99.patches.newx.shared.Constants.CATEGORY_NEW_X
import app.hexain99.patches.newx.shared.Constants.COMPATIBILITY_NEW_X
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/**
 * The composer's "Accounts" dialog only reads the app-wide account store, which starts empty and is
 * loaded from the system AccountManager only when the home shell or the drawer account switcher is
 * created. A cold start straight into a post (an x.com link or a notification) creates neither, so
 * the dialog opens with no accounts and no buttons.
 *
 * This makes the composer's account selector call the store's reload method, as the drawer switcher
 * does when it is created. The reload cancels the store's running loader, if any, and launches it
 * again; the loader lists the accounts in the system AccountManager and keeps the profiles the store
 * already has, so reloading an already loaded store is harmless.
 */
@Suppress("unused")
val fixComposerAccountsDialogPatch = patch(
    name = "NewX: Fix composer account switcher",
    description = "Fixes the composer's account switcher opening empty when the app was opened " +
        "straight into a post from a link or notification.",
) {
    compatibleWith(COMPATIBILITY_NEW_X)
    category(CATEGORY_NEW_X)

    execute {
        val storeType = accountStoreType
        val reload = AccountStoreReloadFingerprint.originalMethod
        val selectorConstructor = ComposerAccountSelectorConstructorFingerprint.method

        // Reload at the start of the selector's constructor, while its parameters are still intact.
        // The selector collects the store, so accounts that load later still reach the dialog.
        val storeRegister = selectorConstructor.parameterTypes.indexOfFirst { it == storeType } + 1
        selectorConstructor.addInstruction(
            0,
            "invoke-virtual/range { p$storeRegister .. p$storeRegister }, $storeType->${reload.name}()V",
        )
    }
}
