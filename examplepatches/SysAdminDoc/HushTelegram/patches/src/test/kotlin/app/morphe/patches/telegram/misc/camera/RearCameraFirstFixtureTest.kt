/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.camera

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.addInstructions
import app.morphe.util.names.replaceInstruction
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import app.morphe.util.names.origRef
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

/** The attachment gallery's camera constructor, CameraController's photo call and the runtime. */
class RearCameraFirstFixtureTest {
    @Test fun `the extension answers the lens before CameraView reads it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + cameraHosts(build))
            val camera = context.resolveRearCameraFirst()
            val old = ImmutableMethod.of(camera)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { rearCameraFirstPatch.execute(context) })

            val front = camera.parameterRegisterNumber(2)
            val before = old.controlBody()
            val after = camera.controlBody()
            assertEquals("$name: two instructions", before.size + 2, after.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT), after.take(2).map { it.opcode })
            assertEquals(REAR_CAMERA_FRONT, after[0].controlRef())
            assertEquals("$name: the lens choice in and out", listOf(listOf(front), listOf(front)), after.take(2).map { it.namedRegisters() })
            assertEquals("$name: CameraView gets the answer", front, after.first { it.controlRef() == ATTACH_CAMERA_INIT }.namedRegisters()[2])
            for (i in before.indices) {
                assertEquals("$name: stock $i", listOf(before[i].opcode, before[i].namedRegisters(), before[i].origRef()),
                    listOf(after[i + 2].opcode, after[i + 2].namedRegisters(), after[i + 2].origRef()))
            }
            for (flag in listOf("rearCameraFirst", "cameraShutter")) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    /**
     * The one Camera.takePicture call in Telegram's code becomes the runtime's, with the same
     * registers at the same index (#165). Everything around it, the try block included, stays.
     */
    @Test fun `the photo call goes through the runtime with Telegram's own arguments`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            // The only photo call in the whole app is CameraController's, so it's the only place the sound comes from.
            val callers = FixtureDex.methodsWhere(build, { true }) { m ->
                m.implementation?.instructions?.any { it.origRef() == CAMERA_TAKE_PICTURE } == true
            }.map { "${it.definingClass}->${it.name}" }
            assertEquals("$name: Camera.takePicture callers", 1, callers.size)
            assertEquals("$name: Camera.takePicture caller", SHUTTER_CONTROLLER, callers.single().substringBefore("->"))

            val context = PatchContexts.of(ExtensionDex.classes() + cameraHosts(build))
            val hook = context.resolveCameraShutter()
            assertNull("$name: ${hook.missing}", hook.missing)
            val take = hook.method!!
            val before = ImmutableMethod.of(take).controlBody()
            val call = before[hook.index]
            hook.rehearse()
            assertEquals("$name: the rehearsal leaves the photo call alone", CAMERA_TAKE_PICTURE, take.controlBody()[hook.index].origRef())

            assertEquals(emptyList<String>(), PatchLogCapture.warnings { rearCameraFirstPatch.execute(context) })
            val after = take.controlBody()
            assertEquals("$name: same length", before.size, after.size)
            assertEquals("$name: the runtime takes the photo", Opcode.INVOKE_STATIC, after[hook.index].opcode)
            assertEquals(CAMERA_SHUTTER_TAKE, after[hook.index].controlRef())
            assertEquals("$name: camera and callbacks as Telegram passed them", call.namedRegisters(), after[hook.index].namedRegisters())
            assertEquals("$name: four registers", 4, after[hook.index].namedRegisters().size)
            for (i in before.indices) {
                if (i == hook.index) continue
                assertEquals("$name: stock $i", listOf(before[i].opcode, before[i].namedRegisters(), before[i].origRef()),
                    listOf(after[i].opcode, after[i].namedRegisters(), after[i].origRef()))
            }
            assertEquals("$name: the try block is kept", ImmutableMethod.of(take).implementation!!.tryBlocks.size,
                ImmutableMethod.of(old(build, take.name)).implementation!!.tryBlocks.size)
        }
    }

    /** A changed photo call leaves Start the camera on the rear lens whole and only the shutter switch out. */
    @Test fun `a changed photo call keeps the lens switch and logs why the shutter switch is missing`() {
        val build = Fixtures.declaredBuilds().first()
        val cases = listOf<Pair<String, (app.morphe.patcher.patch.BytecodePatchContext) -> Unit>>(
            "CameraController.takePicture no longer calls Camera.takePicture once (0)" to { context ->
                val take = context.tgMutableClassDefBy(SHUTTER_CONTROLLER).methods.single { it.origName == "takePicture" }
                val index = take.controlBody().indexOfFirst { it.origRef() == CAMERA_TAKE_PICTURE }
                take.replaceInstruction(index, "invoke-virtual {v9}, Landroid/hardware/Camera;->startPreview()V")
            },
            "CameraController.takePicture no longer calls Camera.takePicture once (2)" to { context ->
                val take = context.tgMutableClassDefBy(SHUTTER_CONTROLLER).methods.single { it.origName == "takePicture" }
                take.addInstructions(0, "invoke-virtual {p0, p0, p0, p0}, $CAMERA_TAKE_PICTURE")
            },
        )
        for ((why, change) in cases) {
            val context = PatchContexts.of(ExtensionDex.classes() + cameraHosts(build))
            change(context)
            val take = context.tgMutableClassDefBy(SHUTTER_CONTROLLER).methods.single { it.origName == "takePicture" }
            val before = take.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.origRef()) }
            assertEquals(listOf("Start the camera on the rear lens: $why. The patch goes on without Mute the camera shutter."),
                PatchLogCapture.warnings { rearCameraFirstPatch.execute(context) })
            assertEquals("$why: the photo call is untouched", before, take.controlBody().map { listOf(it.opcode, it.namedRegisters(), it.origRef()) })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods
            assertEquals("$why: the lens switch works", 1L, (status.single { it.origName == "rearCameraFirst" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals("$why: no shutter switch", 0L, (status.single { it.origName == "cameraShutter" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
        }
    }

    private companion object {
        /** The attachment camera's class and CameraController, as the build has them. */
        fun cameraHosts(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { m ->
            (m.origName == "<init>" && m.parameterTypes.map(CharSequence::toString) == ATTACH_CAMERA_PARAMETERS) ||
                m.definingClass == SHUTTER_CONTROLLER
        }.map(ImmutableClassDef::of)

        fun old(build: File, method: String) = cameraHosts(build).single { it.origType == SHUTTER_CONTROLLER }.methods
            .single { it.name == method && it.implementation != null }
    }
}
