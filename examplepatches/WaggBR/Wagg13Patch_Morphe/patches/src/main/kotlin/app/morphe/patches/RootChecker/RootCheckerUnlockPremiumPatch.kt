package app.morphe.patches.rootchecker

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// Depois do unlock o resumo "Requires Bundle purchase" da preferência Dark Theme fica mentiroso (e vem
// traduzido em dezenas de idiomas), então o atributo sai do preferences.xml.
internal val rootCheckerDarkThemeSummaryResourcePatch = resourcePatch {
    execute {
        document("res/xml/preferences.xml").use { doc ->
            val prefs = doc.getElementsByTagName("CheckBoxPreference")
            val dark = (0 until prefs.length).map { prefs.item(it) as Element }.firstOrNull {
                it.getAttribute("android:key") == "@string/prefCBKeyDarkThemePaid"
            } ?: throw PatchException("Root Checker: CheckBoxPreference prefCBKeyDarkThemePaid não encontrada")
            dark.removeAttribute("android:summary")
        }
    }
}

@Suppress("unused")
val rootCheckerUnlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Marks Root Checker Pro, Verify BusyBox and the Bundle as purchased: unlocks the Pro tabs and the Dark Theme setting and hides the upgrade offers.",
    default = true,
) {
    compatibleWith(RootCheckerCompatibility.ROOT_CHECKER)

    dependsOn(rootCheckerDarkThemeSummaryResourcePatch)

    execute {
        PurchaseFlagsFingerprint.method.setPurchaseFlags("else", "case", "goto")
    }
}
