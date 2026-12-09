/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.captchapopup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.util.addInstruction
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.callThroughLocals
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.pinedrama.shared.objectIn
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.pinedrama.shared.valueIn

/**
 * Every entry point below is named by a class and a method the SDKs wrote. What isn't written
 * here is the callback each one hands the request to, because R8 renames that class every build
 * (`LX/0Riy;` on PineDrama 48.0.4, `LX/0bw3;` on TikTok 48.1.3). Its method names have held, so
 * the type comes off the match and only the method name stays written down, checked against the
 * class before anything is assembled against it.
 *
 * TikTok also routes a LIVE host's puzzle through `LiveHostUser.popCaptchaV2`. PineDrama 48.0.4
 * has no LiveHostUser class, so that hook and the LIVE dismiss lookup are left out.
 */
/**
 * The first four parameters, not the whole list. PineDrama 48.0.4 has a four-parameter
 * popCaptchaV2 that only forwards to a five-parameter one (the extra is a String), and the body,
 * its log line included, lives in the five-parameter one. The forwarder carries no string, so
 * the `strings` filter keeps the two apart and the hook lands on the one that does the work.
 */
private object CaptchaPopupFingerprint : Fingerprint(
    definingClass = "/sec/SecApiImpl;",
    name = "popCaptchaV2",
    returnType = "V",
    // The whole literal, trailing space included: patcher 2.0 compares a fingerprint string to the
    // whole loaded string, where 1.x took any string that contained it.
    strings = listOf("popCaptchaV2 - riskInfo = "),
    custom = { method, _ ->
        val parameters = method.parameterTypes.map(CharSequence::toString)
        parameters.size >= 4 &&
            parameters[0] == "Landroid/app/Activity;" &&
            parameters[1] == "Ljava/lang/String;" &&
            parameters[2].startsWith("L") &&
            parameters[3] == "Landroidx/fragment/app/Fragment;"
    },
)

private object LegacyCaptchaPopupFingerprint : Fingerprint(
    definingClass = "/sec/SecApiImpl;",
    name = "popCaptcha",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "I", "L"),
    strings = listOf("popCaptcha - errorcode = "),
)

private object OecCaptchaPopupFingerprint : Fingerprint(
    definingClass = "Lcom/tts/oecverify/verify/RiskControlService;",
    name = "execute",
    returnType = "Z",
    parameters = listOf("L", "Lcom/tts/oecverify/BdTuringCallback;"),
)

private object BdTuringCaptchaPopupFingerprint : Fingerprint(
    definingClass = "Lcom/tts/oecverify/BdTuring;",
    name = "showVerifyDialog",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "L",
        "Lcom/tts/oecverify/BdTuringCallback;",
    ),
)

/**
 * What each SEC callback is told when its request is dropped, checked before it is called. On
 * PineDrama 48.0.4 the callback is `LX/0Riy;`, and `LIZJ()V` is what the puzzle's own event
 * handler (`LX/0RiV;->onEvent`) sends it when the puzzle page fails to load, so a hidden puzzle
 * reads to the caller like one that couldn't show.
 */
internal const val SEC_DISMISS = "LIZJ"

/**
 * The whole `invoke-... {p3 .. p3}, type->name()V`, having checked that the class in this build
 * declares it. A callback whose dismiss notice moved would otherwise assemble into a call to
 * nothing and fail on a phone.
 *
 * <p>The invoke kind comes from what the callback is rather than being written down beside it.
 * These types can change kind between builds, and invoke-interface against a class is the same
 * class-load failure the name check exists to prevent.
 */
context(patchContext: BytecodePatchContext)
private fun dismissCall(type: String, name: String): String =
    captchaDismissCall(type, name) { patchContext.classDefByOrNull(it) }

@Suppress("unused")
val hideCaptchaPopupsPatch = bytecodePatch(
    name = "Hide CAPTCHA popups",
    description = "Skips the puzzle PineDrama shows while you're just browsing. A puzzle right " +
        "after you like, follow or comment still shows, and so do sign-in, SMS and two-step " +
        "checks. Starts off. Turn it on in HushPine settings > Feed screen, then restart " +
        "PineDrama. TikTok can see this, and it might get your PineDrama account banned.",
    default = false,
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch, captchaRequestRecorderPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableCaptchaPopupSuppression()V",
        )

        // Every invoke below is /range: the parameter registers of a large native method can
        // sit above v15, which format 35c cannot encode.
        CaptchaPopupFingerprint.method.apply {
            requireLocals("Hide CAPTCHA popups", 1)
            val dismiss = dismissCall(parameterTypes[2].toString(), SEC_DISMISS)
            guardAtEntry(
                "popCaptchaV2",
                "invoke-static/range {p1 .. p2}, $CAPTCHA_GATE_CLASS_DESCRIPTOR->shouldHideCaptchaPopup(Landroid/app/Activity;Ljava/lang/String;)Z",
                """
                    if-eqz p3, :morphe_hide_captcha_popup_return
                    $dismiss
                    :morphe_hide_captcha_popup_return
                    return-void
                """,
            )
        }

        LegacyCaptchaPopupFingerprint.method.apply {
            requireLocals("Hide CAPTCHA popups", 1)
            val dismiss = dismissCall(parameterTypes[2].toString(), SEC_DISMISS)
            guardAtEntry(
                "popCaptchaV2",
                "invoke-static/range {p1 .. p2}, $CAPTCHA_GATE_CLASS_DESCRIPTOR->shouldHideLegacyCaptchaPopup(Landroid/app/Activity;I)Z",
                """
                    if-eqz p3, :morphe_hide_legacy_captcha_popup_return
                    $dismiss
                    :morphe_hide_legacy_captcha_popup_return
                    return-void
                """,
            )
        }

        OecCaptchaPopupFingerprint.method.apply {
            requireLocals("Hide CAPTCHA popups", 2)
            val onFail = callThroughLocals(
                "Hide CAPTCHA popups",
                "invoke-interface",
                "Lcom/tts/oecverify/BdTuringCallback;->onFail(ILorg/json/JSONObject;)V",
                objectIn("p2"),
                valueIn("v0"),
                objectIn("v1"),
            )
            guardAtEntry(
                "popCaptchaV2",
                "invoke-static/range {p1 .. p1}, $CAPTCHA_GATE_CLASS_DESCRIPTOR->shouldHideOecCaptchaPopup(Ljava/lang/Object;)Z",
                """
                    const/4 v0, 0x3
                    const/4 v1, 0x0
                    $onFail
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }

        // Network verification can present Turing directly without passing through SecApiImpl.
        BdTuringCaptchaPopupFingerprint.method.apply {
            requireLocals("Hide CAPTCHA popups", 2)
            val onFail = callThroughLocals(
                "Hide CAPTCHA popups",
                "invoke-interface",
                "Lcom/tts/oecverify/BdTuringCallback;->onFail(ILorg/json/JSONObject;)V",
                objectIn("p3"),
                valueIn("v0"),
                objectIn("v1"),
            )
            guardAtEntry(
                "popCaptchaV2",
                "invoke-static/range {p1 .. p2}, $CAPTCHA_GATE_CLASS_DESCRIPTOR->shouldHideTuringDialog(Landroid/app/Activity;Ljava/lang/Object;)Z",
                """
                    if-eqz p3, :morphe_hide_turing_captcha_popup_return
                    const/4 v0, 0x3
                    const/4 v1, 0x0
                    $onFail
                    :morphe_hide_turing_captcha_popup_return
                    return-void
                """,
            )
        }
    }
}

/** The fingerprints, for the fixture test that holds each one to PineDrama 48.0.4. */
internal val hideCaptchaPopupsAnchors: List<Fingerprint> = listOf(
    CaptchaPopupFingerprint,
    LegacyCaptchaPopupFingerprint,
    OecCaptchaPopupFingerprint,
    BdTuringCaptchaPopupFingerprint,
)
