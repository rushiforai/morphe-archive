@file:Suppress("unused")

package sofabaton

import app.morphe.patcher.patch.patch
import sofabaton.account.applyAccountFree
import sofabaton.backup.bindHub
import sofabaton.catalogues.applyCatalogues
import sofabaton.catalogues.deferCatalogueStartup
import sofabaton.lighting.applyLighting
import sofabaton.privacy.applyPrivacy
import sofabaton.shared.*
import sofabaton.updates.applyUpdates
import sofabaton.updates.suppressFirmwarePolling

private val permanentPrivacy = patch {
    dependsOn(stockInput)
    execute {
        applyPrivacy()
        suppressFirmwarePolling()
        deferCatalogueStartup()
    }
}

val privacyBaselinePatch = patch(
    name = "Privacy baseline",
    description = "Required for all features. Disables reporting, push, chat, surveys, HTTP body logs and automatic update checks. Keeps stock sign-in.",
) {
    category("Privacy")
    compatibleWith(sofaBaton)
    dependsOn(permanentPrivacy)
}

private val preferencesPatch = patch {
    dependsOn(privacyBaselinePatch)
    extendWith("extensions/sofabaton.mpe")
    execute { installPreferences() }
}

val manualUpdatesPatch = patch(
    name = "Manual updates",
    description = "Choose Manual or Off separately for app and firmware checks. App checks show release notes only.",
) {
    category("Updates")
    compatibleWith(sofaBaton)
    dependsOn(privacyBaselinePatch, preferencesPatch)
    execute {
        enableGroup("updates")
        applyUpdates()
    }
}

val cataloguesPatch = patch(
    name = "IR & Bluetooth catalogues",
    description = "Control online IR and Bluetooth lookups independently and keep manual IR learning available offline.",
) {
    category("Online services")
    compatibleWith(sofaBaton)
    dependsOn(privacyBaselinePatch, preferencesPatch)
    extendWith("extensions/catalogues.mpe")
    execute {
        enableGroup("catalogues")
        applyCatalogues()
    }
}

val lightingPatch = patch(
    name = "Lighting integrations",
    description = "Make Hue online discovery, Govee setup and LIFX setup opt-in without disabling local discovery.",
) {
    category("Online services")
    compatibleWith(sofaBaton)
    dependsOn(privacyBaselinePatch, preferencesPatch)
    execute {
        enableGroup("lighting")
        applyLighting()
    }
}

val backupPatch = patch(
    name = "Encrypted local backup & restore",
    description = "Replace cloud backup in X2 Settings with encrypted files, merge preview and confirmed restore. Omission leaves stock cloud backup.",
) {
    category("Local data")
    compatibleWith(sofaBaton)
    dependsOn(privacyBaselinePatch, preferencesPatch)
    extendWith("extensions/backup.mpe")
    execute {
        enableGroup("backup")
        bindHub()
        installBackupEntry()
    }
}

val accountFreePatch = patch(
    name = "Account-free setup",
    description = "Seed a local session so sign-in is optional, continue hub setup offline when token refresh fails, and mark the skipped cloud association as expected. A real login still works.",
    default = false,
) {
    category("Account")
    compatibleWith(sofaBaton)
    dependsOn(privacyBaselinePatch)
    execute { applyAccountFree() }
}
