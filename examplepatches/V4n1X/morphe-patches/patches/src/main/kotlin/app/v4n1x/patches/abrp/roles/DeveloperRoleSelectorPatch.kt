package app.v4n1x.patches.abrp.roles

import app.morphe.patcher.patch.resourcePatch
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3_VERSION_CODE
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP_EXPERIMENTAL
import app.v4n1x.patches.abrp.shared.HERMES_BUNDLE_PATH
import app.v4n1x.patches.abrp.shared.hexToByteArray
import app.v4n1x.patches.abrp.shared.replaceExactlyOne
import app.v4n1x.patches.abrp.shared.sha1
import app.v4n1x.patches.abrp.shared.verifyHermesHeader
import app.v4n1x.patches.abrp.updates.disableExpoOtaPatch

/**
 * Bytecode of the shared role-list input getter used by isPremiumUserSelector,
 * showAbrp5FeatureSelector, isTesterUserSelector, hasDeveloperRoleSelector,
 * isAutoTesterUserSelector and isReferralUserSelector in ABRP 8.0.3:
 *
 *   return state.session.user?.roles
 *
 * It is replaced with a getter that first reads `globalThis.role` and otherwise
 * preserves the signed-in user's roles. The role can be selected from the new
 * "Developer" / "Role" dropdown added to ABRP's Developer options. The existing
 * role result functions receive the selected single role string as `roles`, so
 * their `.includes("tester")` etc. checks keep working. An empty value (the
 * "Default" dropdown option) falls back to the signed-in account roles.
 */
private const val ROLE_GETTER_HEX =
    "89010144010100d745020101a8889400160002009301b1090045010202708a7601"

private val ROLE_GETTER = ROLE_GETTER_HEX.hexToByteArray()

// Function headers that share the original role getter body. All of them must
// point at the relocated getter below.
private val ROLE_GETTER_FUNCTION_IDS = intArrayOf(
    17192,
    17195,
    17197,
    17199,
    17203,
    17205,
    17223,
)

// if (globalThis.role) return globalThis.role; followed by the original body.
// Uses property cache index 3 (the original body uses 0..2).
private val ROLE_GETTER_BYTECODE = (
    "3d00" + // GetGlobalObject r0
        "45000003568b" + // GetById r0, r0, cache3, 'role'
        "b30500" + // JmpFalse +5, r0  (to original body)
        "7600" + // Ret r0
        ROLE_GETTER_HEX
    ).hexToByteArray()

/**
 * In SettingsScreen the "Developer options" group is guarded by
 * `if (hasDeveloperRoleSelector)`. The JmpFalseLong is replaced by redundant
 * LoadConstNull r24 instructions (same result register already loaded just
 * before the branch), so the Developer entry stays reachable even while another
 * role is selected and the devel role is temporarily off.
 */
private val SETTINGS_DEVELOPER_GROUP_BRANCH = (
    "9418b4b300000010441b152aa4451a20"
    ).hexToByteArray()

private val SETTINGS_DEVELOPER_GROUP_BRANCH_PATCHED = (
    "9418941894189418441b152aa4451a20"
    ).hexToByteArray()

/**
 * In getAbrpPlanRequest the request gets a `developerSettings` object when
 * isDeveloperUserSelector is true. ABRP's backend rejects that route-plan
 * payload for accounts without the server-side developer role, which makes
 * route planning fail with "notfound" after a local `devel` role override.
 * Replace the branch with `LoadConstFalse r11; Jmp +17` followed by unreachable
 * padding, so r11 keeps its no-developer-settings value and the branch is skipped.
 */
private val PLAN_DEVELOPER_SETTINGS_BRANCH = (
    "100b07b3100b01070e14848052070e00100b07"
    ).hexToByteArray()

private val PLAN_DEVELOPER_SETTINGS_BRANCH_PATCHED = (
    "960baf11" + "00".repeat(15)
    ).hexToByteArray()

internal const val ROLE_CONTROL_FUNCTION_ID = 22107
internal const val ROLE_CALLBACK_FUNCTION_ID = 23407
private const val ROLE_CONTROL_READ_CACHES = 6
// The borrowed headers belong to smaller functions; these components use
// registers up to r16 (control) and r8 (callback), including the 9-slot call area.
private const val ROLE_CONTROL_FRAME_SIZE = 27
private const val ROLE_CALLBACK_FRAME_SIZE = 18

private const val CYCLIC_MODULE_FUNCTIONS = 6334
private const val CYCLIC_OPTIONS_MODULE_FUNCTIONS = 6355
private const val ROUTING_ENGINE_CONTROL_FUNCTION = 41719
private const val ROUTING_ENGINE_CALLBACK_FUNCTION = 60816

// Module #6334 export insert:
//   LoadParam r4, 6                      ; exports object
//   CreateClosure r2, r3, 22107          ; closure over module env
//   PutByIdStrict r4, r2, 'role'         ; exports.role = control
private val MODULE_EXPORT_INSERT = (
    "8904068402035b564b040200568b"
    ).hexToByteArray()

// Module #6355 option insert (before the last existing option, while Reg4 is
// still the controls namespace). Uses the dropdown option template shape 2805 @
// 853059 so `hasDropdown` stays true, and overwrites the five other slots:
//   r6.id = 'role'; r6.category = 'frontend'; r6.title = 'Developer';
//   r6.description = 'Role'; r6.Control = controls.role;
//   options[44] = r6
private val OPTION_INSERT = (
    "0206f50a000043040d00" +
        "9107568b000052060700" +
        "9107ac36010052060701" +
        "91071e1b000052060702" +
        "91074429000052060703" +
        "45080400568b52060805" +
        "5a01062c"
    ).hexToByteArray()

/**
 * RoleControl component, called by DeveloperOptionRow with its props:
 *   dispatch = useAppDispatch();
 *   disabled = useAppSelector(selector env85);
 *   globalThis.isDeveloperDisabled = disabled; // preserve old setting on refresh
 *   [open, setOpen] = useState(false);
 *   [value, setValue] = useState(globalThis.role || "");
 *   onChange = (next) => {
 *     const value = typeof next === "function" ? next(value) : next;
 *     globalThis.role = value;
 *     setValue(value);
 *     dispatch(setIsDeveloperDisabled(globalThis.isDeveloperDisabled));
 *   };
 *   items = [Default, premium, admin, a5, tester, devel, auto, referral];
 *   return jsx(DropDown, { open, setOpen, items, dropDownDirection: "BOTTOM", value, setValue: onChange });
 */
private val ROLE_CONTROL_BYTECODE = (
        "93013404004003033b06041744070600f16c0807013703000844070601f23b0604556e070701063d084b080700b8f33d0745070702568b" +
        "b109079107f27f00003b08040344080803f796006e0a080100100e0aab0d0e100a0eac0f0d0a100a0d17020a01930ab10602100a0f930f" +
        "b11c02ac0e0d0e10100d17051001930f100205b10905100f0e100205b10602ad0d0010060a100c0f6e0a080107100e0aab0d0e100a0eac" +
        "0f0d0a100a0d17020a01930ab10602100a0f930fb11c02ac0e0d0e10100d17051001930f100205b10905100f0e100205b10602ad0d0010" +
        "0b0a100d0f3703010d3703020b8405036f5b3b08042544090804a33b0f040b440f0f056e090e08000202e0090000f9590600910a428400" +
        "0052020a00910af27f000052020a015a0e02000202e0090000f9590600910a898b000052020a00910a898b000052020a015a0e02010202" +
        "e0090000f9590600910afc94000052020a00910afc94000052020a015a0e02020202e0090000f9590600910aa708010052020a00910aa7" +
        "08010052020a015a0e02030202e0090000f9590600910ae435010052020a00910ae435010052020a015a0e02040202e0090000f9590600" +
        "910a5111010052020a00910a5111010052020a015a0e02050202e0090000f9590600910a5f89000052020a00910a5f89000052020a015a" +
        "0e02060202e0090000f9590600910afa11010052020a00910afa11010052020a015a0e02070204f31f00007be701005204060052040c01" +
        "52040e02910ad0a8000052040a0352040b04520405056f0409010f047604"
    ).hexToByteArray()

/**
 * onChange(next):
 *   value = typeof next === "function" ? next(currentValue) : next;
 *   globalThis.role = value;
 *   setValue(value);
 *   dispatch(actions.setIsDeveloperDisabled(globalThis.isDeveloperDisabled));
 */
private val ROLE_CALLBACK_BYTECODE = (
        "8904013401003b0601013b0501029300100104b70d000000017f016e010400053d084b080100568b6e070600013d0545050500b8f33401" +
        "003b0201003401013b010114450301016dc66e030300056e0302000393007600"
    ).hexToByteArray()

private fun ByteArray.u32(offset: Int): Int =
    (this[offset].toInt() and 0xff) or
        ((this[offset + 1].toInt() and 0xff) shl 8) or
        ((this[offset + 2].toInt() and 0xff) shl 16) or
        ((this[offset + 3].toInt() and 0xff) shl 24)

private fun ByteArray.putU32(offset: Int, value: Int) {
    this[offset] = value.toByte()
    this[offset + 1] = (value ushr 8).toByte()
    this[offset + 2] = (value ushr 16).toByte()
    this[offset + 3] = (value ushr 24).toByte()
}

private fun ByteArray.largeHeaderOffset(functionId: Int): Int {
    val small = 0x80 + functionId * 12
    check(this[small + 11].toInt() and 0x20 != 0) {
        "Expected an overflowed function header for function #$functionId"
    }
    return (u32(small) and 0xffffff) or (((u32(small + 4) ushr 14) and 0xff) shl 24)
}

private fun ByteArray.functionBody(functionId: Int): ByteArray {
    val header = largeHeaderOffset(functionId)
    val offset = u32(header)
    val size = u32(header + 12)
    check(offset >= 0 && size >= 0 && offset + size <= this.size) {
        "Invalid function body range for function #$functionId"
    }
    return copyOfRange(offset, offset + size)
}

private fun ByteArray.updateFunctionHeader(
    functionId: Int,
    newOffset: Int,
    newSize: Int,
    donorFunctionId: Int? = null,
) {
    val header = largeHeaderOffset(functionId)
    if (donorFunctionId != null) {
        val donor = largeHeaderOffset(donorFunctionId)
        copyInto(this, header, donor, donor + 36)
    }
    putU32(header, newOffset)
    putU32(header + 12, newSize)
}

private fun ByteArray.patchDeveloperRoleSelector(): ByteArray {
    verifyHermesHeader()
    ROLE_GETTER_FUNCTION_IDS.forEach { functionId ->
        check(functionBody(functionId).contentEquals(ROLE_GETTER)) {
            "Unexpected role list getter bytecode for function #$functionId in ABRP 8.0.3"
        }
    }
    replaceExactlyOne(
        SETTINGS_DEVELOPER_GROUP_BRANCH,
        SETTINGS_DEVELOPER_GROUP_BRANCH_PATCHED,
        "Settings developer options condition",
    )
    replaceExactlyOne(
        PLAN_DEVELOPER_SETTINGS_BRANCH,
        PLAN_DEVELOPER_SETTINGS_BRANCH_PATCHED,
        "route plan developer settings branch",
    )

    val moduleBytes = functionBody(CYCLIC_MODULE_FUNCTIONS)
    check(moduleBytes.size == 0xdc1 && moduleBytes[moduleBytes.size - 2] == 0x76.toByte()) {
        "Unexpected controls module bytecode in ABRP 8.0.3"
    }
    val patchedModule = moduleBytes.copyOf(moduleBytes.size - 2) +
        MODULE_EXPORT_INSERT +
        moduleBytes.copyOfRange(moduleBytes.size - 2, moduleBytes.size)

    val optionsBytes = functionBody(CYCLIC_OPTIONS_MODULE_FUNCTIONS)
    check(optionsBytes.size == 0x523) { "Unexpected developer options module bytecode in ABRP 8.0.3" }
    check(
        optionsBytes[0x10d] == 0x09.toByte() &&
            optionsBytes[0x10e] == 0x01.toByte() &&
            optionsBytes[0x10f] == 0x2c.toByte() &&
            optionsBytes[0x110] == 0x00.toByte()
    ) { "Unexpected developer options array instruction in ABRP 8.0.3" }
    val patchedOptionsBuilder = optionsBytes.copyOf()
    patchedOptionsBuilder[0x10f] = 0x2d // NewArray length 44 -> 45
    val patchedOptions = patchedOptionsBuilder.copyOfRange(0, 0x505) +
        OPTION_INSERT +
        patchedOptionsBuilder.copyOfRange(0x505, patchedOptionsBuilder.size)

    val appended = patchedModule + patchedOptions + ROLE_CONTROL_BYTECODE + ROLE_CALLBACK_BYTECODE +
        ROLE_GETTER_BYTECODE
    val debugInfoOffset = u32(108)
    val fileLength = u32(32)
    check(fileLength == size && debugInfoOffset in 0 until size) {
        "Unexpected Hermes layout in $HERMES_BUNDLE_PATH"
    }

    val output = ByteArray(size + appended.size)
    copyInto(output, 0, 0, debugInfoOffset)
    appended.copyInto(output, debugInfoOffset)
    copyInto(output, debugInfoOffset + appended.size, debugInfoOffset, size)
    output.putU32(32, fileLength + appended.size)
    output.putU32(108, debugInfoOffset + appended.size)

    val moduleOffset = debugInfoOffset
    val optionsOffset = moduleOffset + patchedModule.size
    val controlOffset = optionsOffset + patchedOptions.size
    val callbackOffset = controlOffset + ROLE_CONTROL_BYTECODE.size
    val getterOffset = callbackOffset + ROLE_CALLBACK_BYTECODE.size
    output.updateFunctionHeader(CYCLIC_MODULE_FUNCTIONS, moduleOffset, patchedModule.size)
    output.updateFunctionHeader(CYCLIC_OPTIONS_MODULE_FUNCTIONS, optionsOffset, patchedOptions.size)
    output.updateFunctionHeader(
        ROLE_CONTROL_FUNCTION_ID,
        controlOffset,
        ROLE_CONTROL_BYTECODE.size,
        ROUTING_ENGINE_CONTROL_FUNCTION,
    )
    output.updateFunctionHeader(
        ROLE_CALLBACK_FUNCTION_ID,
        callbackOffset,
        ROLE_CALLBACK_BYTECODE.size,
        ROUTING_ENGINE_CALLBACK_FUNCTION,
    )
    val controlHeader = output.largeHeaderOffset(ROLE_CONTROL_FUNCTION_ID)
    output.putU32(controlHeader + 28, ROLE_CONTROL_FRAME_SIZE)
    output[controlHeader + 32] = ROLE_CONTROL_READ_CACHES.toByte()
    output[controlHeader + 33] = 1 // globalThis.isDeveloperDisabled write cache
    val callbackHeader = output.largeHeaderOffset(ROLE_CALLBACK_FUNCTION_ID)
    output.putU32(callbackHeader + 28, ROLE_CALLBACK_FRAME_SIZE)
    output[callbackHeader + 32] = 2 // globalThis.isDeveloperDisabled + action lookup
    output[callbackHeader + 33] = 1 // globalThis.role write cache
    ROLE_GETTER_FUNCTION_IDS.forEach { functionId ->
        output.updateFunctionHeader(functionId, getterOffset, ROLE_GETTER_BYTECODE.size)
        val getterHeader = output.largeHeaderOffset(functionId)
        check(output[getterHeader + 32] == 3.toByte()) {
            "Unexpected role getter property cache count for function #$functionId"
        }
        output[getterHeader + 32] = 4 // highestReadCacheIndex: original 0..2 plus role at 3
    }

    output.sha1(0, output.size - 20).copyInto(output, output.size - 20)
    return output
}

internal fun patchDeveloperRoleSelectorBundle(input: ByteArray, version: String): ByteArray {
    check(version == ABRP_8_0_3) { "Unsupported ABRP version: $version" }
    return input.copyOf().patchDeveloperRoleSelector()
}

/**
 * Optional developer/testing patch. It keeps ABRP's Settings > Developer options
 * entry visible without requiring an account role and adds a new "Developer" /
 * "Role" dropdown to the Developer options screen with these options:
 *
 * - Default: keeps the signed-in account's server roles (no local override).
 * - premium: role checked by isPremiumUserSelector (Premium features).
 * - admin: role also accepted by isPremiumUserSelector.
 * - a5: role checked by showAbrp5FeatureSelector.
 * - tester: role checked by isTesterUserSelector.
 * - devel: role checked by hasDeveloperRoleSelector / isDeveloperUserSelector.
 * - auto: role checked by isAutoTesterUserSelector.
 * - referral: role checked by isReferralUserSelector.
 *
 * Existing developer fields such as Routing engine, Place search provider or
 * realtimeTrafficSource are left untouched. The `devel` override still exposes
 * developer-only app UI, but while this patch is enabled the developerSettings
 * object is omitted from route plan requests for every account (including real
 * server-side developers), because ABRP's backend rejects it for accounts
 * without the server-side developer role. The override is stored in
 * `globalThis.role`, so it lasts for the current app process and resets on a
 * cold start.
 */
@Suppress("unused")
val developerRoleSelectorPatch = resourcePatch(
    name = "Developer role selector",
    description = "Keeps the Developer options entry visible in Settings and adds a Developer/Role " +
        "dropdown to the Developer options screen. Options: Default = signed-in account roles; " +
        "premium = Premium role; admin = Premium role (admin); a5 = ABRP 5 feature selector; " +
        "tester = tester role; devel = developer role UI; auto = auto-tester role; referral = referral role. " +
        "The override applies to the current app process and resets on cold start without overwriting " +
        "any existing developer setting. While the patch is enabled, route plan requests omit " +
        "developerSettings for all accounts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ABRP_EXPERIMENTAL)
    dependsOn(disableExpoOtaPatch)

    execute {
        check(packageMetadata.packageName == "com.iternio.abrpapp" &&
            packageMetadata.versionName == ABRP_8_0_3 &&
            packageMetadata.versionCode == ABRP_8_0_3_VERSION_CODE) {
            "This patch requires the original ABRP $ABRP_8_0_3 APKM (com.iternio.abrpapp, version code $ABRP_8_0_3_VERSION_CODE)."
        }
        val bundle = get(HERMES_BUNDLE_PATH)
        check(bundle.isFile) { "ABRP Hermes bundle not found: $HERMES_BUNDLE_PATH" }
        bundle.writeBytes(patchDeveloperRoleSelectorBundle(bundle.readBytes(), packageMetadata.versionName))
    }
}
