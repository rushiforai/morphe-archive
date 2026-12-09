package app.sjshb57.patches.shared

import com.android.tools.smali.dexlib2.iface.Method

internal fun Method.registerName(register: Int): String {
    val parameterWords = parameterTypes.sumOf { if (it.toString() in listOf("J", "D")) 2 else 1 } +
        if (accessFlags and 0x8 == 0) 1 else 0
    val firstParameter = requireNotNull(implementation).registerCount - parameterWords
    return if (register >= firstParameter) "p${register - firstParameter}" else "v$register"
}
