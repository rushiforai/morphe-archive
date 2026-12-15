package app.zdrgon.patches.bookmyshow.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.bookmyshow.shared.Constants.COMPATIBILITY_BOOK_MY_SHOW
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_ACCOUNT_TYPE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_ACCOUNT_TYPE_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_BRIDGE_FORCED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_BRIDGE_SHAPE_MISMATCH
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_C2DM_RECEIVE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_C2DM_RECEIVE_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_C2DM_SEND
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_C2DM_SEND_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_CHIMERA
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_CHIMERA_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_GMS_PACKAGE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_GMS_PACKAGE_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_MANIFEST_COUNT_MISMATCH
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_MANIFEST_DESCRIPTION
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_MANIFEST_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_PACKAGE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_PACKAGE_NAME_GMS
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_PACKAGE_NAME_VENDOR
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_PATCH_DESCRIPTION
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_PATCH_NAME
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_PHENOTYPE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_PHENOTYPE_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_READ_GSERVICES
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_READ_GSERVICES_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_REWRITTEN
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_SPOOFED_PACKAGE_NAME
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_SPOOFED_PACKAGE_SIGNATURE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_STOCK_CERT_SHA1
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_STOCK_PACKAGE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_STRING_COUNT_MISMATCH
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_URI_GSERVICES
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_URI_GSERVICES_ROUTED
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_URI_PHENOTYPE
import app.zdrgon.patches.bookmyshow.shared.Strings.MICROG_URI_PHENOTYPE_ROUTED
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.util.logging.Logger

private val STRING_ROUTES = mapOf(
    MICROG_GMS_PACKAGE to MICROG_GMS_PACKAGE_ROUTED,
    MICROG_ACCOUNT_TYPE to MICROG_ACCOUNT_TYPE_ROUTED,
    MICROG_PHENOTYPE to MICROG_PHENOTYPE_ROUTED,
    MICROG_CHIMERA to MICROG_CHIMERA_ROUTED,
    MICROG_READ_GSERVICES to MICROG_READ_GSERVICES_ROUTED,
    MICROG_C2DM_SEND to MICROG_C2DM_SEND_ROUTED,
)

private val PERMISSION_ROUTES = mapOf(
    MICROG_C2DM_RECEIVE to MICROG_C2DM_RECEIVE_ROUTED,
    MICROG_C2DM_SEND to MICROG_C2DM_SEND_ROUTED,
    MICROG_READ_GSERVICES to MICROG_READ_GSERVICES_ROUTED,
)

private val URI_ROUTES = listOf(
    MICROG_URI_PHENOTYPE to MICROG_URI_PHENOTYPE_ROUTED,
    MICROG_URI_GSERVICES to MICROG_URI_GSERVICES_ROUTED,
)

private fun route(value: String): String? {
    STRING_ROUTES[value]?.let { return it }
    for ((from, to) in URI_ROUTES) if (value.startsWith(from)) return to + value.substring(from.length)
    return null
}

private const val EXPECTED_REWRITTEN = 101
private const val EXPECTED_MANIFEST_ROUTED = 3
private const val BRIDGE_SDK_FLOOR = 99

private object CredentialProviderFactoryFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/CredentialProviderFactory;",
    name = "c",
    returnType = "Landroidx/credentials/CredentialProvider;",
    parameters = listOf("Z"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private val microgManifestPatch = resourcePatch(
    description = MICROG_MANIFEST_DESCRIPTION,
) {
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        document("AndroidManifest.xml").use { manifest ->
            fun all(tag: String) = manifest.getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }
            var routed = 0
            for (element in all("*")) {
                val attributes = if (element.tagName.startsWith("uses-permission")) listOf("android:name")
                else listOf("android:permission", "android:readPermission", "android:writePermission")
                for (attribute in attributes) {
                    val to = PERMISSION_ROUTES[element.getAttribute(attribute)] ?: continue
                    element.setAttribute(attribute, to)
                    routed++
                }
            }
            if (routed != EXPECTED_MANIFEST_ROUTED) throw PatchException(MICROG_MANIFEST_COUNT_MISMATCH.format(EXPECTED_MANIFEST_ROUTED.toString(), routed.toString()))
            logger.info(MICROG_MANIFEST_ROUTED.format(routed.toString()))
            val root = manifest.documentElement
            val queries = all("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            queries.appendChild(manifest.createElement("package").apply { setAttribute("android:name", MICROG_PACKAGE) })
            val application = all("application").single()
            fun meta(name: String, value: String) = application.appendChild(manifest.createElement("meta-data").apply {
                setAttribute("android:name", name)
                setAttribute("android:value", value)
            })
            meta(MICROG_SPOOFED_PACKAGE_NAME, MICROG_STOCK_PACKAGE)
            meta(MICROG_SPOOFED_PACKAGE_SIGNATURE, MICROG_STOCK_CERT_SHA1)
            meta(MICROG_PACKAGE_NAME_VENDOR, MICROG_PACKAGE)
            meta(MICROG_PACKAGE_NAME_GMS, MICROG_PACKAGE)
        }
    }
}

@Suppress("unused")
val googleSignInMicrogPatch = bytecodePatch(
    name = MICROG_PATCH_NAME,
    description = MICROG_PATCH_DESCRIPTION,
    default = false,
) {
    compatibleWith(COMPATIBILITY_BOOK_MY_SHOW)
    availability(AvailabilityResolver { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
    })
    dependsOn(microgManifestPatch, forcePlayServicesAvailablePatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        CredentialProviderFactoryFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            if (instructions.size != 18) throw PatchException(MICROG_BRIDGE_SHAPE_MISMATCH)
            val first = instructions[1]
            val second = instructions[11]
            if (first.opcode != Opcode.CONST_16 ||
                (first as NarrowLiteralInstruction).narrowLiteral != 34 ||
                (first as OneRegisterInstruction).registerA != 1 ||
                second.opcode != Opcode.CONST_16 ||
                (second as NarrowLiteralInstruction).narrowLiteral != 33 ||
                (second as OneRegisterInstruction).registerA != 3 ||
                instructions[2].opcode != Opcode.IF_LT ||
                instructions[12].opcode != Opcode.IF_GT
            ) throw PatchException(MICROG_BRIDGE_SHAPE_MISMATCH)
            replaceInstruction(11, "const/16 v3, $BRIDGE_SDK_FLOOR")
            replaceInstruction(1, "const/16 v1, $BRIDGE_SDK_FLOOR")
        }
        logger.info(MICROG_BRIDGE_FORCED)
    }

    finalize {
        val logger = Logger.getLogger(this::class.java.name)
        val holders = mutableListOf<String>()
        classDefForEach { classDef ->
            val routes = classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        route(((insn as ReferenceInstruction).reference as StringReference).string) != null
                } == true
            }
            if (routes) holders += classDef.type
        }
        var rewritten = 0
        for (type in holders) {
            for (method in mutableClassDefBy(type).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                instructions.forEachIndexed { index, insn ->
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                    val to = route(((insn as ReferenceInstruction).reference as StringReference).string) ?: return@forEachIndexed
                    val register = (insn as OneRegisterInstruction).registerA
                    val opcode = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    method.replaceInstruction(index, "$opcode v$register, \"$to\"")
                    rewritten++
                }
            }
        }
        if (rewritten != EXPECTED_REWRITTEN) throw PatchException(MICROG_STRING_COUNT_MISMATCH.format(EXPECTED_REWRITTEN.toString(), rewritten.toString()))
        logger.info(MICROG_REWRITTEN.format(rewritten.toString()))
    }
}
