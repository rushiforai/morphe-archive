package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.toInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val LAWNCHAIR_LAUNCHER_TYPE = "Lapp/lawnchair/LawnchairLauncher;"
private const val LAWNCHAIR_SHORTCUT_TYPE = "Lapp/lawnchair/ui/popup/LawnchairShortcut;"
private const val FOLDER_ICON_TYPE = "Lcom/android/launcher3/folder/FolderIcon;"
private const val FOLDER_INFO_TYPE = "Lcom/android/launcher3/model/data/FolderInfo;"
private const val ITEM_INFO_TYPE = "Lcom/android/launcher3/model/data/ItemInfo;"
private const val APP_INFO_TYPE = "Lcom/android/launcher3/model/data/AppInfo;"
private const val WORKSPACE_ITEM_INFO_TYPE = "Lcom/android/launcher3/model/data/WorkspaceItemInfo;"
private const val OPTION_ITEM_TYPE = "Lcom/android/launcher3/views/OptionsPopupView\$OptionItem;"
private const val OPTIONS_POPUP_TYPE = "Lcom/android/launcher3/views/OptionsPopupView;"
private const val EVENT_ENUM_TYPE = "Lcom/android/launcher3/logging/StatsLogManager\$EventEnum;"
private const val LAUNCHER_EVENT_TYPE = "Lcom/android/launcher3/logging/StatsLogManager\$LauncherEvent;"
private const val ON_LONG_CLICK_TYPE = "Landroid/view/View\$OnLongClickListener;"

private const val FOLDER_ICON_MINFO_FIELD = "$FOLDER_ICON_TYPE->mInfo:$FOLDER_INFO_TYPE"
private const val SINGLETON_LIST_METHOD = "Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;"
private const val OPTIONS_POPUP_SHOW_METHOD =
    "$OPTIONS_POPUP_TYPE->show(Lcom/android/launcher3/views/ActivityContext;Landroid/graphics/RectF;Ljava/util/List;Z)$OPTIONS_POPUP_TYPE"
private const val OPTION_ITEM_INIT_METHOD =
    "$OPTION_ITEM_TYPE-><init>(Landroid/content/Context;II$EVENT_ENUM_TYPE$ON_LONG_CLICK_TYPE)V"

private const val PENDING_FOLDER_ICON_FIELD = "morphePendingDrawerFolderIcon"
private const val WRAP_OPTIONS_METHOD = "morpheWrapDrawerFolderOptions"
private const val ADD_FOLDER_METHOD = "morpheAddDrawerFolderToHome"

// Sentinel byte tag used inside the R8-merged OnLongClickListener lambda for "Add to home screen".
private const val ADD_FOLDER_TAG = 0x7f

// LauncherSettings.Favorites.CONTAINER_DESKTOP = -100
private const val CONTAINER_DESKTOP = -100
// FolderInfo.FLAG_MANUAL_FOLDER_NAME = 0x8 (preserves the drawer folder's title instead of auto-labeling)
private const val FLAG_MANUAL_FOLDER_NAME = 0x8

/**
 * Adds an "Add to home screen" action to Lawnchair's app drawer folder long-press popup
 * (upstream issue #5975), placing a fresh copy of the folder and its apps onto the workspace.
 *
 * Unlike AddFoldersWithItemsTask (which R8 strips in Beta/Nightly builds, skips apps already
 * on the workspace, and only accepts WorkspaceItemInfo), this patch copies the folder's AppInfo /
 * WorkspaceItemInfo items directly and persists them via ModelWriter + Launcher.bindItemsAdded.
 */
@Suppress("unused")
val lawnchairAddDrawerFolderToHomePatch = patch(
    name = "Add app drawer folders to home screen",
    description = "Adds an 'Add to home screen' option when long-pressing an app drawer folder, placing a copy of the folder and its items onto the workspace (upstream #5975).",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    execute {
        val launcherClassDef = classDefByOrNull(LAWNCHAIR_LAUNCHER_TYPE)
            ?: throw PatchException("Could not find $LAWNCHAIR_LAUNCHER_TYPE")

        // R8 inlines LawnchairShortcut.showAppDrawerFolderPopup() into a static helper on LawnchairLauncher.
        // Fall back to LawnchairShortcut if a build keeps it un-inlined.
        val popupTarget = findPopupMethod(launcherClassDef)
            ?: classDefByOrNull(LAWNCHAIR_SHORTCUT_TYPE)?.let { findPopupMethod(it) }
            ?: throw PatchException("Could not find app drawer folder popup method (showAppDrawerFolderPopup)")

        val (popupClassDef, popupMethodDef) = popupTarget
        val popupMutableClass = mutableClassDefBy(popupClassDef)
        val popupMethod = popupMutableClass.methods.first {
            it.name == popupMethodDef.name &&
                it.parameterTypes == popupMethodDef.parameterTypes &&
                it.returnType == popupMethodDef.returnType
        }

        val insns = popupMethod.instructions

        val mInfoIdx = insns.indexOfFirst { it.fieldRefOrNull() == FOLDER_ICON_MINFO_FIELD }
        if (mInfoIdx < 0) {
            throw PatchException("Missing FolderIcon.mInfo read in ${popupClassDef.type}.${popupMethod.name}")
        }
        val mInfoInsn = insns[mInfoIdx] as? TwoRegisterInstruction
            ?: throw PatchException("Unexpected FolderIcon.mInfo instruction format")
        val folderIconReg = mInfoInsn.registerB

        val optionInitIdx = insns.indexOfFirst { it.methodRefOrNull() == OPTION_ITEM_INIT_METHOD }
        if (optionInitIdx < 0) {
            throw PatchException("Missing OptionItem.<init> in ${popupClassDef.type}.${popupMethod.name}")
        }
        val (editOptionReg, launcherReg, listenerReg) = extractOptionInitRegs(insns[optionInitIdx])

        val singletonIdx = (optionInitIdx + 1 until insns.size).firstOrNull {
            insns[it].methodRefOrNull() == SINGLETON_LIST_METHOD
        } ?: throw PatchException("Missing Collections.singletonList() in ${popupClassDef.type}.${popupMethod.name}")

        // Find the constructor call that instantiates the existing "Edit folder" OnLongClickListener
        // so we can reuse that exact R8 class (with a sentinel tag) instead of injecting a new class.
        val listenerInitIdx = (0 until optionInitIdx).lastOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_DIRECT && insn.opcode != Opcode.INVOKE_DIRECT_RANGE) {
                return@lastOrNull false
            }
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@lastOrNull false
            ref.name == "<init>" && receiverRegOf(insn) == listenerReg
        } ?: throw PatchException("Could not find Edit folder OnLongClickListener.<init> in ${popupClassDef.type}.${popupMethod.name}")

        val listenerInitRef = (insns[listenerInitIdx] as ReferenceInstruction).reference as MethodReference
        val listenerClassDef = classDefByOrNull(listenerInitRef.definingClass)
            ?: throw PatchException("Could not find listener class ${listenerInitRef.definingClass}")
        val listenerSig = listenerInitRef.parameterTypes.map { it.toString() }
        val usesByteTag = listenerSig == listOf("Ljava/lang/Object;", "I", "B")
        val usesNoTag = listenerSig == listOf("Ljava/lang/Object;", "I")
        if (!usesByteTag && !usesNoTag) {
            throw PatchException("Unsupported listener constructor signature: $listenerInitRef")
        }

        val listenerMutableClass = mutableClassDefBy(listenerClassDef)
        val listenerObjField = listenerMutableClass.instanceFields.firstOrNull {
            it.type == "Ljava/lang/Object;"
        } ?: throw PatchException("Missing Object field in ${listenerClassDef.type}")
        val listenerTagField = if (usesByteTag) {
            listenerMutableClass.instanceFields.firstOrNull { it.type == "B" }
                ?: throw PatchException("Missing byte tag field in ${listenerClassDef.type}")
        } else {
            null
        }
        val listenerOnLongClick = listenerMutableClass.methods.firstOrNull {
            it.name == "onLongClick" &&
                it.parameterTypes == listOf("Landroid/view/View;") &&
                it.returnType == "Z"
        } ?: throw PatchException("Missing onLongClick(View)Z in ${listenerClassDef.type}")

        if (launcherReg > 15 || editOptionReg > 15) {
            throw PatchException("Unexpected high registers (launcher=v$launcherReg, editOption=v$editOptionReg)")
        }

        // 1. Dispatch sentinel tag (or FolderIcon receiver) in the listener's onLongClick().
        val dispatchSmali = if (usesByteTag) {
            """
                iget-byte t0, p0, ${listenerTagField!!.definingClass}->${listenerTagField.name}:B
                const/16 t1, 0x${ADD_FOLDER_TAG.toString(16)}
                if-ne t0, t1, :skip_morphe_add_folder
                iget-object t0, p0, ${listenerObjField.definingClass}->${listenerObjField.name}:Ljava/lang/Object;
                check-cast t0, $FOLDER_ICON_TYPE
                invoke-static {t0}, $LAWNCHAIR_LAUNCHER_TYPE->$ADD_FOLDER_METHOD($FOLDER_ICON_TYPE)Z
                move-result t0
                return t0
                :skip_morphe_add_folder
                nop
            """.trimIndent()
        } else {
            """
                iget-object t0, p0, ${listenerObjField.definingClass}->${listenerObjField.name}:Ljava/lang/Object;
                instance-of t1, t0, $FOLDER_ICON_TYPE
                if-eqz t1, :skip_morphe_add_folder
                check-cast t0, $FOLDER_ICON_TYPE
                invoke-static {t0}, $LAWNCHAIR_LAUNCHER_TYPE->$ADD_FOLDER_METHOD($FOLDER_ICON_TYPE)Z
                move-result t0
                return t0
                :skip_morphe_add_folder
                nop
            """.trimIndent()
        }
        listenerOnLongClick.addInstructions(0, dispatchSmali)

        // 2. Add pending FolderIcon static field + helper methods on LawnchairLauncher.
        val launcherMutableClass = mutableClassDefBy(launcherClassDef)
        if (launcherMutableClass.staticFields.none { it.name == PENDING_FOLDER_ICON_FIELD }) {
            launcherMutableClass.staticFields.add(
                ImmutableField(
                    LAWNCHAIR_LAUNCHER_TYPE,
                    PENDING_FOLDER_ICON_FIELD,
                    FOLDER_ICON_TYPE,
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    emptySet(),
                    emptySet(),
                ).toMutable(),
            )
        }

        if (launcherMutableClass.methods.none { it.name == WRAP_OPTIONS_METHOD }) {
            launcherMutableClass.methods.add(
                buildWrapOptionsMethod(
                    listenerType = listenerClassDef.type,
                    listenerInitSignature = listenerInitRef.toString(),
                    usesByteTag = usesByteTag,
                ),
            )
        }

        if (launcherMutableClass.methods.none { it.name == ADD_FOLDER_METHOD }) {
            launcherMutableClass.methods.add(buildAddFolderMethod())
        }

        // 3. Replace Collections.singletonList(editOption) with our wrapper and stash folderIcon
        //    right after getDescendantRectRelativeToSelf() (after id != -1 check, before R8 reuses
        //    folderIconReg for RectF). Apply the higher index first so indices stay exact.
        val rectCallIdx = (mInfoIdx + 1 until optionInitIdx).firstOrNull { idx ->
            val insn = insns[idx]
            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getDescendantRectRelativeToSelf"
        } ?: throw PatchException("Missing getDescendantRectRelativeToSelf() in ${popupClassDef.type}.${popupMethod.name}")

        popupMethod.replaceInstruction(
            singletonIdx,
            "invoke-static {v$launcherReg, v$editOptionReg}, $LAWNCHAIR_LAUNCHER_TYPE->$WRAP_OPTIONS_METHOD($LAWNCHAIR_LAUNCHER_TYPE$OPTION_ITEM_TYPE)Ljava/util/List;",
        )
        popupMethod.addInstructions(
            rectCallIdx + 1,
            "sput-object v$folderIconReg, $LAWNCHAIR_LAUNCHER_TYPE->$PENDING_FOLDER_ICON_FIELD:$FOLDER_ICON_TYPE",
        )
    }
}

private fun buildWrapOptionsMethod(
    listenerType: String,
    listenerInitSignature: String,
    usesByteTag: Boolean,
) = ImmutableMethod(
    LAWNCHAIR_LAUNCHER_TYPE,
    WRAP_OPTIONS_METHOD,
    listOf(
        ImmutableMethodParameter(LAWNCHAIR_LAUNCHER_TYPE, emptySet(), null),
        ImmutableMethodParameter(OPTION_ITEM_TYPE, emptySet(), null),
    ),
    "Ljava/util/List;",
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    emptySet(),
    emptySet(),
    MutableMethodImplementation(10),
).toMutable().apply {
    // 10 registers total, 2 params (static): locals = v0..v7, p0 (launcher) = v8, p1 (editOption) = v9.
    // v2..v7 are kept contiguous for OptionItem.<init>(Context, int, int, EventEnum, OnLongClickListener).
    val createListenerSmali = if (usesByteTag) {
        """
            new-instance v7, $listenerType
            const/4 v2, 0x0
            const/16 v3, 0x${ADD_FOLDER_TAG.toString(16)}
            invoke-direct {v7, v0, v2, v3}, $listenerInitSignature
        """.trimIndent()
    } else {
        """
            new-instance v7, $listenerType
            const/4 v2, 0x0
            invoke-direct {v7, v0, v2}, $listenerInitSignature
        """.trimIndent()
    }

    val smali = """
        sget-object v0, $LAWNCHAIR_LAUNCHER_TYPE->$PENDING_FOLDER_ICON_FIELD:$FOLDER_ICON_TYPE
        const/4 v1, 0x0
        sput-object v1, $LAWNCHAIR_LAUNCHER_TYPE->$PENDING_FOLDER_ICON_FIELD:$FOLDER_ICON_TYPE

        new-instance v2, Ljava/util/ArrayList;
        const/4 v3, 0x2
        invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V
        invoke-virtual {v2, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

        if-eqz v0, :done

        invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v3
        invoke-virtual {v8}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
        move-result-object v4

        const-string v5, "add_to_home_screen"
        const-string v6, "string"
        invoke-virtual {v3, v5, v6, v4}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
        move-result v5
        if-eqz v5, :done

        const-string v6, "ic_home_screen"
        const-string v1, "drawable"
        invoke-virtual {v3, v6, v1, v4}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
        move-result v6
        if-nez v6, :have_icon

        const-string v6, "ic_edit"
        invoke-virtual {v3, v6, v1, v4}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
        move-result v6
        if-eqz v6, :done

        :have_icon
        move-object v1, v2
        $createListenerSmali
        move-object v3, v8
        move v4, v5
        move v5, v6
        sget-object v6, $LAUNCHER_EVENT_TYPE->IGNORE:$LAUNCHER_EVENT_TYPE
        new-instance v2, $OPTION_ITEM_TYPE
        invoke-direct/range {v2 .. v7}, $OPTION_ITEM_INIT_METHOD
        invoke-virtual {v1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        move-object v2, v1

        :done
        return-object v2
    """.trimIndent()

    implementation!!.addInstructions(0, smali.toInstructions(this))
}

private fun buildAddFolderMethod() = ImmutableMethod(
    LAWNCHAIR_LAUNCHER_TYPE,
    ADD_FOLDER_METHOD,
    listOf(ImmutableMethodParameter(FOLDER_ICON_TYPE, emptySet(), null)),
    "Z",
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    emptySet(),
    emptySet(),
    MutableMethodImplementation(16),
).toMutable().apply {
    // 16 registers total, 1 param (static): locals = v0..v14, p0 (folderIcon) = v15.
    // Register plan:
    //   v0  = sourceFolder / temp
    //   v1  = sourceContents / temp
    //   v2  = launcher
    //   v3  = newFolder
    //   v4  = childItems (ArrayList<ItemInfo>)
    //   v5  = count / screenCount / index
    //   v6  = loop index (i)
    //   v7  = rank
    //   v8  = wsItem / temp item
    //   v9  = workspace / modelWriter / temp
    //   v10 = screenOrder / temp
    //   v11 = cellXY (int[2])
    //   v12 = targetScreenId
    //   v13 = temp cellX / screenId / gridX
    //   v14 = temp cellY / gridY / modelWriter args
    // Note: ModelWriter.addItemToDatabase / updateItemInfoProps take 6 regs (this + 5 args).
    // We use v9..v14 contiguously with invoke-virtual/range for those 6-arg calls!
    val smali = """
        const/4 v0, 0x0
        if-nez v15, :have_icon
        return v0

        :have_icon
        iget-object v0, v15, $FOLDER_ICON_MINFO_FIELD
        if-nez v0, :have_source_folder
        const/4 v0, 0x0
        return v0

        :have_source_folder
        invoke-virtual {v0}, $FOLDER_INFO_TYPE->getContents()Ljava/util/ArrayList;
        move-result-object v1
        if-eqz v1, :return_false
        invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z
        move-result v2
        if-eqz v2, :have_contents
        :return_false
        const/4 v0, 0x0
        return v0

        :have_contents
        invoke-virtual {v15}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v2
        invoke-static {v2}, Lcom/android/launcher3/Launcher;->getLauncher(Landroid/content/Context;)Lcom/android/launcher3/Launcher;
        move-result-object v2
        if-nez v2, :have_launcher
        const/4 v0, 0x0
        return v0

        :have_launcher
        new-instance v3, $FOLDER_INFO_TYPE
        invoke-direct {v3}, $FOLDER_INFO_TYPE-><init>()V
        iget-object v4, v0, $ITEM_INFO_TYPE->title:Ljava/lang/CharSequence;
        iput-object v4, v3, $ITEM_INFO_TYPE->title:Ljava/lang/CharSequence;
        if-eqz v4, :copy_items
        invoke-interface {v4}, Ljava/lang/CharSequence;->length()I
        move-result v4
        if-lez v4, :copy_items
        const/16 v4, 0x${FLAG_MANUAL_FOLDER_NAME.toString(16)}
        iput v4, v3, $FOLDER_INFO_TYPE->options:I

        :copy_items
        new-instance v4, Ljava/util/ArrayList;
        invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V
        invoke-virtual {v1}, Ljava/util/ArrayList;->size()I
        move-result v5
        const/4 v6, 0x0
        const/4 v7, 0x0

        :copy_loop
        if-ge v6, v5, :copy_done
        invoke-virtual {v1, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
        move-result-object v8
        instance-of v9, v8, $APP_INFO_TYPE
        if-eqz v9, :check_ws_item
        check-cast v8, $APP_INFO_TYPE
        invoke-virtual {v8, v2}, $APP_INFO_TYPE->makeWorkspaceItem(Landroid/content/Context;)$WORKSPACE_ITEM_INFO_TYPE
        move-result-object v8
        goto :have_ws_item

        :check_ws_item
        instance-of v9, v8, $WORKSPACE_ITEM_INFO_TYPE
        if-eqz v9, :next_copy_item
        check-cast v8, $WORKSPACE_ITEM_INFO_TYPE
        new-instance v9, $WORKSPACE_ITEM_INFO_TYPE
        invoke-direct {v9, v8}, $WORKSPACE_ITEM_INFO_TYPE-><init>($WORKSPACE_ITEM_INFO_TYPE)V
        const/4 v8, -0x1
        iput v8, v9, $ITEM_INFO_TYPE->id:I
        move-object v8, v9

        :have_ws_item
        if-eqz v8, :next_copy_item
        iput v7, v8, $ITEM_INFO_TYPE->rank:I
        invoke-virtual {v4, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        add-int/lit8 v7, v7, 0x1

        :next_copy_item
        add-int/lit8 v6, v6, 0x1
        goto :copy_loop

        :copy_done
        invoke-virtual {v4}, Ljava/util/ArrayList;->isEmpty()Z
        move-result v0
        if-eqz v0, :find_space
        const/4 v0, 0x0
        return v0

        :find_space
        const/4 v0, 0x2
        new-array v11, v0, [I
        const/4 v12, -0x1
        invoke-virtual {v2}, Lcom/android/launcher3/Launcher;->getWorkspace()Lcom/android/launcher3/Workspace;
        move-result-object v9
        if-eqz v9, :check_new_screen
        invoke-virtual {v9}, Lcom/android/launcher3/Workspace;->getScreenOrder()Lcom/android/launcher3/util/IntArray;
        move-result-object v10
        if-eqz v10, :check_new_screen
        invoke-virtual {v10}, Lcom/android/launcher3/util/IntArray;->size()I
        move-result v5
        const/4 v6, 0x0

        :screen_loop
        if-ge v6, v5, :check_new_screen
        invoke-virtual {v10, v6}, Lcom/android/launcher3/util/IntArray;->get(I)I
        move-result v13
        if-ltz v13, :next_screen
        invoke-virtual {v9, v13}, Lcom/android/launcher3/Workspace;->getScreenWithId(I)Lcom/android/launcher3/CellLayout;
        move-result-object v0
        if-eqz v0, :next_screen
        const/4 v1, 0x1
        invoke-virtual {v0, v11, v1, v1}, Lcom/android/launcher3/CellLayout;->findCellForSpan([III)Z
        move-result v0
        if-eqz v0, :next_screen
        move v12, v13
        goto :check_new_screen

        :next_screen
        add-int/lit8 v6, v6, 0x1
        goto :screen_loop

        :check_new_screen
        if-gez v12, :persist_folder
        invoke-virtual {v2}, Lcom/android/launcher3/Launcher;->getModel()Lcom/android/launcher3/LauncherModel;
        move-result-object v0
        invoke-virtual {v0}, Lcom/android/launcher3/LauncherModel;->getModelDbController()Lcom/android/launcher3/model/ModelDbController;
        move-result-object v0
        invoke-virtual {v0}, Lcom/android/launcher3/model/ModelDbController;->getNewScreenId()I
        move-result v12
        const/4 v0, 0x0
        aput v0, v11, v0
        const/4 v1, 0x1
        aput v0, v11, v1

        :persist_folder
        invoke-virtual {v2}, Lcom/android/launcher3/Launcher;->getModelWriter()Lcom/android/launcher3/model/ModelWriter;
        move-result-object v9
        move-object v10, v3
        const/4 v0, 0x0
        aget v13, v11, v0
        const/4 v0, 0x1
        aget v14, v11, v0
        const/16 v11, $CONTAINER_DESKTOP
        invoke-virtual/range {v9 .. v14}, Lcom/android/launcher3/model/ModelWriter;->addItemToDatabase(${ITEM_INFO_TYPE}IIII)V

        iget v11, v3, $ITEM_INFO_TYPE->id:I
        invoke-virtual {v4}, Ljava/util/ArrayList;->size()I
        move-result v5
        const/4 v6, 0x0

        :attach_loop
        if-ge v6, v5, :attach_done
        invoke-virtual {v4, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
        move-result-object v10
        check-cast v10, $ITEM_INFO_TYPE
        const/4 v12, 0x0
        rem-int/lit8 v13, v6, 0x4
        div-int/lit8 v14, v6, 0x4
        invoke-virtual/range {v9 .. v14}, Lcom/android/launcher3/model/ModelWriter;->updateItemInfoProps(${ITEM_INFO_TYPE}IIII)V
        invoke-virtual {v3, v10}, $FOLDER_INFO_TYPE->add($ITEM_INFO_TYPE)V
        add-int/lit8 v6, v6, 0x1
        goto :attach_loop

        :attach_done
        invoke-virtual {v9, v4}, Lcom/android/launcher3/model/ModelWriter;->addItemsToDatabase(Ljava/util/List;)V
        invoke-static {v3}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
        move-result-object v0
        invoke-virtual {v2, v0}, Lcom/android/launcher3/Launcher;->bindItemsAdded(Ljava/util/List;)V

        invoke-virtual {v2}, Lcom/android/launcher3/Launcher;->getStateManager()Lcom/android/launcher3/statemanager/StateManager;
        move-result-object v0
        if-eqz v0, :done
        sget-object v1, Lcom/android/launcher3/LauncherState;->NORMAL:Lcom/android/launcher3/LauncherState;
        invoke-virtual {v0, v1}, Lcom/android/launcher3/statemanager/StateManager;->goToState(Lcom/android/launcher3/statemanager/BaseState;)V

        :done
        const/4 v0, 0x1
        return v0
    """.trimIndent()

    implementation!!.addInstructions(0, smali.toInstructions(this))
}

private fun findPopupMethod(classDef: ClassDef): Pair<ClassDef, Method>? {
    val method = classDef.methods.firstOrNull { m ->
        val insns = m.implementation?.instructions ?: return@firstOrNull false
        var hasInstanceOfFolder = false
        var hasMInfo = false
        var hasSingletonList = false
        var hasPopupShow = false
        for (insn in insns) {
            when {
                insn.opcode == Opcode.INSTANCE_OF &&
                    ((insn as? ReferenceInstruction)?.reference?.toString() == FOLDER_ICON_TYPE) ->
                    hasInstanceOfFolder = true
                insn.fieldRefOrNull() == FOLDER_ICON_MINFO_FIELD ->
                    hasMInfo = true
                insn.methodRefOrNull() == SINGLETON_LIST_METHOD ->
                    hasSingletonList = true
                insn.methodRefOrNull() == OPTIONS_POPUP_SHOW_METHOD ||
                    insn.methodRefOrNull() == "Lapp/morphe/extension/lawnchair/DrawerFolderActionsHelper;->showFolderPopup(Lcom/android/launcher3/views/ActivityContext;Landroid/graphics/RectF;Ljava/util/List;Z)$OPTIONS_POPUP_TYPE" ->
                    hasPopupShow = true
            }
        }
        hasInstanceOfFolder && hasMInfo && hasSingletonList && hasPopupShow
    } ?: return null
    return classDef to method
}

private data class OptionInitRegs(val optionReg: Int, val launcherReg: Int, val listenerReg: Int)

private fun extractOptionInitRegs(insn: Instruction): OptionInitRegs {
    return when (insn) {
        is RegisterRangeInstruction -> {
            // {this, context, labelRes, iconRes, eventId, clickListener}
            val start = insn.startRegister
            if (insn.registerCount != 6) {
                throw PatchException("Unexpected OptionItem.<init>/range register count: ${insn.registerCount}")
            }
            OptionInitRegs(
                optionReg = start,
                launcherReg = start + 1,
                listenerReg = start + 5,
            )
        }
        else -> throw PatchException("Unexpected OptionItem.<init> instruction format: ${insn.opcode}")
    }
}

private fun receiverRegOf(insn: Instruction): Int = when (insn) {
    is FiveRegisterInstruction -> insn.registerC
    is RegisterRangeInstruction -> insn.startRegister
    else -> throw PatchException("Unexpected invoke-direct instruction format: ${insn.opcode}")
}

private fun Instruction.fieldRefOrNull(): String? {
    if (opcode != Opcode.IGET_OBJECT) return null
    return ((this as? ReferenceInstruction)?.reference as? FieldReference)?.toString()
}

private fun Instruction.methodRefOrNull(): String? {
    if (opcode != Opcode.INVOKE_DIRECT &&
        opcode != Opcode.INVOKE_DIRECT_RANGE &&
        opcode != Opcode.INVOKE_STATIC &&
        opcode != Opcode.INVOKE_STATIC_RANGE
    ) {
        return null
    }
    return ((this as? ReferenceInstruction)?.reference as? MethodReference)?.toString()
}
