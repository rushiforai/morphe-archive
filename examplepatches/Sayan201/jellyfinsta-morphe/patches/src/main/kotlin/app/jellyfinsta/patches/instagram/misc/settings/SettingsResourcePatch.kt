/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.inputStreamFromBundledResource
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

val settingsResourcePatch =
    patch(
        description = "Adds Jellyfinsta settings launcher shortcut, icons, and strings.",
    ) {
        execute {
            document("res/values/strings.xml").use { doc ->
                val root = doc.documentElement
                val existingNames = mutableSetOf<String>()
                val existing = doc.getElementsByTagName("string")
                for (i in 0 until existing.length) {
                    val el = existing.item(i) as? Element ?: continue
                    existingNames.add(el.getAttribute("name"))
                }
                for (appId in listOf("shared", "instagram")) {
                    inputStreamFromBundledResource("addresources", "values/$appId/strings.xml")?.use { stream ->
                        val srcDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream)
                        val srcStrings = srcDoc.getElementsByTagName("string")
                        for (i in 0 until srcStrings.length) {
                            val srcEl = srcStrings.item(i) as? Element ?: continue
                            val name = srcEl.getAttribute("name")
                            if (name.isBlank() || !existingNames.add(name)) continue
                            val newEl = doc.createElement("string").apply {
                                setAttribute("name", name)
                                if (srcEl.hasAttribute("translatable")) {
                                    setAttribute("translatable", srcEl.getAttribute("translatable"))
                                }
                                textContent = srcEl.textContent
                            }
                            root.appendChild(newEl)
                        }
                    } ?: throw IllegalArgumentException("Missing addresources/values/$appId/strings.xml")
                }
            }

            document("res/xml/shortcuts.xml").use {
                val existing = it.getElementsByTagName("shortcut")
                for (index in 0 until existing.length) {
                    val sc = existing.item(index) as? Element ?: continue
                    if (sc.getAttribute("android:shortcutId") == "jellyfinsta_settings") return@use
                }

                val jellyfinstaExtra =
                    it.createElement("extra").apply {
                        setAttribute("android:name", "jellyfinsta")
                        setAttribute("android:value", "true")
                    }
                val launchTypeExtra =
                    it.createElement("extra").apply {
                        setAttribute("android:name", "jellyfinsta_launch_type")
                        setAttribute("android:value", "settings")
                    }
                val intentElement =
                    it.createElement("intent").apply {
                        setAttribute("android:targetPackage", packageMetadata.packageName)
                        setAttribute("android:action", "android.intent.action.VIEW")
                        setAttribute("android:targetClass", "com.instagram.modal.ModalActivity")
                        appendChild(jellyfinstaExtra)
                        appendChild(launchTypeExtra)
                    }
                val shortcutElement =
                    it.createElement("shortcut").apply {
                        setAttribute("android:icon", "@drawable/jellyfinsta_settings_shortcut_icon")
                        setAttribute("android:enabled", "true")
                        setAttribute("android:shortcutId", "jellyfinsta_settings")
                        setAttribute("android:shortcutShortLabel", "@string/jellyfinsta_title_settings")
                        setAttribute("android:shortcutLongLabel", "@string/jellyfinsta_title_settings")
                        appendChild(intentElement)
                    }
                it.documentElement.insertBefore(shortcutElement, it.documentElement.firstChild)
            }

            copyResources(
                "instagram/settings",
                ResourceGroup(
                    "drawable",
                    "jellyfinsta_settings_shortcut_icon.xml",
                    "jellyfinsta_settings_shortcut_foreground.xml",
                ),
                ResourceGroup("color", "jellyfinsta_settings_shortcut_gradient.xml"),
            )
        }
    }
