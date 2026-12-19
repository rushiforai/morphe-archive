package app.template.patches.mydialog

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.mydialog.settings.SETTINGS_ACTIVITY
import app.template.patches.mydialog.settings.applySettingsManifest
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD
import app.template.patches.shared.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Fail-closed pins for the MyDialog Morphe settings slice.
 *
 * Every test here exists because a real defect was found in the pending work:
 *  - the launcher activity-alias violated the no-launcher-icon rule;
 *  - the boolean gate hard-coded register v0 through ensureRegisters, which
 *    breaks methods where v0 is live (verifier merge conflicts);
 *  - the settings-status stamp landed after <clinit>'s trailing return-void,
 *    i.e. dead code, so every switch rendered permanently disabled.
 */
class MyDialogSettingsSliceTest {

    // ------------------------------------------------------------------
    // Compatibility: the 18.7.3 build must be a declared target.
    // ------------------------------------------------------------------

    @Test
    fun `mydialog compatibility declares 18_7_3`() {
        for (compat in listOf(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)) {
            val target = compat.targets.firstOrNull { it.version == "18.7.3" }
            assertNotNull(
                "18.7.3 missing from ${compat.name} targets (${compat.targets.map { it.version }})",
                target,
            )
            assertTrue(
                "1130100235 missing from ${compat.name} 18.7.3 versionCodes " +
                    "(${target!!.versionCodes})",
                target.versionCodes.orEmpty().containsValue(1130100235),
            )
        }
    }

    // ------------------------------------------------------------------
    // Manifest: native entry activity only — NO launcher alias.
    // ------------------------------------------------------------------

    @Test
    fun `settings manifest adds non-exported activity and no launcher alias`() {
        val doc = emptyManifest()
        applySettingsManifest(doc)

        val application = doc.getElementsByTagName("application").item(0) as Element
        val activities = children(application, "activity")
        assertEquals(1, activities.size)
        val activity = activities.single()
        assertEquals(SETTINGS_ACTIVITY, activity.getAttribute("android:name"))
        assertEquals("false", activity.getAttribute("android:exported"))

        val aliases = children(application, "activity-alias")
        assertTrue(
            "launcher activity-alias is forbidden (no-launcher-icon rule): found $aliases",
            aliases.isEmpty(),
        )

        // Launchers must not be able to resolve the settings activity either.
        val launchers = children(application, "activity") +
            children(application, "activity-alias")
        launchers.forEach { node ->
            children(node, "intent-filter").forEach { filter ->
                children(filter, "category").forEach { category ->
                    assertFalse(
                        "settings surface must not carry LAUNCHER category",
                        category.getAttribute("android:name") == "android.intent.category.LAUNCHER",
                    )
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Boolean gate: liveness-proven register, fail-open on exhaustion.
    // ------------------------------------------------------------------

    @Test
    fun `boolean gate uses a register proven free by liveness`() {
        // v0 is read before ever being written; only v2 is written without a
        // prior read. The gate must allocate v2, never v0.
        val method = staticMethod(
            registerCount = 3,
            body = """
                invoke-static {v0}, Ltest/Sink;->take(I)V
                const/4 v2, 0x0
                return-void
            """.trimIndent(),
        )

        method.insertBooleanGate("Ltest/Hooks;->hook()Z", "return-void")

        val smali = render(method)
        assertTrue("gate must reference its hook", smali.contains("Ltest/Hooks;->hook()Z"))
        assertFalse(
            "v0 is live at the insertion point; hard-coding it corrupts the method",
            smali.contains("move-result v0"),
        )
        assertTrue(
            "gate result must live in the proven-free register v2",
            smali.contains("move-result v2"),
        )
    }

    @Test
    fun `boolean gate fails open when no register is provably free`() {
        // Every register is read before written and the only exit is a return,
        // so liveness has nothing to hand out. The gate must leave the body
        // exactly as it found it instead of corrupting it (hooks never break
        // the host app).
        val method = staticMethod(
            registerCount = 1,
            body = """
                invoke-static {v0}, Ltest/Sink;->take(I)V
                return-void
            """.trimIndent(),
        )
        val before = render(method)

        method.insertBooleanGate("Ltest/Hooks;->hook()Z", "return-void")

        val after = render(method)
        assertEquals("fail-open must not touch the body", before, after)
        assertFalse("no gate may be injected", after.contains("Ltest/Hooks;->hook()Z"))
    }

    // ------------------------------------------------------------------
    // Settings status: the enable() stamp must be reachable code.
    // ------------------------------------------------------------------

    @Test
    fun `status stamp lands before the trailing return`() {
        val clinit = staticMethod(
            registerCount = 2,
            body = "return-void",
            name = "<clinit>",
        )

        clinit.insertStatusEnable(MyDialogKeys.BEACONS)

        val count = clinit.implementation!!.instructions.count()
        val last = clinit.implementation!!.instructions.toList().last()
        assertEquals(
            "return-void must stay the final instruction (the stamp before it is the reachable one)",
            Opcode.RETURN_VOID,
            last.opcode,
        )
        assertTrue("stamp must add exactly two instructions", count == 3)
        val smali = render(clinit)
        assertTrue("stamp must load the key into a register", smali.contains("const-string"))
        assertTrue(
            "stamp must call the extension's enable()",
            smali.contains("MyDialogSettingsStatus;->enable(Ljava/lang/String;)V"),
        )
        assertTrue("stamp must carry the feature key", smali.contains("mydialog_hardened_beacons"))
    }

    // ------------------------------------------------------------------
    // Fixtures.
    // ------------------------------------------------------------------

    private fun staticMethod(registerCount: Int, body: String, name: String = "run") = MutableMethod(
        ImmutableMethod(
            "Lcom/example/Host;",
            name,
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or
                (if (name == "<clinit>") AccessFlags.CONSTRUCTOR.value else 0),
            null,
            null,
            ImmutableMethodImplementation(registerCount, emptyList(), null, null),
        ),
    ).apply {
        addInstructionsWithLabels(0, body)
    }

    /**
     * Opcode + registers + reference per instruction. dexlib2's Opcode enum
     * shadows Enum.name with a public lowercase field, so this renders the
     * smali-style mnemonic ("move-result v2"); BuilderInstruction.toString()
     * would print builder internals instead.
     */
    private fun render(method: MutableMethod): String =
        method.implementation!!.instructions.joinToString("\n") { ins ->
            val regs = ins.registersUsed.joinToString(",") { "v$it" }
            val ref = (ins as? ReferenceInstruction)?.reference?.toString().orEmpty()
            listOf(ins.opcode.name, regs, ref)
                .filter { it.isNotBlank() }
                .joinToString(" ")
        }

    private fun emptyManifest(): Document {
        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.newDocument()
        val manifest = doc.createElement("manifest")
        val application = doc.createElement("application")
        manifest.appendChild(application)
        doc.appendChild(manifest)
        return doc
    }

    private fun children(parent: Element, tag: String): List<Element> {
        val out = mutableListOf<Element>()
        var node = parent.firstChild
        while (node != null) {
            if (node is Element && node.tagName == tag) out.add(node)
            node = node.nextSibling
        }
        return out
    }
}
