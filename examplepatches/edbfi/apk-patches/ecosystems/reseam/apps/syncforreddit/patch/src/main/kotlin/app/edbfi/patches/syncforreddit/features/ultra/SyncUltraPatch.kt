// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.edbfi.extension.syncforreddit.bindings.WebsitePreviews
import app.edbfi.patches.shared.xml.rootNode
import app.edbfi.patches.syncforreddit.ImageClientPart
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.addToImageClient
import app.edbfi.patches.syncforreddit.imageClient
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.klass
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.points

internal const val PREFERENCE = "Landroidx/preference/Preference;"
// Sync's build obfuscates the AndroidX preference click listener interface.
internal const val CLICK_LISTENER = "Landroidx/preference/Preference\$d;"

private val configureBackup = methods("Configure backup preferences") {
    strings(*(UltraScreens.LOCAL_BACKUP + UltraScreens.CLOUD_BACKUP + UltraScreens.CLOUD_BACKUP_DIVIDER).toTypedArray())
    params("android.os.Bundle", Type.String)
    returns(Type.Void)
    flags(AccessFlags.PUBLIC)
}.single()

private val refreshCloudBackup = methods("Refresh cloud backup availability") {
    strings("backupExistsCallable", "ultra_backup_restore", "ultra_backup_delete")
    params()
    returns(Type.Void)
    flags(AccessFlags.PRIVATE)
    calls {
        owner("com.google.firebase.functions.HttpsCallableReference")
        params("java.lang.Object")
        returns("com.google.android.gms.tasks.Task")
    }
}.single()

/**
 * Sync's preview of a link: YouTube's own thumbnail for a video, and otherwise the image server's, which website
 * previews answer from the linked page.
 */
private val stockImageUrl = methods("Build the stock website preview URL") {
    inClass(klass("Website preview helper") { sourceFile("WebsitePreviewHelper.java") })
    params(Type.String)
    returns(Type.String)
    strings("https://ap.syncforreddit.com/image?url=", "https://i.ytimg.com/vi/", "/amp/s/")
}.single()

val syncUltra = patch(SyncPatchStrings.enableSyncUltra) {
    description(SyncPatchStrings.enableSyncUltraDescription)
    compatibleWith(syncForReddit)
    dependsOn(imageClient)

    execute {
        val backupXmlId = checkNotNull(resources.id("xml", UltraScreens.BACKUP)) { "Missing ${UltraScreens.BACKUP}" }
        check(resources.paths("xml", UltraScreens.BACKUP).size == 1) { "Multiple ${UltraScreens.BACKUP} layouts" }
        val inflateBackup = configureBackup.points("Inflate the backup preferences") {
            invokeVirtual {
                params(Type.Int)
                returns(Type.Void)
            }
            argument(1) { literal(backupXmlId.toLong()) }
        }.single()
        val localListeners = UltraScreens.LOCAL_BACKUP.map { key ->
            configureBackup.points("Register the $key listener") {
                string(key)
                then {
                    invokeVirtual {
                        params("java.lang.CharSequence")
                        returns(PREFERENCE)
                    }
                    argument(1) { string(key) }
                }
                then { opcode(Opcode.MOVE_RESULT_OBJECT) }
                then { opcode(Opcode.NEW_INSTANCE) }
                then {
                    invokeDirect {
                        name("<init>")
                        params(configureBackup.owner)
                        returns(Type.Void)
                    }
                }
                then {
                    invokeVirtual {
                        owner(PREFERENCE)
                        params(CLICK_LISTENER)
                        returns(Type.Void)
                    }
                    argument(0) { resultOf(PREFERENCE) }
                }
            }.single().index
        }
        val cloudSetup = configureBackup.points("Start configuring cloud backup") {
            string(UltraScreens.CLOUD_BACKUP.first())
        }.single()
        val statusCall = configureBackup.points("Check for a cloud backup") {
            calls(refreshCloudBackup)
        }.single()
        val setupOrder = listOf(inflateBackup.index) + localListeners + listOf(cloudSetup.index, statusCall.index)
        check(refreshCloudBackup.owner == configureBackup.owner && setupOrder.zipWithNext().all { (a, b) -> a < b }) {
            "Unexpected backup preference setup order"
        }

        listOf(UltraScreens.ULTRA, UltraScreens.SETTINGS).forEach { layout ->
            check(resources.paths("xml", layout).size == 1) { "Expected one $layout layout" }
        }
        resources.xml("xml", UltraScreens.BACKUP).use { backup ->
            resources.xml("xml", UltraScreens.ULTRA).use { ultra ->
                resources.xml("xml", UltraScreens.SETTINGS).use { settings ->
                    UltraScreens.edit(backup.rootNode(), ultra.rootNode(), settings.rootNode()).run()
                }
            }
        }
        removeCloudBackupShortcut()
        // The cloud rows are gone: the setup would look them up.
        cloudSetup.before { returnVoid() }
        // The backup status event also calls this method after the screen has been created.
        refreshCloudBackup.alwaysReturn()
        unlockUltra()
        filterSettingsSearch()
        // Website previews: Sync shows them with Ultra, under its **Website previews** switch, from this URL.
        stockImageUrl.method
        addToImageClient(ImageClientPart.WEBSITE_PREVIEWS, WebsitePreviews.addTo)
        fixMlKit()
    }
}
