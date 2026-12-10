package app.morphe

import app.morphe.patches.shared.compat.AppCompatibilities
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The compiled patches make no floating-point JDK call that Morphe Manager's 32-bit ARM JVM can get
 * wrong while patching. Manager 2.10.2 and later patch in an OpenJDK 25 build of their own, and on
 * 32-bit ARM phones its interpreter answers java.lang.Math's pow, exp, log, sqrt, abs(double) and the
 * like with garbage (Hushfacebook #685: Math.pow(2.0, 10.0) came back 1.0 on the S22's AArch32 side).
 * Double's and Float's isInfinite and isFinite take Math.abs inside the JDK. The float and double bit
 * conversions are native intrinsics nobody has checked on that JVM, so matchers compare a float
 * literal's bit pattern as an int constant instead (DisableChannelPullPatch, SettingsPatch). A patch
 * that needs real math should port Hushfacebook's PatcherMath (StrictMath.exp and log plus arithmetic,
 * which that JVM answers right) and add its functions to [CHECKED]. Calls made inside the JDK, such as
 * String.format's %f, aren't seen here.
 *
 * Adapted from Hushfacebook's PatcherMathCallsTest, https://github.com/SysAdminDoc/Hushfacebook at 16e3b7cc1.
 */
class PatchTimeFloatCallsTest {
    @Test
    fun patchesMakeNoFloatingPointCallMorphes32BitJvmCanGetWrong() {
        val classes = File(AppCompatibilities::class.java.protectionDomain.codeSource.location.toURI())
        assertTrue("the compiled patches aren't a folder: $classes", classes.isDirectory)
        val files = classes.walkTopDown().filter { it.isFile && it.name.endsWith(".class") }.toList()
        assertTrue("only ${files.size} compiled classes found in $classes", files.size > 500)

        val offenders = files.flatMap { file ->
            methodReferences(file.readBytes())
                .filter { (owner, name, descriptor) -> refused(owner, name, descriptor) }
                .map { (owner, name, descriptor) -> "${file.relativeTo(classes).invariantSeparatorsPath}: $owner.$name$descriptor" }
        }.distinct().sorted()
        assertEquals("use int bit patterns or Hushfacebook's PatcherMath", emptyList<String>(), offenders)
    }

    @Test
    fun theClassReaderSeesTheCallsItShouldRefuse() {
        val bytes = Planted::class.java.classLoader.getResourceAsStream(
            Planted::class.java.name.replace('.', '/') + ".class",
        )!!.use { it.readBytes() }
        val calls = methodReferences(bytes).filter { (owner, name, descriptor) -> refused(owner, name, descriptor) }
            .map { "${it.first}.${it.second}${it.third}" }
        assertTrue(calls.toString(), "java/lang/Math.pow(DD)D" in calls)
        assertTrue(calls.toString(), "java/lang/Double.isInfinite(D)Z" in calls)
        assertTrue(calls.toString(), "java/lang/Float.floatToIntBits(F)I" in calls)
    }

    private class Planted {
        @Suppress("unused")
        fun square(x: Double) = Math.pow(x, 2.0)

        @Suppress("unused")
        fun endless(x: Double) = x.isInfinite()

        @Suppress("unused")
        fun bits(x: Float) = x.toBits()
    }

    private fun refused(owner: String, name: String, descriptor: String): Boolean {
        val call = "$owner.$name$descriptor"
        if (call in ABS_INSIDE || call in BIT_CONVERSIONS) return true
        return owner in MATH_CLASSES && takesFloatingPoint(descriptor) && call !in CHECKED
    }

    private fun takesFloatingPoint(descriptor: String): Boolean =
        descriptor.replace(Regex("L[^;]*;"), "").any { it == 'D' || it == 'F' }

    /** The (owner, name, descriptor) of every method a class file's constant pool refers to. */
    private fun methodReferences(bytes: ByteArray): List<Triple<String, String, String>> {
        val input = DataInputStream(ByteArrayInputStream(bytes))
        check(input.readInt() == 0xCAFEBABE.toInt()) { "not a class file" }
        input.readUnsignedShort()
        input.readUnsignedShort()
        val count = input.readUnsignedShort()
        val utf8 = arrayOfNulls<String>(count)
        val className = IntArray(count)
        val nameOf = IntArray(count)
        val typeOf = IntArray(count)
        val methods = mutableListOf<Pair<Int, Int>>()
        var index = 1
        while (index < count) {
            when (val tag = input.readUnsignedByte()) {
                1 -> utf8[index] = input.readUTF()
                3, 4 -> input.readInt()
                5, 6 -> {
                    input.readLong()
                    index++
                }
                7 -> className[index] = input.readUnsignedShort()
                8, 16, 19, 20 -> input.readUnsignedShort()
                9 -> input.readInt()
                10, 11 -> methods += input.readUnsignedShort() to input.readUnsignedShort()
                12 -> {
                    nameOf[index] = input.readUnsignedShort()
                    typeOf[index] = input.readUnsignedShort()
                }
                15 -> {
                    input.readUnsignedByte()
                    input.readUnsignedShort()
                }
                17, 18 -> input.readInt()
                else -> error("constant pool tag $tag")
            }
            index++
        }
        return methods.map { (owner, nameAndType) ->
            Triple(utf8[className[owner]]!!, utf8[nameOf[nameAndType]]!!, utf8[typeOf[nameAndType]]!!)
        }
    }

    private companion object {
        val MATH_CLASSES = setOf("java/lang/Math", "java/lang/StrictMath")

        /** JDK 25's checks built on Math.abs, which Kotlin's isFinite() and isInfinite() compile to. */
        val ABS_INSIDE = setOf(
            "java/lang/Double.isInfinite(D)Z",
            "java/lang/Double.isFinite(D)Z",
            "java/lang/Float.isInfinite(F)Z",
            "java/lang/Float.isFinite(F)Z",
        )

        /** Kotlin's toBits(), toRawBits() and fromBits() compile to these. */
        val BIT_CONVERSIONS = setOf(
            "java/lang/Float.floatToIntBits(F)I",
            "java/lang/Float.floatToRawIntBits(F)I",
            "java/lang/Float.intBitsToFloat(I)F",
            "java/lang/Double.doubleToLongBits(D)J",
            "java/lang/Double.doubleToRawLongBits(D)J",
            "java/lang/Double.longBitsToDouble(J)D",
        )

        /** Seen right on morphe-jvm jdk-25.0.5.1-1's 32-bit ARM build, cold and warm (Hushfacebook, 2026-12-06, S22). */
        val CHECKED = setOf(
            "java/lang/StrictMath.exp(D)D",
            "java/lang/StrictMath.log(D)D",
            "java/lang/Math.max(DD)D",
            "java/lang/Math.min(DD)D",
            "java/lang/Math.fma(DDD)D",
            "java/lang/Math.ceil(D)D",
            "java/lang/Math.floor(D)D",
            "java/lang/Math.round(D)J",
            "java/lang/Math.round(F)I",
            "java/lang/Math.signum(D)D",
            "java/lang/Math.toDegrees(D)D",
        )
    }
}
