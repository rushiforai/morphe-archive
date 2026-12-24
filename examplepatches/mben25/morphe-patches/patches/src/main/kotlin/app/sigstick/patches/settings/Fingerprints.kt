package app.sigstick.patches.settings

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Settings' "About" card body — one branch of the R8-merged Compose lambda `am/z0.invoke` in
 * 5.28.1. It builds a list of `ListItem(title, icon, onClick)`: [Debug], Terms of Service,
 * Privacy Policy, Send Logs to Developer, Version, each followed by `ListBuilder.add`. The
 * icon getters are inlined, but their vector names ("Outlined.AccountBalance" for Terms,
 * "Outlined.Adb" for Send Logs) stay as strings and are the anchors; R.string ids move.
 * Privacy Policy's icon is an out-of-line getter, so its item is "the add after Terms".
 */
internal object AboutItemsFingerprint : Fingerprint(
    strings = listOf("Debug", "Outlined.AccountBalance", "Outlined.Adb"),
)

/**
 * Settings' "Connect" card body (merged lambda `am/c1.invoke` in 5.28.1):
 * SectionListItem Follow Us ("Outlined.Favorite") → SectionDivider → SectionListItem
 * Community ("Outlined.Diversity1") → SectionDivider → EmailUsBtn.
 */
internal object ConnectItemsFingerprint : Fingerprint(
    strings = listOf("Outlined.Favorite", "Outlined.Diversity1"),
)

/**
 * `sendDevLog(Context)V` (R8: `am/z.u`) — writes the file list, the WhatsApp sticker directory
 * tree and the in-memory Timber buffer to `cache/logs/sigstick.log`, then opens an
 * ACTION_SEND email to the support address from Remote Config.
 */
internal object SendDevLogFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("sigstick.log", "SigStick Log"),
)

/**
 * `LogTree.log` — the Timber tree that fills that buffer with "ERROR:" / "INFO:" … prefixed
 * lines. Its parameters drift with R8 (`kl/a.d(I, String)V` in 5.28.1, `kl/c.f(I, String,
 * String, Throwable)V` in 5.33.1), so only the strings anchor it.
 */
internal object LogTreeLogFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("ERROR:", "INFO:"),
)
