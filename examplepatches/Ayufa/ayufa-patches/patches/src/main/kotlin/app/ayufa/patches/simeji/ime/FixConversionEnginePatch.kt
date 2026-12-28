package app.ayufa.patches.simeji.ime

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.ayufa.patches.simeji.shared.Constants.COMPATIBILITY_SIMEJI
import app.ayufa.patches.simeji.shared.IME_SIGNATURE_BYPASS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Initializes the native Baidu IME engine via
 * `BaiduImeEngineJni.JpImeShellInitialize(Context, String, String, boolean, String)`.
 * Verified against Simeji 24.0.1.
 */
internal object BaiduImeEngineInitFingerprint : Fingerprint(
    definingClass = "Ljp/baidu/ime/engine/BaiduImeEngine;",
    name = "initEngine",
    returnType = "V",
    parameters = listOf("Z")
)

@Suppress("unused")
val fixConversionEnginePatch = bytecodePatch(
    name = "変換エンジンの署名検証を回避",
    description = "Simeji 22.6 以降のネイティブ変換エンジン（libbaiduime.so）が" +
        "再署名ビルドで初期化を拒否し変換候補が出なくなる問題を回避します。" +
        "Simeji 24.0.1 をパッチして使う場合はこのパッチを有効にしてください。",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMEJI)

    extendWith("extensions/simeji.mpe")

    execute {
        val method = BaiduImeEngineInitFingerprint.method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("initEngine has no implementation")

        val callIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Ljp/baidu/ime/engine/BaiduImeEngineJni;" &&
                        ref.name == "JpImeShellInitialize"
                } == true
        }
        if (callIndex < 0) {
            throw PatchException("No JpImeShellInitialize call found in $method")
        }

        val invoke = instructions[callIndex] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected JpImeShellInitialize instruction format")
        val ctxReg = "v${invoke.registerC}"

        method.addInstructions(
            callIndex,
            """
                invoke-static { $ctxReg }, $IME_SIGNATURE_BYPASS_CLASS->wrapContext(Landroid/content/Context;)Landroid/content/Context;
                move-result-object $ctxReg
            """
        )
    }
}
