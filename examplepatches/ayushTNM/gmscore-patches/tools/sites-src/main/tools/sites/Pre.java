package tools.sites;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethod;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Input preconditions of the route records, the login-off maps, W and the GCM lookup stop (CONTRACT *Route
 * preconditions*, *Login-off amendment → Ledger, exact diff and precedence*, *Caught dispositions, Payment W and GCM
 * lookup stop*), checked on the decoded input before any ledger comparison. All counts come first, in contract order;
 * the first mismatch is {@code dex/site-count} expected/actual. Only when every count passes are the whole-method
 * fingerprints compared, in contract order; the first drift is {@code dex/site-value} 1/0. Counts are member-wide
 * occurrences of exact decoded units (opcode, registers, literal, resolved reference), never positions, labels,
 * offsets or reachability, except the Page window, which is scoped to the unique qualifying parse region.
 */
final class Pre {
    private Pre() {}

    static final String COUNT = "dex/site-count";
    static final String VALUE = "dex/site-value";

    static final String INTENT = "Landroid/content/Intent;";
    static final String HISTORY = "Lcom/google/android/location/settings/LocationHistorySettingsActivity;";
    static final String CLIENT = "Lorg/microg/gms/accountsettings/ui/WebViewHelper$openWebView$2;";
    static final String HLP = "Lorg/microg/gms/accountsettings/ui/WebViewHelper;";
    static final String MAIN = "Lorg/microg/gms/accountsettings/ui/MainActivity;";
    static final String SHARING = "Lorg/microg/gms/ui/LocationSettingsActivity;";
    static final String AUTH_MANAGER = "Lorg/microg/gms/auth/AuthManager;";
    static final String AUTHENTICATOR = "Lorg/microg/gms/auth/loginservice/AccountAuthenticator;";
    static final String LOGIN = "Lorg/microg/gms/auth/login/LoginActivity;";
    static final String PAYMENT = "Lorg/microg/gms/wallet/activity/PaymentContext$initialize$3;";
    static final String GCM_S = "Lorg/microg/gms/auth/gcm/GcmReceiverService;";
    static final String GCM_K = "Lorg/microg/gms/auth/gcm/GcmReceiverService$receiver$identifierResponse$1;";

    static final String ON_CREATE = "onCreate(Landroid/os/Bundle;)V";
    static final String CLIENT_MEMBER = "shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z";
    static final String GCM_ARGS = "(Lorg/microg/gms/auth/gcm/GcmReceiverService;Landroid/accounts/AccountManager;Landroid/accounts/Account;Lorg/microg/gms/gcm/NotificationData;)";

    /** One concrete input member of a precondition: its short name, logical DEX, class and member. */
    record Target(String name, String dex, String cls, String member) {
        String where() {
            return name + " " + dex + " " + cls + "->" + member;
        }
    }

    static final Target AUTH = new Target("AuthManager", "classes5.dex", AUTH_MANAGER, "isPermitted()Z");
    static final Target T_HISTORY = new Target("History", "classes3.dex", HISTORY, ON_CREATE);
    static final Target T_CLIENT = new Target("client", "classes5.dex", CLIENT, CLIENT_MEMBER);
    static final Target T_SHARING = new Target("Sharing", "classes5.dex", SHARING, ON_CREATE);
    static final Target P1 = new Target("P1", "classes5.dex", AUTHENTICATOR,
            "addAccount(Landroid/accounts/AccountAuthenticatorResponse;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;");
    static final Target P2 = new Target("P2", "classes5.dex", AUTHENTICATOR,
            "createReAuthIntentResult(Landroid/accounts/AccountAuthenticatorResponse;Landroid/accounts/Account;Landroid/os/Bundle;)Landroid/os/Bundle;");
    static final Target A1 = new Target("A1", "classes5.dex", LOGIN, "<init>()V");
    static final Target A2 = new Target("A2", "classes5.dex", LOGIN, ON_CREATE);
    static final Target A3 = new Target("A3", "classes5.dex", LOGIN, "onActivityResult(IILandroid/content/Intent;)V");
    static final Target A4 = new Target("A4", "classes5.dex", LOGIN, "onBackButtonClicked()V");
    static final Target A5 = new Target("A5", "classes5.dex", LOGIN, "onBackPressed()V");
    static final Target A6 = new Target("A6", "classes5.dex", LOGIN, "onKeyDown(ILandroid/view/KeyEvent;)Z");
    static final Target A7 = new Target("A7", "classes5.dex", LOGIN, "onNextButtonClicked()V");
    static final Target A8 = new Target("A8", "classes5.dex", LOGIN, "onNewIntent(Landroid/content/Intent;)V");
    static final Target W = new Target("W", "classes5.dex", PAYMENT, "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;");
    static final Target G_A = new Target("A", "classes5.dex", GCM_S, "access$requestNotificationInfo" + GCM_ARGS + "Lorg/microg/gms/gcm/FetchByIdentifierResponse;");
    static final Target G_R = new Target("R", "classes5.dex", GCM_S,
            "requestNotificationInfo(Landroid/accounts/AccountManager;Landroid/accounts/Account;Lorg/microg/gms/gcm/NotificationData;)Lorg/microg/gms/gcm/FetchByIdentifierResponse;");
    static final Target G_C = new Target("C", "classes5.dex", GCM_S,
            "getGunsApiServiceClient(Landroid/accounts/Account;Landroid/accounts/AccountManager;)Lorg/microg/gms/gcm/GunsGmscoreApiServiceClient;");
    static final Target G_K1 = new Target("K1", "classes5.dex", GCM_K, "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;");
    static final Target G_S1 = new Target("S1", "classes5.dex", GCM_S, "receiver(Landroid/content/Intent;)V");
    static final Target G_G = new Target("G", "classes5.dex", GCM_S, "lookupIdentifierOrStop" + GCM_ARGS + "Ljava/lang/Object;");

    /** A unit: an exact contiguous run of rendered input instructions counted member-wide. */
    record Unit(Target target, String label, List<String> insns) {}

    static Unit unit(Target target, String label, String... insns) {
        return new Unit(target, label, List.of(insns));
    }

    private static String startActivity(String owner) {
        return owner + "->startActivity(Landroid/content/Intent;)V";
    }

    static final String PARSE = "invoke-static {v14,v9}, Landroid/content/Intent;->parseUri(Ljava/lang/String;I)Landroid/content/Intent;";
    static final String THIS0 = CLIENT + "->this$0:" + HLP;
    static final String ACCESSOR = HLP + "->access$getActivity$p(" + HLP + ")" + MAIN;

    static final Unit U_HISTORY = unit(T_HISTORY, "History unit (original 26)", "invoke-virtual {v3,v1}, " + startActivity(HISTORY));
    static final Unit U_PAGE = unit(T_CLIENT, "Page unit (original 41-44, scoped)",
            "iget-object v1,v12, " + THIS0,
            "invoke-static {v1}, " + ACCESSOR,
            "move-result-object v1",
            "invoke-virtual {v1,v0}, " + startActivity(MAIN));
    static final Unit U_VIEW = unit(T_CLIENT, "View unit (original 189-193)",
            "invoke-virtual {v1,v4}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;",
            "iget-object v0,v12, " + THIS0,
            "invoke-static {v0}, " + ACCESSOR,
            "move-result-object v0",
            "invoke-virtual {v0,v1}, " + startActivity(MAIN));
    static final Unit U_FILTERS = unit(T_CLIENT, "Filters unit (original 166-169)",
            "new-instance v1, " + INTENT,
            "invoke-direct {v1,v10,v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V",
            "const-string v0, \"android.intent.category.BROWSABLE\"",
            "invoke-virtual {v1,v0}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;");
    static final Unit U_SHARING = unit(T_SHARING, "Sharing unit (original 36)", "invoke-virtual {v4,v5}, " + startActivity(SHARING));

    static final List<Unit> LOGIN_UNITS = List.of(
            unit(P1, "P1 unit (original const-class at 8)", "const-class v0, " + LOGIN),
            unit(P2, "P2 unit (original const-class at 4)", "const-class v3, " + LOGIN),
            unit(A1, "A1:3 fidoHandler store", "iput-object v0,v1, " + LOGIN + "->fidoHandler:Lorg/microg/gms/auth/login/FidoHandler;"),
            unit(A2, "A2:2 accountType store", "iput-object v6,v5, " + LOGIN + "->accountType:Ljava/lang/String;"),
            unit(A3, "A3:4 WebView.reload", "invoke-virtual {v1}, Landroid/webkit/WebView;->reload()V"),
            unit(A4, "A4:6 loginCanceled", "invoke-virtual {v2}, " + LOGIN + "->loginCanceled()V"),
            unit(A5, "A5:1 loginCanceled", "invoke-virtual {v0}, " + LOGIN + "->loginCanceled()V"),
            unit(A6, "A6:11 WebView.goBack", "invoke-virtual {v2}, Landroid/webkit/WebView;->goBack()V"),
            unit(A7, "A7:6 direct init", "invoke-direct {v2}, " + LOGIN + "->init()V"));

    static final Unit U_W = unit(W, "W unit (original 38)", "invoke-static {v2,v0,v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I");

    static final List<Unit> GCM_UNITS = List.of(
            unit(G_A, "A2 return", "return-object v0"),
            unit(G_R, "R10 version literal", "const v2, #252432000"),
            unit(G_C, "C1 notify flag", "const/4 v1, #1"),
            unit(G_K1, "K1:33 attempt bound", "const/4 v4, #3"),
            unit(G_S1, "S1:52 read state", "const/4 v9, #5"));

    /** Whole-input fingerprints frozen at L: SHA-256 of {@link Canon#listing}, in contract order. */
    record Fingerprint(Target target, String sha256) {}

    static final List<Fingerprint> FINGERPRINTS = List.of(
            new Fingerprint(T_HISTORY, "db168a70768d9ee205bf8501a61442065a6a1cba37112c33e1e2f0f3bf126338"),
            new Fingerprint(T_CLIENT, "070e3800833b2596eac99e991feb45a5a5401c3fc969ee9bd4f2992a48f695c7"),
            new Fingerprint(T_SHARING, "08337ead6593ceb05eb7aed4081da0341843ac7be198dc40e46ce31328a68cc1"),
            new Fingerprint(P1, "07b04135159dba80ef1d340a4f60800f3c254eb74889a47c5b37b9245e7343ad"),
            new Fingerprint(P2, "6502029439485e7694fcc923b79d2e19037978c847e874bf864859fde685fece"),
            new Fingerprint(A1, "aa70a2c104e248e3ffdbe03b03f75570cccfc8d11e4136d34fa293654aeb8c49"),
            new Fingerprint(A2, "ae98315982b45abeae70479efcd863c7b2620aa94915e4f3943caa055396624e"),
            new Fingerprint(A3, "7b09274989891dced3b6ae2be3e28bb4cc91530819843f406208b3468411fd84"),
            new Fingerprint(A4, "1b475e23cc1b2a94ad637afba92aba495fafdbc4a5964e4435367e28444ea533"),
            new Fingerprint(A5, "ad7752dc255cc82435458551c575ff8e5104151094f8e32542eecb0ab5dc651b"),
            new Fingerprint(A6, "3f9096e567eaffd2d336cbf3f4f5cbde7663870dacb688dabd51832c155367f0"),
            new Fingerprint(A7, "47dc7c77d9760c746b3257808515532d9c733db85426a6b59314cd9cb465100c"),
            new Fingerprint(W, "a7af03034c2632c278dfc83c16147fc039d0ecf59db6fc9815bd1004943b8d33"),
            new Fingerprint(G_A, "fc8548aef2fbfcdc44a9cae73eaf80cc5c6835f1a18221589d10430352b19239"),
            new Fingerprint(G_R, "b56ed548dfd40e8ec9f8287ef17ca9cea5ccc19e26cfad817725b0c414418933"),
            new Fingerprint(G_C, "23f2e01100d86fb028dc5dc00ff9e63e848450d1790579ed017fd8ad96f8d9dd"),
            new Fingerprint(G_K1, "978f37f4792b927c13ce9c2440560a3deaa7e004121811c4195af43332ab62ca"),
            new Fingerprint(G_S1, "12abe667a47c0352eea8832349ded7f86b59ce123750c9ae6ec60318caecf832"));

    /** The fixed literal of the AuthManager tree-base load. */
    static final String TREE_BASE = "com.google.android.googleapps.permission.GOOGLE_AUTH.";

    /** What passed, for the summary line. */
    record Result(int counts, int fingerprints) {}

    /** All counts in contract order, then all fingerprints. Throws on the first mismatch. */
    static Result run(Input input) {
        return run(new Canon.Dexes(input));
    }

    static Result run(Canon.Dexes dexes) {
        Counter c = new Counter(dexes);

        // AuthManager multiplicity first: class, member, then the tree-base load (member/kind/value).
        c.cls(AUTH);
        c.member(AUTH);
        c.expect(1, countLiteral(c.body(AUTH), TREE_BASE), "AuthManager tree-base const-string " + AUTH.where());

        // Route class/member multiplicities: History, shared client once, Sharing.
        for (Target t : List.of(T_HISTORY, T_CLIENT, T_SHARING)) {
            c.cls(t);
            c.member(t);
        }
        c.unit(U_HISTORY);
        Canon.Body client = c.body(T_CLIENT);
        List<int[]> regions = parseRegions(client);
        c.expect(1, regions.size(), "Page parse region " + T_CLIENT.where());
        int[] region = regions.get(0);
        c.expect(1, windows(client, U_PAGE.insns(), region[0], region[1]), U_PAGE.label() + " " + T_CLIENT.where());
        c.unit(U_VIEW);
        c.unit(U_FILTERS);
        c.unit(U_SHARING);

        // Decision 17 login-off: classes in producer then Activity order, members P1, P2, A1-A7, A8 absent, units.
        for (Target t : List.of(P1, A1)) c.cls(t);
        for (Target t : List.of(P1, P2, A1, A2, A3, A4, A5, A6, A7)) c.member(t);
        c.absent(A8);
        for (Unit u : LOGIN_UNITS) c.unit(u);

        // W after the A7 unit.
        c.cls(W);
        c.member(W);
        c.unit(U_W);

        // GCM after the W unit: S, K, then A, R, C, K1, S1, G absent, then the units.
        c.cls(G_A);
        c.cls(G_K1);
        for (Target t : List.of(G_A, G_R, G_C, G_K1, G_S1)) c.member(t);
        c.absent(G_G);
        for (Unit u : GCM_UNITS) c.unit(u);

        // Fingerprints, only after every count.
        for (Fingerprint f : FINGERPRINTS) {
            DexBackedMethod method = Canon.concrete(dexes.cls(f.target().dex(), f.target().cls()), f.target().member()).get(0);
            String listing = Canon.listing(f.target().dex(), method);
            String actual = Input.sha256(listing.getBytes(StandardCharsets.UTF_8));
            if (!actual.equals(f.sha256())) throw new Ledger.Invalid(VALUE, "expected 1 actual 0 fingerprint " + f.target().where() + " is " + actual);
        }
        return new Result(c.counts, FINGERPRINTS.size());
    }

    /** Count checks in order; each passing check adds one. */
    static final class Counter {
        final Canon.Dexes dexes;
        int counts;

        Counter(Canon.Dexes dexes) {
            this.dexes = dexes;
        }

        void expect(int expected, int actual, String what) {
            if (expected != actual) throw new Ledger.Invalid(COUNT, "expected " + expected + " actual " + actual + " " + what);
            counts++;
        }

        /** Unique across the six DEX and defined in the designated logical DEX. */
        void cls(Target t) {
            List<String> in = dexes.definitions(t.cls());
            int actual = in.contains(t.dex()) ? in.size() : 0;
            expect(1, actual, "class " + t.cls() + " in " + t.dex() + " (defined in " + in + ")");
        }

        void member(Target t) {
            expect(1, Canon.concrete(dexes.cls(t.dex(), t.cls()), t.member()).size(), "concrete member " + t.where());
        }

        void absent(Target t) {
            expect(0, Canon.declared(dexes.cls(t.dex(), t.cls()), t.member()), "local member " + t.where());
        }

        Canon.Body body(Target t) {
            return new Canon.Body(Canon.concrete(dexes.cls(t.dex(), t.cls()), t.member()).get(0).getImplementation());
        }

        void unit(Unit u) {
            Canon.Body body = body(u.target());
            expect(1, windows(body, u.insns(), 0, body.insns.size()), u.label() + " " + u.target().where());
        }
    }

    /** Starts i in [from, to) such that the whole window lies in [from, to) and matches exactly. */
    static int windows(Canon.Body body, List<String> unit, int from, int to) {
        int n = 0;
        for (int i = from; i + unit.size() <= to; i++) {
            boolean match = true;
            for (int k = 0; k < unit.size() && match; k++) match = body.render(i + k).equals(unit.get(k));
            if (match) n++;
        }
        return n;
    }

    static int countLiteral(Canon.Body body, String value) {
        int n = 0;
        for (Instruction insn : body.insns) {
            if ((insn.getOpcode() == Opcode.CONST_STRING || insn.getOpcode() == Opcode.CONST_STRING_JUMBO)
                    && ((ReferenceInstruction) insn).getReference() instanceof StringReference s && s.getString().equals(value)) n++;
        }
        return n;
    }

    /**
     * Logical protected regions of the current try coverage: half-open decoded spans, adjacent spans with identical
     * ordered resolved catch lists coalesced, separated spans never merged. Returned are the regions whose sole handler
     * is typed {@code Ljava/lang/Exception;} and that contain a complete parse instruction.
     */
    static List<int[]> parseRegions(Canon.Body body) {
        List<int[]> spans = new ArrayList<>();
        List<List<String>> catches = new ArrayList<>();
        for (TryBlock<? extends ExceptionHandler> t : body.code.getTryBlocks()) {
            int start = body.at(t.getStartCodeAddress());
            int end = body.at(t.getStartCodeAddress() + t.getCodeUnitCount());
            List<String> list = new ArrayList<>();
            for (ExceptionHandler h : t.getExceptionHandlers()) {
                list.add((h.getExceptionType() == null ? "<any>" : h.getExceptionType()) + "->@" + body.at(h.getHandlerCodeAddress()));
            }
            if (!spans.isEmpty() && spans.get(spans.size() - 1)[1] == start && catches.get(catches.size() - 1).equals(list)) {
                spans.get(spans.size() - 1)[1] = end;
            } else {
                spans.add(new int[] {start, end});
                catches.add(list);
            }
        }
        List<int[]> out = new ArrayList<>();
        for (int k = 0; k < spans.size(); k++) {
            List<String> list = catches.get(k);
            if (list.size() != 1 || !list.get(0).startsWith("Ljava/lang/Exception;->@")) continue;
            int[] span = spans.get(k);
            boolean parse = false;
            for (int i = span[0]; i < span[1] && !parse; i++) parse = body.render(i).equals(PARSE);
            if (parse) out.add(span);
        }
        return out;
    }

    // ---- count supplements and erasures (Ledger v1 counts; Filters Accounting; Login-off ledger; W; GCM) ----

    /** An erased half-open slice of decoded input instructions of a mapped body. */
    record Slice(Target target, int from, int to) {}

    /** Every input instruction the frozen maps erase or replace (History/Sharing cuts, client nops, login-off, W). */
    static final List<Slice> ERASED = List.of(
            new Slice(T_HISTORY, 1, 27),
            new Slice(T_CLIENT, 44, 45),
            new Slice(T_CLIENT, 189, 194),
            new Slice(T_SHARING, 11, 37),
            new Slice(P1, 6, 18),
            new Slice(P2, 2, 19),
            new Slice(A1, 1, 7),
            new Slice(A2, 1, 125),
            new Slice(A3, 1, 5),
            new Slice(A4, 0, 6),
            new Slice(A5, 0, 1),
            new Slice(A6, 0, 14),
            new Slice(A7, 0, 12),
            new Slice(W, 30, 37),
            new Slice(W, 38, 39));

    /** The sole expected erased identity use: A2 original insn/1 `com.google` (nominal rename, no emitted substitution). */
    static final String A2_LOCATOR = "insn/1";
    static final String A2_REASON = "erased by activity-inert; no emitted substitution";

    /** The ten new client literal uses of the fourth route record, in output order, all const-string/jumbo. */
    static final List<String> FILTER_LITERALS = List.of("https", "http", "*.app.goo.gl", "/", "https", "recaptcha.net", "recaptcha.google.com", "/qr", "fido", "FIDO");

    /** New literal uses of the login-off producer returns (two producers) and W. */
    static final List<String> ADDED_LITERALS = List.of("errorCode", "errorMessage", "Canceled", "errorCode", "errorMessage", "Canceled", "Failed to acquire OAuth token");

    /** GCM G copies R0, C0-29 and R3-66: [target, from, to). */
    static final List<Slice> G_COPIES = List.of(new Slice(G_R, 0, 1), new Slice(G_C, 0, 30), new Slice(G_R, 3, 67));

    /**
     * After-side count supplements derived from the input and the frozen maps: +1 per added use of a domain value in
     * logical classes5 (Filters literals as const-string/jumbo, G copies in their input kind), -1 for the erased A2
     * use. Fails on any other erased or added use of a domain value (an unexpected intersection stops L).
     */
    static java.util.Map<String, Integer> supplement(Input input, java.util.Set<String> domain) {
        Canon.Dexes dexes = new Canon.Dexes(input);
        java.util.Map<String, Integer> out = new java.util.TreeMap<>();
        for (Slice s : ERASED) {
            Canon.Body body = new Canon.Body(Canon.concrete(dexes.cls(s.target().dex(), s.target().cls()), s.target().member()).get(0).getImplementation());
            for (int i = s.from(); i < s.to(); i++) {
                String value = literal(body.insns.get(i));
                if (value == null || !domain.contains(value)) continue;
                if (s.target() == A2 && i == 1 && value.equals("com.google") && body.insns.get(i).getOpcode() == Opcode.CONST_STRING) {
                    out.merge(String.join("\u0000", "classes5.dex", "const-string", Pins.BASE), -1, Integer::sum);
                    continue;
                }
                throw new Ledger.Invalid("counts", "unexpected domain intersection: erased use of " + value + " at " + s.target().where() + " insn/" + i);
            }
        }
        for (String value : FILTER_LITERALS) {
            if (domain.contains(value)) out.merge(String.join("\u0000", "classes5.dex", "const-string/jumbo", value), 1, Integer::sum);
        }
        for (String value : ADDED_LITERALS) {
            if (domain.contains(value)) throw new Ledger.Invalid("counts", "unexpected domain intersection: added use of " + value);
        }
        for (Slice s : G_COPIES) {
            Canon.Body body = new Canon.Body(Canon.concrete(dexes.cls(s.target().dex(), s.target().cls()), s.target().member()).get(0).getImplementation());
            for (int i = s.from(); i < s.to(); i++) {
                String value = literal(body.insns.get(i));
                if (value != null && domain.contains(value)) out.merge(String.join("\u0000", "classes5.dex", body.insns.get(i).getOpcode().name, value), 1, Integer::sum);
            }
        }
        return out;
    }

    static String literal(Instruction insn) {
        if ((insn.getOpcode() == Opcode.CONST_STRING || insn.getOpcode() == Opcode.CONST_STRING_JUMBO) && ((ReferenceInstruction) insn).getReference() instanceof StringReference s) return s.getString();
        return null;
    }
}
