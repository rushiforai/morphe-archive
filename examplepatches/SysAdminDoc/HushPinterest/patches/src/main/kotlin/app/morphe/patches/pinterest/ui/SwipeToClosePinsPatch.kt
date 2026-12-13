/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireParameterIntact
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.extension.requireThisIntact
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val SWIPE_PATCH = "Swipe down to close pins"

/** The extension class that puts the arrows beside a pin page's pager. */
internal const val PIN_PAGE_ARROWS = "$EXTENSION_PACKAGE/ui/PinPageArrows;"

/**
 * The place a pin opened from a grid is shown. Its constructor names each screen class Pinterest's
 * pin pager may use (an older one and the one an experiment swaps in), and each holds the pager.
 */
internal const val PIN_PAGER_LOCATION = "Lcom/pinterest/closeup/screens/PinFeatureLocation\$PIN_PAGER;"

/** The extension class the volume buttons go to on a pin page. */
internal const val VOLUME_KEYS = "$EXTENSION_PACKAGE/ui/VolumeKeys;"

// Pin pages open in MAIN_ACTIVITY, named once for the package in HidePopupBannersPatch.kt.
private val KEY_PARAMETERS = listOf("I", "Landroid/view/KeyEvent;")

/**
 * Pinterest's own pull-down on a pin, which its servers give only some accounts, arrows on a pin
 * page for the pins before and after it, and volume buttons that change pins there (#48).
 */
@Suppress("unused")
val swipeToClosePinsPatch = bytecodePatch(
    name = SWIPE_PATCH,
    description = "Lets you close a pin you opened by pulling it down, a gesture Pinterest has built but only gives " +
        "some accounts. It can also add arrows to a pin page for the pins before and after it, which you can drag " +
        "anywhere, and let the volume buttons move to the next or previous pin there. Back and the back arrow work " +
        "as before. All three start off. Turn them on in HushPinterest settings > Interface.",
) {
    category("Pin page")
    dependsOn(settingsPatch, pinterestExtensionPatch, experimentHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("swipeToClosePins")
        requireStatusMethod("pullToDismiss")
        requireStatusMethod("pinPageArrows")
        requireStatusMethod("volumeKeys")
        requireStub(PIN_PAGE_ARROWS, "pager")
        requireStub(VOLUME_KEYS, "down")
        requireStub(VOLUME_KEYS, "up")
        requireExperiment(SWIPE_PATCH, PULL_TO_DISMISS_EXPERIMENT)
        enableCapability("pullToDismiss")
        optionalTarget(SWIPE_PATCH, "Arrows on pin pages") { installPinPageArrows() }
        optionalTarget(SWIPE_PATCH, "Volume buttons change pins") { installVolumeKeys() }
        enableStatus("swipeToClosePins")
    }
}

/**
 * The onKeyDown and onKeyUp Pinterest's main activity runs, each the nearest one at or above it
 * that has its own body, with the volume buttons' hook first thing in each. The hook answers the
 * key code to go on with, or -1 when a pin page took the key, and then the method returns true so
 * nothing else sees it, the volume included.
 */
private fun BytecodePatchContext.installVolumeKeys() {
    val hooks = listOf("onKeyDown" to "down", "onKeyUp" to "up").map { (name, hook) ->
        val method = mutable(firstDeclared(MAIN_ACTIVITY, name))
        if ((method.implementation!!.instructions[0] as BuilderInstruction).location.labels.isNotEmpty()) {
            throw PatchException("${method.definingClass}->$name: its first instruction is also a branch target")
        }
        method.requireThisIntact(SWIPE_PATCH, listOf(0))
        method.requireParameterIntact(SWIPE_PATCH, 0, listOf(0))
        method.requireParameterIntact(SWIPE_PATCH, 1, listOf(0))
        method to hook
    }
    hooks.forEach { (method, hook) ->
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p2 }, $VOLUME_KEYS->$hook(Landroid/app/Activity;ILandroid/view/KeyEvent;)I
                move-result p1
                if-gez p1, :hush_pinterest_key
                const/16 p1, 0x1
                return p1
            """,
            ExternalLabel("hush_pinterest_key", method.getInstruction(0)),
        )
    }
    enableCapability("volumeKeys")
}

/** The instance [name](int, KeyEvent) boolean that [start] runs: its own, or the nearest above it in the app. */
private fun BytecodePatchContext.firstDeclared(start: String, name: String): Method {
    var type: String? = start
    while (type != null) {
        val owner = classDefByOrNull(type) ?: break
        val method = owner.methods.singleOrNull {
            it.name == name && it.returnType == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameters() == KEY_PARAMETERS
        }
        if (method != null) {
            if (method.implementation == null) throw PatchException("$type->$name has no body")
            return method
        }
        type = owner.superclass
    }
    throw PatchException("$start has no $name of its own or above it in the app")
}

/**
 * The view each pin pager screen builds, handed first thing to the arrows. Everything is found
 * before anything changes, so a build missing one screen gets no arrows at all.
 */
private fun BytecodePatchContext.installPinPageArrows() {
    val location = classDefByOrNull(PIN_PAGER_LOCATION)
        ?: throw PatchException("no $PIN_PAGER_LOCATION")
    val screens = location.methods.filter { it.name == "<init>" }
        .flatMap { it.instructions() }
        .filter { it.opcode == Opcode.CONST_CLASS }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }
        .distinct()
    if (screens.isEmpty()) throw PatchException("$PIN_PAGER_LOCATION names no screen")
    val created = screens.map { screen ->
        val owner = classDefByOrNull(screen) ?: throw PatchException("no $screen")
        val method = owner.methods.filter {
            it.name == "onViewCreated" && it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                it.implementation != null
        }.one("$screen->onViewCreated")
        mutable(method)
    }
    created.forEach { method ->
        if ((method.implementation!!.instructions[0] as BuilderInstruction).location.labels.isNotEmpty()) {
            throw PatchException("${method.definingClass}->onViewCreated: its first instruction is also a branch target")
        }
        method.requireParameterIntact(SWIPE_PATCH, 0, listOf(0))
    }
    created.forEach { method ->
        method.addInstructions(0, "invoke-static/range { p1 .. p1 }, $PIN_PAGE_ARROWS->pager(Landroid/view/View;)V")
    }
    enableCapability("pinPageArrows")
}
