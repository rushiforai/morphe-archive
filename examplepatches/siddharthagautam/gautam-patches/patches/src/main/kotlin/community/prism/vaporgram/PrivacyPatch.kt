package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

private val application = "L${PACKAGE.replace('.', '/')}/utils/BaseApplication;"

private object AdsReady : Fingerprint(
    name = "onInitializationComplete",
    isStatic = false,
    parameters = listOf("${ADS}initialization/InitializationStatus;"),
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = application),
        fieldAccess(opcode = Opcode.SPUT_BOOLEAN, definingClass = application, type = "Z"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = application)
    )
)

private object PublisherSetting : Fingerprint(
    definingClass = "${ADS}MobileAds;",
    name = "putPublisherFirstPartyIdEnabled",
    isStatic = true,
    parameters = listOf("Z"),
    returnType = "Z"
)

@Suppress("unused")
val disablePublisherId = patch(
    name = "Disable publisher first-party ID",
    description = "Ask Google Mobile Ads to disable its publisher ID after initialization. Other identifiers are unchanged.",
    default = false
) {
    compatibleWith(vaporgram)
    execute {
        requireSupportedVersion()
        PublisherSetting.matchAll(1..1).single()
        val ready = AdsReady.matchAll(1..1).single().method
        val body = checkNotNull(ready.implementation)
        check(body.instructions.map { it.opcode } == listOf(
            Opcode.IGET_OBJECT, Opcode.CONST_4, Opcode.SPUT_BOOLEAN, Opcode.IGET_OBJECT,
            Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID
        ))
        // The API requires initialization. Apply before the app signals readiness.
        // Log only whether the SDK accepted the setting. Never read the identifier.
        ready.addInstructions(0, """
            const/4 t0, 0x0
            invoke-static {t0}, ${ADS}MobileAds;->putPublisherFirstPartyIdEnabled(Z)Z
            move-result t0
            if-eqz t0, :rejected
            const-string t0, "Publisher ID opt-out accepted"
            goto :report
            :rejected
            const-string t0, "Publisher ID opt-out rejected"
            :report
            const-string t1, "PrismPrivacy"
            invoke-static {t1, t0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
        """.trimIndent())
    }
}
