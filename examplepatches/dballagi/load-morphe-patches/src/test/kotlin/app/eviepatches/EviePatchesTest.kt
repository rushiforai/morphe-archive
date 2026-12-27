package app.eviepatches

import app.eviepatches.extension.BackupArchive
import app.eviepatches.extension.BackupPreferences
import app.eviepatches.extension.FolderColours
import app.eviepatches.extension.IconSearch
import app.eviepatches.extension.MinimalLauncher
import app.eviepatches.extension.EviePreferences
import app.eviepatches.patches.compatibility.OLD_PREDICATE
import app.eviepatches.shared.ResourceOptimization
import app.eviepatches.shared.evieMinimumSdkPatch
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.reandroid.apk.ApkModule
import com.reandroid.arsc.coder.ValueCoder
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import java.util.zip.InflaterInputStream
import kotlin.math.pow
import org.w3c.dom.Element
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class EviePatchesTest {
    private enum class TestGestureAction {
        NONE, EXPAND_NOTIFICATIONS, SCREEN_LOCK_DEVICE_ADMIN, SCREEN_LOCK_WRITE_SETTINGS, EVIE_SEARCH
    }

    @Test
    fun `minimal gestures preserve shade expansion while blocking screen locks`() {
        for (action in TestGestureAction.entries) {
            val expected = if (action.name.startsWith("SCREEN_LOCK_")) TestGestureAction.NONE else action
            assertEquals(expected, MinimalLauncher.gesture(action))
        }
    }

    @Test
    fun `backup rejects invalid patch preference types and ranges`() {
        val icon = EviePreferences.ICON_SIZE_PREFIX + "example.app/.Main"
        for ((key, type, value) in listOf(
            Triple(EviePreferences.MENU_THEME, "int", 999),
            Triple(EviePreferences.MENU_THEME, "string", "Dark"),
            Triple(EviePreferences.FOLDER_SIZE, "int", 49),
            Triple(EviePreferences.FOLDER_SIZE, "int", 126),
            Triple(icon, "int", 102),
            Triple(icon, "string", "100"),
            Triple(EviePreferences.FOLDER_COLOUR, "long", 0xff112233L),
            Triple(EviePreferences.LOCATION_ENABLED, "int", 1),
        )) {
            assertThrows(IOException::class.java) {
                EviePreferences.validate("settings_storage", key, type, value)
            }
        }
        for (theme in 0..2) EviePreferences.validate("settings_storage", EviePreferences.MENU_THEME, "int", theme)
        for (size in listOf(50, 100, 125)) {
            EviePreferences.validate("settings_storage", EviePreferences.FOLDER_SIZE, "int", size)
            EviePreferences.validate("settings_storage", icon, "int", size)
        }
        EviePreferences.validate("settings_storage", EviePreferences.FOLDER_COLOUR, "int", 0xff112233.toInt())
        EviePreferences.validate("settings_storage", EviePreferences.LOCATION_ENABLED, "boolean", false)
        EviePreferences.validate("settings_storage", "native_setting", "string", "unchanged")
        assertThrows(IOException::class.java) {
            EviePreferences.validate("other_group", EviePreferences.MENU_THEME, "int", 0)
        }
    }

    @Test
    fun `theme validation handles invalid persisted values without a typed preference read`() {
        assertTrue(EviePreferences.validMenuTheme(0))
        assertTrue(EviePreferences.validMenuTheme(2))
        for (value in listOf(-1, 999, "Dark", 1L, true)) {
            assertFalse(EviePreferences.validMenuTheme(value))
        }
    }

    @Test
    fun `native bundle contains only currently declared libraries and notice`() {
        val bundle = File(requireNotNull(System.getProperty("bbc.patches.bundle")))
        val libraries = Json.parseToJsonElement(File("evie-native-libraries.json").readText()).jsonArray
            .map { it.jsonObject.getValue("library").jsonPrimitive.content }
        val expected = setOf("evie-native/NOTICE.txt") + listOf("arm64-v8a", "x86_64").flatMap { abi ->
            libraries.map { "evie-native/$abi/$it" }
        }
        ZipFile(bundle).use { zip ->
            assertEquals(expected, zip.entries().asSequence()
                .filter { !it.isDirectory && it.name.startsWith("evie-native/") }.map { it.name }.toSet())
        }
    }

    @TempDir
    lateinit var workDir: File

    private fun classes(apk: File): List<ClassDef> {
        val container = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault())
        return container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes }
    }

    @Test
    fun `Evie patches apply independently and together without exporting support patches`() {
        val apk = File("apks/evie/base.apk")
        val bundle = File(requireNotNull(System.getProperty("bbc.patches.bundle")))
        val names = setOf("64-bit compatibility", "Transparent system bars", "Local backup and restore",
            "Fix icon search", "Menu themes", "Folder icon colour", "Per-app icon size", "Optional permissions", "Offline mode",
            "Minimal launcher", "Optimize resources")
        val combinedOutputs = mutableMapOf<Boolean, File>()
        val selections = names.filter { it != "Optimize resources" }.map { setOf(it) } +
            listOf(names - "Optimize resources", names)
        for ((index, originalSelection) in selections.withIndex()) {
            val offlineSelection = if ("Minimal launcher" in originalSelection) originalSelection + "Offline mode" else originalSelection
            val selection = if ("Offline mode" in offlineSelection)
                offlineSelection + setOf("Local backup and restore", "Optional permissions") else offlineSelection
            val all = loadPatchesFromJar(setOf(bundle))
            assertEquals(18, all.size)
            val exported = all.filter { it.compatibility?.single()?.packageName == "is.shortcut" }
            assertEquals(names, exported.map { it.name }.toSet())
            for (patch in exported) {
                val expectedSdk = if (patch.name in setOf("Local backup and restore", "Offline mode", "Minimal launcher")) 30 else 26
                assertEquals(expectedSdk, patch.compatibility!!.single().targets.single().minSdk, patch.name)
            }
            val selected = exported.filter { it.name in selection }
                .sortedBy { it.name == "Optimize resources" }.toSet()
            val requested = selected.toMutableSet()
            requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("AndroidManifest.xml").use { xml ->
                        val sdk = xml.getElementsByTagName("uses-sdk").item(0) as Element
                        assertEquals(if ("Local backup and restore" in selection) "30" else "26",
                            sdk.getAttribute("android:minSdkVersion"))
                        val activities = xml.getElementsByTagName("activity")
                        assertEquals("64-bit compatibility" !in selection, (0 until activities.length).any {
                            (activities.item(it) as Element).getAttribute("android:name") ==
                                "com.voxel.simplesearchlauncher.activity.IncludeRecentsActivity"
                        })
                        for (name in listOf(
                            "com.evie.sidescreen.personalize.PersonalizeActivity",
                            "com.evie.sidescreen.personalize.PersonalizeSearchActivity",
                            "com.evie.sidescreen.personalize.onboarding.PersonalizeOnboardingActivity",
                            "com.evie.sidescreen.topicdetail.TopicDetailActivity",
                            "com.evie.sidescreen.relatedcontent.RelatedArticlesActivity",
                            "com.evie.sidescreen.relatedcontent.RelatedVideosActivity",
                            "com.evie.sidescreen.webviewer.WebViewerActivity",
                            "com.evie.sidescreen.webviewer.RelatedTopicsActivity",
                            "com.evie.sidescreen.youtube.YouTubeWarmerIntentService",
                        )) {
                            val components = xml.getElementsByTagName("*")
                            val component = (0 until components.length).map { components.item(it) as Element }
                                .single { it.getAttribute("android:name") == name }
                            assertEquals("Offline mode" in selection,
                                component.getAttribute("android:enabled") == "false", name)
                        }
                    }
                }
            }
            if ("Offline mode" in selection) requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("AndroidManifest.xml").use { xml ->
                        val permissions = xml.getElementsByTagName("uses-permission")
                        assertFalse((0 until permissions.length).any {
                            (permissions.item(it) as Element).getAttribute("android:name") == "android.permission.INTERNET"
                        })
                        val application = xml.getElementsByTagName("application").item(0) as Element
                        assertEquals("false", application.getAttribute("android:allowBackup"))
                        assertFalse(application.hasAttribute("android:backupAgent"))
                        val components = application.getElementsByTagName("*")
                        val componentNames = (0 until components.length).map {
                            (components.item(it) as Element).getAttribute("android:name")
                        }
                        for (prefix in listOf("com.google.firebase.", "com.google.android.gms.measurement.",
                                "com.google.android.gms.auth.api.signin.",
                                "com.evie.sidescreen.firebase.", "com.crashlytics.", "com.onemobilesdk.")) {
                            assertFalse(componentNames.any { it.startsWith(prefix) }, prefix)
                        }
                        assertFalse("com.google.android.gms.common.api.GoogleApiActivity" in componentNames)
                    }
                }
            }
            if ("64-bit compatibility" in selection) requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("AndroidManifest.xml").use { xml ->
                        val activities = xml.getElementsByTagName("activity")
                        val launcher = (0 until activities.length).map { activities.item(it) as Element }
                            .single { it.getAttribute("android:name") == "com.voxel.launcher3.Launcher" }
                        assertEquals("true", launcher.getAttribute("android:excludeFromRecents"))
                        val categories = launcher.getElementsByTagName("category")
                        assertTrue((0 until categories.length).any {
                            (categories.item(it) as Element).getAttribute("android:name") == "android.intent.category.HOME"
                        })
                    }
                }
            }
            if ("Transparent system bars" in selection) requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("res/layout/launcher.xml").use { xml ->
                        val elements = xml.getElementsByTagName("*")
                        val drawer = (0 until elements.length).map { elements.item(it) as Element }
                            .single { it.getAttribute("android:id").endsWith("/all_apps_container") }
                        assertEquals("false", drawer.getAttribute("app:consumeBottom"))
                    }
                }
            }
            if ("Optional permissions" in selection) requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("AndroidManifest.xml").use { xml ->
                        val entries = xml.getElementsByTagName("uses-permission")
                        val permissions = (0 until entries.length).map {
                            (entries.item(it) as Element).getAttribute("android:name")
                        }
                        assertFalse("android.permission.RECORD_AUDIO" in permissions)
                        assertFalse("android.permission.READ_PHONE_STATE" in permissions)
                        assertEquals("Minimal launcher" !in selection, "android.permission.ACCESS_COARSE_LOCATION" in permissions)
                        for (permission in listOf("ACCESS_FINE_LOCATION", "READ_CONTACTS", "READ_EXTERNAL_STORAGE", "CALL_PHONE")) {
                            assertEquals("Minimal launcher" !in selection, "android.permission.$permission" in permissions)
                        }
                    }
                }
            }
            if ("Minimal launcher" in selection) requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("AndroidManifest.xml").use { xml ->
                        val permissions = xml.getElementsByTagName("uses-permission")
                        val names = (0 until permissions.length).map {
                            (permissions.item(it) as Element).getAttribute("android:name")
                        }
                        assertTrue("android.permission.EXPAND_STATUS_BAR" in names,
                            "Notification-shade gestures require the normal expand-status-bar permission")
                        assertTrue("android.permission.REQUEST_DELETE_PACKAGES" in names,
                            "App uninstall must retain Android's confirmation flow")
                        for (i in 0 until permissions.length) {
                            val name = (permissions.item(i) as Element).getAttribute("android:name")
                            assertTrue(name in setOf("android.permission.EXPAND_STATUS_BAR",
                                "android.permission.REQUEST_DELETE_PACKAGES") ||
                                name.startsWith("com.voxel.launcher3.permission."))
                        }
                        for (tag in listOf("service", "receiver", "activity")) {
                            val components = xml.getElementsByTagName(tag)
                            assertFalse((0 until components.length).any {
                                val name = (components.item(it) as Element).getAttribute("android:name")
                                name.endsWith(".NotificationListener") || name.endsWith(".DeviceAdminReceiverSub") ||
                                    name.endsWith(".LauncherWallpaperPickerActivity") || name.endsWith(".LockOverlayActivity")
                            })
                        }
                    }
                    for ((path, ids) in mapOf(
                        "res/layout/overview_panel.xml" to setOf("wallpaper_button"),
                        "res/layout/settings_activity_desktop_fragment.xml" to setOf("lock_switch", "sidescreen_switch", "celsius_switch"),
                    )) {
                        document(path).use { xml ->
                            val elements = xml.getElementsByTagName("*")
                            val controls = (0 until elements.length).map { elements.item(it) as Element }
                                .filter { it.getAttribute("android:id").substringAfter('/') in ids }
                            assertEquals(ids.size, controls.size)
                            controls.forEach { assertEquals("gone", it.getAttribute("android:visibility")) }
                        }
                    }
                }
            }
            if ("Menu themes" in selection) requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("res/layout/settings_activity_top_level_fragment.xml").use { xml ->
                        assertTrue(xml.documentElement.tagName.endsWith("RecyclerView"),
                            "Appearance must scroll inside the settings adapter, not be pinned above it")
                    }
                    document("res/layout/settings_activity_top_level_list_item.xml").use { xml ->
                        val icon = xml.getElementsByTagName("ImageView").item(0) as Element
                        assertEquals("?attr/loadMenuSecondary", icon.getAttribute("android:tint"))
                    }
                    val version = ZipFile(bundle).use { zip ->
                        java.util.Properties().apply {
                            zip.getInputStream(zip.getEntry("evie-build-info.properties")).use { load(it) }
                        }.getProperty("version")
                    }
                    document("res/values/strings.xml").use { xml ->
                        val entries = xml.getElementsByTagName("string")
                        assertEquals(version, (0 until entries.length).map { entries.item(it) as Element }
                            .single { it.getAttribute("name") == "load_patch_version" }.textContent)
                    }
                    fun style(path: String, name: String): Map<String, String> = document(path).use { xml ->
                        val styles = xml.getElementsByTagName("style")
                        val style = (0 until styles.length).map { styles.item(it) as Element }
                            .single { it.getAttribute("name") == name }
                        val items = style.getElementsByTagName("item")
                        (0 until items.length).map { items.item(it) as Element }
                            .associate { it.getAttribute("name") to it.textContent }
                    }
                    for (variant in listOf("Light", "Dark")) {
                        val fallback = style("res/values/styles.xml", "LoadPalette$variant")
                        val dynamic = style("res/values-v31/styles.xml", "LoadPalette$variant")
                        val wallpaper = style("res/values/styles.xml", "LoadWallpaper$variant")
                        assertEquals("@android:color/transparent", wallpaper["android:windowBackground"])
                        assertEquals("true", wallpaper["android:windowShowWallpaper"])
                        assertEquals("@null", wallpaper["android:windowAnimationStyle"])
                        assertEquals("@null", style("res/values/styles.xml", "LoadSettings$variant")["android:windowAnimationStyle"])
                        assertEquals("?attr/loadMenuBackground", wallpaper["android:statusBarColor"])
                        assertEquals("?attr/loadMenuBackground", wallpaper["android:navigationBarColor"])
                        assertEquals(fallback.keys, dynamic.keys)
                        for (value in dynamic.values) {
                            assertTrue(value.matches(Regex("@0x01[0-9a-f]{6}")),
                                "Palette colours must be numeric Android references")
                            val reference = ValueCoder.encodeUnknownResourceId(value)
                            assertNotNull(reference, "Palette colours must encode as references, not file-name strings")
                            assertEquals(value.substring(3).toInt(16), reference.value)
                            assertEquals(1, reference.value ushr 24, "Palette references must belong to Android")
                        }
                        for (path in listOf("res/values/styles.xml", "res/values-v21/styles.xml")) {
                            assertEquals("@android:color/transparent", style(path, "SettingsListItemStyle")["android:background"])
                        }
                        document("res/layout/change_icon_icon_pack_item.xml").use { xml ->
                            val labels = xml.getElementsByTagName("TextView")
                            for (i in 0 until labels.length) {
                                val label = labels.item(i) as Element
                                val secondary = label.getAttribute("android:id").endsWith("/text2")
                                assertEquals(if (secondary) "#ffe2e2e8" else "#ffffffff", label.getAttribute("android:textColor"))
                                assertEquals(if (secondary) "14sp" else "16sp", label.getAttribute("android:textSize"))
                            }
                            document("res/layout/settings_activity_text_item.xml").use { xml ->
                                val labels = xml.getElementsByTagName("TextView")
                                assertEquals(2, labels.length)
                                for (i in 0 until labels.length) {
                                    val label = labels.item(i) as Element
                                    val secondary = label.getAttribute("android:id").endsWith("/line2")
                                    assertEquals(if (secondary) "?attr/loadMenuSecondary" else "?attr/loadMenuText",
                                        label.getAttribute("android:textColor"))
                                    assertEquals(if (secondary) "14sp" else "16sp", label.getAttribute("android:textSize"))
                                }
                            }
                        }
                        document("res/drawable/load_menu_interactive_card.xml").use { xml ->
                            val solid = xml.getElementsByTagName("solid").item(0) as Element
                            assertEquals("@android:color/transparent", solid.getAttribute("android:color"))
                        }
                        for ((foreground, background) in listOf(
                            "loadMenuText" to "loadMenuBackground",
                            "loadMenuText" to "loadMenuSurface",
                            "loadMenuSecondary" to "loadMenuSurface",
                            "loadMenuOnPrimary" to "loadMenuPrimary",
                            "loadMenuOnPrimaryContainer" to "loadMenuPrimaryContainer",
                        )) {
                            val a = luminance(fallback.getValue(foreground))
                            val b = luminance(fallback.getValue(background))
                            assertTrue((maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05) >= 4.5,
                                "$variant: $foreground on $background must meet normal-text AA contrast")
                        }
                    }
                }
            }
            val output = workDir.resolve("evie-$index.apk")
            Patcher(PatcherConfig(apk, workDir.resolve("patch-$index"), validate = true)).use { patcher ->
                patcher += requested
                val results = runBlocking { patcher.invoke().toList() }
                results.forEach { assertNull(it.exception, it.exception?.stackTraceToString()) }
                assertEquals(requested.size, results.size, "Selection: $selection; results: ${results.map { it.patch.name }}")
                apk.copyTo(output)
                patcher.get().applyTo(output)
            }
            if (originalSelection.size >= names.size - 1) {
                combinedOutputs["Optimize resources" in originalSelection] = output
            }
            ZipFile(output).use { zip ->
                val promotions = zip.entries().asSequence().filter {
                    it.name.substringAfterLast('/').startsWith("upgrade_") &&
                        (it.name.startsWith("res/raw/") || it.name.startsWith("res/drawable"))
                }.toList()
                assertEquals("Offline mode" !in selection, promotions.isNotEmpty(),
                    "Offline builds must physically remove upgrade promo images and videos")
                for (abi in listOf("arm64-v8a", "x86_64")) {
                    for (library in listOf("libduktape.so", "libimagepipeline.so", "libgifimage.so")) {
                        val entry = zip.getEntry("lib/$abi/$library")
                        assertEquals("64-bit compatibility" in selection, entry != null)
                        if (entry != null && abi == "arm64-v8a") {
                            val bytes = zip.getInputStream(entry).use { it.readBytes() }
                            val elf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
                            assertEquals(2, bytes[4].toInt())
                            assertEquals(183, elf.getShort(18).toInt())
                            val headers = elf.getLong(32).toInt()
                            val size = elf.getShort(54).toInt()
                            val count = elf.getShort(56).toInt()
                            for (header in 0 until count) {
                                val offset = headers + header * size
                                if (elf.getInt(offset) == 1) {
                                    assertTrue(elf.getLong(offset + 48) >= 16_384, library)
                                }
                            }
                        }
                    }
                }
                assertNotNull(zip.getEntry("lib/armeabi-v7a/libduktape.so"))
            }
            val dex = classes(output)
            for (type in listOf("SettingsFragment", "CustomGestureSettingsFragment\$GesturesAdapter", "NotificationSettingsFragment",
                "gestures/SelectGestureActionFragment\$ActionsAdapter")) {
                val animated = dex.single { it.type == "Lcom/voxel/simplesearchlauncher/settings/$type;" }
                    .methods.any { method -> method.implementation?.instructions?.any {
                        it is ReferenceInstruction && it.reference.toString().contains("->setCustomAnimations(IIII)")
                    } == true }
                assertEquals("Menu themes" !in selection, animated, "Settings navigation must not fade through the background")
            }
            val uninstall = dex.single { it.type == "Lcom/voxel/launcher3/Launcher;" }
                .methods.single { it.name == "startApplicationUninstallActivity" }.implementation!!.instructions.toList()
            assertFalse(uninstall.any {
                it is ReferenceInstruction && it.reference.toString().contains("MinimalLauncher;->uninstallRemoved")
            })
            assertTrue(uninstall.any {
                it is ReferenceInstruction && it.reference.toString().contains("android.intent.action.DELETE")
            }, "Native Android-confirmed uninstall must remain available")
            assertFalse(dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/appoptions/AppOptionsFragment\$AppOptionsAdapter;"
            }.methods.single { it.name == "getItemCount" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("MinimalLauncher;->appOptions")
            })
            val minimal = "Minimal launcher" in selection
            val localSearch = dex.single { it.type == "Lcom/evie/search/local/LocalSearchManager;" }
            assertEquals(minimal, localSearch.methods.single { it.name == "<init>" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("MinimalLauncher;->removeContacts")
            })
            if (minimal) {
                for (name in listOf("initContacts", "initContactsIfNeeded")) {
                    assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        localSearch.methods.single { it.name == name }.implementation!!.instructions.first().opcode)
                }
                for (name in listOf("isDesktopLocked", "getActionForGestureType")) {
                    val method = dex.single { it.type == "Lcom/voxel/simplesearchlauncher/model/managers/SettingsStorage;" }
                        .methods.single { it.name == name }
                    if (name == "isDesktopLocked") {
                        assertEquals(com.android.tools.smali.dexlib2.Opcode.CONST_4, method.implementation!!.instructions.first().opcode)
                    } else {
                        assertTrue(method.implementation!!.instructions.any {
                            it is ReferenceInstruction && it.reference.toString().contains("MinimalLauncher;->gesture")
                        })
                        var address = 0
                        val instructions = method.implementation!!.instructions.toList()
                        val addresses = instructions.associateBy {
                            val current = address
                            address += it.codeUnits
                            current
                        }
                        address = 0
                        for (instruction in instructions) {
                            if (instruction is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction) {
                                assertFalse(addresses[address + instruction.codeOffset]?.opcode ==
                                    com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT,
                                    "Saved gesture branches must not bypass the permission-backed action filter")
                            }
                            address += instruction.codeUnits
                        }
                    }
                }
            }
            val offline = "Offline mode" in selection
            val restore = dex.single { it.type == "Lapp/eviepatches/extension/EvieBackupActivity;" }
                .methods.single { it.name == "restore" }.implementation!!.instructions
                .filterIsInstance<ReferenceInstruction>().map { it.reference.toString() }
            val budgetCheck = restore.indexOfFirst { it.contains("BackupPreferences;->read(") }
            val domParse = restore.indexOfFirst { it.contains("JSONObject;-><init>(Ljava/lang/String;)") }
            assertTrue(budgetCheck >= 0 && budgetCheck < domParse,
                "Preferences resource checks must run before DOM parsing")
            for (mutation in listOf("->snapshot(", "->pendingFile(", "->restoreDatabase(")) {
                assertTrue(domParse < restore.indexOfFirst { it.contains(mutation) },
                    "Preferences parsing must precede $mutation")
            }
            val webClick = dex.single { it.type == "Lcom/evie/search/recyclerview/presenter/WebItemPresenter;" }
                .methods.single { it.name == "onItemClick" }.implementation!!.instructions
            assertTrue(webClick.filterIsInstance<ReferenceInstruction>().any {
                it.reference.toString().contains("LinkResolver;->resolve(")
            }, "Offline hardening must preserve external search dispatch")
            val upgradeResume = dex.single { it.type == "Lcom/voxel/launcher3/Launcher;" }
                .methods.single { it.name == "onResume" }.implementation!!.instructions
            assertEquals(!offline, upgradeResume.any {
                it.opcode == com.android.tools.smali.dexlib2.Opcode.IGET_BOOLEAN &&
                    it is ReferenceInstruction && it.reference.toString().endsWith("->mShowUpgradeNotice:Z")
            }, "Saved upgrade state must not show promotional popups offline")
            assertEquals(offline, dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/upgrade/UpgradeFragment;"
            }.methods.single { it.name == "onViewCreated" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("EvieOffline;->dismissUpgrade")
            }, "Restored upgrade fragments must close without loading deleted promo assets")
            val feedback = dex.single { it.type == "Lcom/voxel/simplesearchlauncher/search/SearchUiHelper;" }
                .methods.single { it.name == "showFeedbackItemIfNeeded" }.implementation!!.instructions.toList()
            assertEquals(offline, feedback[1].opcode == com.android.tools.smali.dexlib2.Opcode.RETURN)
            assertEquals(offline, dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/settings/SettingsFragment;"
            }.methods.single { it.name == "onViewCreated" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("EvieSettings;->offline")
            })
            assertEquals(offline, dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/utils/ConnectionPoolKiller;"
            }.methods.single { it.name == "registerReceiver" }.implementation!!.instructions.first().opcode ==
                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID)
            val searchPresenter = dex.single { it.type == "Lcom/evie/search/SearchPresenter;" }
            val searchConstructor = searchPresenter.methods.single { it.name == "<init>" }.implementation!!.instructions
            for (manager in listOf("RemoteSearchManager", "WebSearchManager")) {
                assertEquals(!offline, searchConstructor.any {
                    it is ReferenceInstruction && it.reference.toString().contains("$manager;-><init>")
                }, "Offline search must not initialize $manager")
            }
            val onlineGates = searchPresenter.methods.single { it.name == "getSearchObservable" }
                .implementation!!.instructions.filterIsInstance<ReferenceInstruction>().count {
                    it.reference.toString().endsWith("->mRemoteAllowed:Z") ||
                        it.reference.toString().endsWith("->mWebSearchAllowed:Z")
                }
            assertEquals(if (offline) 0 else 2, onlineGates,
                "Saved online flags must not activate remote search or autocomplete")
            assertEquals(offline, dex.single {
                it.type == "Lcom/evie/search/recyclerview/viewholder/WebSearchItemViewHolder;"
            }.methods.single { it.name == "bindItem" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("EvieOffline;->externalSearchLabel")
            })
            val locationInitialization = dex.single { it.type == "Lcom/voxel/simplesearchlauncher/api/LocationHandler;" }
                .methods.single { it.name == "<init>" }.implementation!!.instructions
                .takeWhile { it.opcode != com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
            assertEquals(!offline, locationInitialization.any {
                it is ReferenceInstruction && it.reference.toString().contains("GoogleApiClient")
            })
            for (field in listOf("mLocationClients", "mHandler", "mLocationRequest", "mLocationSubject", "context")) {
                assertTrue(locationInitialization.any {
                    it.opcode == com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT && it is ReferenceInstruction &&
                        it.reference.toString().contains("LocationHandler;->$field:")
                }, "Offline startup must preserve $field for normal lifecycle calls")
            }
            val analyticsInitialization = dex.single { it.type == "Lcom/voxel/simplesearchlauncher/analytics/AnalyticsHandler;" }
                .methods.single { it.name == "<init>" }.implementation!!.instructions
                .takeWhile { it.opcode != com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
            assertEquals(!offline, analyticsInitialization.any {
                it is ReferenceInstruction && it.reference.toString().contains("->registerReceiver(")
            })
            assertEquals(!offline, analyticsInitialization.any {
                it is ReferenceInstruction && it.reference.toString().contains("->registerActivityLifecycleCallbacks(")
            })
            val network = dex.single { it.type == "Lokhttp3/RealCall;" }
                .methods.single { it.name == "getResponseWithInterceptorChain" }.implementation!!.instructions.toList()
            assertEquals(offline, (network.first() as? ReferenceInstruction)?.reference.toString()
                .contains("EvieOffline;->networkBlocked"))
            if (offline) {
                assertEquals(com.android.tools.smali.dexlib2.Opcode.THROW, network[2].opcode)
                val analytics = dex.single { it.type == "Lcom/voxel/simplesearchlauncher/analytics/AnalyticsHandler;" }
                for (name in listOf("startScreenView", "finishScreenView", "requestLogsSync",
                        "loadDeviceInfo", "saveLogToDatabase", "uploadLogs")) {
                    analytics.methods.filter { it.name == name }.forEach {
                        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            it.implementation!!.instructions.first().opcode, name)
                    }
                }
                val localEvent = analytics.methods.single { it.name == "generateEventLog" }
                    .implementation!!.instructions.takeWhile { it.opcode != com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT }
                assertTrue(localEvent.filterIsInstance<ReferenceInstruction>().any {
                    it.reference.toString().contains("AnalyticsFilter;->filter")
                })
                assertFalse(localEvent.filterIsInstance<ReferenceInstruction>().any {
                    it.reference.toString().contains("LocationHandler") || it.reference.toString().contains("loadDeviceInfo")
                })
                val crashLog = dex.single { it.type == "Lcom/crashlytics/android/Crashlytics;" }
                    .methods.single { it.name == "logException" }.implementation!!.instructions.first() as ReferenceInstruction
                assertTrue(crashLog.reference.toString().contains("EvieOffline;->logException"))
                val fabric = dex.single { it.type == "Lcom/voxel/launcher3/FlavorInitializer;" }
                    .methods.single { it.name == "fabricInit" }.implementation!!.instructions.first()
                assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, fabric.opcode)
            }
            if ("64-bit compatibility" in selection) {
                val facebook = dex.filter { it.type.startsWith("Lcom/facebook/") }
                assertTrue(facebook.none { OLD_PREDICATE in it.interfaces })
                assertTrue(facebook.flatMap { it.methods }.none {
                    OLD_PREDICATE in it.parameterTypes || it.returnType == OLD_PREDICATE ||
                        it.implementation?.instructions?.any { instruction ->
                            instruction is ReferenceInstruction && instruction.reference.toString().contains(OLD_PREDICATE)
                        } == true
                })
            }
            val utilities = dex.single { it.type == "Lcom/voxel/launcher3/Utilities;" }
            val navigationHook = utilities.methods.single { it.name == "setupTransparentSystemBarsForLmp" }
                .implementation!!.instructions.first().let {
                    it is ReferenceInstruction && it.reference.toString().contains("EvieUi;->transparentSystemBars")
                }
            assertEquals("Transparent system bars" in selection, navigationHook)
            val dockLayout = dex.single { it.type == "Lcom/voxel/launcher3/DeviceProfile;" }
                .methods.single { it.name == "layout" && it.parameterTypes == listOf("Lcom/voxel/launcher3/Launcher;") }
            val dockHook = dockLayout.implementation!!.instructions.first().let {
                it is ReferenceInstruction && it.reference.toString().contains("EvieUi;->dockBackground")
            }
            assertEquals("Transparent system bars" in selection, dockHook)
            val drawerInstructions = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/allapps/AllAppsFragment;"
            }.methods.single { it.name == "onCreateView" }.implementation!!.instructions.toList()
            val drawerHook = drawerInstructions.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString().contains("EvieUi;->drawerInsets")
            }
            assertEquals("Transparent system bars" in selection, drawerHook >= 0)
            if (drawerHook >= 0) {
                assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT,
                    drawerInstructions[drawerHook - 1].opcode,
                    "The drawer hook must follow inflation, not a return that startup branches can skip")
                assertTrue((drawerInstructions[drawerHook - 2] as ReferenceInstruction)
                    .reference.toString().contains("LayoutInflater;->inflate"))
            }
            val settingsBinding = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/settings/SettingsFragment\$SettingsSection;"
            }.methods.single { it.name == "onBindItemViewHolder" }.implementation!!.instructions.toList()
            assertEquals(if (selection.any { it in setOf("Menu themes", "Optional permissions") }) 1 else 0,
                settingsBinding.count {
                    it is ReferenceInstruction && it.reference.toString().contains("EvieSettings;->bind")
                }, "Settings hooks must compose without duplicate dispatch")
            assertTrue(settingsBinding.filterIsInstance<OffsetInstruction>().all { it.codeOffset != 0 })
            val permissionsEnabled = "Optional permissions" in selection
            for (method in listOf("hasLocationPermission", "connectToGms", "onLocationChanged")) {
                val guarded = dex.single { it.type == "Lcom/voxel/simplesearchlauncher/api/LocationHandler;" }
                    .methods.single { it.name == method }.implementation!!.instructions.any {
                        it is ReferenceInstruction && it.reference.toString().contains("EviePermissions;->locationEnabled")
                    }
                assertEquals(permissionsEnabled, guarded)
            }
            val homeLocation = dex.single { it.type == "Lcom/voxel/launcher3/Launcher;" }
                .methods.single { it.name == "onStart" }.implementation!!.instructions.any {
                    it is ReferenceInstruction && it.reference.toString().contains("LocationHandler;->acquireLocation")
                }
            assertEquals(!permissionsEnabled, homeLocation)
            val analyticsLocation = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/analytics/AnalyticsHandler;"
            }.methods.single { it.name == "generateEventLog" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("LocationHandler;->getCurrentLocation")
            }
            assertEquals(!permissionsEnabled, analyticsLocation)
            val permissionCheck = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/activity/onboarding/PermissionsSlide;"
            }.methods.single { it.name == "needsPermissions" }.implementation!!.instructions.toList()
            if (permissionsEnabled) {
                assertEquals(com.android.tools.smali.dexlib2.Opcode.CONST_4, permissionCheck[0].opcode)
                assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN, permissionCheck[1].opcode)
            }
            val folderPreview = dex.single { it.type == "Lcom/voxel/launcher3/FolderIcon;" }
                .methods.single { it.name == "drawPreviewItem" }.implementation!!.instructions
            assertEquals(if (selection.any { it in setOf("Per-app icon size", "Folder icon colour") }) 1 else 0,
                folderPreview.count {
                    it is ReferenceInstruction && it.reference.toString().contains("FolderRendering;->begin")
                }, "Shared folder hooks must be applied once, including when both patches are selected")
            assertEquals("Folder icon colour" in selection,
                dex.single { it.type == "Lcom/voxel/launcher3/FolderIcon;" }
                    .methods.single { it.name == "dispatchDraw" }.implementation!!.instructions.any {
                        it is ReferenceInstruction && it.reference.toString().contains("FolderRendering;->prepare")
                    }, "Folder size preferences must not affect builds with only per-app sizing enabled")
            val fragment = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/settings/BackupRestoreSettingsFragment;"
            }
            val backupHook = fragment.methods.single { it.name == "onCreateView" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("EvieUi;->backupView")
            }
            assertEquals("Local backup and restore" in selection, backupHook)
            val search = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/appoptions/IconSearchHelper;"
            }.methods.single { it.name == "queryList" }.implementation!!.instructions.first()
            assertEquals("Fix icon search" in selection,
                search is ReferenceInstruction && search.reference.toString().contains("extension/IconSearch;->query"))
            val allPacks = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/appoptions/ChangeIconFragment;"
            }.methods.single { it.name == "onViewCreated" }.implementation!!.instructions.any {
                it is ReferenceInstruction && it.reference.toString().contains("AllIconSearch;->attach")
            }
            assertEquals("Fix icon search" in selection, allPacks)
            val picker = dex.single {
                it.type == "Lcom/voxel/simplesearchlauncher/appoptions/IconPickerFragment;"
            }.methods.single { it.name == "onViewCreated" }.implementation!!.instructions
            assertEquals("Fix icon search" in selection, picker.any {
                it is ReferenceInstruction && it.reference.toString().contains("AllIconSearch;->bind")
            })
            assertTrue(picker.filterIsInstance<OffsetInstruction>().all { it.codeOffset != 0 },
                "Picker dispatch branches must remain valid when menu-theme hooks are also inserted")
            for ((type, name, hook) in listOf(
                Triple("com/voxel/launcher3/FastBitmapDrawable", "draw", "begin"),
                Triple("com/voxel/launcher3/BubbleTextView", "applyCellParams", "shortcut"),
                Triple("com/voxel/simplesearchlauncher/view/BadgeableAppIcon", "loadImage", "drawer"),
                Triple("com/voxel/simplesearchlauncher/appoptions/AppOptionsFragment\$AppOptionsAdapter", "onBindViewHolder", "option"),
            )) {
                val instructions = dex.single { it.type == "L$type;" }.methods.single { it.name == name }
                    .implementation!!.instructions
                assertEquals("Per-app icon size" in selection, instructions.any {
                    it is ReferenceInstruction && it.reference.toString().contains("IconSizing;->$hook")
                })
            }
            val launcher = dex.single { it.type == "Lcom/voxel/launcher3/Launcher;" }
                .methods.single { it.name == "onCreate" }.implementation!!.instructions.toList()
            val themePreparation = launcher.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString().contains("EvieAppearance;->prepare")
            }
            assertEquals("Menu themes" in selection, themePreparation >= 0)
            if (themePreparation >= 0) {
                val activityCreation = launcher.indexOfFirst {
                    it is ReferenceInstruction && it.reference.toString().contains("->onCreate(Landroid/os/Bundle;)V")
                }
                assertTrue(activityCreation > themePreparation,
                    "The launcher theme must be prepared before native activity creation, regardless of other startup hooks")
            }
            for (type in listOf("AppOptionsFragment", "ChangeIconFragment", "IconPickerFragment")) {
                val instructions = dex.single {
                    it.type == "Lcom/voxel/simplesearchlauncher/appoptions/$type;"
                }.methods.single { it.name == "onViewCreated" }.implementation!!.instructions
                assertFalse(instructions.any {
                    it is ReferenceInstruction && it.reference.toString().contains("EvieAppearance;->menu(")
                }, "$type must preserve its transparent wallpaper backdrop")
            }
            val folder = dex.single { it.type == "Lcom/voxel/launcher3/FolderIcon;" }
                .methods.single { it.name == "fromXml" && it.parameterTypes.size == 7 }.implementation!!.instructions.any {
                    it is ReferenceInstruction && it.reference.toString().contains("FolderAppearance;->background")
                }
            assertEquals("Folder icon colour" in selection, folder)
        }
        assertResourceOptimization(combinedOutputs.getValue(false), combinedOutputs.getValue(true))
    }

    private fun luminance(colour: String): Double {
        val rgb = colour.removePrefix("#").toInt(16)
        val channels = listOf(16, 8, 0).map { shift ->
            val channel = (rgb ushr shift and 255) / 255.0
            if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
        }
        return channels[0] * 0.2126 + channels[1] * 0.7152 + channels[2] * 0.0722
    }

    @Test
    fun `icon searches match mixed case and all words without losing the full icon list`() {
        val icons = listOf("ic_Google_Maps", "camera", "google_calendar")
        assertEquals(listOf("ic_Google_Maps"), IconSearch.query("  gOoGLe   MAPS  ", icons))
        assertEquals(listOf("camera"), IconSearch.query("CAMERA", icons))
        assertEquals(emptyList<String>(), IconSearch.query("missing", icons))
        assertEquals(icons, IconSearch.query("   ", icons))
    }

    @Test
    fun `icon searches do not depend on the device locale`() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertEquals(listOf("ICON_INPUT"), IconSearch.query("INPUT", listOf("ICON_INPUT")))
        } finally {
            Locale.setDefault(previous)
        }

    }

    @Test
    fun `all pack searches preserve groups and order and omit packs without matches`() {
        val packs = linkedMapOf(
            "first.pack" to listOf("Google_Maps", "camera"),
            "second.pack" to listOf("google_maps_alt", "phone"),
            "empty.pack" to emptyList(),
        )
        assertEquals(linkedMapOf(
            "first.pack" to listOf("Google_Maps"),
            "second.pack" to listOf("google_maps_alt"),
        ), IconSearch.grouped("  GOOGLE maps ", packs))
        assertEquals(listOf("first.pack", "second.pack"), IconSearch.grouped("", packs).keys.toList())
        assertEquals(emptyMap<String, List<String>>(), IconSearch.grouped("missing", packs))
        assertEquals(2, packs["first.pack"]!!.size)
    }

    @Test
    fun `folder colours preserve transparent shape edges while allowing fully opaque backgrounds`() {
        val original = intArrayOf(0x00ffffff, 0x20ffffff, 0x40ffffff)
        val pixels = FolderColours.tint(original, 0xff4285f4.toInt())
        assertEquals(listOf(0, 128, 255), pixels.map { it ushr 24 })
        assertTrue(pixels.all { it and 0x00ffffff == 0x4285f4 })
        assertEquals(listOf(0, 64, 128), FolderColours.tint(original, 0x804285f4.toInt()).map { it ushr 24 })
        assertArrayEquals(intArrayOf(0x00ffffff, 0x20ffffff, 0x40ffffff), original)
    }

    private fun zip(name: String, entries: List<String>): File = workDir.resolve(name).also { file ->
        ZipOutputStream(file.outputStream()).use { output ->
            entries.forEach {
                output.putNextEntry(ZipEntry(it))
                output.write("example".toByteArray())
                output.closeEntry()
            }
        }
    }

    private fun rejectPreferences(json: String) {
        val input = workDir.resolve("rejected-prefs.json").apply { writeText(json) }
        assertThrows(IOException::class.java) { BackupPreferences.read(input) }
        val output = workDir.resolve("unchanged-prefs.json").apply { writeText("unchanged") }
        assertThrows(IOException::class.java) { BackupPreferences.write(output, json) }
        assertEquals("unchanged", output.readText(), "Rejected exports must not overwrite an existing file")
    }

    @Test
    fun `resource pruning keeps languages densities and every supported Android version`() {
        val retained = listOf("res/layout-v21/panel.xml", "res/layout-v31/panel.xml",
            "res/layout-land-v24/panel.xml", "res/layout-fr/panel.xml",
            "res/drawable-hdpi/icon.png", "res/drawable-xhdpi/icon.png",
            "res/layout-v28/newer.xml", "res/layout/newer.xml", "res/layout/only.xml")
        val superseded = listOf("res/layout/panel.xml", "res/layout-v16/panel.xml", "res/layout-land/panel.xml")
        assertEquals(superseded.toSet(), ResourceOptimization.supersededVariants(retained + superseded).toSet())
    }

    private fun pngChunks(bytes: ByteArray): List<Pair<String, ByteArray>> {
        val chunks = mutableListOf<Pair<String, ByteArray>>()
        DataInputStream(ByteArrayInputStream(bytes, 8, bytes.size - 8)).use { input ->
            while (input.available() > 0) {
                val length = input.readInt()
                val type = ByteArray(4).also(input::readFully)
                val data = ByteArray(length).also(input::readFully)
                assertEquals(CRC32().apply { update(type); update(data) }.value.toInt(), input.readInt())
                chunks += String(type, Charsets.US_ASCII) to data
            }
        }
        return chunks
    }

    private fun assertPngUnchanged(before: ByteArray, after: ByteArray) {
        val a = pngChunks(before)
        val b = pngChunks(after)
        val metadataA = a.filter { it.first != "IDAT" }
        val metadataB = b.filter { it.first != "IDAT" }
        assertEquals(metadataA.map { it.first }, metadataB.map { it.first })
        metadataA.zip(metadataB).forEach { (x, y) -> assertArrayEquals(x.second, y.second, x.first) }
        fun pixels(chunks: List<Pair<String, ByteArray>>) = InflaterInputStream(ByteArrayInputStream(
            ByteArrayOutputStream().apply { chunks.filter { it.first == "IDAT" }.forEach { write(it.second) } }.toByteArray(),
        )).use { it.readBytes() }
        assertArrayEquals(pixels(a), pixels(b))
    }

    @Test
    fun `PNG recompression preserves image data and Android metadata and rejects corrupt chunks`() {
        val pixels = ByteArray(16_384) { (it % 32).toByte() }
        val deflater = Deflater(Deflater.NO_COMPRESSION)
        val image = try {
            ByteArrayOutputStream().apply {
                DeflaterOutputStream(this, deflater).use { it.write(pixels) }
            }.toByteArray()
        } finally { deflater.end() }
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            out.write(byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10))
            for ((type, data) in listOf(
                "IHDR" to ByteBuffer.allocate(13).putInt(127).putInt(128).put(byteArrayOf(8, 0, 0, 0, 0)).array(),
                "npTc" to byteArrayOf(0, 1, 2, 3),
                "tEXt" to "license\u0000retained".toByteArray(),
                "IDAT" to image.copyOfRange(0, image.size / 2),
                "IDAT" to image.copyOfRange(image.size / 2, image.size),
                "IEND" to byteArrayOf(),
            )) {
                val name = type.toByteArray(Charsets.US_ASCII)
                out.writeInt(data.size)
                out.write(name)
                out.write(data)
                out.writeInt(CRC32().apply { update(name); update(data) }.value.toInt())
            }
        }
        val original = bytes.toByteArray()
        val optimized = ResourceOptimization.png(original)
        assertTrue(optimized.size < original.size)
        assertPngUnchanged(original, optimized)
        assertArrayEquals(optimized, ResourceOptimization.png(optimized), "Recompression must be idempotent")
        val corrupt = original.clone().apply { this[30] = (this[30].toInt() xor 1).toByte() }
        for (invalid in listOf(corrupt, original.copyOf(original.size - 1), byteArrayOf(1, 2, 3))) {
            assertThrows(IllegalArgumentException::class.java) { ResourceOptimization.png(invalid) }
        }
    }

    @Test
    fun `Manager resource optimization reduces APK size without modifying code native libraries or resource identities`() {
        val original = File("apks/evie/base.apk")
        val bundle = File(requireNotNull(System.getProperty("bbc.patches.bundle")))
        val optimizedPatch = loadPatchesFromJar(setOf(bundle)).single { it.name == "Optimize resources" }
        val outputs = listOf(false, true).map { optimize ->
            val output = workDir.resolve("size-$optimize.apk")
            Patcher(PatcherConfig(original, workDir.resolve("size-work-$optimize"), validate = true)).use { patcher ->
                patcher += if (optimize) setOf(optimizedPatch) else setOf(evieMinimumSdkPatch)
                runBlocking { patcher.invoke().toList() }.forEach {
                    assertNull(it.exception, it.exception?.stackTraceToString())
                }
                original.copyTo(output)
                patcher.get().applyTo(output)
            }
            output
        }
        val (baseline, optimized) = outputs
        assertResourceOptimization(baseline, optimized)
    }

    private fun assertResourceOptimization(baseline: File, optimized: File) {
        val removed = ZipFile(baseline).use { zip ->
            ResourceOptimization.supersededVariants(zip.entries().asSequence().map { it.name }.toList()).toSet()
        }
        assertTrue(removed.size >= 60, "Expected superseded resource files to be physically removed")
        var imageSavings = 0L
        ZipFile(baseline).use { before ->
            ZipFile(optimized).use { after ->
                val entries = before.entries().asSequence().filter {
                    !it.isDirectory && !it.name.startsWith("META-INF/")
                }.toList()
                assertEquals(entries.map { it.name }.toSet() - removed, after.entries().asSequence().filter {
                    !it.isDirectory && !it.name.startsWith("META-INF/")
                }.map { it.name }.toSet())
                for (entry in entries) {
                    if (entry.name in removed || entry.name in setOf("AndroidManifest.xml", "resources.arsc")) continue
                    val a = before.getInputStream(entry).use { it.readBytes() }
                    val updated = after.getEntry(entry.name)
                    val b = after.getInputStream(updated).use { it.readBytes() }
                    if (entry.name.endsWith(".png") && !entry.name.endsWith(".9.png")) {
                        assertPngUnchanged(a, b)
                        imageSavings += entry.compressedSize - updated.compressedSize
                    } else assertArrayEquals(a, b, entry.name)
                }
            }
        }
        fun resourceFiles(apk: File): Map<Pair<Int, String>, Pair<String, String>> =
            ApkModule.loadApkFile(apk).use { module ->
                module.listResFiles().flatMap { file ->
                    file.iterator().asSequence().map {
                        (it.resourceId to it.resConfig.qualifiers) to (it.name to it.valueAsString)
                    }.toList()
                }.toMap()
            }
        val baselineResources = resourceFiles(baseline)
        val optimizedResources = resourceFiles(optimized)
        assertEquals(baselineResources.filterValues { it.second !in removed }, optimizedResources,
            "Only superseded configurations may change; every retained ID, name, qualifier and path must match")
        assertEquals(baselineResources.keys.map { it.first }.toSet(), optimizedResources.keys.map { it.first }.toSet())
        assertTrue(imageSavings > 10_000, "PNG recompression must measurably reduce compressed payload")
        assertTrue(baseline.length() - optimized.length() > 30_000, "Final APK must shrink by at least 30 KB")
        println("Resource optimization: ${baseline.length()} -> ${optimized.length()} bytes; PNG saving $imageSavings bytes")
    }

    @Test
    fun `preference byte budget accepts its UTF8 boundary and rejects oversized imports and exports`() {
        for (contents in listOf("a".repeat(BackupPreferences.MAX_BYTES - 2),
                "\u00e9".repeat((BackupPreferences.MAX_BYTES - 2) / 2))) {
            val json = "\"$contents\""
            assertEquals(BackupPreferences.MAX_BYTES, json.toByteArray().size)
            val file = workDir.resolve("boundary-prefs.json")
            BackupPreferences.write(file, json)
            assertEquals(json, BackupPreferences.read(file))
            rejectPreferences("$json ")
        }
    }

    @Test
    fun `preference budgets include deeply nested and numerous ignored fields before DOM parsing`() {
        val file = workDir.resolve("budget-prefs.json")
        val nested = """{"ignored":${"[".repeat(BackupPreferences.MAX_DEPTH - 1)}0${"]".repeat(BackupPreferences.MAX_DEPTH - 1)}}"""
        BackupPreferences.write(file, nested)
        assertEquals(nested, BackupPreferences.read(file))
        rejectPreferences("""{"ignored":${"[".repeat(BackupPreferences.MAX_DEPTH)}0${"]".repeat(BackupPreferences.MAX_DEPTH)}}""")

        val values = List((BackupPreferences.MAX_TOKENS - 8) / 2) { "0" }.joinToString(",")
        val tokens = """{"ignored":[[],$values]}"""
        BackupPreferences.write(file, tokens)
        assertEquals(tokens, BackupPreferences.read(file))
        rejectPreferences("""{"ignored":[[0],$values]}""")
        rejectPreferences("""{"ignored":[${",".repeat(BackupPreferences.MAX_TOKENS)}]}""")
    }

    @Test
    fun `preference preflight preserves exported types escaped strings and unknown native keys`() {
        val json = """
            {"format":"load-patches-evie","version":1,"preferences":[
              {"name":"settings_storage","values":{
                "native_bool":{"type":"boolean","value":true},
                "native_int":{"type":"int","value":-2147483648},
                "native_long":{"type":"long","value":9223372036854775807},
                "native_float":{"type":"float","value":1.25e-3},
                "native_string":{"type":"string","value":"brackets [ { } ] quote \" slash \\ unicode \u00e9"},
                "native_set":{"type":"strings","value":["a","b","]{\"\\"]}}},
              {"name":"another_group","values":{}}],
              "unknown_metadata":{"nullable":null,"list":[false,{},[]]}}
        """.trimIndent()
        Json.parseToJsonElement(json)
        val file = workDir.resolve("roundtrip-prefs.json")
        BackupPreferences.write(file, json)
        assertEquals(json, BackupPreferences.read(file))
    }

    @Test
    fun `preference preflight rejects malformed encoding and unsafe lenient JSON syntax`() {
        for (json in listOf("""{"ignored":[}""", """{"ignored":"unterminated}""",
                """{"ignored":"\q"}""", """{"ignored":"\u12"}""",
                """{"ignored":/* comment */0}""", """{'ignored':0}""")) {
            rejectPreferences(json)
        }
        val file = workDir.resolve("invalid-encoding.json").apply {
            writeBytes(byteArrayOf(0x22, 0xc3.toByte(), 0x28, 0x22))
        }
        assertThrows(IOException::class.java) { BackupPreferences.read(file) }
    }

    @Test
    fun `backup staging accepts complete archives and rejects missing or unexpected entries before restoring`() {
        val valid = zip("valid.zip", BackupArchive.ENTRIES.toList())
        val stage = workDir.resolve("valid").apply { mkdir() }
        BackupArchive.stage(valid, stage)
        assertEquals(BackupArchive.ENTRIES.toSet(), stage.list()!!.toSet())
        for ((index, entries) in listOf(
            listOf("prefs.json"),
            BackupArchive.ENTRIES.toList() + "../outside",
            BackupArchive.ENTRIES.toList() + "unrecognized.db",
        ).withIndex()) {
            val invalid = zip("invalid-$index.zip", entries)
            val directory = workDir.resolve("invalid-$index").apply { mkdir() }
            assertThrows(IOException::class.java) { BackupArchive.stage(invalid, directory) }
            assertFalse(workDir.resolve("outside").exists())
        }
    }

    @Test
    fun `backup size limit applies to all entries together before creating an unusable export`() {
        val directory = workDir.resolve("large").apply { mkdir() }
        BackupArchive.ENTRIES.forEachIndexed { index, name ->
            RandomAccessFile(directory.resolve(name), "rw").use {
                it.setLength(if (index < 2) BackupArchive.MAX_BYTES / 2 + 1 else 0)
            }
        }
        val output = workDir.resolve("too-large.zip")
        assertThrows(IOException::class.java) { BackupArchive.write(directory, output) }
        assertFalse(output.exists())
        ZipOutputStream(output.outputStream()).use { zip ->
            BackupArchive.ENTRIES.forEach { name ->
                zip.putNextEntry(ZipEntry(name))
                directory.resolve(name).inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        val stage = workDir.resolve("too-large").apply { mkdir() }
        assertThrows(IOException::class.java) { BackupArchive.stage(output, stage) }
    }

    @Test
    fun `a maximum size incompressible backup survives document copying and staging`() {
        val directory = workDir.resolve("boundary").apply { mkdir() }
        BackupArchive.ENTRIES.forEach { directory.resolve(it).createNewFile() }
        val block = kotlin.random.Random(1).nextBytes(65_536)
        directory.resolve("launcher.db").outputStream().use { output ->
            repeat((BackupArchive.MAX_BYTES / block.size).toInt()) { output.write(block) }
        }
        val archive = workDir.resolve("boundary.zip")
        BackupArchive.write(directory, archive)
        assertTrue(archive.length() > BackupArchive.MAX_BYTES)
        val copied = workDir.resolve("document.zip")
        archive.inputStream().use { input ->
            copied.outputStream().use { BackupArchive.copyArchive(input, it) }
        }
        val stage = workDir.resolve("boundary-stage").apply { mkdir() }
        BackupArchive.stage(copied, stage)
        assertEquals(BackupArchive.MAX_BYTES, stage.resolve("launcher.db").length())
    }

    @Test
    fun `backup staging rejects duplicate entries even when all required names are present`() {
        val file = zip("duplicate.zip", BackupArchive.ENTRIES.toList() + "other.json")
        val bytes = file.readBytes()
        val old = "other.json".toByteArray()
        val replacement = "prefs.json".toByteArray()
        for (offset in 0..bytes.size - old.size) {
            if (old.indices.all { bytes[offset + it] == old[it] }) replacement.copyInto(bytes, offset)
        }
        file.writeBytes(bytes)
        val stage = workDir.resolve("duplicate").apply { mkdir() }
        assertThrows(IOException::class.java) { BackupArchive.stage(file, stage) }
    }
}
