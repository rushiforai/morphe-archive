package app.morphe.patches.bare.immersive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction23x
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val immersiveApplyFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
        if (method.parameterTypes.size != 1 || !method.parameterTypes[0].startsWith("L")) {
            return@Fingerprint false
        }

        val staticTypes = classDef.staticFields.map { it.type }.toSet()
        if ("Z" !in staticTypes ||
            "Ljava/util/Set;" !in staticTypes ||
            "Ljava/util/WeakHashMap;" !in staticTypes
        ) {
            return@Fingerprint false
        }

        val insns = method.implementation?.instructions ?: return@Fingerprint false
        var hasOwnFlagRead = false
        var hasOwnMapRead = false
        var hasContainsKey = false
        var hasGetWindow = false
        var hasIntegerValueOf = false

        for (insn in insns) {
            when (insn.opcode) {
                Opcode.SGET_BOOLEAN -> {
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass == classDef.type && ref.type == "Z") {
                        hasOwnFlagRead = true
                    }
                }

                Opcode.SGET_OBJECT -> {
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass == classDef.type && ref.type == "Ljava/util/WeakHashMap;") {
                        hasOwnMapRead = true
                    }
                }

                Opcode.INVOKE_VIRTUAL -> {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    when {
                        ref.definingClass == "Ljava/util/WeakHashMap;" && ref.name == "containsKey" ->
                            hasContainsKey = true
                        ref.definingClass == "Landroid/app/Activity;" && ref.name == "getWindow" ->
                            hasGetWindow = true
                    }
                }

                Opcode.INVOKE_STATIC -> {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.definingClass == "Ljava/lang/Integer;" && ref.name == "valueOf") {
                        hasIntegerValueOf = true
                    }
                }

                else -> {}
            }
        }
        hasOwnFlagRead && hasOwnMapRead && hasContainsKey && hasGetWindow && hasIntegerValueOf
    },
)

private val displayCutoutUpdateFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        if (AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
        if (method.parameterTypes.isNotEmpty()) return@Fingerprint false
        val insns = method.implementation?.instructions ?: return@Fingerprint false

        var hasUserInteractable = false
        var hasCutoutModePut = false

        for (insn in insns) {
            when (insn.opcode) {
                Opcode.INVOKE_INTERFACE -> {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.definingClass == "Lorg/chromium/chrome/browser/tab/Tab;" &&
                        ref.name == "isUserInteractable"
                    ) {
                        hasUserInteractable = true
                    }
                }

                Opcode.IPUT -> {
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                        ref.name == "layoutInDisplayCutoutMode"
                    ) {
                        hasCutoutModePut = true
                    }
                }

                else -> {}
            }
        }
        hasUserInteractable && hasCutoutModePut
    },
)

private val appMenuShowFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        if (AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
        val insns = method.implementation?.instructions ?: return@Fingerprint false

        var hasMenuCardPref = false
        var hasShowAtLocation = false
        var hasSetAnimStyle = false

        for (insn in insns) {
            when (insn.opcode) {
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                    val ref = (insn as ReferenceInstruction).reference as StringReference
                    if (ref.string == "Bare.Appearance.MenuCard") hasMenuCardPref = true
                }

                Opcode.INVOKE_VIRTUAL -> {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.definingClass == "Landroid/widget/PopupWindow;") {
                        if (ref.name == "showAtLocation") hasShowAtLocation = true
                        if (ref.name == "setAnimationStyle") hasSetAnimStyle = true
                    }
                }

                else -> {}
            }
        }
        hasMenuCardPref && hasShowAtLocation && hasSetAnimStyle
    },
)

private val popupGlassDimFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        if (!AccessFlags.STATIC.isSet(method.accessFlags)) return@Fingerprint false
        if (method.parameterTypes.size != 1 || method.parameterTypes[0] != "Landroid/widget/PopupWindow;") {
            return@Fingerprint false
        }
        val insns = method.implementation?.instructions ?: return@Fingerprint false

        var hasGlassPref = false
        var hasDimAmountPut = false
        var hasUpdateViewLayout = false

        for (insn in insns) {
            when (insn.opcode) {
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> {
                    val ref = (insn as ReferenceInstruction).reference as StringReference
                    if (ref.string == "Bare.Glass") hasGlassPref = true
                }

                Opcode.IPUT -> {
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                        ref.name == "dimAmount"
                    ) {
                        hasDimAmountPut = true
                    }
                }

                Opcode.INVOKE_INTERFACE -> {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.definingClass == "Landroid/view/ViewManager;" &&
                        ref.name == "updateViewLayout"
                    ) {
                        hasUpdateViewLayout = true
                    }
                }

                else -> {}
            }
        }
        hasGlassPref && hasDimAmountPut && hasUpdateViewLayout
    },
)

@Suppress("unused")
val immersiveLayoutFixPatch = bytecodePatch(
    name = "Fix immersive status bar layout glitches",
    description = "Prevents display cutout resets in the Tab Switcher and on background resume, " +
        "and extends the 3-dot menu dim backdrop into the cutout area.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        // ---------------------------------------------------------------------
        // Resolve Bare's immersive status bar controller & static enabled flag.
        // ---------------------------------------------------------------------
        val immersiveApplyMethod = immersiveApplyFingerprint.method
        val immersiveClass = immersiveApplyMethod.definingClass
        val applyInsns = immersiveApplyMethod.instructions.toList()
        val immersiveFlagField = applyInsns
            .firstOrNull { insn ->
                insn.opcode == Opcode.SGET_BOOLEAN &&
                    ((insn as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == immersiveClass && it.type == "Z"
                    }
            }
            ?.let { ((it as ReferenceInstruction).reference as FieldReference).name }
            ?: error("Could not resolve immersive enabled flag in $immersiveClass")

        // ---------------------------------------------------------------------
        // 1. DisplayCutoutController (Bugs 1 & 3):
        // Keep layoutInDisplayCutoutMode = ALWAYS (3) instead of dropping to
        // DEFAULT (0) when Tab.isUserInteractable() is false (Tab Switcher /
        // backgrounding). Preserves non-zero modes (e.g. fullscreen SHORT_EDGES)
        // and restores 0 when immersive mode is toggled off.
        // ---------------------------------------------------------------------
        val cutoutMethod = displayCutoutUpdateFingerprint.method
        val cutoutPutIndices = cutoutMethod.instructions.mapIndexedNotNull { idx, insn ->
            if (insn.opcode == Opcode.IPUT) {
                val ref = (insn as ReferenceInstruction).reference as FieldReference
                if (ref.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                    ref.name == "layoutInDisplayCutoutMode"
                ) {
                    idx
                } else {
                    null
                }
            } else {
                null
            }
        }
        check(cutoutPutIndices.isNotEmpty()) { "layoutInDisplayCutoutMode IPUT not found" }

        for (putIdx in cutoutPutIndices.asReversed()) {
            val modeReg = (cutoutMethod.instructions.elementAt(putIdx) as TwoRegisterInstruction).registerA
            cutoutMethod.addInstructionsWithLabels(
                putIdx,
                """
                    if-nez v$modeReg, :immersive_keep_mode_$putIdx
                    sget-boolean v$modeReg, $immersiveClass->$immersiveFlagField:Z
                    if-eqz v$modeReg, :immersive_keep_mode_$putIdx
                    sget v$modeReg, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                    add-int/lit8 v$modeReg, v$modeReg, -0x1e
                    if-ltz v$modeReg, :immersive_restore_zero_$putIdx
                    const/4 v$modeReg, 0x3
                    goto :immersive_keep_mode_$putIdx
                    :immersive_restore_zero_$putIdx
                    const/4 v$modeReg, 0x0
                    :immersive_keep_mode_$putIdx
                """.trimIndent(),
            )
        }

        // ---------------------------------------------------------------------
        // 2. Immersive apply helper window sync (Bug 3):
        // Sync window.attributes.layoutInDisplayCutoutMode immediately after
        // Activity.getWindow() (inside the containsKey guard) so resume/focus
        // passes recover even when supplier.set(3) is a no-op.
        // ---------------------------------------------------------------------
        val getWindowIdx = applyInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let {
                    it.definingClass == "Landroid/app/Activity;" && it.name == "getWindow"
                }
        }
        check(getWindowIdx >= 0 && getWindowIdx + 1 < applyInsns.size) {
            "Activity.getWindow() not found in immersive apply method"
        }
        val moveWindowInsn = applyInsns[getWindowIdx + 1]
        check(moveWindowInsn.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Expected MOVE_RESULT_OBJECT after Activity.getWindow()"
        }
        val windowReg = (moveWindowInsn as OneRegisterInstruction).registerA

        val mapReg = applyInsns.take(getWindowIdx)
            .firstOrNull { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == immersiveClass && it.type == "Ljava/util/WeakHashMap;"
                    }
            }
            ?.let { (it as OneRegisterInstruction).registerA }
            ?: error("WeakHashMap register not found before Activity.getWindow()")

        val localRegCount = immersiveApplyMethod.implementation!!.registerCount - 1
        val freeApplyRegs = (0 until localRegCount.coerceAtMost(16))
            .filter { it != windowReg && it != mapReg }
        check(windowReg < 16 && freeApplyRegs.size >= 2) {
            "Insufficient free local registers after Activity.getWindow() (window=v$windowReg, free=$freeApplyRegs)"
        }
        val lpReg = freeApplyRegs[0]
        val tmpReg = freeApplyRegs[1]

        immersiveApplyMethod.addInstructionsWithLabels(
            getWindowIdx + 2,
            """
                if-eqz v$windowReg, :immersive_sync_done
                sget v$tmpReg, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                add-int/lit8 v$tmpReg, v$tmpReg, -0x1e
                if-ltz v$tmpReg, :immersive_sync_done
                invoke-virtual {v$windowReg}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
                move-result-object v$lpReg
                if-eqz v$lpReg, :immersive_sync_done
                sget-boolean v$tmpReg, $immersiveClass->$immersiveFlagField:Z
                if-eqz v$tmpReg, :immersive_sync_off
                iget v$tmpReg, v$lpReg, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                add-int/lit8 v$tmpReg, v$tmpReg, -0x3
                if-eqz v$tmpReg, :immersive_sync_done
                const/4 v$tmpReg, 0x3
                iput v$tmpReg, v$lpReg, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                invoke-virtual {v$windowReg, v$lpReg}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V
                goto :immersive_sync_done
                :immersive_sync_off
                iget v$tmpReg, v$lpReg, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                add-int/lit8 v$tmpReg, v$tmpReg, -0x3
                if-nez v$tmpReg, :immersive_sync_done
                const/4 v$tmpReg, 0x0
                iput v$tmpReg, v$lpReg, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                invoke-virtual {v$windowReg, v$lpReg}, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V
                :immersive_sync_done
            """.trimIndent(),
        )

        // ---------------------------------------------------------------------
        // 3. Bare bottom card menu PopupWindow (Bug 2A):
        // Applied bottom-to-top to keep instruction indices stable:
        //   3C: Extend PopupWindow WindowManager.LayoutParams into cutout +
        //       clear fitInsetsTypes after showAtLocation (guarded by parent).
        //   3A-2: Zero showAtLocation y-coordinate (Rect.top -> 0).
        //   3B:   Enable PopupWindow.setIsLaidOutInScreen(true) (API 29+).
        //   3A-1: Zero Rect.top when computing MenuCard popup height.
        // ---------------------------------------------------------------------
        val menuShowMethod = appMenuShowFingerprint.method
        val menuInsns = menuShowMethod.instructions.toList()

        val animStyleIdx = menuInsns.indices.firstOrNull { idx ->
            val insn = menuInsns[idx]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
            val ref = (insn as ReferenceInstruction).reference as MethodReference
            if (ref.definingClass != "Landroid/widget/PopupWindow;" || ref.name != "setAnimationStyle") {
                return@firstOrNull false
            }
            ((idx - 6).coerceAtLeast(0) until idx).any { i ->
                menuInsns[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    ((menuInsns[i] as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Landroid/widget/PopupWindow;" && it.name == "setHeight"
                    }
            }
        } ?: error("MenuCard setAnimationStyle call not found in AppMenu show method")

        val popupSetupReg = (menuInsns[animStyleIdx] as FiveRegisterInstruction).registerC

        val topHeightIdx = ((animStyleIdx - 15).coerceAtLeast(0) until animStyleIdx).lastOrNull { i ->
            menuInsns[i].opcode == Opcode.IGET &&
                ((menuInsns[i] as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == "Landroid/graphics/Rect;" && it.name == "top"
                }
        } ?: error("MenuCard Rect.top height read not found")
        val topHeightInsn = menuInsns[topHeightIdx] as TwoRegisterInstruction
        val heightTopReg = topHeightInsn.registerA
        val rectReg = topHeightInsn.registerB
        check(heightTopReg != rectReg) { "Unexpected aliased register on Rect.top height read" }

        val topYIdx = (animStyleIdx + 1..(animStyleIdx + 12).coerceAtMost(menuInsns.lastIndex)).firstOrNull { i ->
            menuInsns[i].opcode == Opcode.IGET &&
                ((menuInsns[i] as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == "Landroid/graphics/Rect;" && it.name == "top"
                }
        } ?: error("MenuCard Rect.top y-coordinate read not found")
        val topYReg = (menuInsns[topYIdx] as TwoRegisterInstruction).registerA

        val leftAputIdx = ((topYIdx - 3).coerceAtLeast(animStyleIdx) until topYIdx).lastOrNull { i ->
            menuInsns[i].opcode == Opcode.APUT
        } ?: error("MenuCard Rect.left APUT not found before Rect.top y read")
        val deadLeftReg = (menuInsns[leftAputIdx] as Instruction23x).registerA
        check(deadLeftReg != topYReg && deadLeftReg < 16) {
            "Cannot reuse dead left register v$deadLeftReg around Rect.top y read"
        }

        val nextAfterAnim = menuInsns[animStyleIdx + 1]
        check(nextAfterAnim.opcode == Opcode.CONST_4) {
            "Expected CONST_4 after setAnimationStyle(0), got ${nextAfterAnim.opcode}"
        }
        val deadAnimTmpReg = (nextAfterAnim as OneRegisterInstruction).registerA
        check(deadAnimTmpReg != popupSetupReg && deadAnimTmpReg < 16) {
            "Cannot reuse temp register v$deadAnimTmpReg after setAnimationStyle"
        }

        val showAtLocationIdx = menuInsns.indices.firstOrNull { i ->
            menuInsns[i].opcode == Opcode.INVOKE_VIRTUAL &&
                ((menuInsns[i] as ReferenceInstruction).reference as MethodReference).let {
                    it.definingClass == "Landroid/widget/PopupWindow;" && it.name == "showAtLocation"
                }
        } ?: error("PopupWindow.showAtLocation not found in AppMenu show method")

        val showInsn = menuInsns[showAtLocationIdx] as FiveRegisterInstruction
        val showPopupReg = showInsn.registerC
        val showParentReg = showInsn.registerD
        val showGravityReg = showInsn.registerE
        val showXReg = showInsn.registerF

        val ifEqzMenuCardIdx = (showAtLocationIdx + 1..(showAtLocationIdx + 5).coerceAtMost(menuInsns.lastIndex))
            .firstOrNull { menuInsns[it].opcode == Opcode.IF_EQZ }
            ?: error("MenuCard null check IF_EQZ not found after showAtLocation")
        val menuCardCtrlReg = (menuInsns[ifEqzMenuCardIdx] as OneRegisterInstruction).registerA

        val showTempRegs = setOf(showPopupReg, showParentReg, showGravityReg, showXReg)
        check(showTempRegs.size == 4 && showTempRegs.all { it < 16 && it != menuCardCtrlReg }) {
            "Unexpected register layout around showAtLocation: $showTempRegs (ctrl=v$menuCardCtrlReg)"
        }

        // 3C: Update MenuCard PopupWindow WindowManager.LayoutParams after showAtLocation.
        menuShowMethod.addInstructionsWithLabels(
            ifEqzMenuCardIdx + 1,
            """
                sget-boolean v$showParentReg, $immersiveClass->$immersiveFlagField:Z
                if-eqz v$showParentReg, :immersive_menu_done
                sget v$showParentReg, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                add-int/lit8 v$showParentReg, v$showParentReg, -0x1e
                if-ltz v$showParentReg, :immersive_menu_done
                invoke-virtual {v$showPopupReg}, Landroid/widget/PopupWindow;->getContentView()Landroid/view/View;
                move-result-object v$showParentReg
                if-eqz v$showParentReg, :immersive_menu_done
                invoke-virtual {v$showParentReg}, Landroid/view/View;->getRootView()Landroid/view/View;
                move-result-object v$showParentReg
                if-eqz v$showParentReg, :immersive_menu_done
                invoke-virtual {v$showParentReg}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v$showXReg
                if-eqz v$showXReg, :immersive_menu_done
                invoke-virtual {v$showParentReg}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                move-result-object v$showPopupReg
                instance-of v$showXReg, v$showPopupReg, Landroid/view/WindowManager${'$'}LayoutParams;
                if-eqz v$showXReg, :immersive_menu_done
                check-cast v$showPopupReg, Landroid/view/WindowManager${'$'}LayoutParams;
                const/4 v$showXReg, 0x3
                iput v$showXReg, v$showPopupReg, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                const/4 v$showXReg, 0x0
                invoke-virtual {v$showPopupReg, v$showXReg}, Landroid/view/WindowManager${'$'}LayoutParams;->setFitInsetsTypes(I)V
                invoke-virtual {v$showParentReg}, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v$showXReg
                const-class v$showGravityReg, Landroid/view/WindowManager;
                invoke-virtual {v$showXReg, v$showGravityReg}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v$showXReg
                check-cast v$showXReg, Landroid/view/WindowManager;
                if-eqz v$showXReg, :immersive_menu_done
                invoke-interface {v$showXReg, v$showParentReg, v$showPopupReg}, Landroid/view/ViewManager;->updateViewLayout(Landroid/view/View;Landroid/view/ViewGroup${'$'}LayoutParams;)V
                :immersive_menu_done
            """.trimIndent(),
        )

        // 3A-2: Zero MenuCard y-offset when immersive mode is active.
        menuShowMethod.addInstructionsWithLabels(
            topYIdx + 1,
            """
                sget-boolean v$deadLeftReg, $immersiveClass->$immersiveFlagField:Z
                if-eqz v$deadLeftReg, :immersive_top_y_done
                const/4 v$topYReg, 0x0
                :immersive_top_y_done
            """.trimIndent(),
        )

        // 3B: Allow PopupWindow layout in screen coordinates before showAtLocation (API 29+).
        menuShowMethod.addInstructionsWithLabels(
            animStyleIdx + 1,
            """
                sget-boolean v$deadAnimTmpReg, $immersiveClass->$immersiveFlagField:Z
                if-eqz v$deadAnimTmpReg, :immersive_skip_in_screen
                sget v$deadAnimTmpReg, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                add-int/lit8 v$deadAnimTmpReg, v$deadAnimTmpReg, -0x1d
                if-ltz v$deadAnimTmpReg, :immersive_skip_in_screen
                const/4 v$deadAnimTmpReg, 0x1
                invoke-virtual {v$popupSetupReg, v$deadAnimTmpReg}, Landroid/widget/PopupWindow;->setIsLaidOutInScreen(Z)V
                :immersive_skip_in_screen
            """.trimIndent(),
        )

        // 3A-1: Zero Rect.top when computing MenuCard popup height.
        menuShowMethod.addInstructionsWithLabels(
            topHeightIdx + 1,
            """
                if-eqz v$heightTopReg, :immersive_top_h_done
                sget-boolean v$heightTopReg, $immersiveClass->$immersiveFlagField:Z
                if-eqz v$heightTopReg, :immersive_top_h_restore
                const/4 v$heightTopReg, 0x0
                goto :immersive_top_h_done
                :immersive_top_h_restore
                iget v$heightTopReg, v$rectReg, Landroid/graphics/Rect;->top:I
                :immersive_top_h_done
            """.trimIndent(),
        )

        // ---------------------------------------------------------------------
        // 4. Standard Chrome dropdown glass dim helper (Bug 2B):
        // Extend dim/blur backdrop into the display cutout when immersive mode
        // is active (method already guards Build.VERSION.SDK_INT >= 31).
        // ---------------------------------------------------------------------
        val glassDimMethod = popupGlassDimFingerprint.method
        val updateLayoutIdx = glassDimMethod.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_INTERFACE &&
                ((insn as ReferenceInstruction).reference as MethodReference).let {
                    it.definingClass == "Landroid/view/ViewManager;" && it.name == "updateViewLayout"
                }
        }
        check(updateLayoutIdx >= 0) { "updateViewLayout not found in glass dim helper" }

        val updateInsn = glassDimMethod.instructions.elementAt(updateLayoutIdx) as FiveRegisterInstruction
        val wmReg = updateInsn.registerC
        val rootViewReg = updateInsn.registerD
        val lpRegGlass = updateInsn.registerE
        val glassRegCount = glassDimMethod.implementation!!.registerCount
        val freeTmpReg = (0 until glassRegCount.coerceAtMost(16))
            .firstOrNull { it != wmReg && it != rootViewReg && it != lpRegGlass }
            ?: error("No free register before updateViewLayout in glass dim helper")

        glassDimMethod.addInstructionsWithLabels(
            updateLayoutIdx,
            """
                sget-boolean v$freeTmpReg, $immersiveClass->$immersiveFlagField:Z
                if-eqz v$freeTmpReg, :immersive_dropdown_skip
                const/4 v$freeTmpReg, 0x3
                iput v$freeTmpReg, v$lpRegGlass, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                :immersive_dropdown_skip
            """.trimIndent(),
        )
    }
}
