package dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val KEYBOARD = "Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;"
private const val VIEW_DEF = "Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;"
private const val MOTION = "[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef\$MotionEventHandlerInfo;"
private const val POPUP = "Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;"
private const val ICON = "Lcom/google/android/libraries/inputmethod/widgets/NonLinearScaleImageView;"
private const val BAR = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;"
private const val VIEW = "Landroid/view/View;"
private const val PRIVATE_FINAL = 0x12
private const val LEGACY_BAR_THEME = 0x7f150009
private const val MODERN_BAR_THEME = 0x7f150008

internal val gboardAccessPointsMenu1853Patch = bytecodePatch(description = "還原1853工具選單樣式、下次開啟快取、全鍵盤與拖曳圖示。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        val bind = GboardMethodTarget("Lmwv;", "k", listOf("Lmsx;"), "V").resolve(this)
        val open = GboardMethodTarget("Lmwv;", "F", emptyList(), "V").resolve(this)
        val updateList = GboardMethodTarget("Lmwv;", "E", listOf("Ljava/util/List;"), "V").resolve(this)
        val barInit = GboardMethodTarget(BAR, "h", emptyList(), "V").resolve(this)
        val native = GboardMethodTarget(KEYBOARD, "F", listOf(VIEW_DEF, "Lpmb;"), "Lpmc;").resolve(this)
        val drag = GboardMethodTarget("Lmxb;", "y", listOf("Ljava/lang/String;", "Z"), "V").resolve(this)
        val inflate = GboardMethodTarget(POPUP, "onFinishInflate", emptyList(), "V").resolve(this)
        val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
        check(listOf(bind, open, updateList, barInit, drag).all { it.accessFlags == publicFinal } &&
            native.accessFlags == PRIVATE_FINAL && inflate.accessFlags == (AccessFlags.PROTECTED.value or AccessFlags.FINAL.value))
        requireMenuPanelCleanup(mutableClass("Lmte;"), mutableClass("Lmtc;"))
        listOf(
            GboardMethodTarget("Lpms;", "f", listOf("I"), "V"), GboardMethodTarget(ICON, "<init>", listOf("Landroid/content/Context;"), "V"),
            GboardMethodTarget(VIEW_DEF, "<init>", listOf("I", "Lqcl;", "Z", "I", "Z", "Z", "Lqck;", "Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;", MOTION), "V"),
            GboardMethodTarget(BAR, "q", listOf("Z"), "V"), GboardMethodTarget(BAR, "k", listOf("I"), "Lmtr;"),
            GboardMethodTarget(BAR, "l", emptyList(), "V"), GboardMethodTarget(BAR, "m", listOf("Ljava/util/List;"), "V"),
            GboardMethodTarget("Lmyh;", "h", listOf("Z"), "Z"), GboardMethodTarget("Lmyh;", "j", listOf("Z"), "V"),
            GboardMethodTarget("Lmzb;", "a", emptyList(), "V"), GboardMethodTarget("Lmwv;", "o", listOf("Z"), "V"),
            GboardMethodTarget("Lmxb;", "L", listOf("Z"), "V"),
        ).forEach { it.resolve(this) }
        listOf("ae" to listOf("Z") to "Z", "T" to emptyList<String>() to "V", "Z" to emptyList<String>() to "V")
            .forEach { (np, r) -> check(GboardMethodTarget(BAR, np.first, np.second, r).resolve(this).accessFlags == PRIVATE_FINAL) }
        listOf(
            Triple("Lmwv;", "e", "Lpms;"), Triple("Lmwv;", "j", "Lmtb;"), Triple("Lmwv;", "p", "Z"), Triple("Lmwv;", "r", "Z"),
            Triple("Lmwv;", "s", "Z"), Triple("Lmwv;", "z", "Z"), Triple("Lmsm;", "a", "Lmsx;"),
            Triple("Lmwv;", "k", "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"),
            Triple("Lmwv;", "l", "Lmte;"), Triple("Lpms;", "k", "I"), Triple("Lmvp;", "d", "Z"), Triple("Lqcl;", "b", "Lqcl;"),
            Triple(POPUP, "a", "F"), Triple(POPUP, "d", VIEW), Triple(POPUP, "e", "Lmvu;"),
            Triple(BAR, "F", "Z"), Triple(BAR, "o", "Lmzb;"), Triple(BAR, "c", "Lmzq;"), Triple(BAR, "n", "Landroid/view/ContextThemeWrapper;"),
            Triple(BAR, "d", "I"), Triple(BAR, "s", "I"), Triple("Lmzb;", "b", "Z"), Triple("Lmzb;", "c", "Z"),
        ).forEach { (c, n, t) -> GboardFieldTarget(c, n, t).resolve(this) }
        listOf("I", "Lqcl;", "Z", "I", "Z", "Z", "Lqck;", "Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;", MOTION).forEachIndexed { i, t ->
            check(GboardFieldTarget(VIEW_DEF, ('a' + i).toString(), t).resolve(this).accessFlags == publicFinal)
        }
        requireMenu1853Shape(bind, open, native, drag, inflate)
        requireMenu1853BarShape(barInit, updateList)
        mutableClass(BAR).addHelperMethodIfMissing("morpheSyncMenuStyle", listOf("Z", "Z"), "V", publicFinal, 7, barSyncMenuStyleBody())
        mutableClass("Lmwv;").apply {
            addHelperMethodIfMissing("morpheSyncBarStyle", emptyList(), "V", PRIVATE_FINAL, 5, controllerSyncBarStyleBody())
            addHelperMethodIfMissing("morpheRefreshMenuBody", emptyList(), "V", PRIVATE_FINAL, 5, menuRefreshBody())
        }
        mutableClass("Lpms;").addHelperMethodIfMissing("morpheMenuBodyId", emptyList(), "I", publicFinal, 2, "iget v0, p0, Lpms;->k:I\nreturn v0")
        mutableClass(KEYBOARD).addHelperMethodIfMissing("morpheMenuViewDef", listOf(VIEW_DEF), VIEW_DEF, PRIVATE_FINAL, 12, menuViewDefBody())
        barInit.applyMenu1853BarInit(); bind.applyMenu1853Bind()
        updateList.addInstructions(0, "invoke-direct {p0}, Lmwv;->morpheSyncBarStyle()V")
        open.addInstructions(0, "invoke-direct {p0}, Lmwv;->morpheRefreshMenuBody()V")
        native.addInstructions(0, "invoke-direct {p0, p1}, $KEYBOARD->morpheMenuViewDef($VIEW_DEF)$VIEW_DEF\nmove-result-object p1")
        drag.applyMenu1853Drag()
        val popup = mutableClass(POPUP)
        val stockInflate = ImmutableMethod(inflate.definingClass, "morpheStockMenuInflate", inflate.parameters, inflate.returnType, PRIVATE_FINAL, inflate.annotations, inflate.hiddenApiRestrictions, inflate.implementation).toMutable()
        check(popup.methods.remove(inflate) && popup.methods.add(stockInflate))
        popup.addHelperMethodIfMissing("onFinishInflate", emptyList(), "V", AccessFlags.PROTECTED.value or AccessFlags.FINAL.value, 5, menuInflateBody())
    }
}

internal fun requireMenuPanelCleanup(panelInterface: MutableClass, declaringInterface: MutableClass): MutableMethod {
    val ifFlags = AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value
    check(panelInterface.type == "Lmte;" && panelInterface.accessFlags == ifFlags) { "Expected exact1853 public abstract menu panel interface mte" }
    check("Lmtc;" in panelInterface.interfaces) { "mte must inherit the exact mtc cleanup contract" }
    check(declaringInterface.type == "Lmtc;" && declaringInterface.accessFlags == ifFlags) { "Expected exact1853 public abstract cleanup declaring interface mtc" }
    return GboardMethodTarget("Lmtc;", "l", emptyList(), "V").resolve(declaringInterface).also {
        check(it.accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value)) { "mtc.l must remain public abstract instance ()V" }
    }
}

internal fun requireMenu1853Shape(bind: MutableMethod, open: MutableMethod, native: MutableMethod, drag: MutableMethod, inflate: MutableMethod) {
    val (bIns, oIns, dIns, iIns) = listOf(bind, open, drag, inflate).map { it.implementation!!.instructions }
    check(bind.implementation!!.registerCount == 2 && open.implementation!!.registerCount == 12 && native.implementation!!.registerCount == 10 &&
        drag.implementation!!.registerCount == 19 && inflate.implementation!!.registerCount == 3)
    check(bIns.count { it.isMethodReference("Lpms;->f(I)V") } == 1 && bIns.count { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0b070d } == 1)
    check(oIns.any { it.isFieldReference("Lmwv;->p:Z") } && oIns.any { it.isFieldReference("Lmwv;->r:Z") })
    check(dIns.count { it.isFieldReference("Lmvp;->d:Z") } == 1 && dIns.count { it.isFieldReference("$POPUP->a:F") } == 1)
    check(iIns.count { it.isMethodReference("Lmvu;-><init>($VIEW)V") } == 1)
    val selectBody = RuntimeAbiCatalog.abi(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_SELECT_BODY).reference
    listOf(bind, open, native, drag, inflate).forEach { m ->
        check(m.implementation!!.instructions.none { it.isMethodReference(selectBody) || it.isMethodReference("Lmwv;->morpheRefreshMenuBody()V") }) {
            "Refusing partially/repeatedly transformed1853 menu group"
        }
    }
}

internal fun requireMenu1853BarShape(barInit: MutableMethod, updateList: MutableMethod) {
    val barInsns = barInit.implementation!!.instructions
    check(barInit.implementation!!.registerCount == 5 && updateList.implementation!!.registerCount == 7 && barInsns.any { it.isFieldReference("$BAR->F:Z") } &&
        barInsns.count { (it as? NarrowLiteralInstruction)?.narrowLiteral == LEGACY_BAR_THEME } == 1 &&
        barInsns.count { (it as? NarrowLiteralInstruction)?.narrowLiteral == MODERN_BAR_THEME } == 1 &&
        updateList.implementation!!.instructions.any { it.isFieldReference("Lmwv;->j:Lmtb;") })
    val wantsLegacy = RuntimeAbiCatalog.abi(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_WANTS_LEGACY).reference
    listOf(barInit, updateList).forEach { m ->
        check(m.implementation!!.instructions.none { it.isMethodReference(wantsLegacy) || it.isMethodReference("Lmwv;->morpheSyncBarStyle()V") }) {
            "Refusing partially/repeatedly transformed1853 menu bar group"
        }
    }
}

internal fun MutableMethod.applyMenu1853BarInit() = addInstructionsWithLabels(
    0, "${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_WANTS_LEGACY, "")}\nmove-result v0\nif-eqz v0, :morphe_modern_bar\nreturn-void",
    ExternalLabel("morphe_modern_bar", implementation!!.instructions.first()),
)

internal fun MutableMethod.applyMenu1853Bind() {
    val insns = implementation!!.instructions
    val idx = insns.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x7f0b070d }.also { check(it >= 0) }
    val reg = (insns[idx] as OneRegisterInstruction).registerA
    addInstructions(idx + 1, "${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_SELECT_BODY, "v$reg")}\nmove-result v$reg")
}

internal fun MutableMethod.applyMenu1853Drag() {
    val scale = implementation!!.instructions.indexOfFirst { it.isFieldReference("$POPUP->a:F") }
    (implementation!!.instructions[scale] as TwoRegisterInstruction).also { check(it.registerA == 15 && it.registerB == 1) }
    addInstructions(scale + 1, "${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_DRAG_SCALE, "v1, v15")}\nmove-result v15")
    val mode = implementation!!.instructions.indexOfFirst { it.isFieldReference("Lmvp;->d:Z") }
    (implementation!!.instructions[mode] as TwoRegisterInstruction).also { check(it.registerA == 10 && it.registerB == 0) }
    addInstructions(mode + 1, "${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_DRAG_MODE, "v1, v10")}\nmove-result v10")
}

internal fun barSyncMenuStyleBody(): String = """
    iget-boolean v0, p0, $BAR->F:Z
    if-eq v0, p1, :same_mode
    if-nez p1, :skip_exit_edit
    const/4 v0, 0x0
    invoke-direct {p0, v0}, $BAR->ae(Z)Z
    move-result v0
    if-eqz v0, :skip_exit_edit
    invoke-direct {p0}, $BAR->T()V
    :skip_exit_edit
    iput-boolean p1, p0, $BAR->F:Z
    iget-object v0, p0, $BAR->o:Lmzb;
    iget-object v1, p0, $BAR->c:Lmzq;
    if-eqz p1, :set_legacy_flags
    iget-boolean v2, v0, Lmzb;->c:Z
    move v3, v2
    goto :apply_flags
    :set_legacy_flags
    move v2, p2
    const/4 v3, 0x0
    :apply_flags
    invoke-virtual {v1, v2}, Lmyh;->h(Z)Z
    invoke-virtual {v1, v3}, Lmyh;->j(Z)V
    iget-object v1, p0, $BAR->n:Landroid/view/ContextThemeWrapper;
    if-eqz p1, :set_legacy_theme
    const v2, $MODERN_BAR_THEME
    goto :apply_theme
    :set_legacy_theme
    const v2, $LEGACY_BAR_THEME
    :apply_theme
    invoke-virtual {v1, v2}, Landroid/view/ContextThemeWrapper;->setTheme(I)V
    invoke-virtual {v0}, Lmzb;->a()V
    iput-boolean p1, v0, Lmzb;->b:Z
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
    iget v1, p0, $BAR->d:I
    const/4 v2, 0x0
    :collect_loop
    if-ge v2, v1, :collect_done
    invoke-virtual {p0, v2}, $BAR->k(I)Lmtr;
    move-result-object v3
    if-eqz v3, :collect_next
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :collect_next
    add-int/lit8 v2, v2, 0x1
    goto :collect_loop
    :collect_done
    invoke-virtual {p0}, $BAR->l()V
    invoke-virtual {p0}, $BAR->getChildCount()I
    move-result v1
    iget v2, p0, $BAR->s:I
    sub-int/2addr v1, v2
    if-lez v1, :skip_remove
    const/4 v2, 0x0
    invoke-virtual {p0, v2, v1}, $BAR->removeViews(II)V
    :skip_remove
    invoke-virtual {p0, v0}, $BAR->m(Ljava/util/List;)V
    invoke-direct {p0}, $BAR->Z()V
    return-void
    :same_mode
    if-nez p1, :done
    invoke-virtual {p0, p2}, $BAR->q(Z)V
    :done
    return-void
""".trimIndent()

internal fun controllerSyncBarStyleBody(): String = """
    iget-object v0, p0, Lmwv;->j:Lmtb;
    instance-of v1, v0, $BAR
    if-eqz v1, :done
    check-cast v0, $BAR
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_WANTS_LEGACY, "")}
    move-result v1
    xor-int/lit8 v1, v1, 0x1
    if-nez v1, :sync_bar
    iget-boolean v2, p0, Lmwv;->s:Z
    if-eqz v2, :sync_bar
    iget-object v2, p0, Lmsm;->a:Lmsx;
    instance-of v3, v2, Lmxb;
    if-eqz v3, :fallback_exit_edit
    check-cast v2, Lmxb;
    const/4 v3, 0x0
    invoke-virtual {v2, v3}, Lmxb;->L(Z)V
    goto :sync_bar
    :fallback_exit_edit
    const/4 v3, 0x0
    invoke-virtual {p0, v3}, Lmwv;->o(Z)V
    :sync_bar
    iget-boolean v2, p0, Lmwv;->z:Z
    invoke-virtual {v0, v1, v2}, $BAR->morpheSyncMenuStyle(ZZ)V
    :done
    return-void
""".trimIndent()

internal fun menuRefreshBody(): String = """
    iget-boolean v0, p0, Lmwv;->p:Z
    if-nez v0, :done
    invoke-direct {p0}, Lmwv;->morpheSyncBarStyle()V
    iget-boolean v0, p0, Lmwv;->r:Z
    if-nez v0, :done
    iget-object v0, p0, Lmwv;->e:Lpms;
    invoke-virtual {v0}, Lpms;->morpheMenuBodyId()I
    move-result v1
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_SELECT_BODY, "v1")}
    move-result v2
    if-eq v1, v2, :done
    iget-object v3, p0, Lmwv;->l:Lmte;
    :try_start
    invoke-virtual {v0, v2}, Lpms;->f(I)V
    if-eqz v3, :try_end
    invoke-interface {v3}, Lmte;->l()V
    :try_end
    const/4 v0, 0x0
    iput-object v0, p0, Lmwv;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;
    iput-object v0, p0, Lmwv;->l:Lmte;
    :done
    return-void
    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :cleanup
    :cleanup
    move-exception v1
    const/4 v0, 0x0
    iput-object v0, p0, Lmwv;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;
    iput-object v0, p0, Lmwv;->l:Lmte;
    throw v1
""".trimIndent()

internal fun menuViewDefBody(): String = """
    if-eqz p1, :unchanged
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v0
    const-class v1, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;
    if-ne v0, v1, :unchanged
    iget-object v0, p1, $VIEW_DEF->b:Lqcl;
    sget-object v1, Lqcl;->b:Lqcl;
    if-ne v0, v1, :unchanged
    iget v0, p1, $VIEW_DEF->d:I
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_SELECT_KEYBOARD_LAYOUT, "v0")}
    move-result v4
    if-eq v0, v4, :unchanged
    new-instance v0, $VIEW_DEF
    iget v1, p1, $VIEW_DEF->a:I
    iget-object v2, p1, $VIEW_DEF->b:Lqcl;
    iget-boolean v3, p1, $VIEW_DEF->c:Z
    iget-boolean v5, p1, $VIEW_DEF->e:Z
    iget-boolean v6, p1, $VIEW_DEF->f:Z
    iget-object v7, p1, $VIEW_DEF->g:Lqck;
    iget-object v8, p1, $VIEW_DEF->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;
    iget-object v9, p1, $VIEW_DEF->i:$MOTION
    invoke-direct/range {v0 .. v9}, $VIEW_DEF-><init>(ILqcl;ZIZZLqck;Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;$MOTION)V
    return-object v0
    :unchanged
    return-object p1
""".trimIndent()

internal fun menuInflateBody(): String = """
    iget-object v2, p0, $POPUP->d:$VIEW
    iget-object v3, p0, $POPUP->e:Lmvu;
    :prepare_start
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_WANTS_LEGACY, "")}
    move-result v0
    if-eqz v0, :prepare_end
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    new-instance v1, $ICON
    invoke-direct {v1, v0}, $ICON-><init>(Landroid/content/Context;)V
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_PREPARE_DRAG, "p0, v1")}
    :prepare_end
    goto :stock_start
    .catch Ljava/lang/Throwable; {:prepare_start .. :prepare_end} :prepare_failed
    :prepare_failed
    move-exception v0
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_ROLLBACK_DRAG, "p0")}
    :stock_start
    invoke-direct {p0}, $POPUP->morpheStockMenuInflate()V
    :stock_end
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_COMPLETE_DRAG, "p0")}
    return-void
    .catch Ljava/lang/Throwable; {:stock_start .. :stock_end} :stock_failed
    :stock_failed
    move-exception v0
    ${RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_ROLLBACK_DRAG, "p0")}
    iput-object v2, p0, $POPUP->d:$VIEW
    iput-object v3, p0, $POPUP->e:Lmvu;
    throw v0
""".trimIndent()
