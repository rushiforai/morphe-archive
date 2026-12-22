/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.engagement

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Show engagement rate reads, held to each declared PineDrama build: the counts on a video's
 * statistics, the grid holder bind whose view count text gets the rate, and the patch's wiring to
 * the creator row and the grid count.
 */
class EngagementRateAnchorsTest {
    private val aweme = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
    private val statistics = "Lcom/ss/android/ugc/aweme/feed/model/AwemeStatistics;"

    @Test
    fun `a video's statistics name its views likes comments shares and saves`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            fun ClassDef.hasPublicGetter(name: String, returns: String) = methods.any {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == returns &&
                    AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            val video = classes[aweme] ?: throw AssertionError("${apk.name}: no Aweme")
            assertTrue("${apk.name}: Aweme.getStatistics()", video.hasPublicGetter("getStatistics", statistics))
            val stats = classes[statistics] ?: throw AssertionError("${apk.name}: no AwemeStatistics")
            for (name in listOf("getPlayCount", "getDiggCount", "getCommentCount", "getShareCount", "getCollectCount")) {
                assertTrue("${apk.name}: AwemeStatistics.$name()", stats.hasPublicGetter(name, "J"))
            }
        }
    }

    @Test
    fun `the grid holder's bind formats each view count where the rate can follow it`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val taken = classes.values.flatMap { classDef ->
                classDef.methods.filter { ProfileGridHolderBindFingerprint.takes(it, classDef) }
            }
            assertEquals("${apk.name}: grid holder binds", 1, taken.size)
            val sites = taken.single().holderCountSites()
            assertTrue("${apk.name}: the grid holder formats no view count", sites.sites.isNotEmpty())
        }
    }

    @Test
    fun `the patch adds the rate to the creator row and the grid count and registers last`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/engagement/ShowEngagementRatePatch.kt").readText()
        val named = source.substringAfter("val showEngagementRatePatch")
        for (part in listOf("authorRowPatch", "profileGridCountPatch", "settingsPatch", "enableEngagementRate()V")) {
            assertTrue("Show engagement rate never names $part", named.contains(part))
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
