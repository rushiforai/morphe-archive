package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import java.io.ByteArrayInputStream
import java.io.InputStream

private const val PATCH_CLASSES_GETTER = "getPatchClasses\$morphe_patcher"
private const val OPCODES_GETTER = "getOpcodes\$morphe_patcher"

internal val voiceExtensionCarrierPatch = bytecodePatch(
    description = "Merge the GboardVoice runtime extension into the target APK.",
) {
    execute { mergeBundledExtension(this, VoiceConstants.EXTENSION_RESOURCE) }
}

internal fun mergeBundledExtension(context: BytecodePatchContext, extension: String) {
    val resourceClassLoader = object {}.javaClass.classLoader
    val runtimeClassLoader = context.javaClass.classLoader
    val extensionStream = resourceClassLoader.getResourceAsStream(extension)
        ?: error("Extension \"$extension\" not found")
    extensionStream.use { stream ->
        val extensionBytes = stream.readBytes()
        val patchClasses = context.javaClass.getMethod(PATCH_CLASSES_GETTER).invoke(context)
        val classDefClass = Class.forName("com.android.tools.smali.dexlib2.iface.ClassDef", false, runtimeClassLoader)
        val extensionDex = loadExtensionDex(context, runtimeClassLoader, extensionBytes, extension)
        val extensionClasses = extensionDex.javaClass.getMethod("getClasses").invoke(extensionDex) as Iterable<*>
        val classByOrNullMethod = patchClasses.javaClass.getMethod("classByOrNull", String::class.java)
        val addClassMethod = patchClasses.javaClass.getMethod("addClass\$morphe_patcher", classDefClass)
        val classMergerClass = Class.forName("app.morphe.patcher.util.ClassMerger", false, runtimeClassLoader)
        val classMerger = classMergerClass.getField("INSTANCE").get(null)
        val mergeMethod = classMergerClass.getMethod("merge", classDefClass, classDefClass, context.javaClass)

        for (classDef in extensionClasses) {
            if (classDef == null) continue
            val classType = classDefClass.getMethod("getType").invoke(classDef) as String
            val existingClass = classByOrNullMethod.invoke(patchClasses, classType)
            if (existingClass == null) {
                addClassMethod.invoke(patchClasses, classDef)
            } else {
                val mergedClass = mergeMethod.invoke(classMerger, existingClass, classDef, context)
                if (mergedClass !== existingClass) addClassMethod.invoke(patchClasses, mergedClass)
            }
        }
    }
}

private fun loadExtensionDex(
    context: BytecodePatchContext,
    runtimeClassLoader: ClassLoader,
    extensionBytes: ByteArray,
    extension: String,
): Any {
    val opcodes = context.javaClass.getMethod(OPCODES_GETTER).invoke(context)
    val opcodesClass = Class.forName("com.android.tools.smali.dexlib2.Opcodes", false, runtimeClassLoader)
    val rawDexIoClass = runCatching { Class.forName("lanchon.multidexlib2.RawDexIO", false, runtimeClassLoader) }.getOrNull()
    if (rawDexIoClass != null) {
        val m = runCatching { rawDexIoClass.getMethod("readRawDexFile", ByteArray::class.java, Integer.TYPE, opcodesClass) }.getOrNull()
        if (m != null) return m.invoke(null, extensionBytes, 0, opcodes) ?: error("Failed to decode $extension")
    }
    val dexClass = Class.forName("com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile", false, runtimeClassLoader)
    val fromIn = dexClass.getMethod("fromInputStream", opcodesClass, InputStream::class.java)
    return ByteArrayInputStream(extensionBytes).use { fromIn.invoke(null, opcodes, it) ?: error("Failed to decode $extension") }
}