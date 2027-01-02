/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-25.
 * Modified by lavin33, 2026-12-19.
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.FeedVideoActionsPatch.VideoCard;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.VideoInformation;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WatchLaterBadgePlacementTest {
    private static final int AUDIO_TOGGLE_ID = 0x7f0b0001;
    private static final int CAPTION_TOGGLE_ID = 0x7f0b0002;
    private static final String VIDEO_ID = "AbCd-_01234";

    private Activity activity;
    private FrameLayout window;
    private Host root;
    private View menu;
    private VideoCard card;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.applicationInfo.flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        info.versionName = "21.45.90";
        shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(withInlineButtonIds(app));
        Settings.RYD_ENABLED.save(false);
        Settings.FEED_WATCH_LATER_BUTTON.save(true);

        // The buttons of the inline player only count while they are shown, which needs a window.
        window = new FixedLayout(app);
        activity = Robolectric.buildActivity(Activity.class).setup().visible().get();
        activity.setContentView(window);
        root = new Host(app);
        window.addView(root, new FrameLayout.LayoutParams(400, 600));
        root.layout(0, 0, 400, 600);
        menu = new View(app);
        menu.setContentDescription("Menu for First video");
        mount(root, menu, 350, 500, 390, 540);
        card = new VideoCard();
    }

    @After
    public void clearInlinePlayback() {
        PlayerType.setFromString("NONE");
        VideoInformation.setPlayerResponseVideoId("", false);
        cardVideoIds().remove(root);
    }

    @Test
    public void staysInTheCornerWhenTheInlinePlayerShowsNoMuteOrCaptionsButtons() {
        playInline();
        // The layout of the inline player holds both buttons, which stay gone where the app shows none.
        ImageView audio = mountInlineButton(AUDIO_TOGGLE_ID, 340, 12, View.GONE);
        mountInlineButton(CAPTION_TOGGLE_ID, 340, 60, View.GONE);

        assertEquals(0, card.badge.inlineOffset(root));

        audio.setVisibility(View.VISIBLE);
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(-48, card.badge.inlineOffset(root));
    }

    @Test
    public void staysInTheCornerWhenNoInlineControlsAreInflatedAtAll() {
        playInline();

        assertEquals(0, card.badge.inlineOffset(root));
    }

    @Test
    public void movesAwayFromTheMuteAndCaptionsButtonsWhereTheInlinePlayerShowsThem() {
        playInline();
        mountInlineButton(AUDIO_TOGGLE_ID, 340, 12, View.VISIBLE);
        mountInlineButton(CAPTION_TOGGLE_ID, 340, 60, View.VISIBLE);

        assertEquals(-48, card.badge.inlineOffset(root));

        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        assertEquals(48, card.badge.inlineOffset(root));
    }

    @Test
    public void movesForTheCaptionsButtonAloneButNotForButtonsOfOtherPlayers() {
        playInline();
        mountInlineButton(AUDIO_TOGGLE_ID, 340, 612, View.VISIBLE);
        assertEquals(0, card.badge.inlineOffset(root));

        mountInlineButton(CAPTION_TOGGLE_ID, 340, 60, View.VISIBLE);
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(-48, card.badge.inlineOffset(root));
    }

    @Test
    public void followsTheButtonsWhichAppearAfterTheCardStartedToPlay() {
        playInline();
        assertEquals(0, card.badge.inlineOffset(root));
        root.invalidations = 0;

        ImageView audio = mountInlineButton(AUDIO_TOGGLE_ID, 340, 12, View.VISIBLE);
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(1, root.invalidations);
        assertEquals(-48, card.badge.inlineOffset(root));

        root.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(1, root.invalidations);

        audio.setVisibility(View.GONE);
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        assertEquals(2, root.invalidations);
        assertEquals(0, card.badge.inlineOffset(root));
    }

    @Test
    public void hidesDuringInlinePlaybackWithoutGlassAndReturnsWhenItStops() {
        ImageView image = new ImageView(root.getContext());
        mount(root, image, 0, 0, 400, 225);
        card.bind(root, menu, true);
        assertDrawnAt(358, 10, 392, 44);

        playInline();
        root.invalidate();
        assertTrue(renderedBounds().isEmpty());

        PlayerType.setFromString("NONE");
        root.invalidate();
        assertDrawnAt(358, 10, 392, 44);
    }

    @Test
    public void stopsFollowingTheLayoutOnceTheCardStopsPlaying() {
        playInline();
        card.badge.inlineOffset(root);
        card.badge.releaseGlass();
        root.invalidations = 0;

        mountInlineButton(AUDIO_TOGGLE_ID, 340, 12, View.VISIBLE);
        root.getViewTreeObserver().dispatchOnGlobalLayout();

        assertEquals(0, root.invalidations);
    }

    @Test
    public void usesTheInsetImageRatherThanTheOuterDurationHostEvenWithRydOff() {
        Host durationHost = new Host(root.getContext(), "8:58");
        mount(root, durationHost, 0, 0, 400, 225);
        mount(durationHost, new ImageView(root.getContext()), 12, 6, 388, 218);

        card.bind(root, menu, true);

        Rect drawn = assertDrawnAt(346, 16, 380, 50);
        assertTrue(card.isBadgeHit(root, drawn.centerX(), drawn.centerY()));
        assertTrue(card.isBadgeHit(root, drawn.right + 8, drawn.centerY()));
        assertFalse(card.isBadgeHit(root, drawn.right + 9, drawn.centerY()));
        assertFalse(card.isBadgeHit(root, drawn.centerX(), drawn.top - 9));
    }

    @Test
    public void retainsAMountedFrameAcrossClippingButNotAcrossRecyclingOfTheSameMenuView() {
        ImageView image = new ImageView(root.getContext());
        mount(root, image, 12, 6, 388, 218);
        card.bind(root, menu, true);
        Rect drawn = assertDrawnAt(346, 16, 380, 50);

        root.removeView(image);
        mount(root, new Host(root.getContext(), "Text above the thumbnail"), 0, 0, 200, 20);
        card.bind(root, menu, true);
        assertDrawnAt(346, 16, 380, 50);
        assertTrue(card.isBadgeHit(root, drawn.centerX(), drawn.centerY()));

        menu.setContentDescription("Menu for Second video");
        card.bind(root, menu, true);
        assertTrue(renderedBounds().isEmpty());
        assertFalse(card.isBadgeHit(root, drawn.centerX(), drawn.centerY()));

        mount(root, image, 8, 12, 390, 227);
        card.bind(root, menu, true);
        Rect remounted = assertDrawnAt(348, 22, 382, 56);
        assertTrue(card.isBadgeHit(root, remounted.centerX(), remounted.centerY()));
    }

    @Test
    public void retainsTheFullBleedGeometryAndMirrorsAnInsetFrameInRtl() {
        ImageView image = new ImageView(root.getContext());
        mount(root, image, 0, 0, 400, 225);
        card.bind(root, menu, true);
        assertDrawnAt(358, 10, 392, 44);

        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        image.layout(12, 6, 388, 218);
        card.bind(root, menu, true);

        Rect drawn = assertDrawnAt(20, 16, 54, 50);
        assertTrue(card.isBadgeHit(root, drawn.centerX(), drawn.centerY()));
        assertFalse(card.isBadgeHit(root, 375, drawn.centerY()));
    }

    @Implements(value = FeedVideoActionsPatch.class, isInAndroidSdk = false)
    public static class PatchedWatchLater {
        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }
    }

    @Test
    @Config(shadows = PatchedWatchLater.class)
    public void watchLaterRejectsARebindBetweenPressAndRelease() {
        var commands = new ArrayList<byte[]>();
        CommandRouterPatch.CommandRouter router = (payload, context) -> commands.add(payload);
        CommandRouterPatch.setCommandRouter(router, activity);
        Map<String, String> titles = ReflectionHelpers.getStaticField(FeedVideoCardsPatch.class, "textVideoIds");
        String next = "Zyxwv987654";
        titles.put("First video", VIDEO_ID);
        titles.put("Second video", next);
        root.setContentDescription("First video - play video");
        cardVideoIds().put(root, VIDEO_ID);
        mount(root, new ImageView(root.getContext()), 0, 0, 400, 225);
        card.bind(root, menu, true);
        Map<ViewGroup, VideoCard> cards = ReflectionHelpers.getStaticField(FeedVideoActionsPatch.class, "cards");
        cards.put(root, card);
        try {
            touchBadge(MotionEvent.ACTION_DOWN);
            root.setContentDescription("Second video - play video");
            cardVideoIds().put(root, next);
            touchBadge(MotionEvent.ACTION_UP);
            assertTrue(commands.isEmpty());

            touchBadge(MotionEvent.ACTION_DOWN);
            touchBadge(MotionEvent.ACTION_UP);
            assertEquals(1, commands.size());
        } finally {
            cards.remove(root);
            titles.remove("First video");
            titles.remove("Second video");
            card.removeBadge(root);
            java.lang.ref.Reference.reachabilityFence(router);
        }
    }

    private void touchBadge(int action) {
        var bounds = card.badge.getBounds();
        MotionEvent event = MotionEvent.obtain(0, 10, action, bounds.centerX(), bounds.centerY(), 0);
        try {
            assertTrue(FeedVideoActionsPatch.onComponentHostTouch(root, event));
        } finally {
            event.recycle();
        }
    }

    @Test
    public void localizedLiveBadgeIdentifiesTheFirstVideoBeforeLearningMenuDescriptions() {
        for (String text : List.of("قائم", "\u200Fمباشر", "بث مباشر", "LIVE")) {
            Host badge = new Host(root.getContext(), text);
            mount(root, badge, 314, 182, 394, 218);
            assertTrue(text, FeedVideoCardsPatch.isVideoBadgeText(text));
            assertTrue(text, hasBadge());
            badge.layout(314, 256, 394, 290);
            assertFalse(text, hasBadge());
            root.removeView(badge);
        }
        mount(root, new Host(root.getContext(), "قائمة تشغيل"), 300, 182, 394, 218);
        assertFalse(hasBadge());
    }

    private boolean hasBadge() {
        return ReflectionHelpers.callStaticMethod(FeedVideoActionsPatch.class, "hasVideoBadge",
                ReflectionHelpers.ClassParameter.from(ComponentHost.class, root));
    }

    private Rect assertDrawnAt(int left, int top, int right, int bottom) {
        Rect drawn = renderedBounds();
        assertEquals(new Rect(left, top, right, bottom), drawn);
        return drawn;
    }

    private Rect renderedBounds() {
        View overlay = ReflectionHelpers.getField(root.getOverlay(), "mOverlayViewGroup");
        Bitmap bitmap = Bitmap.createBitmap(root.getWidth(), root.getHeight(), Bitmap.Config.ARGB_8888);
        try {
            overlay.draw(new Canvas(bitmap));
            Rect bounds = new Rect();
            for (int y = 0; y < bitmap.getHeight(); y++) {
                for (int x = 0; x < bitmap.getWidth(); x++) {
                    if (Color.alpha(bitmap.getPixel(x, y)) != 0) {
                        bounds.union(x, y, x + 1, y + 1);
                    }
                }
            }
            return bounds;
        } finally {
            bitmap.recycle();
        }
    }

    private void playInline() {
        cardVideoIds().put(root, VIDEO_ID);
        VideoInformation.setPlayerResponseVideoId(VIDEO_ID, false);
        PlayerType.setFromString("INLINE_MINIMAL");
    }

    /** The inline player is not a child of the card: its buttons are on the window, over the card. */
    private ImageView mountInlineButton(int id, int left, int top, int visibility) {
        ImageView button = new ImageView(window.getContext());
        button.setId(id);
        window.addView(button, new FrameLayout.LayoutParams(40, 40));
        button.layout(left, top, left + 40, top + 40);
        button.setVisibility(visibility);
        return button;
    }

    private static Map<ComponentHost, String> cardVideoIds() {
        return ReflectionHelpers.getStaticField(FeedVideoCardsPatch.class, "cardVideoIds");
    }

    private static Context withInlineButtonIds(Context base) {
        Resources resources = new Resources(base.getResources().getAssets(),
                base.getResources().getDisplayMetrics(), base.getResources().getConfiguration()) {
            @Override
            public int getIdentifier(String name, String type, String packageName) {
                return switch (name) {
                    case "audio_toggle" -> AUDIO_TOGGLE_ID;
                    case "caption_toggle" -> CAPTION_TOGGLE_ID;
                    default -> super.getIdentifier(name, type, packageName);
                };
            }
        };
        return new ContextWrapper(base) {
            @Override
            public Resources getResources() {
                return resources;
            }
        };
    }

    private static void mount(ViewGroup parent, View child, int left, int top, int right, int bottom) {
        parent.addView(child, new ViewGroup.LayoutParams(right - left, bottom - top));
        child.layout(left, top, right, bottom);
    }

    /** Keeps the bounds which the test lays out. */
    private static final class FixedLayout extends FrameLayout {
        FixedLayout(Context context) {
            super(context);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        }
    }

    private static final class Host extends ComponentHost {
        private final List<CharSequence> text;
        int invalidations;

        Host(Context context, CharSequence... text) {
            super(context);
            this.text = List.of(text);
        }

        @Override
        public void invalidate() {
            invalidations++;
            super.invalidate();
        }

        @Override
        public TextContent getTextContent() {
            return () -> text;
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        }
    }
}
