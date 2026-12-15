import org.jetbrains.org.objectweb.asm.AnnotationVisitor
import org.jetbrains.org.objectweb.asm.ClassReader
import org.jetbrains.org.objectweb.asm.ClassVisitor
import org.jetbrains.org.objectweb.asm.ClassWriter
import org.jetbrains.org.objectweb.asm.FieldVisitor
import org.jetbrains.org.objectweb.asm.Handle
import org.jetbrains.org.objectweb.asm.Label
import org.jetbrains.org.objectweb.asm.MethodVisitor
import org.jetbrains.org.objectweb.asm.Opcodes
import org.jetbrains.org.objectweb.asm.Type
import org.jetbrains.org.objectweb.asm.commons.ClassRemapper
import org.jetbrains.org.objectweb.asm.commons.Remapper
import java.io.File
import java.util.jar.JarEntry
import java.util.jar.JarFile
import java.util.jar.JarOutputStream

private fun hasForbiddenKotlinType(text: String?): Boolean {
    if (text == null) return false
    return "Lkotlin/" in text || text.startsWith("kotlin/")
}

/**
 * Remaps Kotlin compiler assertions / equality / companion marker references in an extension JAR
 * to extension-private compat classes under `app/bettercord/compat/<ext>/`, drops Kotlin SMAP debug
 * extension annotations, and fails if any bytecode reference to host `kotlin/...` types remains.
 */
fun main(args: Array<String>) {
    require(args.size == 4) { "Usage: compat_relocate <ext> <inJar> <compatClassesDir> <outJar>" }
    val ext = args[0]
    val inJar = File(args[1])
    val compatDir = File(args[2])
    val outJar = File(args[3])
    val prefix = "app/bettercord/compat/$ext"
    val mapping = mapOf(
        "kotlin/jvm/internal/Intrinsics" to "$prefix/Intrinsics",
        "kotlin/jvm/internal/DefaultConstructorMarker" to "$prefix/DefaultConstructorMarker"
    )
    val remapper = object : Remapper() {
        override fun map(internalName: String): String = mapping[internalName] ?: internalName
    }
    val leftover = mutableListOf<String>()

    JarOutputStream(outJar.outputStream()).use { out ->
        JarFile(inJar).use { jar ->
            for (entry in jar.entries()) {
                if (entry.isDirectory) continue
                val bytes = jar.getInputStream(entry).readBytes()
                if (!entry.name.endsWith(".class")) {
                    out.putNextEntry(JarEntry(entry.name))
                    out.write(bytes)
                    out.closeEntry()
                    continue
                }
                val cr = ClassReader(bytes)
                val cw = ClassWriter(0)
                val cv = object : ClassRemapper(cw, remapper) {
                    override fun visitAnnotation(descriptor: String?, visible: Boolean): AnnotationVisitor? {
                        if (descriptor == "Lkotlin/jvm/internal/SourceDebugExtension;" ||
                            descriptor == "Lkotlin/Metadata;" ||
                            descriptor == "Lkotlin/jvm/JvmStatic;") return null
                        return super.visitAnnotation(descriptor, visible)
                    }
                }
                cr.accept(cv, 0)
                val outBytes = cw.toByteArray()
                ClassReader(outBytes).accept(object : ClassVisitor(Opcodes.ASM9) {
                    override fun visit(v: Int, a: Int, n: String?, s: String?, sup: String?, ifaces: Array<out String>?) {
                        val checkTypes = listOfNotNull(sup) + (ifaces?.toList() ?: emptyList())
                        for (t in checkTypes) if (t.startsWith("kotlin/")) leftover += "$n extends/implements $t"
                    }
                    override fun visitField(a: Int, name: String?, desc: String?, s: String?, v: Any?): FieldVisitor? {
                        if (hasForbiddenKotlinType(desc)) leftover += "${entry.name} field $name:$desc"
                        return null
                    }
                    override fun visitMethod(a: Int, name: String?, desc: String?, s: String?, e: Array<out String>?): MethodVisitor {
                        if (hasForbiddenKotlinType(desc)) leftover += "${entry.name} method $name$desc"
                        if (e != null) for (ex in e) if (ex.startsWith("kotlin/")) leftover += "${entry.name} throws $ex"
                        return object : MethodVisitor(Opcodes.ASM9) {
                            override fun visitMethodInsn(op: Int, owner: String?, m: String?, d: String?, itf: Boolean) {
                                if (hasForbiddenKotlinType(owner) || hasForbiddenKotlinType(d)) {
                                    leftover += "${entry.name} calls $owner->$m$d"
                                }
                            }
                            override fun visitFieldInsn(op: Int, owner: String?, f: String?, d: String?) {
                                if (hasForbiddenKotlinType(owner) || hasForbiddenKotlinType(d)) {
                                    leftover += "${entry.name} accesses $owner->$f:$d"
                                }
                            }
                            override fun visitTypeInsn(op: Int, type: String?) {
                                if (hasForbiddenKotlinType(type)) leftover += "${entry.name} uses type $type"
                            }
                            override fun visitMultiANewArrayInsn(desc: String?, numDimensions: Int) {
                                if (hasForbiddenKotlinType(desc)) leftover += "${entry.name} multianewarray $desc"
                            }
                            override fun visitTryCatchBlock(start: Label?, end: Label?, handler: Label?, type: String?) {
                                if (hasForbiddenKotlinType(type)) leftover += "${entry.name} catches $type"
                            }
                            override fun visitLdcInsn(value: Any?) {
                                val text = (value as? Type)?.descriptor ?: (value as? Handle)?.let { "${it.owner}:${it.desc}" }
                                if (hasForbiddenKotlinType(text)) leftover += "${entry.name} ldc $text"
                            }
                            override fun visitInvokeDynamicInsn(name: String?, desc: String?, bsm: Handle?, vararg args: Any?) {
                                if (hasForbiddenKotlinType(desc) || hasForbiddenKotlinType(bsm?.owner) || hasForbiddenKotlinType(bsm?.desc)) {
                                    leftover += "${entry.name} invokedynamic $name$desc"
                                }
                            }
                        }
                    }
                }, 0)
                out.putNextEntry(JarEntry(entry.name))
                out.write(outBytes)
                out.closeEntry()
            }
        }
        compatDir.walkTopDown().filter { it.isFile && it.name.endsWith(".class") }.forEach { cls ->
            val rel = cls.relativeTo(compatDir).path.replace(File.separatorChar, '/')
            out.putNextEntry(JarEntry(rel))
            out.write(cls.readBytes())
            out.closeEntry()
        }
    }
    if (leftover.isNotEmpty()) {
        outJar.delete()
        error("Unsafe host Kotlin helper in $ext:\n" + leftover.distinct().joinToString("\n"))
    }
}
