/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.smartlife

import app.fakh.patches.shared.register
import app.fakh.patches.smartlife.shared.Constants.COMPATIBILITY_BARDI
import app.fakh.patches.smartlife.shared.Constants.COMPATIBILITY_KRISBOW
import app.fakh.patches.smartlife.shared.Constants.COMPATIBILITY_SMARTLIFE
import app.fakh.patches.smartlife.shared.Constants.COMPATIBILITY_TUYA_SMART
import app.fakh.patches.smartlife.shared.Constants.HIDE_TAB_LABELS
import app.fakh.patches.smartlife.shared.Constants.LIQUID_GLASS
import app.fakh.patches.smartlife.shared.Constants.SWIPE_TABS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

/** The Liquid Glass switch in Settings, which turns the glass bar and the glass cards on and off. */
private val liquidGlassSwitchPatch = patch {
    execute {
        register(LIQUID_GLASS)
    }
}

/** The Hide tab labels switch in Settings, which hides the text under the icons of the glass bar. */
private val hideTabLabelsSwitchPatch = patch {
    execute {
        register(HIDE_TAB_LABELS)
    }
}

/**
 * The home screen's root, whose window insets listener pads its bottom by the system bars' height. The listener is
 * the class's own static method in older SDKs and an R8 synthetic lambda in newer ones, so it is found by its call.
 */
private const val ROOT_LAYOUT = "Lcom/thingclips/smart/hometab/InterceptFitSystemFrameLayout;"

/**
 * `ThingFragmentTabHost.a(ViewGroup, View, Fragment, boolean, boolean)`: adds one tab to the bottom bar. The tab
 * widget exists only after the host's setup, so the capsule goes in here instead of when the host is attached. Found
 * by its parameters, since R8 renames the method.
 */
private object AddTabFingerprint : Fingerprint(
    definingClass = "Lcom/thingclips/smart/hometab/ThingFragmentTabHost;",
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;", "Landroid/view/View;", "Landroidx/fragment/app/Fragment;", "Z", "Z"),
)

/**
 * The tab bar is 50 dp tall in the app's layouts and in the theme that sets its height on every layout, so a taller
 * bar has to come from the dimension. The glass capsule gets the room, and the page runs on behind it.
 */
private val tallerTabBarPatch = patch {
    execute {
        document("res/values/dimens.xml").use { dimens ->
            val nodes = dimens.getElementsByTagName("dimen")
            (0 until nodes.length).map { nodes.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == "thing_appshell_tab_height" }
                ?.textContent = "56.0dp"
        }
    }
}

@Suppress("unused")
val glassNavigationBarPatch = patch(
    name = "Glass navigation bar",
    description = "Draws the navigation bar as a floating, translucent capsule with a sliding selection pill, " +
        "in the app's own colors. Slide a finger along it to switch tabs.",
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE, COMPATIBILITY_TUYA_SMART, COMPATIBILITY_BARDI, COMPATIBILITY_KRISBOW)
    category("Theme")
    extendWith("extensions/extension.mpe")
    dependsOn(liquidGlassSwitchPatch, hideTabLabelsSwitchPatch, tallerTabBarPatch, settingsSwitchesPatch)

    execute {
        val method = AddTabFingerprint.method
        val returns = method.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        if (returns.isEmpty()) throw PatchException("Smart Life: the add-tab method has no return")
        // From the last return up, so the earlier indexes stay valid. p0 is only read.
        returns.reversed().forEach {
            method.addInstructions(
                it,
                "invoke-static { p0 }, Lapp/fakh/extension/smartlife/GlassNavigationBar;->install(Landroid/widget/TabHost;)V",
            )
        }

        // The root's bottom padding leaves a strip of its background under the bar; the bottom it pads goes through
        // rootBottom, which drops it while the pages reach under the bar.
        fun pads(instruction: Instruction) = instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            ((instruction as ReferenceInstruction).reference as MethodReference).name == "setPadding"
        // R8 binds the call to View.setPadding, so the listener is the method that pads and names the root's class.
        fun listener(method: Method) = method.implementation?.instructions?.let { instructions ->
            instructions.any(::pads) && (method.definingClass == ROOT_LAYOUT || ROOT_LAYOUT in method.parameterTypes ||
                instructions.any {
                    val reference = (it as? ReferenceInstruction)?.reference
                    reference?.toString() == ROOT_LAYOUT || (reference as? FieldReference)?.let { field ->
                        field.type == ROOT_LAYOUT || field.definingClass == ROOT_LAYOUT
                    } == true
                })
        } == true
        var pads = 0
        classDefForEach { classDef ->
            if (classDef.methods.none(::listener)) return@classDefForEach
            mutableClassDefBy(classDef).methods.filter(::listener).forEach { method ->
                val instructions = method.implementation!!.instructions.toList()
                // From the last call up, so the earlier indexes stay valid.
                instructions.indices.filter { pads(instructions[it]) }.reversed().forEach { index ->
                    pads++
                    val bottom = (instructions[index] as FiveRegisterInstruction).registerG
                    method.addInstructions(
                        index,
                        """
                            invoke-static { v$bottom }, Lapp/fakh/extension/smartlife/GlassNavigationBar;->rootBottom(I)I
                            move-result v$bottom
                        """,
                    )
                }
            }
        }
        if (pads != 1) throw PatchException("Smart Life: expected one root padding call, found $pads")

        // The home theme sets the bottom margin of the tab content to the bar's height on every frame; the transformer
        // that does it is a named Kotlin class. Apps whose theme has none keep the room above the bar.
        classDefForEach { classDef ->
            if (classDef.type != "Lcom/thingclips/smart/home/theme/transformer/TabContentTransformer;") return@classDefForEach
            val transform = mutableClassDefBy(classDef).methods.single {
                it.name == "transform" && it.returnType == "Ljava/lang/Integer;"
            }
            transform.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
                .reversed()
                .forEach { (index, register) ->
                    transform.addInstructions(
                        index,
                        """
                            invoke-static { v$register }, Lapp/fakh/extension/smartlife/GlassNavigationBar;->tabContentMargin(Ljava/lang/Integer;)Ljava/lang/Integer;
                            move-result-object v$register
                        """,
                    )
                }
        }

        // The home theme also sets a list's bottom padding on every frame, through this holder.
        classDefForEach { classDef ->
            if (classDef.type != "Lcom/thingclips/smart/home/theme/transformer/BottomPaddingHolder;") return@classDefForEach
            mutableClassDefBy(classDef).methods.single {
                it.name == "setToView" && it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/view/View;", "Ljava/lang/Integer;")
            }.addInstructions(
                0,
                """
                    invoke-static { p1, p2 }, Lapp/fakh/extension/smartlife/GlassNavigationBar;->themePadding(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                    move-result-object p2
                """,
            )
        }

        // Newer apps pad the pages under the AI ask bar themselves: a layout listener of the ask bar's controller sets
        // each registered list's bottom padding to the ask bar's height on every layout. A second padding would fight
        // it, so the bar's share goes into the padding that listener sets. The controller also implements the morph
        // registry, which distinguishes it from the activity that forwards registerRetreatTarget to it.
        var controller: String? = null
        classDefForEach { classDef ->
            if ("Lcom/thingclips/smart/ai/assistant/api/HeyEntryMorphRegistry;" in classDef.interfaces &&
                classDef.methods.any { it.name == "registerRetreatTarget" }
            ) controller = classDef.type
        }
        controller?.let { type ->
            var retreats = 0
            classDefForEach { classDef ->
                val listener = classDef.fields.any { it.type == type } && "Landroid/view/View\$OnLayoutChangeListener;" in classDef.interfaces
                if (!listener && classDef.type != type) return@classDefForEach
                mutableClassDefBy(classDef).methods.forEach methods@{ method ->
                    val instructions = method.implementation?.instructions?.toList() ?: return@methods
                    if (instructions.none { (it as? ReferenceInstruction)?.reference.let { ref -> ref is MethodReference && ref.name == "setClipToPadding" } }) return@methods
                    // The controller and its layout listener compare the list's padding with the value they are about
                    // to set, so the value is changed where it is known, before that comparison: after it, the two
                    // differ on every layout and the list is padded again, forever. The value is the other register of
                    // the comparison.
                    val read = instructions.indexOfFirst {
                        it.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((it as ReferenceInstruction).reference as MethodReference).name == "getPaddingBottom"
                    }
                    if (read < 0 || instructions[read + 1].opcode != Opcode.MOVE_RESULT) return@methods
                    val result = (instructions[read + 1] as OneRegisterInstruction).registerA
                    val compareIndex = instructions.indexOfFirst { instructions.indexOf(it) > read + 1 && (it.opcode == Opcode.IF_NE || it.opcode == Opcode.IF_EQ) }
                    if (compareIndex < 0) return@methods
                    val compare = instructions[compareIndex] as TwoRegisterInstruction
                    val bottom = if (compare.registerA == result) compare.registerB else compare.registerA
                    val list = (instructions[read] as FiveRegisterInstruction).registerC
                    retreats++
                    // Not before the padding read: a branch of the app can land right on it and skip what is put there.
                    method.addInstructions(
                        compareIndex,
                        """
                            invoke-static { v$bottom, v$list }, Lapp/fakh/extension/smartlife/GlassNavigationBar;->retreatBottom(ILandroid/view/View;)I
                            move-result v$bottom
                        """,
                    )
                }
            }
            if (retreats == 0) throw PatchException("Smart Life: found no ask bar padding call")
        }
    }
}

@Suppress("unused")
val swipeTabsPatch = patch(
    name = "Swipe between tabs",
    description = "Swipe sideways to go to the next or previous tab of the navigation bar. Where Scene shows " +
        "Automation and Tap-to-Run as tabs, it switches between them first.",
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE, COMPATIBILITY_TUYA_SMART, COMPATIBILITY_BARDI, COMPATIBILITY_KRISBOW)
    category("Feature")
    extendWith("extensions/extension.mpe")
    dependsOn(switchRow(SWIPE_TABS), settingsSwitchesPatch)

    execute {
        // p0 is only read. The glass bar's call at the returns stays valid: this one goes in at the start, where
        // the tab host's widget already exists.
        AddTabFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, Lapp/fakh/extension/smartlife/Switches;->swipeTabs(Landroid/widget/TabHost;)V",
        )
    }
}

/** The interfaces of the cards of the Device Management page. */
private val MANAGEMENT_CARD_INTERFACES = setOf(
    "Lcom/thingclips/smart/home/adv/api/ui/IDeviceUIItemView;",
    "Lcom/thingclips/smart/device/list/management/adapter/IDeviceCard;",
)

/** The constructor of a device card, which sets its own background last. */
private fun cardConstructorFingerprint(type: String) = Fingerprint(
    definingClass = type,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
)

/** The device card on the Favorites page of the Home tab. */
private val smallCardFingerprint = cardConstructorFingerprint("Lcom/thingclips/smart/home/adv/widget/SmallCard;")

/** The device card on a room page of the Home tab, such as Unassigned. */
private val roomCardFingerprint = cardConstructorFingerprint("Lcom/thingclips/smart/home/adv/widget/RoomDeviceSmallCard;")

/**
 * `updateGradientBackground(View, WeatherState)` of a weather card controller (Medium with two readings, Large with
 * three), which colors the card for the weather.
 */
private fun weatherBackgroundFingerprint(controller: String) = Fingerprint(
    definingClass = "Lcom/thingclips/smart/home/adv/card/$controller;",
    name = "updateGradientBackground",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Lcom/thingclips/smart/home/adv/bean/WeatherState;"),
)

private val weatherMediumFingerprint = weatherBackgroundFingerprint("WeatherMediumController")
private val weatherLargeFingerprint = weatherBackgroundFingerprint("WeatherLargeController")

/** `BaseViewController.createAndAddChild(ViewGroup, LayoutParams)`: inflates every other card of the Home tab. */
private object CreateCardFingerprint : Fingerprint(
    definingClass = "Lcom/thingclips/smart/home/adv/api/base/BaseViewController;",
    name = "createAndAddChild",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/ViewGroup;", "Landroid/view/ViewGroup\$LayoutParams;"),
)

@Suppress("unused")
val glassCardsPatch = patch(
    name = "Glass cards",
    description = "Draws the cards on the Home tab as glass in the app's own colors, and gives the weather card a glass edge over its weather background.",
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE, COMPATIBILITY_TUYA_SMART, COMPATIBILITY_BARDI, COMPATIBILITY_KRISBOW)
    category("Theme")
    extendWith("extensions/extension.mpe")
    dependsOn(liquidGlassSwitchPatch, settingsSwitchesPatch)

    execute {
        /** Calls [call] with [register] before every return of [fingerprint]'s method. */
        fun beforeReturns(fingerprint: Fingerprint, register: String, call: String) {
            val method = fingerprint.method
            val returns = method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            if (returns.isEmpty()) throw PatchException("Smart Life: ${method.definingClass}->${method.name} has no return")
            // From the last return up, so the earlier indexes stay valid. The register is only read.
            returns.reversed().forEach {
                method.addInstructions(it, "invoke-static { $register }, Lapp/fakh/extension/smartlife/GlassCards;->$call(Landroid/view/View;)V")
            }
        }

        // Krisbow has no Favorites, room or weather cards, only the generic Home cards and the Device Management ones.
        if (packageMetadata.packageName != COMPATIBILITY_KRISBOW.packageName) {
            beforeReturns(smallCardFingerprint, "p0", "install")
            beforeReturns(roomCardFingerprint, "p0", "install")
            // At the return p1 holds the card's CardView, which the method looked up into it, or null when it found none.
            beforeReturns(weatherMediumFingerprint, "p1", "weather")
            beforeReturns(weatherLargeFingerprint, "p1", "weather")
        }

        // The Device Management page inflates its cards through IDeviceUIItemView (and IDeviceCard in its older lists),
        // which tell each one when its layout is inflated; the card's layout is the argument.
        var managementCards = 0
        classDefForEach { classDef ->
            if (classDef.interfaces.none { it in MANAGEMENT_CARD_INTERFACES }) return@classDefForEach
            mutableClassDefBy(classDef).methods
                .filter { it.name == "viewInflated" && it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/view/View;") }
                .forEach {
                    managementCards++
                    it.implementation!!.instructions.withIndex()
                        .filter { instruction -> instruction.value.opcode == Opcode.RETURN_VOID }
                        .map { instruction -> instruction.index }
                        .reversed()
                        .forEach { index ->
                            it.addInstructions(index, "invoke-static { p1 }, Lapp/fakh/extension/smartlife/GlassCards;->managementCard(Landroid/view/View;)V")
                        }
                }
        }
        if (managementCards == 0) throw PatchException("Smart Life: no Device Management card found")

        CreateCardFingerprint.method.apply {
            val returns = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            if (returns.size != 1) throw PatchException("Smart Life: expected one return in createAndAddChild, found ${returns.size}")
            val register = (returns[0].value as OneRegisterInstruction).registerA
            addInstructions(
                returns[0].index,
                """
                    invoke-static { v$register }, Lapp/fakh/extension/smartlife/GlassCards;->card(Landroid/view/View;)Landroid/view/View;
                    move-result-object v$register
                """,
            )
        }
    }
}
