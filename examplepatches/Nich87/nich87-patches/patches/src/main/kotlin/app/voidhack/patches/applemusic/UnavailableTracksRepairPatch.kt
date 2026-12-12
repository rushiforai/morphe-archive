package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val unavailableTracksResources = resourcePatch {
    execute {
        listOf("values", "values-ja").forEach { directory ->
            checkNotNull(LibrarySettingsCreated::class.java.getResourceAsStream(
                "/applemusic/unavailable/$directory/voidhack_unavailable_repair.xml",
            )).use { input ->
                document(input).use { translations ->
                    document("res/$directory/strings.xml").use { destination ->
                        val entries = translations.getElementsByTagName("string")
                        for (index in 0 until entries.length) {
                            destination.documentElement.appendChild(destination.importNode(entries.item(index), true))
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val unavailableTracksRepairPatch = bytecodePatch(
    name = "Repair unavailable library tracks",
    description = "Detects unavailable tracks in the library and playlists, compares playable album replacements using Apple Music equivalents, ISRC and catalog search, and repairs selected tracks while preserving playlist positions.",
) {
    dependsOn(unavailableTracksResources, appleMusicLibraryBindings)
    compatibleWith(appleMusicCompatibility)

    execute {
        LibrarySettingsCreated.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, Lapp/voidhack/extension/applemusic/library/UnavailableRepairSettings;->attach(Ljava/lang/Object;)V",
        )
        LibrarySettingsItems.method.apply {
            checkNotNull(implementation).instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .also { check(it.isNotEmpty()) { "No settings preference list return found" } }
                .reversed().forEach { (index, instruction) ->
                    val register = (instruction as OneRegisterInstruction).registerA
                    addInstructions(
                        index,
                        """
                            invoke-static/range {v$register .. v$register}, Lapp/voidhack/extension/applemusic/library/UnavailableRepairSettings;->withRepair(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$register
                        """,
                    )
                }
        }
    }
}
