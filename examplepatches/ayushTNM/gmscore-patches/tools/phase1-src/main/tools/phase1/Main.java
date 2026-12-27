package tools.phase1;

import app.morphe.patcher.patch.Patch;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * {@code tools/phase1 preflight APK}, {@code tools/phase1 patch MPP APK OUT [base|full|huawei|login|plain|alone]} and {@code tools/phase1 signed SIGNED}.
 *
 * <p>Exit status 0 on success; 1 for an expected rejection, whose MG1 line (for {@code signed}, its
 * {@code signed: <reason>} line) is the last line on stderr; 2 for a usage error; 3 for any other failure,
 * which is never an expected rejection.
 */
public final class Main {
    static final int REJECTED = 1;
    static final int USAGE = 2;
    static final int FAILED = 3;
    static final String USAGE_LINE =
            "usage: tools/phase1 preflight APK | patch MPP APK OUT [base|full|huawei|login|plain|alone] | signed SIGNED";

    private Main() {}

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        try {
            if (args.length == 2 && args[0].equals("preflight")) {
                preflight(Path.of(args[1]));
            } else if ((args.length == 4 || args.length == 5) && args[0].equals("patch")) {
                Bundle.Profile profile = switch (args.length == 4 ? "full" : args[4]) {
                    case "base" -> Bundle.Profile.BASE;
                    case "full" -> Bundle.Profile.FULL;
                    case "huawei" -> Bundle.Profile.HUAWEI;
                    case "login" -> Bundle.Profile.LOGIN;
                    case "plain" -> Bundle.Profile.PLAIN;
                    case "alone" -> Bundle.Profile.ALONE;
                    default -> null;
                };
                if (profile == null) {
                    System.err.println(USAGE_LINE);
                    return USAGE;
                }
                patch(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]), profile);
            } else if (args.length == 2 && args[0].equals("signed")) {
                System.out.println(Signed.verify(Output.trustedFile(Path.of(args[1]))));
            } else {
                System.err.println(USAGE_LINE);
                return USAGE;
            }
            return 0;
        } catch (Mg1 rejection) {
            System.err.println(rejection.line());
            return REJECTED;
        } catch (Signed.Rejected rejection) {
            System.err.println("signed: " + rejection.getMessage());
            return REJECTED;
        } catch (Output.Unusable e) {
            System.err.println("phase1: " + e.getMessage());
            return USAGE;
        } catch (Throwable e) {
            System.err.println("phase1: infrastructure failure");
            e.printStackTrace();
            return FAILED;
        }
    }

    private static void preflight(Path apk) throws Mg1, Output.Unusable, IOException {
        Preflight.Claims claims = Preflight.verify(Output.trustedFile(apk));
        System.out.println("preflight ok sha256=" + claims.sha256() + " package=" + claims.packageName()
                + " versionName=" + claims.versionName() + " versionCode=" + claims.versionCode()
                + " signer=" + claims.signerSha256());
    }

    private static void patch(Path mpp, Path apk, Path out, Bundle.Profile profile) throws Mg1, Output.Unusable, IOException {
        try (Output output = Output.open(out)) {
            Path input = output.snapshot(apk, "input.apk");
            Preflight.Claims claims = Preflight.verify(input);
            Path bundle = output.snapshot(mpp, "bundle.mpp");
            Bundle.Selection selection = Bundle.select(bundle, profile);
            Bundle.matchClaims(selection, claims);

            Phase1DexVerifier verifier = new Phase1DexVerifier();
            String bundleSha256 = Preflight.sha256(bundle);
            List<Patch> executed = PatchRun.run(selection, input, output.patcherWork(), verifier, output.unpublished());
            String outputSha256 = output.publish(verifier);

            System.out.println("patch profile=" + profile.name().toLowerCase(java.util.Locale.ROOT));
            System.out.println("patch ok bundle=" + bundleSha256 + " executed=" + executed.size() + " output=" + outputSha256);
        }
    }
}
