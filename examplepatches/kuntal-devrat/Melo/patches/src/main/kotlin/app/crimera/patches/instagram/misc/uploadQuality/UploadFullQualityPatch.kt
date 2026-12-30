/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo with dedicated Instants (QUICKSNAP) support.
 * See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.uploadQuality

import app.crimera.patches.instagram.misc.extension.sharedExtensionPatch
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.bytecode.classesCalling
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.freeLocalsAt
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.bytecode.requireLocals
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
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
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val PATCH = "Upload at full quality"
private const val UPLOAD_QUALITY = "$PATCHES_DESCRIPTOR/uploadQuality/UploadQuality;"
private const val FULL_QUALITY = "$UPLOAD_QUALITY->fullQuality(Ljava/lang/Object;)Z"
private const val BITRATE_HOOK = "$UPLOAD_QUALITY->bitrate(Ljava/lang/Object;I)I"
private const val RESOLUTION_HOOK = "$UPLOAD_QUALITY->resolution(Ljava/lang/Object;I)I"
private const val RENDER_WIDTH_HOOK = "$UPLOAD_QUALITY->renderWidth(II)I"
private const val FRAME_RATE_HOOK = "$UPLOAD_QUALITY->frameRate(Ljava/lang/Object;I)I"
private const val FRAME_RATE_SIZE_HOOK = "$UPLOAD_QUALITY->frameRate(Ljava/lang/Object;III)I"
private const val PHOTO_QUALITY_HOOK = "$UPLOAD_QUALITY->photoQuality(I)I"
private const val PHOTO_TIER_HOOK = "$UPLOAD_QUALITY->photoTier(II)I"
private const val UPLOAD_SIZE_HOOK = "$UPLOAD_QUALITY->uploadSize(Ljava/lang/Object;II)I"

private const val TRANSCODE_DIMENSION = "transcode_dimension"
private const val JSON_OBJECT = "Lorg/json/JSONObject;"
private const val PHOTO_SIZE_ERROR = "Output aspect ratio error: "
private val PHOTO_TIERS = listOf(3072, 4096, 8192)
private const val HIGH_QUALITY_PREF = "high_quality_media_upload"
private const val SHARE_TYPE = "Lcom/instagram/pendingmedia/model/constants/ShareType;"
private const val HIGH_QUALITY_BITRATE = 9_000_000
private const val VIDEO_INGESTION_STEP = "Lcom/facebook/videolite/instagram/VideoIngestionStep;"
private const val WIDTH_1080 = 1080
private const val WIDTH_1440 = 1440
private const val DEFAULT_FRAME_RATE = 30
private const val POINT = "Landroid/graphics/Point;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val COMPRESS_FORMAT = "Landroid/graphics/Bitmap\$CompressFormat;"
private const val CONTEXT = "Landroid/content/Context;"
private const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
private const val IMAGE_WEBP = "image/webp"
private const val IMAGE_JPEG = "image/jpeg"
private const val GET_INT = "getInt"
private val WIDTH_STEP_CALLS = setOf(
    Opcode.INVOKE_STATIC,
    Opcode.INVOKE_STATIC_RANGE,
    Opcode.INVOKE_VIRTUAL,
    Opcode.INVOKE_VIRTUAL_RANGE,
)

@Suppress("unused")
val uploadFullQualityPatch = bytecodePatch(
    name = "Upload at full quality",
    description = "Raises video and photo upload quality caps for Stories, Instants, and optionally posts and reels " +
        "(bitrate up to 50 Mbps, resolution up to 2160p, frame rate up to 120 fps, higher JPEG quality and size). " +
        "All switches start off in Settings > Story and Settings > Instants.",
    default = true,
) {
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val check = findStoryUploadQuality()
        val bitrate = findBitrateSetter(check)
        val width = findWidthStep()
        val photo = findPhotoSetup()
        val size = findPhotoSizeStep()
        val settings = findUploadSettings()
        raiseStoryUploadQuality(check)
        raiseBitrate(check, bitrate)
        raiseWidth(width)
        raisePhotoQuality(photo)
        raisePhotoSize(size)
        raiseUploadSize(settings)
        enableSettings("uploadFullQuality")
    }
}

private fun refuse(detail: String): Nothing = throw PatchException("$PATCH: $detail")

private class QualityCheck(val type: String, val name: String, val shareType: FieldReference)

private fun BytecodePatchContext.findHighQualityPref(): MethodReference {
    val readers = classesLoadingString(HIGH_QUALITY_PREF).flatMap { classDef ->
        classDef.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" && method.parameterTypes.size == 1 &&
                method.calls { it.name == GET_INT && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I") } &&
                loadsString(method, HIGH_QUALITY_PREF)
        }
    }
    return readers.singleOrNull() ?: refuse("expected one reader of the $HIGH_QUALITY_PREF setting, found ${readers.size}")
}

private fun BytecodePatchContext.findStoryUploadQuality(): QualityCheck {
    val pref = findHighQualityPref()
    val found = classesCalling(pref.definingClass, pref.name).mapNotNull { classDef ->
        val field = classDef.fields.singleOrNull { it.type == SHARE_TYPE && !AccessFlags.STATIC.isSet(it.accessFlags) }
            ?: return@mapNotNull null
        val ordinals = classDef.ordinalReaders(field)
        val checks = classDef.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.calls { it.sameAs(pref) } && (method.reads(field) || method.calls { call -> ordinals.any { call.sameAs(it) } })
        }
        when (checks.size) {
            0 -> null
            1 -> Triple(classDef, checks.single(), field)
            else -> refuse("${classDef.type} has ${checks.size} methods asking the $HIGH_QUALITY_PREF setting about its share type")
        }
    }
    val (classDef, check, field) = found.singleOrNull()
        ?: refuse("expected one method asking the $HIGH_QUALITY_PREF setting about an upload's share type, found ${found.size}")
    val where = "${classDef.type}->${check.name}"
    val ordinals = classDef.ordinalReaders(field)
    if (!check.calls { call -> call.isOrdinal() || ordinals.any { call.sameAs(it) } }) {
        refuse("$where doesn't pick share types by their ordinal")
    }
    if (!classDef.bitrateAsks(check)) {
        refuse("no method of ${classDef.type} asks $where and gives the $HIGH_QUALITY_BITRATE bps high quality bitrate")
    }
    return QualityCheck(classDef.type, check.name, field)
}

private fun ClassDef.ordinalReaders(field: FieldReference): List<Method> = methods.filter { method ->
    AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "I" &&
        method.parameterTypes.map(CharSequence::toString) == listOf(type) && method.reads(field) && method.calls { it.isOrdinal() }
}

private fun MethodReference.isOrdinal() = definingClass == "Ljava/lang/Enum;" && name == "ordinal"

private fun ClassDef.bitrateAsks(check: Method): Boolean = bitrateSetters(check).isNotEmpty()

private fun ClassDef.bitrateSetters(check: Method): List<Method> = methods.filter { method ->
    method.calls { it.definingClass == type && it.name == check.name && it.returnType == "Z" && it.parameterTypes.isEmpty() } &&
        method.implementation?.instructions?.any {
            it is NarrowLiteralInstruction && it.opcode.name.startsWith("const") && it.narrowLiteral == HIGH_QUALITY_BITRATE
        } == true
}

private class BitrateSetter(
    val name: String,
    val parameter: String,
    val holder: FieldReference,
    val bitrate: List<FieldReference>,
    val frameRate: FieldReference,
)

private fun BytecodePatchContext.findBitrateSetter(check: QualityCheck): BitrateSetter {
    val classDef = classDefBy(check.type)
    val checkMethod = classDef.methods.single {
        it.name == check.name && it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val setters = classDef.bitrateSetters(checkMethod).filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.size == 1
    }
    val setter = setters.singleOrNull() ?: refuse("expected one bitrate setter in ${check.type}, found ${setters.size}")
    val where = "${check.type}->${setter.name}"
    val parameter = setter.parameterTypes.single().toString()
    val code = setter.implementation!!.instructions.toList()
    val written = code.filter { it.opcode == Opcode.IPUT && ((it as ReferenceInstruction).reference as FieldReference).type == "I" }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .distinctBy { "${it.definingClass}->${it.name}" }
    if (written.size != 2 || written.map { it.definingClass }.distinct().size != 1) {
        refuse("$where writes ${written.size} int fields of the transcode params, expected two of one class")
    }
    val holders = code.filter { it.opcode == Opcode.IGET_OBJECT }.map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == parameter && it.type == written.first().definingClass }
        .distinctBy { it.name }
    val holder = holders.singleOrNull() ?: refuse("$where reads ${holders.size} transcode params fields of its argument, expected one")
    if (code.none { it.opcode == Opcode.RETURN_VOID }) refuse("$where never returns")
    val rates = code.indices.filter { at ->
        code[at].opcode == Opcode.IGET && at + 2 < code.size && code[at + 1].opcode == Opcode.IF_GTZ &&
            ((code[at] as ReferenceInstruction).reference as FieldReference).let { it.definingClass == written.first().definingClass && it.type == "I" } &&
            (code[at + 2] as? NarrowLiteralInstruction)?.narrowLiteral == DEFAULT_FRAME_RATE
    }.map { (code[it] as ReferenceInstruction).reference as FieldReference }.distinctBy { it.name }
    val rate = rates.singleOrNull() ?: refuse("$where reads ${rates.size} frame rates with the $DEFAULT_FRAME_RATE fps fallback, expected one")
    return BitrateSetter(setter.name, parameter, holder, written, rate)
}

private fun BytecodePatchContext.raiseBitrate(check: QualityCheck, setter: BitrateSetter) {
    val method = mutableClassDefBy(check.type).methods.single {
        it.name == setter.name && it.returnType == "V" && it.parameterTypes.size == 1 && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val where = "${check.type}->${setter.name}"
    method.requireLocals(PATCH, 3)
    val registers = method.implementation!!.registerCount
    if (registers > 16) refuse("$where has $registers registers, so this isn't in one an instance field read can name")
    val first = setter.bitrate[0]
    val second = setter.bitrate[1]
    val rate = setter.frameRate
    val returns = method.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    for (at in returns.reversed()) {
        method.addAtControlFlowLabel(
            at,
            """
                iget-object v0, p1, ${setter.holder.definingClass}->${setter.holder.name}:${setter.holder.type}
                if-eqz v0, :done
                iget v1, v0, ${first.definingClass}->${first.name}:I
                iget-object v2, p0, ${check.shareType.definingClass}->${check.shareType.name}:$SHARE_TYPE
                invoke-static { v2, v1 }, $BITRATE_HOOK
                move-result v2
                if-eq v2, v1, :rate
                iput v2, v0, ${first.definingClass}->${first.name}:I
                iput v2, v0, ${second.definingClass}->${second.name}:I
                :rate
                iget v1, v0, ${rate.definingClass}->${rate.name}:I
                iget-object v2, p0, ${check.shareType.definingClass}->${check.shareType.name}:$SHARE_TYPE
                invoke-static { v2, v1 }, $FRAME_RATE_HOOK
                move-result v2
                if-eq v2, v1, :done
                iput v2, v0, ${rate.definingClass}->${rate.name}:I
                :done
                nop
            """.trimIndent(),
        )
    }
}

private class WidthStep(val method: MethodReference, val shareType: MethodReference, val onInterface: Boolean)

private class WidthCap(val at: Int, val width: Int, val source: Int)

private fun BytecodePatchContext.findWidthStep(): WidthStep {
    val step = classDefByOrNull(VIDEO_INGESTION_STEP) ?: refuse("$VIDEO_INGESTION_STEP isn't in this build")
    val calls = step.methods.flatMap { method ->
        method.implementation?.instructions?.toList().orEmpty()
            .filter { it.opcode in WIDTH_STEP_CALLS }
            .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
    }.filter { it.isWidthStepShape() }.distinctBy { "${it.definingClass}->${it.name}" }
    val call = calls.singleOrNull() ?: refuse("expected one width step called from $VIDEO_INGESTION_STEP, found ${calls.size}")
    val where = "${call.definingClass}->${call.name}"
    val method = classDefByOrNull(call.definingClass)?.methods?.singleOrNull { it.sameAs(call) && it.implementation != null }
        ?: refuse("$where, the width step $VIDEO_INGESTION_STEP calls, has no code of its own in this build")
    val literals = method.implementation?.instructions?.toList().orEmpty().mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
    if (WIDTH_1080 !in literals || WIDTH_1440 !in literals) refuse("$where doesn't load both $WIDTH_1080 and $WIDTH_1440")
    method.widthCap(where)
    val upload = call.parameterTypes[2].toString()
    val uploadClass = classDefByOrNull(upload) ?: refuse("$upload isn't in this build")
    val getters = shareTypeGetters(uploadClass)
    val getter = getters.singleOrNull() ?: refuse("$upload has ${getters.size} share type getters, expected one")
    return WidthStep(call, getter, AccessFlags.INTERFACE.isSet(uploadClass.accessFlags))
}

private fun BytecodePatchContext.shareTypeGetters(upload: ClassDef): List<MethodReference> {
    fun ClassDef.declared() = methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == SHARE_TYPE && it.parameterTypes.isEmpty() }
    val own = upload.declared()
    if (own.isNotEmpty() || !AccessFlags.INTERFACE.isSet(upload.accessFlags)) return own
    val names = LinkedHashSet<String>()
    val seen = HashSet<String>()
    val queue = ArrayDeque(upload.interfaces)
    while (queue.isNotEmpty()) {
        val parent = classDefByOrNull(queue.removeFirst().takeIf { seen.add(it) } ?: continue) ?: continue
        parent.declared().mapTo(names) { it.name }
        queue.addAll(parent.interfaces)
    }
    return names.map { ImmutableMethodReference(upload.type, it, emptyList(), SHARE_TYPE) }
}

private fun MethodReference.isWidthStepShape(): Boolean {
    val types = parameterTypes.map(CharSequence::toString)
    return types.size == 8 && types[0] == CONTEXT && types[1] == USER_SESSION && types[2].startsWith("L") && types[3] == "I" &&
        types.drop(4).all { it == "Z" } && returnType.startsWith("L")
}

private fun Method.widthCap(where: String): WidthCap {
    val code = implementation?.instructions?.toList().orEmpty()
    val step = code.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == WIDTH_1440 }
    val at = code.indices.firstOrNull { at ->
        step >= 0 && at > step && code[at].opcode == Opcode.INVOKE_STATIC &&
            ((code[at] as ReferenceInstruction).reference as MethodReference).isWidthCapShape()
    } ?: refuse("expected a width cap after the $WIDTH_1440 step in $where")
    val result = code.getOrNull(at + 1)
    if (result?.opcode != Opcode.MOVE_RESULT) refuse("$where doesn't keep its width cap's answer")
    if (at + 2 >= code.size || (at + 2) in jumpTargets()) refuse("something jumps to just after the width cap in $where")
    val width = (result as OneRegisterInstruction).registerA
    val source = (code[at] as FiveRegisterInstruction).registerD
    if (width > 15 || source > 15) refuse("the width cap in $where works in v$width and v$source, past what a call can name")
    if (width == source) refuse("the width cap in $where answers over the clip's width")
    return WidthCap(at, width, source)
}

private fun MethodReference.isWidthCapShape() =
    returnType == "I" && parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, "I", "Z", "Z", "Z")

private fun BytecodePatchContext.raiseWidth(step: WidthStep) {
    val method = mutableClassDefBy(step.method.definingClass).methods.single { it.sameAs(step.method) }
    val where = "${step.method.definingClass}->${step.method.name}"
    if (0 in method.jumpTargets()) refuse("something jumps back to the first instruction of $where")
    method.requireLocals(PATCH, 2)
    val cap = method.widthCap(where)
    method.addInstructions(
        cap.at + 2,
        """
            invoke-static { v${cap.width}, v${cap.source} }, $RENDER_WIDTH_HOOK
            move-result v${cap.width}
        """.trimIndent(),
    )
    val invoke = if (step.onInterface) "invoke-interface" else "invoke-virtual"
    val first = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val upload = "p${first + 2}"
    val asked = "p${first + 3}"
    method.addInstructionsWithLabels(
        0,
        """
            const/4 v0, 0x0
            move-object/from16 v1, $upload
            if-eqz v1, :ask
            $invoke { v1 }, ${step.shareType.definingClass}->${step.shareType.name}()$SHARE_TYPE
            move-result-object v0
            :ask
            move/from16 v1, $asked
            invoke-static { v0, v1 }, $RESOLUTION_HOOK
            move-result v0
            move/from16 $asked, v0
        """.trimIndent(),
    )
}

private class PhotoSetup(val method: MethodReference, val field: FieldReference?)

private fun BytecodePatchContext.findPhotoSetup(): PhotoSetup {
    val naming = classesLoadingString(IMAGE_WEBP).flatMap { classDef ->
        classDef.methods.filter { loadsString(it, IMAGE_WEBP) && loadsString(it, IMAGE_JPEG) }
    }
    val shaped = naming.flatMap { method ->
        method.implementation?.instructions?.toList().orEmpty()
            .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
            .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
    }.filter { it.isPhotoSetupShape() }.distinctBy { "${it.definingClass}->${it.name}" }
    val found = shaped.filter { candidate ->
        classDefByOrNull(candidate.definingClass)?.methods?.any { it.compressesBitmap() } == true
    }
    if (shaped.isEmpty()) {
        val built = naming.flatMap { method ->
            method.implementation?.instructions?.toList().orEmpty()
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }
        }.distinct()
        val compressing = built.mapNotNull { classDefByOrNull(it) }.flatMap { classDef ->
            classDef.methods.mapNotNull { method -> method.qualityField(classDef.type)?.let { PhotoSetup(method, it) } }
        }
        return compressing.singleOrNull()
            ?: refuse("expected one photo class built beside $IMAGE_WEBP and $IMAGE_JPEG compressing at its own quality, found ${compressing.size}")
    }
    return found.singleOrNull()?.let { PhotoSetup(it, null) }
        ?: refuse("expected one photo setup called beside $IMAGE_WEBP and $IMAGE_JPEG, found ${found.size} (${naming.size} methods name both, ${shaped.size} calls of the shape)")
}

private fun Method.qualityField(owner: String): FieldReference? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "Z" || parameterTypes.isNotEmpty()) return null
    val code = implementation?.instructions?.toList() ?: return null
    val targets = jumpTargets()
    val qualities = code.indices.mapNotNull { at ->
        val call = (code[at] as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        val parameters = call.parameterTypes.map(CharSequence::toString)
        val registers = code[at] as? FiveRegisterInstruction ?: return@mapNotNull null
        when {
            code[at].opcode == Opcode.INVOKE_VIRTUAL && call.definingClass == BITMAP && call.name == "compress" &&
                parameters == listOf(COMPRESS_FORMAT, "I", "Ljava/io/OutputStream;") -> at to registers.registerE
            code[at].opcode == Opcode.INVOKE_STATIC && call.returnType == "Z" &&
                parameters == listOf(COMPRESS_FORMAT, BITMAP, "Ljava/io/OutputStream;", "I") -> at to registers.registerF
            else -> null
        }
    }
    if (qualities.isEmpty()) return null
    val fields = qualities.map { (at, quality) ->
        val read = (at - 1 downTo 0).firstOrNull { before ->
            val written = (code[before] as? OneRegisterInstruction)?.registerA
            code[before].opcode.setsRegister() && written != null &&
                (written == quality || code[before].opcode.setsWideRegister() && written + 1 == quality)
        } ?: return null
        if ((read + 1..at).any { it in targets } || code[read].opcode != Opcode.IGET) return null
        val field = (code[read] as ReferenceInstruction).reference as FieldReference
        if (field.definingClass != owner || field.type != "I") return null
        "${field.definingClass}->${field.name}:${field.type}" to field
    }
    return fields.distinctBy { it.first }.singleOrNull()?.second
}

private fun Method.compressesBitmap(): Boolean = readOnly().implementation?.instructions?.any { instruction ->
    when (val reference = (instruction as? ReferenceInstruction)?.reference) {
        is MethodReference -> reference.definingClass == BITMAP && reference.name == "compress" ||
            reference.parameterTypes.any { it.toString() == COMPRESS_FORMAT }
        is FieldReference -> reference.type == COMPRESS_FORMAT
        else -> false
    }
} == true

private fun MethodReference.isPhotoSetupShape(): Boolean {
    val types = parameterTypes.map(CharSequence::toString)
    return types.size == 4 && types[0] == BITMAP && types[1].startsWith("L") && types[2] == "I" && types[3] == "I" && returnType == definingClass
}

private fun BytecodePatchContext.raisePhotoQuality(found: PhotoSetup) {
    val setup = found.method
    val method = mutableClassDefBy(setup.definingClass).methods.single { it.sameAs(setup) }
    if (0 in method.jumpTargets()) refuse("something jumps back to the first instruction of ${setup.definingClass}->${setup.name}")
    val field = found.field
    if (field != null) {
        method.requireLocals(PATCH, 2)
        val read = "${field.definingClass}->${field.name}:${field.type}"
        method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget v1, v0, $read
                invoke-static { v1 }, $PHOTO_QUALITY_HOOK
                move-result v1
                iput v1, v0, $read
            """.trimIndent(),
        )
        return
    }
    method.requireLocals(PATCH, 1)
    method.addInstructions(
        0,
        """
            move/from16 v0, p2
            invoke-static { v0 }, $PHOTO_QUALITY_HOOK
            move-result v0
            move/from16 p2, v0
        """.trimIndent(),
    )
}

private class PhotoSizeStep(val method: MethodReference, val tiers: Map<Int, Int>)

private fun BytecodePatchContext.findPhotoSizeStep(): PhotoSizeStep {
    val steps = classesLoadingString(PHOTO_SIZE_ERROR).flatMap { classDef ->
        classDef.methods.filter { it.isPhotoSizeStepShape() && loadsString(it, PHOTO_SIZE_ERROR) }
    }
    val method = steps.singleOrNull() ?: refuse("expected one photo size step loading \"$PHOTO_SIZE_ERROR\", found ${steps.size}")
    val where = "${method.definingClass}->${method.name}"
    val types = method.parameterTypes.map(CharSequence::toString)
    val self = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val first = method.implementation!!.registerCount - types.size - self
    val code = method.implementation!!.instructions.toList()
    val tiers = PHOTO_TIERS.associateWith { tier ->
        val flags = code.indices.mapNotNull { at ->
            val load = code[at] as? NarrowLiteralInstruction ?: return@mapNotNull null
            val branch = code.getOrNull(at - 1) ?: return@mapNotNull null
            val call = code.getOrNull(at + 1) ?: return@mapNotNull null
            val test = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            if (load.narrowLiteral != tier || branch.opcode != Opcode.IF_EQZ || call.opcode != Opcode.INVOKE_STATIC) return@mapNotNull null
            if (test.returnType != "Z" || test.parameterTypes.map(CharSequence::toString) != listOf("I", "I", "I")) return@mapNotNull null
            val flag = (branch as OneRegisterInstruction).registerA
            flag.takeIf { it - first - self in types.indices && types[it - first - self] == "Z" }
        }
        flags.singleOrNull() ?: refuse("$where tests the $tier px size on ${flags.size} boolean parameters, expected one")
    }
    if (tiers.values.distinct().size != tiers.size) refuse("$where tests two of its sizes on one parameter")
    return PhotoSizeStep(method, tiers)
}

private fun Method.isPhotoSizeStepShape(): Boolean {
    val types = parameterTypes.map(CharSequence::toString)
    return returnType == POINT && types.size > 4 && types[0] == POINT && types[1] == USER_SESSION &&
        types[2] == "I" && types[3] == "I" && types.drop(4).all { it == "Z" }
}

private fun BytecodePatchContext.raisePhotoSize(step: PhotoSizeStep) {
    val method = mutableClassDefBy(step.method.definingClass).methods.single { it.sameAs(step.method) }
    if (0 in method.jumpTargets()) refuse("something jumps back to the first instruction of ${step.method.definingClass}->${step.method.name}")
    method.requireLocals(PATCH, 2)
    method.addInstructions(
        0,
        step.tiers.entries.joinToString("\n") { (tier, flag) ->
            """
                const/16 v0, $tier
                move/from16 v1, v$flag
                invoke-static { v0, v1 }, $PHOTO_TIER_HOOK
                move-result v0
                move/from16 v$flag, v0
            """.trimIndent()
        },
    )
}

private class UploadSettings(
    val method: MethodReference,
    val at: Int,
    val upload: Int,
    val size: Int,
    val frameRate: Int,
    val expand: Int,
    val shortSide: Int,
    val holder: FieldReference,
    val shareType: FieldReference,
    val scratch: Int,
    val answer: Int,
)

private fun BytecodePatchContext.findUploadSettings(): UploadSettings {
    val readers = classesLoadingString(TRANSCODE_DIMENSION).flatMap { classDef ->
        classDef.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && loadsString(method, TRANSCODE_DIMENSION) &&
                method.calls { it.definingClass == JSON_OBJECT && it.name == "optInt" } && method.calls { it.isTranscodeBuilderShape() }
        }
    }
    val method = readers.singleOrNull()
        ?: refuse("expected one method reading \"$TRANSCODE_DIMENSION\" from the server's upload settings, found ${readers.size}")
    val where = "${method.definingClass}->${method.name}"
    val code = method.implementation!!.instructions.toList()
    val calls = code.indices.filter { at ->
        code[at].opcode == Opcode.INVOKE_VIRTUAL_RANGE && ((code[at] as ReferenceInstruction).reference as MethodReference).isTranscodeBuilderShape()
    }
    val at = calls.singleOrNull() ?: refuse("expected one transcode builder call in $where, found ${calls.size}")
    val call = (code[at] as ReferenceInstruction).reference as MethodReference
    val first = (code[at] as RegisterRangeInstruction).startRegister + 1
    val upload = first + 2
    val size = first + 4
    val frameRate = first + 6
    val expand = first + 7
    val shortSide = first + 8
    if (shortSide > 15) refuse("the transcode builder call in $where passes its size and frame rate in v$size to v$shortSide, past what a call can name")
    if (!code.readsOptIntInto(at, size)) refuse("the size $where hands the transcode builder in v$size isn't read from the server's reply")
    if (at in method.jumpTargets()) refuse("something jumps to the transcode builder call in $where")

    val uploadType = call.parameterTypes[2].toString()
    val uploadClass = classDefByOrNull(uploadType) ?: refuse("the upload $uploadType isn't in this build")
    val routes = uploadClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { holder ->
        val shareTypes = classDefByOrNull(holder.type)?.fields?.filter { it.type == SHARE_TYPE && !AccessFlags.STATIC.isSet(it.accessFlags) }
        shareTypes?.singleOrNull()?.let { holder to it }
    }
    val (holder, shareType) = routes.singleOrNull()
        ?: refuse("$uploadType holds ${routes.size} fields of a class holding a share type, expected one")

    val (scratch, answer) = method.freeLocalsAt("the transcode builder call in $where", at, 2)
    return UploadSettings(method, at, upload, size, frameRate, expand, shortSide, holder, shareType, scratch, answer)
}

private fun MethodReference.isTranscodeBuilderShape(): Boolean {
    val types = parameterTypes.map(CharSequence::toString)
    return types.size == 9 && types.take(3).all { it.startsWith("L") } && types[3] == "F" &&
        types.subList(4, 7).all { it == "I" } && types.subList(7, 9).all { it == "Z" } && returnType.startsWith("L")
}

private fun List<Instruction>.readsOptIntInto(at: Int, register: Int): Boolean {
    val write = (at - 1 downTo 0).firstOrNull { this[it].writes(register) } ?: return false
    if (this[write].opcode != Opcode.MOVE_RESULT || write == 0) return false
    val read = (this[write - 1] as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return read.definingClass == JSON_OBJECT && read.name == "optInt"
}

private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}

private fun BytecodePatchContext.raiseUploadSize(settings: UploadSettings) {
    val method = mutableClassDefBy(settings.method.definingClass).methods.single { it.sameAs(settings.method) }
    val share = settings.scratch
    val answer = settings.answer
    method.addInstructionsWithLabels(
        settings.at,
        """
            move-object/from16 v$share, v${settings.upload}
            iget-object v$share, v$share, ${settings.holder.definingClass}->${settings.holder.name}:${settings.holder.type}
            if-eqz v$share, :ask
            iget-object v$share, v$share, ${settings.shareType.definingClass}->${settings.shareType.name}:$SHARE_TYPE
            :ask
            invoke-static { v$share, v${settings.size}, v${settings.shortSide} }, $UPLOAD_SIZE_HOOK
            move-result v$answer
            if-eq v$answer, v${settings.size}, :rate
            move v${settings.size}, v$answer
            const/4 v${settings.expand}, 0x0
            :rate
            invoke-static { v$share, v${settings.frameRate}, v${settings.size}, v${settings.shortSide} }, $FRAME_RATE_SIZE_HOOK
            move-result v${settings.frameRate}
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.raiseStoryUploadQuality(check: QualityCheck) {
    val method = mutableClassDefBy(check.type).methods.single {
        it.name == check.name && it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val where = "${check.type}->${check.name}"
    if (0 in method.jumpTargets()) refuse("something jumps back to the first instruction of $where")
    method.requireLocals(PATCH, 1)
    val registers = method.implementation!!.registerCount
    if (registers > 16) refuse("$where has $registers registers, so this isn't in one an instance field read can name")
    method.addInstructionsWithLabels(
        0,
        """
            iget-object v0, p0, ${check.shareType.definingClass}->${check.shareType.name}:$SHARE_TYPE
            invoke-static { v0 }, $FULL_QUALITY
            move-result v0
            if-eqz v0, :instagram
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel("instagram", method.getInstruction(0)),
    )
}

private fun MutableMethod.addAtControlFlowLabel(insertIndex: Int, smali: String) {
    // Shift the original instruction past our injected block so incoming branch labels land on our code.
    addInstruction(insertIndex + 1, getInstruction(insertIndex))
    addInstructionsWithLabels(insertIndex + 1, smali)
    removeInstruction(insertIndex)
}

private fun Method.calls(matches: (MethodReference) -> Boolean): Boolean = implementation?.instructions?.any {
    it.opcode.name.startsWith("invoke") && ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let(matches) == true
} == true

private fun Method.reads(field: FieldReference): Boolean = implementation?.instructions?.any {
    it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { read ->
        read.definingClass == field.definingClass && read.name == field.name && read.type == field.type
    }
} == true

private fun MethodReference.sameAs(other: MethodReference) = definingClass == other.definingClass && name == other.name &&
    returnType == other.returnType && parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)
