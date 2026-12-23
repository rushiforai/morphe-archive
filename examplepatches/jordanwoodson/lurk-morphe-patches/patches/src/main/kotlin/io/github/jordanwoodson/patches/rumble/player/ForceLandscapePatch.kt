package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import io.github.jordanwoodson.patches.rumble.fold.VIDEO_DETAILS
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_ORIENTATION
import io.github.jordanwoodson.patches.rumble.shared.enumConstant
import io.github.jordanwoodson.patches.rumble.shared.enumWith
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.rumble.shared.singleMethod
import io.github.jordanwoodson.patches.rumble.shared.toStringGetter
import io.github.jordanwoodson.patches.rumble.shared.videoPage
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstruction
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.compose.constStrings
import io.github.jordanwoodson.patches.shared.compose.parameters
import io.github.jordanwoodson.patches.shared.compose.staticFieldReads
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.thisRegister

private const val KEY = "force_landscape"

/**
 * The video page's view model has one method for the full screen button (true asks the display for landscape, or shows
 * a vertical video over the whole screen) and one that moves the page between closed, mini player and open.
 * RumbleOrientation watches the second, and the method that opens a tapped video, and then presses the first. So
 * Back, the button and turning the phone leave full screen as they always do.
 */
@Suppress("unused")
val forceLandscapePatch = bytecodePatch(
    name = "Force landscape",
    description = "Opens streams and videos in landscape full screen on a phone.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        val page = videoPage()
        val state = classDefBy(page.stateType)
        val viewModel = mutableClassDefBy(VIDEO_DETAILS)

        val setPlace = viewModel.singleMethod("video page place setter") {
            it.parameters() == listOf(page.placeType) && it.returnType == "V"
        }
        val screenType = enumWith("EMBEDDED", "FULL_SCREEN_LANDSCAPE", "FULL_SCREEN_PORTRAIT", "MINIMIZED")
        val full = listOf("FULL_SCREEN_LANDSCAPE", "FULL_SCREEN_PORTRAIT", "EMBEDDED").map { screenType.enumConstant(it) }
        val setFullScreen = viewModel.singleMethod("video page full screen setter") { method ->
            method.parameters() == listOf("Z") && method.returnType == "V" &&
                method.staticFieldReads().map { it.toString() }.containsAll(full)
        }
        val video = state.toStringGetter(", videoEntity=")
        val videoType = video.substringAfterLast(')')
        val id = classDefBy(videoType).toStringGetter(", eid=")
        val vertical = classDefBy(videoType).toStringGetter(", portraitMode=")
        if (!id.endsWith(")Ljava/lang/String;") || !vertical.endsWith("()Z")) throw RUMBLE.error("a video's id or portrait mode has another type now")
        // Its null checks name its parameters.
        val open = viewModel.singleMethod("video page open") {
            it.parameters().firstOrNull() == videoType && it.returnType == "V" &&
                it.constStrings().containsAll(listOf("video", "navigationSource"))
        }
        // The open page: a data class, "Expended(animated=...)".
        val expanded = classDefByStrings("Expended(animated=", StringComparisonType.EQUALS)
            .filter { type: ClassDef -> type.superclass == page.placeType }
            .singleOrNull() ?: throw RUMBLE.error("expected one expanded state of the video page")

        if (expanded.methods.none { it.name == "<init>" && it.parameters() == listOf("Z") && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
            throw RUMBLE.error("the video page's expanded state isn't made from whether it is animated")
        }

        setPlace.requireNoBranchTo(0, "the start of the video page's place setter")
        val place = setPlace.argumentRegister(0, page.placeType)
        if (place != setPlace.thisRegister() + 1) throw RUMBLE.error("the place setter's arguments aren't next to each other")
        setPlace.addInstructions(
            0,
            """
                invoke-static/range { v${setPlace.thisRegister()} .. v$place }, $RUMBLE_ORIENTATION->onPlace(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$place
                check-cast v$place, ${page.placeType}
            """,
        )
        open.requireNoBranchTo(0, "the start of opening a video")
        val opened = open.argumentRegister(0, videoType)
        open.addInstruction(0, "invoke-static/range { v$opened .. v$opened }, $RUMBLE_ORIENTATION->onOpen(Ljava/lang/Object;)V")

        bridge(RUMBLE_ORIENTATION, "place", "${page.readState}\ninvoke-virtual { v0 }, ${page.place}\nmove-result-object v0\nreturn-object v0", locals = 1)
        bridge(RUMBLE_ORIENTATION, "expanded", "instance-of p0, p0, ${expanded.type}\nreturn p0")
        bridge(
            RUMBLE_ORIENTATION,
            "expandedAtOnce",
            """
                new-instance v0, ${expanded.type}
                const/4 v1, 0x0
                invoke-direct { v0, v1 }, ${expanded.type}-><init>(Z)V
                return-object v0
            """,
            locals = 2,
        )
        bridge(RUMBLE_ORIENTATION, "video", "${page.readState}\ninvoke-virtual { v0 }, $video\nmove-result-object v0\nreturn-object v0", locals = 1)
        bridge(RUMBLE_ORIENTATION, "id", "check-cast p0, $videoType\ninvoke-virtual { p0 }, $id\nmove-result-object p0\nreturn-object p0")
        bridge(RUMBLE_ORIENTATION, "vertical", "check-cast p0, $videoType\ninvoke-virtual { p0 }, $vertical\nmove-result p0\nreturn p0")
        bridge(
            RUMBLE_ORIENTATION,
            "enterFullScreen",
            "check-cast p0, $VIDEO_DETAILS\nconst/4 v0, 0x1\ninvoke-virtual { p0, v0 }, $VIDEO_DETAILS->${setFullScreen.name}(Z)V\nreturn-void",
            locals = 1,
        )
        Locators.record("rumble.force_landscape.set_place", setPlace)
        Locators.record("rumble.force_landscape.set_full_screen", setFullScreen)
        Locators.record("rumble.force_landscape.open", open)

        rumbleSettings.add(
            SwitchSetting(
                KEY,
                "Force landscape",
                "Turn to landscape full screen when a live stream or video opens. Back turns to the upright page. " +
                    "Vertical videos stay upright. Tablets and unfolded foldables are unchanged.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
