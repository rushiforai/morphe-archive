package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import app.ra1nify.f4t.extension.twitter.stock.OperationIdRegistry;
import app.ra1nify.f4t.extension.twitter.stock.StockLoginAuth;
import app.ra1nify.f4t.extension.twitter.stock.StockUserGraph;

/**
 * Patch-facing entrypoints only. The Morphe patch wires exactly these methods:
 * account/component captures, GraphQL/XChat class registrations, the dm_entry
 * write notification, and the MainActivity launch. All other concerns live in
 * HarpyAccount (session), BackendInstaller (provider install), and PostActions
 * (optimistic write dispatch). Legacy timeline capture/refresh hooks are gone.
 */
public final class HarpyEntry {

    private static final String TAG = "F4THarpy";

    /**
     * Set when a stock handoff intent (explicit extra, or a share intent) is seen.
     * The host MainActivity answers deep links by finishing itself and restarting
     * with a fresh intent that carries neither the data nor our extra, so the
     * restarted instance must remember it is still serving the handoff.
     */
    private static volatile boolean stockHandoffPending;

    private HarpyEntry() {
    }

    /** Called from AppAccountManager constructor with the live host account manager. */
    public static void captureAccountManager(Object manager) {
        HarpyAccount.captureAccountManager(manager);
    }

    /** Called from UserComponentProvider constructor with the live component map holder. */
    public static void captureUserComponentProvider(Object provider) {
        HarpyAccount.captureUserComponentProvider(provider);
    }

    /** Registers host Apollo operation classes resolved at patch time. */
    public static void registerGraphqlClasses(String packedSpec) {
        OperationIdRegistry.registerPackedSpec(packedSpec);
    }

    /** Registers host XChat (dmv2) classes resolved at patch time. */
    public static void registerXChatClasses(String packedSpec) {
        XChatBridge.registerClasses(packedSpec);
    }

    /** Called from the patched main activity helper with the GraphQL repository class. */
    public static void registerGraphqlRepoClass(Class<?> cls) {
        if (cls == null) return;
        StockUserGraph.setGraphqlRepoClass(cls);
        Log.i(TAG, "GraphQL repo class registered " + cls.getName());
    }

    /** Called from the patched main activity helper with the CreatePost operation class. */
    public static void registerCreatePostClass(Class<?> operationClass) {
        if (operationClass == null) return;
        OperationIdRegistry.registerClass("createPost", operationClass);
        Log.i(TAG, "CreatePost class registered " + operationClass.getName());
    }

    /** Called right after the host writes a row into dm_entry (live sync / send). */
    public static void onDmEntryWritten() {
        XChatBridge.onDmEntryWritten();
    }

    /** Called from the host main activity after super.onCreate; opens the Harpy timeline. */
    public static void onMainCreate(Object activityObject) {
        if (!(activityObject instanceof Activity)) return;
        Activity activity = (Activity) activityObject;
        StockLoginAuth.captureHostActivity(activity);
        app.ra1nify.f4t.extension.twitter.stock.StockMediaUploader
                .setAppContext(activity.getApplicationContext());
        HarpyAccount.loadCurrentAccount(activity.getApplicationContext());
        // Share stays on stock; explicit handoff deep links stay on stock; external deep
        // links are routed into Harpy's own deep-link parser.
        Intent launchIntent = activity.getIntent();
        String action = launchIntent != null ? launchIntent.getAction() : null;
        if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action)) {
            stockHandoffPending = true;
            Log.i(TAG, "stock handoff latched for share intent");
            return;
        }
        boolean handoff = launchIntent != null
                && launchIntent.getBooleanExtra(NavIntents.EXTRA_STOCK_HANDOFF, false);
        if (handoff) {
            stockHandoffPending = true;
            Log.i(TAG, "stock handoff latched");
            return;
        }
        if (stockHandoffPending) {
            // The host finished the handoff instance and restarted MainActivity
            // with a bare intent; stay on stock so the deep link can compose.
            stockHandoffPending = false;
            Log.i(TAG, "stock handoff restart: staying on stock UI");
            return;
        }
        final String deepUrl = (Intent.ACTION_VIEW.equals(action) && launchIntent != null
                && launchIntent.getData() != null)
                ? launchIntent.getDataString() : null;
        activity.getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    Intent intent = new Intent(activity, HarpyActivity.class);
                    if (deepUrl != null && !deepUrl.isEmpty()) {
                        intent.setAction(Intent.ACTION_VIEW);
                        intent.setData(android.net.Uri.parse(deepUrl));
                    }
                    activity.startActivity(intent);
                } catch (Throwable t) {
                    Log.w(TAG, "launch harpy failed", t);
                }
            }
        });
    }
}
