package app.morphe.patches.bare.toolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x

// Tunable gesture parameters.
private const val SWIPE_THRESHOLD_DP = 44f    // Vertical drag distance required to hide/show.
private const val HORIZONTAL_LOCK_DP = 18f    // Sideways slop before locking out horizontal swipes.
private const val EXTRA_HIDE_PADDING_DP = 12f // Extra off-screen clearance for pill elevation/shadow.
private const val ANIM_DURATION_MS = 200L     // Hide/show slide animation duration (ms).

private const val TOOLBAR_CONTROL_CONTAINER =
    "Lorg/chromium/chrome/browser/toolbar/top/ToolbarControlContainer;"
private const val COMPOSITOR_VIEW_HOLDER =
    "Lorg/chromium/chrome/browser/compositor/CompositorViewHolder;"
private const val INPUT_TRANSFER_HANDLER =
    "Lorg/chromium/content_public/browser/InputTransferHandler;"

private const val TOOLBAR_REF_FIELD = "morpheSwipeToolbarRef"
private const val SWIPE_STATE_FIELD = "morpheSwipeState"
private const val REGISTER_TOOLBAR_METHOD = "morpheSwipeRegisterToolbar"
private const val ON_TOUCH_METHOD = "morpheSwipeOnTouch"

private fun Float.toSmaliHex(): String =
    "0x" + java.lang.Float.floatToRawIntBits(this).toUInt().toString(16)

private fun Instruction.firstInvokeArgRegister(): Int = when (this) {
    is FiveRegisterInstruction -> registerC
    is RegisterRangeInstruction -> startRegister
    else -> throw PatchException("Unexpected invoke instruction format: $opcode")
}

private fun MutableMethod.thisParamRegister(): Int {
    val impl = implementation ?: throw PatchException("$definingClass->$name has no implementation.")
    val paramWords = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    return impl.registerCount - paramWords - 1
}

private fun invokeStatic1(reg: Int, methodSmali: String): String =
    if (reg <= 15) {
        "invoke-static { v$reg }, $methodSmali"
    } else {
        "invoke-static/range { v$reg .. v$reg }, $methodSmali"
    }

private fun invokeStatic2(reg1: Int, reg2: Int, methodSmali: String): String =
    if (reg1 <= 15 && reg2 <= 15) {
        "invoke-static { v$reg1, v$reg2 }, $methodSmali"
    } else if (reg2 == reg1 + 1) {
        "invoke-static/range { v$reg1 .. v$reg2 }, $methodSmali"
    } else {
        throw PatchException("Non-contiguous high registers (v$reg1, v$reg2) for $methodSmali.")
    }

@Suppress("unused")
val swipeHideAddressBarPatch = patch(
    name = "Swipe to hide bottom address bar",
    description = "Hides the bottom address bar on an upward finger swipe and restores it on a downward swipe across all pages, including unscrollable pages and nested scrollers.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        // 1. Keep webpage touch gestures on the Browser Java input path by declining
        //    Android 15+ InputVizard handoffs to Viz so CompositorViewHolder sees ACTION_MOVE.
        val inputTransferClass = mutableClassDefBy(INPUT_TRANSFER_HANDLER)

        val maybeTransferMethod = inputTransferClass.methods.firstOrNull {
            it.name == "maybeTransferInputToViz" &&
                it.parameterTypes == listOf("I") &&
                it.returnType == "I"
        } ?: throw PatchException("maybeTransferInputToViz(I)I not found in $INPUT_TRANSFER_HANDLER.")
        maybeTransferMethod.addInstructions(
            0,
            """
                const/4 v0, 0x4
                return v0
            """.trimIndent(),
        )

        inputTransferClass.methods.firstOrNull {
            it.name == "transferInputToViz" &&
                it.parameterTypes == listOf("I") &&
                it.returnType == "I"
        }?.addInstructions(
            0,
            """
                const/16 v0, 0x8
                return v0
            """.trimIndent(),
        )

        val holderClass = mutableClassDefBy(COMPOSITOR_VIEW_HOLDER)

        // 2. Add static WeakReference<View> and float[7] gesture state to CompositorViewHolder.
        //    state = [0:startX, 1:startY, 2:anchorY, 3:prevY, 4:lockMode(0=none,1=vert,2=ignore), 5:isHidden(0/1), 6:baseY]
        holderClass.staticFields.add(
            MutableField(
                ImmutableField(
                    COMPOSITOR_VIEW_HOLDER,
                    TOOLBAR_REF_FIELD,
                    "Ljava/lang/ref/WeakReference;",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    null,
                ),
            ),
        )
        holderClass.staticFields.add(
            MutableField(
                ImmutableField(
                    COMPOSITOR_VIEW_HOLDER,
                    SWIPE_STATE_FIELD,
                    "[F",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    null,
                ),
            ),
        )

        // 3. Register ToolbarControlContainer when inflated.
        val registerToolbarHelper = MutableMethod(
            ImmutableMethod(
                COMPOSITOR_VIEW_HOLDER,
                REGISTER_TOOLBAR_METHOD,
                listOf(ImmutableMethodParameter("Landroid/view/View;", null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    3,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        registerToolbarHelper.addInstructions(
            0,
            """
                new-instance v0, Ljava/lang/ref/WeakReference;
                invoke-direct { v0, p0 }, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
                sput-object v0, $COMPOSITOR_VIEW_HOLDER->$TOOLBAR_REF_FIELD:Ljava/lang/ref/WeakReference;
                const/4 v0, 0x0
                sput-object v0, $COMPOSITOR_VIEW_HOLDER->$SWIPE_STATE_FIELD:[F
            """.trimIndent(),
        )
        holderClass.methods.add(registerToolbarHelper)

        // 4. Touch-threshold swipe handler (v0..v11 locals, p0=v12 View, p1=v13 MotionEvent).
        val thresholdHex = SWIPE_THRESHOLD_DP.toSmaliHex()
        val horizLockHex = HORIZONTAL_LOCK_DP.toSmaliHex()
        val extraPadHex = EXTRA_HIDE_PADDING_DP.toSmaliHex()
        val animDurationHex = "0x" + ANIM_DURATION_MS.toString(16)

        val onTouchHelper = MutableMethod(
            ImmutableMethod(
                COMPOSITOR_VIEW_HOLDER,
                ON_TOUCH_METHOD,
                listOf(
                    ImmutableMethodParameter("Landroid/view/View;", null, null),
                    ImmutableMethodParameter("Landroid/view/MotionEvent;", null, null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    14,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        onTouchHelper.addInstructions(
            0,
            """
                sget-object v0, $COMPOSITOR_VIEW_HOLDER->$TOOLBAR_REF_FIELD:Ljava/lang/ref/WeakReference;
                if-eqz v0, :done
                invoke-virtual { v0 }, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/view/View;
                if-eqz v0, :done

                invoke-virtual { v0 }, Landroid/view/View;->getVisibility()I
                move-result v1
                if-nez v1, :done

                sget-object v1, $COMPOSITOR_VIEW_HOLDER->$SWIPE_STATE_FIELD:[F
                if-nez v1, :has_state
                const/4 v2, 0x7
                new-array v1, v2, [F
                invoke-virtual { v0 }, Landroid/view/View;->getTranslationY()F
                move-result v2
                const/4 v3, 0x6
                aput v2, v1, v3
                sput-object v1, $COMPOSITOR_VIEW_HOLDER->$SWIPE_STATE_FIELD:[F
                :has_state

                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getActionMasked()I
                move-result v2

                if-nez v2, :not_down
                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getRawX()F
                move-result v3
                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getRawY()F
                move-result v4
                const/4 v5, 0x0
                aput v3, v1, v5
                const/4 v5, 0x1
                aput v4, v1, v5
                const/4 v5, 0x2
                aput v4, v1, v5
                const/4 v5, 0x3
                aput v4, v1, v5
                const/4 v5, 0x4
                const/4 v6, 0x0
                aput v6, v1, v5
                invoke-virtual { v0 }, Landroid/view/View;->getTranslationY()F
                move-result v3
                const/4 v5, 0x6
                aget v4, v1, v5
                sub-float/2addr v3, v4
                invoke-static { v3 }, Ljava/lang/Math;->abs(F)F
                move-result v3
                const v4, 0x3f800000
                cmpl-float v3, v3, v4
                if-gtz v3, :down_done
                const/4 v5, 0x5
                aput v6, v1, v5
                :down_done
                return-void

                :not_down
                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getPointerCount()I
                move-result v3
                const/4 v4, 0x1
                if-le v3, v4, :check_move
                const/4 v3, 0x4
                const v4, 0x40000000
                aput v4, v1, v3
                return-void

                :check_move
                const/4 v3, 0x2
                if-ne v2, v3, :done

                const/4 v3, 0x4
                aget v3, v1, v3
                const v4, 0x40000000
                cmpl-float v4, v3, v4
                if-gez v4, :done

                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getRawX()F
                move-result v3
                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getRawY()F
                move-result v4

                invoke-virtual { p0 }, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v5
                invoke-virtual { v5 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v5
                iget v5, v5, Landroid/util/DisplayMetrics;->density:F

                const/4 v6, 0x4
                aget v6, v1, v6
                const/4 v7, 0x0
                cmpl-float v6, v6, v7
                if-nez v6, :track_vertical

                const/4 v6, 0x0
                aget v6, v1, v6
                sub-float v6, v3, v6
                invoke-static { v6 }, Ljava/lang/Math;->abs(F)F
                move-result v6

                const/4 v7, 0x1
                aget v7, v1, v7
                sub-float v7, v4, v7
                invoke-static { v7 }, Ljava/lang/Math;->abs(F)F
                move-result v7

                const v8, $horizLockHex
                mul-float/2addr v8, v5
                cmpl-float v9, v6, v8
                if-lez v9, :track_vertical
                cmpl-float v9, v6, v7
                if-lez v9, :track_vertical

                const/4 v6, 0x4
                const v7, 0x40000000
                aput v7, v1, v6
                return-void

                :track_vertical
                const/4 v6, 0x2
                aget v6, v1, v6
                const/4 v7, 0x3
                aget v7, v1, v7

                sub-float v8, v4, v7
                sub-float v9, v4, v6

                mul-float v10, v8, v9
                const/4 v11, 0x0
                cmpg-float v10, v10, v11
                if-gez v10, :no_reverse
                move v6, v7
                const/4 v10, 0x2
                aput v6, v1, v10
                sub-float v9, v4, v6

                :no_reverse
                const/4 v10, 0x3
                aput v4, v1, v10

                const v10, $thresholdHex
                mul-float/2addr v10, v5
                invoke-static { v9 }, Ljava/lang/Math;->abs(F)F
                move-result v11
                cmpl-float v11, v11, v10
                if-ltz v11, :done

                const/4 v10, 0x4
                const v11, 0x3f800000
                aput v11, v1, v10
                const/4 v10, 0x2
                aput v4, v1, v10

                const/4 v11, 0x6
                aget v11, v1, v11

                invoke-virtual { v0 }, Landroid/view/View;->getHeight()I
                move-result v6
                if-lez v6, :done
                int-to-float v6, v6

                invoke-virtual { v0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                move-result-object v7
                instance-of v8, v7, Landroid/view/View;
                if-eqz v8, :add_extra_pad
                check-cast v7, Landroid/view/View;
                invoke-virtual { v7 }, Landroid/view/View;->getHeight()I
                move-result v7
                if-lez v7, :add_extra_pad
                invoke-virtual { v0 }, Landroid/view/View;->getTop()I
                move-result v8
                int-to-float v10, v8
                add-float/2addr v10, v11
                int-to-float v7, v7
                const v2, 0x3f000000
                mul-float/2addr v2, v7
                cmpg-float v2, v10, v2
                if-gez v2, :is_bottom
                return-void
                :is_bottom
                sub-float v7, v7, v10
                invoke-static { v6, v7 }, Ljava/lang/Math;->max(FF)F
                move-result v6

                :add_extra_pad
                const v7, $extraPadHex
                mul-float/2addr v7, v5
                add-float/2addr v6, v7

                const/4 v7, 0x0
                cmpg-float v8, v9, v7
                if-gez v8, :want_show

                const/4 v7, 0x5
                aget v8, v1, v7
                const v10, 0x3f000000
                cmpl-float v8, v8, v10
                if-lez v8, :do_hide
                return-void
                :do_hide
                const v8, 0x3f800000
                aput v8, v1, v7
                add-float/2addr v6, v11
                goto :run_anim

                :want_show
                const/4 v7, 0x5
                aget v8, v1, v7
                const v10, 0x3f000000
                cmpl-float v8, v8, v10
                if-gtz v8, :do_show
                return-void
                :do_show
                const/4 v8, 0x0
                aput v8, v1, v7
                move v6, v11

                :run_anim
                invoke-virtual { v0 }, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;
                move-result-object v7
                invoke-virtual { v7 }, Landroid/view/ViewPropertyAnimator;->cancel()V
                invoke-virtual { v0 }, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;
                move-result-object v7
                invoke-virtual { v7, v6 }, Landroid/view/ViewPropertyAnimator;->translationY(F)Landroid/view/ViewPropertyAnimator;
                move-result-object v7
                const-wide/16 v8, $animDurationHex
                invoke-virtual { v7, v8, v9 }, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;
                move-result-object v7
                invoke-virtual { v7 }, Landroid/view/ViewPropertyAnimator;->start()V

                :done
                nop
            """.trimIndent(),
        )
        holderClass.methods.add(onTouchHelper)

        // 5. Hook (or synthesize) CompositorViewHolder.dispatchTouchEvent(MotionEvent)Z.
        val onTouchSmali =
            "$COMPOSITOR_VIEW_HOLDER->$ON_TOUCH_METHOD(Landroid/view/View;Landroid/view/MotionEvent;)V"
        val dispatchTouchMethod = holderClass.methods.firstOrNull {
            it.name == "dispatchTouchEvent" &&
                it.parameterTypes == listOf("Landroid/view/MotionEvent;") &&
                it.returnType == "Z"
        }
        if (dispatchTouchMethod != null) {
            val thisReg = dispatchTouchMethod.thisParamRegister()
            dispatchTouchMethod.addInstructions(0, invokeStatic2(thisReg, thisReg + 1, onTouchSmali))
        } else {
            val holderSuper = holderClass.superclass
                ?: throw PatchException("$COMPOSITOR_VIEW_HOLDER has no superclass.")
            val synthesizedDispatch = MutableMethod(
                ImmutableMethod(
                    COMPOSITOR_VIEW_HOLDER,
                    "dispatchTouchEvent",
                    listOf(ImmutableMethodParameter("Landroid/view/MotionEvent;", null, null)),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        3,
                        listOf(ImmutableInstruction11x(Opcode.RETURN, 0)),
                        null,
                        null,
                    ),
                ),
            )
            synthesizedDispatch.addInstructions(
                0,
                """
                    invoke-static { p0, p1 }, $onTouchSmali
                    invoke-super { p0, p1 }, $holderSuper->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
                    move-result v0
                """.trimIndent(),
            )
            holderClass.methods.add(synthesizedDispatch)
        }

        // 6. Hook (or synthesize) ToolbarControlContainer.onFinishInflate()V.
        val containerClass = mutableClassDefBy(TOOLBAR_CONTROL_CONTAINER)
        val registerSmali =
            "$COMPOSITOR_VIEW_HOLDER->$REGISTER_TOOLBAR_METHOD(Landroid/view/View;)V"
        val containerOnFinishInflate = containerClass.methods.firstOrNull {
            it.name == "onFinishInflate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if (containerOnFinishInflate != null) {
            val insns = containerOnFinishInflate.implementation?.instructions
                ?: throw PatchException("$TOOLBAR_CONTROL_CONTAINER.onFinishInflate has no implementation.")
            val superInflateIdx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let {
                        it.name == "onFinishInflate" && it.parameterTypes.isEmpty()
                    }
            }
            if (superInflateIdx >= 0) {
                val thisReg = insns[superInflateIdx].firstInvokeArgRegister()
                containerOnFinishInflate.addInstructions(
                    superInflateIdx + 1,
                    invokeStatic1(thisReg, registerSmali),
                )
            } else {
                val thisReg = containerOnFinishInflate.thisParamRegister()
                containerOnFinishInflate.addInstructions(0, invokeStatic1(thisReg, registerSmali))
            }
        } else {
            val containerSuper = containerClass.superclass
                ?: throw PatchException("$TOOLBAR_CONTROL_CONTAINER has no superclass.")
            val synthesizedInflate = MutableMethod(
                ImmutableMethod(
                    TOOLBAR_CONTROL_CONTAINER,
                    "onFinishInflate",
                    emptyList(),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        1,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        null,
                        null,
                    ),
                ),
            )
            synthesizedInflate.addInstructions(
                0,
                """
                    invoke-super { p0 }, $containerSuper->onFinishInflate()V
                    invoke-static { p0 }, $registerSmali
                """.trimIndent(),
            )
            containerClass.methods.add(synthesizedInflate)
        }
    }
}
