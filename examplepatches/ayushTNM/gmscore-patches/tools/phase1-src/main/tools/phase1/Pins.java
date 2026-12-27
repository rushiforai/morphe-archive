package tools.phase1;

import java.util.List;
import java.util.Map;

/** The pinned input, signer and bundle metadata that every phase1 mode checks against. */
final class Pins {
    private Pins() {}

    /** A supported microG Services release: its version, the SHA-256 of its APK and the note users see. */
    record Release(String versionName, int versionCode, String sha256, String note) {}

    /** In the order the bundle offers them. */
    static final List<Release> RELEASES = List.of(
            new Release("0.3.19.252432", 252432038, "9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390", null),
            new Release("0.3.18.252432", 252432036, "1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382",
                    "Misses the security fixes of 0.3.19. Use 0.3.19 unless it does not work for you."));

    /** SHA-256 of the DER encoded certificate of its only signer. */
    static final String SIGNER_SHA256 = "9bd06727e62796c0130eb6dab39b73157451582cbd138e86c468acc395d14165";

    static final String PACKAGE_NAME = "com.google.android.gms";
    static final String APP_NAME = "microG Services";

    static final String PATCH_NAME = "microG companion";
    static final String PATCH_DESCRIPTION =
            "Makes microG Services work next to Google Play services as the companion of Morphe YouTube and YouTube Music, "
                    + "with push notifications and support for recent Android versions. Turn this off only to use microG without Morphe: "
                    + "the result then replaces the official microG, which you have to uninstall first.";

    static final String ACCOUNTS_NAME = "Accounts in YouTube and YouTube Music";
    static final String ACCOUNTS_DESCRIPTION =
            "Lets Morphe YouTube and YouTube Music sign in with the accounts in microG. "
                    + "Patch all three apps with the same signing key. Does nothing without microG companion.";

    static final String HUAWEI_NAME = "Huawei sign-in";
    static final String HUAWEI_DESCRIPTION =
            "For Huawei phones on which Google refuses the sign-in. Uses the sign-in settings of microG's own "
                    + "Huawei version, which leave the device registration and the device name out of sign-in requests.";

    static final String THEME_NAME = "Sign-in page theme";
    static final String THEME_DESCRIPTION =
            "Gives the sign-in screen the look of the rest of microG, with dark mode, and lets the bars around Google's page "
                    + "match it.";

    static final String OPTION_KEY = "googleDarkPage";
    static final String OPTION_TITLE = "Ask Google for its dark page";
    static final String OPTION_DESCRIPTION =
            "Only for phones on which dark mode doesn't work well on the sign-in page. Google then sends its own dark page, "
                    + "instead of the phone darkening the light one.";

    /** The number of unnamed dependencies of the companion: companion, isolateCode, validateResources, validateInput. */
    static final int DEPENDENCY_DEPTH = 4;

    /** The package every class of the bundle belongs to. */
    static final String BUNDLE_PACKAGE = "io/github/ayushtnm/microg/";

    static final String PATCHER_VERSION = "2.9.0";

    /** The main attributes of the bundle manifest, with lowercase keys, except Timestamp. */
    static final Map<String, String> BUNDLE_MANIFEST = Map.of(
            "manifest-version", "1.0",
            "name", "microG Patches",
            "description", "Use the official microG Services with Morphe YouTube and YouTube Music. Unofficial, not made by microG or Morphe.",
            "version", "1.0.0-beta.2",
            "source", "https://github.com/ayushTNM/gmscore-patches",
            "author", "ayushTNM",
            "contact", "https://github.com/ayushTNM/gmscore-patches/issues",
            "website", "https://github.com/ayushTNM/gmscore-patches",
            "license", "GPLv3",
            "patcher-version", PATCHER_VERSION);

    static final String TIMESTAMP = "timestamp";

    /** Entries of the bundle that are not classes. */
    static final List<String> BUNDLE_RESOURCES =
            List.of(
                    "META-INF/",
                    "META-INF/MANIFEST.MF",
                    "META-INF/io.github.ayushtnm.microg_patches.kotlin_module",
                    "META-INF/morphe/",
                    "META-INF/morphe/patch-classes",
                    "classes.dex");
}
