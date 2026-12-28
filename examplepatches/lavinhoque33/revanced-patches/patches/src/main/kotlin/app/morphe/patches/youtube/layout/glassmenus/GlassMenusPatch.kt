/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5107
 *
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-25.
 * Modified by lavinhoque33, 2026-11-29.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-12-05.
 * Written by lavinhoque33, 2026-11-24.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.youtube.layout.glassmenus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.drawable.drawableColorHookPatch
import app.morphe.patches.shared.layout.glassmenus.GLASS_MENUS_DESCRIPTION
import app.morphe.patches.shared.layout.glassmenus.GLASS_MENUS_EXTENSION
import app.morphe.patches.shared.layout.glassmenus.GLASS_MENUS_NAME
import app.morphe.patches.shared.layout.glassmenus.hasGlassMenusVersion
import app.morphe.patches.shared.layout.glassmenus.installGlassMenus
import app.morphe.patches.shared.mainactivity.injectOnCreateMethodCall
import app.morphe.patches.shared.mapping.ResourceType.ID
import app.morphe.patches.shared.mapping.ResourceType.LAYOUT
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.patches.shared.mapping.resourceMappingPatch
import app.morphe.patches.youtube.general.downloads.FeedPopupWindowFlyoutFingerprint
import app.morphe.patches.youtube.general.snackbar.BottomUiContainerFingerprint
import app.morphe.patches.youtube.general.snackbar.snackBarComponentsBytecodePatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.GENERAL_PATH
import app.morphe.patches.youtube.utils.extension.Constants.PATCHES_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.mainactivity.mainActivityResolvePatch
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val POPUP_WINDOW = "Landroid/widget/PopupWindow;"
private const val SHOW_POPUP = "$POPUP_WINDOW->showAtLocation(Landroid/view/View;III)V"
private const val LIST_POPUP_WINDOW = "Landroid/widget/ListPopupWindow;"
private const val LIST_POPUP_SHOW = "$LIST_POPUP_WINDOW->show()V"
private const val SHOW_AS_DROP_DOWN = "$POPUP_WINDOW->showAsDropDown(Landroid/view/View;III)V"
private const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"
private const val SNACK_BAR_EXTENSION = "$GENERAL_PATH/SnackBarPatch;"

private object AddToPlaylistViewFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(resourceLiteral(LAYOUT, "playlist_add_to_fragment")),
)

/**
 * The dropdown of the Shorts header and the menus anchored to a view are shown as a ListPopupWindow: its gravity
 * and anchor are set, and then it is shown. The sequence is small and close together in every version.
 */
private object ListPopupWindowShowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(smali = "$LIST_POPUP_WINDOW->setDropDownGravity(I)V"),
        methodCall(smali = "$LIST_POPUP_WINDOW->setAnchorView(Landroid/view/View;)V", location = MatchAfterWithin(5)),
        methodCall(smali = "$LIST_POPUP_WINDOW->show()V", location = MatchAfterWithin(5)),
    ),
)

/**
 * The Sort button of the comments (Shorts and regular videos) opens an AppCompat list popup. That class is shared by
 * spinners and other menus, so only the Sort button's click handler is found, by the anchor model it reads, the
 * view tag read for it and the top-end gravity it gives the popup.
 */
private object SortCommentsClickFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        resourceLiteral(ID, "sort_menu_anchor_model"),
        methodCall(name = "getTag", parameters = listOf("I")),
        literal(0x800035L),
    ),
)

private object PlayerGearControllerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "I", "Ljava/util/Set;"),
    filters = listOf(
        methodCall(parameters = listOf("L", "Lcom/google/protobuf/MessageLite;"), returnType = "V"),
        literal(400L), // The Gear fragment's large-form width in dp.
        methodCall(name = "getSupportFragmentManager", parameters = emptyList()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("L", "Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterWithin(3),
        ),
    ),
)

private object SheetContentViewFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_DIRECT, definingClass = FRAME_LAYOUT, name = "<init>"),
        // The window insets listener is set with a static helper in 21.49+, so it is not matched.
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = FRAME_LAYOUT,
            name = "addView",
            parameters = listOf("Landroid/view/View;"),
        ),
        opcode(Opcode.RETURN_OBJECT),
    ),
)

/**
 * The player's Gear, Quality, Playback speed and Captions action sheets extend one fragment base, which builds
 * the rounded panel inside a FrameLayout host and returns that host. The Gear fragment leads to it, and the
 * hook then marks every landscape sheet built there; each one still has to pass the extension's panel checks.
 */
private fun BytecodePatchContext.hookLandscapePlayerSheets() {
    val controller = PlayerGearControllerFingerprint.matchAllOrNull()?.singleOrNull()
    // The Gear fragment is the one created before its arguments are set. The call that shows it has the class
    // that declares the method in 21.49+, which is not the Gear fragment.
    val gearFragment = controller?.let {
        val setArguments = it.instructionMatches.first().index
        (setArguments - 1 downTo maxOf(0, setArguments - 4)).firstNotNullOfOrNull { index ->
            val instruction = it.method.getInstruction(index)
            instruction.getReference<MethodReference>()?.takeIf { reference ->
                instruction.opcode == Opcode.INVOKE_DIRECT && reference.name == "<init>" &&
                    reference.parameterTypes.isEmpty()
            }?.definingClass
        }
    }
    val ancestors = generateSequence(gearFragment?.let(::classDefByOrNull)) { classDef ->
        classDef.superclass?.let(::classDefByOrNull)
    }
    val content = ancestors.firstNotNullOfOrNull { SheetContentViewFingerprint.matchOrNull(it) }
    if (content == null) {
        printWarn("Glass menus: landscape player sheet hook is unavailable; keeping their existing presentation.")
        return
    }

    val returnIndex = content.instructionMatches.last().index
    val register = content.method.getInstruction<OneRegisterInstruction>(returnIndex).registerA
    content.method.addInstructionsAtControlFlowLabel(
        returnIndex,
        "invoke-static/range {v$register .. v$register}, " +
            "$GLASS_MENUS_EXTENSION->markLandscapePlayerSheetView(Landroid/view/View;)V",
    )
}

/**
 * Every snack bar goes through the bottom UI container's show method, which adds the new view to the container.
 * The extension receives the view right after that, attached to the window and before its first traversal.
 * The container's fingerprint comes from the Snack bar components patch, a dependency, whose theme hooks also make
 * the snack bars follow the app theme, as the glass needs.
 */
private fun BytecodePatchContext.hookSnackbars() {
    val show = BottomUiContainerFingerprint.method
    val addViewIndex = show.indexOfFirstInstructionOrThrow {
        getReference<MethodReference>()?.toString()?.endsWith("->addView(Landroid/view/View;)V") == true
    }

    show.addInstruction(
        addViewIndex + 1,
        "invoke-static {p1}, $SNACK_BAR_EXTENSION->onSnackBarAdded(Landroid/view/View;)V",
    )
}

/** The register that holds the receiver of an invoke-virtual call, in its five-register or range form. */
private fun Instruction.receiverRegister(): Int = when (this) {
    is FiveRegisterInstruction -> registerC
    is RegisterRangeInstruction -> startRegister
    else -> error("Unsupported invocation $opcode")
}

/**
 * The extension receives each list popup right after it is shown, when its list and the window around it exist but
 * the first traversal has not drawn. A version that has no such call keeps its dropdown menus unchanged.
 */
private fun BytecodePatchContext.hookListPopupWindows() {
    val popups = ListPopupWindowShowFingerprint.matchAllOrNull().orEmpty()
    if (popups.isEmpty()) {
        return printWarn("Glass menus: list popup hook is unavailable; dropdown menus are unchanged.")
    }

    popups.forEach { match ->
        val method = match.method
        // The fingerprint reports the first show call of a method, and a method can show its popup at several
        // places. The calls are handled from the last to the first, so an inserted call moves none still to come.
        val showIndices = method.findInstructionIndicesReversedOrThrow {
            getReference<MethodReference>()?.toString() == LIST_POPUP_SHOW
        }

        showIndices.forEach { showIndex ->
            val popupRegister = method.getInstruction(showIndex).receiverRegister()

            method.addInstruction(
                showIndex + 1,
                "invoke-static/range {v$popupRegister .. v$popupRegister}, " +
                    "$GLASS_MENUS_EXTENSION->onListPopupWindow($LIST_POPUP_WINDOW)V",
            )
        }
    }
}

/** Where the Sort button's click handler shows its popup, and the field of the popup class that holds the popup. */
private class SortPopupShow(val callIndex: Int, val popupField: FieldReference)

/**
 * The PopupWindow field of the class a no-argument call shows its popup from, or null when the call shows none.
 * The class is the one of the call, whose method shows the popup window as a dropdown.
 */
private fun BytecodePatchContext.popupFieldShownBy(call: MethodReference): FieldReference? {
    val body = classDefByOrNull(call.definingClass)?.methods
        ?.firstOrNull { it.name == call.name && it.parameterTypes.isEmpty() }
        ?.implementation?.instructions ?: return null

    if (body.none { it.getReference<MethodReference>()?.toString() == SHOW_AS_DROP_DOWN }) return null

    return body.mapNotNull { it.getReference<FieldReference>() }
        .filter { it.definingClass == call.definingClass && it.type == POPUP_WINDOW }
        .distinctBy { it.name }
        .singleOrNull()
}

private fun BytecodePatchContext.findSortPopupShow(click: Method): SortPopupShow? {
    click.implementation!!.instructions.forEachIndexed { index, instruction ->
        val call = instruction.getReference<MethodReference>() ?: return@forEachIndexed
        if (call.returnType != "V" || call.parameterTypes.isNotEmpty()) return@forEachIndexed

        val popupField = popupFieldShownBy(call)
        if (popupField != null) return SortPopupShow(index, popupField)
    }

    return null
}

/**
 * The extension receives the Sort comments popup right after the click handler shows it. The handler is the only
 * place hooked: the AppCompat popup class is shared with menus that stay unchanged. The popup window is read from
 * the field of the class that shows it, found by its type.
 */
private fun BytecodePatchContext.hookSortCommentsPopup() {
    val click = SortCommentsClickFingerprint.matchAllOrNull()?.singleOrNull()?.method
    val show = click?.let(::findSortPopupShow)
    if (click == null || show == null) {
        return printWarn("Glass menus: Sort comments popup hook is unavailable; the popup is unchanged.")
    }

    val receiver = click.getInstruction(show.callIndex).receiverRegister()
    val scratch = click.findFreeRegister(show.callIndex + 1, receiver)
    check(maxOf(receiver, scratch) < 16)

    click.addInstructions(
        show.callIndex + 1,
        """
            iget-object v$scratch, v$receiver, ${show.popupField}
            invoke-static {v$scratch}, $GLASS_MENUS_EXTENSION->onMenuPopupWindow($POPUP_WINDOW)V
        """,
    )
}

@Suppress("unused")
val glassMenusPatch = bytecodePatch(GLASS_MENUS_NAME, GLASS_MENUS_DESCRIPTION) {
    compatibleWith(COMPATIBILITY_YOUTUBE)
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        drawableColorHookPatch,
        resourceMappingPatch,
        snackBarComponentsBytecodePatch,
        mainActivityResolvePatch,
    )

    execute {
        if (!hasGlassMenusVersion(COMPATIBILITY_YOUTUBE)) return@execute

        val playlist = AddToPlaylistViewFingerprint.matchAllOrNull()?.singleOrNull()?.method
        if (playlist == null) {
            return@execute printWarn("Glass menus: Save to playlist view hook is unavailable; menus are unchanged.")
        }

        // Reuse the feed flyout match but exclude methods that only dismiss an existing popup.
        // The stock call builds the popup wrapper synchronously, before the first traversal.
        val popups = FeedPopupWindowFlyoutFingerprint.matchAllOrNull().orEmpty().mapNotNull { match ->
            val method = match.method
            val displayIndex = method.implementation!!.instructions.indexOfFirst {
                it.getReference<MethodReference>()?.toString() == SHOW_POPUP
            }
            if (displayIndex < 0) null else method to displayIndex
        }
        if (popups.isEmpty()) {
            return@execute printWarn("Glass menus: popup window hook is unavailable; menus are unchanged.")
        }
        if (!installGlassMenus()) return@execute

        injectOnCreateMethodCall("$PATCHES_PATH/liquidglass/LiquidGlassMenus;", "initialize")

        popups.forEach { (method, index) ->
            val register = method.getInstruction<FiveRegisterInstruction>(index).registerC
            method.addInstruction(
                index + 1,
                "invoke-static/range {v$register .. v$register}, $GLASS_MENUS_EXTENSION->onPopupWindow($POPUP_WINDOW)V",
            )
        }

        playlist.findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT).forEach { index ->
            val register = playlist.getInstruction<OneRegisterInstruction>(index).registerA
            playlist.addInstructionsAtControlFlowLabel(
                index,
                "invoke-static/range {v$register .. v$register}, " +
                    "$GLASS_MENUS_EXTENSION->onAddToPlaylistView(Landroid/view/View;)V",
            )
        }

        hookLandscapePlayerSheets()
        hookSnackbars()
        hookListPopupWindows()
        hookSortCommentsPopup()

        addPreference(arrayOf("PREFERENCE_SCREEN: GENERAL", "SETTINGS: GLASS_MENUS"))
    }
}
