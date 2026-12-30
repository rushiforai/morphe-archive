package app.crimera.patches.newx.misc.fullscreenvideo

import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.declaredParameterRegister
import app.crimera.patches.common.parameterDescriptors
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val IMMERSIVE_CHROME_SCOPE = "Lcom/x/ui/immersive/chrome/"
private const val COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"
private const val FULLSCREEN_HELPER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/FullscreenSystemBarsHelper;"
private const val SHOULD_HIDE_DESCRIPTOR = "$FULLSCREEN_HELPER_DESCRIPTOR->shouldHideSystemBars(Z)Z"
private const val RESOLVE_BEHAVIOR_DESCRIPTOR =
    "$FULLSCREEN_HELPER_DESCRIPTOR->resolveSystemBarsBehavior(I)I"

private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

/**
 * Matches NewX's `ImmersiveChromeLayer` composable (`com.x.ui.immersive.chrome.b->c`).
 *
 * Parameter 0 is the `hideSystemBarsWhenHidden` boolean that gates composing the
 * `HideSystemBars` DisposableEffect (`WindowInsetsControllerCompat.hide/show`) whenever the
 * immersive video/media controls fade out.
 */
private object ImmersiveChromeLayerFingerprint : Fingerprint(
    definingClass = IMMERSIVE_CHROME_SCOPE,
    returnType = "V",
    filters = listOf(string("ImmersiveChromeLayerAlpha")),
    custom = { method, _ ->
        val params = method.parameterDescriptors()
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            params.firstOrNull() == "Z" &&
            COMPOSER_DESCRIPTOR in params
    },
)

@Suppress("unused")
val hideNewXFullscreenSystemBarsPatch =
    patch(
        name = "NewX: Hide system bars in fullscreen video",
        description = "Hides the status and navigation bars with transient swipe reveal in fullscreen video and media.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXToggle(
            id = "newx.post_actions_media.hide_fullscreen_system_bars",
            category = Categories.POST_ACTIONS_MEDIA,
            strings = settingStrings("piko_newx_hide_fullscreen_system_bars"),
            order = 238,
            defaultValue = false,
        )

        execute {
            val chromeLayerMatch =
                requireExactlyOne(
                    "NewX ImmersiveChromeLayer composable",
                    ImmersiveChromeLayerFingerprint.scopedMatchAll(),
                )
            val chromeLayerMethod = chromeLayerMatch.method

            // Resolve the HideSystemBars composable directly from ImmersiveChromeLayer's call graph
            // rather than pinning its R8-merged defining class.
            val hideSystemBarsCall =
                requireExactlyOne(
                    "NewX HideSystemBars composable call inside $chromeLayerMethod",
                    chromeLayerMethod.instructions
                        .mapNotNull { insn ->
                            if (insn.opcode !in STATIC_INVOKES) return@mapNotNull null
                            val ref = insn.getReference<MethodReference>() ?: return@mapNotNull null
                            if (ref.returnType == "V" &&
                                ref.parameterTypes.map(CharSequence::toString) ==
                                    listOf("I", COMPOSER_DESCRIPTOR, "I")
                            ) {
                                ref
                            } else {
                                null
                            }
                        }.distinctBy(MethodReference::toString),
                )

            val hideParamReg = declaredParameterRegister(chromeLayerMethod, 0)
            chromeLayerMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                invokeStatic(methodReference(SHOULD_HIDE_DESCRIPTOR), hideParamReg)
                moveResult(hideParamReg, "Z")
            }

            val hideSystemBarsOwner = mutableClassDefBy(hideSystemBarsCall.definingClass)
            val hideSystemBarsMethod =
                requireExactlyOne(
                    "NewX HideSystemBars composable definition $hideSystemBarsCall",
                    hideSystemBarsOwner.methods.filter { method ->
                        method.name == hideSystemBarsCall.name &&
                            method.returnType == hideSystemBarsCall.returnType &&
                            method.parameterDescriptors() ==
                                hideSystemBarsCall.parameterTypes.map(CharSequence::toString)
                    },
                )
            val behaviorParamReg = declaredParameterRegister(hideSystemBarsMethod, 0)
            hideSystemBarsMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                invokeStatic(methodReference(RESOLVE_BEHAVIOR_DESCRIPTOR), behaviorParamReg)
                moveResult(behaviorParamReg, "I")
            }
        }
    }
