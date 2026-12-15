package io.github.oyste

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val COPY = "com.Slack.patched"
private const val LABEL = "Slack Emoji"

private fun Element.descendants(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return List(nodes.length) { nodes.item(it) as Element }
}

// Keep the original Java classes when Android expands relative component names.
private fun Element.qualify(attribute: String) {
    val name = getAttribute(attribute)
    when {
        name.startsWith('.') -> setAttribute(attribute, PACKAGE + name)
        name.isNotEmpty() && '.' !in name -> setAttribute(attribute, "$PACKAGE.$name")
    }
}

private fun privateName(name: String) = when {
    name == PACKAGE -> COPY
    name.startsWith("$PACKAGE.") -> COPY + name.removePrefix(PACKAGE)
    name.startsWith('.') -> COPY + name
    else -> "$COPY.$name"
}

private fun authorities(value: String): String = value.split(';').joinToString(";") {
    require(it.isNotBlank() && !it.startsWith('@')) { "Cannot rename provider authority: $it" }
    privateName(it)
}

@Suppress("unused")
val sideBySidePatch = patch(
    name = "Install alongside Slack",
    description = "Installs Slack Emoji as a separate app, keeping the original Slack and its data. Sign in separately.",
    default = true
) {
    compatibleWith(slack)

    // Run after the emoji patch has added its own private provider.
    finalize {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            check(root.getAttribute("package") == PACKAGE) {
                "Start from the original Slack APK and disable any other app cloning patch."
            }
            val app = root.descendants("application").single()
            val components = listOf(app) + listOf(
                "activity", "activity-alias", "service", "receiver", "provider"
            ).flatMap { app.descendants(it) }

            val permissions = root.descendants("permission").associate { permission ->
                val name = permission.getAttribute("android:name")
                val replacement = privateName(name)
                permission.setAttribute("android:name", replacement)
                name to replacement
            }
            for (element in root.descendants("*")) {
                if (element.tagName.startsWith("uses-permission")) {
                    permissions[element.getAttribute("android:name")]?.let {
                        element.setAttribute("android:name", it)
                    }
                }
                for (key in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                    permissions[element.getAttribute(key)]?.let { element.setAttribute(key, it) }
                }
            }

            for (component in components) {
                component.qualify("android:name")
                component.qualify("android:targetActivity")
                component.qualify("android:parentActivityName")
                val affinity = component.getAttribute("android:taskAffinity")
                if (affinity.isNotEmpty()) component.setAttribute("android:taskAffinity", privateName(affinity))
                if (component == app || component.descendants("category").any {
                        it.getAttribute("android:name") == "android.intent.category.LAUNCHER"
                    }) {
                    component.setAttribute("android:label", LABEL)
                }
            }
            for (key in listOf("android:appComponentFactory", "android:backupAgent", "android:manageSpaceActivity")) {
                app.qualify(key)
            }

            // Only rewrite providers declared by this app. Leave <queries> for other apps intact.
            val resources = mutableSetOf<String>()
            for (provider in app.descendants("provider")) {
                val value = provider.getAttribute("android:authorities")
                if (value.startsWith("@string/")) {
                    resources.add(value.removePrefix("@string/"))
                } else {
                    provider.setAttribute("android:authorities", authorities(value))
                }
            }
            if (resources.isNotEmpty()) {
                document("res/values/strings.xml").use { strings ->
                    for (entry in strings.documentElement.descendants("string")) {
                        if (resources.remove(entry.getAttribute("name"))) {
                            entry.textContent = authorities(entry.textContent)
                        }
                    }
                }
                check(resources.isEmpty()) { "Missing provider identifiers: $resources" }
            }
            root.setAttribute("package", COPY)
        }
    }
}
