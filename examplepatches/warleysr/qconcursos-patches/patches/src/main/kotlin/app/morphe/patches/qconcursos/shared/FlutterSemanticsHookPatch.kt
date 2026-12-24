/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.qconcursos.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

/**
 * Shared internal patch that hooks QConcursos's Flutter MainActivity, FlutterJNI,
 * and AccessibilityBridge so feature patches can read live screen semantics and attach
 * native overlay controls without extra network requests.
 */
internal val flutterSemanticsHookPatch = bytecodePatch(
    description = "Hooks Flutter MainActivity and AccessibilityBridge for QConcursos patches."
) {
    extendWith("extensions/qconcursos.mpe")

    execute {
        // 1. Resolve AccessibilityBridge class & flutterSemanticsTree HashMap field.
        val bridgeClass = AccessibilityBridgeCreateNodeInfoFingerprint.classDef.type
        val semanticsTreeField =
            AccessibilityBridgeCreateNodeInfoFingerprint.instructionMatches[0].getFieldAccessed()

        // 2. Patch QconcursosBridge.extractSemanticsTree(AccessibilityNodeProvider) -> Map.
        Fingerprint(
            definingClass = BRIDGE_EXTENSION_CLASS,
            name = "extractSemanticsTree",
            parameters = listOf("Landroid/view/accessibility/AccessibilityNodeProvider;"),
            returnType = "Ljava/util/Map;"
        ).method.addInstructions(
            0,
            """
                check-cast p0, $bridgeClass
                iget-object p0, p0, $semanticsTreeField
                return-object p0
            """
        )

        // 3. Patch QconcursosBridge.invokeSetSemanticsEnabled(Object, boolean) to call
        //    FlutterJNI.setSemanticsEnabled(boolean) using only parameter registers p0 and p1.
        Fingerprint(
            definingClass = BRIDGE_EXTENSION_CLASS,
            name = "invokeSetSemanticsEnabled",
            parameters = listOf("Ljava/lang/Object;", "Z"),
            returnType = "V"
        ).method.addInstructions(
            0,
            """
                check-cast p0, $FLUTTER_JNI_CLASS
                invoke-virtual { p0, p1 }, $FLUTTER_JNI_CLASS->setSemanticsEnabled(Z)V
                return-void
            """
        )

        // 4. Keep Flutter semantics enabled AND keep AccessibilityBridge's delegate attached
        //    even when TalkBack is disabled.
        AccessibilityStateChangedFingerprint.method.addInstruction(
            0,
            "const/4 p1, 0x1"
        )

        FlutterJniSetSemanticsEnabledFingerprint.method.addInstruction(
            0,
            "const/4 p1, 0x1"
        )

        FlutterJniUpdateSemanticsFingerprint.method.addInstruction(
            0,
            "invoke-static {}, $BRIDGE_EXTENSION_CLASS->onJniUpdateSemanticsCalled()V"
        )

        val attachMethod = FlutterJniAttachToNativeFingerprint.method
        val attachReturns = attachMethod.implementation!!.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .reversed()
        for (idx in attachReturns) {
            attachMethod.addInstruction(
                idx,
                "invoke-static {}, $BRIDGE_EXTENSION_CLASS->enableRegisteredSemantics()V"
            )
        }
        attachMethod.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $BRIDGE_EXTENSION_CLASS->registerFlutterJni(Ljava/lang/Object;)V"
        )

        // 5. Hook AccessibilityBridge.updateSemantics(...) entry to capture bridge instance,
        //    and hook right AFTER its invocation inside FlutterJNI.updateSemantics(...) so no
        //    internal goto/early-return inside updateSemantics can ever skip our notification.
        val updateBridgeMethod = AccessibilityBridgeUpdateSemanticsFingerprint.method
        updateBridgeMethod.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $BRIDGE_EXTENSION_CLASS->onAccessibilityBridgeBegin(Landroid/view/accessibility/AccessibilityNodeProvider;)V"
        )

        val jniUpdateMethod = FlutterJniUpdateSemanticsFingerprint.method
        val callIdx = jniUpdateMethod.implementation!!.instructions.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                ins is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction &&
                ins.reference.toString().contains(updateBridgeMethod.definingClass)
        }
        if (callIdx >= 0) {
            jniUpdateMethod.addInstruction(
                callIdx + 1,
                "invoke-static {}, $BRIDGE_EXTENSION_CLASS->onAccessibilityBridgeEnd()V"
            )
        } else {
            val jniReturns = jniUpdateMethod.implementation!!.instructions
                .withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .reversed()
            for (idx in jniReturns) {
                jniUpdateMethod.addInstruction(
                    idx,
                    "invoke-static {}, $BRIDGE_EXTENSION_CLASS->onAccessibilityBridgeEnd()V"
                )
            }
        }

        // 6. Hook MainActivity.onCreate and MainActivity.onDestroy at index 0 (p0 is guaranteed to be 'this').
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $BRIDGE_EXTENSION_CLASS->onActivityCreate(Landroid/app/Activity;)V"
        )

        MainActivityOnDestroyFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $BRIDGE_EXTENSION_CLASS->onActivityDestroy(Landroid/app/Activity;)V"
        )
    }
}
