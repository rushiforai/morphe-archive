package cv.nguoiquanli.nqlpatches.patches.universal.apkcleanup

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.stringOption
import java.io.File

private val DENSITIES = listOf("ldpi", "mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val DRAWABLE_EXTENSIONS = setOf("png", "webp", "jpg", "jpeg", "gif")
private val MIPMAP_EXTENSIONS = setOf("png", "xml")

private fun groupedDensityDirs(resDir: File, prefix: String): Map<String, MutableMap<String, File>> {
    val groups = mutableMapOf<String, MutableMap<String, File>>()
    resDir.listFiles { f -> f.isDirectory && f.name.split("-").first() == prefix }?.forEach { dir ->
        val tokens = dir.name.split("-")
        val density = tokens.last()
        if (density !in DENSITIES) return@forEach
        val groupKey = tokens.dropLast(1).joinToString("-")
        groups.getOrPut(groupKey) { mutableMapOf() }[density] = dir
    }
    return groups
}

private fun dedupeByBaselineDensity(resDir: File, prefix: String, baseline: String, extensions: Set<String>) {
    groupedDensityDirs(resDir, prefix).values.forEach { densityMap ->
        val baselineDir = densityMap[baseline] ?: return@forEach
        val baselineNames = baselineDir.walkTopDown()
            .filter { it.isFile && it.extension.lowercase() in extensions }
            .map { it.name }
            .toSet()
        if (baselineNames.isEmpty()) return@forEach

        densityMap.forEach { (density, dir) ->
            if (density == baseline) return@forEach
            dir.walkTopDown()
                .filter { it.isFile && it.extension.lowercase() in extensions && it.name in baselineNames }
                .forEach { it.delete() }
        }
    }
}

/** Removes resource directories qualified for device form factors that the user does not need. */
private fun stripQualifiedResourceDirs(resDir: File, qualifiers: Set<String>) {
    if (qualifiers.isEmpty()) return
    resDir.listFiles { file ->
        file.isDirectory && file.name.split('-').drop(1).any { it in qualifiers }
    }?.forEach { it.deleteRecursively() }
}

// DrawableCleanPatch.kt
val drawableCleanPatch = resourcePatch(
    name = "Remove Duplicate Graphics",
    description = "Removes same-named images in other density buckets when the chosen density has a copy. Scaling can affect image quality.",
    default = false,
) {
    category("Universal")
    val targetDensity by stringOption(
        key = "targetDensity",
        default = "xhdpi",
        values = DENSITIES.associateWith { it },
        title = "Target density",
        description = "Density bucket to keep; duplicates are stripped from every other bucket.",
    )
    val stripSmartwatch by booleanOption(
        key = "stripSmartwatch",
        title = "Remove smartwatch (Wear OS) resources",
        description = "Removes resources qualified for Wear OS smartwatches.",
        default = false,
    )
    val stripAndroidTv by booleanOption(
        key = "stripAndroidTv",
        title = "Remove Android TV resources",
        description = "Removes resources qualified for Android TV devices.",
        default = false,
    )
    val stripOtherFormFactors by booleanOption(
        key = "stripOtherFormFactors",
        title = "Remove other form-factor resources",
        description = "Removes resources qualified for cars, desks, appliances and VR headsets.",
        default = false,
    )

    execute {
        decode("res/drawable*","res/mipmap*")
        val resDir = get("res", false)
        val baseline = targetDensity?.takeIf { it in DENSITIES } ?: "xxhdpi"

        dedupeByBaselineDensity(resDir, "drawable", baseline, DRAWABLE_EXTENSIONS)
        dedupeByBaselineDensity(resDir, "mipmap", baseline, MIPMAP_EXTENSIONS)

        stripQualifiedResourceDirs(resDir, buildSet {
            if (stripSmartwatch == true) add("watch")
            if (stripAndroidTv == true) add("television")
            if (stripOtherFormFactors == true) addAll(setOf("car", "desk", "appliance", "vrheadset"))
        })

        resDir.walkBottomUp()
            .filter { it.isDirectory && it.listFiles()?.isEmpty() == true }
            .forEach { it.delete() }
    }
}
