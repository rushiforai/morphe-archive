/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.privacy

import app.morphe.Fixtures
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.interaction.blockauthor.FEED_RECOMMEND_FRAGMENT
import app.morphe.patches.pinedrama.interaction.blockauthor.PLAYER_CONTROLLER
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerPlayFingerprint
import app.morphe.patches.pinedrama.interaction.blockauthor.awemeParameterRegister
import app.morphe.patches.pinedrama.interaction.blockauthor.implementationResume
import app.morphe.patches.pinedrama.interaction.blockauthor.resolveNativePlaybackMembers
import app.morphe.patches.pinedrama.misc.extension.HostApplicationAttachBaseContextFingerprint
import app.morphe.takes
import com.android.apksig.internal.apk.AndroidBinXmlParser
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private const val HOST_APPLICATION = "Lcom/ss/android/ugc/aweme/app/host/AwemeHostApplication;"
private const val ANDROID_NAME = 0x01010003

/**
 * What "App lock" rests on, held to each declared PineDrama build. The lock is installed from the
 * host application's attachBaseContext, right after the framework call, with p0 handed over as
 * the application the screen callbacks are registered on. The prompt needs the biometric
 * permissions, which PineDrama declares itself, so the patch adds no manifest edit. And the lock
 * stops the video on screen through the session hold's player bridge, whose members PineDrama
 * renames: the manager getter TikTok calls getPlayerManager is LJIILJJIL on 48.2.3, so the hold's
 * old call by name found nothing and the video played on under the cover.
 */
class AppLockAnchorsTest {
    @Test
    fun `the host application takes the install after its framework call on each build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)
            val taken = classes.values.flatMap { classDef ->
                classDef.methods.filter { HostApplicationAttachBaseContextFingerprint.takes(it, classDef) }
                    .map { classDef to it }
            }
            assertEquals("$version: attachBaseContext methods matched", 1, taken.size)
            val (owner, method) = taken.single()
            assertEquals(HOST_APPLICATION, owner.type)
            assertFalse("$version: attachBaseContext is static", AccessFlags.STATIC.isSet(method.accessFlags))

            val index = appLockInstallIndex(method)
            val implementation = method.implementation!!
            // The install hands over p0 with a range invoke, which takes any register number, so
            // the one thing to hold is that p0 (this, ahead of the Context in p1) is in the frame.
            assertTrue("$version: p0 isn't in the frame", implementation.registerCount >= 2)
            val instructions = implementation.instructions.toList()
            val call = (instructions[index - 1] as ReferenceInstruction).reference as MethodReference
            assertEquals("$version: the install doesn't follow the framework call",
                "Landroid/app/Application;->attachBaseContext", "${call.definingClass}->${call.name}")
            assertTrue("$version: nothing follows the framework call to insert before", index < instructions.size)
            assertNotEquals("$version: the install would split a call from its result",
                Opcode.MOVE_RESULT_OBJECT, instructions[index].opcode)

            // p0 has to reach the lock as an Application, or the callbacks are never registered.
            var type: String? = owner.superclass
            while (type != null && type in classes) type = classes.getValue(type).superclass
            assertEquals("$version: the host application isn't an Application", "Landroid/app/Application;", type)
        }
    }

    @Test
    fun `each declared build carries the permissions the prompt needs`() {
        Fixtures.forEachDeclared { apk ->
            val permissions = usesPermissions(apk)
            assertTrue("${Fixtures.versionOf(apk)} lacks USE_BIOMETRIC: the prompt needs a manifest edit",
                "android.permission.USE_BIOMETRIC" in permissions)
            assertTrue("${Fixtures.versionOf(apk)} lacks USE_FINGERPRINT: Android 9's prompt needs a manifest edit",
                "android.permission.USE_FINGERPRINT" in permissions)
        }
    }

    /**
     * The names were read off the fixture's pauseVideo and space-key toggle with a dex dump, and a
     * new target needs its own row.
     */
    @Test
    fun `the hold's player members resolve on each build, the renamed manager getter included`() {
        val expected = mapOf(
            // version to (current-video getter, manager getter, manager, pause, resume, implementation)
            "48.3.3" to listOf("g", "LJIILJJIL", "LX/0Upg;", "LJIILJJIL", "LJIIIIZZ", "LX/0UjP;"),
        )
        assertEquals("a row for each declared build", Fixtures.declaredVersions().toSet(), expected.keys)
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)
            val controller = classes.getValue(PLAYER_CONTROLLER)
            val pauseVideo = controller.methods.single { it.name == "pauseVideo" && it.parameterTypes.isEmpty() }
            val toggle = classes.getValue(FEED_RECOMMEND_FRAGMENT).methods.single {
                it.name == "onDispatchKeyEvent" && it.parameters() == listOf("Landroid/view/KeyEvent;")
            }
            val members = resolveNativePlaybackMembers(pauseVideo, toggle) { classes[it]?.methods }
            assertEquals(
                "$version: getter, manager getter, manager, pause, resume, implementation",
                expected.getValue(version),
                listOf(members.awemeGetter.reference.name, members.managerGetter.reference.name, members.manager,
                    members.pause.reference.name, members.resume.reference.name, members.implementation),
            )
            for (getter in listOf(members.awemeGetter, members.managerGetter)) {
                assertEquals("$version: ${getter.reference.name} is PlayerController's own",
                    PLAYER_CONTROLLER, getter.reference.definingClass)
                assertFalse("$version: ${getter.reference.name} is a virtual call", getter.throughInterface)
            }
            assertEquals("$version: the manager getter answers the manager", members.manager,
                members.managerGetter.reference.returnType)
            assertTrue("$version: the pause goes through the manager interface", members.pause.throughInterface)
            assertTrue("$version: the resume goes through the manager interface", members.resume.throughInterface)

            // The guard on PineDrama's own resume sits in the implementation's resume, so that class
            // has to be the one the manager's interface calls land on, and its resume needs a local
            // for the hold's answer.
            val implementation = classes.getValue(members.implementation)
            assertTrue("$version: ${members.implementation} implements ${members.manager}",
                members.manager in implementation.interfaces)
            val resume = implementation.methods.implementationResume(members)
            assertTrue("$version: ${members.implementation}.${resume.name} has no local register", resume.locals() >= 1)
        }
    }

    @Test
    fun `the controller's play method is one method with its Aweme in p1 and a local for the answer`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val controller = classesOf(apk).getValue(PLAYER_CONTROLLER)
            val taken = controller.methods.filter { PlayerPlayFingerprint.takes(it, controller) }
            assertEquals("$version: ${taken.map { it.name }}", 1, taken.size)
            val play = taken.single()
            assertFalse("$version: the play method is static", AccessFlags.STATIC.isSet(play.accessFlags))
            assertEquals("$version: the guard hands over p0 .. p1 as controller and Aweme", 1, play.awemeParameterRegister())
            assertTrue("$version: ${play.name} has no local for the guard's answer", play.locals() >= 1)
        }
    }

    @Test
    fun `the install refuses a method it can't place itself in`() {
        val noCall = method(isStatic = false)
        assertThrows(PatchException::class.java) { appLockInstallIndex(noCall) }
        val static = method(isStatic = true)
        assertThrows(PatchException::class.java) { appLockInstallIndex(static) }
    }

    private fun Method.parameters() = parameterTypes.map { it.toString() }

    /** Registers past the parameters, with this counted on an instance method and wide types twice. */
    private fun Method.locals(): Int {
        val receiver = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
        val parameters = parameters().sumOf { if (it == "J" || it == "D") 2 else 1 }
        return implementation!!.registerCount - receiver - parameters
    }

    private fun method(isStatic: Boolean): Method = ImmutableMethod(
        HOST_APPLICATION,
        "attachBaseContext",
        listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
        "V",
        AccessFlags.PROTECTED.value or if (isStatic) AccessFlags.STATIC.value else 0,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(2, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), emptyList(), emptyList()),
    )

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }

    private fun usesPermissions(apk: File): Set<String> {
        val bytes = ZipFile(apk).use { zip ->
            zip.getInputStream(zip.getEntry("AndroidManifest.xml")).use { it.readBytes() }
        }
        val parser = AndroidBinXmlParser(ByteBuffer.wrap(bytes))
        val found = mutableSetOf<String>()
        while (parser.next() != AndroidBinXmlParser.EVENT_END_DOCUMENT) {
            if (parser.eventType != AndroidBinXmlParser.EVENT_START_ELEMENT || parser.name != "uses-permission") continue
            for (i in 0 until parser.attributeCount) {
                if (parser.getAttributeNameResourceId(i) == ANDROID_NAME) found += parser.getAttributeStringValue(i)
            }
        }
        return found
    }
}
