package app.rimixyz.patches.tdm

import app.morphe.patcher.Fingerprint

/*
 * Fingerprints anchored to TDM 2.2.4 (versionCode 61) base.apk,
 * SHA-256 EEAC071A5E29B82A130EE6ABD597CC78824725375102C5EC6DE3425122C57A91.
 *
 * The app is R8-obfuscated: `rf.l` and `dd.j` are version-specific names
 * (rf.l.a source even carries an `r8-map-id-623017cf...` marker), so every
 * fingerprint pins definingClass + name + exact signature to this build.
 * Evidence: static REA/JADX analysis + runtime validation of the
 * unpatched app on 2026-12-07.
 */

/**
 * Local premium arbiter. Body confirmed with REA:
 *
 *   public static boolean m() {
 *       long now = System.currentTimeMillis();
 *       oc1 t = dd.j.f9927i;
 *       if (t != null && !t.a(dd.j.f())) {          // token valid, unexpired
 *           long prem = t.f5203a;                    // `prem` of the signed token
 *           if (prem > now) return true;
 *           if (prem > 0) return SettingsPref.f9248h2 && now < prem + 259200000; // 72h grace
 *       }
 *       if (!SettingsPref.f9248h2) return false;     // PREMIUM_ADS_REMOVED pref
 *       long exp = SettingsPref.f9251i2;             // PREMIUM_EXPIRY_MS pref
 *       return exp <= 0 || now < exp + 259200000;    // 72h grace
 *   }
 *
 * Confirmed readers: MainActivity.onResume (purges banner/native ads when
 * the ads-on check fails), AdFreeRewardActivity.H/onCreate (premium branch).
 */
internal object PremiumGateFingerprint : Fingerprint(
    definingClass = "Lrf/l;",
    name = "m",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Ad-free expiry getter. Body confirmed with REA:
 *
 *   public static long b() {
 *       oc1 t = f9927i;
 *       if (t == null || t.a(f())) return 0L;
 *       return t.f5204b;                             // `adf` of the signed token
 *   }
 *
 * Confirmed readers: rf.l.a()Z (`!m() && b() <= now` = ads on) and
 * AdFreeRewardActivity.F/H/I (ad-free ring, up to 3h ahead).
 */
internal object AdFreeUntilFingerprint : Fingerprint(
    definingClass = "Ldd/j;",
    name = "b",
    returnType = "J",
    parameters = emptyList(),
)
