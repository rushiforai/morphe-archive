package app.yamako.patches.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import java.util.logging.Logger

internal const val ADS = "Lapp/yamako/ads/Ads;"

internal val log: Logger = Logger.getLogger("YamakoAds")

private val MutableMethod.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)

/** Register of parameter [index] (`p0` is `this` in instance methods). */
internal fun MutableMethod.param(index: Int): String {
    var reg = if (isStatic) 0 else 1
    parameterTypes.take(index).forEach { reg += if (it[0] == 'J' || it[0] == 'D') 2 else 1 }
    return "p$reg"
}

internal fun MutableMethod.lastParam() = param(parameterTypes.size - 1)

/**
 * Runs [hook] on each method of [type] named [name] that has code, if the app has the class.
 * [hook] returns the smali to put at the start of the method, or null to leave it.
 */
internal fun hook(type: String, name: String, hook: (MutableMethod) -> String?): Int {
    if (classDefByOrNull(type) == null) return 0
    var count = 0
    mutableClassDefBy(type).methods
        .filter { it.name == name && it.implementation != null }
        .forEach { method ->
            val smali = hook(method) ?: return@forEach
            method.addInstructions(0, smali)
            count++
        }
    if (count > 0) log.info("Hooked $count × ${type.removePrefix("L").removeSuffix(";")}.$name")
    return count
}

/** Ends the method before it does anything. */
internal fun skip(method: MutableMethod): String? = when (method.returnType.toString()) {
    "V" -> "return-void"
    "Z" -> "const/4 v0, 0x0\nreturn v0"
    else -> null
}

/** Hides the ad view, then ends the method. */
internal fun hideView(method: MutableMethod): String? =
    if (method.returnType == "V" && !AccessFlags.STATIC.isSet(method.accessFlags)) {
        "invoke-static {p0}, $ADS->hide(Ljava/lang/Object;)V\nreturn-void"
    } else {
        null
    }

/** Static `load(..., callback)`: answers with a fake ad when the last parameter is [callback]. */
internal fun fakeLoad(callback: String, extensionMethod: String) = { method: MutableMethod ->
    if (method.returnType == "V" && method.parameterTypes.lastOrNull()?.toString() == callback) {
        "invoke-static {${method.lastParam()}}, $ADS->$extensionMethod(Ljava/lang/Object;)V\nreturn-void"
    } else {
        skip(method)
    }
}
