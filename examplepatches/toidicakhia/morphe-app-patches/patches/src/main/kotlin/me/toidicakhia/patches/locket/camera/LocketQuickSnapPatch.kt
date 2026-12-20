package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val QUICK_SNAP = "Lme/toidicakhia/extension/locket/camera/LocketQuickSnap;"

@Suppress("unused")
val locketQuickSnapPatch = bytecodePatch(
    name = "Quick snap",
    description = "Instagram-style instant capture: pressing the shutter immediately sends the Locket without stopping on the review screen. Toggleable in Locket Extra.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markQuickSnapPatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static/range {p0 .. p0}, $QUICK_SNAP->setHostActivity(Landroid/app/Activity;)V"
        )
        // Capture the stock send reactor (`qf` kind 3) at construction
        // (byte kind passed directly, mirroring LocketCoverRail).
        val reactorInit = LocketSendReactorInitFingerprint.matchSingle().method
        val reactorSuper = findObjectSuperInit(reactorInit, "Lig;-><init>")
        reactorInit.addInstruction(
            reactorSuper + 1,
            "invoke-static/range {p0 .. p6}, $QUICK_SNAP->captureSendReactor(Ljava/lang/Object;" +
                "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;" +
                "Ljava/lang/Object;B)V"
        )
        // Observe compose-mode camera state (`sk2.<init>` p3 = hm2)
        // instead of the shutter row, which stops composing on review.
        val footerInit = LocketSendFooterInitFingerprint.matchSingle().method
        val footerSuper = findObjectSuperInit(footerInit, "Lil2;-><init>")
        footerInit.addInstruction(
            footerSuper + 1,
            "invoke-static/range {p3 .. p3}, $QUICK_SNAP->onCameraState(Ljava/lang/Object;)V"
        )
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
