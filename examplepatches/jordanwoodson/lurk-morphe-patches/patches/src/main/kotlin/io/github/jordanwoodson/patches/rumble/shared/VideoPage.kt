package io.github.jordanwoodson.patches.rumble.shared

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.ClassDef
import io.github.jordanwoodson.patches.rumble.fold.PageStateFingerprint
import io.github.jordanwoodson.patches.rumble.fold.VIDEO_DETAILS
import io.github.jordanwoodson.patches.shared.compose.constStrings

/** The video page's view model (named by Hilt) and its state, a data class whose toString names its fields. */
internal class VideoPage(
    /** `getState()` of the view model and `getValue()` of what it returns, as smali references. */
    private val stateGetter: String,
    private val valueGetter: String,
    val stateType: String,
    /** The getter of whether the page is in full screen, as a smali reference. */
    val fullScreen: String,
    /** The getter of where the page is (None, Collapsed to the mini player, Expended), as a smali reference. */
    val place: String,
    val placeType: String,
    /** The Collapsed place's class and its one instance, as a smali field reference. */
    val collapsedType: String,
    val collapsed: String,
) {
    /** Smali that leaves in v0 the state of the view model in p0. */
    val readState = """
        check-cast p0, $VIDEO_DETAILS
        invoke-virtual { p0 }, $stateGetter
        move-result-object v0
        invoke-interface { v0 }, $valueGetter
        move-result-object v0
        check-cast v0, $stateType
    """
}

internal fun BytecodePatchContext.videoPage(): VideoPage {
    val state = classDefByOrNull(VIDEO_DETAILS)?.methods?.singleOrNull { it.name == "getState" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("Rumble: the video page's view model has no single getState()")
    val page = PageStateFingerprint.single("video page state").classDef
    val fullScreen = page.toStringGetter(", isFullScreen=")
    if (!fullScreen.endsWith("()Z")) throw PatchException("Rumble: the video page's full screen flag is no longer a boolean")
    val place = page.toStringGetter(", layoutState=")
    val placeType = place.substringAfterLast(')')
    // A data object: its toString returns exactly its name.
    val collapsed = classDefByStrings("Collapsed", StringComparisonType.EQUALS).filter { type: ClassDef ->
        type.superclass == placeType && type.methods.any { it.name == "toString" && it.constStrings() == listOf("Collapsed") }
    }.singleOrNull() ?: throw PatchException("Rumble: expected one collapsed state of the video page")
    return VideoPage(
        "$VIDEO_DETAILS->getState()${state.returnType}",
        "${state.returnType}->getValue()Ljava/lang/Object;",
        page.type,
        fullScreen,
        place,
        placeType,
        collapsed.type,
        kotlinObject("Collapsed", listOf(collapsed.type)),
    )
}
