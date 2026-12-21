package app.sheverybridge.aurora;

/**
 * Runnable wrapper patched to invoke AuroraApp.bumpSheveryTick() without conflicting with AuroraApp.run().
 */
public final class SheveryTickCallback implements Runnable {
    public SheveryTickCallback() {
    }

    @Override
    public void run() {
        // Patched by SheverySupportPatch to call AuroraApp.bumpSheveryTick().
    }
}
