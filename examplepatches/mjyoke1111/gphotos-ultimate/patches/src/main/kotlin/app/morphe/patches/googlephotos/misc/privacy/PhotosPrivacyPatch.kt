package app.morphe.patches.googlephotos.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.googlephotos.misc.gms.HomeActivityOnCreateFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.findMutableMethodOf
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val SHARE_PRIVACY_HOOK_CLASS =
    "Lapp/morphe/extension/shared/patches/privacy/SharePrivacyHook;"

private const val PRIVACY_SHIELD_HELPER_CLASS =
    "Lapp/morphe/extension/shared/patches/privacy/PrivacyShieldHelper;"

private const val CLEAN_SHARE_PROVIDER_CLASS =
    "app.morphe.extension.shared.patches.privacy.CleanShareProvider"

private val privacyResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as Element
            val application = doc.getElementsByTagName("application").item(0) as Element

            val existingPerms = manifest.getElementsByTagName("uses-permission")
            var hasUseBiometric = false
            for (i in 0 until existingPerms.length) {
                val el = existingPerms.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.USE_BIOMETRIC") {
                    hasUseBiometric = true
                    break
                }
            }
            if (!hasUseBiometric) {
                val perm = doc.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                manifest.insertBefore(perm, application)
            }

            val existingProviders = application.getElementsByTagName("provider")
            for (i in 0 until existingProviders.length) {
                val el = existingProviders.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == CLEAN_SHARE_PROVIDER_CLASS) return@use
            }

            val provider = doc.createElement("provider")
            provider.setAttribute("android:name", CLEAN_SHARE_PROVIDER_CLASS)
            provider.setAttribute("android:authorities", manifest.getAttribute("package") + ".morphe.cleanshare")
            provider.setAttribute("android:exported", "false")
            provider.setAttribute("android:grantUriPermissions", "true")
            application.appendChild(provider)
        }
    }
}

@Suppress("unused")
val photosPrivacyPatch = bytecodePatch(
    name = "Share privacy & EXIF scrubber",
    description = "Strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from shared links " +
        "and losslessly scrubs GPS, EXIF, XMP, IPTC, and Motion Photo trailers on outgoing JPEG shares.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        privacyResourcePatch,
    )

    execute {
        setExtensionIsPatchIncluded(SHARE_PRIVACY_HOOK_CLASS)

        HomeActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $PRIVACY_SHIELD_HELPER_CLASS->ensureLifecycleRegistered(Landroid/app/Activity;)V",
        )

        var chooserHooks = 0
        var clipHooks = 0
        var startActivityHooks = 0

        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/morphe/")) return@classDefForEach

            var mutableClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass? = null
            for (method in cd.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions.toList()
                var matchingIndices: MutableList<Int>? = null

                for (i in insns.indices) {
                    val ins = insns[i]
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val def = ref.definingClass
                    val name = ref.name
                    val matches =
                        (def == "Landroid/content/Intent;" && name == "createChooser" &&
                            (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE)) ||
                            (def == "Landroid/content/ClipboardManager;" && name == "setPrimaryClip" &&
                                (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE)) ||
                            ((name == "startActivity" || name == "startActivityForResult") &&
                                ins.opcode != Opcode.INVOKE_STATIC &&
                                ins.opcode != Opcode.INVOKE_STATIC_RANGE &&
                                ref.parameterTypes.firstOrNull() == "Landroid/content/Intent;")
                    if (matches) {
                        if (matchingIndices == null) matchingIndices = ArrayList(2)
                        matchingIndices.add(i)
                    }
                }

                if (matchingIndices == null) continue
                if (mutableClass == null) mutableClass = mutableClassDefBy(cd)
                val mutableMethod = mutableClass.findMutableMethodOf(method)

                for (idx in matchingIndices.asReversed()) {
                    val ins = insns[idx]
                    val ref = (ins as ReferenceInstruction).reference as MethodReference
                    val def = ref.definingClass
                    val name = ref.name

                    when {
                        def == "Landroid/content/Intent;" && name == "createChooser" -> {
                            val targetMethod = when (ref.parameterTypes.size) {
                                2 -> "$SHARE_PRIVACY_HOOK_CLASS->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;"
                                3 -> "$SHARE_PRIVACY_HOOK_CLASS->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;Landroid/content/IntentSender;)Landroid/content/Intent;"
                                else -> null
                            } ?: continue
                            when (ins) {
                                is FiveRegisterInstruction -> {
                                    val regs = listOf(ins.registerC, ins.registerD, ins.registerE)
                                        .take(ins.registerCount)
                                        .joinToString(", ") { "v$it" }
                                    mutableMethod.replaceInstruction(idx, "invoke-static { $regs }, $targetMethod")
                                    chooserHooks++
                                }
                                is RegisterRangeInstruction -> {
                                    val start = ins.startRegister
                                    val end = start + ins.registerCount - 1
                                    mutableMethod.replaceInstruction(
                                        idx,
                                        "invoke-static/range { v$start .. v$end }, $targetMethod",
                                    )
                                    chooserHooks++
                                }
                            }
                        }

                        def == "Landroid/content/ClipboardManager;" && name == "setPrimaryClip" -> {
                            val targetMethod =
                                "$SHARE_PRIVACY_HOOK_CLASS->setPrimaryClip(Landroid/content/ClipboardManager;Landroid/content/ClipData;)V"
                            if (ins is FiveRegisterInstruction && ins.registerCount == 2) {
                                mutableMethod.replaceInstruction(
                                    idx,
                                    "invoke-static { v${ins.registerC}, v${ins.registerD} }, $targetMethod",
                                )
                                clipHooks++
                            } else if (ins is RegisterRangeInstruction && ins.registerCount == 2) {
                                val start = ins.startRegister
                                mutableMethod.replaceInstruction(
                                    idx,
                                    "invoke-static/range { v$start .. v${start + 1} }, $targetMethod",
                                )
                                clipHooks++
                            }
                        }

                        else -> {
                            val intentReg = when {
                                ins is FiveRegisterInstruction && ins.registerCount >= 2 -> ins.registerD
                                ins is RegisterRangeInstruction && ins.registerCount >= 2 -> ins.startRegister + 1
                                else -> -1
                            }
                            if (intentReg >= 0) {
                                mutableMethod.addInstruction(
                                    idx,
                                    "invoke-static/range { v$intentReg .. v$intentReg }, " +
                                        "$SHARE_PRIVACY_HOOK_CLASS->sanitizeIntentInPlace(Landroid/content/Intent;)V",
                                )
                                startActivityHooks++
                            }
                        }
                    }
                }
            }
        }

        if (chooserHooks == 0 || clipHooks == 0 || startActivityHooks == 0) {
            throw PatchException(
                "PhotosPrivacyPatch failed to bind share hooks " +
                    "(chooser=$chooserHooks, clip=$clipHooks, startActivity=$startActivityHooks)",
            )
        }
        Logger.getLogger("PhotosPrivacyPatch").info(
            "Bound share privacy hooks (chooser=$chooserHooks, clip=$clipHooks, startActivity=$startActivityHooks)",
        )
    }
}
