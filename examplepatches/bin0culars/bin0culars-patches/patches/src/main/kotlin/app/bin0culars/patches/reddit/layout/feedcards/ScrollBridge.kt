package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import com.android.tools.smali.dexlib2.AccessFlags

internal fun hookScrollBridge() {
    val stateType = FeedLazyColumnFingerprint.match()
        .instructionMatches[1]
        .methodReference
        .parameterTypes[1]
        .toString()
    val stateClass = classDefBy(stateType)
    val scrollByRef = stateClass.methods.singleOrNull { method ->
        (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
            method.implementation != null &&
            !method.name.startsWith("patch_") &&
            method.returnType == "F" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "F"
    } ?: throw PatchException("Expected exactly one non-static (F)F method on $stateType")
    fillBridge(
        "scrollBy",
        """
            check-cast p0, $stateType
            invoke-virtual { p0, p1 }, ${scrollByRef.toSmali()}
            move-result p0
            return p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
}
