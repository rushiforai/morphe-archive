package dev.custom.gboardpatches.patches.haptics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch

private const val UI_BRIDGE_CLASS = "Ldev/custom/gboardpatches/ui/GlideTrailPreferences;"

/**
 * Standalone Morphe bytecode patch that introduces continuous haptic feedback
 * when holding down the backspace key during repeat deletion in Gboard.
 *
 * Enhancements in v2.0.0:
 * - 100% dynamic bytecode discovery (ActionDef/KeyData/keyCode/SoftKeyView/PressEffectPlayer)
 *   for compatibility across Gboard 18.0.3, 18.8.3, and future builds.
 * - Anchors directly on `PressEffectPlayerImpl.performBasicTapEffect` so it never confuses
 *   haptic-only methods with sound+haptic or direct-constant methods.
 * - Configurable haptic style: Match Gboard keypress, Light crisp tick (text handle),
 *   Subtle release, or Custom strength (1-100 ms via Gboard's native PRIMITIVE_CLICK engine).
 * - Configurable repeat pulse throttle interval (0-150 ms) to keep rapid deletion crisp.
 * - Fixed empty-text suppression: distinguishes null (editor refuses to expose text, e.g.
 *   terminals/WebViews -> allow haptic) vs empty "" (cursor at start -> suppress haptic).
 * - Throttled SharedPreferences caching (refreshed every 500ms) for zero repeat-tick overhead.
 */
val backspaceRepeatHapticsPatch = bytecodePatch(
    name = "Backspace Repeat Haptic Feedback",
    description = "Triggers continuous tactile feedback pulses when the backspace key is held down during repeated deletion (with style, strength, interval controls, and smart empty-text suppression).",
    default = true
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(backspaceRepeatHapticsSettingsPatch, gboardSettingsUiBridgePatch)

    execute {
        val targetMethod = RepeatKeyActionFingerprint.method
        val ownerClass = RepeatKeyActionFingerprint.classDef

        // 1. Dynamically discover ActionDef->KeyData->keyCode, SoftKeyView field, and PressEffectPlayer
        val keyCodeBindings = PressEffectPlayerFinder.findActionDefKeyCodeBindings(targetMethod)
        val softKeyViewField = PressEffectPlayerFinder.findSoftKeyViewFieldName(ownerClass)
        val playerBindings = PressEffectPlayerFinder.findPressEffectPlayer(this, ownerClass)

        // 2. Inject cached state fields on PointerTracker
        fun addFieldIfMissing(name: String, type: String) {
            if (ownerClass.fields.none { it.name == name }) {
                ownerClass.fields.add(
                    ImmutableField(
                        ownerClass.type, name, type, AccessFlags.PRIVATE.value, null, null, null
                    ).toMutable()
                )
            }
        }

        addFieldIfMissing("morpheHapticLastPrefCheck", "J")
        addFieldIfMissing("morpheHapticLastPulseTime", "J")
        addFieldIfMissing("morpheHapticEnabled", "Z")
        addFieldIfMissing("morpheHapticStyle", "I")
        addFieldIfMissing("morpheHapticStrengthMs", "I")
        addFieldIfMissing("morpheHapticMinIntervalMs", "J")

        val helperMethodName = "morpheBackspaceRepeatHaptic"
        if (ownerClass.methods.none { it.name == helperMethodName }) {
            val customStrengthSmali = if (playerBindings != null &&
                playerBindings.isHapticEnabledMethod != null &&
                playerBindings.vibrateDurationMethod != null
            ) {
                """
                # Style 3: Custom strength (ms) via Gboard's native PressEffectPlayer
                invoke-interface {v1}, ${playerBindings.playerInterface}->${playerBindings.isHapticEnabledMethod}()Z
                move-result v5
                if-eqz v5, :cond_return
                iget v5, p0, ${ownerClass.type}->morpheHapticStrengthMs:I
                const/4 v6, 0x1
                if-ge v5, v6, :cond_str_min_ok
                const/4 v5, 0x1
                :cond_str_min_ok
                const/16 v6, 0x64
                if-le v5, v6, :cond_str_max_ok
                const/16 v5, 0x64
                :cond_str_max_ok
                invoke-interface {v1, v5}, ${playerBindings.playerInterface}->${playerBindings.vibrateDurationMethod}(I)V
                return-void
                """.trimIndent()
            } else if (playerBindings != null) {
                """
                const/4 v5, 0x0
                invoke-interface {v1, v0, v5}, ${playerBindings.playerInterface}->${playerBindings.playHapticMethod}(Landroid/view/View;I)V
                return-void
                """.trimIndent()
            } else {
                "goto :cond_fallback"
            }

            val style1Smali = if (playerBindings != null && playerBindings.performDirectHapticMethod != null) {
                """
                # Style 1: Light crisp tick (TEXT_HANDLE_MOVE = 9 via direct gated helper; works at any slider setting)
                const/16 v5, 0x9
                invoke-interface {v1, v0, v5}, ${playerBindings.playerInterface}->${playerBindings.performDirectHapticMethod}(Landroid/view/View;I)V
                return-void
                """.trimIndent()
            } else if (playerBindings != null) {
                """
                # Style 1 fallback: performHapticTextHandleEffect -> arg 3
                const/4 v5, 0x3
                invoke-interface {v1, v0, v5}, ${playerBindings.playerInterface}->${playerBindings.playHapticMethod}(Landroid/view/View;I)V
                return-void
                """.trimIndent()
            } else {
                "goto :cond_fallback"
            }

            val style2Smali = if (playerBindings != null && playerBindings.performDirectHapticMethod != null) {
                """
                # Style 2: Subtle release (KEYBOARD_RELEASE = 7 via direct gated helper; bypasses Gboard's slider-default veto)
                const/4 v5, 0x7
                invoke-interface {v1, v0, v5}, ${playerBindings.playerInterface}->${playerBindings.performDirectHapticMethod}(Landroid/view/View;I)V
                return-void
                """.trimIndent()
            } else if (playerBindings != null) {
                """
                # Style 2 fallback: performKeyReleaseEffect -> arg 1
                const/4 v5, 0x1
                invoke-interface {v1, v0, v5}, ${playerBindings.playerInterface}->${playerBindings.playHapticMethod}(Landroid/view/View;I)V
                return-void
                """.trimIndent()
            } else {
                "goto :cond_fallback"
            }

            val hapticDispatchSmali = if (playerBindings != null) {
                """
                invoke-static {}, ${playerBindings.getterClass}->${playerBindings.getterMethod}()${playerBindings.playerInterface}
                move-result-object v1
                if-eqz v1, :cond_fallback

                iget v4, p0, ${ownerClass.type}->morpheHapticStyle:I

                # Style 1: Light crisp tick
                const/4 v5, 0x1
                if-ne v4, v5, :cond_try_style_2
                $style1Smali

                # Style 2: Subtle release
                :cond_try_style_2
                const/4 v5, 0x2
                if-ne v4, v5, :cond_try_style_3
                $style2Smali

                # Style 3: Custom strength (% intensity / ms)
                :cond_try_style_3
                const/4 v5, 0x3
                if-ne v4, v5, :cond_style_default
                $customStrengthSmali

                # Style 0 (Default): Match Gboard keypress (performBasicTapEffect -> arg 0)
                :cond_style_default
                const/4 v5, 0x0
                invoke-interface {v1, v0, v5}, ${playerBindings.playerInterface}->${playerBindings.playHapticMethod}(Landroid/view/View;I)V
                return-void
                """.trimIndent()
            } else {
                "goto :cond_fallback"
            }

            // Registers: v0=SoftKeyView, v1=scratch, v2-v3=uptimeMillis (preserved!), v4-v11=scratch, p0=v12, p1=v13
            val helperBody = """
                if-eqz p1, :cond_return
                invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->${keyCodeBindings.getKeyDataMethod}()${keyCodeBindings.keyDataClass}
                move-result-object v0
                if-eqz v0, :cond_return
                iget v1, v0, ${keyCodeBindings.keyDataClass}->${keyCodeBindings.keyCodeField}:I
                const/16 v4, 0x43 # KeyEvent.KEYCODE_DEL
                if-ne v1, v4, :cond_return
                iget-object v0, p0, ${ownerClass.type}->$softKeyViewField:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
                if-eqz v0, :cond_return

                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v2

                # --- 1. Throttled preference refresh (at most every 500ms) ---
                :try_start_pref
                iget-wide v4, p0, ${ownerClass.type}->morpheHapticLastPrefCheck:J
                const-wide/16 v6, 0x0
                cmp-long v8, v4, v6
                if-nez v8, :cond_check_pref_age
                goto :cond_do_pref_refresh

                :cond_check_pref_age
                sub-long v6, v2, v4
                const-wide/16 v8, 0x1f4 # 500ms
                cmp-long v10, v6, v8
                if-ltz v10, :cond_prefs_ready

                :cond_do_pref_refresh
                const/4 v4, 0x1
                iput-boolean v4, p0, ${ownerClass.type}->morpheHapticEnabled:Z
                invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v1
                if-eqz v1, :cond_prefs_ready
                iput-wide v2, p0, ${ownerClass.type}->morpheHapticLastPrefCheck:J

                const-string v4, "$PREF_KEY_BACKSPACE_REPEAT_HAPTIC"
                const/4 v5, 0x1
                invoke-static {v1, v4, v5}, $UI_BRIDGE_CLASS->getPrefBoolean(Landroid/content/Context;Ljava/lang/String;Z)Z
                move-result v4
                iput-boolean v4, p0, ${ownerClass.type}->morpheHapticEnabled:Z

                const-string v4, "$PREF_KEY_BACKSPACE_REPEAT_HAPTIC_STYLE"
                const/4 v5, 0x0
                invoke-static {v1, v4, v5}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v4
                iput v4, p0, ${ownerClass.type}->morpheHapticStyle:I

                const-string v4, "$PREF_KEY_BACKSPACE_REPEAT_HAPTIC_STRENGTH_MS"
                const/16 v5, 0x23 # 35 (% intensity / ms) default
                invoke-static {v1, v4, v5}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v4
                iput v4, p0, ${ownerClass.type}->morpheHapticStrengthMs:I

                const-string v4, "$PREF_KEY_BACKSPACE_REPEAT_HAPTIC_INTERVAL"
                const/4 v5, 0x0
                invoke-static {v1, v4, v5}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v4
                if-gez v4, :cond_int_ok
                const/4 v4, 0x0
                :cond_int_ok
                int-to-long v4, v4
                iput-wide v4, p0, ${ownerClass.type}->morpheHapticMinIntervalMs:J
                :try_end_pref
                .catch Ljava/lang/Throwable; {:try_start_pref .. :try_end_pref} :catch_pref
                :catch_pref

                :cond_prefs_ready
                iget-boolean v1, p0, ${ownerClass.type}->morpheHapticEnabled:Z
                if-nez v1, :cond_check_interval
                return-void

                # --- 2. Optional min-interval throttle ---
                :cond_check_interval
                iget-wide v4, p0, ${ownerClass.type}->morpheHapticMinIntervalMs:J
                const-wide/16 v6, 0x0
                cmp-long v8, v4, v6
                if-lez v8, :cond_check_delete
                iget-wide v6, p0, ${ownerClass.type}->morpheHapticLastPulseTime:J
                sub-long v6, v2, v6
                cmp-long v8, v6, v4
                if-ltz v8, :cond_return

                # --- 3. Smart empty-text suppression (null = unknown -> allow; "" = empty -> check selection) ---
                :cond_check_delete
                :try_start_ic
                invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v1

                :loop_context
                if-eqz v1, :cond_do_haptic
                instance-of v4, v1, Landroid/inputmethodservice/InputMethodService;
                if-eqz v4, :cond_unwrap_context
                check-cast v1, Landroid/inputmethodservice/InputMethodService;
                invoke-virtual {v1}, Landroid/inputmethodservice/InputMethodService;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;
                move-result-object v1
                if-eqz v1, :cond_do_haptic

                const/4 v4, 0x1
                const/4 v5, 0x0
                invoke-interface {v1, v4, v5}, Landroid/view/inputmethod/InputConnection;->getTextBeforeCursor(II)Ljava/lang/CharSequence;
                move-result-object v4
                # If null, editor refuses to expose text (terminals / WebViews / password fields) -> allow vibration!
                if-eqz v4, :cond_do_haptic
                invoke-interface {v4}, Ljava/lang/CharSequence;->length()I
                move-result v4
                if-gtz v4, :cond_do_haptic

                # Explicit empty string before cursor -> only vibrate if there is an active selection
                const/4 v4, 0x0
                invoke-interface {v1, v4}, Landroid/view/inputmethod/InputConnection;->getSelectedText(I)Ljava/lang/CharSequence;
                move-result-object v4
                if-eqz v4, :cond_return
                invoke-interface {v4}, Ljava/lang/CharSequence;->length()I
                move-result v4
                if-gtz v4, :cond_do_haptic
                return-void

                :cond_unwrap_context
                instance-of v4, v1, Landroid/content/ContextWrapper;
                if-eqz v4, :cond_do_haptic
                check-cast v1, Landroid/content/ContextWrapper;
                invoke-virtual {v1}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;
                move-result-object v4
                if-eqz v4, :cond_do_haptic
                if-eq v4, v1, :cond_do_haptic
                move-object v1, v4
                goto :loop_context

                :try_end_ic
                .catch Ljava/lang/Throwable; {:try_start_ic .. :try_end_ic} :catch_ic
                :catch_ic

                # --- 4. Trigger haptic pulse ---
                :cond_do_haptic
                iput-wide v2, p0, ${ownerClass.type}->morpheHapticLastPulseTime:J
                :try_start_0
                $hapticDispatchSmali
                :try_end_0
                .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0
                :catch_0
                :cond_fallback
                const/4 v1, 0x3 # HapticFeedbackConstants.KEYBOARD_TAP
                invoke-virtual {v0, v1}, Landroid/view/View;->performHapticFeedback(I)Z
                :cond_return
                return-void
            """.trimIndent()

            ownerClass.methods.add(
                ImmutableMethod(
                    ownerClass.type,
                    helperMethodName,
                    listOf(ImmutableMethodParameter("Lcom/google/android/libraries/inputmethod/metadata/ActionDef;", null, null)),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                    null,
                    null,
                    MutableMethodImplementation(14)
                ).toMutable().apply {
                    addInstructions(0, helperBody)
                }
            )
        }

        // 3. Prepend invocation at index 0 of repeat dispatch method
        targetMethod.addInstructions(
            0,
            """
            invoke-direct {p0, p1}, ${ownerClass.type}->$helperMethodName(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V
            """.trimIndent()
        )
    }
}
