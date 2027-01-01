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
    "invoke-virtual {v0, v1, v2, v3}, Lyf4;->h(Lht/nct/data/models/song/SongObject;Liwd;Z)V"
private const val URL_UTIL_TYPE = "Landroid/webkit/URLUtil;"
private const val GUESS_FILE_NAME = "guessFileName"
private const val NBD_TITLE_METHOD = "R0"
private const val NBD_ARTIST_METHOD = "e0"
private const val NBD_QUALITY_METHOD = "l0"
private const val NBD_KEY_METHOD = "w0"
private const val NBD_TYPE = "Liwd;"
private const val DOWNLOAD_FILE_NAMES_TYPE =
    "Lme/toidicakhia/extension/htnct/NctDownloadFileNames;"

/**
 * Download entry point (yf4.e) shows the login sheet when a song is gated by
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
            loginCheckRef?.definingClass != "Lhm2;" ||
            loginCheckRef.name != "w"
        ) {
            throw PatchException("Unexpected DOWNLOAD_FOR_LOGIN branch body.")
        }

        // Signed-out DOWNLOAD_FOR_LOGIN now opens the quality chooser instead
        // of the login sheet; the VIP and copyright branches above stay intact.
        // The boolean chooser parameter stays false, matching the normal
        // signed-in entry path.
        method.addInstructions(
            loginBranchIndex + 1,
            """
                const/4 v3, 0x0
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

        // p1 is the Liwd download model; v6 holds the guessed filename. Keep
        // the guessed filename in v9 while reading R0() (title), e0() (artist),
        // l0() (download quality) and w0() (track key). Registers v2, v9 and
        // v11-v14 are dead at this point and reassigned before their next use.
        filenameMethod.addInstructions(
            guessIndex + 2,
            """
                move-object v9, v6
                move-object/from16 v2, p1
                invoke-virtual {v2}, $NBD_TYPE->$NBD_TITLE_METHOD()Ljava/lang/String;
                move-result-object v11
                invoke-virtual {v2}, $NBD_TYPE->$NBD_ARTIST_METHOD()Ljava/lang/String;
                move-result-object v12
                invoke-virtual {v2}, $NBD_TYPE->$NBD_QUALITY_METHOD()Ljava/lang/String;
                move-result-object v13
                invoke-virtual {v2}, $NBD_TYPE->$NBD_KEY_METHOD()Ljava/lang/String;
                move-result-object v14
                invoke-static {v9, v11, v12, v13, v14}, $DOWNLOAD_FILE_NAMES_TYPE->forSong(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v6
            """.trimIndent(),
        )
    }
}
