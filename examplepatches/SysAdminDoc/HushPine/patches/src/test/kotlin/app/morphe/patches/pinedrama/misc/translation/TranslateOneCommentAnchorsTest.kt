/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.translation

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.misc.commenttools.commentBindSite
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Translate one comment rests on, held to each declared build: one comment text request
 * from which the one-comment request rebuilds, the answer's fields the extension reads by name,
 * and the comment cell bind's site with the comment in a register the hook can pass.
 */
class TranslateOneCommentAnchorsTest {
    @Test
    fun `each declared build rebuilds the one-comment request and keeps the answer's names`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .associateBy { it.type }

            val requests = classes.values.flatMap { cls -> cls.methods.filter { CommentTextRequest.takes(it, cls) } }
            assertEquals("$version: comment text requests", 1, requests.size)
            val smali = requests.single().singleCommentRequest { classes.getValue(it) }
            assertTrue("$version: the rebuilt request doesn't call a service", smali.contains("invoke-interface {p4, p1, p3, p2, p0}"))
            assertTrue("$version: the rebuilt request writes no target language", smali.contains("->trgLang:"))

            fun field(owner: String, name: String, type: String) = assertNotNull(
                "$version: $owner has no $name:$type",
                classes.getValue(owner).fields.singleOrNull {
                    it.name == name && it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags)
                },
            )
            val answer = "Lcom/ss/android/ugc/aweme/comment/translation/model/CommentMultiTranslationResult;"
            val row = "Lcom/ss/android/ugc/aweme/comment/translation/model/CommentTranslationResult;"
            field(answer, "results", "Ljava/util/List;")
            field("Lcom/ss/android/ugc/aweme/base/api/BaseResponse;", "status_code", "I")
            assertEquals("$version: the answer isn't a BaseResponse",
                "Lcom/ss/android/ugc/aweme/base/api/BaseResponse;", classes.getValue(answer).superclass)
            field(row, "contentId", "Ljava/lang/String;")
            field(row, "translatedContent", "Ljava/lang/String;")
            field(row, "translationStatusCode", "I")

            val binds = classes.values.flatMap { cls -> cls.methods.filter { BaseCommentCellBindFingerprint.takes(it, cls) } }
            assertEquals("$version: comment cell binds", 1, binds.size)
            val (_, comment) = binds.single().commentBindSite()
            assertTrue("$version: the comment is in v$comment, past a 4-bit invoke", comment <= 15)
        }
    }
}
