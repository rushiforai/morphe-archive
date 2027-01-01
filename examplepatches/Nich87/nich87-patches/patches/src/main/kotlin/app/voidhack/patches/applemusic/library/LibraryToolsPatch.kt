package app.voidhack.patches.applemusic.library

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.resourcePatch
import app.voidhack.patches.applemusic.shared.APPLE_MUSIC_710
import app.voidhack.patches.applemusic.shared.APPLE_MUSIC_710_BETA
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLibraryToolsExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.uses701LibraryBindings
import app.voidhack.patches.applemusic.shared.uses702ComposeComposer

private val libraryToolsResources = resourcePatch {
    execute {
        listOf("values", "values-ja").forEach { directory ->
            val source = checkNotNull(LibraryPrepareMenu::class.java.getResourceAsStream(
                "/applemusic/library/$directory/voidhack_library_tools.xml",
            ))
            source.use { input ->
                document(input).use { translations ->
                    // ARSCLib resolves values by file type: strings.xml and plurals.xml.
                    mapOf("string" to "strings", "plurals" to "plurals").forEach { (tag, file) ->
                        document("res/$directory/$file.xml").use { destination ->
                            val entries = translations.getElementsByTagName(tag)
                            for (index in 0 until entries.length) {
                                destination.documentElement.appendChild(destination.importNode(entries.item(index), true))
                            }
                        }
                    }
                }
            }
        }
        val path = "layout/voidhack_library_progress.xml"
        checkNotNull(LibraryPrepareMenu::class.java.getResourceAsStream("/applemusic/library/$path")).use { input ->
            get("res/$path", false).outputStream().use { input.copyTo(it) }
        }
    }
}

private class LibraryPrepareMenu(definingClass: String) : Fingerprint(
    definingClass = definingClass,
    name = "onPrepareOptionsMenu",
    parameters = listOf("Landroid/view/Menu;"),
    returnType = "V",
)

private class LibraryComposeMenu(definingClass: String) : Fingerprint(
    definingClass = definingClass,
    name = "<init>",
    parameters = listOf("Ljava/util/List;", "Landroid/content/Context;", "Z"),
    returnType = "V",
)

private class LibraryComposeMenuState(definingClass: String, stateType: String, composerType: String) : Fingerprint(
    definingClass = definingClass,
    name = "p",
    parameters = listOf(stateType, "Ljava/util/List;", composerType, "I"),
    returnType = "V",
)

@Suppress("unused")
val libraryToolsPatch = appleMusicBytecodePatch(
    name = "Library import, export and downloads",
    description = "Adds JSON library and playlist backups, additive import, and a native download action for the entire library.",
) {
    category("Library & Playlists")
    dependsOn(appleMusicLibraryToolsExtension)

    dependsOn(libraryToolsResources)
    compatibleWith(appleMusicCompatibility)

    execute {
        val versionName = packageMetadata.versionName
        val (menu, state) = when {
            versionName == APPLE_MUSIC_710 -> "Lpm0;" to LibraryComposeMenuState("Lpn0;", "Lwce;", "Lm94;")
            versionName == APPLE_MUSIC_710_BETA -> "Lmm0;" to LibraryComposeMenuState("Lmn0;", "Lsce;", "Ly84;")
            uses701LibraryBindings(versionName) -> "LBa/T;" to LibraryComposeMenuState(
                "LBa/C;", "Lz0/t0;", if (uses702ComposeComposer(versionName)) "Lz0/n;" else "Lz0/m;",
            )
            else -> "LAa/U;" to LibraryComposeMenuState("LAa/C;", "Lz0/p0;", "Lz0/m;")
        }
        listOf(
            "Lcom/apple/android/music/library3/LibraryComposeContentFragment;",
            "Lcom/apple/android/music/library2/LibraryRecyclerContentFragment;",
            "Lcom/apple/android/music/library/fragments/LibraryRecentlyAddedFragment;",
        ).forEach { definingClass ->
            LibraryPrepareMenu(definingClass).method.addInstruction(
                0,
                "invoke-static/range {p0 .. p1}, Lapp/voidhack/extension/applemusic/library/LibraryMenu;->addMenu(Ljava/lang/Object;Landroid/view/Menu;)V",
            )
        }
        LibraryComposeMenu(menu).method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, Lapp/voidhack/extension/applemusic/library/LibraryMenu;->withTools(Ljava/util/List;Landroid/content/Context;)Ljava/util/List;
                move-result-object p1
            """,
        )
        state.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p2}, Lapp/voidhack/extension/applemusic/library/LibraryMenu;->withMenuState(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )
        enableSettingsEntry("libraryTools")
    }
}
