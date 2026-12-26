package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class HardenedPayloadWorkspaceTest {
    @Test
    fun `rewriteMetadataJson updates every entry and rejects missing or duplicate names`() {
        val raw =
            """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes2.dex","sha256":"00","bytes":1}]}"""
        val bytes1 = byteArrayOf(1, 2, 3)
        val bytes2 = byteArrayOf(4, 5)
        val patched = mapOf("classes.dex" to bytes1, "classes2.dex" to bytes2)
        val updated = rewriteMetadataJson(raw, patched)
        val sha1 = MessageDigest.getInstance("SHA-256").digest(bytes1).joinToString("") { "%02x".format(it) }
        assertTrue(updated.contains(""""name":"classes.dex","sha256":"$sha1","bytes":3"""))
        assertTrue(updated.contains(""""bytes":2"""))

        // Duplicate classes.dex must NOT mask missing classes2.dex
        val dup =
            """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes.dex","sha256":"00","bytes":1}]}"""
        assertFailsWith<PatchException> { rewriteMetadataJson(dup, patched) }

        // Duplicate classes.dex even alongside classes2.dex must still be rejected
        val dupWithAll =
            """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes.dex","sha256":"00","bytes":1},{"name":"classes2.dex","sha256":"00","bytes":1}]}"""
        assertFailsWith<PatchException> { rewriteMetadataJson(dupWithAll, patched) }

        // Missing entry must also fail
        val missing = """{"dexes":[{"name":"classes.dex","sha256":"00","bytes":1}]}"""
        assertFailsWith<PatchException> { rewriteMetadataJson(missing, patched) }
    }

    @Test
    fun `validateMatches requires all four VIP methods when VIP enabled`() {
        assertFailsWith<PatchException> {
            validatePayloadMatches(matched = setOf(PayloadReplacement.VIP_IS_USER),
                options = PayloadOptions(enableVip = true, enableSecurityCheck = false))
        }
        assertFailsWith<PatchException> {
            validatePayloadMatches(
                matched = setOf(
                    PayloadReplacement.VIP_IS_USER,
                    PayloadReplacement.VIP_IS_PERMANENT_VALID,
                    PayloadReplacement.VIP_IS_VALID,
                ),
                options = PayloadOptions(enableVip = true, enableSecurityCheck = false),
            )
        }
        validatePayloadMatches(
            matched = setOf(
                PayloadReplacement.VIP_IS_USER,
                PayloadReplacement.VIP_IS_PERMANENT_VALID,
                PayloadReplacement.VIP_IS_VALID,
                PayloadReplacement.VIP_GET_TYPE,
            ),
            options = PayloadOptions(enableVip = true, enableSecurityCheck = false),
        )
    }

    @Test
    fun `validateMatches requires security check when enabled`() {
        assertFailsWith<PatchException> {
            validatePayloadMatches(matched = emptySet(),
                options = PayloadOptions(enableVip = false, enableSecurityCheck = true))
        }
        validatePayloadMatches(matched = setOf(PayloadReplacement.SECURITY_CHECK),
            options = PayloadOptions(enableVip = false, enableSecurityCheck = true))
    }

    @Test
    fun `validateMatches requires new patch targets when enabled`() {
        val ads = PayloadOptions(enableDisableAds = true)
        assertFailsWith<PatchException> {
            validatePayloadMatches(setOf(PayloadReplacement.AD_FREE_CHECK), ads)
        }
        validatePayloadMatches(
            setOf(
                PayloadReplacement.AD_FREE_CHECK,
                PayloadReplacement.ADMOB_IN_NO_AD,
                PayloadReplacement.ADMOB_CAN_REQUEST_ADS,
            ),
            ads,
        )

        assertFailsWith<PatchException> {
            validatePayloadMatches(emptySet(), PayloadOptions(enableAiProfessional = true))
        }
        validatePayloadMatches(setOf(PayloadReplacement.AI_PROFESSIONAL),
            PayloadOptions(enableAiProfessional = true))

        assertFailsWith<PatchException> {
            validatePayloadMatches(setOf(PayloadReplacement.PRO_CHECK),
                PayloadOptions(enableThemes = true))
        }
        validatePayloadMatches(
            setOf(PayloadReplacement.PRO_CHECK, PayloadReplacement.THEME_IS_LOCKED),
            PayloadOptions(enableThemes = true),
        )

        assertFailsWith<PatchException> {
            validatePayloadMatches(emptySet(), PayloadOptions(enableProFeatures = true))
        }
        validatePayloadMatches(setOf(PayloadReplacement.PRO_CHECK),
            PayloadOptions(enableProFeatures = true))

        val extraTargets = setOf(
            PayloadReplacement.AD_FREE_CHECK,
            PayloadReplacement.PRO_CHECK,
            PayloadReplacement.ADMOB_IN_NO_AD,
            PayloadReplacement.ADMOB_CAN_REQUEST_ADS,
            PayloadReplacement.AI_PROFESSIONAL,
            PayloadReplacement.THEME_IS_LOCKED,
            PayloadReplacement.EXTRA_MORE_ROW,
        )
        assertFailsWith<PatchException> {
            validatePayloadMatches(extraTargets - PayloadReplacement.EXTRA_MORE_ROW,
                PayloadOptions(enableExtraPanel = true))
        }
        assertFailsWith<PatchException> {
            validatePayloadMatches(extraTargets - PayloadReplacement.AI_PROFESSIONAL,
                PayloadOptions(enableExtraPanel = true))
        }
        validatePayloadMatches(extraTargets, PayloadOptions(enableExtraPanel = true))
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
                ImmutableField(
                    VIP_CONFIG_CLASS,
                    "vipType",
                    vipTypeDesc,
                    AccessFlags.PRIVATE.value,
                    null,
                    emptySet(),
                    null,
                ),
                ImmutableField(
                    VIP_CONFIG_CLASS,
                    "vipExpireTime",
                    "J",
                    AccessFlags.PRIVATE.value,
                    null,
                    emptySet(),
                    null,
                ),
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
            val result = patchDexBytes(
                inputBytes,
                PayloadOptions(enableVip = true, enableSecurityCheck = true),
            )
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
            assertEquals(inputBytes.copyOfRange(0, 8).toString(Charsets.US_ASCII),
                result.bytes.copyOfRange(0, 8).toString(Charsets.US_ASCII))
            tmpOut.writeBytes(result.bytes)
            val reloaded = DexFileFactory.loadDexFile(tmpOut, null)
            assertEquals(inputOpcodes.api, reloaded.opcodes.api)
        } finally {
            tmpIn.delete()
            tmpOut.delete()
        }
    }

    @Test
    fun `patchDexBytes matches ad, theme, pro and AI entitlement methods`() {
        val tierType = "Ltest/Tier;"
        val entitlementType = "Ltest/Entitlement;"
        val themeType = "Ltest/Theme;"
        val publicStatic = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        val publicStaticFinal = publicStatic or AccessFlags.FINAL.value
        val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value

        val jw1Class = ImmutableClassDef(
            "Lo/jw1;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lo/jw1;",
                    "F",
                    emptyList(),
                    "Z",
                    publicStatic,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        1,
                        listOf(
                            ImmutableInstruction21c(Opcode.CONST_STRING, 0,
                                ImmutableStringReference("hasAdFreePermission: ")),
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    "Lo/jw1;",
                    "G",
                    emptyList(),
                    "Z",
                    publicStatic,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        1,
                        listOf(
                            ImmutableInstruction21c(Opcode.CONST_STRING, 0,
                                ImmutableStringReference("hasProfessionalPermission: ")),
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    "Lo/jw1;",
                    "H",
                    emptyList(),
                    "Z",
                    publicStatic,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        1,
                        listOf(
                            ImmutableInstruction21c(Opcode.CONST_STRING, 0,
                                ImmutableStringReference("hasRealAdFreePermission: ")),
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val adMobClass = ImmutableClassDef(
            "Lcom/mock/sample/ads/AdMobManager;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lcom/mock/sample/ads/AdMobManager;",
                    "inNoAd",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    "Lcom/mock/sample/ads/AdMobManager;",
                    "canRequestAds",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val themeClass = ImmutableClassDef(
            themeType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            listOf("CLASSIC", "OCEAN", "FOREST", "ROSE", "AMBER", "GRAPHITE", "TEAL",
                "INDIGO", "RUBY", "COCOA", "OLIVE", "SLATE").map { name ->
                ImmutableField(themeType, name, themeType, publicStaticFinal, null, emptySet(), null)
            },
            listOf(
                ImmutableMethod(
                    themeType,
                    "h",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 0,
                                ImmutableFieldReference(themeType, "CLASSIC", themeType)),
                            ImmutableInstruction11n(Opcode.CONST_4, 1, 1),
                            ImmutableInstruction11x(Opcode.RETURN, 1),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val tierClass = ImmutableClassDef(
            tierType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            listOf("NONE", "AD_FREE", "PROFESSIONAL").map { name ->
                ImmutableField(tierType, name, tierType, publicStaticFinal, null, emptySet(), null)
            },
            emptyList(),
        )

        val entitlementClass = ImmutableClassDef(
            entitlementType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                ImmutableField(entitlementType, "a", tierType, AccessFlags.PRIVATE.value, null, emptySet(), null),
                ImmutableField(entitlementType, "b", tierType, AccessFlags.PRIVATE.value, null, emptySet(), null),
                ImmutableField(entitlementType, "c", "Z", AccessFlags.PRIVATE.value, null, emptySet(), null),
            ),
            listOf(
                ImmutableMethod(
                    entitlementType,
                    "<init>",
                    listOf(
                        ImmutableMethodParameter(tierType, emptySet(), null),
                        ImmutableMethodParameter(tierType, emptySet(), null),
                        ImmutableMethodParameter("Z", emptySet(), null),
                    ),
                    "V",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val vipConfigClass = ImmutableClassDef(
            VIP_CONFIG_CLASS,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    VIP_CONFIG_CLASS,
                    "g",
                    emptyList(),
                    "V",
                    publicStatic,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        0,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val aiSourceClass = ImmutableClassDef(
            "Ltest/AiSource;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Ltest/AiSource;",
                    "q",
                    emptyList(),
                    entitlementType,
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        3,
                        listOf(
                            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0,
                                ImmutableTypeReference(entitlementType)),
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 1,
                                ImmutableFieldReference(tierType, "NONE", tierType)),
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 1,
                                ImmutableFieldReference(tierType, "AD_FREE", tierType)),
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 1,
                                ImmutableFieldReference(tierType, "PROFESSIONAL", tierType)),
                            ImmutableInstruction35c(
                                Opcode.INVOKE_STATIC,
                                0,
                                0,
                                0,
                                0,
                                0,
                                0,
                                ImmutableMethodReference(VIP_CONFIG_CLASS, "g", emptyList(), "V"),
                            ),
                            ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                            ImmutableInstruction35c(
                                Opcode.INVOKE_DIRECT,
                                4,
                                0,
                                1,
                                1,
                                2,
                                0,
                                ImmutableMethodReference(
                                    entitlementType,
                                    "<init>",
                                    listOf(tierType, tierType, "Z"),
                                    "V",
                                ),
                            ),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val inputOpcodes = Opcodes.forApi(34)
        val tmpIn = Files.createTempFile("test-new-in-", ".dex").toFile()
        val tmpOut = Files.createTempFile("test-new-out-", ".dex").toFile()
        try {
            DexFileFactory.writeDexFile(
                tmpIn.absolutePath,
                ImmutableDexFile(
                    inputOpcodes,
                    listOf(jw1Class, adMobClass, themeClass, tierClass, entitlementClass,
                        vipConfigClass, aiSourceClass),
                ),
            )
            val inputBytes = tmpIn.readBytes()
            val options = PayloadOptions(
                enableDisableAds = true,
                enableProFeatures = true,
                enableAiProfessional = true,
                enableThemes = true,
            )
            val result = patchDexBytes(inputBytes, options)
            assertEquals(
                setOf(
                    PayloadReplacement.AD_FREE_CHECK,
                    PayloadReplacement.PRO_CHECK,
                    PayloadReplacement.ADMOB_IN_NO_AD,
                    PayloadReplacement.ADMOB_CAN_REQUEST_ADS,
                    PayloadReplacement.AI_PROFESSIONAL,
                    PayloadReplacement.THEME_IS_LOCKED,
                ),
                result.matched,
            )
            validatePayloadMatches(result.matched, options)
            tmpOut.writeBytes(result.bytes)
            val reloaded = DexFileFactory.loadDexFile(tmpOut, null)
            val classes = reloaded.classes.associateBy { it.type }
            fun instructions(type: String, name: String) =
                classes.getValue(type).methods.first { it.name == name }.implementation!!.instructions.toList()

            val hInstrs = instructions("Lo/jw1;", "H")
            assertEquals(Opcode.CONST_4, hInstrs[0].opcode)
            assertEquals(1, (hInstrs[0] as NarrowLiteralInstruction).narrowLiteral)

            val inNoAdInstrs = instructions("Lcom/mock/sample/ads/AdMobManager;", "inNoAd")
            assertEquals(1, (inNoAdInstrs[0] as NarrowLiteralInstruction).narrowLiteral)
            val canRequestInstrs = instructions("Lcom/mock/sample/ads/AdMobManager;", "canRequestAds")
            assertEquals(0, (canRequestInstrs[0] as NarrowLiteralInstruction).narrowLiteral)

            val themeInstrs = instructions(themeType, "h")
            assertEquals(0, (themeInstrs[0] as NarrowLiteralInstruction).narrowLiteral)

            val aiMethod = classes.getValue("Ltest/AiSource;").methods.first { it.name == "q" }
            assertEquals(5, aiMethod.implementation!!.registerCount)
            val aiInstrs = instructions("Ltest/AiSource;", "q")
            assertEquals(
                entitlementType,
                ((aiInstrs[0] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    .reference as TypeReference).type,
            )
            val tierField = (aiInstrs[1] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                .reference as FieldReference
            assertEquals("PROFESSIONAL", tierField.name)
            assertEquals(tierType, tierField.type)
            val secondTierField = (aiInstrs[2] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                .reference as FieldReference
            assertEquals("PROFESSIONAL", secondTierField.name)
            assertEquals(0, (aiInstrs[3] as NarrowLiteralInstruction).narrowLiteral)
            val ctorInstruction = aiInstrs[4] as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
            assertEquals(4, ctorInstruction.registerCount)
            val ctor = (aiInstrs[4] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                .reference as MethodReference
            assertEquals("<init>", ctor.name)
            assertEquals(listOf(tierType, tierType, "Z"), ctor.parameterTypes)
            assertEquals(Opcode.RETURN_OBJECT, aiInstrs[5].opcode)
        } finally {
            tmpIn.delete()
            tmpOut.delete()
        }
    }
    @Test
    fun `patchDexBytes adds runtime flag wrappers and the Extra panel More-page row`() {
        val tierType = "Ltest/Tier;"
        val entitlementType = "Ltest/Entitlement;"
        val themeType = "Ltest/Theme;"
        val publicStatic = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        val publicStaticFinal = publicStatic or AccessFlags.FINAL.value
        val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value

        val jw1Class = ImmutableClassDef(
            "Lo/jw1;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf("hasProfessionalPermission: ", "hasRealAdFreePermission: ").mapIndexed { index, marker ->
                ImmutableMethod(
                    "Lo/jw1;",
                    if (index == 0) "G" else "H",
                    emptyList(),
                    "Z",
                    publicStatic,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        1,
                        listOf(
                            ImmutableInstruction21c(Opcode.CONST_STRING, 0,
                                ImmutableStringReference(marker)),
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                )
            },
        )

        val adMobClass = ImmutableClassDef(
            "Lcom/mock/sample/ads/AdMobManager;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lcom/mock/sample/ads/AdMobManager;",
                    "inNoAd",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    "Lcom/mock/sample/ads/AdMobManager;",
                    "canRequestAds",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        1,
                        listOf(
                            ImmutableInstruction35c(
                                Opcode.INVOKE_VIRTUAL,
                                1,
                                0,
                                0,
                                0,
                                0,
                                0,
                                ImmutableMethodReference("Ltest/Dep;", "value", emptyList(), "Z"),
                            ),
                            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val depClass = ImmutableClassDef(
            "Ltest/Dep;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Ltest/Dep;",
                    "value",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        1,
                        listOf(
                            ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val themeClass = ImmutableClassDef(
            themeType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            listOf("CLASSIC", "OCEAN", "FOREST", "ROSE", "AMBER", "GRAPHITE", "TEAL",
                "INDIGO", "RUBY", "COCOA", "OLIVE", "SLATE").map { name ->
                ImmutableField(themeType, name, themeType, publicStaticFinal, null, emptySet(), null)
            },
            listOf(
                ImmutableMethod(
                    themeType,
                    "h",
                    emptyList(),
                    "Z",
                    publicFinal,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 0,
                                ImmutableFieldReference(themeType, "CLASSIC", themeType)),
                            ImmutableInstruction11n(Opcode.CONST_4, 1, 1),
                            ImmutableInstruction11x(Opcode.RETURN, 1),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val tierClass = ImmutableClassDef(
            tierType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            listOf("NONE", "AD_FREE", "PROFESSIONAL").map { name ->
                ImmutableField(tierType, name, tierType, publicStaticFinal, null, emptySet(), null)
            },
            emptyList(),
        )

        val entitlementClass = ImmutableClassDef(
            entitlementType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                ImmutableField(entitlementType, "a", tierType, AccessFlags.PRIVATE.value, null, emptySet(), null),
                ImmutableField(entitlementType, "b", tierType, AccessFlags.PRIVATE.value, null, emptySet(), null),
                ImmutableField(entitlementType, "c", "Z", AccessFlags.PRIVATE.value, null, emptySet(), null),
            ),
            listOf(
                ImmutableMethod(
                    entitlementType,
                    "<init>",
                    listOf(
                        ImmutableMethodParameter(tierType, emptySet(), null),
                        ImmutableMethodParameter(tierType, emptySet(), null),
                        ImmutableMethodParameter("Z", emptySet(), null),
                    ),
                    "V",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val vipConfigClass = ImmutableClassDef(
            VIP_CONFIG_CLASS,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    VIP_CONFIG_CLASS,
                    "g",
                    emptyList(),
                    "V",
                    publicStatic,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        0,
                        listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val aiSourceClass = ImmutableClassDef(
            "Ltest/AiSource;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Ltest/AiSource;",
                    "q",
                    emptyList(),
                    entitlementType,
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        5,
                        listOf(
                            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0,
                                ImmutableTypeReference(entitlementType)),
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 1,
                                ImmutableFieldReference(tierType, "NONE", tierType)),
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 1,
                                ImmutableFieldReference(tierType, "AD_FREE", tierType)),
                            ImmutableInstruction21c(Opcode.SGET_OBJECT, 1,
                                ImmutableFieldReference(tierType, "PROFESSIONAL", tierType)),
                            ImmutableInstruction35c(
                                Opcode.INVOKE_STATIC,
                                0,
                                0,
                                0,
                                0,
                                0,
                                0,
                                ImmutableMethodReference(VIP_CONFIG_CLASS, "g", emptyList(), "V"),
                            ),
                            ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                            ImmutableInstruction35c(
                                Opcode.INVOKE_DIRECT,
                                4,
                                0,
                                1,
                                1,
                                2,
                                0,
                                ImmutableMethodReference(
                                    entitlementType,
                                    "<init>",
                                    listOf(tierType, tierType, "Z"),
                                    "V",
                                ),
                            ),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val ms7Class = ImmutableClassDef(
            "Lo/ms7;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            emptyList(),
        )
        val listType = "Ljava/util/ArrayList;"
        val qe7Class = ImmutableClassDef(
            "Lo/qe7;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(ImmutableField("Lo/qe7;", "d0", listType, AccessFlags.PUBLIC.value, null, emptySet(), null)),
            listOf(
                ImmutableMethod(
                    "Lo/qe7;",
                    "D0",
                    listOf(ImmutableMethodParameter("Lo/ms7;", emptySet(), null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        3,
                        listOf(
                            ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0,
                                ImmutableTypeReference(listType)),
                            ImmutableInstruction35c(
                                Opcode.INVOKE_DIRECT,
                                1,
                                0,
                                0,
                                0,
                                0,
                                0,
                                ImmutableMethodReference(listType, "<init>", emptyList(), "V"),
                            ),
                            ImmutableInstruction22c(
                                Opcode.IPUT_OBJECT,
                                0,
                                1,
                                ImmutableFieldReference("Lo/qe7;", "d0", listType),
                            ),
                            ImmutableInstruction10x(Opcode.RETURN_VOID),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val inputOpcodes = Opcodes.forApi(34)
        val tmpIn = Files.createTempFile("test-extra-in-", ".dex").toFile()
        val tmpOut = Files.createTempFile("test-extra-out-", ".dex").toFile()
        try {
            DexFileFactory.writeDexFile(
                tmpIn.absolutePath,
                ImmutableDexFile(
                    inputOpcodes,
                    listOf(jw1Class, adMobClass, depClass, themeClass, tierClass, entitlementClass,
                        vipConfigClass, aiSourceClass, ms7Class, qe7Class),
                ),
            )
            val options = PayloadOptions(enableExtraPanel = true)
            val result = patchDexBytes(tmpIn.readBytes(), options)
            assertEquals(
                setOf(
                    PayloadReplacement.AD_FREE_CHECK,
                    PayloadReplacement.PRO_CHECK,
                    PayloadReplacement.ADMOB_IN_NO_AD,
                    PayloadReplacement.ADMOB_CAN_REQUEST_ADS,
                    PayloadReplacement.AI_PROFESSIONAL,
                    PayloadReplacement.THEME_IS_LOCKED,
                    PayloadReplacement.EXTRA_MORE_ROW,
                ),
                result.matched,
            )
            validatePayloadMatches(result.matched, options)
            tmpOut.writeBytes(result.bytes)
            val reloaded = DexFileFactory.loadDexFile(tmpOut, null)
            val classes = reloaded.classes.associateBy { it.type }
            fun instructions(type: String, name: String) =
                classes.getValue(type).methods.first { it.name == name }.implementation!!.instructions.toList()
            fun fieldName(instruction: Any) =
                (instruction as ReferenceInstruction).reference as FieldReference

            val hInstrs = instructions("Lo/jw1;", "H")
            assertEquals(Opcode.SGET_BOOLEAN, hInstrs[0].opcode)
            assertEquals(
                Pair("Lme/toidicakhia/extension/httpmock/HttpMockExtraSettings;", "FLAG_BLOCK_ADS"),
                Pair(fieldName(hInstrs[0]).definingClass, fieldName(hInstrs[0]).name),
            )
            assertEquals(Opcode.IF_EQZ, hInstrs[1].opcode)
            assertEquals(1, (hInstrs[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.RETURN, hInstrs[3].opcode)
            assertEquals(Opcode.CONST_STRING, hInstrs[4].opcode)

            val gInstrs = instructions("Lo/jw1;", "G")
            assertEquals("FLAG_UNLOCK_FEATURES", fieldName(gInstrs[0]).name)
            assertEquals(1, (gInstrs[2] as NarrowLiteralInstruction).narrowLiteral)

            val inNoAdInstrs = instructions("Lcom/mock/sample/ads/AdMobManager;", "inNoAd")
            assertEquals("FLAG_BLOCK_ADS", fieldName(inNoAdInstrs[0]).name)
            assertEquals(1, (inNoAdInstrs[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.CONST_4, inNoAdInstrs[4].opcode)

            val canRequestMethod = classes.getValue("Lcom/mock/sample/ads/AdMobManager;")
                .methods.first { it.name == "canRequestAds" }
            assertEquals(2, canRequestMethod.implementation!!.registerCount)
            val canRequestInstrs = canRequestMethod.implementation!!.instructions.toList()
            assertEquals("FLAG_BLOCK_ADS", fieldName(canRequestInstrs[0]).name)
            assertEquals(0, (canRequestInstrs[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.INVOKE_VIRTUAL, canRequestInstrs[4].opcode)
            assertEquals(1, (canRequestInstrs[4] as FiveRegisterInstruction).registerC)
            assertEquals(1, (canRequestInstrs[5] as OneRegisterInstruction).registerA)

            val themeInstrs = instructions(themeType, "h")
            assertEquals("FLAG_UNLOCK_THEMES", fieldName(themeInstrs[0]).name)
            assertEquals(0, (themeInstrs[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.SGET_OBJECT, themeInstrs[4].opcode)

            val aiInstrs = instructions("Ltest/AiSource;", "q")
            assertEquals(16, aiInstrs.size)
            assertEquals("FLAG_AI_PROFESSIONAL", fieldName(aiInstrs[0]).name)
            assertEquals(Opcode.IF_EQZ, aiInstrs[1].opcode)
            assertEquals(entitlementType,
                ((aiInstrs[2] as ReferenceInstruction).reference as TypeReference).type)
            assertEquals("PROFESSIONAL", fieldName(aiInstrs[3]).name)
            assertEquals("PROFESSIONAL", fieldName(aiInstrs[4]).name)
            assertEquals(Opcode.CONST_4, aiInstrs[5].opcode)
            assertEquals(Opcode.INVOKE_DIRECT, aiInstrs[6].opcode)
            assertEquals(Opcode.RETURN_OBJECT, aiInstrs[7].opcode)
            assertEquals(Opcode.NEW_INSTANCE, aiInstrs[8].opcode)

            val d0Instrs = instructions("Lo/qe7;", "D0")
            assertEquals(Opcode.IPUT_OBJECT, d0Instrs[2].opcode)
            assertEquals("d0", fieldName(d0Instrs[2]).name)
            assertEquals(Opcode.INVOKE_STATIC, d0Instrs[3].opcode)
            assertEquals(
                "Lcom/mock/sample/extra/ExtraPanelAction;",
                ((d0Instrs[3] as ReferenceInstruction).reference as MethodReference).definingClass,
            )
            assertEquals(
                "append",
                ((d0Instrs[3] as ReferenceInstruction).reference as MethodReference).name,
            )

            val helper = classes.getValue("Lcom/mock/sample/extra/ExtraPanelAction;")
            assertEquals(listOf("<init>", "append", "invoke"), helper.methods.map { it.name })
            val invokeInstrs = helper.methods.first { it.name == "invoke" }.implementation!!.instructions.toList()
            assertEquals(Opcode.INVOKE_STATIC, invokeInstrs[0].opcode)
            assertEquals(
                "showCurrent",
                ((invokeInstrs[0] as ReferenceInstruction).reference as MethodReference).name,
            )
            assertEquals(
                emptyList<String>(),
                ((invokeInstrs[0] as ReferenceInstruction).reference as MethodReference).parameterTypes,
            )
            assertEquals(Opcode.SGET_OBJECT, invokeInstrs[1].opcode)
            assertEquals(Opcode.RETURN_OBJECT, invokeInstrs[2].opcode)
        } finally {
            tmpIn.delete()
            tmpOut.delete()
        }
    }
}
