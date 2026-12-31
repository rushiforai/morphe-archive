package me.toidicakhia.patches.locket.unread

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnResumeFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val EXTENSION = "Lme/toidicakhia/extension/locket/unread/LocketUnreadSettings;"

/** Exact 2.6.2 count composable and its home_unread_conversations plural resource ID. */
internal object LocketUnreadBottomPillFingerprint : Fingerprint(
    definingClass = "Ldu7;",
    name = "b",
    parameters = listOf("I", "I", "Lso6;", "La5a;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    filters = listOf(literal(0x7f0f0003)),
)

@Suppress("unused")
val locketUnreadCountSpoofPatch = patch(
    name = "Local unread count spoofer",
    default = false,
    description = "Locally replaces only the bottom-pill count int. It never changes unread, readAt, messages, or server state.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {p0}, $EXTENSION->initialize(Landroid/content/Context;)V")
        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {p0}, $EXTENSION->trackActivity(Landroid/app/Activity;)V")
        hookUnreadCount(LocketUnreadBottomPillFingerprint.matchSingle().method)
    }
}

internal fun hookUnreadCount(method: MutableMethod) = with(method) {
    addInstruction(0, "invoke-static {}, $EXTENSION->markApplied()V")
    addInstruction(1, "invoke-static/range {p0 .. p0}, $EXTENSION->spoofCount(I)I")
    addInstruction(2, "move-result p0")
}
