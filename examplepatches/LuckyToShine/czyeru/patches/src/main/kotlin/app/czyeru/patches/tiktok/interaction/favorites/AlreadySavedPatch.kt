package app.czyeru.patches.tiktok.interaction.favorites

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.favorites.CollectRequestFingerprint
import app.czyeru.patches.tiktok.misc.playlists.ChooseCollectionBindViewHolderFingerprint
import app.czyeru.patches.tiktok.misc.playlists.favoritesLibraryPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION = "Lapp/czyeru/extension/tiktok/favorites/AlreadySaved;"
private const val FUNCTION2 = "Lkotlin/jvm/functions/Function2;"

/** Runs after the server has answered any collection request (`X.1RCg.accept`). */
private object CollectionManagedFingerprint : Fingerprint(
    name = "accept",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("VideoCollectionModel@1b33.operator\$1\$manageCollection\$2"),
)

private object ChooseCollectionSheetFingerprint : Fingerprint(
    definingClass = "/ChooseCollectionSheetFragment;",
    name = "onViewCreated",
    returnType = "V",
)

@Suppress("unused")
val alreadySavedPatch = bytecodePatch(
    name = "Already saved marks",
    description = "Puts a check mark on collections that already hold the video, in the save sheet and the " +
        "quick-save popup. Uses your last favorites scan. On by default. Turn it off in Erudite settings > " +
        "Collections.",
    default = true,
) {
    dependsOn(favoritesLibraryPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        val show = QuickSaveShowFingerprint.method
        val panel = show.quickFavoritePanelField { classDefByOrNull(it) }
            ?: throw PatchException("Already saved marks: the popup's field was not found.")
        // Nothing is live at a return-void, so v0 is free there.
        show.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.asReversed().forEach { index ->
                show.addInstructionsAtControlFlowLabel(
                    index,
                    "sget-object v0, $panel\ninvoke-static {v0}, $EXTENSION->onPopupShown(Ljava/lang/Object;)V",
                )
            }
        show.addInstruction(0, "invoke-static/range {p0 .. p0}, $EXTENSION->onPopupBuild(Ljava/lang/Object;)V")

        ChooseCollectionSheetFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $EXTENSION->onSheet(Ljava/lang/Object;)V",
        )
        ChooseCollectionBindViewHolderFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p1 .. p1}, $EXTENSION->onSheetRow(Ljava/lang/Object;)V",
        )
        CollectionManagedFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p1}, $EXTENSION->onManaged(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
        CollectRequestFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p5}, $EXTENSION->wrapSuccess(Ljava/lang/Object;Ljava/lang/String;ZLjava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p5
                check-cast p5, $FUNCTION2
            """,
        )

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableAlreadySaved()V",
        )
    }
}
