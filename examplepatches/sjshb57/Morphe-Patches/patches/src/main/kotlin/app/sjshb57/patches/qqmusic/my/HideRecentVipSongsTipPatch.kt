package app.sjshb57.patches.qqmusic.my

import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode

private const val MY_ASSETS_VIEW = "Lcom/tencent/qqmusiclite/ui/MyAssetsView;"
private const val VIEW_FIND_BY_ID = "Landroid/view/View;"

private object RecentVipSongsViewFingerprint : Fingerprint(
    definingClass = MY_ASSETS_VIEW,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = $$"Lcom/tencent/qqmusiclite/R$id;", name = "recent_vip_songs_tips_layout", type = "I", opcode = Opcode.SGET),
        methodCall(
            definingClass = VIEW_FIND_BY_ID,
            name = "findViewById",
            returnType = "Landroid/view/View;",
            parameters = listOf("I")
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(
            definingClass = "Lcom/tencent/qqmusiclite/ui/MyAssetsView;",
            name = "mRecentVipSongsView",
            type = "Landroid/view/View;",
            opcode = Opcode.IPUT_OBJECT
        )
    )
)

private object UpdateRecentVipSongsTipFingerprint : Fingerprint(
    definingClass = MY_ASSETS_VIEW,
    name = "updateRecentVipSongsTip",
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;", "L")
)

@Suppress("unused")
val hideRecentVipSongsTipPatch = patch(
    name = "Hide Recent Songs Promotion",
    description = "Hides the membership promotion based on recently played VIP songs.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("My page")

    execute {
        val target = RecentVipSongsViewFingerprint.matchAll().single()
        val match = target.instructionMatches.last()
        val register = target.method.registerName((target.method.implementation!!.instructions[match.index] as TwoRegisterInstruction).registerA)
        target.method.addInstructions(
            match.index + 1,
            """
                const/16 t0, 0x8
                invoke-virtual { $register, t0 }, Landroid/view/View;->setVisibility(I)V
            """
        )

        UpdateRecentVipSongsTipFingerprint.method.returnEarly()
    }
}
