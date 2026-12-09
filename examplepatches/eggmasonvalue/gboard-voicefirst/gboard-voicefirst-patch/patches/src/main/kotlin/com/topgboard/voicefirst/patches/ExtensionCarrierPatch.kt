package com.topgboard.voicefirst.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import java.io.ByteArrayInputStream
import java.io.InputStream

private fun findMethodByPrefix(
    clazz: Class<*>,
    prefix: String,
    vararg paramTypes: Class<*>,
): java.lang.reflect.Method {
    return (clazz.methods + clazz.declaredMethods).firstOrNull { method ->
        method.name.startsWith(prefix) && method.parameterTypes.contentEquals(paramTypes)
    } ?: error("Method starting with '$prefix' not found on $clazz")
}

val voiceFirstExtensionCarrierPatch = bytecodePatch(
    description = "Merge Voice-First runtime extension DEX into Gboard APK.",
) {
    execute {
        mergeBundledExtension(this, "extensions/voicefirst-extension.rve")
    }
}

internal fun mergeBundledExtension(context: BytecodePatchContext, extension: String) {
    val resourceClassLoader = object {}.javaClass.classLoader
    val runtimeClassLoader = context.javaClass.classLoader
    val extensionStream = resourceClassLoader.getResourceAsStream(extension)
        ?: error("Extension \"$extension\" not found")
    try {
        val extensionBytes = extensionStream.readBytes()
        val patchClasses = findMethodByPrefix(context.javaClass, "getPatchClasses").invoke(context)
        val classDefClass = Class.forName(
            "com.android.tools.smali.dexlib2.iface.ClassDef",
            false,
            runtimeClassLoader,
        )
        val extensionDex = loadExtensionDex(context, runtimeClassLoader, extensionBytes, extension)
        val extensionClasses = extensionDex.javaClass.getMethod("getClasses").invoke(extensionDex) as Iterable<*>
        val classByOrNullMethod = patchClasses.javaClass.getMethod("classByOrNull", String::class.java)
        val addClassMethod = findMethodByPrefix(patchClasses.javaClass, "addClass", classDefClass)
        val classMergerClass = Class.forName(
            "app.morphe.patcher.util.ClassMerger",
            false,
            runtimeClassLoader,
        )
        val classMerger = classMergerClass.getField("INSTANCE").get(null)
        val mergeMethod = classMergerClass.getMethod(
            "merge",
            classDefClass,
            classDefClass,
            context.javaClass,
        )

        for (classDef in extensionClasses) {
            if (classDef == null) continue
            val classType = classDefClass.getMethod("getType").invoke(classDef) as String
            val existingClass = classByOrNullMethod.invoke(patchClasses, classType)
            if (existingClass == null) {
                addClassMethod.invoke(patchClasses, classDef)
                continue
            }
            val mergedClass = mergeMethod.invoke(classMerger, existingClass, classDef, context)
            if (mergedClass !== existingClass) {
                addClassMethod.invoke(patchClasses, mergedClass)
            }
        }
    } finally {
        extensionStream.close()
    }
}

private fun loadExtensionDex(
    context: BytecodePatchContext,
    runtimeClassLoader: ClassLoader,
    extensionBytes: ByteArray,
    extension: String,
): Any {
    val opcodes = findMethodByPrefix(context.javaClass, "getOpcodes").invoke(context)
    val opcodesClass = Class.forName(
        "com.android.tools.smali.dexlib2.Opcodes",
        false,
        runtimeClassLoader,
    )
    val rawDexIoClass = runCatching {
        Class.forName("lanchon.multidexlib2.RawDexIO", false, runtimeClassLoader)
    }.getOrNull()
    if (rawDexIoClass != null) {
        val readRawDexFile = runCatching {
            rawDexIoClass.getMethod("readRawDexFile", ByteArray::class.java, Integer.TYPE, opcodesClass)
        }.getOrNull()
        if (readRawDexFile != null) {
            return readRawDexFile.invoke(null, extensionBytes, 0, opcodes)
                ?: error("Failed to decode bundled extension dex: $extension")
        }
    }
    val dexBackedDexFileClass = Class.forName(
        "com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile",
        false,
        runtimeClassLoader,
    )
    val fromInputStream = dexBackedDexFileClass.getMethod(
        "fromInputStream",
        opcodesClass,
        InputStream::class.java,
    )
    return ByteArrayInputStream(extensionBytes).use { dexStream ->
        fromInputStream.invoke(null, opcodes, dexStream)
            ?: error("Failed to decode bundled extension dex via fallback: $extension")
    }
}
