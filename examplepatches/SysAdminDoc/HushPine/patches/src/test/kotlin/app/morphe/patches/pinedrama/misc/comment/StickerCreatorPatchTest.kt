package app.morphe.patches.pinedrama.misc.comment

import app.morphe.BridgeTypeFlow
import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Create stickers (#156, #88, #14) on PineDrama 48.0.4, read against the fixture's base APK. The
 * sticker panel itself is in the df_im_bootfinish module, which no fixture holds, so everything
 * the patch anchors on here is base code: the keyboard that shows the panel, the upload's two
 * calls, the comment photo-to-sticker's add to Saved and the API factory the save is built with.
 */
class StickerCreatorPatchTest {
    private val fingerprints = listOf(
        CommentStickerPanelFingerprint,
        StickerUploadConfigFingerprint,
        StickerServerParameterFingerprint,
        StickerAddToSavedFingerprint,
        StickerApiFactoryFingerprint,
    )

    @Test
    fun `each fingerprint takes one method in every retained fixture`() {
        fixtures { apk, classes ->
            for (fingerprint in fingerprints) {
                assertEquals("$apk: ${fingerprint.javaClass.simpleName}", 1, taken(fingerprint, classes).size)
            }
        }
    }

    @Test
    fun `the bridges call what PineDrama calls and pass the verifier's typing`() {
        val lines = mapOf(
            "uploadConfig" to 4, "uploadServerParameter" to 3, "addToSaved" to 8, "continuationType" to 2,
            "canSave" to 2, "saveApi" to 7, "saveSticker" to 7,
        )
        fixtures { apk, classes ->
            val calls = calls(classes)
            val save = save(classes, calls)
            val saveMethod = stickerSaveMethod(save, AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value)
            val methods = classes.flatMap { classDef -> classDef.methods.map { it.signature() } }.toSet() +
                saveMethod.signature() + "$STICKER_CREATOR->saveApi()Ljava/lang/Object;"
            val fields = classes.flatMap { classDef -> classDef.fields.map { "${it.definingClass}->${it.name}:${it.type}" } }.toSet()
            val bridges = stickerCreatorBridges(calls) + stickerSaveBridges(save)
            assertEquals(apk, lines.keys, bridges.map { it.name }.toSet())
            for (bridge in bridges) {
                assertEquals("$apk: ${bridge.name} keeps every line", lines.getValue(bridge.name), bridge.implementation!!.instructions.count())
                assertEquals("$apk: ${bridge.name}", emptyList<BridgeTypeFlow.Problem>(), BridgeTypeFlow.check(bridge))
                for (reference in bridge.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }) {
                    when (reference) {
                        is MethodReference -> assertTrue("$apk: ${bridge.name} calls ${reference.signature()}", reference.signature() in methods)
                        is FieldReference -> assertTrue("$apk: ${bridge.name} reads ${reference.name}", "${reference.definingClass}->${reference.name}:${reference.type}" in fields)
                    }
                }
            }
            assertTrue("$apk: the continuation ${calls.continuation}", classes.any { it.type == calls.continuation })
        }
    }

    /** The shipped dex has R8's public static stubs, not the source's package-private ones. */
    @Test
    fun `the bridges replace public static stubs with their flags kept and refuse an instance stub`() {
        val publicStatic = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        fixtures { apk, classes ->
            val calls = calls(classes)
            val save = save(classes, calls)
            val stubs = stickerCreatorBridges(calls) { publicStatic } + stickerSaveBridges(save) { publicStatic }
            val extension = MutableClass(stickerCreator(stubs))
            extension.swapStickerStubs(calls, save)
            assertEquals(apk, stubs.map { it.name }.toSet(), extension.methods.map { it.name }.toSet())
            for (bridge in extension.methods) {
                assertEquals("$apk: ${bridge.name}", publicStatic, bridge.accessFlags)
                assertTrue("$apk: ${bridge.name} is the bridge", stubs.none { stub -> stub === bridge })
            }

            val instance = stickerCreatorBridges(calls) { name ->
                if (name == "addToSaved") AccessFlags.PUBLIC.value else publicStatic
            } + stickerSaveBridges(save) { publicStatic }
            val refused = assertThrows(PatchException::class.java) {
                MutableClass(stickerCreator(instance)).swapStickerStubs(calls, save)
            }
            assertEquals(apk, "Create stickers: the addToSaved stub isn't static", refused.message)
        }
    }

    private fun stickerCreator(methods: List<MutableMethod>) = ImmutableClassDef(
        STICKER_CREATOR, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, "Ljava/lang/Object;",
        emptyList(), null, emptySet(), emptyList(), methods,
    )

    /**
     * 48.0.4's StickerApiV2 has no save (the root of #14): the patch declares one the way
     * StickerApiV2 declares favorites/update, with the field names from TikTok's own StickerApiV2.
     */
    @Test
    fun `the save is declared like StickerApiV2's own calls`() {
        fixtures { apk, classes ->
            val stickerApi = classes.single { it.type == STICKER_API_V2 }
            val update = stickerApi.methods.single { method -> method.annotations.any { it.value() == FAVORITES_UPDATE } }
            assertTrue("$apk: no save of its own", stickerApi.methods.none { method -> method.annotations.any { it.value() == SAVE_PATH } })

            val calls = calls(classes)
            val save = save(classes, calls)
            val flags = AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value
            val method = stickerSaveMethod(save, flags)
            assertEquals(apk, SAVE_API, method.definingClass)
            assertEquals(apk, flags, method.accessFlags)
            assertEquals(apk, "Ljava/lang/Object;", method.returnType)
            assertEquals(apk, SAVE_TYPES + calls.continuation, method.parameterTypes.map { it.toString() })

            val updatePost = update.annotations.single { it.value() == FAVORITES_UPDATE }
            val post = method.annotations.single { it.type == updatePost.type }
            assertEquals(apk, SAVE_PATH, post.value())
            assertEquals(apk, updatePost.visibility, post.visibility)
            val signature = method.annotations.single { it.type == "Ldalvik/annotation/Signature;" }
            val text = (signature.elements.single().value as ArrayEncodedValue).value.joinToString("") { (it as StringEncodedValue).value }
            assertEquals(
                apk,
                "(ILjava/lang/String;IILjava/util/List<Ljava/lang/String;>;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;" +
                    "${calls.continuation.dropLast(1)}<-Lcom/ss/android/ugc/aweme/im/sticker/api/model/SaveStickerResp;>;)Ljava/lang/Object;",
                text,
            )
            assertTrue("$apk: SaveStickerResp", classes.any { it.type == "Lcom/ss/android/ugc/aweme/im/sticker/api/model/SaveStickerResp;" })

            val updateQuery = update.parameters.first().annotations.single()
            val names = method.parameters.dropLast(1).map { parameter ->
                val query = parameter.annotations.single()
                assertEquals(apk, updateQuery.type, query.type)
                assertEquals(apk, updateQuery.visibility, query.visibility)
                query.value()
            }
            assertEquals(apk, SAVE_FIELDS, names)
            assertTrue("$apk: the continuation has no query name", method.parameters.last().annotations.isEmpty())
        }
    }

    @Test
    fun `SaveApi gets the annotated save in place of the plain one and refuses another shape`() {
        fixtures { apk, classes ->
            val save = save(classes, calls(classes))
            val flags = AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value
            val api = MutableClass(saveApi(SAVE_TYPES + "Ljava/lang/Object;", flags))
            api.swapSaveApi(save)
            val swapped = api.methods.single()
            assertEquals(apk, SAVE_TYPES + save.continuation, swapped.parameterTypes.map { it.toString() })
            assertEquals(apk, flags, swapped.accessFlags)
            assertEquals(apk, 2, swapped.annotations.size)

            val refused = assertThrows(PatchException::class.java) {
                MutableClass(saveApi(SAVE_TYPES.dropLast(1) + "Ljava/lang/Object;", flags)).swapSaveApi(save)
            }
            assertTrue(apk, refused.message!!.startsWith("Create stickers: SaveApi.save takes"))
        }
    }

    private fun saveApi(parameters: List<String>, flags: Int) = ImmutableClassDef(
        SAVE_API, AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value, "Ljava/lang/Object;",
        emptyList(), null, emptySet(), emptyList(),
        listOf(
            ImmutableMethod(
                SAVE_API, "save", parameters.map { ImmutableMethodParameter(it, null, null) }, "Ljava/lang/Object;",
                flags, null, null, null,
            ),
        ),
    )

    /**
     * The hook sits right after the keyboard shows the sticker slot, and hands over the register
     * the slot was just cast to a View in. The opener as shipped has no hook, so the same check
     * fails on it.
     */
    @Test
    fun `the keyboard hands the sticker slot to StickerCreator right after showing it`() {
        fixtures { apk, classes ->
            val original = taken(CommentStickerPanelFingerprint, classes).single()
            assertEquals("$apk: the shipped opener", -1, hookIndex(original.implementation!!.instructions.toList()))

            val method = MutableMethod(original)
            method.addStickerPanelHook()
            val code = method.implementation!!.instructions.toList()
            val hook = hookIndex(code)
            assertNotEquals("$apk: no hook", -1, hook)
            assertEquals("$apk: one hook", 1, code.count { isHook(it) })
            val shown = code[hook - 1]
            val shownTarget = (shown as ReferenceInstruction).reference as MethodReference
            assertEquals(apk, listOf("I", "Landroid/view/View;"), shownTarget.parameterTypes.map { it.toString() })
            val slot = (shown as FiveRegisterInstruction).registerD
            val range = code[hook] as RegisterRangeInstruction
            assertEquals(apk, slot to 1, range.startRegister to range.registerCount)
            val cast = code[hook - 2]
            assertEquals(apk, Opcode.CHECK_CAST, cast.opcode)
            assertEquals(apk, slot, (cast as OneRegisterInstruction).registerA)
            assertEquals(apk, "Landroid/view/View;", ((cast as ReferenceInstruction).reference as TypeReference).type)
            // The shown slot is the one the sticker panel was just mounted into.
            val opened = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == PANEL_OPEN_LOG }
            val mount = (opened until hook).first { index ->
                val target = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                target?.parameterTypes?.map { it.toString() } == listOf("Lcom/bytedance/assem/arch/core/UIAssem;", "Lkotlin/jvm/functions/Function1;")
            }
            assertTrue("$apk: no show between the mount and the hook", (mount + 1 until hook - 1).none { index ->
                val target = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                target?.parameterTypes?.map { it.toString() } == listOf("I", "Landroid/view/View;")
            })
        }
    }

    private fun isHook(instruction: Instruction): Boolean {
        val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
        return instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
            "${target.definingClass}->${target.name}" == "$STICKER_CREATOR->onStickerPanel"
    }

    private fun hookIndex(code: List<Instruction>) = code.indexOfFirst { isHook(it) }

    private fun Annotation.value() = (elements.singleOrNull { it.name == "value" }?.value as? StringEncodedValue)?.value

    private fun calls(classes: List<ClassDef>) = stickerCreatorCalls(
        taken(StickerUploadConfigFingerprint, classes).single(),
        taken(StickerServerParameterFingerprint, classes).single(),
        taken(StickerAddToSavedFingerprint, classes).single(),
    )

    private fun save(classes: List<ClassDef>, calls: StickerCreatorCalls) = stickerSaveCalls(
        taken(StickerApiFactoryFingerprint, classes).single(),
        classes.single { it.type == STICKER_API_V2 },
        calls.continuation,
    )

    private fun taken(fingerprint: Fingerprint, classes: List<ClassDef>) =
        classes.flatMap { classDef -> classDef.methods.filter { fingerprint.takes(it, classDef) } }

    private fun MethodReference.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun fixtures(check: (String, List<ClassDef>) -> Unit) {
        val apks = Fixtures.apks()
        assertTrue("fixtures: ${apks.map { it.name }}", apks.containsAll(Fixtures.declared()))
        apks.forEach { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            check(apk.name, container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes })
        }
    }
}
