package tools.sites;

import java.util.List;

/** Literal pins of the standard input, from the contract. The tool never learns them from a ledger or from Kotlin. */
final class Pins {
    private Pins() {}

    /** SHA-256 of the input that `check` and `selftest` verify, `com.google.android.gms-252432036.apk` (0.3.18). */
    static final String INPUT_SHA256 = "1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382";

    /** SHA-256 of the 0.3.19 input, which `scan` also lists. Its ledger is checked by the build's CodeLedgerDexTest. */
    static final String SCAN_SHA256 = "9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390";

    /** The six source DEX entries of the standard input, in order. */
    static final List<String> DEX = List.of("classes.dex", "classes2.dex", "classes3.dex", "classes4.dex", "classes5.dex", "classes6.dex");

    /** Physical and derived site kinds, in the contract's order. */
    static final List<String> KINDS = List.of("const-string", "const-string/jumbo", "static-value", "annotation", "call-site", "constructed", "reflection");

    /** Physical kinds alone. */
    static final List<String> PHYSICAL = KINDS.subList(0, 5);

    /** The extra row kind of a split site (ruling resources-5); not a counts kind. */
    static final String SPLIT = "split";

    /** The one split row Phase 1 allows: dex, class, member, locator, before, after. Any other needs a new ruling. */
    static final List<String> SPLIT_ROW =
            List.of(
                    "classes5.dex",
                    "Lorg/microg/gms/gcm/GcmInGmsService;",
                    "updateGroupsWithAccount(Landroid/accounts/Account;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;",
                    "insn/141/from/21",
                    "com.google.android.gms",
                    "app.revanced.android.gms");

    /** Values of `launch`. */
    static final List<String> LAUNCH = List.of("reachable", "unreachable", "unknown");

    /** The one namespace base. */
    static final String BASE = "app.revanced";

    /** Target application ID. */
    static final String PACKAGE = BASE + ".android.gms";

    /** Standalone probes of the counts domain (Ledger v1), verbatim. */
    static final List<String> PROBES =
            List.of(
                    "GmsMultiConKeeper",
                    ".microg.settings",
                    ".microg.profile",
                    ".microg.location.export",
                    ".microg.exposure.export",
                    ".fileprovider",
                    ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                    "org.microg.gms.settings:source-package",
                    "/",
                    "/main",
                    "/override",
                    "/prefix");
}
