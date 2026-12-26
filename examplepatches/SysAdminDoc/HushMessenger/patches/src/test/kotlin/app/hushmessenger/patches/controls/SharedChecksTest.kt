package app.hushmessenger.patches.controls

import app.hushmessenger.patches.patchKtClasses
import java.lang.reflect.Modifier
import java.util.Collections
import java.util.IdentityHashMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedChecksTest {
    /**
     * A check findControls' walk doesn't list still gives the right answer, by walking the whole app again on its own: the
     * two chat sound checks did that from cb73de13 on, each about 2% of the walk. So every top-level check is listed.
     */
    @Test fun everyCheckOfTheControlsRidesTheWalk() {
        val listed = Collections.newSetFromMap(IdentityHashMap<WalkCheck, Boolean>()).apply { addAll(sharedChecks()) }
        val defined = patchKtClasses.filter { it.packageName == "app.hushmessenger.patches.controls" }.flatMap { cls ->
            cls.declaredFields.filter { Modifier.isStatic(it.modifiers) && WalkCheck::class.java.isAssignableFrom(it.type) }.map { field ->
                field.isAccessible = true
                "${cls.simpleName}.${field.name}" to field.get(null) as WalkCheck
            }
        }
        assertTrue(defined.size >= 90, "found only ${defined.size} checks, so the classes weren't read")
        assertEquals(emptyList(), defined.filter { it.second !in listed }.map { it.first })
    }
}
