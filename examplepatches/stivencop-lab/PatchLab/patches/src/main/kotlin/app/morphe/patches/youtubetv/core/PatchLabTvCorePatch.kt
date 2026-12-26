package app.morphe.patches.youtubetv.core

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtubetv.misc.suppressTvGmsSecurityExceptionPatch
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal object ShellInitFromNativeTabContentsFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/shell/Shell;",
    name = "initFromNativeTabContents",
    returnType = "V",
    parameters = listOf("Lcobalt/org/chromium/content_public/browser/WebContents;"),
)

internal object WebContentsObserverPrimaryDocFingerprint : Fingerprint(
    definingClass = "Lcobalt/org/chromium/content/browser/webcontents/WebContentsObserverProxy;",
    name = "primaryMainDocumentElementAvailable",
    returnType = "V",
    parameters = emptyList(),
)

internal object WebContentsObserverDidFinishNavFingerprint : Fingerprint(
    definingClass = "Lcobalt/org/chromium/content/browser/webcontents/WebContentsObserverProxy;",
    name = "didFinishNavigationInPrimaryMainFrame",
    returnType = "V",
)

internal object WebContentsObserverDocLoadedFingerprint : Fingerprint(
    definingClass = "Lcobalt/org/chromium/content/browser/webcontents/WebContentsObserverProxy;",
    name = "documentLoadedInPrimaryMainFrame",
    returnType = "V",
    parameters = listOf(
        "Lcobalt/org/chromium/content_public/browser/Page;",
        "I",
        "I",
        "I",
    ),
)

internal object WebContentsObserverDidFinishLoadFingerprint : Fingerprint(
    definingClass = "Lcobalt/org/chromium/content/browser/webcontents/WebContentsObserverProxy;",
    name = "didFinishLoadInPrimaryMainFrame",
    returnType = "V",
    parameters = listOf(
        "Lcobalt/org/chromium/content_public/browser/Page;",
        "I",
        "I",
        "Lcobalt/org/chromium/url/GURL;",
        "Z",
        "I",
    ),
)

internal object CobaltActivityOnKeyDownFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/coat/CobaltActivity;",
    name = "onKeyDown",
    returnType = "Z",
    parameters = listOf("I", "Landroid/view/KeyEvent;"),
)

@Suppress("unused")
val patchLabTvCorePatch = patch(
    name = "PatchLab TV core & settings",
    description = "[Experimental] Core runtime (v3), native Android TV D-Pad settings menu (press MENU, SETTINGS, " +
        "INFO, Blue key, or long-press BACK), crash-guarded Chrobalt WebContents JS bridge (window.PatchLabTV), " +
        "automatic low-RAM tuning, and debounced navigation lifecycle hooks required by PatchLab YouTube for Android TV patches.",
    default = true,
) {
    category("Settings")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(suppressTvGmsSecurityExceptionPatch)
    extendWith(::youTubeTvExtensionDex)

    execute {
        // 1. Attach PatchLabTV JS bridge right after JavascriptInjectorImpl is obtained in Shell.initFromNativeTabContents.
        ShellInitFromNativeTabContentsFingerprint.method.apply {
            val insns = instructions.toList()
            val checkCastIdx = indexOfFirstInstructionOrThrow {
                opcode == Opcode.CHECK_CAST &&
                    getReference<TypeReference>()?.type == "Lcobalt/org/chromium/content/browser/JavascriptInjectorImpl;"
            }
            val jsInjectorReg = (insns[checkCastIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unexpected CHECK_CAST format for JavascriptInjectorImpl")

            val volPutIdx = (checkCastIdx + 1 until insns.size).firstOrNull { idx ->
                val ref = insns[idx].getReference<FieldReference>()
                insns[idx].opcode == Opcode.IPUT_OBJECT &&
                    ref?.definingClass == "Ldev/cobalt/coat/VolumeStateReceiver;" &&
                    ref.name == "mWebContents" &&
                    insns[idx] is TwoRegisterInstruction
            }

            val insertIdx: Int
            val wcReg: Int
            if (volPutIdx != null) {
                wcReg = (insns[volPutIdx] as TwoRegisterInstruction).registerA
                insertIdx = volPutIdx + 1
            } else {
                val wcCallIdx = (checkCastIdx - 1 downTo 0).firstOrNull { idx ->
                    val ref = insns[idx].getReference<MethodReference>()
                    ref?.definingClass == "Lcobalt/org/chromium/content_public/browser/WebContents;" &&
                        insns[idx] is FiveRegisterInstruction
                } ?: throw PatchException("Could not find WebContents lookup in Shell.initFromNativeTabContents")
                wcReg = (insns[wcCallIdx] as FiveRegisterInstruction).registerC
                insertIdx = checkCastIdx + 1
            }

            val actGetIdx = (checkCastIdx - 1 downTo 0).firstOrNull { idx ->
                val ref = insns[idx].getReference<FieldReference>()
                ref?.definingClass == "Ldev/cobalt/coat/CobaltActivity;" &&
                    ref.name == "mJavaScriptAndroidObjectList" &&
                    insns[idx] is TwoRegisterInstruction
            } ?: throw PatchException("Could not locate CobaltActivity register in Shell.initFromNativeTabContents")
            val actReg = (insns[actGetIdx] as TwoRegisterInstruction).registerB

            val maxReg = maxOf(actReg, wcReg, jsInjectorReg)
            if (maxReg >= 16) {
                throw PatchException("Registers ($actReg, $wcReg, $jsInjectorReg) exceed 4-bit invoke limit")
            }

            addInstructions(
                insertIdx,
                """
                    invoke-static { v$actReg, v$wcReg, v$jsInjectorReg }, $TV_RUNTIME_DESCRIPTOR->onWebContentsReady(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        // 2. Hook Chrobalt WebContentsObserverProxy lifecycle callbacks at method tail (after Cobalt finishes
        // iterating observers) and defer execution onto the main Handler with debouncing.
        val lifecycleHooks = listOf(
            WebContentsObserverPrimaryDocFingerprint to "primaryDocAvailable",
            WebContentsObserverDidFinishNavFingerprint to "didFinishNav",
            WebContentsObserverDocLoadedFingerprint to "docLoaded",
            WebContentsObserverDidFinishLoadFingerprint to "didFinishLoad",
        )
        for ((fp, label) in lifecycleHooks) {
            fp.methodOrNull?.apply {
                val insns = instructions.toList()
                val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                if (retIdx < 0) return@apply
                requireLocalRegisters(1)
                addInstructions(
                    retIdx,
                    """
                        const-string v0, "$label"
                        invoke-static { v0 }, $TV_RUNTIME_DESCRIPTOR->onPageLifecycleEvent(Ljava/lang/String;)V
                    """.trimIndent(),
                )
            }
        }

        // 3. Hook CobaltActivity.onKeyDown to open the native D-Pad PatchLab TV Settings Dialog.
        CobaltActivityOnKeyDownFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1, p2 }, $TV_RUNTIME_DESCRIPTOR->handleKeyDown(Landroid/app/Activity;ILandroid/view/KeyEvent;)Z
                    move-result v0
                    if-eqz v0, :patchlab_tv_key_continue
                    const/4 v0, 0x1
                    return v0
                    :patchlab_tv_key_continue
                    nop
                """.trimIndent(),
            )
        }
    }
}
