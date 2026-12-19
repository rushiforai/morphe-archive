package app.flip.emergency;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

/**
 * Entry point for ACTION_DIAL and ACTION_VIEW (tel:) intents when Google Voice is the default phone app.
 * Intercepts emergency numbers (and optional configured test numbers) and routes them through
 * EmergencyCallHandler's 4-tier escalation chain; forwards all normal numbers to voicedialer's DialActivity.
 */
public class EmergencyDialActivity extends Activity {
    private static final String TAG = "MorpheEmergencyDial";
    private static final String VOICE_DIAL_ACTIVITY = "app.flip.voicedialer.extension.DialActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EmergencyCallHandler.init(this);
            Intent incoming = getIntent();
            String number = EmergencyCallHandler.extractTelNumber(incoming);
            if (number != null && !number.isEmpty()
                    && EmergencyCallHandler.isEmergencyOrTest(this, number)) {
                Log.w(TAG, "Emergency number intercepted in EmergencyDialActivity");
                EmergencyCallHandler.placeEmergencyCall(this, number, "EmergencyDialActivity");
            } else {
                forwardToVoiceDialActivity(incoming);
            }
        } catch (Throwable t) {
            Log.e(TAG, "EmergencyDialActivity error", t);
        } finally {
            finish();
        }
    }

    private void forwardToVoiceDialActivity(Intent incoming) {
        Intent forward = incoming != null ? new Intent(incoming) : new Intent(Intent.ACTION_DIAL);
        forward.setComponent(new ComponentName(this, VOICE_DIAL_ACTIVITY));
        forward.setFlags(0);
        startActivity(forward);
    }
}
