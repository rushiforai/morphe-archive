package app.morphe.extension.payback;

/**
 * Freezes the in-match money ("$" collected during a match) at a large fixed value while enabled.
 * libpaybackmoney.so keeps writing 9,999,999 into the game's money field every 200 ms, so it never
 * decreases (and the HUD shows $9.999M). Disabled -> the game's normal money flow resumes.
 */
public final class PaybackMoney {
    static {
        System.loadLibrary("paybackmoney");
    }

    private PaybackMoney() {
    }

    public static native void setEnabled(boolean enabled);
}
