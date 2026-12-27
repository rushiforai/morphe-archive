package app.adebisi.patches.shared

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WrapperEditsTest {
    @Test
    fun `doomedSdkType excludes KEEP and types outside the prefixes`() {
        val isDoomed = doomedSdkType(
            listOf("Lcom/tapjoy/" to 57, "Lcom/flurry/" to 49),
            setOf("Lcom/tapjoy/TapjoyFeaturedAppObject;"),
        )
        assertTrue(isDoomed("Lcom/tapjoy/TapjoyConnect;"))
        assertFalse(isDoomed("Lcom/tapjoy/TapjoyFeaturedAppObject;"))
        assertTrue(isDoomed("Lcom/flurry/android/FlurryAgent;"))
        assertFalse(isDoomed("Lcom/glu/tools/tapjoy/TapjoyInterface;"))
        assertFalse(isDoomed("Ljava/lang/Object;"))
    }

    @Test
    fun `empty KEEP treats every prefix type as doomed`() {
        val isDoomed = doomedSdkType(listOf("Lcom/flurry/" to 940))
        assertTrue(isDoomed("Lcom/flurry/android/FlurryAgent;"))
        assertFalse(isDoomed("Lcom/glu/plugins/FlurryGlu;"))
    }
}
