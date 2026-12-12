package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.TargetSpec

internal fun assistantOverlayTarget(owner: String, checker: String) = TargetSpec(
    className = owner,
    methodName = "invokeSuspend",
    methodDescriptor = "(Ljava/lang/Object;)Ljava/lang/Object;",
    fieldName = "d",
    fieldType = "Z",
    anchorStrings = listOf("#FCF MA:Tng is force enabled"),
    expectedMatches = 1,
    values = mapOf("checkerClass" to checker),
    description = "TngMaStatusChecker force-enabled read for the Android assistant overlay."
)
