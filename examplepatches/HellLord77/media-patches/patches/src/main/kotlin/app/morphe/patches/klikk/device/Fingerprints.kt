package app.morphe.patches.klikk.device

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patches.klikk.shared.morphe.com.angel.klikk.ui.activity.NewDetailsAndDownloadActivity
import app.morphe.patches.shared.Type
import com.android.tools.smali.dexlib2.Opcode

object DeviceCheckFieldAccessFingerprint :
    Fingerprint(
        filters =
            listOf(
                fieldAccess(
                    definingClass = NewDetailsAndDownloadActivity.toString(),
                    name = "DeviceCheck",
                    type = Type.boolean,
                    opcode = Opcode.IGET_BOOLEAN,
                ),
            ),
    )
