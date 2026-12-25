package app.template.patches.samsungmusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SAMSUNG_MUSIC

private const val LIBRARY_THEME_EXTENSION =
    "Lapp/template/extension/LibraryThemeRefinementExtension;"

/**
 * Adds the Library Theme row to the existing Happy Man settings category.
 * Kept as an unnamed dependency so it is bundled with Library refinement.
 */
private val happyManLibraryThemeSettingsPatch = patch(default = false) {
    compatibleWith(SAMSUNG_MUSIC)
    extendWith("extensions/extension.mpe")

    execute {
        MusicSettingsOnViewCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $LIBRARY_THEME_EXTENSION->installThemeSettingsEntry(Ljava/lang/Object;Landroid/view/View;)V"
        )

        MusicSettingsPreferenceClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $LIBRARY_THEME_EXTENSION->onThemePreferenceClicked(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :happy_man_theme_continue
                const/4 v0, 0x1
                return v0
                :happy_man_theme_continue
            """.trimIndent()
        )
    }
}

/**
 * Adds restrained artwork clipping and clearer active-tab typography to Samsung Music's native My Music library.
 *
 * The native list/grid adapters, row layouts, selection controls, popup actions,
 * and navigation remain unchanged. The extension adds reversible artwork clipping
 * and selected-tab typography only; it does not change item bounds or touch targets.
 */
@Suppress("unused")
val libraryThemeRefinementPatch = patch(
    name = "Dynamic Library Theme",
    description = "Calm artwork-tinted matte Library cards with a Theme picker and live preview inside Happy Man settings.",
    default = true
) {
    compatibleWith(SAMSUNG_MUSIC)
    dependsOn(happyManLibraryThemeSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Attach the native Library styling and Theme settings entry.
        MyMusicTabViewSetupFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $LIBRARY_THEME_EXTENSION->attach(Landroid/view/View;)V"
        )

        // Maintain the active cover colour without requiring either the Full Player
        // redesign or Mini Player glass patch to be enabled.
        MiniPlayerCreateUiFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $LIBRARY_THEME_EXTENSION->onMiniPlayerCreated(Ljava/lang/Object;)V"
        )
        MiniPlayerAlbumUpdatedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $LIBRARY_THEME_EXTENSION->onMiniPlayerAlbumUpdated(Ljava/lang/Object;)V"
        )
    }
}
