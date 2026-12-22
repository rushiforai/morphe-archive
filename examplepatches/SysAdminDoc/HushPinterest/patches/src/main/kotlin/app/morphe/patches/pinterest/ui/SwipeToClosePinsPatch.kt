/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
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
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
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

/** The extension class that tells a pin page's pager how many pins to keep ready on each side. */
internal const val LOAD_AHEAD = "$EXTENSION_PACKAGE/ui/LoadAhead;"

/** The library pager Pinterest's pin pager extends. Its class name stays; its members are renamed. */
internal const val VIEW_PAGER = "Landroidx/viewpager/widget/ViewPager;"

/** What the pager's offscreen page limit setter logs for a limit below one, which finds the setter. */
internal const val OFFSCREEN_LIMIT_LOG = "Requested offscreen page limit "

/** The extension class that lets a pin open with its neighbors where Pinterest would open it alone. */
internal const val SWIPE_PINS = "$EXTENSION_PACKAGE/ui/SwipePins;"

/** Pinterest's pin swipe test, and how the names of its groups without swiping end. */
private const val PIN_SWIPE_EXPERIMENT = "android_sba_pin_swipe_fragment"
private const val NO_SWIPE_GROUP = "_no_swipe"

// Pin pages open in MAIN_ACTIVITY, named once for the package in HidePopupBannersPatch.kt.
private val KEY_PARAMETERS = listOf("I", "Landroid/view/KeyEvent;")

/** A pin's own page in the pager. The full screen button asks it for its pin by name. */
internal const val PIN_PAGE = "Lcom/pinterest/feature/pin/closeup/view/OrganicPinCloseupFragment;"

/**
 * Pinterest's own pull-down on a pin, which its servers give only some accounts, arrows on a pin
 * page for the pins before and after it, volume buttons that change pins there and a button that
 * shows the pin's picture full screen (#48), more pins kept ready on each side of the open one, and
 * swiping between pins for accounts Pinterest opens them one at a time for (#67).
 */
@Suppress("unused")
val swipeToClosePinsPatch = patch(
    name = SWIPE_PATCH,
    description = "Lets you close a pin you opened by pulling it down, a gesture Pinterest has built but only gives " +
        "some accounts. It can also add arrows to a pin page for the pins before and after it, which you can drag " +
        "anywhere, and a button that shows the pin's picture full screen. The volume buttons can move to the next or " +
        "previous pin there, more pins can stay ready on each side so quick swipes don't wait, and swiping between pins " +
        "can come back for accounts Pinterest takes it from. Back and the back arrow work as before. All six start off. " +
        "Turn them on in HushPinterest settings > Interface.",
) {
    category("Pin page")
    dependsOn(settingsPatch, pinterestExtensionPatch, experimentHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("swipeToClosePins")
        requireStatusMethod("pullToDismiss")
        requireStatusMethod("pinPageArrows")
        requireStatusMethod("volumeKeys")
        requireStatusMethod("loadAhead")
        requireStatusMethod("swipeBetweenPins")
        requireStatusMethod("pinPageFullScreen")
        requireStub(PIN_PAGE_ARROWS, "pager")
        requireStub(VOLUME_KEYS, "down")
        requireStub(VOLUME_KEYS, "up")
        requireStub(LOAD_AHEAD, "limit")
        requireStub(SWIPE_PINS, "keep")
        requireExperiment(SWIPE_PATCH, PULL_TO_DISMISS_EXPERIMENT)
        enableCapability("pullToDismiss")
        var pinPages = emptyList<String>()
        optionalTarget(SWIPE_PATCH, "Arrows on pin pages") { pinPages = installPinPageArrows() }
        optionalTarget(SWIPE_PATCH, "Volume buttons change pins") { installVolumeKeys() }
        // A pin page's pager is known by the arrows' hook, so without it nothing would load ahead.
        optionalTarget(SWIPE_PATCH, "Load pins ahead") {
            if (pinPages.isEmpty()) throw PatchException("the pin pages' own hook is left out")
            installLoadAhead()
        }
        optionalTarget(SWIPE_PATCH, "Swipe between pins") { installSwipeBetweenPins() }
        // The button goes in with the arrows and reads the page in front by name, so it adds no hook.
        optionalTarget(SWIPE_PATCH, "Full screen button on pin pages") {
            if (pinPages.isEmpty()) throw PatchException("the pin pages' own hook is left out")
            pinPages.forEach { requireNamedGetter(it, "getActiveFragment") }
            requireNamedGetter(PIN_PAGE, "getPin")
            enableCapability("pinPageFullScreen")
        }
        enableStatus("swipeToClosePins")
    }
}

/**
 * The onKeyDown and onKeyUp Pinterest's main activity runs, each the nearest one at or above it
 * that has its own body, with the volume buttons' hook first thing in each. The hook answers the
 * key code to go on with, or -1 when a pin page took the key, and then the method returns true so
 * nothing else sees it, the volume included.
 */
private fun installVolumeKeys() {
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
        method.addInstructions(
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
private fun firstDeclared(start: String, name: String): Method {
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
 * The library pager's offscreen page limit setter, the one instance (int) void that logs a limit
 * below one, asks the extension first with the pager and the limit, and sets what it answers. The
 * extension raises it only for a pager the arrows' hook got from a pin page.
 */
private fun installLoadAhead() {
    val pager = classDefByOrNull(VIEW_PAGER) ?: throw PatchException("no $VIEW_PAGER")
    val setter = pager.methods.filter { method ->
        method.name != "<init>" && method.returnType == "V" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.map(CharSequence::toString) == listOf("I") && method.implementation != null &&
            method.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == OFFSCREEN_LIMIT_LOG }
    }.one("$VIEW_PAGER offscreen page limit setter")
    val method = mutable(setter)
    if ((method.implementation!!.instructions[0] as BuilderInstruction).location.labels.isNotEmpty()) {
        throw PatchException("${method.definingClass}->${method.name}: its first instruction is also a branch target")
    }
    method.requireThisIntact(SWIPE_PATCH, listOf(0))
    method.requireParameterIntact(SWIPE_PATCH, 0, listOf(0))
    method.addInstructions(
        0,
        """
            invoke-static/range { p0 .. p1 }, $LOAD_AHEAD->limit(Landroid/view/View;I)I
            move-result p1
        """,
    )
    enableCapability("loadAhead")
}

/**
 * Pinterest's check for opening a pin on a page of its own instead of in the pager with its
 * neighbors, the one that names the no-swipe groups. It says yes for an account made or back within
 * 28 days, for an ad, and for those groups. Right before the branch on the account the extension
 * gets that reason and then the group's, and each keeps its answer. The ad's reason stays Pinterest's.
 */
private fun installSwipeBetweenPins() {
    val check = methodsWithString(NO_SWIPE_GROUP).filter { method ->
        method.returnType == "Z" && !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameters().size == 1 &&
            PIN_SWIPE_EXPERIMENT in method.strings()
    }.one("the check for opening a pin alone")
    val method = mutable(check)
    val pin = method.parameters()
    val body = method.implementation!!.instructions.toList()

    fun register(at: Int) = (body[at] as OneRegisterInstruction).registerA

    /** The register of the answer the branch at [at] leads to, or null when it leads elsewhere. */
    fun answer(at: Int) = (body[at] as BuilderOffsetInstruction).target.location.index
        .takeIf { body.getOrNull(it)?.opcode == Opcode.RETURN }?.let(::register)

    val ad = body.indexOfLast {
        val called = (it as? ReferenceInstruction)?.reference as? MethodReference
        called?.returnType == "Z" && called.parameters() == pin
    }
    if (ad < 0 || body.getOrNull(ad + 1)?.opcode != Opcode.MOVE_RESULT || body.getOrNull(ad + 2)?.opcode != Opcode.IF_EQZ ||
        register(ad + 2) != register(ad + 1)
    ) throw PatchException("${method.definingClass}->${method.name}: no branch on whether the pin is an ad")
    val group = answer(ad + 2)
        ?: throw PatchException("${method.definingClass}->${method.name}: a pin that's no ad gets no answer of its own")
    val gate = (0 until ad).lastOrNull { body[it].opcode == Opcode.IF_NEZ && answer(it) != null }
        ?: throw PatchException("${method.definingClass}->${method.name}: no branch on the account's age")
    val account = register(gate)
    if (account == group || answer(gate) == group) {
        throw PatchException("${method.definingClass}->${method.name}: the account and its group share a register")
    }
    if ((body[gate] as BuilderInstruction).location.labels.isNotEmpty()) {
        throw PatchException("${method.definingClass}->${method.name}: the account's branch is also a branch target")
    }
    if ((gate..ad + 2).any { body[it].opcode.setsRegister() && (body[it] as? OneRegisterInstruction)?.registerA == group }) {
        throw PatchException("${method.definingClass}->${method.name}: v$group changes before it's the answer")
    }
    method.addInstructions(
        gate,
        """
            invoke-static/range { v$account .. v$account }, $SWIPE_PINS->keep(I)Z
            move-result v$account
            invoke-static/range { v$group .. v$group }, $SWIPE_PINS->keep(I)Z
            move-result v$group
        """,
    )
    enableCapability("swipeBetweenPins")
}

/** Refuses unless [start], or a class above it in the app, has a public [name]() that answers an object. */
private fun requireNamedGetter(start: String, name: String) {
    var type: String? = start
    while (type != null) {
        val owner = classDefByOrNull(type) ?: break
        val found = owner.methods.any {
            it.name == name && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        if (found) return
        type = owner.superclass
    }
    throw PatchException("$start has no public $name of its own or above it in the app")
}

/**
 * The view each pin pager screen builds, handed first thing to the arrows. Everything is found
 * before anything changes, so a build missing one screen gets no arrows at all. Answers the screens.
 */
private fun installPinPageArrows(): List<String> {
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
    return screens
}
