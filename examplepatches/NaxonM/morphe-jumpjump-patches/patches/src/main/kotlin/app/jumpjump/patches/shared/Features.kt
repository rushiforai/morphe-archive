package app.jumpjump.patches.shared

import app.morphe.patcher.patch.resourceFile

// Independent files keep patch execution order irrelevant, including dependencies.
internal fun recordFeature(id: String) {
    val marker = resourceFile("assets/jj_features/$id", copy = false)
    marker.parentFile?.mkdirs()
    marker.writeText(id)
}
