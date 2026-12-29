package app.morphe.patches.pinedrama.privacy

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What "Look like the store app" rests on, held to each declared PineDrama build.
 *
 * PineDrama reads its own signing certificate through one cached self-package wrapper, and the patch
 * answers from the head of it. The wrapper carries an obfuscated name that moved between builds, so
 * the fingerprint matches on shape. This pins that the shape still finds exactly one method and that
 * the method has a local register for the entry hook's result. It also pins that every Android 11
 * install source read PineDrama makes is one the patch stands in front of, so a build that starts
 * reading something new off it fails here instead of reporting Morphe Manager. And it holds every
 * certificate reader to its verdict in certificate-readers.txt.
 */
class StoreIdentityAnchorsTest {
    @Test
    fun `the self-package wrapper resolves to one method with a local on each build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val matches = mutableListOf<Method>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            container.dexEntryNames.forEach { entry ->
                container.getEntry(entry)!!.dexFile.classes.forEach { classDef ->
                    classDef.methods.forEach { method ->
                        if (SelfPackageInfoCacheFingerprint.takes(method, classDef)) matches += method
                    }
                }
            }

            assertEquals("$version: self-package wrappers matched", 1, matches.size)
            val wrapper = matches.single()
            val body = wrapper.implementation ?: error("$version: the wrapper has no body")
            val locals = body.registerCount - wrapper.parameterTypes.sumOf {
                if (it == "J" || it == "D") 2 else 1
            }
            assertTrue("$version: the wrapper has no local for the hook's result (locals=$locals)", locals >= 1)
        }
    }

    @Test
    fun `every install source read is one the patch answers on each build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val reads = sortedSetOf<String>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            container.dexEntryNames.forEach { entry ->
                container.getEntry(entry)!!.dexFile.classes.forEach { classDef ->
                    classDef.methods.forEach { method ->
                        method.implementation?.instructions?.forEach { instruction ->
                            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                                ?: return@forEach
                            val read = ref.definingClass == INSTALL_SOURCE_INFO ||
                                (ref.definingClass == PACKAGE_MANAGER && ref.name == "getInstallSourceInfo")
                            if (read) reads += ref.toString()
                        }
                    }
                }
            }

            assertTrue("$version: no install source read found", reads.any { "->getInstallSourceInfo(" in it })
            val unanswered = reads - INSTALL_SOURCE_READS.keys
            assertTrue("$version: install source reads the patch doesn't answer: $unanswered", unanswered.isEmpty())
        }
    }

    /**
     * #16: the patch answers PineDrama's certificate at one wrapper, so a reader that gets its
     * PackageInfo some other way would send the patcher's certificate unnoticed. Every reader on
     * each build has a line in certificate-readers.txt saying why it's fine, the wrapper is the only
     * caller of getPackageInfo(String, int), and every SigningInfo call is one the patch stands in
     * front of.
     */
    @Test
    fun `every certificate reader has a verdict on each build`() {
        val verdicts = certificateVerdicts()
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val listed = verdicts[version]
                ?: throw AssertionError("$version has no lines in certificate-readers.txt. Collect its readers and give each a verdict.")
            val readers = sortedMapOf<String, Set<String>>()
            val packageInfoCallers = sortedSetOf<String>()
            val wrappers = mutableListOf<String>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            container.dexEntryNames.forEach { entry ->
                container.getEntry(entry)!!.dexFile.classes.forEach { classDef ->
                    classDef.methods.forEach { method ->
                        if (SelfPackageInfoCacheFingerprint.takes(method, classDef)) wrappers += method.toString()
                        var reads = false
                        val signing = sortedSetOf<String>()
                        method.implementation?.instructions?.forEach { instruction ->
                            when (val ref = (instruction as? ReferenceInstruction)?.reference) {
                                is FieldReference ->
                                    if (ref.definingClass == PACKAGE_INFO && ref.name in CERTIFICATE_FIELDS) reads = true
                                is MethodReference -> when (ref.definingClass) {
                                    SIGNING_INFO -> {
                                        reads = true
                                        signing += ref.toString()
                                    }
                                    PACKAGE_MANAGER -> {
                                        if (ref.name in CERTIFICATE_CALLS) reads = true
                                        if (ref.name == "getPackageInfo" &&
                                            ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I")
                                        ) {
                                            packageInfoCallers += method.toString()
                                        }
                                    }
                                }
                            }
                        }
                        if (reads) readers[method.toString()] = signing
                    }
                }
            }

            val unlisted = readers.keys - listed.keys
            assertTrue(
                "$version: certificate readers with no verdict in certificate-readers.txt (find where each " +
                    "one's PackageInfo comes from before adding it):\n" + unlisted.joinToString("\n"),
                unlisted.isEmpty(),
            )
            val gone = listed.keys - readers.keys
            assertTrue("$version: certificate-readers.txt lines whose reader is gone:\n" + gone.joinToString("\n"), gone.isEmpty())

            assertEquals("$version: callers of getPackageInfo(String, int)", wrappers, packageInfoCallers.toList())

            val unanswered = readers.values.flatten().toSortedSet() - SIGNING_INFO_READS.keys
            assertTrue("$version: SigningInfo calls the patch doesn't answer: $unanswered", unanswered.isEmpty())
            readers.forEach { (reader, signing) ->
                val verdict = listed.getValue(reader)
                assertTrue("$version: $reader has the verdict \"$verdict\", which isn't one of $VERDICTS", verdict in VERDICTS)
                // Google Play services' signature check reads SigningInfo too, of Google's packages.
                if (verdict == "signing") {
                    assertTrue("$version: $reader has the verdict signing but calls no SigningInfo method", signing.isNotEmpty())
                }
            }
        }
    }

    /** certificate-readers.txt as version to reader to verdict. */
    private fun certificateVerdicts(): Map<String, Map<String, String>> {
        val text = checkNotNull(javaClass.getResourceAsStream("/certificate-readers.txt")) {
            "certificate-readers.txt is missing from the test resources"
        }.bufferedReader().use { it.readText() }
        val verdicts = linkedMapOf<String, MutableMap<String, String>>()
        text.lineSequence().map(String::trim).filter { it.isNotEmpty() && !it.startsWith("#") }.forEach { line ->
            val fields = line.split('|')
            assertTrue("certificate-readers.txt: not version|method|verdict|what it is: $line", fields.size == 4)
            val previous = verdicts.getOrPut(fields[0]) { linkedMapOf() }.put(fields[1], fields[2])
            assertTrue("certificate-readers.txt: ${fields[1]} is listed twice for ${fields[0]}", previous == null)
        }
        return verdicts
    }

    private companion object {
        const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"
        const val INSTALL_SOURCE_INFO = "Landroid/content/pm/InstallSourceInfo;"
        const val PACKAGE_INFO = "Landroid/content/pm/PackageInfo;"
        const val SIGNING_INFO = "Landroid/content/pm/SigningInfo;"
        val CERTIFICATE_FIELDS = setOf("signatures", "signingInfo")
        val CERTIFICATE_CALLS = setOf("hasSigningCertificate", "checkSignatures", "getPackageArchiveInfo")
        val VERDICTS = setOf("wrapper", "signing", "other")
    }
}
