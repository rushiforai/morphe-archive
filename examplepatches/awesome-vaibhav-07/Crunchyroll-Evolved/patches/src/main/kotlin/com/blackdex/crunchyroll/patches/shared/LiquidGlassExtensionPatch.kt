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

@Suppress("unused")
val liquidGlassExtensionPatch = patch(
    name = "Liquid Glass Core",
    description = "Core Liquid Glass UI runtime for Player, Navigation Bar, Account, Show Page, Watch Screen, and Continue Watching.",
    default = true
) {
    category(Constants.CATEGORY_UI)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(cleanLegacyModClassesPatch)
    extendWith(Constants.LG_HELPERS_PATH)
    extendWith(Constants.COMPOSE_EXTRAS_PATH)

    execute { }
}
