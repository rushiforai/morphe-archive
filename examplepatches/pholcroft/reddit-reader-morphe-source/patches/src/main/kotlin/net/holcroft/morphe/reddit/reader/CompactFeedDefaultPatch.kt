package net.holcroft.morphe.reddit.reader

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val LISTING_VIEW_MODE = "Lcom/reddit/listing/common/ListingViewMode;"

// The global preference getter is listing/repository/a.g() on 2026.40.0 and a.f() on 2026.49.0.
// The CARD string is used only as the fallback when the setting is absent.
private object DefaultViewModeFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/listing/repository/",
    returnType = LISTING_VIEW_MODE,
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = LISTING_VIEW_MODE,
            name = "CARD",
            type = LISTING_VIEW_MODE,
        ),
        methodCall(
            definingClass = LISTING_VIEW_MODE,
            name = "toString",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
            location = MatchAfterImmediately(),
        ),
        string("listingViewMode.globalDefault", location = MatchAfterWithin(4)),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "Ljava/lang/String;",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal val compactFeedDefaultPatch = patch {
    execute {
        val fallback = DefaultViewModeFingerprint.instructionMatches.first()
        val register = fallback.getInstruction<OneRegisterInstruction>().registerA

        // Reddit's Compact choice stores the CLASSIC mode. Keep its own Preference read,
        // including feed-specific overrides and explicit choices in the view picker.
        DefaultViewModeFingerprint.method.replaceInstruction(
            fallback.index,
            "sget-object v$register, $LISTING_VIEW_MODE->CLASSIC:$LISTING_VIEW_MODE",
        )
    }
}
