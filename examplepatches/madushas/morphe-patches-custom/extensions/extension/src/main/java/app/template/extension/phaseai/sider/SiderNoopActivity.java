package app.template.extension.phaseai.sider;

import android.app.Activity;
import android.os.Bundle;

/**
 * Invisible target returned by the patched upgrade-intent factory when upgrade prompts are
 * suppressed. It finishes immediately, so direct startActivity(btg.J(...)) callers never
 * reach the upgrade/pricing screen while original intent construction stays untouched for
 * the OFF mode.
 */
public final class SiderNoopActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        finish();
    }
}
