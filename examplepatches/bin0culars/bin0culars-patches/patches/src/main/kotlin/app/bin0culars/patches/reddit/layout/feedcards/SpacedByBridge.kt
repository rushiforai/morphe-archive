package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy

internal fun fillSpacedByBridge() {
    val spacedByMatch = SpacedByFingerprint.matchOrNull()
    if (spacedByMatch != null) {
        fillBridge(
            "newSpacedBy",
            """
                invoke-static { p0 }, ${spacedByMatch.originalMethod.toSmali()}
                move-result-object p0
                return-object p0
            """,
            extensionClass = EXTENSION_CLASS,
        )
        return
    }
    fillInlinedSpacedByBridge()
}

private fun fillInlinedSpacedByBridge() {
    val spacedAlignedType = SpacedAlignedToStringFingerprint.originalClassDef.type
    val spacedMatch = SpacedByLambdaFingerprint.match()
    val lambdaType = spacedMatch.instructionMatches[1].methodReference.definingClass
    val interfaceType = spacedMatch.instructionMatches[2].methodReference.parameterTypes[2].toString()
    if (interfaceType !in classDefBy(lambdaType).interfaces) {
        throw PatchException("spacedBy lambda $lambdaType does not implement $interfaceType")
    }
    fillBridge(
        "newSpacedBy",
        """
            new-instance p2, $lambdaType
            const/4 p3, 0x0
            invoke-direct { p2, p3 }, $lambdaType-><init>(Z)V
            new-instance p1, $spacedAlignedType
            const/4 p3, 0x1
            invoke-direct { p1, p0, p3, p2 }, $spacedAlignedType-><init>(FZ$interfaceType)V
            return-object p1
        """,
        extensionClass = EXTENSION_CLASS,
    )
}
