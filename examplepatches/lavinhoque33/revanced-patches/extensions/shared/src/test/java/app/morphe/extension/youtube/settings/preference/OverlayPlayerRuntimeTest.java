/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-30
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.COPY_VIDEO_URL;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.MUTE_VOLUME;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.RELOAD;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Space;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.SliderPreference;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButton;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButtonsLayout;
import app.morphe.extension.youtube.patches.player.PlayerPatch;
import app.morphe.extension.youtube.patches.utils.PatchStatus;
import app.morphe.extension.youtube.patches.utils.PlayerControlsPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.settings.YouTubeActivityHook;
import app.morphe.extension.youtube.shared.PlayerControlButton;
import app.morphe.extension.youtube.shared.ScrollableOverlayButtonsContainer;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "port-mdpi",
        instrumentedPackages = "app.morphe.extension.youtube.settings.preference.OverlayPlayerRuntimeTest")
public class OverlayPlayerRuntimeTest {
    private static final int ROW = 101;
    private static final int MUSIC = 102;
    private static final int RELOAD_ID = 103;
    private static final int MUTE = 104;
    private static final int NATIVE = 105;
    private static final int PLACEHOLDER = 106;
    private static final int COPY = 107;
    private static final int FULLSCREEN = 108;
    private static final int TIME = 109;
    private static final int NATIVE_MUTE = 110;
    private static final int FIRST_EXTRA = 111;
    private static final int RESERVATION = 117;
    private static final int SEEK_BAR = 118;
    private static final List<OverlayButton> EXTRA = List.of(OverlayButton.SPEED_DIALOG,
            OverlayButton.COPY_VIDEO_URL_TIMESTAMP, OverlayButton.LOOP_SEGMENT, OverlayButton.PLAY_ALL,
            OverlayButton.ALWAYS_REPEAT);
    private static final int CIRCLE = 0x7f080123;
    private static final Map<Integer, String> IDS = Map.of(
            ROW, "revanced_overlay_buttons_scroll_view", MUSIC, "music_app_deeplink_button",
            RELOAD_ID, RELOAD.getViewIdName(), MUTE, MUTE_VOLUME.getViewIdName(),
            PLACEHOLDER, MUTE_VOLUME.getPlaceholderIdName(), COPY, COPY_VIDEO_URL.getViewIdName(),
            FULLSCREEN, "fullscreen_button", TIME, "timestamps_container", NATIVE_MUTE, "mute_toggle_button");
    private Context context;
    private FrameLayout player;
    private RelativeLayout top;
    private ScrollableOverlayButtonsContainer bottom;
    private ImageView reload;
    private ImageView mute;
    private Drawable originalTop;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.45.90";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        var res = app.getResources();
        var indexed = new Resources(res.getAssets(), res.getDisplayMetrics(), res.getConfiguration()) {
            @Override
            public String getResourceEntryName(int id) {
                if (id >= FIRST_EXTRA && id < FIRST_EXTRA + EXTRA.size()) {
                    return EXTRA.get(id - FIRST_EXTRA).getViewIdName();
                }
                return IDS.containsKey(id) ? IDS.get(id) : super.getResourceEntryName(id);
            }

            @Override
            public Drawable getDrawable(int id, Theme theme) {
                if (id != CIRCLE) return super.getDrawable(id, theme);
                var circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(0x66000000);
                // Deliberately different from the button padding to catch background replacements.
                return new InsetDrawable(circle, 2);
            }

            @Override
            public int getIdentifier(String name, String type, String pkg) {
                if ("revanced_overlay_button_background".equals(name)) return CIRCLE;
                if ("revanced_overlay_buttons_anchor".equals(name)) return RESERVATION;
                if ("time_bar_reference_view".equals(name)) return SEEK_BAR;
                if ("revanced_settings_fragments".equals(name)) return 0x7f010001;
                if ("revanced_toolbar_parent".equals(name)) return 0x7f010002;
                if ("revanced_settings_with_toolbar".equals(name)) return 0x7f020001;
                if ("id".equals(type)) {
                    for (int i = 0; i < EXTRA.size(); i++) {
                        if (EXTRA.get(i).getViewIdName().equals(name)) return FIRST_EXTRA + i;
                    }
                    for (var entry : IDS.entrySet()) {
                        if (entry.getValue().equals(name)) return entry.getKey();
                    }
                }
                return super.getIdentifier(name, type, pkg);
            }
        };
        context = new ContextWrapper(app) {
            @Override
            public Resources getResources() {
                return indexed;
            }
        };
        Utils.setContext(context);
        Settings.HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND.resetToDefault();
        Settings.HIDE_PLAYER_FULLSCREEN_BUTTON.resetToDefault();
        Settings.SETTINGS_DISABLE_BOLD_ICONS.resetToDefault();
        Settings.PLAYER_TOP_BUTTONS_BACKGROUND.resetToDefault();
        Settings.PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.resetToDefault();
        Settings.GLASS_PLAYER_CONTROLS.resetToDefault();
        Settings.RESTORE_OLD_PLAYER_BUTTONS.save(false);
        Settings.SPOOF_APP_VERSION.save(false);
        Settings.RELOAD_VIDEO.save(true);
        Settings.OVERLAY_BUTTON_MUTE_VOLUME.save(true);
        Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.save(false);
        Settings.OVERLAY_BUTTONS_ORDER.save("");
        Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.save(2);
        Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.save(2);
    }

    @After
    public void tearDown() {
        AbstractPreferenceFragment.instance.clear();
    }

    private void inflate(boolean legacy) {
        player = new FrameLayout(context);
        inflateTop();
        // A posted top callback can run before the bottom controls are inflated.
        OverlayButtonsLayout.refreshButtonOrder();
        assertSame(top, reload.getParent());
        inflateBottom(legacy);
        OverlayButtonsLayout.refreshButtonOrder();
        layout(240);
    }

    private void inflateTop() {
        top = new RelativeLayout(context);
        player.addView(top, -1, 64);
        action(MUSIC, RELOAD_ID);
        reload = action(RELOAD_ID, NATIVE);
        originalTop = new ColorDrawable(Color.TRANSPARENT);
        reload.setBackground(originalTop);
        prepare(reload);
        ((RelativeLayout.LayoutParams) reload.getLayoutParams()).rightMargin = 4;
        action(NATIVE, 0);
        OverlayButtonsLayout.initializeTop(top);
    }

    private void inflateBottom(boolean legacy) {
        bottom = new ScrollableOverlayButtonsContainer(context);
        bottom.setId(ROW);
        bottom.setTag(legacy ? "morphe_legacy_overlay" : "morphe_modern_overlay");
        player.addView(bottom, -2, 48);
        LinearLayout buttons = new LinearLayout(context);
        bottom.addView(buttons);
        if (Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.get()) {
            ImageView copy = new ImageView(context);
            copy.setId(COPY);
            prepare(copy);
            buttons.addView(copy, 48, 48);
        }
        mute = new ImageView(context);
        mute.setId(MUTE);
        mute.setBackgroundResource(CIRCLE);
        prepare(mute);
        buttons.addView(mute, 48, 48);
        View placeholder = new View(context);
        placeholder.setId(PLACEHOLDER);
        placeholder.setVisibility(View.GONE);
        buttons.addView(placeholder, 48, 48);
        OverlayButtonsLayout.initializeButton(bottom);
    }

    private static void prepare(ImageView button) {
        PlayerControlButton.prepareButton(button, view -> view.setSelected(!view.isSelected()), null);
        button.setPaddingRelative(5, 6, 7, 8);
        button.setVisibility(View.VISIBLE);
    }

    private ImageView action(int id, int next) {
        ImageView button = new ImageView(context);
        button.setId(id);
        var params = new RelativeLayout.LayoutParams(48, 48);
        if (next == 0) params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        else params.addRule(RelativeLayout.START_OF, next);
        top.addView(button, params);
        return button;
    }

    private void layout(int width) {
        player.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(96, View.MeasureSpec.EXACTLY));
        player.layout(0, 0, width, 96);
    }

    @Test
    @Config(shadows = PlayerButtonsIncluded.class)
    public void hiddenBackgroundsStayHiddenAfterSavingSwappedRowsAndReinflating() {
        Settings.HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND.save(true);
        Settings.PLAYER_TOP_BUTTONS_BACKGROUND.save(true);
        Settings.PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.save(100);
        inflate(false);
        move(true);
        assertHidden();
        inflate(false);
        assertHidden();
        move(false);
        assertHidden();
    }

    private void assertHidden() {
        assertNull(reload.getBackground());
        assertNull(mute.getBackground());
        assertPaddingAndClick(reload);
        assertPaddingAndClick(mute);
    }

    @Test
    public void excludedPlayerButtonsPatchIgnoresImportedTopDecoration() {
        Settings.PLAYER_TOP_BUTTONS_BACKGROUND.save(true);
        Settings.PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.save(60);
        inflate(false);
        move(true);
        assertNull(mute.getBackground());
        assertCircle(reload, false, false);
        inflate(false);
        assertNull(mute.getBackground());
        move(false);
        assertSame(originalTop, reload.getBackground());
    }

    @Test
    @Config(shadows = PlayerButtonsIncluded.class)
    public void defaultTopDecorationReturnsWithoutTheBottomCircle() {
        Settings.PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.save(60);
        inflate(false);
        move(true);
        assertNull(mute.getBackground());
        assertCircle(reload, false, false);
        move(false);
        assertSame(originalTop, reload.getBackground());
        assertCircle(mute, false, false);
    }

    @Test
    @Config(shadows = PlayerButtonsIncluded.class)
    public void movedControlsUseDestinationOpacityAndPreservePaddingAcrossReinflation() {
        assertStyledMoves(false);
    }

    @Implements(value = PatchStatus.class, isInAndroidSdk = false)
    public static class PlayerButtonsIncluded {
        @Implementation
        protected static boolean PlayerButtons() {
            return true;
        }
    }

    @Test
    @Config(sdk = 34, shadows = PlayerButtonsIncluded.class)
    public void glassWrapsEachMovedActionOnceAndKeepsItsDrawableCallback() {
        Settings.GLASS_PLAYER_CONTROLS.save(true);
        assertStyledMoves(true);
    }

    private void assertStyledMoves(boolean glass) {
        Settings.PLAYER_TOP_BUTTONS_BACKGROUND.save(true);
        Settings.PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.save(60);
        inflate(false);
        move(true);
        assertCircle(reload, false, glass);
        assertCircle(mute, true, glass);
        inflate(false);
        assertCircle(reload, false, glass);
        assertCircle(mute, true, glass);
        move(false);
        assertCircle(reload, true, glass);
        assertCircle(mute, false, glass);
        move(true);
        assertCircle(reload, false, glass);
        assertCircle(mute, true, glass);
    }

    private void move(boolean swap) {
        Settings.OVERLAY_BUTTONS_ORDER.save(swap ? "mute_volume|reload" : "");
        OverlayButtonsLayout.refreshButtonOrder();
        assertSame(bottom.getChildAt(0), (swap ? reload : mute).getParent());
    }

    private static void assertCircle(ImageView button, boolean top, boolean glass) {
        Drawable background = button.getBackground();
        assertNotNull(background);
        if (glass) {
            DrawableWrapper wrapper = (DrawableWrapper) background;
            background = wrapper.getDrawable();
            assertSame(wrapper, background.getCallback());
        }
        Drawable fill = top ? ((LayerDrawable) background).getDrawable(0)
                : ((InsetDrawable) background).getDrawable();
        assertEquals(153, Color.alpha(((GradientDrawable) fill).getColor().getDefaultColor()));
        assertPaddingAndClick(button);
    }

    private static void assertPaddingAndClick(ImageView button) {
        assertEquals(5, button.getPaddingStart());
        assertEquals(6, button.getPaddingTop());
        assertEquals(7, button.getPaddingEnd());
        assertEquals(8, button.getPaddingBottom());
        boolean selected = button.isSelected();
        assertTrue(button.performClick());
        assertEquals(!selected, button.isSelected());
    }

    @Test
    @Config(shadows = PlayerButtonsIncluded.class)
    public void independentReinflationsPreserveOnlyTheLiveOwnersAndTheirClickHandlers() {
        Settings.PLAYER_TOP_BUTTONS_BACKGROUND.save(true);
        Settings.PLAYER_OTHER_OVERLAY_BACKGROUND_OPACITY.save(60);
        Settings.OVERLAY_BUTTONS_ORDER.save("mute_volume|reload");
        inflate(false);
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            activity.get().setContentView(player);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertSwapped();
            ImageView retainedReload = reload;
            ImageView retiredMute = mute;
            View retiredBottom = bottom;
            player.removeView(bottom);
            inflateBottom(false);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertSame(retainedReload, reload);
            assertFalse(retiredMute.isAttachedToWindow());
            assertSame(retiredMute, retiredBottom.findViewById(MUTE));
            assertNull(retiredBottom.findViewById(RELOAD_ID));
            assertSwapped();

            ImageView retainedMute = mute;
            View retiredTop = top;
            player.removeView(top);
            inflateTop();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertSame(retainedMute, mute);
            assertFalse(retainedReload.isAttachedToWindow());
            assertSame(retainedReload, retiredTop.findViewById(RELOAD_ID));
            assertNull(retiredTop.findViewById(MUTE));
            assertSwapped();

            // A second inflation before the first post runs must not resurrect the intermediate host.
            player.removeView(bottom);
            inflateBottom(false);
            ImageView superseded = mute;
            player.removeView(bottom);
            inflateBottom(false);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertFalse(superseded.isAttachedToWindow());
            assertSwapped();

            player.removeView(bottom);
            inflateBottom(true);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertSame(top, reload.getParent());
            assertSame(bottom.getChildAt(0), mute.getParent());
            assertEquals(3, top.getChildCount());
            player.removeView(bottom);
            inflateBottom(false);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertSwapped();
        }
    }

    private void assertSwapped() {
        assertEquals(1, count(player, MUTE));
        assertEquals(1, count(player, RELOAD_ID));
        assertEquals(1, count(player, PLACEHOLDER));
        assertSame(mute, top.findViewById(MUTE));
        assertSame(reload, bottom.findViewById(RELOAD_ID));
        assertSame(mute.getParent(), top.findViewById(PLACEHOLDER).getParent());
        assertEquals(View.VISIBLE, mute.getVisibility());
        assertEquals(View.VISIBLE, reload.getVisibility());
        assertTrue(mute.isAttachedToWindow());
        assertTrue(reload.isAttachedToWindow());
        assertCircle(mute, true, false);
        assertCircle(reload, false, false);
    }

    private static int count(View root, int id) {
        int result = root.getId() == id ? 1 : 0;
        if (root instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) result += count(group.getChildAt(i), id);
        }
        return result;
    }

    @Test
    public void legacyBottomOnlyOrderSurvivesUpgradeAndMatchesReadOnlyPreview() {
        Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.save(true);
        Settings.OVERLAY_BUTTONS_ORDER.save("mute_volume,copy_video_url");
        for (boolean tagged : new boolean[]{true, false}) {
            Settings.SPOOF_APP_VERSION_TARGET.save("20.05.46");
            Settings.SPOOF_APP_VERSION.save(!tagged);
            inflate(tagged);
            assertSame(top, reload.getParent());
            var buttons = (LinearLayout) bottom.getChildAt(0);
            assertSame(mute, buttons.getChildAt(0));
            assertEquals(PLACEHOLDER, buttons.getChildAt(1).getId());
            assertEquals(COPY, buttons.getChildAt(2).getId());
            var draft = new OverlayButtonOrderPreference.PendingOrder(List.of(RELOAD, COPY_VIDEO_URL, MUTE_VOLUME));
            assertTrue(draft.fixed);
            assertEquals(List.of(RELOAD), draft.visible(true));
            assertEquals(List.of(MUTE_VOLUME, COPY_VIDEO_URL), draft.visible(false));
            var preview = new OverlayButtonOrderPreference.Preview(context, draft, draft.fixed);
            View icon = preview.findViewWithTag(MUTE_VOLUME);
            assertSame(icon, ((LinearLayout) icon.getParent()).getChildAt(0));
            assertFalse(icon.performClick());
            assertFalse(draft.save());
            assertEquals("mute_volume,copy_video_url", Settings.OVERLAY_BUTTONS_ORDER.get());
        }
    }

    @Test
    public void legacyInitializationNeverReparentsAndModernInflationRestoresSavedRows() {
        Settings.OVERLAY_BUTTONS_ORDER.save("mute_volume|reload");
        Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.save(0);
        inflate(true);
        assertSame(top, reload.getParent());
        assertEquals(48, reload.getWidth());
        assertSame(bottom.getChildAt(0), mute.getParent());
        assertFalse(Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.isVisible());
        assertFalse(Settings.OVERLAY_BUTTONS_TOP_MAX_LANDSCAPE.isAvailable());
        assertTrue(Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.isVisible());

        Settings.RESTORE_OLD_PLAYER_BUTTONS.save(true);
        inflate(false);
        assertSame(top, reload.getParent());
        assertFalse(Settings.OVERLAY_BUTTONS_TOP_MAX_LANDSCAPE.isVisible());
        Settings.RESTORE_OLD_PLAYER_BUTTONS.save(false);
        inflate(false);
        assertTrue(Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.isVisible());
        assertSame(bottom.getChildAt(0), reload.getParent());
        assertSame(top, mute.getParent().getParent().getParent());
        assertEquals("mute_volume|reload", Settings.OVERLAY_BUTTONS_ORDER.get());
    }

    @Test
    public void versionSpoofAlsoKeepsNativeTopChainWhenTheHostUsesAModernBottomRow() {
        Settings.SPOOF_APP_VERSION_TARGET.save("20.05.46");
        Settings.SPOOF_APP_VERSION.save(true);
        Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.save(0);
        inflate(false);
        assertSame(top, reload.getParent());
        assertEquals(48, reload.getWidth());
        assertFalse(Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.isVisible());
        assertTrue(Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.isAvailable());
    }

    @Test
    @Config(instrumentedPackages = "app.morphe.extension.youtube.settings.YouTubeActivityHook")
    public void importedThinIconsKeepHiddenFullscreenAnchorAndMovedActionReachable() {
        Settings.SETTINGS_DISABLE_BOLD_ICONS.save(true);
        Settings.HIDE_PLAYER_FULLSCREEN_BUTTON.save(true);
        Settings.OVERLAY_BUTTONS_ORDER.save("mute_volume|reload");
        assertFalse(YouTubeActivityHook.useBoldIcons(true));
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            ImageView fullscreen = constrainedBottom(activity.get());
            float hiddenY = fullscreen.getTranslationY();
            assertTrue(hiddenY < 0);
            assertSame(fullscreen, PlayerPatch.hideFullscreenButton(fullscreen));
            assertEquals(hiddenY, fullscreen.getTranslationY(), 0f);
            settleBottom(256);
            assertEquals(60, fullscreen.getHeight());
            assertEquals(60, bottom.getHeight());
            TextView timestamp = player.findViewById(TIME);
            assertEquals(60, timestamp.getHeight());
            assertNativeText(timestamp, 120);
            assertSame(bottom.getChildAt(0), reload.getParent());
            assertRaised(player.findViewById(RESERVATION), player.findViewById(SEEK_BAR));
            assertTrue(reload.performClick());

            // The actual host wins even when a spoof selects the old style.
            Settings.RESTORE_OLD_PLAYER_BUTTONS.save(true);
            assertSame(fullscreen, PlayerPatch.hideFullscreenButton(fullscreen));
            player = new FrameLayout(context);
            inflateBottom(true);
            var legacy = new ImageView(context);
            player.addView(legacy);
            assertNull(PlayerPatch.hideFullscreenButton(legacy));
            assertEquals(View.GONE, legacy.getVisibility());
        }
    }

    @Test
    public void compactDraftProjectsFirstRaisedSlotFromEmptyAndWarnsOnlyForOverflow() {
        Settings.OVERLAY_BUTTONS_ORDER.save("reload,mute_volume|");
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            constrainedBottom(activity.get());
            settleBottom(256);
            assertEquals(0, bottom.getWidth());
            var draft = new OverlayButtonOrderPreference.PendingOrder(List.of(RELOAD, MUTE_VOLUME, COPY_VIDEO_URL));
            var preview = new OverlayButtonOrderPreference.Preview(context, draft, false);
            assertNull(preview.findViewWithTag(COPY_VIDEO_URL));
            assertTrue(preview.findViewWithTag(RELOAD).performClick());
            assertEquals(List.of(RELOAD), draft.visible(false));
            assertEquals(1, OverlayButtonsLayout.previewCapacity(context.getResources(), false, draft.visible(false)));
            assertFalse(hasWarning(preview));
            assertTrue(draft.save());
            OverlayButtonsLayout.refreshButtonOrder();
            settleBottom(256);
            assertEquals(48, bottom.getWidth());
            assertFalse(bottom.canScrollHorizontally(1));
            assertRaised(player.findViewById(RESERVATION), player.findViewById(SEEK_BAR));

            assertTrue(preview.findViewWithTag(MUTE_VOLUME).performClick());
            assertTrue(hasWarning(preview));
            assertTrue(draft.save());
            OverlayButtonsLayout.refreshButtonOrder();
            settleBottom(256);
            assertTrue(bottom.canScrollHorizontally(1));
            bottom.scrollTo(96, 0);
            assertEquals(bottom.getWidth(), mute.getRight() - bottom.getScrollX());
            assertTrue(mute.performClick());
            Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.save(0);
            OverlayButtonsLayout.refreshLimits();
            settleBottom(256);
            assertEquals(0, bottom.getWidth());
            assertEquals(0, player.findViewById(RESERVATION).getHeight());
            assertEquals(0, OverlayButtonsLayout.previewCapacity(context.getResources(), false, draft.visible(false)));
            Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.save(2);
            OverlayButtonsLayout.refreshLimits();
            settleBottom(384);
            preview.render();
            assertFalse(hasWarning(preview));
            assertEquals(96, bottom.getWidth());
            assertFalse(bottom.canScrollHorizontally(1));
        }
    }

    // Match the shipped exploder layout: both timestamps and the row match fullscreen's
    // vertical constraints. Native mute ends at the reservation, not at the scrolling row.
    private ImageView constrainedBottom(Activity activity) {
        player = new FrameLayout(context);
        inflateTop();
        ((RelativeLayout.LayoutParams) reload.getLayoutParams()).rightMargin = 0;
        inflateBottom(false);
        player.removeView(bottom);
        var host = new ConstraintLayout(context);
        player.addView(host, -1, -1);
        var fullscreen = new ImageView(context);
        fullscreen.setId(FULLSCREEN);
        var anchor = new ConstraintLayout.LayoutParams(60, 60);
        anchor.bottomToBottom = anchor.rightToRight = ConstraintLayout.LayoutParams.PARENT_ID;
        host.addView(fullscreen, anchor);
        var timestamps = new TextView(context);
        timestamps.setId(TIME);
        timestamps.setTextSize(10);
        timestamps.setText("1:23:45 / 12:34:56");
        timestamps.setSingleLine(true);
        timestamps.setMinWidth(120);
        var text = new ConstraintLayout.LayoutParams(-2, 0);
        text.leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID;
        text.leftMargin = 12;
        text.topToTop = text.bottomToBottom = FULLSCREEN;
        host.addView(timestamps, text);
        var bar = new View(context);
        bar.setId(SEEK_BAR);
        var seek = new ConstraintLayout.LayoutParams(-1, 8);
        seek.bottomToTop = FULLSCREEN;
        host.addView(bar, seek);
        var space = new Space(context);
        space.setId(RESERVATION);
        var band = new ConstraintLayout.LayoutParams(-2, -2);
        band.rightToLeft = band.bottomToTop = FULLSCREEN;
        host.addView(space, band);
        var nativeMute = new View(context);
        nativeMute.setId(NATIVE_MUTE);
        var nativeAction = new ConstraintLayout.LayoutParams(48, 48);
        nativeAction.rightToLeft = RESERVATION;
        nativeAction.bottomToBottom = FULLSCREEN;
        host.addView(nativeMute, nativeAction);
        var viewport = new ConstraintLayout.LayoutParams(-2, 0);
        viewport.rightToLeft = FULLSCREEN;
        viewport.topToTop = viewport.bottomToBottom = FULLSCREEN;
        host.addView(bottom, viewport);
        assertSame(fullscreen, PlayerPatch.hideFullscreenButton(fullscreen));
        activity.setContentView(player);
        PlayerControlsPatch.setFullscreenCloseButton(fullscreen);
        OverlayButtonsLayout.refreshButtonOrder();
        return fullscreen;
    }

    @Test
    public void bottomViewportClearsNativeAnchorsWithVisibleAndTranslatedFullscreen() {
        Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.save(true);
        Settings.OVERLAY_BUTTON_COPY_VIDEO_URL_TIMESTAMP.save(true);
        Settings.OVERLAY_BUTTON_LOOP_SEGMENT.save(true);
        Settings.OVERLAY_BUTTON_PLAY_ALL.save(true);
        Settings.OVERLAY_BUTTON_ALWAYS_REPEAT.save(true);
        Settings.OVERLAY_BUTTON_SPEED_DIALOG.save(true);
        Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.save(8);
        Settings.OVERLAY_BUTTONS_ORDER.save("|reload");
        for (boolean hidden : new boolean[]{false, true}) {
            Settings.HIDE_PLAYER_FULLSCREEN_BUTTON.save(hidden);
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                var fullscreen = new ImageView(context);
                fullscreen.setId(FULLSCREEN);
                var timestamp = new TextView(context);
                timestamp.setId(TIME);
                timestamp.setSingleLine(true);
                timestamp.setTextSize(10);
                timestamp.setText("1:23:45 / 12:34:56");
                timestamp.setMinWidth(120);
                timestamp.setVisibility(View.GONE);
                var nativeMute = new View(context);
                nativeMute.setId(NATIVE_MUTE);
                nativeMute.setVisibility(View.GONE);
                var reservation = new Space(context);
                reservation.setId(RESERVATION);
                var seekBar = new View(context);
                seekBar.setId(SEEK_BAR);
                // Like the shipped ConstraintLayout, measure wrap-content against the full width,
                // then place its right edge at fullscreen.left, with no constraint on its left.
                player = new FrameLayout(context) {
                    @Override
                    protected void onLayout(boolean changed, int left, int top, int right, int bottomEdge) {
                        super.onLayout(changed, left, top, right, bottomEdge);
                        int anchor = fullscreen.getLeft();
                        int nativeTop = getHeight() - 60;
                        fullscreen.layout(anchor, nativeTop, anchor + 60, nativeTop + 60);
                        timestamp.layout(12, nativeTop, 12 + timestamp.getMeasuredWidth(), nativeTop + 60);
                        seekBar.layout(0, nativeTop - 8, getWidth(), nativeTop);
                        reservation.layout(anchor - reservation.getMeasuredWidth(),
                                nativeTop - reservation.getMeasuredHeight(), anchor, nativeTop);
                        bottom.layout(anchor - bottom.getMeasuredWidth(), nativeTop, anchor, nativeTop + 60);
                        int muteEnd = reservation.getLeft();
                        nativeMute.layout(muteEnd - 48, nativeTop, muteEnd, nativeTop + 60);
                    }
                };
                player.addView(timestamp, -2, 60);
                player.addView(reservation, -2, -2);
                player.addView(seekBar, -1, 8);
                player.addView(nativeMute, 48, 60);
                inflateTop();
                ((RelativeLayout.LayoutParams) reload.getLayoutParams()).rightMargin = 0;
                inflateBottom(false);
                var strip = (LinearLayout) bottom.getChildAt(0);
                for (int i = 0; i < EXTRA.size(); i++) {
                    var button = new ImageView(context);
                    button.setId(FIRST_EXTRA + i);
                    prepare(button);
                    strip.addView(button, 48, 48);
                }
                player.addView(fullscreen, new FrameLayout.LayoutParams(60, 60, Gravity.RIGHT));
                assertSame(fullscreen, PlayerPatch.hideFullscreenButton(fullscreen));
                assertEquals(hidden, fullscreen.getTranslationY() < 0);
                activity.get().setContentView(player);
                PlayerControlsPatch.setFullscreenCloseButton(fullscreen);
                OverlayButtonsLayout.refreshButtonOrder();
                var build = new ArrayList<>(List.of(RELOAD, COPY_VIDEO_URL, MUTE_VOLUME));
                build.addAll(EXTRA);
                var draft = new OverlayButtonOrderPreference.PendingOrder(build);
                var preview = new OverlayButtonOrderPreference.Preview(context, draft, false);
                fitBottom(384, 6, preview);
                assertEquals(324, bottom.getRight());
                assertEquals(0f, bottom.getTranslationX(), 0f);
                fitBottom(444, 8, preview);
                timestamp.setVisibility(View.VISIBLE);
                nativeMute.setVisibility(View.VISIBLE);
                fitBottom(444, 4, preview);
                assertTrue(nativeMute.getLeft() >= timestamp.getRight());
                int naturalWidth = timestamp.getWidth();
                assertEquals(120, naturalWidth);
                fitBottom(256, 1, preview);
                assertNativeText(timestamp, naturalWidth);
                assertTrue(nativeMute.getLeft() >= timestamp.getRight());
                assertEquals(fullscreen.getLeft(), nativeMute.getRight());
                assertRaised(reservation, seekBar);
                nativeMute.setVisibility(View.GONE);
                fitBottom(208, 1, preview);
                assertNativeText(timestamp, naturalWidth);
                assertRaised(reservation, seekBar);
                nativeMute.setVisibility(View.VISIBLE);
                fitBottom(444, 4, preview);
                assertNativeText(timestamp, naturalWidth);
                assertEquals(0, reservation.getHeight());
                assertEquals(0f, bottom.getTranslationY(), 0f);
                assertEquals(0f, bottom.getTranslationX(), 0f);
                assertEquals(bottom.getLeft(), nativeMute.getRight());
                assertTrue(nativeMute.getLeft() >= timestamp.getRight());
            }
        }
    }

    private static void assertNativeText(TextView timestamp, int naturalWidth) {
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, timestamp.getLayoutParams().width);
        assertEquals(naturalWidth, timestamp.getWidth());
        assertEquals(1, timestamp.getLineCount());
        assertEquals(0, timestamp.getLayout().getEllipsisCount(0));
        assertEquals(timestamp.length(), timestamp.getLayout().getLineEnd(0));
        assertTrue(timestamp.getLayout().getLineWidth(0) <= timestamp.getWidth());
    }

    private void assertRaised(View reservation, View seekBar) {
        assertEquals(0, reservation.getWidth());
        assertTrue(reservation.getHeight() >= bottom.getHeight() + seekBar.getHeight());
        assertTrue(bottom.getY() >= reservation.getTop());
        assertTrue(bottom.getY() >= 0);
        assertTrue(bottom.getY() + bottom.getHeight() <= seekBar.getTop());
        assertEquals(player.getWidth(), bottom.getX() + bottom.getWidth(), 0f);
        var strip = (LinearLayout) bottom.getChildAt(0);
        var visible = new Rect();
        var last = strip.getChildAt(strip.getChildCount() - 1);
        assertTrue(last.getGlobalVisibleRect(visible));
        assertEquals(last.getWidth(), visible.width());
        assertEquals(last.getHeight(), visible.height());
        bottom.scrollTo(0, 0);
        assertTrue(reload.getGlobalVisibleRect(visible));
        assertEquals(reload.getWidth(), visible.width());
        assertEquals(reload.getHeight(), visible.height());
    }

    private void settleBottom(int width) {
        for (int pass = 0; pass < 5; pass++) {
            player.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(208, View.MeasureSpec.EXACTLY));
            player.layout(0, 0, width, 208);
            player.getViewTreeObserver().dispatchOnGlobalLayout();
            if (!player.getViewTreeObserver().dispatchOnPreDraw() && !player.isLayoutRequested()) break;
        }
    }

    private void fitBottom(int width, int capacity, OverlayButtonOrderPreference.Preview preview) {
        settleBottom(width);
        assertEquals(48 * capacity, bottom.getWidth());
        assertTrue(bottom.getLeft() >= player.getPaddingLeft());
        var strip = (LinearLayout) bottom.getChildAt(0);
        assertSame(reload, strip.getChildAt(0));
        assertEquals(384, strip.getWidth());
        bottom.scrollTo(0, 0);
        assertEquals(0, reload.getLeft() - bottom.getScrollX());
        assertEquals(capacity < 8, bottom.canScrollHorizontally(1));
        bottom.scrollTo(strip.getWidth(), 0);
        var last = strip.getChildAt(strip.getChildCount() - 1);
        assertEquals(bottom.getWidth(), last.getRight() - bottom.getScrollX());
        assertTrue(reload.performClick());
        assertTrue(last.performClick());
        preview.render();
        ArrayList<View> warnings = new ArrayList<>();
        preview.findViewsWithText(warnings, str("revanced_overlay_buttons_order_overflow", capacity),
                View.FIND_VIEWS_WITH_TEXT);
        assertEquals(capacity < 8, !warnings.isEmpty());
    }

    @Test
    public void warningUsesHostWidthAndMarginsEvenAtConfiguredCount() {
        Settings.OVERLAY_BUTTONS_ORDER.save("reload,mute_volume|");
        inflate(false);
        var viewport = (ScrollableOverlayButtonsContainer) reload.getParent().getParent();
        var pending = new OverlayButtonOrderPreference.PendingOrder(List.of(RELOAD, MUTE_VOLUME));
        var preview = new OverlayButtonOrderPreference.Preview(context, pending, false);
        // Native action takes 48px. Half the remaining 192px would fit two icons but not the margin.
        assertEquals(52, viewport.getWidth());
        assertTrue(viewport.canScrollHorizontally(1));
        assertTrue(hasWarning(preview));
        layout(248);
        preview.render();
        assertEquals(100, viewport.getWidth());
        assertFalse(viewport.canScrollHorizontally(1));
        assertFalse(hasWarning(preview));
    }

    private static boolean hasWarning(View preview) {
        ArrayList<View> matches = new ArrayList<>();
        preview.findViewsWithText(matches, str("revanced_overlay_buttons_order_overflow", 1),
                View.FIND_VIEWS_WITH_TEXT);
        return !matches.isEmpty();
    }

    @Test
    public void dragAndSearchRestoreExistingZeroWidthRowsOnlyOnRelease() {
        Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.save(0);
        Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.save(0);
        inflate(false);
        var viewport = (ScrollableOverlayButtonsContainer) reload.getParent().getParent();
        assertEquals(0, viewport.getWidth());
        assertEquals(0, bottom.getWidth());
        var fragment = new CountingFragment();
        AbstractPreferenceFragment.instance = new WeakReference<>(fragment);

        SliderPreference topLimit = new SliderPreference(context);
        topLimit.setKey(Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.key);
        topLimit.setTitle("Top");
        var slider = findSlider(topLimit.getView(null, new FrameLayout(context)));
        assertNotNull(slider);
        drag(slider, fragment, 0);
        assertEquals(48 + 4, viewport.getWidth());
        assertEquals(0, bottom.getWidth());

        // Search recycles its SeekBar for a different preference.
        SliderPreference bottomLimit = new SliderPreference(context);
        bottomLimit.setKey(Settings.OVERLAY_BUTTONS_MAX_PORTRAIT.key);
        var search = new SliderPreference.SliderSeekBar(context);
        var min = new TextView(context);
        var max = new TextView(context);
        var value = new TextView(context);
        topLimit.bindInlineSlider(search, min, max, value);
        bottomLimit.bindInlineSlider(search, min, max, value);
        drag(search, fragment, 1);
        assertEquals(48, bottom.getWidth());
        assertEquals(52, viewport.getWidth());
        search.setKeyProgressIncrement(search.getMax());
        search.onKeyDown(KeyEvent.KEYCODE_DPAD_LEFT, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_LEFT));
        assertEquals(3, fragment.commits);
        layout(240);
        assertEquals(0, bottom.getWidth());
    }

    private void drag(SliderPreference.SliderSeekBar slider, CountingFragment fragment, int previous) {
        slider.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(64, View.MeasureSpec.EXACTLY));
        slider.layout(0, 0, 400, 64);
        touch(slider, MotionEvent.ACTION_DOWN, 2);
        touch(slider, MotionEvent.ACTION_MOVE, 120);
        touch(slider, MotionEvent.ACTION_MOVE, 210);
        assertEquals(previous, fragment.commits);
        assertFalse(player.isLayoutRequested());
        touch(slider, MotionEvent.ACTION_UP, 210);
        assertEquals(previous + 1, fragment.commits);
        assertTrue(player.isLayoutRequested());
        layout(240);
    }

    private static void touch(View view, int action, float x) {
        MotionEvent event = MotionEvent.obtain(0, (long) x, action, x, 32, 0);
        view.onTouchEvent(event);
        event.recycle();
    }

    private static SliderPreference.SliderSeekBar findSlider(View view) {
        if (view instanceof SliderPreference.SliderSeekBar slider) return slider;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                var slider = findSlider(group.getChildAt(i));
                if (slider != null) return slider;
            }
        }
        return null;
    }

    public static class CountingFragment extends YouTubePreferenceFragment {
        int commits;

        @Override
        protected void onSettingChanged(Setting<?> setting) {
            commits++;
            super.onSettingChanged(setting);
        }
    }
}
