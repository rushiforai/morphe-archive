package app.hushmessenger.patches.misc

import app.hushmessenger.patches.MessengerTarget
import app.hushmessenger.patches.controls.lifecycleManifest
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.w3c.dom.Element
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * #256: settings' App lock row opens Messenger's App lock page by class name. Every supported build has to declare that
 * page, ship it as Messenger's settings screen, and open the same class from its own Privacy and safety row.
 */
class AppLockPageTest {
    private val stockSettingsScreen = "Lcom/facebook/messaging/settings/surface/MessengerSettingActivity;"
    private val stockRow = "Lcom/facebook/messaging/authapplock/plugins/core/privacysettings/AppLockPrivacySettings;"

    /** The page the extension opens, read from its source so the test follows any rename there. */
    private fun extensionPage(): String {
        val folder = File("../extensions/messenger/src/main/java/app/hushmessenger/extension").takeIf { it.isDirectory }
            ?: File("extensions/messenger/src/main/java/app/hushmessenger/extension")
        val source = folder.resolve("AppLock.java")
        assertTrue(source.isFile, "The extension's App lock route is missing: $source")
        val page = Regex("""static final String PAGE = "([A-Za-z0-9_.$]+)";""").find(source.readText())?.groupValues?.get(1)
        return assertNotNull(page, "AppLock.PAGE isn't a plain class name")
    }

    @Test fun everyStockBuildDeclaresAndOpensTheAppLockPageTheRowNames() {
        val page = extensionPage()
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(MessengerTarget.VERSION_CODES.size, apks.size)
        val type = "L" + page.replace('.', '/') + ";"
        for (apk in apks) {
            val code = apk.fileName.toString()
            val activities = lifecycleManifest(apk.toFile()).getElementsByTagName("activity").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }.filter { it.getAttribute("android:name") == page }
            }
            assertEquals(1, activities.size, "$code declares $page")
            assertTrue(activities.single().getAttribute("android:enabled") != "false", "$code keeps $page enabled")
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes: List<ClassDef> = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val screen = classes.singleOrNull { it.type == type }
            assertNotNull(screen, "$code ships $type")
            assertEquals(stockSettingsScreen, screen.superclass, code)
            // Messenger's own row: a const-class of the same page next to its "app_lock" key, in one method.
            val row = classes.singleOrNull { it.type == stockRow }
            assertNotNull(row, "$code ships $stockRow")
            val opens = row.methods.filter { method ->
                val body = method.implementation?.instructions?.toList() ?: emptyList()
                body.any { it.opcode == Opcode.CONST_CLASS && ((it as ReferenceInstruction).reference as TypeReference).type == type } &&
                    body.any { it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == "app_lock" }
            }
            assertEquals(1, opens.size, "$code: Messenger's App lock row opens $page")
            println("$code: App lock page ${screen.type}, opened by ${opens.single().name}")
        }
    }
}
