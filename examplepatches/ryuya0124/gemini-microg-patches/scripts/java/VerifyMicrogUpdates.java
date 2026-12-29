package app.geminipatch.extension;

import static app.geminipatch.extension.MicrogUpdates.older;
import static app.geminipatch.extension.MicrogUpdates.version;

public final class VerifyMicrogUpdates {
    public static void main(String[] args) {
        String releases = "https://github.com/MorpheApp/morphe-microg/releases";
        String install = args[0].equals("8") ? "/latest" : "/tag/7.6.2";
        if (!MicrogUpdates.releasePage(null).equals(releases + install)
                || !MicrogUpdates.releasePage("8.0.2-dev.1").equals(releases + "/tag/8.0.2-dev.1")
                || !MicrogUpdates.API.equals("https://api.github.com/repositories/725874642/releases?per_page=100")) {
            throw new AssertionError("Unexpected microG release endpoint");
        }
        long hour = 3600000L;
        if (MicrogUpdates.due(0, hour, false) || MicrogUpdates.due(0, 24 * hour, true)
                || !MicrogUpdates.due(hour, hour, false) || !MicrogUpdates.due(0, 2 * hour, false)
                || !MicrogUpdates.due(24 * hour, 24 * hour, true)) {
            throw new AssertionError("Retry after one hour on error and one day on success");
        }
        if (!older(version("7.9.99"), version("v7.10.0"))
                || !older(version("7.99.0"), version("8.0.0"))
                || !older(version("7.2.2"), version("7.2.3"))
                || !older(version("8.0.0-dev.1"), version("8.0.0-dev.2"))
                || !older(version("8.0.0-dev.2"), version("8.0.0"))
                || older(version("8.0.0"), version("8.0.0-dev.2"))
                || older(version("7.2.3"), version("7.2.3"))
                || older(version("7.11.0"), version("7.9.0"))) {
            throw new AssertionError("Compare release components numerically");
        }
        if (!MicrogUpdates.shouldUpdate(args[0] + ".0.0", args[0] + ".0.1")
                || MicrogUpdates.shouldUpdate("7.0.0", "9.0.0")
                || MicrogUpdates.shouldUpdate("7.0.0", null)
                || (args[0].equals("7") && (MicrogUpdates.shouldUpdate("7.6.2", "8.0.0")
                        || MicrogUpdates.shouldUpdate("7.6.2", "7.6.3-dev.6")))
                || (args[0].equals("8") && !MicrogUpdates.shouldUpdate("8.0.0-dev.1", "8.0.0-dev.2"))) {
            throw new AssertionError("Offer updates for the selected provider and release channel");
        }
        for (String invalid : new String[]{null, "", "v7.2", "8.0.1-rc1", "8.0.1.2",
                "8.0.0-dev", "8.0.0-dev.1.2", "999999999999.0.1"}) {
            if (version(invalid) != null || older(version("7.0.1"), version(invalid))) {
                throw new AssertionError("Unexpected release tag accepted");
            }
        }
    }
}
