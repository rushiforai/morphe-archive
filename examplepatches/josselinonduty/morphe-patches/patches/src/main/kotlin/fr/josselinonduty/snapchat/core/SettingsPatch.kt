package fr.josselinonduty.snapchat.core

import app.morphe.patcher.patch.resourceXml
import fr.josselinonduty.snapchat.snapResourcePatch

private const val ACTIVITY = "fr.josselinonduty.snapchat.SettingsActivity"
private const val SHORTCUT = "morphe_patch_settings"

private const val ICON = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FF5F6368"
        android:pathData="M3,6h8v2H3z M17,6h4v2h-4z M13,4h2v6h-2z M3,16h4v2H3z M13,16h8v2h-8z M9,14h2v6H9z" />
</vector>
"""

val settingsPatch = snapResourcePatch(
    name = "Patch settings",
    description = "Adds a screen to turn most patches on or off without patching again. " +
        "Open it from the button at the top of Snapchat's Settings, or by long-pressing the icon.",
) {
    execute {
        // Snapchat declares the same shortcuts file on every launcher icon.
        lateinit var shortcuts: String
        resourceXml("AndroidManifest.xml").use { manifest ->
            shortcuts = manifest.elements("meta-data")
                .first { it.attribute("android:name") == "android.app.shortcuts" }
                .attribute("android:resource")!!
                .substringAfter('/')

            // Tells the extension to add the "Patch settings" button to Snapchat's Settings.
            manifest.elements("application").first().appendChild("meta-data") {
                setAttribute("android:name", "fr.josselinonduty.snapchat.settings")
                setAttribute("android:value", "true")
            }

            manifest.elements("application").first().appendChild("activity") {
                setAttribute("android:name", ACTIVITY)
                setAttribute("android:exported", "false")
                // Its own task, so that opening the shortcut does not clear Snapchat's.
                setAttribute("android:taskAffinity", "fr.josselinonduty.snapchat.settings")
                setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
            }
        }

        // Static shortcut labels must be string resources.
        resourceXml("res/values/strings.xml").use { strings ->
            strings.elements("resources").first().appendChild("string") {
                setAttribute("name", SHORTCUT)
                text = "Patch settings"
            }
        }
        get("res/drawable/$SHORTCUT.xml").apply { parentFile.mkdirs() }.writeText(ICON)

        val files = listOf("xml", "xml-v30")
            .map { "res/$it/$shortcuts.xml" }
            .filter { get(it).exists() }
        check(files.isNotEmpty()) { "Shortcuts file '$shortcuts' not found" }

        files.forEach { file ->
            resourceXml(file).use { document ->
                // Launchers show only the first few, so this one goes on top.
                document.elements("shortcuts").first().insertChild(0, "shortcut") {
                    setAttribute("android:shortcutId", SHORTCUT)
                    setAttribute("android:shortcutShortLabel", "@string/$SHORTCUT")
                    setAttribute("android:icon", "@drawable/$SHORTCUT")
                    appendChild("intent") {
                        setAttribute("android:action", "android.intent.action.VIEW")
                        setAttribute("android:targetPackage", "com.snapchat.android")
                        setAttribute("android:targetClass", ACTIVITY)
                    }
                }
            }
        }
    }
}
