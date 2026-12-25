/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.shared;

import android.content.Context;
import android.content.res.Configuration;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Locale;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32)
public class ZaloEnvLanguageTest {
    public static final class HostFields {
        public static final String english = "en";
        public static final String unknown = "auto";
        public static final int wrongType = 1;
        public final String noLongerStatic = "en";
    }

    @Test
    public void missingOrChangedHostFieldUsesAppConfiguration() throws Exception {
        Context app = RuntimeEnvironment.getApplication();
        Configuration config = new Configuration(app.getResources().getConfiguration());
        config.setLocale(Locale.forLanguageTag("vi-VN"));
        Context vietnamese = app.createConfigurationContext(config);

        assertEquals("vi", ZaloEnv.resolveAutoLanguage(vietnamese, null));
        for (String invalid : new String[] {"unknown", "wrongType", "noLongerStatic"}) {
            assertEquals("vi", ZaloEnv.resolveAutoLanguage(vietnamese, HostFields.class.getField(invalid)));
        }
        assertEquals("en", ZaloEnv.resolveAutoLanguage(vietnamese, HostFields.class.getField("english")));
    }
}
