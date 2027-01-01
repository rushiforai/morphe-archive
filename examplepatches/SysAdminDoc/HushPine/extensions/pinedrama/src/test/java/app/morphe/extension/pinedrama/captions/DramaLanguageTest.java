/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.captions;

import static org.junit.Assert.assertEquals;

import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Utils;
import java.util.HashMap;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class DramaLanguageTest {
    private static void clearSettings() {
        Settings.DUB_PRIORITY.save("");
        Settings.FORCE_DUB.save(false);
        Settings.FORCE_ORIGINAL_DUB.save(false);
        DramaLanguage.done();
    }

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        clearSettings();
    }

    @After
    public void tearDown() {
        clearSettings();
    }

    private static Map<String, Object> request() {
        Map<String, Object> params = new HashMap<>();
        params.put("app_language", "en");
        params.put("language", "en");
        params.put("region", "US");
        return params;
    }

    @Test
    public void aDramaRequestAsksForTheFirstDubLanguageOnlyWithForceDubOn() {
        Settings.DUB_PRIORITY.save("vi, en, original");

        Map<String, Object> off = request();
        DramaLanguage.mark("/tiktok/md/mini_drama/feed/v1/");
        DramaLanguage.apply(off);
        assertEquals("en", off.get("app_language"));

        Settings.FORCE_DUB.save(true);
        Map<String, Object> drama = request();
        DramaLanguage.mark("/tiktok/md/mini_drama/feed/v1/");
        DramaLanguage.apply(drama);
        DramaLanguage.done();
        assertEquals("vi", drama.get("app_language"));
        assertEquals("vi", drama.get("language"));
        assertEquals("US", drama.get("region"));

        Map<String, Object> other = request();
        DramaLanguage.mark("/aweme/v1/feed/");
        DramaLanguage.apply(other);
        assertEquals("en", other.get("app_language"));
    }

    @Test
    public void originalFirstOrAnEmptyListLeavesDramaRequestsAlone() {
        Settings.FORCE_DUB.save(true);
        Settings.DUB_PRIORITY.save("original, vi");
        Map<String, Object> params = request();
        DramaLanguage.mark("/tiktok/v1/paid_content/mini_drama/feed");
        DramaLanguage.apply(params);
        assertEquals("en", params.get("app_language"));

        Settings.DUB_PRIORITY.save("");
        DramaLanguage.mark("/tiktok/v1/paid_content/mini_drama/feed");
        DramaLanguage.apply(params);
        assertEquals("en", params.get("app_language"));
    }
}
