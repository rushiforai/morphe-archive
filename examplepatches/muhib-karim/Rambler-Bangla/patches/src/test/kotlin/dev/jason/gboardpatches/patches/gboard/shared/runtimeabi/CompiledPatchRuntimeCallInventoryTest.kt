package dev.jason.gboardpatches.patches.gboard.shared.runtimeabi

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes.*

class CompiledPatchRuntimeCallInventoryTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `compiled patch callers have no unregistered ABI literals or orphan call ids`() {
        val inventory = CompiledPatchRuntimeCallInventory.read(File(requireNotNull(System.getProperty("gboard.compiledPatchClasses"))))
        assertEquals(emptySet<String>(), inventory.unregisteredRuntimeReferences)
        assertEquals(RuntimeCallId.entries.toSet(), inventory.usedCallIds)
    }

    @Test
    fun `orphan call id reference does not count as emitted runtime call`() {
        val call = RuntimeCallId.entries.first()
        val classes = fixtureClass("fixture/OrphanCallId") { it.method("call", "()V") { getCall(call); visitInsn(POP); visitInsn(RETURN) } }
        assertFalse(call in CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `orphan call id beside helper emitting another id does not count`() {
        val orphan = RuntimeCallId.entries[0]
        val emitted = RuntimeCallId.entries[1]
        val owner = "fixture/OrphanBesideHelper"
        val classes = fixtureClass(owner) { w ->
            w.method("call", "()V") { getCall(orphan); visitInsn(POP); visitMethodInsn(INVOKESTATIC, owner, "emit", "()Ljava/lang/String;", false); visitInsn(POP); visitInsn(RETURN) }
            w.method("emit", "()Ljava/lang/String;") { getCall(emitted); invokeEmitter(); visitInsn(ARETURN) }
        }
        assertEquals(setOf(emitted), CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `call id passed through local helper counts as emitted runtime call`() {
        val call = RuntimeCallId.entries.first()
        val owner = "fixture/HelperCall"
        val classes = fixtureClass(owner) { w ->
            w.method("call", "()V") { getCall(call); visitMethodInsn(INVOKESTATIC, owner, "emit", "($RUNTIME_CALL_ID_DESC)Ljava/lang/String;", false); visitInsn(POP); visitInsn(RETURN) }
            w.method("emit", "($RUNTIME_CALL_ID_DESC)Ljava/lang/String;") { visitVarInsn(ALOAD, 0); invokeEmitter(); visitInsn(ARETURN) }
        }
        assertTrue(call in CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `call id stored in a local before the emitter counts as emitted runtime call`() {
        val call = RuntimeCallId.entries.first()
        val classes = fixtureClass("fixture/LocalCall") { w ->
            w.method("call", "()V") { getCall(call); visitVarInsn(ASTORE, 0); visitVarInsn(ALOAD, 0); invokeEmitter(); visitInsn(POP); visitInsn(RETURN) }
        }
        assertEquals(setOf(call), CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `call id field alias passed to emitter counts as emitted runtime call`() {
        val call = RuntimeCallId.entries.first()
        val owner = "fixture/AliasCall"
        val classes = fixtureClass(owner) { w ->
            w.visitField(ACC_PRIVATE or ACC_STATIC or ACC_FINAL, "CALL", RUNTIME_CALL_ID_DESC, null, null).visitEnd()
            w.method("<clinit>", "()V") { getCall(call); visitFieldInsn(PUTSTATIC, owner, "CALL", RUNTIME_CALL_ID_DESC); visitInsn(RETURN) }
            w.method("call", "()V") { visitFieldInsn(GETSTATIC, owner, "CALL", RUNTIME_CALL_ID_DESC); invokeEmitter(); visitInsn(POP); visitInsn(RETURN) }
        }
        assertTrue(call in CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `canonical SoftKey inventory counts when its shared emitter accepts a call id`() {
        val call = RuntimeCallId.entries.first()
        val classes = temporaryFolder.newFolder()
        writeClinitCall(classes, SOFT_KEY_FEATURE_OWNER, call)
        writeEmitterStub(classes, SOFT_KEY_COMPOSER_OWNER, SOFT_KEY_EMITTER_NAME)
        assertEquals(setOf(call), CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `canonical SoftKey inventory alone does not count as an emitted runtime call`() {
        val call = RuntimeCallId.entries.first()
        val classes = temporaryFolder.newFolder().also { writeClinitCall(it, SOFT_KEY_FEATURE_OWNER, call) }
        assertFalse(call in CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `canonical Gesture stage inventory counts when its composer emits runtime calls`() {
        val call = RuntimeCallId.entries.first()
        val classes = temporaryFolder.newFolder()
        writeClinitCall(classes, GESTURE_STAGE_OWNER, call)
        writeEmitterStub(classes, GESTURE_COMPOSER_OWNER, GESTURE_EMITTER_NAME)
        assertEquals(setOf(call), CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `canonical Gesture stage inventory alone does not count as emitted`() {
        val call = RuntimeCallId.entries.first()
        val classes = temporaryFolder.newFolder().also { writeClinitCall(it, GESTURE_STAGE_OWNER, call) }
        assertFalse(call in CompiledPatchRuntimeCallInventory.read(classes).usedCallIds)
    }

    @Test
    fun `orphan call id beside the Gesture emitter is not masked as a stage call`() {
        val stageCall = RuntimeCallId.entries[0]
        val orphanCall = RuntimeCallId.entries[1]
        val classes = temporaryFolder.newFolder()
        writeClinitCall(classes, GESTURE_STAGE_OWNER, stageCall)
        writeFixtureClass(classes, GESTURE_COMPOSER_OWNER) { w ->
            w.method("<clinit>", "()V") { getCall(orphanCall); visitInsn(POP); visitInsn(RETURN) }
            w.method(GESTURE_EMITTER_NAME, "($RUNTIME_CALL_ID_DESC)Ljava/lang/String;") { visitVarInsn(ALOAD, 0); invokeEmitter(); visitInsn(ARETURN) }
        }
        val inventory = CompiledPatchRuntimeCallInventory.read(classes)
        assertTrue(stageCall in inventory.usedCallIds)
        assertFalse(orphanCall in inventory.usedCallIds)
    }

    @Test
    fun `split raw ABI literal built with StringBuilder is reported`() {
        val classes = fixtureClass("fixture/SplitRawReference") { w ->
            w.method("rawReference", "()Ljava/lang/String;") {
                visitTypeInsn(NEW, "java/lang/StringBuilder"); visitInsn(DUP)
                visitMethodInsn(INVOKESPECIAL, "java/lang/StringBuilder", "<init>", "()V", false)
                visitLdcInsn("Ldev/jason/gboardpatches/"); appendSb()
                visitLdcInsn("extension/example/Runtime;->call()V"); appendSb()
                visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false)
                visitInsn(ARETURN)
            }
        }
        assertEquals(setOf("Ldev/jason/gboardpatches/extension/example/Runtime;->call()V"), CompiledPatchRuntimeCallInventory.read(classes).unregisteredRuntimeReferences)
    }

    @Test
    fun `unrelated LDC beside StringBuilder chain is not concatenated`() {
        val classes = fixtureClass("fixture/UnrelatedBuilderLiteral") { w ->
            w.method("notRawReference", "()Ljava/lang/String;") {
                visitTypeInsn(NEW, "java/lang/StringBuilder"); visitInsn(DUP)
                visitMethodInsn(INVOKESPECIAL, "java/lang/StringBuilder", "<init>", "()V", false)
                visitLdcInsn("extension/example/Runtime;->call()V"); appendSb()
                visitLdcInsn("Ldev/jason/gboardpatches/"); visitInsn(POP)
                visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false)
                visitInsn(ARETURN)
            }
        }
        assertEquals(emptySet<String>(), CompiledPatchRuntimeCallInventory.read(classes).unregisteredRuntimeReferences)
    }

    @Test
    fun `unused constant pool ABI text is not reported`() {
        val classes = fixtureClass("fixture/UnusedConstant") { w ->
            w.visitField(ACC_PRIVATE or ACC_STATIC or ACC_FINAL, "UNUSED", "Ljava/lang/String;", null, "Ldev/jason/gboardpatches/extension/example/Runtime;->call()V").visitEnd()
        }
        assertEquals(emptySet<String>(), CompiledPatchRuntimeCallInventory.read(classes).unregisteredRuntimeReferences)
    }

    private fun MethodVisitor.getCall(call: RuntimeCallId) =
        visitFieldInsn(GETSTATIC, RUNTIME_CALL_ID_OWNER, call.name, RUNTIME_CALL_ID_DESC)

    private fun MethodVisitor.invokeEmitter() {
        visitLdcInsn("")
        visitMethodInsn(INVOKESTATIC, RUNTIME_CALL_EMITTER_OWNER, "invoke", "(${RUNTIME_CALL_ID_DESC}Ljava/lang/String;)Ljava/lang/String;", false)
    }

    private fun MethodVisitor.appendSb() =
        visitMethodInsn(INVOKEVIRTUAL, "java/lang/StringBuilder", "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;", false)

    private fun writeClinitCall(dir: File, owner: String, call: RuntimeCallId) =
        writeFixtureClass(dir, owner) { w -> w.method("<clinit>", "()V") { getCall(call); visitInsn(POP); visitInsn(RETURN) } }

    private fun writeEmitterStub(dir: File, owner: String, name: String) =
        writeFixtureClass(dir, owner) { w -> w.method(name, "($RUNTIME_CALL_ID_DESC)Ljava/lang/String;") { visitVarInsn(ALOAD, 0); invokeEmitter(); visitInsn(ARETURN) } }

    private fun fixtureClass(internalName: String, body: (ClassWriter) -> Unit): File =
        temporaryFolder.newFolder().also { writeFixtureClass(it, internalName, body) }

    private fun writeFixtureClass(classes: File, internalName: String, body: (ClassWriter) -> Unit) {
        val writer = ClassWriter(ClassWriter.COMPUTE_FRAMES or ClassWriter.COMPUTE_MAXS)
        writer.visit(V17, ACC_PUBLIC or ACC_FINAL, internalName, null, "java/lang/Object", null)
        body(writer); writer.visitEnd()
        classes.resolve("$internalName.class").apply { parentFile.mkdirs(); writeBytes(writer.toByteArray()) }
    }

    private fun ClassWriter.method(name: String, desc: String, body: MethodVisitor.() -> Unit) {
        visitMethod(ACC_PUBLIC or ACC_STATIC, name, desc, null, null).apply { visitCode(); body(); visitMaxs(0, 0); visitEnd() }
    }

    private companion object {
        const val RUNTIME_CALL_ID_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/runtimeabi/RuntimeCallId"
        const val RUNTIME_CALL_ID_DESC = "L$RUNTIME_CALL_ID_OWNER;"
        const val RUNTIME_CALL_EMITTER_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/runtimeabi/RuntimeCallEmitter"
        const val SOFT_KEY_FEATURE_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardSoftKeyFamilyFeature"
        const val SOFT_KEY_COMPOSER_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardSoftKeyFamilyComposerKt"
        const val SOFT_KEY_EMITTER_NAME = "emitSoftKeyRuntimeCall"
        const val GESTURE_COMPOSER_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardGestureFamilyComposerKt"
        const val GESTURE_STAGE_OWNER = "dev/jason/gboardpatches/patches/gboard/shared/GboardGestureFamilyStage"
        const val GESTURE_EMITTER_NAME = "emitGestureRuntimeCall"
    }
}
