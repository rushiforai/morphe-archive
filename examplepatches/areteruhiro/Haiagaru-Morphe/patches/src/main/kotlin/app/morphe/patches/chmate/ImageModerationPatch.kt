package app.morphe.patches.chmate

import app.morphe.patcher.patch.resourcePatch

internal val imageModerationPatch = resourcePatch {
    compatibleWith(chMateCompatibility)
    execute {
        get("assets/haiagaru/image-moderation/runtime-downloadable").apply {
            parentFile.mkdirs()
            writeText("1")
        }
    }
}
