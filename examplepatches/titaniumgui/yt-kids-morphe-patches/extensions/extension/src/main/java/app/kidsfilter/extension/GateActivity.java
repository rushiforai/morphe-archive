package app.kidsfilter.extension;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * Transparent proxy activity (declared in the manifest by the patch) that launches the app's own
 * parental gate with startActivityForResult and receives the result itself, so no app
 * onActivityResult needs hooking and the gate can be requested from any context.
 */
public class GateActivity extends Activity {

    static final String PARENTAL_CONTROL_ACTIVITY =
            "com.google.android.apps.youtube.kids.parentalcontrol.ParentalControlActivity";
    static final String EXTRA_PARENTAL_GATE_ONLY =
            "com.google.android.apps.youtube.kids.activities.ParentalGateOnly";

    private static final int REQUEST_GATE = 0x4B46;
    private static final String STATE_LAUNCHED = "kidsfilter_gate_launched";

    private boolean launched;
    private boolean resultDelivered;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        launched = savedInstanceState != null && savedInstanceState.getBoolean(STATE_LAUNCHED);
        if (launched) {
            // Recreated while the gate is showing; the result will still arrive here.
            return;
        }
        try {
            Intent intent = new Intent();
            intent.setClassName(this, PARENTAL_CONTROL_ACTIVITY);
            intent.putExtra(EXTRA_PARENTAL_GATE_ONLY, true);
            startActivityForResult(intent, REQUEST_GATE);
            launched = true;
            KidsFilter.log("Gate: launched parental gate");
        } catch (Throwable t) {
            KidsFilter.logError("Gate: failed to launch parental gate", t);
            deliver(false);
            finishQuietly();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_LAUNCHED, launched);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_GATE) return;
        KidsFilter.log("Gate: result code " + resultCode);
        deliver(resultCode == Activity.RESULT_OK);
        finishQuietly();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Destroyed without a result (and not just recreated): treat as cancelled.
        if (!resultDelivered && isFinishing()) {
            deliver(false);
        }
    }

    private void deliver(boolean success) {
        if (resultDelivered) return;
        resultDelivered = true;
        KidsFilter.onGateResult(success);
    }

    private void finishQuietly() {
        finish();
        overridePendingTransition(0, 0);
    }
}
