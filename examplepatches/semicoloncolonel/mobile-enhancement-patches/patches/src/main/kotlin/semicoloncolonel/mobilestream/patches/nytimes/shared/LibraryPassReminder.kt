package semicoloncolonel.mobilestream.patches.nytimes.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// ─────────────────────────────────────────────────────────────────────────────
// Library pass reminder (opt-in, off by default), shared by the NYT apps.
//
// A patron reads the NYT through a library pass that attaches to their NYT
// account and lasts a set time (72 hours for the California program). It must
// be redeemed again at the library's link. This shows a dialog whose button
// opens the patron's saved redeem link in a browser, so they run the proper
// redeem flow in one tap. It never submits or stores a code, and it does
// nothing when the link option is blank. It does not change the paywall.
//
// Every NYT app uses the same subscription library (subauth). Its user-state
// holder (subauth.core.nytuser) exposes the account's SubscriptionLevel. The
// patch records the holder when it is built, and the extension reads the level
// from it each time an activity starts. The apps call that getter rarely on
// their own, so the level is read on demand. The extension prompts only when
// the level is REGISTERED: signed in, with no active subscription. ANONYMOUS
// (not signed in) and every subscribed level stay silent.
//
// Each app gives the patch a way to see activities start: a base activity's
// onStart, or its Application.onCreate, where the extension registers activity
// lifecycle callbacks. The news app also passes its gateway card as a fallback.
// ─────────────────────────────────────────────────────────────────────────────

private const val REMINDER =
    "Lsemicoloncolonel/mobilestream/extension/nytimes/misc/LibraryPassReminder;"

private const val SUBSCRIPTION_LEVEL =
    "Lcom/nytimes/android/subauth/core/api/client/SubscriptionLevel;"

// A sample link, offered in the option's list. The default is blank, so no
// particular library is baked into the build.
private const val SAMPLE_URL = "https://nytimes.com/subscription/redeem?gift_code=98e471d27ef41b3b"

// The extension getter the patch rewrites with the chosen URL.
internal object RenewUrlFingerprint : Fingerprint(
    definingClass = REMINDER,
    name = "renewUrl",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

// The extension stub the patch rewrites to call the obfuscated level getter.
internal object ReadLevelFingerprint : Fingerprint(
    definingClass = REMINDER,
    name = "readLevel",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

// The user-state getter that returns the account's SubscriptionLevel. The class
// and method are R8-renamed in some apps, so match by package, no parameters,
// and the SubscriptionLevel return type, which keeps its name.
internal object SubscriptionLevelGetterFingerprint : Fingerprint(
    parameters = listOf(),
    returnType = SUBSCRIPTION_LEVEL,
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/nytimes/android/subauth/core/nytuser/") &&
            method.implementation != null
    },
)

/**
 * Builds the "Library pass reminder" patch for one NYT app. Give [activityOnStart]
 * (a base activity's onStart, p0 is the activity) or [applicationOnCreate]
 * (an Application.onCreate, p0 is the application), or both. [gatewayShown] is an
 * optional fallback whose p0 is a fragment.
 */
internal fun libraryPassReminderPatch(
    compatibility: Compatibility,
    activityOnStart: Fingerprint? = null,
    applicationOnCreate: Fingerprint? = null,
    gatewayShown: Fingerprint? = null,
): BytecodePatch = bytecodePatch(
    name = "Library pass reminder",
    description = "Experimental. When you are signed in but your access has lapsed, shows a dialog whose button " +
        "opens your library's redeem link so you can renew your pass. Set the link in the Library auth URL option. " +
        "It does not change the paywall.",
    default = false,
) {
    category("Interface")
    compatibleWith(compatibility)

    extendWith("extensions/extension.mpe")

    val libraryUrl by stringOption(
        key = "libraryUrl",
        default = "",
        values = mapOf(
            "Off (blank)" to "",
            "State of California example" to SAMPLE_URL,
        ),
        title = "Library auth URL",
        description = "Your library's NYT redeem link, opened when you tap Renew. Blank by default, which " +
            "keeps the reminder off; type your library's link to turn it on. The State of California's Library link is " +
            "offered as an example of the format.",
        required = false,
    )

    execute {
        val url = libraryUrl.orEmpty().trim()
        if (url.contains('"') || url.contains('\\') || url.contains('\n')) {
            throw PatchException("Library auth URL cannot contain quotes, backslashes, or line breaks")
        }
        if (url.isNotEmpty() && !url.startsWith("https://") && !url.startsWith("http://")) {
            throw PatchException("Library auth URL must start with https:// or http://")
        }

        // Tell the extension the configured URL. Required: a miss means the
        // extension is not merged.
        RenewUrlFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$url"
                return-object v0
            """,
        )

        // Record the level wherever the app's own getter returns it. This is
        // the backup source when the holder cannot be read.
        val levelGetter = SubscriptionLevelGetterFingerprint.methodOrNull
        levelGetter?.apply {
            val instructions = implementation!!.instructions.toList()
            instructions.indices.reversed()
                .filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
                .forEach { index ->
                    val register = (instructions[index] as OneRegisterInstruction).registerA
                    addInstruction(
                        index,
                        "invoke-static { v$register }, $REMINDER->recordLevel(Ljava/lang/Object;)V",
                    )
                }
        }

        // Record the user-state holder when it is built, and point the
        // extension's readLevel at the getter, so each check can read the level.
        if (levelGetter != null) {
            val holderType = levelGetter.definingClass
            mutableClassDefBy(holderType).methods
                .filter { it.name == "<init>" && it.implementation != null }
                .forEach { constructor ->
                    val instructions = constructor.implementation!!.instructions.toList()
                    instructions.indices.reversed()
                        .filter { instructions[it].opcode == Opcode.RETURN_VOID }
                        .forEach { index ->
                            constructor.addInstruction(
                                index,
                                "invoke-static/range { p0 .. p0 }, $REMINDER->recordHolder(Ljava/lang/Object;)V",
                            )
                        }
                }

            ReadLevelFingerprint.method.addInstructions(
                0,
                """
                    check-cast p0, $holderType
                    invoke-virtual { p0 }, $holderType->${levelGetter.name}()$SUBSCRIPTION_LEVEL
                    move-result-object p0
                    return-object p0
                """,
            )
        }

        val onStart = activityOnStart?.methodOrNull?.apply {
            addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $REMINDER->maybeRemind(Landroid/app/Activity;)V",
            )
        }

        val onCreate = applicationOnCreate?.methodOrNull?.apply {
            addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $REMINDER->install(Landroid/app/Application;)V",
            )
        }

        val gateway = gatewayShown?.methodOrNull?.apply {
            addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $REMINDER->onGatewayShown(Ljava/lang/Object;)V",
            )
        }

        if (onStart == null && onCreate == null && gateway == null) {
            throw PatchException("No trigger found for the library pass reminder")
        }
    }
}
