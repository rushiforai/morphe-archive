package fr.josselinonduty.snapchat.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.AccessFlags
import fr.josselinonduty.shared.prepend
import fr.josselinonduty.shared.removeUsesPermissions
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

private const val HOOKS = "Lfr/josselinonduty/snapchat/Hooks;"
private const val SINGLE = "Lio/reactivex/rxjava3/core/Single;"
private const val SINGLE_JUST = "Lio/reactivex/rxjava3/internal/operators/single/SingleJust;"

// Anchor (14.33.1.0: Lmcp;->f(Lwb0;Lmzg;)Z): the single per-surface ad gate
// ("Ads:Gate:isAdEnabled") consulted before ad items are inserted into Stories / Spotlight / Chat.
// Runtime switch: Hooks.adsBlocked() returns true when "Remove ads" is on in the menu.
object AdEnabledGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L", "L"),
    strings = listOf("Ads:Gate:isAdEnabled"),
)

// Base of every Blizzard upload-window runner. Its own empty-set path returns Single.just(window):
// a clean success, so blocking it at runtime causes no retry storm.
object BlizzardUploadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = SINGLE,
    parameters = listOf("L"),
    custom = { _, classDef -> AccessFlags.ABSTRACT.isSet(classDef.accessFlags) },
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Set;", name = "isEmpty"),
        methodCall(
            definingClass = "Lio/reactivex/rxjava3/internal/operators/observable/ObservableFlatMapSingle;",
            name = "<init>",
        ),
    ),
)

// Anchor (14.33.1.0: Ldeh;->buildAdRequest): ConversationAdsManagerDelegate, the JNI delegate the
// native Friends/Chat feed calls to build the request for its sponsored row. Reporting NOTFOUND
// makes the native side drop the request, so no ad row is inserted.
object ChatFeedAdRequestFingerprint : Fingerprint(
    name = "buildAdRequest",
    returnType = "V",
    parameters = listOf(
        "Lcom/snapchat/client/messaging/BuildAdRequestCallback;",
        "Lcom/snapchat/client/messaging/BuildAdRequestMetadata;",
    ),
    custom = { _, classDef -> !AccessFlags.ABSTRACT.isSet(classDef.accessFlags) },
)

val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Safe: Blocks Stories/Spotlight/Chat feed ad insertion and removes the advertising ID " +
        "permissions (runtime switch: SnapTweaks → Home → Remove ads). Also hosts the Blizzard " +
        "upload short-circuit, which is driven by its own 'Block analytics uploads' switch.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        // 1. Ad gate: return false while enabled.
        AdEnabledGateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->adsBlocked()Z
                move-result v0
                if-eqz v0, :snaptweaks_ads_on
                const/4 v0, 0x0
                return v0
                :snaptweaks_ads_on
                nop
            """,
        )

        // 2. Native chat-feed sponsored row request: report NOTFOUND.
        ChatFeedAdRequestFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS->chatAdsBlocked()Z
                move-result v0
                if-eqz v0, :snaptweaks_ads_on
                sget-object v0, Lcom/snapchat/client/messaging/CallbackStatus;->NOTFOUND:Lcom/snapchat/client/messaging/CallbackStatus;
                invoke-virtual {p1, v0}, Lcom/snapchat/client/messaging/BuildAdRequestCallback;->onError(Lcom/snapchat/client/messaging/CallbackStatus;)V
                return-void
                :snaptweaks_ads_on
                nop
            """,
        )

        // 3. Blizzard upload windows: return Single.just(window) as the app's own empty-set path does.
        BlizzardUploadFingerprint.method.prepend(
            """
                invoke-static {}, $HOOKS->analyticsBlocked()Z
                move-result v0
                if-eqz v0, :snaptweaks_ads_on
                new-instance v0, $SINGLE_JUST
                invoke-direct {v0, p1}, $SINGLE_JUST-><init>(Ljava/lang/Object;)V
                return-object v0
                :snaptweaks_ads_on
                nop
            """,
        )

        // 4. Advertising ID permissions + feature flag for the menu.
        val adPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
        )
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("uses-permission")
                .filter { it.attribute("android:name") in adPermissions }
                .forEach { it.remove() }
        }
        addManifestMeta(META_PREFIX + "ads")
    }
}
