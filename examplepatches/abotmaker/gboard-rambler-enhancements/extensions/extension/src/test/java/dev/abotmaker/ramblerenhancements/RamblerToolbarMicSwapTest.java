package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerToolbarMicSwapTest {
    private static final int MENU_ID = 0x7f0b04f8;
    private static final int POWER_ID = 0x7f0b04ff;
    private static final int GUIDE_ID = 0x7f0b03a3;

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        RamblerToolbarMicSwap.resetForTesting();
        RamblerToolbarMicSwap.setIdsForTesting(MENU_ID, POWER_ID);
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    @After
    public void tearDown() {
        RamblerToolbarMicSwap.resetForTesting();
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    @Test
    public void swapsAndRestoresEndAnchorsPaddingAndSiblingConstraints() {
        HeaderFixture f = buildHeader();

        // Swap ON: menu moves to end, power moves to start, paddings flip, siblings swap IDs.
        assertTrue(RamblerToolbarMicSwap.trySyncHeader(f.header, true));
        assertEquals(-1, f.lpMenu.s2s);
        assertEquals(0, f.lpMenu.e2e);
        assertEquals(0, f.lpPower.s2s);
        assertEquals(-1, f.lpPower.e2e);
        assertEquals(12, f.menu.getPaddingStart());
        assertEquals(0, f.menu.getPaddingEnd());
        assertEquals(0, f.power.getPaddingStart());
        assertEquals(12, f.power.getPaddingEnd());
        assertEquals(POWER_ID, f.lpMiddle.s2e);
        assertEquals(MENU_ID, f.lpMiddle.e2s);
        assertEquals(POWER_ID, f.lpDivider.s2e);
        assertEquals(MENU_ID, f.lpDivider.e2s);
        assertEquals(GUIDE_ID, f.lpEndExtra.s2e);
        assertEquals(MENU_ID, f.lpEndExtra.e2s);

        // Calling again with true is an idempotent no-op (no double-flip).
        assertTrue(RamblerToolbarMicSwap.trySyncHeader(f.header, true));
        assertEquals(0, f.lpPower.s2s);
        assertEquals(12, f.power.getPaddingEnd());
        assertEquals(POWER_ID, f.lpMiddle.s2e);

        // Swap OFF: restores exact original constraints and paddings.
        assertTrue(RamblerToolbarMicSwap.trySyncHeader(f.header, false));
        assertEquals(0, f.lpMenu.s2s);
        assertEquals(-1, f.lpMenu.e2e);
        assertEquals(-1, f.lpPower.s2s);
        assertEquals(0, f.lpPower.e2e);
        assertEquals(0, f.menu.getPaddingStart());
        assertEquals(12, f.menu.getPaddingEnd());
        assertEquals(12, f.power.getPaddingStart());
        assertEquals(0, f.power.getPaddingEnd());
        assertEquals(MENU_ID, f.lpMiddle.s2e);
        assertEquals(POWER_ID, f.lpMiddle.e2s);
        assertEquals(MENU_ID, f.lpDivider.s2e);
        assertEquals(POWER_ID, f.lpDivider.e2s);
        assertEquals(GUIDE_ID, f.lpEndExtra.s2e);
        assertEquals(POWER_ID, f.lpEndExtra.e2s);
    }

    @Test
    public void syncFromMicViewAndLiveSettingsRefreshFlipHeaderImmediately() {
        HeaderFixture f = buildHeader();
        RamblerEnhancementsSettings.writeSwapToolbarMicMenu(context, false);
        RamblerToolbarMicSwap.syncFromView(f.power);
        assertEquals(-1, f.lpPower.s2s);
        assertEquals(0, f.lpPower.e2e);

        RamblerEnhancementsSettings.writeSwapToolbarMicMenu(context, true);
        RamblerToolbarMicSwap.refresh(context);
        assertEquals(0, f.lpPower.s2s);
        assertEquals(-1, f.lpPower.e2e);

        // If Gboard resets the header's LayoutParams back to default while enabled, sync self-heals.
        f.lpMenu.s2s = 0;
        f.lpMenu.e2e = -1;
        f.lpPower.s2s = -1;
        f.lpPower.e2e = 0;
        f.lpMiddle.s2e = MENU_ID;
        f.lpMiddle.e2s = POWER_ID;
        RamblerToolbarMicSwap.syncFromView(f.power);
        assertEquals(0, f.lpPower.s2s);
        assertEquals(POWER_ID, f.lpMiddle.s2e);

        RamblerEnhancementsSettings.writeSwapToolbarMicMenu(context, false);
        RamblerToolbarMicSwap.refresh(context);
        assertEquals(-1, f.lpPower.s2s);
        assertEquals(MENU_ID, f.lpMiddle.s2e);
    }

    @Test
    public void ignoresNonConstraintHeaderLayoutsSafely() {
        LinearLayout plain = new LinearLayout(context);
        View menu = new View(context);
        menu.setId(MENU_ID);
        View power = new View(context);
        power.setId(POWER_ID);
        plain.addView(menu, new LinearLayout.LayoutParams(48, 48));
        plain.addView(power, new LinearLayout.LayoutParams(48, 48));
        assertFalse(RamblerToolbarMicSwap.trySyncHeader(plain, true));
    }

    @Test
    public void defaultSettingsRestoreResetsSwapSetting() {
        RamblerEnhancementsSettings.writeSwapToolbarMicMenu(context, true);
        assertTrue(RamblerEnhancementsSettings.readSwapToolbarMicMenu(context));
        assertTrue(RamblerDefaultSettings.restore(context));
        assertFalse(RamblerEnhancementsSettings.readSwapToolbarMicMenu(context));
    }

    private HeaderFixture buildHeader() {
        ObfuscatedConstraintContainer header = new ObfuscatedConstraintContainer(context);

        View menu = new View(context);
        menu.setId(MENU_ID);
        menu.setPaddingRelative(0, 4, 12, 4);
        ObfuscatedConstraintParams lpMenu = new ObfuscatedConstraintParams();
        lpMenu.s2s = 0;
        lpMenu.t2t = 0;
        lpMenu.b2b = 0;

        LinearLayout middle = new LinearLayout(context);
        ObfuscatedConstraintParams lpMiddle = new ObfuscatedConstraintParams();
        lpMiddle.s2e = MENU_ID;
        lpMiddle.e2s = POWER_ID;
        lpMiddle.t2t = 0;
        lpMiddle.b2b = 0;

        FrameLayout divider = new FrameLayout(context);
        ObfuscatedConstraintParams lpDivider = new ObfuscatedConstraintParams();
        lpDivider.s2e = MENU_ID;
        lpDivider.e2s = POWER_ID;
        lpDivider.t2t = 0;
        lpDivider.b2b = 0;

        View endExtra = new View(context);
        ObfuscatedConstraintParams lpEndExtra = new ObfuscatedConstraintParams();
        lpEndExtra.s2e = GUIDE_ID;
        lpEndExtra.e2s = POWER_ID;
        lpEndExtra.t2t = 0;
        lpEndExtra.b2b = 0;

        View power = new View(context);
        power.setId(POWER_ID);
        power.setPaddingRelative(12, 4, 0, 4);
        ObfuscatedConstraintParams lpPower = new ObfuscatedConstraintParams();
        lpPower.e2e = 0;
        lpPower.t2t = 0;
        lpPower.b2b = 0;

        header.addView(menu, lpMenu);
        header.addView(middle, lpMiddle);
        header.addView(divider, lpDivider);
        header.addView(endExtra, lpEndExtra);
        header.addView(power, lpPower);
        return new HeaderFixture(header, menu, power, lpMenu, lpPower, lpMiddle, lpDivider, lpEndExtra);
    }

    private static final class HeaderFixture {
        final ViewGroup header;
        final View menu;
        final View power;
        final ObfuscatedConstraintParams lpMenu;
        final ObfuscatedConstraintParams lpPower;
        final ObfuscatedConstraintParams lpMiddle;
        final ObfuscatedConstraintParams lpDivider;
        final ObfuscatedConstraintParams lpEndExtra;

        HeaderFixture(
                ViewGroup header,
                View menu,
                View power,
                ObfuscatedConstraintParams lpMenu,
                ObfuscatedConstraintParams lpPower,
                ObfuscatedConstraintParams lpMiddle,
                ObfuscatedConstraintParams lpDivider,
                ObfuscatedConstraintParams lpEndExtra) {
            this.header = header;
            this.menu = menu;
            this.power = power;
            this.lpMenu = lpMenu;
            this.lpPower = lpPower;
            this.lpMiddle = lpMiddle;
            this.lpDivider = lpDivider;
            this.lpEndExtra = lpEndExtra;
        }
    }

    /** Mimics ScaledKeyboardViewInner (ConstraintLayout) keeping custom LayoutParams intact. */
    private static final class ObfuscatedConstraintContainer extends ViewGroup {
        ObfuscatedConstraintContainer(Context context) {
            super(context);
        }

        @Override
        protected boolean checkLayoutParams(LayoutParams p) {
            return p instanceof ObfuscatedConstraintParams;
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
        }
    }

    /** Mimics R8-obfuscated ConstraintLayout.LayoutParams int constraint fields. */
    private static final class ObfuscatedConstraintParams extends ViewGroup.MarginLayoutParams {
        int s2s = -1;
        int s2e = -1;
        int e2s = -1;
        int e2e = -1;
        int t2t = -1;
        int b2b = -1;
        int matchDefault = 0;

        ObfuscatedConstraintParams() {
            super(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
