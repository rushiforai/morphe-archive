package io.github.jordanwoodson.patches.rumble.fold

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_FOLD
import io.github.jordanwoodson.patches.rumble.shared.enumWith
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.rumble.shared.singleMethod
import io.github.jordanwoodson.patches.rumble.shared.toStringGetter
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.compose.constStrings
import io.github.jordanwoodson.patches.shared.compose.parameters
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.localCount
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.thisRegister

@Suppress("unused")
val tabletopModePatch = bytecodePatch(
    name = "Tabletop mode",
    description = "Keeps the player above the fold and chat below it on a half-open foldable.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        // The extension follows the fold in the main activity's window and finds the player by its video frame.
        if (classDefByOrNull(VIDEO_FRAME) == null) throw PatchException("Rumble: Media3's video frame is gone or renamed")
        MainActivityCreateFingerprint.single("main activity onCreate").method.apply {
            if (localCount() < 1) throw PatchException("Rumble: the main activity's onCreate has no local register")
            requireNoBranchTo(0, "the start of the main activity's onCreate")
            addInstructions(
                0,
                """
                    const-class v0, $VIDEO_FRAME
                    ${invokeStatic("$RUMBLE_FOLD->attach(Landroid/app/Activity;Ljava/lang/Class;)V", thisRegister(), 0)}
                """,
            )
        }

        // The video page's layout: stacked (Compact, Wide) or with a panel beside the video (WideWithPanel), by
        // the window's width and the orientation. In tabletop mode the extension makes the orientation portrait.
        val layout = enumWith("Compact", "Wide", "WideWithPanel").type
        val chooser = layoutTypeFingerprint(layout).single("video page layout type").method
        chooser.requireNoBranchTo(0, "the start of the video page's layout choice")
        val orientation = chooser.argumentRegister(3, "I")
        chooser.addInstructions(
            0,
            """
                ${invokeStatic("$RUMBLE_FOLD->orientation(I)I", orientation)}
                move-result v$orientation
            """,
        )

        // The view model makes that choice in one private method, (width, orientation), and keeps the result in
        // its state. The extension remembers the last call and repeats it when tabletop mode starts or ends.
        val choose = mutableClassDefBy(VIDEO_DETAILS).singleMethod("video page layout update") { method ->
            AccessFlags.PRIVATE.isSet(method.accessFlags) && method.parameters() == listOf("I", "I") &&
                method.returnType == "V" && method.implementation?.instructions?.any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call != null && call.definingClass == chooser.definingClass && call.name == chooser.name &&
                        call.returnType == layout
                } == true
        }
        choose.requireNoBranchTo(0, "the start of the video page's layout update")
        choose.addInstructions(
            0,
            invokeStatic(
                "$RUMBLE_FOLD->layout(Ljava/lang/Object;II)V",
                choose.thisRegister(), choose.argumentRegister(0, "I"), choose.argumentRegister(1, "I"),
            ),
        )
        Locators.record("rumble.tabletop_mode.layout_update", choose)
        bridge(RUMBLE_FOLD, "chooser", "const-string v0, \"${choose.name}\"\nreturn-object v0", locals = 1)

        // Whether the video page is open: the view model's state says where the page is (None, Collapsed to the
        // mini player, Expended). Home's feed previews and the mini player use the same player view, and only
        // the open page is laid out around the fold. The extension reads the printed name, checked here.
        val state = classDefByOrNull(VIDEO_DETAILS)?.methods?.singleOrNull {
            it.name == "getState" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Rumble: the video page's view model has no single getState()")
        val pageState = PageStateFingerprint.single("video page state").classDef
        val placeGetter = pageState.toStringGetter(", layoutState=")
        val place = placeGetter.substringAfterLast(')')
        val open = classDefByStrings("Expended(animated=", StringComparisonType.EQUALS).filter { type ->
            type.superclass == place &&
                type.methods.any { it.name == "toString" && "Expended(animated=" in it.constStrings() }
        }
        if (open.size != 1) {
            throw PatchException("Rumble: expected one open state of the video page, found ${open.size}")
        }
        Locators.record("rumble.tabletop_mode.page_place", placeGetter)
        bridge(
            RUMBLE_FOLD,
            "pageState",
            """
                check-cast p0, $VIDEO_DETAILS
                invoke-virtual { p0 }, $VIDEO_DETAILS->getState()${state.returnType}
                move-result-object v0
                invoke-interface { v0 }, ${state.returnType}->getValue()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, ${pageState.type}
                invoke-virtual { v0 }, $placeGetter
                move-result-object v0
                return-object v0
            """,
            locals = 1,
        )

        rumbleSettings.add(
            SwitchSetting(
                "tabletop_mode",
                "Tabletop mode",
                "On a foldable that is half open with the fold across the screen, keeps the video on the upright " +
                    "half and starts what is under it below the fold. Other phones and postures are unchanged.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
