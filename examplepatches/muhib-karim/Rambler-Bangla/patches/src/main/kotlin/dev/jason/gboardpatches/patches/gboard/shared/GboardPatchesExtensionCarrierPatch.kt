package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.*
import java.io.*

private const val PATCH_CLASSES_GETTER = "getPatchClasses\$morphe_patcher"
private const val OPCODES_GETTER = "getOpcodes\$morphe_patcher"

internal val gboardPatchesExtensionCarrierPatch = bytecodePatch(description = "將 shared Gboard patches runtime extension 併入 target APK。") {
    execute { mergeBundledExtension(this, "extensions/gboard-patches.rve") }
}

internal fun mergeBundledExtension(context: BytecodePatchContext, extension: String) {
    val cl = context.javaClass.classLoader
    val stream = object {}.javaClass.classLoader.getResourceAsStream(extension) ?: error("Extension \"$extension\" not found")
    stream.use {
        val bytes = it.readBytes()
        val patchClasses = context.javaClass.getMethod(PATCH_CLASSES_GETTER).invoke(context)
        val classDefCls = Class.forName("com.android.tools.smali.dexlib2.iface.ClassDef", false, cl)
        val dex = loadExtensionDex(context, cl, bytes, extension)
        val classByOrNull = patchClasses.javaClass.getMethod("classByOrNull", String::class.java)
        val addClass = patchClasses.javaClass.getMethod("addClass\$morphe_patcher", classDefCls)
        val mergerCls = Class.forName("app.morphe.patcher.util.ClassMerger", false, cl)
        val merger = mergerCls.getField("INSTANCE").get(null)
        val merge = mergerCls.getMethod("merge", classDefCls, classDefCls, context.javaClass)
        val getType = classDefCls.getMethod("getType")
        for (cls in dex.javaClass.getMethod("getClasses").invoke(dex) as Iterable<*>) {
            cls ?: continue
            val existing = classByOrNull.invoke(patchClasses, getType.invoke(cls) as String)
            if (existing == null) { addClass.invoke(patchClasses, cls); continue }
            merge.invoke(merger, existing, cls, context).let { m -> if (m !== existing) addClass.invoke(patchClasses, m) }
        }
    }
}

private fun loadExtensionDex(context: BytecodePatchContext, cl: ClassLoader, bytes: ByteArray, extension: String): Any {
    val opcodes = context.javaClass.getMethod(OPCODES_GETTER).invoke(context)
    val opcodesCls = Class.forName("com.android.tools.smali.dexlib2.Opcodes", false, cl)
    runCatching { Class.forName("lanchon.multidexlib2.RawDexIO", false, cl).getMethod("readRawDexFile", ByteArray::class.java, Integer.TYPE, opcodesCls) }
        .getOrNull()?.let { return it.invoke(null, bytes, 0, opcodes) ?: error("Failed to decode bundled extension dex: $extension") }
    val fromStream = Class.forName("com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile", false, cl).getMethod("fromInputStream", opcodesCls, InputStream::class.java)
    return ByteArrayInputStream(bytes).use { fromStream.invoke(null, opcodes, it) } ?: error("Failed to decode bundled extension dex via dexlib2 fallback: $extension")
}
