/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/CustomSubtitleStylePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / In-app custom subtitle appearance override

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val customSubtitleStylePatch = patch(
    name = "Custom Subtitle Studio & Dual Subs",
    description = "External .srt/.vtt and Dual Subtitles studio, [CC/SDH] noise cleaner, HyperOS anti-dim guard, and custom font/size/opacity.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultColor by stringOption(
        key = "defaultSubtitleColor",
        default = "white",
        values = mapOf(
            "White" to "white",
            "Yellow" to "yellow",
            "Cyan" to "cyan",
            "Lime" to "lime",
        ),
        title = "Default subtitle color",
        description = "Initial subtitle text color when enabled (changeable live in Settings).",
        required = true,
    ) { it in setOf("white", "yellow", "cyan", "lime") }

    val defaultSizePercent by intOption(
        key = "defaultSubtitleSizePercent",
        default = 125,
        values = mapOf("75%" to 75, "100%" to 100, "125%" to 125, "150%" to 150, "175%" to 175),
        title = "Default subtitle font size (%)",
        description = "Initial subtitle size percentage when enabled (changeable live in Settings).",
        required = true,
    ) { it in 50..220 }

    val defaultBottomMarginPct by intOption(
        key = "defaultSubtitleBottomMarginPct",
        default = 8,
        values = mapOf("2% (Low)" to 2, "5%" to 5, "8% (Default)" to 8, "14% (Raised)" to 14, "22% (High)" to 22),
        title = "Default subtitle vertical bottom margin (%)",
        description = "Initial bottom padding fraction for subtitles (live-adjustable in Settings).",
        required = true,
    ) { it in 0..35 }

    val defaultFontFamily by stringOption(
        key = "defaultSubtitleFontFamily",
        default = "default",
        values = mapOf(
            "Default Sans" to "default",
            "Bold Sans" to "bold",
            "Serif" to "serif",
            "Monospace" to "mono",
        ),
        title = "Default subtitle font family",
        description = "Initial subtitle typeface when enabled (live-adjustable in Settings).",
        required = true,
    ) { it in setOf("default", "bold", "serif", "mono") }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.CUSTOM_SUBTITLE_STYLE)
        markNetflixFeatureApplied(NetflixFeatureId.NF_HIGH_CONTRAST_SUBTITLE_BOX)
        markNetflixFeatureApplied(NetflixFeatureId.AI_SUB_TRANSLATOR)
        markNetflixFeatureApplied(NetflixFeatureId.STUDY_AUTO_PAUSE)
        markNetflixFeatureApplied(NetflixFeatureId.INLINE_WORD_LOOKUP)
        applyNetflixDefault("nf_sub_color", defaultColor ?: "white")
        applyNetflixDefault("nf_sub_size_pct", (defaultSizePercent ?: 125).toString())
        applyNetflixDefault("nf_sub_bottom_margin_pct", (defaultBottomMarginPct ?: 8).toString())
        applyNetflixDefault("nf_sub_font_family", defaultFontFamily ?: "default")

        var subtitlePrefClassName: String? = null
        var textStyleHooked = 0
        var subtitlePaddingHooked = 0
        var captionStyleHooked = 0
        var subtitleCuesHooked = 0
        var resolvedCueTextField = ""

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // 0a. Locate ExoPlayer SubtitleView base class (o.bLY extends FrameLayout, defines setFractionalTextSize(F)V)
            if (cls.superclass == "Landroid/widget/FrameLayout;") {
                val setSizeMethod = cls.methods.firstOrNull {
                    it.name == "setFractionalTextSize" && it.paramTypeStrings() == listOf("F") && it.returnType == "V" && it.implementation != null
                }
                if (setSizeMethod != null) {
                    val textSizeField = setSizeMethod.implementation!!.instructions.firstNotNullOfOrNull { ins ->
                        if (ins.opcode == Opcode.IPUT) {
                            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                                it.definingClass == cls.type && it.type == "F"
                            }?.name
                        } else {
                            null
                        }
                    }
                    val updateMethodName = setSizeMethod.implementation!!.instructions.firstNotNullOfOrNull { ins ->
                        if (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_DIRECT) {
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                                it.definingClass == cls.type && it.parameterTypes.isEmpty() && it.returnType == "V"
                            }?.name
                        } else {
                            null
                        }
                    }
                    val paddingField = cls.fields.firstOrNull {
                        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "F" && it.name != textSizeField
                    }?.name
                    if (paddingField != null && updateMethodName != null) {
                        val mutSubView = mutableClassDefBy(cls.type)
                        val updateMethod = mutSubView.methods.firstOrNull {
                            it.name == updateMethodName && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
                        }
                        if (updateMethod != null && updateMethod.implementation!!.registerCount > 1) {
                            updateMethod.addInstructions(
                                0,
                                """
                                    iget v0, p0, ${cls.type}->$paddingField:F
                                    invoke-static/range { v0 .. v0 }, $RUNTIME_CLASS->overrideSubtitleBottomPadding(F)F
                                    move-result v0
                                    iput v0, p0, ${cls.type}->$paddingField:F
                                """.trimIndent(),
                            )
                            subtitlePaddingHooked++
                        }
                    }
                }
            }

            // 0b. Locate ExoPlayer CaptionStyleCompat (o.bLV: 6-arg <init>(IIIIILandroid/graphics/Typeface;)V + static self field)
            val hasStaticSelf = cls.fields.any { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == cls.type }
            if (hasStaticSelf) {
                val styleCtor = cls.methods.firstOrNull {
                    it.name == "<init>" &&
                        it.paramTypeStrings() == listOf("I", "I", "I", "I", "I", "Landroid/graphics/Typeface;") &&
                        it.implementation != null
                }
                if (styleCtor != null) {
                    val mutCtor = mutableClassDefBy(cls.type).methods.first {
                        it.name == "<init>" && it.paramTypeStrings() == styleCtor.paramTypeStrings()
                    }
                    val superIdx = mutCtor.implementation!!.instructions.indexOfFirst { ins ->
                        ins.opcode == Opcode.INVOKE_DIRECT &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
                    }
                    if (superIdx >= 0) {
                        mutCtor.addInstructions(
                            superIdx + 1,
                            """
                                invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->overrideSubtitleForegroundColor(I)I
                                move-result p1
                                invoke-static/range { p6 .. p6 }, $RUNTIME_CLASS->overrideSubtitleTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;
                                move-result-object p6
                            """.trimIndent(),
                        )
                        captionStyleHooked++
                    }
                }
            }

            // 0c. Locate Netflix's ExoPlayer SubtitleView.setCues(List)V (calls TextUtils.isEmpty(CharSequence))
            val setCuesMethod = cls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "setCues" &&
                    m.paramTypeStrings() == listOf("Ljava/util/List;") &&
                    m.returnType == "V" &&
                    m.implementation != null &&
                    m.implementation!!.instructions.any { ins ->
                        (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == "Landroid/text/TextUtils;" && ref.name == "isEmpty"
                            } == true
                    }
            }
            if (setCuesMethod != null) {
                val insns = setCuesMethod.implementation!!.instructions.toList()
                for (idx in insns.indices) {
                    val ins = insns[idx]
                    if (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) {
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.definingClass == "Landroid/text/TextUtils;" && ref.name == "isEmpty") {
                            for (back in (idx - 1) downTo maxOf(0, idx - 4)) {
                                if (insns[back].opcode == Opcode.IGET_OBJECT) {
                                    val fld = (insns[back] as? ReferenceInstruction)?.reference as? FieldReference
                                    if (fld != null && fld.type == "Ljava/lang/CharSequence;") {
                                        resolvedCueTextField = fld.name
                                        break
                                    }
                                }
                            }
                            if (resolvedCueTextField.isNotEmpty()) break
                        }
                    }
                }
                val mutSetCues = mutableClassDefBy(cls.type).methods.first {
                    it.name == "setCues" && it.paramTypeStrings() == listOf("Ljava/util/List;") && it.returnType == "V"
                }
                mutSetCues.addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->filterNativeSubtitleCues(Landroid/view/View;Ljava/util/List;)Ljava/util/List;
                        move-result-object p1
                    """.trimIndent(),
                )
                subtitleCuesHooked++
            }

            // 1. Locate JSON-backed SubtitlePreference implementation (o.laL)
            if (subtitlePrefClassName == null) {
                val hasStringCtor = cls.methods.any { m ->
                    m.name == "<init>" &&
                        m.paramTypeStrings() == listOf("Ljava/lang/String;") &&
                        m.stringConstants().let { s ->
                            "charEdgeAttrs" in s && "backgroundOpacity" in s && "windowOpacity" in s && "charColor" in s
                        }
                }
                if (hasStringCtor && cls.type.startsWith("L") && cls.type.endsWith(";")) {
                    subtitlePrefClassName = cls.type.substring(1, cls.type.length - 1).replace('/', '.')
                }
            }

            // 2. Locate TextStyle builder class (o.kWr) via its diagnostic toString() labels
            val isTextStyleClass = cls.methods.any { m ->
                m.name == "toString" &&
                    m.parameterTypes.isEmpty() &&
                    m.stringConstants().let { s ->
                        "TextStyle [" in s && ", FontSize=" in s && ", BackgroundOpacity=" in s
                    }
            }
            if (!isTextStyleClass) return@classDefForEach

            val mutCls = mutableClassDefBy(cls.type)
            val factory = mutCls.methods.firstOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size == 1 &&
                    m.returnType == cls.type &&
                    m.implementation != null
            } ?: return@classDefForEach

            val prefInterfaceType = factory.parameterTypes[0].toString()

            // Wrap returns FIRST (reverse order) so index 0 insertion does not shift indices
            val insns = factory.implementation!!.instructions.toList()
            for (i in insns.indices.reversed()) {
                if (insns[i].opcode != Opcode.RETURN_OBJECT) continue
                val reg = (insns[i] as OneRegisterInstruction).registerA
                factory.addInstructions(
                    i,
                    """
                        invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->overrideSubtitleTextStyle(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$reg
                        check-cast v$reg, ${cls.type}
                    """.trimIndent(),
                )
            }

            // Override input SubtitlePreference at method entry (works even if original pref is null)
            factory.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->overrideSubtitlePref(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p0
                    check-cast p0, $prefInterfaceType
                """.trimIndent(),
            )
            textStyleHooked++
        }

        val prefClass = subtitlePrefClassName
            ?: throw PatchException("Netflix SubtitlePreference JSON class not found")
        if (textStyleHooked == 0) {
            throw PatchException("Netflix subtitle TextStyle factory method not found")
        }
        applyNetflixDefault("nf_subtitle_pref_class", prefClass)
        if (resolvedCueTextField.isNotEmpty()) {
            applyNetflixDefault("nf_cue_text_field", resolvedCueTextField)
        }
    }
}
