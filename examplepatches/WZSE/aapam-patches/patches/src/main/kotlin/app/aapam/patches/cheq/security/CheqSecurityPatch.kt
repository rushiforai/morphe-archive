package app.aapam.patches.cheq.security

import app.aapam.patches.cheq.manifest.cheqManifestFixPatch
import app.aapam.patches.cheq.shared.Constants
import app.aapam.patches.cheq.shared.DevOptionsSheetFingerprint
import app.aapam.patches.cheq.shared.FontsOptimiserAlertDialogFingerprint
import app.aapam.patches.cheq.shared.FontsOptimiserAlertQueueFingerprint
import app.aapam.patches.cheq.shared.FontsOptimiserAppFingerprint
import app.aapam.patches.cheq.shared.FontsOptimiserCoreFingerprint
import app.aapam.patches.cheq.shared.FontsOptimiserReceiverFingerprint
import app.aapam.patches.cheq.shared.FontsOptimiserRegStartFingerprint
import app.aapam.patches.cheq.shared.RootBeerAppQueryFingerprint
import app.aapam.patches.cheq.shared.RootBeerBinaryCheckFingerprint
import app.aapam.patches.cheq.shared.RootBeerNativeFingerprint
import app.aapam.patches.cheq.shared.RootBeerScannerFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

private const val DEFAULT_CHEQ_ASSET_KEY_IV_HEX =
    "fb5cc6f0ff6436280f51e1363bda8c9f26516ba45811ba73e7c584e25ab66651b3db70912a7ad7074afe58b357b13c6e"

private fun hexToBytes(hex: String): ByteArray = ByteArray(hex.length / 2) { i ->
    hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
}

@Suppress("unused")
val cheqSecurityPatch = patch(
    name = "Disable Spying & Security Checks",
    description = "Removes RootBeer, installed-app spying (QUERY_ALL_PACKAGES & package probing), " +
        "Developer Options alert, and App-Shield RASP monitoring (UI/input spying, screenshot blocking, " +
        "and blocking threat dialogs).",
) {
    compatibleWith(Constants.COMPATIBILITY_CHEQ)
    dependsOn(cheqManifestFixPatch)

    extendWith("extensions/extension.mpe")

    val assetKeyIv by stringOption(
        key = "asset-key-iv",
        default = DEFAULT_CHEQ_ASSET_KEY_IV_HEX,
        title = "Asset DEX Key + IV (hex)",
        description = "48-byte hex key+IV (96 hex chars) for decrypting assets/image_cache_*.webp.",
        required = true,
        validator = { value ->
            val hex = value?.trim().orEmpty()
            hex.length == 96 && hex.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
        },
    )

    execute {
        // 0. Decrypt App-Shield asset DEX payloads in-place so libcachehandler.so can be removed completely.
        val keyIvBytes = hexToBytes(assetKeyIv!!.trim())
        val keySpec = SecretKeySpec(keyIvBytes.copyOfRange(0, 32), "AES")
        val ivSpec = IvParameterSpec(keyIvBytes.copyOfRange(32, 48))
        listApkEntries("assets/").forEach { entry ->
            if (entry.startsWith("assets/image_cache_") && entry.endsWith(".webp")) {
                val file = resourceFile(entry)
                if (file.exists()) {
                    val encrypted = file.readBytes()
                    val cipher = Cipher.getInstance("AES/CTR/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
                    val decrypted = cipher.doFinal(encrypted)
                    if (decrypted.size < 4 ||
                        decrypted[0] != 'd'.code.toByte() ||
                        decrypted[1] != 'e'.code.toByte() ||
                        decrypted[2] != 'x'.code.toByte() ||
                        decrypted[3] != '\n'.code.toByte()
                    ) {
                        throw PatchException(
                            "Failed to decrypt $entry with the provided asset-key-iv option. " +
                                "This CheQ version may use a different App-Shield key.",
                        )
                    }
                    file.writeBytes(decrypted)
                }
            }
        }

        // Load decrypted asset DEX payloads before MainApplication.onCreate() initializes Hilt
        mutableClassDefByOrNull("Lcom/cheq/retail/application/MainApplication;")?.let { mainApp ->
            mainApp.methods.firstOrNull { it.name == "onCreate" }?.let { method ->
                method.addInstruction(
                    0,
                    BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE,
                        method.p0Register,
                        1,
                        ImmutableMethodReference(
                            "Lapp/aapam/extension/cheq/CheqDexLoader;",
                            "load",
                            listOf("Landroid/content/Context;"),
                            "V",
                        ),
                    ),
                )
            }
        }

        // 1. Neutralize App-Shield RASP wrapper (keep only setCurrentContext intact)
        FontsOptimiserAppFingerprint.methodOrNull?.returnEarly()
        FontsOptimiserRegStartFingerprint.methodOrNull?.returnEarly()

        FontsOptimiserCoreFingerprint.classDefOrNull?.let { classDef ->
            val fontsOptClass = mutableClassDefBy(classDef)
            val keepVoidMethods = setOf("setCurrentContext", "<init>", "<clinit>")
            fontsOptClass.methods.forEach { method ->
                val isNative = (method.accessFlags and AccessFlags.NATIVE.value) != 0
                if (isNative) return@forEach

                when {
                    method.returnType == "V" && method.name !in keepVoidMethods -> {
                        method.returnEarly()
                    }
                    method.returnType == "Ljava/lang/Boolean;" -> {
                        method.returnBoxedBooleanEarly(false)
                    }
                }
            }
        }

        // Neutralize threat BroadcastReceiver (onReceive + exit/home-launcher method)
        FontsOptimiserReceiverFingerprint.classDefOrNull?.let { classDef ->
            val receiverClass = mutableClassDefBy(classDef)
            receiverClass.methods.forEach { method ->
                if (method.name == "onReceive" ||
                    (method.returnType == "V" && method.parameterTypes.isEmpty() && method.name != "<init>")
                ) {
                    method.returnEarly()
                }
            }
        }

        // Neutralize threat alert queue & blocking DialogFragment
        FontsOptimiserAlertQueueFingerprint.methodOrNull?.returnEarly(null)

        FontsOptimiserAlertDialogFingerprint.classDefOrNull?.let { classDef ->
            val dialogClass = mutableClassDefBy(classDef)
            dialogClass.methods.forEach { method ->
                when {
                    method.name == "onCreateView" -> method.returnEarly(null)
                    method.name == "onViewCreated" -> method.returnEarly()
                    method.returnType == "V" && method.parameterTypes.size == 5 -> method.returnEarly()
                }
            }
        }

        // 2. Stub RootBeer native loader (<clinit> -> skip libtoolChecker.so) & Java root/package-query checks
        RootBeerNativeFingerprint.classDefOrNull?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .firstOrNull { it.name == "<clinit>" }
                ?.returnEarly()
        }

        RootBeerScannerFingerprint.methodOrNull?.returnEarly(false)
        RootBeerAppQueryFingerprint.methodOrNull?.returnEarly(false)
        RootBeerBinaryCheckFingerprint.methodOrNull?.returnEarly(false)

        // 3. Dismiss Developer Options bottom sheet automatically
        DevOptionsSheetFingerprint.methodOrNull?.let { method ->
            method.addInstructions(
                0,
                listOf(
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        1,
                        method.p0Register,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            method.definingClass,
                            "dismissAllowingStateLoss",
                            emptyList(),
                            "V",
                        ),
                    ),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
            )
        }
    }
}
