/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.misc.repost

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.captchapopup.CALL_SERVER_INTERCEPTOR_DESCRIPTOR
import app.morphe.patches.pinedrama.captchapopup.NETWORK_EXECUTE_CALL_METHOD
import app.morphe.patches.pinedrama.misc.follow.NETWORK_PARSE_RESPONSE_METHOD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Repost diagnostics reads, held to each declared PineDrama build. The extension reads the
 * responses by shape, the way Follow diagnostics does, and a build that changes the shape would
 * only show up as "n/a" in a report; here it fails first.
 *
 * - UpvoteApi.publishUpvote takes item_id and the note first, as the hook reads them.
 * - The parse lancet's parsed response keeps its body in its one Object field and the raw
 *   response in a field of the execute lancet's return type, whose class keeps the HTTP status
 *   in its one int field.
 * - BaseResponse declares the two codes, the repost lists name their entries, and an entry
 *   names its video.
 */
class RepostDiagnosticsFieldsTest {
    private val baseResponse = "Lcom/ss/android/ugc/aweme/base/api/BaseResponse;"
    private val repostList = "Lcom/ss/android/ugc/aweme/upvote/model/RepostListResponse;"
    private val batchList = "Lcom/ss/android/ugc/aweme/upvote/model/UpvoteBatchListResponse;"
    private val upvoteStruct = "Lcom/ss/android/ugc/aweme/feed/model/upvote/UpvoteStruct;"

    @Test
    fun `the repost request hands its item id and note to the extension`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val api = classes[UPVOTE_API] ?: throw AssertionError("${apk.name}: no $UPVOTE_API")
            val publish = api.methods.filter { it.name == "publishUpvote" && it.implementation != null }
            assertEquals("${apk.name}: one publishUpvote", 1, publish.size)
            val method = publish.single()
            assertEquals("${apk.name}: publishUpvote parameters", PUBLISH_PARAMETERS,
                method.parameterTypes.map(CharSequence::toString))
            assertTrue("${apk.name}: publishUpvote is an instance method",
                !AccessFlags.STATIC.isSet(method.accessFlags))

            val registers = method.implementation!!.registerCount
            val mutable = MutableMethod(method)
            val first = mutable.implementation!!.instructions.first()
            mutable.hookPublishRequest()
            val instructions = mutable.implementation!!.instructions.toList()
            val hook = instructions[0]
            assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            val target = (hook as ReferenceInstruction).reference as MethodReference
            assertEquals(REPOST_DIAGNOSTICS, target.definingClass)
            assertEquals("onPublishRequested", target.name)
            // `this` and eleven object parameters sit in the top twelve registers; item_id is
            // the second of them and the note the third.
            val range = hook as RegisterRangeInstruction
            assertEquals("${apk.name}: item_id's register", registers - 12 + 1, range.startRegister)
            assertEquals(2, range.registerCount)
            assertTrue("${apk.name}: PineDrama's first instruction moved", instructions[1] === first)
        }
    }

    @Test
    fun `the responses keep the shape the extension reads them by`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val interceptor = classes.getValue(CALL_SERVER_INTERCEPTOR_DESCRIPTOR)
            val execute = interceptor.methods.single { it.name == NETWORK_EXECUTE_CALL_METHOD && it.implementation != null }
            val parse = interceptor.methods.single { it.name == NETWORK_PARSE_RESPONSE_METHOD && it.implementation != null }
            // FollowDiagnosticsCallTest holds the lancets' own anchors; this holds what they return.
            val rawType = execute.returnType
            val parsed = classes[parse.returnType] ?: throw AssertionError("${apk.name}: no ${parse.returnType}")
            val instanceFields = parsed.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
            assertEquals("${apk.name}: the parsed response's one Object field, its body", 1,
                instanceFields.count { it.type == "Ljava/lang/Object;" })
            assertEquals("${apk.name}: the parsed response's raw response field", 1,
                instanceFields.count { it.type == rawType })
            val raw = classes[rawType] ?: throw AssertionError("${apk.name}: no $rawType")
            assertEquals("${apk.name}: the raw response's one int field, its HTTP status", 1,
                raw.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I" })
        }
    }

    @Test
    fun `the repost answers name their codes lists and videos`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            fun ClassDef.fieldType(name: String) = fields.singleOrNull { it.name == name }?.type
            val base = classes[baseResponse] ?: throw AssertionError("${apk.name}: no BaseResponse")
            assertEquals("I", base.fieldType("status_code"))
            assertEquals("I", base.fieldType("error_code"))
            val reposts = classes[repostList] ?: throw AssertionError("${apk.name}: no $repostList")
            assertEquals("Ljava/util/List;", reposts.fieldType("upvoteLists"))
            assertEquals("Ljava/util/List;", reposts.fieldType("repostList"))
            assertEquals(baseResponse, reposts.superclass)
            val batch = classes[batchList] ?: throw AssertionError("${apk.name}: no $batchList")
            assertEquals("Ljava/util/List;", batch.fieldType("upvoteLists"))
            assertEquals(baseResponse, batch.superclass)
            val struct = classes[upvoteStruct] ?: throw AssertionError("${apk.name}: no $upvoteStruct")
            assertEquals("Ljava/lang/String;", struct.fieldType("itemId"))
        }
    }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }
}
