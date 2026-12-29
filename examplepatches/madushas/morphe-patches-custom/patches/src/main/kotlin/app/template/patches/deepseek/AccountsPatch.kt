package app.template.patches.deepseek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val DEEPSEEK_MMKV = "Lcom/tencent/mmkv/MMKV;"
private const val DEEPSEEK_ACCOUNT_HOOKS =
    "Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;"

internal val deepSeekAccountAppStart = Fingerprint(
    definingClass = "Lcom/deepseek/chat/App;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = DEEPSEEK_MMKV,
            parameters = listOf("Lcom/deepseek/chat/App;"),
            returnType = "V",
        ),
    ),
)

internal val deepSeekAccountSessionSave = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        string("key_user_info"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = DEEPSEEK_MMKV,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "Z",
        ),
    ),
)

/**
 * Encrypted local snapshots of DeepSeek's signed-in account (`key_user_info` in the
 * default MMKV store). App start applies a pending add/switch before DeepSeek reads
 * the session; the save call follows every login/token refresh into the encrypted store.
 */
@Suppress("unused")
val deepSeekAccountsPatch = patch(
    name = "Multi-account switching",
    description = "Saves encrypted local snapshots of signed-in DeepSeek accounts in Morphe " +
        "settings so another account can be added by signing in, and saved accounts can be " +
        "switched without logging out of each. Add/switch restarts the app. Saved sessions use " +
        "AndroidKeyStore AES-GCM; chats and local data are left untouched and removing a saved " +
        "account does not delete the server account.",
    default = true,
) {
    category("Accounts")
    compatibleWith(DEEPSEEK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(
            "Lapp/template/extension/phaseai/deepseek/DeepSeekSettingsStatus;",
            "accountSwitcher",
        )

        val appStart = deepSeekAccountAppStart.match()
        val storeReady = appStart.instructionMatches.lastOrNull()
            ?: throw PatchException("DeepSeek MMKV initialization call not found")
        val appRegister = (storeReady.instruction as? FiveRegisterInstruction)?.registerC
            ?: throw PatchException("DeepSeek MMKV initialization context register not found")
        appStart.method.addInstructions(
            storeReady.index + 1,
            "invoke-static {v$appRegister}, $DEEPSEEK_ACCOUNT_HOOKS->onAccountsStart(Landroid/content/Context;)V",
        )

        val save = deepSeekAccountSessionSave.match()
        val saveCall = save.instructionMatches.lastOrNull()
            ?: throw PatchException("DeepSeek session save call not found")
        val sessionRegister = (saveCall.instruction as? FiveRegisterInstruction)?.registerE
            ?: throw PatchException("DeepSeek session save value register not found")
        save.method.addInstructions(
            saveCall.index + 1,
            "invoke-static {v$sessionRegister}, $DEEPSEEK_ACCOUNT_HOOKS->onAccountsSaved(Ljava/lang/String;)V",
        )
        // Idempotent with the Morphe settings patch: guarantees the runtime provider and
        // settings activity exist even when only this patch is selected.
        document("AndroidManifest.xml").use(::applyDeepSeekSettingsManifest)
    }
}
