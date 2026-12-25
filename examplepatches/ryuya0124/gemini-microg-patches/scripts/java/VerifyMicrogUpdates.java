package app.geminipatch.extension;

import static app.geminipatch.extension.MicrogUpdates.older;
import static app.geminipatch.extension.MicrogUpdates.version;

public final class VerifyMicrogUpdates {
    public static void main(String[] args) {
        if (!older(version("7.9.99"), version("v7.10.0"))
                || !older(version("7.99.0"), version("8.0.0"))
                || !older(version("7.2.2"), version("7.2.3"))
                || older(version("7.2.3"), version("7.2.3"))
                || older(version("7.11.0"), version("7.9.0"))) {
            throw new AssertionError("Compare release components numerically");
        }
        if (!MicrogUpdates.shouldUpdate(args[0] + ".0.0", args[0] + ".0.1")
                || MicrogUpdates.shouldUpdate("7.0.0", "9.0.0")
                || MicrogUpdates.shouldUpdate("7.0.0", null)
                || (args[0].equals("7") && MicrogUpdates.shouldUpdate("7.6.2", "8.0.0"))) {
            throw new AssertionError("Only offer stable updates for the selected provider");
        }
        for (String invalid : new String[]{null, "", "v7.2", "8.0.1-rc1", "8.0.1.2", "999999999999.0.1"}) {
            if (version(invalid) != null || older(version("7.0.1"), version(invalid))) {
                throw new AssertionError("Unexpected release tag accepted");
            }
        }
    }
}
