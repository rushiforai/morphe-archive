package app.archivetune.patches.relogin

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

private const val PLAYBACK_AUTH_STATE = "Lmoe/rukamori/archivetune/innertube/PlaybackAuthState;"

/**
 * The extension's switch. It returns false until this patch makes it return true, so automatic re-login only
 * happens when the "Automatic re-login" patch is applied.
 */
internal object AutoReloginIsEnabledFingerprint : Fingerprint(
    definingClass = "Lapp/archivetune/microg/extension/AutoRelogin;",
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * core's PlaybackAuthState.normalized(): every account state the app builds or saves passes through it. It reads
 * its own dataSyncId (the main/brand account identity) once, near the start, before normalizing it.
 * Checked against the real 16.1.0 APKs (FOSS and GMS): one `iget-object` of that field in both.
 */
internal object PlaybackAuthStateNormalizedFingerprint : Fingerprint(
    definingClass = PLAYBACK_AUTH_STATE,
    name = "normalized",
    returnType = PLAYBACK_AUTH_STATE,
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            name = "dataSyncId",
            type = "Ljava/lang/String;",
        ),
    ),
)
