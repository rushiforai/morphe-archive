import app.morphe.patcher.patch.PatchException
import app.template.patches.brave.ntp.wallpaper.readWallpaperImage
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import com.reandroid.arsc.chunk.TableBlock
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.awt.image.BufferedImage
import java.io.File
import java.util.zip.ZipFile
import javax.imageio.ImageIO

private const val NW_BACKGROUND_IMAGE = "Lorg/chromium/chrome/browser/ntp_background_images/model/BackgroundImage;"
private const val NW_EXTENSION = "Lapp/template/extension/brave/ntp/NtpWallpaper;"
private const val NW_DECODE_PARAMS = "Landroid/content/res/Resources;ILandroid/graphics/BitmapFactory\$Options;"
private const val NW_ASSET = "assets/heval_ntp_wallpaper"

class BraveNtpWallpaperSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    /** Opcode, registers, literal and reference: equal lists mean identical code. */
    private fun Instruction.sig(): String = buildString {
        append(opcode)
        if (this@sig is OneRegisterInstruction) append(" a=").append(registerA)
        if (this@sig is TwoRegisterInstruction) append(" b=").append(registerB)
        if (this@sig is ThreeRegisterInstruction) append(" c=").append(registerC)
        if (this@sig is FiveRegisterInstruction) append(" regs=").append(listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount))
        if (this@sig is RegisterRangeInstruction) append(" range=").append(startRegister).append('+').append(registerCount)
        if (this@sig is NarrowLiteralInstruction) append(" n=").append(narrowLiteral)
        if (this@sig is WideLiteralInstruction) append(" w=").append(wideLiteral)
        if (this@sig is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(reference))
    }

    private fun List<ClassDef>.catalogGetter(): Method = flatMap { cls ->
        val builds = cls.methods.any { m ->
            m.name == "<clinit>" && m.instructions().any {
                it.opcode == Opcode.IPUT && it.fieldRef()?.definingClass == NW_BACKGROUND_IMAGE && it.fieldRef()?.type == "I"
            }
        }
        if (!builds) emptyList() else cls.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == NW_BACKGROUND_IMAGE && it.parameterTypes.isEmpty()
        }
    }.single()

    private fun List<ClassDef>.loader(): Method = flatMap { it.methods }.single { m ->
        m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "getCalculatedBitmap: " }
    }

    private fun Instruction.isDecodeResource(owner: String) = methodRef()?.let {
        it.definingClass == owner && it.name == "decodeResource" && it.parameterTypes.joinToString("") == NW_DECODE_PARAMS
    } == true

    @Test
    fun `custom new tab wallpaper stores the image as an asset and routes the NTP background to it`() {
        val root = repoRoot()
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        // A small generated test image.
        val image = File(workDir, "wallpaper.png")
        val pixels = BufferedImage(64, 48, BufferedImage.TYPE_INT_RGB).apply {
            for (x in 0 until width) for (y in 0 until height) setRGB(x, y, (x * 4 shl 16) or (y * 5 shl 8) or 0x40)
        }
        assertTrue(ImageIO.write(pixels, "png", image), "test PNG written")
        val imageBytes = image.readBytes()

        // Option validation: a missing file and a non-image file fail with a clear message, the PNG passes.
        val missing = assertThrows(PatchException::class.java) { readWallpaperImage(File(workDir, "nope.png").path) }
        assertTrue(missing.message!!.contains("not found"), missing.message)
        val text = File(workDir, "notes.png").apply { writeText("not an image") }
        val notImage = assertThrows(PatchException::class.java) { readWallpaperImage(text.path) }
        assertTrue(notImage.message!!.contains("not a PNG"), notImage.message)
        assertThrows(PatchException::class.java) { readWallpaperImage("  ") }
        assertArrayEquals(imageBytes, readWallpaperImage(image.path))

        var patchedApk: File? = null
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.brave.browser",
            version = "1.101.67",
            // With Disable ads, which also changes the NTP image path (sponsored factory returns null): no overlap.
            patchNames = setOf("Custom new tab wallpaper", "Disable ads"),
            options = mapOf("Custom new tab wallpaper" to mapOf("wallpaperFile" to image.absolutePath)),
            onPatchedApk = { patchedApk = File(workDir, "kept-patched.apk").also { copy -> it.copyTo(copy, overwrite = true) } },
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val stock = patchedApkClasses(apk)
        val byType = classes.associateBy { it.type }
        val stockByType = stock.associateBy { it.type }
        fun Method.stock(): Method = stockByType.getValue(definingClass).methods.single {
            it.name == name && it.params() == params() && it.returnType == returnType
        }

        // 0. The asset holds exactly the chosen image. Any resource patch re-encodes resources.arsc (rule 12), so
        //    every scalar value (type, data and string) of every resource id and config must match stock. Names are
        //    not compared: Brave's are all "0_resource_name_obfuscated", which ARSCLib renames on Windows only.
        ZipFile(patchedApk!!).use { patched ->
            val asset = patched.getEntry(NW_ASSET) ?: error("$NW_ASSET is not in the patched APK")
            assertArrayEquals(imageBytes, patched.getInputStream(asset).use { it.readBytes() }, "asset bytes")
            ZipFile(apk).use { original ->
                assertTrue(original.getEntry(NW_ASSET) == null, "stock APK has no $NW_ASSET")
                fun values(zip: ZipFile): Map<String, String> {
                    val table = zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) }
                    val out = HashMap<String, String>()
                    for (resource in table.resources) for (entry in resource) {
                        if (entry == null || entry.isNull || !entry.isScalar) continue
                        val value = entry.resValue ?: continue
                        out["%08x %s".format(entry.resourceId, entry.resConfig.qualifiers)] =
                            "${value.type}:${value.data}:${value.valueAsString}"
                    }
                    return out
                }
                val stockValues = values(original)
                val patchedValues = values(patched)
                assertTrue(stockValues.size > 10_000, "stock scalar values read: ${stockValues.size}")
                val changed = stockValues.keys.filter { stockValues[it] != patchedValues[it] }
                assertTrue(changed.isEmpty(), "${changed.size} resource values differ, e.g. ${changed.take(5).map { "$it ${stockValues[it]} -> ${patchedValues[it]}" }}")
                assertEquals(stockValues.keys, patchedValues.keys, "resource id/config set")
            }
        }
        val extension = byType[NW_EXTENSION] ?: error("NtpWallpaper extension class is not in the dex")
        assertTrue(extension.methods.any { it.name == "decodeResource" && it.params().joinToString("") == NW_DECODE_PARAMS && AccessFlags.STATIC.isSet(it.accessFlags) })

        // 1. Every onResult(Object) callback that falls back to the catalog first clears p1 (its last register);
        //    the stock code follows unchanged.
        val catalog = classes.catalogGetter()
        val callbacks = classes.flatMap { it.methods }.filter { m ->
            m.name == "onResult" && m.params() == listOf("Ljava/lang/Object;") && m.instructions().any {
                it.methodRef()?.let { r -> r.definingClass == catalog.definingClass && r.name == catalog.name && r.parameterTypes.isEmpty() } == true
            }
        }
        assertTrue(callbacks.size >= 2, "catalog callbacks (kjc/tfi in 1.101.67): ${callbacks.map { it.definingClass }}")
        for (callback in callbacks) {
            val insns = callback.instructions()
            val p1 = callback.implementation!!.registerCount - 1
            assertEquals(Opcode.CONST_4, insns[0].opcode, "${callback.definingClass}.onResult starts with const/4")
            assertEquals(p1, (insns[0] as OneRegisterInstruction).registerA, "${callback.definingClass}.onResult clears p1")
            assertEquals(0, (insns[0] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(callback.stock().instructions().map { it.sig() }, insns.drop(1).map { it.sig() }, "${callback.definingClass}.onResult stock remainder")
        }

        // 2. The catalog getter nulls the credit field of the image it returns, with a scratch register that is not
        //    the image; otherwise identical to stock.
        val creditField = byType.getValue(NW_BACKGROUND_IMAGE).fields.single {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type.startsWith("L") && it.type != "Ljava/lang/String;"
        }
        val getterInsns = catalog.instructions()
        val stockGetter = catalog.stock().instructions()
        val returnAt = getterInsns.indices.filter { getterInsns[it].opcode == Opcode.RETURN_OBJECT }
        assertEquals(stockGetter.count { it.opcode == Opcode.RETURN_OBJECT }, returnAt.size)
        val rebuilt = getterInsns.toMutableList()
        for (index in returnAt.sortedDescending()) {
            val image = (getterInsns[index] as OneRegisterInstruction).registerA
            val zero = getterInsns[index - 2]
            val store = getterInsns[index - 1]
            assertEquals(Opcode.CONST_4, zero.opcode)
            assertEquals(0, (zero as NarrowLiteralInstruction).narrowLiteral)
            val scratch = (zero as OneRegisterInstruction).registerA
            assertNotEquals(image, scratch, "credit scratch register is not the returned image")
            assertEquals(Opcode.IPUT_OBJECT, store.opcode)
            assertEquals(scratch, (store as TwoRegisterInstruction).registerA)
            assertEquals(image, store.registerB)
            val ref = store.fieldRef()!!
            assertEquals(listOf(NW_BACKGROUND_IMAGE, creditField.name, creditField.type), listOf(ref.definingClass, ref.name, ref.type))
            rebuilt.removeAt(index - 1)
            rebuilt.removeAt(index - 2)
        }
        assertEquals(stockGetter.map { it.sig() }, rebuilt.map { it.sig() }, "catalog getter stock remainder")

        // 3. The loader calls NtpWallpaper.decodeResource with the stock registers where it called
        //    BitmapFactory.decodeResource; nothing else changed.
        val loader = classes.loader()
        val stockLoader = loader.stock().instructions()
        val loaderInsns = loader.instructions()
        assertEquals(stockLoader.size, loaderInsns.size, "loader instruction count")
        assertTrue(loaderInsns.none { it.isDecodeResource("Landroid/graphics/BitmapFactory;") }, "no stock decodeResource left in the loader")
        val stockCalls = stockLoader.indices.filter { stockLoader[it].isDecodeResource("Landroid/graphics/BitmapFactory;") }
        assertTrue(stockCalls.isNotEmpty(), "stock loader decodes the catalog drawable")
        for (i in loaderInsns.indices) {
            if (i in stockCalls) {
                assertTrue(loaderInsns[i].isDecodeResource(NW_EXTENSION), "loader[$i] calls NtpWallpaper.decodeResource")
                assertEquals(stockLoader[i].opcode, loaderInsns[i].opcode)
                assertEquals(stockLoader[i].sig().substringBefore(" r="), loaderInsns[i].sig().substringBefore(" r="), "loader[$i] registers")
                assertEquals("Landroid/graphics/Bitmap;", loaderInsns[i].methodRef()!!.returnType)
            } else {
                assertEquals(stockLoader[i].sig(), loaderInsns[i].sig(), "loader[$i] is stock")
            }
        }
    }
}
