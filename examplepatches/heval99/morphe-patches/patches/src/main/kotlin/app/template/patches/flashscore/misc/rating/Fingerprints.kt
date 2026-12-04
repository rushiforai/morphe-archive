package app.template.patches.flashscore.misc.rating

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// The app settings store's boolean getter (R8-renamed, lhk.a(ehk) in 26.10.2, tlm.a(nlm) in 26.12.1).
// It takes the settings-key enum and is the only method that logs " using getBool!" (the read error
// path: "Can't read " + key + " using getBool!"). Every read of CAN_SHOW_RATING_BANNER and
// CAN_SHOW_INAPP_RATING goes through it. In 26.12.1 the old single method was split: the
// "Undefined default value for " lookup moved into a static (key)Z helper that this method calls,
// so only the log piece anchors the real getter. The piece sits in `custom` (CONTAINS), as patcher
// 2.0 compares raw `strings` with the whole constant.
internal object SettingsGetBoolFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    custom = { method, _ ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation?.instructions?.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(" using getBool!") == true
        } == true
    },
)
