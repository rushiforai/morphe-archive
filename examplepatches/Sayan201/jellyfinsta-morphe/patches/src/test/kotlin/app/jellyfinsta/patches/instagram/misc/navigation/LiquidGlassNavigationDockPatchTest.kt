package app.jellyfinsta.patches.instagram.misc.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LiquidGlassNavigationDockPatchTest {
    private fun staticMethod(
        name: String,
        params: List<String>,
        registers: Int,
        body: String,
    ) = MutableMethod(
        ImmutableMethod(
            "Lfixture/MainTabUtil;",
            name,
            params.map { ImmutableMethodParameter(it, emptySet(), null) },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ),
    ).apply { addInstructions(0, body) }

    private fun instanceMethod(
        definingClass: String,
        name: String,
        params: List<String>,
        registers: Int,
        body: String,
    ) = MutableMethod(
        ImmutableMethod(
            definingClass,
            name,
            params.map { ImmutableMethodParameter(it, emptySet(), null) },
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ),
    ).apply { addInstructions(0, body) }

    @Test
    fun `color update hook guards entry and skips fallback when handled`() {
        val method = staticMethod(
            name = "updateColor",
            params = listOf("Landroid/view/View;", "I"),
            registers = 6,
            body = "return-void",
        )

        installColorUpdateHook(method)

        val calls = method.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "onTabBarColorUpdated" })
        assertEquals(Opcode.RETURN_VOID, method.implementation!!.instructions.last().opcode)
    }

    @Test
    fun `gradient suppression hook zeroes height parameter when enabled`() {
        val method = staticMethod(
            name = "updateGradient",
            params = listOf("Landroid/app/Activity;", "Landroid/view/View;", "I"),
            registers = 8,
            body = "return-void",
        )

        installGradientSuppressionHook(method)

        val calls = method.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "shouldSuppressFloatingGradient" })
    }

    @Test
    fun `settings screen hooks work on minimal 2-register instance methods and bridge visibility`() {
        val bridge = staticMethod(
            name = "setNativeTabBarVisibility",
            params = listOf("Landroid/app/Activity;", "I"),
            registers = 4,
            body = "return-void",
        )
        val target = staticMethod(
            name = "setTabBarVisibility",
            params = listOf("Landroid/app/Activity;", "I"),
            registers = 2,
            body = "return-void",
        )
        installSetNativeTabBarVisibilityBridge(bridge, target)
        val bridgeCalls = bridge.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(bridgeCalls.any { it.definingClass == "Lfixture/MainTabUtil;" && it.name == "setTabBarVisibility" })

        installNativeTabBarVisibilityGuard(target)
        val guardCalls = target.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(guardCalls.any { it.name == "onNativeTabBarVisibilityRequested" })

        val onResume = instanceMethod("Lfixture/SettingsScreenFragment;", "onResume", emptyList(), 2, "return-void")
        installSettingsScreenOpenedHook(onResume)
        val openCalls = onResume.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(openCalls.any { it.name == "onSettingsScreenOpened" })

        val onDestroy = instanceMethod("Lfixture/IgFragment;", "onDestroy", emptyList(), 2, "return-void")
        installSettingsScreenDestroyedHook(onDestroy)
        val destroyCalls = onDestroy.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(destroyCalls.any { it.name == "onSettingsScreenDestroyed" })

        val tabOnResume = instanceMethod("Lfixture/IgTabHostFragment;", "onResume", emptyList(), 2, "return-void")
        installTabHostResumedHook(tabOnResume)
        val tabCalls = tabOnResume.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(tabCalls.any { it.name == "onTabHostResumed" })

        val fragPerformResume = instanceMethod("Landroidx/fragment/app/Fragment;", "performResume", emptyList(), 2, "return-void")
        installFragmentLifecycleHook(fragPerformResume, "onFragmentResumed")
        val fragCalls = fragPerformResume.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(fragCalls.any { it.name == "onFragmentResumed" })
    }

    @Test
    fun `reels scrubber bottom dimen hook targets adjustReelsScrubberBottomDimen`() {
        val method = staticMethod(
            name = "scrubber",
            params = listOf("Landroid/view/View;"),
            registers = 6,
            body = """
                const-wide/16 v2, 0x0
                new-instance v0, Lfixture/StyleProp;
                sget-object v1, Lfixture/Edge;->BOTTOM:Lfixture/Edge;
                invoke-direct {v0, v1, v2, v3}, Lfixture/StyleProp;-><init>(Lfixture/Edge;J)V
                return-void
            """.trimIndent(),
        )
        val initIdx = method.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.let { ref ->
                ref is MethodReference && ref.name == "<init>"
            } == true
        }
        installReelsBottomDimenHook(method, initIdx, "adjustReelsScrubberBottomDimen")

        val calls = method.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "adjustReelsScrubberBottomDimen" })
    }

    @Test
    fun `reels scrubber bottom dimen hook supports 458 single-arg StyleDimen init`() {
        val method = staticMethod(
            name = "scrubber458",
            params = listOf("Landroid/view/View;"),
            registers = 6,
            body = """
                const-wide/high16 v0, 0x7ff9000000000000L
                new-instance v2, Lfixture/StyleDimen;
                invoke-direct {v2, v0, v1}, Lfixture/StyleDimen;-><init>(J)V
                return-void
            """.trimIndent(),
        )
        val initIdx = method.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.let { ref ->
                ref is MethodReference && ref.name == "<init>"
            } == true
        }
        installReelsBottomDimenHook(method, initIdx, "adjustReelsScrubberBottomDimen")

        val calls = method.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "adjustReelsScrubberBottomDimen" })
    }

    @Test
    fun `tab item touch hook intercepts via onTabChildTouch`() {
        val onTouch = instanceMethod(
            definingClass = "Lfixture/TabTouchHandler;",
            name = "onTouch",
            params = listOf("Landroid/view/View;", "Landroid/view/MotionEvent;"),
            registers = 6,
            body = """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        installTabItemTouchHook(onTouch)

        val calls = onTouch.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(calls.any { it.name == "onTabChildTouch" })
    }

    @Test
    fun `force texture view hook returns false for useSurfaceView and true for enforceTextureView`() {
        val useSurfaceView = MutableMethod(
            ImmutableMethod(
                "Lfixture/IgGrootPlayer;",
                "shouldUseSurfaceView",
                emptyList(),
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
            ),
        ).apply {
            addInstructions(
                0,
                """
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )
        }
        installForceTextureViewHook(useSurfaceView, returnWhenEnforced = false)
        val surfInsns = useSurfaceView.implementation!!.instructions
        val surfCalls = surfInsns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(surfCalls.any { it.name == "shouldEnforceTextureView" })
        val surfConst = surfInsns.takeWhile { it.opcode != Opcode.RETURN }
            .filterIsInstance<NarrowLiteralInstruction>()
            .lastOrNull()
        assertEquals(0, surfConst?.narrowLiteral)

        val enforceTexture = MutableMethod(
            ImmutableMethod(
                "Lcom/instagram/ui/simplevideolayout/SimpleVideoLayout;",
                "getEnforceTextureView",
                emptyList(),
                "Z",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
            ),
        ).apply {
            addInstructions(
                0,
                """
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )
        }
        installForceTextureViewHook(enforceTexture, returnWhenEnforced = true)
        val texInsns = enforceTexture.implementation!!.instructions
        val texCalls = texInsns
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        assertTrue(texCalls.any { it.name == "shouldEnforceTextureView" })
        val texConst = texInsns.takeWhile { it.opcode != Opcode.RETURN }
            .filterIsInstance<NarrowLiteralInstruction>()
            .lastOrNull()
        assertEquals(1, texConst?.narrowLiteral)
    }
}
