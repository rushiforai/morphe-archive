package app.v1b3harshal.patches.imou.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation

object Constants {
    val SUPPORTED_VERSIONS = listOf(
        "10.10.0",
    )

    val COMPATIBILITY_IMOU = Compatibility(
        name = "Imou Life",
        packageName = "com.mm.android.smartlifeiot",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        targets = SUPPORTED_VERSIONS.map { AppTarget(version = it) },
    )
}

fun MutableClass.imouMethod(name: String, params: String, returns: String): MutableMethod =
    methods.firstOrNull {
        it.name == name &&
            it.returnType == returns &&
            it.parameterTypes.joinToString("") { p -> p.toString() } == params
    } ?: error("Imou method not found: $type->$name($params)$returns")

fun mutableImouMethod(descriptor: String, name: String, params: String, returns: String): MutableMethod =
    mutableClassDefBy(descriptor).imouMethod(name, params, returns)

/**
 * Replaces a whole method body while keeping the method's register frame.
 * Try blocks are dropped first: the dexlib2 builder exposes no public remove,
 * and stale catch ranges otherwise point at instructions that no longer exist.
 */
fun MutableMethod.replaceImouBody(smali: String) {
    val impl = implementation!!
    val tryBlocksField = MutableMethodImplementation::class.java.getDeclaredField("tryBlocks")
    tryBlocksField.isAccessible = true
    @Suppress("UNCHECKED_CAST")
    (tryBlocksField.get(impl) as MutableList<Any>).clear()
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, smali)
}

fun MutableMethod.replaceImouBodyConst(value: String, returnSmali: String) {
    replaceImouBody(
        """
            $value
            $returnSmali
        """.trimIndent(),
    )
}
