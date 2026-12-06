/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireParameterIntact
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.extension.requireStub
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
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

/**
 * Pinterest's own pull-down on a pin, which its servers give only some accounts, and arrows on a
 * pin page for the pins before and after it (#48).
 */
@Suppress("unused")
val swipeToClosePinsPatch = bytecodePatch(
    name = SWIPE_PATCH,
    description = "Lets you close a pin you opened by pulling it down, a gesture Pinterest has built but only gives " +
        "some accounts, and can add arrows to a pin page for the pins before and after it. Back and the back arrow " +
        "work as before. Both start off. Turn them on in HushPinterest settings > Interface.",
) {
    category("Pin page")
    dependsOn(settingsPatch, pinterestExtensionPatch, experimentHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("swipeToClosePins")
        requireStatusMethod("pullToDismiss")
        requireStatusMethod("pinPageArrows")
        requireStub(PIN_PAGE_ARROWS, "pager")
        requireExperiment(SWIPE_PATCH, PULL_TO_DISMISS_EXPERIMENT)
        enableCapability("pullToDismiss")
        optionalTarget(SWIPE_PATCH, "Arrows on pin pages") { installPinPageArrows() }
        enableStatus("swipeToClosePins")
    }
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
