package app.sjshb57.patches.geometrydash.misc

import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val renameAppPatch = patch(
    name = "Rename App",
    description = "Changes the display name of Geometry Dash.",
    default = true
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Misc")

    execute {
        val appName = when (packageMetadata.packageName) {
            "com.robtopx.geometrydashsubzero" -> "几何冲刺：零度"
            "com.robtopx.geometrydashmeltdown" -> "几何冲刺：崩溃"
            "com.robtopx.geometrydashworld" -> "几何冲刺：世界"
            "com.robtopx.geometryjumplite" -> "几何冲刺：Lite"
            else -> error("Unsupported Geometry Dash package")
        }
        var renamed = false
        listDecodableFiles("res/values*/strings.xml").forEach { path ->
            resourceXml(path).use { strings ->
                strings.root.children("string").filter {
                    it.attribute("name") == "app_name"
                }.forEach { string ->
                    check(string.children.isEmpty()) { "Unexpected styled app_name: $path" }
                    string.text = appName
                    if (path == "res/values/strings.xml") renamed = true
                }
            }
        }
        check(renamed) { "Missing default app_name resource" }
    }
}
