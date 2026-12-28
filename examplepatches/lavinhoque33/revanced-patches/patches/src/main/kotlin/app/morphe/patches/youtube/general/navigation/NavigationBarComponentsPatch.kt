/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 * https://github.com/MorpheApp/morphe-patches/pull/2451
 * https://github.com/MorpheApp/morphe-patches/pull/5255
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * Portions of this file are modified by anddea:
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to Morphe contributions.
 *
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-25.
 */

package app.morphe.patches.youtube.general.navigation

import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.patches.youtube.utils.playservice.is_21_35_or_greater
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.util.findFreeRegister
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.mainactivity.injectOnCreateMethodCall
import app.morphe.patches.shared.mapping.ResourceType.COLOR
import app.morphe.patches.shared.mapping.getResourceId
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.shared.misc.fix.proto.parseByteArrayMethodRef
import app.morphe.patches.shared.misc.fix.proto.parseByteArrayWithRegistryMethodRef
import app.morphe.patches.shared.spoof.guide.addClientOSVersionHook
import app.morphe.patches.shared.spoof.guide.spoofClientGuideEndpointPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.commandrouter.commandRouterHookInstalled
import app.morphe.patches.youtube.utils.commandrouter.commandRouterHookPatch
import app.morphe.patches.youtube.utils.YOUTUBE_PIVOT_BAR_CLASS_TYPE
import app.morphe.patches.youtube.utils.extension.Constants.GENERAL_PATH
import app.morphe.patches.youtube.utils.extension.Constants.PATCHES_PATH
import app.morphe.patches.youtube.utils.fix.padding.BrowseListBottomPaddingFingerprint
import app.morphe.patches.youtube.utils.navigation.addBottomBarContainerHook
import app.morphe.patches.youtube.utils.navigation.hookNavigationIconMap
import app.morphe.patches.youtube.utils.navigation.hookNavigationButtonCreated
import app.morphe.patches.youtube.utils.navigation.navigationBarHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.NAVIGATION_BAR_COMPONENTS
import app.morphe.patches.youtube.utils.playservice.is_19_25_or_greater
import app.morphe.patches.youtube.utils.playservice.is_19_28_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_05_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_06_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_21_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_26_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_28_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_31_or_greater
import app.morphe.patches.youtube.utils.playservice.is_20_46_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_30_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.resourceid.newContentCount
import app.morphe.patches.youtube.utils.resourceid.newContentDot
import app.morphe.patches.youtube.utils.resourceid.searchQuery
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.resourceid.ytOutlineLibrary
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.ResourceGroup
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.copyResources
import app.morphe.util.copyXmlNode
import app.morphe.util.Utils.printWarn
import app.morphe.util.forEachInlinedFeatureFlagSite
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Replaces an extension placeholder method, that takes the bytes of a navigation bar item proto,
 * with code that creates the navigation bar item with the factory of the app.
 * The constructor of the item also uses the decoded endpoint and tab identity of the proto,
 * so the whole factory is used instead of copying the constructor arguments of another item.
 */
internal fun BytecodePatchContext.implementPivotBarItemBuilder(placeholder: Fingerprint) {
    val factory = PivotBarRendererFingerprint.method
    val pivotBarItemType = factory.parameterTypes.single().toString()
    val placeholderMethod = placeholder.method

    placeholder.classDef.apply {
        methods.remove(placeholderMethod)
        addBridge(
            placeholderMethod.name,
            listOf("[B"),
            "Ljava/lang/Object;",
            3,
            """
                # The endpoints are extensions, which are lost if parsed without the registry.
                sget-object v0, $pivotBarItemType->a:$pivotBarItemType
                invoke-static { }, Lcom/google/protobuf/ExtensionRegistryLite;->getGeneratedRegistry()Lcom/google/protobuf/ExtensionRegistryLite;
                move-result-object v1
                invoke-static { v0, p0, v1 }, ${parseByteArrayWithRegistryMethodRef.get()!!}
                move-result-object v0
                check-cast v0, $pivotBarItemType
                invoke-static { v0 }, $factory
                move-result-object v0
                const/4 v1, 0x0
                invoke-virtual { v0, v1 }, ${factory.returnType}->orElse(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
            placeholderMethod.accessFlags
        )
    }
}

private val navigationBarComponentsResourcePatch = resourcePatch(
    description = "navigationBarComponentsResourcePatch"
) {
    dependsOn(versionCheckPatch)

    execute {
        copyResources("youtube/navigationbuttons", ResourceGroup(
            "drawable",
            "morphe_watch_later_selected.xml",
            "morphe_downloads_selected.xml",
            "morphe_history_selected.xml"
        ))

        if (is_19_28_or_greater) {
            // Since I couldn't get the Cairo notification filled icon anywhere,
            // I just made it as close as possible.
            arrayOf(
                "xxxhdpi",
                "xxhdpi",
                "xhdpi",
                "hdpi",
                "mdpi"
            ).forEach { dpi ->
                copyResources(
                    "youtube/navigationbuttons",
                    ResourceGroup(
                        "drawable-$dpi",
                        "yt_fill_bell_cairo_black_24.png"
                    )
                )
            }

            copyResources(
                "youtube/navigationbuttons",
                ResourceGroup(
                    "drawable-xxxhdpi",
                    "yt_outline_library_cairo_black_24.png"
                )
            )
        }

        copyResources(
            "youtube/navigationbuttons",
            ResourceGroup(
                "layout",
                "empty_content_count.xml",
                "empty_content_dot.xml"
            )
        )

        copyXmlNode(
            "youtube/navigationbuttons/host",
            "layout/image_with_text_tab.xml",
            "android.support.constraint.ConstraintLayout"
        )
    }
}

private const val EXTENSION_SUBSCRIPTIONS_CLASS =
    "Lapp/morphe/extension/youtube/patches/ClassicSubscriptionsLayoutPatch;"

private const val EXTENSION_PIVOT_BAR_ITEM_INTERFACE =
    $$"Lapp/morphe/extension/youtube/patches/ClassicSubscriptionsLayoutPatch$PivotBarItemInterface;"

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$GENERAL_PATH/NavigationButtonsPatch;"
private const val THEME_EXTENSION_CLASS_DESCRIPTOR =
    "$PATCHES_PATH/theme/ThemePatch;"
private const val LIQUID_GLASS_EXTENSION_CLASS_DESCRIPTOR =
    "$PATCHES_PATH/liquidglass/LiquidGlassNavBar;"

private object AccountSwitcherTouchFingerprint : Fingerprint(
    definingClass = YOUTUBE_PIVOT_BAR_CLASS_TYPE,
    name = "dispatchTouchEvent",
    parameters = listOf("Landroid/view/MotionEvent;"),
    returnType = "Z",
    filters = listOf(
        methodCall(smali = "Landroid/view/MotionEvent;->getAction()I"),
        methodCall(opcode = Opcode.INVOKE_SUPER, name = "dispatchTouchEvent", returnType = "Z"),
    ),
)

private object AccountSwitcherHostLongClickFingerprint : Fingerprint(
    definingClass = YOUTUBE_PIVOT_BAR_CLASS_TYPE,
    parameters = listOf("Landroid/view/MotionEvent;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/view/View;->performLongClick()Z",
        ),
        methodCall(smali = "Landroid/view/View;->performClick()Z"),
    ),
)

private object AccountSwitcherModeFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "accountSwitcherMode",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    parameters = emptyList(),
    returnType = "I",
)

private object LiquidGlassTouchSupportedFingerprint : Fingerprint(
    definingClass = LIQUID_GLASS_EXTENSION_CLASS_DESCRIPTOR,
    name = "isTouchSupported",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    returnType = "Z",
)

/**
 * Lets the liquid glass handle the touches of the navigation bar, for its search button and its lens.
 * Without this the glass is only drawn, and the settings of its touches are not shown.
 */
private fun BytecodePatchContext.installLiquidGlassTouch() {
    val pivotBar = mutableClassDefBy(YOUTUBE_PIVOT_BAR_CLASS_TYPE)
    val dispatch = pivotBar.methods.find {
        it.name == "dispatchTouchEvent" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
    }
    val touchHook = "$LIQUID_GLASS_EXTENSION_CLASS_DESCRIPTOR->" +
            "onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/MotionEvent;"

    // The hook returns the event the bar handles, or null if the bar does not get it.
    // v0 is a local, not a parameter.
    val touchHookSmali = """
        invoke-static/range { p0 .. p1 }, $touchHook
        move-result-object p1
        if-nez p1, :dispatch
        const/4 v0, 0x1
        return v0
    """

    if (dispatch == null) {
        pivotBar.addBridge(
            "dispatchTouchEvent", listOf("Landroid/view/MotionEvent;"), "Z", 3,
            """
                $touchHookSmali
                :dispatch
                invoke-super { p0, p1 }, ${pivotBar.superclass}->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
                move-result v0
                return v0
            """,
            AccessFlags.PUBLIC.value
        )
    } else if ((dispatch.implementation?.registerCount ?: 0) >= 3) {
        dispatch.addInstructionsWithLabels(
            0,
            touchHookSmali,
            ExternalLabel("dispatch", dispatch.getInstruction(0)),
        )
    } else {
        printWarn("Liquid glass search button and lens are not supported: PivotBar touch dispatcher changed.")
        return
    }
    LiquidGlassTouchSupportedFingerprint.method.returnEarly(true)
}

private fun BytecodePatchContext.installAccountSwitcherShortcut(): Boolean {
    val unsupportedReason = when {
        !is_21_30_or_greater -> "requires YouTube 21.30 or newer; older versions can open Google sign-in."
        !commandRouterHookInstalled -> "native command router hook not found."
        else -> null
    }
    if (unsupportedReason != null) {
        printWarn("Account switcher shortcut is unavailable: $unsupportedReason")
        return false
    }

    val dispatch = AccountSwitcherTouchFingerprint.matchOrNull()?.method
    val hostLongClick = AccountSwitcherHostLongClickFingerprint.matchOrNull()
    if (dispatch == null || (dispatch.implementation?.registerCount ?: 0) < 3 || hostLongClick == null) {
        printWarn("Account switcher shortcut is unavailable: native PivotBar gesture receiver not found.")
        return false
    }

    val tabClick = hostLongClick.instructionMatches.first()
    val tabRegister = tabClick.getInstruction<FiveRegisterInstruction>().registerC
    val hostHook = "$EXTENSION_CLASS_DESCRIPTOR->handleAccountSwitcherHostLongClick(Landroid/view/View;)Z"
    hostLongClick.method.replaceInstruction(tabClick.index, "invoke-static { v$tabRegister }, $hostHook")

    val touchHook = "$EXTENSION_CLASS_DESCRIPTOR->" +
            "handleAccountSwitcherTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z"

    // v0 is a local, not a parameter. Pass unhandled events to the original dispatcher unchanged.
    dispatch.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p1 }, $touchHook
            move-result v0
            if-eqz v0, :stock_dispatch
            return v0
        """,
        ExternalLabel("stock_dispatch", dispatch.getInstruction(0)),
    )
    // 21.30–34 need the full native dialog; the server closes their lite sheet.
    AccountSwitcherModeFingerprint.method.returnEarly(if (is_21_35_or_greater) 2 else 1)
    return true
}

@Suppress("unused")
val navigationBarComponentsPatch = bytecodePatch(
    NAVIGATION_BAR_COMPONENTS.title,
    NAVIGATION_BAR_COMPONENTS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        navigationBarComponentsResourcePatch,
        settingsPatch,
        sharedResourceIdPatch,
        navigationBarHookPatch,
        commandRouterHookPatch,
        spoofClientGuideEndpointPatch,
        fixProtoLibraryPatch,
        versionCheckPatch,
    )

    execute {

        var settingArray = arrayOf(
            "PREFERENCE_SCREEN: GENERAL",
            "SETTINGS: HIDE_NAVIGATION_COMPONENTS",
            "SETTINGS: REORDER_NAVIGATION_BAR",
            "SETTINGS: SWIPE_NAVIGATION"
        )

        // Show the snackbars right above the navigation bar and the miniplayer. A target without
        // the hook only keeps the default snackbar position.
        BottomUiContainerOnLayoutFingerprint.matchOrNull()?.let {
            it.method.addInstruction(
                it.instructionMatches.first().index + 1,
                "invoke-static { p0 }, $GENERAL_PATH/SnackBarPatch;->removeExtraBottomRoom(Landroid/widget/FrameLayout;)V"
            )
        } ?: printWarn("Snackbar room above the glass navigation bar is not supported in this version.")

        // region patch for translucent navigation and status bars

        if (is_19_25_or_greater) {
            // Follow every use of a flag literal, including reads reused across layout branches.
            injectOnCreateMethodCall("$PATCHES_PATH/HideStatusBarPatch;", "initialize")
            // 21.49+ always uses the edge to edge top bar.
            if (!is_21_49_or_greater) {
                EdgeToEdgeTopBarFeatureFlagFingerprint.matchAll().forEach { match ->
                    match.method.apply {
                        overrideNavigationFeatureFlag(
                            45400535L,
                            "$PATCHES_PATH/theme/StatusBarPatch;->useEdgeToEdgeTopBar(Z)Z"
                        )
                    }
                }
            }

            StatusBarScrollColorFeatureFlagFingerprint.matchAllOrNull()?.forEach { match ->
                match.method.overrideNavigationFeatureFlag(
                    45830993L,
                    "$PATCHES_PATH/theme/StatusBarPatch;->useStatusBarScrollColor(Z)Z"
                )
            }

            if (is_20_05_or_greater) {
                PlayerStableInsetsFingerprint.matchOrNull()?.let { match ->
                    val index = match.instructionMatches[1].index
                    val register = match.method.getInstruction<TwoRegisterInstruction>(index).registerA
                    val insetHook = "$PATCHES_PATH/theme/StatusBarPatch;->" +
                        "getPlayerStableInsets(Landroid/graphics/Rect;)Landroid/graphics/Rect;"
                    match.method.addInstructions(
                        index + 1,
                        """
                            invoke-static/range { v$register .. v$register }, $insetHook
                            move-result-object v$register
                        """
                    )
                } ?: printWarn("Player stable inset correction is not supported in this version.")
            }

            SystemWindowInsetsChangedFingerprint.matchOrNull()?.let { match ->
                match.method.apply {
                    val insetsRegister = match.instructionMatches.first()
                        .getInstruction<FiveRegisterInstruction>().registerC
                    val viewIndex = match.instructionMatches.last().index
                    val viewRegister = getInstruction<TwoRegisterInstruction>(viewIndex).registerA

                    addInstruction(
                        viewIndex + 1,
                        "invoke-static { v$insetsRegister, v$viewRegister }, " +
                            "$PATCHES_PATH/HideStatusBarPatch;" +
                            "->setSystemWindowInsetTop(Landroid/graphics/Rect;Landroid/view/View;)V"
                    )
                }
            } ?: printWarn("Hidden status bar stable-inset correction is not supported in this version.")

            TranslucentNavigationBarFeatureFlagsFingerprint.matchAll().forEach { match ->
                match.method.apply {
                    TRANSLUCENT_NAVIGATION_BAR_FEATURE_FLAGS.forEach { flag ->
                        val override = when (flag) {
                            NAVIGATION_BAR_COVERS_SYSTEM_BUTTONS_FLAG -> "useTranslucentNavigationBar"
                            FEED_BEHIND_NAVIGATION_BAR_FLAG -> "useFeedBehindNavigationBar"
                            TRANSLUCENT_NAVIGATION_BAR_STYLE_FLAG -> "useTranslucentNavigationBarStyle"
                            else -> "useTranslucentNavigationBarBackground"
                        }
                        overrideNavigationFeatureFlag(flag, "$EXTENSION_CLASS_DESCRIPTOR->$override(Z)Z")
                    }
                }
            }

            // The blurred background of the translucent navigation bar is drawn only if the canvas is
            // hardware accelerated. It's always left out on Android 12 and 13, where it can crash the app
            // while the player moves, and the transparent and opaque styles always leave it out.
            NavigationBarBlurDrawFingerprint.let {
                it.method.apply {
                    val index = it.instructionMatches[1].index
                    val hardwareAcceleratedRegister = getInstruction<OneRegisterInstruction>(index).registerA

                    addInstructions(
                        index + 1,
                        """
                            invoke-static { v$hardwareAcceleratedRegister }, $EXTENSION_CLASS_DESCRIPTOR->useNavigationBarBlur(Z)Z
                            move-result v$hardwareAcceleratedRegister
                        """
                    )
                }
            }

            var glassSupported = false
            val roomMatches = if (NavigationBarBottomPaddingFingerprint.matchOrNull() == null) emptyList()
                else NavigationBarBottomPaddingFingerprint.matchAll()
            if (roomMatches.isEmpty()) {
                printWarn("Glass navigation bar room is not supported in this version: inset hook not found.")
            } else {
                val matches = roomMatches.first().instructionMatches
                val roomField = matches[0].fieldReference
                val updateHeightMethod = matches[1].getMethodCalled()
                mutableClassDefBy(YOUTUBE_PIVOT_BAR_CLASS_TYPE).apply {
                    interfaces.add(
                        "Lapp/morphe/extension/youtube/patches/general/NavigationButtonsPatch\$PivotBarAccess;"
                    )
                    addBridge(
                        "patch_setSystemButtonsRoom", listOf("I"), "V", 2,
                        """
                            iput p1, p0, $roomField
                            invoke-virtual { p0 }, $updateHeightMethod
                            return-void
                        """
                    )
                    addBridge(
                        "patch_getSystemButtonsRoom", listOf(), "I", 2,
                        """
                            iget v0, p0, $roomField
                            return v0
                        """
                    )
                }

                roomMatches.forEach { match ->
                    match.method.apply {
                        val index = match.instructionMatches.first().index
                        val instruction = getInstruction<TwoRegisterInstruction>(index)
                        addInstructionsAtControlFlowLabel(
                            index,
                            """
                                invoke-static { v${instruction.registerB}, v${instruction.registerA} }, $EXTENSION_CLASS_DESCRIPTOR->getNavigationBarBottomPadding(Landroid/view/View;I)I
                                move-result v${instruction.registerA}
                            """
                        )
                    }
                }
                addBottomBarContainerHook("$EXTENSION_CLASS_DESCRIPTOR->watchSlimStatusBar(Landroid/view/View;)V")
                val tintCall = NavigationBarBlurTintCallFingerprint.matchOrNull()
                val tintMatch = tintCall?.let {
                    NavigationBarBlurTintFingerprint.matchOrNull(it.instructionMatches[2].getMethodCalled())
                }
                val pivotBar = mutableClassDefBy(YOUTUBE_PIVOT_BAR_CLASS_TYPE)
                val overrides = setOf("onMeasure", "setTranslationY", "setPadding", "setPaddingRelative")
                if (tintMatch == null || pivotBar.methods.any { it.name in overrides }) {
                    printWarn("Glass navigation bar is not supported: tint hook missing or PivotBar overrides changed.")
                } else {
                    pivotBar.apply {
                        addBridge(
                            "onMeasure", listOf("I", "I"), "V", 3,
                            """
                                invoke-static { p0, p2 }, $EXTENSION_CLASS_DESCRIPTOR->getNavigationBarHeightMeasureSpec(Landroid/view/View;I)I
                                move-result p2
                                invoke-super { p0, p1, p2 }, $superclass->onMeasure(II)V
                                return-void
                            """,
                            AccessFlags.PROTECTED.value
                        )
                        addBridge(
                            "setTranslationY", listOf("F"), "V", 2,
                            """
                                invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->getNavigationBarTranslationY(Landroid/view/View;F)F
                                move-result p1
                                invoke-super { p0, p1 }, $superclass->setTranslationY(F)V
                                return-void
                            """,
                            AccessFlags.PUBLIC.value
                        )
                        listOf("setPadding", "setPaddingRelative").forEach { name ->
                            addBridge(
                                name, listOf("I", "I", "I", "I"), "V", 5,
                                """
                                    invoke-static { p0, p4 }, $EXTENSION_CLASS_DESCRIPTOR->getNavigationBarPadding(Landroid/view/View;I)I
                                    move-result p4
                                    invoke-super { p0, p1, p2, p3, p4 }, $superclass->$name(IIII)V
                                    return-void
                                """,
                                AccessFlags.PUBLIC.value
                            )
                        }
                    }
                    tintMatch.method.apply {
                        val index = tintMatch.instructionMatches.last().index
                        val register = getInstruction<FiveRegisterInstruction>(index).registerC
                        addInstruction(
                            index + 1,
                            "invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->setNavigationBarBlurTint(Landroid/graphics/Paint;)V"
                        )
                    }
                    addBottomBarContainerHook("$EXTENSION_CLASS_DESCRIPTOR->setNavigationBarGlass(Landroid/view/View;)V")
                    installLiquidGlassTouch()
                    glassSupported = true
                }
            }

            if (is_20_21_or_greater) {
                // With the translucent navigation bar, the navigation bar makes room for the system
                // navigation buttons. If the navigation bar is hidden in the Shorts player, nothing makes
                // that room, so the Shorts player makes it itself. The first parameter is the layout
                // of the Shorts player fragment.
                val shortsBottomBarContainer = if (is_21_49_or_greater) {
                    ShortsBottomBarContainerWithoutHeightFingerprint
                } else {
                    ShortsBottomBarContainerFingerprint
                }
                shortsBottomBarContainer.method.apply {
                    addInstruction(
                        0,
                        "invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->setShortsPlayerBottomInset(Landroid/view/View;)V"
                    )

                    // The height of the navigation bar is passed to the object that reserves that room below
                    // the Shorts player, right after the view. Other patches can change the height after
                    // it's read, so the room is replaced where it's passed.
                    // 21.49+ reads the height in another method, so the search starts at the beginning.
                    val getHeightIndex = if (is_21_49_or_greater) {
                        0
                    } else {
                        indexOfFirstInstructionOrThrow {
                            getReference<MethodReference>()?.name == "getHeight"
                        }
                    }
                    val reserveRoomIndex = indexOfFirstInstructionOrThrow(getHeightIndex) {
                        opcode == Opcode.INVOKE_DIRECT_RANGE && getReference<MethodReference>()!!
                            .parameterTypes.map { it.toString() }.let { types ->
                                types.indices.any {
                                    types[it] == "Landroid/view/View;" && types.getOrNull(it + 1) == "I"
                                }
                            }
                    }
                    val reserveRoomInstruction = getInstruction<RegisterRangeInstruction>(reserveRoomIndex)
                    val parameterTypes = reserveRoomInstruction.getReference<MethodReference>()!!
                        .parameterTypes.map { it.toString() }
                    val heightParameterIndex = parameterTypes.indices.first { index ->
                        parameterTypes[index] == "Landroid/view/View;" && parameterTypes.getOrNull(index + 1) == "I"
                    } + 1
                    // The first register is the instance.
                    val heightRegister = reserveRoomInstruction.startRegister + 1 + heightParameterIndex

                    addInstructions(
                        reserveRoomIndex,
                        """
                        invoke-static/range { v$heightRegister .. v$heightRegister }, $EXTENSION_CLASS_DESCRIPTOR->getShortsPlayerBottomRoom(I)I
                        move-result v$heightRegister
                    """
                    )
                }

            }

            if (is_20_26_or_greater) {
                // When a browse page is laid out behind the navigation bar, its list is set to draw into
                // its padding, and the padding is set later, once the window insets are known. If the list
                // is refreshed in between, as when coming back from the Shorts player, it's set to clip to
                // its padding again, so the bottom padding is left as an empty band between the feed and
                // the navigation bar. The list is set to draw into its padding again with the padding.
                BrowseListBottomPaddingFingerprint.apply {
                    clearMatch()
                    method.apply {
                        val index = instructionMatches.last().index
                        val listRegister = getInstruction<FiveRegisterInstruction>(index).registerC
                        val freeRegister = getFreeRegisterProvider(index + 1, 1).getFreeRegister4Bit()

                        addInstructionsWithLabels(
                            index + 1,
                            """
                                const/4 v$freeRegister, 0x0
                                invoke-virtual { v$listRegister, v$freeRegister }, Landroid/support/v7/widget/RecyclerView;->setClipToPadding(Z)V
                            """
                        )
                    }
                }
            }

            // Apply translucency to the overlay itself without changing edge-to-edge feature flags.
            addBottomBarContainerHook("$PATCHES_PATH/theme/StatusBarPatch;->apply(Landroid/view/View;)V")

            // The status bar background view keeps the height of the hidden status bar
            // and is drawn over the top bars, making them invisible or clipped.
            StatusBarBackgroundShowFingerprint.matchOrNull(
                StatusBarBackgroundShowFingerprint.classFingerprint!!.originalClassDef
            )?.let {
                it.method.apply {
                    val index = it.instructionMatches.last().index
                    val viewRegister = getInstruction<FiveRegisterInstruction>(index).registerC

                    addInstruction(
                        index + 1,
                        "invoke-static { v$viewRegister }, $PATCHES_PATH/theme/StatusBarPatch;->hideStatusBarBackground(Landroid/view/View;)V"
                    )
                }
            }

            addBottomBarContainerHook("$EXTENSION_CLASS_DESCRIPTOR->setNavigationBarOpaque(Landroid/view/View;)V")

            // Keep the original translucent resources for player controls and apply the selected
            // status-bar translucency mode only to the status-bar color result.
            StatusBarColorFingerprint.method.apply {
                val statusBarColorHook =
                    "$THEME_EXTENSION_CLASS_DESCRIPTOR->getStatusBarColor(I)I"
                insertLiteralOverride(
                    getResourceId(COLOR, "yt_black_pure_opacity60"),
                    statusBarColorHook,
                )
                insertLiteralOverride(
                    getResourceId(COLOR, "yt_white1_opacity70"),
                    statusBarColorHook,
                )
            }

            // Transform the themed color before YouTube compares it with the current Window color.
            // Android 15+ also needs app-side paint because the system gesture area is transparent.
            val systemNavigationColor = SystemNavigationBarColorFingerprint.matchOrNull()
            if (systemNavigationColor != null) {
                val matches = systemNavigationColor.instructionMatches
                val colorRegister = matches[1].getInstruction<OneRegisterInstruction>().registerA
                val windowRegister = matches[2].getInstruction<FiveRegisterInstruction>().registerC
                val setter = matches.last().getInstruction<FiveRegisterInstruction>()

                if (setter.registerC == windowRegister && setter.registerD == colorRegister) {
                    val hook = "$EXTENSION_CLASS_DESCRIPTOR->getSystemNavigationBarColor(Landroid/view/Window;I)I"
                    systemNavigationColor.method.addInstructionsAtControlFlowLabel(
                        matches[2].index,
                        """
                            invoke-static { v$windowRegister, v$colorRegister }, $hook
                            move-result v$colorRegister
                        """,
                    )
                    settingArray += "SETTINGS: SYSTEM_NAVIGATION_BAR_TRANSLUCENCY"
                } else {
                    printWarn("System navigation bar translucency is not supported: unexpected window color registers.")
                }
            } else {
                printWarn("System navigation bar translucency is not supported: window color hook not found.")
            }

            if (is_20_46_or_greater && !is_20_31_or_greater) {
                // Feature interferes with translucent status bar and must be forced off.
                CollapsingToolbarLayoutFeatureFlagFingerprint.let {
                    it.method.insertLiteralOverride(
                        it.instructionMatches.first().index,
                        "$EXTENSION_CLASS_DESCRIPTOR->allowCollapsingToolbarLayout(Z)Z"
                    )
                }
            }

            settingArray += "PREFERENCE_CATEGORY: GENERAL_EXPERIMENTAL_FLAGS"
            settingArray += "SETTINGS: HIDE_STATUS_BAR"
            settingArray += "SETTINGS: FIX_STATUS_BAR_LAYOUT"
            settingArray += "SETTINGS: STATUS_BAR_TRANSLUCENCY"
            settingArray += "SETTINGS: NAVIGATION_BAR_STYLE"
            if (glassSupported) settingArray += "SETTINGS: NAVIGATION_BAR_GLASS"
        }

        // endregion

        // region patch for enable animations for navigation bar

        if (is_20_21_or_greater) {
            // YouTube 21.39 inlines the flag getter into its callers; override each inlined check.
            var animatedTabsHooked = true
            val animatedTabsMatch = AnimatedNavigationTabsFeatureFlagFingerprint.matchOrNull()
            if (animatedTabsMatch != null) {
                animatedTabsMatch.method.insertLiteralOverride(
                    animatedTabsMatch.instructionMatches.first().index,
                    "$EXTENSION_CLASS_DESCRIPTOR->useAnimatedNavigationButtons(Z)Z"
                )
            } else if (forEachInlinedFeatureFlagSite(45680008L) { literalIndex ->
                    insertLiteralOverride(
                        literalIndex,
                        "$EXTENSION_CLASS_DESCRIPTOR->useAnimatedNavigationButtons(Z)Z"
                    )
                } == 0
            ) {
                // The setting is not shown when it has no effect.
                printWarn("\"Enable navigation bar animations\" is not supported in this version. Use YouTube versions up to 21.39.")
                animatedTabsHooked = false
            }

            if (animatedTabsHooked) settingArray += "SETTINGS: ANIMATED_NAVIGATION_BAR"
        }

        // endregion

        // region patch for enable narrow navigation buttons

        arrayOf(
            PivotBarChangedFingerprint,
            PivotBarStyleFingerprint
        ).forEach { fingerprint ->
            fingerprint.method.apply {
                val targetIndex = fingerprint.instructionMatches.first().index + 1
                val register = getInstruction<OneRegisterInstruction>(targetIndex).registerA

                addInstructions(
                    targetIndex + 1, """
                        invoke-static {v$register}, $EXTENSION_CLASS_DESCRIPTOR->enableNarrowNavigationButton(Z)Z
                        move-result v$register
                        """
                )
            }
        }

        // endregion

        // region patch for hide navigation bar

        addBottomBarContainerHook("$EXTENSION_CLASS_DESCRIPTOR->hideNavigationBar(Landroid/view/View;)V")

        if (is_20_31_or_greater) {
            AutoHideNavigationBarFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->disableAutoHidingNavigationBar()Z
                    move-result v0
                    if-eqz v0, :show
                    return-void
                    :show
                    nop
                """
            )

            settingArray += "SETTINGS: DISABLE_AUTO_HIDE_NAVIGATION_BAR"
        }

        // endregion

        // region add optional navigation buttons

        if (is_20_05_or_greater) {
            PivotBarRendererFingerprint.let {
                it.method.apply {
                    val pivotBarItemRendererType =
                        it.instructionMatches[2].instruction.getReference<TypeReference>()!!.type
                    val constructorIndex = it.instructionMatches[3].index
                    val constructorReference =
                        getInstruction<ReferenceInstruction>(constructorIndex).reference as MethodReference
                    val constructorInstruction =
                        getInstruction<RegisterRangeInstruction>(constructorIndex)
                    val constructorStartRegister = constructorInstruction.startRegister
                    val constructorEndRegister =
                        constructorStartRegister + constructorInstruction.registerCount - 1
                    val messageLiteIndex = constructorReference.parameterTypes.indexOfFirst { parameterType ->
                        parameterType == "Lcom/google/protobuf/MessageLite;"
                    }
                    val messageLiteRegister = constructorStartRegister + messageLiteIndex + 1
                    val insertIndex = it.instructionMatches.last().index
                    // Constructor arguments remain needed by both clones, even if dead at the return.
                    // The protobuf parser uses a non-range invoke, so its inputs must be 4-bit registers.
                    val scratchRegisters = getFreeRegisterProvider(
                        insertIndex,
                        3,
                        (16 until implementation!!.registerCount).toList() +
                                (constructorStartRegister..constructorEndRegister).toList()
                    )
                    val backupRegister = scratchRegisters.getFreeRegister()
                    val protoRegister = scratchRegisters.getFreeRegister()
                    val bytesRegister = scratchRegisters.getFreeRegister()

                    addInstructionsAtControlFlowLabel(
                        insertIndex,
                        """
                        # Preserve the original renderer while cloning Home into additional tabs.
                        move-object/16 v$backupRegister, v$messageLiteRegister
                        invoke-static/range { v$messageLiteRegister .. v$messageLiteRegister }, $EXTENSION_CLASS_DESCRIPTOR->parseSettingsPivotBarItemRenderer(Lcom/google/protobuf/MessageLite;)[B
                        move-result-object v$bytesRegister
                        if-eqz v$bytesRegister, :ignore_settings

                        sget-object v$protoRegister, $pivotBarItemRendererType->a:$pivotBarItemRendererType
                        invoke-static { v$protoRegister, v$bytesRegister }, ${parseByteArrayMethodRef.get()!!}
                        move-result-object v$messageLiteRegister
                        check-cast v$messageLiteRegister, $pivotBarItemRendererType

                        new-instance v$constructorStartRegister, ${constructorReference.definingClass}
                        invoke-direct/range { v$constructorStartRegister .. v$constructorEndRegister }, $constructorReference
                        invoke-static/range { v$constructorStartRegister .. v$constructorStartRegister }, $EXTENSION_CLASS_DESCRIPTOR->setPivotBarSettingsRenderer(Ljava/lang/Object;)V
                        :ignore_settings

                        move-object/16 v$messageLiteRegister, v$backupRegister
                        invoke-static/range { v$messageLiteRegister .. v$messageLiteRegister }, $EXTENSION_CLASS_DESCRIPTOR->parseSearchPivotBarItemRenderer(Lcom/google/protobuf/MessageLite;)[B
                        move-result-object v$bytesRegister
                        if-eqz v$bytesRegister, :ignore_search

                        sget-object v$protoRegister, $pivotBarItemRendererType->a:$pivotBarItemRendererType
                        invoke-static { v$protoRegister, v$bytesRegister }, ${parseByteArrayMethodRef.get()!!}
                        move-result-object v$messageLiteRegister
                        check-cast v$messageLiteRegister, $pivotBarItemRendererType

                        new-instance v$constructorStartRegister, ${constructorReference.definingClass}
                        invoke-direct/range { v$constructorStartRegister .. v$constructorEndRegister }, $constructorReference
                        invoke-static/range { v$constructorStartRegister .. v$constructorStartRegister }, $EXTENSION_CLASS_DESCRIPTOR->setPivotBarSearchRenderer(Ljava/lang/Object;)V
                        :ignore_search

                        move-object/16 v$messageLiteRegister, v$backupRegister
                        invoke-static/range { v$messageLiteRegister .. v$messageLiteRegister }, $EXTENSION_CLASS_DESCRIPTOR->setPivotBarWatchLaterRenderer(Lcom/google/protobuf/MessageLite;)V
                        nop
                    """
                    )
                }
            }

            // Create the optional buttons from the icon-only Home renderer too.
            // The factory has already been modified above, so resolve its constructor again.
            PivotBarIconOnlyRendererFingerprint.clearMatch()
            PivotBarIconOnlyRendererFingerprint.matchOrNull()?.let {
                it.method.apply {
                    val constructorIndex = it.instructionMatches.last().index
                    val constructorReference =
                        getInstruction<ReferenceInstruction>(constructorIndex).reference as MethodReference
                    val constructorStartRegister =
                        getInstruction<RegisterRangeInstruction>(constructorIndex).startRegister
                    val messageLiteIndex = constructorReference.parameterTypes.indexOfFirst { parameterType ->
                        parameterType == "Lcom/google/protobuf/MessageLite;"
                    }
                    if (messageLiteIndex < 0) return@apply
                    val messageLiteRegister = constructorStartRegister + messageLiteIndex + 1

                    // The return of the button without a label is shared with other kinds of buttons.
                    addInstruction(
                        constructorIndex + 1,
                        "invoke-static/range { v$messageLiteRegister .. v$messageLiteRegister }, " +
                                "$EXTENSION_CLASS_DESCRIPTOR->createIconOnlyPivotBarItems(Lcom/google/protobuf/MessageLite;)V"
                    )
                }
            }

            implementPivotBarItemBuilder(WatchLaterPivotBarItemBuilderFingerprint)

            PivotBarRendererListFingerprint.let {
                it.method.apply {
                    val insertMatch = it.instructionMatches[2]
                    val insertIndex = insertMatch.index
                    val insertRegister =
                        getInstruction<TwoRegisterInstruction>(insertIndex).registerA

                    val protoListBuilderFingerprint = Fingerprint(
                        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
                        returnType = insertMatch.fieldReference.type,
                        parameters = listOf("Ljava/util/Collection;")
                    )
                    val protoListBuilderMethod = protoListBuilderFingerprint.method

                    addInstructions(
                        insertIndex,
                        """
                        invoke-static { v$insertRegister }, $EXTENSION_CLASS_DESCRIPTOR->getPivotBarRendererList(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$insertRegister
                        invoke-static { v$insertRegister }, $protoListBuilderMethod
                        move-result-object v$insertRegister
                    """
                    )
                    if (is_21_35_or_greater) {
                        // Add back the Subscriptions button, if the server moved it to a tab of Home.
                        // The proto is created with the method used for the navigation bar shown
                        // before the guide response is loaded, so the browse endpoint extension is set.
                        // Inserted at the same index as above, so the button is added before the Search
                        // and Settings buttons.
                        val iconType = PivotBarItemProtoFactoryFingerprint.method.parameterTypes[2].toString()
                        // Enum constant names are obfuscated, so the icon type is found by its value.
                        val iconTypeLookupMethod = Fingerprint(
                            definingClass = iconType,
                            returnType = iconType,
                            parameters = listOf("I"),
                            custom = { method, _ ->
                                AccessFlags.STATIC.isSet(method.accessFlags)
                            }
                        ).originalMethod

                        val pivotBarItemOptionalType = PivotBarRendererFingerprint.method.returnType
                        // Non range invoke instructions, so 4-bit registers are required.
                        val freeRegisters = getFreeRegisterProvider(insertIndex, 4,
                            (16 until implementation!!.registerCount).toList() + insertRegister)
                        val browseIdRegister = freeRegisters.getFreeRegister()
                        val labelRegister = freeRegisters.getFreeRegister()
                        val iconRegister = freeRegisters.getFreeRegister()
                        val iconOnlyRegister = freeRegisters.getFreeRegister()

                        check(listOf(browseIdRegister, labelRegister, iconRegister, iconOnlyRegister).all { it < 16 }) {
                            "Subscriptions factory requires four free 4-bit registers"
                        }

                        addInstructionsWithLabels(
                            insertIndex,
                            """
                                # Add the Subscriptions button, if the server removed it.
                                invoke-static { v$insertRegister }, $EXTENSION_SUBSCRIPTIONS_CLASS->needsSubscriptionsPivotBarItem(Ljava/util/List;)Z
                                move-result v$browseIdRegister
                                if-eqz v$browseIdRegister, :skip_subscriptions

                                const-string v$browseIdRegister, "FEsubscriptions"
                                invoke-static { }, $EXTENSION_SUBSCRIPTIONS_CLASS->getSubscriptionsLabel()Ljava/lang/String;
                                move-result-object v$labelRegister
                                invoke-static { }, $EXTENSION_SUBSCRIPTIONS_CLASS->getSubscriptionsIconType()I
                                move-result v$iconRegister
                                invoke-static { v$iconRegister }, $iconTypeLookupMethod
                                move-result-object v$iconRegister
                                const/4 v$iconOnlyRegister, 0x0
                                invoke-static { v$browseIdRegister, v$labelRegister, v$iconRegister, v$iconOnlyRegister }, ${PivotBarItemProtoFactoryFingerprint.method}
                                move-result-object v$browseIdRegister
                                invoke-static { v$browseIdRegister }, ${PivotBarRendererFingerprint.method}
                                move-result-object v$browseIdRegister
                                const/4 v$labelRegister, 0x0
                                invoke-virtual { v$browseIdRegister, v$labelRegister }, $pivotBarItemOptionalType->orElse(Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v$browseIdRegister

                                invoke-static { v$insertRegister, v$browseIdRegister }, $EXTENSION_SUBSCRIPTIONS_CLASS->addSubscriptionsPivotBarItem(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
                                move-result-object v$insertRegister
                                :skip_subscriptions
                                nop
                            """
                        )
                    }
                }
            }

            settingArray += "SETTINGS: ANIMATED_NAVIGATION_BAR"
        }

        // endregion

        //
        // Disable the A/B layout with Subscriptions as a tab of Home.
        //

        if (is_21_35_or_greater) {
            // Earlier targets do not use the toolbar tabs controlled by this setting.
            settingArray += "SETTINGS: DISABLE_TOOLBAR_NAVIGATION_TABS"

            // Allow the extension to read the proto of navigation bar items.
            PivotBarRendererFingerprint.classDef.apply {
                val messageLiteField = fields.first { field ->
                    field.type == "Lcom/google/protobuf/MessageLite;"
                }
                // The field can also be PivotBarIconOnlyItemRenderer or other renderers.
                val pivotBarItemRendererType = PivotBarRendererFingerprint.instructionMatches[2]
                    .instruction.getReference<TypeReference>()!!.type

                interfaces.add(EXTENSION_PIVOT_BAR_ITEM_INTERFACE)
                methods.add(
                    ImmutableMethod(
                        type,
                        "patch_getPivotBarItemRenderer",
                        listOf(),
                        "Lcom/google/protobuf/MessageLite;",
                        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                        null,
                        null,
                        MutableMethodImplementation(3),
                    ).toMutable().apply {
                        addInstructionsWithLabels(
                            0,
                            """
                                iget-object v0, p0, $messageLiteField
                                instance-of v1, v0, $pivotBarItemRendererType
                                if-nez v1, :return
                                const/4 v0, 0x0
                                :return
                                return-object v0
                            """
                        )
                    }
                )
            }

            // Show only the selected tab of the Home and Subscriptions feeds.
            // The tab protos are filtered instead of the browse response,
            // because the response would lose the proto extensions if it's parsed again.
            BrowseResponseTabsFingerprint.let {
                it.method.apply {
                    val streamIndex = it.instructionMatches[1].index
                    val tabsRegister = getInstruction<FiveRegisterInstruction>(streamIndex).registerC

                    addInstructions(
                        streamIndex,
                        """
                            invoke-static { v$tabsRegister }, $EXTENSION_SUBSCRIPTIONS_CLASS->filterBrowseTabs(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$tabsRegister
                        """
                    )
                }
            }

            OfflineNavigationBarSubscriptionsFeatureFlagFingerprint.let {
                it.method.insertLiteralOverride(
                    it.instructionMatches.first().index,
                    "$EXTENSION_SUBSCRIPTIONS_CLASS->hideOfflineSubscriptionsButton(Z)Z"
                )
            }
        } else {
            printWarn(
                "\"Disable toolbar navigation tabs\" is not supported in this version. " +
                    "Use YouTube 21.35 or later."
            )
        }

        //
        // Disable the A/B layout with navigation buttons without labels.
        //

        // Inserted at the start of the method after the other hooks of the method,
        // so the instruction indexes of their matches are still valid.
        PivotBarRendererFingerprint.method.apply {
            val pivotBarItemType = parameterTypes.first().toString()

            addInstructionsWithLabels(
                0,
                """
                    # The parameter register can be higher than 15.
                    invoke-static/range { p0 .. p0 }, $EXTENSION_SUBSCRIPTIONS_CLASS->convertIconOnlyPivotBarItem(Lcom/google/protobuf/MessageLite;)[B
                    move-result-object v0
                    if-eqz v0, :not_icon_only

                    # The endpoints are extensions, which are lost if parsed without the registry.
                    sget-object v1, $pivotBarItemType->a:$pivotBarItemType
                    invoke-static { }, Lcom/google/protobuf/ExtensionRegistryLite;->getGeneratedRegistry()Lcom/google/protobuf/ExtensionRegistryLite;
                    move-result-object v2
                    invoke-static { v1, v0, v2 }, ${parseByteArrayWithRegistryMethodRef.get()!!}
                    move-result-object p0
                    check-cast p0, $pivotBarItemType
                    :not_icon_only
                    nop
                """
            )
        }

        // region patch for hide navigation buttons

        // Swap Create and Notifications buttons
        addClientOSVersionHook(
            "patch_setClientOSNameByNavigationBarPatch",
            "$EXTENSION_CLASS_DESCRIPTOR->getOSName()Ljava/lang/String;",
            is_20_06_or_greater,
            true
        )

        TopBarRendererPrimaryFilterFingerprint.let {
            it.method.apply {
                val onClickListenerIndex = it.instructionMatches[3].index
                val onClickListenerRegister =
                    getInstruction<FiveRegisterInstruction>(onClickListenerIndex).registerC

                val copiedButtonRendererIndex = it.instructionMatches[4].index
                val copiedButtonRendererRegister =
                    getInstruction<OneRegisterInstruction>(copiedButtonRendererIndex).registerA

                addInstruction(
                    copiedButtonRendererIndex + 1,
                    "invoke-static { v$copiedButtonRendererRegister, v$onClickListenerRegister }, " +
                            "$EXTENSION_CLASS_DESCRIPTOR->setSearchBarOnClickListener" +
                            $$"(Lcom/google/protobuf/MessageLite;Landroid/view/View$OnClickListener;)V"
                )
            }
        }

        PivotBarBuilderFingerprint.method.apply {
            mapOf(
                newContentCount to "getContentCountId",
                newContentDot to "getContentDotId"
            ).forEach { (literal, methodName) ->
                val literalIndex = indexOfFirstLiteralInstructionOrThrow(literal)
                val viewIndex = indexOfFirstInstructionOrThrow(literalIndex - 1) {
                    opcode == Opcode.INVOKE_VIRTUAL &&
                            getReference<MethodReference>()?.name == "findViewById"
                }
                val viewInstruction = getInstruction<FiveRegisterInstruction>(viewIndex)

                replaceInstruction(
                    viewIndex,
                    "invoke-static {v${viewInstruction.registerC}, v${viewInstruction.registerD}}, " +
                            "$EXTENSION_CLASS_DESCRIPTOR->$methodName(Landroid/view/View;I)Landroid/view/View;"
                )
            }
        }

        ActionBarSearchResultsFingerprint.method.apply {
            val searchQueryId = indexOfFirstLiteralInstructionOrThrow(searchQuery)

            val castIndex = indexOfFirstInstructionOrThrow(searchQueryId) {
                opcode == Opcode.CHECK_CAST &&
                        getReference<TypeReference>()?.type == "Landroid/widget/TextView;"
            }

            val viewRegister = getInstruction<OneRegisterInstruction>(castIndex).registerA

            addInstruction(
                castIndex + 1,
                "invoke-static { v$viewRegister }, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->searchQueryViewLoaded(Landroid/widget/TextView;)V",
            )
        }

        // endregion

        // region patch for hide navigation label

        PivotBarSetTextFingerprint.method.apply {
            val targetIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_VIRTUAL &&
                        getReference<MethodReference>()?.name == "setText"
            }
            val targetRegister = getInstruction<FiveRegisterInstruction>(targetIndex).registerC

            addInstruction(
                targetIndex,
                "invoke-static {v$targetRegister}, $EXTENSION_CLASS_DESCRIPTOR->hideNavigationLabel(Landroid/widget/TextView;)V"
            )
        }

        // endregion

        // region fix for cairo notification icon

        /**
         * The Cairo navigation bar was widely rolled out in YouTube 19.28.42.
         *
         * Unlike Home, Shorts, and Subscriptions, which have Cairo icons,
         * Notifications does not have a Cairo icon.
         *
         * This led to an issue <a href="https://github.com/ReVanced/revanced-patches/issues/4046">revanced-patches#4046</a>,
         * Which was closed as not planned because it was a YouTube issue and not a ReVanced issue.
         *
         * It was not too hard to fix, so it was implemented as a patch.
         */
        if (is_19_28_or_greater && !is_20_28_or_greater) {
            val cairoNotificationEnumReference =
                with(ImageEnumConstructorFingerprint.method) {
                    val stringIndex =
                        indexOfFirstStringInstructionOrThrow(TAB_ACTIVITY_CAIRO_STRING)
                    val cairoNotificationEnumIndex = indexOfFirstInstructionOrThrow(stringIndex) {
                        opcode == Opcode.SPUT_OBJECT
                    }
                    getInstruction<ReferenceInstruction>(cairoNotificationEnumIndex).reference
                }

            SetEnumMapFingerprint.clearMatch()
            SetEnumMapFingerprint.method.apply {
                val enumMapIndex = SetEnumMapFingerprint.instructionMatches.last().index
                val (enumMapRegister, enumRegister) = getInstruction<FiveRegisterInstruction>(
                    enumMapIndex
                ).let {
                    Pair(it.registerC, it.registerD)
                }

                addInstructions(
                    enumMapIndex + 1, """
                        sget-object v$enumRegister, $cairoNotificationEnumReference
                        invoke-static {v$enumMapRegister, v$enumRegister}, $EXTENSION_CLASS_DESCRIPTOR->setCairoNotificationFilledIcon(Ljava/util/EnumMap;Ljava/lang/Enum;)V
                        """
                )
            }

            SetEnumMapSecondaryFingerprint.method.apply {
                val index = indexOfFirstLiteralInstructionOrThrow(ytOutlineLibrary)
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                addInstructions(
                    index + 1, """
                        invoke-static {v$register}, $EXTENSION_CLASS_DESCRIPTOR->getLibraryDrawableId(I)I
                        move-result v$register
                        """
                )
            }
        }

        if (is_20_05_or_greater) {
            val watchLaterIcon = WatchLaterIconEnumFingerprint.instructionMatches.last().getFieldAccessed()
            SetEnumMapFingerprint.clearMatch()
            if (SetEnumMapFingerprint.matchOrNull() == null) {
                hookNavigationIconMap(watchLaterIcon.toString(),
                    "$EXTENSION_CLASS_DESCRIPTOR->withWatchLaterSelectedIcon")
            } else SetEnumMapFingerprint.method.apply {
                val putIndex = SetEnumMapFingerprint.instructionMatches.last().index
                val mapRegister = getInstruction<FiveRegisterInstruction>(putIndex).registerC
                val insertIndex = putIndex + 1
                val iconRegister = findFreeRegister(insertIndex, mapRegister)
                addInstructions(
                    insertIndex,
                    """
                        sget-object v$iconRegister, $watchLaterIcon
                        invoke-static { v$mapRegister, v$iconRegister }, $EXTENSION_CLASS_DESCRIPTOR->setWatchLaterSelectedIcon(Ljava/util/EnumMap;Ljava/lang/Enum;)V
                    """
                )
            }
        }

        // endregion

        // Hook navigation button created, in order to hide them.
        hookNavigationButtonCreated(EXTENSION_CLASS_DESCRIPTOR)
        if (installAccountSwitcherShortcut()) {
            settingArray += "SETTINGS: ACCOUNT_SWITCHER_SHORTCUT"
        }

        // region add settings

        addPreference(settingArray, NAVIGATION_BAR_COMPONENTS)

        // endregion
    }
}
