package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FOLDER_TYPE = "Lcom/android/launcher3/folder/Folder;"
private const val FOLDER_INFO_TYPE = "Lcom/android/launcher3/model/data/FolderInfo;"
private const val FOLDER_ICON_TYPE = "Lcom/android/launcher3/folder/FolderIcon;"
private const val DRAG_OBJECT_TYPE = "Lcom/android/launcher3/DropTarget\$DragObject;"
private const val DRAG_OPTIONS_TYPE = "Lcom/android/launcher3/dragndrop/DragOptions;"
private const val DRAG_SOURCE_TYPE = "Lcom/android/launcher3/DragSource;"
private const val WORKSPACE_ITEM_FACTORY_TYPE = "Lcom/android/launcher3/model/data/WorkspaceItemFactory;"
private const val STATE_MANAGER_TYPE = "Lcom/android/launcher3/statemanager/StateManager;"
private const val BASE_STATE_TYPE = "Lcom/android/launcher3/statemanager/BaseState;"
private const val STATE_MANAGER_GO_TO_STATE_SIG =
    "$STATE_MANAGER_TYPE->goToState($BASE_STATE_TYPE" + "J)V"

private const val REORDER_HELPER_TYPE = "Lapp/morphe/extension/lawnchair/DrawerFolderReorderHelper;"
private const val NOTE_DRAG_START_SIG =
    "$REORDER_HELPER_TYPE->noteDragStart(Ljava/lang/Object;$FOLDER_INFO_TYPE" + "Ljava/lang/Object;)V"
private const val NOTE_IS_DROP_ENABLED_SIG =
    "$REORDER_HELPER_TYPE->noteIsDropEnabled(Ljava/lang/Object;)V"
private const val NOTE_ACCEPT_DROP_SIG =
    "$REORDER_HELPER_TYPE->noteAcceptDrop(Ljava/lang/Object;Ljava/lang/Object;)V"
private const val NOTE_COMPLETE_DRAG_EXIT_SIG =
    "$REORDER_HELPER_TYPE->noteCompleteDragExit(Ljava/lang/Object;)V"
private const val NOTE_ON_DROP_SIG =
    "$REORDER_HELPER_TYPE->noteOnDrop(Ljava/lang/Object;)V"
private const val NOTE_DROP_COMPLETED_SIG =
    "$REORDER_HELPER_TYPE->noteDropCompleted(Ljava/lang/Object;$FOLDER_INFO_TYPE" + "Landroid/view/View;Z)V"
private const val NOTE_DRAG_END_SIG =
    "$REORDER_HELPER_TYPE->noteDragEnd(Ljava/lang/Object;$FOLDER_INFO_TYPE)V"

private const val FILTER_DRAG_START_DRAWER_SIG = "$REORDER_HELPER_TYPE->filterDragStartDrawer(Z)Z"
private const val FILTER_DRAG_START_CONTAINER_SIG = "$REORDER_HELPER_TYPE->filterDragStartContainer(I)I"
private const val FILTER_DROP_ENABLED_DRAWER_SIG = "$REORDER_HELPER_TYPE->filterDropEnabledDrawer(Z)Z"
private const val FILTER_DROP_ENABLED_CONTAINER_SIG = "$REORDER_HELPER_TYPE->filterDropEnabledContainer(I)I"
private const val FILTER_ACCEPT_DROP_DRAWER_SIG = "$REORDER_HELPER_TYPE->filterAcceptDropDrawer(Z)Z"
private const val FILTER_ACCEPT_DROP_CONTAINER_SIG = "$REORDER_HELPER_TYPE->filterAcceptDropContainer(I)I"
private const val FILTER_DRAG_EXIT_DRAWER_SIG = "$REORDER_HELPER_TYPE->filterDragExitDrawer(Z)Z"
private const val FILTER_DRAG_EXIT_CONTAINER_SIG = "$REORDER_HELPER_TYPE->filterDragExitContainer(I)I"
private const val FILTER_WIF_SIG = "$REORDER_HELPER_TYPE->filterWorkspaceItemFactory(Z)Z"
private const val MAYBE_GO_TO_STATE_SIG =
    "$REORDER_HELPER_TYPE->maybeGoToState(Ljava/lang/Object;Ljava/lang/Object;J)V"
private const val FINISH_ON_DROP_SIG = "$REORDER_HELPER_TYPE->finishOnDrop()V"
private const val FINISH_DROP_COMPLETED_SIG = "$REORDER_HELPER_TYPE->finishDropCompleted()V"
private const val FINISH_DRAG_END_SIG = "$REORDER_HELPER_TYPE->finishDragEnd()V"

/**
 * Enables native drag-and-drop icon reordering inside Lawnchair 16 custom app drawer folders.
 *
 * All parameter captures occur strictly at instruction index 0 (where DEX guarantees original
 * parameter types even under R8 register reuse). Mid-method and exit hooks use zero-argument
 * or single-scalar-register calls with no synthetic labels or temp registers.
 */
@Suppress("unused")
val lawnchairDrawerFolderReorderPatch = patch(
    name = "Reorder icons in drawer folders",
    description = "Enables dragging and dropping icons to rearrange apps inside Lawnchair 16 custom app drawer folders, saving the new order to the database live.",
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

        val folderClass = mutableClassDefBy(FOLDER_TYPE)
        val folderIconClass = classDefByOrNull(FOLDER_ICON_TYPE)
            ?: throw PatchException("Could not find $FOLDER_ICON_TYPE")

        val mInfoField = folderClass.instanceFields.firstOrNull { it.type == FOLDER_INFO_TYPE }
            ?: throw PatchException("Could not find Folder.mInfo field")
        val mFolderIconField = folderClass.instanceFields.firstOrNull { it.type == FOLDER_ICON_TYPE }
            ?: throw PatchException("Could not find Folder.mFolderIcon field")

        val onDragStart = folderClass.requireMethod(
            name = "onDragStart",
            params = listOf(DRAG_OBJECT_TYPE, DRAG_OPTIONS_TYPE),
            returnType = "V",
        )
        val onDragEnd = folderClass.requireMethod(
            name = "onDragEnd",
            params = emptyList(),
            returnType = "V",
        )
        val isDropEnabled = folderClass.requireMethod(
            name = "isDropEnabled",
            params = emptyList(),
            returnType = "Z",
        )
        val acceptDrop = folderClass.requireMethod(
            name = "acceptDrop",
            params = listOf(DRAG_OBJECT_TYPE),
            returnType = "Z",
        )
        val onDrop = folderClass.requireMethod(
            name = "onDrop",
            params = listOf(DRAG_OBJECT_TYPE, DRAG_OPTIONS_TYPE),
            returnType = "V",
        )
        val onDropCompleted = folderClass.requireMethod(
            name = "onDropCompleted",
            params = listOf("Landroid/view/View;", DRAG_OBJECT_TYPE, "Z"),
            returnType = "V",
        )

        val dragSourceField = onDragStart.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == DRAG_OBJECT_TYPE && ref.type == DRAG_SOURCE_TYPE) ref else null
        } ?: throw PatchException("Could not find DragObject.dragSource field in Folder.onDragStart()")

        val isInAppDrawerMethod = findIsInAppDrawerMethod(folderClass, mInfoField)

        val closeMethod = findCloseMethod(onDragStart)
            ?: throw PatchException("Could not find Folder.close(boolean) call in Folder.onDragStart()")
        val completeDragExitMethod = findCompleteDragExitMethod(folderClass, onDragEnd)
        val onItemsChangedMethod = findFolderIconOnItemsChanged(folderClass, folderIconClass, mFolderIconField)

        wireReorderHelperBridges(
            closeMethod = closeMethod,
            mFolderIconField = mFolderIconField,
            onItemsChangedMethod = onItemsChangedMethod,
        )

        // 1. Folder.onDragStart(): patch inner check first, then prepend index-0 capture.
        patchInAppDrawerCheck(
            method = onDragStart,
            mInfoField = mInfoField,
            isInAppDrawerMethod = isInAppDrawerMethod,
            drawerFilterSig = FILTER_DRAG_START_DRAWER_SIG,
            containerFilterSig = FILTER_DRAG_START_CONTAINER_SIG,
        )
        onDragStart.addInstructions(
            0,
            """
                iget-object t0, p0, $mInfoField
                iget-object t1, p1, $dragSourceField
                invoke-static {p0, t0, t1}, $NOTE_DRAG_START_SIG
            """.trimIndent(),
        )

        // 2. Folder.isDropEnabled(): patch inner check first, then prepend index-0 capture.
        patchInAppDrawerCheck(
            method = isDropEnabled,
            mInfoField = mInfoField,
            isInAppDrawerMethod = isInAppDrawerMethod,
            drawerFilterSig = FILTER_DROP_ENABLED_DRAWER_SIG,
            containerFilterSig = FILTER_DROP_ENABLED_CONTAINER_SIG,
        )
        isDropEnabled.addInstructions(
            0,
            "invoke-static {p0}, $NOTE_IS_DROP_ENABLED_SIG",
        )

        // 3. Folder.acceptDrop(): patch inner check first, then prepend index-0 capture.
        patchInAppDrawerCheck(
            method = acceptDrop,
            mInfoField = mInfoField,
            isInAppDrawerMethod = isInAppDrawerMethod,
            drawerFilterSig = FILTER_ACCEPT_DROP_DRAWER_SIG,
            containerFilterSig = FILTER_ACCEPT_DROP_CONTAINER_SIG,
        )
        acceptDrop.addInstructions(
            0,
            """
                iget-object t0, p1, $dragSourceField
                invoke-static {p0, t0}, $NOTE_ACCEPT_DROP_SIG
            """.trimIndent(),
        )

        // 4. Folder.completeDragExit(): patch inner check first, then prepend index-0 capture.
        if (completeDragExitMethod != null) {
            patchInAppDrawerCheck(
                method = completeDragExitMethod,
                mInfoField = mInfoField,
                isInAppDrawerMethod = isInAppDrawerMethod,
                drawerFilterSig = FILTER_DRAG_EXIT_DRAWER_SIG,
                containerFilterSig = FILTER_DRAG_EXIT_CONTAINER_SIG,
            )
            completeDragExitMethod.addInstructions(
                0,
                "invoke-static {p0}, $NOTE_COMPLETE_DRAG_EXIT_SIG",
            )
        }

        // 5. Folder.onDrop(): patch returns, goToState, and WorkspaceItemFactory from highest
        //    index to lowest, then prepend index-0 capture.
        patchOnDrop(onDrop)
        onDrop.addInstructions(
            0,
            "invoke-static {p0}, $NOTE_ON_DROP_SIG",
        )

        // 6. Folder.onDropCompleted(): insert zero-arg exits first, then prepend index-0 capture.
        insertBeforeReturns(onDropCompleted, "invoke-static {}, $FINISH_DROP_COMPLETED_SIG")
        onDropCompleted.addInstructions(
            0,
            """
                iget-object t0, p0, $mInfoField
                invoke-static {p0, t0, p1, p3}, $NOTE_DROP_COMPLETED_SIG
            """.trimIndent(),
        )

        // 7. Folder.onDragEnd(): insert zero-arg exits first, then prepend index-0 capture.
        insertBeforeReturns(onDragEnd, "invoke-static {}, $FINISH_DRAG_END_SIG")
        onDragEnd.addInstructions(
            0,
            """
                iget-object t0, p0, $mInfoField
                invoke-static {p0, t0}, $NOTE_DRAG_END_SIG
            """.trimIndent(),
        )
    }
}

private fun insertBeforeReturns(method: MutableMethod, smali: String) {
    val returnIndices = method.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .sortedDescending()
    if (returnIndices.isEmpty()) {
        throw PatchException("Missing return-void in ${method.definingClass}.${method.name}")
    }
    for (idx in returnIndices) {
        method.addInstructions(idx, smali)
    }
}

private fun patchInAppDrawerCheck(
    method: MutableMethod,
    mInfoField: FieldReference,
    isInAppDrawerMethod: MethodReference?,
    drawerFilterSig: String,
    containerFilterSig: String,
) {
    val insns = method.instructions

    // Case A: un-inlined call to Folder.isInAppDrawer()Z followed by move-result vR.
    if (isInAppDrawerMethod != null) {
        val targetSig = isInAppDrawerMethod.toString()
        val callIdx = insns.indexOfFirst { it.invokeRefOrNull() == targetSig }
        if (callIdx >= 0 && callIdx + 1 < insns.size && insns[callIdx + 1].opcode == Opcode.MOVE_RESULT) {
            val resultReg = (insns[callIdx + 1] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unexpected move-result format in ${method.definingClass}.${method.name}")
            if (resultReg > 15) {
                throw PatchException("Unexpected high register v$resultReg in ${method.definingClass}.${method.name}")
            }
            method.addInstructions(
                callIdx + 2,
                """
                    invoke-static {v$resultReg}, $drawerFilterSig
                    move-result v$resultReg
                """.trimIndent(),
            )
            return
        }
    }

    // Case B: R8-inlined `mInfo.container` read.
    val mInfoFieldSig = mInfoField.toString()
    for (idx in insns.indices) {
        val insn = insns[idx]
        if (insn.opcode != Opcode.IGET_OBJECT) continue
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (ref.toString() != mInfoFieldSig) continue

        val nextIdx = idx + 1
        if (nextIdx >= insns.size) continue
        val next = insns[nextIdx]
        if (next.opcode != Opcode.IGET) continue
        val nextRef = (next as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (nextRef.name != "container" || nextRef.type != "I") continue

        val containerReg = (next as? TwoRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected container iget format in ${method.definingClass}.${method.name}")
        if (containerReg > 15) {
            throw PatchException("Unexpected high container register v$containerReg in ${method.definingClass}.${method.name}")
        }
        method.addInstructions(
            nextIdx + 1,
            """
                invoke-static {v$containerReg}, $containerFilterSig
                move-result v$containerReg
            """.trimIndent(),
        )
        return
    }

    throw PatchException("Could not find isInAppDrawer() or mInfo.container check in ${method.definingClass}.${method.name}")
}

private fun patchOnDrop(onDrop: MutableMethod) {
    val insns = onDrop.instructions

    val goToStateIdx = insns.indexOfFirst { it.invokeRefOrNull() == STATE_MANAGER_GO_TO_STATE_SIG }
    val wifIdx = insns.indexOfFirst {
        it.opcode == Opcode.INSTANCE_OF &&
            ((it as? ReferenceInstruction)?.reference?.toString() == WORKSPACE_ITEM_FACTORY_TYPE)
    }
    val returnIndices = insns.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }

    if (goToStateIdx < 0) {
        throw PatchException("Could not find StateManager.goToState(BaseState, long) in Folder.onDrop()")
    }
    if (wifIdx < 0) {
        throw PatchException("Could not find WorkspaceItemFactory instance-of check in Folder.onDrop()")
    }
    if (returnIndices.isEmpty()) {
        throw PatchException("Missing return-void in Folder.onDrop()")
    }

    // Apply all edits from highest index to lowest so earlier indices stay valid.
    val edits = buildList {
        for (retIdx in returnIndices) {
            add(retIdx to "return")
        }
        add(goToStateIdx to "goToState")
        add(wifIdx to "wif")
    }.sortedByDescending { it.first }

    for ((idx, kind) in edits) {
        when (kind) {
            "return" -> onDrop.addInstructions(idx, "invoke-static {}, $FINISH_ON_DROP_SIG")
            "goToState" -> {
                val invokeInsn = onDrop.instructions[idx]
                val regs = extractInvokeRegs(invokeInsn)
                if (regs.size != 4) {
                    throw PatchException("Unexpected goToState register count: ${regs.size}")
                }
                val replacement = if (invokeInsn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    "invoke-static/range {v${regs.first()} .. v${regs.last()}}, $MAYBE_GO_TO_STATE_SIG"
                } else {
                    "invoke-static {${regs.joinToString(", ") { "v$it" }}}, $MAYBE_GO_TO_STATE_SIG"
                }
                onDrop.replaceInstruction(idx, replacement)
            }
            "wif" -> {
                val resultReg = (onDrop.instructions[idx] as? TwoRegisterInstruction)?.registerA
                    ?: throw PatchException("Unexpected WorkspaceItemFactory instance-of format in Folder.onDrop()")
                if (resultReg > 15) {
                    throw PatchException("Unexpected high register v$resultReg in Folder.onDrop()")
                }
                onDrop.addInstructions(
                    idx + 1,
                    """
                        invoke-static {v$resultReg}, $FILTER_WIF_SIG
                        move-result v$resultReg
                    """.trimIndent(),
                )
            }
        }
    }
}

private fun wireReorderHelperBridges(
    closeMethod: MethodReference,
    mFolderIconField: FieldReference,
    onItemsChangedMethod: MethodReference?,
) {
    val helperClass = mutableClassDefBy(REORDER_HELPER_TYPE)

    val closeStub = helperClass.methods.firstOrNull {
        it.name == "closeFolder" && it.parameterTypes == listOf("Ljava/lang/Object;") && it.returnType == "V"
    } ?: throw PatchException("Missing closeFolder(Object) on $REORDER_HELPER_TYPE")

    replaceMethodBody(
        helperClass,
        closeStub,
        registerCount = 2,
        smali = """
            check-cast p0, $FOLDER_TYPE
            const/4 v0, 0x0
            invoke-virtual {p0, v0}, $closeMethod
            return-void
        """.trimIndent(),
    )

    val goToStateStub = helperClass.methods.firstOrNull {
        it.name == "invokeGoToState" &&
            it.parameterTypes == listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "J") &&
            it.returnType == "V"
    } ?: throw PatchException("Missing invokeGoToState(Object, Object, long) on $REORDER_HELPER_TYPE")

    replaceMethodBody(
        helperClass,
        goToStateStub,
        registerCount = 4,
        smali = """
            check-cast p0, $STATE_MANAGER_TYPE
            check-cast p1, $BASE_STATE_TYPE
            invoke-virtual {p0, p1, p2, p3}, $STATE_MANAGER_GO_TO_STATE_SIG
            return-void
        """.trimIndent(),
    )

    if (onItemsChangedMethod != null) {
        val notifyStub = helperClass.methods.firstOrNull {
            it.name == "notifyFolderIconChanged" &&
                it.parameterTypes == listOf("Ljava/lang/Object;") &&
                it.returnType == "V"
        } ?: throw PatchException("Missing notifyFolderIconChanged(Object) on $REORDER_HELPER_TYPE")

        replaceMethodBody(
            helperClass,
            notifyStub,
            registerCount = 3,
            smali = """
                check-cast p0, $FOLDER_TYPE
                iget-object v0, p0, $mFolderIconField
                if-eqz v0, :done
                const/4 v1, 0x0
                invoke-virtual {v0, v1}, $onItemsChangedMethod
                :done
                return-void
            """.trimIndent(),
        )
    }
}

private fun findIsInAppDrawerMethod(
    folderClass: ClassDef,
    mInfoField: FieldReference,
): MethodReference? = folderClass.methods.firstOrNull { m ->
    if (m.parameterTypes.isNotEmpty() || m.returnType != "Z") return@firstOrNull false
    val insns = m.implementation?.instructions?.toList() ?: return@firstOrNull false
    if (insns.size > 10) return@firstOrNull false
    val mInfoSig = mInfoField.toString()
    val readsMInfo = insns.any {
        it.opcode == Opcode.IGET_OBJECT &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.toString() == mInfoSig
    }
    val readsContainer = insns.any {
        it.opcode == Opcode.IGET &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { f ->
                f.name == "container" && f.type == "I"
            } == true
    }
    val hasMinusOne = insns.any {
        it.opcode == Opcode.CONST_4 && (it as? NarrowLiteralInstruction)?.narrowLiteral == -1
    }
    readsMInfo && readsContainer && hasMinusOne
}

private fun findCloseMethod(onDragStart: Method): MethodReference? {
    val insns = onDragStart.implementation?.instructions ?: return null
    return insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@firstNotNullOfOrNull null
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (ref.parameterTypes == listOf("Z") &&
            ref.returnType == "V" &&
            (ref.definingClass == FOLDER_TYPE || ref.definingClass == "Lcom/android/launcher3/AbstractFloatingView;")
        ) {
            ref
        } else {
            null
        }
    }
}

private fun findCompleteDragExitMethod(
    folderClass: ClassDef,
    onDragEnd: Method,
): MutableMethod? {
    val insns = onDragEnd.implementation?.instructions ?: return null
    val callRef = insns.firstNotNullOfOrNull { insn ->
        if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
            return@firstNotNullOfOrNull null
        }
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == FOLDER_TYPE && ref.parameterTypes.isEmpty() && ref.returnType == "V") {
            ref
        } else {
            null
        }
    } ?: return null

    return (folderClass as? MutableClass)?.methods?.firstOrNull {
        it.name == callRef.name && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

private fun findFolderIconOnItemsChanged(
    folderClass: ClassDef,
    folderIconClass: ClassDef,
    mFolderIconField: FieldReference,
): MethodReference? {
    folderIconClass.methods.firstOrNull {
        it.name == "onItemsChanged" && it.parameterTypes == listOf("Z") && it.returnType == "V"
    }?.let { return it }

    val iconFieldSig = mFolderIconField.toString()
    for (m in folderClass.methods) {
        val insns = m.implementation?.instructions?.toList() ?: continue
        val usesIcon = insns.any {
            it.opcode == Opcode.IGET_OBJECT &&
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.toString() == iconFieldSig
        }
        if (!usesIcon) continue
        val candidates = insns.mapNotNull { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                return@mapNotNull null
            }
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            if (ref.definingClass == FOLDER_ICON_TYPE &&
                ref.parameterTypes == listOf("Z") &&
                ref.returnType == "V"
            ) {
                ref
            } else {
                null
            }
        }
        if (candidates.size == 1 && m.parameterTypes.isNotEmpty()) {
            return candidates.single()
        }
    }
    return null
}

private fun MutableClass.requireMethod(
    name: String,
    params: List<String>,
    returnType: String,
): MutableMethod = methods.firstOrNull {
    it.name == name &&
        it.parameterTypes.map { p -> p.toString() } == params &&
        it.returnType == returnType
} ?: throw PatchException("Could not find $name(${params.joinToString("")})$returnType on $type")
