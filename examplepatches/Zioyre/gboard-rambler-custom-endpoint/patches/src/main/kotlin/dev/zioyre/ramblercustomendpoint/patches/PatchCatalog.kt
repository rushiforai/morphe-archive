package dev.zioyre.ramblercustomendpoint.patches

import app.morphe.patcher.patch.Patch
import com.google.gson.GsonBuilder

object PatchCatalog {
    val morpheRegistrations: List<Patch<*>> = listOf(ramblerCustomEndpointPatch)

    fun publishedInventory(version: String): String {
        val patches = morpheRegistrations.sortedBy { it.name.orEmpty() }.map { patch ->
            val compat = linkedMapOf<String, List<String>?>()
            patch.compatibility?.forEach { c ->
                val pkg = c.packageName ?: return@forEach
                val wildcard = c.targets.isEmpty() || c.targets.any { it.version == null }
                compat[pkg] = if (wildcard) null else c.targets.mapNotNull { it.version }
            }
            linkedMapOf(
                "name" to patch.name,
                "description" to patch.description,
                "use" to patch.default,
                "dependencies" to patch.dependencies.mapNotNull { it.name }.distinct().sorted(),
                "compatiblePackages" to compat,
                "options" to emptyList<Any>(),
            )
        }
        val payload = linkedMapOf("version" to version, "patches" to patches)
        return GsonBuilder().serializeNulls().setPrettyPrinting().disableHtmlEscaping()
            .create().toJson(payload) + "\n"
    }
}
