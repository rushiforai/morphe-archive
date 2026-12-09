package app.sjshb57.patches.shared.misc.clone

import app.morphe.patcher.patch.resourceXml

internal fun renameCloneManifest(originalPackage: String, clonePackage: String) {
    fun renameIdentifier(name: String): String = when {
        name == originalPackage -> clonePackage
        name.startsWith("$originalPackage.") -> clonePackage + name.removePrefix(originalPackage)
        else -> "${clonePackage}_$name"
    }

    val providerResources = mutableSetOf<String>()
    resourceXml("AndroidManifest.xml").use { manifest ->
        check(manifest.root.attribute("package") == originalPackage)
        val permissions = mutableMapOf<String, String>()
        manifest.elements("permission").forEach { permission ->
            val name = permission.attribute("android:name") ?: return@forEach
            if (name.isEmpty() || name.startsWith('.')) return@forEach
            val replacement = renameIdentifier(name)
            permissions[name] = replacement
            permission.setAttribute("android:name", replacement)
        }
        manifest.elements("uses-permission").forEach { permission ->
            permissions[permission.attribute("android:name")]?.let {
                permission.setAttribute("android:name", it)
            }
        }
        manifest.elements("provider").forEach { provider ->
            val authorities = provider.attribute("android:authorities") ?: return@forEach
            provider.setAttribute("android:authorities", authorities.split(';').joinToString(";") { name ->
                when {
                    name.isEmpty() -> name
                    name.startsWith("@string/") -> {
                        providerResources += name.removePrefix("@string/")
                        name
                    }
                    name.startsWith('@') -> error("Unsupported provider authority reference: $name")
                    else -> renameIdentifier(name)
                }
            })
        }
        manifest.root.setAttribute("package", clonePackage)
    }
    if (providerResources.isNotEmpty()) {
        resourceXml("res/values/strings.xml").use { strings ->
            providerResources.forEach { name ->
                val resource = strings.resource(name)
                resource.text = resource.text.split(';').joinToString(";") {
                    if (it.isEmpty()) it else renameIdentifier(it)
                }
            }
        }
    }
}
