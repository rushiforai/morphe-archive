package app.morphe.extension.shared.settings

/** A patch whose settings appear only when it is included in the build. */
enum class SettingsFeature {
    TOOLKIT,
    BACKUP_PROFILE,
    PHOTOS_ONLY_BACKUP,
    SHARE_PRIVACY,
    TIMELINE_FOLDERS,
    NAVIGATION_BAR,
    FLAGS,
    AI_MODELS,
    CREATION_SAVING,
}

/** A value a row shows that can change, read when the screen opens and after a change. */
enum class LiveValue {
    BACKUP_PROFILE,
    TIMELINE_FOLDERS,
    NAVIGATION_BAR,
    VERSION,
}

/** What a row shows under its title. */
sealed interface RowDetail {
    data class Fixed(val text: String) : RowDetail

    data class Current(val value: LiveValue) : RowDetail
}

/** A setting a row turns on and off with a switch. */
enum class SwitchSetting {
    PHOTOS_ONLY_BACKUP,
    SHARE_PRIVACY,
}

/** One row on the settings screen: its title, what it shows, and the switch it carries, if any. */
enum class SettingsItem(
    val title: String,
    val detail: RowDetail,
    val switch: SwitchSetting? = null,
) {
    TOOLKIT(
        "Free up Google storage",
        RowDetail.Fixed("Re-upload photos free of charge, or save copies to this phone"),
    ),
    DUPLICATES("Find duplicates", RowDetail.Fixed("Trash near-identical photos, keep the best")),
    BACKUP_PROFILE("Backup profile", RowDetail.Current(LiveValue.BACKUP_PROFILE)),
    PHOTOS_ONLY(
        "Back up photos only",
        RowDetail.Fixed("Automatic backup skips videos; back those up yourself"),
        SwitchSetting.PHOTOS_ONLY_BACKUP,
    ),
    SHARE_PRIVACY(
        "Share privacy",
        RowDetail.Fixed(
            "Removes location, camera and dates from the JPEG and HEIC photos you share. " +
                "Videos are sent as they are"
        ),
        SwitchSetting.SHARE_PRIVACY,
    ),
    TIMELINE_FOLDERS("Timeline folders", RowDetail.Current(LiveValue.TIMELINE_FOLDERS)),
    NAVIGATION_BAR("Navigation bar", RowDetail.Current(LiveValue.NAVIGATION_BAR)),
    FLAG_MANAGER("Feature flags", RowDetail.Fixed("Search and override Photos' feature flags")),
    FLAG_PRESETS("Flag presets", RowDetail.Fixed("Apply a set of flags at once")),
    RESET_FLAGS("Reset feature flags", RowDetail.Fixed("Clear every override")),
    AI_MODELS("AI models", RowDetail.Fixed("Check and download on-device models")),
    DIAGNOSTICS("Diagnostics", RowDetail.Fixed("View and share logs")),
    CLEAR_CACHE("Clear duplicate previews", RowDetail.Fixed("Thumbnails Find duplicates compared")),
    RESET_SAVED_CREATIONS(
        "Reset saved creations",
        RowDetail.Fixed("Show Save again on Made for you cards"),
    ),
    RESET_SAVED_STORIES(
        "Reset saved stories",
        RowDetail.Fixed("Show Save again on stories and memories"),
    ),
    VERSION("Version", RowDetail.Current(LiveValue.VERSION)),
    SOURCE_CODE("Source code", RowDetail.Fixed("GitHub")),
}

data class SettingsSection(val title: String, val items: List<SettingsItem>)

/**
 * The settings screen's sections, in order, for the patches in this build. Empty sections are left
 * out.
 */
object SettingsLayout {
    @JvmStatic
    fun sections(features: Set<SettingsFeature>): List<SettingsSection> {
        fun SettingsItem.onlyWith(feature: SettingsFeature) = takeIf { feature in features }
        return listOf(
                SettingsSection(
                    "Storage",
                    listOfNotNull(
                        SettingsItem.TOOLKIT.onlyWith(SettingsFeature.TOOLKIT),
                        SettingsItem.DUPLICATES.onlyWith(SettingsFeature.TOOLKIT),
                    ),
                ),
                SettingsSection(
                    "Backup",
                    listOfNotNull(
                        SettingsItem.BACKUP_PROFILE.onlyWith(SettingsFeature.BACKUP_PROFILE),
                        SettingsItem.PHOTOS_ONLY.onlyWith(SettingsFeature.PHOTOS_ONLY_BACKUP),
                        SettingsItem.TIMELINE_FOLDERS.onlyWith(SettingsFeature.TIMELINE_FOLDERS),
                    ),
                ),
                SettingsSection(
                    "Sharing",
                    listOfNotNull(
                        SettingsItem.SHARE_PRIVACY.onlyWith(SettingsFeature.SHARE_PRIVACY)
                    ),
                ),
                SettingsSection(
                    "Interface",
                    listOfNotNull(
                        SettingsItem.NAVIGATION_BAR.onlyWith(SettingsFeature.NAVIGATION_BAR)
                    ),
                ),
                SettingsSection(
                    "Feature flags",
                    listOfNotNull(
                        SettingsItem.FLAG_MANAGER.onlyWith(SettingsFeature.FLAGS),
                        SettingsItem.FLAG_PRESETS.onlyWith(SettingsFeature.FLAGS),
                        SettingsItem.RESET_FLAGS.onlyWith(SettingsFeature.FLAGS),
                    ),
                ),
                SettingsSection(
                    "Advanced",
                    listOfNotNull(
                        SettingsItem.AI_MODELS.onlyWith(SettingsFeature.AI_MODELS),
                        SettingsItem.DIAGNOSTICS,
                        SettingsItem.CLEAR_CACHE.onlyWith(SettingsFeature.TOOLKIT),
                        SettingsItem.RESET_SAVED_CREATIONS.onlyWith(
                            SettingsFeature.CREATION_SAVING
                        ),
                        SettingsItem.RESET_SAVED_STORIES.onlyWith(SettingsFeature.CREATION_SAVING),
                    ),
                ),
                SettingsSection("About", listOf(SettingsItem.VERSION, SettingsItem.SOURCE_CODE)),
            )
            .filter { it.items.isNotEmpty() }
    }
}
