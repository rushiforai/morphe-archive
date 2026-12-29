package app.template.patches.samsungmusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SAMSUNG_MUSIC

private const val LIBRARY_HEADER_EXTENSION =
    "Lapp/template/extension/LibraryHeaderCustomizationExtension;"

/**
 * Adds an optional custom name for the My Music toolbar.
 *
 * The stored value is empty by default, preserving Samsung Music's native title.
 * The Happy Man settings field uses "Happy Man" only as a hint, not as a saved value.
 */
@Suppress("unused")
val customLibraryHeaderPatch = patch(
    name = "Custom Library Header",
    description = "Set a custom title for the Samsung Music Library toolbar from Happy Man settings; leave empty to keep the original title.",
    default = true
) {
    compatibleWith(SAMSUNG_MUSIC)
    extendWith("extensions/extension.mpe")

    execute {
        // Samsung's visible Library title belongs to the host Activity ActionBar,
        // not the blank Toolbar declared inside fragment_my_music_tab.
        MyMusicTabViewSetupFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $LIBRARY_HEADER_EXTENSION->onMyMusicSetup(Ljava/lang/Object;)V"
        )

        MyMusicFragmentResumeFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $LIBRARY_HEADER_EXTENSION->onMyMusicResume(Ljava/lang/Object;)V"
        )

        MyMusicFragmentPauseFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $LIBRARY_HEADER_EXTENSION->onMyMusicPause(Ljava/lang/Object;)V"
        )

        MusicFragmentMenuVisibilityFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $LIBRARY_HEADER_EXTENSION->onMyMusicVisibilityChanged(Ljava/lang/Object;Z)V"
        )

        MusicFragmentUserVisibleHintFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $LIBRARY_HEADER_EXTENSION->onMyMusicVisibilityChanged(Ljava/lang/Object;Z)V"
        )

        MusicSettingsOnViewCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $LIBRARY_HEADER_EXTENSION->installSettingsEntry(Ljava/lang/Object;Landroid/view/View;)V"
        )

        MusicSettingsPreferenceClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $LIBRARY_HEADER_EXTENSION->onPreferenceClicked(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :happy_man_custom_header_continue
                const/4 v0, 0x1
                return v0
                :happy_man_custom_header_continue
            """.trimIndent()
        )
    }
}
