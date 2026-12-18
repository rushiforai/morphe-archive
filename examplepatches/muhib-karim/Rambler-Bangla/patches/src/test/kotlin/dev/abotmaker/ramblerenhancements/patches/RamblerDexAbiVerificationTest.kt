package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.objectweb.asm.ClassReader
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.InvokeDynamicInsnNode
import org.objectweb.asm.tree.LdcInsnNode
import java.io.File

/**
 * Verifies that every Rambler runtime method descriptor and {@code RamblerDynamicConfig}
 * static field referenced by compiled Rambler patches actually exists with matching
 * visibility, static access, and exact JVM descriptor inside the freshly built
 * {@code extensions/rambler-enhancements.rve} DEX artifact.
 */
class RamblerDexAbiVerificationTest {
    private data class MethodSignature(
        val owner: String,
        val name: String,
        val descriptor: String,
    ) {
        override fun toString(): String = "$owner->$name$descriptor"
    }

    private data class FieldSignature(
        val owner: String,
        val name: String,
        val type: String,
    ) {
        override fun toString(): String = "$owner->$name:$type"
    }

    @Test
    fun `every Rambler patch method descriptor exists as public static in rambler-enhancements DEX`() {
        val dex = loadRamblerExtensionDex()
        val dexMethods = hashMapOf<MethodSignature, Int>()
        val dexClasses = hashMapOf<String, Int>()
        for (classDef in dex.classes) {
            dexClasses[classDef.type] = classDef.accessFlags
            for (method in classDef.methods) {
                val descriptor = method.parameterTypes.joinToString(
                    prefix = "(",
                    postfix = ")${method.returnType}",
                    separator = "",
                )
                dexMethods[MethodSignature(classDef.type, method.name, descriptor)] =
                    method.accessFlags
            }
        }

        val referencedMethods = scanCompiledRamblerPatchMethodReferences()
        assertTrue(
            "Expected >= 35 unique Rambler DEX method references from compiled patches, " +
                "found ${referencedMethods.size}",
            referencedMethods.size >= 35,
        )
        assertTrue(
            "Expected captureVoiceIconModule in compiled patch references",
            MethodSignature(
                OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE,
                "captureVoiceIconModule",
                "(Ljava/lang/Object;)V",
            ) in referencedMethods,
        )
        assertTrue(
            "Expected maybeRewriteVoiceAccessPoint in compiled patch references",
            MethodSignature(
                OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE,
                "maybeRewriteVoiceAccessPoint",
                "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
            ) in referencedMethods,
        )

        val mismatches = mutableListOf<String>()
        for (ref in referencedMethods.sortedBy(MethodSignature::toString)) {
            val ownerFlags = dexClasses[ref.owner]
            if (ownerFlags != null && !AccessFlags.PUBLIC.isSet(ownerFlags)) {
                mismatches += "OWNER CLASS NOT PUBLIC in rambler-enhancements.rve: ${ref.owner} (referenced by $ref)"
            }
            val accessFlags = dexMethods[ref]
            if (accessFlags == null) {
                val sameName = dexMethods.keys
                    .filter { it.owner == ref.owner && it.name == ref.name }
                    .map { it.descriptor }
                    .sorted()
                mismatches += if (sameName.isEmpty()) {
                    "MISSING method in rambler-enhancements.rve: $ref"
                } else {
                    "DESCRIPTOR MISMATCH for $ref (actual in DEX: $sameName)"
                }
            } else {
                if (!AccessFlags.STATIC.isSet(accessFlags)) {
                    mismatches += "NOT STATIC in rambler-enhancements.rve: $ref"
                }
                if (!AccessFlags.PUBLIC.isSet(accessFlags)) {
                    mismatches += "NOT PUBLIC in rambler-enhancements.rve: $ref"
                }
            }
        }

        // Also ensure RamblerEnhancementsActivity and RamblerDynamicConfig are packaged.
        val requiredTypes = listOf(
            "L${SETTINGS_ACTIVITY_CLASS.replace('.', '/')};",
            DYNAMIC_CONFIG_TYPE,
            BANGLA_LITE_RUNTIME_TYPE,
        )
        for (requiredType in requiredTypes) {
            if (requiredType !in dexClasses) {
                mismatches += "MISSING required class in rambler-enhancements.rve: $requiredType"
            }
        }

        assertEquals(emptyList<String>(), mismatches)
    }

    @Test
    fun `every RamblerDynamicConfig field written by clinit rewriter exists in rambler-enhancements DEX`() {
        val dex = loadRamblerExtensionDex()
        val configDexClass = dex.classes.singleOrNull { it.type == DYNAMIC_CONFIG_TYPE }
            ?: error("Missing $DYNAMIC_CONFIG_TYPE in rambler-enhancements.rve")
        val dexStaticFields = configDexClass.staticFields.associate { field ->
            FieldSignature(configDexClass.type, field.name, field.type) to field.accessFlags
        }

        val dummyConfigClass = MutableClass(
            ImmutableClassDef(
                DYNAMIC_CONFIG_TYPE,
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        val allFeaturesState = RamblerPatchRunState().apply {
            selectedFeatures.addAll(RamblerFeature.values())
            rowSwipeTouchHookInstalled = true
        }
        rewriteDynamicConfigClinitOnClass(dummyConfigClass, allFeaturesState)

        val clinit = dummyConfigClass.methods.single { it.name == "<clinit>" }
        val writtenFields = linkedSetOf<FieldSignature>()
        for (insn in clinit.implementation!!.instructions) {
            if (insn.opcode == Opcode.SPUT_BOOLEAN || insn.opcode == Opcode.SPUT_OBJECT) {
                val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    ?: continue
                writtenFields += FieldSignature(
                    owner = fieldRef.definingClass,
                    name = fieldRef.name,
                    type = fieldRef.type,
                )
            }
        }

        assertTrue(
            "Expected >= 150 static fields written by rewriteDynamicConfigClinitOnClass, " +
                "found ${writtenFields.size}",
            writtenFields.size >= 150,
        )
        for (requiredName in listOf(
            "VOICE_ICON_REFRESH_METHOD",
            "VOICE_ICON_CONTEXT_FIELD",
            "VOICE_ICON_STATE_FIELD",
            "AP_TO_BUILDER_METHOD",
            "AP_BUILDER_ICON_RES_METHOD",
            "AP_BUILDER_PRESS_KEY_METHOD",
        )) {
            assertTrue(
                "Missing $requiredName in writtenFields",
                FieldSignature(DYNAMIC_CONFIG_TYPE, requiredName, "Ljava/lang/String;") in writtenFields,
            )
        }

        val mismatches = mutableListOf<String>()
        for (field in writtenFields.sortedBy(FieldSignature::toString)) {
            val accessFlags = dexStaticFields[field]
            if (accessFlags == null) {
                mismatches += "MISSING static field in rambler-enhancements.rve: $field"
            } else if (!AccessFlags.PUBLIC.isSet(accessFlags) || !AccessFlags.STATIC.isSet(accessFlags)) {
                mismatches += "FIELD NOT PUBLIC STATIC in rambler-enhancements.rve: $field"
            }
        }

        assertEquals(emptyList<String>(), mismatches)
    }

    private fun loadRamblerExtensionDex(): DexBackedDexFile {
        val outputDir = File(
            requireNotNull(System.getProperty("rambler.runtimeAbiOutputDirectory")) {
                "Missing system property rambler.runtimeAbiOutputDirectory"
            },
        )
        require(outputDir.isDirectory) {
            "Rambler extension output directory not found: $outputDir"
        }
        val artifacts = outputDir.walkTopDown()
            .filter { file -> file.isFile && file.extension == "rve" }
            .toList()
        val dexFile = artifacts.singleOrNull()
            ?: error("Expected exactly 1 .rve artifact under $outputDir, found $artifacts")
        return dexFile.inputStream().buffered().use { input ->
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), input)
        }
    }

    private fun scanCompiledRamblerPatchMethodReferences(): Set<MethodSignature> {
        val classesRoot = File(
            requireNotNull(System.getProperty("gboard.compiledPatchClasses")) {
                "Missing system property gboard.compiledPatchClasses"
            },
        )
        val ramblerPatchesDir = File(classesRoot, "dev/abotmaker/ramblerenhancements/patches")
        require(ramblerPatchesDir.isDirectory) {
            "Compiled Rambler patch classes not found: $ramblerPatchesDir"
        }

        val stringPool = linkedSetOf<String>()
        ramblerPatchesDir.walkTopDown()
            .filter { file -> file.isFile && file.extension == "class" }
            .forEach { classFile ->
                val node = ClassNode()
                ClassReader(classFile.readBytes()).accept(node, ClassReader.SKIP_DEBUG)
                node.fields.forEach { field ->
                    (field.value as? String)?.let(stringPool::add)
                }
                node.methods.forEach { method ->
                    val insns = method.instructions ?: return@forEach
                    for (insn in insns) {
                        when (insn) {
                            is LdcInsnNode -> (insn.cst as? String)?.let(stringPool::add)
                            is InvokeDynamicInsnNode -> {
                                insn.bsmArgs?.forEach { arg ->
                                    if (arg is String) {
                                        stringPool += arg
                                    }
                                }
                            }
                        }
                    }
                }
            }

        val refs = linkedSetOf<MethodSignature>()
        for (candidate in stringPool) {
            for (match in RAMBLER_METHOD_DESCRIPTOR_REGEX.findAll(candidate)) {
                refs += MethodSignature(
                    owner = match.groupValues[1],
                    name = match.groupValues[2],
                    descriptor = match.groupValues[3],
                )
            }
        }
        return refs
    }

    private companion object {
        val RAMBLER_METHOD_DESCRIPTOR_REGEX = Regex(
            """(L(?:dev/abotmaker/ramblerenhancements|com/akshaykadam/pixelboard)[A-Za-z0-9_/$]+;)->([A-Za-z0-9_$<>]+)(\([A-Za-z0-9_/$;\[\$]*\)(?:\[*(?:[ZBCSIJFD]|L[A-Za-z0-9_/$]+;)|V))""",
        )
    }
}
