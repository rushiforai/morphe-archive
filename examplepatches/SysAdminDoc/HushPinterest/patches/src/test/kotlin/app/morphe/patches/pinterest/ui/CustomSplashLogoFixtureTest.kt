/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.TestResourceContext
import app.morphe.execute
import app.morphe.patcher.InternalApi
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.resource.ResourceMode
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.reandroid.apk.ApkModule
import com.reandroid.arsc.chunk.TableBlock
import com.reandroid.arsc.chunk.xml.ResXmlDocument
import com.reandroid.arsc.value.DataType
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.experimental.categories.Category
import org.junit.rules.TemporaryFolder
import org.w3c.dom.Element
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.ImageIO
import javax.xml.parsers.DocumentBuilderFactory

/** The launch screen theme and pictures added to each declared APK's resources, encoded and read back. */
@Category(FixtureTests::class)
class CustomSplashLogoFixtureTest {
    @Rule
    @JvmField
    val temporary = TemporaryFolder()

    @Test
    fun `each declared APK's launcher wears the launch theme the logo theme builds on`() {
        for (build in Fixtures.declaredBuilds()) {
            val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(ByteArrayInputStream(Fixtures.manifest(build).toByteArray())).documentElement
            fun components(tag: String) = manifest.getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }
            val activities = components("activity").associateBy { it.getAttribute("android:name") }
            val launchers = (components("activity") + components("activity-alias")).filter { component ->
                val categories = component.getElementsByTagName("category")
                (0 until categories.length).any {
                    (categories.item(it) as Element).getAttribute("android:name") == "android.intent.category.LAUNCHER"
                }
            }
            assertTrue("${build.name}: a launcher", launchers.isNotEmpty())
            for (launcher in launchers) {
                val target = launcher.getAttribute("android:targetActivity").ifEmpty { null }?.let { activities[it] } ?: launcher
                val theme = launcher.getAttribute("android:theme").ifEmpty { target.getAttribute("android:theme") }
                assertTrue("${build.name}: ${launcher.getAttribute("android:name")} wears $theme", theme.endsWith("style/$PINTEREST_LAUNCH_THEME"))
            }
        }
    }

    /** The logo needs no code of Pinterest's, so an app with no holiday check still gets the patch, without that switch. */
    @Test
    fun `the patch switches its status on`() {
        val context = PatchContexts.of(ExtensionDex.classes())
        customSplashLogoPatch.execute(context)
        assertEquals(1, flag(context, "customSplashLogo"))
        assertEquals("the holiday switch with no check to hook (#75)", 0, flag(context, "holidayLaunch"))
    }

    /**
     * #66: Pinterest 14.46.0 plays a Christmas animation over its launch screen, its own overlay
     * drawn after Android's launch screen, so the picked logo gave way to it. Its check answers
     * through the extension before each of its returns, every branch onto a return landing on the
     * hook, and the rest of the check stays as it was.
     */
    @Test
    fun `the holiday launch check answers through the extension before each return`() {
        for (build in Fixtures.declaredBuilds()) {
            val gates = FixtureDex.methodsWhere(build, { true }) { method ->
                HOLIDAY_EXPERIMENT in method.strings() && AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z"
            }
            assertEquals("${build.name}: the holiday launch check", 1, gates.size)
            val gate = gates.single()
            val context = PatchContexts.of(ExtensionDex.classes() + FixtureDex.classes(build, setOf(gate.definingClass)).values)
            assertEquals(build.name, gate.toString(), context.asCurrent { holidayLaunchGate() }.toString())
            customSplashLogoPatch.execute(context)
            assertEquals("${build.name}: the holiday switch", 1, flag(context, "holidayLaunch"))
            val stock = gate.instructions()
            val patched = context.mutable(gate).implementation!!.instructions.toList()
            val returns = patched.indices.filter { patched[it].opcode == Opcode.RETURN }
            assertEquals("${build.name}: every return", stock.count { it.opcode == Opcode.RETURN }, returns.size)
            val hooks = mutableSetOf<Int>()
            for (at in returns) {
                val answer = (patched[at] as OneRegisterInstruction).registerA
                val call = patched[at - 2]
                assertEquals("${build.name} @$at", Opcode.INVOKE_STATIC_RANGE, call.opcode)
                assertEquals("${build.name} @$at", HOLIDAY_LAUNCH_HOOK, (call as ReferenceInstruction).reference.toString())
                assertEquals("${build.name} @$at: the answer", answer, (call as RegisterRangeInstruction).startRegister)
                assertEquals("${build.name} @$at", 1, call.registerCount)
                assertEquals("${build.name} @$at", Opcode.MOVE_RESULT, patched[at - 1].opcode)
                assertEquals("${build.name} @$at", answer, (patched[at - 1] as OneRegisterInstruction).registerA)
                hooks += at - 2
                hooks += at - 1
            }
            for (branch in patched.filterIsInstance<BuilderOffsetInstruction>()) {
                val target = branch.target.location.index
                assertTrue("${build.name}: a branch lands past the hook onto its return", patched[target].opcode != Opcode.RETURN)
            }
            fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode
            assertEquals(
                "${build.name}: the check as it was",
                stock.map { kind(it.opcode) },
                patched.filterIndexed { index, _ -> index !in hooks }.map { kind(it.opcode) },
            )
        }
    }

    /** The holiday animation the check gates is in each declared APK, so a build without it shows up here. */
    @Test
    fun `each declared APK carries the holiday launch animation`() {
        for (build in Fixtures.declaredBuilds()) {
            val names = ApkModule.loadApkFile(Fixtures.baseApk(build)).use { names(it.tableBlock) }.values.toSet()
            for (asset in HOLIDAY_ASSETS) assertTrue("${build.name}: $asset", asset in names)
        }
    }

    /**
     * Adds the logo picked at [picked] to [build]'s resources and hands [check] the encoded APK, read
     * back the way the patcher hands it on, through [TestResourceContext.patched], with the folder
     * holding what the APK doesn't.
     */
    @OptIn(InternalApi::class)
    private fun encoded(build: File, picked: String?, check: (ApkModule, File?) -> Unit) {
        val base = Fixtures.baseApk(build)
        val work = temporary.newFolder()
        val config = PatcherConfig(apkFile = base, temporaryFilesPath = File(work, "patcher"))
        // The patcher sets this when a patch reads resources; get() encodes only in FULL mode.
        PatcherConfig::class.java.getMethod("setResourceMode\$morphe_patcher", ResourceMode::class.java)
            .invoke(config, ResourceMode.FULL)
        PatchContexts.resources(config, decode = true).use { context ->
            context.asCurrent { addSplashLogo(picked) }
            val patched = context.patched()
            ApkModule.loadApkFile(patched.resourcesApk).use { module -> check(module, patched.otherResources) }
        }
    }

    /** The launch theme's icon items in [table], by attribute id, each with its type and data. */
    private fun icons(table: TableBlock, theme: String): Map<Int, Pair<DataType, Int>> {
        val icon = table.getLocalResource("attr", SPLASH_ICON).resourceId
        return table.getLocalResource("style", theme).get().resTableMapEntry.listResValueMap()
            .filter { it.nameId == ANDROID_SPLASH_ICON_ID || it.nameId == icon }
            .associate { it.nameId to (it.dataType to it.data) }
    }

    /**
     * #66: Android restarts a task it killed from the manifest's launch theme, and Android 12 reads
     * nothing else, so a picked logo goes in the launch theme itself. Pinterest's logo stays as a
     * theme built on it, for the extension to hand Android while the switch is off. The launch
     * theme's other items, and every id, stay as they were.
     */
    @Test
    fun `each declared APK with a picked logo shows it from the launch theme and keeps Pinterest's to hand back`() {
        val picked = temporary.newFile("picked.png")
        ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", picked)
        for (build in Fixtures.declaredBuilds()) {
            val (stock, stockTheme, stockIcons) = ApkModule.loadApkFile(Fixtures.baseApk(build)).use { module ->
                val table = module.tableBlock
                Triple(names(table), table.getLocalResource("style", PINTEREST_LAUNCH_THEME).get().resTableMapEntry.listResValueMap()
                    .associate { it.nameId to (it.dataType to it.data) }, icons(table, PINTEREST_LAUNCH_THEME))
            }
            val pinterestIcon = stockIcons.values.single()
            encoded(build, picked.absolutePath) { module, _ ->
                val table = module.tableBlock
                val after = names(table)
                assertEquals(
                    "${build.name}: the four added",
                    setOf("style/$SPLASH_LOGO_THEME", "style/$SPLASH_STOCK_THEME", "drawable/$SPLASH_MARK", "drawable/$SPLASH_LOGO"),
                    (after.keys - stock.keys).map { after.getValue(it) }.toSet(),
                )
                assertEquals("${build.name}: nothing lost", emptySet<Int>(), stock.keys - after.keys)
                val ids = after.entries.associate { (id, name) -> name to id }
                val mark = DataType.REFERENCE to ids.getValue("drawable/$SPLASH_MARK")
                val iconAttrs = setOf(ids.getValue("attr/$SPLASH_ICON"), ANDROID_SPLASH_ICON_ID)
                assertEquals("${build.name}: the launch theme shows the mark", iconAttrs.associateWith { mark }, icons(table, PINTEREST_LAUNCH_THEME))
                val launch = table.getLocalResource("style", PINTEREST_LAUNCH_THEME).get().resTableMapEntry
                assertEquals(
                    "${build.name}: the launch theme's other items",
                    stockTheme.filterKeys { it !in iconAttrs },
                    launch.listResValueMap().associate { it.nameId to (it.dataType to it.data) }.filterKeys { it !in iconAttrs },
                )
                val handBack = table.getLocalResource("style", SPLASH_STOCK_THEME).get().resTableMapEntry
                assertEquals("${build.name}: built on the launch theme", ids.getValue("style/$PINTEREST_LAUNCH_THEME"), handBack.parentId)
                assertEquals("${build.name}: Pinterest's logo as both icons", iconAttrs.associateWith { pinterestIcon }, icons(table, SPLASH_STOCK_THEME))
                assertEquals("${build.name}: the logo theme shows the mark", iconAttrs.associateWith { mark }, icons(table, SPLASH_LOGO_THEME))
            }
        }
    }

    @Test
    fun `each declared APK takes the theme, the mark and HushPinterest's logo and keeps every resource id`() {
        for (build in Fixtures.declaredBuilds()) {
            val base = Fixtures.baseApk(build)
            val (stock, stockIcons) = ApkModule.loadApkFile(base).use { names(it.tableBlock) to icons(it.tableBlock, PINTEREST_LAUNCH_THEME) }
            encoded(build, null) { module, otherResources ->
                assertEquals("${build.name}: the launch theme keeps Pinterest's logo", stockIcons, icons(module.tableBlock, PINTEREST_LAUNCH_THEME))
                val table = module.tableBlock
                val after = names(table)
                val added = (after.keys - stock.keys).sorted()
                assertEquals(
                    "${build.name}: the three added, ${added.joinToString { "0x%08x %s".format(it, after[it]) }}",
                    setOf("style/$SPLASH_LOGO_THEME", "drawable/$SPLASH_MARK", "drawable/$SPLASH_LOGO"),
                    added.map { after.getValue(it) }.toSet(),
                )
                assertEquals("${build.name}: nothing lost", emptySet<Int>(), stock.keys - after.keys)
                // Any full decode gives Pinterest's over-long token names (integer, id, color) a
                // generated one like integer/integer_0x7f0b00b1; that's the patcher's, with or without this patch.
                val changed = stock.filter { (id, name) -> after[id] != name && after[id] != generatedName(name, id) }
                assertTrue("${build.name}: renamed: ${changed.entries.take(5)}", changed.isEmpty())

                val stockIds = stock.entries.associate { (id, name) -> name to id }
                val afterIds = after.entries.associate { (id, name) -> name to id }
                val mark = afterIds.getValue("drawable/$SPLASH_MARK")
                val theme = table.getLocalResource("style", SPLASH_LOGO_THEME).get().resTableMapEntry
                assertEquals("${build.name}: built on Pinterest's launch theme", stockIds.getValue("style/$PINTEREST_LAUNCH_THEME"), theme.parentId)
                val items = theme.listResValueMap()
                assertEquals(
                    "${build.name}: both icon attributes",
                    setOf(stockIds.getValue("attr/$SPLASH_ICON"), ANDROID_SPLASH_ICON_ID),
                    items.map { it.nameId }.toSet(),
                )
                for (item in items) {
                    assertEquals(build.name, DataType.REFERENCE, item.dataType)
                    assertEquals(build.name, mark, item.data)
                }

                val markFile = table.getLocalResource("drawable", SPLASH_MARK).get().resValue.dataAsString
                val inset = ResXmlDocument().apply { readBytes(module.getInputSource(markFile).openStream()) }.documentElement
                assertEquals("inset", inset.name)
                val values = inset.attributes.asSequence().associate { it.name to it }
                assertEquals(DataType.REFERENCE, values.getValue("drawable").dataType)
                assertEquals(afterIds.getValue("drawable/$SPLASH_LOGO"), values.getValue("drawable").data)
                for (side in listOf("insetLeft", "insetRight", "insetTop", "insetBottom")) {
                    val value = values.getValue(side)
                    assertEquals("${build.name}: $side", DataType.FRACTION, value.dataType)
                    assertEquals("${build.name}: $side is a fraction of the icon, not of its parent", 0, value.data and 0xF)
                    assertEquals("${build.name}: $side", 1.0 / 6, complexToFloat(value.data), 1e-4)
                }

                val logoFile = table.getLocalResource("drawable", SPLASH_LOGO).get().resValue.dataAsString
                val logo = module.getInputSource(logoFile)?.openStream()?.use { it.readBytes() }
                    ?: File(otherResources, logoFile).readBytes()
                assertArrayEquals("${build.name}: the bundled mark as it is", bundledLogo(), logo)
            }
        }
    }

    /**
     * Each resource id that holds an entry, with its type/name. The patcher's id allocator leaves
     * empty slots (no name, no value) around the ids it hands out, which Android treats as absent.
     */
    private fun names(table: TableBlock): Map<Int, String> {
        val names = HashMap<Int, String>()
        for (entry in table.resources) if (!entry.isEmpty) names[entry.resourceId] = "${entry.type}/${entry.name}"
        return names
    }

    private fun generatedName(name: String, id: Int): String {
        val type = name.substringBefore('/')
        return "$type/${type}_0x%08x".format(id)
    }

    /** TypedValue.complexToFloat, from Android's own source. */
    private fun complexToFloat(data: Int): Double =
        (data and 0xFFFFFF00.toInt()).toDouble() * RADIX_MULTS[(data shr 4) and 3]

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private companion object {
        /** android.R.attr.windowSplashScreenAnimatedIcon. */
        const val ANDROID_SPLASH_ICON_ID = 0x0101062d
        /** The overlay Pinterest's main screen inflates for its holiday launch animation, and what it plays (14.46.0). */
        val HOLIDAY_ASSETS = listOf("layout/holiday_splash_overlay", "raw/holiday_splash_rive_animation",
            "raw/holiday_splash_animation", "drawable/holiday_splash_gradient")
        val RADIX_MULTS = doubleArrayOf(1.0 / (1 shl 8), 1.0 / (1 shl 15), 1.0 / (1 shl 23), 1.0 / (1L shl 31))
    }
}
