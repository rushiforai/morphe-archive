package app.morphe.extension.payback;

/**
 * Wanted level helper for the "Clear Wanted" menu button.
 *
 * <p>Uses libpaybackguard.so to read the player's current wanted stars from the game entity
 * (+0x5df) and, on request, zero the wanted stars and heat timer (+0x5e0) on the player and the
 * linked vehicle. No hooks are left behind, so new crimes raise the wanted level normally again.
 */
public final class PaybackPolice {
    static {
        System.loadLibrary("paybackguard");
    }

    private PaybackPolice() {
    }

    /** Current wanted level, clamped to 0..6 (max over player and linked vehicle). */
    public static native int getWantedLevel();

    /** Clears wanted stars and heat on the player/vehicle; true if there was wanted level to clear. */
    public static native boolean clearWanted();
}
