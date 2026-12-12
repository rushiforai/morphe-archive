package app.geminipatch.extension;

import static app.geminipatch.extension.PatchPair.*;

public final class VerifyPatchPair {
    public static void main(String[] args) {
        if (!valid("0.3.23") || !valid("1.0.0-rc.10") || valid(null) || valid("unknown")
                || valid("1.2") || valid("1.2.3-") || !older("0.3.9", "0.3.10")
                || older("0.3.23", "0.3.23") || older("1.0.0", "0.3.24")
                || !older("0.3.23-rc.2", "0.3.23-rc.10")
                || !older("1.0.0-beta.2", "1.0.0") || older("1.0.0", "1.0.0-beta.2"))
            throw new AssertionError("Google/Gemini MPP comparison failed");
    }
}
