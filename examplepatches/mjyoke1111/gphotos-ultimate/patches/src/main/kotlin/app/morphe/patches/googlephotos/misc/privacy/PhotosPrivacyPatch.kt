package app.morphe.patches.googlephotos.misc.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.googlephotos.misc.gms.HomeActivityOnCreateFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val SHARE_PRIVACY_HOOK = "Lapp/morphe/extension/shared/patches/privacy/SharePrivacyHook;"
private const val PRIVACY_SHIELD_HELPER = "Lapp/morphe/extension/shared/patches/privacy/PrivacyShieldHelper;"
private const val CLEAN_SHARE_PROVIDER = "app.morphe.extension.shared.patches.privacy.CleanShareProvider"

private val privacyResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.getElementsByTagName("manifest").item(0) as Element
            val app = doc.getElementsByTagName("application").item(0) as Element
            val perms = manifest.getElementsByTagName("uses-permission")
            if ((0 until perms.length).none { (perms.item(it) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC" }) {
                manifest.insertBefore(doc.createElement("uses-permission").apply { setAttribute("android:name", "android.permission.USE_BIOMETRIC") }, app)
            }
            val providers = app.getElementsByTagName("provider")
            if ((0 until providers.length).none { (providers.item(it) as? Element)?.getAttribute("android:name") == CLEAN_SHARE_PROVIDER }) {
                app.adoptChild("provider") {
                    setAttribute("android:name", CLEAN_SHARE_PROVIDER)
                    setAttribute("android:authorities", "${manifest.getAttribute("package")}.morphe.cleanshare")
                    setAttribute("android:exported", "false")
                    setAttribute("android:grantUriPermissions", "true")
                }
            }
        }
    }
}

@Suppress("unused")
val photosPrivacyPatch = bytecodePatch(
    name = "Share privacy & EXIF scrubber",
    description = "Strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from shared links and losslessly scrubs GPS, EXIF, XMP, IPTC, and Motion Photo trailers on outgoing JPEG shares.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch, settingsPatch, privacyResourcePatch)

    execute {
        setExtensionIsPatchIncluded(SHARE_PRIVACY_HOOK)
        HomeActivityOnCreateFingerprint.method.addInstruction(0, "invoke-static { p0 }, $PRIVACY_SHIELD_HELPER->ensureLifecycleRegistered(Landroid/app/Activity;)V")

        var chooserHooks = 0
        var clipHooks = 0
        var startActivityHooks = 0

        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/morphe/")) return@classDefForEach
            var mc: MutableClass? = null
            for (method in cd.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val hits = insns.indices.filter { i ->
                    val ins = insns[i]
                    val ref = ins.getReference<MethodReference>() ?: return@filter false
                    val op = ins.opcode
                    (ref.definingClass == "Landroid/content/Intent;" && ref.name == "createChooser" && (op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE)) ||
                        (ref.definingClass == "Landroid/content/ClipboardManager;" && ref.name == "setPrimaryClip" && (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE)) ||
                        ((ref.name == "startActivity" || ref.name == "startActivityForResult") && op != Opcode.INVOKE_STATIC && op != Opcode.INVOKE_STATIC_RANGE && ref.parameterTypes.firstOrNull() == "Landroid/content/Intent;")
                }
                if (hits.isEmpty()) continue
                if (mc == null) mc = mutableClassDefBy(cd)
                val mm = mc.findMutableMethodOf(method)

                for (idx in hits.asReversed()) {
                    val ins = insns[idx]
                    val ref = (ins as ReferenceInstruction).reference as MethodReference
                    when {
                        ref.definingClass == "Landroid/content/Intent;" -> {
                            val sig = when (ref.parameterTypes.size) {
                                2 -> "$SHARE_PRIVACY_HOOK->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;"
                                3 -> "$SHARE_PRIVACY_HOOK->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;Landroid/content/IntentSender;)Landroid/content/Intent;"
                                else -> null
                            } ?: continue
                            when (ins) {
                                is FiveRegisterInstruction -> {
                                    val regs = listOf(ins.registerC, ins.registerD, ins.registerE).take(ins.registerCount).joinToString(", ") { "v$it" }
                                    mm.replaceInstruction(idx, "invoke-static { $regs }, $sig")
                                    chooserHooks++
                                }
                                is RegisterRangeInstruction -> {
                                    mm.replaceInstruction(idx, "invoke-static/range { v${ins.startRegister} .. v${ins.startRegister + ins.registerCount - 1} }, $sig")
                                    chooserHooks++
                                }
                            }
                        }
                        ref.definingClass == "Landroid/content/ClipboardManager;" -> {
                            val sig = "$SHARE_PRIVACY_HOOK->setPrimaryClip(Landroid/content/ClipboardManager;Landroid/content/ClipData;)V"
                            if (ins is FiveRegisterInstruction && ins.registerCount == 2) {
                                mm.replaceInstruction(idx, "invoke-static { v${ins.registerC}, v${ins.registerD} }, $sig")
                                clipHooks++
                            } else if (ins is RegisterRangeInstruction && ins.registerCount == 2) {
                                mm.replaceInstruction(idx, "invoke-static/range { v${ins.startRegister} .. v${ins.startRegister + 1} }, $sig")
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
                                mm.addInstruction(idx, "invoke-static/range { v$intentReg .. v$intentReg }, $SHARE_PRIVACY_HOOK->sanitizeIntentInPlace(Landroid/content/Intent;)V")
                                startActivityHooks++
                            }
                        }
                    }
                }
            }
        }

        if (chooserHooks == 0 || clipHooks == 0 || startActivityHooks == 0) {
            throw PatchException("PhotosPrivacyPatch failed to bind share hooks (chooser=$chooserHooks, clip=$clipHooks, startActivity=$startActivityHooks)")
        }
        Logger.getLogger("PhotosPrivacyPatch").info("Bound share privacy hooks (chooser=$chooserHooks, clip=$clipHooks, startActivity=$startActivityHooks)")
    }
}
