package app.euthopiar.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal val COMPATIBILITY_PIXEL_CAMERA = Compatibility(
    name = "Pixel Camera",
    packageName = "com.google.android.GoogleCamera",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = listOf(
        AppTarget(version = "11.3.038.1025013078.20"),
        AppTarget(version = null, isExperimental = true),
    ),
)

// Clone installato accanto alla fotocamera originale (pacchetto rinominato dalle patch di Akshayykadam).
internal val COMPATIBILITY_PIXEL_CAMERA_CLONE = Compatibility(
    name = "Pixel Camera (clone)",
    packageName = "com.google.android.GoogleCameraEng",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = COMPATIBILITY_PIXEL_CAMERA.targets,
)

private const val GCAM_JNI = "Lcom/google/googlex/gcam/GcamModuleJNI;"
private const val ALLOW_UNKNOWN_DEVICES = "InitParams_allow_unknown_devices_set"

/** Indici delle chiamate che impostano InitParams.allow_unknown_devices. */
private fun Method.allowUnknownDevicesCalls() = implementation?.instructions
    ?.withIndex()
    ?.filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        ref.definingClass == GCAM_JNI && ref.name == ALLOW_UNKNOWN_DEVICES
    }
    ?.map { it.index }
    .orEmpty()

/**
 * Registro del terzo argomento (il boolean). La firma è (long, InitParams, boolean):
 * il long occupa due registri, quindi il boolean è il quarto registro della chiamata.
 */
private fun booleanArgRegister(ins: Any): Int = when (ins) {
    is FiveRegisterInstruction -> {
        check(ins.registerCount == 4) { "Chiamata allow_unknown_devices inattesa (${ins.registerCount} registri)." }
        ins.registerF
    }
    is RegisterRangeInstruction -> ins.startRegister + 3
    else -> throw IllegalStateException("Chiamata allow_unknown_devices in un formato inatteso.")
}

@Suppress("unused")
val pixelCameraUnknownDevicePatch = patch(
    name = "Allow unknown devices",
    description = "Fa avviare HDR+ anche sui telefoni non Pixel: quando non trova il profilo di tuning del " +
        "telefono, la libreria usa un profilo generico invece di fermarsi (come nelle build interne ENG di Google). " +
        "Risolve il crash all'avvio \"Gcam.g() on a null object reference\" / \"Unknown device code\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    execute {
        // 1. Classi che chiamano InitParams_allow_unknown_devices_set (nella 11.3.038 è una sola).
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.allowUnknownDevicesCalls().isNotEmpty() }) owners += classDef.type
        }
        check(owners.isNotEmpty()) { "Impostazione allow_unknown_devices non trovata in questa versione." }

        // 2. Prima di ogni chiamata il boolean viene forzato a true.
        var patched = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                method.allowUnknownDevicesCalls().reversed().forEach { index ->
                    val register = booleanArgRegister(method.implementation!!.instructions.elementAt(index))
                    val const = if (register <= 15) "const/4 v$register, 0x1" else "const/16 v$register, 0x1"
                    method.addInstruction(index, const)
                    patched++
                }
            }
        }
        check(patched > 0) { "Nessuna chiamata allow_unknown_devices modificata." }
    }
}
