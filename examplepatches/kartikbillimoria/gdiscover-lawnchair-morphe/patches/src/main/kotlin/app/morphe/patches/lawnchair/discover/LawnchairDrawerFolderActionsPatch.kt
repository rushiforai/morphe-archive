package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LAWNCHAIR_LAUNCHER_TYPE = "Lapp/lawnchair/LawnchairLauncher;"
private const val LAWNCHAIR_SHORTCUT_TYPE = "Lapp/lawnchair/ui/popup/LawnchairShortcut;"
private const val FOLDER_ICON_TYPE = "Lcom/android/launcher3/folder/FolderIcon;"
private const val FOLDER_INFO_TYPE = "Lcom/android/launcher3/model/data/FolderInfo;"
private const val OPTIONS_POPUP_TYPE = "Lcom/android/launcher3/views/OptionsPopupView;"
private const val FOLDER_ICON_MINFO_FIELD = "$FOLDER_ICON_TYPE->mInfo:$FOLDER_INFO_TYPE"
private const val OPTIONS_POPUP_SHOW_SIG =
    "$OPTIONS_POPUP_TYPE->show(Lcom/android/launcher3/views/ActivityContext;Landroid/graphics/RectF;Ljava/util/List;Z)$OPTIONS_POPUP_TYPE"
private const val HELPER_TYPE = "Lapp/morphe/extension/lawnchair/DrawerFolderActionsHelper;"
private const val SET_PENDING_FOLDER_SIG = "$HELPER_TYPE->setPendingFolder($FOLDER_ICON_TYPE)V"
private const val SHOW_FOLDER_POPUP_SIG =
    "$HELPER_TYPE->showFolderPopup(Lcom/android/launcher3/views/ActivityContext;Landroid/graphics/RectF;Ljava/util/List;Z)$OPTIONS_POPUP_TYPE"

/**
 * Adds inline "Rename folder" and "Delete folder" actions when long-pressing an app drawer
 * folder in Lawnchair 16. Composes cleanly with "Add app drawer folders to home screen"
 * regardless of patch order because it intercepts `OptionsPopupView.show()` rather than
 * `Collections.singletonList()`.
 */
@Suppress("unused")
val lawnchairDrawerFolderActionsPatch = patch(
    name = "Rename and delete drawer folders inline",
    description = "Adds 'Rename folder' and 'Delete folder' options when long-pressing an app drawer folder in Lawnchair 16, updating the drawer live without opening Settings.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    extendWith("extensions/lawnchair.mpe")

    execute {
        ensureLawnchairRoomBridge()

        val launcherClassDef = classDefByOrNull(LAWNCHAIR_LAUNCHER_TYPE)
            ?: throw PatchException("Could not find $LAWNCHAIR_LAUNCHER_TYPE")

        val popupTarget = findDrawerFolderPopupMethod(launcherClassDef)
            ?: classDefByOrNull(LAWNCHAIR_SHORTCUT_TYPE)?.let { findDrawerFolderPopupMethod(it) }
            ?: throw PatchException("Could not find app drawer folder popup method (showAppDrawerFolderPopup)")

        val (popupClassDef, popupMethodDef) = popupTarget
        val popupMutableClass = mutableClassDefBy(popupClassDef)
        val popupMethod = popupMutableClass.methods.first {
            it.name == popupMethodDef.name &&
                it.parameterTypes == popupMethodDef.parameterTypes &&
                it.returnType == popupMethodDef.returnType
        }

        val insns = popupMethod.instructions
        val mInfoIdx = insns.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT &&
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.toString() == FOLDER_ICON_MINFO_FIELD
        }
        if (mInfoIdx < 0) {
            throw PatchException("Missing FolderIcon.mInfo read in ${popupClassDef.type}.${popupMethod.name}")
        }
        val folderIconReg = (insns[mInfoIdx] as? TwoRegisterInstruction)?.registerB
            ?: throw PatchException("Unexpected FolderIcon.mInfo instruction format")

        val rectCallIdx = (mInfoIdx + 1 until insns.size).firstOrNull { idx ->
            val insn = insns[idx]
            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getDescendantRectRelativeToSelf"
        } ?: throw PatchException("Missing getDescendantRectRelativeToSelf() in ${popupClassDef.type}.${popupMethod.name}")

        val showIdx = (rectCallIdx + 1 until insns.size).firstOrNull {
            insns[it].invokeRefOrNull() == OPTIONS_POPUP_SHOW_SIG
        } ?: throw PatchException("Missing OptionsPopupView.show() in ${popupClassDef.type}.${popupMethod.name}")

        val showRegs = extractInvokeRegs(insns[showIdx])
        if (showRegs.size != 4 || showRegs.any { it > 15 } || folderIconReg > 15) {
            throw PatchException("Unexpected registers in folder popup (folder=v$folderIconReg, show=$showRegs)")
        }

        // Replace higher index first so rectCallIdx stays valid.
        popupMethod.replaceInstruction(
            showIdx,
            "invoke-static {v${showRegs[0]}, v${showRegs[1]}, v${showRegs[2]}, v${showRegs[3]}}, $SHOW_FOLDER_POPUP_SIG",
        )
        popupMethod.addInstructions(
            rectCallIdx + 1,
            "invoke-static {v$folderIconReg}, $SET_PENDING_FOLDER_SIG",
        )
    }
}

private fun findDrawerFolderPopupMethod(classDef: ClassDef): Pair<ClassDef, Method>? {
    val method = classDef.methods.firstOrNull { m ->
        val insns = m.implementation?.instructions ?: return@firstOrNull false
        var hasInstanceOfFolder = false
        var hasMInfo = false
        var hasPopupShow = false
        for (insn in insns) {
            when {
                insn.opcode == Opcode.INSTANCE_OF &&
                    ((insn as? ReferenceInstruction)?.reference?.toString() == FOLDER_ICON_TYPE) ->
                    hasInstanceOfFolder = true
                insn.opcode == Opcode.IGET_OBJECT &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.toString() == FOLDER_ICON_MINFO_FIELD ->
                    hasMInfo = true
                insn.invokeRefOrNull() == OPTIONS_POPUP_SHOW_SIG ->
                    hasPopupShow = true
            }
        }
        hasInstanceOfFolder && hasMInfo && hasPopupShow
    } ?: return null
    return classDef to method
}
