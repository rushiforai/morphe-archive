/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.inbox

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.DexFile
import com.android.tools.smali.dexlib2.iface.MultiDexContainer
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val BEAN = "Lcom/ss/android/ugc/aweme/notice/repo/list/bean/"
private const val UI = "Lcom/ss/android/ugc/aweme/notice/repo/list/uitemplate/"

/**
 * Group likes per comment: the page handler it hooks, the cell bind, and every field
 * ActivityLikeBundler reads or writes by name, held to the declared build so a rename fails here
 * rather than on a phone. PineDrama renames many inbox fields TikTok keeps, so each one is proved.
 */
class GroupActivityLikesAnchorsTest {
    @Test
    fun `the page handler, its load reasons, the cell bind and the bundler's fields all resolve`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classes(apk)
            val vm = classes.getValue(INBOX_REGULAR_VM)
            val handlers = vm.methods.filter { NotificationPageHandlerFingerprint.takes(it, vm) }
            assertEquals("${apk.name}: page handlers", 1, handlers.size)
            val handler = handlers.single()
            assertTrue(!AccessFlags.STATIC.isSet(handler.accessFlags))
            // The hook goes in at index 0, so nothing in the handler may branch back onto it.
            val code = handler.implementation!!.instructions.toList()
            var offset = 0
            val starts = code.map { instruction -> offset.also { offset += instruction.codeUnits } }
            code.forEachIndexed { index, instruction ->
                if (instruction is OffsetInstruction && instruction.opcode != Opcode.PACKED_SWITCH &&
                    instruction.opcode != Opcode.SPARSE_SWITCH && instruction.opcode != Opcode.FILL_ARRAY_DATA
                ) {
                    assertTrue("${apk.name}: a branch lands on the handler's first instruction",
                        starts[index] + instruction.codeOffset != 0)
                }
            }
            val reason = classes.getValue(handler.parameterTypes[1].toString())
            assertEquals("Ljava/lang/Enum;", reason.superclass)
            val constants = reason.fields.filter { AccessFlags.ENUM.isSet(it.accessFlags) }.map { it.name }.toSet()
            assertTrue("${apk.name}: load reasons $constants",
                constants.containsAll(setOf("LOAD_MORE", "FIRST_REFRESH", "REFRESH")))
            assertTrue(vm.methods.any { it.name == "getGroupType" && it.parameterTypes.isEmpty() && it.returnType == "I" })

            val cell = classes.getValue(TEMPLATE_NOTIFICATION_CELL)
            val binds = cell.methods.filter { InboxNotificationNormalBind.takes(it, cell) }
            assertEquals("${apk.name}: plain binds", 1, binds.size)

            fun field(owner: String, name: String, type: String) {
                // Declared on the class or a superclass, the way Reflect.field looks it up.
                var current: ClassDef? = classes.getValue(owner)
                while (current != null) {
                    val found = current.fields.firstOrNull { it.name == name && !AccessFlags.STATIC.isSet(it.accessFlags) }
                    if (found != null) {
                        assertEquals("${apk.name}: $owner.$name", type, found.type)
                        return
                    }
                    current = current.superclass?.let { classes[it] }
                }
                throw AssertionError("${apk.name}: $owner has no field $name")
            }
            field(NOTICE_LISTS_RESPONSE, "notices", "Ljava/util/List;")
            field("${BEAN}NoticeItems;", "items", "Ljava/util/List;")
            field("${BEAN}MusNotice;", "nid", "Ljava/lang/String;")
            field("${BEAN}MusNotice;", "type", "I")
            field("${BEAN}MusNotice;", "hasRead", "Z")
            field("${BEAN}MusNotice;", "templateNotice", "${BEAN}GeneralTemplateNotice;")
            field("${BEAN}GeneralTemplateNotice;", "legacySubType", "Ljava/lang/Integer;")
            field("${BEAN}GeneralTemplateNotice;", "hasRead", "Z")
            field("${BEAN}GeneralTemplateNotice;", "extraData", "${BEAN}NoticeExtraData;")
            field("${BEAN}GeneralTemplateNotice;", "uiTemplate", "${UI}NoticeUITemplate;")
            field("${BEAN}NoticeExtraData;", "aweme", "Lcom/ss/android/ugc/aweme/feed/model/Aweme;")
            field("${BEAN}NoticeExtraData;", "comment", "Lcom/ss/android/ugc/aweme/comment/model/Comment;")
            field("Lcom/ss/android/ugc/aweme/comment/model/Comment;", "cid", "Ljava/lang/String;")
            field("Lcom/ss/android/ugc/aweme/comment/model/Comment;", "awemeId", "Ljava/lang/String;")
            field("${UI}NoticeUITemplate;", "titleTemplate", "${UI}TitleTemplate;")
            field("${UI}TitleTemplate;", "mergeCount", "I")
            field("${UI}TitleTemplate;", "fromUsers", "Ljava/util/List;")
            field("Lcom/ss/android/ugc/aweme/profile/model/User;", "uid", "Ljava/lang/String;")
            assertTrue(classes.getValue("Lcom/ss/android/ugc/aweme/feed/model/Aweme;").methods
                .any { it.name == "getAid" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" })
            assertTrue(classes.getValue("Lcom/bytedance/ies/powerlist/PowerCell;").methods
                .any { it.name == "getAttachView\$powerlist_release" && it.parameterTypes.isEmpty() })
        }
    }

    private fun classes(apk: java.io.File): Map<String, ClassDef> {
        val dex: MultiDexContainer<out DexFile> = Fixtures.dexContainer(apk, Opcodes.getDefault())
        return dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }.associateBy { it.type }
    }
}
