package app.sjshb57.patches.qqmusic.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import util.SmaliExtension

private const val ACCOUNT_CHOICE = "Lcom/xiaomi/music/opensdk/account/AccountChoiceFragment;"
private const val XIAOMI_ACCOUNT = "Lcom/xiaomi/music/account/XiaomiAccount;"
private const val LOGIN_CALLBACK =
    $$"Lcom/xiaomi/music/opensdk/account/MusicAccountManager$LoginCallback;"

private object AccountLoginFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/music/opensdk/account/MusicAccountManagerImpl;",
    name = "loginAccount",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", LOGIN_CALLBACK)
)

private object AccountChangedFingerprint : Fingerprint(
    definingClass = XIAOMI_ACCOUNT,
    name = "onAccountChanged",
    returnType = "V",
    parameters = emptyList()
)

private object MainResumeFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiclite/activity/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList()
)

@Suppress("unused")
val fixXiaomiAccountLoginPatch = patch(
    name = "Fix Xiaomi Account Login",
    description = "Requests system account access when needed. Login remains automatic after authorization.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Account")
    extendWith {
        SmaliExtension.compile("extensions/mi-music/AccountChoiceFragment.smali")
    }

    execute {
        // 无可见账号时，通过系统界面请求授权；其余情况保留原登录流程。
        AccountLoginFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $ACCOUNT_CHOICE->request(Landroid/app/Activity;$LOGIN_CALLBACK)Z
                move-result t0
                if-eqz t0, :original_login
                return-void
                :original_login
            """
        )

        // 账户变化后清除查询限流，重新读取真实账户。
        AccountChangedFingerprint.method.addInstructions(
            0,
            """
                const-wide/16 t0, 0x0
                iput-wide t0, p0, $XIAOMI_ACCOUNT->mLastQueryAccountTime:J
            """
        )

        // 首次进入主界面时发起登录，拒绝后保留手动登录入口。
        val main = MainResumeFingerprint.method
        val returns = main.implementation!!.instructions.indices.filter {
            main.implementation!!.instructions[it].opcode == Opcode.RETURN_VOID
        }
        returns.asReversed().forEach { index ->
            main.replaceInstruction(index, "invoke-static/range { p0 .. p0 }, $ACCOUNT_CHOICE->maybeStart(Landroid/app/Activity;)V")
            main.addInstruction(index + 1, "return-void")
        }
    }
}
