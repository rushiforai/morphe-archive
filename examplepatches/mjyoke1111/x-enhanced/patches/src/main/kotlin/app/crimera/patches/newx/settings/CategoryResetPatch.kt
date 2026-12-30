package app.crimera.patches.newx.settings

import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.SETTINGS_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.SettingsGroupMetadata
import app.crimera.patches.settings.action
import app.crimera.patches.settings.group
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.patch

private const val CATEGORY_RESET_MANAGER = "$SETTINGS_PACKAGE/CategoryResetManager"
private const val RESET_TIMELINE_HANDLER = "$CATEGORY_RESET_MANAGER\$ResetTimelineAction;"
private const val RESET_CONTENT_HANDLER = "$CATEGORY_RESET_MANAGER\$ResetContentAction;"
private const val RESET_APPEARANCE_HANDLER = "$CATEGORY_RESET_MANAGER\$ResetAppearanceAction;"
private const val RESET_POST_ACTIONS_MEDIA_HANDLER =
    "$CATEGORY_RESET_MANAGER\$ResetPostActionsMediaAction;"
private const val RESET_LINKS_HANDLER = "$CATEGORY_RESET_MANAGER\$ResetLinksAction;"
private const val RESET_NAVIGATION_HANDLER = "$CATEGORY_RESET_MANAGER\$ResetNavigationAction;"
private const val RESET_TRANSLATION_HANDLER = "$CATEGORY_RESET_MANAGER\$ResetTranslationAction;"
private const val RESET_ADVANCED_HANDLER = "$CATEGORY_RESET_MANAGER\$ResetAdvancedAction;"
private const val RESET_CATEGORY_PICKER_HANDLER =
    "$CATEGORY_RESET_MANAGER\$ResetCategoryPickerAction;"

private const val RESET_ACTION_ORDER = 9990

// Matches BuiltInSettings.java's Backup and restore group metadata verbatim so aggregate
// validation and SettingsRegistry.registerGroupInternal merge into the same group.
private val BACKUP_RESTORE_GROUP =
    SettingsGroupMetadata(
        id = "newx.advanced.backup_restore",
        titleResourceName = "piko_newx_backup_restore_title",
        summaryResourceName = "piko_newx_backup_restore_summary",
        iconResourceName = "ic_vector_settings_stroke",
        order = 200,
    )

@Suppress("unused")
val newXCategoryResetPatch =
    patch(
        name = "NewX: Per-category settings reset",
        description =
            "Adds a Reset to defaults action to every X Enhanced settings category and a " +
                "category reset picker in Backup and restore.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXSettingsPatch, newXExtensionPatch)

        newXSettings {
            category(Categories.TIMELINE) {
                action(
                    id = "newx.timeline.reset_defaults",
                    strings = settingStrings("piko_newx_category_reset_defaults"),
                    order = RESET_ACTION_ORDER,
                    handlerClassDescriptor = RESET_TIMELINE_HANDLER,
                )
            }
            category(Categories.CONTENT) {
                group(Groups.TRANSLATION) {
                    action(
                        id = "newx.content.translation.reset_defaults",
                        strings = settingStrings("piko_newx_category_reset_defaults"),
                        order = RESET_ACTION_ORDER,
                        handlerClassDescriptor = RESET_TRANSLATION_HANDLER,
                    )
                }
                action(
                    id = "newx.content.reset_defaults",
                    strings = settingStrings("piko_newx_category_reset_defaults"),
                    order = RESET_ACTION_ORDER,
                    handlerClassDescriptor = RESET_CONTENT_HANDLER,
                )
            }
            category(Categories.APPEARANCE) {
                action(
                    id = "newx.appearance.reset_defaults",
                    strings = settingStrings("piko_newx_category_reset_defaults"),
                    order = RESET_ACTION_ORDER,
                    handlerClassDescriptor = RESET_APPEARANCE_HANDLER,
                )
            }
            category(Categories.POST_ACTIONS_MEDIA) {
                action(
                    id = "newx.post_actions_media.reset_defaults",
                    strings = settingStrings("piko_newx_category_reset_defaults"),
                    order = RESET_ACTION_ORDER,
                    handlerClassDescriptor = RESET_POST_ACTIONS_MEDIA_HANDLER,
                )
            }
            category(Categories.LINKS) {
                action(
                    id = "newx.links.reset_defaults",
                    strings = settingStrings("piko_newx_category_reset_defaults"),
                    order = RESET_ACTION_ORDER,
                    handlerClassDescriptor = RESET_LINKS_HANDLER,
                )
            }
            category(Categories.NAVIGATION) {
                action(
                    id = "newx.navigation.reset_defaults",
                    strings = settingStrings("piko_newx_category_reset_defaults"),
                    order = RESET_ACTION_ORDER,
                    handlerClassDescriptor = RESET_NAVIGATION_HANDLER,
                )
            }
            category(Categories.ADVANCED) {
                group(BACKUP_RESTORE_GROUP) {
                    action(
                        id = "newx.advanced.backup_restore.reset_category",
                        strings = settingStrings("piko_newx_category_reset_picker"),
                        order = 300,
                        handlerClassDescriptor = RESET_CATEGORY_PICKER_HANDLER,
                    )
                }
                action(
                    id = "newx.advanced.reset_defaults",
                    strings = settingStrings("piko_newx_category_reset_defaults"),
                    order = RESET_ACTION_ORDER,
                    handlerClassDescriptor = RESET_ADVANCED_HANDLER,
                )
            }
        }
    }
