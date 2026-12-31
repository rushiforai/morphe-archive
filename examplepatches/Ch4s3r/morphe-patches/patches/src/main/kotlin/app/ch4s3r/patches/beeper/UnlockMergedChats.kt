package app.ch4s3r.patches.beeper

const val QUOTA_STATE_TO_STRING_MARKER = "MergedChatsQuotaState(maximum="

private val TWO_INT_PARAMETERS = listOf("I", "I")

fun isMergedChatsQuotaStateConstructor(methodName: String, parameterTypes: List<CharSequence>): Boolean =
    methodName == "<init>" && parameterTypes.map { it.toString() } == TWO_INT_PARAMETERS

const val FORCE_UNLIMITED_MAXIMUM_INSTRUCTION = "const p1, 0x7fffffff"
