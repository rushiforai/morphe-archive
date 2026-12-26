// Writes META-INF/morphe/patch-classes, the index Morphe Patcher 2.9.0+ reads to load only the classes that
// hold patches, as the Morphe patches Gradle plugin does. Same rule as PatchLoader: a public static field
// holding a patch, or a public static method without parameters returning one.
// Usage: java -cp <patcher jars>:tools/out PatchIndexKt <class directory> <output file>

import app.morphe.patcher.patch.Patch
import java.io.DataInputStream
import java.io.File
import java.lang.reflect.Modifier
import java.net.URLClassLoader

fun main(args: Array<String>) {
    val (classes, out) = args.map(::File)
    val files = classes.walk().filter { it.isFile && it.name.endsWith(".class") }.toList()
    val loader = URLClassLoader(arrayOf(classes.toURI().toURL()), Patch::class.java.classLoader)

    // The newest major class file version, from the header (magic, minor, major).
    val maxVersion = files.maxOf { file ->
        DataInputStream(file.inputStream()).use { it.readInt(); it.readUnsignedShort(); it.readUnsignedShort() }
    }

    val names = files.map { it.relativeTo(classes).path.removeSuffix(".class").replace(File.separatorChar, '.') }
        .filter { name ->
            val cls = Class.forName(name, false, loader)
            fun ok(modifiers: Int) = Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers)
            Modifier.isPublic(cls.modifiers) && (
                cls.fields.any { Patch::class.java.isAssignableFrom(it.type) && ok(it.modifiers) } ||
                    cls.methods.any {
                        Patch::class.java.isAssignableFrom(it.returnType) && it.parameterCount == 0 && ok(it.modifiers)
                    }
                )
        }
        .sorted()

    out.parentFile.mkdirs()
    out.writeText((listOf("version=1", "max-class-file-version=$maxVersion") + names).joinToString("\n", postfix = "\n"))
    println("${names.size} patch classes indexed in $out")
}
