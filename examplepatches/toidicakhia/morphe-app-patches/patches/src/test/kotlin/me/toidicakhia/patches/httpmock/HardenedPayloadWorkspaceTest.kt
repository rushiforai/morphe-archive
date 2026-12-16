package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class HardenedPayloadWorkspaceTest {
    @Test
    fun `rewriteMetadataJson updates every entry and rejects missing or duplicate names`() {
        val raw = """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes2.dex","sha256":"00","bytes":1}]}"""
        val bytes1 = byteArrayOf(1, 2, 3)
        val bytes2 = byteArrayOf(4, 5)
        val patched = mapOf("classes.dex" to bytes1, "classes2.dex" to bytes2)
        val updated = rewriteMetadataJson(raw, patched)
        val sha1 = MessageDigest.getInstance("SHA-256").digest(bytes1).joinToString("") { "%02x".format(it) }
        assertTrue(updated.contains(""""name":"classes.dex","sha256":"$sha1","bytes":3"""))
        assertTrue(updated.contains(""""bytes":2"""))

        // Duplicate classes.dex must NOT mask missing classes2.dex
        val dup = """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes.dex","sha256":"00","bytes":1}]}"""
        assertFailsWith<PatchException> { rewriteMetadataJson(dup, patched) }

        // Duplicate classes.dex even alongside classes2.dex must still be rejected
        val dupWithAll = """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes2.dex","sha256":"00","bytes":1}]}"""
        assertFailsWith<PatchException> { rewriteMetadataJson(dupWithAll, patched) }

        // Missing entry must also fail
        val missing = """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1}]}"""
        assertFailsWith<PatchException> { rewriteMetadataJson(missing, patched) }
    }

    @Test
    fun `validateMatches requires all four VIP methods when VIP enabled`() {
        assertFailsWith<PatchException> {
            validatePayloadMatches(
                matched = setOf(PayloadReplacement.VIP_IS_USER),
                enableVip = true,
                enableSecurityCheck = false,
            )
        }
        assertFailsWith<PatchException> {
            validatePayloadMatches(
                matched = setOf(
                    PayloadReplacement.VIP_IS_USER,
                    PayloadReplacement.VIP_IS_PERMANENT_VALID,
                    PayloadReplacement.VIP_IS_VALID,
                ),
                enableVip = true,
                enableSecurityCheck = false,
            )
        }
        validatePayloadMatches(
            matched = setOf(
                PayloadReplacement.VIP_IS_USER,
                PayloadReplacement.VIP_IS_PERMANENT_VALID,
                PayloadReplacement.VIP_IS_VALID,
                PayloadReplacement.VIP_GET_TYPE,
            ),
            enableVip = true,
            enableSecurityCheck = false,
        )
    }

    @Test
    fun `validateMatches requires security check when enabled`() {
        assertFailsWith<PatchException> {
            validatePayloadMatches(
                matched = emptySet(),
                enableVip = false,
                enableSecurityCheck = true,
            )
        }
        validatePayloadMatches(
            matched = setOf(PayloadReplacement.SECURITY_CHECK),
            enableVip = false,
            enableSecurityCheck = true,
        )
    }

    @Test
    fun `patchDexBytes preserves DEX opcodes and matches all VIP and security check methods`() {
        val vipTypeDesc = "Lcom/mock/sample/respository/model/VipType;"
        val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
        val publicStatic = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

        val isVipUserRef = ImmutableFieldReference(VIP_CONFIG_CLASS, "isVipUser", "Z")
        val vipTypeRef = ImmutableFieldReference(VIP_CONFIG_CLASS, "vipType", vipTypeDesc)
        val permanentRef = ImmutableFieldReference(vipTypeDesc, "PERMANENT", vipTypeDesc)
        val vipExpireTimeRef = ImmutableFieldReference(VIP_CONFIG_CLASS, "vipExpireTime", "J")

        val vipClass = ImmutableClassDef(
            VIP_CONFIG_CLASS,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                ImmutableField(VIP_CONFIG_CLASS, "isVipUser", "Z", AccessFlags.PRIVATE.value, null, emptySet(), null),
                ImmutableField(VIP_CONFIG_CLASS, "vipType", vipTypeDesc, AccessFlags.PRIVATE.value, null, emptySet(), null),
                ImmutableField(VIP_CONFIG_CLASS, "vipExpireTime", "J", AccessFlags.PRIVATE.value, null, emptySet(), null),
            ),
            listOf(
                ImmutableMethod(
                    VIP_CONFIG_CLASS,
                    "isVipUser",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 1, isVipUserRef),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    VIP_CONFIG_CLASS,
                    "isPermanentVipValid",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 1, isVipUserRef),
                            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 1, vipTypeRef),
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, permanentRef),
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    VIP_CONFIG_CLASS,
                    "isVipValid",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction22c(Opcode.IGET_BOOLEAN, 0, 1, isVipUserRef),
                            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 1, vipTypeRef),
                            ImmutableInstruction22c(Opcode.IGET_WIDE, 0, 1, vipExpireTimeRef),
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    VIP_CONFIG_CLASS,
                    "getVipType",
                    emptyList(),
                    vipTypeDesc,
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 1, vipTypeRef),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val secClass = ImmutableClassDef(
            "Lcom/mock/sample/SecurityCheckManager;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lcom/mock/sample/SecurityCheckManager;",
                    "check",
                    listOf(ImmutableMethodParameter("Landroid/app/Activity;", emptySet(), null)),
                    "Z",
                    publicStatic,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        1,
                        listOf(
                            ImmutableInstruction21c(
                                Opcode.CONST_STRING,
                                0,
                                ImmutableStringReference("SecurityCheckManager not initialized"),
                            ),
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val inputOpcodes = Opcodes.forApi(34)
        val tmpIn = Files.createTempFile("test-opcodes-in-", ".dex").toFile()
        val tmpOut = Files.createTempFile("test-opcodes-out-", ".dex").toFile()
        try {
            DexFileFactory.writeDexFile(tmpIn.absolutePath, ImmutableDexFile(inputOpcodes, listOf(vipClass, secClass)))
            val inputBytes = tmpIn.readBytes()
            val result = patchDexBytes(inputBytes, enableVip = true, enableSecurityCheck = true)
            assertEquals(
                setOf(
                    PayloadReplacement.VIP_IS_USER,
                    PayloadReplacement.VIP_IS_PERMANENT_VALID,
                    PayloadReplacement.VIP_IS_VALID,
                    PayloadReplacement.VIP_GET_TYPE,
                    PayloadReplacement.SECURITY_CHECK,
                ),
                result.matched,
            )
            assertEquals(
                inputBytes.copyOfRange(0, 8).toString(Charsets.US_ASCII),
                result.bytes.copyOfRange(0, 8).toString(Charsets.US_ASCII),
            )
            tmpOut.writeBytes(result.bytes)
            val reloaded = DexFileFactory.loadDexFile(tmpOut, null)
            assertEquals(inputOpcodes.api, reloaded.opcodes.api)
        } finally {
            tmpIn.delete()
            tmpOut.delete()
        }
    }
}
