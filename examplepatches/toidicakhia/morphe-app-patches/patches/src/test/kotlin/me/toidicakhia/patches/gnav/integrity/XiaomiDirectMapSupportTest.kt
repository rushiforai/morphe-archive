package me.toidicakhia.patches.gnav.integrity

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class XiaomiDirectMapSupportTest {
    private val protoMsg = "Lcom/gnavigation/mobile/core/model/ProtocolMessage;"

    private fun sampleMapSymbols() = XiaomiDirectMapSymbols(directTransportType = "Lx/DirectTr;",
        velaTransportType = "Lx/VelaTr;", velaConfigType = "Lx/VelaCfg;", mapControllerType = "Lx/MapCtrl;",
        mapLauncherClassType = "Lx/Launcher;", mapLauncherMethodName = "L", hostType = "Lx/Host;",
        hostInitRef = "Lx/Host;-><init>(Ljava/lang/String;Ljava/lang/String;Z)V", failureType = "Lx/Fail;",
        failureInitRef = "Lx/Fail;-><init>(Ljava/lang/Throwable;)V", exceptionType = "Lx/Ex;",
        exceptionInitRef = "Lx/Ex;-><init>(Ljava/lang/String;Z)V", stateFlowType = "Lx/Flow;",
        stateFlowSetMethodRef = "Lx/Flow;->k(Ljava/lang/Object;Ljava/lang/Object;)Z",
        connectedStateFieldRef = "Lx/Connected;->a:Lx/Connected;",
        directContextFieldRef = "Lx/DirectTr;->c:Landroid/content/Context;",
        directStateFlowFieldRef = "Lx/DirectTr;->h:Lx/Flow;",
        directReadonlyStateFlowFieldRef = "Lx/DirectTr;->p:Lx/RoFlow;",
        directSharedFlowFieldRef = "Lx/DirectTr;->i:Lx/SharedFlow;", directMutexFieldRef = "Lx/DirectTr;->k:Lx/Mutex;",
        mutexIsLockedMethodRef = "Lx/Mutex;->d()Z", directProfileFieldRef = "Lx/DirectTr;->l:Lx/Profile;",
        profileDeviceIdFieldRef = "Lx/Profile;->d:Ljava/lang/String;", directSendMethodName = "n",
        directSendMethodRef = "Lx/DirectTr;->n(${protoMsg}Lx/Cont;)Ljava/lang/Object;", directConnectMethodName = "x",
        directLaunchMethodRef = "Lx/DirectTr;->e(Lx/Cont;)Ljava/lang/Object;", velaStateFlowFieldName = "d",
        velaStateFlowFieldRef = "Lx/VelaTr;->d:Lx/Flow;", velaReadonlyStateFlowFieldName = "J",
        velaReadonlyStateFlowFieldRef = "Lx/VelaTr;->J:Lx/RoFlow;", velaSharedFlowFieldNames = listOf("e", "K"),
        velaSharedFlowFieldRefs = listOf("Lx/VelaTr;->e:Lx/SharedFlow;", "Lx/VelaTr;->K:Lx/SharedFlow;"),
        velaHostFieldRef = "Lx/VelaTr;->y:Lx/Host;", velaDeviceIdFieldRef = "Lx/VelaTr;->A:Ljava/lang/String;",
        velaConnectedAtFieldRef = "Lx/VelaTr;->p:J",
        velaGenAtomicFieldRef = "Lx/VelaTr;->w:Ljava/util/concurrent/atomic/AtomicLong;",
        velaRecordNavMethodRef = "Lx/VelaTr;->J(${protoMsg}J)V", velaSendMethodName = "n",
        velaSendTileMethodName = "b0", velaLaunchInternalMethodName = "N",
        controllerTransportFieldRef = "Lx/MapCtrl;->a:Lx/VelaTr;", controllerCachedVersionMethodName = "b",
        controllerVersionMethodName = "q", controllerReadyMethodName = "e")

    @Test
    fun `patchXiaomiDirectVelaTransportProxy strips ACC_FINAL, adds delegate field, and redirects send, tile, and launch`() {
        val sym = sampleMapSymbols()
        val finalFieldFlags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
        val velaClass = MutableClass(
            ImmutableClassDef(
                sym.velaTransportType,
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                listOf(
                    ImmutableField(sym.velaTransportType, "d", "Lx/Flow;", finalFieldFlags, null, emptySet(), emptySet()),
                    ImmutableField(sym.velaTransportType, "J", "Lx/RoFlow;", finalFieldFlags, null, emptySet(), emptySet()),
                    ImmutableField(sym.velaTransportType, "e", "Lx/SharedFlow;", finalFieldFlags, null, emptySet(), emptySet()),
                    ImmutableField(sym.velaTransportType, "K", "Lx/SharedFlow;", finalFieldFlags, null, emptySet(), emptySet()),
                ),
                listOf(
                    ImmutableMethod(
                        sym.velaTransportType,
                        "n",
                        listOf(
                            ImmutableMethodParameter(protoMsg, emptySet(), null),
                            ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                        ),
                        "Ljava/lang/Object;",
                        AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        ImmutableMethodImplementation(10, listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), emptyList(), emptyList()),
                    ),
                    ImmutableMethod(
                        sym.velaTransportType,
                        "b0",
                        listOf(
                            ImmutableMethodParameter(protoMsg, emptySet(), null),
                            ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                        ),
                        "Ljava/lang/Object;",
                        AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        ImmutableMethodImplementation(9, listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), emptyList(), emptyList()),
                    ),
                    ImmutableMethod(
                        sym.velaTransportType,
                        "N",
                        listOf(
                            ImmutableMethodParameter("Lx/Fn0;", emptySet(), null),
                            ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                        ),
                        "Ljava/lang/Object;",
                        AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        ImmutableMethodImplementation(16, listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), emptyList(), emptyList()),
                    ),
                ),
            ),
        )

        // Pre-initialize MutableClass.instanceFields before patching to verify new fields are written to DEX.
        assertEquals(4, velaClass.instanceFields.size)

        assertTrue(patchXiaomiDirectVelaTransportProxy(velaClass, sym))

        for (name in listOf("d", "J", "e", "K")) {
            val f = assertNotNull(velaClass.fields.find { it.name == name })
            assertFalse(AccessFlags.FINAL.isSet(f.accessFlags), "Field $name must have ACC_FINAL stripped")
            val instF = assertNotNull(velaClass.instanceFields.find { it.name == name })
            assertFalse(AccessFlags.FINAL.isSet(instF.accessFlags), "instanceFields $name must have ACC_FINAL stripped")
        }
        val delegate = assertNotNull(velaClass.fields.find { it.name == "gnavDirectDelegate" })
        assertEquals(sym.directTransportType, delegate.type)
        assertNotNull(velaClass.instanceFields.find { it.name == "gnavDirectDelegate" && it.type == sym.directTransportType })

        val tileMethod = velaClass.methods.single { it.name == "b0" }
        val tileStrings = tileMethod.implementation!!.instructions
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertEquals(listOf("WATCH_OFFLINE", "VELA_MAP_YIELD"), tileStrings)
        assertTrue(
            tileMethod.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                    mr.definingClass == sym.directTransportType && mr.name == "n"
                } == true
            },
        )

        val launchMethod = velaClass.methods.single { it.name == "N" }
        assertTrue(
            launchMethod.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                    mr.definingClass == sym.directTransportType && mr.name == "e"
                } == true
            },
        )
    }

    @Test
    fun `patchXiaomiDirectTransportMapHooks adds proxy helpers and hooks connect and both send success sites`() {
        val sym = sampleMapSymbols()
        val connectMethod = ImmutableMethod(
            sym.directTransportType,
            "x",
            listOf(ImmutableMethodParameter("Lx/Cont;", emptySet(), null)),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                18,
                listOf(
                    ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 1, 16),
                    ImmutableInstruction21c(
                        Opcode.SGET_OBJECT,
                        2,
                        ImmutableFieldReference("Lx/Connected;", "a", "Lx/Connected;"),
                    ),
                    ImmutableInstruction22c(
                        Opcode.IGET_OBJECT,
                        0,
                        1,
                        ImmutableFieldReference(sym.directTransportType, "h", "Lx/Flow;"),
                    ),
                    ImmutableInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        3,
                        0,
                        13,
                        2,
                        0,
                        0,
                        ImmutableMethodReference("Lx/Flow;", "k", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Z"),
                    ),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val sendMethod = ImmutableMethod(
            sym.directTransportType,
            "n",
            listOf(
                ImmutableMethodParameter(protoMsg, emptySet(), null),
                ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                22,
                listOf(
                    ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 1, 19),
                    ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference("Lx/Receipt;")),
                    ImmutableInstruction22c(
                        Opcode.IGET_OBJECT,
                        0,
                        5,
                        ImmutableFieldReference(protoMsg, "b", "Ljava/lang/String;"),
                    ),
                    ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference("Lx/Receipt;")),
                    ImmutableInstruction22c(
                        Opcode.IGET_OBJECT,
                        1,
                        2,
                        ImmutableFieldReference(protoMsg, "b", "Ljava/lang/String;"),
                    ),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val directClass = MutableClass(
            ImmutableClassDef(
                sym.directTransportType,
                AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(connectMethod, sendMethod),
            ),
        )

        // Pre-initialize MutableClass.instanceFields before patching to mirror resolveXiaomiDirectMapSymbols order.
        assertTrue(directClass.instanceFields.isEmpty())

        assertTrue(patchXiaomiDirectTransportMapHooks(directClass, sym))

        val proxyField = assertNotNull(directClass.fields.find { it.name == "gnavMapProxy" && it.type == sym.velaTransportType })
        assertTrue(AccessFlags.VOLATILE.isSet(proxyField.accessFlags), "gnavMapProxy must be volatile in fields")
        val proxyInstanceField = assertNotNull(directClass.instanceFields.find { it.name == "gnavMapProxy" && it.type == sym.velaTransportType })
        assertTrue(AccessFlags.VOLATILE.isSet(proxyInstanceField.accessFlags), "gnavMapProxy must be volatile in instanceFields")

        val getProxyMethod = assertNotNull(directClass.methods.find { it.name == "gnavGetOrCreateMapProxy" })
        val proxyImpl = assertNotNull(getProxyMethod.implementation)
        val proxyInsns = proxyImpl.instructions.toList()
        assertEquals(1, proxyInsns.count { it.opcode == Opcode.MONITOR_ENTER })
        assertEquals(2, proxyInsns.count { it.opcode == Opcode.MONITOR_EXIT })
        assertEquals(1, proxyInsns.count { it.opcode == Opcode.MOVE_EXCEPTION })
        assertEquals(1, proxyInsns.count { it.opcode == Opcode.THROW })

        fun codeOffsetOf(index: Int): Int = proxyInsns.take(index).sumOf { it.codeUnits }
        val monitorEnterIdx = proxyInsns.indexOfFirst { it.opcode == Opcode.MONITOR_ENTER }
        val firstMonitorExitIdx = proxyInsns.indexOfFirst { it.opcode == Opcode.MONITOR_EXIT }
        val moveExceptionIdx = proxyInsns.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
        val tryBlock = proxyImpl.tryBlocks.single()
        val handler = tryBlock.exceptionHandlers.single()
        assertEquals(null, handler.exceptionType)
        assertEquals(codeOffsetOf(monitorEnterIdx + 1), tryBlock.startCodeAddress)
        assertEquals(codeOffsetOf(firstMonitorExitIdx), tryBlock.startCodeAddress + tryBlock.codeUnitCount)
        assertEquals(codeOffsetOf(moveExceptionIdx), handler.handlerCodeAddress)

        assertNotNull(directClass.methods.find { it.name == "gnavOnDirectConnected" })
        assertNotNull(directClass.methods.find { it.name == "gnavOnDirectSent" })

        val patchedConnect = directClass.methods.single { it.name == "x" }
        val connHooks = patchedConnect.implementation!!.instructions.filter {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "gnavOnDirectConnected"
        }
        assertEquals(1, connHooks.size)
        assertEquals(1, (connHooks[0] as FiveRegisterInstruction).registerC)

        val patchedSend = directClass.methods.single { it.name == "n" }
        val sendInsns = patchedSend.implementation!!.instructions.toList()
        val sentHookIndices = sendInsns.indices.filter { idx ->
            ((sendInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "gnavOnDirectSent"
        }
        assertEquals(2, sentHookIndices.size)

        val reload0 = sendInsns[sentHookIndices[0] - 1]
        assertEquals(Opcode.MOVE_OBJECT_FROM16, reload0.opcode)
        assertEquals(1, (reload0 as TwoRegisterInstruction).registerA)
        assertEquals(19, reload0.registerB)
        val hook0 = sendInsns[sentHookIndices[0]] as FiveRegisterInstruction
        assertEquals(listOf(1, 5), listOf(hook0.registerC, hook0.registerD))

        val reload1 = sendInsns[sentHookIndices[1] - 1]
        assertEquals(Opcode.MOVE_OBJECT_FROM16, reload1.opcode)
        assertEquals(0, (reload1 as TwoRegisterInstruction).registerA)
        assertEquals(19, reload1.registerB)
        val hook1 = sendInsns[sentHookIndices[1]] as FiveRegisterInstruction
        assertEquals(listOf(0, 2), listOf(hook1.registerC, hook1.registerD))
    }

    @Test
    fun `patchXiaomiDirectTransportMapHooks inserts connect hook after MOVE_RESULT following Flow_k`() {
        val sym = sampleMapSymbols()
        val connectMethod = ImmutableMethod(
            sym.directTransportType,
            "x",
            listOf(ImmutableMethodParameter("Lx/Cont;", emptySet(), null)),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                18,
                listOf(
                    ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 1, 16),
                    ImmutableInstruction21c(
                        Opcode.SGET_OBJECT,
                        2,
                        ImmutableFieldReference("Lx/Connected;", "a", "Lx/Connected;"),
                    ),
                    ImmutableInstruction22c(
                        Opcode.IGET_OBJECT,
                        0,
                        1,
                        ImmutableFieldReference(sym.directTransportType, "h", "Lx/Flow;"),
                    ),
                    ImmutableInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        3,
                        0,
                        13,
                        2,
                        0,
                        0,
                        ImmutableMethodReference("Lx/Flow;", "k", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Z"),
                    ),
                    ImmutableInstruction11x(Opcode.MOVE_RESULT, 3),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val sendMethod = ImmutableMethod(
            sym.directTransportType,
            "n",
            listOf(
                ImmutableMethodParameter(protoMsg, emptySet(), null),
                ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                22,
                listOf(
                    ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 1, 19),
                    ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference("Lx/Receipt;")),
                    ImmutableInstruction22c(
                        Opcode.IGET_OBJECT,
                        0,
                        5,
                        ImmutableFieldReference(protoMsg, "b", "Ljava/lang/String;"),
                    ),
                    ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference("Lx/Receipt;")),
                    ImmutableInstruction22c(
                        Opcode.IGET_OBJECT,
                        1,
                        2,
                        ImmutableFieldReference(protoMsg, "b", "Ljava/lang/String;"),
                    ),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val directClass = MutableClass(
            ImmutableClassDef(
                sym.directTransportType,
                AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(connectMethod, sendMethod),
            ),
        )

        assertTrue(patchXiaomiDirectTransportMapHooks(directClass, sym))

        val connInsns = directClass.methods.single { it.name == "x" }.implementation!!.instructions.toList()
        val flowCallIdx = connInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                mr.definingClass == "Lx/Flow;" && mr.name == "k"
            } == true
        }
        assertTrue(flowCallIdx >= 0)
        assertEquals(Opcode.MOVE_RESULT, connInsns[flowCallIdx + 1].opcode)
        val hookRef = (connInsns[flowCallIdx + 2] as? ReferenceInstruction)?.reference as? MethodReference
        assertEquals("gnavOnDirectConnected", hookRef?.name)
    }

    @Test
    fun `patchXiaomiDirectTransportMapHooks throws when p0 is overwritten in direct sendMethod`() {
        val sym = sampleMapSymbols()
        fun buildDirectClass(clobberInsn: Instruction): MutableClass {
            val connectMethod = ImmutableMethod(
                sym.directTransportType,
                "x",
                listOf(ImmutableMethodParameter("Lx/Cont;", emptySet(), null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    18,
                    listOf(
                        ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 1, 16),
                        ImmutableInstruction21c(
                            Opcode.SGET_OBJECT,
                            2,
                            ImmutableFieldReference("Lx/Connected;", "a", "Lx/Connected;"),
                        ),
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            0,
                            1,
                            ImmutableFieldReference(sym.directTransportType, "h", "Lx/Flow;"),
                        ),
                        ImmutableInstruction35c(
                            Opcode.INVOKE_VIRTUAL,
                            3,
                            0,
                            13,
                            2,
                            0,
                            0,
                            ImmutableMethodReference("Lx/Flow;", "k", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "Z"),
                        ),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            )
            val sendMethod = ImmutableMethod(
                sym.directTransportType,
                "n",
                listOf(
                    ImmutableMethodParameter(protoMsg, emptySet(), null),
                    ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    22,
                    listOf(
                        ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 1, 19),
                        clobberInsn,
                        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference("Lx/Receipt;")),
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            0,
                            5,
                            ImmutableFieldReference(protoMsg, "b", "Ljava/lang/String;"),
                        ),
                        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference("Lx/Receipt;")),
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            1,
                            2,
                            ImmutableFieldReference(protoMsg, "b", "Ljava/lang/String;"),
                        ),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            )
            return MutableClass(
                ImmutableClassDef(
                    sym.directTransportType,
                    AccessFlags.PUBLIC.value,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    listOf(connectMethod, sendMethod),
                ),
            )
        }

        val narrowClobberClass = buildDirectClass(ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 19, 1))
        assertFailsWith<PatchException> { patchXiaomiDirectTransportMapHooks(narrowClobberClass, sym) }

        val wideClobberClass = buildDirectClass(ImmutableInstruction22x(Opcode.MOVE_WIDE_FROM16, 18, 0))
        assertFailsWith<PatchException> { patchXiaomiDirectTransportMapHooks(wideClobberClass, sym) }
    }

    @Test
    fun `patchXiaomiDirectMapLauncher unwraps direct transport into shadow Vela proxy before instance-of check`() {
        val sym = sampleMapSymbols()
        val launcher = MutableMethod(
            ImmutableMethod(
                sym.mapLauncherClassType,
                "L",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    7,
                    listOf(
                        ImmutableInstruction22c(
                            Opcode.IGET_OBJECT,
                            0,
                            6,
                            ImmutableFieldReference(sym.mapLauncherClassType, "e", "Lx/Tr;"),
                        ),
                        ImmutableInstruction22c(
                            Opcode.INSTANCE_OF,
                            2,
                            0,
                            ImmutableTypeReference(sym.velaTransportType),
                        ),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchXiaomiDirectMapLauncher(launcher, sym))
        val insns = launcher.implementation!!.instructions
        val directInstanceOfIdx = insns.indexOfFirst {
            it.opcode == Opcode.INSTANCE_OF &&
                ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == sym.directTransportType
        }
        val velaInstanceOfIdx = insns.indexOfFirst {
            it.opcode == Opcode.INSTANCE_OF &&
                ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == sym.velaTransportType
        }
        assertTrue(directInstanceOfIdx in 0 until velaInstanceOfIdx)
        val proxyCall = insns.firstOrNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "gnavGetOrCreateMapProxy"
        }
        assertNotNull(proxyCall)
        assertEquals(0, (proxyCall as FiveRegisterInstruction).registerC)
    }

    @Test
    fun `patchXiaomiDirectMapController adds direct fallback version in q and host-ready bypass in e`() {
        val sym = sampleMapSymbols()
        val versionMethod = MutableMethod(
            ImmutableMethod(
                sym.mapControllerType,
                "q",
                emptyList(),
                "I",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    3,
                    listOf(
                        ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                        ImmutableInstruction11x(Opcode.RETURN, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val readyMethod = MutableMethod(
            ImmutableMethod(
                sym.mapControllerType,
                "e",
                listOf(
                    ImmutableMethodParameter("I", emptySet(), null),
                    ImmutableMethodParameter("J", emptySet(), null),
                ),
                "Z",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    18,
                    listOf(
                        ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                        ImmutableInstruction11x(Opcode.RETURN, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchXiaomiDirectMapController(listOf(versionMethod, readyMethod), sym))

        val verInsns = versionMethod.implementation!!.instructions
        assertTrue(
            verInsns.any { it.opcode == Opcode.CONST_16 && (it as NarrowLiteralInstruction).narrowLiteral == 122 },
            "q() should inject 122 fallback when direct-connected and uncached",
        )
        assertTrue(
            verInsns.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "gnavDirectDelegate"
            },
        )

        val readyInsns = readyMethod.implementation!!.instructions
        assertTrue(
            readyInsns.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                    mr.definingClass == sym.mapControllerType && mr.name == "q"
                } == true
            },
            "e(IJ)Z should delegate to q()I when gnavDirectDelegate != null",
        )
    }

    @Test
    fun `resolveProfileDeviceIdField extracts field after deviceId label and throws when missing`() {
        val profileClass = ImmutableClassDef(
            "Lx/Profile;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lx/Profile;",
                    "toString",
                    emptyList(),
                    "Ljava/lang/String;",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(
                            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(", deviceId=")),
                            ImmutableInstruction22c(
                                Opcode.IGET_OBJECT,
                                1,
                                3,
                                ImmutableFieldReference("Lx/Profile;", "devId", "Ljava/lang/String;"),
                            ),
                            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 1),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )
        assertEquals("devId", resolveProfileDeviceIdField(profileClass))

        val missingLabelClass = ImmutableClassDef(
            "Lx/BadProfile;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lx/BadProfile;",
                    "toString",
                    emptyList(),
                    "Ljava/lang/String;",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        2,
                        listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )
        assertFailsWith<PatchException> { resolveProfileDeviceIdField(missingLabelClass) }
    }

    @Test
    fun `findConnectedStateField skips earlier non-singleton sget-object and returns self-typed singleton`() {
        val insns: List<Instruction> = listOf(
            ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, ImmutableFieldReference("Lx/Repo;", "w", "Lx/Companion;")),
            ImmutableInstruction22c(Opcode.IGET_OBJECT, 1, 2, ImmutableFieldReference("Lx/Vela;", "d", "Lx/Flow;")),
            ImmutableInstruction21c(Opcode.SGET_OBJECT, 3, ImmutableFieldReference("Lx/Other;", "b", "Lx/Companion;")),
            ImmutableInstruction21c(Opcode.SGET_OBJECT, 4, ImmutableFieldReference("Lx/Connected;", "a", "Lx/Connected;")),
        )
        val found = findConnectedStateField(insns, stateFlowReadIdx = 1)
        assertNotNull(found)
        assertEquals("Lx/Connected;", found.definingClass)
        assertEquals("a", found.name)
        assertEquals("Lx/Connected;", found.type)

        val missing = findConnectedStateField(insns.subList(0, 3), stateFlowReadIdx = 1)
        assertEquals(null, missing)
    }

    private fun buildMethodRef(definingClass: String, name: String, params: List<String>, returnType: String) =
        ImmutableMethodReference(definingClass, name, params, returnType)

    private fun buildHelperClass(
        includeLeafString: Boolean = true,
        includeWrapperString: Boolean = true,
        wrapperCallsLeaf: Boolean = true,
    ): ImmutableClassDef {
        val helperParams = listOf("Landroid/content/Context;", "Lx/VelaTr;", "Lx/Settings;")
        val helperParamDefs = helperParams.map { ImmutableMethodParameter(it, emptySet(), null) }
        val leafRef = buildMethodRef("Lx/Helper;", "m", helperParams, "I")
        val leafInsns = buildList {
            if (includeLeafString) {
                add(ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("vela_direct_install")))
            }
            add(ImmutableInstruction11n(Opcode.CONST_4, 0, 0))
            add(ImmutableInstruction11x(Opcode.RETURN, 0))
        }
        val wrapperInsns = buildList {
            add(
                ImmutableInstruction22c(
                    Opcode.IGET_OBJECT,
                    0,
                    4,
                    ImmutableFieldReference("Lx/VelaTr;", "N", "Lx/Host;"),
                ),
            )
            if (includeWrapperString) {
                add(ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("com.xiaomi.wearable")))
                add(ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("HOST_UNAVAILABLE")))
            }
            if (wrapperCallsLeaf) {
                add(ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 3, 4, 5, 0, 0, leafRef))
                add(ImmutableInstruction11x(Opcode.MOVE_RESULT, 0))
            } else {
                add(ImmutableInstruction11n(Opcode.CONST_4, 0, 0))
            }
            add(ImmutableInstruction11x(Opcode.RETURN, 0))
        }
        return ImmutableClassDef(
            "Lx/Helper;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lx/Helper;",
                    "m",
                    helperParamDefs,
                    "I",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(6, leafInsns, emptyList(), emptyList()),
                ),
                ImmutableMethod(
                    "Lx/Helper;",
                    "i",
                    helperParamDefs,
                    "I",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(6, wrapperInsns, emptyList(), emptyList()),
                ),
            ),
        )
    }

    @Test
    fun `resolveControllerVersionAndHostMethods resolves outlined helper wrapper mirroring G Navigation 3_1`() {
        val helperParams = listOf("Landroid/content/Context;", "Lx/VelaTr;", "Lx/Settings;")
        val leafRef = buildMethodRef("Lx/Helper;", "m", helperParams, "I")
        val wrapperRef = buildMethodRef("Lx/Helper;", "i", helperParams, "I")
        val helperClass = buildHelperClass()
        val controllerClass = ImmutableClassDef(
            "Lx/MapCtrl;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lx/MapCtrl;",
                    "v",
                    emptyList(),
                    "I",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(
                            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 0, 1, 2, 0, 0, leafRef),
                            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    "Lx/MapCtrl;",
                    "e",
                    emptyList(),
                    "I",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(
                            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 0, 1, 2, 0, 0, wrapperRef),
                            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )
        val classes = mapOf(helperClass.type to helperClass, controllerClass.type to controllerClass)

        val resolved = resolveControllerVersionAndHostMethods(controllerClass, "Lx/VelaTr;") { classes[it] }

        assertEquals("v", resolved.ctrlCachedVerMethod.name)
        assertEquals("e", resolved.ctrlVersionMethod.name)
        val lookupStrings = resolved.cachedVerLookupInsns
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertTrue("vela_direct_install" in lookupStrings)
        val hostStrings = resolved.hostCheckInsns
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        assertEquals(listOf("com.xiaomi.wearable", "HOST_UNAVAILABLE"), hostStrings)
        val hostFieldRead = resolved.hostCheckInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == "Lx/VelaTr;" }
        assertNotNull(hostFieldRead)
        assertEquals("N", hostFieldRead.name)
        assertEquals("Lx/Host;", hostFieldRead.type)
    }

    @Test
    fun `resolveControllerVersionAndHostMethods resolves inline wearable caller mirroring G Navigation 3_0`() {
        val helperParams = listOf("Landroid/content/Context;", "Lx/VelaTr;", "Lx/Settings;")
        val leafRef = buildMethodRef("Lx/Helper;", "m", helperParams, "I")
        val helperClass = buildHelperClass()
        val controllerClass = ImmutableClassDef(
            "Lx/MapCtrl;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lx/MapCtrl;",
                    "v",
                    emptyList(),
                    "I",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(
                            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 0, 1, 2, 0, 0, leafRef),
                            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    "Lx/MapCtrl;",
                    "e",
                    emptyList(),
                    "I",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(
                            ImmutableInstruction22c(
                                Opcode.IGET_OBJECT,
                                1,
                                3,
                                ImmutableFieldReference("Lx/VelaTr;", "N", "Lx/Host;"),
                            ),
                            ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("com.xiaomi.wearable")),
                            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 0, 1, 2, 0, 0, leafRef),
                            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )
        val classes = mapOf(helperClass.type to helperClass, controllerClass.type to controllerClass)

        val resolved = resolveControllerVersionAndHostMethods(controllerClass, "Lx/VelaTr;") { classes[it] }

        assertEquals("v", resolved.ctrlCachedVerMethod.name)
        assertEquals("e", resolved.ctrlVersionMethod.name)
        val hostFieldRead = resolved.hostCheckInsns
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull { it.definingClass == "Lx/VelaTr;" }
        assertNotNull(hostFieldRead)
        assertEquals("N", hostFieldRead.name)
    }

    @Test
    fun `resolveControllerVersionAndHostMethods throws when helper or wearable wrapper is missing`() {
        val helperParams = listOf("Landroid/content/Context;", "Lx/VelaTr;", "Lx/Settings;")
        val leafRef = buildMethodRef("Lx/Helper;", "m", helperParams, "I")
        val wrapperRef = buildMethodRef("Lx/Helper;", "i", helperParams, "I")
        val controllerClass = ImmutableClassDef(
            "Lx/MapCtrl;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lx/MapCtrl;",
                    "v",
                    emptyList(),
                    "I",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(
                            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 0, 1, 2, 0, 0, leafRef),
                            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                ImmutableMethod(
                    "Lx/MapCtrl;",
                    "e",
                    emptyList(),
                    "I",
                    AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(
                        4,
                        listOf(
                            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 0, 1, 2, 0, 0, wrapperRef),
                            ImmutableInstruction11x(Opcode.MOVE_RESULT, 0),
                            ImmutableInstruction11x(Opcode.RETURN, 0),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val noLeafHelper = buildHelperClass(includeLeafString = false)
        assertFailsWith<PatchException> {
            resolveControllerVersionAndHostMethods(controllerClass, "Lx/VelaTr;") {
                mapOf(noLeafHelper.type to noLeafHelper)[it]
            }
        }

        val noWrapperStringHelper = buildHelperClass(includeWrapperString = false)
        assertFailsWith<PatchException> {
            resolveControllerVersionAndHostMethods(controllerClass, "Lx/VelaTr;") {
                mapOf(noWrapperStringHelper.type to noWrapperStringHelper)[it]
            }
        }

        val disconnectedWrapperHelper = buildHelperClass(wrapperCallsLeaf = false)
        assertFailsWith<PatchException> {
            resolveControllerVersionAndHostMethods(controllerClass, "Lx/VelaTr;") {
                mapOf(disconnectedWrapperHelper.type to disconnectedWrapperHelper)[it]
            }
        }

        assertFailsWith<PatchException> {
            resolveControllerVersionAndHostMethods(controllerClass, "Lx/VelaTr;") { null }
        }
    }
}
