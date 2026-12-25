package app.mapsvoice.patches.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Files by Google lists a USB drive only on Android 12 and newer. On older Android (BYD head units run Android 10)
// it still finds the drive, through the system's list of volumes, but the code that builds the storage list skips
// the lookup behind an "Android 12 or newer?" check. Worse, the SD card entry leaves out every drive that the same
// lookup calls USB, so a USB drive shows up nowhere.
//
// This patch removes that check (1.13458: `qgm.c(31)` right before `qfa.a()`), so the drive appears under
// "USB storage" as on newer Android. Files asks for access to the drive the way it does for SD cards on Android 10
// (the system's folder-access screen).
//
// The places that then treat a file or link as being on the USB drive have the same "Android 12 or newer?" check
// (1.13458: in quz, qet.b and others). They are plain checks with no Android 12 feature behind them, so they are
// removed too: every method that names the USB storage type (the enum constant "USB") or reads the USB drive's root.
// Left as they are: the lookup itself (its Android 12 branch uses an Android 11 call) and the access request (it has
// its own way for older Android).
//
// Files' lookup itself only takes a drive whose disk Android marks as USB. When it finds nothing, FilesUsb.usbVolume()
// looks at the system's mounts instead (see addFallbackLookup).
//
// FilesUsb.report logs what the lookup found and every volume Android reports, for the "Patch log" patch.

private val usbLogger = Logger.getLogger("app.mapsvoice.patches.files.FilesUsbDrivesPatch")

/** The USB drive lookup: no parameters, returns an Optional, logs "Error in getting USB volume!". */
internal object UsbVolumeFingerprint : Fingerprint(
    parameters = listOf(),
    filters = listOf(
        string("Error in getting USB volume!"),
    ),
)

private fun MethodReference.sameAs(other: MethodReference) = definingClass == other.definingClass &&
    name == other.name && returnType == other.returnType &&
    parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)

private fun Method.callsMethod(target: MethodReference) = implementation?.instructions?.any { instruction ->
    val call = instruction.getReference<MethodReference>() ?: return@any false
    call.definingClass == target.definingClass && call.name == target.name &&
        call.returnType == target.returnType && call.parameterTypes.isEmpty()
} == true

private const val REPORT = "Lapp/mapsvoice/extension/FilesUsb;->report(Ljava/lang/Object;)V"
private const val USB_VOLUME = "Lapp/mapsvoice/extension/FilesUsb;->usbVolume()[Ljava/lang/String;"
private const val FINGERPRINT = "Landroid/os/Build;->FINGERPRINT:Ljava/lang/String;"

/**
 * Files' lookup (1.13458: qfa.a()) walks its own volume list (StorageManager.getVolumes(), hidden) and takes the one
 * whose disk says isUsb. Some head units mount a USB stick without that flag, and on some the hidden calls fail; then
 * the loop ends (or its catch falls through) at the robolectric `Build.FINGERPRINT` check, which returns nothing on a
 * real device. There, FilesUsb.usbVolume() looks at the system's mounts instead (a public volume on a SCSI disk, as
 * other file managers do), and the drive it finds is returned as Files' own volume: new Volume(fsUuid, path,
 * new DiskFlags(adoptable = false, sd = false, usb = true)), wrapped in Files' "present" Optional.
 */
private fun addFallbackLookup(lookup: MutableMethod) {
    val code = lookup.instructions.toList()
    val at = code.indexOfFirst {
        it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.toString() == FINGERPRINT
    }
    if (at < 0) throw PatchException("USB drives: no end of the USB drive loop in $lookup")
    val before = code.take(at)

    // The disk flags class and its USB flag: the boolean the loop checks.
    val usbFlag = before.firstOrNull { it.opcode == Opcode.IGET_BOOLEAN }?.getReference<FieldReference>()
        ?: throw PatchException("USB drives: no USB flag in $lookup")
    val flagsType = usbFlag.definingClass
    val flagsInit = mutableClassDefBy(flagsType).methods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z", "Z")
    } ?: throw PatchException("USB drives: no $flagsType(boolean, boolean, boolean)")
    // Which of the three parameters is stored in the USB flag.
    val flagsCode = flagsInit.implementation!!
    val store = flagsCode.instructions.firstOrNull {
        it.opcode == Opcode.IPUT_BOOLEAN && it.getReference<FieldReference>()?.name == usbFlag.name
    } as? TwoRegisterInstruction
        ?: throw PatchException("USB drives: $flagsType doesn't set ${usbFlag.name}")
    val usbParam = store.registerA - (flagsCode.registerCount - 3)
    if (usbParam !in 0..2) throw PatchException("USB drives: unexpected $flagsType constructor")
    val flagArgs = (0..2).joinToString(", ") { if (it == usbParam) "v6" else "v5" }

    // The volume class: the one the loop casts to, with a (String fsUuid, String path, flags) constructor.
    val volumeType = before.filter { it.opcode == Opcode.CHECK_CAST }
        .mapNotNull { it.getReference<TypeReference>()?.type }
        .firstOrNull { type ->
            type != flagsType && runCatching {
                mutableClassDefBy(type).methods.any {
                    it.name == "<init>" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(STRING_TYPE, STRING_TYPE, flagsType)
                }
            }.getOrDefault(false)
        } ?: throw PatchException("USB drives: no volume class in $lookup")

    // Files' "present" Optional: what the loop returns when it finds the drive.
    val presentType = before.firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
        ?.getReference<TypeReference>()?.type
        ?: throw PatchException("USB drives: no Optional in $lookup")

    // v1..v6 are free here (the code after this sets them before use); v0 and p0 are kept.
    val registers = lookup.implementation!!.registerCount
    if (registers < 8 || lookup.parameterTypes.isNotEmpty()) {
        throw PatchException("USB drives: unexpected registers in $lookup")
    }
    lookup.addInstructionsAtControlFlowLabel(
        at,
        """
            invoke-static { }, $USB_VOLUME
            move-result-object v1
            if-eqz v1, :files
            const/4 v2, 0x0
            aget-object v2, v1, v2
            const/4 v3, 0x1
            aget-object v3, v1, v3
            const/4 v5, 0x0
            const/4 v6, 0x1
            new-instance v4, $flagsType
            invoke-direct { v4, $flagArgs }, $flagsType-><init>(ZZZ)V
            new-instance v1, $volumeType
            invoke-direct { v1, v2, v3, v4 }, $volumeType-><init>($STRING_TYPE$STRING_TYPE$flagsType)V
            new-instance v2, $presentType
            invoke-direct { v2, v1 }, $presentType-><init>(Ljava/lang/Object;)V
            return-object v2
        """,
        ExternalLabel("files", lookup.getInstruction(at)),
    )
    usbLogger.info("USB drives: fallback lookup added to $lookup ($volumeType, $flagsType, $presentType)")
}

private const val STRING_TYPE = "Ljava/lang/String;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val USB_DRIVE_NAME = "Lapp/mapsvoice/extension/FilesUsb;->usbDriveName($CONTEXT_TYPE)$STRING_TYPE"

/**
 * Files shows its "USB storage" entry only when its own check (1.13458: quz.az(Context) -> Optional<String>) finds a
 * mass storage device with a product name in Android's USB device list (UsbManager.getDeviceList()). On head units
 * the drive is often behind the car's USB hub or listed without a name, so the entry stays hidden although the drive
 * is mounted and Files' lookup found it. The check first asks FilesUsb.usbDriveName(): while a USB drive is mounted it
 * returns the drive's name, wrapped in Files' "present" Optional; otherwise Files' own check runs.
 */
private fun addUsbDeviceFallback() {
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT_TYPE) &&
                method.returnType.startsWith("L") &&
                method.implementation?.instructions?.any {
                    it.getReference<MethodReference>()?.let { call ->
                        call.definingClass == "Landroid/hardware/usb/UsbManager;" && call.name == "getDeviceList"
                    } == true
                } == true &&
                method.implementation?.instructions?.any {
                    it.getReference<MethodReference>()?.name == "getInterfaceClass"
                } == true
        }.forEach { found += classDef.type to it }
    }
    val (type, check) = found.singleOrNull()
        ?: throw PatchException("USB drives: ${found.size} USB device checks found, expected 1")
    val method = mutableClassDefBy(type).methods.first {
        it.name == check.name && it.returnType == check.returnType &&
            it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT_TYPE)
    }
    // Files' "present" Optional: the class the check creates with its result (new X(Object)).
    val presentType = method.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.getReference<TypeReference>()?.type }
        .firstOrNull { candidate ->
            runCatching {
                mutableClassDefBy(candidate).methods.any {
                    it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
                }
            }.getOrDefault(false)
        } ?: throw PatchException("USB drives: no Optional in $method")
    if (method.implementation!!.registerCount < 3) throw PatchException("USB drives: unexpected registers in $method")
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0 }, $USB_DRIVE_NAME
            move-result-object v0
            if-eqz v0, :files
            new-instance v1, $presentType
            invoke-direct { v1, v0 }, $presentType-><init>(Ljava/lang/Object;)V
            return-object v1
        """,
        ExternalLabel("files", method.getInstruction(0)),
    )
    usbLogger.info("USB drives: USB device check falls back to the mounted drive in $method")
}

@Suppress("unused")
val filesUsbDrivesPatch = patch(
    name = "USB drives",
    description = "Shows USB drives in Files by Google on Android 10 and 11 (such as BYD head units), not only on " +
        "Android 12 and newer.",
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        val lookup = UsbVolumeFingerprint.method
        addFallbackLookup(lookup)
        addUsbDeviceFallback()
        val callers = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { it.callsMethod(lookup) }.forEach { callers += classDef.type to it }
        }

        var opened = 0
        val versionChecks = mutableListOf<MethodReference>()
        for ((type, found) in callers) {
            val method = mutableClassDefBy(type).methods.first {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val code = method.instructions.toList()
            val calls = code.indices.filter { i ->
                code[i].getReference<MethodReference>()?.let {
                    it.definingClass == lookup.definingClass && it.name == lookup.name && it.parameterTypes.isEmpty()
                } == true
            }
            for (call in calls) {
                // `const/16 vA, 31` / `invoke-virtual {.., vA}, check(int) -> boolean` / `move-result vB` /
                // `if-eqz vB, skip` a few instructions before the lookup.
                for (i in maxOf(2, call - 8) until call) {
                    val literal = code[i - 2] as? NarrowLiteralInstruction ?: continue
                    val check = code[i - 1].getReference<MethodReference>() ?: continue
                    if (literal.narrowLiteral != 31 || check.returnType != "Z" ||
                        check.parameterTypes.map(CharSequence::toString) != listOf("I") ||
                        code[i].opcode != Opcode.MOVE_RESULT
                    ) continue
                    val register = (code[i] as OneRegisterInstruction).registerA
                    method.replaceInstruction(i, "const/16 v$register, 0x1")
                    usbLogger.info("USB drives: Android 12 check removed in $method")
                    versionChecks += check
                    opened++
                }
            }
            // Report the lookup's result (from the last call up, so earlier indexes stay valid).
            for (call in calls.reversed()) {
                if (code.getOrNull(call + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                val result = (code[call + 1] as OneRegisterInstruction).registerA
                // The range form takes any register (the plain form only v0..v15).
                method.addInstruction(call + 2, "invoke-static/range { v$result .. v$result }, $REPORT")
            }
        }
        if (opened == 0) throw PatchException("USB drives: no Android 12 check before the USB drive lookup $lookup")

        // The USB storage type: an enum constant set from the string "USB" (next to "SD_CARD" and "INTERNAL"). More
        // than one enum has these names; the right one is the one the storage roots holder uses (below).
        val usbTypes = mutableListOf<FieldReference>()
        classDefForEach { classDef ->
            val init = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val code = init.implementation?.instructions?.toList() ?: return@classDefForEach
            val strings = code.mapNotNull { it.getReference<StringReference>()?.string }
            if ("USB" !in strings || "SD_CARD" !in strings || "INTERNAL" !in strings) return@classDefForEach
            val at = code.indexOfFirst { it.getReference<StringReference>()?.string == "USB" }
            code.drop(at).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }?.getReference<FieldReference>()?.let(usbTypes::add)
        }

        // The USB drive's root: the field a constructor sets from the USB type (the storage roots holder).
        var usbType: FieldReference? = null
        var usbRoot: FieldReference? = null
        classDefForEach { classDef ->
            if (usbRoot != null) return@classDefForEach
            for (init in classDef.methods.filter { it.name == "<init>" }) {
                val code = init.implementation?.instructions?.toList() ?: continue
                for (type in usbTypes) {
                    val at = code.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>() == type }
                    if (at < 0) continue
                    val field = code.drop(at).take(6).firstOrNull { it.opcode == Opcode.IPUT_OBJECT }
                        ?.getReference<FieldReference>() ?: continue
                    usbType = type
                    usbRoot = field
                    break
                }
                if (usbRoot != null) break
            }
        }
        val usb = usbType ?: throw PatchException("USB drives: Files' USB storage type not found")
        val usbTypeConstants = usbTypes.toList()
        val root = usbRoot ?: throw PatchException("USB drives: Files' USB drive root not found")
        usbLogger.info("USB drives: USB type $usb, USB root $root")

        // Every other method that names the USB type or reads the USB root: drop its Android 12 check.
        val users = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { method ->
                method != lookup && method.implementation?.instructions?.any {
                    val field = it.getReference<FieldReference>()
                    (it.opcode == Opcode.SGET_OBJECT && field == usb) || (it.opcode == Opcode.IGET_OBJECT && field == root)
                } == true && method.implementation!!.instructions.any { ins ->
                    ins.getReference<MethodReference>()?.let { ref -> versionChecks.any { it.sameAs(ref) } } == true
                }
            }.forEach { users += classDef.type to it }
        }
        var more = 0
        for ((type, found) in users) {
            val method = mutableClassDefBy(type).methods.first {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val code = method.instructions.toList()
            for (i in 2 until code.size) {
                val literal = code[i - 2] as? NarrowLiteralInstruction ?: continue
                val check = code[i - 1].getReference<MethodReference>() ?: continue
                if (literal.narrowLiteral != 31 || versionChecks.none { it.sameAs(check) } ||
                    code[i].opcode != Opcode.MOVE_RESULT
                ) continue
                val register = (code[i] as OneRegisterInstruction).registerA
                method.replaceInstruction(i, "const/16 v$register, 0x1")
                usbLogger.info("USB drives: Android 12 check removed in $method")
                more++
            }
        }
        if (more == 0) throw PatchException("USB drives: no Android 12 check where Files handles USB drives")

        giveUsbDocumentsARoot(usbTypeConstants, root)
        openWithoutFolderAccess(lookup)
        reportFailures()
        writeOutCopies()
    }
}

private const val FILES_USB = "Lapp/mapsvoice/extension/FilesUsb;"
private const val INTENT_TYPE = "Landroid/content/Intent;"
private const val PICK_FOLDER = "android.intent.action.OPEN_DOCUMENT_TREE"

/** The storage screen's failed copy, move, ... (1.13458: hvc.a(Object, Throwable)). */
internal object OperationFailedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Throwable;"),
    filters = listOf(
        string("Failed to copy files"),
    ),
)

/** The check of each written file (1.13458: qgd.g(document, size, onMismatch)); for SD cards only. */
internal object WrittenFileCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    filters = listOf(
        string("Suspect faulty OS! Target document size is 0 for "),
    ),
)

/** Files checks each file it has written there: FilesUsb.written makes sure that it is on the USB drive too. */
private fun writeOutCopies() {
    val check = WrittenFileCheckFingerprint.method
    if (check.parameterTypes.getOrNull(1)?.toString() != "J") throw PatchException("USB drives: unexpected parameters in $check")
    val code = check.instructions.toList()
    val at = code.indexOfFirst {
        it.opcode == Opcode.INVOKE_INTERFACE && it.getReference<MethodReference>()?.returnType == "Ljava/io/File;"
    }
    if (at < 0 || code[at + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("USB drives: no file in $check")
    val file = (code[at + 1] as OneRegisterInstruction).registerA
    check.addInstruction(at + 2, "invoke-static { v$file, p1, p2 }, $FILES_USB->written(Ljava/io/File;J)V")
    usbLogger.info("USB drives: written files checked in $check")
}

/** Files' copying (1.13458: qdm). */
internal object CopyFilesFingerprint : Fingerprint(
    filters = listOf(
        string("Error opening src/target doc in file copy "),
    ),
)

/**
 * "Error unknown": Files drops the reason. FilesUsb.failed logs it where the storage screen gets a failure, where Files
 * turns an I/O error into its own code (qdm.n(IOException)), and where it makes its own error with a cause
 * (qch(String, int, Throwable)).
 */
private fun reportFailures() {
    val failed = OperationFailedFingerprint.method
    failed.addInstruction(0, "invoke-static/range { p2 .. p2 }, $FILES_USB->failed(Ljava/lang/Throwable;)V")

    val copy = CopyFilesFingerprint.method
    val codes = mutableClassDefBy(copy.definingClass).methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "I" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/io/IOException;")
    } ?: throw PatchException("USB drives: no I/O error codes in ${copy.definingClass}")
    codes.addInstruction(0, "invoke-static/range { p0 .. p0 }, $FILES_USB->failed(Ljava/lang/Throwable;)V")

    val code = copy.instructions.toList()
    val at = code.indexOfFirst { it.getReference<StringReference>()?.string == "Error opening src/target doc in file copy " }
    val error = (at - 3..at + 6).firstNotNullOfOrNull { i ->
        code.getOrNull(i)?.getReference<MethodReference>()?.takeIf {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING_TYPE, "I", "Ljava/lang/Throwable;")
        }
    } ?: throw PatchException("USB drives: no error with a cause in $copy")
    val init = mutableClassDefBy(error.definingClass).methods.first {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == error.parameterTypes.map(CharSequence::toString)
    }
    val end = init.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    // The error itself has its message and cause by now.
    init.addInstructionsAtControlFlowLabel(end, "invoke-static { p0, p2 }, $FILES_USB->failed(Ljava/lang/Throwable;I)V")
    usbLogger.info("USB drives: failures reported in $failed, $codes, $init")
}

/** Asking for the USB drive's folder access (1.13458: kmp.d). */
internal object UsbAccessRequestFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("[USB-OTG] No activity to handle StorageVolume.createAccessIntent(String)"),
    ),
)

/**
 * How Files gets to the USB drive (1.13458: qez.e()): `if (Android 12) by path else folder access (OPEN_DOCUMENT_TREE)`.
 * Without that access Files says "Access denied". FilesUsb.openByPath also takes the first way when there is no access
 * but the folder can be read; the folder picker request (qez.i()) goes to the system's own picker.
 */
private fun openWithoutFolderAccess(lookup: Method) {
    fun Method.names(text: String) =
        implementation?.instructions?.any { it.getReference<StringReference>()?.string == text } == true

    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.filter { it.callsMethod(lookup) && it.names(PICK_FOLDER) }.forEach { found += classDef.type to it }
    }
    val (type, original) = found.singleOrNull()
        ?: throw PatchException("USB drives: ${found.size} ways to the USB drive found, expected 1")
    val access = mutableClassDefBy(type)
    val method = access.methods.first { it.name == original.name && it.returnType == original.returnType && it.parameterTypes.isEmpty() }
    val code = method.instructions.toList()
    val at = (2 until code.size).filter { i ->
        code[i].opcode == Opcode.MOVE_RESULT &&
            (code[i - 2] as? NarrowLiteralInstruction)?.narrowLiteral == 31 &&
            code[i - 1].getReference<MethodReference>()?.let {
                it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
            } == true
    }.singleOrNull() ?: throw PatchException("USB drives: no Android 12 check in $method")
    val register = (code[at] as OneRegisterInstruction).registerA
    method.addInstruction(at + 1, "invoke-static/range { v$register .. v$register }, $FILES_USB->openByPath(Z)Z")
    method.addInstruction(at + 2, "move-result v$register")

    val picker = access.methods.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == INTENT_TYPE && it.names(PICK_FOLDER)
    } ?: throw PatchException("USB drives: no folder picker request in $type")
    picker.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }.reversed()
        .forEach { index ->
            val result = (picker.getInstruction(index) as OneRegisterInstruction).registerA
            picker.addInstructionsAtControlFlowLabel(
                index,
                """
                    invoke-static/range { v$result .. v$result }, $FILES_USB->systemPicker($INTENT_TYPE)$INTENT_TYPE
                    move-result-object v$result
                """,
            )
        }

    val request = UsbAccessRequestFingerprint.method
    val status = request.parameterTypes.singleOrNull()?.toString()
        ?: throw PatchException("USB drives: unexpected parameters in $request")
    val intent = mutableClassDefBy(status).fields.singleOrNull { it.type == INTENT_TYPE }
        ?: throw PatchException("USB drives: no request in $status")
    if (request.implementation!!.registerCount < 3) throw PatchException("USB drives: no free register in $request")
    request.addInstructionsWithLabels(
        0,
        """
            iget-object v0, p1, $status->${intent.name}:$INTENT_TYPE
            invoke-static { v0 }, $FILES_USB->asking($INTENT_TYPE)V
        """,
    )
    usbLogger.info("USB drives: opened by path when readable in $method, asks in $request")
}

/** Files' document lookup for a link (1.13458: qet.b(Uri), 1.13298: qdq.b(Uri)). */
internal object DocumentForUriFingerprint : Fingerprint(
    parameters = listOf("Landroid/net/Uri;"),
    filters = listOf(
        string("Non-absolute path in file system uri: %s"),
    ),
)

/**
 * On Android 10 Files opens the USB drive through the system's folder access (content:// links). Its document lookup
 * gives such a document the root folder of its storage, so that the document also has a real path (root + the part of
 * the link after "2C93-D70E:"), but only for internal storage and the SD card:
 *
 *     type = storageType(uri)
 *     if (type == INTERNAL) root = roots.internal.file
 *     else if (type == SD_CARD) root = roots.sdCard.root()
 *     // USB: root stays null, so the file has no path
 *
 * Without a path Files hands the installer a blank file name ("Invalid name:") and reads APK icons from "/". Right
 * after that `if`, a USB document gets the USB drive's root folder (the same field Files reads for file:// links),
 * as SD card documents get theirs. Reading, opening and installing then go by path (Files has legacy storage access
 * on Android 10); writing still goes through the folder access, as for SD cards.
 */
private fun giveUsbDocumentsARoot(usbTypes: List<FieldReference>, usbRoot: FieldReference) {
    val method = DocumentForUriFingerprint.method
    val code = method.instructions.toList()
    val fail = { what: String -> PatchException("USB drives: $what in $method") }

    // The SD card branch, the last one before the document is made: if-ne vType, vSd / iget-object vX, vHolder,
    // roots.sdCard / invoke-interface { vX }, root()File / move-result-object vRoot.
    val documentAt = code.indexOfFirst {
        it.getReference<MethodReference>()?.let { call ->
            call.definingClass == "Landroid/provider/DocumentsContract;" && call.name == "isDocumentUri"
        } == true
    }
    if (documentAt < 0) throw fail("no document check")
    val rootCall = (documentAt - 1 downTo 3).firstOrNull { i ->
        code[i].opcode == Opcode.INVOKE_INTERFACE &&
            code[i].getReference<MethodReference>()?.let { it.returnType == "Ljava/io/File;" && it.parameterTypes.isEmpty() } == true &&
            code[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT
    } ?: throw fail("no SD card root")
    val rootRegister = (code[rootCall + 1] as OneRegisterInstruction).registerA
    val holderGet = code[rootCall - 1]
    if (holderGet.opcode != Opcode.IGET_OBJECT) throw fail("no storage roots before the SD card root")
    val holderRegister = (holderGet as TwoRegisterInstruction).registerB
    val typeCheck = code[rootCall - 2]
    if (typeCheck.opcode != Opcode.IF_NE) throw fail("no SD card check")
    val typeRegister = (typeCheck as TwoRegisterInstruction).registerA
    val sdLoad = code[rootCall - 3]
    val storageType = sdLoad.getReference<FieldReference>()?.definingClass
    if (sdLoad.opcode != Opcode.SGET_OBJECT || storageType == null) throw fail("no SD card type")
    val usb = usbTypes.firstOrNull { it.definingClass == storageType } ?: throw fail("no USB constant in $storageType")
    if (usbRoot.definingClass != (holderGet.getReference<FieldReference>()?.definingClass)) {
        throw fail("the USB root (${usbRoot}) is not one of these storage roots")
    }
    // The root's folder: the File field Files reads from the USB root for file:// links.
    val rootFile = code.indices.firstNotNullOfOrNull { i ->
        if (code[i].opcode != Opcode.IGET_OBJECT || code[i].getReference<FieldReference>() != usbRoot) return@firstNotNullOfOrNull null
        code.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT }
            ?.getReference<FieldReference>()?.takeIf { it.type == "Ljava/io/File;" }
    } ?: throw fail("no folder of the USB root")
    if (listOf(rootRegister, holderRegister, typeRegister).any { it > 15 }) throw fail("unexpected registers")

    // After the type checks: `sget-object vOpt, Optional.absent` and, for internal storage and the SD card only,
    // `invoke-static { vRoot }, Optional.of(Object)` / `move-result-object vOpt`.
    val afterChecks = rootCall + 2
    val absentAt = (afterChecks until documentAt).firstOrNull { code[it].opcode == Opcode.SGET_OBJECT }
        ?: throw fail("no empty root")
    val optionalRegister = (code[absentAt] as OneRegisterInstruction).registerA
    val wrapAt = (absentAt + 1 until documentAt).firstOrNull { i ->
        code[i].opcode == Opcode.INVOKE_STATIC && code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            (code[i + 1] as OneRegisterInstruction).registerA == optionalRegister &&
            (code[i] as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)?.let {
                it.registerCount == 1 && it.registerC == rootRegister
            } == true
    } ?: throw fail("no root wrapped")
    val wrap = code[wrapAt].getReference<MethodReference>()!!
    if (optionalRegister > 15) throw fail("unexpected registers")

    // 2. Right after the empty root: any root that is set is wrapped (internal storage and the SD card again, as
    //    Files does next, and now the USB drive). Its type checks then run as before.
    val wrapAnyAt = absentAt + 1
    method.addInstructionsWithLabels(
        wrapAnyAt,
        """
            if-eqz v$rootRegister, :usb_root_wrapped
            invoke-static { v$rootRegister }, $wrap
            move-result-object v$optionalRegister
        """,
        ExternalLabel("usb_root_wrapped", method.getInstruction(wrapAnyAt)),
    )

    // 1. Where the SD card check starts (reached only when the type isn't internal storage, with the storage roots
    //    still in vHolder): for the USB drive, the root is the drive's folder, and the SD card check is skipped.
    val sdAt = rootCall - 3
    method.addInstructionsAtControlFlowLabel(
        sdAt,
        """
            sget-object v$rootRegister, $usb
            if-ne v$typeRegister, v$rootRegister, :usb_root_none
            iget-object v$rootRegister, v$holderRegister, $usbRoot
            if-eqz v$rootRegister, :usb_root_none
            iget-object v$rootRegister, v$rootRegister, $rootFile
            goto :usb_root_after_sd
            :usb_root_none
            const/4 v$rootRegister, 0x0
        """,
        ExternalLabel("usb_root_after_sd", method.getInstruction(afterChecks)),
    )
    usbLogger.info("USB drives: USB documents get the USB drive's root in $method ($usb, $usbRoot, $rootFile)")
}
