package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode


private const val ANHPAN_CALL_RINGTONE_HELPER =
    "Lapp/template/extension/zalo/settings/AnhpanCallRingtoneHelper;"


internal object IncomingCallRingtoneFingerprint : Fingerprint(
    definingClass = "Ljyl;",
    name = "l",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    filters = listOf(
        string("ring: ringerMode "),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Ljyl;", name = "d", type = "Ljava/lang/Object;"),
        methodCall(definingClass = "Landroid/media/AudioManager;", name = "getRingerMode", returnType = "I"),
    ),
)


// shortcut: does not silence the Calls NotificationChannel's own one-shot alert if a ROM plays it alongside MediaPlayer, upgrade by calling setSilent(true) on the incoming-call NotificationCompat.Builder if echo occurs.
@Suppress("unused")
val anhpanCallRingtonePatch = bytecodePatch(
    name = "Custom call ringtone",
    description = "Replaces Zalo's default incoming call ringtone with your system ringtone or the sound chosen in Android Settings > Apps > Zalo > Notifications > Calls (set to None to mute).",
    default = true,
) {
    compatibleWith(zaloCompatibility)
    extendWith("extensions/extension.mpe")

    execute {
        check(IncomingCallRingtoneFingerprint.matchAll(1..1).size == 1)
        val method = IncomingCallRingtoneFingerprint.method
        check(method.implementation?.registerCount == 9) {
            "Expected 9 registers in Ljyl;->l(Ljava/lang/String;)V, found ${method.implementation?.registerCount}"
        }

        method.addInstructions(
            0,
            """
            iget-object v0, p0, Ljyl;->d:Ljava/lang/Object;
            invoke-static {v0, p1}, $ANHPAN_CALL_RINGTONE_HELPER->resolve(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
            """.trimIndent(),
        )
    }
}
