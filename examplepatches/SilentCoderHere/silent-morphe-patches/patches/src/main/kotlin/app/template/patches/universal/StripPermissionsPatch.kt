package app.template.patches.universal

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private fun parsePermissions(input: String?): List<String> =
    input.orEmpty()
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

@Suppress("unused", "DEPRECATION")
val stripPermissionsPatch = resourcePatch(
    name = "Strip permissions",
    description = "Removes the permissions you enter from AndroidManifest.xml. " +
        "May cause crashes.",
    default = false,
) {
    val permissionsToRemove by stringOption(
        key = "permissionsToRemove",
        title = "Permissions to remove",
        description = "Enter permission names separated by commas. " +
            "Suggested internet / ads permissions: " +
            "android.permission.INTERNET, " +
            "android.permission.ACCESS_NETWORK_STATE, " +
            "android.permission.ACCESS_WIFI_STATE, " +
            "android.permission.CHANGE_NETWORK_STATE, " +
            "android.permission.CHANGE_WIFI_STATE, " +
            "android.permission.ACCESS_LOCAL_NETWORK, " +
            "android.permission.CHANGE_WIFI_MULTICAST_STATE, " +
            "com.google.android.gms.permission.AD_ID",
        default = "",
    )

    execute {
        val targets = parsePermissions(permissionsToRemove).toSet()

        if (targets.isEmpty()) {
            println("Strip Permissions: No permissions entered, skipping")
            return@execute
        }

        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val removed = mutableSetOf<String>()

            for (i in nodes.length - 1 downTo 0) {
                val node = nodes.item(i) as Element
                val name = node.getAttribute("android:name")

                if (name in targets) {
                    node.parentNode.removeChild(node)
                    removed += name
                    println("Strip Permissions: Removed $name")
                }
            }

            (targets - removed).forEach {
                println("Strip Permissions: Not found in manifest: $it")
            }
        }
    }
}