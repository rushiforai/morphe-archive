package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import android.content.SharedPreferences;

import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketMirrorTest {

    private static void setPreferencesField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }

    private static Object newFakeBuilder() throws Exception {
        return Reflect.constructor(Reflect.loadClass("q08")).newInstance();
    }

    private static Object fieldValue(Object target, String name) throws Exception {
        return Reflect.field(target.getClass(), name).get(target);
    }

    @Test
    void applyToConfigMirrorsFrontWhenEnabledAndDisablesMirrorWhenOff() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", prefs);
        LocketSettings.markMirrorFrontPatchApplied();
        LocketSettings.setPausedForTest(false);
        try {
            Object mirrorKey = Reflect.field(Reflect.loadClass("g28"), "H").get(null);

            prefs.edit().putBoolean(LocketSettings.MIRROR_FRONT.key(), true).apply();
            Object mirroredBuilder = newFakeBuilder();
            LocketMirror.applyToConfig(mirroredBuilder);
            assertSame(mirrorKey, fieldValue(mirroredBuilder, "option"));
            assertEquals(2, fieldValue(mirroredBuilder, "value"));

            prefs.edit().putBoolean(LocketSettings.MIRROR_FRONT.key(), false).apply();
            Object unmirroredBuilder = newFakeBuilder();
            LocketMirror.applyToConfig(unmirroredBuilder);
            assertSame(mirrorKey, fieldValue(unmirroredBuilder, "option"));
            assertEquals(0, fieldValue(unmirroredBuilder, "value"));
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("mirrorFront");
            setPreferencesField("cachedPreferences", null);
            setPreferencesField("appContext", null);
        }
    }

    @Test
    void applyToConfigLeavesStockConfigWhenPausedOrPatchNotApplied() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", prefs);
        LocketSettings.markMirrorFrontPatchApplied();
        LocketSettings.setPausedForTest(false);
        try {
            prefs.edit().putBoolean(LocketSettings.MIRROR_FRONT.key(), true).apply();

            LocketSettings.setPausedForTest(true);
            Object pausedBuilder = newFakeBuilder();
            LocketMirror.applyToConfig(pausedBuilder);
            assertNull(fieldValue(pausedBuilder, "option"));
            assertNull(fieldValue(pausedBuilder, "value"));

            LocketSettings.setPausedForTest(false);
            LocketSettings.unmarkApplied("mirrorFront");
            Object unappliedBuilder = newFakeBuilder();
            LocketMirror.applyToConfig(unappliedBuilder);
            assertNull(fieldValue(unappliedBuilder, "option"));
            assertNull(fieldValue(unappliedBuilder, "value"));

            LocketMirror.applyToConfig(null);
        } finally {
            LocketSettings.setPausedForTest(null);
            LocketSettings.unmarkApplied("mirrorFront");
            setPreferencesField("cachedPreferences", null);
            setPreferencesField("appContext", null);
        }
    }
}
