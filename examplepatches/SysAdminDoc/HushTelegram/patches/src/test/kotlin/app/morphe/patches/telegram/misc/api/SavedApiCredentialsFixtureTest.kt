/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.api

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.origName
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * An API ID typed into the app: on each declared build the connection manager's per-account
 * constructor asks the extension right after its super constructor, before it reads
 * BuildVars.APP_ID, and runs the build number it hands init through the extension, and the
 * constructor's own code stays as it was. On 13.4, whose R8 narrowed the field, the field and
 * every read of it take the int back first, so the extension's setInt can write it.
 */
class SavedApiCredentialsFixtureTest {
    @Test
    fun `the connection manager puts a saved API ID in place and tags its build number on each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = FixtureDex.classes(build, setOf(CONNECTIONS, BUILD_VARS))
            val stock = hosts.getValue(CONNECTIONS).methods.filter { it.savedApiCredentialsSites() != null }
            assertEquals("$name: one per-account constructor", 1, stock.size)
            val sites = stock.single().savedApiCredentialsSites()!!
            val before = stock.single().controlBody()
            val read = before.indexOfFirst { it.isApiIdAccess() }
            assertTrue("$name: the API ID is read after the super call", read >= sites.apply)
            assertTrue("$name: and before init", read < sites.initCall)
            assertTrue("$name: as a plain static read of its type, ${before[read].opcode}",
                before[read].opcode in setOf(Opcode.SGET, Opcode.SGET_SHORT, Opcode.SGET_BYTE))
            val init = before[sites.initCall] as RegisterRangeInstruction
            assertEquals("$name: the build number is init's first argument", init.startRegister + 1, sites.version)

            val context = PatchContexts.of(ExtensionDex.classes() + hosts.values)
            assertEquals("$name: no warning", emptyList<String>(), PatchLogCapture.warnings { savedApiCredentialsPatch.execute(context) })

            val field = context.tgMutableClassDefBy(BUILD_VARS).fields.single { it.origName == "APP_ID" }
            assertEquals("$name: the API ID field is an int", "I", field.type)
            assertNull("$name: starting at zero", field.initialValue)
            assertEquals("$name: BuildVars sets it once, as an int", listOf(Opcode.SPUT to "I"), context.apiIdWrites())

            // Android 17 refuses a write to a static final field, which is how R8 leaves both.
            val patched = context.tgMutableClassDefBy(BUILD_VARS).fields.associate { it.origName to it.accessFlags }
            for (credential in listOf("APP_ID", "APP_HASH")) {
                assertEquals("$name: the extension can write $credential, still public and static",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, patched.getValue(credential))
            }
            assertEquals("$name: every other field keeps its flags",
                hosts.getValue(BUILD_VARS).fields.associate { it.origName to it.accessFlags } - setOf("APP_ID", "APP_HASH"),
                patched - setOf("APP_ID", "APP_HASH"))

            val after = context.tgMutableClassDefBy(CONNECTIONS).methods.single { it.isPerAccountConstructor() }.controlBody()
            assertEquals("$name: three instructions", before.size + 3, after.size)
            assertEquals(Opcode.INVOKE_STATIC, after[sites.apply].opcode)
            assertEquals(APPLY_SAVED_API_CREDENTIALS, after[sites.apply].controlRef())
            assertEquals("$name: it takes nothing", 0, (after[sites.apply] as FiveRegisterInstruction).registerCount)

            val tag = sites.initCall + 1
            assertEquals(Opcode.INVOKE_STATIC_RANGE, after[tag].opcode)
            assertEquals(SAVED_API_NATIVE_VERSION, after[tag].controlRef())
            assertEquals(listOf(sites.version, 1), (after[tag] as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
            assertEquals(Opcode.MOVE_RESULT, after[tag + 1].opcode)
            assertEquals("$name: the answer goes back in its slot", sites.version, (after[tag + 1] as OneRegisterInstruction).registerA)
            assertEquals("$name: then init", before[sites.initCall].controlRef(), after[tag + 2].controlRef())
            val widened = after.indexOfFirst { it.opcode == Opcode.SGET && it.controlRef() == "$BUILD_VARS->APP_ID:I" }
            assertTrue("$name: the hook runs before the API ID read", widened > sites.apply)
            assertEquals("$name: the read keeps its register", (before[read] as OneRegisterInstruction).registerA,
                (after[widened] as OneRegisterInstruction).registerA)

            val added = setOf(sites.apply, tag, tag + 1)
            assertEquals("$name: stock code stays, its API ID read an int read", before.map(::widened),
                after.filterIndexed { i, _ -> i !in added }.map { it.opcode to it.controlRef() })
        }
    }

    @Test
    fun `a build without the connection manager patches on and says the typed API ID isn't used`() {
        val context = PatchContexts.of(ExtensionDex.classes())
        val warnings = PatchLogCapture.warnings { savedApiCredentialsPatch.execute(context) }
        assertEquals(warnings.toString(), 1, warnings.size)
        assertTrue(warnings.toString(), warnings.single().startsWith("Sign-in help:"))
    }

    @Test
    fun `a build whose API ID can't be made an int patches on unchanged and says the typed API ID isn't used`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            // No BuildVars at all.
            val connections = FixtureDex.classes(build, setOf(CONNECTIONS))
            val bare = PatchContexts.of(ExtensionDex.classes() + connections.values)
            val stock = bare.tgMutableClassDefBy(CONNECTIONS).methods.single { it.isPerAccountConstructor() }.controlBody()
                .map { it.opcode to it.controlRef() }
            val missing = PatchLogCapture.warnings { savedApiCredentialsPatch.execute(bare) }
            assertEquals("$name: $missing", 1, missing.size)
            assertTrue("$name: $missing", missing.single().startsWith("Sign-in help:"))
            assertEquals("$name: the constructor stays as it was", stock,
                bare.tgMutableClassDefBy(CONNECTIONS).methods.single { it.isPerAccountConstructor() }.controlBody()
                    .map { it.opcode to it.controlRef() })

            // A narrowed field one of whose reads isn't the plain read of its type.
            val hosts = FixtureDex.classes(build, setOf(CONNECTIONS, BUILD_VARS))
            val narrow = hosts.getValue(BUILD_VARS).fields.single { it.origName == "APP_ID" }.type
            if (narrow == "I") continue
            val context = PatchContexts.of(ExtensionDex.classes() + hosts.values)
            val constructor = context.tgMutableClassDefBy(CONNECTIONS).methods.single { it.isPerAccountConstructor() }
            val read = constructor.controlBody().indexOfFirst { it.isApiIdAccess() }
            val reference = (constructor.controlBody()[read] as ReferenceInstruction).reference as FieldReference
            constructor.replaceInstruction(read,
                BuilderInstruction21c(Opcode.SGET, (constructor.controlBody()[read] as OneRegisterInstruction).registerA, reference))
            val odd = constructor.controlBody().map { it.opcode to it.controlRef() }
            val warnings = PatchLogCapture.warnings { savedApiCredentialsPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue("$name: $warnings", warnings.single().startsWith("Sign-in help:"))
            assertEquals("$name: the field keeps its type", narrow,
                context.tgMutableClassDefBy(BUILD_VARS).fields.single { it.origName == "APP_ID" }.type)
            assertEquals("$name: and its write", listOf((if (narrow == "B") Opcode.SPUT_BYTE else Opcode.SPUT_SHORT) to narrow),
                context.apiIdWrites())
            assertEquals("$name: the constructor stays as it was", odd, constructor.controlBody().map { it.opcode to it.controlRef() })
        }
    }

    @Test
    fun `sign-in help carries it`() {
        assertTrue(savedApiCredentialsPatch in signInHelpPatch.dependencies)
    }

    private fun Method.isPerAccountConstructor() = origName == "<init>" && parameterTypes.map { it.toString() } == listOf("I")

    private fun Instruction.isApiIdAccess() = controlRef()?.startsWith("$BUILD_VARS->APP_ID:") == true

    /** BuildVars' writes of the API ID, each as its opcode and the field type it names. */
    private fun BytecodePatchContext.apiIdWrites() = tgMutableClassDefBy(BUILD_VARS).methods.flatMap { it.controlBody() }
        .filter { it.isApiIdAccess() && it.opcode in setOf(Opcode.SPUT, Opcode.SPUT_SHORT, Opcode.SPUT_BYTE) }
        .map { it.opcode to ((it as ReferenceInstruction).reference as FieldReference).type }

    /** What [instruction] reads as once the API ID is an int: its narrow read a plain one. */
    private fun widened(instruction: Instruction): Pair<Opcode, String?> {
        if (!instruction.isApiIdAccess()) return instruction.opcode to instruction.controlRef()
        val opcode = when (instruction.opcode) {
            Opcode.SGET, Opcode.SGET_SHORT, Opcode.SGET_BYTE -> Opcode.SGET
            Opcode.SPUT, Opcode.SPUT_SHORT, Opcode.SPUT_BYTE -> Opcode.SPUT
            else -> instruction.opcode
        }
        return opcode to "$BUILD_VARS->APP_ID:I"
    }
}
