/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.photometadata

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.RegisterLiveness
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Strip photo location and camera data on each declared build: both uploaders hand the extension
 * their path first thing, the camera details reader asks before it opens the photo, and both GPS
 * coordinates pass through the extension before they're stored, with everything else left as
 * Threads wrote it.
 */
class StripPhotoMetadataFixtureTest {
    @Test
    fun `the extension answers each hook with the signature the patch calls`() {
        val photoMetadata = ExtensionDex.classDef(PHOTO_METADATA)
        for ((name, parameters, returns) in listOf(
            Triple("uploadPath", STRING, STRING),
            Triple("photoLocation", "Ljava/lang/Double;", "Ljava/lang/Double;"),
            Triple("skipsCameraData", "", "Z"),
        )) {
            val method = photoMetadata.methods.single { it.name == name }
            assertTrue(name, AccessFlags.STATIC.isSet(method.accessFlags) && AccessFlags.PUBLIC.isSet(method.accessFlags))
            assertEquals(name, parameters, method.parameterTypes.joinToString(""))
            assertEquals(name, returns, method.returnType)
        }
    }

    @Test
    fun `each declared build hooks both uploads, the camera details and both coordinates`() {
        val builds = Fixtures.declaredBuilds()
        assertTrue("no declared build to read", builds.isNotEmpty())
        for (build in builds) {
            val where = build.name
            val classes = classesFor(build)
            val stock = Stock.of(where, classes)

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            assertEquals(where, 0, status(context))
            assertEquals(where, stock.uploader.signature(), context.fileUploader().signature())
            assertEquals(where, stock.imageUploader.signature(), context.imageUploader().signature())
            assertEquals(where, stock.camera.signature(), context.cameraDataReader().signature())
            assertEquals(where, stock.reader.signature(), context.exifReader().signature())
            stripPhotoMetadataPatch.execute(context)

            for ((method, register) in listOf(stock.uploader to stock.uploaderPath, stock.imageUploader to stock.imagePath)) {
                val label = "$where ${method.signature()}"
                val body = context.mutable(method).body()
                assertEquals(label, method.implementation!!.registerCount, context.mutable(method).implementation!!.registerCount)
                assertEquals(label, Opcode.INVOKE_STATIC_RANGE, body[0].opcode)
                assertEquals(label, UPLOAD_PATH, body[0].getReference<MethodReference>().toString())
                assertEquals(label, register to 1, (body[0] as RegisterRangeInstruction).let { it.startRegister to it.registerCount })
                assertEquals(label, Opcode.MOVE_RESULT_OBJECT, body[1].opcode)
                assertEquals(label, register, (body[1] as OneRegisterInstruction).registerA)
                assertEquals(label, method.body().kinds(), body.drop(2).kinds())
            }

            val camera = context.mutable(stock.camera)
            val cameraBody = camera.body()
            val cameraLabel = "$where ${stock.camera.signature()}"
            // v0, which the check borrows, holds nothing Threads reads at the method's start.
            assertFalse(cameraLabel, 0 in RegisterLiveness.of(stock.camera).liveInto(0))
            assertEquals(cameraLabel, stock.camera.implementation!!.registerCount, camera.implementation!!.registerCount)
            assertEquals(cameraLabel, SKIPS_CAMERA_DATA, cameraBody[0].getReference<MethodReference>().toString())
            assertEquals(
                cameraLabel,
                listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT),
                cameraBody.take(6).map { it.opcode },
            )
            assertEquals(cameraLabel, listOf(0, 0, 0, 0), listOf(1, 2, 3, 5).map { (cameraBody[it] as OneRegisterInstruction).registerA })
            assertEquals(cameraLabel, "Ljava/util/HashMap;", cameraBody[3].getReference<TypeReference>()!!.type)
            // A no goes on to Threads' own first instruction.
            assertEquals(cameraLabel, 6, (cameraBody[2] as BuilderOffsetInstruction).target.location.index)
            assertEquals(cameraLabel, stock.camera.body().kinds(), cameraBody.drop(6).kinds())

            val reader = context.mutable(stock.reader).body()
            val readerLabel = "$where ${stock.reader.signature()}"
            val hooks = reader.indices.filter { reader[it].getReference<MethodReference>()?.toString() == PHOTO_LOCATION }
            assertEquals(readerLabel, 2, hooks.size)
            for ((hook, store) in hooks.zip(stock.coordinates)) {
                val register = (stock.reader.body()[store] as TwoRegisterInstruction).registerA
                assertEquals(readerLabel, Opcode.INVOKE_STATIC_RANGE, reader[hook].opcode)
                assertEquals(readerLabel, register to 1, (reader[hook] as RegisterRangeInstruction).let { it.startRegister to it.registerCount })
                assertEquals(readerLabel, Opcode.MOVE_RESULT_OBJECT, reader[hook + 1].opcode)
                assertEquals(readerLabel, register, (reader[hook + 1] as OneRegisterInstruction).registerA)
                assertEquals(readerLabel, stock.reader.body()[store].getReference<FieldReference>().toString(), reader[hook + 2].getReference<FieldReference>().toString())
                assertEquals(readerLabel, register, (reader[hook + 2] as TwoRegisterInstruction).registerA)
            }
            val added = hooks.flatMap { listOf(it, it + 1) }.toSet()
            assertEquals(readerLabel, stock.reader.body().kinds(), reader.filterIndexed { i, _ -> i !in added }.kinds())
            assertEquals(where, 1, status(context))
        }
    }

    /** A build that lost a coordinate store is refused before anything changes, uploads included. */
    @Test
    fun `a missing coordinate store refuses the patch and changes nothing`() {
        val build = Fixtures.declaredBuilds().first()
        val classes = classesFor(build)
        val stock = Stock.of(build.name, classes)
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        context.mutable(stock.reader).replaceInstruction(stock.coordinates.last(), "nop")

        val refused = assertThrows(PatchException::class.java) { stripPhotoMetadataPatch.execute(context) }
        assertTrue(refused.message, refused.message!!.contains("stores 1 coordinate(s), not 2"))
        assertEquals(stock.uploader.body().kinds(), context.mutable(stock.uploader).body().kinds())
        assertEquals(stock.camera.body().kinds(), context.mutable(stock.camera).body().kinds())
        assertEquals(0, status(context))
    }

    /** An uploader that no longer tests its path for null isn't the one the patch reads. */
    @Test
    fun `an uploader that never tests its path is refused`() {
        val build = Fixtures.declaredBuilds().first()
        val classes = classesFor(build)
        val stock = Stock.of(build.name, classes)
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        val uploader = context.mutable(stock.uploader)
        for (test in nullTests(stock.uploader, stock.uploaderPath)) uploader.replaceInstruction(test, "nop")

        val refused = assertThrows(PatchException::class.java) { uploader.pathParameter() }
        assertTrue(refused.message, refused.message!!.contains("never tests its path"))
    }

    /** What the patch hooks, found apart from it. */
    private class Stock(
        val uploader: Method,
        val uploaderPath: Int,
        val imageUploader: Method,
        val imagePath: Int,
        val camera: Method,
        val reader: Method,
        val coordinates: List<Int>,
    ) {
        companion object {
            fun of(where: String, classes: List<ClassDef>): Stock {
                val methods = classes.flatMap { it.methods }
                val uploader = methods.filter { it.holdsString(NO_FILE_PATH) }.also { assertEquals("$where: uploaders", 1, it.size) }.single()
                val imageUploader = methods.filter { it.holdsString(PROVENANCE_FAILURE) }.also { assertEquals("$where: image uploaders", 1, it.size) }.single()
                val camera = methods.filter { it.holdsString(CAMERA_DATA_FAILURE) }.also { assertEquals("$where: camera readers", 1, it.size) }.single()
                val reader = methods.filter { method ->
                    method.holdsString(GPS_LATITUDE) && method.parameterTypes.any { it.toString() == EXIF_IMAGE_DATA }
                }.also { assertEquals("$where: Exif readers", 1, it.size) }.single()

                // The uploader's path is its first string, which it tests for null.
                val uploaderPath = uploader.parameterRegisterOf(uploader.parameterTypes.map { it.toString() }.indexOf(STRING))
                assertTrue("$where: the uploader tests its path", nullTests(uploader, uploaderPath).isNotEmpty())
                // The image uploader's path is the parameter it makes its file of, handed over as it
                // is or through a copy made by the last write to the call's register before it.
                val imageBody = imageUploader.body()
                val stringParameters = imageUploader.parameterTypes.indices
                    .filter { imageUploader.parameterTypes[it].toString() == STRING }
                    .map { imageUploader.parameterRegisterOf(it) }
                val imagePath = imageBody.indices.filter { i ->
                    val instruction = imageBody[i]
                    (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        instruction.getReference<MethodReference>()?.let { call ->
                            call.returnType == "Ljava/io/File;" && call.parameterTypes.map { type -> type.toString() } == listOf(STRING)
                        } == true
                }.map { call ->
                    val argument = imageBody[call].registers().single()
                    val write = (call - 1 downTo 0).firstOrNull { i ->
                        val instruction = imageBody[i]
                        instruction.opcode.setsRegister() && (instruction as OneRegisterInstruction).registerA == argument
                    }
                    if (argument in stringParameters || write == null || imageBody[write].opcode !in OBJECT_MOVES) argument
                    else (imageBody[write] as TwoRegisterInstruction).registerB
                }.filter { it in stringParameters }.distinct()
                    .also { assertEquals("$where: string parameters made into a file", 1, it.size) }.single()

                // A method Redex merged from several would dispatch on a switch or a type test.
                assertTrue("$where: the camera reader is static", AccessFlags.STATIC.isSet(camera.accessFlags))
                assertEquals("$where: the camera reader answers a map", "Ljava/util/HashMap;", camera.returnType)
                assertTrue(
                    "$where: the camera reader does one job",
                    camera.body().none { it.opcode in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.INSTANCE_OF) },
                )

                val coordinates = reader.body().indices.filter { i ->
                    reader.body()[i].opcode == Opcode.IPUT_OBJECT && reader.body()[i].getReference<FieldReference>()?.let {
                        it.definingClass == EXIF_IMAGE_DATA && it.type == "Ljava/lang/Double;"
                    } == true
                }
                assertEquals("$where: coordinate stores", 2, coordinates.size)
                assertEquals(
                    "$where: latitude and longitude are two fields",
                    2,
                    coordinates.map { reader.body()[it].getReference<FieldReference>()!!.name }.distinct().size,
                )
                return Stock(uploader, uploaderPath, imageUploader, imagePath, camera, reader, coordinates)
            }
        }
    }

    private fun classesFor(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.holdsString(NO_FILE_PATH) || method.holdsString(PROVENANCE_FAILURE) ||
            method.holdsString(CAMERA_DATA_FAILURE) || method.holdsString(GPS_LATITUDE)
    }

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "stripPhotoMetadata" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun BytecodePatchContext.mutable(method: Method) = mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
    }

    private companion object {
        const val STRING = "Ljava/lang/String;"
        val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

        fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

        fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

        /** Opcodes as a reader compares them: an insert may widen a goto, and alignment nops move. */
        fun List<Instruction>.kinds(): List<Opcode> = map {
            when (it.opcode) {
                Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
                else -> it.opcode
            }
        }.filter { it != Opcode.NOP }

        /**
         * The register of parameter [index]: parameters fill the last registers, `this` just before
         * them, and a long or double takes two.
         */
        fun Method.parameterRegisterOf(index: Int): Int {
            val words = parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            return implementation!!.registerCount - words.sum() + words.take(index).sum()
        }

        fun nullTests(method: Method, register: Int): List<Int> = method.body().indices.filter { i ->
            val instruction = method.body()[i]
            (instruction.opcode == Opcode.IF_EQZ || instruction.opcode == Opcode.IF_NEZ) &&
                (instruction as OneRegisterInstruction).registerA == register
        }

        fun Instruction.registers(): List<Int> = when (this) {
            is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
            is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
            else -> error("$opcode has no argument registers")
        }
    }
}
