package app.morphe.extension.payback;

/**
 * Supplemental native guard for God Mode (id 17).
 *
 * <p>liban0nmods.so (god_mode) already neutralizes three damage functions and clamps player
 * health periodically, but some paths (notably explosion splash, libpayback3.so+0x2ca508 and
 * the blast ragdoll at +0x2b0370) subtract health / set death or ragdoll state synchronously
 * before the periodic lock restores it. While enabled, libpaybackguard.so instruments those
 * instructions and, for the player entity, forces the stored health to 32000 and death/ragdoll
 * states to the alive state 2.
 */
public final class PaybackGodGuard {
    static {
        System.loadLibrary("paybackguard");
    }

    private PaybackGodGuard() {
    }

    public static native void setEnabled(boolean enabled);
}
