package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import io.github.wunderwungiel.patches.shared.packageMetadata
import io.github.wunderwungiel.patches.util.AppArchive
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.nio.file.Files
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue

class StepsAppPatchTest {
    @Test
    fun `compatibility declares only analyzed 6_21_1 ARM64 and ARMv7`() {
        val targets = StepsAppBuild.compatibility.targets
        assertEquals(listOf("6.21.1"), targets.map { it.version })
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 448, SupportedAbi.ARMEABI_V7A to 448), targets.single().versionCodes)
        assertTrue(targets.all { it.minSdk == 32 && !it.isExperimental })
        assertNull(targets.single().description)
    }

    @Test
    fun `patch metadata is concise`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks Ultra features with lifetime access.", unlockPremiumPatch.description)
    }

    @Test
    fun `profile selection rejects unknown versions mixed version codes and other packages`() {
        for (build in StepsAppBuild.builds) {
            assertSame(build, StepsAppBuild.forMetadata(packageMetadata(
                StepsAppBuild.packageName, build.version, build.versionCode)))
            for (metadata in listOf(
                packageMetadata(StepsAppBuild.packageName, build.version, "0"),
                packageMetadata(StepsAppBuild.packageName, build.version, "441"),
                packageMetadata(StepsAppBuild.packageName, "6.16.0", build.versionCode),
                packageMetadata("other.app", build.version, build.versionCode),
                packageMetadata(StepsAppBuild.packageName, "6.14.0", build.versionCode),
            )) assertFailsWith<PatchException> { StepsAppBuild.forMetadata(metadata) }
        }
        assertFailsWith<PatchException> { StepsAppBuild.forMetadata(packageMetadata(
            StepsAppBuild.packageName, "6.15.0", "440")) }
        assertFailsWith<PatchException> { StepsAppBuild.forMetadata(packageMetadata(
            StepsAppBuild.packageName, "6.16.0", "441")) }
        assertFailsWith<PatchException> { StepsAppBuild.forMetadata(packageMetadata(
            StepsAppBuild.packageName, "6.20.0", "446")) }
        assertFailsWith<PatchException> { StepsAppBuild.forMetadata(packageMetadata(
            StepsAppBuild.packageName, "6.19.1", "445")) }
        assertFailsWith<PatchException> { StepsAppBuild.forMetadata(packageMetadata(
            StepsAppBuild.packageName, "6.13.0", "436")) }
    }

    @Test
    fun `protected reader preserves modified UTF-8 including empty null and surrogate characters`() {
        for (text in listOf("", "plain", "a\u0000b", "Zażółć 😀")) {
            val bytes = ByteArray(2048)
            fun address(at: Int, target: Int) {
                val raw = target.toLong() xor (bytes.size.toLong() xor 0xffffffffL)
                repeat(4) { bytes[at + it] = (raw ushr (8 * it)).toByte() }
            }
            address(0, 16)
            address(16, 64)
            address(20, 1024)
            repeat(256) { bytes[1024 + it] = (it * 17).toByte() }
            val stream = ByteArrayOutputStream()
            DataOutputStream(stream).use { it.writeUTF(text) }
            val utf = stream.toByteArray()
            val length = utf.size - 2
            bytes[64] = (length xor bytes[1024].toInt()).toByte()
            bytes[65] = ((length ushr 8) xor bytes[1025].toInt()).toByte()
            for (i in 2 until utf.size) bytes[64 + i] = (utf[i].toInt() xor bytes[1024 + (i and 255)].toInt()).toByte()
            assertEquals(text, PairipStrings.Reader(bytes).string(0))
        }
        val reader = PairipStrings.Reader(ByteArray(16))
        assertFailsWith<PatchException> { reader.u32(14) }
        assertFailsWith<PatchException> { reader.u16(-1) }
        assertFailsWith<PatchException> { reader.array(0, 1) }
        assertFailsWith<PatchException> { PairipStrings.recover(ByteArray(16)) }
        assertFailsWith<PatchException> { PairipStrings.recoverDex(ByteArray(16)) }
    }

    @Test
    fun `bundle includes pinned native dependency and small runtime helper`() {
        assertTrue(unlockPremiumPatch.default)
        assertNull(removePairipPatch.name)
        assertTrue(StepsAppBuild.compatibility.targets.all { !it.isExperimental })
        assertTrue(removePairipPatch in unlockPremiumPatch.dependencies)
        // Checks the pinned hash; an ELF header's fifth byte is 2 for 64-bit and 1 for 32-bit.
        assertEquals(2, StepsAppAbi.ARM64.stockToolkit()[4])
        assertEquals(1, StepsAppAbi.ARMV7.stockToolkit()[4])
        val runtime = javaClass.getResourceAsStream("/extensions/stepsapp.mpe")!!.use { it.readBytes() }
        val classes = dex(runtime)
        val prefix = "Lio/github/wunderwungiel/patches/stepsapp/runtime/"
        assertEquals(setOf("TransportCompletion", "MicroG", "MicroGNotice", "MicroGStartupProvider", "StalePushTokens"),
            classes.map { it.type.removePrefix(prefix).removeSuffix(";") }.filterNot { '$' in it }.toSet())
        val notice = classes.single { it.type == "${prefix}MicroGNotice;" }
        val map = notice.methods.single { it.name == "showMapDownload" }
        assertEquals(listOf("Landroid/widget/FrameLayout;"), map.parameterTypes.map { it.toString() })
        assertEquals("Z", map.returnType)
    }

    @Test
    fun `resource inventory includes staged split files and unstaged archive entries without duplicates`() {
        val root = Files.createTempDirectory("stepsapp-resources").toFile()
        try {
            val libs = root.resolve("lib")
            libs.resolve("arm64-v8a/libpairipcore.so").apply { parentFile.mkdirs() }.writeBytes(byteArrayOf(1))
            val archiveEntries = listOf("lib/arm64-v8a/librenderscript-toolkit.so")
            val entries = StepsAppResources.entries(archiveEntries, libs, "lib")
            assertEquals((archiveEntries + "lib/arm64-v8a/libpairipcore.so").toSet(), entries.toSet())
            assertEquals(emptyList(), StepsAppResources.otherArchitectureDirectories(entries))
            assertEquals(emptyList(), StepsAppResources.otherArchitectureDirectories(
                StepsAppResources.entries(emptyList(), libs, "lib")))
            assertEquals(entries, StepsAppResources.entries(entries, libs, "lib"))
            assertEquals(listOf(StepsAppAbi.ARM64), StepsAppResources.supportedAbis(entries))
            val missing = assertFailsWith<PatchException> { StepsAppResources.supportedAbis(emptyList()) }
            assertContains(missing.message!!, "No ARM64 or ARMv7 libraries found in StepsApp")
            val error = assertFailsWith<PatchException> {
                StepsAppResources.supportedAbis(listOf("lib/x86/libpairipcore.so"))
            }
            assertContains(error.message!!, "Found native architectures: x86")
            assertEquals(listOf(StepsAppAbi.ARMV7), StepsAppResources.supportedAbis(listOf(StepsAppAbi.ARMV7.pairipPath)))
            val universal = entries + listOf("lib/x86/libpairipcore.so", "lib/x86/libother.so", StepsAppAbi.ARMV7.pairipPath)
            assertEquals(StepsAppAbi.entries, StepsAppResources.supportedAbis(universal))
            assertEquals(listOf("lib/x86/"), StepsAppResources.otherArchitectureDirectories(universal))

            val assets = root.resolve("assets")
            assets.resolve("vm-program").apply { parentFile.mkdirs() }.writeBytes(byteArrayOf(0, 73, 65, 80, 2))
            assertEquals(listOf("assets/vm-program"), StepsAppResources.entries(emptyList(), assets, "assets"))
            assertEquals(archiveEntries, StepsAppResources.entries(archiveEntries, root.resolve("absent"), "lib"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `integration - restore complete protected inventory and validate generated references`() {
        val path = System.getProperty("stepsapp.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set STEPSAPP_TEST_ARCHIVE to the authorized original")
        AppArchive(path!!).use { archive ->
            val manifest = AndroidManifestBlock.load(ByteArrayInputStream(archive.read("AndroidManifest.xml")))
            val build = StepsAppBuild.forMetadata(packageMetadata(manifest.packageName,
                manifest.versionName, manifest.versionCode.toString()))
            // An archive may hold either ABI or both.
            val natives = build.nativeHashes.filterKeys { runCatching { archive.read(it.pairipPath) }.isSuccess }
            assertTrue(natives.isNotEmpty(), "The archive has no analyzed native libraries")
            (listOf(build.inputHashes) + natives.values).flatMap { it.entries }.forEach { (name, hash) ->
                val bytes = archive.read(name)
                StepsAppBuild.requireHash(bytes, hash, name)
                val changed = bytes.copyOf().apply { this[lastIndex] = (last().toInt() xor 1).toByte() }
                assertFailsWith<PatchException> { StepsAppBuild.requireHash(changed, hash, name) }
            }
            val asset = archive.read(build.startupAsset)
            assertSame(build, StepsAppBuild.forAsset(asset))
            assertFailsWith<PatchException> {
                PairipStrings.recover(asset.copyOf().apply { this[lastIndex] = (last().toInt() xor 1).toByte() })
            }
            val strings = PairipStrings.recover(asset)
            assertEquals(32, strings.size)
            assertEquals(1456, strings.values.sumOf { it.size })
            assertEquals("android.intent.action.VIEW", strings.getValue(
                "Landroidx/coordinatorlayout/widget/ek/IUZmAn;").getValue("EEhNIsC"))
            val original = build.inputHashes.keys.filter { it.endsWith(".dex") }
                .flatMap { dex(archive.read(it)) }.associateBy { it.type }
            val mutable = mutableMapOf<String, MutableClass>()
            fun classBy(type: String) = mutable.getOrPut(type) { MutableClass(original.getValue(type)) }
            PairipRestoration.apply(asset, ::classBy)
            SdkCallbacks.apply(::classBy, build.sdkSpecs)
            val audio = build.sdkSpecs.single { it.body.contains("android.media.AUDIO_BECOMING_NOISY") }
            val audioMethod = classBy(audio.type).exactMethod(audio.name, audio.parameters, audio.result)
            val (runnable, runnableCase) = constructedCase(audioMethod, listOf("Ljava/lang/Object;", "B"))
            val run = classBy(runnable).exactMethod("run", emptyList(), "V")
            assertTrue(switchCase(run, runnableCase).any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == audio.type
            }, "Audio receiver must select the Runnable branch that handles this receiver")

            val glance = build.sdkSpecs.single { it.type == "Landroidx/glance/appwidget/MyPackageReplacedReceiver;" }
            val glanceMethod = classBy(glance.type).exactMethod(glance.name, glance.parameters, glance.result)
            val (lambda, lambdaCase) = constructedCase(glanceMethod, listOf("B"))
            val invoke = classBy(lambda).exactMethod("invoke", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")
            assertTrue(switchCase(invoke, lambdaCase).any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == glance.type
            }, "Glance receiver must select its package-replacement cleanup lambda")
            val symbols = build.premium
            val writerBodies = symbols.writers.map { (type, name) ->
                classBy(type).exactMethod(name, listOf(symbols.tier, symbols.proType, symbols.continuation), "Ljava/lang/Object;")
            }.associateWith { it.implementation!!.instructions.toList() }
            PremiumEdits.apply(::classBy, symbols)
            writerBodies.forEach { (method, before) ->
                assertEquals(listOf(Opcode.SGET_OBJECT, Opcode.SGET_OBJECT), method.implementation!!.instructions.take(2).map { it.opcode })
                assertEquals(before, method.implementation!!.instructions.drop(2))
            }
            for ((name, type) in listOf(symbols.tierGetter to symbols.tier, symbols.purchaseGetter to symbols.proType)) {
                val getter = classBy(symbols.settingsType).exactMethod(name, emptyList(), type)
                assertEquals(listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT), getter.implementation!!.instructions.map { it.opcode })
                assertEquals("$type->v:$type", (getter.implementation!!.instructions.first() as ReferenceInstruction).reference.toString())
            }
            val all = original.toMutableMap()
            all.putAll(mutable)
            dex(PairipStrings.recoverDex(asset)).forEach { all[it.type] = it }
            dex(javaClass.getResourceAsStream("/extensions/stepsapp.mpe")!!.use { it.readBytes() }).forEach { all[it.type] = it }
            fun ancestors(type: String): Sequence<ClassDef> = sequence {
                val owner = all[type] ?: return@sequence
                yield(owner)
                owner.superclass?.let { yieldAll(ancestors(it)) }
                owner.interfaces.forEach { yieldAll(ancestors(it)) }
            }
            val unresolved = mutableListOf<String>()
            for (spec in build.sdkSpecs) {
                val method = classBy(spec.type).exactMethod(spec.name, spec.parameters, spec.result)
                method.implementation!!.instructions.forEach { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference
                    val ownerType = when (reference) {
                        is TypeReference -> reference.type
                        is FieldReference -> reference.definingClass
                        is MethodReference -> reference.definingClass
                        else -> null
                    }
                    if (ownerType != null && ownerType.matches(Regex("L[^/;]+;"))) {
                        assertTrue(ownerType in all, "Missing restored SDK type: $ownerType")
                    }
                    when (val ref = (instruction as? ReferenceInstruction)?.reference) {
                        is FieldReference -> if (ref.definingClass in all && ancestors(ref.definingClass).none { owner ->
                            owner.fields.any { it.name == ref.name && it.type == ref.type }
                        }) unresolved += ref.toString()
                        is MethodReference -> if (ref.definingClass in all && ancestors(ref.definingClass).none { owner ->
                            owner.methods.any { it.name == ref.name && it.returnType == ref.returnType &&
                                it.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString) }
                        }) unresolved += ref.toString()
                    }
                }
            }
            assertEquals(emptyList(), unresolved, "Unresolved restored SDK references")
            all.values.filterNot { it.type.startsWith("Lcom/pairip/") }.forEach { owner ->
                owner.methods.forEach { method ->
                    assertFalse(method.implementation?.instructions?.any {
                        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Lcom/pairip/VMRunner;" && ref.name == "invoke"
                    } == true, "Unrestored caller: $method")
                }
            }
            assertFailsWith<PatchException> { PairipRestoration.apply(asset, ::classBy) }
            assertFailsWith<PatchException> { SdkCallbacks.apply(::classBy, build.sdkSpecs) }
            assertFailsWith<PatchException> { PremiumEdits.apply(::classBy, symbols) }
        }
    }

    private fun constructedCase(method: Method, parameters: List<String>): Pair<String, Int> {
        val instructions = method.implementation!!.instructions.toList()
        val index = instructions.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.name == "<init>" && ref.parameterTypes.map(CharSequence::toString) == parameters
        }
        assertTrue(index >= 0, "Expected synthetic constructor in $method")
        val constructor = (instructions[index] as ReferenceInstruction).reference as MethodReference
        val discriminator = instructions.take(index).filterIsInstance<WideLiteralInstruction>().last().wideLiteral.toInt()
        return constructor.definingClass to discriminator
    }

    private fun switchCase(method: Method, key: Int): List<Instruction> {
        var offset = 0
        val instructions = method.implementation!!.instructions.associateBy { instruction ->
            offset.also { offset += instruction.codeUnits }
        }
        val dispatch = instructions.entries.first { it.value.opcode == Opcode.PACKED_SWITCH }
        val payloadOffset = (dispatch.value as OffsetInstruction).codeOffset
        val payload = instructions.getValue(dispatch.key + payloadOffset) as SwitchPayload
        val branch = payload.switchElements.singleOrNull { it.key == key }
        val defaultOffset = dispatch.value.codeUnits
        val branchOffset = assertNotNull(branch, "Missing explicit switch case $key in $method").offset
        val endOffset = (payload.switchElements.map { it.offset } + defaultOffset)
            .filter { it > branchOffset }.minOrNull() ?: payloadOffset
        return instructions.entries.filter { it.key - dispatch.key in branchOffset until endOffset }.map { it.value }
            .takeWhile { it.opcode != Opcode.RETURN_VOID && it.opcode != Opcode.RETURN_OBJECT }
    }

    private fun dex(bytes: ByteArray): Set<ClassDef> = DexBackedDexFile.fromInputStream(
        Opcodes.getDefault(), ByteArrayInputStream(bytes)).classes
}
