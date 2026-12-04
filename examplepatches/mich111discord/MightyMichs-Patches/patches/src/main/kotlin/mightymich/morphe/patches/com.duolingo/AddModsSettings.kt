package mightymich.morphe.patches.com.duolingo

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

/**
 * MightyMich strings for Duolingo Settings (our branding, not hxreborn).
 */
@Suppress("unused")
val addModsSettingsResourcesPatch = resourcePatch(
    name = "MightyMich settings resources",
    description = "Adds English strings for the MightyMich section in Duolingo.",
    default = true,
) {
    compatibleWith(DuolingoCompatibility.DUOLINGO)

    execute {
        val file = get("res/values/strings.xml")
        if (!file.exists()) return@execute
        var xml = file.readText()
        if (xml.contains("mightymich_duo_title")) return@execute

        val extras = """
    <string name=\"mightymich_duo_title\">MightyMich</string>
    <string name=\"mightymich_duo_summary\">Patch options for Super, Max and energy</string>
    <string name=\"mightymich_duo_super\">Unlock Super</string>
    <string name=\"mightymich_duo_super_summary\">Treat the account as Duolingo Super</string>
    <string name=\"mightymich_duo_max\">Unlock Max</string>
    <string name=\"mightymich_duo_max_summary\">Enable Max-tier flags (video call may still fail)</string>
    <string name=\"mightymich_duo_energy\">Full energy</string>
    <string name=\"mightymich_duo_energy_summary\">Keep local energy at maximum</string>
    <string name=\"mightymich_duo_integrity\">Skip login integrity</string>
    <string name=\"mightymich_duo_integrity_summary\">Soft-bypass Play Integrity checks at login</string>
"""
        xml = xml.replace("</resources>", extras + "</resources>")
        file.writeText(xml)
    }
}

/**
 * Soft entry for an in-app MightyMich row. Full Compose injection needs
 * version-specific fingerprints; this patch only ensures resources exist.
 * Prefer Morphe Manager options on Unlock Premium for reliable control.
 */
@Suppress("unused")
val addModsSettingsEntryPatch = bytecodePatch(
    name = "MightyMich settings entry",
    description = "Prepares MightyMich strings. Use Unlock Premium options in Morphe " +
        "Manager for Super / Max / energy. In-app row is soft.",
    default = true,
) {
    compatibleWith(DuolingoCompatibility.DUOLINGO)
    dependsOn(addModsSettingsResourcesPatch)

    execute {
        // Intentionally soft: stable Compose Support-section injection is
        // build-specific. Runtime gates are controlled by Unlock Premium options.
    }
}
