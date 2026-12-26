import app.morphe.patcher.patch.Patch
import java.io.DataInputStream
import java.lang.reflect.Modifier
import java.net.URLClassLoader
import java.nio.file.Files
import java.nio.file.Path
import java.util.TreeSet
import java.util.jar.JarFile

private fun exportsPatch(owner: Class<*>): Boolean =
    owner.fields.any { Modifier.isStatic(it.modifiers) && Patch::class.java.isAssignableFrom(it.type) } ||
        owner.methods.any {
            Modifier.isStatic(it.modifiers) && it.parameterCount == 0 && Patch::class.java.isAssignableFrom(it.returnType)
        }

/** パッチを実行せず、コンパイル済みバンドルから Morphe v1 の探索用インデックスを作る。 */
fun main(args: Array<String>) {
    val input = Path.of(args[0])
    val owners = TreeSet<String>()
    var major = 0
    JarFile(input.toFile()).use { jar ->
        URLClassLoader(arrayOf(input.toUri().toURL()), Patch::class.java.classLoader).use { loader ->
            for (entry in jar.entries()) {
                val path = entry.name
                if (!path.endsWith(".class") || path.startsWith("META-INF/")) continue
                DataInputStream(jar.getInputStream(entry)).use { data ->
                    require(data.readInt() == 0xcafebabe.toInt()) { path }
                    data.readUnsignedShort() // マイナーバージョンを読み飛ばす。
                    major = maxOf(major, data.readUnsignedShort())
                }
                val name = path.removeSuffix(".class").replace('/', '.')
                if (exportsPatch(Class.forName(name, false, loader))) owners.add(name)
            }
        }
    }
    check(owners.isNotEmpty()) { "Bundle exports no patches" }
    Files.writeString(Path.of(args[1]), "version=1\nmax-class-file-version=$major\n" + owners.joinToString("\n") + "\n")
}
