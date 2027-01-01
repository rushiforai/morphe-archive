/*
 * Adapted from Meta Patches' Instagram Instants upload patch and Wagg13Patch_Morphe.
 * https://github.com/hemk651/meta-patches/tree/7a761eb3341ee9dd384b816aec6385f630f6fd6f/patches/src/main/kotlin/app/hemk651/patches/instantsupload
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.instagram.misc.extension.classesCalling
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.cloneMutable
import app.morphe.util.numberOfParameterRegistersLogical
import app.morphe.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CAMERA = "Lcom/instagram/quicksnap/camera/domain/QuickSnapCameraViewModel;"
private const val VIDEO_PREFIX = "Lcom/instagram/quicksnap/camera/domain/QuickSnapCameraViewModel\$onVideoRecorded\$"
private const val CONTEXT = "Landroid/content/Context;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val OBJECT = "Ljava/lang/Object;"
private const val FILE = "Ljava/io/File;"
private const val GALLERY = "$EXTENSION_PACKAGE/CameraGallery;"
private const val REPLACEMENT = "$EXTENSION_PACKAGE/CameraGallery\$VideoReplacement;"
private const val WHAT = "Instants camera gallery"

@Suppress("unused")
val instantsCameraGalleryButtonPatch = bytecodePatch(
    name = "Instants Camera Gallery Button",
    description = "Adds a gallery picker to the Instants camera for posting photos and short videos. " +
        "Turn it on in the Save Instants settings page.",
    default = true,
) {
    category("Downloads")
    dependsOn(instantsSettingsPatch, instantsToolbarPatch)
    compatibleWith(*AppCompatibilities.instagram())

    execute {
        val writeCameraModel = cameraModelHook()
        val writeGalleryHooks = cameraGalleryHook()
        writeCameraModel()
        writeGalleryHooks()
    }
}

private val photoStepParameters = listOf(CONTEXT, BITMAP, CAMERA)
private fun Method.types() = parameterTypes.map(Any::toString)
private fun Method.code() = implementation?.instructions?.toList().orEmpty()

private fun <T> List<T>.unique(anchor: String): T = singleOrNull()
    ?: throw PatchException("$WHAT: expected one $anchor, found $size")

/** Resolves the camera's hooks before changing any instructions. */
private fun BytecodePatchContext.cameraGalleryHook(): () -> Unit {
    val camera = classDefByOrNull(CAMERA) ?: throw PatchException("$WHAT: camera view model missing")
    val photoStep = camera.methods.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
            (it.types() == photoStepParameters || it.types() == photoStepParameters + "Ljava/lang/String;")
    }.unique("photo processing method")
    val photo = classesCalling(CAMERA, photoStep.name, photoStep.types(), "V").flatMap { owner ->
        owner.methods.filter { method ->
            method.name == "invoke" && method.returnType == OBJECT && method.types() == List(8) { OBJECT } &&
                method.code().any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == CAMERA && call.name == photoStep.name && call.parameterTypes.map(Any::toString) == photoStep.types()
                }
        }
    }.unique("captured photo callback")
    val photoCode = photo.code()
    if (photoCode.any {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == "Lapp/hemk651/meta/extension/instants/InstantsGalleryHelper;" &&
                call.name == "substituteCaptured"
        }) throw PatchException("$WHAT: Meta Patches already hooks this camera")
    val firstParameter = photo.p0Register + 1
    val cast = photoCode.indexOfFirst {
        it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == BITMAP
    }
    if (cast < 0 || firstParameter > 255) throw PatchException("$WHAT: captured bitmap register missing")
    val bitmap = (photoCode[cast] as OneRegisterInstruction).registerA
    val beforeCast = photoCode.take(cast).lastOrNull {
        it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == bitmap
    }
    if (!(bitmap == firstParameter && beforeCast == null) &&
        !(beforeCast is TwoRegisterInstruction && beforeCast.opcode in setOf(
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
        ) && beforeCast.registerB == firstParameter)
    ) throw PatchException("$WHAT: photo callback's first argument does not hold the bitmap")

    val photoClass = mutableClassDefBy(photo.definingClass)
    val open = photoClass.methods.filter {
        it.name == "<init>" && it.types().take(2) == listOf(CONTEXT, CAMERA) && it.implementation != null
    }.unique("camera callback constructor")
    val cameraField = open.code().mapNotNull {
        if (it.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
        val write = it as TwoRegisterInstruction
        if (write.registerA != open.p0Register + 2 || write.registerB != open.p0Register) return@mapNotNull null
        val field = (it as ReferenceInstruction).reference as? FieldReference
        field?.takeIf { field.definingClass == photoClass.type && field.type == CAMERA }
    }.filter { field ->
        photoClass.fields.any { it.name == field.name && it.type == field.type && AccessFlags.PUBLIC.isSet(it.accessFlags) }
    }.unique("public camera field on the photo callback")

    val close = mutableClassDefBy(CAMERA).methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.types().isEmpty() && method.returnType == "V" &&
            method.code().any {
                if (it.opcode != Opcode.INVOKE_SUPER && it.opcode != Opcode.INVOKE_SUPER_RANGE) return@any false
                val call = (it as ReferenceInstruction).reference as? MethodReference
                call?.name == method.name && call.parameterTypes.isEmpty() && call.returnType == "V"
            }
    }.unique("camera close hook")

    // The outer recording coroutine owns the first file handoff. Newer builds also have an
    // inner coroutine, so match the outer generated class before it forwards the recording.
    val video = Fingerprint(name = "<init>", custom = { method, owner ->
        val suffix = owner.type.removePrefix(VIDEO_PREFIX).removeSuffix(";")
        owner.type.startsWith(VIDEO_PREFIX) && suffix.isNotEmpty() && suffix.all(Char::isDigit) &&
            method.types().count { it == FILE } == 1 && method.types().count { it == CAMERA } == 1
    }).matchAllOrNull().orEmpty().map { it.originalMethod }.unique("video recording constructor")
    val videoClass = mutableClassDefBy(video.definingClass)
    val videoConstructor = videoClass.methods.filter { it.name == "<init>" && it.types() == video.types() }
        .unique("mutable video recording constructor")
    val videoWithHook = videoConstructor.withGalleryVideo()

    val capture = photoClass.methods.filter { it.name == photo.name && it.types() == photo.types() && it.returnType == photo.returnType }
        .unique("mutable photo callback")
    val stubs = mutableClassDefBy(GALLERY).methods
    val available = stubs.filter { it.name == "available" && it.types().isEmpty() && it.returnType == "Z" }
        .unique("availability stub")
    val model = stubs.filter { it.name == "cameraFromCallback" && it.types() == listOf(OBJECT) && it.returnType == OBJECT }
        .unique("camera model stub")

    return {
        close.addInstructions(0, "invoke-static/range {p0 .. p0}, $GALLERY->onCameraClosed(Ljava/lang/Object;)V")
        capture.addInstructions(0, """
            invoke-static/range {p0 .. p1}, $GALLERY->substitutePhoto(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p1
        """.trimIndent())
        videoClass.methods.remove(videoConstructor)
        videoClass.methods.add(videoWithHook)
        model.addInstructions(0, """
            check-cast p0, ${photoClass.type}
            iget-object p0, p0, $cameraField
            return-object p0
        """.trimIndent())
        available.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}

private fun Method.withGalleryVideo() = run {
    val types = types()
    val fileIndex = types.indexOf(FILE)
    val dimensions = types.indices.filter { it > fileIndex && types[it] == "I" }
    if (dimensions.size != 2 || dimensions[1] != dimensions[0] + 1) {
        throw PatchException("$WHAT: could not identify the two video dimensions")
    }
    val scratch = implementation?.registerCount ?: throw PatchException("$WHAT: video constructor has no code")
    if (scratch + 3 > 255) throw PatchException("$WHAT: video constructor has too many registers")
    fun register(index: Int) = p0Register + 1 + index + types.take(index).count { it == "J" || it == "D" }
    val camera = register(types.indexOf(CAMERA))
    val file = register(fileIndex)
    val first = register(dimensions[0])
    val second = register(dimensions[1])

    // Match the original register layout after growing the frame. Range calls also work when
    // Instagram puts the file or dimensions above the four-bit invoke register limit.
    cloneMutable(additionalRegisters = 4).apply {
        addInstructions(numberOfParameterRegistersLogical, """
            move-object/from16 v$scratch, v$camera
            move-object/from16 v${scratch + 1}, v$file
            move/from16 v${scratch + 2}, v$first
            move/from16 v${scratch + 3}, v$second
            invoke-static/range {v$scratch .. v${scratch + 3}}, $GALLERY->substituteVideo(Ljava/lang/Object;Ljava/io/File;II)$REPLACEMENT
            move-result-object v$scratch
            if-eqz v$scratch, :original
            invoke-virtual/range {v$scratch .. v$scratch}, $REPLACEMENT->file()Ljava/io/File;
            move-result-object v$file
            invoke-virtual/range {v$scratch .. v$scratch}, $REPLACEMENT->firstDimension()I
            move-result v$first
            invoke-virtual/range {v$scratch .. v$scratch}, $REPLACEMENT->secondDimension()I
            move-result v$second
            :original
            nop
        """.trimIndent())
    }
}
