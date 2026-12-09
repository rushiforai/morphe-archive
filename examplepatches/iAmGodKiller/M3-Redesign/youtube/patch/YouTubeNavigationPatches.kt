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

private const val GLASS_BLUR_PREFERENCE_KEY = "morphe_yt_glass_blur_radius"
private const val SCROLL_TOOLBAR_PREFERENCE_KEY = "morphe_yt_scroll_toolbar_entry"
private const val LIBRARY_ICON_PREFERENCE_KEY = "morphe_yt_library_icon_entry"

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
        registerYouTubeAddonPreference(
            targetScreenKey = "morphe_navigation_screen",
            preferenceKey = SCROLL_TOOLBAR_PREFERENCE_KEY,
            title = "Scroll away home toolbar"
        )
    }

    finalize {
        injectYouTubeAddonPreferenceIntoPrefs(
            targetScreenKeys = arrayOf("morphe_navigation_screen", "morphe_nav_bar_screen"),
            preferenceKey = SCROLL_TOOLBAR_PREFERENCE_KEY,
            title = "Scroll away home toolbar"
        )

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
        registerYouTubeAddonPreference(
            targetScreenKey = "morphe_navigation_screen",
            preferenceKey = LIBRARY_ICON_PREFERENCE_KEY,
            title = "Library tab icon"
        )
    }

    finalize {
        injectYouTubeAddonPreferenceIntoPrefs(
            targetScreenKeys = arrayOf("morphe_navigation_screen", "morphe_nav_bar_screen"),
            preferenceKey = LIBRARY_ICON_PREFERENCE_KEY,
            title = "Library tab icon"
        )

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
        registerYouTubeAddonPreference(
            targetScreenKey = "morphe_navigation_bar_glass_screen",
            preferenceKey = GLASS_BLUR_PREFERENCE_KEY,
            title = "Glass navigation bar blur",
            preferenceTag = YOUTUBE_GLASS_BLUR_PREFERENCE_TAG
        )
    }

    finalize {
        injectYouTubeGlassBlurPreferenceIntoPrefs(
            preferenceKey = GLASS_BLUR_PREFERENCE_KEY,
            title = "Glass navigation bar blur"
        )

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
