package com.blackdex.crunchyroll.patches.shared

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses

private val cleanLegacyModClassesPatch = patch {
    execute {
        removeClasses { cls ->
            cls.type.startsWith("Lcom/crunchyroll/player/presentation/controls/LiquidGlass") ||
                cls.type == "Lbp0/PosterGlowDrawer;" ||
                cls.type == "Lvt0/ModSettingsSection;" ||
                cls.type == "Lvt0/ModSettingsCallback;"
        }
    }
}

/**
 * Hidden core runtime dependency automatically included whenever any
 * Liquid Glass feature patch is selected.
 */
internal val liquidGlassExtensionPatch = patch {
    dependsOn(cleanLegacyModClassesPatch)
    extendWith(Constants.LG_HELPERS_PATH)
    extendWith(Constants.COMPOSE_EXTRAS_PATH)

    execute { }
}
