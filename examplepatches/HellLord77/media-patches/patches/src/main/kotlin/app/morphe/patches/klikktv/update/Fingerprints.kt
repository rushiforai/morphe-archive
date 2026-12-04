package app.morphe.patches.klikktv.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patches.klikktv.shared.morphe.com.angel.klikk.tv.activity.SplashScreen
import app.morphe.patches.shared.Type
import com.android.tools.smali.dexlib2.Opcode

internal object IsUpdateAvailableFieldAccessFingerprint :
    Fingerprint(
        filters =
            listOf(
                fieldAccess(
                    definingClass = SplashScreen.toString(),
                    name = "isUpdateAvailable",
                    type = Type.boolean,
                    opcode = Opcode.IGET_BOOLEAN,
                ),
            ),
    )
