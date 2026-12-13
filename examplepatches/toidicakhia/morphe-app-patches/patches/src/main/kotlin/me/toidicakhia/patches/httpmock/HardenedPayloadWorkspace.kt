package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import com.android.tools.smali.dexlib2.immutable.debug.ImmutableDebugItem
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private const val HARDENING_DIR = "assets/aiaso_hardening/"

private fun sha256Hex(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

private fun booleanMethod(method: Method, value: Int): ImmutableMethod {
    val registerCount = method.implementation?.registerCount?.coerceAtLeast(1) ?: 1
    val instructions: List<ImmutableInstruction> = listOf(
        ImmutableInstruction11n(Opcode.CONST_4, 0, value),
        ImmutableInstruction11x(Opcode.RETURN, 0),
    )
    return ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            instructions,
            emptyList<ImmutableTryBlock>(),
            emptyList<ImmutableDebugItem>(),
        ),
    )
}

private fun vipTypeMethod(method: Method, classDef: ClassDef): ImmutableMethod? {
    val vipType = classDef.fields.firstOrNull { it.name == "vipType" }?.type ?: return null
    if (method.returnType != vipType || "vipType" !in fieldNames(method)) return null

    val registerCount = method.implementation?.registerCount?.coerceAtLeast(1) ?: 1
    val instructions: List<ImmutableInstruction> = listOf(
        ImmutableInstruction21c(
            Opcode.SGET_OBJECT,
            0,
            ImmutableFieldReference(vipType, "PERMANENT", vipType),
        ),
        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
    )
    return ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            instructions,
            emptyList<ImmutableTryBlock>(),
            emptyList<ImmutableDebugItem>(),
        ),
    )
}

private enum class PayloadReplacement { VIP, SECURITY_CHECK }

/**
 * Mirrors the VIP and security-check fingerprints in [Fingerprints.kt] against a
 * plain dexlib2 [Method], for entries that only exist inside the encrypted
 * hardening payload and are therefore invisible to the bytecode patcher.
 * Only the replacements enabled by the selected patches are applied.
 */
private fun replacementMethod(
    classDef: ClassDef,
    method: Method,
    enableVip: Boolean,
    enableSecurityCheck: Boolean,
): Pair<ImmutableMethod, PayloadReplacement>? {
    val implementation = method.implementation ?: return null

    if (enableVip && classDef.type == VIP_CONFIG_CLASS && method.parameterTypes.isEmpty()) {
        val isPublicFinal = AccessFlags.PUBLIC.isSet(method.accessFlags) &&
            AccessFlags.FINAL.isSet(method.accessFlags)
        if (isPublicFinal && method.returnType == "Z") {
            val fields = fieldNames(method)
            val noMethodCall = !hasMethodCall(method)
            val isVipUser = fields == listOf("isVipUser") && noMethodCall
            val isPermanentVipValid = noMethodCall &&
                "isVipUser" in fields && "vipType" in fields &&
                "PERMANENT" in fields && "vipExpireTime" !in fields
            val isVipValid = "isVipUser" in fields && "vipType" in fields && "vipExpireTime" in fields
            if (isVipUser || isPermanentVipValid || isVipValid) {
                return booleanMethod(method, 1) to PayloadReplacement.VIP
            }
        }
        if (isPublicFinal) {
            vipTypeMethod(method, classDef)?.let { return it to PayloadReplacement.VIP }
        }
    }

    val isSecurityCheck = enableSecurityCheck && method.returnType == "Z" &&
        AccessFlags.PUBLIC.isSet(method.accessFlags) &&
        AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.parameterTypes.firstOrNull() == "Landroid/app/Activity;" &&
        implementation.instructions.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string
                    ?.contains("SecurityCheckManager not initialized") == true
        }
    if (isSecurityCheck) {
        return booleanMethod(method, 0) to PayloadReplacement.SECURITY_CHECK
    }

    return null
}

private data class DexPatchResult(
    val bytes: ByteArray,
    val vipMatched: Boolean,
    val securityCheckMatched: Boolean,
)

private fun patchDexBytes(bytes: ByteArray, enableVip: Boolean, enableSecurityCheck: Boolean): DexPatchResult {
    val inFile = Files.createTempFile("httpmock-in-", ".dex").toFile()
    var outFile: java.io.File? = null
    try {
        inFile.writeBytes(bytes)
        val dexFile = DexFileFactory.loadDexFile(inFile, Opcodes.getDefault())
        var changed = false
        var vipMatched = false
        var securityCheckMatched = false
        val newClasses = dexFile.classes.map { classDef ->
            var classChanged = false
            val newMethods = classDef.methods.map { method ->
                replacementMethod(classDef, method, enableVip, enableSecurityCheck)?.let { (replacement, kind) ->
                    classChanged = true
                    when (kind) {
                        PayloadReplacement.VIP -> vipMatched = true
                        PayloadReplacement.SECURITY_CHECK -> securityCheckMatched = true
                    }
                    replacement
                } ?: ImmutableMethod.of(method)
            }
            if (!classChanged) {
                ImmutableClassDef.of(classDef)
            } else {
                changed = true
                ImmutableClassDef(
                    classDef.type,
                    classDef.accessFlags,
                    classDef.superclass,
                    classDef.interfaces,
                    classDef.sourceFile,
                    classDef.annotations,
                    classDef.fields,
                    newMethods,
                )
            }
        }
        if (!changed) return DexPatchResult(bytes, vipMatched, securityCheckMatched)

        outFile = Files.createTempFile("httpmock-out-", ".dex").toFile()
        DexFileFactory.writeDexFile(outFile.absolutePath, ImmutableDexFile(dexFile.opcodes, newClasses))
        return DexPatchResult(outFile.readBytes(), vipMatched, securityCheckMatched)
    } finally {
        inFile.delete()
        outFile?.delete()
    }
}

/**
 * Registry for the hardened-payload replacements the selected patches asked
 * for. The workspace patch resets it in `execute`, dependent patches register
 * in their own `execute`, and the workspace `finalize` (which Morphe runs
 * last, in reverse execution order) applies everything in a single
 * decrypt/re-encrypt pass.
 */
internal object HttpMockPayloadWorkspace {
    private class Session {
        var vipEnabled = false
        var securityCheckEnabled = false
    }

    private val lock = Any()

    @Volatile
    private var session: Session? = null

    private fun currentLocked(): Session =
        session ?: throw PatchException(
            "HttpMockPayloadWorkspace accessed outside an active patch run " +
                "(httpMockPayloadWorkspacePatch did not execute).",
        )

    fun reset() = synchronized(lock) {
        session = Session()
    }

    fun clear() = synchronized(lock) {
        session = null
    }

    fun enableVip() = synchronized(lock) {
        currentLocked().vipEnabled = true
    }

    fun enableSecurityCheckBypass() = synchronized(lock) {
        currentLocked().securityCheckEnabled = true
    }

    fun snapshotEnabledReplacements(): Pair<Boolean, Boolean> = synchronized(lock) {
        val active = currentLocked()
        active.vipEnabled to active.securityCheckEnabled
    }
}

/**
 * Internal workspace patch for HTTP Sniffer 3.1.1's aiaso hardening: the real
 * dex files are AES-GCM encrypted in `assets/aiaso_hardening/payload.bin`
 * (a zip of classes.dex, classes2.dex and classes3.dex; see
 * `com.aiaso.hardening.RuntimeLoader` in the stub dex and the per-dex
 * SHA-256 hashes in `metadata.json`). The bytecode patcher only sees the
 * small stub dex, so this patch decrypts the payload, applies the
 * replacements the selected patches registered (VIP methods and/or the
 * security-check method), re-encrypts with a fresh IV and refreshes the
 * metadata hashes the loader verifies at startup — all in one pass.
 */
internal val httpMockPayloadWorkspacePatch = rawResourcePatch {
    execute {
        HttpMockPayloadWorkspace.reset()
    }

    finalize {
        try {
            val (enableVip, enableSecurityCheck) = HttpMockPayloadWorkspace.snapshotEnabledReplacements()
            if (!enableVip && !enableSecurityCheck) return@finalize

            val key = get(HARDENING_DIR + "key.bin").readBytes()
            val payloadFile = get(HARDENING_DIR + "payload.bin")
            val metadataFile = get(HARDENING_DIR + "metadata.json")
            val payload = payloadFile.readBytes()
            if (key.size != 32 || payload.size < 28) {
                throw PatchException("HTTP Sniffer: invalid hardening payload")
            }

            val decryptCipher = Cipher.getInstance("AES/GCM/NoPadding")
            decryptCipher.init(
                Cipher.DECRYPT_MODE,
                SecretKeySpec(key, "AES"),
                GCMParameterSpec(128, payload.copyOfRange(0, 12)),
            )
            val zipBytes = decryptCipher.doFinal(payload, 12, payload.size - 12)

            val dexEntries = mutableListOf<Pair<String, ByteArray>>()
            ZipInputStream(ByteArrayInputStream(zipBytes)).use { input ->
                var entry = input.nextEntry
                while (entry != null) {
                    dexEntries.add(entry.name to input.readBytes())
                    entry = input.nextEntry
                }
            }
            if (dexEntries.isEmpty() || dexEntries.any { !it.first.matches(Regex("classes\\d*\\.dex")) }) {
                throw PatchException("HTTP Sniffer: unexpected hardening payload contents")
            }

            var vipMatched = false
            var securityCheckMatched = false
            val patchedEntries = dexEntries.map { (name, bytes) ->
                val result = patchDexBytes(bytes, enableVip, enableSecurityCheck)
                vipMatched = vipMatched || result.vipMatched
                securityCheckMatched = securityCheckMatched || result.securityCheckMatched
                name to result.bytes
            }
            if (enableVip && !vipMatched) {
                throw PatchException("Unlock VIP: no VIP method matched in the hardened DEX payload")
            }
            if (enableSecurityCheck && !securityCheckMatched) {
                throw PatchException("Bypass PairIP: no security-check method matched in the hardened DEX payload")
            }

            val zipOut = ByteArrayOutputStream()
            ZipOutputStream(zipOut).use { output ->
                patchedEntries.forEach { (name, bytes) ->
                    output.putNextEntry(ZipEntry(name))
                    output.write(bytes)
                    output.closeEntry()
                }
            }

            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val encryptCipher = Cipher.getInstance("AES/GCM/NoPadding")
            encryptCipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
            payloadFile.writeBytes(iv + encryptCipher.doFinal(zipOut.toByteArray()))

            val patchedByName = patchedEntries.toMap()
            val metadataText = metadataFile.readText()
            val dexEntryRegex = Regex(""""name":"([^"]+)","sha256":"[0-9a-fA-F]+","bytes":\d+""")
            var replacements = 0
            val updatedMetadata = dexEntryRegex.replace(metadataText) { match ->
                val name = match.groupValues[1]
                val patched = patchedByName[name] ?: return@replace match.value
                replacements++
                "\"name\":\"$name\",\"sha256\":\"${sha256Hex(patched)}\",\"bytes\":${patched.size}"
            }
            if (replacements != patchedEntries.size) {
                throw PatchException("HTTP Sniffer: metadata.json does not list every hardened DEX entry")
            }
            metadataFile.writeText(updatedMetadata)
        } finally {
            HttpMockPayloadWorkspace.clear()
        }
    }
}
