// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.app.UltraMembers
import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.edbfi.extension.syncforreddit.bindings.WebsitePreviews
import app.edbfi.patches.shared.rootNode
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.redirectTo

/** Sync's read of the Website previews setting into its copy of the settings. */
private val previewsSetting = UltraMembers.LOAD_SETTINGS.target().points("Read the website previews setting") {
    invokeInterface { owner("android.content.SharedPreferences"); name("getBoolean"); params(Type.String, Type.Boolean) }
    argument(1) { string(UltraScreens.WEBSITE_PREVIEWS) }
}.single()

val syncUltra = patch(SyncPatchStrings.ultra) {
    description(SyncPatchStrings.ultraDescription)
    compatibleWith(syncForReddit)
    dependsOn(imageClient)

    execute {
        UltraScreens.SCREENS.forEach { name -> resources.editXml("xml", name) { UltraScreens.edit(name, rootNode()) } }
        removeCloudBackupShortcut()
        // The cloud rows are gone: the setup, which looks them up after the local backup's, stops before.
        val backupSetup = UltraMembers.SET_UP_BACKUP.target()
        val cloudSetup = backupSetup.points("Start configuring cloud backup") { string(UltraScreens.CLOUD_BACKUP.first()) }.single()
        check(UltraScreens.LOCAL_BACKUP.all { key -> backupSetup.points("Set up $key") { string(key) }.single().index < cloudSetup.index }) {
            "The cloud backup is set up before the local one"
        }
        cloudSetup.before { returnVoid() }
        // The backup status event also calls this method after the screen has been created.
        UltraMembers.CHECK_CLOUD_BACKUP.target().alwaysReturn()
        unlockUltra()
        filterSettingsSearch()
        // Website previews: Sync shows them with Ultra, under its **Website previews** switch, from this URL.
        addToImageClient(WebsitePreviews.addTo)
        // `settings.getBoolean(key, true)`: off until turned on.
        previewsSetting.redirectTo(WebsitePreviews.on)
        fixMlKit()
    }
}
