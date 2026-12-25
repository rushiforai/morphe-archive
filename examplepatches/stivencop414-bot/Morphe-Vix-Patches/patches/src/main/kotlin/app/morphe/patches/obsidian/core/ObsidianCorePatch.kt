package app.morphe.patches.obsidian.core

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Replaces the return instruction at [retIdx] with `nop` and appends [smali] + [returnSmali]
 * right after it, so any branch label targeting the original return instruction lands on `nop`
 * and executes [smali] instead of jumping over the injected hook.
 */
private fun MutableMethod.injectBeforeReturn(
    retIdx: Int,
    returnSmali: String,
    smali: String,
    withLabels: Boolean = false,
) {
    replaceInstruction(retIdx, "nop")
    val payload = "$smali\n$returnSmali"
    if (withLabels) {
        addInstructionsWithLabels(retIdx + 1, payload)
    } else {
        addInstructions(retIdx + 1, payload)
    }
}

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
        // 0. Fail fast if user passed an incomplete Play Store split base APK (prevents INSTALL_FAILED_MISSING_SPLIT).
        rejectIncompleteSplitBaseApk()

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
        // Obsidian 1.15.1 exposes Bridge.getWebView(); R8 in 1.16.2 inlines it to an instance WebView field.
        val getWebViewMethod = bridgeClass.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Landroid/webkit/WebView;" &&
                it.parameterTypes.isEmpty()
        }
        val webViewField = if (getWebViewMethod == null) {
            bridgeClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.type == "Landroid/webkit/WebView;"
            } ?: throw PatchException("Could not resolve WebView getter or field on ${bridgeClass.type}")
        } else {
            null
        }
        val loadWebViewSmali = if (getWebViewMethod != null) {
            """
                invoke-virtual { v0 }, ${bridgeClass.type}->${getWebViewMethod.name}()Landroid/webkit/WebView;
                move-result-object v1
            """.trimIndent()
        } else {
            "iget-object v1, v0, ${webViewField!!.definingClass}->${webViewField.name}:${webViewField.type}"
        }

        val retIdx = onCreate.indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
        onCreate.injectBeforeReturn(
            retIdx,
            "return-void",
            """
                iget-object v0, p0, ${bridgeField.definingClass}->${bridgeField.name}:${bridgeField.type}
                const/4 v1, 0x0
                if-eqz v0, :patchlab_no_wv
                $loadWebViewSmali
                :patchlab_no_wv
                invoke-static { p0, v1 }, $PATCHLAB_OBSIDIAN_RUNTIME->onMainActivityCreate(Landroid/app/Activity;Landroid/webkit/WebView;)V
            """.trimIndent(),
            withLabels = true,
        )

        // 3. Hook BridgeWebViewClient subclass shouldInterceptRequest safely (immune to R8 repackaging & register reuse):
        //    - Post-hook before every original return-object (formats vN vs pN correctly and preserves branch labels)
        //    - Pre-hook at index 0 (p1=WebView, p2=WebResourceRequest guaranteed valid by ART verifier)
        val intercept = MainActivityInterceptRequestFingerprint.method
        val impl = intercept.implementation
            ?: throw PatchException("shouldInterceptRequest has no implementation")
        val paramRegs = intercept.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
            (if (AccessFlags.STATIC.isSet(intercept.accessFlags)) 0 else 1)
        val localCount = impl.registerCount - paramRegs
        val returnIndices = intercept.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }
            .sortedDescending()
        if (returnIndices.isEmpty()) {
            throw PatchException("No return-object found in shouldInterceptRequest")
        }
        for (retIdxIntercept in returnIndices) {
            val retReg = (intercept.instructions[retIdxIntercept] as OneRegisterInstruction).registerA
            val retRegName = if (retReg >= localCount) "p${retReg - localCount}" else "v$retReg"
            intercept.injectBeforeReturn(
                retIdxIntercept,
                "return-object $retRegName",
                """
                    invoke-static { $retRegName }, $PATCHLAB_OBSIDIAN_RUNTIME->onPostIntercept(Landroid/webkit/WebResourceResponse;)Landroid/webkit/WebResourceResponse;
                    move-result-object $retRegName
                """.trimIndent(),
            )
        }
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
            injectBeforeReturn(r, "return-void", "invoke-static { p0 }, $PATCHLAB_OBSIDIAN_RUNTIME->onActivityResume(Landroid/app/Activity;)V")
        }
        bridgeActivityMutable.methods.firstOrNull { it.name == "onPause" && it.parameterTypes.isEmpty() }?.apply {
            val r = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
            injectBeforeReturn(r, "return-void", "invoke-static { p0 }, $PATCHLAB_OBSIDIAN_RUNTIME->onActivityPause(Landroid/app/Activity;)V")
        }
        bridgeActivityMutable.methods.firstOrNull {
            it.name == "onNewIntent" && it.parameterTypes == listOf("Landroid/content/Intent;")
        }?.apply {
            val r = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
            injectBeforeReturn(r, "return-void", "invoke-static { p0, p1 }, $PATCHLAB_OBSIDIAN_RUNTIME->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V")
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
