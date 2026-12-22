package me.toidicakhia.patches.tdtu.privacy

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.GeneratedPluginRegistrantRegisterWithFingerprint
import me.toidicakhia.patches.tdtu.getAndroidAttr
import me.toidicakhia.patches.tdtu.requireApplicationElement
import me.toidicakhia.patches.tdtu.setAndroidAttr
import me.toidicakhia.patches.util.removePermissions
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val NETWORK_SECURITY_CONFIG_PATH = "res/xml/network_security_config.xml"
private const val DEAD_LOCATION_SERVICE_NAME = "com.lyokone.location.FlutterLocationService"
private const val DEAD_LOCATION_ERROR_STRING =
    "Error registering plugin location, com.lyokone.location.LocationPlugin"
private const val READ_EXTERNAL_STORAGE_PERMISSION = "android.permission.READ_EXTERNAL_STORAGE"

private val DEAD_PERMISSIONS = setOf(
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.READ_PHONE_STATE",
)

/**
 * Verified 0-reference leftover assets in TDTU Student.
 * NOTE: assets/images/Logo-tron.png is referenced by libapp.so and MUST NEVER be added here.
 */
internal val VERIFIED_UNUSED_ASSETS = listOf(
    "assets/flutter_assets/assets/images/cau_hoi_khao_sat.xlsx",
    "assets/flutter_assets/assets/images/tdtstaff.png",
    "assets/flutter_assets/assets/images/bangluong.png",
    "assets/flutter_assets/assets/images/mai_vang_tet-removebg-preview.png",
)

private object PrivacyHardeningSession {
    private val lock = Any()

    @Volatile
    private var _allowUserCerts: Boolean = false

    @Volatile
    private var _removeUnusedAssets: Boolean = true

    @Volatile
    private var _shouldApplyManifest: Boolean = false

    @Volatile
    private var _shouldApplyCleanup: Boolean = false

    fun configure(allowUserCerts: Boolean, removeUnusedAssets: Boolean) = synchronized(lock) {
        _allowUserCerts = allowUserCerts
        _removeUnusedAssets = removeUnusedAssets
        _shouldApplyManifest = true
        _shouldApplyCleanup = true
    }

    fun consumeAllowUserCertsIfManifestEnabled(): Boolean? = synchronized(lock) {
        if (!_shouldApplyManifest) null else _allowUserCerts
    }

    fun shouldRunCleanup(): Boolean = synchronized(lock) {
        _shouldApplyCleanup && _removeUnusedAssets
    }

    fun resetManifest() = synchronized(lock) {
        _allowUserCerts = false
        _shouldApplyManifest = false
    }

    fun resetCleanup() = synchronized(lock) {
        _removeUnusedAssets = true
        _shouldApplyCleanup = false
    }
}

internal fun applyPrivacyManifestHardening(doc: Document) {
    doc.removePermissions(DEAD_PERMISSIONS)

    val services = doc.getElementsByTagName("service")
    for (i in services.length - 1 downTo 0) {
        val service = services.item(i) as? Element ?: continue
        if (service.getAndroidAttr("name") == DEAD_LOCATION_SERVICE_NAME) {
            service.parentNode.removeChild(service)
        }
    }

    val permissions = doc.getElementsByTagName("uses-permission")
    for (i in 0 until permissions.length) {
        val permission = permissions.item(i) as? Element ?: continue
        if (permission.getAndroidAttr("name") == READ_EXTERNAL_STORAGE_PERMISSION) {
            permission.setAndroidAttr("maxSdkVersion", "32")
        }
    }

    val application = doc.requireApplicationElement()
    application.setAndroidAttr("allowBackup", "false")
    application.setAndroidAttr("usesCleartextTraffic", "false")
    application.setAndroidAttr("networkSecurityConfig", "@xml/network_security_config")
}

internal fun buildNetworkSecurityConfigXml(allowUserCerts: Boolean): String {
    val userCertLine = if (allowUserCerts) "\n            <certificates src=\"user\" />" else ""
    return """
        <?xml version="1.0" encoding="utf-8"?>
        <network-security-config>
            <base-config cleartextTrafficPermitted="false">
                <trust-anchors>
                    <certificates src="system" />$userCertLine
                </trust-anchors>
            </base-config>
        </network-security-config>
    """.trimIndent() + "\n"
}

internal fun disableDeadLocationPluginRegistration(method: MutableMethod) {
    val instructions = method.instructions.toList()
    val errorStringIdx = instructions.indexOfFirst { insn ->
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == DEAD_LOCATION_ERROR_STRING
    }
    if (errorStringIdx < 0) {
        throw PatchException(
            "Could not find '$DEAD_LOCATION_ERROR_STRING' in ${method.definingClass}->${method.name}.",
        )
    }

    val searchStart = maxOf(0, errorStringIdx - 12)
    var addCallIdx = -1
    for (idx in (errorStringIdx - 1) downTo searchStart) {
        val insn = instructions[idx]
        val isVirtualOrInterfaceInvoke = insn.opcode == Opcode.INVOKE_VIRTUAL ||
            insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
            insn.opcode == Opcode.INVOKE_INTERFACE ||
            insn.opcode == Opcode.INVOKE_INTERFACE_RANGE
        if (!isVirtualOrInterfaceInvoke) continue

        val regCount = when (insn) {
            is FiveRegisterInstruction -> insn.registerCount
            is RegisterRangeInstruction -> insn.registerCount
            else -> -1
        }
        val methodRef = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (regCount == 2 && methodRef.parameterTypes.size == 1 && methodRef.returnType == "V") {
            addCallIdx = idx
            break
        }
    }

    if (addCallIdx < 0) {
        throw PatchException(
            "Could not find pluginRegistry.add(LocationPlugin) call within 12 instructions before " +
                "'$DEAD_LOCATION_ERROR_STRING' in ${method.definingClass}->${method.name}.",
        )
    }

    method.replaceInstruction(addCallIdx, "nop")
}

internal val tdtuPrivacyManifestResourcePatch = patch {
    compatibleWith(TDTU_COMPATIBILITY)

    execute {
        PrivacyHardeningSession.resetManifest()
    }

    finalize {
        try {
            val allowUserCerts = PrivacyHardeningSession.consumeAllowUserCertsIfManifestEnabled() ?: return@finalize
            document("AndroidManifest.xml").use(::applyPrivacyManifestHardening)
            val configFile = resourceFile(NETWORK_SECURITY_CONFIG_PATH)
            configFile.parentFile?.mkdirs()
            configFile.writeText(buildNetworkSecurityConfigXml(allowUserCerts), Charsets.UTF_8)
        } finally {
            PrivacyHardeningSession.resetManifest()
        }
    }
}

internal val tdtuUnusedAssetsCleanupPatch = patch {
    compatibleWith(TDTU_COMPATIBILITY)

    execute {
        PrivacyHardeningSession.resetCleanup()
    }

    finalize {
        try {
            if (!PrivacyHardeningSession.shouldRunCleanup()) {
                return@finalize
            }
            for (assetPath in VERIFIED_UNUSED_ASSETS) {
                deleteResource(assetPath)
            }
        } finally {
            PrivacyHardeningSession.resetCleanup()
        }
    }
}

@Suppress("unused")
val tdtuPrivacyHardeningPatch = patch(
    name = "Remove dead permissions and harden privacy",
    description = "Strips unused location/phone permissions and FlutterLocationService, disables dead LocationPlugin registration, caps READ_EXTERNAL_STORAGE at SDK 32, disables cloud backup, enforces HTTPS network security config, and cleans up verified unused assets.",
    default = true,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuPrivacyManifestResourcePatch, tdtuUnusedAssetsCleanupPatch)

    val allowUserCerts by booleanOption(
        key = "allowUserCerts",
        default = false,
        title = "Trust user-installed CA certificates (WebViews)",
        description = "Adds user-installed CA certificates to network_security_config.xml trust anchors while keeping cleartext HTTP disabled.",
    )

    val removeUnusedAssets by booleanOption(
        key = "removeUnusedAssets",
        default = true,
        title = "Remove unreferenced leftover assets",
        description = "Deletes verified unreferenced leftover assets from the APK while preserving all runtime-referenced assets.",
    )

    execute {
        disableDeadLocationPluginRegistration(GeneratedPluginRegistrantRegisterWithFingerprint.matchSingle().method)
        PrivacyHardeningSession.configure(
            allowUserCerts = allowUserCerts == true,
            removeUnusedAssets = removeUnusedAssets == true,
        )
    }
}
