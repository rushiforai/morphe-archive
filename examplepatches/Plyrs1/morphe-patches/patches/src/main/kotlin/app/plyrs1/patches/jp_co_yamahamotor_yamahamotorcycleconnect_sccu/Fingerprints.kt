package app.plyrs1.patches.jp_co_yamahamotor_yamahamotorcycleconnect_sccu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val VALIDATOR_DESC =
    "Ljp/co/yamaha_motor/sccu/core/action/GenericAction\$RunWithPermissionsRequest\$Validator;"
internal const val CHECK_SELF_PERMISSION_DESC =
    "Ljp/co/yamaha_motor/sccu/core/view/ui/utils/CheckSelfPermission;"
internal const val SHARED_PREFS_DESC = "Landroid/content/SharedPreferences;"
internal const val BLE_SCANNER_DESC = "Landroid/bluetooth/le/BluetoothLeScanner;"

object SccuApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/SccuApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList()
)

object SccuApplicationRunWhenPermissionsGrantedFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/SccuApplication;",
    name = "runWhenPermissionsGranted",
    returnType = "V",
    parameters = listOf("Ljp/co/yamaha_motor/sccu/core/action/Action;"),
    filters = listOf(
        methodCall(definingClass = VALIDATOR_DESC, name = "isRequired"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object AbstractActivityRunWithPermissionsRequestFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/business_common/feature_common/view/ui/AbstractActivity;",
    name = "runWithPermissionsRequest",
    returnType = "V",
    parameters = listOf("Ljp/co/yamaha_motor/sccu/core/action/Action;"),
    filters = listOf(
        methodCall(definingClass = VALIDATOR_DESC, name = "isRequired"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object AbstractActivityGetPermissionListFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/business_common/feature_common/view/ui/AbstractActivity;",
    name = "getPermissionList",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = VALIDATOR_DESC, name = "isRequired"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object DeviceIdentificationScanPermissionStateFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/app_launch/device_identification/view/ui/DeviceIdentificationScanFragment;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("permission_state"),
        methodCall(definingClass = SHARED_PREFS_DESC, name = "getBoolean"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object DeviceIdentificationScanStartBleScanFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/app_launch/device_identification/view/ui/DeviceIdentificationScanFragment;",
    name = "startBleScan",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = BLE_SCANNER_DESC, name = "startScan")
    )
)

object BluetoothGattClientRepoStartScanFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/business_common/sccu1_ble/repository/BluetoothGattClientRepository;",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = BLE_SCANNER_DESC, name = "startScan")
    )
)

object DeviceIdentificationAttentionScreenSettingFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/app_launch/device_identification/view/ui/DeviceIdentificationAttentionFragment;",
    name = "screenSetting",
    returnType = "V",
    filters = listOf(
        string("permission_state"),
        methodCall(definingClass = SHARED_PREFS_DESC, name = "getBoolean"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object BluetoothGattClientActionCreatorPermissionsCheckFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/business_common/sccu1_ble/action_creator/BluetoothGattClientActionCreator;",
    name = "permissionsCheck",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

object LcChoicePairingStoreOnSuccessLoginFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/lc_pairing/store/LcChoicePairingStore;",
    name = "onSuccessLogin",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("android.permission.BLUETOOTH_SCAN"),
        methodCall(definingClass = "Landroid/content/Context;", name = "checkSelfPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object GpsRepositoryHasPermissionFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/business_common/gps/repository/GpsRepository;",
    name = "hasPermission",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object ParkingLocationStoreHasPermissionFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/ev_parking_location/store/ParkingLocationStore;",
    name = "hasPermission",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object ParkingLocationStoreFinePermissionFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/ev_parking_location/store/ParkingLocationStore;",
    name = "hasPermission",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkFineLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object SccuParkingLocationCheckAlertFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/ev_parking_location/view/ui/SccuParkingLocationFragment;",
    name = "checkAlert",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkFineLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object SccuParkingLocationOnMapReadyFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/ev_parking_location/view/ui/SccuParkingLocationFragment;",
    name = "onMapReady",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object SccuMalfunctionLocationOnMapReadyFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/failure_notification/view/ui/SccuMalfunctionLocationFragment;",
    name = "onMapReady",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object SccuAutoTagSettingOnMapReadyFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/ev_riding_log/view/ui/SccuAutoTagSettingFromFragment;",
    name = "onMapReady",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)

object SccuLastParkingPositionOnMapReadyFingerprint : Fingerprint(
    definingClass = "Ljp/co/yamaha_motor/sccu/feature/parking_location/view/ui/SccuLastParkingPositionFragment;",
    name = "onMapReady",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = CHECK_SELF_PERMISSION_DESC, name = "checkLocationPermission"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately())
    )
)
