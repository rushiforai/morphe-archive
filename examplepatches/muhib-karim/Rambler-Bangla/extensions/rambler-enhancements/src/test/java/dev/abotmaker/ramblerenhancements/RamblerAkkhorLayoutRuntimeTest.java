package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerAkkhorLayoutRuntimeTest {
    @After
    public void tearDown() {
        RamblerAkkhorLayoutRuntime.resetForTesting();
        RamblerPrefCache.resetAllForTesting();
        Context ctx = RuntimeEnvironment.getApplication();
        ctx.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void defaultHidesZwnjOnBanglaBodyAndToggleRestoresOnlyThere() {
        Context ctx = RuntimeEnvironment.getApplication();
        assertFalse(RamblerEnhancementsSettings.DEFAULT_AKKHOR_ZWNJ_KEY_ENABLED);
        assertFalse(RamblerEnhancementsSettings.readAkkhorZwnjKeyEnabled(ctx));

        int zwnjId = RamblerDynamicConfig.AKKHOR_ZWNJ_VIEW_ID;

        // A non-Bangla keyboard with the same view id must stay untouched.
        FrameLayout stockKeyboard = new FrameLayout(ctx);
        View stockKey = new View(ctx);
        stockKey.setId(zwnjId);
        stockKey.setVisibility(View.VISIBLE);
        stockKeyboard.addView(stockKey);

        // Tagged Bangla/Akkhor keyboard root.
        FrameLayout banglaKeyboard = new FrameLayout(ctx);
        banglaKeyboard.setTag(RamblerAkkhorLayoutRuntime.BANGLA_BODY_TAG);
        FrameLayout wrapper = new FrameLayout(ctx);
        View banglaKey = new View(ctx);
        banglaKey.setId(zwnjId);
        banglaKey.setVisibility(View.VISIBLE);
        wrapper.addView(banglaKey);
        banglaKeyboard.addView(wrapper);

        // Default OFF -> Bangla key hidden, non-Bangla untouched.
        RamblerAkkhorLayoutRuntime.beforeKeyboardLayout(banglaKeyboard);
        assertEquals(View.GONE, banglaKey.getVisibility());
        RamblerAkkhorLayoutRuntime.beforeKeyboardLayout(stockKeyboard);
        assertEquals(View.VISIBLE, stockKey.getVisibility());

        // Even if Gboard tries to re-show the key, the next layout pass hides it again.
        banglaKey.setVisibility(View.VISIBLE);
        RamblerAkkhorLayoutRuntime.beforeKeyboardLayout(banglaKeyboard);
        assertEquals(View.GONE, banglaKey.getVisibility());

        // The measure hook hides it before onMeasure so the row weights stay balanced.
        banglaKey.setVisibility(View.VISIBLE);
        RamblerAkkhorLayoutRuntime.beforeBottomRowMeasure(wrapper);
        assertEquals(View.GONE, banglaKey.getVisibility());

        // Toggle ON -> restore immediately.
        assertTrue(RamblerEnhancementsSettings.writeAkkhorZwnjKeyEnabled(ctx, true));
        assertTrue(RamblerEnhancementsSettings.readAkkhorZwnjKeyEnabled(ctx));
        assertEquals(View.VISIBLE, banglaKey.getVisibility());
        assertEquals(View.VISIBLE, stockKey.getVisibility());

        // Toggle OFF -> hide again immediately.
        assertTrue(RamblerEnhancementsSettings.writeAkkhorZwnjKeyEnabled(ctx, false));
        assertEquals(View.GONE, banglaKey.getVisibility());
    }

    @Test
    public void restoreDoesNotUnhideKeyHiddenExternally() {
        Context ctx = RuntimeEnvironment.getApplication();
        View key = new View(ctx);
        key.setVisibility(View.GONE);
        assertFalse(RamblerAkkhorLayoutRuntime.applyZwnjVisibility(key, true));
        assertEquals(View.GONE, key.getVisibility());
    }

    @Test
    public void toggleUpdatesBothStockBanglaAndAkkhorTrackedBodies() {
        Context ctx = RuntimeEnvironment.getApplication();
        int zwnjId = RamblerDynamicConfig.AKKHOR_ZWNJ_VIEW_ID;

        FrameLayout stockBangla = new FrameLayout(ctx);
        stockBangla.setTag(RamblerAkkhorLayoutRuntime.BANGLA_BODY_TAG);
        View stockKey = new View(ctx);
        stockKey.setId(zwnjId);
        stockKey.setVisibility(View.VISIBLE);
        stockBangla.addView(stockKey);

        FrameLayout akkhor = new FrameLayout(ctx);
        akkhor.setTag(RamblerAkkhorLayoutRuntime.BANGLA_BODY_TAG);
        View akkhorKey = new View(ctx);
        akkhorKey.setId(zwnjId);
        akkhorKey.setVisibility(View.VISIBLE);
        akkhor.addView(akkhorKey);

        RamblerAkkhorLayoutRuntime.beforeKeyboardLayout(stockBangla);
        RamblerAkkhorLayoutRuntime.beforeKeyboardLayout(akkhor);
        assertEquals(View.GONE, stockKey.getVisibility());
        assertEquals(View.GONE, akkhorKey.getVisibility());

        assertTrue(RamblerEnhancementsSettings.writeAkkhorZwnjKeyEnabled(ctx, true));
        assertEquals(View.VISIBLE, stockKey.getVisibility());
        assertEquals(View.VISIBLE, akkhorKey.getVisibility());

        assertTrue(RamblerEnhancementsSettings.writeAkkhorZwnjKeyEnabled(ctx, false));
        assertEquals(View.GONE, stockKey.getVisibility());
        assertEquals(View.GONE, akkhorKey.getVisibility());
    }
}
