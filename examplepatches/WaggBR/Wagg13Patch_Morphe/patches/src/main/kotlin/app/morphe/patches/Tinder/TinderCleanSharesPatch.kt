package app.morphe.patches.tinder.share

import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHARE_LINKS = "Lapp/morphe/extension/tinder/patches/TinderShareLinks;"

private const val CLEAN_LINK = """
    invoke-static {%REG%}, $SHARE_LINKS->clean(Ljava/lang/String;)Ljava/lang/String;
    move-result-object %REG%
"""

/** Limpa links compartilhados e desabilita detecção de screenshot.
 * Descoberta dinâmica para 17.44.0 + 17.46.1. */
@Suppress("unused")
val tinderCleanSharesPatch = bytecodePatch(
    name = "Tinder Clean Shares",
    description = "Strips tracking parameters from shared profile links and disables screenshot " +
        "detection (the prompt that offers to share the profile after a screenshot).",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Helper: check if a type is a subtype of a target base class
        fun isTinderSubtypeOf(typeDesc: String, targetBase: String): Boolean {
            if (typeDesc == targetBase) return true
            var cursor: String? = typeDesc
            var hops = 0
            while (cursor != null && cursor != "Ljava/lang/Object;" && hops++ < 16) {
                if (cursor == targetBase) return true
                val def = classDefByOrNull(cursor) ?: break
                cursor = def.superclass
            }
            val stopped = cursor ?: typeDesc
            if (targetBase == "Landroid/view/View;") {
                return stopped == "Landroid/view/View;" ||
                    stopped == "Landroid/view/ViewGroup;" ||
                    stopped == "Landroid/view/SurfaceView;" ||
                    stopped == "Landroid/view/TextureView;" ||
                    stopped.startsWith("Landroid/widget/") ||
                    stopped.startsWith("Landroid/webkit/WebView")
            }
            if (targetBase == "Landroid/app/Activity;") {
                return stopped.startsWith("Landroid/app/") && stopped.endsWith("Activity;")
            }
            return false
        }

        // 1. BanScreenshotActivityLifecycleCallbacks.onActivityCreated -> return-void
        var banScreenshotClass: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    (ref.name == "registerActivityLifecycleCallbacks" ||
                        ref.name == "unregisterActivityLifecycleCallbacks") &&
                        ref.definingClass == "Landroid/app/Application;"
                } == true
            }
            if (hit) {
                val hasScreenshot = cls.methods.any { m ->
                    m.name == "onActivityCreated" &&
                        m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Activity;", "Landroid/os/Bundle;")
                }
                if (hasScreenshot) {
                    banScreenshotClass = cls.type
                    return@classDefForEach
                }
            }
        }
        banScreenshotClass?.let { clsType ->
            mutableClassDefBy(clsType).methods
                .firstOrNull { it.name == "onActivityCreated" && it.returnType == "V" }
                ?.addInstructions(0, "return-void")
        }

        // 1b. 17.46.1: o BanScreenshot* virou uma única classe que implementa
        // Application.ActivityLifecycleCallbacks (cx3 no APK 17460123), sem chamar
        // registerActivityLifecycleCallbacks na própria classe — o registro é do DI.
        // Âncora estrutural: implementa a interface + onActivityCreated(Activity, Bundle)
        // + referencia o tipo do enum, que manteve o nome legível no R8.
        val banEnum = "Lcom/tinder/library/banscreenshot/analytics/BanScreenshotDetectionActionType;"
        var banScreenshot46Class: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            if (!cls.interfaces.contains("Landroid/app/Application\$ActivityLifecycleCallbacks;")) {
                return@classDefForEach
            }
            val created = cls.methods.firstOrNull { m ->
                m.name == "onActivityCreated" &&
                    m.parameterTypes.map(CharSequence::toString) ==
                        listOf("Landroid/app/Activity;", "Landroid/os/Bundle;")
            } ?: return@classDefForEach
            val refsEnum = cls.methods.any { m ->
                m.parameterTypes.any { it.toString() == banEnum } ||
                    m.returnType.toString() == banEnum ||
                    m.implementation?.instructions?.any { insn ->
                        (insn as? ReferenceInstruction)?.reference?.toString()?.contains(banEnum) == true
                    } == true
            }
            if (refsEnum) {
                banScreenshot46Class = cls.type
                return@classDefForEach
            }
        }
        banScreenshot46Class?.let { clsType ->
            mutableClassDefBy(clsType).methods
                .firstOrNull { it.name == "onActivityCreated" && it.returnType == "V" }
                ?.addInstructions(0, "return-void")
            // Segunda camada: o método estático que monta o alerta (título/descrição de
            // ban_screenshot) a partir do enum — corta mesmo se outro caminho coletar o fluxo.
            mutableClassDefBy(clsType).methods
                .firstOrNull { m ->
                    m.returnType == "Ljava/lang/Object;" &&
                        m.parameterTypes.size == 4 &&
                        m.parameterTypes[2].toString() == banEnum
                }
                ?.addInstructions(
                    0,
                    """
                        sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                        return-object v0
                    """.trimIndent(),
                )
        }

        // 2. RecsScreenshotLifecycleObserver.onCreate -> return-void
        var screenshotObserverClass: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.name == "onCreate" &&
                    m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Lfai;") &&
                    m.implementation?.instructions?.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                        ref.name == "registerActivityLifecycleCallbacks" ||
                            ref.name.contains("Screenshot") ||
                            ref.name.contains("screenCapture")
                    } == true
            }
            if (hit) {
                screenshotObserverClass = cls.type
                return@classDefForEach
            }
        }
        screenshotObserverClass?.let { clsType ->
            mutableClassDefBy(clsType).methods
                .firstOrNull { it.name == "onCreate" && it.returnType == "V" }
                ?.addInstructions(0, "return-void")
        }

        // 3. RecsScreenshotLifecycleObserver$sendScreenshotInAppNotification$2.invokeSuspend -> return Unit
        var screenshotNotifClass: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.name == "invokeSuspend" &&
                    m.returnType == "Ljava/lang/Object;" &&
                    m.implementation?.instructions?.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                        ref.name.contains("sendScreenshotInAppNotification") ||
                            (ref.name.contains("screenshot") && ref.name.contains("notification"))
                    } == true
            }
            if (hit) {
                screenshotNotifClass = cls.type
                return@classDefForEach
            }
        }
        screenshotNotifClass?.let { clsType ->
            mutableClassDefBy(clsType).methods
                .firstOrNull { it.name == "invokeSuspend" && it.returnType == "Ljava/lang/Object;" }
                ?.addInstructions(
                    0,
                    """
                        sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                        return-object v0
                    """.trimIndent(),
                )
        }

        // 4. ShareProfileActivity.onCreate - limpa ShareProfileBundle.b/.c
        var shareProfileActivityClass: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: return@any false
                    ref.definingClass.contains("ShareProfileBundle") &&
                        (ref.name == "b" || ref.name == "c")
                } == true
            }
            if (hit) {
                val isActivity = cls.superclass == "Landroid/app/Activity;" ||
                    isTinderSubtypeOf(cls.type, "Landroid/app/Activity;")
                if (isActivity) {
                    shareProfileActivityClass = cls.type
                    return@classDefForEach
                }
            }
        }

        var shareProfileBundleClass: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            val hasB = cls.instanceFields.any { it.name == "b" && it.type == "Ljava/lang/String;" }
            val hasC = cls.instanceFields.any { it.name == "c" && it.type == "Ljava/lang/String;" }
            if (hasB && hasC) {
                if (cls.type.contains("ShareProfileBundle") || cls.type.contains("share")) {
                    shareProfileBundleClass = cls.type
                    return@classDefForEach
                }
            }
        }

        shareProfileActivityClass?.let { clsType ->
            shareProfileBundleClass?.let { bundleCls ->
                mutableClassDefBy(clsType).methods
                    .firstOrNull { it.name == "onCreate" && it.returnType == "V" }
                    ?.apply {
                        val instructions = implementation!!.instructions.toList()
                        listOf(
                            "$bundleCls->b:Ljava/lang/String;",
                            "$bundleCls->c:Ljava/lang/String;",
                        ).mapNotNull { target ->
                            instructions.indexOfFirst { instruction ->
                                (instruction as? ReferenceInstruction)?.reference?.toString() == target
                            }
                        }.sortedDescending().forEach { index ->
                            val register = (getInstruction(index) as OneRegisterInstruction).registerA
                            addInstructions(index + 1, CLEAN_LINK.replace("%REG%", "v$register"))
                        }
                    }
            }
        }
    }
}