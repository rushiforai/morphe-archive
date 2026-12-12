package app.morphe.patches.google.common.versions

import app.morphe.patches.google.common.TargetSpec

internal fun modelPolicyTarget(
    owner: String, policy: String, catalog: String, incomingCatalog: String, incomingAdvanced: String
) = TargetSpec(
    className = owner,
    methodName = "invokeSuspend",
    methodDescriptor = "(Ljava/lang/Object;)Ljava/lang/Object;",
    anchorStrings = listOf("[ThinkingLevel] Server did not send geminiModePolicy"),
    expectedMatches = 1,
    values = mapOf(
        "policy" to policy, "catalog" to catalog, "incomingCatalog" to incomingCatalog,
        "incomingAdvanced" to incomingAdvanced
    ),
    description = "Keep the account's existing model policy on incomplete refreshes with the same catalog and advanced status."
)
