package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.util.AppArchive
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.w3c.dom.Document
import org.w3c.dom.Element

class NiagaraPatchTest {
    private val androidNs = "http://schemas.android.com/apk/res/android"
    private val intent = "Landroid/content/Intent;"

    private fun manifest(vararg activities: String): Document {
        val body = activities.joinToString("") { """<activity android:name="$it"/>""" }
        val xml = """<manifest xmlns:android="$androidNs"><application>$body</application></manifest>"""
        return DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray()))
    }

    private fun activities(doc: Document): List<Element> =
        doc.getElementsByTagName("activity").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    @Test
    fun `declares one private activity in its own task`() {
        val doc = manifest(TouchLockoutEdits.homeActivityName)
        TouchLockoutEdits.addActivity(doc)
        val (home, release) = activities(doc)
        assertEquals(TouchLockoutEdits.homeActivityName, home.getAttributeNS(androidNs, "name"))
        assertEquals(1, home.attributes.length)
        assertEquals("application", release.parentNode.nodeName)
        val attributes = (0 until release.attributes.length).associate {
            release.attributes.item(it).nodeName to release.attributes.item(it).nodeValue
        }
        assertEquals(
            mapOf(
                "android:name" to "io.github.wunderwungiel.patches.niagara.runtime.TouchReleaseActivity",
                "android:exported" to "false",
                "android:excludeFromRecents" to "true",
                "android:launchMode" to "singleTask",
                "android:screenOrientation" to "behind",
                "android:taskAffinity" to "io.github.wunderwungiel.patches.niagara.touchrelease",
                "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
            ),
            attributes,
        )
    }

    @Test
    fun `rejects a manifest without the home activity or with the helper already declared`() {
        for (doc in listOf(manifest("other"), manifest(TouchLockoutEdits.homeActivityName, TouchLockoutEdits.releaseActivityName))) {
            val before = activities(doc).size
            assertFailsWith<PatchException> { TouchLockoutEdits.addActivity(doc) }
            assertEquals(before, activities(doc).size)
        }
    }

    @Test
    fun `declares the settings permission once and keeps the rest of the manifest`() {
        val doc = manifest(TouchLockoutEdits.homeActivityName)
        TouchLockoutEdits.addSettingsPermission(doc)
        val permission = doc.documentElement.firstChild as Element
        assertEquals("uses-permission", permission.nodeName)
        assertEquals("android.permission.WRITE_SECURE_SETTINGS", permission.getAttributeNS(androidNs, "name"))
        assertEquals(1, permission.attributes.length)
        assertEquals(1, activities(doc).size)
        assertFailsWith<PatchException> { TouchLockoutEdits.addSettingsPermission(doc) }
        assertEquals(1, doc.getElementsByTagName("uses-permission").length)
    }

    @Test
    fun `hooks pass the original arguments first and nothing else changes`() {
        val types = types()
        val before = types.values.associate { it.type to bodies(it) }
        TouchLockoutEdits.hookTouches { types.getValue(it) }
        assertHooks(types)
        for (type in types.values) {
            for ((name, original) in before.getValue(type.type)) {
                val hooked = expectedHooks.any { it.owner == type.type && it.method == name }
                assertEquals(original, bodies(type).getValue(name).drop(if (hooked) 1 else 0), name)
            }
        }
    }

    @Test
    fun `hooks reject unexpected targets without mutating any class`() {
        for (broken in expectedHooks) {
            val good = original(broken)
            val variants = listOf(
                null,
                method(broken.owner, "${broken.method}2", broken.parameters, broken.returns),
                method(broken.owner, broken.method, broken.parameters, "J"),
                method(broken.owner, broken.method, broken.parameters + "I", broken.returns),
                method(broken.owner, broken.method, broken.parameters, broken.returns, registers = 17),
                ImmutableMethod(good.definingClass, good.name, good.parameters, good.returnType, 1, emptySet(), emptySet(), null),
            )
            for (variant in variants) {
                val types = types(broken, variant)
                val before = types.values.map(::bodies)
                assertFailsWith<PatchException> { TouchLockoutEdits.hookTouches { types.getValue(it) } }
                assertEquals(before, types.values.map(::bodies))
            }
        }
        val wrong = types().values.first { it.type == service }
        assertFailsWith<PatchException> { TouchLockoutEdits.hookTouches { wrong } }
    }

    @Test
    fun `hooks reject already hooked classes`() {
        val types = types()
        TouchLockoutEdits.hookTouches { types.getValue(it) }
        val before = types.values.map(::bodies)
        assertFailsWith<PatchException> { TouchLockoutEdits.hookTouches { types.getValue(it) } }
        assertEquals(before, types.values.map(::bodies))
    }

    @Test
    fun `premium forces the first two account flags and leaves the constructor body unchanged`() {
        val flags = accountFlags()
        val before = bodies(flags)
        PremiumEdits.apply { flags }
        val body = bodies(flags).getValue("<init>")
        assertTrue(body[0].isTrueConstInto(1))
        assertTrue(body[1].isTrueConstInto(2))
        assertEquals(before.getValue("<init>"), body.drop(2))
    }

    @Test
    fun `premium rejects malformed account flags without mutating them`() {
        val wrongShape = listOf(
            accountFlags(fields = listOf("a" to "Z", "b" to "Z")),
            accountFlags(fields = listOf("a" to "Z", "b" to "Z", "c" to "I")),
            accountFlags(hasEquals = false),
            accountFlags(constructors = emptyList()),
            accountFlags(constructors = listOf(
                method(PremiumEdits.flagsType, "<init>", listOf("Z", "Z", "Z"), "I"),
            )),
        )
        for ((index, flags) in wrongShape.withIndex()) {
            val before = bodies(flags)
            assertFailsWith<PatchException>("variant $index") { PremiumEdits.apply { flags } }
            assertEquals(before, bodies(flags))
        }
        val wrong = accountFlags(PremiumEdits.flagsType + "X")
        val before = bodies(wrong)
        assertFailsWith<PatchException> { PremiumEdits.apply { wrong } }
        assertEquals(before, bodies(wrong))
    }

    @Test
    fun `premium rejects an already patched account flags class`() {
        val flags = accountFlags()
        PremiumEdits.apply { flags }
        val before = bodies(flags)
        assertFailsWith<PatchException> { PremiumEdits.apply { flags } }
        assertEquals(before, bodies(flags))
    }

    @Test
    fun `premium patch is restricted to the analyzed build`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks Niagara Pro and skips the 7-day trial prompt.", unlockPremiumPatch.description)
        assertTrue(unlockPremiumPatch.default)
        val compatibility = unlockPremiumPatch.compatibility!!.single()
        assertEquals("bitpit.launcher", compatibility.packageName)
        val target = compatibility.targets.single()
        assertEquals("1.16.42", target.version)
        assertEquals(SupportedAbi.entries.associateWith { 1649 }, target.versionCodes)
        assertEquals(26, target.minSdk)
        assertFalse(target.isExperimental)
    }

    @Test
    fun `validate accepts only 1_16_42 build 1649`() {
        NiagaraBuild.validate("bitpit.launcher", "1.16.42", "1649")
        assertFailsWith<PatchException> { NiagaraBuild.validate("bitpit.launcher.beta", "1.16.42", "1649") }
        assertFailsWith<PatchException> { NiagaraBuild.validate("bitpit.launcher", "1.16.43", "1649") }
        assertFailsWith<PatchException> { NiagaraBuild.validate("bitpit.launcher", "1.16.42", "1650") }
    }

    @Test
    fun `one ui touch delay patch is non-experimental and not selected by default`() {
        assertEquals("Fix One UI touch delay", fixTouchDelayPatch.name)
        assertFalse(fixTouchDelayPatch.default)
        val compatibility = fixTouchDelayPatch.compatibility!!.single()
        assertEquals("bitpit.launcher", compatibility.packageName)
        val target = compatibility.targets.single()
        assertFalse(target.isExperimental)
        assertEquals("1.16.42", target.version)
        assertEquals(SupportedAbi.entries.associateWith { 1649 }, target.versionCodes)
        assertEquals(26, target.minSdk)
    }

    @Test
    fun `integration - dex hash and hooks against the original`() {
        val path = System.getProperty("niagara.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set NIAGARA_TEST_ARCHIVE to the original APK")
        val dex = AppArchive(path!!).use { it.read("classes.dex") }
        assertEquals(NiagaraBuild.dexSha256, NativePatcher.sha256(dex))
        val classes = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(dex)).classes
        val types = listOf(TouchLockoutEdits.homeActivityType, service).associateWith { type ->
            MutableClass(classes.single { it.type == type })
        }
        val before = types.mapValues { bodies(it.value) }
        TouchLockoutEdits.hookTouches { types.getValue(it) }
        assertHooks(types)
        for (hook in expectedHooks) {
            assertEquals(before.getValue(hook.owner).getValue(hook.method),
                bodies(types.getValue(hook.owner)).getValue(hook.method).drop(1))
        }
        CloseToIconEdits.checkIconSearch { type -> classes.singleOrNull { it.type == type } }
        CloseToIconEdits.hookHome { types.getValue(it) }
        val premium = MutableClass(classes.single { it.type == PremiumEdits.flagsType })
        val stockPremium = bodies(premium)
        PremiumEdits.apply { premium }
        val patchedPremium = bodies(premium).getValue("<init>")
        assertTrue(patchedPremium[0].isTrueConstInto(1))
        assertTrue(patchedPremium[1].isTrueConstInto(2))
        assertEquals(stockPremium.getValue("<init>"), patchedPremium.drop(2))
    }

    @Test
    fun `declares the shizuku client once`() {
        val doc = manifest(TouchLockoutEdits.homeActivityName)
        ShizukuClient.declare(doc)
        val permission = doc.documentElement.firstChild as Element
        assertEquals("uses-permission", permission.nodeName)
        assertEquals(ShizukuClient.permission, permission.getAttributeNS(androidNs, "name"))
        val provider = doc.getElementsByTagName("provider").item(0) as Element
        assertEquals("application", provider.parentNode.nodeName)
        assertEquals("rikka.shizuku.ShizukuProvider", provider.getAttributeNS(androidNs, "name"))
        assertEquals("bitpit.launcher.shizuku", provider.getAttributeNS(androidNs, "authorities"))
        assertEquals("true", provider.getAttributeNS(androidNs, "exported"))
        assertEquals("android.permission.INTERACT_ACROSS_USERS_FULL", provider.getAttributeNS(androidNs, "permission"))
        assertEquals(1, activities(doc).size)
        assertFailsWith<PatchException> { ShizukuClient.declare(doc) }
        assertEquals(1, doc.getElementsByTagName("provider").length)
    }

    @Test
    fun `both home screen patches can hook the same methods in either order`() {
        val patches = listOf<((String) -> MutableClass) -> Unit>(TouchLockoutEdits::hookTouches, CloseToIconEdits::hookHome)
        for (order in listOf(patches, patches.reversed())) {
            val types = types()
            val before = types.values.associate { it.type to bodies(it) }
            order.forEach { patch -> patch { types.getValue(it) } }
            for (name in listOf("onNewIntent", "onWindowFocusChanged")) {
                val body = bodies(types.getValue(TouchLockoutEdits.homeActivityType)).getValue(name)
                val helpers = body.take(2).map { ((it as ReferenceInstruction).reference as MethodReference).definingClass }
                assertTrue("$runtime/CloseToIcon;" in helpers)
                assertEquals(2, helpers.distinct().size)
                assertEquals(before.getValue(TouchLockoutEdits.homeActivityType).getValue(name), body.drop(2))
            }
            assertFailsWith<PatchException> { CloseToIconEdits.hookHome { types.getValue(it) } }
        }
    }

    @Test
    fun `icon search must have the expected shape`() {
        val key = "Lb/Key;"
        val closing = "Lb/Closing;"
        fun constructor(type: String, vararg parameters: String) = method(type, "<init>", parameters.toList(), "V")
        fun type(name: String, methods: List<Method>, fields: List<String> = emptyList()) = ImmutableClassDef(
            name, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(),
            fields.mapIndexed { index, field -> ImmutableField(name, "f$index", field, 1, null, emptyList(), emptySet()) },
            methods,
        )
        val fields = listOf(TouchLockoutEdits.homeActivityType, "Landroid/widget/ImageView;",
            "Landroid/graphics/RectF;", "Landroid/graphics/RectF;", closing, "J")
        val view = CloseToIconEdits.iconViewType
        val methods = listOf(constructor(view, "Landroid/content/Context;"), method(view, "onGlobalLayout", emptyList(), "V"))
        val helpers = listOf(
            type(closing, listOf(constructor(closing, key, "Landroid/os/Message;"))),
            type(key, listOf(constructor(key, "Landroid/content/ComponentName;", "Landroid/os/UserHandle;"))),
        )
        fun check(vararg types: ImmutableClassDef) =
            CloseToIconEdits.checkIconSearch { name -> types.singleOrNull { it.type == name } }

        check(type(view, methods, fields), *helpers.toTypedArray())
        assertFailsWith<PatchException> { check(*helpers.toTypedArray()) }
        assertFailsWith<PatchException> { check(type(view, methods, fields), helpers[0]) }
        for (index in 0..4) {
            val fewer = fields.filterIndexed { i, _ -> i != index }
            assertFailsWith<PatchException> { check(type(view, methods, fewer), *helpers.toTypedArray()) }
        }
        for (method in methods) {
            assertFailsWith<PatchException> { check(type(view, methods - method, fields), *helpers.toTypedArray()) }
        }
    }

    @Test
    fun `close to icon patch is restricted to the analyzed build and not selected by default`() {
        assertEquals("Close apps into their icon", closeToIconPatch.name)
        assertFalse(closeToIconPatch.default)
        val target = closeToIconPatch.compatibility!!.single().targets.single()
        assertEquals("1.16.42", target.version)
        assertFalse(target.isExperimental)
    }

    @Test
    fun `runtime brings every class it needs`() {
        val dex = javaClass.classLoader.getResourceAsStream("extensions/niagara/runtime.rve")!!.use { it.readBytes() }
        val file = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(dex))
        val own = file.classes.map { it.type }.toSet()
        val used = file.classes.flatMap { type ->
            listOfNotNull(type.superclass) + type.interfaces + type.fields.map { it.type } + type.methods.flatMap { method ->
                method.parameterTypes.map { it.toString() } + method.returnType +
                    method.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
                        when (val reference = (instruction as? ReferenceInstruction)?.reference) {
                            is MethodReference -> reference.definingClass
                            is FieldReference -> reference.definingClass
                            is TypeReference -> reference.type
                            else -> null
                        }
                    }
            }
        }.map { it.trimStart('[') }.filter { it.startsWith("L") }.toSet()
        val android = listOf("Landroid/", "Ljava/", "Ljavax/", "Ldalvik/", "Lorg/json/")
        assertEquals(emptySet(), used.filter { type -> type !in own && android.none(type::startsWith) }.toSet())
    }

    private data class Hook(
        val owner: String, val method: String, val parameters: List<String>, val returns: String,
        val target: String, val receiver: String?,
    )

    private val service = "Lbitpit/launcher/lock_screen/LockScreenService;"
    private val runtime = "Lio/github/wunderwungiel/patches/niagara/runtime"
    private val expectedHooks = listOf(
        Hook(TouchLockoutEdits.homeActivityType, "onNewIntent", listOf(intent), "V",
            "$runtime/TouchReleaseActivity;->onHomeIntent", "Landroid/app/Activity;"),
        Hook(TouchLockoutEdits.homeActivityType, "onWindowFocusChanged", listOf("Z"), "V",
            "$runtime/TouchOverlay;->onHomeFocusChanged", "Landroid/app/Activity;"),
        Hook(TouchLockoutEdits.homeActivityType, "onPause", emptyList(), "V",
            "$runtime/TouchOverlay;->onHomePause", "Landroid/app/Activity;"),
        Hook(service, "onServiceConnected", emptyList(), "V",
            "$runtime/TouchOverlay;->onServiceConnected", "Landroid/accessibilityservice/AccessibilityService;"),
        Hook(service, "onUnbind", listOf(intent), "Z",
            "$runtime/TouchOverlay;->onServiceUnbind", "Landroid/accessibilityservice/AccessibilityService;"),
    )

    private fun assertHooks(types: Map<String, MutableClass>) {
        for (hook in expectedHooks) {
            val body = types.getValue(hook.owner).methods.single { it.name == hook.method }.implementation!!
            val call = body.instructions.first()
            assertEquals(Opcode.INVOKE_STATIC, call.opcode)
            val reference = (call as ReferenceInstruction).reference as MethodReference
            assertEquals(hook.target, "${reference.definingClass}->${reference.name}")
            assertEquals("V", reference.returnType)
            assertEquals(listOfNotNull(hook.receiver) + hook.parameters, reference.parameterTypes.map { it.toString() })
            call as FiveRegisterInstruction
            val count = hook.parameters.size + 1
            assertEquals(count, call.registerCount)
            val first = body.registerCount - count
            assertEquals((first until first + count).toList(), listOf(call.registerC, call.registerD).take(count))
        }
    }

    private fun bodies(type: MutableClass): Map<String, List<Instruction>> =
        type.methods.associate { it.name to it.implementation?.instructions?.toList().orEmpty() }

    private fun accountFlags(
        type: String = PremiumEdits.flagsType,
        fields: List<Pair<String, String>> = listOf("a" to "Z", "b" to "Z", "c" to "Z"),
        constructors: List<Method> = listOf(premiumConstructor()),
        hasEquals: Boolean = true,
    ): MutableClass {
        val methods = constructors + if (hasEquals) {
            listOf(method(type, "equals", listOf("Ljava/lang/Object;"), "Z"))
        } else {
            emptyList()
        }
        val fieldDefs = fields.map { (name, fieldType) ->
            ImmutableField(type, name, fieldType, 1, null, emptyList(), emptySet())
        }
        return MutableClass(ImmutableClassDef(
            type, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), fieldDefs, methods,
        ))
    }

    private fun premiumConstructor(registers: Int = 4): Method = ImmutableMethod(
        PremiumEdits.flagsType, "<init>",
        listOf("Z", "Z", "Z").map { ImmutableMethodParameter(it, emptySet(), null) }, "V",
        1, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ), emptyList(), emptyList()),
    )

    private fun Instruction.isTrueConstInto(register: Int): Boolean =
        opcode == Opcode.CONST_4 && this is OneRegisterInstruction && this is NarrowLiteralInstruction &&
            registerA == register && narrowLiteral == 1

    private fun original(hook: Hook) = method(hook.owner, hook.method, hook.parameters, hook.returns)

    private fun method(
        owner: String, name: String, parameters: List<String>, returns: String, registers: Int = parameters.size + 2,
    ): Method = ImmutableMethod(
        owner, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, returns, 1, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, listOf(
            ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ), emptyList(), emptyList()),
    )

    /** Both hooked classes, optionally with one hooked method replaced or left out. */
    private fun types(broken: Hook? = null, replacement: Method? = null): Map<String, MutableClass> =
        expectedHooks.groupBy { it.owner }.mapValues { (owner, hooks) ->
            val methods = hooks.mapNotNull { if (it == broken) replacement else original(it) } +
                method(owner, "untouched", emptyList(), "V")
            MutableClass(ImmutableClassDef(owner, 1, "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(), methods))
        }
}
