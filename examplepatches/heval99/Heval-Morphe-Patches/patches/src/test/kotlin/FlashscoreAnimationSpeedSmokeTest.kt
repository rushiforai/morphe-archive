import app.template.patches.flashscore.misc.animations.FLASHSCORE_ANIMATION_SPEED
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** "Animation speed" reaches every place Flashscore reads the animation scale: the system setting and ValueAnimator. */
class FlashscoreAnimationSpeedSmokeTest {
    @TempDir
    lateinit var workDir: File

    /** Method -> how many calls to [owner].[name] it holds, our extensions left out. */
    private fun List<ClassDef>.callers(owner: String, name: String): Map<String, Int> =
        filterNot { it.type.startsWith("Lapp/template/extension/") }.flatMap { c ->
            c.methods.filter { it.implementation != null }.map { m ->
                "${c.type}->${m.name}(${m.parameterTypes.joinToString("")})" to m.instructions().count { insn ->
                    val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == owner && call.name == name
                }
            }
        }.filter { it.second > 0 }.toMap()

    @Test
    fun `every read of the animation scale goes through the switches`() {
        val root = repoRoot()
        val apk = File(root, "apks/flashscore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = COMPATIBILITY_FLASHSCORE.packageName!!,
            version = COMPATIBILITY_FLASHSCORE.targets.single().version!!,
            patchNames = setOf("Animation speed"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val stock = StockApk.read(apk)
        for ((owner, name, ours) in listOf(
            Triple("Landroid/provider/Settings\$Global;", "getFloat", "getFloat"),
            Triple("Landroid/animation/ValueAnimator;", "getDurationScale", "durationScale"),
        )) {
            val before = stock.callers(owner, name)
            assertTrue(before.isNotEmpty(), "Flashscore no longer calls $owner->$name")
            assertEquals(emptyMap<String, Int>(), classes.callers(owner, name), "$owner->$name is still read directly")
            assertEquals(before, classes.callers(FLASHSCORE_ANIMATION_SPEED, ours), "the same methods call $ours")
        }
    }
}
