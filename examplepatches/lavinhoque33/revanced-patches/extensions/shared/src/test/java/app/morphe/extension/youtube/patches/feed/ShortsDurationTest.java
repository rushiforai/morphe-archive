/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Copyright (C) 2026 lavin33
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.feed;

import static app.morphe.extension.youtube.patches.utils.ProtoNode.concat;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeMessage;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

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
import org.robolectric.util.ReflectionHelpers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.components.ShortsElements;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeShortsDurationTest;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.patches.utils.requests.ChannelSearchVideoDetailsRequest;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "en-w480dp-h640dp-mdpi")
public class ShortsDurationTest {
    private static final String FIRST = "NWItxGY5NNk";
    private static final String SECOND = "Vpg9yizPP_g";
    private ShortsElements elements;

    @Before
    public void setup() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        elements = new ShortsElements();
    }

    private void register(byte[]... data) {
        var root = ProtoNode.parse(concat(data));
        elements.register(root, ProtoNode.textNodes(root));
    }

    private static byte[] model(String id, String title, byte[]... extras) throws IOException {
        return concat(encodeString(1, "https://i.ytimg.com/vi/" + id + "/oardefault.jpg"),
                encodeMessage(22, encodeMessage(1, encodeString(1, title))), concat(extras));
    }

    private static byte[] cell(String id, String title, String duration) throws IOException {
        return encodeMessage(519005951, encodeMessage(17, model(id, title, encodeString(9, duration))));
    }

    private static byte[] shelfItem(String id, String thumbnailId, String title, String duration) throws IOException {
        byte[] image = encodeMessage(24, encodeMessage(1036, encodeMessage(1, encodeMessage(1,
                encodeString(1, "https://i.ytimg.com/vi/" + thumbnailId + "/oardefault.jpg")))));
        byte[] command = encodeMessage(6, encodeMessage(169495254, encodeMessage(139608561,
                encodeMessage(5, encodeMessage(1, encodeString(1, "https://i.ytimg.com/vi/" + SECOND + "/hq.jpg"))))));
        return encodeMessage(30, concat(encodeString(1, "shorts-shelf-item-" + id),
                encodeString(4, title + " accessible"), command,
                encodeMessage(22, encodeMessage(1, encodeString(1, title))), image, encodeString(9, duration)));
    }

    @Test
    public void watchCarouselScopesRepeatedItemsToTheirOwnKeysAndContentImages() throws IOException {
        byte[] shelf = encodeMessage(1, encodeMessage(168777401, encodeMessage(5, encodeMessage(315733268, concat(
                shelfItem(FIRST, FIRST, "First short", "0:34"), shelfItem(SECOND, SECOND, "Next short", "0:49"),
                shelfItem(FIRST, SECOND, "Wrong thumbnail", "0:23"))))));
        var parsed = ProtoNode.parse(shelf);
        var items = elements.register(parsed, ProtoNode.textNodes(parsed));
        assertEquals(List.of(FIRST, SECOND), items.stream().map(ShortsElements.Item::id).toList());
        assertEquals(FIRST, elements.match("First short accessible"));
        assertEquals(SECOND, elements.match("Next short"));
        assertNull(elements.match("Wrong thumbnail"));
        assertEquals("0:34", elements.duration(FIRST));
        assertEquals("0:49", elements.duration(SECOND));

        FrameLayout host = new FrameLayout(RuntimeEnvironment.getApplication());
        host.layout(0, 0, 170, 270);
        host.setClipToOutline(true);
        FrameLayout clip = new FrameLayout(host.getContext());
        host.addView(clip);
        clip.layout(5, 6, 165, 266);
        clip.setClipToOutline(true);
        ImageView thumbnail = new ImageView(host.getContext());
        clip.addView(thumbnail);
        thumbnail.layout(6, 5, 154, 251);
        TextView text = label(clip, "First short", 14, 189);
        var cards = new ShortsCardLayout(host, elements, null, null).cards;
        assertEquals(1, cards.size());
        assertEquals(new Rect(11, 11, 159, 257), cards.get(0).image);
        assertEquals(FIRST, cards.get(0).videoId);
        assertEquals(195, cards.get(0).titleTop);
        text.setText("Next short");
        assertEquals(SECOND, new ShortsCardLayout(host, elements, null, null).cards.get(0).videoId);
    }

    @Test
    public void mixedShelfKeepsEachDurationWithItsOwnVideoAndRejectsAmbiguousTitles() throws IOException {
        register(cell(FIRST, "Same title", "0:45"), encodeMessage(518308277,
                model(SECOND, "Same title", encodeString(4, "Specific label"),
                        encodeString(8, "3:00"), encodeString(9, "3:00"))));
        assertNull(elements.match("Same title"));
        assertEquals(SECOND, elements.match("Specific label\uFEFF"));
        assertEquals("0:45", elements.duration(FIRST));
        assertEquals("3:00", elements.duration(SECOND));
        register(cell(FIRST, "Edited title", "1.2M views"));
        assertEquals("0:45", elements.duration(FIRST));
    }

    @Test
    public void ambiguousTimesTitlesAndOtherModelsAreNotDurations() throws IOException {
        register(encodeMessage(518308277, model(FIRST, "1:23", encodeString(8, "3:01"))),
                encodeMessage(518308277, model(SECOND, "Title", encodeString(8, "0:45"), encodeString(9, "0:46"))));
        assertNull(elements.duration(FIRST));
        assertNull(elements.duration(SECOND));
        register(encodeMessage(8179, model(FIRST, "Not a Short", encodeString(8, "1:02"))),
                encodeMessage(518308277, model(SECOND, "Stream", encodeString(8, "1:02"),
                        encodeMessage(1128, ProtoNode.encode(output -> output.writeInt32(3, 2))))));
        assertNull(elements.match("Not a Short"));
        assertNull(elements.match("Stream"));
        assertNull(elements.duration(SECOND));
    }

    @Test
    public void stockTimerOnlySuppressesItsOwnColumnAndRecycledTitleDropsOldId() throws IOException {
        register(cell(FIRST, "First video", "1:23"), cell(SECOND, "1:23", "2:56"));
        FrameLayout row = new FrameLayout(RuntimeEnvironment.getApplication());
        row.layout(0, 0, 320, 260);
        for (int x : new int[]{0, 160}) {
            ImageView image = new ImageView(row.getContext());
            row.addView(image);
            image.layout(x, 0, x + 150, 260);
        }
        label(row, "First video", 8, 205);
        label(row, "1:23", 102, 172).layout(102, 172, 145, 192);
        TextView second = label(row, "1:23", 168, 193);
        var cards = new ShortsCardLayout(row, elements, null, null).cards;
        assertTrue(cards.get(0).blocked);
        assertEquals(FIRST, cards.get(0).videoId);
        assertFalse(cards.get(1).blocked);
        assertEquals(SECOND, cards.get(1).videoId);
        assertEquals(193, cards.get(1).titleTop);
        second.setText("Unrelated card");
        assertNull(new ShortsCardLayout(row, elements, null, null).cards.get(1).videoId);
    }

    @Test
    public void nativeDuplicateClockTitlesRequireTheWholeRowToResolveColumns() throws IOException {
        byte[] shelf = concat(cell(FIRST, "1:23", "0:11"), cell(SECOND, "1:23", "0:36"));
        var root = ProtoNode.parse(shelf);
        var model = elements.register(root, ProtoNode.textNodes(root));
        assertNull(elements.match("1:23"));
        var row = new FrameLayout(RuntimeEnvironment.getApplication());
        row.layout(0, 0, 320, 260);
        for (int x : new int[]{0, 160}) {
            ImageView image = new ImageView(row.getContext());
            image.setImageDrawable(new ColorDrawable(0xff334455 + x));
            row.addView(image);
            image.layout(x, 0, x + 150, 260);
            label(row, "1:23", x + 8, 205);
        }
        var cards = new ShortsCardLayout(row, elements, model, null).cards;
        assertFalse(cards.get(0).blocked);
        assertFalse(cards.get(1).blocked);
        assertEquals(FIRST, cards.get(0).videoId);
        assertEquals(SECOND, cards.get(1).videoId);
        row.removeViews(0, 2);
        assertNull(new ShortsCardLayout(row, elements, model, null).cards.get(0).videoId);
    }

    private static void advance(long milliseconds) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(milliseconds, TimeUnit.MILLISECONDS);
    }

    private static final class Shelf extends ComponentHost {
        String title = "Not mounted";
        int scans;

        Shelf(Activity activity) {
            super(activity);
            ImageView image = new ImageView(activity);
            image.setImageDrawable(new ColorDrawable(0xff334455));
            addView(image);
        }

        @Override
        public TextContent getTextContent() {
            scans++;
            return () -> List.of(title);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            getChildAt(0).layout(0, 0, 130, 200);
        }
    }

    @Test
    public void unresolvedNarrowShelfStopsPollingButAnotherBindingCanMountLater() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var root = new Shelf(activity.get());
            activity.get().setContentView(root, new FrameLayout.LayoutParams(130, 200));
            advance(40);
            root.layout(0, 0, 130, 200);
            ShortsDurationPatch.layout(root, true);
            advance(2000);
            int settled = root.scans;
            assertTrue(settled > 1);
            advance(3000);
            assertEquals(settled, root.scans);
            assertFalse(ShortsDurationPatch.hasBadges(root));

            byte[] mounted = cell("AqWdMv93Q1g", "Mounted after rebind", "1:17");
            var parsed = ProtoNode.parse(mounted);
            ShortsDurationPatch.elements().register(parsed, ProtoNode.textNodes(parsed));
            ShortsDurationPatch.onRebind(root);
            ShortsDurationPatch.layout(root, true);
            root.title = "Mounted after rebind";
            advance(550);
            assertTrue(ShortsDurationPatch.hasBadges(root));
            ShortsDurationPatch.layout(root, false);
        }
    }

    @Implements(value = ShortsDurationPatch.class, isInAndroidSdk = false)
    public static class Included {
        private static ShortsElements mounted;

        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }

        @Implementation
        protected static ShortsElements elements() {
            return mounted;
        }
    }

    @Implements(value = ChannelSearchVideoDetailsRequest.class, isInAndroidSdk = false)
    public static class Lookup {
        private static final List<String> sent = new ArrayList<>();
        private static final List<Runnable> queue = new ArrayList<>();

        @Implementation
        protected static long getLengthSeconds(String id) {
            return sent.contains(id) ? 37L : 0L;
        }

        @Implementation
        protected static void fetch(Collection<String> ids, BooleanSupplier cancelled,
                                    ChannelSearchVideoDetailsRequest.Callback callback) {
            queue.add(() -> {
                if (!cancelled.getAsBoolean()) sent.addAll(ids);
                callback.onProgress(true);
            });
        }

        static void dispatch() throws Exception {
            var task = new FutureTask<Void>(queue.remove(0), null);
            new Thread(task).start();
            task.get(5, TimeUnit.SECONDS);
        }
    }

    private static final String KEPT = "F1QxuU7j8hs";

    private static final class Tile extends ComponentHost {
        final ImageView image;
        String title;

        Tile(Activity activity, String title) {
            super(activity);
            this.title = title;
            image = new ImageView(activity);
            image.setImageDrawable(new ColorDrawable(0xff334455));
            addView(image);
        }

        ComponentHost lower;

        @Override public TextContent getTextContent() {
            return () -> lower == null ? List.of(title) : List.of();
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            for (int i = 0; i < getChildCount(); i++) {
                if (getChildAt(i) instanceof ImageView leaf) leaf.layout(0, 0, 150, 260);
                else if (getChildAt(i) == lower) lower.layout(5, 198, 145, 256);
            }
        }

        void mount() {
            FeedVideoCardsPatch.onComponentHostLayout(this);
        }
    }

    private static final class LithoShelf extends ComponentHost {
        final Tile left;
        final Tile right;
        int scans;
        String aggregate = "";
        int titleCount;
        boolean swapped;

        LithoShelf(Activity activity) {
            super(activity);
            addView(left = new Tile(activity, "First Short"));
            addView(right = new Tile(activity, "Kept Short"));
        }

        @Override public TextContent getTextContent() {
            scans++;
            return () -> switch (titleCount) {
                case 1 -> List.of(aggregate);
                case 2 -> List.of(aggregate, aggregate);
                default -> List.of();
            };
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            placeTiles();
        }

        void placeTiles() {
            left.layout(swapped ? 160 : 0, 0, swapped ? 310 : 150, 260);
            right.layout(swapped ? 0 : 160, 0, swapped ? 150 : 310, 260);
        }

        // ViewOverlay insertion order is independent of physical order after a partial mount.
        Map<Integer, String> pillsByRightEdge() {
            class Capture extends Canvas {
                final Map<Integer, String> drawn = new TreeMap<>();
                final RectF pill = new RectF();

                @Override public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
                    pill.set(rect);
                }

                @Override public void drawText(String text, float x, float y, Paint paint) {
                    assertEquals(pill.centerX(), x, 0f);
                    assertNull(drawn.put(Math.round(pill.right), text));
                }
            }
            var canvas = new Capture();
            draw(canvas);
            return canvas.drawn;
        }

        List<String> durations() {
            return List.copyOf(pillsByRightEdge().values());
        }
    }

    private LithoShelf mountedShelf(Activity activity, String first, String next, String kept) throws IOException {
        Included.mounted = elements;
        Lookup.queue.clear();
        Lookup.sent.clear();
        register(cell(FIRST, "First Short", first), cell(SECOND, "Next Short", next), cell(KEPT, "Kept Short", kept));
        return attachShelf(activity, new LithoShelf(activity));
    }

    private static LithoShelf attachShelf(Activity activity, LithoShelf row) {
        var content = new FrameLayout(activity);
        content.addView(row, new FrameLayout.LayoutParams(310, 260));
        activity.setContentView(content);
        View decor = activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 480, 640);
        advance(40);
        Object window = ReflectionHelpers.getField(decor, "mAttachInfo");
        ReflectionHelpers.setField(window, "mWindowVisibility", View.VISIBLE);
        row.left.mount();
        advance(20);
        return row;
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void attachedLithoReplacementHidesOldPillBeforeThePostedBind() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "0:17", "0:49", "0:58");
            assertEquals(List.of("0:17", "0:58"), row.durations());
            row.left.title = "Next Short";
            row.left.image.setImageDrawable(new ColorDrawable(0xff223344));
            row.left.mount();
            assertEquals(List.of("0:58"), row.durations());
            advance(60);
            assertEquals(List.of("0:49", "0:58"), row.durations());
            row.left.mount();
            assertEquals(List.of("0:49", "0:58"), row.durations());
            advance(60);
            int scans = row.scans;
            for (int i = 0; i < 5; i++) assertEquals(List.of("0:49", "0:58"), row.durations());
            assertEquals(scans, row.scans);
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void attachedLithoReplacementRevokesTheQueuedWorkerBeforeThePostedBind() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "", "", "0:58");
            advance(310);
            assertEquals(1, Lookup.queue.size());
            row.left.title = "Next Short";
            row.left.image.setImageDrawable(new ColorDrawable(0xff223344));
            row.left.mount();
            Lookup.dispatch();
            assertTrue(Lookup.sent.isEmpty());
            assertEquals(List.of("0:58"), row.durations());
            advance(350);
            assertEquals(1, Lookup.queue.size());
            row.right.mount();
            Lookup.dispatch();
            advance(500);
            assertEquals(List.of(SECOND), Lookup.sent);
            assertEquals(List.of("0:37", "0:58"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void splitLithoMountWaitsForBothHalvesWithoutRestartingTheOtherDwell() throws Exception {
        for (boolean imageFirst : new boolean[] {true, false}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                var row = mountedShelf(activity.get(), "0:17", "0:49", "");
                assertEquals(List.of("0:17"), row.durations());
                advance(190);
                if (imageFirst) {
                    // An opaque reload under A cannot stand in for B. This positive image-first case
                    // has independent stock ownership, unlike the pending-reload cases below.
                    var incoming = new BitmapDrawable(row.getResources(),
                            Bitmap.createBitmap(12, 16, Bitmap.Config.ARGB_8888));
                    ShortsImageProof.onLithoDelivered(selected(SECOND), incoming);
                    deliverLitho(row.left, incoming);
                } else row.left.title = "Next Short";
                row.left.mount();
                assertTrue(row.durations().isEmpty());
                advance(60);
                assertTrue(row.durations().isEmpty());
                row.right.mount();
                advance(80);
                assertEquals(1, Lookup.queue.size());
                Lookup.dispatch();
                advance(600);
                assertEquals(List.of(KEPT), Lookup.sent);
                assertEquals(List.of("0:37"), row.durations());
                if (imageFirst) row.left.title = "Next Short";
                else row.left.image.setImageDrawable(new ColorDrawable(0xff223344));
                row.left.mount();
                assertEquals(List.of("0:37"), row.durations());
                advance(100);
                assertEquals(List.of("0:49", "0:37"), row.durations());
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void missingLithoLeafOrConflictingLabelHidesOnlyItsOwnTile() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "0:17", "0:49", "0:58");
            Tile tile = row.left;
            var original = tile.image.getDrawable();
            for (int change = 0; change < 5; change++) {
                assertEquals(List.of("0:17", "0:58"), row.durations());
                switch (change) {
                    case 0 -> tile.title = "Unmapped label";
                    case 1 -> tile.image.setContentDescription("Next Short");
                    case 2 -> tile.title = "0:32";
                    case 3 -> tile.image.setImageDrawable(null);
                    case 4 -> tile.setVisibility(View.INVISIBLE);
                }
                tile.mount();
                assertEquals(List.of("0:58"), row.durations());
                advance(80);
                assertEquals(List.of("0:58"), row.durations());
                tile.title = "First Short";
                tile.image.setContentDescription(null);
                tile.image.setImageDrawable(original);
                tile.setVisibility(View.VISIBLE);
                tile.mount();
                advance(80);
            }
            assertEquals(List.of("0:17", "0:58"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void lithoLayoutRevokesClippedQueuedWorkBeforePreDraw() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "", "0:49", "0:58");
            advance(320);
            var viewport = (FrameLayout) row.getParent();
            viewport.scrollTo(160, 0);
            row.left.mount();
            Lookup.dispatch();
            assertTrue(Lookup.sent.isEmpty());
            viewport.scrollTo(0, 0);
            row.right.mount();
            advance(350);
            Lookup.dispatch();
            advance(60);
            assertEquals(List.of(FIRST), Lookup.sent);
            assertEquals(List.of("0:37", "0:58"), row.durations());
        }
    }

    // Stock processors can wrap the same cached bitmap in a fresh non-BitmapDrawable on every mount.
    private static Drawable wrapped(Bitmap bitmap) {
        return new ColorDrawable(0xff334455) {
            @Override public void draw(Canvas canvas) {
                canvas.drawBitmap(bitmap, 0, 0, null);
            }
        };
    }

    private enum Reload { REWRAP, NULL_GAP, PLACEHOLDER, DETACH }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void sameLithoShortRecoversAfterOneOffPhotoReplacementOrUnmount() throws Exception {
        for (boolean supplied : new boolean[] {true, false}) {
            for (Reload reload : Reload.values()) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Included.mounted = elements = new ShortsElements();
                    Lookup.queue.clear();
                    Lookup.sent.clear();
                    register(cell(FIRST, "First Short", supplied ? "0:17" : ""), cell(SECOND, "Next Short", "0:49"),
                            cell(KEPT, "Kept Short", "0:58"));
                    var row = new LithoShelf(activity.get());
                    Bitmap bitmap = Bitmap.createBitmap(12, 16, Bitmap.Config.ARGB_8888);
                    Tile tile = row.left;
                    if (reload != Reload.PLACEHOLDER) tile.image.setImageDrawable(wrapped(bitmap));
                    Drawable first = tile.image.getDrawable();
                    attachShelf(activity.get(), row);
                    assertEquals(supplied ? List.of("0:17", "0:58") : List.of("0:58"), row.durations());
                    if (reload == Reload.NULL_GAP) {
                        tile.image.setImageDrawable(null);
                        tile.mount();
                        advance(80);
                        assertEquals(List.of("0:58"), row.durations());
                    }
                    var parent = (FrameLayout) row.getParent();
                    if (reload == Reload.DETACH) {
                        parent.removeView(row);
                        assertFalse(row.isAttachedToWindow());
                    }
                    tile.image.setImageDrawable(wrapped(bitmap));
                    if (reload == Reload.DETACH) parent.addView(row);
                    tile.mount();
                    assertEquals(reload == Reload.DETACH ? List.of() : List.of("0:58"), row.durations());
                    // No more callbacks: a fresh check of the still-mounted pair must recover on its own.
                    advance(2100);
                    if (!supplied) {
                        assertEquals(1, Lookup.queue.size());
                        Lookup.dispatch();
                        advance(80);
                    }
                    assertEquals(List.of(supplied ? "0:17" : "0:37", "0:58"), row.durations());
                    assertEquals(supplied ? List.of() : List.of(FIRST), Lookup.sent);
                    assertTrue(Lookup.queue.isEmpty());
                    // An unmount cannot cleanse an earlier confirmed image of its real owner.
                    tile.title = "Next Short";
                    tile.image.setImageDrawable(first);
                    tile.mount();
                    advance(2100);
                    assertEquals(List.of("0:58"), row.durations());
                    assertTrue(Lookup.queue.isEmpty());
                }
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void firstLithoObservationVetoesTitleOrLabelTransferThroughoutReloadHold() throws Exception {
        for (boolean label : new boolean[] {false, true}) {
            for (boolean supplied : new boolean[] {false, true}) {
                for (int elapsed : new int[] {0, 450, 990, 1150}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Included.mounted = elements = new ShortsElements();
                        Lookup.queue.clear();
                        Lookup.sent.clear();
                        var row = new LithoShelf(activity.get());
                        String next = supplied ? "0:49" : "";
                        if (label) {
                            register(labeled(FIRST, "First accessible", "0:17"),
                                    labeled(SECOND, "Second accessible", next),
                                    labeled(KEPT, "Kept accessible", "0:58"));
                            row.left.title = row.right.title = "Shared title";
                            row.left.image.setContentDescription("First accessible");
                            row.right.image.setContentDescription("Kept accessible");
                        } else {
                            register(cell(FIRST, "First Short", "0:17"), cell(SECOND, "Next Short", next),
                                    cell(KEPT, "Kept Short", "0:58"));
                        }
                        attachShelf(activity.get(), row);
                        assertEquals(List.of("0:17", "0:58"), row.durations());
                        deliverLitho(row.left, new ColorDrawable(0xff445566));
                        assertEquals(List.of("0:58"), row.durations());
                        // At zero the setter has returned, but its coalesced bind has not run yet.
                        if (elapsed != 0) advance(elapsed);
                        assertEquals(elapsed < 1000 ? List.of("0:58") : List.of("0:17", "0:58"), row.durations());
                        if (label) row.left.image.setContentDescription("Second accessible");
                        else row.left.title = "Next Short";
                        row.left.mount();
                        assertEquals(List.of("0:58"), row.durations());
                        advance(2100);
                        assertEquals(List.of("0:58"), row.durations());
                        assertTrue(Lookup.queue.isEmpty());
                        assertTrue(Lookup.sent.isEmpty());
                        deliverLitho(row.left, new ColorDrawable(0xff556677));
                        advance(350);
                        if (!supplied) {
                            assertEquals(1, Lookup.queue.size());
                            Lookup.dispatch();
                            advance(80);
                        }
                        assertEquals(List.of(supplied ? "0:49" : "0:37", "0:58"), row.durations());
                        assertEquals(supplied ? List.of() : List.of(SECOND), Lookup.sent);
                        assertTrue(Lookup.queue.isEmpty());
                    }
                }
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void pendingLayoutOnlyReloadCannotTransferOrRestartTheOtherDwell() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "0:17", "0:49", "");
            advance(190);
            row.left.image.setImageDrawable(new ColorDrawable(0xff445566));
            row.left.mount();
            row.left.title = "Next Short";
            row.left.mount();
            advance(120);
            assertEquals(1, Lookup.queue.size());
            Lookup.dispatch();
            advance(2100);
            assertEquals(List.of(KEPT), Lookup.sent);
            assertEquals(List.of("0:37"), row.durations());
            deliverLitho(row.left, new ColorDrawable(0xff556677));
            advance(80);
            assertEquals(List.of("0:49", "0:37"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void lateLithoTitleCannotClaimReloadedPixelsOrRestartNeighborDwell() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "0:17", "0:49", "");
            advance(190);
            row.left.image.setImageDrawable(new ColorDrawable(0xff223344));
            row.left.mount();
            advance(130);
            assertEquals(1, Lookup.queue.size());
            Lookup.dispatch();
            advance(90);
            assertEquals(List.of(KEPT), Lookup.sent);
            assertEquals(List.of("0:37"), row.durations());
            advance(2200);
            assertEquals(List.of("0:17", "0:37"), row.durations());
            row.left.title = "Next Short";
            row.left.mount();
            assertEquals(List.of("0:37"), row.durations());
            advance(2100);
            assertEquals(List.of("0:37"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
            deliverLitho(row.left, new ColorDrawable(0xff556677));
            advance(60);
            assertEquals(List.of("0:49", "0:37"), row.durations());
            row.left.title = "First Short";
            row.left.mount();
            advance(2100);
            assertEquals(List.of("0:37"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    private static byte[] labeled(String id, String label, String duration) throws IOException {
        return repeatedTitle(id, "Shared title", label, duration);
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void lateAccessibleOwnerRevokesProvisionalWorkerAndWaitsForItsOwnPhoto() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Included.mounted = elements;
            Lookup.queue.clear();
            Lookup.sent.clear();
            register(labeled(FIRST, "First accessible", ""), labeled(SECOND, "Second accessible", ""),
                    labeled(KEPT, "Kept accessible", "0:58"));
            var row = new LithoShelf(activity.get());
            row.left.title = row.right.title = "Shared title";
            row.left.image.setContentDescription("First accessible");
            row.right.image.setContentDescription("Kept accessible");
            attachShelf(activity.get(), row);
            row.left.image.setImageDrawable(new ColorDrawable(0xff223344));
            row.left.mount();
            advance(2100);
            assertEquals(1, Lookup.queue.size());
            row.left.image.setContentDescription("Second accessible");
            row.left.mount();
            Lookup.dispatch();
            assertTrue(Lookup.sent.isEmpty());
            advance(2100);
            assertEquals(List.of("0:58"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
            deliverLitho(row.left, new ColorDrawable(0xff556677));
            advance(350);
            assertEquals(1, Lookup.queue.size());
            Lookup.dispatch();
            advance(80);
            assertEquals(List.of(SECOND), Lookup.sent);
            assertEquals(List.of("0:37", "0:58"), row.durations());
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void uniqueLithoLabelsDisambiguateMountedTitlesButCannotOverrideRawTextOrConflicts() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Included.mounted = elements;
            Lookup.queue.clear();
            Lookup.sent.clear();
            register(labeled(FIRST, "First accessible", "0:17"), labeled(SECOND, "Second accessible", ""),
                    labeled(KEPT, "Kept accessible", "0:58"));
            assertNull(elements.match("Shared title"));
            var row = new LithoShelf(activity.get());
            row.left.title = row.right.title = "Shared title";
            row.left.image.setContentDescription("First accessible");
            row.right.image.setContentDescription("Kept accessible");
            attachShelf(activity.get(), row);
            assertEquals(List.of("0:17", "0:58"), row.durations());
            row.left.mount();
            assertEquals(List.of("0:17", "0:58"), row.durations());
            advance(80);
            row.left.title = "Unrelated visible title";
            row.left.mount();
            assertEquals(List.of("0:58"), row.durations());
            advance(2100);
            assertEquals(List.of("0:58"), row.durations());
            row.left.title = "Shared title";
            row.left.mount();
            advance(60);
            assertEquals(List.of("0:17", "0:58"), row.durations());
            row.left.setContentDescription("Second accessible");
            row.left.mount();
            assertEquals(List.of("0:58"), row.durations());
            advance(600);
            assertEquals(List.of("0:58"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
            row.left.setContentDescription(null);
            row.left.image.setContentDescription("Second accessible");
            row.left.mount();
            advance(2100);
            assertTrue(Lookup.queue.isEmpty());
            row.left.image.setImageDrawable(new ColorDrawable(0xff223344));
            row.left.mount();
            advance(350);
            assertEquals(1, Lookup.queue.size());
            row.left.mount();
            Lookup.dispatch();
            advance(80);
            assertEquals(List.of(SECOND), Lookup.sent);
            assertEquals(List.of("0:37", "0:58"), row.durations());
        }
    }

    private static void deliverLitho(Tile tile, Drawable drawable) {
        deliverLitho(tile.image, drawable);
    }

    private static void deliverLitho(ImageView image, Drawable drawable) {
        image.setImageDrawable(drawable);
        ShortsDurationPatch.onLithoImageChanged(image);
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void sameSizeLithoDeliveryWakesExhaustedTileWithoutLayoutOrRepeatedScans() throws Exception {
        for (boolean supplied : new boolean[] {true, false}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                elements = new ShortsElements();
                var row = mountedShelf(activity.get(), "0:17", supplied ? "0:49" : "", "0:58");
                Tile left = row.left;
                assertEquals(List.of("0:17", "0:58"), row.durations());
                left.title = "Next Short";
                left.mount();
                advance(2100);
                assertEquals(List.of("0:58"), row.durations());
                assertTrue(Lookup.queue.isEmpty());
                int stopped = row.scans;
                advance(2100);
                assertEquals(stopped, row.scans);
                Drawable delivered = new ColorDrawable(0xff445566);
                assertEquals(left.image.getDrawable().getIntrinsicWidth(), delivered.getIntrinsicWidth());
                assertEquals(left.image.getDrawable().getIntrinsicHeight(), delivered.getIntrinsicHeight());
                deliverLitho(left, delivered);
                advance(350);
                if (!supplied) {
                    assertEquals(1, Lookup.queue.size());
                    Lookup.dispatch();
                    advance(80);
                }
                assertEquals(List.of(supplied ? "0:49" : "0:37", "0:58"), row.durations());
                int settled = row.scans;
                for (int i = 0; i < 10; i++) deliverLitho(left, delivered);
                advance(2100);
                assertEquals(settled, row.scans);
                assertEquals(supplied ? List.of() : List.of(SECOND), Lookup.sent);
                assertTrue(Lookup.queue.isEmpty());
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void lithoImageDeliveryRevokesOldWorkerBeforePostingAndCoalescesItsReplacement() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "", "0:49", "0:58");
            advance(350);
            assertEquals(1, Lookup.queue.size());
            row.left.title = "Next Short";
            int scans = row.scans;
            deliverLitho(row.left, new ColorDrawable(0xff334466));
            deliverLitho(row.left, new ColorDrawable(0xff334477));
            Lookup.dispatch();
            assertTrue(Lookup.sent.isEmpty());
            assertEquals(List.of("0:58"), row.durations());
            advance(100);
            assertEquals(scans + 1, row.scans);
            assertEquals(List.of("0:49", "0:58"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    private static byte[] repeatedTitle(String id, String title, String label, String duration) throws IOException {
        return encodeMessage(518308277, model(id, title, encodeString(4, label), encodeString(9, duration)));
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void duplicateAggregateTitlesRequireBothLabelsAndNeverOverrideCompactTimers() throws Exception {
        for (String title : new String[] {"Shared title", "1:23"}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Included.mounted = elements = new ShortsElements();
                Lookup.queue.clear();
                Lookup.sent.clear();
                register(repeatedTitle(FIRST, title, "First accessible", "0:17"),
                        repeatedTitle(KEPT, title, "Kept accessible", "0:58"));
                var row = new LithoShelf(activity.get());
                row.left.title = row.right.title = "";
                row.aggregate = title;
                row.titleCount = 2;
                row.left.image.setContentDescription("First accessible");
                row.right.image.setContentDescription("Kept accessible");
                attachShelf(activity.get(), row);
                assertEquals(List.of("0:17", "0:58"), row.durations());
                row.titleCount = 1;
                row.left.mount();
                assertTrue(row.durations().isEmpty());
                advance(80);
                assertTrue(row.durations().isEmpty());
                row.titleCount = 2;
                row.left.setContentDescription("Kept accessible");
                row.left.mount();
                advance(80);
                assertEquals(List.of("0:58"), row.durations());
                row.left.setContentDescription(null);
                row.left.mount();
                advance(80);
                assertEquals(List.of("0:17", "0:58"), row.durations());
                var timer = new TextView(activity.get());
                timer.setText("1:23");
                row.left.addView(timer);
                timer.layout(104, 176, 146, 196);
                row.left.mount();
                assertEquals(List.of("0:58"), row.durations());
                advance(80);
                assertEquals(List.of("0:58"), row.durations());
                row.left.removeView(timer);
                row.titleCount = 0;
                row.left.title = row.right.title = title;
                row.left.mount();
                advance(80);
                assertEquals(List.of("0:17", "0:58"), row.durations());
                assertTrue(Lookup.queue.isEmpty());
            }
        }
    }

    private static ShortsImageProof.LithoTarget selected(String id) {
        return () -> "https://i.ytimg.com/vi/" + id + "/oardefault.jpg";
    }

    private static final class Shader extends ColorDrawable implements ShortsImageProof.Pixels {
        final Bitmap pixels = Bitmap.createBitmap(12, 16, Bitmap.Config.ARGB_8888);

        Shader() {
            super(0xff334455);
        }

        @Override public Bitmap rvxBitmap() { return pixels; }
        @Override public void draw(Canvas canvas) { canvas.drawBitmap(pixels, 0, 0, null); }
    }

    private static Shader deliverPhoto(Tile tile, String id) {
        return deliverPhoto(tile.image, id);
    }

    private static Shader deliverPhoto(ImageView leaf, String id) {
        Shader image = new Shader();
        // Stock order: selected-source target.b after processing, then target.i after setImageDrawable.
        ShortsImageProof.onLithoDelivered(selected(id), image);
        deliverLitho(leaf, image);
        return image;
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void lateTitleCollisionDoesNotEraseTheObservedReloadBeforeThePostedBind() throws Exception {
        for (boolean supplied : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Included.mounted = elements = new ShortsElements();
                Lookup.queue.clear();
                Lookup.sent.clear();
                register(labeled(FIRST, "First accessible", "0:17"), cell(KEPT, "Kept Short", "0:58"));
                var row = new LithoShelf(activity.get());
                row.left.title = "Shared title";
                row.left.image.setContentDescription("First accessible");
                attachShelf(activity.get(), row);
                assertEquals(List.of("0:17", "0:58"), row.durations());
                register(labeled(SECOND, "Second accessible", supplied ? "0:49" : ""));
                assertNull(elements.match(row.left.title));
                deliverLitho(row.left, new ColorDrawable(0xff445566));
                row.left.image.setContentDescription("Second accessible");
                row.left.mount();
                advance(2100);
                assertEquals(List.of("0:58"), row.durations());
                assertTrue(Lookup.queue.isEmpty());
                deliverPhoto(row.left, SECOND);
                advance(350);
                if (!supplied) Lookup.dispatch();
                advance(80);
                assertEquals(List.of(supplied ? "0:49" : "0:37", "0:58"), row.durations());
                assertEquals(supplied ? List.of() : List.of(SECOND), Lookup.sent);
                assertTrue(Lookup.queue.isEmpty());
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void selectedLithoSuccessBelongsOnlyToTheInstalledWrapperAndItsOwnTitle() throws Exception {
        for (boolean supplied : new boolean[] {false, true}) {
            for (boolean incoming : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    elements = new ShortsElements();
                    var row = mountedShelf(activity.get(), "0:17", supplied ? "0:49" : "", "");
                    advance(180);
                    Shader photo = deliverPhoto(row.left, incoming ? SECOND : FIRST);
                    // A successful request alone must not claim another drawable, even on the same target.
                    ShortsImageProof.onLithoDelivered(selected(incoming ? FIRST : SECOND), new Shader());
                    advance(140);
                    assertEquals(1, Lookup.queue.size());
                    Lookup.dispatch();
                    advance(2100);
                    assertEquals(List.of(KEPT), Lookup.sent);
                    assertEquals(incoming ? List.of("0:37") : List.of("0:17", "0:37"), row.durations());
                    row.left.title = "Next Short";
                    row.left.mount();
                    assertEquals(List.of("0:37"), row.durations());
                    if (!incoming) {
                        advance(2100);
                        assertEquals(List.of("0:37"), row.durations());
                        assertTrue(Lookup.queue.isEmpty());
                        photo = deliverPhoto(row.left, SECOND);
                    }
                    advance(350);
                    if (!supplied) Lookup.dispatch();
                    advance(80);
                    assertEquals(supplied ? List.of(KEPT) : List.of(KEPT, SECOND), Lookup.sent);
                    assertEquals(List.of(supplied ? "0:49" : "0:37", "0:37"), row.durations());
                    assertTrue(Lookup.queue.isEmpty());
                    // An unchanged bitmap claimed by two delivered owners is no longer evidence.
                    ShortsImageProof.onLithoDelivered(selected(FIRST), photo);
                    assertEquals(List.of("0:37"), row.durations());
                }
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void queuedLithoDeliveryLosesAuthorityWhenItsShaderIsReclaimed() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            var row = mountedShelf(activity.get(), "0:17", "", "0:58");
            var photo = deliverPhoto(row.left, SECOND);
            row.left.title = "Next Short";
            row.left.mount();
            advance(350);
            assertEquals(1, Lookup.queue.size());
            photo.pixels.recycle();
            Lookup.dispatch();
            assertTrue(Lookup.sent.isEmpty());
            deliverPhoto(row.left, SECOND);
            advance(350);
            Lookup.dispatch();
            advance(80);
            assertEquals(List.of(SECOND), Lookup.sent);
            assertEquals(List.of("0:37", "0:58"), row.durations());
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void vetoedReloadSurvivesRightOnlyToFullAndMovingPartialRows() throws Exception {
        for (boolean move : new boolean[] {false, true}) {
            for (boolean supplied : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Included.mounted = elements = new ShortsElements();
                    Lookup.queue.clear();
                    Lookup.sent.clear();
                    register(cell(FIRST, "First Short", "0:17"), cell(SECOND, "Next Short", supplied ? "0:49" : ""),
                            cell(KEPT, "Kept Short", "0:58"));
                    var row = new LithoShelf(activity.get());
                    row.left.setVisibility(View.INVISIBLE);
                    attachShelf(activity.get(), row);
                    assertEquals(List.of("0:58"), row.durations());
                    deliverLitho(row.right, new ColorDrawable(0xff445566));
                    row.left.setVisibility(View.VISIBLE);
                    row.right.title = "Next Short";
                    row.right.mount();
                    advance(2100);
                    assertEquals(List.of("0:17"), row.durations());
                    assertTrue(Lookup.queue.isEmpty());
                    if (move) {
                        row.left.setVisibility(View.INVISIBLE);
                        row.swapped = true;
                        // Calling layout with unchanged parent bounds need not run onLayout again.
                        row.placeTiles();
                        assertEquals(0, row.right.getLeft());
                        assertEquals(160, row.left.getLeft());
                        row.right.mount();
                        advance(600);
                        assertTrue(row.durations().isEmpty());
                        row.left.setVisibility(View.VISIBLE);
                        row.left.mount();
                        advance(2100);
                        assertEquals(Map.of(304, "0:17"), row.pillsByRightEdge());
                        assertTrue(Lookup.queue.isEmpty());
                    }
                    // No forced layout: the stock setter must wake B without touching the left owner.
                    deliverLitho(row.right, new ColorDrawable(0xff667788));
                    advance(350);
                    if (!supplied) Lookup.dispatch();
                    advance(80);
                    String next = supplied ? "0:49" : "0:37";
                    assertEquals(move ? Map.of(144, next, 304, "0:17") : Map.of(144, "0:17", 304, next),
                            row.pillsByRightEdge());
                    assertEquals(supplied ? List.of() : List.of(SECOND), Lookup.sent);
                    assertTrue(Lookup.queue.isEmpty());
                }
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void revealingEarlierLithoColumnKeepsTheExistingLeafDwell() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Included.mounted = elements;
            Lookup.queue.clear();
            Lookup.sent.clear();
            register(cell(FIRST, "First Short", "0:17"), cell(KEPT, "Kept Short", ""));
            var row = new LithoShelf(activity.get());
            row.left.setVisibility(View.INVISIBLE);
            attachShelf(activity.get(), row);
            advance(190);
            row.left.setVisibility(View.VISIBLE);
            row.left.mount();
            advance(120);
            assertEquals(1, Lookup.queue.size());
            Lookup.dispatch();
            advance(80);
            assertEquals(List.of(KEPT), Lookup.sent);
            assertEquals(List.of("0:17", "0:37"), row.durations());
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    private static final class Grid {
        final LithoShelf row;
        final Tile tile;
        final ImageView middle;
        final ImageView mask;
        String metadata = "";

        Grid(Activity activity) {
            row = new LithoShelf(activity);
            tile = row.left;
            tile.setClipToOutline(true);
            tile.setContentDescription("First accessible");
            tile.image.setImageDrawable(null);
            tile.addView(middle = new ImageView(activity));
            tile.addView(mask = new ImageView(activity));
            tile.addView(tile.lower = new ComponentHost(activity) {
                @Override public TextContent getTextContent() {
                    return () -> metadata.isEmpty() ? List.of(tile.title) : List.of(metadata, tile.title);
                }

                @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
                    for (int i = 0; i < getChildCount(); i++) getChildAt(i).layout(98, 0, 140, 20);
                }
            });
        }

        void deliverMask() {
            Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ALPHA_8);
            deliverLitho(mask, new BitmapDrawable(tile.getResources(), pixel));
        }
    }

    private Grid grid(Activity activity, String first, String next, String kept) throws IOException {
        Included.mounted = elements = new ShortsElements();
        Lookup.sent.clear();
        Lookup.queue.clear();
        register(repeatedTitle(FIRST, "First Short", "First accessible", first),
                repeatedTitle(SECOND, "Next Short", "Next accessible", next), cell(KEPT, "Kept Short", kept));
        return new Grid(activity);
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void filteredGridSelectsTheDeliveredPhotoAcrossBothOrdersAndLateUnlaidDeliveries() throws Exception {
        for (boolean supplied : new boolean[] {false, true}) {
            for (int index = 0; index < 3; index++) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Grid grid = grid(activity.get(), supplied ? "0:17" : "", "0:49", "0:58");
                    ImageView photo = index == 0 ? grid.tile.image : index == 1 ? grid.middle : grid.mask;
                    if (index == 1) {
                        deliverPhoto(photo, FIRST);
                        grid.deliverMask();
                    }
                    attachShelf(activity.get(), grid.row);
                    if (index != 1) {
                        grid.deliverMask();
                        advance(2100);
                        assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                        assertTrue(Lookup.queue.isEmpty());
                        deliverPhoto(photo, FIRST);
                    }
                    advance(190);
                    if (index == 0) grid.deliverMask();
                    assertTrue(Lookup.queue.isEmpty());
                    advance(140);
                    if (!supplied) {
                        assertEquals(1, Lookup.queue.size());
                        Lookup.dispatch();
                        advance(80);
                    }
                    assertEquals(Map.of(144, supplied ? "0:17" : "0:37", 304, "0:58"), grid.row.pillsByRightEdge());
                    assertEquals(supplied ? List.of() : List.of(FIRST), Lookup.sent);
                    int settled = grid.row.scans;
                    advance(2100);
                    assertEquals(settled, grid.row.scans);
                    assertTrue(Lookup.queue.isEmpty());
                }
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void conflictingGridLayerRevokesQueuedWorkerWithoutRestartingNeighbor() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Grid grid = grid(activity.get(), "", "0:49", "");
            deliverPhoto(grid.middle, FIRST);
            grid.deliverMask();
            attachShelf(activity.get(), grid.row);
            advance(310);
            assertEquals(2, Lookup.queue.size());
            deliverPhoto(grid.tile.image, SECOND);
            Lookup.dispatch();
            Lookup.dispatch();
            advance(80);
            assertEquals(List.of(KEPT), Lookup.sent);
            assertEquals(Map.of(304, "0:37"), grid.row.pillsByRightEdge());
            deliverLitho(grid.tile.image, new ColorDrawable(0xff123456));
            advance(2100);
            assertTrue(Lookup.queue.isEmpty());
            assertEquals(Map.of(304, "0:37"), grid.row.pillsByRightEdge());
            deliverLitho(grid.tile.image, null);
            advance(350);
            Lookup.dispatch();
            advance(80);
            assertEquals(List.of(KEPT, FIRST), Lookup.sent);
            assertEquals(Map.of(144, "0:37", 304, "0:37"), grid.row.pillsByRightEdge());
            deliverPhoto(grid.mask, SECOND);
            assertEquals(Map.of(304, "0:37"), grid.row.pillsByRightEdge());
            advance(80);
            assertEquals(Map.of(304, "0:37"), grid.row.pillsByRightEdge());
            grid.deliverMask();
            advance(80);
            assertEquals(Map.of(144, "0:37", 304, "0:37"), grid.row.pillsByRightEdge());
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void recycledGridRequiresMatchingVisibleMemberAndBothHalvesOfItsNewOwner() throws Exception {
        for (boolean photoFirst : new boolean[] {false, true}) {
            for (boolean supplied : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Grid grid = grid(activity.get(), "0:17", supplied ? "0:49" : "", "0:58");
                    deliverPhoto(grid.middle, FIRST);
                    grid.deliverMask();
                    attachShelf(activity.get(), grid.row);
                    assertEquals(Map.of(144, "0:17", 304, "0:58"), grid.row.pillsByRightEdge());
                    grid.middle.setVisibility(View.INVISIBLE);
                    grid.tile.mount();
                    assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                    advance(80);
                    grid.middle.setVisibility(View.VISIBLE);
                    grid.tile.mount();
                    advance(80);
                    assertEquals(Map.of(144, "0:17", 304, "0:58"), grid.row.pillsByRightEdge());
                    grid.tile.removeView(grid.middle);
                    assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                    advance(80);
                    ImageView replacement = new ImageView(activity.get());
                    grid.tile.addView(replacement, 1);
                    replacement.layout(0, 0, 150, 260);
                    grid.tile.mount();
                    advance(80);
                    if (photoFirst) deliverPhoto(replacement, SECOND);
                    else {
                        grid.tile.title = "Next Short";
                        grid.tile.setContentDescription("Next accessible");
                        grid.tile.mount();
                    }
                    advance(2100);
                    assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                    assertTrue(Lookup.queue.isEmpty());
                    if (photoFirst) {
                        grid.tile.title = "Next Short";
                        grid.tile.setContentDescription("Next accessible");
                        grid.tile.mount();
                    } else deliverPhoto(replacement, SECOND);
                    advance(350);
                    if (!supplied) Lookup.dispatch();
                    advance(80);
                    assertEquals(Map.of(144, supplied ? "0:49" : "0:37", 304, "0:58"), grid.row.pillsByRightEdge());
                    assertEquals(supplied ? List.of() : List.of(SECOND), Lookup.sent);
                    assertTrue(Lookup.queue.isEmpty());
                }
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void independentGridLabelCanCorroborateAnEllipsisButNotAPartialOrSharedPrefix() throws Exception {
        for (String dots : new String[] {"…", "..."}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Grid grid = grid(activity.get(), "0:17", "0:49", "0:58");
                deliverPhoto(grid.middle, FIRST);
                grid.deliverMask();
                grid.tile.title = "First Sh" + dots;
                attachShelf(activity.get(), grid.row);
                assertEquals(Map.of(144, "0:17", 304, "0:58"), grid.row.pillsByRightEdge());
                for (String invalid : new String[] {"First Sh", "First" + dots, "Next Sho" + dots, "Next Short"}) {
                    grid.tile.title = invalid;
                    grid.tile.mount();
                    advance(80);
                    assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                }
                grid.tile.title = "First Sh" + dots;
                grid.tile.setContentDescription(null);
                grid.tile.mount();
                advance(80);
                assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                grid.tile.setContentDescription("First accessible");
                grid.tile.mount();
                advance(80);
                assertEquals(Map.of(144, "0:17", 304, "0:58"), grid.row.pillsByRightEdge());
                register(cell(SECOND, "First Show", "0:49"));
                grid.tile.mount();
                assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                advance(2100);
                assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
                assertTrue(Lookup.queue.isEmpty());
            }
        }
    }

    @Test
    @Config(shadows = {Included.class, Lookup.class, NativeShortsDurationTest.Online.class})
    public void duplicateGridTitleAfterMetadataNeedsItsLabelAndPhotoAndNeverOverridesATimer() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Grid grid = grid(activity.get(), "0:17", "0:49", "0:58");
            register(repeatedTitle(SECOND, "First Short", "Next accessible", "0:49"));
            grid.metadata = "Other lower metadata";
            deliverPhoto(grid.middle, FIRST);
            grid.deliverMask();
            attachShelf(activity.get(), grid.row);
            assertNull(elements.match(grid.tile.title));
            assertEquals(Map.of(144, "0:17", 304, "0:58"), grid.row.pillsByRightEdge());
            grid.tile.title = "Unrelated title";
            grid.tile.mount();
            advance(80);
            assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
            grid.tile.title = "First Short";
            grid.tile.setContentDescription("Next accessible");
            grid.tile.mount();
            advance(80);
            assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
            grid.tile.setContentDescription("First accessible");
            grid.tile.mount();
            advance(80);
            assertEquals(Map.of(144, "0:17", 304, "0:58"), grid.row.pillsByRightEdge());
            var timer = new TextView(activity.get());
            timer.setText("0:32");
            grid.tile.lower.addView(timer);
            timer.layout(98, 0, 140, 20);
            grid.tile.mount();
            assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
            advance(350);
            assertEquals(Map.of(304, "0:58"), grid.row.pillsByRightEdge());
            assertTrue(Lookup.queue.isEmpty());
        }
    }

    private record Queued(BooleanSupplier cancelled, Runnable complete) {}

    /** Hold the request until the test simulates the worker taking it from the shared details queue. */
    private static final class Details implements ShortsDurationPatch.Source {
        final List<Queued> queue = new ArrayList<>();
        boolean ghost;
        String supplied;

        @Override
        public String duration(String id) {
            return FIRST.equals(id) ? supplied : null;
        }

        @Override
        public boolean blocked(String id, boolean fromSearch) {
            return ghost;
        }

        @Override
        public boolean online() {
            return true;
        }

        @Override
        public void fetch(String id, BooleanSupplier cancelled, Runnable complete) {
            queue.add(new Queued(cancelled, complete));
        }
    }

    private static FrameLayout visibleCard(Activity activity) {
        // Lay out the entire ancestor chain. Sizing just the card does not give it a visible window rect.
        var content = new FrameLayout(activity);
        var viewport = new FrameLayout(activity);
        var card = new FrameLayout(activity);
        viewport.addView(card, new FrameLayout.LayoutParams(130, 200));
        content.addView(viewport, new FrameLayout.LayoutParams(130, 200));
        activity.setContentView(content);
        View decor = activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 480, 640);
        advance(40);
        // Robolectric attaches the decor but does not deliver WindowManager's visibility to AttachInfo.
        Object window = ReflectionHelpers.getField(decor, "mAttachInfo");
        ReflectionHelpers.setField(window, "mWindowVisibility", View.VISIBLE);
        return card;
    }

    private static void dwell(FrameLayout card, ShortsDurationPatch.Badge badge, Details source, int expected) {
        advance(320);
        assertTrue(Settings.FEED_SHORTS_DURATION.get());
        assertTrue(card.isShown());
        assertEquals(View.VISIBLE, card.getWindowVisibility());
        Rect visible = new Rect();
        assertTrue(card.getLocalVisibleRect(visible));
        assertTrue(visible + " does not cover " + badge.getBounds(), Rect.intersects(visible, badge.getBounds()));
        assertEquals("Requests after a visible dwell", expected, source.queue.size());
    }

    private static final class BadgeCanvas extends Canvas {
        String duration;

        @Override
        public void drawText(String text, float x, float y, Paint paint) {
            duration = text;
        }
    }

    @Test
    public void queuedRequestLosesEligibilityOnClipAndCannotPaintARecycledCard() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            FrameLayout root = visibleCard(activity.get());
            FrameLayout viewport = (FrameLayout) root.getParent();
            var source = new Details();
            var badge = new ShortsDurationPatch.Badge(root, source, null);
            var image = new Rect(0, 0, 130, 200);
            badge.bind(root, FIRST, image, 158, 1);
            dwell(root, badge, source, 1);
            Queued first = source.queue.get(0);
            assertFalse(first.cancelled.getAsBoolean());
            viewport.scrollTo(0, 160);
            root.getViewTreeObserver().dispatchOnPreDraw();
            assertTrue(root.isAttachedToWindow());
            assertTrue(first.cancelled.getAsBoolean());
            first.complete.run();

            viewport.scrollTo(0, 0);
            badge.bind(root, FIRST, image, 158, 1);
            dwell(root, badge, source, 2);
            Queued second = source.queue.get(1);
            assertFalse(second.cancelled.getAsBoolean());
            badge.bind(root, SECOND, image, 158, 1);
            source.supplied = "1:02";
            second.complete.run();
            BadgeCanvas canvas = new BadgeCanvas();
            badge.draw(canvas);
            assertNull(canvas.duration);
            badge.remove(root);
        }
    }

    private static void windowVisibility(FrameLayout root, int visibility) {
        Object window = ReflectionHelpers.getField(root.getRootView(), "mAttachInfo");
        ReflectionHelpers.setField(window, "mWindowVisibility", visibility);
        ReflectionHelpers.callInstanceMethod(root.getViewTreeObserver(), "dispatchOnWindowVisibilityChange",
                ReflectionHelpers.ClassParameter.from(int.class, visibility));
    }

    @Test
    public void hiddenWindowRevokesQueuedLookupWithoutADrawAndResumesTheStationaryCard() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            FrameLayout root = visibleCard(activity.get());
            var source = new Details();
            var badge = new ShortsDurationPatch.Badge(root, source, null);
            badge.bind(root, FIRST, new Rect(0, 0, 130, 200), 158, 1);
            dwell(root, badge, source, 1);
            Queued first = source.queue.get(0);
            assertFalse(first.cancelled.getAsBoolean());
            windowVisibility(root, View.GONE);
            assertTrue(root.isAttachedToWindow());
            assertTrue(first.cancelled.getAsBoolean());
            first.complete.run();
            advance(350);
            assertEquals(1, source.queue.size());
            windowVisibility(root, View.VISIBLE);
            dwell(root, badge, source, 2);
            Queued resumed = source.queue.get(1);
            assertFalse(resumed.cancelled.getAsBoolean());
            resumed.complete.run();
            // Hiding the window did not spend the single retry for a connected failure.
            advance(ShortsDurationPatch.RETRY_MS + 1);
            assertEquals(3, source.queue.size());
            badge.remove(root);
        }
    }

    @Test
    public void ghostAtDispatchCancelsWithoutChargingAnOnlineFailure() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            FrameLayout root = visibleCard(activity.get());
            var source = new Details();
            var badge = new ShortsDurationPatch.Badge(root, source, null);
            badge.bind(root, FIRST, new Rect(0, 0, 130, 200), 158, 1);
            dwell(root, badge, source, 1);
            Queued queued = source.queue.get(0);
            assertFalse(queued.cancelled.getAsBoolean());
            source.ghost = true;
            assertTrue(queued.cancelled.getAsBoolean());
            source.ghost = false;
            queued.complete.run();
            dwell(root, badge, source, 2);
            badge.remove(root);
        }
    }

    @Test
    public void stationaryShortRecoversAfterCooldownWithoutANewLayout() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            FrameLayout root = visibleCard(activity.get());
            var source = new Details();
            var badge = new ShortsDurationPatch.Badge(root, source, null);
            badge.bind(root, FIRST, new Rect(0, 0, 130, 200), 158, 1);
            dwell(root, badge, source, 1);
            source.queue.get(0).complete.run();
            advance(ShortsDurationPatch.RETRY_MS - 1);
            assertEquals(1, source.queue.size());
            advance(2);
            Queued retry = source.queue.get(1);
            assertFalse(retry.cancelled.getAsBoolean());
            source.supplied = "0:37";
            retry.complete.run();
            advance(150);
            BadgeCanvas canvas = new BadgeCanvas();
            badge.draw(canvas);
            assertEquals("0:37", canvas.duration);
            badge.remove(root);
        }
    }

    @Test
    public void failureOnAutomaticRetryDoesNotStartAPollingLoop() {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            FrameLayout root = visibleCard(activity.get());
            var source = new Details();
            var badge = new ShortsDurationPatch.Badge(root, source, null);
            badge.bind(root, "fL7qgJlV3Kw", new Rect(0, 0, 130, 200), 158, 1);
            dwell(root, badge, source, 1);
            source.queue.get(0).complete.run();
            advance(ShortsDurationPatch.RETRY_MS + 1);
            source.queue.get(1).complete.run();
            advance(ShortsDurationPatch.RETRY_MS + 1);
            assertEquals(2, source.queue.size());
            badge.remove(root);
        }
    }

    private static TextView label(FrameLayout row, String text, int left, int top) {
        TextView view = new TextView(row.getContext());
        view.setText(text);
        row.addView(view);
        view.layout(left, top, left + 90, top + 20);
        return view;
    }
}
