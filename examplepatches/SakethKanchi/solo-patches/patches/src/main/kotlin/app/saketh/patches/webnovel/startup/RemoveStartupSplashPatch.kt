package app.saketh.patches.webnovel.startup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.saketh.patches.shared.Constants.COMPATIBILITY_WEBNOVEL
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SPLASH = "Lcom/qidian/Int/reader/SplashActivity;"
private const val CLOUD_CONFIG = "Lcom/qidian/QDReader/components/setting/CloudConfig;"

private fun MutableMethod.references(matches: (Any?) -> Boolean) =
    implementation?.instructions.orEmpty().any { matches((it as? ReferenceInstruction)?.reference) }

@Suppress("unused")
val removeStartupSplashPatch = patch(
    name = "Remove startup splash",
    description = "Opens WebNovel without the launch screen: no logo, no server launch promotion, no logo pause, and no wait " +
        "for the Featured Works landing page. The first-run guide and notification links still open.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEBNOVEL)

    execute {
        val splash = mutableClassDefBy(SPLASH)
        val isStatic = { method: MutableMethod -> AccessFlags.STATIC.isSet(method.accessFlags) }

        // Method names are obfuscated. Derive each one from its signature and the calls it makes.
        val promotionRequest = splash.methods.single { method ->
            method.returnType == "Lkotlin/Unit;" && method.parameterTypes.isEmpty() && method.references {
                it is FieldReference && it.definingClass == "Ljava/util/concurrent/TimeUnit;" && it.name == "SECONDS"
            }
        }
        val startWithoutPromotion = splash.methods.single { method ->
            isStatic(method) && method.returnType == "V" && method.parameterTypes.size == 4 &&
                method.parameterTypes[0] == SPLASH && method.parameterTypes.drop(2) == listOf("I", "Ljava/lang/Object;")
        }
        val refreshCloudConfig = splash.methods.single { method ->
            !isStatic(method) && method.returnType == "V" && method.parameterTypes.isEmpty() && method.references {
                it is MethodReference && it.definingClass == CLOUD_CONFIG && it.name == "getInstance"
            }
        }
        val startupWork = splash.methods.single { method ->
            isStatic(method) && method.parameterTypes.firstOrNull() == "I" && method.parameterTypes.getOrNull(1) == SPLASH &&
                method.references { it is MethodReference && it.definingClass == "Ljava/lang/Thread;" && it.name == "sleep" }
        }

        val unit = promotionRequest.implementation!!.instructions.firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { it.type == "Lkotlin/Unit;" }
        }

        // The promotion request waits up to 10 seconds for the server. Take the app's own no-promotion path at once,
        // then refresh cloud config as both request callbacks do.
        promotionRequest.addInstructions(0, """
            const/4 v0, 0x0
            const/4 v1, 0x1
            invoke-static { p0, v0, v1, v0 }, $SPLASH->${startWithoutPromotion.name}(${startWithoutPromotion.parameterTypes.joinToString("")})V
            invoke-direct { p0 }, $SPLASH->${refreshCloudConfig.name}()V
            sget-object v0, Lkotlin/Unit;->${unit.name}:Lkotlin/Unit;
            return-object v0
        """)

        // The no-promotion path sleeps for the logo's display time before startup work. Every other caller passes 0.
        startupWork.addInstructions(0, "const/4 p0, 0x0")

        // Before opening the home screen, the splash re-checks every second, for up to 5 s, whether the
        // Featured Works landing page config has arrived. A zero request time takes the no-landing-page branch
        // at once; the landing page still opens if its config arrived earlier.
        splash.methods.single { it.name == "handleMessage" && it.parameterTypes == listOf("Landroid/os/Message;") }.apply {
            val instructions = implementation!!.instructions
            val requestTime = instructions.withIndex().single { (_, instruction) ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass?.startsWith("Lcom/qidian/Int/reader/landingpage/") == true &&
                    call.returnType == "J" && call.parameterTypes.isEmpty()
            }.index
            val result = instructions[requestTime + 1]
            check(result.opcode == Opcode.MOVE_RESULT_WIDE) { "Expected the landing page request time" }
            addInstructions(requestTime + 2, "const-wide/16 v${(result as OneRegisterInstruction).registerA}, 0x0")
        }

        // The launch window is translucent. Without the logo artwork it shows nothing until the home screen draws.
        resourceXml("res/layout/splash_layout.xml").use { xml ->
            val ids = setOf("@id/iv_logo_bg", "@id/iv_center_icon", "@id/iv_text", "@id/logoGroup")
            val logo = xml.root.elements().filter { it.attribute("android:id") in ids }.toList()
            check(logo.size == ids.size) { "Expected the splash logo views" }
            logo.forEach { it.setAttribute("android:visibility", "gone") }
        }
    }
}
