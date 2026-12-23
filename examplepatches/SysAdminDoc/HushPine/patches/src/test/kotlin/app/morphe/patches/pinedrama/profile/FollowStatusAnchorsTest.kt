/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.profile

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Show follow status rests on, held to each declared PineDrama build: the profile header
 * item's text bind and the base class members the hook reads there, the follow list cell's bind
 * and the account its item holds, and the relation numbers both read.
 */
class FollowStatusAnchorsTest {
    private val user = "Lcom/ss/android/ugc/aweme/profile/model/User;"

    @Test
    fun `the header item and the follow list cell each bind once with room for the hook`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            for ((fingerprint, owner) in listOf(
                ProfileHeaderTextBindFingerprint to HEADER_TEXT_ITEM,
                RelationCellBindFingerprint to RELATION_USER_CELL,
            )) {
                val classDef = classes[owner] ?: throw AssertionError("${apk.name}: no $owner")
                val taken = classDef.methods.filter { fingerprint.takes(it, classDef) }
                assertEquals("${apk.name}: ${fingerprint.javaClass.simpleName}", 1, taken.size)
                val method = taken.single()
                assertFalse("${apk.name}: ${method.name} is static", AccessFlags.STATIC.isSet(method.accessFlags))
                assertTrue("${apk.name}: ${method.name} has no two free registers",
                    method.implementation!!.registerCount - method.parameterTypes.size - 1 >= 2)
            }
            val base = classes.getValue(BASE_UI_COMPONENT)
            assertNotNull("${apk.name}: no single common info getter", base.commonInfoGetter())
            assertNotNull("${apk.name}: no single item view field", base.itemViewField())

            val cell = classes.getValue(RELATION_USER_CELL)
            assertTrue("${apk.name}: the follow list cell isn't a reused slot", extends(classes, cell, REUSED_SLOT_ASSEM))
            assertTrue("${apk.name}: the reused slot has no getContentView()",
                classes.getValue(REUSED_SLOT_ASSEM).methods.any {
                    it.name == "getContentView" && it.parameterTypes.isEmpty() && it.returnType == "Landroid/view/View;"
                })
            val bind = cell.methods.single { RelationCellBindFingerprint.takes(it, cell) }
            val itemType = (bind.implementation!!.instructions.first() as ReferenceInstruction)
                .reference.let { it as TypeReference }.type
            val item = classes[itemType] ?: throw AssertionError("${apk.name}: no $itemType")
            assertEquals("${apk.name}: the list item holds one account", 1,
                item.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == user })
        }
    }

    /** 48.3.3 draws a profile's @username from an item of its own, and the label never came up there. */
    @Test
    fun `the newer header's username item binds once and leads to the view and the profile`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val item = classes[USERNAME_ITEM] ?: throw AssertionError("${apk.name}: no $USERNAME_ITEM")
            assertTrue("${apk.name}: the username item isn't a $PROFILE_ITEM", extends(classes, item, PROFILE_ITEM))
            val bind = item.methods.filter { UsernameItemBindFingerprint.takes(it, item) }
            assertEquals("${apk.name}: username binds", 1, bind.size)
            assertTrue("${apk.name}: ${bind[0].name} has no two free registers", bind[0].implementation!!.registerCount - 1 >= 2)
            val view = bind[0].boundViewField()
            assertNotNull("${apk.name}: ${bind[0].name} reads no single view field", view)
            val base = classes.getValue(PROFILE_ITEM)
            assertTrue("${apk.name}: $view isn't the base's", base.fields.any { it.name == view && it.type == "Landroid/view/View;" })
            assertNotNull("${apk.name}: no single common info getter", base.commonInfoGetter())
        }
    }

    @Test
    fun `the profile info and the account name the relation both ways`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val data = "Lcom/ss/android/ugc/profile/platform/base/data/"
            for ((owner, getters) in listOf(
                PROFILE_COMMON_INFO to listOf("getUserProfileInfo", "getUserRelationInfo"),
                "${data}UserProfileInfo;" to listOf("getUsername", "getUid"),
                "${data}UserRelationInfo;" to listOf("getFollowStatus", "getFollowerStatus"),
                user to listOf("getUniqueId", "getNickname", "getUid", "getFollowStatus", "getFollowerStatus"),
            )) {
                val classDef = classes[owner] ?: throw AssertionError("${apk.name}: no $owner")
                for (name in getters) {
                    assertTrue("${apk.name}: $owner has no public $name()", classDef.methods.any {
                        it.name == name && it.parameterTypes.isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags)
                    })
                }
            }
        }
    }

    @Test
    fun `the patch hands both binds over and registers last`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/profile/ShowFollowStatusPatch.kt").readText()
        for (call in listOf("onHeaderText(\${ANDROID_VIEW}Ljava/lang/Object;)V",
            "onRelationCell(\${ANDROID_VIEW}Ljava/lang/Object;)V", "move-object/from16 v0, p0", "enableFollowStatus()V",
            "handOverHeaderText(PROFILE_ITEM,", "handOverHeaderText(BASE_UI_COMPONENT,")) {
            assertTrue("the patch never names $call", source.contains(call))
        }
        assertTrue("the flag goes in after both hooks",
            source.indexOf("enableFollowStatus()V") > source.indexOf("onRelationCell("))
    }

    private fun extends(classes: Map<String, ClassDef>, classDef: ClassDef, type: String): Boolean {
        var at: String? = classDef.superclass
        while (at != null) {
            if (at == type) return true
            at = classes[at]?.superclass
        }
        return false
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
