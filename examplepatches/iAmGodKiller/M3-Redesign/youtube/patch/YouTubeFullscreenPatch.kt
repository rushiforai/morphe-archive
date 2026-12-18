package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val YOUTUBE_TSB_HELPER_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeTransparentStatusBarHelper;"

private const val ON_APPLY_WINDOW_INSETS_LISTENER_TYPE =
    "Landroid/view/View\$OnApplyWindowInsetsListener;"

private const val REMOVE_TOP_BLACK_BAR_SCREEN_KEY = "morphe_yt_remove_top_black_bar_screen"
private const val TRANSPARENT_STATUS_BAR_SCREEN_KEY = "morphe_yt_transparent_status_bar_screen"

private object YtFullscreenPlayerStableInsetsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Landroid/graphics/Rect;",
            location = MatchAfterImmediately()
        ),
        methodCall(name = "isInMultiWindowMode"),
        methodCall(smali = "Landroid/graphics/Rect;-><init>(IIII)V")
    )
)

private object YtFullscreenSystemWindowInsetsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Landroid/view/View;",
            location = MatchAfterImmediately()
        )
    )
)

/**
 * YouTube feature flag that colors/tints the status bar like the top bar while scrolling.
 */
private object YtStatusBarScrollColorFeatureFlagFingerprint : Fingerprint(
    filters = listOf(
        literal(45830993L)
    )
)

private object YtWindowSetStatusBarColorFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setStatusBarColor(I)V")
    )
)

private object YtWindowSetDecorFitsSystemWindowsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setDecorFitsSystemWindows(Z)V")
    )
)

private object YtWindowSetStatusBarContrastEnforcedFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setStatusBarContrastEnforced(Z)V")
    )
)

private object YtViewSetOnApplyWindowInsetsListenerFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "setOnApplyWindowInsetsListener",
            returnType = "V",
            parameters = listOf(ON_APPLY_WINDOW_INSETS_LISTENER_TYPE)
        )
    )
)

private object YtWindowSetAttributesFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/Window;->setAttributes(Landroid/view/WindowManager\$LayoutParams;)V")
    )
)

private object YtWindowInsetsControllerShowFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/WindowInsetsController;->show(I)V")
    )
)

private object YtViewSetSystemUiVisibilityFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "setSystemUiVisibility",
            returnType = "V",
            parameters = listOf("I")
        )
    )
)

private object YtViewGetRootWindowInsetsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "getRootWindowInsets",
            returnType = "Landroid/view/WindowInsets;",
            parameters = listOf()
        )
    )
)

private object YtWindowMetricsGetWindowInsetsFingerprint : Fingerprint(
    filters = listOf(
        methodCall(smali = "Landroid/view/WindowMetrics;->getWindowInsets()Landroid/view/WindowInsets;")
    )
)

private fun isYtFrameworkType(type: String): Boolean =
    type.startsWith("Landroid/") ||
        type.startsWith("Ljava/") ||
        type.startsWith("Ljavax/") ||
        type.startsWith("Ldalvik/") ||
        type.startsWith("Lcom/android/") ||
        type.startsWith("Lkotlin/") ||
        type.startsWith("Lkotlinx/")

private fun isYtKnownFrameworkViewClass(type: String): Boolean =
    type == "Landroid/view/View;" ||
        type == "Landroid/view/ViewGroup;" ||
        type == "Landroid/view/SurfaceView;" ||
        type == "Landroid/view/TextureView;" ||
        type.startsWith("Landroid/widget/") ||
        type.startsWith("Landroid/webkit/")

private fun isYtViewSubclass(definingClass: String, cache: HashMap<String, Boolean>): Boolean {
    cache[definingClass]?.let { return it }
    var current: String? = definingClass
    var hops = 0
    var result = false
    while (current != null && hops < 16) {
        cache[current]?.let {
            result = it
            break
        }
        if (isYtKnownFrameworkViewClass(current)) {
            result = true
            break
        }
        if (current == "Ljava/lang/Object;" || isYtFrameworkType(current)) {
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

private fun redirectYtVirtualOneArgCall(
    fingerprint: Fingerprint,
    targetDefiningClass: String?,
    targetMethodName: String,
    targetParamType: String,
    replacementReceiverType: String,
    replacementMethodName: String,
    replacementClass: String = YOUTUBE_TSB_HELPER_CLASS,
    requireViewSubclass: Boolean = false,
    allowInterface: Boolean = false,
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
            val isDirect = insn.opcode == Opcode.INVOKE_VIRTUAL ||
                (allowInterface && insn.opcode == Opcode.INVOKE_INTERFACE)
            val isRange = insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
                (allowInterface && insn.opcode == Opcode.INVOKE_INTERFACE_RANGE)
            if (!isDirect && !isRange) {
                continue
            }
            val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>() ?: continue
            if (targetDefiningClass != null && ref.definingClass != targetDefiningClass) continue
            if (requireViewSubclass && !isYtViewSubclass(ref.definingClass, viewSubclassCache)) continue
            if (ref.name != targetMethodName || ref.returnType != "V") continue
            if (ref.parameterTypes.size != 1 || ref.parameterTypes[0].toString() != targetParamType) continue

            val replacementSig =
                "$replacementClass->$replacementMethodName($replacementReceiverType$targetParamType)V"

            when {
                isDirect && insn is FiveRegisterInstruction && insn.registerCount == 2 -> {
                    method.replaceInstruction(
                        i,
                        "invoke-static { v${insn.registerC}, v${insn.registerD} }, $replacementSig"
                    )
                }

                isRange && insn is RegisterRangeInstruction && insn.registerCount == 2 -> {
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

private fun redirectYtZeroArgReturnCall(
    fingerprint: Fingerprint,
    targetDefiningClass: String?,
    targetMethodName: String,
    targetReturnType: String,
    replacementReceiverType: String,
    replacementMethodName: String,
    replacementClass: String = EXTENSION_CLASS,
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
            if (requireViewSubclass && !isYtViewSubclass(ref.definingClass, viewSubclassCache)) continue
            if (ref.name != targetMethodName || ref.returnType != targetReturnType) continue
            if (ref.parameterTypes.isNotEmpty()) continue

            val replacementSig =
                "$replacementClass->$replacementMethodName($replacementReceiverType)$targetReturnType"

            when {
                insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 1 -> {
                    method.replaceInstruction(
                        i,
                        "invoke-static { v${insn.registerC} }, $replacementSig"
                    )
                }

                insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 1 -> {
                    val start = insn.startRegister
                    method.replaceInstruction(
                        i,
                        "invoke-static/range { v$start .. v$start }, $replacementSig"
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val removeTopBlackBarPatch = patch(
    name = "Remove top black bar",
    description = "Removes the black status-bar gap above YouTube videos on tablets and phones (portrait and landscape) across stable and experimental versions including 21.49.127-SECONDARY, allowing true edge-to-edge playback.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeStringArrays(
            entriesName = "morphe_yt_fullscreen_cutout_mode_entries",
            entries = listOf("Always extend into cutout (Recommended)", "Short edges only"),
            valuesName = "morphe_yt_fullscreen_cutout_mode_values",
            values = listOf("ALWAYS", "SHORT_EDGES")
        )
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_player_fullscreen_category",
            screenKey = REMOVE_TOP_BLACK_BAR_SCREEN_KEY,
            title = "Remove top black bar",
            summary = "Extend YouTube into the status bar and display cutout on tablets and phones"
        ) {
            appendCategory(
                key = "morphe_yt_fullscreen_cutout_cat",
                title = "Fullscreen display cutout"
            ) {
                appendSwitch(
                    key = "morphe_yt_fullscreen_black_bar_enabled",
                    title = "Remove top black bar",
                    summary = "Eliminate the black status bar band above YouTube on tablets and phones"
                )
                appendSwitch(
                    key = "morphe_yt_fullscreen_portrait_only",
                    title = "Portrait only",
                    summary = "Apply only in portrait orientation and leave landscape untouched"
                )
                appendSwitch(
                    key = "morphe_yt_fullscreen_collapse_scrim",
                    title = "Hide status bar background scrim",
                    summary = "Prevent YouTube's status bar background view from drawing over fullscreen video"
                )
                appendList(
                    key = "morphe_yt_fullscreen_cutout_mode",
                    title = "Display cutout mode",
                    entriesArray = "morphe_yt_fullscreen_cutout_mode_entries",
                    entryValuesArray = "morphe_yt_fullscreen_cutout_mode_values"
                )
            }
            appendCategory(
                key = "morphe_yt_fullscreen_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_fullscreen_black_bar_reset",
                    title = "Reset fullscreen cutout settings",
                    summary = "Restore fullscreen black bar settings to defaults"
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
                    "$EXTENSION_CLASS->onMainActivityCreated(Landroid/app/Activity;)V"
            )
        }

        YtFullscreenPlayerStableInsetsFingerprint.clearMatch()
        YtFullscreenPlayerStableInsetsFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val rectIndex = match.instructionMatches[1].index
                val rectRegister = getInstruction<TwoRegisterInstruction>(rectIndex).registerA

                var insertIndex = rectIndex + 1
                val instructions = implementation?.instructions?.toList()
                if (instructions != null && insertIndex + 1 < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    val afterNextOp = instructions[insertIndex + 1].opcode
                    if ((nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE)
                        && afterNextOp == Opcode.MOVE_RESULT_OBJECT
                    ) {
                        insertIndex += 2
                    }
                }

                addInstructions(
                    insertIndex,
                    """
                        invoke-static/range { v$rectRegister .. v$rectRegister }, $EXTENSION_CLASS->stripPlayerTopInset(Landroid/graphics/Rect;)Landroid/graphics/Rect;
                        move-result-object v$rectRegister
                    """
                )
            }
        }

        YtFullscreenSystemWindowInsetsFingerprint.clearMatch()
        YtFullscreenSystemWindowInsetsFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val insetsRegister = match.instructionMatches.first()
                    .getInstruction<FiveRegisterInstruction>().registerC
                val viewIndex = match.instructionMatches.last().index
                val viewRegister = getInstruction<TwoRegisterInstruction>(viewIndex).registerA

                var insertIndex = viewIndex + 1
                val instructions = implementation?.instructions?.toList()
                if (instructions != null && insertIndex < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    if (nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE) {
                        insertIndex += 1
                    }
                }

                addInstruction(
                    insertIndex,
                    "invoke-static { v$insetsRegister, v$viewRegister }, " +
                        "$EXTENSION_CLASS->stripSystemWindowInsetTop(Landroid/graphics/Rect;Landroid/view/View;)V"
                )
            }
        }

        YtFullscreenStatusBarBackgroundShowFingerprint.clearMatch()
        YtFullscreenStatusBarBackgroundShowFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val lastIndex = match.instructionMatches.last().index
                val viewRegister = getInstruction<FiveRegisterInstruction>(lastIndex).registerC

                var insertIndex = lastIndex + 1
                val instructions = implementation?.instructions?.toList()
                if (instructions != null && insertIndex < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    if (nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE) {
                        insertIndex += 1
                    }
                }

                addInstruction(
                    insertIndex,
                    "invoke-static/range { v$viewRegister .. v$viewRegister }, " +
                        "$EXTENSION_CLASS->collapseStatusBarBackground(Landroid/view/View;)V"
                )
            }
        }

        // Version-independent Android framework call-site hooks (work across YouTube 20.x, 21.x stable,
        // 21.x experimental, and 21.49.127-SECONDARY on tablets and phones without relying on brittle
        // obfuscated layout fingerprints). Shared Window/View hooks target YOUTUBE_TSB_HELPER_CLASS so
        // selecting both Remove top black bar and Transparent status bar is 100% idempotent.
        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowSetStatusBarColorFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarColor",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarColor",
            optional = true
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowSetDecorFitsSystemWindowsFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setDecorFitsSystemWindows",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setDecorFitsSystemWindows",
            optional = true
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowSetStatusBarContrastEnforcedFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarContrastEnforced",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarContrastEnforced",
            optional = true
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtViewSetOnApplyWindowInsetsListenerFingerprint,
            targetDefiningClass = null,
            targetMethodName = "setOnApplyWindowInsetsListener",
            targetParamType = ON_APPLY_WINDOW_INSETS_LISTENER_TYPE,
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "setOnApplyWindowInsetsListener",
            requireViewSubclass = true,
            optional = true
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowSetAttributesFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setAttributes",
            targetParamType = "Landroid/view/WindowManager\$LayoutParams;",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setWindowAttributes",
            replacementClass = EXTENSION_CLASS,
            optional = true
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowInsetsControllerShowFingerprint,
            targetDefiningClass = "Landroid/view/WindowInsetsController;",
            targetMethodName = "show",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/WindowInsetsController;",
            replacementMethodName = "showWindowInsets",
            replacementClass = EXTENSION_CLASS,
            allowInterface = true,
            optional = true
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtViewSetSystemUiVisibilityFingerprint,
            targetDefiningClass = null,
            targetMethodName = "setSystemUiVisibility",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "setSystemUiVisibility",
            replacementClass = EXTENSION_CLASS,
            requireViewSubclass = true,
            optional = true
        )

        redirectYtZeroArgReturnCall(
            fingerprint = YtViewGetRootWindowInsetsFingerprint,
            targetDefiningClass = null,
            targetMethodName = "getRootWindowInsets",
            targetReturnType = "Landroid/view/WindowInsets;",
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "getRootWindowInsets",
            replacementClass = EXTENSION_CLASS,
            requireViewSubclass = true,
            optional = true
        )

        redirectYtZeroArgReturnCall(
            fingerprint = YtWindowMetricsGetWindowInsetsFingerprint,
            targetDefiningClass = "Landroid/view/WindowMetrics;",
            targetMethodName = "getWindowInsets",
            targetReturnType = "Landroid/view/WindowInsets;",
            replacementReceiverType = "Landroid/view/WindowMetrics;",
            replacementMethodName = "getWindowMetricsInsets",
            replacementClass = EXTENSION_CLASS,
            optional = true
        )
    }
}

@Suppress("unused")
val transparentStatusBarYouTubePatch = patch(
    name = "Transparent status bar (YouTube)",
    description = "Makes the status bar completely transparent with true edge-to-edge scrolling across all YouTube tabs (Home, Shorts, Subscriptions, You/Library, and sub-pages) while keeping the status bar clock and icons visible.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_appearance_screen",
            screenKey = TRANSPARENT_STATUS_BAR_SCREEN_KEY,
            title = "Transparent status bar",
            summary = "Edge-to-edge transparent status bar across Home, Subscriptions, Shorts, and Library"
        ) {
            appendCategory(
                key = "morphe_yt_tsb_main_cat",
                title = "Transparent status bar"
            ) {
                appendSwitch(
                    key = "morphe_yt_tsb_enabled",
                    title = "Enable transparent status bar",
                    summary = "Draw feeds and backdrops cleanly behind the system status bar"
                )
                appendSwitch(
                    key = "morphe_yt_tsb_transparent_top_bar",
                    title = "Transparent top toolbar",
                    summary = "Clear the top toolbar background so feeds bleed seamlessly underneath"
                )
                appendSwitch(
                    key = "morphe_yt_tsb_transparent_shorts",
                    title = "Transparent status bar on Shorts",
                    summary = "Keep the status bar transparent while watching Shorts"
                )
                appendSwitch(
                    key = "morphe_yt_tsb_suppress_scrims",
                    title = "Remove status bar scrims",
                    summary = "Suppress status bar color scrims and overlay bands"
                )
            }
            appendCategory(
                key = "morphe_yt_tsb_layout_cat",
                title = "Insets & spacing"
            ) {
                appendSwitch(
                    key = "morphe_yt_tsb_search_safe_padding",
                    title = "Fix Search bar inset spacing",
                    summary = "Keep exactly one status bar inset on the Search bar so it never overlaps the clock or double-gaps"
                )
                appendSeekBar(
                    key = "morphe_yt_tsb_extra_top_padding_dp",
                    title = "Extra top bar padding",
                    summary = "Add extra top spacing below the status bar (0 to 24 dp)"
                )
            }
            appendCategory(
                key = "morphe_yt_tsb_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_tsb_reset",
                    title = "Reset transparent status bar settings",
                    summary = "Restore transparent status bar defaults"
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
                    "$EXTENSION_CLASS->onTransparentStatusBarEnabled(Landroid/app/Activity;)V"
            )
        }

        // Track PivotBar tab enums and selection so Shorts enters native pass-through immediately
        // and non-Shorts tabs re-apply transparent edge-to-edge status bar synchronously.
        hookPivotBarEnumTrackingIfNeeded()
        hookPivotBarTabSelectedIfNeeded()

        // Intercept Window status-bar / edge-to-edge mutations directly at call sites (same proven
        // architecture as YouTube Music's Transparent status bar) so YouTube cannot re-darken or
        // leave the status bar stuck on tab/Search/Playlist/Shorts transitions.
        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowSetStatusBarColorFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarColor",
            targetParamType = "I",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarColor"
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowSetDecorFitsSystemWindowsFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setDecorFitsSystemWindows",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setDecorFitsSystemWindows",
            optional = true
        )

        redirectYtVirtualOneArgCall(
            fingerprint = YtWindowSetStatusBarContrastEnforcedFingerprint,
            targetDefiningClass = "Landroid/view/Window;",
            targetMethodName = "setStatusBarContrastEnforced",
            targetParamType = "Z",
            replacementReceiverType = "Landroid/view/Window;",
            replacementMethodName = "setStatusBarContrastEnforced",
            optional = true
        )

        // Intercept View.setOnApplyWindowInsetsListener (both framework and AndroidX ViewCompat)
        // so browse containers, top bars, and Search insets are normalized synchronously BEFORE layout.
        redirectYtVirtualOneArgCall(
            fingerprint = YtViewSetOnApplyWindowInsetsListenerFingerprint,
            targetDefiningClass = null,
            targetMethodName = "setOnApplyWindowInsetsListener",
            targetParamType = ON_APPLY_WINDOW_INSETS_LISTENER_TYPE,
            replacementReceiverType = "Landroid/view/View;",
            replacementMethodName = "setOnApplyWindowInsetsListener",
            requireViewSubclass = true,
            optional = true
        )

        // Disable YouTube's scrolling status-bar color tint feature flag (45830993).
        YtStatusBarScrollColorFeatureFlagFingerprint.clearMatch()
        runCatching { YtStatusBarScrollColorFeatureFlagFingerprint.matchAll() }
            .getOrNull()
            ?.forEach { match ->
                match.method.insertLiteralOverride(
                    match.instructionMatches.first().index,
                    "$EXTENSION_CLASS->disableStatusBarScrollColor(Z)Z"
                )
            }

        // Keep YouTube's dedicated status-bar overlay view completely transparent whenever shown/recolored.
        YtFullscreenStatusBarBackgroundShowFingerprint.clearMatch()
        YtFullscreenStatusBarBackgroundShowFingerprint.matchOrNull()?.let { match ->
            match.method.apply {
                val lastIndex = match.instructionMatches.last().index
                val viewRegister = getInstruction<FiveRegisterInstruction>(lastIndex).registerC

                var insertIndex = lastIndex + 1
                val instructions = implementation?.instructions?.toList()
                while (instructions != null && insertIndex < instructions.size) {
                    val nextOp = instructions[insertIndex].opcode
                    if (nextOp == Opcode.INVOKE_STATIC || nextOp == Opcode.INVOKE_STATIC_RANGE) {
                        insertIndex += 1
                    } else {
                        break
                    }
                }

                addInstruction(
                    insertIndex,
                    "invoke-static/range { v$viewRegister .. v$viewRegister }, " +
                        "$EXTENSION_CLASS->makeStatusBarBackgroundTransparent(Landroid/view/View;)V"
                )
            }
        }
    }
}
