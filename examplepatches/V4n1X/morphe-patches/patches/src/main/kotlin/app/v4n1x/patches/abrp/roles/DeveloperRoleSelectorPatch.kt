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
 * It is replaced with a getter that reads `globalThis.role` and falls back to
 * "devel" when the override is empty. The role can be set from the new
 * "Developer" / "Role" row added to ABRP's Developer options. Because the
 * existing role result functions receive the override string as `roles`, their
 * `.includes("tester")` etc. checks keep working, and comma-separated values
 * enable several roles at once.
 */
private val ROLE_GETTER = (
    "89010144010100d745020101a8889400160002009301b1090045010202708a7601"
    ).hexToByteArray()

// return globalThis.role || "devel"
private val ROLE_GETTER_OVERRIDE = (
    "3d0045000000568bb109009100511101007600" + "0000000000000000000000000000"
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

internal const val ROLE_CONTROL_FUNCTION_ID = 22107
internal const val ROLE_CALLBACK_FUNCTION_ID = 23407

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
// still the controls namespace):
//   NewObjectWithBufferLong r6, template shape 2801 @ 853214
//   r6.id = 'role'; r6.category = 'frontend'; r6.title = 'Developer';
//   r6.description = 'Role'; r6.Control = controls.role;
//   options[44] = r6
private val OPTION_INSERT = (
    "0206f10a0000de040d00" +
        "9107568b000052060700" +
        "9107ac36010052060701" +
        "91071e1b000052060702" +
        "91074429000052060703" +
        "45080400568b52060804" +
        "5a01062c"
    ).hexToByteArray()

/**
 * RoleControl component, called by DeveloperOptionRow with its props:
 *   dispatch = useAppDispatch();
 *   disabled = useAppSelector(selector env85);
 *   globalThis.isDeveloperDisabled = disabled; // preserve old setting on refresh
 *   value = globalThis.role ?? null;
 *   onChange = (value) => { globalThis.role = value; dispatch(setIsDeveloperDisabled(disabled)); };
 *   return jsx(DevInput, { initialValue: value, callbackFn: onChange, placeholder: "Role" });
 */
private val ROLE_CONTROL_BYTECODE = (
    "93013404004003013b06041744070600f16c0807013703000844070600f23b0604556e07070106" +
        "3d084b080700b8f33d0745070700568bb1050794078405036f5b3b08042544090800a33b040423" +
        "440804006e0204ea1f0000729e06005204070052040501910244290000520402026f0409010804" +
        "7604"
    ).hexToByteArray()

/**
 * onChange(value):
 *   globalThis.role = value;
 *   dispatch(actions.setIsDeveloperDisabled(globalThis.isDeveloperDisabled));
 */
private val ROLE_CALLBACK_BYTECODE = (
    "8904013d054b050400568b3d0545050500b8f33401003b0201003401013b010114450301006dc6" +
        "93006e030300056e0302000393007600"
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
    replaceExactlyOne(ROLE_GETTER, ROLE_GETTER_OVERRIDE, "role list getter")
    replaceExactlyOne(
        SETTINGS_DEVELOPER_GROUP_BRANCH,
        SETTINGS_DEVELOPER_GROUP_BRANCH_PATCHED,
        "Settings developer options condition",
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

    val appended = patchedModule + patchedOptions + ROLE_CONTROL_BYTECODE + ROLE_CALLBACK_BYTECODE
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
 * "Role" row to the Developer options screen. Entering a role name there
 * (`devel`, `tester`, `a5`, `auto`, `referral`, `premium`; comma-separated for
 * several) makes the bundle's role selectors use that override instead of the
 * signed-in user's server roles. Clearing the field falls back to `devel`.
 *
 * Existing developer fields such as Routing engine, Place search provider or
 * realtimeTrafficSource are left untouched. The override is stored in
 * `globalThis.role`, so it lasts for the current app process and resets on a
 * cold start.
 */
@Suppress("unused")
val developerRoleSelectorPatch = resourcePatch(
    name = "Developer role selector",
    description = "Keeps the Developer options entry visible in Settings and adds a new Developer/Role " +
        "text row to the Developer options screen (devel, tester, a5, auto, referral, premium; " +
        "comma-separated for multiple; empty = devel). Allows testing role-gated ABRP UI without " +
        "overwriting any existing developer setting.",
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
