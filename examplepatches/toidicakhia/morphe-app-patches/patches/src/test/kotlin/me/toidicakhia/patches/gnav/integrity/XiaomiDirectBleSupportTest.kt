package me.toidicakhia.patches.gnav.integrity

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction32x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutablePackedSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSparseSwitchPayload
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableSwitchElement
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import org.junit.jupiter.api.Test

class XiaomiDirectBleSupportTest {
    @Test
    fun `xiaomi direct ble fingerprints configure expected constraints and custom predicates`() {
        val dummyClass = ImmutableClassDef("Lfoo/Dummy;", AccessFlags.PUBLIC.value, "Ljava/lang/Object;", emptyList(),
            null, emptySet(), emptySet(), emptyList())
        val factoryReturnObjMethod = ImmutableMethod("Lfoo/Factory;", "create",
            listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)), "Lfoo/Handle;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, emptySet(), emptySet(), null)
        val factoryReturnBoolMethod = ImmutableMethod("Lfoo/Factory;", "check",
            listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)), "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, emptySet(), emptySet(), null)
        assertTrue(XiaomiTransportFactoryFingerprint.strings?.contains("broker:") == true)
        assertTrue(XiaomiTransportFactoryFingerprint.custom?.invoke(factoryReturnObjMethod, dummyClass) == true)
        assertFalse(XiaomiTransportFactoryFingerprint.custom?.invoke(factoryReturnBoolMethod, dummyClass) == true)

        assertEquals(listOf("XiaomiVelaConfig(watchPackageName=com.gnavigation.mobile, fallbackDeviceId="),
            XiaomiVelaConfigFingerprint.strings)
        assertEquals(listOf("XiaomiDirectBleConfig(watchPackageName=com.gnavigation.mobile, deviceAddress="),
            XiaomiDirectBleConfigFingerprint.strings)
        assertEquals(listOf("XIAOMI_COMMS_OWNER_REQUIRED"), XiaomiDirectTransportFingerprint.strings)
        assertEquals(listOf("xiaomi_direct_pairing", "log_only_v3_migration_done"),
            XiaomiDirectPairingStoreFingerprint.strings)
        assertEquals(listOf("XiaomiPairingProfile(address="), XiaomiPairingProfileFingerprint.strings)
        assertEquals(listOf(", nearbyWatchDeviceAddress=", ", xiaomiWatchDeviceId="),
            DeviceSettingsStateFingerprint.strings)

        val directConnect1Arg = ImmutableMethod("Lfoo/Direct;", "connect",
            listOf(ImmutableMethodParameter("Lfoo/Cont;", emptySet(), null)), "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value, emptySet(), emptySet(), null)
        val directConnect2Args = ImmutableMethod(
            "Lfoo/Direct;",
            "connect2",
            listOf(
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Lfoo/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            null,
        )
        assertTrue(XiaomiDirectTransportFingerprint.custom?.invoke(directConnect1Arg, dummyClass) == true)
        assertFalse(XiaomiDirectTransportFingerprint.custom?.invoke(directConnect2Args, dummyClass) == true)

        val testConnV27 = ImmutableMethod(
            "Lfoo/TestConn;",
            "test",
            listOf(
                ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Lfoo/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            null,
        )
        val testConnV28 = ImmutableMethod(
            "Lfoo/TestConn;",
            "test",
            listOf(
                ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Lfoo/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            null,
        )
        val testConnTooFew = ImmutableMethod(
            "Lfoo/TestConn;",
            "shortTest",
            listOf(
                ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Lfoo/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            null,
        )
        val testConnNonBool = ImmutableMethod(
            "Lfoo/TestConn;",
            "badTest",
            listOf(
                ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("I", emptySet(), null),
                ImmutableMethodParameter("Lfoo/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            null,
        )
        assertTrue(XiaomiTestConnectionFingerprint.custom?.invoke(testConnV27, dummyClass) == true)
        assertTrue(XiaomiTestConnectionFingerprint.custom?.invoke(testConnV28, dummyClass) == true)
        assertFalse(XiaomiTestConnectionFingerprint.custom?.invoke(testConnTooFew, dummyClass) == true)
        assertFalse(XiaomiTestConnectionFingerprint.custom?.invoke(testConnNonBool, dummyClass) == true)
    }

    @Test
    fun `resolveXiaomiDirectBleSymbolsFromClasses resolves obfuscated descriptors dynamically`() {
        val fixtures = buildSymbolFixtureClasses(savedAddressesViaHelper = false)
        val resolved = resolveXiaomiDirectBleSymbolsFromClasses(directTransportClass = fixtures.directTransportClass,
            directBleConfigClass = fixtures.directBleConfigClass, velaConfigClass = fixtures.velaConfigClass,
            pairingStoreClass = fixtures.pairingStoreClass,
            pairingProfileClass = fixtures.pairingProfileClass, settingsStateClass = fixtures.settingsStateClass)

        assertEquals("Lx/BleTr;", resolved.directTransportType)
        assertEquals("Lx/BleCfg;", resolved.directBleConfigType)
        assertEquals("Lx/VelaCfg;", resolved.velaConfigType)
        assertEquals("Lx/PairStore;", resolved.pairingStoreType)
        assertEquals("findAny", resolved.lookupProfileMethodName)
        assertEquals("findActive", resolved.activeLookupMethodName)
        assertEquals("Lx/Profile;", resolved.pairingProfileType)
        assertEquals("normMac", resolved.pairingProfileAddressFieldName)
        assertEquals("Lx/Settings;", resolved.settingsStateType)
        assertEquals("macField", resolved.settingsDeviceAddressFieldName)
        assertEquals("didField", resolved.settingsDeviceIdFieldName)
    }

    @Test
    fun `resolveXiaomiDirectBleSymbolsFromClasses resolves v2_8 helper addresses Set getter`() {
        val fixtures = buildSymbolFixtureClasses(savedAddressesViaHelper = true)
        val resolved = resolveXiaomiDirectBleSymbolsFromClasses(directTransportClass = fixtures.directTransportClass,
            directBleConfigClass = fixtures.directBleConfigClass, velaConfigClass = fixtures.velaConfigClass,
            pairingStoreClass = fixtures.pairingStoreClass,
            pairingProfileClass = fixtures.pairingProfileClass, settingsStateClass = fixtures.settingsStateClass)

        assertEquals("findAny", resolved.lookupProfileMethodName)
        assertEquals("findActive", resolved.activeLookupMethodName)
    }

    @Test
    fun `patchXiaomiDirectBleTransport injects direct ble branch, keeps fallback, and preserves switch target`() {
        val symbols = testSymbols()
        val xmsType = "Lx/XmsTr;"
        val method = buildTransportFactoryMethod(registerCount = 20, touchedBeforeBroker = 0..11,
            symbols = symbols, xmsType = xmsType)

        assertTrue(patchXiaomiDirectBleTransport(method, symbols))

        val insns = method.implementation!!.instructions

        // Verify settings.macField is loaded into v12 immediately before settings.didField (v1).
        val didIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).name == "didField"
        }
        assertTrue(didIdx >= 1)
        val addrLoad = insns[didIdx - 1]
        assertEquals(Opcode.IGET_OBJECT, addrLoad.opcode)
        val addrTwoReg = addrLoad as TwoRegisterInstruction
        assertEquals(12, addrTwoReg.registerA)
        assertEquals(1, addrTwoReg.registerB)
        val addrRef = (addrLoad as ReferenceInstruction).reference as FieldReference
        assertEquals(symbols.settingsStateType, addrRef.definingClass)
        assertEquals("macField", addrRef.name)

        // Verify packed-switch payload targets the replaced PairStore NEW_INSTANCE at the branch start.
        val switchIdx = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
        val payloadIdx = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH_PAYLOAD }
        assertTrue(switchIdx >= 0 && payloadIdx > switchIdx)

        val switchOffset = codeOffsetAt(insns, switchIdx)
        val payloadDelta = (insns[payloadIdx] as SwitchPayload).switchElements.single().offset
        val switchTargetOffset = switchOffset + payloadDelta

        val pairStoreIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                ((insn as ReferenceInstruction).reference as TypeReference).type == symbols.pairingStoreType
        }
        assertTrue(pairStoreIdx > switchIdx)
        assertEquals(switchTargetOffset, codeOffsetAt(insns, pairStoreIdx))

        // Verify PairStore.<init>(v0), PairStore.findAny(v12), move-result-object v3.
        val storeInit = (insns[pairStoreIdx + 1] as ReferenceInstruction).reference as MethodReference
        assertEquals(symbols.pairingStoreType, storeInit.definingClass)
        assertEquals("<init>", storeInit.name)
        assertEquals(listOf("Landroid/content/Context;"), storeInit.parameterTypes.map { it.toString() })

        val storeLookupInsn = insns[pairStoreIdx + 2] as FiveRegisterInstruction
        assertEquals(3, storeLookupInsn.registerC)
        assertEquals(12, storeLookupInsn.registerD)
        val storeLookupRef = (storeLookupInsn as ReferenceInstruction).reference as MethodReference
        assertEquals(symbols.pairingStoreType, storeLookupRef.definingClass)
        assertEquals("findAny", storeLookupRef.name)
        assertEquals(symbols.pairingProfileType, storeLookupRef.returnType)

        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[pairStoreIdx + 3].opcode)
        assertEquals(3, (insns[pairStoreIdx + 3] as OneRegisterInstruction).registerA)

        // Verify IF_EQZ v3 jumps to fallback XMS construction and GOTO skips fallback to NOP + existing GOTO.
        val ifEqzIdx = pairStoreIdx + 4
        assertEquals(Opcode.IF_EQZ, insns[ifEqzIdx].opcode)
        assertEquals(3, (insns[ifEqzIdx] as OneRegisterInstruction).registerA)
        val fallbackTargetOffset = codeOffsetAt(insns, ifEqzIdx) + (insns[ifEqzIdx] as OffsetInstruction).codeOffset

        val bleCfgRef = (insns[ifEqzIdx + 2] as ReferenceInstruction).reference as TypeReference
        assertEquals(symbols.directBleConfigType, bleCfgRef.type)
        val bleTrRef = (insns[ifEqzIdx + 4] as ReferenceInstruction).reference as TypeReference
        assertEquals(symbols.directTransportType, bleTrRef.type)
        val bleCtorRef = (insns[ifEqzIdx + 5] as ReferenceInstruction).reference as MethodReference
        assertEquals(symbols.directTransportType, bleCtorRef.definingClass)
        assertEquals(
            listOf("Landroid/content/Context;", symbols.directBleConfigType),
            bleCtorRef.parameterTypes.map { it.toString() },
        )

        val gotoDoneIdx = ifEqzIdx + 6
        assertEquals(Opcode.GOTO, insns[gotoDoneIdx].opcode)
        val doneOffset = codeOffsetAt(insns, gotoDoneIdx) + (insns[gotoDoneIdx] as OffsetInstruction).codeOffset

        val fallbackStartIdx = gotoDoneIdx + 1
        assertEquals(fallbackTargetOffset, codeOffsetAt(insns, fallbackStartIdx))
        assertEquals(xmsType, ((insns[fallbackStartIdx] as ReferenceInstruction).reference as TypeReference).type)
        assertEquals(symbols.velaConfigType,
            ((insns[fallbackStartIdx + 1] as ReferenceInstruction).reference as TypeReference).type)

        val doneNopIdx = fallbackStartIdx + 4
        assertEquals(Opcode.NOP, insns[doneNopIdx].opcode)
        assertEquals(doneOffset, codeOffsetAt(insns, doneNopIdx))
        assertEquals(Opcode.GOTO, insns[doneNopIdx + 1].opcode)
    }

    @Test
    fun `patchXiaomiDirectTransportPairStoreLookups rewrites direct transport active lookups to saved lookup`() {
        val symbols = testSymbols()
        val activeLookupRef = ImmutableMethodReference(symbols.pairingStoreType, symbols.activeLookupMethodName,
            listOf("Ljava/lang/String;"), symbols.pairingProfileType)
        val otherRef = ImmutableMethodReference(symbols.pairingStoreType, "unrelated", emptyList(), "Ljava/util/Set;")
        val methodF = ImmutableMethod(
            symbols.directTransportType,
            "f",
            emptyList(),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                3,
                listOf(
                    ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, otherRef),
                    ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, activeLookupRef),
                    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val methodX = ImmutableMethod(
            symbols.directTransportType,
            "x",
            emptyList(),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                3,
                listOf(
                    ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0, activeLookupRef),
                    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val methods = listOf(MutableMethod(methodF), MutableMethod(methodX))

        val rewritten = patchXiaomiDirectTransportPairStoreLookups(methods, symbols)
        assertEquals(2, rewritten)

        val rewrittenFInsns = methods.first { it.name == "f" }.implementation!!.instructions
        assertEquals("unrelated", ((rewrittenFInsns[0] as ReferenceInstruction).reference as MethodReference).name)
        assertEquals("findAny", ((rewrittenFInsns[1] as ReferenceInstruction).reference as MethodReference).name)
        val rewrittenXInsns = methods.first { it.name == "x" }.implementation!!.instructions
        assertEquals("findAny", ((rewrittenXInsns[0] as ReferenceInstruction).reference as MethodReference).name)
    }

    @Test
    fun `patchXiaomiDirectBleTransport reuses a dead local when all locals are touched before broker`() {
        val symbols = testSymbols()
        // registerCount = 13 -> localRegLimit = 12 (v0..v11), all touched before "broker:".
        val method = buildTransportFactoryMethod(registerCount = 13, touchedBeforeBroker = 0..11,
            symbols = symbols, xmsType = "Lx/XmsTr;")

        assertTrue(patchXiaomiDirectBleTransport(method, symbols))

        val insns = method.implementation!!.instructions
        val addrReg = insertedAddrReg(insns)
        assertTrue(addrReg in 0 until 12)
        assertTrue(addrReg !in setOf(0, 1, 3, 5))
        assertEquals(addrReg, lookupProfileReg(insns, symbols))
    }

    @Test
    fun `patchXiaomiDirectBleTransport skips a dead local that the fallback path overwrites before lookup`() {
        val symbols = testSymbols()
        // v2 is dead at the insertion point but the MOVE_RESULT overwrites it before the switch arm,
        // mirroring G Navigation 3.2 where the enum ordinal arrives in the lowest dead register.
        val method = buildTransportFactoryMethod(registerCount = 13, touchedBeforeBroker = 0..11,
            symbols = symbols, xmsType = "Lx/XmsTr;", clobberAfterDeviceId = 2)

        assertTrue(patchXiaomiDirectBleTransport(method, symbols))

        val insns = method.implementation!!.instructions
        val addrReg = insertedAddrReg(insns)
        assertTrue(addrReg in 0 until 12)
        assertTrue(addrReg != 2)
        assertTrue(addrReg !in setOf(0, 1, 3, 5))
        assertEquals(addrReg, lookupProfileReg(insns, symbols))
    }

    @Test
    fun `patchXiaomiDirectBleTransport fails fast when every local is live at the insertion point`() {
        val symbols = testSymbols()
        val method = buildTransportFactoryMethod(registerCount = 13, touchedBeforeBroker = 0..11,
            symbols = symbols, xmsType = "Lx/XmsTr;", readLocalsAfterDeviceId = true)

        assertFailsWith<PatchException> {
            patchXiaomiDirectBleTransport(method, symbols)
        }
    }

    @Test
    fun `patchXiaomiDirectWatchPageUri rewrites pages index to package name`() {
        val ctor = MutableMethod(
            ImmutableMethod(
                "Lx/DirectConfig;",
                "<init>",
                listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction22c(
                            Opcode.IPUT_OBJECT,
                            3,
                            2,
                            ImmutableFieldReference("Lx/DirectConfig;", "a", "Ljava/lang/String;"),
                        ),
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            3,
                            ImmutableStringReference("/pages/index"),
                        ),
                        ImmutableInstruction22c(
                            Opcode.IPUT_OBJECT,
                            3,
                            2,
                            ImmutableFieldReference("Lx/DirectConfig;", "b", "Ljava/lang/String;"),
                        ),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchXiaomiDirectWatchPageUri(ctor))
        val strings = ctor.implementation!!.instructions
            .filter { it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO }
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertEquals(listOf(GNAV_PACKAGE_NAME), strings)
    }

    @Test
    fun `patchXiaomiDirectWatchAppStatus returns WATCH_APP_INSTALLED when unchecked while preserving WATCH_APP_MISSING`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/Status;",
                "t",
                listOf(
                    ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter("Lx/ConnState;", emptySet(), null),
                ),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    3,
                    listOf(
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("WATCH_APP_INSTALLED")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("WATCH_APP_MISSING")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("WATCH_APP_UNVERIFIED")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchXiaomiDirectWatchAppStatus(method))
        val insns = method.implementation!!.instructions
        val missingIdx = insns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "WATCH_APP_MISSING"
        }
        assertTrue(missingIdx >= 0)
        assertEquals(Opcode.RETURN_OBJECT, insns[missingIdx + 1].opcode)
        val fallbackStr = ((insns[missingIdx + 2] as? ReferenceInstruction)?.reference as? StringReference)?.string
        assertEquals("WATCH_APP_INSTALLED", fallbackStr)
        assertEquals(Opcode.RETURN_OBJECT, insns[missingIdx + 3].opcode)
    }

    @Test
    fun `patchXiaomiDirectWatchAppStatus throws when fallback instruction is not WATCH_APP_UNVERIFIED`() {
        val wrongStringMethod = MutableMethod(
            ImmutableMethod(
                "Lx/Status;",
                "t",
                listOf(
                    ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter("Lx/ConnState;", emptySet(), null),
                ),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    3,
                    listOf(
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("WATCH_APP_MISSING")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("OTHER_STATUS")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        assertFailsWith<PatchException> { patchXiaomiDirectWatchAppStatus(wrongStringMethod) }

        val nonStringMethod = MutableMethod(
            ImmutableMethod(
                "Lx/Status;",
                "t",
                listOf(
                    ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter("Lx/ConnState;", emptySet(), null),
                ),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    3,
                    listOf(
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("WATCH_APP_MISSING")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ImmutableInstruction11n(Opcode.CONST_4, 1, 0),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        assertFailsWith<PatchException> { patchXiaomiDirectWatchAppStatus(nonStringMethod) }
    }

    @Test
    fun `patchXiaomiDirectWatchAppStatus preserves v3_0 silent-model branch between MISSING and UNVERIFIED`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/Status;",
                "t",
                listOf(
                    ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter("Lx/ConnState;", emptySet(), null),
                ),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    3,
                    listOf(
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("WATCH_APP_MISSING")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("WATCH_APP_UNKNOWN_SILENT_MODEL")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("WATCH_APP_UNVERIFIED")),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchXiaomiDirectWatchAppStatus(method))
        val strings = method.implementation!!.instructions
            .filter { it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO }
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertEquals(
            listOf("WATCH_APP_MISSING", "WATCH_APP_UNKNOWN_SILENT_MODEL", "WATCH_APP_INSTALLED"),
            strings,
        )
    }

    @Test
    fun `patchXiaomiDirectLaunchOnTestConnection injects async launch on v2_7 4-param layout without clobbering live registers`() {
        val symbols = testSymbols()
        val lifecycle = testLifecycle()
        val method = buildTestConnectionMethod(
            paramTypes = listOf(
                GNAV_MAIN_ACTIVITY_DESCRIPTOR,
                "Z",
                "Z",
                "Lx/Cont;",
            ),
            registerCount = 16,
            extraPreHelloInsn = false,
            includeIfNe = true,
        )

        assertTrue(patchXiaomiDirectLaunchOnTestConnection(method, symbols, lifecycle))
        assertInjectedLaunchBeforeHello(method = method, symbols = symbols, lifecycle = lifecycle,
            liveRegs = setOf(1, 2, 4, 5, 6), mainActivityReg = 2)
    }

    @Test
    fun `patchXiaomiDirectLaunchOnTestConnection injects async launch on v2_8 5-param layout with shifted continuation setup`() {
        val symbols = testSymbols()
        val lifecycle = testLifecycle()
        val method = buildTestConnectionMethod(
            paramTypes = listOf(
                GNAV_MAIN_ACTIVITY_DESCRIPTOR,
                "Z",
                "Z",
                "Z",
                "Lx/Cont;",
            ),
            registerCount = 17,
            extraPreHelloInsn = true,
            includeIfNe = true,
        )

        assertTrue(patchXiaomiDirectLaunchOnTestConnection(method, symbols, lifecycle))
        assertInjectedLaunchBeforeHello(method = method, symbols = symbols, lifecycle = lifecycle,
            liveRegs = setOf(1, 2, 4, 5, 6), mainActivityReg = 2)
    }

    @Test
    fun `patchXiaomiDirectLaunchOnTestConnection falls back to dead low parameter register on v3_1 10-reg 5-param layout`() {
        val getTransportRef = ImmutableMethodReference(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "getTransport",
            emptyList(), "Lx/Transport;")
        val helloRef = ImmutableMethodReference("Lx/TestConn;", "d",
            listOf(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "Z", "Lx/Cont;"), "Ljava/lang/Object;")
        // Models 3.1 Lyv4;->b (regs=10, ins=5): locals v0..v4 with {0, 1} live and [2, 3, 4] free;
        // p0(v5) & p1(v6) live at HELLO, p2(v7) used at callHelloIdx - 1, p3(v8) & p4(v9) dead at callHelloIdx.
        val insns = listOf<Instruction>(
            ImmutableInstruction12x(Opcode.MOVE_OBJECT, 0, 9),
            ImmutableInstruction11n(Opcode.CONST_4, 1, 1),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 5, 0, 0, 0, 0, getTransportRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
            ImmutableInstruction11n(Opcode.CONST_4, 7, 1),
            ImmutableInstruction22c(
                Opcode.IPUT,
                7,
                0,
                ImmutableFieldReference("Lx/Cont;", "label", "I"),
            ),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 5, 6, 0, 0, 0, helloRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
            ImmutableInstruction22t(Opcode.IF_NE, 2, 1, 3),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2),
        )
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/TestConn;",
                "b",
                listOf(
                    ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter("Z", emptySet(), null),
                    ImmutableMethodParameter("Z", emptySet(), null),
                    ImmutableMethodParameter("Z", emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(10, insns, emptyList(), emptyList()),
            ),
        )

        val symbols = testSymbols()
        val lifecycle = testLifecycle()
        assertTrue(patchXiaomiDirectLaunchOnTestConnection(method, symbols, lifecycle))
        assertInjectedLaunchBeforeHello(method = method, symbols = symbols, lifecycle = lifecycle,
            liveRegs = setOf(0, 1, 5, 6, 7), mainActivityReg = 5)

        val patchedInsns = method.implementation!!.instructions
        val helloIdx = patchedInsns.indexOfLast { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == "Lx/TestConn;" && ref.name == "d"
        }
        val launchCall = patchedInsns[helloIdx - 2] as FiveRegisterInstruction
        // invoke-static {rTransport, rFlag, rFlag, rCoroutine, rConst}, coroutineLaunchMethodRef
        assertEquals(
            listOf(2, 3, 4, 8),
            listOf(launchCall.registerC, launchCall.registerD, launchCall.registerF, launchCall.registerG),
        )
    }

    @Test
    fun `patchXiaomiDirectLaunchOnTestConnection throws when IF_NE is missing after HELLO call`() {
        val method = buildTestConnectionMethod(
            paramTypes = listOf(
                GNAV_MAIN_ACTIVITY_DESCRIPTOR,
                "Z",
                "Z",
                "Lx/Cont;",
            ),
            registerCount = 16,
            extraPreHelloInsn = false,
            includeIfNe = false,
        )

        assertFailsWith<PatchException> {
            patchXiaomiDirectLaunchOnTestConnection(method, testSymbols(), testLifecycle())
        }
    }

    @Test
    fun `patchXiaomiDirectLaunchOnTestConnection throws when fewer than 4 free registers below 16 exist`() {
        // registerCount = 8 with 4 params -> localLimit = 4 (v0..v3), params = v4..v7;
        // live regs {1, 2, 4, 5, 6} leave only locals=[0, 3] and params=[7] (3 < 4).
        val method = buildTestConnectionMethod(
            paramTypes = listOf(
                GNAV_MAIN_ACTIVITY_DESCRIPTOR,
                "Z",
                "Z",
                "Lx/Cont;",
            ),
            registerCount = 8,
            extraPreHelloInsn = false,
            includeIfNe = true,
        )

        assertFailsWith<PatchException> {
            patchXiaomiDirectLaunchOnTestConnection(method, testSymbols(), testLifecycle())
        }
    }

    @Test
    fun `patchXiaomiDirectLaunchOnTestConnection throws when MainActivity register is 16 or higher`() {
        val getTransportRef = ImmutableMethodReference(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "getTransport",
            emptyList(), "Lx/Transport;")
        val helloRef = ImmutableMethodReference("Lx/TestConn;", "d",
            listOf(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "Z", "Lx/Cont;"), "Ljava/lang/Object;")
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/TestConn;",
                "test",
                listOf(
                    ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter("Z", emptySet(), null),
                    ImmutableMethodParameter("Z", emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    24,
                    listOf(
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getTransportRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                        ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 16, 3, helloRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                        ImmutableInstruction22t(Opcode.IF_NE, 0, 1, 2),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertFailsWith<PatchException> {
            patchXiaomiDirectLaunchOnTestConnection(method, testSymbols(), testLifecycle())
        }
    }

    @Test
    fun `patchXiaomiDirectLaunchOnTestConnection avoids resumed local read far after HELLO call`() {
        val getTransportRef = ImmutableMethodReference(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "getTransport",
            emptyList(), "Lx/Transport;")
        val helloRef = ImmutableMethodReference("Lx/TestConn;", "d",
            listOf(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "Z", "Lx/Cont;"), "Ljava/lang/Object;")
        val insns = mutableListOf<Instruction>(
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getTransportRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction11n(Opcode.CONST_4, 3, 1),
            ImmutableInstruction22c(
                Opcode.IPUT,
                6,
                5,
                ImmutableFieldReference("Lx/Cont;", "label", "I"),
            ),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 2, 4, 5, 0, 0, helloRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction22t(Opcode.IF_NE, 0, 1, 3),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
        )
        // Push the resumed-local read > 10 instructions past callHelloIdx.
        repeat(10) { insns.add(ImmutableInstruction10x(Opcode.NOP)) }
        insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3))

        val method = MutableMethod(
            ImmutableMethod(
                "Lx/TestConn;",
                "test",
                listOf(
                    ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                    ImmutableMethodParameter("Z", emptySet(), null),
                    ImmutableMethodParameter("Z", emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(16, insns, emptyList(), emptyList()),
            ),
        )

        val symbols = testSymbols()
        val lifecycle = testLifecycle()
        assertTrue(patchXiaomiDirectLaunchOnTestConnection(method, symbols, lifecycle))
        assertInjectedLaunchBeforeHello(method = method, symbols = symbols, lifecycle = lifecycle,
            liveRegs = setOf(1, 2, 3, 4, 5, 6), mainActivityReg = 2)
    }

    @Test
    fun `patchXiaomiDirectSppAutoReclaim guards intentional disconnect and adds collector auto-reclaim`() {
        val lifecycle = testLifecycle()
        val disconnectMethod = buildDisconnectMethod(clobberNullBetween = false)
        val collectorMethod = MutableMethod(
            ImmutableMethod(
                "Lx/Collector;",
                "d",
                listOf(
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            1,
                            1,
                            ImmutableFieldReference("Lx/Collector;", "b", "Lx/Direct;"),
                        ),
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            3,
                            1,
                            ImmutableFieldReference("Lx/Direct;", "h", "Lx/Flow;"),
                        ),
                        ImmutableInstruction21c(
                            Opcode.SGET_OBJECT,
                            1,
                            ImmutableFieldReference("Lx/Unavailable;", "a", "Lx/Unavailable;"),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                        ImmutableInstruction35c(
                            Opcode.INVOKE_VIRTUAL,
                            3,
                            3,
                            2,
                            1,
                            0,
                            0,
                            ImmutableMethodReference(
                                "Lx/Flow;",
                                "k",
                                listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                                "Z",
                            ),
                        ),
                        ImmutableInstruction21c(
                            Opcode.SGET_OBJECT,
                            1,
                            ImmutableFieldReference("Lkotlin/Unit;", "INSTANCE", "Lkotlin/Unit;"),
                        ),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchXiaomiDirectSppAutoReclaim(disconnectMethod, collectorMethod, lifecycle))

        val discFlowCalls = disconnectMethod.implementation!!.instructions.count { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lx/Flow;" && ref.name == "k"
        }
        assertEquals(2, discFlowCalls, "Intentional disconnect should mark unavailable before session close")

        val colInsns = collectorMethod.implementation!!.instructions
        assertTrue(
            colInsns.any { it.opcode == Opcode.MOVE_OBJECT && (it as TwoRegisterInstruction).registerA == 0 },
            "Collector should save Direct transport reference into free v0 register",
        )
        assertTrue(
            colInsns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Lx/Launch;" && ref.name == "t"
            },
            "Collector should launch reconnect coroutine on unexpected disconnect",
        )
    }

    @Test
    fun `patchXiaomiDirectSppAutoReclaim picks v1 when v0 is clobbered between getDirect and stateFlowSet`() {
        val lifecycle = testLifecycle()
        val disconnectMethod = buildDisconnectMethod(clobberNullBetween = false)
        // registerCount = 5 with 2 params + this -> localUpper = 2 (v0, v1); v0 is clobbered before stateFlowSet.
        val collectorMethod = MutableMethod(
            ImmutableMethod(
                "Lx/Collector;",
                "d",
                listOf(
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    5,
                    listOf(
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            2,
                            2,
                            ImmutableFieldReference("Lx/Collector;", "b", "Lx/Direct;"),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 0, 1),
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            4,
                            2,
                            ImmutableFieldReference("Lx/Direct;", "h", "Lx/Flow;"),
                        ),
                        ImmutableInstruction21c(
                            Opcode.SGET_OBJECT,
                            2,
                            ImmutableFieldReference("Lx/Unavailable;", "a", "Lx/Unavailable;"),
                        ),
                        ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
                        ImmutableInstruction35c(
                            Opcode.INVOKE_VIRTUAL,
                            3,
                            4,
                            3,
                            2,
                            0,
                            0,
                            ImmutableMethodReference(
                                "Lx/Flow;",
                                "k",
                                listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                                "Z",
                            ),
                        ),
                        ImmutableInstruction21c(
                            Opcode.SGET_OBJECT,
                            2,
                            ImmutableFieldReference("Lkotlin/Unit;", "INSTANCE", "Lkotlin/Unit;"),
                        ),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchXiaomiDirectSppAutoReclaim(disconnectMethod, collectorMethod, lifecycle))

        val colInsns = collectorMethod.implementation!!.instructions
        val saveMove = colInsns.firstOrNull { it.opcode == Opcode.MOVE_OBJECT } as? TwoRegisterInstruction
        assertNotNull(saveMove, "Collector should inject move-object to preserve Direct transport")
        assertEquals(1, saveMove.registerA, "saveReg must skip clobbered v0 and pick v1")
        assertEquals(2, saveMove.registerB)
    }

    @Test
    fun `patchXiaomiDirectSppAutoReclaim throws when null register is written between clearProof and stateFlowSet`() {
        val disconnectMethod = buildDisconnectMethod(clobberNullBetween = true)
        val collectorMethod = MutableMethod(
            ImmutableMethod(
                "Lx/Collector;",
                "d",
                listOf(
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    4,
                    listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertFailsWith<PatchException> {
            patchXiaomiDirectSppAutoReclaim(disconnectMethod, collectorMethod, testLifecycle())
        }
    }

    @Test
    fun `patchXiaomiDirectSppAutoReclaim throws when disconnect switchReg is live after clearProof`() {
        val disconnectMethod = buildDisconnectMethod(clobberNullBetween = false, returnSwitchReg = true)
        val collectorMethod = buildCollectorMethod(colNullInitLiteral = 0, returnStateReg = false)
        assertFailsWith<PatchException> {
            patchXiaomiDirectSppAutoReclaim(disconnectMethod, collectorMethod, testLifecycle())
        }
    }

    @Test
    fun `patchXiaomiDirectSppAutoReclaim throws when collector stateReg is returned after stateFlowSet`() {
        val disconnectMethod = buildDisconnectMethod(clobberNullBetween = false)
        val collectorMethod = buildCollectorMethod(colNullInitLiteral = 0, returnStateReg = true)
        assertFailsWith<PatchException> {
            patchXiaomiDirectSppAutoReclaim(disconnectMethod, collectorMethod, testLifecycle())
        }
    }

    @Test
    fun `patchXiaomiDirectSppAutoReclaim throws when colNullReg is not initialized to zero`() {
        val disconnectMethod = buildDisconnectMethod(clobberNullBetween = false)
        val collectorMethod = buildCollectorMethod(colNullInitLiteral = 1, returnStateReg = false)
        assertFailsWith<PatchException> {
            patchXiaomiDirectSppAutoReclaim(disconnectMethod, collectorMethod, testLifecycle())
        }
    }

    @Test
    fun `matchMainActivityLaunchCoroutine resolves SPARSE_SWITCH case with another switch present`() {
        val coroType = "Lx/MainCoro;"
        val transportType = "Lx/Transport;"
        val insns = mutableListOf<Instruction>()
        insns.add(
            ImmutableInstruction22c(
                Opcode.IGET_BYTE,
                0,
                2,
                ImmutableFieldReference(coroType, "tag", "B"),
            ),
        )
        val outerSwitchIdx = insns.size
        insns.add(ImmutableInstruction31t(Opcode.SPARSE_SWITCH, 0, 0)) // patched below

        val case14Idx = insns.size
        insns.add(
            ImmutableInstruction35c(
                Opcode.INVOKE_INTERFACE,
                2,
                1,
                2,
                0,
                0,
                0,
                ImmutableMethodReference(transportType, "launchWear", listOf("Lx/Cont;"), "Ljava/lang/Object;"),
            ),
        )
        insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1))

        val case20Idx = insns.size
        val innerSwitchIdx = insns.size
        insns.add(ImmutableInstruction31t(Opcode.PACKED_SWITCH, 1, 0)) // patched below
        val innerCase0Idx = insns.size
        insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1))

        val outerPayloadIdx = insns.size
        val outerSwitchOffset = insns.take(outerSwitchIdx).sumOf { it.codeUnits }
        val case14Offset = insns.take(case14Idx).sumOf { it.codeUnits }
        val case20Offset = insns.take(case20Idx).sumOf { it.codeUnits }
        val innerSwitchOffset = insns.take(innerSwitchIdx).sumOf { it.codeUnits }
        val innerCase0Offset = insns.take(innerCase0Idx).sumOf { it.codeUnits }
        val outerPayloadOffset = insns.take(outerPayloadIdx).sumOf { it.codeUnits }

        insns[outerSwitchIdx] = ImmutableInstruction31t(Opcode.SPARSE_SWITCH, 0, outerPayloadOffset - outerSwitchOffset)
        insns.add(
            ImmutableSparseSwitchPayload(
                listOf(
                    ImmutableSwitchElement(14, case14Offset - outerSwitchOffset),
                    ImmutableSwitchElement(20, case20Offset - outerSwitchOffset),
                ),
            ),
        )
        val innerPayloadOffset = insns.sumOf { it.codeUnits }
        insns[innerSwitchIdx] = ImmutableInstruction31t(Opcode.PACKED_SWITCH, 1, innerPayloadOffset - innerSwitchOffset)
        insns.add(
            ImmutablePackedSwitchPayload(
                listOf(ImmutableSwitchElement(0, innerCase0Offset - innerSwitchOffset)),
            ),
        )

        val coroClass = ImmutableClassDef(
            coroType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                ImmutableField(
                    coroType,
                    "main",
                    GNAV_MAIN_ACTIVITY_DESCRIPTOR,
                    AccessFlags.PUBLIC.value,
                    null,
                    emptySet(),
                    emptySet(),
                ),
            ),
            listOf(
                ImmutableMethod(
                    coroType,
                    "<init>",
                    listOf(
                        ImmutableMethodParameter(GNAV_MAIN_ACTIVITY_DESCRIPTOR, emptySet(), null),
                        ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                        ImmutableMethodParameter("B", emptySet(), null),
                    ),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                    emptySet(),
                    emptySet(),
                    null,
                ),
                ImmutableMethod(
                    coroType,
                    "invokeSuspend",
                    listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
                    "Ljava/lang/Object;",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(4, insns, emptyList(), emptyList()),
                ),
            ),
        )

        val matched = matchMainActivityLaunchCoroutine(coroClass, transportType, "launchWear")
        assertEquals(Triple(coroType, "$coroType-><init>(${GNAV_MAIN_ACTIVITY_DESCRIPTOR}Lx/Cont;B)V", 14), matched)
    }

    @Test
    fun `findDirectCoroutineLaunchInit resolves primary constructor across delegating constructors and rejects ambiguous matches`() {
        val directType = "Lx/Direct;"
        val launchRef = ImmutableMethodReference(
            "Lx/Launch;",
            "t",
            listOf("Lx/Scope;", "Lx/Ctx;", "Lx/Start;", "Lx/Block;", "I"),
            "Lx/Job;",
        )
        val primaryInitRef = ImmutableMethodReference(
            directType,
            "<init>",
            listOf("Landroid/content/Context;", "Lx/Cfg;", "Lx/Auth;", "Lx/Store;", "Z"),
            "V",
        )
        val scopeFieldRef = ImmutableFieldReference(directType, "f", "Lx/Scope;")

        val forwarding2ArgInit = ImmutableMethod(
            directType,
            "<init>",
            listOf(
                ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
                ImmutableMethodParameter("Lx/Cfg;", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                8,
                listOf(
                    ImmutableInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 2, 6, primaryInitRef),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val forwarding3ArgInit = ImmutableMethod(
            directType,
            "<init>",
            listOf(
                ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
                ImmutableMethodParameter("Lx/Cfg;", emptySet(), null),
                ImmutableMethodParameter("Lx/Auth;", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                8,
                listOf(
                    ImmutableInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 2, 6, primaryInitRef),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val primary5ArgInit = ImmutableMethod(
            directType,
            "<init>",
            listOf(
                ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
                ImmutableMethodParameter("Lx/Cfg;", emptySet(), null),
                ImmutableMethodParameter("Lx/Auth;", emptySet(), null),
                ImmutableMethodParameter("Lx/Store;", emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                12,
                listOf(
                    ImmutableInstruction22c(Opcode.IPUT_OBJECT, 6, 0, scopeFieldRef),
                    ImmutableInstruction35c(Opcode.INVOKE_STATIC, 5, 6, 7, 8, 9, 10, launchRef),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        )

        val multiCtorDirectClass = ImmutableClassDef(
            directType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            listOf("Lx/Transport;"),
            null,
            emptySet(),
            emptySet(),
            listOf(forwarding2ArgInit, forwarding3ArgInit, primary5ArgInit),
        )

        val multiMatch = findDirectCoroutineLaunchInit(multiCtorDirectClass)
        assertEquals(1, multiMatch.launchInsnIdx)
        assertEquals(Opcode.INVOKE_STATIC, multiMatch.launchInsn.opcode)
        assertEquals(launchRef, multiMatch.launchRef)
        assertEquals(Opcode.IPUT_OBJECT, multiMatch.initInsns[0].opcode)

        val single2ArgWithLaunch = ImmutableMethod(
            directType,
            "<init>",
            listOf(
                ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
                ImmutableMethodParameter("Lx/Cfg;", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                8,
                listOf(
                    ImmutableInstruction22c(Opcode.IPUT_OBJECT, 2, 0, scopeFieldRef),
                    ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, 2, 5, launchRef),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val singleCtorClass = ImmutableClassDef(
            directType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            listOf("Lx/Transport;"),
            null,
            emptySet(),
            emptySet(),
            listOf(single2ArgWithLaunch),
        )

        val singleMatch = findDirectCoroutineLaunchInit(singleCtorClass)
        assertEquals(1, singleMatch.launchInsnIdx)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, singleMatch.launchInsn.opcode)
        assertEquals(launchRef, singleMatch.launchRef)

        val noLaunchClass = ImmutableClassDef(
            directType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            listOf("Lx/Transport;"),
            null,
            emptySet(),
            emptySet(),
            listOf(forwarding2ArgInit),
        )
        assertFailsWith<PatchException> { findDirectCoroutineLaunchInit(noLaunchClass) }

        val duplicateLaunchClass = ImmutableClassDef(
            directType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            listOf("Lx/Transport;"),
            null,
            emptySet(),
            emptySet(),
            listOf(single2ArgWithLaunch, primary5ArgInit),
        )
        assertFailsWith<PatchException> { findDirectCoroutineLaunchInit(duplicateLaunchClass) }
    }

    private data class SymbolFixtureClasses(val directTransportClass: ImmutableClassDef,
        val directBleConfigClass: ImmutableClassDef, val velaConfigClass: ImmutableClassDef,
        val pairingStoreClass: ImmutableClassDef,
        val pairingProfileClass: ImmutableClassDef, val settingsStateClass: ImmutableClassDef)

    private fun buildSymbolFixtureClasses(savedAddressesViaHelper: Boolean): SymbolFixtureClasses {
        val velaType = "Lx/VelaCfg;"
        val bleCfgType = "Lx/BleCfg;"
        val bleTrType = "Lx/BleTr;"
        val storeType = "Lx/PairStore;"
        val profileType = "Lx/Profile;"
        val settingsType = "Lx/Settings;"

        val velaClass = ImmutableClassDef(
            velaType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptySet(),
            listOf(
                ImmutableMethod(
                    velaType,
                    "<init>",
                    listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                    emptySet(),
                    emptySet(),
                    null,
                ),
            ),
        )
        val bleCfgClass = ImmutableClassDef(
            bleCfgType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptySet(),
            listOf(
                ImmutableMethod(
                    bleCfgType,
                    "<init>",
                    listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                    emptySet(),
                    emptySet(),
                    null,
                ),
            ),
        )
        val bleTrClass = ImmutableClassDef(
            bleTrType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptySet(),
            listOf(
                ImmutableMethod(
                    bleTrType,
                    "<init>",
                    listOf(
                        ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
                        ImmutableMethodParameter(bleCfgType, emptySet(), null),
                    ),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                    emptySet(),
                    emptySet(),
                    null,
                ),
            ),
        )
        val profileCtor = ImmutableMethod(
            profileType,
            "<init>",
            listOf(
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                4,
                listOf(
                    ImmutableInstruction22c(
                        Opcode.IPUT_OBJECT,
                        1,
                        0,
                        ImmutableFieldReference(profileType, "rawAddr", "Ljava/lang/String;"),
                    ),
                    ImmutableInstruction21c(
                        Opcode.CONST_STRING,
                        2,
                        ImmutableStringReference("XIAOMI_BLE_ADDRESS_INVALID"),
                    ),
                    ImmutableInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        2,
                        1,
                        2,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            "Ljava/lang/String;",
                            "toUpperCase",
                            listOf("Ljava/util/Locale;"),
                            "Ljava/lang/String;",
                        ),
                    ),
                    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
                    ImmutableInstruction22c(
                        Opcode.IPUT_OBJECT,
                        1,
                        0,
                        ImmutableFieldReference(profileType, "normMac", "Ljava/lang/String;"),
                    ),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val profileClass = ImmutableClassDef(profileType, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", emptyList(),
            null, emptySet(), emptySet(), listOf(profileCtor))

        val storeMethods = mutableListOf(
            ImmutableMethod(
                storeType,
                "<init>",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                null,
            ),
            ImmutableMethod(
                storeType,
                "activeSet",
                emptyList(),
                "Ljava/util/Set;",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    2,
                    listOf(
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            0,
                            ImmutableStringReference("active_addresses"),
                        ),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
            ImmutableMethod(
                storeType,
                "findActive",
                listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                profileType,
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    3,
                    listOf(
                        ImmutableInstruction35c(
                            Opcode.INVOKE_VIRTUAL,
                            1,
                            2,
                            0,
                            0,
                            0,
                            0,
                            ImmutableMethodReference(storeType, "activeSet", emptyList(), "Ljava/util/Set;"),
                        ),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        if (savedAddressesViaHelper) {
            storeMethods.add(
                ImmutableMethod(
                    storeType,
                    "savedSet",
                    emptyList(),
                    "Ljava/util/Set;",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(
                            ImmutableInstruction21c(
                                Opcode.CONST_STRING,
                                0,
                                ImmutableStringReference("addresses"),
                            ),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            )
            storeMethods.add(
                ImmutableMethod(
                    storeType,
                    "findAny",
                    listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                    profileType,
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        3,
                        listOf(
                            ImmutableInstruction35c(
                                Opcode.INVOKE_VIRTUAL,
                                1,
                                2,
                                0,
                                0,
                                0,
                                0,
                                ImmutableMethodReference(storeType, "savedSet", emptyList(), "Ljava/util/Set;"),
                            ),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            )
        } else {
            storeMethods.add(
                ImmutableMethod(
                    storeType,
                    "findAny",
                    listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                    profileType,
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        3,
                        listOf(
                            ImmutableInstruction21c(
                                Opcode.CONST_STRING,
                                0,
                                ImmutableStringReference("addresses"),
                            ),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            )
        }

        val storeClass = ImmutableClassDef(storeType, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", emptyList(), null,
            emptySet(), emptySet(), storeMethods)
        val settingsClass = ImmutableClassDef(
            settingsType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptySet(),
            listOf(
                ImmutableMethod(
                    settingsType,
                    "toString",
                    emptyList(),
                    "Ljava/lang/String;",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        3,
                        listOf(
                            ImmutableInstruction21c(
                                Opcode.CONST_STRING,
                                0,
                                ImmutableStringReference(", nearbyWatchDeviceAddress="),
                            ),
                            ImmutableInstruction21c(
                                Opcode.CONST_STRING,
                                1,
                                ImmutableStringReference(", nearbyWatchDeviceName="),
                            ),
                            ImmutableInstruction22c(
                                Opcode.IGET_OBJECT,
                                1,
                                2,
                                ImmutableFieldReference(settingsType, "macField", "Ljava/lang/String;"),
                            ),
                            ImmutableInstruction22c(
                                Opcode.IGET_OBJECT,
                                1,
                                2,
                                ImmutableFieldReference(settingsType, "nameField", "Ljava/lang/String;"),
                            ),
                            ImmutableInstruction21c(
                                Opcode.CONST_STRING,
                                0,
                                ImmutableStringReference(", xiaomiWatchDeviceId="),
                            ),
                            ImmutableInstruction22c(
                                Opcode.IGET_OBJECT,
                                1,
                                2,
                                ImmutableFieldReference(settingsType, "didField", "Ljava/lang/String;"),
                            ),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        return SymbolFixtureClasses(directTransportClass = bleTrClass, directBleConfigClass = bleCfgClass,
            velaConfigClass = velaClass, pairingStoreClass = storeClass,
            pairingProfileClass = profileClass, settingsStateClass = settingsClass)
    }

    private fun testSymbols() = XiaomiDirectBleSymbols(directTransportType = "Lx/BleTr;",
        directBleConfigType = "Lx/BleCfg;", velaConfigType = "Lx/VelaCfg;", pairingStoreType = "Lx/PairStore;",
        lookupProfileMethodName = "findAny", activeLookupMethodName = "findActive", pairingProfileType = "Lx/Profile;",
        pairingProfileAddressFieldName = "normMac", settingsStateType = "Lx/Settings;",
        settingsDeviceAddressFieldName = "macField", settingsDeviceIdFieldName = "didField")

    private fun testLifecycle() = XiaomiDirectLifecycleSymbols(transportInterfaceType = "Lx/Transport;",
        directScopeFieldRef = "Lx/Direct;->f:Lx/Scope;",
        coroutineLaunchMethodRef = "Lx/Launch;->t(Lx/Scope;Lx/Ctx;Lx/Start;Lx/Block;I)Lx/Job;",
        directCoroutineType = "Lx/DirectCoro;", directCoroutineInitRef = "Lx/DirectCoro;-><init>(Lx/Direct;Lx/Cont;B)V",
        directConnectCaseByte = 2, directDisconnectMethodName = "a", clearProofMethodName = "E",
        stateFlowFieldRef = "Lx/Direct;->h:Lx/Flow;",
        stateFlowSetMethodRef = "Lx/Flow;->k(Ljava/lang/Object;Ljava/lang/Object;)Z",
        unavailableStateFieldRef = "Lx/Unavailable;->a:Lx/Unavailable;", sessionCollectorType = "Lx/Collector;",
        launchWatchCoroutineType = "Lx/MainCoro;",
        launchWatchCoroutineInitRef = "Lx/MainCoro;-><init>(${GNAV_MAIN_ACTIVITY_DESCRIPTOR}Lx/Cont;B)V",
        launchWatchCoroutineCaseByte = 14)

    private fun buildTestConnectionMethod(paramTypes: List<String>, registerCount: Int,
        extraPreHelloInsn: Boolean, includeIfNe: Boolean): MutableMethod {
        val getTransportRef = ImmutableMethodReference(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "getTransport",
            emptyList(), "Lx/Transport;")
        val helloRef = ImmutableMethodReference("Lx/TestConn;", "d",
            listOf(GNAV_MAIN_ACTIVITY_DESCRIPTOR, "Z", "Lx/Cont;"), "Ljava/lang/Object;")
        val insns = mutableListOf<Instruction>(
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, getTransportRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction11n(Opcode.CONST_4, 7, 0),
            ImmutableInstruction22c(
                Opcode.IPUT_OBJECT,
                7,
                5,
                ImmutableFieldReference("Lx/Cont;", "d", "Ljava/lang/Object;"),
            ),
        )
        if (extraPreHelloInsn) {
            // Simulates v2.8 where cont.d = null shifted to callHelloIdx - 5.
            insns.add(ImmutableInstruction10x(Opcode.NOP))
        }
        insns.add(ImmutableInstruction10x(Opcode.NOP))
        insns.add(ImmutableInstruction10x(Opcode.NOP))
        insns.add(
            ImmutableInstruction22c(
                Opcode.IPUT,
                6,
                5,
                ImmutableFieldReference("Lx/Cont;", "label", "I"),
            ),
        )
        insns.add(ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 2, 4, 5, 0, 0, helloRef))
        insns.add(ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0))
        if (includeIfNe) {
            insns.add(ImmutableInstruction22t(Opcode.IF_NE, 0, 1, 2))
            insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1))
        }
        insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))

        return MutableMethod(
            ImmutableMethod(
                "Lx/TestConn;",
                "test",
                paramTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(registerCount, insns, emptyList(), emptyList()),
            ),
        )
    }

    private fun assertInjectedLaunchBeforeHello(method: MutableMethod, symbols: XiaomiDirectBleSymbols,
        lifecycle: XiaomiDirectLifecycleSymbols, liveRegs: Set<Int>, mainActivityReg: Int) {
        val insns = method.implementation!!.instructions
        val helloIdx = insns.indexOfLast { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == "Lx/TestConn;" && ref.name == "d"
        }
        assertTrue(helloIdx >= 13, "Expected injected launch sequence before HELLO call")

        val base = helloIdx - 13
        val getTrInsn = insns[base] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[base].opcode)
        assertEquals(mainActivityReg, getTrInsn.registerC)

        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[base + 1].opcode)
        val rTransport = (insns[base + 1] as OneRegisterInstruction).registerA

        assertEquals(Opcode.INSTANCE_OF, insns[base + 2].opcode)
        val instanceOf = insns[base + 2] as TwoRegisterInstruction
        val rFlag = instanceOf.registerA
        assertEquals(rTransport, instanceOf.registerB)
        assertEquals(symbols.directTransportType, ((insns[base + 2] as ReferenceInstruction).reference as TypeReference).type)

        assertEquals(Opcode.IF_EQZ, insns[base + 3].opcode)
        assertEquals(rFlag, (insns[base + 3] as OneRegisterInstruction).registerA)
        val skipTargetOffset = codeOffsetAt(insns, base + 3) + (insns[base + 3] as OffsetInstruction).codeOffset
        assertEquals(Opcode.NOP, insns[base + 12].opcode)
        assertEquals(skipTargetOffset, codeOffsetAt(insns, base + 12))

        assertEquals(Opcode.CHECK_CAST, insns[base + 4].opcode)
        assertEquals(Opcode.IGET_OBJECT, insns[base + 5].opcode)

        assertEquals(Opcode.NEW_INSTANCE, insns[base + 6].opcode)
        val rCoroutine = (insns[base + 6] as OneRegisterInstruction).registerA
        assertEquals(lifecycle.launchWatchCoroutineType,
            ((insns[base + 6] as ReferenceInstruction).reference as TypeReference).type)

        // rFlag is zeroed inside the branch and passed as the null Continuation/Context/Start argument.
        assertEquals(Opcode.CONST_4, insns[base + 7].opcode)
        assertEquals(rFlag, (insns[base + 7] as OneRegisterInstruction).registerA)
        assertEquals(0, (insns[base + 7] as NarrowLiteralInstruction).narrowLiteral)

        assertEquals(Opcode.CONST_16, insns[base + 8].opcode)
        val rConst = (insns[base + 8] as OneRegisterInstruction).registerA
        assertEquals(lifecycle.launchWatchCoroutineCaseByte, (insns[base + 8] as NarrowLiteralInstruction).narrowLiteral)

        assertEquals(Opcode.INVOKE_DIRECT, insns[base + 9].opcode)
        val coroInit = insns[base + 9] as FiveRegisterInstruction
        assertEquals(listOf(rCoroutine, mainActivityReg, rFlag, rConst), listOf(coroInit.registerC, coroInit.registerD, coroInit.registerE, coroInit.registerF))

        assertEquals(Opcode.CONST_4, insns[base + 10].opcode)
        assertEquals(rConst, (insns[base + 10] as OneRegisterInstruction).registerA)
        assertEquals(3, (insns[base + 10] as NarrowLiteralInstruction).narrowLiteral)

        assertEquals(Opcode.INVOKE_STATIC, insns[base + 11].opcode)
        val launchCall = insns[base + 11] as FiveRegisterInstruction
        assertEquals(
            listOf(rTransport, rFlag, rFlag, rCoroutine, rConst),
            listOf(launchCall.registerC, launchCall.registerD, launchCall.registerE, launchCall.registerF, launchCall.registerG),
        )

        val scratchRegs = setOf(rTransport, rFlag, rCoroutine, rConst)
        assertEquals(4, scratchRegs.size, "All 4 scratch registers must be distinct")
        assertTrue(scratchRegs.all { it in 0 until 16 }, "All scratch registers must be < 16")
        assertTrue(scratchRegs.intersect(liveRegs).isEmpty(), "Scratch registers $scratchRegs must not clobber live regs $liveRegs")
    }

    private fun buildDisconnectMethod(clobberNullBetween: Boolean, returnSwitchReg: Boolean = false): MutableMethod {
        val insns = mutableListOf<Instruction>(
            ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
            ImmutableInstruction11n(Opcode.CONST_4, 4, 1),
            ImmutableInstruction22t(Opcode.IF_NE, 2, 4, 2),
            ImmutableInstruction35c(
                Opcode.INVOKE_VIRTUAL,
                1,
                5,
                0,
                0,
                0,
                0,
                ImmutableMethodReference("Lx/Direct;", "E", emptyList(), "V"),
            ),
            ImmutableInstruction22c(
                Opcode.IGET_OBJECT,
                6,
                5,
                ImmutableFieldReference("Lx/Direct;", "e", "Lx/Session;"),
            ),
        )
        if (clobberNullBetween) {
            insns.add(ImmutableInstruction11n(Opcode.CONST_4, 3, 1))
        }
        insns.add(
            ImmutableInstruction22c(
                Opcode.IGET_OBJECT,
                5,
                5,
                ImmutableFieldReference("Lx/Direct;", "h", "Lx/Flow;"),
            ),
        )
        insns.add(
            ImmutableInstruction21c(
                Opcode.SGET_OBJECT,
                6,
                ImmutableFieldReference("Lx/Unavailable;", "a", "Lx/Unavailable;"),
            ),
        )
        insns.add(
            ImmutableInstruction35c(
                Opcode.INVOKE_VIRTUAL,
                3,
                5,
                3,
                6,
                0,
                0,
                ImmutableMethodReference(
                    "Lx/Flow;",
                    "k",
                    listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                    "Z",
                ),
            ),
        )
        insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, if (returnSwitchReg) 2 else 5))

        return MutableMethod(
            ImmutableMethod(
                "Lx/Direct;",
                "a",
                listOf(ImmutableMethodParameter("Lx/Cont;", emptySet(), null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(7, insns, emptyList(), emptyList()),
            ),
        )
    }

    private fun buildCollectorMethod(colNullInitLiteral: Int, returnStateReg: Boolean): MutableMethod {
        val insns = mutableListOf<Instruction>(
            ImmutableInstruction22c(
                Opcode.IGET_OBJECT,
                1,
                1,
                ImmutableFieldReference("Lx/Collector;", "b", "Lx/Direct;"),
            ),
            ImmutableInstruction22c(
                Opcode.IGET_OBJECT,
                3,
                1,
                ImmutableFieldReference("Lx/Direct;", "h", "Lx/Flow;"),
            ),
            ImmutableInstruction21c(
                Opcode.SGET_OBJECT,
                1,
                ImmutableFieldReference("Lx/Unavailable;", "a", "Lx/Unavailable;"),
            ),
            ImmutableInstruction11n(Opcode.CONST_4, 2, colNullInitLiteral),
            ImmutableInstruction35c(
                Opcode.INVOKE_VIRTUAL,
                3,
                3,
                2,
                1,
                0,
                0,
                ImmutableMethodReference(
                    "Lx/Flow;",
                    "k",
                    listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                    "Z",
                ),
            ),
        )
        if (!returnStateReg) {
            insns.add(
                ImmutableInstruction21c(
                    Opcode.SGET_OBJECT,
                    1,
                    ImmutableFieldReference("Lkotlin/Unit;", "INSTANCE", "Lkotlin/Unit;"),
                ),
            )
        }
        insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1))
        return MutableMethod(
            ImmutableMethod(
                "Lx/Collector;",
                "d",
                listOf(
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(4, insns, emptyList(), emptyList()),
            ),
        )
    }

    private fun codeOffsetAt(insns: List<Instruction>, targetIdx: Int): Int {
        var offset = 0
        for (i in 0 until targetIdx) {
            offset += insns[i].codeUnits
        }
        return offset
    }

    private fun buildTransportFactoryMethod(registerCount: Int, touchedBeforeBroker: IntRange,
        symbols: XiaomiDirectBleSymbols, xmsType: String, readLocalsAfterDeviceId: Boolean = false,
        clobberAfterDeviceId: Int? = null): MutableMethod {
        val insns = mutableListOf<Instruction>()
        val paramReg = registerCount - 1
        insns.add(ImmutableInstruction32x(Opcode.MOVE_OBJECT_16, 0, paramReg))
        for (reg in touchedBeforeBroker) {
            if (reg !in setOf(0, 1, 3, 5)) {
                insns.add(ImmutableInstruction11n(Opcode.CONST_4, reg, 0))
            }
        }
        insns.add(
            ImmutableInstruction22c(
                Opcode.IGET_OBJECT,
                1,
                1,
                ImmutableFieldReference(symbols.settingsStateType, symbols.settingsDeviceIdFieldName, "Ljava/lang/String;"),
            ),
        )
        if (clobberAfterDeviceId != null) {
            insns.add(ImmutableInstruction11x(Opcode.MOVE_RESULT, clobberAfterDeviceId))
        }
        if (readLocalsAfterDeviceId) {
            for (reg in 0 until registerCount - 1) {
                insns.add(ImmutableInstruction12x(Opcode.MOVE, 0, reg))
            }
        }
        val switchIdx = insns.size
        insns.add(ImmutableInstruction31t(Opcode.PACKED_SWITCH, 4, 0)) // patched below once offsets are known

        val wp9Idx = insns.size
        insns.add(ImmutableInstruction21c(Opcode.NEW_INSTANCE, 3, ImmutableTypeReference(xmsType)))
        insns.add(ImmutableInstruction21c(Opcode.NEW_INSTANCE, 5, ImmutableTypeReference(symbols.velaConfigType)))
        insns.add(
            ImmutableInstruction35c(
                Opcode.INVOKE_DIRECT,
                2,
                5,
                1,
                0,
                0,
                0,
                ImmutableMethodReference(symbols.velaConfigType, "<init>", listOf("Ljava/lang/String;"), "V"),
            ),
        )
        insns.add(
            ImmutableInstruction35c(
                Opcode.INVOKE_DIRECT,
                3,
                3,
                0,
                5,
                0,
                0,
                ImmutableMethodReference(
                    xmsType,
                    "<init>",
                    listOf("Landroid/content/Context;", symbols.velaConfigType),
                    "V",
                ),
            ),
        )
        val gotoMergeIdx = insns.size
        insns.add(ImmutableInstruction10t(Opcode.GOTO, 0)) // patched below

        val mergeIdx = insns.size
        insns.add(ImmutableInstruction32x(Opcode.MOVE_OBJECT_16, 6, 3))
        insns.add(ImmutableInstruction21c(Opcode.CONST_STRING, 7, ImmutableStringReference("broker:")))
        insns.add(ImmutableInstruction21s(Opcode.CONST_WIDE_16, 12.coerceAtMost(registerCount - 2), 300))
        insns.add(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 3))

        val payloadIdx = insns.size
        val switchOffset = insns.take(switchIdx).sumOf { it.codeUnits }
        val wp9Offset = insns.take(wp9Idx).sumOf { it.codeUnits }
        val gotoMergeOffset = insns.take(gotoMergeIdx).sumOf { it.codeUnits }
        val mergeOffset = insns.take(mergeIdx).sumOf { it.codeUnits }
        val payloadOffset = insns.take(payloadIdx).sumOf { it.codeUnits }

        insns[switchIdx] = ImmutableInstruction31t(Opcode.PACKED_SWITCH, 4, payloadOffset - switchOffset)
        insns[gotoMergeIdx] = ImmutableInstruction10t(Opcode.GOTO, mergeOffset - gotoMergeOffset)
        insns.add(
            ImmutablePackedSwitchPayload(
                listOf(ImmutableSwitchElement(1, wp9Offset - switchOffset)),
            ),
        )

        return MutableMethod(
            ImmutableMethod(
                "Lx/Factory;",
                "create",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "Lx/Handle;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(registerCount, insns, emptyList(), emptyList()),
            ),
        )
    }

    private fun insertedAddrReg(insns: List<Instruction>): Int {
        val didIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).name == "didField"
        }
        assertTrue(didIdx >= 1)
        val addrLoad = insns[didIdx - 1]
        assertEquals(Opcode.IGET_OBJECT, addrLoad.opcode)
        val field = (addrLoad as ReferenceInstruction).reference as FieldReference
        assertEquals("macField", field.name)
        return (addrLoad as TwoRegisterInstruction).registerA
    }

    private fun lookupProfileReg(insns: List<Instruction>, symbols: XiaomiDirectBleSymbols): Int {
        val storeIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                ((insn as ReferenceInstruction).reference as TypeReference).type == symbols.pairingStoreType
        }
        assertTrue(storeIdx >= 0)
        val lookup = insns[storeIdx + 2] as FiveRegisterInstruction
        val lookupRef = (lookup as ReferenceInstruction).reference as MethodReference
        assertEquals(symbols.pairingStoreType, lookupRef.definingClass)
        assertEquals(symbols.lookupProfileMethodName, lookupRef.name)
        return lookup.registerD
    }
}
