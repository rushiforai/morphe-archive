package com.inc.eleventh.patches.universal

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val X509_CERT_TYPE = "Ljava/security/cert/X509Certificate;"
private const val SSL_PEER_UNVERIFIED_TYPE =
    "Ljavax/net/ssl/SSLPeerUnverifiedException;"
private const val SSL_SESSION_TYPE = "Ljavax/net/ssl/SSLSession;"
private const val STRING_TYPE = "Ljava/lang/String;"

private const val NSC_XML = """<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system"/>
            <certificates overridePins="true" src="user"/>
        </trust-anchors>
    </base-config>
    <debug-overrides>
        <trust-anchors>
            <certificates src="system"/>
            <certificates overridePins="true" src="user"/>
        </trust-anchors>
    </debug-overrides>
</network-security-config>"""

private fun ResourcePatchContext.writeNetworkSecurityConfig(cleartext: Boolean) {
    val manifestPath = "AndroidManifest.xml"
    var nscRef: String? = null

    document(manifestPath).use { doc ->
        val app = doc.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("AndroidManifest.xml tidak punya <application>")
        nscRef = app.getAttribute("android:networkSecurityConfig").takeIf { it.isNotBlank() }
        if (nscRef == null || !nscRef!!.startsWith("@xml/")) {
            nscRef = "@xml/morphe_network_security_config"
            app.setAttribute("android:networkSecurityConfig", nscRef)
        }
        app.setAttribute("android:usesCleartextTraffic", cleartext.toString())
    }

    val ref = nscRef!!
    val fileName = ref.removePrefix("@xml/") + ".xml"
    val path = "res/xml/$fileName"
    val file = resourceFile(path, false)
    file.parentFile?.mkdirs()
    file.writeText(NSC_XML)
    println("[SslBypass] tulis $path (ref=$ref, cleartext=$cleartext)")
}

internal val universalSslBypassResourcePatch = resourcePatch(
    name = "SSL Bypass (Resources)",
    description = "Menambahkan network_security_config yang trust system + " +
        "user CA dengan overridePins, dan mendaftarkannya di manifest.",
    default = false
) {
    val allowCleartext by stringOption(
        key = "sslBypassAllowCleartext",
        default = "true",
        title = "Allow cleartext traffic",
        description = "Set android:usesCleartextTraffic=\"true\".",
        required = true
    )

    execute {
        val cleartext = (allowCleartext ?: "true").equals("true", ignoreCase = true)
        writeNetworkSecurityConfig(cleartext)
    }
}

@Suppress("unused")
val universalSslBypassPatch = bytecodePatch(
    name = "Universal SSL Bypass",
    description = "Bypass SSL pinning OkHttp3 dan HostnameVerifier (javax " +
        "SSLSession), plus network security config yang trust user CA. " +
        "Berlaku untuk semua aplikasi (universal).",
    default = false
) {
    dependsOn(universalSslBypassResourcePatch)

    val bypassOkHttp by booleanOption(
        key = "sslBypassOkHttp",
        default = true,
        title = "Bypass OkHttp3 CertificatePinner",
        description = "Paksa check(String, X509Certificate) menjadi return-void."
    )
    val bypassJavax by booleanOption(
        key = "sslBypassJavax",
        default = true,
        title = "Bypass HostnameVerifier (javax SSLSession)",
        description = "Paksa verify(String, SSLSession) mengembalikan true."
    )

    execute {
        // Unwrap nullable → non-null. Delegate 'by booleanOption' bertipe Boolean?
        // karena nilai opsi bisa null (walau ada default). Ambil default-nya
        // secara eksplisit di sini agar 'if' tidak komplain tipe.
        val doOkHttp: Boolean = bypassOkHttp ?: true
        val doJavax: Boolean = bypassJavax ?: true

        var okHttpHooks = 0
        var javaxHooks = 0

        classDefForEach { classDef ->
            if (doOkHttp) {
                classDef.methods.forEach { method ->
                    if (method.name == "<init>" || method.name == "<clinit>") return@forEach
                    if (method.returnType != "V") return@forEach
                    if (method.parameterTypes.size != 2) return@forEach
                    if (method.parameterTypes[0] != STRING_TYPE) return@forEach
                    if (!method.parameterTypes[1].startsWith("L")) return@forEach
                    if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) return@forEach

                    val impl = method.implementation ?: return@forEach
                    // FIX: bodyLooksLikeOkHttpCheck sekarang menerima Iterable
                    if (!bodyLooksLikeOkHttpCheck(impl.instructions)) return@forEach

                    val mutableClass = mutableClassDefBy(classDef.type)
                    val mutableMethod = mutableClass.methods.firstOrNull {
                        it.name == method.name &&
                            it.parameterTypes == method.parameterTypes &&
                            it.returnType == method.returnType
                    } ?: return@forEach
                    val mImpl = mutableMethod.implementation ?: return@forEach

                    mutableMethod.removeInstructions(0, mImpl.instructions.size)
                    mutableMethod.addInstructions(0, "return-void")
                    okHttpHooks++
                    println("[SslBypass] OkHttp ${classDef.type}->${method.name} → return-void")
                }
            }

            if (doJavax) {
                classDef.methods.forEach { method ->
                    if (method.name == "<init>" || method.name == "<clinit>") return@forEach
                    if (method.returnType != "Z") return@forEach
                    if (method.parameterTypes.size != 2) return@forEach
                    if (method.parameterTypes[0] != STRING_TYPE) return@forEach
                    if (method.parameterTypes[1] != SSL_SESSION_TYPE) return@forEach
                    if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) return@forEach

                    val mutableClass = mutableClassDefBy(classDef.type)
                    val mutableMethod = mutableClass.methods.firstOrNull {
                        it.name == method.name &&
                            it.parameterTypes == method.parameterTypes &&
                            it.returnType == method.returnType
                    } ?: return@forEach
                    val mImpl = mutableMethod.implementation ?: return@forEach

                    mutableMethod.removeInstructions(0, mImpl.instructions.size)
                    mutableMethod.addInstructions(
                        0,
                        """
                        const/4 v0, 0x1
                        return v0
                        """.trimIndent()
                    )
                    javaxHooks++
                    println("[SslBypass] Javax ${classDef.type}->${method.name} → true")
                }
            }
        }

        println("[SslBypass] Total hook: OkHttp=$okHttpHooks, Javax=$javaxHooks")
        if (doOkHttp && okHttpHooks == 0) {
            println("[SslBypass] PERINGATAN: OkHttp CertificatePinner tidak ditemukan")
        }
        if (doJavax && javaxHooks == 0) {
            println("[SslBypass] PERINGATAN: HostnameVerifier tidak ditemukan")
        }
    }
}

// FIX: terima Iterable (bukan List) karena implementation.instructions
// bertipe Iterable<Instruction> di dexlib2.
private fun bodyLooksLikeOkHttpCheck(instructions: Iterable<Instruction>): Boolean {
    var hasCheckCastX509 = false
    var hasPeerUnverified = false

    for (insn in instructions) {
        if (insn.opcode == Opcode.CHECK_CAST) {
            val type = (insn as? ReferenceInstruction)?.reference as? TypeReference
            if (type?.type == X509_CERT_TYPE) hasCheckCastX509 = true
        }
        val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: continue
        if (ref.contains(SSL_PEER_UNVERIFIED_TYPE)) hasPeerUnverified = true
        if (hasCheckCastX509 && hasPeerUnverified) return true
    }
    return hasCheckCastX509 && hasPeerUnverified
}