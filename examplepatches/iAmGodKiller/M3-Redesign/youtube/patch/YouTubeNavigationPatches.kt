package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SCROLL_TOOLBAR_SCREEN_KEY = "morphe_yt_scroll_toolbar_screen"
private const val LIBRARY_ICON_SCREEN_KEY = "morphe_yt_library_icon_screen"
private const val NAV_ICON_SHADOW_SCREEN_KEY = "morphe_yt_nav_icon_shadow_screen"

private object YtFrostedGlassClassFingerprint : Fingerprint(
    filters = listOf(
        string("frostedGlassRenderNode")
    )
)

private object YtFrostedGlassCreateBlurFingerprint : Fingerprint(
    classFingerprint = YtFrostedGlassClassFingerprint,
    filters = listOf(
        methodCall(
            smali = "Landroid/graphics/RenderEffect;->createBlurEffect(FFLandroid/graphics/Shader\$TileMode;)Landroid/graphics/RenderEffect;"
        )
    )
)

private object YtFrostedGlassDrawFingerprint : Fingerprint(
    classFingerprint = YtFrostedGlassClassFingerprint,
    name = "draw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;")
)

@Suppress("unused")
val scrollAwayHomeToolbarPatch = patch(
    name = "Scroll away home toolbar",
    description = "Makes YouTube's top toolbar act like the top of the page everywhere across the app (Home, Subscriptions, Library, Channels, and more) so it scrolls away cleanly with the feed instead of staying persistent or popping back mid-page.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_scroll_toolbar_mode_entries",
            entries = listOf(
                "Scroll away cleanly (returns at top of page)",
                "Reappear immediately when scrolling up",
                "Reappear on scroll up and snap cleanly"
            ),
            valuesName = "morphe_yt_scroll_toolbar_mode_values",
            values = listOf("SCROLL_ONLY", "ENTER_ALWAYS", "ENTER_ALWAYS_SNAP")
        )
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_navigation_screen",
            screenKey = SCROLL_TOOLBAR_SCREEN_KEY,
            title = "Scroll away home toolbar",
            summary = "Let YouTube's top toolbar scroll away smoothly with feeds"
        ) {
            appendCategory(
                key = "morphe_yt_scroll_toolbar_main_cat",
                title = "Toolbar scroll behavior"
            ) {
                appendSwitch(
                    key = "morphe_yt_scroll_toolbar_enabled",
                    title = "Enable scroll away toolbar",
                    summary = "Scroll YouTube's top toolbar off-screen smoothly with the feed"
                )
                appendList(
                    key = "morphe_yt_scroll_toolbar_mode",
                    title = "Reappear behavior",
                    entriesArray = "morphe_yt_scroll_toolbar_mode_entries",
                    entryValuesArray = "morphe_yt_scroll_toolbar_mode_values"
                )
                appendSwitch(
                    key = "morphe_yt_scroll_chip_bar",
                    title = "Scroll filter chip bar too",
                    summary = "Scroll the category chip bar (All, Music, Gaming...) together with the toolbar"
                )
                appendSwitch(
                    key = "morphe_yt_scroll_subpages",
                    title = "Apply on Subscriptions, Library & Channels",
                    summary = "Use the same scroll-away behavior across all browse pages, not just Home"
                )
                appendSwitch(
                    key = "morphe_yt_scroll_pause_in_search",
                    title = "Keep toolbar pinned in Search",
                    summary = "Never scroll the Search bar away while typing or viewing Search suggestions"
                )
            }
            appendCategory(
                key = "morphe_yt_scroll_toolbar_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_scroll_toolbar_reset",
                    title = "Reset scroll toolbar settings",
                    summary = "Restore scroll away toolbar defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->onHomeScrollToolbarEnabled(Landroid/app/Activity;)V"
            )
        }

        hookPivotBarTabSelectedIfNeeded()
    }
}

@Suppress("unused")
val swapProfileWithLibraryPatch = patch(
    name = "Swap profile photo with Library icon",
    description = "Replaces the channel profile photo on the You tab in YouTube's navigation bar with a clean vector icon (outlined when unselected, solid filled when selected) that adapts to dark and light themes.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_library_icon_style_entries",
            entries = listOf("Person silhouette", "Video Library stack", "Library folder"),
            valuesName = "morphe_yt_library_icon_style_values",
            values = listOf("PERSON", "LIBRARY", "FOLDER")
        )
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_navigation_screen",
            afterKey = "morphe_you_button_account_switcher",
            screenKey = LIBRARY_ICON_SCREEN_KEY,
            title = "Library tab icon",
            summary = "Replace the You tab profile photo with a clean adaptive vector icon"
        ) {
            appendCategory(
                key = "morphe_yt_library_icon_main_cat",
                title = "You / Library tab icon"
            ) {
                appendSwitch(
                    key = "morphe_yt_library_icon_enabled",
                    title = "Swap profile photo with vector icon",
                    summary = "Replace the circular profile photo on the You tab with an outlined/filled vector icon"
                )
                appendList(
                    key = "morphe_yt_library_icon_style",
                    title = "Icon style",
                    entriesArray = "morphe_yt_library_icon_style_entries",
                    entryValuesArray = "morphe_yt_library_icon_style_values"
                )
                appendSwitch(
                    key = "morphe_yt_library_icon_match_size",
                    title = "Match sibling tab icon size",
                    summary = "Automatically scale the icon to match Home, Shorts, and Subscriptions tabs"
                )
                appendSwitch(
                    key = "morphe_yt_library_icon_hide_ring",
                    title = "Hide profile avatar border ring",
                    summary = "Remove YouTube's circular avatar ring around the replaced icon"
                )
            }
            appendCategory(
                key = "morphe_yt_library_icon_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_library_icon_reset",
                    title = "Reset Library icon settings",
                    summary = "Restore Library tab icon defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->onSwapProfileWithLibraryEnabled(Landroid/app/Activity;)V"
            )
        }

        hookPivotBarEnumTrackingIfNeeded()
        hookPivotBarTabSelectedIfNeeded()
    }
}

@Suppress("unused")
val glassNavBarBlurPatch = patch(
    name = "Glass navigation bar blur",
    description = "Adds an adjustable blur strength slider and clean-edge toggle inside Morphe's Glass navigation bar settings to customize or disable the blur of YouTube's glass navigation bar.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonPreferences(
            targetScreenKey = "morphe_navigation_screen",
            afterKey = "morphe_navigation_bar_glass_height",
            dedupeKey = "morphe_yt_glass_blur_enabled"
        ) {
            appendSwitch(
                key = "morphe_yt_glass_blur_enabled",
                title = "Customize glass blur & edge",
                summary = "Override the frosted blur strength and capsule shadow on the glass navigation bar"
            )
            appendChild(YOUTUBE_GLASS_BLUR_PREF_TAG) {
                setAttribute("android:key", "morphe_yt_glass_blur_dp")
                setAttribute("android:title", "Glass blur strength")
            }
            appendSwitch(
                key = "morphe_yt_glass_hide_shadow",
                title = "Hide capsule shadow & hair-like edge",
                summary = "Remove the stacked dark shadow border around the glass navigation bar"
            )
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->onGlassBlurEnabled(Landroid/app/Activity;)V"
            )
        }

        // Hook RenderEffect.createBlurEffect(...) inside YouTube's frostedGlassRenderNode class
        // and hook draw(Canvas) for instant live updates after adjusting the slider in Settings.
        YtFrostedGlassClassFingerprint.clearMatch()
        if (YtFrostedGlassClassFingerprint.matchOrNull() != null) {
            YtFrostedGlassCreateBlurFingerprint.clearMatch()
            runCatching { YtFrostedGlassCreateBlurFingerprint.matchAll() }
                .getOrNull()
                ?.forEach { blurMatch ->
                    val method = blurMatch.method
                    val instrs = method.implementation?.instructions?.toList() ?: return@forEach
                    for (i in instrs.indices.reversed()) {
                        val insn = instrs[i]
                        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                            continue
                        }
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
                        if (ref.definingClass == "Landroid/graphics/RenderEffect;"
                            && ref.name == "createBlurEffect"
                            && ref.parameterTypes.size == 3
                            && ref.parameterTypes[0].toString() == "F"
                            && ref.parameterTypes[1].toString() == "F"
                            && ref.parameterTypes[2].toString() == "Landroid/graphics/Shader\$TileMode;"
                        ) {
                            if (insn.opcode == Opcode.INVOKE_STATIC) {
                                val five = insn as FiveRegisterInstruction
                                method.replaceInstruction(
                                    i,
                                    "invoke-static { v${five.registerC}, v${five.registerD}, v${five.registerE} }, " +
                                        "$EXTENSION_CLASS->createGlassBlurEffect(FFLandroid/graphics/Shader\$TileMode;)Landroid/graphics/RenderEffect;"
                                )
                            } else {
                                val range = insn as RegisterRangeInstruction
                                val start = range.startRegister
                                val end = start + range.registerCount - 1
                                method.replaceInstruction(
                                    i,
                                    "invoke-static/range { v$start .. v$end }, " +
                                        "$EXTENSION_CLASS->createGlassBlurEffect(FFLandroid/graphics/Shader\$TileMode;)Landroid/graphics/RenderEffect;"
                                )
                            }
                        }
                    }
                }

            YtFrostedGlassDrawFingerprint.clearMatch()
            YtFrostedGlassDrawFingerprint.matchOrNull()?.let { drawMatch ->
                drawMatch.method.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, " +
                        "$EXTENSION_CLASS->onFrostedGlassDraw(Ljava/lang/Object;)V"
                )
            }
        }
    }
}

@Suppress("unused")
val navBarIconOutlineShadowPatch = patch(
    name = "Navigation bar icon outline shadow",
    description = "Adds a customizable outline shadow or soft drop shadow around all icons in YouTube's navigation bar (and optionally tab labels) for sharper contrast over glass and video thumbnails.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_nav_icon_shadow_style_entries",
            entries = listOf(
                "Crisp outline glow (Recommended)",
                "Strong contrast outline",
                "Soft drop shadow"
            ),
            valuesName = "morphe_yt_nav_icon_shadow_style_values",
            values = listOf("OUTLINE_GLOW", "STRONG_OUTLINE", "SOFT_DROP")
        )
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_nav_icon_shadow_color_entries",
            entries = listOf(
                "Auto (adapts to theme)",
                "Black",
                "White"
            ),
            valuesName = "morphe_yt_nav_icon_shadow_color_values",
            values = listOf("AUTO", "BLACK", "WHITE")
        )
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_navigation_screen",
            screenKey = NAV_ICON_SHADOW_SCREEN_KEY,
            title = "Navigation bar icon shadow",
            summary = "Add a crisp outline or drop shadow to all navigation bar icons"
        ) {
            appendCategory(
                key = "morphe_yt_nav_icon_shadow_main_cat",
                title = "Icon outline shadow"
            ) {
                appendSwitch(
                    key = "morphe_yt_nav_icon_shadow_enabled",
                    title = "Add outline shadow to navigation icons",
                    summary = "Draw a crisp outline shadow behind every icon in YouTube's navigation bar"
                )
                appendList(
                    key = "morphe_yt_nav_icon_shadow_style",
                    title = "Shadow style",
                    entriesArray = "morphe_yt_nav_icon_shadow_style_entries",
                    entryValuesArray = "morphe_yt_nav_icon_shadow_style_values"
                )
                appendList(
                    key = "morphe_yt_nav_icon_shadow_color",
                    title = "Shadow color",
                    entriesArray = "morphe_yt_nav_icon_shadow_color_entries",
                    entryValuesArray = "morphe_yt_nav_icon_shadow_color_values"
                )
                appendSeekBar(
                    key = "morphe_yt_nav_icon_shadow_radius_dp",
                    title = "Shadow radius",
                    summary = "Outline shadow spread thickness (1 to 8 dp)"
                )
                appendSeekBar(
                    key = "morphe_yt_nav_icon_shadow_opacity",
                    title = "Shadow opacity",
                    summary = "Strength of the outline shadow (20% to 100%)"
                )
                appendSwitch(
                    key = "morphe_yt_nav_icon_shadow_labels",
                    title = "Apply to tab labels too",
                    summary = "Also add a matching shadow behind navigation bar tab text labels"
                )
            }
            appendCategory(
                key = "morphe_yt_nav_icon_shadow_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_nav_icon_shadow_reset",
                    title = "Reset icon shadow settings",
                    summary = "Restore navigation bar icon shadow defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$EXTENSION_CLASS->onNavIconShadowEnabled(Landroid/app/Activity;)V"
            )
        }

        hookPivotBarEnumTrackingIfNeeded()
        hookPivotBarTabSelectedIfNeeded()
    }
}

