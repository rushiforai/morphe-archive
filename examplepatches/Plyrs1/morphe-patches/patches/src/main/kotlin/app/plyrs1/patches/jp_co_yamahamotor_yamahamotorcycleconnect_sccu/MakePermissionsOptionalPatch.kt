package app.plyrs1.patches.jp_co_yamahamotor_yamahamotorcycleconnect_sccu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.plyrs1.patches.shared.Constants.COMPATIBILITY_YCONNECT
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val HELPER_CLASS = "Lapp/plyrs1/extension/YConnectPermissionHelper;"

private fun MutableMethod.regName(rawReg: Int): String {
    val totalRegs = implementation!!.registerCount
    val paramRegs = parameterTypes.sumOf {
        if (it.startsWith("J") || it.startsWith("D")) 2 else 1
    } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val localCount = totalRegs - paramRegs
    return if (rawReg < localCount) "v$rawReg" else "p${rawReg - localCount}"
}

private fun MutableMethod.replaceLastMatchConst(matchIndex: Int, literal: Int) {
    val instr = getInstruction<OneRegisterInstruction>(matchIndex)
    replaceInstruction(matchIndex, BuilderInstruction11n(Opcode.CONST_4, instr.registerA, literal))
}

@Suppress("unused")
val makePermissionsOptionalPatch = patch(
    name = "Optional Permissions",
    description = "Makes all blocking runtime permission checks optional so Y-Connect features remain usable when permissions are denied.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YCONNECT)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Central RunWithPermissionsRequest / RunWhenPermissionsGranted pipeline:
        //    Treat every Validator.isRequired(String) check as false so denied permissions
        //    never trigger blocking rationale/"Go to Settings" dialogs or abort callbacks.
        listOf(
            AbstractActivityRunWithPermissionsRequestFingerprint,
            AbstractActivityGetPermissionListFingerprint,
            SccuApplicationRunWhenPermissionsGrantedFingerprint
        ).forEach { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 0)
        }

        // 2. Device identification scan & attention screens:
        //    Do not block BLE vehicle discovery/pairing when KEY_PERMISSION_STATE is false.
        DeviceIdentificationScanPermissionStateFingerprint.matchAllOrNull()?.forEach { match ->
            val moveResultIdx = match.instructionMatches.last().index
            match.method.replaceLastMatchConst(moveResultIdx, 1)
        }
        DeviceIdentificationAttentionScreenSettingFingerprint.let { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 1)
        }

        // 3. BluetoothGattClientActionCreator.permissionsCheck(Context):
        //    Do not block BLE connection when background/fine location permissions are denied.
        BluetoothGattClientActionCreatorPermissionsCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // 4. LcChoicePairingStore.onSuccessLogin():
        //    Prevent infinite RunWithPermissionsRequest recursion when BLUETOOTH_SCAN is denied.
        LcChoicePairingStoreOnSuccessLoginFingerprint.let { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 0)
        }

        // 5. Parking / malfunction / auto-tag maps & GPS permission gates:
        //    Allow opening map views and parking status without blocking dialogs.
        GpsRepositoryHasPermissionFingerprint.let { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 0)
        }
        ParkingLocationStoreHasPermissionFingerprint.let { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 0)
        }
        ParkingLocationStoreFinePermissionFingerprint.let { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 1)
        }
        SccuParkingLocationCheckAlertFingerprint.let { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 1)
        }
        listOf(
            SccuParkingLocationOnMapReadyFingerprint,
            SccuMalfunctionLocationOnMapReadyFingerprint,
            SccuAutoTagSettingOnMapReadyFingerprint
        ).forEach { fp ->
            val moveResultIdx = fp.instructionMatches.last().index
            fp.method.replaceLastMatchConst(moveResultIdx, 0)
        }

        // 6. SccuLastParkingPositionFragment.onMapReady(GoogleMap):
        //    Unblock early return AND guard GoogleMap setMyLocationEnabled(true) (k.K(Z))
        //    so denying location permission shows the parked bike marker without SecurityException.
        SccuLastParkingPositionOnMapReadyFingerprint.let { fp ->
            val method = fp.method
            val moveResultIdx = fp.instructionMatches.last().index
            val kCallIdx = method.instructions.indexOfFirst { instr ->
                instr.opcode == Opcode.INVOKE_INTERFACE &&
                    (instr as? ReferenceInstruction)?.reference?.let { ref ->
                        ref is MethodReference &&
                            ref.name == "K" &&
                            ref.parameterTypes == listOf("Z") &&
                            ref.returnType == "V"
                    } == true
            }
            if (kCallIdx < 0) {
                error("Could not find setMyLocationEnabled (K(Z)) call in SccuLastParkingPositionFragment.onMapReady")
            }

            // Modify from last to first so earlier indices stay valid.
            val kCallInstr = method.getInstruction<FiveRegisterInstruction>(kCallIdx)
            val boolReg = method.regName(kCallInstr.registerD)
            val scratchReg = if (kCallInstr.registerD == 0) "v1" else "v0"
            method.addInstructions(
                kCallIdx,
                """
                    invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getContext()Landroid/content/Context;
                    move-result-object $scratchReg
                    invoke-static {$scratchReg}, ${CHECK_SELF_PERMISSION_DESC}->checkLocationPermission(Landroid/content/Context;)Z
                    move-result $scratchReg
                    xor-int/lit8 $boolReg, $scratchReg, 0x1
                """
            )
            method.replaceLastMatchConst(moveResultIdx, 0)
        }

        // 7. Runtime SecurityException guards for BLE scan & bonded-device queries:
        //    If Bluetooth permissions are actually denied at the OS level, avoid crashes.
        val safeScanRef = ImmutableMethodReference(
            HELPER_CLASS,
            "safeStartScan",
            listOf("Landroid/bluetooth/le/BluetoothLeScanner;", "Landroid/bluetooth/le/ScanCallback;"),
            "V"
        )
        DeviceIdentificationScanStartBleScanFingerprint.let { fp ->
            val idx = fp.instructionMatches.first().index
            val instr = fp.method.getInstruction<FiveRegisterInstruction>(idx)
            fp.method.replaceInstruction(
                idx,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    2,
                    instr.registerC,
                    instr.registerD,
                    0,
                    0,
                    0,
                    safeScanRef
                )
            )
        }

        val safeFilteredScanRef = ImmutableMethodReference(
            HELPER_CLASS,
            "safeStartScan",
            listOf(
                "Landroid/bluetooth/le/BluetoothLeScanner;",
                "Ljava/util/List;",
                "Landroid/bluetooth/le/ScanSettings;",
                "Landroid/bluetooth/le/ScanCallback;"
            ),
            "V"
        )
        BluetoothGattClientRepoStartScanFingerprint.let { fp ->
            val idx = fp.instructionMatches.first().index
            val instr = fp.method.getInstruction<FiveRegisterInstruction>(idx)
            fp.method.replaceInstruction(
                idx,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    4,
                    instr.registerC,
                    instr.registerD,
                    instr.registerE,
                    instr.registerF,
                    0,
                    safeFilteredScanRef
                )
            )
        }

        val safeBondedDevicesRef = ImmutableMethodReference(
            HELPER_CLASS,
            "safeGetBondedDevices",
            listOf("Landroid/bluetooth/BluetoothAdapter;"),
            "Ljava/util/Set;"
        )
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Ljp/co/yamaha_motor/sccu/")) return@classDefForEach
            var mutableClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass? = null
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                val matchingIndices = instructions.mapIndexedNotNull { index, instr ->
                    if (instr.opcode == Opcode.INVOKE_VIRTUAL &&
                        instr is FiveRegisterInstruction &&
                        instr is ReferenceInstruction
                    ) {
                        val ref = instr.reference as? MethodReference
                        if (ref != null &&
                            ref.definingClass == "Landroid/bluetooth/BluetoothAdapter;" &&
                            ref.name == "getBondedDevices" &&
                            ref.parameterTypes.isEmpty()
                        ) {
                            index
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                }
                if (matchingIndices.isNotEmpty()) {
                    val mc = mutableClass ?: mutableClassDefBy(classDef).also { mutableClass = it }
                    val mutableMethod = mc.methods.first {
                        it.name == method.name &&
                            it.parameterTypes == method.parameterTypes &&
                            it.returnType == method.returnType
                    }
                    matchingIndices.asReversed().forEach { idx ->
                        val instr = mutableMethod.getInstruction<FiveRegisterInstruction>(idx)
                        mutableMethod.replaceInstruction(
                            idx,
                            BuilderInstruction35c(
                                Opcode.INVOKE_STATIC,
                                1,
                                instr.registerC,
                                0,
                                0,
                                0,
                                0,
                                safeBondedDevicesRef
                            )
                        )
                    }
                }
            }
        }
    }
}
