package app.dutchpharaoh.patches.maps.globe

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_MAPS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/*
 * Google Maps for Android ships a globe ("ECEF") renderer in libgoogle3.so that server-side flags
 * keep off. This turns it on, and uses it only while the map is zoomed far out: saved places and the
 * route line are not drawn on the globe, so closer by the map stays flat.
 *
 * That renderer cannot bend satellite pictures. With satellite on, the extension therefore draws a
 * globe of its own over the map. Pictures: NASA Earth Observatory, Blue Marble. See docs/maps.md.
 */

private const val GLOBE = "Lapp/dutchpharaoh/extension/maps/Globe;"
private const val MAP_CONTAINER = "Lcom/google/android/apps/gmm/base/views/map/MapViewContainer;"
private const val NATIVE_CONTROLLER = "Lcom/google/android/libraries/geo/mapcore/geoxp/jni/NativeMapController;"
private const val CONFIG_PROVIDER =
    "Lcom/google/android/libraries/geo/mapcore/geoxp/jni/providers/MapCoreConfigProvider;"
private const val NATIVE_CONFIG = "nativeCreateMapCoreConfigFromSerializedMapCoreParameters"
private const val RENDERER_MODE_ERROR = "setRendererMode is not supported for the legacy Phoenix renderer."

/** Has-bit of MapCoreConfig field 1.44, "globe rendering allowed". */
private const val GLOBE_HAS_BIT = 0x200000

private val Method.code: List<Instruction>
    get() = implementation?.instructions?.toList() ?: emptyList()
private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldRef get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private val Instruction.typeRef get() = (this as? ReferenceInstruction)?.reference as? TypeReference
private val Instruction.string get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private val Instruction.registerA get() = (this as OneRegisterInstruction).registerA
private fun Method.hasShape(parameters: List<String>, result: String) =
    returnType == result && parameterTypes.map { it.toString() } == parameters
private fun FieldReference.smali() = "$definingClass->$name:$type"
private fun <T> T?.orChanged(what: String): T = this ?: throw PatchException("$what not found; Maps changed")

/** The pictures for the globe of satellite view. */
private val picturesPatch = rawResourcePatch {
    execute {
        val pictures = object {}.javaClass.classLoader.getResourceAsStream("maps/globe.pack").orChanged("globe.pack")
        val file = get("assets/globe.webp", false)
        file.parentFile.mkdirs()
        pictures.use { from -> file.outputStream().use { from.copyTo(it) } }
    }
}

/**
 * For its globe the renderer puts the camera at half the distance that belongs to a zoom, which makes the
 * ball twice as large as it should be. Double that distance, and do the same where it is turned back into
 * a zoom. Only the globe's own camera uses these two; the zoom itself, which decides on names and borders, stays.
 */
private val distancePatch = rawResourcePatch {
    execute {
        RandomAccessFile(get(RENDERER), "rw").use { file ->
            // distance = ... / 2^(zoom - 1): make that zoom - 2.
            file.replaceCode(
                "Camera distance of the globe", 2, 0x1e301001,
                0x3d8007e0, 0xd63f0100.toInt(), 0x1e3e1001, 0x3d8003e0, 0x1e212921,
                0x1e22c021, 0x1e604020, 0x943f48a8.toInt(), 0x1e43e281, 0x90ff7b28.toInt(),
            )
            // zoom = log2(height * ... / distance) + 1: use twice the height.
            file.replaceCode(
                "Zoom of the globe", 1, 0x1e6a2941,
                0x1e22c000, 0x1e604141, 0x1e604103, 0x1e601962, 0x1e604120,
            )
        }
    }
}

/** Finds the only place with these instructions and replaces one of them. */
private fun RandomAccessFile.replaceCode(what: String, index: Int, replacement: Int, vararg code: Int) {
    val wanted = ByteBuffer.allocate(code.size * 4).order(ByteOrder.LITTLE_ENDIAN).also { it.asIntBuffer().put(code) }.array()
    val found = mutableSetOf<Long>()
    val piece = ByteArray(1 shl 20)
    var start = 0L
    while (start < length()) {
        seek(start)
        var size = 0
        while (size < piece.size) size += read(piece, size, piece.size - size).takeIf { it > 0 } ?: break
        for (i in 0..size - wanted.size step 4) {
            if (piece[i] == wanted[0] && piece[i + 1] == wanted[1] && wanted.indices.all { piece[i + it] == wanted[it] }) found += start + i
        }
        // Pieces overlap, so that it is also found across a border.
        start += piece.size - wanted.size
    }
    seek(found.singleOrNull().orChanged(what) + index * 4)
    write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(replacement).array())
}

private const val RENDERER = "lib/arm64-v8a/libgoogle3.so"

@Suppress("unused")
val globePatch = bytecodePatch(
    name = "Globe when zoomed out",
    description = "Shows the map as a globe you can turn when you zoom far out. Satellite view gets a globe " +
        "of its own, with pictures by NASA that come along in the app. Closer by, with terrain on, and in Android Auto the map stays flat. " +
        "Also turns on Google Maps' new map renderer, which the globe needs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(picturesPatch, distancePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // bktw.ad(int): sets the renderer mode. Everything needed to do the same is in it.
        val setters = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef: ClassDef ->
            classDef.methods.filter { m -> m.hasShape(listOf("I"), "V") && m.code.any { it.string == RENDERER_MODE_ERROR } }
                .forEach { setters += classDef.type to it }
        }
        val (setterClass, setter) = setters.singleOrNull().orChanged("setRendererMode")
        val set = setter.code

        // 1. buhi.e(): use the new renderer (ENABLE_GEOXP_MAPCORE, off by default). The setter first
        //    asks bktw.V(), which only passes that check on.
        val supported = set.first { it.methodRef != null }.methodRef!!
        val check = classDefBy(setterClass).methods.single { it.name == supported.name && it.hasShape(emptyList(), "Z") }
            .code.last { it.methodRef?.returnType == "Z" }.methodRef!!
        val renderer = mutableClassDefBy(check.definingClass).methods.single {
            it.name == check.name && it.hasShape(emptyList(), "Z")
        }
        if (renderer.code.none { it.methodRef?.name == "getAndSet" }) throw PatchException("Renderer check looks different; Maps changed")
        renderer.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        // 2. Let the native renderer make globe tiles.
        val provider = mutableClassDefBy(CONFIG_PROVIDER)
        val build = provider.methods.singleOrNull { m -> m.code.any { it.methodRef?.name == NATIVE_CONFIG } }
            ?: throw PatchException("MapCoreConfig builder not found")
        val parts = classDefBy(build.returnType).instanceFields.map { it.type }.toSet()
        val code = build.code
        val bit = code.filter { it.opcode == Opcode.CONST_HIGH16 && (it as NarrowLiteralInstruction).narrowLiteral == GLOBE_HAS_BIT }
            .map { (it as OneRegisterInstruction).registerA }.singleOrNull()
            ?: throw PatchException("Globe has-bit constant not found once")
        // Several settings share this has-bit number. The globe flag is the one whose value is
        // read from an app flag and directly tested, because it also picks a related setting.
        val reads = code.indices.filter { i ->
            val or = code[i]
            or.opcode == Opcode.OR_INT && (or as ThreeRegisterInstruction).registerC == bit &&
                code.getOrNull(i + 2)?.let { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef?.definingClass in parts } == true
        }.mapNotNull { i ->
            val register = (code[i + 2] as OneRegisterInstruction).registerA
            val read = (i downTo 0).firstOrNull {
                code[it].opcode.setsRegister() && (code[it] as? OneRegisterInstruction)?.registerA == register
            }
            read?.takeIf {
                val next = code[it + 1]
                code[it].opcode == Opcode.IGET_BOOLEAN && next.opcode == Opcode.IF_EQZ &&
                    (next as OneRegisterInstruction).registerA == register
            }?.let { it to register }
        }
        val (read, value) = reads.singleOrNull()
            ?: throw PatchException("Globe config flag: expected 1, found ${reads.size}; Maps changed")
        // Override it where it is read, so both uses agree.
        build.addInstructions(
            read + 1,
            "const/16 v$value, 0x1",
        )

        // 3. blwk.k(camera, boolean, boolean): every camera change. Choose flat or globe there.
        val mode = set.first { it.opcode == Opcode.IPUT && it.fieldRef!!.definingClass != setterClass }.fieldRef!!
        val nativeMode = set.first { it.opcode == Opcode.IPUT && it.fieldRef!!.definingClass == NATIVE_CONTROLLER }.fieldRef!!
        val native = set.first { it.opcode == Opcode.IGET_OBJECT && it.fieldRef!!.definingClass == mode.definingClass }.fieldRef!!
        val task = set.last { it.opcode == Opcode.NEW_INSTANCE && it.typeRef!!.type != "Ljava/lang/UnsupportedOperationException;" }.typeRef!!.type
        val taskInit = set.first { it.methodRef?.definingClass == task && it.methodRef?.name == "<init>" }
        if (taskInit.methodRef!!.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/Object;", "I", "I")) {
            throw PatchException("Renderer mode task looks different; Maps changed")
        }
        val taskKind = (set[set.indexOf(taskInit) - 1] as? NarrowLiteralInstruction).orChanged("Renderer mode task kind").narrowLiteral
        val run = set.first { it.methodRef?.definingClass == NATIVE_CONTROLLER }.methodRef!!

        val camera = mutableClassDefBy(mode.definingClass).methods.singleOrNull {
            it.returnType == "V" && it.parameterTypes.size == 3 && it.parameterTypes.drop(1).all { p -> p.toString() == "Z" }
        }.orChanged("Camera method")
        val cameraType = camera.parameterTypes[0].toString()
        // The camera is made of: place, height, ?, bearing, tilt, shift, field of view, zoom.
        val cameraFields = classDefBy(cameraType).methods.single { it.name == "<init>" && it.parameterTypes.size == 8 }.let { init ->
            val first = init.implementation!!.registerCount - 8
            (0 until 8).map { part ->
                init.code.single {
                    (it.opcode == Opcode.IPUT || it.opcode == Opcode.IPUT_OBJECT) && it.registerA == first + part
                }.fieldRef!!
            }
        }
        val place = cameraFields[0]
        val bearing = cameraFields[3]
        val tilt = cameraFields[4]
        val zoom = cameraFields[7]
        if (listOf(bearing, tilt, zoom).any { it.type != "F" }) throw PatchException("Camera looks different; Maps changed")
        val (latitude, longitude) = classDefBy(place.type).methods.single { it.hasShape(emptyList(), "Ljava/lang/String;") && it.name == "toString" }
            .also { m -> if (m.code.none { it.string == "lat/lng: (" }) throw PatchException("Place looks different; Maps changed") }
            .code.filter { it.opcode == Opcode.IGET_WIDE }.map { it.fieldRef!! }
        val (holder, view) = camera.code.filter { it.opcode == Opcode.IGET_OBJECT }.take(2).map { it.fieldRef!! }
        val width = camera.code.first { it.methodRef != null }.methodRef!!
        if (holder.definingClass != mode.definingClass || view.definingClass != holder.type || width.name != "getWidth" ||
            camera.implementation!!.registerCount < 14
        ) throw PatchException("Camera method looks different; Maps changed")

        // The zoom is read once, to hand it to the renderer. Correct it there, for the globe only.
        val zoomRead = camera.code.indices.filter { camera.code[it].let { i -> i.opcode == Opcode.IGET && i.fieldRef == zoom } }
            .singleOrNull().orChanged("Zoom for the renderer")
        val zoomRegister = camera.code[zoomRead].registerA
        camera.addInstructions(
            zoomRead + 1,
            "invoke-static/range { v$zoomRegister .. v$zoomRegister }, $GLOBE->zoom(F)F\nmove-result v$zoomRegister",
        )

        camera.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                iget v6, v1, ${bearing.smali()}
                iget v7, v1, ${tilt.smali()}
                iget v8, v1, ${zoom.smali()}
                iget-object v1, v1, ${place.smali()}
                iget-wide v2, v1, ${latitude.smali()}
                iget-wide v4, v1, ${longitude.smali()}
                iget-object v1, v0, ${holder.smali()}
                iget-object v1, v1, ${view.smali()}
                iget v9, v0, ${mode.smali()}
                invoke-static/range { v0 .. v9 }, $GLOBE->mode(Ljava/lang/Object;Landroid/view/View;DDFFFI)I
                move-result v2
                if-eq v2, v9, :same
                iput v2, v0, ${mode.smali()}
                iget-object v1, v0, ${native.smali()}
                check-cast v1, $NATIVE_CONTROLLER
                iput v2, v1, ${nativeMode.smali()}
                new-instance v3, $task
                const/16 v4, $taskKind
                invoke-direct { v3, v1, v2, v4 }, $task-><init>(Ljava/lang/Object;II)V
                invoke-virtual { v1, v3 }, $NATIVE_CONTROLLER->${run.name}(Ljava/lang/Runnable;)V
            """,
            ExternalLabel("same", camera.getInstruction(0)),
        )

        // Maps itself only ever asks for flat; it wants the globe for things that do not work here.
        mutableClassDefBy(setterClass).methods.single { it.name == setter.name && it.hasShape(listOf("I"), "V") }
            .addInstructions(0, "const/4 p1, 0x1")

        // 4. bkac: which layers are on. Satellite and terrain need the flat map.
        val stores = mutableListOf<String>()
        classDefForEach { classDef: ClassDef ->
            if (classDef.methods.any { m -> m.code.any { it.string == "ogc-3d" } }) stores += classDef.type
        }
        val store = mutableClassDefBy(stores.singleOrNull().orChanged("Layer store"))
        val init = store.methods.single { it.name == "<init>" }
        val maps = init.code.filter { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef!!.type.endsWith("/ConcurrentHashMap;") }.map { it.fieldRef!! }
        val end = init.code.withIndex().singleOrNull { it.value.opcode == Opcode.RETURN_VOID }.orChanged("Layer store end").index
        if (maps.isEmpty()) throw PatchException("Layer store has no maps; Maps changed")
        // p1 and p2 are done with by now.
        init.addInstructions(end, maps.joinToString("\n") {
            "iget-object p1, p0, ${it.smali()}\ninvoke-static { p1 }, $GLOBE->layers(Ljava/util/Map;)V"
        })
        val layerType = store.methods.first { m -> m.code.any { it.string == "ogc-3d" } }.parameterTypes.single().toString()
        val switches = store.methods.filter { it.hasShape(listOf(layerType), "V") }
        if (switches.size != 2) throw PatchException("Layer switches: expected 2, found ${switches.size}")
        switches.forEach { it.addInstructions(0, "invoke-static {}, $GLOBE->layerChanged()V") }

        // 5. MapViewContainer: checks that the map is the only view in it. Leave ours out of that count.
        val container = mutableClassDefBy(MAP_CONTAINER)
        val counts = container.methods.flatMap { method ->
            method.code.withIndex().filter { it.value.methodRef?.name == "getChildCount" }.map { method to it.index }
        }
        val (counter, count) = counts.singleOrNull().orChanged("Count of views in the map's container")
        val counted = (counter.code[count] as? FiveRegisterInstruction).orChanged("Count of views in the map's container").registerC
        counter.replaceInstruction(count, "invoke-static { v$counted }, $GLOBE->children(Landroid/view/ViewGroup;)I")
        // The map moves to another container along with the screen, without ours: have it choose again there.
        container.methods.filter { m -> m.code.any { it.methodRef?.name == "addView" } }.singleOrNull()
            .orChanged("Method that puts the map in its container")
            .addInstructions(0, "invoke-static {}, $GLOBE->layerChanged()V")
    }
}
