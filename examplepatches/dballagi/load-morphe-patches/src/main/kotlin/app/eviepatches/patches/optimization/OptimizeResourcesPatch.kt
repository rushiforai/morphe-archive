package app.eviepatches.patches.optimization

import app.eviepatches.shared.ResourceOptimization
import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieMinimumSdkPatch
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val optimizeResourcesPatch = resourcePatch(
    name = "Optimize resources",
    description = "Losslessly recompresses PNG images and removes Android-version resource variants superseded on Android 8+. Keeps all architectures, languages and screen densities.",
    default = false,
) {
    category("Optimization")
    compatibleWith(evieCompatibility)
    dependsOn(evieMinimumSdkPatch)
    execute {
        for (path in listApkEntries("res/").filter { it.endsWith(".png") && !it.endsWith(".9.png") }) {
            val file = get(path)
            // Morphe's archive listing includes resources already deleted by other patches.
            if (!file.exists()) continue
            val original = file.readBytes()
            val optimized = ResourceOptimization.png(original)
            if (optimized !== original) file.writeBytes(optimized)
        }
    }
    finalize {
        for (path in ResourceOptimization.supersededVariants(listApkEntries("res/"))) delete(path)
    }
}
