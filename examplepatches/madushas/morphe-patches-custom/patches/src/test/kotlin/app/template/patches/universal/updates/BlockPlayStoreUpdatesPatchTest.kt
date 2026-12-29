package app.template.patches.universal.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class BlockPlayStoreUpdatesPatchTest {

    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(InputSource(StringReader(xml)))

    private fun manifest(versionCodeAttr: String, xmlns: String = "android",
                         namespace: String = "http://schemas.android.com/apk/res/android"): Document {
        val extraNamespace = if (xmlns == "android") "" else """ xmlns:$xmlns="$namespace""""
        return parse(
            """
            <manifest xmlns:android="$namespace"$extraNamespace
                package="com.example.app"
                $versionCodeAttr
                android:versionName="1.0">
                <application android:label="Example" />
            </manifest>
            """.trimIndent(),
        )
    }

    private fun mutableMethod(
        registers: Int,
        params: List<String> = emptyList(),
        returnType: String = "V",
        body: String,
        static: Boolean = true,
    ): MutableMethod = MutableMethod(
        ImmutableMethod(
            "Lcom/example/Host;",
            "run",
            params.map { ImmutableMethodParameter(it, null, null) },
            returnType,
            AccessFlags.PUBLIC.value or if (static) AccessFlags.STATIC.value else 0,
            null,
            null,
            ImmutableMethodImplementation(registers, emptyList(), null, null),
        ),
    ).apply { addInstructionsWithLabels(0, body.trimIndent()) }

    private fun ghostMethod(body: String, returnType: String = "I"): MutableMethod =
        mutableMethod(
            registers = 1,
            returnType = returnType,
            body = body,
        )

    private fun assertInvokeStaticRange(
        instruction: Instruction,
        methodName: String,
        returnType: String,
        expectedRegister: Int,
        expectedParameter: String,
    ) {
        assertEquals(Opcode.INVOKE_STATIC_RANGE, instruction.opcode)
        val reference = (instruction as ReferenceInstruction).reference as MethodReference
        assertEquals(PLAY_STORE_UPDATES_EXTENSION_CLASS, reference.definingClass)
        assertEquals(methodName, reference.name)
        assertEquals(listOf(expectedParameter), reference.parameterTypes.map { it.toString() })
        assertEquals(returnType, reference.returnType)
        val range = instruction as RegisterRangeInstruction
        assertEquals(1, range.registerCount)
        assertEquals(expectedRegister, range.startRegister)
    }

    @Test
    fun `manifest versionCode is read raised to max and handled idempotently`() {
        val doc = manifest("android:versionCode=\"1234\"")
        val state = readManifestVersionCode(doc)
        assertEquals(1234, state.originalVersionCode)
        assertFalse(state.alreadyDetached)

        applyMaxManifestVersionCode(doc)
        assertEquals("2147483647", doc.documentElement.getAttribute("android:versionCode"))
        assertEquals("1.0", doc.documentElement.getAttribute("android:versionName"))
        assertEquals("com.example.app", doc.documentElement.getAttribute("package"))

        val detached = readManifestVersionCode(doc)
        assertEquals(MAX_VERSION_CODE, detached.originalVersionCode)
        assertTrue(detached.alreadyDetached)

        applyMaxManifestVersionCode(doc)
        assertEquals("2147483647", doc.documentElement.getAttribute("android:versionCode"))
    }

    @Test
    fun `manifest versionCode resolves namespace bound prefixes and unqualified fallback`() {
        val prefixed = manifest(
            versionCodeAttr = "a:versionCode=\"55\"",
            xmlns = "a",
        )
        assertEquals(55, readManifestVersionCode(prefixed).originalVersionCode)
        applyMaxManifestVersionCode(prefixed)
        assertEquals(
            "2147483647",
            prefixed.documentElement.getAttributeNS(
                "http://schemas.android.com/apk/res/android",
                "versionCode",
            ),
        )

        val unqualified = parse("""<manifest package="com.example.app" versionCode="88" />""")
        assertEquals(88, readManifestVersionCode(unqualified).originalVersionCode)
    }

    @Test
    fun `manifest without a usable versionCode fails closed`() {
        assertThrows(PatchException::class.java) {
            readManifestVersionCode(parse("""<manifest package="com.example.app" />"""))
        }
        assertThrows(PatchException::class.java) {
            readManifestVersionCode(manifest("android:versionCode=\"not-a-number\""))
        }
        assertThrows(PatchException::class.java) {
            readManifestVersionCode(manifest("android:versionCode=\"0\""))
        }
        assertThrows(PatchException::class.java) {
            readManifestVersionCode(parse("""<not-manifest />"""))
        }
    }

    @Test
    fun `packageInfo versionCode field read is rewritten to the extension and is idempotent`() {
        val method = mutableMethod(
            registers = 2,
            params = listOf("Landroid/content/pm/PackageInfo;"),
            returnType = "I",
            body = """
                iget v0, p0, Landroid/content/pm/PackageInfo;->versionCode:I
                return v0
            """,
        )

        val mutations = scanVersionCodeMutations(method)
        assertEquals(1, mutations.size)
        val mutation = mutations.single() as VersionCodeMutation.FieldAccess
        assertEquals(0, mutation.moveResultRegister)
        // static method: p0 is v1 with 2 registers
        assertEquals(1, mutation.packageInfoRegister)

        val result = applyVersionCodeMutations(method, mutations)
        assertEquals(1, result.fieldAccesses)
        assertEquals(0, result.longCalls)
        assertEquals(0, result.skippedUnsupported)
        assertEquals(1, result.applied)

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(3, instructions.size)
        assertInvokeStaticRange(
            instructions[0],
            "getVersionCode",
            "I",
            1,
            "Landroid/content/pm/PackageInfo;",
        )
        assertEquals(Opcode.MOVE_RESULT, instructions[1].opcode)
        assertEquals(0, (instructions[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN, instructions[2].opcode)

        assertTrue(scanVersionCodeMutations(method).isEmpty())
        assertTrue(applyVersionCodeMutations(method, scanVersionCodeMutations(method)).applied == 0)
    }

    @Test
    fun `getLongVersionCode call followed by move-result-wide is rewritten in place`() {
        val method = mutableMethod(
            registers = 3,
            params = listOf("Landroid/content/pm/PackageInfo;"),
            returnType = "J",
            body = """
                invoke-virtual {p0}, Landroid/content/pm/PackageInfo;->getLongVersionCode()J
                move-result-wide v0
                return-wide v0
            """,
        )

        val mutations = scanVersionCodeMutations(method)
        assertEquals(1, mutations.size)
        val mutation = mutations.single() as VersionCodeMutation.LongMethodCall
        assertEquals(2, mutation.receiverRegister)
        assertEquals(0, mutation.moveResultWideRegister)

        val result = applyVersionCodeMutations(method, mutations)
        assertEquals(0, result.fieldAccesses)
        assertEquals(1, result.longCalls)
        assertEquals(0, result.skippedUnsupported)

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(3, instructions.size)
        assertInvokeStaticRange(
            instructions[0],
            "getVersionCodeLong",
            "J",
            2,
            "Landroid/content/pm/PackageInfo;",
        )
        assertEquals(Opcode.MOVE_RESULT_WIDE, instructions[1].opcode)
        assertEquals(0, (instructions[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN_WIDE, instructions[2].opcode)
        assertTrue(scanVersionCodeMutations(method).isEmpty())
    }

    @Test
    fun `high range receiver register is rewritten without allocating extra registers`() {
        val method = mutableMethod(
            registers = 300,
            returnType = "J",
            body = """
                invoke-virtual/range {v299 .. v299}, Landroid/content/pm/PackageInfo;->getLongVersionCode()J
                move-result-wide v0
                return-wide v0
            """,
        )

        val mutations = scanVersionCodeMutations(method)
        assertEquals(1, mutations.size)
        val result = applyVersionCodeMutations(method, mutations)
        assertEquals(1, result.longCalls)
        assertEquals(0, result.skippedUnsupported)
        assertEquals(300, method.implementation!!.registerCount)

        val instructions = method.implementation!!.instructions.toList()
        assertInvokeStaticRange(
            instructions[0],
            "getVersionCodeLong",
            "J",
            299,
            "Landroid/content/pm/PackageInfo;",
        )
        assertEquals(Opcode.MOVE_RESULT_WIDE, instructions[1].opcode)
    }

    @Test
    fun `wide result register beyond the 8 bit move-result limit is skipped safely`() {
        val method = mutableMethod(
            registers = 257,
            returnType = "J",
            body = """
                invoke-virtual/range {v256 .. v256}, Landroid/content/pm/PackageInfo;->getLongVersionCode()J
                move-result-wide v255
                return-wide v255
            """,
        )

        val mutations = scanVersionCodeMutations(method)
        assertEquals(1, mutations.size)
        val result = applyVersionCodeMutations(method, mutations)
        assertEquals(0, result.longCalls)
        assertEquals(1, result.skippedUnsupported)

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_VIRTUAL_RANGE, instructions[0].opcode)
        assertEquals(Opcode.MOVE_RESULT_WIDE, instructions[1].opcode)
    }

    @Test
    fun `unsupported int hook register is skipped without modifying the method`() {
        val method = ghostMethod(body = "return-void", returnType = "V")
        val mutation = VersionCodeMutation.FieldAccess(
            index = 0,
            packageInfoRegister = 0,
            moveResultRegister = 256,
        )

        val result = applyVersionCodeMutations(method, listOf(mutation))
        assertEquals(0, result.applied)
        assertEquals(1, result.skippedUnsupported)
        val instructions = method.implementation!!.instructions.toList()
        assertEquals(1, instructions.size)
        assertEquals(Opcode.RETURN_VOID, instructions[0].opcode)
    }

    @Test
    fun `multiple version reads in one method apply from the end without shifting indices`() {
        val method = mutableMethod(
            registers = 3,
            params = listOf("Landroid/content/pm/PackageInfo;"),
            returnType = "I",
            body = """
                iget v0, p0, Landroid/content/pm/PackageInfo;->versionCode:I
                iget v1, p0, Landroid/content/pm/PackageInfo;->versionCode:I
                add-int v0, v0, v1
                return v0
            """,
        )

        val mutations = scanVersionCodeMutations(method)
        assertEquals(2, mutations.size)
        val result = applyVersionCodeMutations(method, mutations)
        assertEquals(2, result.fieldAccesses)
        assertEquals(0, result.skippedUnsupported)

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(6, instructions.size)
        assertInvokeStaticRange(
            instructions[0],
            "getVersionCode",
            "I",
            2,
            "Landroid/content/pm/PackageInfo;",
        )
        assertEquals(Opcode.MOVE_RESULT, instructions[1].opcode)
        assertEquals(0, (instructions[1] as OneRegisterInstruction).registerA)
        assertInvokeStaticRange(
            instructions[2],
            "getVersionCode",
            "I",
            2,
            "Landroid/content/pm/PackageInfo;",
        )
        assertEquals(Opcode.MOVE_RESULT, instructions[3].opcode)
        assertEquals(1, (instructions[3] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.ADD_INT, instructions[4].opcode)
        assertEquals(Opcode.RETURN, instructions[5].opcode)
    }

    @Test
    fun `unrelated fields and unpaired long version calls are ignored`() {
        val unrelatedField = mutableMethod(
            registers = 2,
            params = listOf("Lcom/example/Other;"),
            returnType = "I",
            body = """
                iget v0, p0, Lcom/example/Other;->versionCode:I
                return v0
            """,
        )
        assertTrue(scanVersionCodeMutations(unrelatedField).isEmpty())

        val unpairedLong = mutableMethod(
            registers = 3,
            params = listOf("Landroid/content/pm/PackageInfo;"),
            returnType = "J",
            body = """
                invoke-virtual {p0}, Landroid/content/pm/PackageInfo;->getLongVersionCode()J
                const-wide/16 v0, 0x0
                return-wide v0
            """,
        )
        assertTrue(scanVersionCodeMutations(unpairedLong).isEmpty())
    }

    @Test
    fun `baked original version constant is read from const-return methods`() {
        assertEquals(
            1234,
            readBakedVersionCode(ghostMethod("const v0, 1234\nreturn v0")),
        )
        assertEquals(
            0,
            readBakedVersionCode(ghostMethod("const/4 v0, 0x0\nreturn v0")),
        )
        assertEquals(1, readBakedVersionCode(ghostMethod("const/4 v0, 0x1\nreturn v0")))
        assertEquals(
            null,
            readBakedVersionCode(ghostMethod("return-void", returnType = "V")),
        )
    }
}
