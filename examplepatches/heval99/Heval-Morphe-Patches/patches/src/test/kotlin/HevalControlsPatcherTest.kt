import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.HevalRegistryCodec
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalControlsPatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "me.kavishdevar.librepods"
private const val VERSION = "1.0.4-play"
private const val VERSION_CODE = 100040301

/** A plain stock screen of that app that a Root Mount install can open as our settings screen. */
private const val MOUNT_HOST = "com.mikepenz.aboutlibraries.ui.LibsActivity"
private const val EXTENSION = "Lapp/template/extension/hevalcontrols/"

/**
 * Runs the Heval Controls host and a test-only feature patch through the real patcher. The patches
 * are built here and never enter the bundle; any small APK in `apks/` works that has a component
 * factory and a plain screen of its own for the mount host (LibrePods, ~11 MB).
 */
class HevalControlsPatcherTest {

    @TempDir
    lateinit var workDir: File

    private val feature = HevalFeature(
        id = "test.gate",
        name = "Test gate",
        description = "Gated at runtime by the Patch settings test.",
        // A section of HevalGroup.BY_CATEGORY: the patch files the row under its group.
        category = "Behaviour",
        default = false,
    )

    /** A list setting, registered through the host from the same feature patch. */
    private val listFeature = HevalListFeature(
        id = "test.hidden_items",
        name = "Hidden items",
        description = "Items picked here are hidden by the Patch settings test.",
        // A section the table does not know, with its own group.
        category = "Test",
        group = HevalGroup.CONTENT,
    )

    /** The method the feature patch gated, found the same way in both runs. */
    private var gated: String? = null

    private fun patch(run: String): List<ClassDef> {
        val apk = File(repoRoot(), "apks/librepods/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val host = hevalControlsPatch(
            Compatibility(
                name = "LibrePods",
                packageName = PKG,
                apkFileType = ApkFileType.APK,
                appIconColor = 0xD0BCFF,
                targets = listOf(AppTarget(version = VERSION, versionCode = VERSION_CODE)),
            ),
            mountHost = MOUNT_HOST,
        )
        val featurePatch = host.featurePatch(feature) {
            // Any concrete boolean method of the app with a local register.
            var target: Pair<String, String>? = null
            classDefForEach { classDef ->
                if (target != null || classDef.type.startsWith(EXTENSION)) return@classDefForEach
                classDef.methods.firstOrNull { it.isGateable() }?.let { target = classDef.type to it.name }
            }
            val (type, name) = target ?: error("no gateable boolean method")
            val method = mutableClassDefBy(type).methods.first { it.name == name && it.isGateable() }
            gated = "$type->$name"
            method.hevalReturnEarly(feature.id, true)
            // Registered before the feature itself (featurePatch registers after its block).
            host.register(listFeature)
        }

        return applyPatches(
            apk = apk,
            workDir = workDir.resolve(run),
            pkg = PKG,
            version = VERSION,
            patchNames = setOf("Patch settings", feature.name),
            allPatches = setOf(host.patch, featurePatch),
        )
    }

    @Test
    fun hostMergesTheExtensionWritesTheRegistryAndAddsTheManifestComponents() {
        val classes = patch("first")
        val byType = classes.associateBy { it.type }

        // The extension classes are merged into the emitted dex.
        listOf(
            "HevalSettings;", "Registry;", "RegistryCodec;", "CrashGuard;", "InitProvider;", "PrefsStore;",
            "ui/HevalControlsActivity;", "ui/ListPicker;", "ui/OptionImageLoader;", "ui/Views;", "ui/Palette;",
            "ui/Diagnostics;", "ui/Icons;", "ui/CalmMode;", "ui/ImageRefresh;", "ui/RowInfo;",
            "ui/Preview;", "ui/PreviewScene;", "ui/PreviewPictures;",
            "Groups;", "SettingsLayout;", "SettingsSearch;", "SettingsTransfer;",
        ).forEach { assertTrue("$EXTENSION$it" in byType, "$EXTENSION$it is not in the patched dex") }

        // Readability (2026-11-11): the secondary text colour and two-line descriptions.
        assertTrue(byType.getValue("${EXTENSION}ui/Palette;").fields.any { it.name == "secondary" && it.type == "I" })
        assertTrue(byType.getValue("${EXTENSION}ui/Views;").methods.any { it.name == "description" && it.returnType == "Landroid/widget/TextView;" })
        // The activity and its inner classes (FeatureRow, ChoiceRow, ...).
        val activityCalls = classes.filter { it.type.startsWith("${EXTENSION}ui/HevalControlsActivity") }.flatMap { it.methods }.flatMap { method ->
            method.implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }.orEmpty()
        }
        // Patch settings 2.0 (2026-12-19): home categories and pages come from SettingsLayout, search from
        // SettingsSearch, file export/import from SettingsTransfer; the screen reads settings without marking hooks.
        listOf("SettingsLayout;" to "of", "SettingsSearch;" to "search", "SettingsTransfer;" to "parse",
            "HevalSettings;" to "stateOf").forEach { (type, name) ->
            assertTrue(activityCalls.any { it.definingClass == "$EXTENSION$type" && it.name == name },
                "HevalControlsActivity does not call ${type.removeSuffix(";")}.$name")
        }
        assertTrue(activityCalls.none { it.definingClass == "${EXTENSION}HevalSettings;" && it.name == "isEnabled" },
            "HevalControlsActivity calls HevalSettings.isEnabled, which marks a hook as reached")
        // Issue #274: the info button of a cut description and its full-text dialog.
        listOf("isCut", "notes", "label").forEach { name ->
            assertTrue(activityCalls.any { it.definingClass == "${EXTENSION}ui/RowInfo;" && it.name == name },
                "HevalControlsActivity does not call RowInfo.$name")
        }
        // Issue #275: the dialog draws the settings that have a scene.
        assertTrue(activityCalls.any { it.definingClass == "${EXTENSION}ui/PreviewScene;" && it.name == "of" })
        assertTrue(activityCalls.any { it.definingClass == "${EXTENSION}ui/Preview;" && it.name == "<init>" })

        // Registry getters were rewritten.
        val registry = byType.getValue("${EXTENSION}Registry;")
        val encoded = registry.constString("encoded")
        assertEquals(HevalRegistryCodec.encode(HevalGroup.filed(listOf(listFeature, feature))), encoded)
        // The list record carries the kind field; the switch record does not. Every record names its home group
        // (field 14): the list its own, the switch the one of its section.
        val listRecord = encoded.lines().single { it.startsWith("${listFeature.id}\t") }.split('\t')
        assertEquals("list", listRecord[8], encoded)
        assertEquals(HevalGroup.CONTENT, listRecord.getOrNull(13), encoded)
        val switchRecord = encoded.lines().single { it.startsWith("${feature.id}\t") }.split('\t')
        assertEquals("", switchRecord[8], encoded)
        assertEquals(HevalGroup.NAVIGATION, switchRecord.getOrNull(13), encoded)
        assertEquals("$VERSION ($VERSION_CODE)", registry.constString("patchedAppVersion"))
        assertTrue(registry.constString("bundleVersion").isNotBlank())

        // A mount install keeps the stock manifest: the app's own factory opens our screen as this one.
        assertMountHost(classes, MOUNT_HOST)

        // The feature's method starts with the gate.
        val (type, name) = gated!!.split("->")
        val method = byType.getValue(type).methods.first { it.name == name && it.isGateable(allowGated = true) }
        val instructions = method.instructions()
        assertEquals(feature.id, ((instructions[0] as ReferenceInstruction).reference as StringReference).string)
        val call = (instructions[1] as ReferenceInstruction).reference as MethodReference
        assertEquals("$HEVAL_SETTINGS_CLASS->isEnabled", "${call.definingClass}->${call.name}")
        assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ), instructions.subList(2, 4).map { it.opcode })

        // Manifest: non-exported provider with a high initOrder and non-exported activity, no alias.
        val manifestFile = workDir.walkTopDown()
            .firstOrNull { it.name == "AndroidManifest.xml" && it.readText().contains("hevalcontrols") }
            ?: error("no decoded AndroidManifest.xml with Heval Controls under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        fun elements(tag: String) = manifest.getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }
        val provider = elements("provider").single { it.getAttribute("android:name").endsWith(".hevalcontrols.InitProvider") }
        assertEquals("$PKG.hevalcontrols", provider.getAttribute("android:authorities"))
        assertEquals("false", provider.getAttribute("android:exported"))
        assertEquals("1000", provider.getAttribute("android:initOrder"))
        val activity = elements("activity").single { it.getAttribute("android:name").endsWith(".ui.HevalControlsActivity") }
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("Patch settings", activity.getAttribute("android:label"))
        assertTrue(elements("activity-alias").none { it.getAttribute("android:targetActivity").contains("hevalcontrols") })

        // A second run in the same JVM writes the same registry (the host starts empty each run).
        val again = patch("second").associateBy { it.type }.getValue("${EXTENSION}Registry;")
        assertEquals(HevalRegistryCodec.encode(HevalGroup.filed(listOf(listFeature, feature))), again.constString("encoded"))
    }

    private fun Method.isGateable(allowGated: Boolean = false): Boolean {
        val implementation = implementation ?: return false
        if (returnType != "Z" || AccessFlags.ABSTRACT.isSet(accessFlags)) return false
        val self = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
        val parameters = self + parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
        if (implementation.registerCount <= parameters) return false
        val first = implementation.instructions.firstOrNull() ?: return false
        if (allowGated) return true
        return first.opcode != Opcode.CONST_STRING
    }

    /** The string a rewritten `returnEarly(String)` getter returns. */
    private fun ClassDef.constString(name: String): String {
        val first = methods.single { it.name == name }.instructions().first()
        assertTrue(first.opcode == Opcode.CONST_STRING || first.opcode == Opcode.CONST_STRING_JUMBO, "$name was not rewritten")
        return ((first as ReferenceInstruction).reference as StringReference).string
    }
}
