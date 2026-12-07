// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettingsActivity.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.os.Bundle;

/**
 * Deep-link and launcher shortcut entry Activity ({@code zaxor-netflix://settings}) that hosts
 * {@link NetflixSettingsDialog} cleanly without modifying Netflix's navigation graph.
 */
@SuppressWarnings("unused")
public final class NetflixSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NetflixSettings.init(this);
        NetflixAppLock.ensureUnlocked(this, new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                NetflixSettingsDialog.show(NetflixSettingsActivity.this, new Runnable() {
                    @Override
                    public void run() {
                        if (!isFinishing()) {
                            finish();
                        }
                    }
                });
            }
        });
    }
}
