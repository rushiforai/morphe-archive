package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.TargetSpec

internal fun driveTarget(owner: String) = TargetSpec(
    className = owner, methodName = "d",
    methodDescriptor = "(Ljava/lang/String;ZILjava/util/Set;IZ)Landroid/content/Intent;",
    anchorStrings = listOf("com.google.android.apps.docs.GET_METADATA", "com.google.android.apps.docs.SelectMode"),
    methodSignatures = listOf("c(Landroid/content/Context;)I"),
    expectedMatches = 1,
    description = "Route the Drive metadata request to a private picker in this Google clone."
)
