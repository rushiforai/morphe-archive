package app.morphe.patches.rustoretv

import app.morphe.patcher.Fingerprint

internal const val UNIT_RESULT = """
    sget-object v0, Lgv/f0;->a:Lgv/f0;
    return-object v0
"""

internal const val FALSE_RESULT = """
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    return-object v0
"""

internal const val TRUE_RESULT = """
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    return-object v0
"""

internal const val ZERO_UUID_RESULT = """
    const-string v0, "00000000-0000-0000-0000-000000000000"
    return-object v0
"""

internal fun methodFingerprint(
    definingClass: String,
    name: String,
    returnType: String,
    parameters: List<String>? = null,
    strings: List<String> = emptyList(),
) = Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = returnType,
    parameters = parameters,
    strings = strings.ifEmpty { null },
)
