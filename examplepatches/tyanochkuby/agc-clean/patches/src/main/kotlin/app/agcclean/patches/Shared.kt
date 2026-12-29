package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val AGC = Compatibility(
    name = "AGC 9.6.19 V5.0",
    packageName = "com.agc.gcam96",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = listOf(AppTarget(version = "9.6.080.695519101.19")),
)

internal const val EXTENSION = "extensions/camera.mpe"
internal const val EXTENSION_PACKAGE = "Lapp/agcclean/extension"

internal fun method(type: String, name: String, vararg parameters: String) =
    mutableClassDefBy(type).methods.single { it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters.toList() }

/** The position of the only call of [name] on [type]. Fails if there are more, because the patch would then change the wrong one. */
internal fun MutableMethod.indexOfCall(type: String, name: String) = instructions.withIndex().single { it.value.isCallOf(type, name) }.index

internal fun Instruction.isCallOf(type: String, name: String) =
    getReference<MethodReference>()?.let { it.definingClass == type && it.name == name } == true

/** Makes the method do nothing. */
internal fun MutableMethod.skip() = addInstructions(0, "return-void")

/** Runs a static method of the extension, which takes the activity, when the camera opens. */
internal fun whenCameraOpens(smali: String) =
    method("Lcom/agc/Debug;", "showDebugView", "Landroid/app/Activity;").addInstructions(0, smali)

private object Resources

/** Puts one of our native libraries in the app, which loads it when the camera opens. */
internal fun addLibrary(library: String) {
    val name = "lib$library.so"
    val content = Resources::class.java.getResourceAsStream("/native/$name") ?: error("$name is missing from the patches file")
    content.use { resourceFile("lib/arm64-v8a").resolve(name).writeBytes(it.readBytes()) }
    whenCameraOpens(
        """
            const-string v0, "$library"
            invoke-static { v0 }, $EXTENSION_PACKAGE/NativeLibraries;->load(Ljava/lang/String;)V
        """,
    )
}
