package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TRANSPARENT_STATUS_BAR_CLASS =
    "Lapp/morphe/extension/music/patches/miniplayer/TransparentStatusBarFilter;"

private const val MUSIC_ACTIVITY_CLASS =
    "Lcom/google/android/apps/youtube/music/activities/MusicActivity;"

private const val ON_APPLY_WINDOW_INSETS_LISTENER_TYPE =
    "Landroid/view/View\$OnApplyWindowInsetsListener;"

private object MusicActivityOnCreateFingerprint : Fingerprint(
    definingClass = MUSIC_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

private object WindowSetStatusBarColorFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setStatusBarColor(I)V")
    )
)

private object WindowSetDecorFitsSystemWindowsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setDecorFitsSystemWindows(Z)V")
    )
)

private object WindowSetStatusBarContrastEnforcedFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setStatusBarContrastEnforced(Z)V")
    )
)

private object ViewSetOnApplyWindowInsetsListenerFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "setOnApplyWindowInsetsListener",
            returnType = "V",
            parameters = listOf(ON_APPLY_WINDOW_INSETS_LISTENER_TYPE)
        )
    )
)

private fun isKnownFrameworkViewClass(type: String): Boolean =
    type == "Landroid/view/View;" ||
        type == "Landroid/view/ViewGroup;" ||
        type == "Landroid/view/SurfaceView;" ||
        type == "Landroid/view/TextureView;" ||
        type.startsWith("Landroid/widget/") ||
        type.startsWith("Landroid/webkit/")

private fun isViewSubclass(definingClass: String, cache: HashMap<String, Boolean>): Boolean {
    cache[definingClass]?.let { return it }
    var current: String? = definingClass
    var hops = 0
    var result = false
    while (current != null && hops < 16) {
        cache[current]?.let {
            result = it
            break
        }
        if (isKnownFrameworkViewClass(current)) {
            result = true
            break
        }
        if (current == "Ljava/lang/Object;" || isFrameworkType(current)) {
            result = false
            break
        }
        val classDef = runCatching { classDefBy(current) }.getOrNull() ?: break
        current = classDef.superclass
        hops++
    }
    cache[definingClass] = result
    return result
}

private fun redirectVirtualOneArgCall(
    fingerprint: Fingerprint,
    targetDefiningClass: String?,
    targetMethodName: String,
    targetParamType: String,
    replacementReceiverType: String,
    replacementMethodName: String,
    requireViewSubclass: Boolean = false,
    optional: Boolean = false
) {
    fingerprint.clearMatch()
    val matches = try {
        fingerprint.matchAll()
    } catch (ex: PatchException) {
        if (optional) return
        throw ex
    }
    val visited = HashSet<String>(matches.size * 2)
    val viewSubclassCache = HashMap<String, Boolean>(64)

    for (match in matches) {
        if (match.originalClassDef.type.startsWith("Lapp/morphe/")) continue
        val method = match.method
        val key = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
        if (!visited.add(key)) continue

        val instrs = method.implementation?.instructions?.toList() ?: continue
        for (i in instrs.indices.reversed()) {
            val insn = instrs[i]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                continue
            }
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
            if (targetDefiningClass != null && ref.definingClass != targetDefiningClass) continue
            if (requireViewSubclass && !isViewSubclass(ref.definingClass, viewSubclassCache)) continue
            if (ref.name != targetMethodName || ref.returnType != "V") continue
            if (ref.parameterTypes.size != 1 || ref.parameterTypes[0].toString() != targetParamType) continue

            val replacementSig =
                "$TRANSPARENT_STATUS_BAR_CLASS->$replacementMethodName($replacementReceiverType$targetParamType)V"

            when {
                insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 2 -> {
                    method.replaceInstruction(
                        i,
                        "invoke-static { v${insn.registerC}, v${insn.registerD} }, $replacementSig"
                    )
                }

                insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 2 -> {
                    val start = insn.startRegister
                    method.replaceInstruction(
                        i,
                        "invoke-static/range { v$start .. v${start + 1} }, $replacementSig"
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val transparentStatusBarPatch = patch(
    name = "Transparent status bar",
    description = "Makes the status bar completely transparent with true edge-to-edge scrolling across YouTube Music (Home, Samples, Explore, Library, Playlists, Albums, Artists, Search, and Now Playing) while keeping the status bar clock and icons visible.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC_ANY)
    extendWith("extensions/m3navigation.mpe")

    execute {
        registerMusicAddonScreen(
            targetScreenKey = "morphe_appearance_screen",
            screenKey = "morphe_music_transparent_status_bar_screen",
            title = "Transparent status bar",
            summary = "Edge-to-edge transparent status bar across browse, detail, and search screens"
        ) {
            appendMusicCategory("morphe_music_tsb_cat_general", "General") {
                appendMusicSwitch(
                    key = "morphe_music_transparent_status_bar_enabled",
                    title = "Enable transparent status bar",
                    summary = "Draw content edge-to-edge behind a completely transparent status bar"
                )
            }

            appendMusicCategory("morphe_music_tsb_cat_behavior", "Behavior & Layout") {
                appendMusicSwitch(
                    key = "morphe_music_tsb_transparent_top_bar",
                    title = "Transparent top bar",
                    summary = "Remove solid background fills behind the main top app bar"
                )
                appendMusicSwitch(
                    key = "morphe_music_tsb_detail_page_bleed",
                    title = "Detail page header bleed",
                    summary = "Allow playlist, album, and artist artwork headers to bleed under the status bar"
                )
                appendMusicSwitch(
                    key = "morphe_music_tsb_suppress_scrims",
                    title = "Suppress top scrims",
                    summary = "Hide dark gradient scrims drawn at the top of scrolling pages"
                )
                appendMusicSwitch(
                    key = "morphe_music_tsb_search_safe_padding",
                    title = "Search safe top padding",
                    summary = "Keep the search header cleanly aligned below the status bar without doubled gaps"
                )
                appendMusicSwitch(
                    key = "morphe_music_tsb_protect_now_playing",
                    title = "Protect Now Playing insets",
                    summary = "Keep native top spacing intact on the expanded Now Playing screen"
                )
                appendMusicSeekBar(
                    key = "morphe_music_tsb_extra_top_padding_dp",
                    title = "Extra top padding",
                    summary = "Additional breathing room added below the status bar"
                )
            }

            appendMusicCategory("morphe_music_tsb_cat_reset", "Reset") {
                appendMusicResetPreference(
                    key = "morphe_music_tsb_reset",
                    title = "Reset transparent status bar settings",
                    summary = "Restore all Transparent status bar options to their default values"
                )
            }
        }
    }

    finalize {
        hookMusicPreferenceFragmentIfNeeded()

        // 1. Hook MusicActivity.onCreate (only registers ActivityLifecycleCallbacks & tracks the
        //    Activity without touching Window/DecorView synchronously before super.onCreate).
        MusicActivityOnCreateFingerprint.clearMatch()
        MusicActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, " +
                "$TRANSPARENT_STATUS_BAR_CLASS->onMusicActivityCreated(Landroid/app/Activity;)V"
        )

        // 2. Keep MusicPlayerAttachFingerprint as a guaranteed fallback and view-tree-ready hook.
        hookMusicPlayerAttach(TRANSPARENT_STATUS_BAR_CLASS, "onAttach")

        // 3. Intercept Window status-bar / edge-to-edge mutations directly at call sites so MusicActivity
        //    can never revert statusBarColor, statusBarContrastEnforced, or decorFitsSystemWindows.
        redirectVirtualOneArgCall(
            fingerprint = WindowSetStatusBarColorFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarColor",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarColor"
        )

        redirectVirtualOneArgCall(
            fingerprint = WindowSetDecorFitsSystemWindowsFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setDecorFitsSystemWindows",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setDecorFitsSystemWindows",
            optional = true
        )

        redirectVirtualOneArgCall(
            fingerprint = WindowSetStatusBarContrastEnforcedFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarContrastEnforced",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarContrastEnforced",
            optional = true
        )

        // 4. Intercept View.setOnApplyWindowInsetsListener (covers both framework and AndroidX ViewCompat)
        //    so browse containers & Search/Toolbar insets are normalized synchronously BEFORE measure/layout.
        redirectVirtualOneArgCall(
            fingerprint = ViewSetOnApplyWindowInsetsListenerFingerprint,
            targetDefiningClass = null,
            targetMethodName = "setOnApplyWindowInsetsListener",
            targetParamType = ON_APPLY_WINDOW_INSETS_LISTENER_TYPE,
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "setOnApplyWindowInsetsListener",
            requireViewSubclass = true
        )
    }
}
