package app.yair.extension.mysudo;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/**
 * Brings the app back the way it was left. It opens on top of the app's last screen and closes at once. The app's
 * normal start would begin again from the first screen and lose the QR code.
 */
public final class ReturnActivity extends Activity {
    static Intent intent(Context context) {
        return new Intent(context, ReturnActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Nothing under it: the app was closed in the meantime.
        if (isTaskRoot()) startActivity(App.launchIntent(this));
        finish();
    }
}
