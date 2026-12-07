package app.dutchpharaoh.patches.gearslip.music

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private const val GEARSLIP = "Lapp/seb3thehacker/gearslip"

/**
 * Builds the car drawer tiles for one installed package.
 *
 * Gearslip 0.4.0-alpha: `CarAlertsKt.access$tilesFor(TemplateApp, MediaApp, MessagingApp, String)`.
 * R8 merges this function into an unrelated `*Kt` class and the name is synthetic,
 * so it is matched on its signature and the car app kinds it compares against.
 */
internal object CarDrawerTilesFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "$GEARSLIP/host/TemplateApp;",
        "$GEARSLIP/media/MediaApp;",
        "$GEARSLIP/notify/MessagingApp;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        string("messaging"),
        string("app"),
        string("media"),
    ),
)
