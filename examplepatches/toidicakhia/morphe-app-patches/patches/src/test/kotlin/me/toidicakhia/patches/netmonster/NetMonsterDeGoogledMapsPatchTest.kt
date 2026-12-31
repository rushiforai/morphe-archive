package me.toidicakhia.patches.netmonster

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NetMonsterDeGoogledMapsPatchTest {
    @Test
    fun `patch metadata targets NetMonster, is opt-in, and declares dependencies`() {
        assertEquals("De-Googled Maps support", netMonsterDeGoogledMapsPatch.name)
        assertFalse(netMonsterDeGoogledMapsPatch.default)
        assertNotNull(netMonsterDeGoogledMapsPatch.description)
        assertTrue(netMonsterDeGoogledMapsPatch.compatibility?.contains(NETMONSTER_COMPATIBILITY) == true)
        assertTrue(netMonsterBypassPairIpPatch in netMonsterDeGoogledMapsPatch.dependencies)
        assertTrue(netMonsterDeGoogledMapsManifestPatch in netMonsterDeGoogledMapsPatch.dependencies)
    }

    @Test
    fun `maps package option defaults to the microG clone and rejects other values`() {
        @Suppress("UNCHECKED_CAST")
        val option = netMonsterDeGoogledMapsPatch.options["mapsPackageName"] as Option<String>
        assertEquals(DEGOOGLED_MICROG_MAPS_PACKAGE_NAME, option.default)
        assertEquals("org.ungoogled.android.apps.maps.microg", DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)
        assertEquals("org.ungoogled.android.apps.maps", DEGOOGLED_MAPS_PACKAGE_NAME)
        assertEquals("com.google.android.apps.maps", STOCK_GOOGLE_MAPS_PACKAGE_NAME)
        try {
            option.value = DEGOOGLED_MAPS_PACKAGE_NAME
            assertEquals(DEGOOGLED_MAPS_PACKAGE_NAME, option.value)
            assertFailsWith<OptionException.ValueValidationException> {
                option.value = STOCK_GOOGLE_MAPS_PACKAGE_NAME
            }
            assertFailsWith<OptionException.ValueValidationException> {
                option.value = "not a package"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                option.value = ""
            }
        } finally {
            option.reset()
        }
    }

    private fun buildStaticIntentMethod(
        name: String,
        registers: Int,
        body: String,
    ): MutableMethod {
        val params = listOf(
            ImmutableMethodParameter("D", emptySet(), null),
            ImmutableMethodParameter("D", emptySet(), null),
        )
        val staging = ImmutableMethod(
            "Luadl;",
            name,
            params,
            "Landroid/content/Intent;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(registers),
        ).toMutable()
        staging.addInstructions(0, body)
        val original = ImmutableMethod(
            "Luadl;",
            name,
            params,
            "Landroid/content/Intent;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            staging.implementation,
        )
        val mutableClass = ImmutableClassDef(
            "Luadl;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(original),
        ).toMutable()
        return mutableClass.methods.single()
    }

    @Test
    fun `intent rewrite pins the package before returning the maps intent`() {
        val method = buildStaticIntentMethod(
            name = "oqaaz",
            registers = 7,
            body = """
                const-string v2, "google.navigation:q="
                return-object v0
            """.trimIndent(),
        )

        assertEquals(1, rewriteMapsIntentPackage(method, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME))

        val instructions = method.implementation!!.instructions.toList()
        val tail = instructions.takeLast(4)
        assertEquals(Opcode.CONST_STRING, tail[0].opcode)
        assertEquals(
            DEGOOGLED_MICROG_MAPS_PACKAGE_NAME,
            ((tail[0] as ReferenceInstruction).reference as StringReference).string,
        )
        assertEquals(2, (tail[0] as OneRegisterInstruction).registerA)
        val invoke = tail[1]
        assertEquals(Opcode.INVOKE_VIRTUAL, invoke.opcode)
        val invokeReference = (invoke as ReferenceInstruction).reference as MethodReference
        assertEquals("Landroid/content/Intent;", invokeReference.definingClass)
        assertEquals("setPackage", invokeReference.name)
        assertEquals("Ljava/lang/String;", invokeReference.parameterTypes.single().toString())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, tail[2].opcode)
        assertEquals(Opcode.RETURN_OBJECT, tail[3].opcode)
    }

    @Test
    fun `intent rewrite rejects methods with too few local registers`() {
        val method = buildStaticIntentMethod(
            name = "oqaaz",
            registers = 6,
            body = """
                const-string v2, "google.navigation:q="
                return-object v0
            """.trimIndent(),
        )

        assertFailsWith<PatchException> {
            rewriteMapsIntentPackage(method, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)
        }
    }

    @Test
    fun `manifest helper adds the clone to queries once`() {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        val root = doc.createElement("manifest")
        doc.appendChild(root)
        val queries = doc.createElement("queries")
        root.appendChild(queries)
        val stock = doc.createElement("package")
        stock.setAttribute("android:name", STOCK_GOOGLE_MAPS_PACKAGE_NAME)
        queries.appendChild(stock)

        applyNetMonsterDeGoogledMapsManifest(doc, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)
        applyNetMonsterDeGoogledMapsManifest(doc, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)

        val packages = (0 until queries.childNodes.length).mapNotNull {
            (queries.childNodes.item(it) as? Element)?.getAttribute("android:name")
        }
        assertEquals(
            listOf(STOCK_GOOGLE_MAPS_PACKAGE_NAME, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME),
            packages,
        )
    }

    @Test
    fun `manifest helper creates queries when the manifest has none`() {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        val root = doc.createElement("manifest")
        doc.appendChild(root)

        applyNetMonsterDeGoogledMapsManifest(doc, DEGOOGLED_MAPS_PACKAGE_NAME)

        val queries = doc.getElementsByTagName("queries").item(0) as Element
        val pkg = queries.getElementsByTagName("package").item(0) as Element
        assertEquals(DEGOOGLED_MAPS_PACKAGE_NAME, pkg.getAttribute("android:name"))
    }
}
