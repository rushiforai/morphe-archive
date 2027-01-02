package app.template.patches.widgeet

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private val WIDGEET = Compatibility(
    name = "Widgeet",
    packageName = "art.widgeet.android",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x6C5CE7,
    targets = listOf(AppTarget(version = "1.1.4.3")),
)

/**
 * RevenueCat CustomerInfo factory.
 * Ldsi;->u(JSONObject, Date, ..., Set)Lxk3;
 * Confirmed smali 1.1.4.3: reads "subscriber" / "entitlements" / "subscriptions".
 * The app only treats identifier "unlock_all" as premium (Lzre / Lrre / Lgo3).
 * Inject that entitlement before parse so isActive is computed from a real
 * expires_date (2099), with purchase dates set, so the VIP DataStore write
 * does not NPE and the paywall is not opened on a broken object.
 */
private object WidgeetBuildCustomerInfoFingerprint : Fingerprint(
    definingClass = "Ldsi;",
    name = "u",
    isStatic = true,
    returnType = "Lxk3;",
    parameters = listOf(
        "Lorg/json/JSONObject;",
        "Ljava/util/Date;",
        "Lwne;",
        "Lil3;",
        "Z",
        "Ljava/util/Set;",
    ),
    strings = listOf(
        "subscriber",
        "non_subscriptions",
        "entitlements",
        "first_seen",
        "original_app_user_id",
    ),
)

val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium and remove ads",
    description = "Unlocks Widgeet premium by granting the RevenueCat unlock_all entitlement on every CustomerInfo response. Does not stub AdMob init.",
) {
    compatibleWith(WIDGEET)

    execute {
        // Static method: p0 is the CustomerInfo JSON body.
        WidgeetBuildCustomerInfoFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscriber"
                invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v1
                if-eqz v1, :widgeet_grant_done

                const-string v0, "subscriptions"
                invoke-virtual {v1, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v2
                if-nez v2, :widgeet_has_subs
                new-instance v2, Lorg/json/JSONObject;
                invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V
                const-string v0, "subscriptions"
                invoke-virtual {v1, v0, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                :widgeet_has_subs

                new-instance v3, Lorg/json/JSONObject;
                invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V
                const-string v0, "expires_date"
                const-string v4, "2099-01-01T00:00:00Z"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "purchase_date"
                const-string v4, "2020-01-01T00:00:00Z"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "original_purchase_date"
                const-string v4, "2020-01-01T00:00:00Z"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "store"
                const-string v4, "play_store"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "period_type"
                const-string v4, "normal"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "ownership_type"
                const-string v4, "PURCHASED"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "is_sandbox"
                const/4 v4, 0x0
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                const-string v0, "widgeet_unlock"
                invoke-virtual {v2, v0, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                const-string v0, "entitlements"
                invoke-virtual {v1, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v2
                if-nez v2, :widgeet_has_ent
                new-instance v2, Lorg/json/JSONObject;
                invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V
                const-string v0, "entitlements"
                invoke-virtual {v1, v0, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                :widgeet_has_ent

                new-instance v3, Lorg/json/JSONObject;
                invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V
                const-string v0, "product_identifier"
                const-string v4, "widgeet_unlock"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "purchase_date"
                const-string v4, "2020-01-01T00:00:00Z"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "expires_date"
                const-string v4, "2099-01-01T00:00:00Z"
                invoke-virtual {v3, v0, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v0, "unlock_all"
                invoke-virtual {v2, v0, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                :widgeet_grant_done
                nop
            """,
        )
    }
}
