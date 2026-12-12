package app.sjshb57.patches.shared

import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.iface.Method

internal fun Method.registerName(register: Int): String {
    val firstParameter = p0Register
    return if (register >= firstParameter) "p${register - firstParameter}" else "v$register"
}
