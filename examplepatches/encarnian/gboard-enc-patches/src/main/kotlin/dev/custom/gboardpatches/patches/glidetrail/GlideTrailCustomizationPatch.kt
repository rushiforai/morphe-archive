package dev.custom.gboardpatches.patches.glidetrail

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.value.ImmutableLongEncodedValue
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch

private const val OVERLAY_TYPE = "Lcom/google/android/apps/inputmethod/libs/gestureui/GestureOverlayView;"
private const val UI_BRIDGE_CLASS = "Ldev/custom/gboardpatches/ui/GlideTrailPreferences;"

/**
 * Standalone Morphe bytecode patch that enables deep customization of Gboard's glide typing trail.
 *
 * Features:
 * - Color: Dynamic Rainbow RGB (with configurable cycle speed) or HSV Color Wheel + Hex input.
 * - Opacity: Continuous slider (10% to 100%) mapped to native track alpha (25-255).
 * - Speed / Fade Duration: Continuous slider (200ms to 4000ms).
 * - Width / Thickness: Continuous slider (2dp to 40dp).
 * - Length & Taper: Continuous slider (5 to 100 points) with proportional smooth tail taper.
 * - Zero-GC color caching: avoids rebuilding ColorMatrixColorFilter unless the active color changes.
 *
 * All target fields & methods on GestureOverlayView and its path processor are resolved dynamically
 * at patch time for compatibility across Gboard 18.0.3, 18.8.3, and future builds.
 */
val glideTrailCustomizationPatch = bytecodePatch(
    name = "Glide Trail Customization",
    description = "Allows customizing glide typing trail color (Rainbow RGB with speed control, Color Wheel + Hex), opacity, fade duration, thickness, and smooth tapered length.",
    default = true
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(glideTrailSettingsPatch, gboardSettingsUiBridgePatch)

    execute {
        val overlayClass = mutableClassDefBy(OVERLAY_TYPE)

        // 1. Dynamically discover GestureOverlayView init helper method (Context, AttributeSet)V (excluding <init>)
        val initMethod = overlayClass.methods.firstOrNull { m ->
            m.name != "<init>" &&
                m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.parameterTypes[1].toString() == "Landroid/util/AttributeSet;"
        } ?: error("Init helper method (Context, AttributeSet)V not found in GestureOverlayView")

        val initImpl = initMethod.implementation ?: error("No implementation in GestureOverlayView init method")
        val initInstructions = initImpl.instructions.toList()

        // 2. Dynamically discover width, alpha, retention, alphaDecay, widthDecay fields & setColor(I)V method
        var widthField = "b"
        var alphaField = "c"
        var retentionField = "d"
        var alphaDecayField = "e"
        var widthDecayField = "f"
        var lastAttrMarker: String? = null
        var sawWidthDecay = false

        for (ins in initInstructions) {
            if (ins is ReferenceInstruction) {
                val ref = ins.reference
                if (ref is StringReference) {
                    when (ref.string) {
                        "gesture_track_width_dp",
                        "gesture_track_alpha",
                        "alpha_decay_per_step",
                        "width_decay_per_step" -> lastAttrMarker = ref.string
                    }
                } else if (ins.opcode == Opcode.IPUT && ref is FieldReference && ref.definingClass == OVERLAY_TYPE) {
                    when {
                        lastAttrMarker == "gesture_track_width_dp" && ref.type == "I" -> {
                            widthField = ref.name
                            lastAttrMarker = null
                        }
                        lastAttrMarker == "gesture_track_alpha" && ref.type == "I" -> {
                            alphaField = ref.name
                            lastAttrMarker = null
                        }
                        lastAttrMarker == "alpha_decay_per_step" && ref.type == "F" -> {
                            alphaDecayField = ref.name
                            lastAttrMarker = null
                        }
                        lastAttrMarker == "width_decay_per_step" && ref.type == "F" -> {
                            widthDecayField = ref.name
                            lastAttrMarker = null
                            sawWidthDecay = true
                        }
                        sawWidthDecay && ref.type == "I" -> {
                            retentionField = ref.name
                            sawWidthDecay = false
                        }
                    }
                }
            }
        }

        val setColorCallIndex = initInstructions.indexOfLast { ins ->
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                    mr.definingClass == OVERLAY_TYPE &&
                        mr.name != "setId" &&
                        mr.returnType == "V" &&
                        mr.parameterTypes.size == 1 &&
                        mr.parameterTypes[0].toString() == "I"
                } == true
        }
        if (setColorCallIndex < 0) {
            error("setColor(I)V invocation not found in GestureOverlayView init method")
        }
        val setColorCallIns = initInstructions[setColorCallIndex]
        val setColorMethodName = ((setColorCallIns as ReferenceInstruction).reference as MethodReference).name
        val setColorMethod = overlayClass.methods.firstOrNull { m ->
            m.name == setColorMethodName &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "I"
        } ?: error("Method $setColorMethodName(I)V not found in GestureOverlayView")

        // 3. Add custom state fields to GestureOverlayView
        fun addFieldIfMissing(name: String, type: String, accessFlags: Int) {
            if (overlayClass.fields.none { it.name == name }) {
                overlayClass.fields.add(
                    ImmutableField(
                        overlayClass.type, name, type, accessFlags, null, null, null
                    ).toMutable()
                )
            }
        }

        if (overlayClass.fields.none { it.name == "morpheFadeDuration" }) {
            overlayClass.fields.add(
                ImmutableField(
                    overlayClass.type,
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
        addFieldIfMissing("morpheStockAlpha", "I", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheStockRetention", "I", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheStockAlphaDecay", "F", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheStockWidthDecay", "F", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheLastPrefCheck", "J", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheLastAppliedColor", "I", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheActiveCustomColor", "I", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheRainbowDivisor", "J", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheIsRainbow", "Z", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheCustomApplied", "Z", AccessFlags.PUBLIC.value)
        addFieldIfMissing("morpheInternalColorCall", "Z", AccessFlags.PUBLIC.value)

        // 4. Ensure morpheFadeDuration is initialized in GestureOverlayView.<clinit>
        val clinitMethod = overlayClass.methods.firstOrNull { it.name == "<clinit>" }
        if (clinitMethod != null) {
            val clinitImpl = clinitMethod.implementation
            val retIdx = clinitImpl?.instructions?.indexOfLast { it.opcode == Opcode.RETURN_VOID } ?: -1
            if (retIdx >= 0 && (clinitImpl?.registerCount ?: 0) >= 2) {
                clinitMethod.addInstructions(
                    retIdx,
                    """
                    const-wide/16 v0, 0x3e8
                    sput-wide v0, $OVERLAY_TYPE->morpheFadeDuration:J
                    """.trimIndent()
                )
            } else {
                overlayClass.methods.remove(clinitMethod)
                val newClinit = ImmutableMethod(
                    overlayClass.type, "<clinit>", emptyList(), "V",
                    AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
                    null, null, MutableMethodImplementation(2)
                ).toMutable()
                newClinit.addInstructions(
                    0,
                    """
                    const-wide/16 v0, 0x3e8
                    sput-wide v0, $OVERLAY_TYPE->morpheFadeDuration:J
                    return-void
                    """.trimIndent()
                )
                overlayClass.methods.add(newClinit)
            }
        } else {
            val newClinit = ImmutableMethod(
                overlayClass.type, "<clinit>", emptyList(), "V",
                AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
                null, null, MutableMethodImplementation(2)
            ).toMutable()
            newClinit.addInstructions(
                0,
                """
                const-wide/16 v0, 0x3e8
                sput-wide v0, $OVERLAY_TYPE->morpheFadeDuration:J
                return-void
                """.trimIndent()
            )
            overlayClass.methods.add(newClinit)
        }

        // 4b. Add morpheSetColorInternal(I)V helper (marks call as internal and skips redundant filter allocations)
        val setColorInternalName = "morpheSetColorInternal"
        if (overlayClass.methods.none { it.name == setColorInternalName }) {
            val setColorInternalSmali = """
                iget v0, p0, $OVERLAY_TYPE->morpheLastAppliedColor:I
                if-eq p1, v0, :cond_skip_setcolor
                const/4 v0, 0x1
                iput-boolean v0, p0, $OVERLAY_TYPE->morpheInternalColorCall:Z
                invoke-virtual {p0, p1}, $OVERLAY_TYPE->$setColorMethodName(I)V
                const/4 v0, 0x0
                iput-boolean v0, p0, $OVERLAY_TYPE->morpheInternalColorCall:Z
                :cond_skip_setcolor
                return-void
            """.trimIndent()

            overlayClass.methods.add(
                ImmutableMethod(
                    overlayClass.type,
                    setColorInternalName,
                    listOf(ImmutableMethodParameter("I", null, null)),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                    null,
                    null,
                    MutableMethodImplementation(4)
                ).toMutable().apply {
                    addInstructions(0, setColorInternalSmali)
                }
            )
        }

        // 5. Add morpheOnDrawHook to GestureOverlayView
        val onDrawHookName = "morpheOnDrawHook"
        if (overlayClass.methods.none { it.name == onDrawHookName }) {
            val onDrawHookSmali = """
                :try_start_draw
                # 1. If Rainbow RGB mode is active, smoothly cycle hue with configured speed
                iget-boolean v0, p0, $OVERLAY_TYPE->morpheIsRainbow:Z
                if-eqz v0, :cond_check_time

                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v0
                iget-wide v2, p0, $OVERLAY_TYPE->morpheRainbowDivisor:J
                const-wide/16 v4, 0x1
                cmp-long v6, v2, v4
                if-gez v6, :cond_div_ok
                const-wide/16 v2, 0x6
                :cond_div_ok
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
                invoke-direct {p0, v0}, $OVERLAY_TYPE->$setColorInternalName(I)V

                :cond_check_time
                # 2. Refresh SharedPreferences at most once every 500ms
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v0
                iget-wide v2, p0, $OVERLAY_TYPE->morpheLastPrefCheck:J
                sub-long v2, v0, v2
                const-wide/16 v4, 0x1f4 # 500ms
                cmp-long v6, v2, v4
                if-ltz v6, :cond_return
                iput-wide v0, p0, $OVERLAY_TYPE->morpheLastPrefCheck:J
                invoke-direct {p0}, $OVERLAY_TYPE->morpheApplyCustomTrailSettings()V

                :cond_return
                :try_end_draw
                .catch Ljava/lang/Throwable; {:try_start_draw .. :try_end_draw} :catch_draw
                :catch_draw
                return-void
            """.trimIndent()

            overlayClass.methods.add(
                ImmutableMethod(
                    overlayClass.type,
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

        // 6. Add morpheApplyCustomTrailSettings to GestureOverlayView
        // Registers: v0=Context, v1-v2=scratch/long, v3=activeAlpha, v4=activeWidthPx, v5-v7=scratch, p0=v9
        val applySettingsMethodName = "morpheApplyCustomTrailSettings"
        if (overlayClass.methods.none { it.name == applySettingsMethodName }) {
            val applySettingsSmali = """
                :try_start_apply
                invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v0
                if-nez v0, :cond_ctx_ok
                return-void

                :cond_ctx_ok
                # 1. Master Customization Toggle (default true)
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_CUSTOM_ENABLED"
                const/4 v2, 0x1
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefBoolean(Landroid/content/Context;Ljava/lang/String;Z)Z
                move-result v1
                if-nez v1, :cond_custom_enabled

                # Master toggle is OFF. Revert to stock values if previously customized.
                iget-boolean v1, p0, $OVERLAY_TYPE->morpheCustomApplied:Z
                if-nez v1, :cond_revert_stock
                const-wide/16 v1, 0x3e8
                sput-wide v1, $OVERLAY_TYPE->morpheFadeDuration:J
                return-void

                :cond_revert_stock
                const/4 v1, 0x0
                iput-boolean v1, p0, $OVERLAY_TYPE->morpheCustomApplied:Z
                iput-boolean v1, p0, $OVERLAY_TYPE->morpheIsRainbow:Z
                iput v1, p0, $OVERLAY_TYPE->morpheActiveCustomColor:I
                const-wide/16 v1, 0x3e8
                sput-wide v1, $OVERLAY_TYPE->morpheFadeDuration:J

                iget v1, p0, $OVERLAY_TYPE->morpheStockWidth:I
                if-lez v1, :cond_skip_w
                iput v1, p0, $OVERLAY_TYPE->$widthField:I
                :cond_skip_w

                iget v1, p0, $OVERLAY_TYPE->morpheStockAlpha:I
                if-lez v1, :cond_skip_a
                iput v1, p0, $OVERLAY_TYPE->$alphaField:I
                :cond_skip_a

                iget v1, p0, $OVERLAY_TYPE->morpheStockRetention:I
                if-lez v1, :cond_skip_ret
                iput v1, p0, $OVERLAY_TYPE->$retentionField:I
                :cond_skip_ret

                iget v1, p0, $OVERLAY_TYPE->morpheStockAlphaDecay:F
                const/4 v2, 0x0
                cmpl-float v2, v1, v2
                if-lez v2, :cond_skip_ad
                iput v1, p0, $OVERLAY_TYPE->$alphaDecayField:F
                :cond_skip_ad

                iget v1, p0, $OVERLAY_TYPE->morpheStockWidthDecay:F
                const/4 v2, 0x0
                cmpl-float v2, v1, v2
                if-lez v2, :cond_skip_wd
                iput v1, p0, $OVERLAY_TYPE->$widthDecayField:F
                :cond_skip_wd

                iget v1, p0, $OVERLAY_TYPE->morpheStockColor:I
                if-eqz v1, :cond_skip_color
                invoke-direct {p0, v1}, $OVERLAY_TYPE->$setColorInternalName(I)V
                :cond_skip_color
                return-void

                :cond_custom_enabled
                const/4 v1, 0x1
                iput-boolean v1, p0, $OVERLAY_TYPE->morpheCustomApplied:Z

                # 2. Color & Rainbow Check
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_RAINBOW"
                const/4 v2, 0x0
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefBoolean(Landroid/content/Context;Ljava/lang/String;Z)Z
                move-result v1
                iput-boolean v1, p0, $OVERLAY_TYPE->morpheIsRainbow:Z
                if-eqz v1, :cond_check_custom_color

                const/4 v2, 0x0
                iput v2, p0, $OVERLAY_TYPE->morpheActiveCustomColor:I

                # Rainbow speed -> divisor = max(1, cycleMs / 360)
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_RAINBOW_SPEED"
                const/16 v2, 0x898 # 2200ms default
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v1
                const/16 v2, 0x168 # 360ms min
                if-ge v1, v2, :cond_rb_clamped
                const/16 v1, 0x168
                :cond_rb_clamped
                div-int/2addr v1, v2
                const/4 v2, 0x1
                if-ge v1, v2, :cond_rb_div_ok
                const/4 v1, 0x1
                :cond_rb_div_ok
                int-to-long v1, v1
                iput-wide v1, p0, $OVERLAY_TYPE->morpheRainbowDivisor:J
                goto :cond_opacity_check

                :cond_check_custom_color
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_CUSTOM_COLOR"
                const/4 v2, 0x0
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v1
                iput v1, p0, $OVERLAY_TYPE->morpheActiveCustomColor:I
                if-nez v1, :cond_apply_solid_color
                iget v1, p0, $OVERLAY_TYPE->morpheStockColor:I

                :cond_apply_solid_color
                if-eqz v1, :cond_opacity_check
                invoke-direct {p0, v1}, $OVERLAY_TYPE->$setColorInternalName(I)V

                # 3. Opacity Slider (10% - 100% -> track alpha 25 - 255 in v3)
                :cond_opacity_check
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_OPACITY"
                const/16 v2, 0x62 # 98% default (~250 alpha)
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v1
                const/16 v2, 0xa # 10% min
                if-ge v1, v2, :cond_op_min_ok
                const/16 v1, 0xa
                :cond_op_min_ok
                const/16 v2, 0x64 # 100% max
                if-le v1, v2, :cond_op_max_ok
                const/16 v1, 0x64
                :cond_op_max_ok
                mul-int/lit16 v3, v1, 0xff
                div-int/lit8 v3, v3, 0x64
                iput v3, p0, $OVERLAY_TYPE->$alphaField:I

                # 4. Speed / Fade Duration Slider (200ms - 4000ms)
                :cond_speed_check
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_SPEED_MS"
                const/16 v2, 0x3e8 # 1000ms default
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v1
                const/16 v2, 0xc8 # 200ms min
                if-ge v1, v2, :cond_speed_clamped
                const/16 v1, 0xc8
                :cond_speed_clamped
                int-to-long v1, v1
                sput-wide v1, $OVERLAY_TYPE->morpheFadeDuration:J

                # 5. Width / Thickness Slider (2dp - 40dp -> pixels in v4)
                :cond_width_check
                iget v4, p0, $OVERLAY_TYPE->$widthField:I
                invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v1
                if-nez v1, :cond_res_ok
                goto :cond_length_check

                :cond_res_ok
                invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v1
                if-nez v1, :cond_dm_ok
                goto :cond_length_check

                :cond_dm_ok
                iget v5, v1, Landroid/util/DisplayMetrics;->density:F
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_WIDTH_DP"
                const/16 v2, 0xd # 13dp default
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v1
                const/4 v2, 0x2 # 2dp min
                if-ge v1, v2, :cond_width_clamped
                const/4 v1, 0x2
                :cond_width_clamped
                int-to-float v1, v1
                mul-float/2addr v1, v5
                float-to-int v4, v1
                if-gtz v4, :cond_width_px_ok
                const/4 v4, 0x2
                :cond_width_px_ok
                iput v4, p0, $OVERLAY_TYPE->$widthField:I

                # 6. Length / Retention Points Slider + Proportional Smooth Taper Decay
                # In Gboard's path renderer:
                #   alpha = c - e * stepsBehind   (c is 0..255, e is alpha subtracted per step)
                #   width = b - f * stepsBehind   (b is px,     f is px subtracted per step)
                # Setting e = alpha / length and f = widthPx / length gives a smooth, proportional
                # taper from full fingertip width/opacity down to a crisp point at any length!
                :cond_length_check
                const-string v1, "$PREF_KEY_GLIDE_TRAIL_LENGTH_PTS"
                const/16 v2, 0x14 # 20 pts default
                invoke-static {v0, v1, v2}, $UI_BRIDGE_CLASS->getPrefInt(Landroid/content/Context;Ljava/lang/String;I)I
                move-result v1
                const/4 v2, 0x5 # 5 pts min
                if-ge v1, v2, :cond_length_clamped
                const/4 v1, 0x5
                :cond_length_clamped
                iput v1, p0, $OVERLAY_TYPE->$retentionField:I

                int-to-float v5, v1 # lengthF

                int-to-float v6, v3 # activeAlphaF (25..255)
                div-float/2addr v6, v5
                iput v6, p0, $OVERLAY_TYPE->$alphaDecayField:F

                int-to-float v6, v4 # activeWidthPxF
                div-float/2addr v6, v5
                iput v6, p0, $OVERLAY_TYPE->$widthDecayField:F

                :try_end_apply
                .catch Ljava/lang/Throwable; {:try_start_apply .. :try_end_apply} :catch_apply
                :catch_apply
                return-void
            """.trimIndent()

            overlayClass.methods.add(
                ImmutableMethod(
                    overlayClass.type,
                    applySettingsMethodName,
                    emptyList(),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                    null,
                    null,
                    MutableMethodImplementation(10)
                ).toMutable().apply {
                    addInstructions(0, applySettingsSmali)
                }
            )
        }

        // 7. Hook GestureOverlayView setColor(I)V (implements Gboard's theme-colorable interface Ltoz/Lstm).
        // Gboard's theme applier invokes setColor(themeBlue) asynchronously after inflation and on theme refreshes.
        // Intercepting it here keeps morpheLastAppliedColor synchronized, tracks live stock theme color,
        // and prevents Gboard from resetting an active custom or rainbow color back to theme blue.
        setColorMethod.addInstructions(
            0,
            """
            iget-boolean v0, p0, $OVERLAY_TYPE->morpheInternalColorCall:Z
            if-eqz v0, :cond_morphe_ext_color
            const/4 v0, 0x0
            iput-boolean v0, p0, $OVERLAY_TYPE->morpheInternalColorCall:Z
            iput p1, p0, $OVERLAY_TYPE->morpheLastAppliedColor:I
            goto :cond_morphe_apply_color

            :cond_morphe_ext_color
            iput p1, p0, $OVERLAY_TYPE->morpheStockColor:I

            iget-boolean v0, p0, $OVERLAY_TYPE->morpheCustomApplied:Z
            if-eqz v0, :cond_morphe_ext_stock

            iget-boolean v0, p0, $OVERLAY_TYPE->morpheIsRainbow:Z
            if-eqz v0, :cond_morphe_ext_solid
            iget v0, p0, $OVERLAY_TYPE->morpheLastAppliedColor:I
            if-eqz v0, :cond_morphe_ext_stock
            return-void

            :cond_morphe_ext_solid
            iget v0, p0, $OVERLAY_TYPE->morpheActiveCustomColor:I
            if-eqz v0, :cond_morphe_ext_stock
            move p1, v0
            iget v0, p0, $OVERLAY_TYPE->morpheLastAppliedColor:I
            if-ne p1, v0, :cond_morphe_ext_stock
            return-void

            :cond_morphe_ext_stock
            iput p1, p0, $OVERLAY_TYPE->morpheLastAppliedColor:I

            :cond_morphe_apply_color
            nop
            """.trimIndent()
        )

        // 7b. Capture stock width, alpha, retention, decay rates right before return-void, then apply prefs
        val returnVoidIndex = initImpl.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnVoidIndex >= 0) {
            val backupSmali = """
                iget v0, p0, $OVERLAY_TYPE->$widthField:I
                iput v0, p0, $OVERLAY_TYPE->morpheStockWidth:I
                iget v0, p0, $OVERLAY_TYPE->$alphaField:I
                iput v0, p0, $OVERLAY_TYPE->morpheStockAlpha:I
                iget v0, p0, $OVERLAY_TYPE->$retentionField:I
                iput v0, p0, $OVERLAY_TYPE->morpheStockRetention:I
                iget v0, p0, $OVERLAY_TYPE->$alphaDecayField:F
                iput v0, p0, $OVERLAY_TYPE->morpheStockAlphaDecay:F
                iget v0, p0, $OVERLAY_TYPE->$widthDecayField:F
                iput v0, p0, $OVERLAY_TYPE->morpheStockWidthDecay:F
                const-wide/16 v0, 0x6
                iput-wide v0, p0, $OVERLAY_TYPE->morpheRainbowDivisor:J
                invoke-direct {p0}, $OVERLAY_TYPE->morpheApplyCustomTrailSettings()V
            """.trimIndent()
            initMethod.addInstructions(returnVoidIndex, backupSmali)
        }

        // 8. Hook GestureOverlayView.onDraw(Canvas) at index 0
        val onDrawMethod = overlayClass.methods.firstOrNull { m ->
            m.name == "onDraw" && m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/graphics/Canvas;"
        } ?: error("Method onDraw(Canvas) not found in GestureOverlayView")

        onDrawMethod.addInstructions(
            0,
            """
            invoke-direct {p0}, $OVERLAY_TYPE->morpheOnDrawHook()V
            """.trimIndent()
        )

        // 9. Hook GestureOverlayView.onSizeChanged(IIII)V to refresh custom settings on keyboard show/resize
        val onSizeChangedMethod = overlayClass.methods.firstOrNull { m ->
            m.name == "onSizeChanged" && m.parameterTypes.size == 4
        }
        if (onSizeChangedMethod != null) {
            val sizeImpl = onSizeChangedMethod.implementation
            val sizeRetIdx = sizeImpl?.instructions?.indexOfLast { it.opcode == Opcode.RETURN_VOID } ?: -1
            if (sizeRetIdx >= 0) {
                onSizeChangedMethod.addInstructions(
                    sizeRetIdx,
                    """
                    invoke-direct {p0}, $OVERLAY_TYPE->morpheApplyCustomTrailSettings()V
                    """.trimIndent()
                )
            }
        }

        // 10. Dynamically locate gesture path processor (mvs in 18.0.3, niv in 18.8.3) and hook 1000L fade duration
        var pathProcessorType: String? = null
        var pathDrawMethodName: String? = null
        for (field in overlayClass.fields) {
            val cls = classDefByOrNull(field.type) ?: continue
            val candidate = cls.methods.firstOrNull { m ->
                m.returnType == "Z" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes[0].toString() == "Ljava/util/List;" &&
                    m.parameterTypes[2].toString() == "J" &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.CONST_WIDE_16 && (ins as? WideLiteralInstruction)?.wideLiteral == 1000L
                    } == true
            }
            if (candidate != null) {
                pathProcessorType = field.type
                pathDrawMethodName = candidate.name
                break
            }
        }
        val procType = pathProcessorType ?: error("Gesture path processor class not found via GestureOverlayView fields")
        val drawName = pathDrawMethodName ?: error("Gesture path draw method not found in $procType")

        val procClass = mutableClassDefBy(procType)
        val drawMethod = procClass.methods.first { m ->
            m.name == drawName &&
                m.returnType == "Z" &&
                m.parameterTypes.size == 3 &&
                m.parameterTypes[0].toString() == "Ljava/util/List;" &&
                m.parameterTypes[2].toString() == "J"
        }
        val drawImpl = drawMethod.implementation ?: error("No implementation in $procType->$drawName")
        val drawInstructions = drawImpl.instructions.toList()
        val const1000Index = drawInstructions.indexOfFirst { ins ->
            ins.opcode == Opcode.CONST_WIDE_16 && (ins as? WideLiteralInstruction)?.wideLiteral == 1000L
        }
        if (const1000Index < 0) {
            error("Hardcoded 1000L fade duration not found in $procType->$drawName")
        }
        val targetReg = (drawInstructions[const1000Index] as OneRegisterInstruction).registerA
        drawMethod.replaceInstruction(
            const1000Index,
            "sget-wide v$targetReg, $OVERLAY_TYPE->morpheFadeDuration:J"
        )
    }
}
