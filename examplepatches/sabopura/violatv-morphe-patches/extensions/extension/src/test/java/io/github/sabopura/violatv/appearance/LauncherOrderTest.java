package io.github.sabopura.violatv.appearance;

import java.util.List;
import java.util.Arrays;
import java.util.HashSet;
import org.junit.Test;
import org.mockito.MockedStatic;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import io.github.sabopura.violatv.playback.Tools;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

public class LauncherOrderTest {
    @Test public void defaultAndSavedOrdersHaveSeparateRules() {
        try (MockedStatic<Tools> tools = mockStatic(Tools.class)) {
            tools.when(() -> Tools.available(anyString())).thenReturn(true);
            Switches.set(Features.PLAYBACK_MUTE_LOCK, true);
            Switches.set(Features.PLAYBACK_SPEED, true);
            LauncherOrder defaults = new LauncherOrder(new String[0]);
            assertEquals(List.of("mute", "danmaku", "speed", "quality", "sleep_timer"), defaults.visible());
            assertEquals(defaults.visible(), new LauncherOrder(new String[]{"unknown"}).visible());
            Switches.set(Features.PLAYBACK_MUTE_LOCK, false);
            LauncherOrder fromSettings = new LauncherOrder(new String[0]);
            assertTrue(fromSettings.enabled.contains("reload"));
            assertFalse(fromSettings.enabled.contains("mute"));
            tools.when(Tools::playerOnScreen).thenReturn(true);
            assertEquals(fromSettings.encode(), new LauncherOrder(new String[0]).encode());
            tools.when(() -> Tools.available("mute")).thenReturn(false);
            assertEquals(List.of("danmaku", "quality", "speed", "sleep_timer", "reload"),
                    new LauncherOrder(new String[0]).visible());

            Switches.set(Features.PLAYBACK_SPEED, false);
            assertEquals(List.of("danmaku", "quality", "sleep_timer", "reload"),
                    new LauncherOrder(new String[0]).visible());
            String[] custom = {"speed", "-sleep_timer", "mute", "quality", "catch_up", "lock", "captions", "lock", "missing"};
            LauncherOrder saved = new LauncherOrder(custom);
            assertEquals(List.of("speed", "quality", "catch_up", "lock"), saved.visible());
            assertEquals(Tools.ALL.length, saved.order.size());
            assertEquals(new HashSet<>(Arrays.asList(Tools.ALL)), new HashSet<>(saved.order));
            assertEquals(5, saved.enabled.size());
            assertFalse(saved.enabled.contains("captions"));
            tools.when(() -> Tools.available("mute")).thenReturn(true);
            assertEquals(List.of("speed", "mute", "quality", "catch_up", "lock"), saved.visible());
            assertEquals(saved.order, new LauncherOrder(saved.encode().split("\\n")).order);
            assertEquals(saved.visible(), new LauncherOrder(saved.encode().split("\\n")).visible());
            saved.enabled.clear();
            assertTrue(new LauncherOrder(saved.encode().split("\\n")).visible().isEmpty());
            saved.enabled.add("sleep_timer");
            assertEquals(List.of("sleep_timer"), saved.visible());
            saved.enabled.add("speed");
            assertEquals(List.of("speed", "sleep_timer"), saved.visible());
        } finally {
            Switches.reset();
        }
    }
}
