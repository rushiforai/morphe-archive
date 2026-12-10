package dev.custom.gboardpatches.patches.glidetrail

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import dev.custom.gboardpatches.patches.extras.injectStaticCallOnParamType
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.value.ImmutableLongEncodedValue
import dev.jason.gboardpatches.patches.gboard.shared.*

/**
 * Standalone Morphe bytecode patch that enables deep customization of Gboard's glide typing trail.
 *
 * It allows adjusting:
 * - Color: Rainbow dynamic RGB cycling, or solid vivid colors via an interactive HSV Color Wheel.
 * - Speed / Fade Duration: Continuous slider (200ms to 4000ms).
 * - Width / Thickness: Continuous slider (2dp to 40dp).
 * - Length / Tail Decay: Continuous slider (5 to 100 points).
 *
 * Hook Points:
 * 1. `GestureOverlayView` (com.google.android.apps.inputmethod.libs.gestureui.GestureOverlayView):
 *    - Injects fields for fade duration, rainbow state, and stock parameter backups.
 *    - Injects `morpheApplyCustomTrailSettings()` and `morpheOnDrawHook()`.
 *    - Hooks `c(Context, AttributeSet)` right before return to capture stock values and apply prefs.
 *    - Hooks `onDraw(Canvas)` at index 0 to update real-time Rainbow RGB hue and refresh settings.
 * 2. `mvs.g` (Gesture path processor):
 *    - Replaces the hardcoded `const-wide/16 v13, 1000` instruction with:
 *      `sget-wide v13, Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;->morpheFadeDuration:J`
 *      which scales the alpha and stroke decay dynamically based on the configured duration.
 * 3. `GesturePreferenceSettingsFragment`:
 *    - Intercepts clicks on the color wheel preference to open the interactive ColorWheelDialog.
 *    - Updates the preference summary with current hex code onResume.
 * 4. `SeekBarPreference`:
 *    - Enables showSeekBarValue and updatesContinuously for glide trail sliders.
 */
val glideTrailCustomizationPatch = bytecodePatch(
    name = "Glide Trail Customization",
    description = "Allows customizing glide typing trail color (including dynamic Rainbow RGB and Color Wheel), fade speed, thickness, and length.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Gboard",
            packageName = "com.google.android.inputmethod.latin",
            targets = listOf(
                AppTarget(version = "18.8.1.1022711984-beta-arm64-v8a"),
                AppTarget(version = "18.8.3.1022711984-beta-arm64-v8a"),
                AppTarget(version = "18.8.3.1022711984-release-arm64-v8a"),
                AppTarget(version = null, isExperimental = true),
            )
        )
    )
    dependsOn(glideTrailSettingsPatch)
    extendWith("extensions/colorwheel.dex")

    execute {
        val overlayClass = mutableClassDefBy("Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;")

        // The trail colour setter is b(I)V on 18.5.4 and c(I)V on 18.6.3, so resolve it from the
        // initialiser instead of hardcoding one name.
        val colorSetterName = overlayClass.getMutableMethods()
            .firstOrNull { m ->
                (m.getName() == "c" || m.getName() == "d") && m.getParameterTypes().size == 2 &&
                    m.getParameterTypes()[0] == "Landroid/content/Context;" &&
                    m.getParameterTypes()[1] == "Landroid/util/AttributeSet;"
            }
            ?.implementation?.instructions
            ?.mapNotNull {
                (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference?.toString()
            }
            ?.firstOrNull { it.endsWith("->b(I)V") || it.endsWith("->c(I)V") }
            ?.let { it.substringAfterLast("->").substringBefore("(I)V") }
            ?: "c"

        // 1. Add fields to GestureOverlayView
        fun addFieldIfMissing(
            name: String,
            type: String,
            accessFlags: Int
        ) {
            if (overlayClass.getMutableFields().none { it.getName() == name }) {
                overlayClass.getMutableFields().add(
                    ImmutableField(
                        overlayClass.getType(),
                        name,
                        type,
                        accessFlags,
                        null,
                        null,
                        null
                    ).toMutable()
                )
            }
        }

        // Field morpheFadeDuration with default 1000L initialValue encoded in DEX
        val fadeField = overlayClass.getMutableFields().firstOrNull { it.getName() == "morpheFadeDuration" }
        if (fadeField == null) {
            overlayClass.getMutableFields().add(
                ImmutableField(
                    overlayClass.getType(),
                    "morpheFadeDuration",
                    "J",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    ImmutableLongEncodedValue(1000L),
                    null,
                    null
                ).toMutable()
            )
        }

        addFieldIfMissing("morpheStockColor", "I", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheStockWidth", "I", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheStockRetention", "I", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheStockAlphaDecay", "F", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheStockWidthDecay", "F", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheLastPrefCheck", "J", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheIsRainbow", "Z", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheCustomApplied", "Z", AccessFlags.PUBLIC.value)

        // 2. Initialize morpheFadeDuration in GestureOverlayView.<clinit>
        val clinitMethod = overlayClass.getMutableMethods().firstOrNull { it.getName() == "<clinit>" }
        if (clinitMethod != null) {
            overlayClass.getMutableMethods().remove(clinitMethod)
        }
        val newClinit = ImmutableMethod(
            overlayClass.getType(),
            "<clinit>",
            emptyList(),
            "V",
            AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            MutableMethodImplementation(2)
        ).toMutable()
        newClinit.addInstructions(
            0,
            """
            const-wide/16 v0, 0x3e8
            sput-wide v0, ${overlayClass.type}->morpheFadeDuration:J
            return-void
            """.trimIndent()
        )
        overlayClass.getMutableMethods().add(newClinit)

        // 3. Add morpheOnDrawHook to GestureOverlayView
        val onDrawHookName = "morpheOnDrawHook"
        if (overlayClass.getMutableMethods().none { it.getName() == onDrawHookName }) {
            val onDrawHookSmali = """
                :try_start_draw
                # 1. If morpheIsRainbow is true, update hue on every animation frame
                iget-boolean v0, p0, ${overlayClass.type}->morpheIsRainbow:Z
                if-eqz v0, :cond_check_time
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v0
                const-wide/16 v2, 0x6
                div-long/2addr v0, v2
                const-wide/16 v2, 0x168
                rem-long/2addr v0, v2
                long-to-float v0, v0

                const/4 v1, 0x3
                new-array v1, v1, [F
                const/4 v2, 0x0
                aput v0, v1, v2
                const/4 v0, 0x1
                const/high16 v2, 0x3f800000 # 1.0f
                aput v2, v1, v0
                const/4 v0, 0x2
                aput v2, v1, v0

                invoke-static {v1}, Landroid/graphics/Color;->HSVToColor([F)I
                move-result v0
                invoke-virtual {p0, v0}, ${overlayClass.type}->$colorSetterName(I)V

                :cond_check_time
                # 2. Check SharedPreferences at most once every 500ms
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v0
                iget-wide v2, p0, ${overlayClass.type}->morpheLastPrefCheck:J
                sub-long v2, v0, v2
                const-wide/16 v4, 0x1f4 # 500ms
                cmp-long v2, v2, v4
                if-ltz v2, :cond_return
                iput-wide v0, p0, ${overlayClass.type}->morpheLastPrefCheck:J
                invoke-direct {p0}, ${overlayClass.type}->morpheApplyCustomTrailSettings()V

                :cond_return
                :try_end_draw
                .catch Ljava/lang/Throwable; {:try_start_draw .. :try_end_draw} :catch_draw
                :catch_draw
                return-void
            """.trimIndent()

            overlayClass.getMutableMethods().add(
                ImmutableMethod(
                    overlayClass.getType(),
                    onDrawHookName,
                    emptyList(),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                    null,
                    null,
                    MutableMethodImplementation(10)
                ).toMutable().apply {
                    addInstructions(0, onDrawHookSmali)
                }
            )
        }

        // 4. Add morpheApplyCustomTrailSettings to GestureOverlayView
        val applySettingsMethodName = "morpheApplyCustomTrailSettings"
        if (overlayClass.getMutableMethods().none { it.getName() == applySettingsMethodName }) {
            val applySettingsSmali = """
                :try_start_apply
                invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v0
                if-nez v0, :cond_ctx_ok
                return-void

                :cond_ctx_ok
                invoke-virtual {v0}, Landroid/content/Context;->isDeviceProtectedStorage()Z
                move-result v1
                if-eqz v1, :cond_try_de
                move-object v1, v0
                goto :cond_read_de

                :cond_try_de
                invoke-virtual {v0}, Landroid/content/Context;->createDeviceProtectedStorageContext()Landroid/content/Context;
                move-result-object v1

                :cond_read_de
                if-eqz v1, :cond_fallback_ce
                invoke-static {v1}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                move-result-object v1
                if-eqz v1, :cond_fallback_ce
                goto :cond_prefs_ok

                :cond_fallback_ce
                invoke-static {v0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                move-result-object v1
                if-nez v1, :cond_prefs_ok
                return-void

                :cond_prefs_ok
                # 1. Master Customization Toggle (default true)
                const-string v2, "pref_key_glide_trail_custom_enabled"
                const/4 v3, 0x1
                invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
                move-result v2
                if-nez v2, :cond_custom_enabled

                # Master toggle is OFF. Check if customizations were previously applied.
                iget-boolean v2, p0, ${overlayClass.type}->morpheCustomApplied:Z
                if-nez v2, :cond_revert_stock
                # Never customized, pure stock state. Ensure fade duration is stock 1000L and exit immediately.
                const-wide/16 v2, 0x3e8
                sput-wide v2, ${overlayClass.type}->morpheFadeDuration:J
                return-void

                :cond_revert_stock
                const/4 v2, 0x0
                iput-boolean v2, p0, ${overlayClass.type}->morpheCustomApplied:Z
                iput-boolean v2, p0, ${overlayClass.type}->morpheIsRainbow:Z
                const-wide/16 v2, 0x3e8
                sput-wide v2, ${overlayClass.type}->morpheFadeDuration:J

                iget v2, p0, ${overlayClass.type}->morpheStockWidth:I
                if-lez v2, :cond_skip_w
                iput v2, p0, ${overlayClass.type}->b:I
                :cond_skip_w

                iget v2, p0, ${overlayClass.type}->morpheStockRetention:I
                if-lez v2, :cond_skip_ret
                iput v2, p0, ${overlayClass.type}->d:I
                :cond_skip_ret

                iget v2, p0, ${overlayClass.type}->morpheStockAlphaDecay:F
                const/4 v3, 0x0
                cmpl-float v3, v2, v3
                if-lez v3, :cond_skip_ad
                iput v2, p0, ${overlayClass.type}->e:F
                :cond_skip_ad

                iget v2, p0, ${overlayClass.type}->morpheStockWidthDecay:F
                const/4 v3, 0x0
                cmpl-float v3, v2, v3
                if-lez v3, :cond_skip_wd
                iput v2, p0, ${overlayClass.type}->f:F
                :cond_skip_wd

                iget v2, p0, ${overlayClass.type}->morpheStockColor:I
                if-eqz v2, :cond_skip_color
                invoke-virtual {p0, v2}, ${overlayClass.type}->$colorSetterName(I)V
                :cond_skip_color

                return-void

                :cond_custom_enabled
                const/4 v2, 0x1
                iput-boolean v2, p0, ${overlayClass.type}->morpheCustomApplied:Z

                # 2. Color & Rainbow Check
                const-string v2, "pref_key_glide_trail_rainbow"
                const/4 v3, 0x0
                invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
                move-result v2
                iput-boolean v2, p0, ${overlayClass.type}->morpheIsRainbow:Z
                if-eqz v2, :cond_check_custom_color
                goto :cond_speed_check

                :cond_check_custom_color
                const-string v2, "pref_key_glide_trail_custom_color"
                const/4 v3, 0x0
                invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
                move-result v2
                if-eqz v2, :cond_check_stock_color
                invoke-virtual {p0, v2}, ${overlayClass.type}->$colorSetterName(I)V
                goto :cond_speed_check

                :cond_check_stock_color
                iget v2, p0, ${overlayClass.type}->morpheStockColor:I
                if-eqz v2, :cond_speed_check
                invoke-virtual {p0, v2}, ${overlayClass.type}->$colorSetterName(I)V

                # 3. Speed / Fade Duration Slider (ms)
                :cond_speed_check
                const-string v2, "pref_key_glide_trail_speed_ms"
                const/16 v3, 0x3e8 # 1000ms default
                invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
                move-result v2
                const/16 v3, 0xc8 # 200ms min
                if-ge v2, v3, :cond_speed_clamped
                const/16 v2, 0xc8
                :cond_speed_clamped
                int-to-long v2, v2
                sput-wide v2, ${overlayClass.type}->morpheFadeDuration:J

                # 4. Width / Thickness Slider (dp)
                :cond_width_check
                invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v2
                if-nez v2, :cond_res_ok
                goto :cond_length_check

                :cond_res_ok
                invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v2
                if-nez v2, :cond_dm_ok
                goto :cond_length_check

                :cond_dm_ok
                iget v2, v2, Landroid/util/DisplayMetrics;->density:F

                const-string v3, "pref_key_glide_trail_width_dp"
                const/16 v4, 0xd # 13dp default
                invoke-interface {v1, v3, v4}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
                move-result v3
                const/4 v4, 0x2 # 2dp min
                if-ge v3, v4, :cond_width_clamped
                const/4 v3, 0x2
                :cond_width_clamped
                int-to-float v3, v3
                mul-float/2addr v3, v2
                float-to-int v2, v3
                iput v2, p0, ${overlayClass.type}->b:I

                # 5. Length / Retention Points Slider
                :cond_length_check
                const-string v2, "pref_key_glide_trail_length_pts"
                const/16 v3, 0x14 # 20 pts default
                invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
                move-result v2
                const/4 v3, 0x5 # 5 pts min
                if-ge v2, v3, :cond_length_clamped
                const/4 v2, 0x5
                :cond_length_clamped
                iput v2, p0, ${overlayClass.type}->d:I

                # Dynamic decay rates:
                # alphaDecay = 2.0f / length (e:F)
                # widthDecay = 1.0f / length (f:F)
                int-to-float v3, v2
                const/high16 v4, 0x40000000 # 2.0f
                div-float/2addr v4, v3
                iput v4, p0, ${overlayClass.type}->e:F

                const/high16 v4, 0x3f800000 # 1.0f
                div-float/2addr v4, v3
                iput v4, p0, ${overlayClass.type}->f:F

                :cond_finish
                :try_end_apply
                .catch Ljava/lang/Throwable; {:try_start_apply .. :try_end_apply} :catch_apply
                :catch_apply
                return-void
            """.trimIndent()

            overlayClass.getMutableMethods().add(
                ImmutableMethod(
                    overlayClass.getType(),
                    applySettingsMethodName,
                    emptyList(),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                    null,
                    null,
                    MutableMethodImplementation(15)
                ).toMutable().apply {
                    addInstructions(0, applySettingsSmali)
                }
            )
        }

        // 5. Hook the overlay initialiser: `c(Context, AttributeSet)` in 18.0.3, `d(...)` in 18.6.3
        val initMethod = overlayClass.getMutableMethods().firstOrNull { m ->
            (m.getName() == "c" || m.getName() == "d") && m.getParameterTypes().size == 2 &&
            m.getParameterTypes()[0] == "Landroid/content/Context;" &&
            m.getParameterTypes()[1] == "Landroid/util/AttributeSet;"
        } ?: error("Overlay initialiser c/d(Context, AttributeSet) not found in GestureOverlayView")

        val initImpl = initMethod.implementation ?: error("No implementation in GestureOverlayView.c")

        // 5a. Save stock color before b(I)V call
        val bCallIndex = initImpl.instructions.indexOfLast { ins ->
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
            (ins as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString()
                ?.let { it.contains("->b(I)V") || it.contains("->c(I)V") } == true
        }
        if (bCallIndex >= 0) {
            initMethod.addInstructions(
                bCallIndex,
                """
                iput v0, p0, ${overlayClass.type}->morpheStockColor:I
                """.trimIndent()
            )
        }

        // 5b. Save stock width, retention, and decay rates right before return-void
        val returnVoidIndex = initImpl.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnVoidIndex >= 0) {
            val backupSmali = """
                iget v0, p0, ${overlayClass.type}->b:I
                iput v0, p0, ${overlayClass.type}->morpheStockWidth:I
                iget v0, p0, ${overlayClass.type}->d:I
                iput v0, p0, ${overlayClass.type}->morpheStockRetention:I
                iget v0, p0, ${overlayClass.type}->e:F
                iput v0, p0, ${overlayClass.type}->morpheStockAlphaDecay:F
                iget v0, p0, ${overlayClass.type}->f:F
                iput v0, p0, ${overlayClass.type}->morpheStockWidthDecay:F
                invoke-direct {p0}, ${overlayClass.type}->morpheApplyCustomTrailSettings()V
            """.trimIndent()
            initMethod.addInstructions(returnVoidIndex, backupSmali)
        }

        // 6. Hook GestureOverlayView.onDraw(Canvas) at index 0
        val onDrawMethod = overlayClass.getMutableMethods().firstOrNull { m ->
            m.getName() == "onDraw" && m.getParameterTypes().size == 1 &&
            m.getParameterTypes()[0] == "Landroid/graphics/Canvas;"
        } ?: error("Method onDraw(Canvas) not found in GestureOverlayView")

        onDrawMethod.addInstructions(
            0,
            """
            invoke-direct {p0}, ${overlayClass.type}->morpheOnDrawHook()V
            """.trimIndent()
        )

        // 6b. Hook GestureOverlayView.onSizeChanged to apply custom settings on view resize / display
        val onSizeChangedMethod = overlayClass.getMutableMethods().firstOrNull { m ->
            m.getName() == "onSizeChanged" && m.getParameterTypes().size == 4
        }
        if (onSizeChangedMethod != null) {
            val sizeImpl = onSizeChangedMethod.implementation
            val returnVoidIndex = sizeImpl?.instructions?.indexOfLast { it.opcode == Opcode.RETURN_VOID } ?: -1
            if (returnVoidIndex >= 0) {
                onSizeChangedMethod.addInstructions(
                    returnVoidIndex,
                    """
                    invoke-direct {p0}, ${overlayClass.type}->morpheApplyCustomTrailSettings()V
                    """.trimIndent()
                )
            }
        }

        // 7. Hook mvs.g (Gesture path processor) to use dynamic fade duration
        val mvsField = overlayClass.getMutableFields().firstOrNull { field ->
            val cls = classDefByOrNull(field.getType())
            cls != null && cls.getMethods().any { m ->
                m.getName() == "g" && m.getReturnType() == "Z" && m.getParameterTypes().size == 3 &&
                m.getParameterTypes()[0] == "Ljava/util/List;" && m.getParameterTypes()[2] == "J"
            }
        }
        // The 1000L fade constant lived in the gesture-path processor (`mvs.g`) in 18.0.3.
        // 18.6.3 deleted that method (only `<init>` and `av(I)Lmvc;` remain), so the
        // replacement is best-effort: apply it only when the legacy shape still exists.
        val mvsType = mvsField?.getType() ?: "Lmvs;"
        val mvsClass = mutableClassDefByOrNull(mvsType)
        val gMethod = mvsClass?.getMutableMethods()?.firstOrNull { m ->
            m.getName() == "g" && m.getReturnType() == "Z" && m.getParameterTypes().size == 3 &&
            m.getParameterTypes()[0] == "Ljava/util/List;" && m.getParameterTypes()[2] == "J"
        }

        val gImpl = gMethod?.implementation
        if (gMethod != null && gImpl != null) {
            val gInstructions = gImpl.instructions.toList()
            val const1000Index = gInstructions.indexOfFirst { ins ->
                ins.opcode == Opcode.CONST_WIDE_16 && (ins as? WideLiteralInstruction)?.wideLiteral == 1000L
            }
            if (const1000Index >= 0) {
                val ins = gInstructions[const1000Index] as OneRegisterInstruction
                val targetReg = ins.registerA
                gMethod.replaceInstruction(
                    const1000Index,
                    "sget-wide v$targetReg, ${overlayClass.type}->morpheFadeDuration:J"
                )
            }
        }

        // 8. Hook PreferenceFragmentCompat (cdr.aA) to handle custom preference clicks safely
        val cdrClass = mutableClassDefByOrNull("Lcdr;")
        if (cdrClass != null) {
            val aAMethod = cdrClass.methods.firstOrNull {
                it.getName() == "aA" && it.getParameterTypes().size == 1 &&
                it.getParameterTypes()[0] == "Landroidx/preference/Preference;"
            }
            if (aAMethod != null) {
                val cdrClickSmali = """
                    :try_start_click
                    invoke-static {p1}, Ldev/custom/gboardpatches/ui/GlideTrailPreferences;->onPreferenceClick(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_click_orig
                    const/4 v0, 0x1
                    return v0
                    :cond_click_orig
                    :try_end_click
                    .catch Ljava/lang/Throwable; {:try_start_click .. :try_end_click} :catch_click
                    :catch_click
                """.trimIndent()
                aAMethod.addInstructions(0, cdrClickSmali)
            }
        }

        // 9. Hook CommonPreferenceFragment base (doe.aB) to initialize active preference summaries
        val doeClass = mutableClassDefByOrNull("Ldoe;")
        if (doeClass != null) {
            val aBMethod = doeClass.methods.firstOrNull {
                it.getName() == "aB" && it.getParameterTypes().size == 1 &&
                it.getParameterTypes()[0] == "Landroidx/preference/PreferenceGroup;"
            }
            if (aBMethod != null) {
                val doeSummarySmali = """
                    :try_start_summaries
                    invoke-static {p1}, Ldev/custom/gboardpatches/ui/GlideTrailPreferences;->initSummaries(Ljava/lang/Object;)V
                    :try_end_summaries
                    .catch Ljava/lang/Throwable; {:try_start_summaries .. :try_end_summaries} :catch_summaries
                    :catch_summaries
                """.trimIndent()
                aBMethod.addInstructions(0, doeSummarySmali)
            }
        }

        // 10. 18.6.3 replaces the obfuscated preference-fragment bases (cdr/doe) with
        //     CommonPreferenceFragment: `p(Preference)` dispatches clicks and
        //     `aH(int, PreferenceGroup)` loads a preference group.
        val commonFragment = mutableClassDefByOrNull(
            "Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;"
        )
        if (commonFragment != null) {
            val clickMethod = commonFragment.methods.firstOrNull {
                it.getName() == "p" && it.getParameterTypes().size == 1 &&
                it.getParameterTypes()[0].toString() == "Landroidx/preference/Preference;"
            }
            if (clickMethod != null) {
                val clickSmali = """
                    :try_start_click
                    invoke-static {p1}, Ldev/custom/gboardpatches/ui/GlideTrailPreferences;->onPreferenceClick(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :cond_click_orig
                    return-void
                    :cond_click_orig
                    :try_end_click
                    .catch Ljava/lang/Throwable; {:try_start_click .. :try_end_click} :catch_click
                    :catch_click
                """.trimIndent()
                clickMethod.addInstructions(0, clickSmali)
            }

            val groupMethods = commonFragment.methods.filter {
                it.returnType == "V" && it.getParameterTypes().size == 2 && it.getParameterTypes()[0] == "I" &&
                it.getParameterTypes()[1].toString() == "Landroidx/preference/PreferenceGroup;"
            }
            // 18.5.4 has two group loaders (aJ/aZ), so hook every (int, PreferenceGroup) match.
            for (groupMethod in groupMethods) {
                groupMethod.injectStaticCallOnParamType(
                    hookOwner = "Ldev/custom/gboardpatches/ui/GlideTrailPreferences;",
                    hookName = "initSummaries",
                    hookParameterTypes = listOf("Ljava/lang/Object;"),
                    targetType = "Landroidx/preference/PreferenceGroup;"
                )
            }
        }
    }
}

