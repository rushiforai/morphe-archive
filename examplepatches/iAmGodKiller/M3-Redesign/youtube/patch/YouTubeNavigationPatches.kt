package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ADD_ON_PREFERENCES_FILE_PATH = "morphe_addon_prefs.xml"

private const val GLASS_BLUR_PREFERENCE_TAG =
    "app.morphe.extension.youtube.patches.fullscreen.YouTubeGlassBlurPreference"

private const val GLASS_BLUR_PREFERENCE_KEY = "morphe_yt_glass_blur_radius"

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

    finalize {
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
    description = "Replaces the channel profile photo on the You tab in YouTube's navigation bar with a clean vector person icon (outlined when unselected, solid filled when selected) that adapts to dark and light themes.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    finalize {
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
    description = "Adds an adjustable blur strength slider inside Morphe Navigation settings to customize or disable the blur of YouTube's glass navigation bar.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        val addOnFile = resourceFile(ADD_ON_PREFERENCES_FILE_PATH)
        if (!addOnFile.exists()) {
            addOnFile.writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <morphe-add-on-preferences xmlns:android="http://schemas.android.com/apk/res/android">
                </morphe-add-on-preferences>
                """.trimIndent()
            )
        }

        resourceXml(ADD_ON_PREFERENCES_FILE_PATH).use { xml ->
            xml.root.appendChild("screen") {
                appendChild(GLASS_BLUR_PREFERENCE_TAG) {
                    setAttribute("android:key", GLASS_BLUR_PREFERENCE_KEY)
                    setAttribute("android:title", "Glass navigation bar blur")
                    setAttribute("android:selectable", "true")
                }
            }
        }
    }

    finalize {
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

        // Add the "Glass navigation bar blur" slider preference into Morphe Settings -> Navigation
        // right alongside official Morphe's glass navigation bar options.
        var injectedIntoPrefs = false
        arrayOf(
            "res/xml/morphe_prefs.xml",
            "res/xml/morphe_prefs_icons.xml",
            "res/xml/morphe_prefs_icons_bold.xml"
        ).forEach { prefPath ->
            resourceXmlOrNull(prefPath)?.use { xml ->
                val rootNode = xml.elements("PreferenceScreen").firstOrNull() ?: return@use
                injectedIntoPrefs = true
                if (rootNode.findByKey(GLASS_BLUR_PREFERENCE_KEY) != null) {
                    return@use
                }
                val targetGroup = rootNode.findParentOfKey("morphe_navigation_bar_glass_opacity")
                    ?: rootNode.findParentOfKey("morphe_navigation_bar_glass")
                    ?: rootNode

                targetGroup.appendChild(GLASS_BLUR_PREFERENCE_TAG) {
                    setAttribute("android:key", GLASS_BLUR_PREFERENCE_KEY)
                    setAttribute("android:title", "Glass navigation bar blur")
                    setAttribute("android:selectable", "true")
                }
            }
        }

        val addOnFile = resourceFile(ADD_ON_PREFERENCES_FILE_PATH)
        if (injectedIntoPrefs && addOnFile.exists()) {
            addOnFile.delete()
        }
    }
}
