package dev.filmcraft.patches.neofilm.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.returnEarly

internal const val FILMCRAFT_CONFIG_CLASS = "Ldev/filmcraft/extension/neofilm/FilmCraftConfig;"

internal fun setFilmCraftConfigBoolean(methodName: String, value: Boolean) {
    val cfgClass = mutableClassDefBy(FILMCRAFT_CONFIG_CLASS)
    val method = cfgClass.methods.firstOrNull {
        it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("Could not find boolean config getter $methodName on $FILMCRAFT_CONFIG_CLASS")
    method.returnEarly(value)
}

internal fun setFilmCraftConfigInt(methodName: String, value: Int) {
    val cfgClass = mutableClassDefBy(FILMCRAFT_CONFIG_CLASS)
    val method = cfgClass.methods.firstOrNull {
        it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "I"
    } ?: throw PatchException("Could not find int config getter $methodName on $FILMCRAFT_CONFIG_CLASS")
    method.returnEarly(value)
}

internal fun setFilmCraftConfigString(methodName: String, value: String) {
    val cfgClass = mutableClassDefBy(FILMCRAFT_CONFIG_CLASS)
    val method = cfgClass.methods.firstOrNull {
        it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    } ?: throw PatchException("Could not find String config getter $methodName on $FILMCRAFT_CONFIG_CLASS")
    method.returnEarly(value)
}
