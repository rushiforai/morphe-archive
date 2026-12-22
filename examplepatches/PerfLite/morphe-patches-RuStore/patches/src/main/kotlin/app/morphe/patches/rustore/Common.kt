package app.morphe.patches.rustore

import app.morphe.patcher.Fingerprint

internal const val UNIT_RESULT = """
    sget-object v0, Lkp0/e0;->a:Lkp0/e0;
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

internal const val EMPTY_LIST_RESULT = """
    sget-object v0, Llp0/z;->a:Llp0/z;
    return-object v0
"""

internal const val EMPTY_MAP_RESULT = """
    sget-object v0, Llp0/a0;->a:Llp0/a0;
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
