/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;

public final class ScribesTelemetryBlockerTest {
    @Before
    public void setUp() throws ReflectiveOperationException {
        settings().remove(ScribesTelemetryBlocker.BLOCK_TELEMETRY_SETTING);
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        settings().remove(ScribesTelemetryBlocker.BLOCK_TELEMETRY_SETTING);
    }

    @Test
    public void defaultsToFalseWhenSettingIsNotRegistered() {
        assertFalse(ScribesTelemetryBlocker.shouldBlockTelemetry());
    }

    @Test
    public void reflectsBlockTelemetrySettingToggleState() throws ReflectiveOperationException {
        BooleanSetting setting =
                new BooleanSetting(ScribesTelemetryBlocker.BLOCK_TELEMETRY_SETTING, false, true);
        settings().put(ScribesTelemetryBlocker.BLOCK_TELEMETRY_SETTING, setting);

        assertFalse(ScribesTelemetryBlocker.shouldBlockTelemetry());

        setting.save(true);
        assertTrue(ScribesTelemetryBlocker.shouldBlockTelemetry());

        setting.save(false);
        assertFalse(ScribesTelemetryBlocker.shouldBlockTelemetry());
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
