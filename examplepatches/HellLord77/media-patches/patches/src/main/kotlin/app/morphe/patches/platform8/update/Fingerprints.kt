package app.morphe.patches.platform8.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patches.platform8.shared.morphe.com.digivive.nexgtv.activities.SplashActivity
import app.morphe.patches.shared.Type
import com.android.tools.smali.dexlib2.Opcode

internal object SplashActivityVersionFlagFieldAccessFingerprint :
    Fingerprint(
        filters =
            listOf(
                fieldAccess(
                    definingClass = SplashActivity.toString(),
                    name = "versionFlag",
                    type = Type.BOOLEAN,
                    opcode = Opcode.IGET_BOOLEAN,
                ),
            ),
    )
