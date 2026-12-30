package util

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.File
import kotlin.system.exitProcess

/*
 * The patches call into the extensions through smali text, like
 * "invoke-static { v0 }, Lapp/southstar21/extension/...;->hook(Landroid/view/View;)V". Nothing checks that
 * text when the patches compile or apply: a renamed or re-typed Java method still patches fine and then
 * throws NoSuchMethodError inside the app's own code. This check reads every string in the compiled
 * patches (the Kotlin compiler has already put the class constants into them) and resolves each
 * reference into app/southstar21/extension against the extension dex that ships in the .mpp.
 *
 * That only works for references the compiler can see whole: keep the extension class descriptors in
 * const vals, and build each reference as one string, not from a name that is only known at patch time.
 *
 * Arguments: <report file> <patch source root> <dirs with the compiled patches and the .mpe files>...
 */

private const val EXTENSION = "Lapp/southstar21/extension/"
private const val PATCHES = "app/southstar21/patches/"

private const val TYPE = """\[*(?:[ZBSCIJFDV]|L[^;\s]+;)"""
private val CLASS_REF = Regex("""Lapp/southstar21/extension/[A-Za-z0-9_$/]+;""")
private val METHOD_REF = Regex("""^->([^\s(:,{}\x01]+)\(((?:$TYPE)*)\)($TYPE)""")
private val FIELD_REF = Regex("""^->([^\s(:,{}\x01]+):($TYPE)""")
private val OPCODE = Regex("""^\s*(invoke-[a-z]+|[si](?:get|put))""")

/** A string in a compiled patch class, and the source file the class came from. */
private class PatchString(val app: String?, val source: String, val text: String)

private class Problem(val source: String, val reference: String, val what: String)

fun main(args: Array<String>) {
    val report = File(args[0])
    val sourceRoot = File(args[1])
    val inputs = args.drop(2).map(::File).filter { it.exists() }.flatMap { it.walk().filter(File::isFile) }

    // One dex per extension, keyed by its name (instagram, youtubemusic), like the patch packages.
    val dexes = inputs.filter { it.extension == "mpe" }.associate { file ->
        val dex = BufferedInputStream(file.inputStream()).use { DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it) }
        file.nameWithoutExtension.removePrefix("southstar21-") to dex.classes.associateBy { it.type }
    }
    if (dexes.isEmpty()) fail("no extension (.mpe) found in ${args.drop(2)}")
    val allClasses = dexes.values.fold(emptyMap<String, ClassDef>()) { all, classes -> all + classes }

    val strings = inputs.filter { it.extension == "class" }.flatMap(::patchStrings)
    val problems = mutableListOf<Problem>()
    val checked = sortedSetOf<String>()
    for (string in strings) {
        val classes = dexes[string.app] ?: allClasses
        for (lineText in string.text.lines()) {
            for (match in CLASS_REF.findAll(lineText)) {
                val type = match.value
                val rest = lineText.substring(match.range.last + 1)
                val reference = if (rest.startsWith("->")) type + rest.takeWhile { !it.isWhitespace() } else type
                checked += reference
                problemWith(classes, type, rest, OPCODE.find(lineText)?.groupValues?.get(1))?.let {
                    problems += Problem(string.source, reference, it)
                }
            }
        }
    }

    val unique = problems.distinctBy { it.source to it.reference }
    // The task runs in the patches project, so paths in the message start at the repository root.
    val repository = File("").absoluteFile.parentFile
    if (unique.isNotEmpty()) {
        val message = unique.joinToString("\n") { problem ->
            val line = lineOf(File(sourceRoot, problem.source), problem.reference)
            "  ${File(sourceRoot, problem.source).relativeTo(repository)}${line?.let { ":$it" } ?: ""}\n" +
                "    ${problem.reference.replace("\u0001", "<runtime value>")}\n    ${problem.what}"
        }
        fail("${unique.size} reference(s) from the patches into the extensions don't resolve:\n$message")
    }
    report.parentFile.mkdirs()
    report.writeText(checked.joinToString("\n", postfix = "\n"))
    val members = checked.count { "->" in it }
    println("Extension references: $members members and ${checked.size - members} classes checked, all resolve.")
}

/** Returns what is wrong with the reference to [type] followed by [rest], or null if it resolves. */
private fun problemWith(classes: Map<String, ClassDef>, type: String, rest: String, opcode: String?): String? {
    val classDef = classes[type] ?: return "no class $type in the extension"
    if (!rest.startsWith("->")) return null
    if (!AccessFlags.PUBLIC.isSet(classDef.accessFlags)) return "$type is not public"

    METHOD_REF.find(rest)?.let { match ->
        val (name, parameters, returnType) = match.destructured
        val wanted = "$name($parameters)$returnType"
        val method = hierarchy(classes, classDef).flatMap { it.methods }.firstOrNull {
            it.name == name && "(${it.parameterTypes.joinToString("")})${it.returnType}" == "($parameters)$returnType"
        }
        if (method == null) {
            val sameName = hierarchy(classes, classDef).flatMap { it.methods }.filter { it.name == name }
                .map { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }.toList()
            return "no method $wanted in ${simpleName(type)}" +
                if (sameName.isEmpty()) "" else ", it has ${sameName.joinToString()}"
        }
        if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) return "$wanted is not public"
        val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
        return when {
            opcode == "invoke-static" && !isStatic -> "$wanted is not static, but the call is invoke-static"

            opcode != null && opcode != "invoke-static" && opcode.startsWith("invoke-") && isStatic ->
                "$wanted is static, but the call is $opcode"

            opcode == "invoke-interface" && !AccessFlags.INTERFACE.isSet(classDef.accessFlags) ->
                "${simpleName(type)} is not an interface, but the call is invoke-interface"

            else -> null
        }
    }

    FIELD_REF.find(rest)?.let { match ->
        val (name, fieldType) = match.destructured
        val field = hierarchy(classes, classDef).flatMap { it.fields }.firstOrNull { it.name == name && it.type == fieldType }
            ?: return "no field $name:$fieldType in ${simpleName(type)}"
        if (!AccessFlags.PUBLIC.isSet(field.accessFlags)) return "$name is not public"
        val isStatic = AccessFlags.STATIC.isSet(field.accessFlags)
        return when {
            opcode == "sget" || opcode == "sput" -> if (isStatic) null else "$name is not static, but the access is $opcode"
            opcode == "iget" || opcode == "iput" -> if (isStatic) "$name is static, but the access is $opcode" else null
            else -> null
        }
    }

    // A name built at patch time can't be checked. Build the whole reference as one constant string.
    return "the member is not a constant (or not valid smali), so it can't be checked"
}

/** The class and its superclasses and interfaces, as far as the extension has them. */
private fun hierarchy(classes: Map<String, ClassDef>, start: ClassDef): Sequence<ClassDef> = sequence {
    val seen = mutableSetOf<String>()
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val classDef = queue.removeFirst()
        if (!seen.add(classDef.type)) continue
        yield(classDef)
        (listOfNotNull(classDef.superclass) + classDef.interfaces).mapNotNullTo(queue) { classes[it] }
    }
}

private fun simpleName(type: String) = type.substringAfterLast('/').removeSuffix(";")

/** The first line in [file] that names the member of [reference], for the error message. */
private fun lineOf(file: File, reference: String): Int? {
    if (!file.exists()) return null
    val member = reference.substringAfter("->", "").takeWhile { it != '(' && it != ':' && it != '\u0001' }
    val lines = file.readLines()
    if (member.isEmpty() && '\u0001' in reference) {
        // A member name from a template, like "$CLASS->$name()V".
        val tail = reference.substringAfterLast('\u0001')
        val index = lines.indexOfFirst { "->$" in it && tail in it }
        if (index >= 0) return index + 1
    }
    val needles = if (member.isEmpty()) {
        listOf(simpleName(reference.substringBefore("->")))
    } else {
        listOf("->$member(", "->$member:", "$member(", member)
    }
    for (needle in needles) {
        val index = lines.indexOfFirst { needle in it }
        if (index >= 0) return index + 1
    }
    return null
}

/**
 * Every string constant of a compiled class: its constant pool's UTF-8 entries, which hold the string
 * literals and the templates of string concatenation (with constants already folded in, and \u0001
 * where a value is only known at run time).
 */
private fun patchStrings(file: File): List<PatchString> {
    DataInputStream(BufferedInputStream(file.inputStream())).use { input ->
        check(input.readInt() == 0xCAFEBABE.toInt()) { "$file is not a class file" }
        input.skipBytes(4)
        val count = input.readUnsignedShort()
        val utf8 = arrayOfNulls<String>(count)
        val classNames = IntArray(count)
        var index = 1
        while (index < count) {
            when (val tag = input.readUnsignedByte()) {
                1 -> utf8[index] = input.readUTF()

                7 -> classNames[index] = input.readUnsignedShort()

                8, 16, 19, 20 -> input.skipBytes(2)

                15 -> input.skipBytes(3)

                3, 4, 9, 10, 11, 12, 17, 18 -> input.skipBytes(4)

                5, 6 -> {
                    input.skipBytes(8)
                    index++
                }

                else -> error("$file: unknown constant pool tag $tag")
            }
            index++
        }
        input.skipBytes(2)
        val className = utf8[classNames[input.readUnsignedShort()]]!!
        input.skipBytes(2)
        input.skipBytes(2 * input.readUnsignedShort())
        repeat(2) {
            // Fields, then methods.
            repeat(input.readUnsignedShort()) {
                input.skipBytes(6)
                repeat(input.readUnsignedShort()) {
                    input.skipBytes(2)
                    input.skipBytes(input.readInt())
                }
            }
        }
        var sourceFile: String? = null
        repeat(input.readUnsignedShort()) {
            val name = utf8[input.readUnsignedShort()]
            val length = input.readInt()
            if (name == "SourceFile") {
                sourceFile = utf8[input.readUnsignedShort()]
                input.skipBytes(length - 2)
            } else {
                input.skipBytes(length)
            }
        }
        val packagePath = className.substringBeforeLast('/', "")
        val source = "$packagePath/${sourceFile ?: (className.substringAfterLast('/') + ".kt")}"
        val app = packagePath.removePrefix(PATCHES).takeIf { packagePath.startsWith(PATCHES) }?.substringBefore('/')
        return utf8.filterNotNull().filter { EXTENSION in it }.map { PatchString(app, source, it) }
    }
}

private fun fail(message: String): Nothing {
    System.err.println("Extension reference check failed: $message")
    exitProcess(1)
}
