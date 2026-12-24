package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.inc.eleventh.patches.shared.Constants
import java.lang.Double as JavaDouble
import java.lang.Long as JavaLong

private fun doubleToSmaliHexBits(value: Double): String {
    val rawBits = JavaDouble.doubleToRawLongBits(value)
    return "0x${JavaLong.toHexString(rawBits)}L"
}

/**
 * Override nilai return getter double di extension (dipakai untuk default Patch Options).
 */
private fun overrideDoubleGetter(classDescriptor: String, methodName: String, value: Double) {
    val helperClass = runCatching { mutableClassDefBy(classDescriptor) }.getOrElse {
        error(
            "Class extension $classDescriptor tidak ditemukan. " +
                "Pastikan -keep di extensions/proguard-rules.pro dan extendWith aktif.",
        )
    }

    val getterMethod = helperClass.methods.firstOrNull { method ->
        method.name == methodName &&
            method.returnType == "D" &&
            method.parameterTypes.isEmpty()
    } ?: return // method opsional (getBaseLat dll) bisa saja tidak dipanggil

    getterMethod.addInstructions(
        0,
        """
        const-wide v0, ${doubleToSmaliHexBits(value)}
        return-wide v0
        """.trimIndent(),
    )
}

private fun floatToSmaliHexBits(value: Float): String {
    val bits = java.lang.Float.floatToRawIntBits(value)
    return "0x${Integer.toHexString(bits)}"
}

private fun overrideFloatGetter(classDescriptor: String, methodName: String, value: Float) {
    val helperClass = runCatching { mutableClassDefBy(classDescriptor) }.getOrElse {
        error("Class extension $classDescriptor tidak ditemukan.")
    }
    val getterMethod = helperClass.methods.firstOrNull { method ->
        method.name == methodName &&
            method.returnType == "F" &&
            method.parameterTypes.isEmpty()
    } ?: return

    getterMethod.addInstructions(
        0,
        """
        const v0, ${floatToSmaliHexBits(value)}
        return v0
        """.trimIndent(),
    )
}

@Suppress("unused")
val simpatikLocationPatch = patch(
    name = "Simpatik Dynamic Location Spoof",
    description = "Spoof lokasi dinamis dari koordinat Unker (PresensiActivity) + offset acak ~5m, " +
        "spoof accuracy 5.0f, dan bypass isFromMockProvider/isMock. " +
        "Fallback ke lokasi asli jika Unker belum di-set.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)
    extendWith("extensions/extension.mpe")

    // Opsional: default koordinat jika LatLng di PresensiActivity gagal ditemukan
    val baseLatitude by stringOption(
        key = "baseLatitude",
        default = Constants.DEFAULT_BASE_LAT.toString(),
        title = "Latitude Default (Fallback)",
        description = "Dipakai hanya jika setBaseLat belum pernah dipanggil dari PresensiActivity.",
        required = false,
        validator = { value ->
            value.isNullOrBlank() || value.trim().toDoubleOrNull()?.let { it in -90.0..90.0 } == true
        },
    )

    val baseLongitude by stringOption(
        key = "baseLongitude",
        default = Constants.DEFAULT_BASE_LON.toString(),
        title = "Longitude Default (Fallback)",
        description = "Dipakai hanya jika setBaseLon belum pernah dipanggil dari PresensiActivity.",
        required = false,
        validator = { value ->
            value.isNullOrBlank() || value.trim().toDoubleOrNull()?.let { it in -180.0..180.0 } == true
        },
    )

    val radiusChoice by stringOption(
        key = "radiusChoice",
        default = "5",
        title = "Radius Acak",
        description = "Lebar offset acak di sekitar koordinat Unker. " +
            "Semakin kecil = semakin dekat ke titik pusat.",
        required = true,
        // Morphe/Revanced-style values → muncul sebagai dropdown di Manager
        values = mapOf(
            "≈ 3 meter" to "3",
            "≈ 5 meter" to "5",
            "≈ 10 meter" to "10",
            "≈ 15 meter" to "15",
            "≈ 20 meter" to "20",
        ),
    )

        execute {
        // ── 0) Default Patch Options (opsional) ──────────────────────────
        val latDefault = baseLatitude?.trim()?.toDoubleOrNull() ?: Constants.DEFAULT_BASE_LAT
        val lonDefault = baseLongitude?.trim()?.toDoubleOrNull() ?: Constants.DEFAULT_BASE_LON
        overrideDoubleGetter(Constants.EXTENSION_CLASS_DESCRIPTOR, "getBaseLat", latDefault)
        overrideDoubleGetter(Constants.EXTENSION_CLASS_DESCRIPTOR, "getBaseLon", lonDefault)

        // Mapping pilihan meter → derajat → accuracy
        val radiusDeg: Double
        val accuracyM: Float
        when (radiusChoice?.trim()) {
            "3" -> {
                radiusDeg = 0.000027
                accuracyM = 3.0f
            }
            "5" -> {
                radiusDeg = 0.000045
                accuracyM = 5.0f
            }
            "10" -> {
                radiusDeg = 0.000090
                accuracyM = 10.0f
            }
            "15" -> {
                radiusDeg = 0.000135
                accuracyM = 15.0f
            }
            "20" -> {
                radiusDeg = 0.000180
                accuracyM = 20.0f
            }
            else -> {
                radiusDeg = Constants.DEFAULT_RADIUS_DEG
                accuracyM = Constants.DEFAULT_ACCURACY_M
            }
        }
        overrideDoubleGetter(Constants.EXTENSION_CLASS_DESCRIPTOR, "getRadius", radiusDeg)
        overrideFloatGetter(Constants.EXTENSION_CLASS_DESCRIPTOR, "getAccuracy", accuracyM)

        // ── 1) Kumpulkan kandidat class (tanpa mutasi) ───────────────────
        data class MethodKey(val name: String, val params: List<String>, val returnType: String)

        val targets = mutableListOf<Pair<String, List<MethodKey>>>()

        classDefForEach { classDef ->
            val classType = classDef.type
            if (
                classType == Constants.EXTENSION_CLASS_DESCRIPTOR ||
                classType.startsWith("Ljava/") ||
                classType.startsWith("Ljavax/") ||
                classType.startsWith("Lkotlin/") ||
                classType.startsWith("Landroidx/") ||
                classType.startsWith("Lcom/google/android/gms/")
            ) {
                return@classDefForEach
            }

            val candidateMethods = mutableListOf<MethodKey>()
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                val interesting = impl.instructions.any { instruction ->
                    val opcode = instruction.opcode
                    if (opcode != Opcode.INVOKE_VIRTUAL &&
                        opcode != Opcode.INVOKE_VIRTUAL_RANGE &&
                        opcode != Opcode.INVOKE_DIRECT &&
                        opcode != Opcode.INVOKE_DIRECT_RANGE
                    ) return@any false

                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@any false

                    // Location getters / mock checks
                    if (ref.definingClass == Constants.LOCATION_CLASS_DESCRIPTOR) {
                        when (ref.name) {
                            Constants.GET_LATITUDE_NAME,
                            Constants.GET_LONGITUDE_NAME,
                            Constants.GET_ACCURACY_NAME,
                            Constants.IS_FROM_MOCK_PROVIDER_NAME,
                            Constants.IS_MOCK_NAME -> return@any true
                        }
                    }
                    false
                }
                if (interesting) {
                    candidateMethods.add(
                        MethodKey(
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

        // ── 2) PASS 1: replace saja (tidak ada addInstructions) ─────────
        var patchedLatLon = 0
        var patchedAccuracy = 0
        var patchedMock = 0

        for ((classType, candidateMethods) in targets) {
            val mutableClass = mutableClassDefBy(classType)

            for (key in candidateMethods) {
                val mutableMethod = mutableClass.methods.firstOrNull { m ->
                    m.name == key.name &&
                        m.returnType == key.returnType &&
                        m.parameterTypes.map { it.toString() } == key.params
                } ?: continue

                val instructions = mutableMethod.implementation?.instructions?.toList() ?: continue

                // Iterasi maju biasa — aman karena hanya replace (tidak geser index)
                for (index in instructions.indices) {
                    val instruction = instructions[index]
                    val opcode = instruction.opcode
                    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue

                    val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: continue
                    if (methodRef.definingClass != Constants.LOCATION_CLASS_DESCRIPTOR) continue

                    // A. getLatitude / getLongitude
                    if ((methodRef.name == Constants.GET_LATITUDE_NAME ||
                            methodRef.name == Constants.GET_LONGITUDE_NAME) &&
                        methodRef.returnType == "D" &&
                        methodRef.parameterTypes.isEmpty()
                    ) {
                        val locationReg = when (instruction) {
                            is FiveRegisterInstruction -> instruction.registerC
                            is OneRegisterInstruction -> instruction.registerA
                            else -> continue
                        }
                        val target = if (methodRef.name == Constants.GET_LATITUDE_NAME) "getLat" else "getLon"
                        mutableMethod.replaceInstruction(
                            index,
                            "invoke-static {v$locationReg}, " +
                                "${Constants.EXTENSION_CLASS_DESCRIPTOR}->$target(Landroid/location/Location;)D",
                        )
                        patchedLatLon++
                        continue
                    }

                    // B. getAccuracy
                    if (methodRef.name == Constants.GET_ACCURACY_NAME &&
                        methodRef.returnType == "F" &&
                        methodRef.parameterTypes.isEmpty()
                    ) {
                        mutableMethod.replaceInstruction(
                            index,
                            "invoke-static {}, ${Constants.EXTENSION_CLASS_DESCRIPTOR}->getAccuracy()F",
                        )
                        patchedAccuracy++
                        continue
                    }

                    // C. isFromMockProvider / isMock → force false
                    if ((methodRef.name == Constants.IS_FROM_MOCK_PROVIDER_NAME ||
                            methodRef.name == Constants.IS_MOCK_NAME) &&
                        methodRef.returnType == "Z" &&
                        methodRef.parameterTypes.isEmpty()
                    ) {
                        val nextIndex = index + 1
                        if (nextIndex < instructions.size) {
                            val next = instructions[nextIndex]
                            if (next.opcode == Opcode.MOVE_RESULT || next.opcode == Opcode.MOVE_RESULT_OBJECT) {
                                val destReg = (next as? OneRegisterInstruction)?.registerA ?: continue
                                mutableMethod.replaceInstruction(index, "const/4 v$destReg, 0x0")
                                mutableMethod.replaceInstruction(nextIndex, "nop")
                                patchedMock++
                            }
                        }
                    }
                }
            }
        }

        // ── 3) PASS 2: LatLng Unker — HANYA di 2 method spesifik ─────────
        var latLngHookCount = 0

        val presensiClassName = "Lid/rafly/simpatikmobile/Activity/PresensiActivity;"
        val unkerMethods = listOf("setupUnkerLocation", "setupUnkerLocationForBypass")

        runCatching {
            val presensiClass = mutableClassDefBy(presensiClassName)

            for (methodName in unkerMethods) {
                val method = presensiClass.methods.firstOrNull {
                    it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "V"
                } ?: continue

                val instructions = method.implementation?.instructions?.toList() ?: continue

                // Cari invoke-direct LatLng.<init>(DD)V — ambil yang terakhir (satu-satunya di method ini)
                val initIndex = instructions.indexOfLast { instruction ->
                    if (instruction.opcode != Opcode.INVOKE_DIRECT &&
                        instruction.opcode != Opcode.INVOKE_DIRECT_RANGE
                    ) return@indexOfLast false
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@indexOfLast false
                    ref.definingClass == Constants.LATLNG_CLASS_DESCRIPTOR &&
                        ref.name == Constants.LATLNG_INIT_NAME &&
                        ref.parameterTypes.size == 2
                }
                if (initIndex < 0) {
                    println("[Simpatik] LatLng.<init> tidak ditemukan di $methodName")
                    continue
                }

                val instruction = instructions[initIndex]
                if (instruction !is FiveRegisterInstruction) {
                    println("[Simpatik] LatLng.<init> di $methodName bukan FiveRegister, lewati")
                    continue
                }

                // registerC = this (instance LatLng, uninitialized) — JANGAN disentuh
                // registerD/E = argumen double pertama (lat)
                // registerF/G = argumen double kedua (lon)
                val latReg = instruction.registerD
                val lonReg = instruction.registerF

                // Sisipkan SEBELUM invoke-direct → pairing new-instance / <init> tetap utuh
                method.addInstructions(
                    initIndex,
                    """
                    invoke-static {v$latReg, v${latReg + 1}}, ${Constants.EXTENSION_CLASS_DESCRIPTOR}->setBaseLat(D)V
                    invoke-static {v$lonReg, v${lonReg + 1}}, ${Constants.EXTENSION_CLASS_DESCRIPTOR}->setBaseLon(D)V
                    """.trimIndent(),
                )
                latLngHookCount++
                println(
                    "[Simpatik] Hook LatLng di $methodName: " +
                        "setBaseLat(v$latReg), setBaseLon(v$lonReg)",
                )
            }
        }.onFailure {
            println("[Simpatik] Gagal mengakses PresensiActivity: ${it.message}")
        }

        println(
            "[Simpatik Dynamic Location Spoof] " +
                "lat/lon=$patchedLatLon, accuracy=$patchedAccuracy, " +
                "mock=$patchedMock, latLng=$latLngHookCount",
        )

        if (patchedLatLon == 0) {
            println("[Simpatik] Peringatan: tidak ada pemanggilan getLatitude/getLongitude yang di-patch.")
        }
        if (latLngHookCount == 0) {
            println(
                "[Simpatik] Peringatan: LatLng Unker tidak di-hook. " +
                    "Koordinat default dari Patch Options akan dipakai.",
            )
        }
    }
}