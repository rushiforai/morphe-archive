// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.ads.disableads

import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.shared.disableProvider
import app.edbfi.patches.shared.provider
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Document
import org.w3c.dom.Element

// Not the app's ADS_ENABLED setting: on the free app it also unlocks the "pro" features (galleries, Imgur albums, theme
// scripts, moderator tools, notifications). Each ad path is turned off where it starts instead.
@Suppress("unused")
val disableAdsPatch =
    patch(
        name = "Disable ads",
        description = "Removes ads and the ad consent form, and keeps the ad SDKs from starting.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)

        execute {
            val adHelperLifecycle = AD_HELPER_LIFECYCLES.map { (helper, lifecycle) -> AdHelperLifecycleFingerprint(helper, lifecycle).matchSingle().method }
            val initAdsSdk = InitAdsSdkFingerprint.matchSingle().method
            val albumAdapter = AlbumAdapterFingerprint.matchSingle().method
            val feedAdRow = FeedAdRowFingerprint.matchSingle().method
            val feedAdCheck = feedAdCheckResult(feedAdRow)
            val bannerCheck = BannerCheckFingerprint.matchSingle().method
            if (localRegisters(bannerCheck) < 1) throw PatchException("The banner check has no register for its result")
            document("AndroidManifest.xml").use { manifest ->
                document("res/xml/$SECURITY_PRIVACY.xml").use { privacy ->
                    // The SDKs' manifest providers start them at process start, before the app runs any code of its own.
                    val providers = SDK_INIT_PROVIDERS.map { manifest.provider(it) }
                    val revokeConsent = privacy.preference(REVOKE_CONSENT)
                    if (revokeConsent.tagName != "Preference") throw PatchException("$REVOKE_CONSENT is a ${revokeConsent.tagName}, not a Preference")

                    // The feed and album ad helpers stay idle: no consent form, no ad loader, and so no SDK. The activity keeps
                    // them, so skipping their teardown leaves nothing behind.
                    adHelperLifecycle.forEach { it.returnEarly() }
                    // Revoking consent would start the SDK too, and then do nothing: the setting goes, and with it the
                    // result in Settings Search, which reads the same screen.
                    initAdsSdk.returnEarly()
                    revokeConsent.parentNode.removeChild(revokeConsent)
                    // Albums keep their own adapter, without ad slots.
                    albumAdapter.addInstructions(0, "return-object p2")
                    // No feed ad row, which would otherwise show "loading" forever.
                    val (index, register) = feedAdCheck
                    feedAdRow.replaceInstruction(index, if (register <= 15) "const/4 v$register, 0x0" else "const/16 v$register, 0x0")
                    // No banner: the pane layout then hides the banner's frame, as it does on a layout without room for it.
                    bannerCheck.returnEarly(false)
                    providers.forEach { it.disableProvider() }
                }
            }
        }
    }

private const val SECURITY_PRIVACY = "security_privacy_preferences"
private const val REVOKE_CONSENT = "REVOKE_ADS_GDPR_CONSENT"
private val SDK_INIT_PROVIDERS = listOf("com.applovin.sdk.AppLovinInitProvider", "com.google.android.gms.ads.MobileAdsInitProvider")

/** The one preference of [key] on a settings screen, which rif's stock screens key with `android:key`. */
private fun Document.preference(key: String): Element {
    val all = getElementsByTagName("*").let { list -> (0 until list.length).map { list.item(it) as Element } }
    val found = all.filter { it.getAttribute("android:key") == key }
    return found.singleOrNull() ?: throw PatchException("Expected one preference $key in $SECURITY_PRIVACY, found ${found.size}")
}

/**
 * The feed ad check's result in [method]: `invoke-virtual {this}, check()Z`, `move-result vR`, then `if-eqz vR` past the
 * new ad row. Returns the move-result's index and register.
 */
private fun feedAdCheckResult(method: MutableMethod): Pair<Int, Int> {
    val code = method.instructions.toList()
    val row = code.indices.singleOrNull { code[it].opcode == Opcode.NEW_INSTANCE && code[it].getReference<TypeReference>()?.type == NATIVE_AD_THING }
        ?: throw PatchException("Expected one new $NATIVE_AD_THING in ${method.name}")
    val thisRegister = localRegisters(method)
    val checks = (0 until row - 2).filter { i ->
        val call = code[i]
        val reference = call.getReference<MethodReference>()
        val read = code[i + 1]
        val branch = code[i + 2]
        call.opcode == Opcode.INVOKE_VIRTUAL && reference?.returnType == "Z" && reference.parameterTypes.isEmpty() &&
            (call as FiveRegisterInstruction).registerC == thisRegister &&
            read.opcode == Opcode.MOVE_RESULT && branch.opcode == Opcode.IF_EQZ &&
            (branch as OneRegisterInstruction).registerA == (read as OneRegisterInstruction).registerA &&
            ((branch as BuilderOffsetInstruction).target.location.index > row)
    }
    val check = checks.singleOrNull() ?: throw PatchException("Expected one check that gates the feed ad row, found ${checks.size}")
    return check + 1 to (code[check + 1] as OneRegisterInstruction).registerA
}

/** The registers a method's parameters take, `this` included. */
private fun parameterRegisters(method: MutableMethod): Int = (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
    method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

private fun localRegisters(method: MutableMethod): Int = (method.implementation?.registerCount ?: 0) - parameterRegisters(method)
