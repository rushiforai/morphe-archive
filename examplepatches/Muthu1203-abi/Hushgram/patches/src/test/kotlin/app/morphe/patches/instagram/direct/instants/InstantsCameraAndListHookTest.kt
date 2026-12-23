/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.patches.instagram.direct.instants

import app.morphe.ExtensionDex
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Save Instants and Gallery photos in Instants, over classes shaped like Instagram's. */
class InstantsCameraAndListHookTest {
    @Test
    fun theHooksAreInTheExtension() {
        for (hook in listOf(NOTE_INSTANT, INSTANTS_CAMERA_OPENED, INSTANTS_CAMERA_CLOSED, INSTANTS_PHOTO_SWAP)) {
            val declared = ExtensionDex.classDef(hook.substringBefore("->")).methods
                .filter { AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) }
                .map { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
            assertTrue("$hook is not in the extension: $declared", hook.substringAfter("->") in declared)
        }
    }

    // Save Instants

    @Test
    fun eachInstantIsHandedOverAsItsItemIsMade() {
        val context = PatchContexts.of(listOf(item()))

        context.noteInstants(context.findInstantItems(POST), POST)

        val made = context.code(ITEM, "<init>")
        assertEquals(NOTE_INSTANT, made[0].reference())
        // Two locals and the item itself come before the media.
        assertEquals(2 + 1, (made[0] as RegisterRangeInstruction).startRegister)
        assertEquals(1, made.count { it.reference() == NOTE_INSTANT })
    }

    @Test
    fun anItemMissingAViewModeOrItsMediaFailsThePatch() {
        refuses("no item") { PatchContexts.of(listOf(item(modes = listOf("ONCE", "ALWAYS")))).findInstantItems(POST) }
        refuses("no item") { PatchContexts.of(listOf(item(held = OBJECT))).findInstantItems(POST) }
        refuses("isn't made from") { PatchContexts.of(listOf(item(first = OBJECT))).findInstantItems(POST) }
    }

    // Gallery photos in Instants

    @Test
    fun theCameraSaysWhenItOpensAndCloses() {
        val context = PatchContexts.of(listOf(camera(), factory(), taker()))

        context.hookInstantsCamera(context.findInstantsCamera())

        val made = context.code(FACTORY, "create")
        val at = made.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE }
        assertEquals("right after the camera is made", INSTANTS_CAMERA_OPENED, made[at + 1].reference())
        assertEquals(1, made.count { it.reference() == INSTANTS_CAMERA_OPENED })
        assertEquals(INSTANTS_CAMERA_CLOSED, context.code(INSTANTS_CAMERA, "A09")[0].reference())
    }

    @Test
    fun aPhotoTakenIsOfferedInTheRegisterItWasReadIn() {
        val context = PatchContexts.of(listOf(camera(), factory(), taker()))

        context.hookInstantsCamera(context.findInstantsCamera())

        val taken = context.code(TAKER, "invoke")
        val cast = taken.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.reference() == BITMAP }
        val photo = (taken[cast] as OneRegisterInstruction).registerA
        assertEquals(INSTANTS_PHOTO_SWAP, taken[cast + 1].reference())
        assertEquals(photo, (taken[cast + 1] as RegisterRangeInstruction).startRegister)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, taken[cast + 2].opcode)
        assertEquals(photo, (taken[cast + 2] as OneRegisterInstruction).registerA)
        assertTrue("before it's sent on", taken.indexOfFirst { it.opcode == Opcode.INVOKE_STATIC && it.reference().contains("->A0A(") } > cast + 2)
    }

    @Test
    fun aCameraMissingAPartFailsThePatch() {
        refuses("has no $INSTANTS_CAMERA") { PatchContexts.of(listOf(factory(), taker())).findInstantsCamera() }
        refuses("nothing makes") { PatchContexts.of(listOf(camera(), taker())).findInstantsCamera() }
        refuses("0 ends") { PatchContexts.of(listOf(camera(ends = false), factory(), taker())).findInstantsCamera() }
        refuses("nothing hands a photo") { PatchContexts.of(listOf(camera(), factory())).findInstantsCamera() }
        refuses("nothing hands a photo") { PatchContexts.of(listOf(camera(), factory(), taker(cast = "Ljava/lang/String;"))).findInstantsCamera() }
    }

    private fun refuses(reason: String, search: () -> Unit) {
        val refusal = assertThrows(PatchException::class.java) { search() }
        assertTrue("refused for another reason: ${refusal.message}", refusal.message.orEmpty().contains(reason))
    }

    private fun BytecodePatchContext.code(type: String, name: String): List<Instruction> =
        mutableClassDefBy(type).methods.single { it.name == name }.implementation!!.instructions.toList()

    private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString().orEmpty()

    private companion object {
        const val OBJECT = "Ljava/lang/Object;"
        const val BITMAP = "Landroid/graphics/Bitmap;"
        const val POST = "Lfixture/Post;"
        const val ITEM = "Lfixture/InstantItem;"
        const val FACTORY = "Lfixture/CameraFactory;"
        const val TAKER = "Lfixture/PhotoTaken;"

        /** The item around an Instant: made from its media, its hashCode reading that media and naming its view mode. */
        fun item(modes: List<String> = listOf("ONCE", "REPLAYABLE"), held: String = POST, first: String = POST) = classDef(
            ITEM,
            method(ITEM, "<init>", listOf(first, "I"), "V", 5, """
                invoke-direct { p0 }, $OBJECT-><init>()V
                return-void
            """),
            method(ITEM, "hashCode", emptyList(), "I", 3, """
                iget-object v0, p0, $ITEM->A00:$held
                const-string v1, "${modes[0]}"
                const-string v1, "${modes[1]}"
                const/4 v0, 0x1
                return v0
            """),
        )

        /** The camera's state: its end, calling its superclass's, and the step a photo is sent on by. */
        fun camera(ends: Boolean = true) = classDef(
            INSTANTS_CAMERA,
            method(INSTANTS_CAMERA, "A09", emptyList(), "V", 2, if (ends) """
                invoke-super { p0 }, Lfixture/ViewModel;->A09()V
                return-void
            """ else "return-void"),
            method(INSTANTS_CAMERA, "A0A", PHOTO_STEP_PARAMETERS, "V", 4, "return-void", static = true),
        )

        /** What makes it, behind a branch as a factory shared by several screens has it. */
        fun factory() = classDef(
            FACTORY,
            method(FACTORY, "create", listOf("I"), OBJECT, 3, """
                if-eqz p1, :camera
                const/4 v0, 0x0
                return-object v0
                :camera
                new-instance v0, $INSTANTS_CAMERA
                invoke-direct { v0 }, $INSTANTS_CAMERA-><init>()V
                return-object v0
            """),
        )

        /** What a photo taken comes to, its arguments all plain objects. */
        fun taker(cast: String = BITMAP) = classDef(
            TAKER,
            method(TAKER, "invoke", List(8) { OBJECT }, OBJECT, 13, """
                move-object/from16 v0, p2
                check-cast v0, $cast
                const/4 v1, 0x0
                invoke-static { v1, v0, v1, v1 }, $INSTANTS_CAMERA->A0A(${PHOTO_STEP_PARAMETERS.joinToString("")})V
                return-object v1
            """),
        )

        fun method(owner: String, name: String, parameters: List<String>, returns: String, registers: Int, body: String, static: Boolean = false): Method {
            val flags = AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0) or
                (if (name == "<init>") AccessFlags.CONSTRUCTOR.value else 0)
            val mutable = MutableMethod(
                ImmutableMethod(
                    owner, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returns, flags, null, null,
                    ImmutableMethodImplementation(registers, emptyList(), null, null),
                ),
            )
            mutable.addInstructionsWithLabels(0, body.trimIndent())
            return ImmutableMethod.of(mutable)
        }

        fun classDef(type: String, vararg methods: Method): ClassDef =
            ImmutableClassDef(type, AccessFlags.PUBLIC.value, OBJECT, null, null, null, null, methods.toList())
    }
}
