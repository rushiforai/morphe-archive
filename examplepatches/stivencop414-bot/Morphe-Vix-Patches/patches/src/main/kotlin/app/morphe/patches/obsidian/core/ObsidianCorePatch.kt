package app.morphe.patches.obsidian.core

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val obsidianCorePatch = patch(
    name = "PatchLab Obsidian core",
    description = "Core runtime, native Android Keystore/HTTPS/MCP/Backup DEX extension, WebView asset bridge, and Activity lifecycle hooks required by PatchLab Obsidian Advanced patches.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    extendWith(::obsidianExtensionDex)

    execute {
        // 1. Copy PatchLab WebView CSS/JS runtime into APK assets/patchlab/
        copyObsidianWebAsset("patchlab.css")
        copyObsidianWebAsset("patchlab-preboot.js")
        copyObsidianWebAsset("patchlab-runtime.js")
        injectPatchLabIntoIndexHtml()
        enableObsidianFeature("obsidian_core")

        // 2. Hook MainActivity.onCreate(Bundle) to attach PatchLabNative bridge & lifecycle init.
        //    Resolve obfuscated Capacitor Bridge field & WebView getter structurally (no hardcoded obfuscated names).
        val mainActClass = MainActivityOnCreateFingerprint.classDef
        val onCreate = MainActivityOnCreateFingerprint.method
        val bridgeField = onCreate.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                insn.getReference<FieldReference>()?.takeIf { it.type.startsWith("Lcom/getcapacitor/") }
            } else {
                null
            }
        } ?: throw PatchException("Could not resolve Capacitor Bridge field in MainActivity.onCreate")

        val bridgeClass = classDefBy(bridgeField.type)
        val getWebViewMethod = bridgeClass.methods.firstOrNull {
            it.returnType == "Landroid/webkit/WebView;" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Could not resolve WebView getter on ${bridgeClass.type}")

        val retIdx = onCreate.indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
        onCreate.addInstructionsWithLabels(
            retIdx,
            """
                iget-object v0, p0, ${bridgeField.definingClass}->${bridgeField.name}:${bridgeField.type}
                const/4 v1, 0x0
                if-eqz v0, :patchlab_no_wv
                invoke-virtual { v0 }, ${bridgeClass.type}->${getWebViewMethod.name}()Landroid/webkit/WebView;
                move-result-object v1
                :patchlab_no_wv
                invoke-static { p0, v1 }, $PATCHLAB_OBSIDIAN_RUNTIME->onMainActivityCreate(Landroid/app/Activity;Landroid/webkit/WebView;)V
            """.trimIndent(),
        )

        // 3. Hook MainActivity$a.shouldInterceptRequest safely (immune to R8 parameter register reuse):
        //    - Pre-hook at index 0 (p1=WebView, p2=WebResourceRequest guaranteed valid by ART verifier)
        //    - Post-hook before return-object (only touches retReg=WebResourceResponse)
        val intercept = MainActivityInterceptRequestFingerprint.method
        val interceptRetIdx = intercept.indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_OBJECT }
        val retReg = (intercept.instructions[interceptRetIdx] as OneRegisterInstruction).registerA
        intercept.addInstructions(
            interceptRetIdx,
            """
                invoke-static { v$retReg }, $PATCHLAB_OBSIDIAN_RUNTIME->onPostIntercept(Landroid/webkit/WebResourceResponse;)Landroid/webkit/WebResourceResponse;
                move-result-object v$retReg
            """.trimIndent(),
        )
        intercept.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1, p2 }, $PATCHLAB_OBSIDIAN_RUNTIME->onPreIntercept(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;
                move-result-object v0
                if-eqz v0, :patchlab_super
                return-object v0
                :patchlab_super
                nop
            """.trimIndent(),
        )

        // 4. Hook BridgeActivity superclass lifecycle methods (resolved via MainActivity.superclass — zero hardcoded obfuscated class name).
        val superClassType = mainActClass.superclass
            ?: throw PatchException("MainActivity has no superclass")
        val bridgeActivityMutable = mutableClassDefBy(superClassType)

        bridgeActivityMutable.methods.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() }?.apply {
            val r = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
            addInstructions(r, "invoke-static { p0 }, $PATCHLAB_OBSIDIAN_RUNTIME->onActivityResume(Landroid/app/Activity;)V")
        }
        bridgeActivityMutable.methods.firstOrNull { it.name == "onPause" && it.parameterTypes.isEmpty() }?.apply {
            val r = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
            addInstructions(r, "invoke-static { p0 }, $PATCHLAB_OBSIDIAN_RUNTIME->onActivityPause(Landroid/app/Activity;)V")
        }
        bridgeActivityMutable.methods.firstOrNull {
            it.name == "onNewIntent" && it.parameterTypes == listOf("Landroid/content/Intent;")
        }?.apply {
            val r = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
            addInstructions(r, "invoke-static { p0, p1 }, $PATCHLAB_OBSIDIAN_RUNTIME->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V")
        }
        bridgeActivityMutable.methods.firstOrNull {
            it.name == "onActivityResult" && it.parameterTypes == listOf("I", "I", "Landroid/content/Intent;")
        }?.apply {
            addInstructions(0, "invoke-static { p0, p1, p2, p3 }, $PATCHLAB_OBSIDIAN_RUNTIME->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V")
        }
        bridgeActivityMutable.methods.firstOrNull { it.name == "onDestroy" && it.parameterTypes.isEmpty() }?.apply {
            addInstructions(0, "invoke-static { p0 }, $PATCHLAB_OBSIDIAN_RUNTIME->onActivityDestroy(Landroid/app/Activity;)V")
        }
    }
}
