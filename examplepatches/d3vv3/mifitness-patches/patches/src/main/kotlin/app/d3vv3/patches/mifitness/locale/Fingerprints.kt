/*
 * Based on the "Force English locale" patch from ReVanced Patches.
 * https://gitlab.com/ReVanced/revanced-patches
 */

package app.d3vv3.patches.mifitness.locale

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object SyncBluetoothLanguageFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/fitness/devicesettings/DeviceSettingsSyncer;",
    name = "syncBluetoothLanguage",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/xiaomi/fitness/common/utils/LocaleUtil;",
            name = "getCurrentLocale\$default",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)
