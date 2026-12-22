package me.toidicakhia.patches.gnav

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.misc.DEGOOGLED_MAPS_PACKAGE_NAME
import me.toidicakhia.patches.gnav.misc.DEGOOGLED_MICROG_MAPS_PACKAGE_NAME
import me.toidicakhia.patches.gnav.misc.STOCK_GOOGLE_MAPS_PACKAGE_NAME
import me.toidicakhia.patches.gnav.misc.applyDeGoogledMapsManifest
import me.toidicakhia.patches.gnav.misc.gnavDeGoogledMapsManifestPatch
import me.toidicakhia.patches.gnav.misc.gnavDeGoogledMapsSupportPatch
import me.toidicakhia.patches.gnav.misc.rewriteStockMapsPackageLiterals
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class GNavDeGoogledMapsPatchTest {
    @Test
    fun `patch metadata targets G Navigation, is opt-in, and declares dependencies`() {
        assertEquals("De-Googled Maps support", gnavDeGoogledMapsSupportPatch.name)
        assertFalse(gnavDeGoogledMapsSupportPatch.default)
        assertNotNull(gnavDeGoogledMapsSupportPatch.description)
        assertTrue(gnavDeGoogledMapsSupportPatch.compatibility?.contains(GNAV_COMPATIBILITY) == true)
        assertTrue(gnavBypassIntegrityPatch in gnavDeGoogledMapsSupportPatch.dependencies)
        assertTrue(gnavDeGoogledMapsManifestPatch in gnavDeGoogledMapsSupportPatch.dependencies)
    }

    @Test
    fun `maps package option defaults to the microG clone and rejects other values`() {
        @Suppress("UNCHECKED_CAST")
        val option = gnavDeGoogledMapsSupportPatch.options["mapsPackageName"] as Option<String>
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

    @Test
    fun `literal rewrite replaces only stock Maps package strings`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lcom/gnavigation/mobile/MainActivity;",
                "checkMaps",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            1,
                            ImmutableStringReference(STOCK_GOOGLE_MAPS_PACKAGE_NAME),
                        ),
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            2,
                            ImmutableStringReference("com.huawei.maps.app"),
                        ),
                        ImmutableInstruction21c(
                            Opcode.CONST_STRING,
                            3,
                            ImmutableStringReference(STOCK_GOOGLE_MAPS_PACKAGE_NAME),
                        ),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertEquals(2, rewriteStockMapsPackageLiterals(method, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME))

        val literals = method.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
        }
        assertEquals(
            listOf(
                DEGOOGLED_MICROG_MAPS_PACKAGE_NAME,
                "com.huawei.maps.app",
                DEGOOGLED_MICROG_MAPS_PACKAGE_NAME,
            ),
            literals,
        )
        assertEquals(0, rewriteStockMapsPackageLiterals(method, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME))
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

        applyDeGoogledMapsManifest(doc, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)
        applyDeGoogledMapsManifest(doc, DEGOOGLED_MICROG_MAPS_PACKAGE_NAME)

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

        applyDeGoogledMapsManifest(doc, DEGOOGLED_MAPS_PACKAGE_NAME)

        val queries = doc.getElementsByTagName("queries").item(0) as Element
        val pkg = queries.getElementsByTagName("package").item(0) as Element
        assertEquals(DEGOOGLED_MAPS_PACKAGE_NAME, pkg.getAttribute("android:name"))
    }
}