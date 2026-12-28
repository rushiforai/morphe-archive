package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val QUICK_SNAP = "Lme/toidicakhia/extension/locket/camera/LocketQuickSnap;"

/** Reads the capture state for the camera screen; the screen composable is its only caller. */
private object CameraScreenStateFingerprint : Fingerprint(definingClass = "Lqk2;", name = "c",
    parameters = listOf("Lsea;"), returnType = "Lum2;")

@Suppress("unused")
val locketQuickSnapPatch = patch(
    name = "Quick snap",
    description = "The shutter sends the photo at once to all your friends. There is no review screen or animation, only a short uploading or sent message. Toggleable in Locket Extra.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch, locketUploadStagePatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markQuickSnapPatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static/range {p0 .. p0}, $QUICK_SNAP->setHostActivity(Landroid/app/Activity;)V")
        // Remember the stock Send lambda (`Lig` kind 4; the byte is passed on).
        val reactorInit = LocketSendReactorInitFingerprint.matchSingle().method
        val reactorSuper = findObjectSuperInit(reactorInit, "Lig;-><init>")
        reactorInit.addInstruction(
            reactorSuper + 1,
            "invoke-static/range {p0 .. p6}, $QUICK_SNAP->captureSendReactor(Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;" +
                "Ljava/lang/Object;B)V",
        )
        // Remember how the stock screen reports its draft (`Li6` kind 17). The registers are still the
        // parameters at the start; the constructor reuses p1 later.
        LocketDraftReportInitFingerprint.matchSingle().method.addInstruction(0,
            "invoke-static/range {p1 .. p4}, $QUICK_SNAP->captureDraftReporter(Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;B)V")
        // The camera screen reads its capture state here, before it decides to show the review page.
        CameraScreenStateFingerprint.matchSingle().method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) throw PatchException("Camera screen state has no result.")
            val register = (instructions[returnIndex] as OneRegisterInstruction).registerA
            addInstructions(returnIndex, """
                invoke-static/range {v$register .. v$register}, $QUICK_SNAP->uiState(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
                check-cast v$register, Lum2;
            """.trimIndent())
        }
    }
}

internal fun findObjectSuperInit(method: MutableMethod, label: String = "${method.definingClass}->${method.name}"): Int {
    val index = method.instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_DIRECT &&
            (it as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Ljava/lang/Object;-><init>()V") == true
    }
    if (index < 0) {
        throw PatchException("Could not find super.<init>() in $label.")
    }
    return index
}
