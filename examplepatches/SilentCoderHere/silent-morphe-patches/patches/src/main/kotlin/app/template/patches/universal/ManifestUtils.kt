// Shared helpers used by the other patch files in this folder.
// "internal" means: usable inside this project, but not a patch itself,
// so Morphe will not list it.
package app.template.patches.universal

import app.morphe.patcher.xml.ResourceXml

// Turns "a, b,, c," into ["a", "b", "c"]. Same idea as the Strip permissions patch.
internal fun parseCommaList(input: String?): List<String> =
    input.orEmpty()
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

// A manifest may write a class name in a short form:
//   ".MainActivity"  means  "<package>.MainActivity"
//   "MainActivity"   means  "<package>.MainActivity"
//   "a.b.MainActivity" is already complete.
// This returns the complete form.
internal fun String.toAbsoluteClassName(packageName: String): String = when {
    startsWith(".") -> packageName + this
    contains(".") -> this
    else -> "$packageName.$this"
}

// Which attributes of which manifest tags hold a class name.
private val CLASS_NAME_ATTRIBUTES = mapOf(
    "application" to listOf("android:name", "android:backupAgent", "android:manageSpaceActivity"),
    "activity" to listOf("android:name", "android:parentActivityName"),
    "activity-alias" to listOf("android:name", "android:targetActivity"),
    "service" to listOf("android:name"),
    "receiver" to listOf("android:name"),
    "provider" to listOf("android:name"),
)

// Rewrites every short class name in the manifest into its complete form.
// Needed before the package name changes: Android resolves short names
// against the package, so they would point at classes that do not exist.
internal fun ResourceXml.expandClassNames(packageName: String) {
    elements().forEach { element ->
        CLASS_NAME_ATTRIBUTES[element.tag]?.forEach { attribute ->
            val value = element.attribute(attribute) ?: return@forEach
            if (value.startsWith("@")) return@forEach // A resource reference; leave it.
            val complete = value.toAbsoluteClassName(packageName)
            if (complete != value) element.setAttribute(attribute, complete)
        }
    }
}
