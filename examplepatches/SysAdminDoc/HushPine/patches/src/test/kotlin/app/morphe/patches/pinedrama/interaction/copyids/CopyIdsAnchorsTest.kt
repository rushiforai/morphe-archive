package app.morphe.patches.pinedrama.interaction.copyids

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.interaction.sharesheet.ShareSnapshotFingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Where Copy bio and IDs meets PineDrama, held to every PineDrama build the bundle declares: both
 * bio binds with their text view and two free registers, the share model builder's one package,
 * and the action and apps panels the button row goes in.
 */
class CopyIdsAnchorsTest {
    @Test
    fun `the bio binds, the share package and both share panels resolve on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = HashMap<String, ClassDef>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
            }
            val version = Fixtures.versionOf(apk)
            fun matches(fingerprint: app.morphe.patcher.Fingerprint) = classes.values.flatMap { classDef ->
                classDef.methods.filter { fingerprint.takes(it, classDef) }
            }

            listOf(BioBindFingerprint, TranslatedBioBindFingerprint).forEach { fingerprint ->
                val binds = matches(fingerprint)
                assertEquals("$version: one bio bind for ${fingerprint.javaClass.simpleName}", 1, binds.size)
                val bind = binds.single()
                val text = bind.bioTextField()
                assertNotNull("$version: ${bind.definingClass} reads its bio text view", text)
                assertTrue("$version: ${text!!.name} is a field of ${bind.definingClass}",
                    classes.getValue(bind.definingClass).fields.any { it.name == text.name && it.type == TUX_TEXT_VIEW })
                assertTrue("$version: ${bind.definingClass} has two free registers",
                    bind.implementation!!.registerCount - bind.parameterRegisters() >= 2)
            }

            val snapshot = matches(ShareSnapshotFingerprint).single()
            val builder = classes.getValue(snapshot.parameterTypes.single().toString())
            assertNotNull("$version: ${builder.type} holds one BaseSharePackage", builder.sharePackageField())
            assertTrue("$version: the share model has a free register",
                snapshot.implementation!!.registerCount - snapshot.parameterRegisters() >= 1)

            val actions = sharePanelAttach(classes.values, SHARE_PANEL_MARKER)
            val apps = sharePanelAttach(classes.values, SHARE_APPS_MARKER)
            assertNotEquals("$version: the action and apps panels are different views", actions.definingClass, apps.definingClass)
        }
    }

    @Test
    fun `the patch hands each hook to the extension and registers its row`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/copyids/CopyIdsPatch.kt").readText()
        listOf(
            "->onBio(Landroid/view/View;Ljava/lang/String;)V",
            "->onSharePackage(Ljava/lang/Object;)V",
            "\"onSharePanel\"",
            "\"onAppsPanel\"",
            "SettingsStatus;->enableCopyIds()V",
        ).forEach { call -> assertTrue("CopyIdsPatch.kt names $call", call in source) }
        val repo = File("..").takeIf { File(it, "extensions").isDirectory } ?: File(".")
        val extension = File(repo, "extensions/pinedrama/src/main/java/app/morphe/extension/pinedrama/interaction/CopyIds.java").readText()
        listOf(
            "public static void onBio(@Nullable View view, @Nullable String bio)",
            "public static void onSharePackage(@Nullable Object sharePackage)",
            "public static void onSharePanel(@Nullable View panel)",
            "public static void onAppsPanel(@Nullable View panel)",
        ).forEach { declaration -> assertTrue("CopyIds declares $declaration", declaration in extension) }
    }
}
