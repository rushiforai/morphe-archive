package semicoloncolonel.mobilestream.patches.fandango.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.fandango.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Fandango at Home counts the episodes played back to back in the player's
// PlayerData (bingeCount). The BingeWatchHandler (ui/player/handlers/j on
// 10.24) shows the next-episode countdown while the count is below 3, and the
// BingeWatchFinalPrompt panel, which asks whether you are still watching,
// once it reaches 3. Playing the next episode adds one to the count.
//
// The count's getter is made to return 0, so the handler always takes the
// countdown branch and plays the next episode. The setter still runs, and the
// count still resets as before. PlayerData and its getter are renamed by R8.
// The handler logs "timeLeft=…s, count=" with the getter's value, and that
// log line is the only place in the method that reads an int through a
// getter, so the getter is the first one it calls. PlayerData's toString,
// which labels the field ", bingeCount=", confirms the class.

private const val BINGE_COUNT_LABEL = ", bingeCount="

internal object BingeWatchLogFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("onPlayerPositionUpdate: timeLeft=", "s, count="),
)

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Still watching (experimental)",
    description = "Keeps playing the next episode instead of asking whether you are still watching. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val getter = BingeWatchLogFingerprint.method.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .firstOrNull { it.returnType == "I" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("bingeCount getter not found")

        val playerData = classDefByOrNull(getter.definingClass)
            ?: throw PatchException("PlayerData class not found")
        val labelled = playerData.methods.any { method ->
            method.name == "toString" && method.implementation?.instructions?.any {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == BINGE_COUNT_LABEL
            } == true
        }
        if (!labelled) throw PatchException("${getter.definingClass} is not PlayerData")

        mutableClassDefBy(playerData.type).methods
            .first { it.name == getter.name && it.returnType == "I" && it.parameterTypes.isEmpty() }
            .returnEarly("const/4 v0, 0x0\nreturn v0")
    }
}
