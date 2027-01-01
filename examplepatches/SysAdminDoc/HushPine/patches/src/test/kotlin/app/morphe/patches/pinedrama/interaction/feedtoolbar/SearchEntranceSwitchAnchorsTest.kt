package app.morphe.patches.pinedrama.interaction.feedtoolbar

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Keep the search button answers the one method that reads PineDrama's server switch for search
 * (#16). Each declared build has exactly one, nothing else in the app reads the switch around it,
 * and both places that lost their search button ask it: Home's top-right icons and the mini drama
 * service Discover goes through.
 */
class SearchEntranceSwitchAnchorsTest {
    private val model = "Lcom/ss/android/ugc/aweme/hometab/base/ab/PineDramaGlobalSearchEntranceModel;"

    @Test
    fun `each declared build has one search switch and Home and Discover ask it`() {
        Fixtures.forEachDeclared { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val taken = mutableListOf<Pair<ClassDef, Method>>()
            val readers = mutableSetOf<String>()
            val callers = mutableMapOf<String, MutableSet<String>>()
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) {
                    for (method in classDef.methods) {
                        val implementation = method.implementation ?: continue
                        if (SearchEntranceSwitchFingerprint.takes(method, classDef)) taken += classDef to method
                        for (instruction in implementation.instructions) {
                            val reference = (instruction as? ReferenceInstruction)?.reference
                            if (reference is FieldReference && instruction.opcode == Opcode.IGET &&
                                reference.definingClass == model
                            ) {
                                readers += "${classDef.type}->${method.name}"
                            }
                            if (reference is MethodReference && reference.returnType == "Z" &&
                                reference.definingClass.endsWith("SearchAppDiffProtocol;")
                            ) {
                                callers.getOrPut("${reference.definingClass}->${reference.name}") { mutableSetOf() } +=
                                    classDef.type
                            }
                        }
                    }
                }
            }

            assertEquals("${apk.name}: ${taken.map { it.second.name }}", 1, taken.size)
            val (classDef, method) = taken.single()
            assertEquals("${apk.name}: the switch is read somewhere else too",
                setOf("${classDef.type}->${method.name}"), readers)
            assertTrue("${apk.name}: no return to wrap",
                method.implementation!!.instructions.any { it.opcode == Opcode.RETURN })

            // The app asks through the interface the class implements.
            val asking = (classDef.interfaces + classDef.type)
                .flatMap { callers["$it->${method.name}"].orEmpty() }.map { it.substringAfterLast('/') }
            assertTrue("${apk.name}: Home's icons don't ask it: $asking", "DramaTabConfigServiceImpl;" in asking)
            assertTrue("${apk.name}: Discover's service doesn't ask it: $asking", "MiniDramaHostServiceImpl;" in asking)
        }
    }

    /**
     * The search results tab builder is one method, and with the hook a yes from the switch jumps
     * straight to its tab service call, past the listed-tab and module check (#16).
     */
    @Test
    fun `the search tab builder is one method and a yes jumps to its tab service`() {
        Fixtures.forEachDeclared { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val builders = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .flatMap { it.methods.asSequence() }
                .filter(::isSearchTabBuilder).toList()
            assertEquals("${apk.name}: ${builders.map { "${it.definingClass}->${it.name}" }}", 1, builders.size)
            val builder = MutableMethod(builders.single())
            builder.skipSearchTabGate()
            val instructions = builder.implementation!!.instructions.toList()
            val ask = instructions[0].getReference<MethodReference>()
            assertEquals("Lapp/morphe/extension/pinedrama/featurecontrols/FeatureControls;", ask?.definingClass)
            assertEquals("keepSearchTabs", ask?.name)
            assertEquals(Opcode.MOVE_RESULT, instructions[1].opcode)
            assertEquals(Opcode.IF_NEZ, instructions[2].opcode)
            val landing = instructions[(instructions[2] as BuilderOffsetInstruction).target.location.index]
            assertEquals(Opcode.INVOKE_STATIC, landing.opcode)
            assertEquals("Lcom/ss/android/ugc/aweme/search/df/api/vertical/ISearchVerticalTabAabService;",
                landing.getReference<MethodReference>()?.returnType)
        }
    }
}
