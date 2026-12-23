/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.freeLocalsAt
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import app.morphe.patches.tumblr.misc.extension.requireParameterIntact
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.timeline.COMPOSED_POST
import app.morphe.patches.tumblr.timeline.POST
import app.morphe.patches.tumblr.timeline.TIMELINE_CARD
import app.morphe.patches.tumblr.timeline.TIMELINE_FRAGMENT
import app.morphe.patches.tumblr.timeline.photoBridgePatch
import app.morphe.patches.tumblr.timeline.postBridgePatch
import app.morphe.patches.tumblr.timeline.postIdBridgePatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Download all photos"
private const val VIEW = "Landroid/view/View;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val STRING = "Ljava/lang/String;"
private const val STRINGS = "[Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val ARRAYS = "Lcom/tumblr/R\$array;"
private const val GET_STRINGS = "Landroid/content/res/Resources;->getStringArray(I)$STRINGS"
private const val PRESS_LOG = "Timeline: image long clicked"

internal const val PHOTO_PRESS = "$EXTENSION_PACKAGE/ui/PhotoPress;"
internal const val PHOTO_PRESS_HOOK = "$PHOTO_PRESS->pressed($VIEW$OBJECT)V"
internal const val PHOTO_CHOICES_HOOK = "$PHOTO_PRESS->choices($STRINGS$BUNDLE)$STRINGS"
internal const val PHOTO_PICKED_HOOK = "$PHOTO_PRESS->picked(I$BUNDLE)Z"
internal const val HUSH_BLOCK_POST = "$EXTENSION_PACKAGE/ui/HushBlockPost;"
/** The two lists the photo menu can show: a photo in a post, and one in a post you can open the page of. */
internal val PHOTO_MENU_LISTS = listOf("photo_dialog_list", "header_dialog_list")

/** Where one photo menu takes its list, and the method its tapped choice reaches. */
internal class PhotoMenuPlan(
    val choices: MutableMethod,
    val choicesAt: Int,
    val list: Int,
    val picked: MutableMethod,
    val scratch: Int,
)

/** The timeline's photo long press, how it reads its card's post, the block post's own getter and both menus. */
internal class PhotoPressPlan(
    val press: MutableMethod,
    val scratch: Int,
    val payload: String,
    val post: String,
    val menus: List<PhotoMenuPlan>,
)

/**
 * A long press on a photo in a post reaches `TimelineFragment.y`, which gets the photo and its card
 * and hands the photo to one of two menus. Each menu reads its choices from a list in Tumblr's
 * resources and passes them on with the arguments that come back with the tapped choice. The card's
 * payload goes to the extension first, the list goes through it on the way to the menu, and a tapped
 * choice is offered to it before Tumblr reads it. Everything Tumblr offers stays where it was.
 * Found by reading Tumblr 47.6.0.109 (2026-12-21): menus `ozj` and `i6e`.
 */
@Suppress("unused")
val downloadAllPhotosPatch = bytecodePatch(
    name = PATCH,
    description = "Adds a choice to the menu you get when you long-press a photo, to save every photo in the post at once." +
        " Can also save photos and videos to a folder you pick. Starts off." +
        " Turn it on in Tumblr settings > HushTumblr > Posts.",
    default = true,
) {
    category("Downloads")
    dependsOn(settingsPatch, tumblrExtensionPatch, postBridgePatch, postIdBridgePatch, photoBridgePatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("saveAllPhotos")
        requireStatusMethod("photoMenu")
        val plan = resolvePhotoPress()
        bridgeBlockPost(plan.post)
        plan.press.addInstructions(
            0,
            """
                invoke-virtual { p2 }, ${plan.payload}
                move-result-object v${plan.scratch}
                invoke-static { p1, v${plan.scratch} }, $PHOTO_PRESS_HOOK
            """,
        )
        plan.menus.forEach { menu ->
            menu.choices.addInstructions(
                menu.choicesAt,
                """
                    invoke-static { v${menu.list}, p3 }, $PHOTO_CHOICES_HOOK
                    move-result-object v${menu.list}
                """,
            )
            menu.picked.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1, p3 }, $PHOTO_PICKED_HOOK
                    move-result v${menu.scratch}
                    if-eqz v${menu.scratch}, :tumblr
                    return-void
                """,
                ExternalLabel("tumblr", menu.picked.getInstruction(0)),
            )
        }
        enableCapability("photoMenu")
        enableStatus("saveAllPhotos")
    }
}

/** Finds every piece and checks its shape, refusing with a reason before any edit. */
internal fun BytecodePatchContext.resolvePhotoPress(): PhotoPressPlan {
    listOf(PHOTO_PRESS_HOOK, PHOTO_CHOICES_HOOK, PHOTO_PICKED_HOOK).forEach { requireExtensionHook(PATCH, it) }

    val press = classDefBy(TIMELINE_FRAGMENT).methods
        .filter { !it.isStatic() && it.hasShape(listOf(VIEW, TIMELINE_CARD), "Z") && PRESS_LOG in it.strings() }
        .only(PATCH, "the timeline's photo long press")
    val payload = classDefBy(TIMELINE_CARD).methods
        .filter { !it.isStatic() && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.hasShape(emptyList(), "Lcom/tumblr/rumblr/model/Timelineable;") }
        .only(PATCH, "the card's getter for its post")

    // The press asks its own menu for a photo in a post, or makes the other one, which is built on it.
    val photoMenu = press.instructionList()
        .mapNotNull { it.methodRef() }
        .filter { it.name == "onLongClick" && it.hasShape(listOf(VIEW), "Z") }
        .map { it.definingClass }.distinct().only(PATCH, "the photo menu")
    val pageMenu = press.instructionList()
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }
        .filter { classDefByOrNull(it)?.superclass == photoMenu }
        .only(PATCH, "the photo menu for a post's page")

    return PhotoPressPlan(
        press = mutableOf(press),
        scratch = press.freeLocalsAt(PATCH, 0, 1).single(),
        payload = "$TIMELINE_CARD->${payload.name}()${payload.returnType}",
        post = blockPostGetter(),
        menus = listOf(photoMenu, pageMenu).zip(PHOTO_MENU_LISTS).map { (type, list) -> resolvePhotoMenu(classDefBy(type), list) },
    )
}

/** The block post's one public getter for the post it was made from. */
private fun BytecodePatchContext.blockPostGetter(): String {
    val face = classDefByOrNull(HUSH_BLOCK_POST)
    requireShape(
        PATCH,
        face != null && AccessFlags.INTERFACE.isSet(face.accessFlags) &&
            face.methods.singleOrNull()?.let { it.name == "hushBlockPost" && it.hasShape(emptyList(), OBJECT) } == true,
        "the extension's $HUSH_BLOCK_POST is missing or changed",
    )
    val post = classDefBy(COMPOSED_POST)
    requireShape(PATCH, HUSH_BLOCK_POST !in post.interfaces && post.methods.none { it.name == "hushBlockPost" }, "Tumblr's block post is already bridged")
    val getter = post.methods
        .filter { !it.isStatic() && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.hasShape(emptyList(), POST) }
        .only(PATCH, "the block post's getter for its post")
    return "$COMPOSED_POST->${getter.name}()$POST"
}

private fun BytecodePatchContext.bridgeBlockPost(getter: String) {
    val post = mutableClassDefBy(COMPOSED_POST)
    post.interfaces.add(HUSH_BLOCK_POST)
    post.addMethod(
        "hushBlockPost", returnType = OBJECT, smali = """
            invoke-virtual { p0 }, $getter
            move-result-object v0
            return-object v0
        """,
    )
}

private fun BytecodePatchContext.resolvePhotoMenu(menu: ClassDef, list: String): PhotoMenuPlan {
    val what = "the photo menu's $list"
    val choices = menu.methods.filter { method ->
        !method.isStatic() && method.parameterTypes.size == 3 && method.parameterTypes.last().toString() == BUNDLE &&
            method.instructionList().any { it.fieldRef()?.let { field -> field.definingClass == ARRAYS && field.name == list } == true }
    }.only(PATCH, what)
    val steps = choices.instructionList()
    val read = steps.indices.filter { steps[it].methodRef()?.toString() == GET_STRINGS }.only(PATCH, "$what, read once")
    requireShape(PATCH, steps.getOrNull(read + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT, "$what isn't kept")
    val kept = (steps[read + 1] as OneRegisterInstruction).registerA
    val at = read + 2
    requireShape(PATCH, !choices.isJumpTarget(at), "Tumblr's code jumps past $what")
    choices.requireParameterIntact(PATCH, 2, listOf(at))
    requireShape(PATCH, kept <= 15 && choices.parameterRegisterNumber(2) <= 15, "$what sits past v15")

    val picked = menu.methods
        .filter { !it.isStatic() && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.hasShape(listOf("I", STRING, BUNDLE), "V") }
        .only(PATCH, "the method a tapped choice in $what reaches")
    return PhotoMenuPlan(mutableOf(choices), at, kept, mutableOf(picked), picked.freeLocalsAt(PATCH, 0, 1).single())
}
