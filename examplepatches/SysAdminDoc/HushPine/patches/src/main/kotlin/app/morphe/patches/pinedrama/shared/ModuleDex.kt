/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/** The file PineDrama's on-demand chat module keeps its code in, one per ABI under `lib/`. */
internal const val CHAT_MODULE_LIBRARY = "libdex_df_im_bootfinish.so"

/** The ABIs PineDrama ships. */
internal val MODULE_ABIS = listOf("arm64-v8a", "armeabi-v7a")

/** `classes.dex`, `classes2.dex` and so on, the only names Android reads code from. */
private val DEX_ENTRY = Regex("""classes([2-9]|[1-9]\d+)?\.dex""")

/** The ID Android's own tools give an extra field that only pads an entry into place. */
private const val ALIGNMENT_EXTRA_ID = 0xD935

private const val STORED_ALIGNMENT = 4

/** What a method in a module is found by: its shape, then the string constants it loads. */
internal class ModuleMethod(
    val what: String,
    val parameters: List<String>,
    val strings: List<String>,
    val name: String? = null,
    val matches: (Method) -> Boolean = { true },
) {
    fun takes(method: Method): Boolean {
        if (name != null && method.name != name) return false
        val types = method.parameterTypes
        if (types.size != parameters.size) return false
        // "L" stands for any object, since PineDrama's own type names move with every build.
        if (types.indices.any { index ->
                val type = types[index].toString()
                if (parameters[index] == "L") !type.startsWith("L") else type != parameters[index]
            }
        ) {
            return false
        }
        if (!matches(method)) return false
        val loaded = method.implementation?.instructions?.mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        } ?: return false
        return strings.all { wanted -> loaded.any { wanted in it } }
    }
}

/**
 * The code of one of PineDrama's on-demand modules.
 *
 * Play delivers a module as a split APK whose code isn't in a `classes.dex` the patcher reads. It
 * sits in `lib/<abi>/libdex_<module>.so`, which is a plain ZIP of dex files under a library's
 * name. PineDrama's loader appends that file to the app's own class path once the module is
 * installed, and checks nothing about its contents.
 *
 * [write] leaves the module's own dex files as they are. The edited classes go into a small dex
 * put in front of them, since Android takes the first definition of a class it meets. Rewriting
 * in place isn't possible: one of the chat module's two dex files is within a hundred method
 * references of the format's limit, and writing 17 MB of code out again would be slow on a phone.
 */
internal class ModuleDex private constructor(private val entries: List<Entry>) {
    private class Entry(val name: String, val bytes: ByteArray, val stored: Boolean)

    private val code: List<DexBackedDexFile> = entries
        .filter { DEX_ENTRY.matches(it.name) }
        .sortedBy { dexNumber(it.name) }
        .map { DexBackedDexFile.fromInputStream(null, ByteArrayInputStream(it.bytes)) }

    /** By type, the first definition only, which is the one Android uses. */
    private val classes: Map<String, ClassDef> = LinkedHashMap<String, ClassDef>().apply {
        for (dex in code) for (classDef in dex.classes) putIfAbsent(classDef.type, classDef)
    }

    private val edited = LinkedHashMap<String, MutableClass>()

    val classCount: Int get() = classes.size

    /** Every method [wanted] takes, with the class that has it. */
    fun find(wanted: ModuleMethod): List<Pair<ClassDef, Method>> = classes.values.flatMap { classDef ->
        classDef.methods.filter(wanted::takes).map { classDef to it }
    }

    /** The one method [wanted] takes, ready to edit. None or several fails [patch]. */
    fun edit(patch: String, wanted: ModuleMethod): MutableMethod {
        val found = find(wanted)
        if (found.size != 1) {
            throw PatchException(
                "$patch: expected one method in PineDrama's chat module for ${wanted.what}, found ${found.size}" +
                    found.joinToString(prefix = " (", postfix = ")") { (owner, method) -> "${owner.type}->${method.name}" }
                        .takeIf { found.isNotEmpty() }.orEmpty() + ".",
            )
        }
        val (owner, method) = found.single()
        return edit(patch, owner.type).methods.single {
            it.name == method.name && it.returnType == method.returnType &&
                it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
        }
    }

    /** The class [type] of this module, ready to edit. */
    fun edit(patch: String, type: String): MutableClass = edited.getOrPut(type) {
        MutableClass(classes[type] ?: throw PatchException("$patch: PineDrama's chat module has no class $type."))
    }

    /** The module with the edited classes in front of its own code. */
    fun write(): ByteArray {
        if (edited.isEmpty()) throw PatchException("Nothing in PineDrama's chat module was edited.")
        val pool = DexPool(code.first().opcodes)
        edited.values.forEach(pool::internClass)
        val front = MemoryDataStore()
        pool.writeTo(front)

        val first = entries.first { DEX_ENTRY.matches(it.name) }
        val moved = listOf(Entry("classes.dex", front.data, first.stored)) + entries.map { entry ->
            if (DEX_ENTRY.matches(entry.name)) {
                Entry("classes${dexNumber(entry.name) + 1}.dex", entry.bytes, entry.stored)
            } else {
                entry
            }
        }
        return zip(moved)
    }

    companion object {
        /** The module in [file], or null when the file holds no code: an emptied library, or one that isn't a ZIP. */
        fun read(file: File): ModuleDex? {
            val zip = try {
                ZipFile(file)
            } catch (_: ZipException) {
                return null
            }
            val entries = zip.use {
                it.entries().asSequence().filterNot(ZipEntry::isDirectory).map { entry ->
                    Entry(entry.name, it.getInputStream(entry).use { input -> input.readBytes() }, entry.method == ZipEntry.STORED)
                }.toList()
            }
            return if (entries.any { DEX_ENTRY.matches(it.name) }) ModuleDex(entries) else null
        }

        private fun dexNumber(name: String): Int =
            DEX_ENTRY.matchEntire(name)!!.groupValues[1].ifEmpty { "1" }.toInt()

        /**
         * Entries that were stored stay stored, on a four byte boundary: Android maps such a dex
         * straight from the file, and unpacks a copy into memory when it isn't aligned.
         */
        private fun zip(entries: List<Entry>): ByteArray {
            val output = ByteArrayOutputStream(entries.sumOf { it.bytes.size + 256 })
            ZipOutputStream(output).use { zip ->
                for (entry in entries) {
                    zip.putNextEntry(
                        ZipEntry(entry.name).apply {
                            // A fixed date, so the same input always gives the same bytes. It has to be one
                            // a ZIP can hold: for a day before 1980 Java writes a second time field after
                            // the padding, which moves the code off its boundary.
                            time = ENTRY_TIME
                            if (entry.stored) {
                                method = ZipEntry.STORED
                                size = entry.bytes.size.toLong()
                                compressedSize = size
                                crc = CRC32().apply { update(entry.bytes) }.value
                                zip.flush()
                                extra = padding(output.size() + LOCAL_HEADER + entry.name.toByteArray().size)
                            }
                        },
                    )
                    zip.write(entry.bytes)
                    zip.closeEntry()
                }
            }
            return output.toByteArray()
        }

        private const val LOCAL_HEADER = 30

        /** January 1, 1981, a year clear of the ZIP format's first day in every time zone. */
        private const val ENTRY_TIME = 347_155_200_000L

        /** An extra field that ends on the boundary when it starts at [start]. */
        private fun padding(start: Int): ByteArray {
            val header = 6
            val fill = (STORED_ALIGNMENT - (start + header) % STORED_ALIGNMENT) % STORED_ALIGNMENT
            val length = header - 4 + fill
            return ByteArray(header + fill).also {
                it[0] = (ALIGNMENT_EXTRA_ID and 0xFF).toByte()
                it[1] = (ALIGNMENT_EXTRA_ID shr 8).toByte()
                it[2] = length.toByte()
                it[4] = STORED_ALIGNMENT.toByte()
            }
        }
    }
}
