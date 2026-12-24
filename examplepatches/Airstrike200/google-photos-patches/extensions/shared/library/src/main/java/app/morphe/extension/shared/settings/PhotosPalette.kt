package app.morphe.extension.shared.settings

import java.util.function.Function

/** A colour role on Morphe's screens, and the Material 3 theme attribute Photos fills it from. */
internal enum class PaletteRole(val attr: String) {
    BACKGROUND("colorSurface"),
    SURFACE("colorSurface"),
    SURFACE_CONTAINER("colorSurfaceContainer"),
    HEADER_CARD("colorSurfaceContainerHigh"),
    CARD("colorSurfaceContainerLow"),
    CARD_ACTIVE("colorSecondaryContainer"),
    CARD_BORDER("colorOutlineVariant"),
    CARD_BORDER_ACTIVE("colorPrimary"),
    PRIMARY("colorPrimary"),
    PRIMARY_CONTAINER("colorPrimaryContainer"),
    ON_PRIMARY("colorOnPrimary"),
    ON_PRIMARY_CONTAINER("colorOnPrimaryContainer"),
    TEXT_PRIMARY("colorOnSurface"),
    TEXT_SECONDARY("colorOnSurfaceVariant"),
    TEXT_TERTIARY("colorOutline"),
    OUTLINE("colorOutlineVariant"),
    SEARCH_INPUT("colorSurfaceContainerHighest"),
    DISABLE_ALL_TEXT("colorOnSurfaceVariant"),
    DISABLE_ALL_BACKGROUND("colorSurfaceContainerHigh"),
    ENABLE_ALL_TEXT("colorOnSecondaryContainer"),
    ENABLE_ALL_BACKGROUND("colorSecondaryContainer"),
}

/** Photos' own Material 3 colours, so Morphe's screens follow its theme and dynamic colour. */
internal object PhotosPalette {
    /**
     * Every role's colour from [lookup], which reads a theme attribute by name. Null when the theme
     * lacks any of them: half of Photos' palette mixed with half of Morphe's looks broken.
     */
    @JvmStatic
    fun resolve(lookup: Function<String, Int?>): Map<PaletteRole, Int>? {
        val byAttr =
            PaletteRole.values().map(PaletteRole::attr).distinct().associateWith(lookup::apply)
        val resolved = byAttr.mapNotNull { (attr, colour) -> colour?.let { attr to it } }.toMap()
        return if (resolved.size == byAttr.size) {
            PaletteRole.values().associateWith { resolved.getValue(it.attr) }
        } else {
            null
        }
    }
}
