package app.paprika.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile

/**
 * Helpers that turn "this managed method must behave differently" into edits of the
 * assemblies inside `libassembly-store.so`.
 *
 * Paprika 4 is a .NET for Android app whose code is one managed assembly. Its methods are
 * not reachable from DEX, so the patches edit IL in the assembly store and drop the AOT
 * images of the assemblies they change. Without the AOT image Mono JIT compiles the
 * patched IL (`RuntimeFeature.IsDynamicCodeSupported` is true in libarc.bin.so), which is
 * what makes an IL edit take effect at all: an AOT image would otherwise keep running the
 * code that was compiled before the edit.
 */
internal object IlKit {
    private const val LDC_I4_0 = 0x16
    private const val LDC_I4_1 = 0x17
    private const val LDC_I4_2 = 0x18
    private const val LDNULL = 0x14
    private const val RET = 0x2A
    private const val CALLVIRT = 0x6F

    val returnVoid = byteArrayOf(RET.toByte())
    val returnFalse = byteArrayOf(LDC_I4_0.toByte(), RET.toByte())
    val returnNull = byteArrayOf(LDNULL.toByte(), RET.toByte())
    val returnPremium = byteArrayOf(LDC_I4_2.toByte(), RET.toByte())

    /** Replaces every method named [method] declared on [type] with [code]. */
    fun replaceBody(
        assembly: String,
        namespace: String,
        type: String,
        method: String,
        code: ByteArray,
    ) = AssemblyStore.Edit(assembly) { bytes ->
        val managed = ManagedAssembly(bytes)
        val methods = managed.methodsOf(type, namespace).filter { it.name == method }
        if (methods.isEmpty()) {
            throw PatchException("$namespace.$type::$method was not found in $assembly")
        }
        methods.forEach { managed.replaceBody(it, code) }
        true
    }

    /**
     * Turns the final `ldc.i4.0; callvirt` of [method] into `ldc.i4.1; callvirt`, which is
     * how Paprika hides the debug settings entry (`FindPreference("Debug").Visible = false`).
     */
    fun lastBooleanArgumentTrue(assembly: String, namespace: String, type: String, method: String) =
        AssemblyStore.Edit(assembly) { bytes ->
            val managed = ManagedAssembly(bytes)
            val target = managed.methodsOf(type, namespace).firstOrNull { it.name == method }
                ?: throw PatchException("$namespace.$type::$method was not found in $assembly")
            val body = managed.bodyOf(target.rva)
            var found = -1
            var index = body.codeStart
            while (index + 6 < body.codeStart + body.codeSize) {
                if ((bytes[index].toInt() and 0xFF) == LDC_I4_0 &&
                    (bytes[index + 1].toInt() and 0xFF) == CALLVIRT &&
                    (bytes[index + 6].toInt() and 0xFF) == RET
                ) {
                    if (found >= 0) {
                        throw PatchException("$namespace.$type::$method has more than one trailing bool setter")
                    }
                    found = index
                }
                index++
            }
            if (found < 0) {
                throw PatchException("$namespace.$type::$method no longer ends with a hidden preference")
            }
            bytes[found] = LDC_I4_1.toByte()
            true
        }

    /** Applies [edits] to the assembly store of every ABI in the APK. */
    fun patchAssemblies(edits: List<AssemblyStore.Edit>) {
        val stores = listApkEntries("lib/").filter { it.substringAfterLast('/') == Constants.STORE_ENTRY_NAME }
        if (stores.isEmpty()) {
            throw PatchException("The APK has no ${Constants.STORE_ENTRY_NAME} assembly store")
        }
        stores.forEach { path ->
            val file = resourceFile(path)
            file.writeBytes(AssemblyStore.patch(file.readBytes(), edits))
        }
        println("Paprika patches: ${stores.size} assembly store(s), ${edits.size} edit group(s)")
        dropAotImages(edits.map { it.assemblyName }.toSet())
    }

    /**
     * Removes the AOT images of [assemblies]. Mono resolves an AOT image by assembly name
     * and keeps executing it even after the IL changed, so the images have to go for the
     * edited methods to run.
     */
    private fun dropAotImages(assemblies: Set<String>) {
        val names = assemblies.map { "libaot-$it.so" }.toSet()
        listApkEntries("lib/").forEach { entry ->
            val fileName = entry.substringAfterLast('/')
            if (fileName in names) deleteResource(entry)
        }
    }
}
