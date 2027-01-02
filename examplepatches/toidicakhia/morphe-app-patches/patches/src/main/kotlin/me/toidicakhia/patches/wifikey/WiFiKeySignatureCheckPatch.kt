package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val WIFIKEY_NATIVE_CRYPTO_CLASS = "Lcom/lantern/core/WkSecretKeyNativeNew;"
private const val WIFIKEY_SIGNATURE_SPOOF_CLASS =
    "Lme/toidicakhia/extension/wifikey/WiFiKeySignatureSpoof;"
private const val SIGNATURE_SHIM_RESOURCE = "/wifikey/signature_shim.bin"
private const val SIGNATURE_SHIM_ENTRY = "libwifikey_signature_shim.so"

private object WiFiKeySignatureShimResourceMarker

private val WIFIKEY_NATIVE_CRYPTO_METHODS = setOf(
    "s10",
    "s11",
    "s12",
    "s12p",
    "s13",
    "s14",
    "s15",
    "s103",
)

// Classes that call WkSecretKeyNativeNew with a Context argument in 5.6.11.
private val WIFIKEY_NATIVE_CRYPTO_CALLERS = listOf(
    "Lcom/lantern/core/protobuf/PBUtils;",
    "Lcom/lantern/core/WkServer;",
    "Lcom/lantern/launcher/config/ScanSecretCodecImpl;",
    "Lcom/lantern/core/network/dns/HttpDnsController\$UpdateTask;",
)

private fun nativeCallRegisters(instruction: Any): List<Int> = when (instruction) {
    is FiveRegisterInstruction -> listOf(
        instruction.registerC,
        instruction.registerD,
        instruction.registerE,
        instruction.registerF,
        instruction.registerG,
    ).take(instruction.registerCount)

    is RegisterRangeInstruction -> (0 until instruction.registerCount).map {
        instruction.startRegister + it
    }

    else -> emptyList()
}

private fun addSignatureShim() {
    // The native anti-repackage check reads PackageManager.getPackageInfo()
    // and the file at Context.getPackageCodePath(), and rejects APKs whose
    // signing block does not carry the original certificate with a matching
    // content digest (and files not owned by system/root). Bundle a tiny shim
    // APK with the original certificate/digest as a fake native library and
    // enable install-time extraction so the installer stores it system-owned
    // in nativeLibraryDir.
    document(ANDROID_MANIFEST).use { manifest ->
        val application = manifest.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("$ANDROID_MANIFEST has no application element")
        application.setAttribute("android:extractNativeLibs", "true")
    }

    val shim = WiFiKeySignatureShimResourceMarker::class.java
        .getResourceAsStream(SIGNATURE_SHIM_RESOURCE)
        ?.use { it.readBytes() }
        ?: throw PatchException("Missing bundled resource: $SIGNATURE_SHIM_RESOURCE")

    val abis = linkedSetOf("arm64-v8a", "armeabi-v7a")
    runCatching { listApkEntries("lib/") }.getOrDefault(emptyList()).forEach { entry ->
        val abi = entry.removePrefix("lib/").substringBefore('/')
        if (abi == "x86" || abi == "x86_64") {
            abis += abi
        }
    }
    for (abi in abis) {
        val shimFile = resourceFile("lib/$abi/$SIGNATURE_SHIM_ENTRY", copy = false)
        shimFile.parentFile?.mkdirs()
        shimFile.writeBytes(shim)
    }
}

private fun wrapNativeCryptoContexts() {
    // WkSecretKeyNativeNew.s10/s11/s12p/s13/s14/s15 (and s103) verify the APK
    // signing certificate through the Context they receive. Re-signed builds
    // make them return null (Wi-Fi key query error -8). Pass the wrapped
    // Context so the checks see the original certificate and the extracted
    // shim; every other register use keeps the stock value.
    var wrappedCalls = 0
    for (classType in WIFIKEY_NATIVE_CRYPTO_CALLERS) {
        val mutableClass = mutableClassDefBy(classType)
        for (method in mutableClass.methods) {
            val implementation = method.implementation ?: continue
            val instructions = implementation.instructions.toList()
            val insertions = mutableListOf<Pair<Int, String>>()
            for ((index, instruction) in instructions.withIndex()) {
                val reference = ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                    ?: continue
                if (reference.definingClass != WIFIKEY_NATIVE_CRYPTO_CLASS) continue
                if (reference.name !in WIFIKEY_NATIVE_CRYPTO_METHODS) continue
                if (reference.parameterTypes.lastOrNull() != "Landroid/content/Context;") continue
                val contextRegister = nativeCallRegisters(instruction).lastOrNull()
                    ?: throw PatchException(
                        "Unexpected invoke instruction for ${reference.name} in ${classType}->${method.name}",
                    )
                insertions += index to """
                    invoke-static/range {v$contextRegister .. v$contextRegister}, $WIFIKEY_SIGNATURE_SPOOF_CLASS->context(Landroid/content/Context;)Landroid/content/Context;
                    move-result-object v$contextRegister
                """.trimIndent()
            }
            for ((index, smali) in insertions.sortedByDescending { it.first }) {
                method.addInstructions(index, smali)
                wrappedCalls++
            }
        }
    }
    if (wrappedCalls != 9) {
        throw PatchException(
            "WiFi Master signature check: expected to wrap 9 native crypto calls, wrapped $wrappedCalls",
        )
    }
}

@Suppress("unused")
val wifiKeySignatureCheckPatch = patch(name = "Bypass signature check",
    description = "Skips the signature check that closes the repacked app on startup and feeds the native request crypto the original signing certificate so Wi-Fi hotspot key queries keep working in re-signed builds.", default = true) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeyExtraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeySignatureCheckFingerprint.matchSingle().method.addInstructions(0, "return-void")
        addSignatureShim()
        wrapNativeCryptoContexts()
    }
}
