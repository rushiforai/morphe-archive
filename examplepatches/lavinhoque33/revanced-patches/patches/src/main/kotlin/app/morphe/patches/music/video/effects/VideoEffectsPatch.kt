/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.patches.music.video.effects

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.patch.PatchList.VIDEO_EFFECTS
import app.morphe.patches.music.utils.playservice.is_9_15_or_greater
import app.morphe.patches.music.utils.playservice.versionCheckPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addCustomPreference
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.video.information.videoIdHook
import app.morphe.patches.music.video.information.videoInformationPatch
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.shared.misc.fix.proto.parseByteArrayMethodRef
import app.morphe.patches.shared.misc.fix.proto.protoDefaultInstanceFingerprint
import app.morphe.patches.shared.misc.videoeffects.VIDEO_EFFECTS_EXTENSION_CLASS
import app.morphe.patches.shared.misc.videoeffects.addVideoEffectsHooks
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.copyResources
import app.morphe.util.findFreeRegister
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/music/patches/VideoEffectMenuPatch;"

private const val ADD_MENU_ITEM_METHOD =
    "$EXTENSION_CLASS->addVideoEffectMenuItem(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;"

private const val VIDEO_EFFECT_LIST_PREFERENCE =
    "app.morphe.extension.shared.settings.preference.VideoEffectListPreference"

private const val VIDEO_EFFECT_EDITOR_PREFERENCE =
    "app.morphe.extension.shared.settings.preference.VideoEffectCustomEffectsPreference"

/** The highest register an `invoke-static { vN }` instruction can use. */
private const val MAX_INVOKE_REGISTER = 15

/**
 * A part of the player menu that the app version does not have.
 */
private class MissingMenuPart(part: String) : Exception(part)

private fun <T : Any> T?.orMissing(part: String): T = this ?: throw MissingMenuPart(part)

private fun requireMenuPart(condition: Boolean, part: String) {
    if (!condition) throw MissingMenuPart(part)
}

/**
 * A return of the method that creates the app items of the player menu, with the register of the returned items.
 */
private class ItemsReturn(
    val index: Int,
    val register: Int
)

/**
 * All the places in the app that add the video effect item to the player menu and handle its click.
 * Found before the app is changed, as the app is only changed if all of them exist.
 */
private class PlayerMenuHooks(
    val appItems: Match,
    val appItemsReturns: List<ItemsReturn>,
    val menuItemDefaultInstance: FieldReference,
    val parseMenuItem: MutableMethod,
    val itemClick: Match,
    val clickItemField: FieldReference,
    val clickRegister: Int
)

private fun Method.instructionAt(index: Int) = implementation!!.instructions.elementAt(index)

private fun BytecodePatchContext.findPlayerMenuHooks(): PlayerMenuHooks {
    val appItems = PlayerMenuAppItemsFingerprint.matchOrNull().orMissing("app items method")
    val menuItemType = appItems.instructionMatches.last().methodReference.returnType
    val menuItemDefaultInstance = protoDefaultInstanceFingerprint(menuItemType).matchOrNull()
        .orMissing("menu item default instance")
        .instructionMatches.first().fieldReference

    val appItemsReturns = appItems.originalMethod.findInstructionIndicesReversed(Opcode.RETURN_OBJECT)
        .map { index ->
            val returnInstruction = appItems.originalMethod.instructionAt(index) as OneRegisterInstruction
            ItemsReturn(index, returnInstruction.registerA)
        }
    requireMenuPart(appItemsReturns.isNotEmpty(), "app items return")
    requireMenuPart(appItemsReturns.all { it.register <= MAX_INVOKE_REGISTER }, "app items return registers")

    val parseMenuItem = parseByteArrayMethodRef.get().orMissing("proto parser")

    val itemClick = MenuItemClickFingerprint.matchOrNull().orMissing("menu item click method")
    val clickItemField = itemClick.instructionMatches.first().fieldReference
    val clickRegister = findClickRegister(itemClick.originalMethod)

    return PlayerMenuHooks(
        appItems,
        appItemsReturns,
        menuItemDefaultInstance,
        parseMenuItem,
        itemClick,
        clickItemField,
        clickRegister
    )
}

/**
 * @return A register to read the menu item of the clicked view into,
 * which the click method writes to before it reads from it.
 */
private fun findClickRegister(clickMethod: Method): Int {
    val register = try {
        clickMethod.findFreeRegister(0)
    } catch (_: IllegalArgumentException) {
        throw MissingMenuPart("free register in the menu item click")
    }
    requireMenuPart(register <= MAX_INVOKE_REGISTER, "menu item click register")

    return register
}

/**
 * Builds the method that adds the video effect item to the items that the app adds to the player menu.
 * It returns the items that it gets if the extension has no item to add.
 *
 * @param definingClass The class of the method that creates the items.
 * @param menuItemDefaultInstance The default instance of the menu item type of the app.
 * @param parseMenuItem The method that parses a menu item from bytes.
 */
internal fun buildAddVideoEffectMenuItemMethod(
    definingClass: String,
    menuItemDefaultInstance: String,
    parseMenuItem: String
): MutableMethod = ImmutableMethod(
    definingClass,
    "patch_addVideoEffectMenuItem",
    listOf(ImmutableMethodParameter("Ljava/util/List;", null, null)),
    "Ljava/util/List;",
    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
    null,
    null,
    MutableMethodImplementation(3),
).toMutable().apply {
    addInstructionsWithLabels(
        0,
        """
            invoke-static { p0 }, $EXTENSION_CLASS->getVideoEffectMenuItem(Ljava/util/List;)[B
            move-result-object v0
            if-eqz v0, :no_item
            sget-object v1, $menuItemDefaultInstance
            invoke-static { v1, v0 }, $parseMenuItem
            move-result-object v0
            invoke-static { p0, v0 }, $ADD_MENU_ITEM_METHOD
            move-result-object p0
            :no_item
            return-object p0
        """
    )
}

/**
 * Adds the video effect item after the Quality item, which the app adds only while a video plays.
 */
private fun PlayerMenuHooks.addVideoEffectMenuItemHook() {
    val addMenuItemMethod = buildAddVideoEffectMenuItemMethod(
        appItems.classDef.type,
        menuItemDefaultInstance.toString(),
        parseMenuItem.toString()
    )
    appItems.classDef.methods.add(addMenuItemMethod)

    // Highest index first, so the indices of the others stay the same.
    appItems.method.apply {
        appItemsReturns.forEach { itemsReturn ->
            // A branch can jump to the return, so the code goes at the label of the return.
            addInstructionsAtControlFlowLabel(
                itemsReturn.index,
                """
                    invoke-static { v${itemsReturn.register} }, $addMenuItemMethod
                    move-result-object v${itemsReturn.register}
                """
            )
        }
    }
}

/**
 * The item has no command, so the app only closes the menu when it is clicked.
 */
private fun PlayerMenuHooks.addMenuItemClickHook() {
    itemClick.method.addInstructions(
        0,
        """
            iget-object v$clickRegister, p0, $clickItemField
            invoke-static { v$clickRegister }, $EXTENSION_CLASS->onMenuItemClick(Ljava/lang/Object;)V
        """
    )
}

private val videoEffectsResourcePatch = resourcePatch {
    dependsOn(settingsPatch)

    execute {
        copyResources(
            "shared/videoeffects",
            ResourceGroup(
                "drawable",
                "morphe_ic_video_effect_delete.xml",
            ),
        )
    }
}

@Suppress("unused")
val videoEffectsPatch = bytecodePatch(
    VIDEO_EFFECTS.title,
    VIDEO_EFFECTS.summary,
) {
    dependsOn(
        videoEffectsResourcePatch,
        sharedExtensionPatch,
        settingsPatch,
        versionCheckPatch,
        videoInformationPatch,
        fixProtoLibraryPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    execute {
        // The OpenGL video renderer and the Quality item of the player menu are in YouTube Music 9.15 and newer.
        if (!is_9_15_or_greater) {
            printWarn("Video effects: this patch needs YouTube Music 9.15 or newer. Skipping it.")
            return@execute
        }

        // The app is left unchanged if any part of its player menu or video renderer is not found.
        val menuHooks = try {
            findPlayerMenuHooks()
        } catch (missing: MissingMenuPart) {
            printWarn("Video effects: the player menu has no ${missing.message}. Skipping it.")
            return@execute
        }

        val missingPart = addVideoEffectsHooks { methodDescriptor -> videoIdHook(methodDescriptor) }
        if (missingPart != null) {
            printWarn("Video effects: the video renderer has no $missingPart. Skipping it.")
            return@execute
        }

        menuHooks.addVideoEffectMenuItemHook()
        menuHooks.addMenuItemClickHook()

        setExtensionIsPatchIncluded(VIDEO_EFFECTS_EXTENSION_CLASS)

        addCustomPreference(
            CategoryType.VIDEO,
            "morphe_video_effect",
            VIDEO_EFFECT_LIST_PREFERENCE,
            setSummary = false,
        )
        addCustomPreference(
            CategoryType.VIDEO,
            "morphe_video_effects_custom_editor",
            VIDEO_EFFECT_EDITOR_PREFERENCE,
        )
        addSwitchPreference(CategoryType.VIDEO, "morphe_music_video_effect_menu", "true")

        updatePatchStatus(VIDEO_EFFECTS)
    }
}
