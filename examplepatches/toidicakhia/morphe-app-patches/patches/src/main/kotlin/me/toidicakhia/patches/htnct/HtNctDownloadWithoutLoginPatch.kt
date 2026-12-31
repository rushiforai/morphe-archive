package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY

private const val STATUS_DOWNLOAD_TYPE = "Lht/nct/data/contants/AppConstants${'$'}StatusDownload;"
private const val DOWNLOAD_FOR_LOGIN = "DOWNLOAD_FOR_LOGIN"
private const val DOWNLOAD_QUALITY_CHOOSER_CALL =
    "invoke-virtual {v0, v1, v2}, Lye4;->h(Lht/nct/data/models/song/SongObject;Lxsd;)V"
private const val URL_UTIL_TYPE = "Landroid/webkit/URLUtil;"
private const val GUESS_FILE_NAME = "guessFileName"
private const val NBD_TITLE_METHOD = "Q0"
private const val NBD_ARTIST_METHOD = "d0"
private const val NBD_QUALITY_METHOD = "k0"
private const val NBD_KEY_METHOD = "v0"
private const val NBD_TYPE = "Lxsd;"
private const val DOWNLOAD_FILE_NAMES_TYPE =
    "Lme/toidicakhia/extension/htnct/NctDownloadFileNames;"

/**
 * Download entry point (ye4.e) shows the login sheet when a song is gated by
 * DOWNLOAD_FOR_LOGIN and no account is signed in. Falling through to the
 * quality chooser in that branch gives signed-out users the same quality list
 * signed-in users see; VIP and copyright statuses keep their existing dialogs.
 *
 * Once the download request is built, its filename comes from URLUtil's random
 * URL-based name. Replacing that name with the song title (kept extension and
 * sanitized by NctDownloadFileNames) makes saved files human-readable.
 */
@Suppress("unused")
val htNctDownloadWithoutLoginPatch = patch(
    name = "Download without login",
    description = "Opens the download quality chooser for login-gated songs while signed out instead of showing the login sheet. Save downloaded files as song title - author - quality [track ID] instead of a random URL/ID filename.",
    default = true,
) {
    compatibleWith(HTNCT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val method = HtNctDownloadEntryFingerprint.matchSingle().method
        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("Download entry method has no implementation.")

        val statusFieldIndex = instructions.indexOfFirst { instruction ->
            if (instruction.opcode != Opcode.SGET_OBJECT) return@indexOfFirst false
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            field?.definingClass == STATUS_DOWNLOAD_TYPE && field.name == DOWNLOAD_FOR_LOGIN
        }
        if (statusFieldIndex < 0) {
            throw PatchException("Download entry method does not check $DOWNLOAD_FOR_LOGIN.")
        }

        val loginBranchIndex = (statusFieldIndex until instructions.size).firstOrNull { index ->
            instructions[index].opcode == Opcode.IF_NE
        } ?: throw PatchException("DOWNLOAD_FOR_LOGIN check has no branch.")

        val loginCheck = instructions.getOrNull(loginBranchIndex + 1)
            ?: throw PatchException("DOWNLOAD_FOR_LOGIN branch has no body.")
        val loginCheckRef = (loginCheck as? ReferenceInstruction)?.reference as? MethodReference
        if (loginCheck.opcode != Opcode.INVOKE_STATIC ||
            loginCheckRef?.definingClass != "Li0k;" ||
            loginCheckRef.name != "p"
        ) {
            throw PatchException("Unexpected DOWNLOAD_FOR_LOGIN branch body.")
        }

        // Signed-out DOWNLOAD_FOR_LOGIN now opens the quality chooser instead
        // of the login sheet; the VIP and copyright branches above stay intact.
        method.addInstructions(
            loginBranchIndex + 1,
            """
                $DOWNLOAD_QUALITY_CHOOSER_CALL
                return-void
            """.trimIndent(),
        )

        val filenameMethod = HtNctDownloadFilenameFingerprint.matchSingle().method
        val filenameInstructions = filenameMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Download filename method has no implementation.")
        val guessIndex = filenameInstructions.indexOfFirst { instruction ->
            if (instruction.opcode != Opcode.INVOKE_STATIC) return@indexOfFirst false
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == URL_UTIL_TYPE && ref.name == GUESS_FILE_NAME
        }
        if (guessIndex < 0) {
            throw PatchException("Download filename method does not call URLUtil.guessFileName.")
        }
        val guessResult = filenameInstructions.getOrNull(guessIndex + 1)
            ?: throw PatchException("guessFileName call has no result.")
        if (guessResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected guessFileName result.")
        }

        // p2 is the xsd download model. Keep the guessed filename in v9 while
        // reading Q0() (title), d0() (artist), k0() (download quality) and v0()
        // (track key). Register v0 is overwritten right after this block.
        filenameMethod.addInstructions(
            guessIndex + 2,
            """
                move-object v9, p1
                invoke-virtual {p2}, $NBD_TYPE->$NBD_TITLE_METHOD()Ljava/lang/String;
                move-result-object p1
                invoke-virtual {p2}, $NBD_TYPE->$NBD_ARTIST_METHOD()Ljava/lang/String;
                move-result-object v10
                invoke-virtual {p2}, $NBD_TYPE->$NBD_QUALITY_METHOD()Ljava/lang/String;
                move-result-object v11
                invoke-virtual {p2}, $NBD_TYPE->$NBD_KEY_METHOD()Ljava/lang/String;
                move-result-object v0
                invoke-static {v9, p1, v10, v11, v0}, $DOWNLOAD_FILE_NAMES_TYPE->forSong(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
