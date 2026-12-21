package cv.nguoiquanli.nqlpatches.extension.tuya;

import cv.nguoiquanli.nqlpatches.extension.shared.GmsCoreCheck;

/** Tuya Smart entry point used by the GmsCore patch. */
public final class GmsCore {
    private GmsCore() { }

    public static void require() {
        GmsCoreCheck.require("Sign in with Google");
    }
}
