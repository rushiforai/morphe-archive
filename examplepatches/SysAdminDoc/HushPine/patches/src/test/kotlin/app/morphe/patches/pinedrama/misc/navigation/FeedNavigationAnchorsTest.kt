/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.navigation

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val TOP_TAB = "Lcom/ss/android/ugc/aweme/hometab/base/TopTabNode;"
private const val BOTTOM_TAB = "Lcom/ss/android/ugc/aweme/hometab/base/BottomTabNode;"

/**
 * The Feed tabs page's three patches on each declared build: every fingerprint takes the one
 * method it's for, and each edit goes in where that method leaves it room.
 */
class FeedNavigationAnchorsTest {
    /** The one method each fingerprint takes in [apk], with its class, and the classes named. */
    private class Found(
        val version: String,
        private val methods: Map<Fingerprint, List<Pair<ClassDef, Method>>>,
        val classes: Map<String, ClassDef>,
    ) {
        fun one(fingerprint: Fingerprint): Pair<ClassDef, Method> = methods.getValue(fingerprint).let { found ->
            assertEquals("$version: ${fingerprint::class.simpleName} takes " +
                found.joinToString { "${it.first.type}->${it.second.name}" }, 1, found.size)
            found.single()
        }
    }

    private fun scan(apk: File, types: Set<String>, vararg fingerprints: Fingerprint): Found {
        val methods = fingerprints.associateWith { mutableListOf<Pair<ClassDef, Method>>() }
        val classes = HashMap<String, ClassDef>()
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) {
                if (classDef.type in types) classes[classDef.type] = classDef
                for (method in classDef.methods) {
                    if (method.implementation == null) continue
                    for ((fingerprint, found) in methods) {
                        if (fingerprint.takes(method, classDef)) found += classDef to method
                    }
                }
            }
        }
        return Found(Fixtures.versionOf(apk), methods, classes)
    }

    private fun Method.calls(name: String) = implementation!!.instructions.count {
        it.getReference<MethodReference>()?.name == name
    }

    @Test
    fun `the tab lists, the strip and the badges are where Feed and bottom tabs edits them`() {
        Fixtures.forEachDeclared { apk ->
            val found = scan(
                apk, setOf(TOP_TAB, BOTTOM_TAB), TopTabModelListFingerprint, BottomTabModelListFingerprint,
                TopTabLayoutConstructorFingerprint, TabCountDotVisibilityFingerprint, TabDotVisibilityFingerprint,
            )
            val version = found.version
            val top = found.one(TopTabModelListFingerprint).second
            val bottom = found.one(BottomTabModelListFingerprint).second
            assertNotEquals("$version: one method answers for both lists", top.name, bottom.name)
            for ((list, filter) in listOf(top to "filterTopTabs", bottom to "filterBottomTabs")) {
                val edited = MutableMethod(list).apply { filterTabList(filter) }
                val returns = list.implementation!!.instructions.count { it.opcode == Opcode.RETURN_OBJECT }
                assertTrue("$version: ${list.name} hands back no list", returns > 0)
                assertEquals("$version: a way out of ${list.name} skips $filter", returns, edited.calls(filter))
            }

            // The filter reads each tab's tag by name, so the name and its reach have to stay.
            for (type in listOf(TOP_TAB, BOTTOM_TAB)) {
                val tag = found.classes[type]?.methods?.singleOrNull { it.name == "tag" && it.parameterTypes.isEmpty() }
                assertNotNull("$version: $type has no tag()", tag)
                assertEquals("Ljava/lang/String;", tag!!.returnType)
                assertTrue("$version: $type's tag() isn't public", AccessFlags.PUBLIC.isSet(tag.accessFlags))
            }

            val strip = found.one(TopTabLayoutConstructorFingerprint).second
            assertEquals("$version: the strip's constructor returns in more than one place", 1,
                strip.implementation!!.instructions.count { it.opcode == Opcode.RETURN_VOID })

            val (icon, count) = found.one(TabCountDotVisibilityFingerprint)
            val (dotIcon, dot) = found.one(TabDotVisibilityFingerprint)
            assertEquals("$version: the two badges are drawn by different views", icon.type, dotIcon.type)
            for (name in listOf("getCountDotView", "getRedDotVIew")) {
                assertTrue("$version: ${icon.type} has no $name", icon.methods.any { it.name == name })
            }
            for (setter in listOf(count, dot)) {
                assertEquals("I", setter.parameterTypes.single().toString())
                assertEquals(1, MutableMethod(setter).apply { answerBadgeVisibility("hook") }.calls("hook"))
            }
        }
    }

    @Test
    fun `a tap on Home and a pull down end the way PineDrama's own skipped refresh does`() {
        Fixtures.forEachDeclared { apk ->
            val found = scan(
                apk, setOf(REFRESH_PANEL), ForYouRefreshFingerprint, HomeTapRefreshFingerprint, PullRefreshListenerFingerprint,
            )
            val version = found.version
            val ending = found.one(ForYouRefreshFingerprint).second.refreshEnding()
            assertNotNull("$version: the feed's refresh posts no end for one it skips", ending)

            val tap = MutableMethod(found.one(HomeTapRefreshFingerprint).second).apply { keepHomeTap(ending!!) }
            assertEquals(1, tap.calls("keepTap"))
            val panel = found.classes[REFRESH_PANEL]
            assertTrue("$version: the refresh panel has no setRefreshing(boolean)", panel != null && panel.methods.any {
                it.name == "setRefreshing" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
            })
            val pull = MutableMethod(found.one(PullRefreshListenerFingerprint).second).apply { keepPullDown(ending!!) }
            assertEquals(1, pull.calls("keepPull"))
            assertEquals("$version: the kept pull leaves the spinner going", 1,
                pull.implementation!!.instructions.take(10).count {
                    it.getReference<MethodReference>()?.name == "setRefreshing"
                })
        }
    }

    @Test
    fun `the feed's button row has one check and one place it sets a button`() {
        Fixtures.forEachDeclared { apk ->
            val found = scan(apk, emptySet(), FeedButtonsGateFingerprint, FeedButtonStateFingerprint)
            val gate = found.one(FeedButtonsGateFingerprint).second
            assertTrue("${found.version}: the check has no local for the guard",
                gate.implementation!!.registerCount > 1)
            val state = found.one(FeedButtonStateFingerprint).second
            assertTrue("${found.version}: the button isn't in p1", !AccessFlags.STATIC.isSet(state.accessFlags))
        }
    }
}
