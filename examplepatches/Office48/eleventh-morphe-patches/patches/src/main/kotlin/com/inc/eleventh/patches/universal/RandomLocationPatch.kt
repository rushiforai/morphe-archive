package com.inc.eleventh.patches.universal

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.inc.eleventh.patches.shared.Constants
import java.lang.Double as JavaDouble
import java.lang.Long as JavaLong

private fun doubleToSmaliHexBits(value: Double): String {
    val rawBits = JavaDouble.doubleToRawLongBits(value)
    return "0x${JavaLong.toHexString(rawBits)}L"
}

private fun resolveReplacementDescriptor(reference: MethodReference): String? {
    if (reference.definingClass != Constants.LOCATION_CLASS_DESCRIPTOR) return null
    if (reference.returnType != "D") return null
    if (reference.parameterTypes.isNotEmpty()) return null

    return when (reference.name) {
        Constants.GET_LATITUDE_NAME -> "${Constants.EXTENSION_CLASS_DESCRIPTOR}->getLat()D"
        Constants.GET_LONGITUDE_NAME -> "${Constants.EXTENSION_CLASS_DESCRIPTOR}->getLon()D"
        else -> null
    }
}

private fun overrideDoubleGetter(classDescriptor: String, methodName: String, value: Double) {
    val helperClass = runCatching { mutableClassDefBy(classDescriptor) }.getOrElse {
        error(
            "Class extension $classDescriptor tidak ditemukan. " +
                "Tambahkan aturan -keep di extensions/proguard-rules.pro lalu build ulang.",
        )
    }

    val getterMethod = helperClass.methods.firstOrNull { method ->
        method.name == methodName &&
            method.returnType == "D" &&
            method.parameterTypes.isEmpty()
    } ?: error(
        "Method $classDescriptor->$methodName()D tidak ditemukan (kemungkinan dihapus/di-inline oleh R8). " +
            "Pastikan -keep di extensions/proguard-rules.pro sudah aktif.",
    )

    // Setiap method bertipe return double (D) pasti memiliki minimal 2 register (v0, v1).
    getterMethod.addInstructions(
        0,
        """
        const-wide v0, ${doubleToSmaliHexBits(value)}
        return-wide v0
        """.trimIndent(),
    )
}

@Suppress("unused")
val randomLocationPatch = patch(
    name = "Random Location Offset",
    description = "Mengacak hasil Location.getLatitude() dan getLongitude() di sekitar koordinat pusat dengan radius yang dapat dikonfigurasi lewat Patch Options.",
    default = false,
) {
    // Mode universal: tanpa compatibleWith(...) agar berlaku untuk semua aplikasi.
    extendWith("extensions/extension.mpe")

    val baseLatitude by stringOption(
        key = "baseLatitude",
        default = Constants.DEFAULT_BASE_LAT.toString(),
        title = "Latitude Pusat",
        description = "Koordinat lintang pusat dalam derajat desimal (-90 sampai 90). Contoh: -7.0013204",
        required = true,
        validator = { value ->
            val parsed = value?.trim()?.toDoubleOrNull()
            parsed != null && parsed in -90.0..90.0
        },
    )

    val baseLongitude by stringOption(
        key = "baseLongitude",
        default = Constants.DEFAULT_BASE_LON.toString(),
        title = "Longitude Pusat",
        description = "Koordinat bujur pusat dalam derajat desimal (-180 sampai 180). Contoh: 108.9444875",
        required = true,
        validator = { value ->
            val parsed = value?.trim()?.toDoubleOrNull()
            parsed != null && parsed in -180.0..180.0
        },
    )

    val radiusDegrees by stringOption(
        key = "radiusDegrees",
        default = Constants.DEFAULT_RADIUS_DEG.toString(),
        title = "Radius Acak (Derajat)",
        description = "Lebar variasi acak (0.000036 ≈ 4m, 0.00009 ≈ 10m, 0.00018 ≈ 20m). Default: 0.000036",
        required = true,
        validator = { value ->
            val parsed = value?.trim()?.toDoubleOrNull()
            parsed != null && parsed >= 0.0 && parsed <= 1.0
        },
    )

    execute {
        val latValue = baseLatitude?.trim()?.toDoubleOrNull() ?: Constants.DEFAULT_BASE_LAT
        val lonValue = baseLongitude?.trim()?.toDoubleOrNull() ?: Constants.DEFAULT_BASE_LON
        val radiusValue = radiusDegrees?.trim()?.toDoubleOrNull() ?: Constants.DEFAULT_RADIUS_DEG

        // 1) Suntikkan nilai Patch Options langsung ke getter statis LocationHelper
        //    tanpa bergantung pada <clinit>()V (tahan terhadap optimasi javac/R8).
        overrideDoubleGetter(Constants.EXTENSION_CLASS_DESCRIPTOR, "getBaseLat", latValue)
        overrideDoubleGetter(Constants.EXTENSION_CLASS_DESCRIPTOR, "getBaseLon", lonValue)
        overrideDoubleGetter(Constants.EXTENSION_CLASS_DESCRIPTOR, "getRadius", radiusValue)

        // 2) Tahap 1: Kumpulkan class & method kandidat lewat classDefForEach (tanpa mutasi di dalam loop).
        val targets = mutableListOf<Pair<String, List<Triple<String, List<String>, String>>>>()

        classDefForEach { classDef ->
            val classType = classDef.type
            if (
                classType == Constants.EXTENSION_CLASS_DESCRIPTOR ||
                classType.startsWith("Ljava/") ||
                classType.startsWith("Ljavax/") ||
                classType.startsWith("Lkotlin/") ||
                classType.startsWith("Landroidx/")
            ) {
                return@classDefForEach
            }

            val candidateMethods = mutableListOf<Triple<String, List<String>, String>>()
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                val hasTargetCall = impl.instructions.any { instruction ->
                    val opcode = instruction.opcode
                    if (!(opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE)) return@any false
                    val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@any false
                    resolveReplacementDescriptor(methodRef) != null
                }
                if (hasTargetCall) {
                    candidateMethods.add(
                        Triple(
                            method.name,
                            method.parameterTypes.map { it.toString() },
                            method.returnType,
                        ),
                    )
                }
            }

            if (candidateMethods.isNotEmpty()) {
                targets.add(classType to candidateMethods)
            }
        }

        // 3) Tahap 2: Mutasi hanya class yang memiliki call-site target menggunakan mutableClassDefBy(classType).
        var patchedCallSites = 0

        for ((classType, candidateMethods) in targets) {
            val mutableClass = mutableClassDefBy(classType)
            for ((name, params, returnType) in candidateMethods) {
                val mutableMethod = mutableClass.methods.firstOrNull { m ->
                    m.name == name &&
                        m.returnType == returnType &&
                        m.parameterTypes.map { it.toString() } == params
                } ?: continue

                val instructions = mutableMethod.implementation?.instructions?.toList() ?: continue
                for (index in instructions.indices) {
                    val instruction = instructions[index]
                    val opcode = instruction.opcode
                    if (!(opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE)) continue

                    val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: continue
                    val targetDescriptor = resolveReplacementDescriptor(methodRef) ?: continue

                    // invoke-static {} menggunakan 0 register sehingga aman bagi registerCount asli
                    // dan tetap menyalurkan hasil double ke instruksi move-result-wide di (index + 1).
                    mutableMethod.replaceInstruction(
                        index,
                        "invoke-static {}, $targetDescriptor",
                    )
                    patchedCallSites++
                }
            }
        }

        if (patchedCallSites == 0) {
            println("[Random Location Offset] Peringatan: tidak ditemukan pemanggilan Location target pada APK ini.")
        }
    }
}

