package app.template.extension.webvideocaster;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Replaces the job the PairIP VM startup program did at launch: it
 * installs the 16 Method handles the app's lifecycle shells dispatch
 * through (each shell packs its arguments into an Object[], reads one
 * static Method field from a holder class, and invokes it).
 *
 * The handle targets are the app's own extracted method bodies. They
 * ship inside the startup program asset (Oz9gdoFZqm3JanLF) as a
 * plaintext embedded DEX — the $c20200603xx classes — and are merged
 * into the patched app by 'Disable PairIP license check'. fill()
 * resolves each body reflectively and assigns it into its holder
 * field, reproducing the fill's end state without ever running the
 * VM program.
 *
 * Data: Web Video Caster 6.1.0. The shell -> holder field -> body
 * mapping was proven link-by-link from the stock dexes and the
 * carved embedded DEX (round 12 of the recon): every holder field
 * is read by exactly one shell, every body is the single static
 * method of its $c class carrying the original method's name and
 * prototype, and no body references the VM, the holders, or another
 * $c class. Version-specific: do not reuse for other versions.
 *
 * fill() never throws: any failure leaves the field unset, matching
 * the un-filled state rather than crashing startup.
 */
public final class VaultInit {
    private static boolean done;

    private VaultInit() {}

    public static synchronized void fill() {
        if (done) return;
        done = true;
        try { fillHandles(); } catch (Throwable ignored) {}
    }

    private static void setMethod(String holder, String field, String target, String name, String... params) {
        try {
            Class<?> t = Class.forName(target);
            Class<?>[] ps = new Class<?>[params.length];
            for (int i = 0; i < params.length; i++) ps[i] = Class.forName(params[i]);
            Method m = t.getDeclaredMethod(name, ps);
            m.setAccessible(true);
            Field f = Class.forName(holder).getDeclaredField(field);
            f.setAccessible(true);
            f.set(null, m);
        } catch (Throwable ignored) {}
    }

    private static void fillHandles() {
        final String tiktok = "com.tiktok.appevents.contents.Cd.xdSXonCGe";
        final String bytedance = "com.bytedance.sdk.component.nf.qam.zyD.lrnJAsNHbydfXj";
        final String connectsdk = "com.connectsdk.service.umPH.dafDeAXZlB";
        final String inmobi = "com.inmobi.media.YCsr.eDMAeKOi";
        final String bundle = "android.os.Bundle";

        setMethod(tiktok, "BoDXVxJIsNSnhpn",
            "com.instantbits.cast.webvideo.WebVideoCasterApplication$c2020060317", "onCreate",
            "com.instantbits.cast.webvideo.WebVideoCasterApplication");
        setMethod(bytedance, "LpmSiYwsixub",
            "com.instantbits.cast.webvideo.SplashActivity$c2020060317", "onCreate",
            "com.instantbits.cast.webvideo.SplashActivity", bundle);
        setMethod(connectsdk, "ghCkbzZKaMr",
            "com.instantbits.cast.webvideo.WebBrowser$c2020060317", "onCreate",
            "com.instantbits.cast.webvideo.WebBrowser", bundle);
        setMethod(connectsdk, "ECdTDJED",
            "com.instantbits.cast.webvideo.WebBrowser$c2020060318", "onDestroy",
            "com.instantbits.cast.webvideo.WebBrowser");
        setMethod(tiktok, "GBsmljWpYDon",
            "com.instantbits.cast.webvideo.WebBrowser$c2020060319", "onPause",
            "com.instantbits.cast.webvideo.WebBrowser");
        setMethod(inmobi, "bKvEJntRFYxghhU",
            "com.instantbits.cast.webvideo.WebBrowser$c2020060320", "onResume",
            "com.instantbits.cast.webvideo.WebBrowser");
        setMethod(bytedance, "VHpWX",
            "com.instantbits.cast.webvideo.WebBrowser$c2020060321", "onStop",
            "com.instantbits.cast.webvideo.WebBrowser");
        setMethod(inmobi, "xgLzWBqPzwQp",
            "com.instantbits.cast.webvideo.premium.PremiumOAuthActivity$c2020060317", "onCreate",
            "com.instantbits.cast.webvideo.premium.PremiumOAuthActivity", bundle);

        setMethod(inmobi, "QNCVTQlDU",
            "androidx.activity.ComponentActivity$c2020060317", "onCreate",
            "androidx.activity.ComponentActivity", bundle);
        setMethod(inmobi, "UvessGWb",
            "androidx.media3.session.BluetoothValidationActivity$c2020060317", "onCreate",
            "androidx.media3.session.BluetoothValidationActivity", bundle);
        setMethod(connectsdk, "dUSdk",
            "com.google.android.gms.auth.api.signin.RevocationBoundService$c2020060317", "onBind",
            "com.google.android.gms.auth.api.signin.RevocationBoundService", "android.content.Intent");
        setMethod(connectsdk, "gcNfWtx",
            "net.openid.appauth.RedirectUriReceiverActivity$c2020060317", "onCreate",
            "net.openid.appauth.RedirectUriReceiverActivity", bundle);
        setMethod(tiktok, "vsSeaHC",
            "com.amazon.device.ads.DTBInterstitialActivity$c2020060317", "onCreate",
            "com.amazon.device.ads.DTBInterstitialActivity", bundle);
        setMethod(bytedance, "ebr",
            "com.amazon.device.ads.DTBInterstitialActivity$c2020060318", "onDestroy",
            "com.amazon.device.ads.DTBInterstitialActivity");
        setMethod(connectsdk, "OxXPkFSrhP",
            "com.amazon.aps.ads.activity.ApsInterstitialActivity$c2020060317", "onCreate",
            "com.amazon.aps.ads.activity.ApsInterstitialActivity", bundle);
        setMethod(bytedance, "QeXtN",
            "com.amazon.aps.ads.activity.ApsInterstitialActivity$c2020060318", "onDestroy",
            "com.amazon.aps.ads.activity.ApsInterstitialActivity");
    }
}
