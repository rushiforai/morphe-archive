package app.keyboardspeed.patches.youtube.downloads

import app.keyboardspeed.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

private const val EXTENSION_CLASS = "Lapp/keyboardspeed/extension/FixDownloadsPatch;"

/**
 * The class of the Morphe extension with the list of the clients whose streams are downloaded.
 */
private const val MORPHE_DOWNLOADS_CLASS = "Lapp/morphe/extension/shared/patches/BaseInAppDownloadsPatch;"
private const val MORPHE_DOWNLOAD_CLIENTS_FIELD = "DOWNLOAD_CLIENTS"

/**
 * A video that is exported, with the video id, title, author, user agent and thumbnail url.
 */
private const val MORPHE_EXPORT_VIDEO_CLASS =
    "Lapp/morphe/extension/shared/patches/ExportVideoDownloader\$Video;"

@Suppress("unused")
val fixDownloadsPatch = bytecodePatch(
    name = "Fix downloads",
    description = "Fixes the 'Download in-app' and 'Export to documents' downloads of Morphe Patches 2.6, which " +
        "can get stuck at 0% for videos longer than about a minute. Not needed with Morphe Patches 2.7 and newer, " +
        "which have the same fix. Apply together with the Morphe YouTube patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    // The Morphe patches can be executed after this patch, so their code is changed in finalize.
    finalize {
        val logger = Logger.getLogger(this::class.java.name)

        // Other Morphe versions can have another list, which must not stop the patching.
        val initializer = mutableClassDefByOrNull(MORPHE_DOWNLOADS_CLASS)?.methods?.firstOrNull { it.name == "<clinit>" }
        val putIndex = initializer?.instructions?.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SPUT_OBJECT &&
                ((instruction as ReferenceInstruction).reference as FieldReference).let {
                    it.name == MORPHE_DOWNLOAD_CLIENTS_FIELD && it.type == "Ljava/util/List;"
                }
        } ?: -1
        if (initializer == null || putIndex < 0) {
            logger.warning("The download clients of the Morphe patches were not found, downloads are not changed")
            return@finalize
        }

        // The clients that work don't send the title, and the exported file would be named after the video id.
        mutableClassDefByOrNull(MORPHE_EXPORT_VIDEO_CLASS)?.methods?.firstOrNull { method ->
            method.name == "<init>" && method.parameterTypes.size >= 3 &&
                method.parameterTypes.take(3).all { it.toString() == "Ljava/lang/String;" }
        }?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p3 }, $EXTENSION_CLASS->getAuthor(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p3
                invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->getTitle(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )

        val register = initializer.getInstruction<OneRegisterInstruction>(putIndex).registerA
        initializer.addInstructions(
            putIndex,
            """
                invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->getDownloadClients(Ljava/util/List;)Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}
