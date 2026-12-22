package app.morphe.patches.movielab

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

@Suppress("unused")
val tvExternalKeyboardPatch = bytecodePatch(
    name = "Поддержка внешней клавиатуры (ТВ)",
    description = "Перенаправляет ввод с USB/Bluetooth-клавиатуры (буквы RU/EN, цифры, пробел, Backspace) в экранную клавиатуру поиска MovieLab TV.",
    default = true,
) {
    compatibleWith(MOVIELAB_TV_COMPATIBILITY)

    execute {
        val flutterViewClass = mutableClassDefBy { classDef ->
            classDef.superclass == "Landroid/widget/FrameLayout;" &&
                classDef.methods.any {
                    it.name == "dispatchKeyEvent" &&
                        it.parameterTypes == listOf("Landroid/view/KeyEvent;") &&
                        it.returnType == "Z"
                } &&
                classDef.methods.any {
                    it.name == "getAccessibilityNodeProvider" &&
                        it.returnType == "Landroid/view/accessibility/AccessibilityNodeProvider;"
                }
        }

        // Resolve Flutter's AccessibilityBridge and its flutterSemanticsTree HashMap dynamically
        val bridgeClass = classDefBy { classDef ->
            classDef.superclass == "Landroid/view/accessibility/AccessibilityNodeProvider;" &&
                classDef.fields.count { it.type == "Ljava/util/HashMap;" } >= 2
        }
        val semanticsMapField = bridgeClass.fields.first { it.type == "Ljava/util/HashMap;" }

        // Resolve FlutterEngine -> FlutterJNI fields dynamically so semantics can be enabled if needed
        val engineFieldAndJniField = flutterViewClass.fields.firstNotNullOfOrNull { viewField ->
            val engineClass = classDefByOrNull(viewField.type) ?: return@firstNotNullOfOrNull null
            val jniField = engineClass.fields.firstOrNull {
                it.type == "Lio/flutter/embedding/engine/FlutterJNI;"
            } ?: return@firstNotNullOfOrNull null
            viewField to jniField
        }

        val enableSemanticsHelperSmali = if (engineFieldAndJniField != null) {
            val (engineField, jniField) = engineFieldAndJniField
            """
                iget-object v2, p0, ${flutterViewClass.type}->${engineField.name}:${engineField.type}
                if-eqz v2, :try_end_sem
                iget-object v2, v2, ${jniField.definingClass}->${jniField.name}:${jniField.type}
                if-eqz v2, :try_end_sem
                const/4 v3, 0x1
                invoke-virtual {v2, v3}, Lio/flutter/embedding/engine/FlutterJNI;->setSemanticsEnabled(Z)V
                :try_end_sem
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        } else {
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        }

        val helperMethodName = "mlHandleExternalKey"
        // 16 total registers: locals v0..v13, parameters p0=v14 (this), p1=v15 (event)
        val helperMethod = ImmutableMethod(
            flutterViewClass.type,
            helperMethodName,
            listOf(ImmutableMethodParameter("Landroid/view/KeyEvent;", null, "event")),
            "Z",
            AccessFlags.PRIVATE.value,
            null,
            null,
            MutableMethodImplementation(16),
        ).toMutable()

        helperMethod.addInstructionsWithLabels(
            0,
            """
                # Only act on ACTION_DOWN (0)
                invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
                move-result v0
                if-nez v0, :ret_false

                # mode (v2): -1 = Backspace, -2 = Space, 0 = printable char (v3 = lowercased String)
                invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I
                move-result v0
                const/16 v1, 0x43
                if-ne v0, v1, :check_space_code
                const/4 v2, -0x1
                const/4 v3, 0x0
                goto :have_action

                :check_space_code
                const/16 v1, 0x3e
                if-ne v0, v1, :check_unicode
                const/4 v2, -0x2
                const/4 v3, 0x0
                goto :have_action

                :check_unicode
                invoke-virtual {p1}, Landroid/view/KeyEvent;->getUnicodeChar()I
                move-result v0
                const/16 v1, 0x20
                if-ge v0, v1, :not_control
                goto :ret_false

                :not_control
                if-ne v0, v1, :printable_char
                const/4 v2, -0x2
                const/4 v3, 0x0
                goto :have_action

                :printable_char
                int-to-char v0, v0
                invoke-static {v0}, Ljava/lang/Character;->toLowerCase(C)C
                move-result v0
                invoke-static {v0}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;
                move-result-object v3
                const/4 v2, 0x0

                :have_action
                invoke-virtual {p0}, Landroid/view/View;->getAccessibilityNodeProvider()Landroid/view/accessibility/AccessibilityNodeProvider;
                move-result-object v0
                if-nez v0, :have_provider
                goto :ret_false

                :have_provider
                instance-of v1, v0, ${bridgeClass.type}
                if-eqz v1, :ret_false
                check-cast v0, ${bridgeClass.type}
                iget-object v1, v0, ${bridgeClass.type}->${semanticsMapField.name}:${semanticsMapField.type}
                if-eqz v1, :enable_semantics
                invoke-virtual {v1}, Ljava/util/HashMap;->isEmpty()Z
                move-result v4
                if-eqz v4, :have_map

                :enable_semantics
                $enableSemanticsHelperSmali

                :have_map
                # Iterate virtualViewIds directly from AccessibilityBridge.flutterSemanticsTree
                invoke-virtual {v1}, Ljava/util/HashMap;->keySet()Ljava/util/Set;
                move-result-object v1
                invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
                move-result-object v4

                new-instance v5, Ljava/util/ArrayList;
                invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

                # v6 = hasZero (0/1), v7 = firstLetterTop, v8 = firstLetterLeft, v9 = targetVid (-1)
                const/4 v6, 0x0
                const v7, 0x7fffffff
                const v8, 0x7fffffff
                const/4 v9, -0x1
                new-instance v10, Landroid/graphics/Rect;
                invoke-direct {v10}, Landroid/graphics/Rect;-><init>()V

                :map_loop
                invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z
                move-result v1
                if-eqz v1, :map_done

                invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v1
                check-cast v1, Ljava/lang/Integer;
                if-eqz v1, :map_loop
                invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I
                move-result v11

                invoke-virtual {v0, v11}, Landroid/view/accessibility/AccessibilityNodeProvider;->createAccessibilityNodeInfo(I)Landroid/view/accessibility/AccessibilityNodeInfo;
                move-result-object v12
                if-eqz v12, :map_loop

                invoke-virtual {v12}, Landroid/view/accessibility/AccessibilityNodeInfo;->isClickable()Z
                move-result v13
                if-eqz v13, :map_loop

                invoke-virtual {v12}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;
                move-result-object v13
                if-eqz v13, :maybe_image_btn
                invoke-interface {v13}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;
                move-result-object v13
                invoke-virtual {v13}, Ljava/lang/String;->length()I
                move-result v1
                if-nez v1, :non_empty_desc
                goto :maybe_image_btn

                :non_empty_desc
                # Check "0" key marker
                const-string v1, "0"
                invoke-virtual {v1, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :check_first_letter
                const/4 v6, 0x1

                :check_first_letter
                const-string v1, "\u0430"
                invoke-virtual {v1, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-nez v1, :record_first_letter
                const-string v1, "a"
                invoke-virtual {v1, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :check_target_char

                :record_first_letter
                invoke-virtual {v12, v10}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V
                iget v7, v10, Landroid/graphics/Rect;->top:I
                iget v8, v10, Landroid/graphics/Rect;->left:I

                :check_target_char
                if-nez v2, :map_loop
                if-eqz v3, :map_loop
                invoke-virtual {v3, v13}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :map_loop
                move v9, v11
                goto :map_loop

                :maybe_image_btn
                invoke-virtual {v12}, Landroid/view/accessibility/AccessibilityNodeInfo;->getClassName()Ljava/lang/CharSequence;
                move-result-object v13
                if-eqz v13, :map_loop
                const-string v1, "android.widget.ImageView"
                invoke-interface {v13}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;
                move-result-object v13
                invoke-virtual {v1, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :map_loop
                invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v1
                invoke-virtual {v5, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :map_loop

                :map_done
                # Guard: SmallKeyboard must be visible (has "0" and "a"/"а")
                if-eqz v6, :ret_false
                const v1, 0x7fffffff
                if-ne v7, v1, :keyboard_visible
                goto :ret_false

                :keyboard_visible
                # Fast path: printable char already present in active layout
                if-nez v2, :need_control_btn
                if-ltz v9, :need_control_btn
                const/16 v1, 0x10
                const/4 v2, 0x0
                invoke-virtual {v0, v9, v1, v2}, Landroid/view/accessibility/AccessibilityNodeProvider;->performAction(IILandroid/os/Bundle;)Z
                const/4 v0, 0x1
                return v0

                :need_control_btn
                # Filter ImageView buttons above the letter grid:
                # minLeft = firstLetterLeft - 10 (v8), maxBottom = firstLetterTop + 4 (v7)
                add-int/lit8 v8, v8, -0xa
                add-int/lit8 v7, v7, 0x4

                # v9 = bestVid, v11 = metric1, v12 = metric2
                const/4 v9, -0x1
                const/4 v11, -0x1
                const/4 v12, -0x1
                if-nez v2, :init_other
                # mode == 0 (switch layout via globe): minimize top (v11), then left (v12)
                const v11, 0x7fffffff
                const v12, 0x7fffffff
                :init_other

                invoke-virtual {v5}, Ljava/util/ArrayList;->size()I
                move-result v6
                const/4 v1, 0x0

                :btn_loop
                if-ge v1, v6, :btn_done
                invoke-virtual {v5, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
                move-result-object v4
                check-cast v4, Ljava/lang/Integer;
                invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I
                move-result v4
                invoke-virtual {v0, v4}, Landroid/view/accessibility/AccessibilityNodeProvider;->createAccessibilityNodeInfo(I)Landroid/view/accessibility/AccessibilityNodeInfo;
                move-result-object v13
                if-nez v13, :have_btn_node
                goto :next_btn

                :have_btn_node
                invoke-virtual {v13, v10}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

                iget v13, v10, Landroid/graphics/Rect;->left:I
                if-lt v13, v8, :next_btn
                iget v13, v10, Landroid/graphics/Rect;->bottom:I
                if-gt v13, v7, :next_btn

                const/4 v13, -0x2
                if-ne v2, v13, :check_backspace_mode
                # Space: largest width
                invoke-virtual {v10}, Landroid/graphics/Rect;->width()I
                move-result v13
                if-le v13, v11, :next_btn
                move v11, v13
                move v9, v4
                goto :next_btn

                :check_backspace_mode
                const/4 v13, -0x1
                if-ne v2, v13, :check_globe_mode
                # Backspace: largest bottom, tie-break largest left
                iget v13, v10, Landroid/graphics/Rect;->bottom:I
                iget v3, v10, Landroid/graphics/Rect;->left:I
                if-gt v13, v11, :pick_bs
                if-ne v13, v11, :next_btn
                if-le v3, v12, :next_btn
                :pick_bs
                move v11, v13
                move v12, v3
                move v9, v4
                goto :next_btn

                :check_globe_mode
                # Globe: smallest top, tie-break smallest left
                iget v13, v10, Landroid/graphics/Rect;->top:I
                iget v3, v10, Landroid/graphics/Rect;->left:I
                if-lt v13, v11, :pick_globe
                if-ne v13, v11, :next_btn
                if-ge v3, v12, :next_btn
                :pick_globe
                move v11, v13
                move v12, v3
                move v9, v4

                :next_btn
                add-int/lit8 v1, v1, 0x1
                goto :btn_loop

                :btn_done
                if-ltz v9, :ret_false
                const/16 v1, 0x10
                const/4 v2, 0x0
                invoke-virtual {v0, v9, v1, v2}, Landroid/view/accessibility/AccessibilityNodeProvider;->performAction(IILandroid/os/Bundle;)Z
                const/4 v0, 0x1
                return v0

                :ret_false
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        val impl = helperMethod.implementation!!
        val catchStartIndex = impl.instructions.size
        helperMethod.addInstructionsWithLabels(
            catchStartIndex,
            """
                move-exception v0
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        impl.addCatch(
            impl.newLabelForIndex(0),
            impl.newLabelForIndex(catchStartIndex),
            impl.newLabelForIndex(catchStartIndex),
        )

        flutterViewClass.methods.add(helperMethod)

        val dispatchKeyEvent = flutterViewClass.methods.first {
            it.name == "dispatchKeyEvent" &&
                it.parameterTypes == listOf("Landroid/view/KeyEvent;") &&
                it.returnType == "Z"
        }

        dispatchKeyEvent.addInstructionsWithLabels(
            0,
            """
                invoke-direct {p0, p1}, ${flutterViewClass.type}->$helperMethodName(Landroid/view/KeyEvent;)Z
                move-result v0
                if-eqz v0, :ml_ext_fallback
                const/4 v0, 0x1
                return v0
                :ml_ext_fallback
                nop
            """.trimIndent(),
        )
    }
}
