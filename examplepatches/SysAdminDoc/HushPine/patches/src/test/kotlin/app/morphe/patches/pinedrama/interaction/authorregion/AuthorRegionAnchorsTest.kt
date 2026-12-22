/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.authorregion

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerProgressAidFingerprint
import app.morphe.patches.pinedrama.interaction.blockauthor.VideoAuthorInfoParamsFingerprint
import app.morphe.patches.pinedrama.misc.extension.MainActivityOnCreateFingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Show author region rests on, held to each declared PineDrama build: both windows' onCreate,
 * the creator row's one bind, the container view the extension reads off the row, the two hooks
 * that say which video plays, and the Aweme members the row's text is read from.
 */
class AuthorRegionAnchorsTest {
    @Test
    fun `the creator row binds once and both feed windows have an onCreate`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            for ((fingerprint, owner) in listOf(
                AuthorRowBindFingerprint to VIDEO_AUTHOR_ROW_ASSEM,
                MainActivityOnCreateFingerprint to "Lcom/ss/android/ugc/aweme/main/MainActivity;",
                DetailActivityOnCreateFingerprint to "Lcom/ss/android/ugc/aweme/detail/ui/DetailActivity;",
                VideoAuthorInfoParamsFingerprint to "Lcom/ss/android/ugc/aweme/feed/assem/videoauthorinfo/VideoAuthorInfoVM;",
                PlayerProgressAidFingerprint to "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;",
            )) {
                val classDef = classes[owner] ?: throw AssertionError("${apk.name}: no $owner")
                val taken = classDef.methods.filter { fingerprint.takes(it, classDef) }
                assertEquals("${apk.name}: ${fingerprint.javaClass.simpleName} on $owner", 1, taken.size)
                assertFalse("${apk.name}: ${fingerprint.javaClass.simpleName} is static",
                    AccessFlags.STATIC.isSet(taken.single().accessFlags))
            }
        }
    }

    @Test
    fun `the row hands over its container view and the video names its country and author`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            assertTrue("${apk.name}: the creator row reaches no getContainerView()",
                declares(classes, VIDEO_AUTHOR_ROW_ASSEM, "getContainerView", "Landroid/view/View;"))
            for ((name, type) in listOf("getAid" to "Ljava/lang/String;", "getRegion" to "Ljava/lang/String;",
                "getAuthor" to "Lcom/ss/android/ugc/aweme/profile/model/User;")) {
                assertTrue("${apk.name}: Aweme has no $name()",
                    declares(classes, "Lcom/ss/android/ugc/aweme/feed/model/Aweme;", name, type))
            }
            assertTrue("${apk.name}: User has no getUniqueId()",
                declares(classes, "Lcom/ss/android/ugc/aweme/profile/model/User;", "getUniqueId", "Ljava/lang/String;"))
            assertTrue("${apk.name}: VideoItemParams has no getAweme()",
                declares(classes, "Lcom/ss/android/ugc/aweme/feed/model/VideoItemParams;", "getAweme",
                    "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"))
        }
    }

    @Test
    fun `the patch hands both windows and every bind over and registers last`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/authorregion/ShowAuthorRegionPatch.kt").readText()
        for (call in listOf("install(Landroid/app/Activity;)V", "onRowBound(Ljava/lang/Object;Ljava/lang/Object;)V",
            "invoke-static/range { p0 .. p1 }", "currentVideoPatch", "enableAuthorRegion()V")) {
            assertTrue("the patch never names $call", source.contains(call))
        }
        val feeder = File(root, "app/morphe/patches/pinedrama/interaction/blockauthor/CurrentVideoPatch.kt").readText()
        for (call in listOf("setCurrentVideoParams(Ljava/lang/Object;)V", "setPlayingAweme(Ljava/lang/Object;Ljava/lang/String;)V")) {
            assertTrue("the current video patch never names $call", feeder.contains(call))
        }
    }

    /** Whether [type] or a class above it declares [name] with no parameters, returning [returns]. */
    private fun declares(classes: Map<String, ClassDef>, type: String, name: String, returns: String): Boolean {
        var at: String? = type
        while (at != null) {
            val classDef = classes[at] ?: return false
            if (classDef.methods.any { it.name == name && it.parameterTypes.isEmpty() && it.returnType == returns }) return true
            at = classDef.superclass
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
