// patches/src/main/kotlin/app/zaxor/patches/discord/system/DiscordWaveOAppearanceNativePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 22 Wave O Native Appearance, UI & Diagnostics Patches
// Zero hardcoded R8 class names, 100% non-root, zero paid-Nitro bypasses, zero Account-Risk ToS exploits.

package app.zaxor.patches.discord.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_PRIVACY
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_SYSTEM
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_PREFIX
import app.zaxor.patches.discord.shared.DiscordConstants.NATIVE_WAVE_O_CLASS
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.discordLocalRegisterCount
import app.zaxor.patches.discord.shared.discordMethodRef
import app.zaxor.patches.discord.shared.discordStringRef
import app.zaxor.patches.discord.shared.ensureNativeColorRemapHooked
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// 1. System & custom font override (Structural zero-R8-name ReactFontManager hook)
@Suppress("unused")
val discordCustomFontOverridePatch = patch(
    name = "System & custom font override",
    description = "Replaces Discord's bundled gg sans family with your system font or a validated .ttf/.otf file via structural ReactFontManager discovery (preserves weights, italics, and monospace code blocks).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_FONT_OVERRIDE, jsDefaultOn = false)
        data class FontTarget(
            val clsType: String,
            val methodName: String,
            val styleType: String,
            val weightField: String,
            val italicField: String,
        )
        val hits = mutableListOf<FontTarget>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Landroid/") || cls.type.startsWith("Landroidx/")) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.returnType != "Landroid/graphics/Typeface;") continue
                if (m.parameterTypes.size != 3) continue
                val p0 = m.parameterTypes[0].toString()
                val p1 = m.parameterTypes[1].toString()
                val p2 = m.parameterTypes[2].toString()
                if (p0 != "Ljava/lang/String;" || p2 != "Landroid/content/res/AssetManager;") continue
                if (!p1.startsWith("L") || p1.startsWith("Ljava/") || p1.startsWith("Landroid/")) continue
                val styleCls = classDefByOrNull(p1) ?: continue
                val intField = styleCls.instanceFields.filter { it.type == "I" }.singleOrNull() ?: continue
                val boolField = styleCls.instanceFields.filter { it.type == "Z" }.singleOrNull() ?: continue
                hits.add(FontTarget(cls.type, m.name, p1, intField.name, boolField.name))
            }
        }
        var patched = 0
        for (t in hits) {
            val mutM = mutableClassDefBy(t.clsType).methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == t.methodName &&
                    m.returnType == "Landroid/graphics/Typeface;" &&
                    m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", t.styleType, "Landroid/content/res/AssetManager;") &&
                    m.implementation != null
            } ?: continue
            if (mutM.discordLocalRegisterCount() < 2) continue
            val origFirst = mutM.getInstruction(0)
            mutM.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $NATIVE_WAVE_O_CLASS->isCustomFontActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_custom_font_orig
                    move-object/from16 v0, p2
                    if-eqz v0, :zaxor_custom_font_orig
                    iget v1, v0, ${t.styleType}->${t.weightField}:I
                    iget-boolean v0, v0, ${t.styleType}->${t.italicField}:Z
                    if-eqz v0, :zaxor_custom_font_call
                    or-int/lit16 v1, v1, 0x4000
                    :zaxor_custom_font_call
                    move-object/from16 v0, p1
                    invoke-static {v0, v1}, $NATIVE_WAVE_O_CLASS->resolveCustomTypeface(Ljava/lang/String;I)Landroid/graphics/Typeface;
                    move-result-object v0
                    if-eqz v0, :zaxor_custom_font_orig
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zaxor_custom_font_orig", origFirst),
            )
            patched++
        }
        if (patched == 0) {
            throw PatchException("Discord: Structural ReactFontManager.getTypeface(String, TypefaceStyle, AssetManager) not found.")
        }
    }
}

// 2. System & custom emoji pack (Structural zero-R8-name "asset:///emoji-" hook)
@Suppress("unused")
val discordSystemEmojiOverridePatch = patch(
    name = "System & custom emoji pack",
    description = "Renders Unicode emojis using your phone's emoji font or an imported OpenType color-emoji font (CBDT/COLR/sbix/SVG) via structural asset:///emoji- discovery while keeping custom server emojis untouched.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.SYSTEM_EMOJI_OVERRIDE, jsDefaultOn = false)
        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Ljava/lang/String;") continue
                if (m.parameterTypes.size != 1 || m.parameterTypes[0].toString() != "Ljava/lang/String;") continue
                val insns = m.implementation?.instructions ?: continue
                if (insns.any { it.discordStringRef()?.startsWith("asset:///emoji-") == true }) {
                    targets.add(cls.type to m.name)
                }
            }
        }
        var patched = 0
        for ((clsType, methodName) in targets) {
            val mutM = mutableClassDefBy(clsType).methods.firstOrNull { m ->
                m.name == methodName &&
                    m.returnType == "Ljava/lang/String;" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    m.implementation != null
            } ?: continue
            if (mutM.discordLocalRegisterCount() < 1) continue
            val argReg = if (AccessFlags.STATIC.isSet(mutM.accessFlags)) "p0" else "p1"
            val origFirst = mutM.getInstruction(0)
            mutM.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $NATIVE_WAVE_O_CLASS->isSystemEmojiActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_sys_emoji_orig
                    invoke-static/range { $argReg .. $argReg }, $NATIVE_WAVE_O_CLASS->resolveSystemEmojiUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :zaxor_sys_emoji_orig
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zaxor_sys_emoji_orig", origFirst),
            )
            patched++
        }
        if (patched == 0) {
            throw PatchException("Discord: Structural Surrogates asset:///emoji- lookup method not found.")
        }
    }
}

// 3. Material You dynamic colors (Android 12+ wallpaper palettes + structural native color remap)
@Suppress("unused")
val discordMaterialYouColorsPatch = patch(
    name = "Material You dynamic colors",
    description = "Resolves Android 12+ Material You wallpaper palettes natively and remaps both React Native semantic tokens and native chat surfaces.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.MATERIAL_YOU_COLORS, jsDefaultOn = false)
        if (ensureNativeColorRemapHooked() == 0) {
            throw PatchException("Discord: Structural ColorUtilsKt.applySaturationFactor(I)I not found.")
        }
    }
}

// 4. Custom JSON themes engine (Revenge/Vendetta JSON themes + Pitch-Black AMOLED RN preset + native color sync)
@Suppress("unused")
val discordCustomJsonThemesPatch = patch(
    name = "Custom JSON themes engine",
    description = "Loads Revenge/Vendetta-compatible JSON color themes with built-in Pitch-Black AMOLED React Native tokens and live native surface color sync.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_JSON_THEMES, jsDefaultOn = false)
        if (ensureNativeColorRemapHooked() == 0) {
            throw PatchException("Discord: Structural ColorUtilsKt.applySaturationFactor(I)I not found.")
        }
    }
}

// 5. Message highlight gutter styling (Structural HighlightedMessageDrawer hook + JS gutter config)
@Suppress("unused")
val discordMessageHighlightGutterPatch = patch(
    name = "Message highlight gutter styling",
    description = "Customizes left highlight bar thickness (1x-8x) and accent colors on replies, mentions, and local keyword alerts via structural HighlightedMessageDrawer discovery.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.MESSAGE_HIGHLIGHT_GUTTER, jsDefaultOn = false)
        data class GutterTarget(
            val clsType: String,
            val methodName: String,
            val colorField: String,
            val colorType: String,
            val widthField: String,
        )
        val found = mutableListOf<GutterTarget>()
        classDefForEach { cls ->
            if (!cls.type.startsWith("Lcom/discord/")) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.returnType != "V") continue
                if (m.parameterTypes.map { it.toString() } != listOf("Landroid/graphics/Canvas;", "Landroid/view/View;")) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                val drawsRect = insns.any { ins ->
                    val r = ins.discordMethodRef()
                    r != null && r.definingClass == "Landroid/graphics/Canvas;" &&
                        (r.name == "drawRect" || r.name == "drawRoundRect")
                }
                if (!drawsRect) continue

                var colorField: Pair<String, String>? = null
                var widthField: String? = null
                for (i in insns.indices) {
                    val ins = insns[i]
                    if (ins.opcode == Opcode.IGET_OBJECT) {
                        val fr = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (fr.definingClass != cls.type) continue
                        if (fr.type == "Ljava/lang/Integer;") {
                            colorField = fr.name to fr.type
                        } else if (fr.type == "Ljava/lang/Object;") {
                            val castsToInt = (i + 1 until minOf(i + 6, insns.size)).any { j ->
                                val nxt = insns[j]
                                nxt.opcode == Opcode.CHECK_CAST &&
                                    ((nxt as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/lang/Integer;"
                            }
                            if (castsToInt && colorField == null) {
                                colorField = fr.name to fr.type
                            }
                        }
                    } else if (ins.opcode == Opcode.IGET) {
                        val fr = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (fr.definingClass == cls.type && fr.type == "I" && widthField == null) {
                            widthField = fr.name
                        }
                    }
                }
                // Refine widthField from constructor getDimensionPixelSize if present.
                val ctor = cls.methods.firstOrNull { it.name == "<init>" && it.implementation != null }
                if (ctor != null) {
                    val ctorInsns = ctor.implementation!!.instructions.toList()
                    for (ci in ctorInsns.indices) {
                        val ref = ctorInsns[ci].discordMethodRef()
                        if (ref != null && ref.name == "getDimensionPixelSize") {
                            for (cj in ci + 1 until minOf(ci + 6, ctorInsns.size)) {
                                if (ctorInsns[cj].opcode == Opcode.IPUT) {
                                    val fr = (ctorInsns[cj] as? ReferenceInstruction)?.reference as? FieldReference
                                    if (fr != null && fr.definingClass == cls.type && fr.type == "I") {
                                        widthField = fr.name
                                        break
                                    }
                                }
                            }
                        }
                    }
                }
                if (colorField != null && widthField != null) {
                    found.add(GutterTarget(cls.type, m.name, colorField.first, colorField.second, widthField))
                }
            }
        }
        val sorted = found.sortedByDescending { t ->
            val l = t.clsType.lowercase()
            (if (l.contains("highlight") || l.contains("gutter")) 4 else 0) +
                (if (l.contains("chat") || l.contains("message")) 2 else 0) +
                (if (l.contains("background") || l.contains("decor")) 1 else 0)
        }
        for (t in sorted) {
            val mutM = mutableClassDefBy(t.clsType).methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == t.methodName &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;", "Landroid/view/View;") &&
                    m.implementation != null
            } ?: continue
            if (mutM.discordLocalRegisterCount() < 4) continue
            mutM.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    iget-object v1, v0, ${t.clsType}->${t.colorField}:${t.colorType}
                    invoke-static {v1}, $NATIVE_WAVE_O_CLASS->decodeHighlightMultiplier(Ljava/lang/Object;)I
                    move-result v2
                    iget v3, v0, ${t.clsType}->${t.widthField}:I
                    if-eqz v2, :zaxor_gutter_restore
                    invoke-static {v1}, $NATIVE_WAVE_O_CLASS->stripHighlightAlphaCode(Ljava/lang/Object;)Ljava/lang/Integer;
                    move-result-object v1
                    iput-object v1, v0, ${t.clsType}->${t.colorField}:${t.colorType}
                    :zaxor_gutter_restore
                    move-object/from16 v1, p2
                    invoke-static {v0, v1, v3, v2}, $NATIVE_WAVE_O_CLASS->resolveHighlightGutterWidth(Ljava/lang/Object;Landroid/view/View;II)I
                    move-result v1
                    iput v1, v0, ${t.clsType}->${t.widthField}:I
                """.trimIndent(),
            )
            break
        }
    }
}

// 6. Clean chat input buttons
@Suppress("unused")
val discordCleanComposerButtonsPatch = patch(
    name = "Clean chat input buttons",
    description = "Independently hides App Launcher, Gift Nitro, or Voice Note buttons in the composer while keeping Send and Threads intact (frozen-props safe).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLEAN_COMPOSER_BUTTONS, jsDefaultOn = true) }
}

// 7. Remove anything UI editor
@Suppress("unused")
val discordRemoveAnythingEditorPatch = patch(
    name = "Remove anything UI editor",
    description = "Interactive removal mode for hiding unused UI slots (Shop/Nitro/Quests/Orbs, composer extras, DM call buttons, quick reactions) with 1-tap restore.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.REMOVE_ANYTHING_EDITOR, jsDefaultOn = false) }
}

// 8. Full-screen chat in landscape
@Suppress("unused")
val discordLandscapeFullscreenChatPatch = patch(
    name = "Full-screen chat in landscape",
    description = "Expands chat full-screen when rotating phones into landscape while preserving split-view on tablets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LANDSCAPE_FULLSCREEN_CHAT, jsDefaultOn = true) }
}

// 9. Custom chat wallpapers
@Suppress("unused")
val discordCustomChatWallpapersPatch = patch(
    name = "Custom chat wallpapers",
    description = "Applies local device image wallpapers globally or per server/channel with blur, dim alpha, tint, and transparent CHAT_BACKGROUND token.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_CHAT_WALLPAPERS, jsDefaultOn = false) }
}

// 10. Community icon packs engine
@Suppress("unused")
val discordCustomIconPacksPatch = patch(
    name = "Community icon packs engine",
    description = "Substitutes Discord UI icons from local/Themes+ JSON icon packs while preserving static component metadata via copyStatics.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_ICON_PACKS, jsDefaultOn = false) }
}

// 11. Clean username flair & clan tags
@Suppress("unused")
val discordCleanUsernameFlairPatch = patch(
    name = "Clean username flair & clan tags",
    description = "Independently strips [TAG] clan badges and decorative gradient/font username styles in chat and profiles.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLEAN_USERNAME_FLAIR, jsDefaultOn = false) }
}

// 12. Show me your name format
@Suppress("unused")
val discordShowMeYourNamePatch = patch(
    name = "Show me your name format",
    description = "Displays @username next to display names and server nicknames in chat rows using prototype-preserving author clones.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SHOW_ME_YOUR_NAME, jsDefaultOn = false) }
}

// 13. Server & chat header clock
@Suppress("unused")
val discordHeaderServerClockPatch = patch(
    name = "Server & chat header clock",
    description = "Displays a subtle live 12h/24h local or chosen-zone clock next to channel titles inside the chat header.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HEADER_SERVER_CLOCK, jsDefaultOn = false) }
}

// 14. Better You bar shortcuts
@Suppress("unused")
val discordBetterYouBarPatch = patch(
    name = "Better You bar shortcuts",
    description = "Appends quick-access shortcuts (X0R Hub, Bookmarks, Friends) directly inside Discord's native You bar row.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.BETTER_YOU_BAR, jsDefaultOn = false) }
}

// 15. Better friend list online counter
@Suppress("unused")
val discordBetterFriendListCounterPatch = patch(
    name = "Better friend list online counter",
    description = "Computes live online friend counts locally from RelationshipStore and PresenceStore and renders a counter badge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.BETTER_FRIEND_LIST_COUNTER, jsDefaultOn = true) }
}

// 16. Banners in Do Not Disturb
@Suppress("unused")
val discordBannersInDndPatch = patch(
    name = "Banners in Do Not Disturb",
    description = "Shows silent top in-app message banners while in Do Not Disturb mode without playing notification sounds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.BANNERS_IN_DND, jsDefaultOn = false) }
}

// 17. Scheduled quiet hours
@Suppress("unused")
val discordScheduledQuietHoursPatch = patch(
    name = "Scheduled quiet hours",
    description = "Silences in-app notification sounds and banners during a daily local time window without modifying your online presence.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SCHEDULED_QUIET_HOURS, jsDefaultOn = false) }
}

// 18. Custom idle timeout
@Suppress("unused")
val discordCustomIdleTimeoutPatch = patch(
    name = "Custom idle timeout",
    description = "Overrides Discord's default 10-minute IDLE_DURATION dynamically (1-720 minutes or never idle) without restarting.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_IDLE_TIMEOUT, jsDefaultOn = false) }
}

// 19. Custom status presets
@Suppress("unused")
val discordCustomStatusPresetsPatch = patch(
    name = "Custom status presets",
    description = "Stores up to 20 reusable custom status presets (emoji, text, expiry, Online/Idle/DND) and applies them in 1 tap.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_STATUS_PRESETS, jsDefaultOn = false) }
}

// 20. Performance & speed booster
@Suppress("unused")
val discordPerformanceSpeedBoosterPatch = patch(
    name = "Performance & speed booster",
    description = "Neutralizes scroll-time ImpressionStore trackers, suppresses SurveyStore nags, calms idle animated media, and trims image cache via native bridge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PERFORMANCE_SPEED_BOOSTER, jsDefaultOn = true) }
}

// 21. Startup, heap & upload-stall profiler
@Suppress("unused")
val discordStartupMemoryUploadProfilerPatch = patch(
    name = "Startup, heap & upload-stall profiler",
    description = "Captures AppStartPerformance timings, live Java/Native/PSS memory stats, Android 11+ ApplicationExitInfo reports, and a 60s stalled-upload watchdog.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.STARTUP_MEMORY_UPLOAD_PROFILER, jsDefaultOn = true) }
}

// 22. Quick privacy control panel
@Suppress("unused")
val discordQuickPrivacyPanelPatch = patch(
    name = "Quick privacy control panel",
    description = "One-tap controls for Online/Idle/DND/Invisible presence status and Activity Sharing visibility.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUICK_PRIVACY_PANEL, jsDefaultOn = false) }
}
