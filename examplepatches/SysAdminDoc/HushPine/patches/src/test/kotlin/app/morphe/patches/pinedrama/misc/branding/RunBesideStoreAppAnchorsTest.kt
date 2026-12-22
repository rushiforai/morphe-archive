/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.branding

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.privacy.INSTALL_SOURCE_READS
import app.morphe.patches.pinedrama.privacy.SelfPackageInfoCacheFingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Run beside the store app rests on, held to each declared PineDrama build: the one write of
 * the running package into the registration header the patch swaps, and the provider shell's
 * template fill whose every return it hooks, whose answer the shell stores as an authority and
 * the multiprocess settings provider keeps. Neither may be a method "Look like the store app"
 * hooks, so both patches can be picked together without one rewriting the other's site.
 */
class RunBesideStoreAppAnchorsTest {
    @Test
    fun `the registration header writes the running package once, on registers a static call takes`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val loaders = methodsTakenBy(apk) { method, classDef -> RegistrationPackageHeaderFingerprint.takes(method, classDef) }
            assertEquals("$version: loaders ${loaders.map { "${it.definingClass}->${it.name}" }}", 1, loaders.size)
            val loader = loaders.single()

            val writes = registrationPackageWrites(loader)
            assertEquals("$version: writes of the running package under \"package\"", 1, writes.size)
            val instructions = loader.implementation!!.instructions.toList()
            val put = instructions[writes.single()] as FiveRegisterInstruction
            assertTrue("$version: the header write's registers don't fit a static call",
                maxOf(put.registerC, put.registerD, put.registerE) <= 15)
            // The configured override goes in under the same key register with a value read from a
            // field, so the key alone would have counted two: the value check keeps it out.
            val keyRegister = put.registerD
            val keyLoad = (writes.single() downTo 0).first { loadsString(instructions[it], PACKAGE_KEY) }
            val keyReloaded = (keyLoad + 1 until instructions.size).firstOrNull {
                instructions[it].opcode.setsRegister() && (instructions[it] as? OneRegisterInstruction)?.registerA == keyRegister
            } ?: instructions.size
            val underPackage = (keyLoad + 1 until keyReloaded).count {
                calls(instructions[it], JSON_PUT) && (instructions[it] as FiveRegisterInstruction).registerD == keyRegister
            }
            assertEquals("$version: puts under \"package\", the override's included", 2, underPackage)
        }
    }

    @Test
    fun `the provider shell fills its templates in one method whose answer becomes an authority`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)
            val fills = classes.values.flatMap { classDef ->
                classDef.methods.filter { ProviderNameTemplateFingerprint.takes(it, classDef) }.map { classDef to it }
            }
            assertEquals("$version: fills ${fills.map { (owner, method) -> "${owner.type}->${method.name}" }}", 1, fills.size)
            val (shell, fill) = fills.single()
            assertFalse("$version: the fill is static", AccessFlags.STATIC.isSet(fill.accessFlags))
            val instructions = fill.implementation!!.instructions.toList()
            assertTrue("$version: the fill doesn't read the running package", instructions.any { calls(it, GET_PACKAGE_NAME) })
            assertTrue("$version: the fill has no return to hook", instructions.any { it.opcode == Opcode.RETURN_OBJECT })

            // The shell stores what the fill answers as a ProviderInfo's authority.
            val fillReference = "${fill.definingClass}->${fill.name}(${fill.parameterTypes.joinToString("")})${fill.returnType}"
            val storesAuthority = shell.methods.any { method ->
                val body = method.implementation?.instructions?.toList() ?: return@any false
                body.indices.any { at ->
                    (body[at] as? ReferenceInstruction)?.reference?.toString() == fillReference &&
                        body.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                        (body.getOrNull(at + 2) as? ReferenceInstruction)?.reference?.let { it is FieldReference && it.name == "authority" } == true
                }
            }
            assertTrue("$version: nothing in ${shell.type} stores the fill's answer as an authority", storesAuthority)

            // The multiprocess settings provider keeps the authority it is attached with: the value
            // read off the ProviderInfo (the last parameter) is stored, traced register to register.
            val provider = classes[MULTIPROCESS_PROVIDER] ?: error("$version: no $MULTIPROCESS_PROVIDER")
            val attach = provider.methods.single { it.name == "attachInfo" }
            val body = attach.implementation!!.instructions.toList()
            val providerInfo = attach.implementation!!.registerCount - 1
            val keeps = body.indices.any { read ->
                val get = body[read] as? TwoRegisterInstruction
                if (body[read].opcode != Opcode.IGET_OBJECT || get == null || get.registerB != providerInfo ||
                    (body[read] as ReferenceInstruction).reference.toString() != PROVIDER_INFO_AUTHORITY
                ) {
                    return@any false
                }
                val value = get.registerA
                val store = (read + 1 until body.size).firstOrNull {
                    body[it].opcode == Opcode.SPUT_OBJECT && (body[it] as OneRegisterInstruction).registerA == value
                } ?: return@any false
                val field = (body[store] as ReferenceInstruction).reference as FieldReference
                field.definingClass == MULTIPROCESS_PROVIDER && field.type == STRING &&
                    (read + 1 until store).none { (body[it] as? OneRegisterInstruction)?.registerA == value && body[it].opcode.setsRegister() }
            }
            assertTrue("$version: attachInfo doesn't keep the ProviderInfo's authority in a static String field of its own", keeps)
        }
    }

    @Test
    fun `neither site is one Look like the store app hooks`() {
        val storeReads = INSTALL_SOURCE_READS.keys + GET_INSTALLER
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val sites = methodsTakenBy(apk) { method, classDef ->
                RegistrationPackageHeaderFingerprint.takes(method, classDef) || ProviderNameTemplateFingerprint.takes(method, classDef)
            }
            assertEquals("$version: the two sites", 2, sites.size)
            val identityWrapper = methodsTakenBy(apk) { method, classDef -> SelfPackageInfoCacheFingerprint.takes(method, classDef) }
            assertEquals("$version: Look like the store app's package lookup", 1, identityWrapper.size)
            for (site in sites) {
                val name = "${site.definingClass}->${site.name}"
                assertFalse("$version: $name is the package lookup Look like the store app answers",
                    identityWrapper.any { it.definingClass == site.definingClass && it.name == site.name })
                assertTrue("$version: $name reads an install source Look like the store app rewrites",
                    site.implementation!!.instructions.none { instruction -> storeReads.any { calls(instruction, it) } })
            }
        }
    }

    private fun calls(instruction: Instruction, reference: String): Boolean =
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == reference

    private fun loadsString(instruction: Instruction, string: String): Boolean =
        (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
            (instruction as ReferenceInstruction).reference.toString() == string

    private fun methodsTakenBy(apk: File, take: (Method, ClassDef) -> Boolean): List<Method> =
        classesOf(apk).values.flatMap { classDef -> classDef.methods.filter { take(it, classDef) } }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }

    private companion object {
        const val MULTIPROCESS_PROVIDER = "Lcom/ss/android/common/util/MultiProcessSharedProvider;"
        const val PROVIDER_INFO_AUTHORITY = "Landroid/content/pm/ProviderInfo;->authority:Ljava/lang/String;"
        const val STRING = "Ljava/lang/String;"
        const val GET_INSTALLER = "Landroid/content/pm/PackageManager;->getInstallerPackageName(Ljava/lang/String;)Ljava/lang/String;"
    }
}
