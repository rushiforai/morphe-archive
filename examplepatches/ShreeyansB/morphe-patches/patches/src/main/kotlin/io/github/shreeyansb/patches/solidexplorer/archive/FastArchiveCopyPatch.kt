package io.github.shreeyansb.patches.solidexplorer.archive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.COMPATIBILITY_SOLID_EXPLORER
import io.github.shreeyansb.patches.solidexplorer.shared.Constants.EXTENSION_PATH
import io.github.shreeyansb.patches.solidexplorer.shared.SettingSwitch
import io.github.shreeyansb.patches.solidexplorer.shared.addSettings

@Suppress("unused")
val fastArchiveCopyPatch = patch(
    name = "Fast archive copy",
    description = "Copies files out of an archive with a single extraction, instead of extracting " +
        "the archive again for every file, which can take hours for 7z and RAR archives. " +
        "Adds a setting to turn this off."
) {
    compatibleWith(COMPATIBILITY_SOLID_EXPLORER)

    extendWith(EXTENSION_PATH)

    execute {
        addSettings(
            SettingSwitch(
                key = "morphe_fast_archive_copy",
                title = "Fast copy from archives",
                summary = "Copy files out of archives with a single extraction. " +
                    "Much faster for 7z and RAR archives",
                defaultValue = true,
                category = "other_preferences"
            )
        )

        // Replace copying files out of an archive with an extract job of the files.
        EnqueueJobFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p5 }, $ARCHIVE_EXTENSION_CLASS->redirectArchiveCopy(Lkotlin/reflect/KClass;Ljava/util/Collection;$FILE_SYSTEM_CLASS$SE_FILE_CLASS$FILE_SYSTEM_CLASS)$OPERATION_JOB_CLASS
                move-result-object t0
                if-eqz t0, :copy
                return-object t0
                :copy
                nop
            """
        )

        // Extract only the copied files.
        ExtractArchiveStateConstructorFingerprint.method.apply {
            val fileMapRegister = "p" + (1 + parameterTypes.indexOfFirst { it.toString() == ARCHIVE_FILE_MAP_CLASS })

            addInstructions(
                0,
                """
                    move-object/from16 t0, p1
                    move-object/from16 t1, $fileMapRegister
                    invoke-static { t0, t1 }, $ARCHIVE_EXTENSION_CLASS->filterFileMap(Ljava/lang/Object;$ARCHIVE_FILE_MAP_CLASS)$ARCHIVE_FILE_MAP_CLASS
                    move-result-object t1
                    move-object/from16 $fileMapRegister, t1
                """
            )
        }
    }
}
