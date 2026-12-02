package app.template.patches.organicmaps

import app.morphe.patcher.patch.Compatibility

/**
 * Organic Maps UI resources are not tied to an app version. Keep this compatibility
 * package-wide so the patch can apply to future versions as long as the target layouts
 * retain their resource names and include.
 */
internal val organicMapsCompatibility = Compatibility(
    name = "Organic Maps",
    packageName = "app.organicmaps",
)
