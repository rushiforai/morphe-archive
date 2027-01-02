/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.utils;

import static app.morphe.extension.youtube.patches.utils.ProtoNode.concat;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeMessage;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.util.ReflectionHelpers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.components.ShortsElements;
import app.morphe.extension.youtube.patches.feed.ShortsDurationPatch;
import app.morphe.extension.youtube.patches.feed.ShortsImageProof;
import app.morphe.extension.youtube.patches.utils.requests.ChannelSearchVideoDetailsRequest;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "en-w480dp-h640dp-mdpi", shadows = {
        NativeShortsDurationTest.Online.class, NativeShortsDurationTest.Details.class,
        NativeShortsDurationTest.Included.class
})
public class NativeShortsDurationTest {
    private static final String ID = "NWItxGY5NNk";
    private static final String TITLE = "1:23";
    private static final String NEXT = "Vpg9yizPP_g";
    private static final String OLD = "F1QxuU7j8hs";
    private static final String RIGHT = "kXnQ4mGpR7a";

    @Implements(value = ShortsDurationPatch.class, isInAndroidSdk = false)
    public static class Included {
        // Keep the real parser and its caches for the entire scenario, but not for the next test.
        private static volatile ShortsElements elements;

        @Implementation
        protected static ShortsElements elements() {
            return elements;
        }

        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }
    }

    @Implements(value = Utils.class, isInAndroidSdk = false)
    public static class Online {
        @Implementation
        protected static boolean isInternetReachable() {
            return true;
        }
    }

    @Implements(value = ChannelSearchVideoDetailsRequest.class, isInAndroidSdk = false)
    public static class Details {
        private static final List<String> requests = new ArrayList<>();
        private static boolean defer;
        private static ChannelSearchVideoDetailsRequest.Callback pending;
        private static boolean queueNext;
        private static Runnable queued;
        private static int dispatches;

        @Implementation
        protected static long getLengthSeconds(String id) {
            return requests.contains(id) ? 37L : 0L;
        }

        @Implementation
        protected static void fetch(Collection<String> ids, BooleanSupplier cancelled,
                                    ChannelSearchVideoDetailsRequest.Callback callback) {
            dispatches++;
            if (queueNext) {
                queueNext = false;
                queued = () -> dispatch(ids, cancelled, callback);
                return;
            }
            dispatch(ids, cancelled, callback);
        }

        static void runWorker() throws Exception {
            var task = new FutureTask<Void>(queued, null);
            queued = null;
            new Thread(task).start();
            task.get(5, TimeUnit.SECONDS);
        }

        private static void dispatch(Collection<String> ids, BooleanSupplier cancelled,
                                     ChannelSearchVideoDetailsRequest.Callback callback) {
            if (!cancelled.getAsBoolean()) requests.addAll(ids);
            if (defer) pending = callback;
            else callback.onProgress(true);
        }
    }

    private static byte[] lockup(int type, String id, String name, String duration) throws IOException {
        byte[] image = encodeMessage(2, encodeMessage(1036, encodeMessage(1,
                encodeString(1, "https://i.ytimg.com/vi/" + id + "/hqdefault.jpg"))));
        byte[] title = encodeMessage(3, encodeMessage(8178, encodeMessage(1, encodeString(1, name))));
        byte[] video = concat(image, title, encodeString(4, id), ProtoNode.encode(out -> out.writeInt32(5, type)),
                encodeMessage(1128, encodeString(2, duration)));
        byte[] model = encodeMessage(5, encodeMessage(413471385, encodeMessage(1, encodeMessage(8179, video))));
        byte[] template = encodeMessage(3, encodeMessage(172035250, encodeString(1, "lockup.e-fe|2149128")));
        return encodeMessage(1, encodeMessage(168777401, concat(template, model)));
    }

    private static byte[] keyed(String key, String title, String duration, byte[]... extras) throws IOException {
        byte[] properties = encodeMessage(2, encodeMessage(183314536, encodeString(1, key)));
        byte[] data = concat(encodeMessage(22, encodeMessage(1, encodeString(1, title))),
                encodeString(9, duration), concat(extras));
        return concat(encodeMessage(1, encodeMessage(168777401, encodeMessage(5, data))), properties);
    }

    @Test
    public void explicitShelfKeysWorkWithoutUrlsAndStayLocalToTheirOwnElement() throws Exception {
        Card card = new Card();
        card.load(keyed("subscriptions-shorts-shelf-item-" + ID, "Left", "0:47"));
        card.mount("Left");
        card.bind();
        assertEquals(List.of("0:47"), card.durations());
        card.layout(0, 0, 310, 260);
        card.load(concat(encodeMessage(1, keyed("shorts-shelf-item-" + ID, "Left", "0:47")),
                encodeMessage(1, keyed("shorts-shelf-item-" + NEXT, "Right", "1:42",
                        encodeString(3, "https://i.ytimg.com/vi_lc/" + NEXT + "/sddefault_it.jpg")))));
        card.mount("Left", "Right");
        card.bind();
        assertEquals(List.of("0:47", "1:42"), card.durations());
        assertTrue(Details.requests.isEmpty());
    }

    @Test
    public void conflictingKeyOrKeyInUserTextCannotIdentifyAThumbnail() throws Exception {
        Card card = new Card();
        String marker = "shorts-shelf-item-" + ID;
        byte[] other = encodeString(3, "https://i.ytimg.com/vi_lc/" + NEXT + "/hqdefault.jpg");
        for (byte[] data : List.of(keyed(marker, TITLE, "0:47", other),
                keyed("regular", TITLE, "0:47", encodeString(8, marker)),
                keyed(marker, TITLE, "0:47", encodeString(8, "yt_outline_live_black_24")))) {
            card.load(data);
            card.mount(TITLE);
            card.bind();
            assertFalse(ShortsDurationPatch.hasBadges(card));
        }
    }

    @Test
    public void localizedUrlOnTypedShortDoesNotRequireAKey() throws Exception {
        Card card = new Card();
        card.load(encodeMessage(519005951, encodeMessage(17, concat(
                encodeString(1, "https://i.ytimg.com/vi_lc/" + ID + "/sddefault_it.jpg"),
                encodeMessage(22, encodeMessage(1, encodeString(1, TITLE))), encodeString(9, "0:47")))));
        card.mount(TITLE);
        card.bind();
        assertEquals(List.of("0:47"), card.durations());
    }

    private static byte[] searchCell(String id, String title, String duration) throws IOException {
        return typedCell(true, id, title, duration);
    }

    private static byte[] typedCell(boolean search, String id, String title, String duration) throws IOException {
        byte[] image = encodeMessage(24, encodeMessage(1036, encodeMessage(1, encodeMessage(1,
                encodeString(1, "https://i.ytimg.com/vi/" + id + "/oardefault.jpg")))));
        byte[] cell = encodeMessage(search ? 519005951 : 315733268, encodeMessage(search ? 17 : 30,
                concat(encodeString(1, "shorts-shelf-item-" + id),
                        encodeString(4, search ? "Search accessibility" : "Shelf accessibility"),
                        encodeMessage(22, encodeMessage(1, encodeString(1, title))),
                        image, encodeString(9, duration))));
        return encodeMessage(1, encodeMessage(168777401, encodeMessage(5, cell)));
    }

    private static class SearchPhoto extends Drawable {
        final Paint paint = new Paint();
        @Override public void draw(Canvas canvas) { canvas.drawRect(getBounds(), paint); }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    private static final class SearchOverlay extends SearchPhoto {}

    private static class DeliveredPhoto extends SearchPhoto implements ShortsImageProof.Pixels {
        final Bitmap pixels;

        DeliveredPhoto() {
            this(Bitmap.createBitmap(24, 32, Bitmap.Config.ARGB_8888));
        }

        DeliveredPhoto(Bitmap pixels) {
            this.pixels = pixels;
        }

        @Override public Bitmap rvxBitmap() { return pixels; }
    }

    private static final class ProcessedGradient extends DeliveredPhoto {
        ProcessedGradient() {
            super(Bitmap.createBitmap(1, 1, Bitmap.Config.ALPHA_8));
        }
    }

    private record Delivery(String rvxSource, boolean rvxProcessorOnly) implements ShortsImageProof.Target {}

    private static void deliver(Drawable image, String id) {
        ShortsImageProof.onDelivered(new Delivery("https://i.ytimg.com/vi_webp/" + id + "/oar.webp", false), image);
    }

    private static void deliverStyle(Drawable image) {
        ShortsImageProof.onDelivered(new Delivery(null, true), image);
    }

    private static Photo mountDelivered(Card card, Drawable photo, Drawable treatment, boolean reversed) {
        card.units.clear();
        Photo first = addLayer(card, new Rect(0, 0, 150, 250), reversed ? treatment : photo);
        Photo last = addLayer(card, new Rect(0, 0, 150, 250), reversed ? photo : treatment);
        card.mountTitle(0, TITLE);
        return reversed ? last : first;
    }

    private static TransitionDrawable fade(Drawable outgoing, Drawable incoming) {
        TransitionDrawable fade = ShortsImageProof.transition(new Drawable[] {outgoing, incoming},
                new Delivery(null, false));
        fade.setCrossFadeEnabled(true);
        fade.startTransition(200);
        return fade;
    }

    private static void frame(Photo image, Canvas canvas) {
        image.drawable.setBounds(0, 0, 16, 16);
        NativeFeedCard.onShortsImageDraw(image);
        image.rvxDraw(canvas);
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void persistentSearchFadeMustActuallyFinishDrawingAfterRetryExhaustion() throws Exception {
        for (boolean supplied : new boolean[] {true, false}) {
            for (boolean treatment : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    String wanted = supplied ? RIGHT : OLD;
                    commitOnWorker(card, searchCell(ID, TITLE, "0:47"), searchCell(NEXT, TITLE, "1:42"),
                            searchCell(wanted, TITLE, supplied ? "0:13" : ""));
                    DeliveredPhoto old = new DeliveredPhoto();
                    DeliveredPhoto incoming = new DeliveredPhoto();
                    ProcessedGradient style = new ProcessedGradient();
                    old.paint.setColor(Color.RED);
                    incoming.paint.setColor(Color.BLUE);
                    style.paint.setColor(Color.BLUE);
                    deliver(old, ID);
                    deliver(incoming, wanted);
                    deliverStyle(style);
                    TransitionDrawable fade = fade(old, treatment ? style : incoming);
                    Photo image = mountDelivered(card, treatment ? incoming : fade,
                            treatment ? fade : style, treatment);
                    if (treatment) image = (Photo) ((Layer) card.units.get(0)).rvxUnits.get(0);
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    Bitmap pixels = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(pixels);
                    frame(image, canvas);
                    assertEquals(Color.RED, pixels.getPixel(8, 8));
                    advance(90);
                    frame(image, canvas);
                    assertTrue(Color.red(pixels.getPixel(8, 8)) > 0);
                    advance(650);
                    // Time alone does not change the pixels in the layer's recording.
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    frame(image, canvas);
                    assertEquals(Color.BLUE, pixels.getPixel(8, 8));
                    advance(200);
                    assertTrue(Details.requests.isEmpty());
                    advance(700);
                    assertEquals(List.of(supplied ? "0:13" : "0:37"), card.durations());
                    for (int i = 0; i < 4; i++) frame(image, canvas);
                    int scans = card.scans;
                    advance(2100);
                    assertEquals(scans, card.scans);
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    fade.startTransition(200);
                    assertTrue(card.durations().isEmpty());
                    frame(image, canvas);
                    advance(400);
                    assertTrue(card.durations().isEmpty());
                    frame(image, canvas);
                    advance(600);
                    assertEquals(List.of(supplied ? "0:13" : "0:37"), card.durations());
                    fade.resetTransition();
                    assertTrue(card.durations().isEmpty());
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void interruptedNestedFadeCannotPublishARevokedDestinationOrBorrowAnEarlierCompletion() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"), searchCell(OLD, TITLE, ""));
            DeliveredPhoto original = new DeliveredPhoto();
            DeliveredPhoto replaced = new DeliveredPhoto();
            DeliveredPhoto incoming = new DeliveredPhoto();
            ProcessedGradient style = new ProcessedGradient();
            deliver(original, ID);
            deliver(replaced, NEXT);
            deliver(incoming, OLD);
            deliverStyle(style);
            TransitionDrawable first = fade(original, replaced);
            Photo image = mountDelivered(card, first, style, false);
            card.bind();
            Canvas canvas = new Canvas();
            frame(image, canvas);
            advance(100);
            TransitionDrawable second = fade(first, incoming);
            image.drawable = second;
            frame(image, canvas);
            advance(100);
            frame(image, canvas);
            second.startTransition(200);
            advance(2100);
            frame(image, canvas);
            advance(600);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            // Success for a different ID on the same bitmap revokes even the already wrapped image.
            deliver(new DeliveredPhoto(incoming.pixels), RIGHT);
            frame(image, canvas);
            advance(600);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            DeliveredPhoto good = new DeliveredPhoto();
            deliver(good, OLD);
            TransitionDrawable finalFade = fade(second, good);
            image.drawable = finalFade;
            frame(image, canvas);
            advance(400);
            frame(image, canvas);
            advance(100);
            finalFade.reverseTransition(200);
            advance(700);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            finalFade.startTransition(200);
            frame(image, canvas);
            advance(400);
            frame(image, canvas);
            advance(900);
            assertEquals(List.of("0:37"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void nestedDestinationMustSettleIndependentlyAndPlainTransitionsCannotGrantProof() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"), searchCell(OLD, TITLE, "0:13"));
            DeliveredPhoto old = new DeliveredPhoto();
            DeliveredPhoto next = new DeliveredPhoto();
            ProcessedGradient style = new ProcessedGradient();
            deliver(old, ID);
            deliver(next, OLD);
            deliverStyle(style);
            Drawable[] layers = {old, next};
            TransitionDrawable plain = ShortsImageProof.transition(layers, new Object());
            plain.setCrossFadeEnabled(true);
            plain.startTransition(200);
            Photo image = mountDelivered(card, plain, style, false);
            card.bind();
            Canvas canvas = new Canvas();
            frame(image, canvas);
            advance(2100);
            frame(image, canvas);
            advance(600);
            assertTrue(card.durations().isEmpty());
            TransitionDrawable inner = fade(old, next);
            image.drawable = fade(new ColorDrawable(Color.RED), inner);
            frame(image, canvas);
            advance(600);
            // Outer reaches full opacity just as the inner starts its own first frame.
            frame(image, canvas);
            advance(600);
            assertTrue(card.durations().isEmpty());
            frame(image, canvas);
            advance(600);
            assertEquals(List.of("0:13"), card.durations());
            inner.startTransition(200);
            assertTrue(card.durations().isEmpty());
            frame(image, canvas);
            advance(600);
            frame(image, canvas);
            advance(600);
            assertEquals(List.of("0:13"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    public void searchDeliverySurvivesOrdinaryRowsSkippedCommitsAndEitherLayerOrder() throws Exception {
        for (boolean reverse : new boolean[] {false, true}) {
            for (boolean skipped : new boolean[] {false, true}) {
                for (boolean supplied : new boolean[] {true, false}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 150);
                        byte[] a = searchCell(ID, TITLE, "0:47");
                        commitOnWorker(card, a);
                        DeliveredPhoto old = new DeliveredPhoto();
                        ProcessedGradient style = new ProcessedGradient();
                        deliver(old, ID);
                        deliverStyle(style);
                        mountDelivered(card, old, style, reverse);
                        card.bind();
                        assertEquals(List.of("0:47"), card.durations());
                        commitOnWorker(card, ordinary());
                        card.bind();
                        assertTrue(card.durations().isEmpty());
                        if (skipped) commitOnWorker(card, searchCell(NEXT, "Not mounted", "1:42"));
                        // A later model without a duration does not evict the supplied value for that ID.
                        String incoming = supplied ? RIGHT : OLD;
                        commitOnWorker(card, searchCell(incoming, TITLE, supplied ? "0:13" : ""));
                        // Same title and coordinates, but the old photo is still mounted. Even a completed
                        // request for a different drawable cannot transfer its ID to the old photograph.
                        DeliveredPhoto fresh = new DeliveredPhoto();
                        var done = new FutureTask<Void>(() -> {
                            deliver(fresh, incoming);
                            return null;
                        });
                        new Thread(done).start();
                        done.get(5, TimeUnit.SECONDS);
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        Photo image = mountDelivered(card, fresh, style, !reverse);
                        NativeFeedCard.onShortsImageDraw(image);
                        advance(200);
                        assertTrue(Details.requests.isEmpty());
                        advance(700);
                        assertEquals(List.of(supplied ? "0:13" : "0:37"), card.durations());
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                        image.drawable = old;
                        assertTrue(card.durations().isEmpty());
                        commitOnWorker(card, a);
                        card.bind();
                        assertEquals(List.of("0:47"), card.durations());
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void unknownSourcesAndOpaqueTinyDrawablesCannotBreakAQuarantine() throws Exception {
        for (boolean reverse : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"), searchCell(OLD, TITLE, ""));
                DeliveredPhoto fresh = new DeliveredPhoto();
                ProcessedGradient style = new ProcessedGradient();
                ShortsImageProof.onDelivered(new Delivery(null, false), style);
                ShortsImageProof.onDelivered(new Delivery("https://notytimg.com/vi/" + OLD + "/thumb", false), fresh);
                Photo image = mountDelivered(card, fresh, style, reverse);
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                deliver(fresh, OLD);
                NativeFeedCard.onShortsImageDraw(image);
                advance(700);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                // Only the styling layer paints. Its successful zero-source delivery removes the veto.
                deliverStyle(style);
                Layer layer = (Layer) card.units.get(reverse ? 0 : 1);
                NativeFeedCard.onShortsImageDraw(layer.rvxUnits.get(0));
                advance(900);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void conflictingAndMutatedDeliveredPixelsRevokeTheBadgeWithoutWaitingForLayout() throws Exception {
        for (boolean conflict : new boolean[] {true, false}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                DeliveredPhoto photo = new DeliveredPhoto();
                ProcessedGradient style = new ProcessedGradient();
                deliver(photo, ID);
                deliverStyle(style);
                Photo image = mountDelivered(card, photo, style, false);
                card.bind();
                assertEquals(List.of("0:47"), card.durations());
                DeliveredPhoto copy = new DeliveredPhoto(photo.pixels);
                if (conflict) deliver(copy, NEXT);
                else photo.pixels.eraseColor(Color.RED);
                assertTrue(card.durations().isEmpty());
                commitOnWorker(card, searchCell(NEXT, TITLE, ""));
                image.drawable = copy;
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                DeliveredPhoto newPhoto = new DeliveredPhoto();
                deliver(newPhoto, NEXT);
                image.drawable = newPhoto;
                NativeFeedCard.onShortsImageDraw(image);
                advance(900);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(List.of(NEXT), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void onlyDeliveredPixelsCanSatisfyASkippedSearchOwnerAndLateCompletion() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"), searchCell(NEXT, TITLE, "1:42"),
                    searchCell(OLD, TITLE, ""));
            DeliveredPhoto fresh = new DeliveredPhoto();
            ProcessedGradient style = new ProcessedGradient();
            deliverStyle(style);
            Photo image = mountDelivered(card, fresh, style, true);
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            Details.defer = true;
            // Success may arrive on the very same object after an untrusted first paint.
            deliver(fresh, OLD);
            NativeFeedCard.onShortsImageDraw(image);
            advance(450);
            assertEquals(List.of(OLD), Details.requests);
            deliver(new DeliveredPhoto(fresh.pixels), NEXT);
            Details.pending.onProgress(true);
            advance(600);
            assertTrue(card.durations().isEmpty());
            DeliveredPhoto verified = new DeliveredPhoto();
            deliver(verified, OLD);
            image.drawable = verified;
            NativeFeedCard.onShortsImageDraw(image);
            advance(650);
            assertEquals(List.of("0:37"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    private static Photo addLayer(Card card, Rect bounds, Drawable drawable) {
        Layer layer = new Layer(card, new Rect(bounds));
        Photo photo = new Photo(layer, bounds);
        photo.drawable = drawable;
        layer.rvxUnits.add(photo);
        card.units.add(layer);
        return photo;
    }

    private static final class Photo implements NativeFeedCard.Unit, NativeFeedCard.Image {
        private final Object owner;
        private final Rect bounds;
        Drawable drawable = new ColorDrawable(Color.BLACK);

        Photo(Object owner, Rect bounds) {
            this.owner = owner;
            this.bounds = bounds;
        }

        @Override public Object rvxOwner() { return owner; }
        @Override public Rect rvxBounds() { return bounds; }
        @Override public Drawable rvxDrawable() { return drawable; }
        @Override public void rvxDraw(Canvas canvas) { drawable.draw(canvas); }
    }

    private static final class Title implements NativeFeedCard.Unit, NativeFeedCard.Text {
        final Object owner;
        final Rect bounds;
        String value;
        int ownerReads;

        Title(Object owner, Rect bounds, String value) {
            this.owner = owner;
            this.bounds = bounds;
            this.value = value;
        }

        @Override public Object rvxOwner() {
            ownerReads++;
            return owner;
        }
        @Override public Rect rvxBounds() { return bounds; }
        @Override public String rvxText() {
            if (owner instanceof Card card) card.labelReads++;
            return value;
        }
        @Override public void rvxDraw(Canvas canvas) {
            canvas.drawText(value, bounds.left, bounds.bottom, new Paint());
        }
    }

    private record Layer(Object rvxOwner, Rect rvxBounds, List<NativeFeedCard.Unit> rvxUnits)
            implements NativeFeedCard.Owner, NativeFeedCard.Unit {
        Layer(Object owner, Rect bounds) {
            this(owner, bounds, new ArrayList<>());
        }

        @Override public void rvxDraw(Canvas canvas) {
            for (var unit : rvxUnits) unit.rvxDraw(canvas);
        }
    }

    private static final class Node extends FrameLayout implements NativeFeedCard.Owner {
        final List<NativeFeedCard.Unit> units = new ArrayList<>();

        Node() {
            super(RuntimeEnvironment.getApplication());
        }

        @Override public List<?> rvxUnits() { return units; }
    }

    private static final class Processor implements NativeFeedCard.Processor {
        final List<String> accepted = new ArrayList<>();
        Runnable duringCommit;

        @Override public void rvxSetElement(byte[] bytes, long retained, boolean reset) {
            accepted.add("raw:" + retained + ":" + reset);
            if (duringCommit != null) duringCommit.run();
        }

        @Override public void rvxSetElement(byte[] bytes, long retained, boolean reset, int w, int h, boolean flag) {
            accepted.add("measured:" + retained + ":" + reset + ":" + w + ":" + h + ":" + flag);
        }

        @Override public void rvxSetElement(long message, long arena, long retained, boolean reset) {
            accepted.add("parsed:" + message + ":" + arena + ":" + retained + ":" + reset);
        }

        @Override public void rvxSetElement(long message, long arena, long retained, boolean reset,
                                            int w, int h, boolean flag) {
            throw new IllegalStateException("native rejection");
        }
    }

    private static final class Card extends FrameLayout implements NativeFeedCard.Owner {
        private final Processor processor = new Processor();
        private final List<NativeFeedCard.Unit> units = new ArrayList<>();
        int scans;
        int labelReads;

        Card() {
            super(RuntimeEnvironment.getApplication());
            layout(0, 0, 150, 260);
            NativeFeedCard.attach(processor, this);
        }

        @Override
        public List<?> rvxUnits() {
            scans++;
            return units;
        }

        // A paint-unit mount does not trigger a View layout or a new model callback.
        void mount(String... titles) {
            units.clear();
            int x = 0;
            for (String title : titles) {
                units.add(new Photo(this, new Rect(x, 0, x + 150, 260)));
                units.add(new Title(this, new Rect(x + 8, 193, x + 138, 215), title));
                x += 160;
            }
        }

        void mountTitle(int column, String text) {
            int x = column * 160;
            units.add(new Title(this, new Rect(x + 8, 193, x + 138, 215), text));
        }

        void replaceBitmap(int column) {
            photo(column).drawable = new BitmapDrawable(getResources(),
                    Bitmap.createBitmap(24, 32, Bitmap.Config.ARGB_8888));
        }

        Photo photo(int column) {
            return (Photo) units.get(2 * column);
        }

        void load(byte[] bytes) {
            var state = NativeFeedCard.state(processor);
            var analysis = FeedVideoCardsPatch.analyzeCard(bytes, true);
            state.replaceShorts(analysis, state.observe(this, analysis));
        }

        void loadOnWorker(byte[]... models) throws Exception {
            var update = new FutureTask<Void>(() -> {
                for (byte[] bytes : models) load(bytes);
                return null;
            });
            new Thread(update).start();
            update.get(5, TimeUnit.SECONDS);
        }

        // RenderNext draws each image on the same canvas, in list order, before the badge overlay.
        void paintImages(Bitmap bitmap) {
            Canvas canvas = new Canvas(bitmap);
            for (var unit : units) {
                if (!(unit instanceof Photo photo)) continue;
                photo.drawable.setBounds(photo.bounds);
                NativeFeedCard.onShortsImageDraw(photo);
                photo.rvxDraw(canvas);
            }
        }

        void paintThumbnail() {
            NativeFeedCard.onShortsImageDraw(photo(0));
            photo(0).rvxDraw(new Canvas());
        }

        void bind() {
            NativeFeedCard.bindShorts(this, NativeFeedCard.currentShorts(processor));
        }

        List<Rect> badges() {
            class Capture extends Canvas {
                final List<Rect> drawn = new ArrayList<>();
                @Override public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
                    Rect bounds = new Rect();
                    rect.round(bounds);
                    drawn.add(bounds);
                }
            }
            Capture canvas = new Capture();
            draw(canvas);
            return canvas.drawn;
        }

        List<String> durations() {
            class Capture extends Canvas {
                final List<String> drawn = new ArrayList<>();
                @Override public void drawText(String text, float x, float y, Paint paint) { drawn.add(text); }
            }
            Capture canvas = new Capture();
            draw(canvas);
            return canvas.drawn;
        }
    }

    private static void advance(long milliseconds) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(milliseconds, TimeUnit.MILLISECONDS);
    }

    private static Card attachedCard(Activity activity, int width) {
        var content = new FrameLayout(activity);
        Card card = new Card();
        content.addView(card, new FrameLayout.LayoutParams(width, 260));
        activity.setContentView(content);
        View decor = activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 480, 640);
        advance(40);
        Object window = ReflectionHelpers.getField(decor, "mAttachInfo");
        ReflectionHelpers.setField(window, "mWindowVisibility", View.VISIBLE);
        assertTrue(card.isAttachedToWindow());
        return card;
    }

    @Test
    public void rejectedParsedWorkerLeavesMountedBadgeUntilNextSuccessfulNativeCommit() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            Processor processor = card.processor;
            byte[] stale = lockup(3, OLD, TITLE, "");
            byte[] current = lockup(3, ID, TITLE, "0:47");
            byte[] fresh = lockup(3, NEXT, TITLE, "1:42");
            NativeFeedCard.setElement(processor, current, 13L, true, 150, 260, false);
            card.mount(TITLE);
            advance(100);
            var mounted = NativeFeedCard.currentShorts(processor);
            assertEquals(List.of("0:47"), card.durations());
            // CheckNativeAdmission covers stock's early exits. Even an admitted worker whose JNI call
            // throws must not retire B or offer A's lookup while B's image stays mounted.
            FutureTask<Void> rejected = new FutureTask<>(() -> {
                var ex = assertThrows(IllegalStateException.class, () -> NativeFeedCard.setParsed(processor,
                        (NativeFeedCard.Parsed) () -> stale, 21L, 22L, 23L, false, 150, 260, true));
                assertEquals("native rejection", ex.getMessage());
                return null;
            });
            new Thread(rejected).start();
            rejected.get(5, TimeUnit.SECONDS);
            assertSame(mounted, NativeFeedCard.currentShorts(processor));
            assertTrue(mounted.current());
            assertEquals(List.of("0:47"), card.durations());
            card.paintThumbnail();
            advance(2100);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());

            NativeFeedCard.setParsed(processor, (NativeFeedCard.Parsed) () -> fresh, 31L, 32L, 33L, false);
            assertFalse(mounted.current());
            assertTrue(card.durations().isEmpty());
            card.replaceBitmap(0);
            advance(550);
            assertEquals(List.of("1:42"), card.durations());
            assertEquals(List.of("measured:13:true:150:260:false", "parsed:31:32:33:false"), processor.accepted);
            assertTrue(Details.requests.isEmpty());
        }
    }

    private static void commitOnWorker(Card card, byte[]... elements) throws Exception {
        var task = new FutureTask<Void>(() -> {
            for (byte[] bytes : elements) {
                NativeFeedCard.setParsed(card.processor, (NativeFeedCard.Parsed) () -> bytes, 11L, 12L, 13L, false);
            }
            return null;
        });
        new Thread(task).start();
        task.get(5, TimeUnit.SECONDS);
    }

    private static byte[] tile(boolean search, String id, String name, String duration) throws IOException {
        return search ? searchCell(id, name, duration) : lockup(3, id, name, duration);
    }

    private static Photo[] mountTile(Card card, boolean search, String title) {
        if (!search) {
            card.mount(title);
            return new Photo[] { card.photo(0) };
        }
        Photo lower = addLayer(card, new Rect(0, 0, 150, 250), new SearchPhoto());
        Photo upper = addLayer(card, new Rect(0, 0, 150, 250), new SearchOverlay());
        card.mountTitle(0, title);
        return new Photo[] { lower, upper };
    }

    @Test
    public void repeatedAcceptedOwnerBeforeFirstPaintKeepsFirstImageEligibleAndUsesNewestMetadata() throws Exception {
        for (boolean search : new boolean[] {false, true}) {
            for (boolean changed : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card,
                            tile(search, ID, changed ? "Earlier title" : TITLE, changed ? "0:23" : "0:47"),
                            tile(search, ID, TITLE, "0:47"));
                    Photo[] images = mountTile(card, search, TITLE);
                    NativeFeedCard.onShortsImageDraw(images[0]);
                    card.bind();
                    assertEquals(List.of("0:47"), card.durations());
                    advance(2100);
                    assertEquals(List.of("0:47"), card.durations());

                    commitOnWorker(card, tile(search, NEXT, TITLE, "1:42"));
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    for (int i = 0; i < images.length; i++) {
                        images[i].drawable = search ? layerImage(i) : new ColorDrawable(Color.BLUE);
                        NativeFeedCard.onShortsImageDraw(images[i]);
                        advance(550);
                        if (i + 1 < images.length) assertTrue(card.durations().isEmpty());
                    }
                    assertEquals(List.of("1:42"), card.durations());
                    assertTrue(Details.requests.isEmpty());
                }
            }
        }
    }

    @Test
    public void repeatedOwnerCannotWashAwayAnUnobservedWorkerReplacement() throws Exception {
        for (boolean search : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, tile(search, ID, TITLE, "0:47"));
                Photo[] images = mountTile(card, search, TITLE);
                // A has mounted but has not painted. Neither copy of B may claim those pixels.
                commitOnWorker(card, tile(search, OLD, "Earlier title", ""), tile(search, OLD, TITLE, ""));
                NativeFeedCard.onShortsImageDraw(images[0]);
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                for (int i = 0; i < images.length; i++) {
                    images[i].drawable = search ? layerImage(i) : new ColorDrawable(Color.BLUE);
                    NativeFeedCard.onShortsImageDraw(images[i]);
                }
                advance(900);
                assertEquals(List.of(OLD), Details.requests);
                assertEquals(List.of("0:37"), card.durations());
            }
            Details.requests.clear();
        }
    }

    @Test
    public void onlyTheChangedColumnNeedsPredecessorEvidenceAfterRepeatedMixedWrites() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            commitOnWorker(card,
                    concat(lockup(3, ID, "Before", "0:23"), lockup(3, NEXT, TITLE, "1:42")),
                    concat(lockup(3, ID, "After", "0:47"), lockup(3, OLD, TITLE, "")),
                    concat(lockup(3, ID, "After", "0:47"), lockup(3, OLD, TITLE, "")));
            card.mount("After", TITLE);
            card.bind();
            advance(2100);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());
            card.replaceBitmap(1);
            NativeFeedCard.onShortsImageDraw(card.photo(1));
            advance(900);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:47", "0:37"), card.durations());
        }
    }

    @Test
    public void returningOwnerDoesNotAuthorizeAnUnseenLayerFromAnInterveningWorker() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
            addLayer(card, new Rect(0, 0, 150, 250), new SearchPhoto());
            card.mountTitle(0, TITLE);
            card.bind();
            assertEquals(List.of("0:47"), card.durations());
            commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"), searchCell(ID, TITLE, "0:47"));
            Photo pending = addLayer(card, new Rect(0, 0, 150, 250), new SearchOverlay());
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            pending.drawable = new SearchOverlay();
            NativeFeedCard.onShortsImageDraw(pending);
            advance(550);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    private static byte[] ordinary() throws IOException {
        return lockup(1, RIGHT, "Ordinary video", "4:15");
    }

    @Test
    public void intermediateEmptyWritesDoNotConfirmAnUnseenRetainedImage() throws Exception {
        for (boolean search : new boolean[] {false, true}) {
            for (boolean supplied : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, tile(search, ID, TITLE, "0:47"));
                    Photo[] images = mountTile(card, search, TITLE);
                    String id = supplied ? NEXT : OLD;
                    byte[] next = tile(search, id, TITLE, supplied ? "1:42" : "");
                    commitOnWorker(card, ordinary(), encodeString(1, "unknown"), ordinary(), next, next.clone());
                    NativeFeedCard.onShortsImageDraw(images[0]);
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    for (int i = 0; i < images.length; i++) {
                        images[i].drawable = search ? layerImage(i) : new ColorDrawable(Color.BLUE);
                        NativeFeedCard.onShortsImageDraw(images[i]);
                        advance(900);
                        if (i + 1 < images.length) {
                            assertTrue(card.durations().isEmpty());
                            assertTrue(Details.requests.isEmpty());
                        }
                    }
                    assertEquals(supplied ? List.of("1:42") : List.of("0:37"), card.durations());
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void nonShortBindWithRetainedPixelsPreservesSameOwnerButEmptyRendererAllowsNewOwner() throws Exception {
        for (boolean search : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, tile(search, ID, "Before", "0:23"));
                mountTile(card, search, TITLE);
                commitOnWorker(card, ordinary());
                advance(600);
                assertTrue(card.durations().isEmpty());
                commitOnWorker(card, tile(search, ID, TITLE, "0:47"));
                advance(600);
                assertEquals(List.of("0:47"), card.durations());

                commitOnWorker(card, ordinary());
                card.units.clear();
                NativeFeedCard.layout(card);
                advance(600);
                commitOnWorker(card, tile(search, NEXT, TITLE, "1:42"));
                Photo[] images = mountTile(card, search, TITLE);
                NativeFeedCard.onShortsImageDraw(images[0]);
                card.bind();
                assertEquals(List.of("1:42"), card.durations());
                assertTrue(Details.requests.isEmpty());
            }
        }
    }

    @Test
    public void temporarilyIneligibleChildIsNotEvidenceThatTheImageLeftTheRenderer() throws Exception {
        for (int mode = 0; mode < 5; mode++) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, lockup(3, ID, TITLE, "0:47"));
                Node child = new Node();
                card.addView(child, new FrameLayout.LayoutParams(150, 260));
                child.layout(0, 0, 150, 260);
                Layer layer = new Layer(child, new Rect(0, 0, 150, 260));
                child.units.add(layer);
                Photo image = new Photo(layer, new Rect(0, 0, 150, 260));
                layer.rvxUnits.add(image);
                layer.rvxUnits.add(new Title(layer, new Rect(8, 193, 138, 215), TITLE));
                Drawable outgoing = image.drawable;
                switch (mode) {
                    case 0 -> child.setVisibility(View.INVISIBLE);
                    case 1 -> image.bounds.setEmpty();
                    case 2 -> image.bounds.set(0, 0, 150, 90);
                    case 3 -> image.drawable = null;
                    case 4 -> image.drawable = new ColorDrawable(Color.TRANSPARENT);
                }
                commitOnWorker(card, ordinary());
                NativeFeedCard.layout(card);
                advance(600);
                commitOnWorker(card, lockup(3, OLD, TITLE, ""));
                child.setVisibility(View.VISIBLE);
                image.bounds.set(0, 0, 150, 260);
                image.drawable = outgoing;
                NativeFeedCard.onShortsImageDraw(image);
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                image.drawable = new ColorDrawable(Color.BLUE);
                NativeFeedCard.onShortsImageDraw(image);
                advance(900);
                assertEquals(List.of(OLD), Details.requests);
                assertEquals(List.of("0:37"), card.durations());

                // Removing the unit, not the child or its title, is sufficient for a fresh cold bind.
                commitOnWorker(card, ordinary());
                layer.rvxUnits.remove(image);
                NativeFeedCard.layout(card);
                advance(600);
                commitOnWorker(card, lockup(3, NEXT, TITLE, "1:42"));
                Photo fresh = new Photo(layer, new Rect(image.bounds));
                layer.rvxUnits.add(0, fresh);
                NativeFeedCard.onShortsImageDraw(fresh);
                card.bind();
                assertEquals(List.of("1:42"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    private static void commitNow(Card card, byte[] bytes) {
        NativeFeedCard.setParsed(card.processor, (NativeFeedCard.Parsed) () -> bytes, 21L, 22L, 23L, true);
    }

    @Test
    public void synchronousReplacementRequiresEvidenceForEachPreviouslyUnseenColumn() throws Exception {
        for (int mode = 0; mode < 5; mode++) {
            boolean neighbor = mode != 0;
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), neighbor ? 310 : 150);
                byte[] outgoing = lockup(3, NEXT, TITLE, "1:42");
                byte[] incoming = lockup(3, OLD, TITLE, "");
                commitOnWorker(card, neighbor ? concat(lockup(3, RIGHT, "Left", "0:35"), outgoing) : outgoing);
                if (neighbor) card.mount("Left");
                Node child = new Node();
                int x = neighbor ? 160 : 0;
                var params = new FrameLayout.LayoutParams(150, 260);
                params.leftMargin = x;
                card.addView(child, params);
                child.layout(x, 0, x + 150, 260);
                Photo delayed = new Photo(child, new Rect(0, 0, 150, 260));
                child.units.add(delayed);
                child.units.add(new Title(child, new Rect(8, 193, 138, 215), TITLE));
                Drawable original = delayed.drawable;
                switch (mode) {
                    case 0, 1 -> child.setVisibility(View.INVISIBLE);
                    case 2 -> delayed.bounds.set(0, 0, 150, 90);
                    case 3 -> delayed.drawable = null;
                    case 4 -> delayed.drawable = new ColorDrawable(Color.TRANSPARENT);
                }
                commitNow(card, neighbor ? concat(lockup(3, ID, "Left", "0:47"), incoming) : incoming);
                if (neighbor) card.replaceBitmap(0);
                child.setVisibility(View.VISIBLE);
                delayed.bounds.set(0, 0, 150, 260);
                delayed.drawable = original;
                NativeFeedCard.onShortsImageDraw(delayed);
                card.bind();
                advance(2100);
                assertEquals(neighbor ? List.of("0:47") : List.of(), card.durations());
                assertTrue(Details.requests.isEmpty());
                delayed.drawable = new ColorDrawable(Color.BLUE);
                NativeFeedCard.onShortsImageDraw(delayed);
                advance(900);
                assertEquals(neighbor ? List.of("0:47", "0:37") : List.of("0:37"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void synchronousSearchReplacementChecksEachLayerAndRecognizesActualRemoval() throws Exception {
        for (int missing = 0; missing < 2; missing++) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                Photo[] layers = mountTile(card, true, TITLE);
                Photo delayed = layers[missing];
                delayed.bounds.setEmpty();
                commitNow(card, searchCell(NEXT, TITLE, "1:42"));
                layers[1 - missing].drawable = layerImage(1 - missing);
                delayed.bounds.set(0, 0, 150, 250);
                NativeFeedCard.onShortsImageDraw(delayed);
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                delayed.drawable = layerImage(missing);
                NativeFeedCard.onShortsImageDraw(delayed);
                advance(550);
                assertEquals(List.of("1:42"), card.durations());

                card.units.clear();
                commitNow(card, searchCell(ID, TITLE, "0:47"));
                mountTile(card, true, TITLE);
                card.bind();
                assertEquals(List.of("0:47"), card.durations());
                // The setter's coalesced bind must preserve the immediate result on the same mount.
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                assertEquals(List.of("0:47"), card.durations());
                assertTrue(Details.requests.isEmpty());
            }
        }
    }

    @Test
    public void processorHandoffThroughAnUnknownModelKeepsTheRootOwnershipBoundary() throws Exception {
        for (boolean search : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, tile(search, ID, TITLE, "0:47"));
                Photo[] images = mountTile(card, search, TITLE);
                commitOnWorker(card, encodeString(1, "unknown"));
                Processor replacement = new Processor();
                NativeFeedCard.setElement(replacement, tile(search, NEXT, TITLE, "1:42"), 11L, false);
                NativeFeedCard.attach(replacement, card);
                NativeFeedCard.onShortsImageDraw(images[0]);
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                for (int i = 0; i < images.length; i++) {
                    images[i].drawable = search ? layerImage(i) : new ColorDrawable(Color.BLUE);
                    NativeFeedCard.onShortsImageDraw(images[i]);
                }
                advance(600);
                assertEquals(List.of("1:42"), card.durations());
            }
        }
    }

    @Test
    public void missingRightOwnerSurvivesAnIncompleteShelfAndRepeatedEmptyWrites() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            byte[] left = lockup(3, ID, "Left", "0:47");
            commitOnWorker(card, concat(left, lockup(3, NEXT, TITLE, "1:42")));
            card.mount("Left", TITLE);
            Photo delayed = card.photo(1);
            var title = card.units.remove(3);
            card.units.remove(2);
            commitOnWorker(card, left, left.clone(), ordinary(), encodeString(1, "unknown"));
            advance(600);
            commitOnWorker(card, concat(left, lockup(3, OLD, TITLE, "")));
            advance(600);
            assertEquals(List.of("0:47"), card.durations());
            card.units.add(delayed);
            card.units.add(title);
            NativeFeedCard.onShortsImageDraw(delayed);
            advance(2100);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());
            card.replaceBitmap(1);
            NativeFeedCard.onShortsImageDraw(delayed);
            advance(900);
            assertEquals(List.of("0:47", "0:37"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void synchronousInnerCommitWinsWhenTheOuterSetterUnwinds() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            byte[] inner = lockup(3, NEXT, TITLE, "1:42");
            Processor processor = card.processor;
            processor.duringCommit = () -> NativeFeedCard.setParsed(processor,
                    (NativeFeedCard.Parsed) () -> inner, 21L, 22L, 23L, true);
            NativeFeedCard.setElement(processor, lockup(3, OLD, TITLE, ""), 10L, false);
            card.mount(TITLE);
            advance(900);
            assertEquals(List.of("raw:10:false", "parsed:21:22:23:true"), processor.accepted);
            assertEquals(List.of("1:42"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    public void stationaryRebindBeforeAnyImageMountsShowsOnlyTheNewDuration() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, OLD, "Old Short", ""));
            card.mount("Old Short");
            card.bind();
            assertTrue(ShortsDurationPatch.hasBadges(card));
            card.load(lockup(3, NEXT, "New Short", "0:52"));
            card.mount();
            card.bind();
            assertFalse(ShortsDurationPatch.hasBadges(card));
            advance(350);
            card.mount("New Short");
            advance(550);
            assertEquals(List.of("0:52"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    private static byte[] shelf() throws IOException {
        return concat(lockup(3, NEXT, "Left Short", "0:52"), lockup(3, RIGHT, "Right Short", ""));
    }

    private static List<String> shelfPills(int column, String duration) {
        return column == 0 ? List.of(duration, "0:52") : List.of("0:52", duration);
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void ordinaryShelfWaitsForVisibleDeliveryAndMatchingWorkerInEitherOrder() throws Exception {
        for (int column = 0; column < 2; column++) {
            for (boolean early : new boolean[] {false, true}) {
                for (boolean supplied : new boolean[] {true, false}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 310);
                        commitOnWorker(card, watchRow(column, ID, "0:47"));
                        card.mount(column == 0 ? TITLE : "Kept", column == 0 ? "Kept" : TITLE);
                        Photo image = card.photo(column);
                        DeliveredPhoto old = new DeliveredPhoto();
                        old.paint.setColor(Color.RED);
                        deliver(old, ID);
                        image.drawable = old;
                        card.bind();
                        assertEquals(shelfPills(column, "0:47"), card.durations());
                        Rect kept = card.badges().get(1 - column);
                        String incoming = supplied ? RIGHT : OLD;
                        byte[] row = watchRow(column, incoming, supplied ? "0:13" : "");
                        if (!early) commitOnWorker(card, row);
                        DeliveredPhoto next = new DeliveredPhoto();
                        next.paint.setColor(Color.BLUE);
                        deliver(next, incoming);
                        TransitionDrawable transition = fade(old, next);
                        image.drawable = transition;
                        card.bind();
                        advance(2100);
                        assertEquals(List.of("0:52"), card.durations());
                        assertEquals(List.of(kept), card.badges());
                        assertTrue(Details.requests.isEmpty());
                        Bitmap pixels = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
                        Canvas canvas = new Canvas(pixels);
                        frame(image, canvas);
                        assertEquals(Color.RED, pixels.getPixel(8, 8));
                        advance(700);
                        assertEquals(List.of("0:52"), card.durations());
                        assertTrue(Details.requests.isEmpty());
                        frame(image, canvas);
                        assertEquals(Color.BLUE, pixels.getPixel(8, 8));
                        if (early) {
                            // B's pixels have fully settled, but A still owns the accepted model.
                            advance(2100);
                            assertEquals(List.of("0:52"), card.durations());
                            assertTrue(Details.requests.isEmpty());
                            commitOnWorker(card, row);
                            card.bind();
                        }
                        advance(200);
                        assertTrue(Details.requests.isEmpty());
                        advance(700);
                        String expected = supplied ? "0:13" : "0:37";
                        assertEquals(shelfPills(column, expected), card.durations());
                        assertEquals(kept, card.badges().get(1 - column));
                        transition.startTransition(200);
                        assertEquals(List.of("0:52"), card.durations());
                        frame(image, canvas);
                        advance(500);
                        assertEquals(List.of("0:52"), card.durations());
                        frame(image, canvas);
                        advance(500);
                        assertEquals(shelfPills(column, expected), card.durations());
                        deliver(new DeliveredPhoto(next.pixels), NEXT);
                        assertEquals(List.of("0:52"), card.durations());
                        frame(image, canvas);
                        advance(2100);
                        assertEquals(List.of("0:52"), card.durations());
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void earlyDirectShelfDeliveryCannotBeRelabeledOrUseAForeignLateResponse() throws Exception {
        for (int column = 0; column < 2; column++) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 310);
                commitOnWorker(card, watchRow(column, ID, "0:47"));
                card.mount(column == 0 ? TITLE : "Kept", column == 0 ? "Kept" : TITLE);
                card.bind();
                Photo image = card.photo(column);
                DeliveredPhoto incoming = new DeliveredPhoto();
                deliver(incoming, OLD);
                image.drawable = incoming;
                NativeFeedCard.onShortsImageDraw(image);
                advance(2100);
                assertEquals(List.of("0:52"), card.durations());
                assertTrue(Details.requests.isEmpty());
                Details.defer = true;
                commitOnWorker(card, watchRow(column, NEXT, "1:42"), watchRow(column, OLD, ""));
                card.bind();
                advance(410);
                assertEquals(List.of(OLD), Details.requests);
                DeliveredPhoto foreign = new DeliveredPhoto();
                deliver(foreign, NEXT);
                image.drawable = foreign;
                Details.pending.onProgress(true);
                advance(600);
                assertEquals(List.of("0:52"), card.durations());
                card.bind();
                advance(2100);
                assertEquals(List.of("0:52"), card.durations());
                image.drawable = incoming;
                NativeFeedCard.onShortsImageDraw(image);
                advance(650);
                assertEquals(shelfPills(column, "0:37"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void deliveredPartialShelfStillRequiresItsOwnLateTitle() throws Exception {
        for (int column = 0; column < 2; column++) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 310);
                commitOnWorker(card, watchRow(column, ID, "0:47"));
                card.mount(column == 0 ? TITLE : "Kept", column == 0 ? "Kept" : TITLE);
                card.bind();
                Photo image = card.photo(column);
                DeliveredPhoto incoming = new DeliveredPhoto();
                deliver(incoming, OLD);
                image.drawable = incoming;
                Title title = (Title) card.units.get(2 * column + 1);
                title.value = column == 0 ? "Old title" : "Kept";
                card.units.clear();
                card.units.add(image);
                card.units.add(title);
                commitOnWorker(card, watchRow(column, OLD, ""));
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                title.value = TITLE;
                NativeFeedCard.onShortsTextDraw(title);
                advance(850);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(144 + 160 * column, card.badges().get(0).right);
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    private enum StyleChange { REMOVE, MOVE, REPLACE }
    private enum LookupPhase { DWELL, QUEUED, SENT }

    @Test
    public void departedShelfStyleCannotCancelTheOnlyLookupForever() throws Exception {
        for (int column = 0; column < 2; column++) {
            for (StyleChange change : StyleChange.values()) {
                for (LookupPhase phase : LookupPhase.values()) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 310);
                        commitOnWorker(card, watchRow(column, OLD, ""));
                        card.mount(column == 0 ? TITLE : "Kept", column == 0 ? "Kept" : TITLE);
                        ProcessedGradient old = new ProcessedGradient();
                        deliverStyle(old);
                        Photo layer = addLayer(card, new Rect(card.photo(column).bounds), old);
                        Details.queueNext = phase == LookupPhase.QUEUED;
                        Details.defer = phase == LookupPhase.SENT;
                        int before = Details.dispatches;
                        card.bind();
                        advance(phase == LookupPhase.DWELL ? 170 : 410);
                        assertEquals(List.of("0:52"), card.durations());
                        Rect neighbor = card.badges().get(0);
                        assertEquals(phase == LookupPhase.SENT ? List.of(OLD) : List.of(), Details.requests);
                        switch (change) {
                            case REMOVE -> card.units.remove(layer.owner);
                            case MOVE -> layer.bounds.offset(340, 0);
                            case REPLACE -> {
                                ProcessedGradient replacement = new ProcessedGradient();
                                deliverStyle(replacement);
                                layer.drawable = replacement;
                            }
                        }
                        // The differential update did not touch the host, title, photograph or model.
                        deliver(new DeliveredPhoto(old.pixels), NEXT);
                        NativeFeedCard.onShortsImageDraw(card.photo(column));
                        if (phase == LookupPhase.QUEUED) {
                            Details.runWorker();
                            assertTrue(Details.requests.isEmpty());
                        } else if (phase == LookupPhase.SENT) {
                            Details.pending.onProgress(true);
                        }
                        advance(2600);
                        assertEquals(shelfPills(column, "0:37"), card.durations());
                        assertEquals(neighbor, card.badges().get(1 - column));
                        assertEquals(List.of(OLD), Details.requests);
                        assertEquals(before + (phase == LookupPhase.QUEUED ? 2 : 1), Details.dispatches);
                        int scans = card.scans;
                        advance(2100);
                        assertEquals(scans, card.scans);
                        assertEquals(List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                    Details.defer = false;
                    Details.pending = null;
                }
            }
        }
    }

    @Test
    public void revokedMountedOrJustReplacedStyleBlocksQueuedWorkUntilActuallyRemoved() throws Exception {
        for (boolean replace : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 310);
                commitOnWorker(card, watchRow(1, OLD, ""));
                card.mount("Kept", TITLE);
                ProcessedGradient style = new ProcessedGradient();
                deliverStyle(style);
                Photo layer = addLayer(card, new Rect(card.photo(1).bounds), style);
                Details.queueNext = true;
                int before = Details.dispatches;
                card.bind();
                advance(400);
                assertEquals(before + 1, Details.dispatches);
                if (replace) {
                    // Only the replacement paints. Its still-valid predecessor cannot protect this request.
                    style = new ProcessedGradient();
                    deliverStyle(style);
                    layer.drawable = style;
                    NativeFeedCard.onShortsImageDraw(layer);
                }
                deliver(new DeliveredPhoto(style.pixels), NEXT);
                Details.runWorker();
                advance(2100);
                assertTrue(Details.requests.isEmpty());
                assertEquals(List.of("0:52"), card.durations());
                for (int i = 0; i < 4; i++) NativeFeedCard.onShortsImageDraw(card.photo(1));
                advance(2100);
                int settled = card.scans;
                advance(2100);
                assertEquals(settled, card.scans);
                assertEquals(before + 1, Details.dispatches);
                card.units.remove(layer.owner);
                NativeFeedCard.onShortsImageDraw(card.photo(1));
                advance(900);
                assertEquals(List.of("0:52", "0:37"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
                assertEquals(before + 2, Details.dispatches);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void newlySettledStyleThatRestartsBeforeTheWorkerMustFinishAnotherFrame() throws Exception {
        queuedStyleRestart(false);
    }

    @Test
    public void sameBitmapResizePublishesTheNewStyleLeaseToTheQueuedWorker() throws Exception {
        queuedStyleRestart(true);
    }

    private static void queuedStyleRestart(boolean resize) throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            commitOnWorker(card, watchRow(0, OLD, ""));
            card.mount(TITLE, "Kept");
            if (resize) card.replaceBitmap(0);
            Details.queueNext = true;
            card.bind();
            advance(400);
            Rect kept = card.badges().get(0);
            ProcessedGradient style = new ProcessedGradient();
            deliverStyle(style);
            TransitionDrawable late = fade(new ColorDrawable(Color.RED), style);
            Canvas canvas = new Canvas();
            // The native layer can finish recording before the parent installs it.
            late.setBounds(0, 0, 16, 16);
            late.draw(canvas);
            advance(240);
            late.draw(canvas);
            if (resize) card.photo(0).bounds.right = 120;
            Photo layer = addLayer(card, new Rect(card.photo(0).bounds), late);
            if (resize) card.bind();
            frame(layer, canvas);
            advance(60);
            late.startTransition(200);
            Details.runWorker();
            advance(2100);
            assertEquals(List.of("0:52"), card.durations());
            assertEquals(List.of(kept), card.badges());
            assertTrue(Details.requests.isEmpty());
            assertEquals(1, Details.dispatches);
            frame(layer, canvas);
            advance(600);
            assertTrue(Details.requests.isEmpty());
            frame(layer, canvas);
            advance(900);
            assertEquals(List.of("0:37", "0:52"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(2, Details.dispatches);
            assertEquals(resize ? 114 : 144, card.badges().get(0).right);
            assertEquals(kept, card.badges().get(1));
        }
    }

    @Test
    public void sameBitmapResizeKeepsTheQueuedLookupButRemovalRevokesIt() throws Exception {
        for (boolean remove : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 310);
                commitOnWorker(card, watchRow(1, OLD, ""));
                card.mount("Kept", TITLE);
                card.replaceBitmap(1);
                Photo photo = card.photo(1);
                Details.queueNext = true;
                int before = Details.dispatches;
                card.bind();
                advance(400);
                Rect kept = card.badges().get(0);
                photo.bounds.right = 280;
                card.bind();
                if (remove) {
                    card.units.remove(photo);
                    card.bind();
                }
                Details.runWorker();
                advance(100);
                assertEquals(before + 1, Details.dispatches);
                if (remove) {
                    assertTrue(Details.requests.isEmpty());
                    assertEquals(List.of(kept), card.badges());
                    card.units.add(2, photo);
                    card.bind();
                    advance(600);
                }
                assertEquals(List.of(OLD), Details.requests);
                assertEquals(List.of("0:52", "0:37"), card.durations());
                assertEquals(kept, card.badges().get(0));
                assertEquals(274, card.badges().get(1).right);
                assertEquals(before + (remove ? 2 : 1), Details.dispatches);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void shelfStyleRestartCannotResetTheOtherColumnsDwell() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            commitOnWorker(card, concat(typedCell(false, ID, TITLE, "0:47"), typedCell(false, OLD, "Next", "")));
            card.mount(TITLE, "Next");
            ProcessedGradient left = new ProcessedGradient();
            ProcessedGradient right = new ProcessedGradient();
            deliverStyle(left);
            deliverStyle(right);
            TransitionDrawable treatment = fade(new ColorDrawable(Color.RED), left);
            Photo layer = addLayer(card, new Rect(0, 0, 150, 260), treatment);
            Photo peerLayer = addLayer(card, new Rect(160, 0, 310, 260), right);
            card.bind();
            Canvas canvas = new Canvas();
            frame(layer, canvas);
            advance(220);
            frame(layer, canvas);
            advance(40);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());
            treatment.startTransition(200);
            frame(layer, canvas);
            advance(100);
            assertEquals(List.of(OLD), Details.requests);
            advance(500);
            assertEquals(List.of("0:37"), card.durations());
            frame(layer, canvas);
            advance(600);
            assertEquals(List.of("0:47", "0:37"), card.durations());
            frame(layer, canvas);
            frame(peerLayer, canvas);
            int scans = card.scans;
            advance(2100);
            assertEquals(scans, card.scans);
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void earlyDeliveredSearchMemberCannotAuthorizeAnUnprovenPeerOrLoseItsOwner() throws Exception {
        for (boolean reversed : new boolean[] {true, false}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                DeliveredPhoto old = new DeliveredPhoto();
                deliver(old, ID);
                Photo image = mountDelivered(card, old, new SearchOverlay(), reversed);
                Photo peer = (Photo) ((Layer) card.units.get(reversed ? 0 : 1)).rvxUnits.get(0);
                card.bind();
                assertEquals(List.of("0:47"), card.durations());
                DeliveredPhoto next = new DeliveredPhoto();
                deliver(next, OLD);
                image.drawable = next;
                NativeFeedCard.onShortsImageDraw(image);
                advance(600);
                assertTrue(card.durations().isEmpty());
                commitOnWorker(card, searchCell(OLD, TITLE, ""));
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                peer.drawable = new SearchOverlay();
                NativeFeedCard.onShortsImageDraw(peer);
                advance(900);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void stationaryPartialShelfKeepsMountedBadgeAndFetchesOnlyTheLateColumn() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            card.load(lockup(3, OLD, "Old Short", ""));
            card.mount("Old Short");
            card.bind();
            card.load(shelf());
            card.mount("Left Short");
            card.bind();
            advance(550);
            assertEquals(List.of("0:52"), card.durations());
            assertTrue(Details.requests.isEmpty());
            card.mount("Left Short", "Right Short");
            advance(950);
            assertEquals(List.of(RIGHT), Details.requests);
            assertEquals(List.of("0:52", "0:37"), card.durations());
        }
    }

    @Test
    public void permanentlyMissingAllOrSomeImagesStopsScanning() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            for (int mounted = 0; mounted <= 1; mounted++) {
                card.load(shelf());
                if (mounted == 1) card.mount("Left Short");
                card.bind();
                int first = card.scans;
                advance(2000);
                int settled = card.scans;
                assertTrue(settled > first);
                advance(3000);
                assertEquals(settled, card.scans);
                assertEquals(mounted, card.durations().size());
                assertTrue(Details.requests.isEmpty());
            }
        }
    }

    @Test
    public void matchingClockTitleWaitsPastDwellForTheNewThumbnailWithoutALayout() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.bind();
            assertEquals(List.of("0:47"), card.durations());

            card.load(lockup(3, OLD, TITLE, ""));
            card.bind();
            advance(850);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            card.mount(TITLE);
            card.photo(0).drawable = new ColorDrawable(Color.BLUE);
            advance(350);
            assertTrue(Details.requests.isEmpty());
            advance(300);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:37"), card.durations());
        }
    }

    @Test
    public void partialRebindChecksEachThumbnailEvenWhenTheUnitAndTitleAreReused() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            card.load(concat(lockup(3, ID, TITLE, "0:47"), lockup(3, NEXT, TITLE, "1:03")));
            card.mount(TITLE, TITLE);
            Bitmap original = Bitmap.createBitmap(24, 32, Bitmap.Config.ARGB_8888);
            card.photo(1).drawable = new BitmapDrawable(card.getResources(), original);
            card.bind();
            assertEquals(List.of("0:47", "1:03"), card.durations());

            card.load(concat(lockup(3, "AqWdMv93Q1g", TITLE, "2:21"), lockup(3, RIGHT, TITLE, "")));
            // The first unit and its drawable are reused in place, but their content changed.
            ((ColorDrawable) card.photo(0).drawable).setColor(Color.BLUE);
            // The second unit gets a new wrapper, but is still showing the previous pixels.
            card.photo(1).drawable = new BitmapDrawable(card.getResources(), original);
            card.bind();
            advance(850);
            assertEquals(List.of("2:21"), card.durations());
            assertTrue(Details.requests.isEmpty());
            card.photo(1).drawable = new BitmapDrawable(card.getResources(),
                    Bitmap.createBitmap(24, 32, Bitmap.Config.ARGB_8888));
            advance(650);
            assertEquals(List.of(RIGHT), Details.requests);
            assertEquals(List.of("2:21", "0:37"), card.durations());
        }
    }

    @Test
    public void permanentlyRetainedThumbnailRemainsUnconfirmedAfterRetryBudget() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.bind();
            card.load(lockup(3, OLD, TITLE, ""));
            card.bind();
            advance(2000);
            int settled = card.scans;
            advance(3000);
            assertEquals(settled, card.scans);
            assertTrue(Details.requests.isEmpty());
            assertTrue(card.durations().isEmpty());
        }
    }

    @Test
    public void nestedLayersUseTheOwningViewsCoordinatesForBothBadgesAndLookup() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 350);
            Node node = new Node();
            var params = new FrameLayout.LayoutParams(325, 250);
            params.leftMargin = 13;
            params.topMargin = 7;
            card.addView(node, params);
            node.layout(13, 7, 338, 257);
            Layer outer = new Layer(node, new Rect(3, 5, 325, 248));
            Layer inner = new Layer(outer, new Rect(8, 9, 322, 245));
            node.units.add(outer);
            outer.rvxUnits.add(inner);
            Photo left = new Photo(inner, new Rect(10, 12, 150, 240));
            Photo right = new Photo(inner, new Rect(170, 12, 310, 240));
            inner.rvxUnits.add(left);
            inner.rvxUnits.add(new Title(inner, new Rect(15, 190, 135, 215), "Left Short"));
            inner.rvxUnits.add(right);
            inner.rvxUnits.add(new Title(inner, new Rect(178, 190, 300, 215), "Right Short"));
            card.load(shelf());
            card.bind();
            NativeFeedCard.onShortsImageDraw(left);
            NativeFeedCard.onShortsImageDraw(right);
            advance(900);
            assertEquals(List.of(RIGHT), Details.requests);
            assertEquals(List.of("0:52", "0:37"), card.durations());
            List<Rect> badges = card.badges();
            assertEquals(157, badges.get(0).right);
            assertEquals(317, badges.get(1).right);
            assertEquals(191, badges.get(0).bottom);
            inner.rvxBounds.offset(3, 4);
            assertEquals(badges, card.badges());
            node.offsetLeftAndRight(5);
            assertTrue(card.durations().isEmpty());
            NativeFeedCard.onShortsImageDraw(right);
            advance(500);
            assertEquals(162, card.badges().get(0).right);
            assertEquals(322, card.badges().get(1).right);
            assertEquals(List.of(RIGHT), Details.requests);
        }
    }

    @Test
    public void sameBitmapResizeMovesTheBadgeOnPaintAndCannotOverrideARebind() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.replaceBitmap(0);
            card.bind();
            assertEquals(144, card.badges().get(0).right);
            Rect bounds = card.photo(0).bounds;
            bounds.right = 120;
            assertTrue(card.durations().isEmpty());
            card.paintThumbnail();
            advance(100);
            assertEquals(114, card.badges().get(0).right);
            bounds.bottom = 180;
            card.paintThumbnail();
            advance(100);
            assertEquals(174, card.badges().get(0).bottom);
            int settled = card.scans;
            for (int i = 0; i < 10; i++) card.paintThumbnail();
            advance(1700);
            assertEquals(settled, card.scans);

            bounds.offset(6, 0);
            card.paintThumbnail();
            card.loadOnWorker(lockup(3, OLD, TITLE, ""));
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            card.replaceBitmap(0);
            card.paintThumbnail();
            advance(900);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(120, card.badges().get(0).right);
        }
    }

    @Test
    public void keyedSearchCellGroupsOnlyCoincidentLayersAndRecognizesItsRenderedTitle() throws Exception {
        String title = "The country Christmas edition";
        for (String shown : List.of(title, "The country Chris…", "The country Chris...")) {
            Card card = new Card();
            card.layout(0, 0, 539, 850);
            card.load(searchCell(ID, title, "0:47"));
            addLayer(card, new Rect(30, 0, 530, 750), new SearchPhoto());
            addLayer(card, new Rect(30, 0, 530, 750), new SearchOverlay());
            card.units.add(new Title(card, new Rect(50, 620, 510, 730), shown));
            card.bind();
            assertEquals(List.of("0:47"), card.durations());
            assertEquals(524, card.badges().get(0).right);
            card.units.add(new Title(card, new Rect(460, 530, 529, 555), "0:33"));
            card.bind();
            assertTrue(card.durations().isEmpty());
        }
    }

    @Test
    public void delayedSearchLayerCannotTransferARetainedPhotoToAnotherVideo() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            String title = "Matching search result titles";
            card.load(searchCell(ID, title, "0:47"));
            Photo first = addLayer(card, new Rect(0, 0, 150, 250), new SearchPhoto());
            card.mountTitle(0, "Matching search…");
            card.bind();
            assertEquals(List.of("0:47"), card.durations());
            Photo second = addLayer(card, new Rect(0, 0, 150, 250), new SearchOverlay());
            NativeFeedCard.onShortsImageDraw(second);
            advance(600);
            assertEquals(List.of("0:47"), card.durations());
            card.loadOnWorker(searchCell(OLD, title, ""));
            second.drawable = new SearchOverlay();
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            first.drawable = new SearchPhoto();
            NativeFeedCard.onShortsImageDraw(first);
            NativeFeedCard.onShortsImageDraw(second);
            advance(900);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:37"), card.durations());
            card.loadOnWorker(searchCell(ID, title, "0:47"));
            first.drawable = new SearchPhoto();
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            second.drawable = new SearchOverlay();
            NativeFeedCard.onShortsImageDraw(second);
            advance(550);
            assertEquals(List.of("0:47"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    private static Drawable layerImage(int index) {
        return index == 0 ? new SearchPhoto() : new SearchOverlay();
    }

    @Test
    public void unobservedSearchMemberCannotBorrowTheOtherMembersGeneration() throws Exception {
        for (int missing = 0; missing < 2; missing++) {
            for (boolean delayedUntilAfterBind : new boolean[] {false, true}) {
                Details.requests.clear();
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    card.load(searchCell(ID, TITLE, "0:47"));
                    Photo[] layers = {
                            addLayer(card, new Rect(0, 0, 150, 250), new SearchPhoto()),
                            addLayer(card, new Rect(0, 0, 150, 250), new SearchOverlay())
                    };
                    var pending = card.units.remove(missing);
                    card.mountTitle(0, TITLE);
                    card.bind();
                    // This cold bind has no predecessor. Only one of A's two generations was observable.
                    assertEquals(List.of("0:47"), card.durations());
                    card.loadOnWorker(searchCell(OLD, TITLE, ""));
                    layers[1 - missing].drawable = layerImage(1 - missing);
                    if (delayedUntilAfterBind) {
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                    }
                    // Complete the row in native draw order, with B's replacement and A's delayed image.
                    card.units.add(missing, pending);
                    if (delayedUntilAfterBind) NativeFeedCard.onShortsImageDraw(layers[missing]);
                    else card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());

                    layers[missing].drawable = layerImage(missing);
                    NativeFeedCard.onShortsImageDraw(layers[missing]);
                    NativeFeedCard.onShortsImageDraw(layers[1 - missing]);
                    advance(900);
                    assertEquals(List.of("0:37"), card.durations());
                    advance(2100);
                    assertEquals(List.of(OLD), Details.requests);
                }
            }
        }
    }

    @Test
    public void singletonAndRepeatedReplacementCannotReleaseAnUnconfirmedSearchMember() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(searchCell(ID, TITLE, "0:47"));
            Photo lower = addLayer(card, new Rect(0, 0, 150, 250), new SearchPhoto());
            card.mountTitle(0, TITLE);
            card.bind();
            card.loadOnWorker(searchCell(NEXT, TITLE, "1:42"));
            var absent = card.units.remove(0);
            Photo delayed = addLayer(card, new Rect(0, 0, 150, 250), new SearchOverlay());
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            // Keep the first, ambiguous overlay off screen while lower generations churn beyond history size.
            var overlay = card.units.remove(1);
            card.units.add(0, absent);
            lower.drawable = new ColorDrawable(Color.BLACK);
            card.bind();
            assertTrue(card.durations().isEmpty());
            for (int i = 0; i < 6; i++) {
                lower.drawable = new SearchPhoto();
                NativeFeedCard.onShortsImageDraw(lower);
                advance(100);
                assertTrue(card.durations().isEmpty());
            }
            card.units.add(overlay);
            NativeFeedCard.onShortsImageDraw(delayed);
            advance(550);
            assertTrue(card.durations().isEmpty());
            delayed.drawable = new SearchOverlay();
            NativeFeedCard.onShortsImageDraw(delayed);
            advance(550);
            assertEquals(List.of("1:42"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    public void confirmedSearchPairRecoversOnPaintAfterSplitResizeOrMissingLayer() throws Exception {
        for (boolean supplied : new boolean[] {true, false}) {
            for (int mode = 0; mode < 3; mode++) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, searchCell(supplied ? ID : OLD, TITLE, supplied ? "0:47" : ""));
                    Photo[] images = mountTile(card, true, TITLE);
                    advance(100);
                    assertTrue(ShortsDurationPatch.hasBadges(card));
                    if (supplied) assertEquals(List.of("0:47"), card.durations());
                    var upper = card.units.get(1);
                    switch (mode) {
                        case 0 -> images[1].bounds.offset(1, 0);
                        case 1 -> images[1].bounds.bottom--;
                        case 2 -> card.units.remove(1);
                    }
                    // Premature duration requests must be cancelled even when the image changes during dwell.
                    NativeFeedCard.onShortsImageDraw(images[0]);
                    assertTrue(card.durations().isEmpty());
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    int settled = card.scans;
                    advance(2000);
                    assertEquals(settled, card.scans);

                    if (mode == 2) card.units.add(1, upper);
                    else images[1].bounds.set(images[0].bounds);
                    // The unchanged lower member is the only unit to repaint. No further layout or bind.
                    NativeFeedCard.onShortsImageDraw(images[0]);
                    NativeFeedCard.onShortsImageDraw(images[0]);
                    advance(900);
                    assertEquals(supplied ? List.of("0:47") : List.of("0:37"), card.durations());
                    assertEquals(144, card.badges().get(0).right);
                    NativeFeedCard.onShortsImageDraw(images[1]);
                    advance(200);
                    settled = card.scans;
                    advance(2100);
                    assertEquals(settled, card.scans);
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void splitPairCannotUseOldConfirmationAfterGenerationOrBindingChanges() throws Exception {
        for (boolean changeOwner : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                Photo[] images = mountTile(card, true, TITLE);
                advance(100);
                assertEquals(List.of("0:47"), card.durations());
                images[1].bounds.offset(1, 0);
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                if (changeOwner) {
                    commitOnWorker(card, searchCell(OLD, TITLE, ""));
                } else {
                    Drawable old = images[1].drawable;
                    images[1].drawable = new SearchOverlay();
                    NativeFeedCard.onShortsImageDraw(images[1]);
                    images[1].drawable = old;
                }
                images[1].bounds.set(images[0].bounds);
                NativeFeedCard.onShortsImageDraw(images[1]);
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
            }
        }
    }

    private enum Replacement { ALIGNED, SPLIT, TOGETHER, BOTH_ALIGNED, MISSING, HIDDEN }

    @Test
    public void recycledSearchRendererRequiresTwoFreshAlignedMembersEvenAfterRetriesStop() throws Exception {
        for (Replacement mode : Replacement.values()) {
            for (int first = 0; first < 2; first++) {
                for (boolean supplied : new boolean[] {true, false}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 150);
                        commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                        int last = 1 - first;
                        Node hidden = null;
                        Photo[] images = mountTile(card, true, TITLE);
                        if (mode == Replacement.HIDDEN) {
                            hidden = new Node();
                            card.addView(hidden, new FrameLayout.LayoutParams(150, 250));
                            hidden.layout(0, 0, 150, 250);
                            card.units.remove(last);
                            Layer layer = new Layer(hidden, new Rect(0, 0, 150, 250));
                            hidden.units.add(layer);
                            images[last] = new Photo(layer, new Rect(0, 0, 150, 250));
                            images[last].drawable = layerImage(last);
                            layer.rvxUnits.add(images[last]);
                        }
                        advance(100);
                        assertEquals(List.of("0:47"), card.durations());
                        images[last].bounds.offset(1, 0);
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        commitOnWorker(card, searchCell(supplied ? NEXT : OLD, TITLE, supplied ? "1:42" : ""));
                        if (mode == Replacement.ALIGNED) images[last].bounds.set(images[first].bounds);
                        if (hidden != null) hidden.setVisibility(View.INVISIBLE);
                        var missing = mode == Replacement.MISSING ? card.units.remove(last) : null;
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());

                        images[first].drawable = layerImage(first);
                        if (mode != Replacement.TOGETHER && mode != Replacement.BOTH_ALIGNED) {
                            NativeFeedCard.onShortsImageDraw(images[first]);
                            advance(900);
                            assertTrue(card.durations().isEmpty());
                            assertTrue(Details.requests.isEmpty());
                        }
                        images[last].drawable = layerImage(last);
                        if (mode == Replacement.BOTH_ALIGNED) {
                            images[last].bounds.set(images[first].bounds);
                        } else if (mode != Replacement.ALIGNED) {
                            // Even two confirmed replacement generations must not start a dwell while split.
                            NativeFeedCard.onShortsImageDraw(images[first]);
                            advance(2100);
                            assertTrue(card.durations().isEmpty());
                            assertTrue(Details.requests.isEmpty());
                            int settled = card.scans;
                            advance(2000);
                            assertEquals(settled, card.scans);
                            if (missing != null) card.units.add(last, missing);
                            if (hidden != null) hidden.setVisibility(View.VISIBLE);
                            images[last].bounds.set(images[first].bounds);
                        }
                        // No more layouts: only the stationary member paints when its partner returns.
                        NativeFeedCard.onShortsImageDraw(images[first]);
                        advance(900);
                        assertEquals(supplied ? List.of("1:42") : List.of("0:37"), card.durations());
                        assertEquals(144, card.badges().get(0).right);
                        int settled = card.scans;
                        advance(2100);
                        assertEquals(settled, card.scans);
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void searchPairRechecksEveryBlockerWhenOnlyTheTileRepaints() throws Exception {
        for (boolean cold : new boolean[] {false, true}) {
            for (boolean supplied : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, searchCell(supplied ? ID : OLD, TITLE, supplied ? "0:47" : ""));
                    Photo[] pair = mountTile(card, true, TITLE);
                    if (!cold) {
                        advance(100);
                        assertTrue(ShortsDurationPatch.hasBadges(card));
                    }
                    Photo front = new Photo(card, new Rect(0, 0, 150, 250));
                    Photo edge = new Photo(card, new Rect(125, 0, 275, 250));
                    card.units.add(0, front);
                    card.units.add(edge);
                    NativeFeedCard.onShortsImageDraw(pair[0]);
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    int settled = card.scans;
                    advance(2000);
                    assertEquals(settled, card.scans);

                    // Membership checks are allowed, but stable obstruction must not parse labels on every paint.
                    int reads = card.labelReads;
                    for (int i = 0; i < 8; i++) NativeFeedCard.onShortsImageDraw(pair[i % 2]);
                    advance(600);
                    assertEquals(reads, card.labelReads);
                    // One blocker disappears; the other changes pixels and still covers the tile.
                    card.units.remove(front);
                    edge.drawable = new ColorDrawable(Color.BLUE);
                    NativeFeedCard.onShortsImageDraw(pair[1]);
                    advance(900);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    if (cold) edge.bounds.offset(30, 0);
                    else card.units.remove(edge);
                    NativeFeedCard.onShortsImageDraw(pair[0]);
                    advance(900);
                    assertEquals(supplied ? List.of("0:47") : List.of("0:37"), card.durations());
                    assertEquals(144, card.badges().get(0).right);
                    // An unrelated blocker can return and leave without painting or triggering layout.
                    card.units.add(front);
                    NativeFeedCard.onShortsImageDraw(pair[1]);
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    card.units.remove(front);
                    NativeFeedCard.onShortsImageDraw(pair[1]);
                    advance(900);
                    assertEquals(supplied ? List.of("0:47") : List.of("0:37"), card.durations());
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    private static Photo freshLeaf(Photo previous, int role) {
        Photo fresh = new Photo(previous.owner, new Rect(previous.bounds));
        fresh.drawable = layerImage(role);
        return fresh;
    }

    @Test
    public void recycledSearchRolesSurviveLeafReplacementAndReverseTraversalWhileSplit() throws Exception {
        for (int replace = 1; replace <= 3; replace++) {
            for (boolean supplied : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                    Photo[] pair = mountTile(card, true, TITLE);
                    advance(100);
                    assertEquals(List.of("0:47"), card.durations());
                    pair[1].bounds.offset(1, 0);
                    card.bind();
                    advance(2100);
                    commitOnWorker(card, searchCell(supplied ? NEXT : OLD, TITLE, supplied ? "1:42" : ""));
                    java.util.Collections.swap(card.units, 0, 1);
                    for (int role = 0; role < pair.length; role++) {
                        if ((replace & (1 << role)) != 0) {
                            Photo fresh = freshLeaf(pair[role], role);
                            ((Layer) fresh.owner).rvxUnits.set(0, fresh);
                            pair[role] = fresh;
                        } else pair[role].drawable = layerImage(role);
                        NativeFeedCard.onShortsImageDraw(pair[role]);
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                    }
                    pair[1].bounds.set(pair[0].bounds);
                    NativeFeedCard.onShortsImageDraw(pair[0]);
                    advance(900);
                    assertEquals(supplied ? List.of("1:42") : List.of("0:37"), card.durations());
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    int settled = card.scans;
                    advance(2000);
                    assertEquals(settled, card.scans);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void duplicateLeafBlocksItsRoleAndRetiredPixelsCannotClaimTheReplacementVideo() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
            Photo[] pair = mountTile(card, true, TITLE);
            advance(100);
            assertEquals(List.of("0:47"), card.durations());
            commitOnWorker(card, searchCell(OLD, TITLE, ""));
            Photo retained = pair[1];
            Layer parent = (Layer) retained.owner;
            Photo replacement = freshLeaf(retained, 1);
            pair[0].drawable = new SearchPhoto();
            parent.rvxUnits.add(0, replacement);
            retained.bounds.setEmpty();
            NativeFeedCard.onShortsImageDraw(replacement);
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            parent.rvxUnits.remove(retained);
            replacement.drawable = retained.drawable;
            NativeFeedCard.onShortsImageDraw(pair[0]);
            advance(900);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            replacement.drawable = new SearchOverlay();
            NativeFeedCard.onShortsImageDraw(pair[0]);
            advance(900);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:37"), card.durations());
            retained.bounds.set(replacement.bounds);
            parent.rvxUnits.set(0, retained);
            NativeFeedCard.onShortsImageDraw(pair[0]);
            advance(900);
            assertTrue(card.durations().isEmpty());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    private static Photo addSearchIcon(Photo photo, int role, boolean before) {
        Layer layer = (Layer) photo.owner;
        Photo icon = new Photo(layer, new Rect(118, 8, 142, 32));
        icon.drawable = layerImage(role);
        layer.rvxUnits.add(before ? 0 : layer.rvxUnits.size(), icon);
        return icon;
    }

    @Test
    public void sameTypeSearchIconsDoNotCompeteWithEitherPortraitOrVouchForNewPixels() throws Exception {
        for (int role = 0; role < 2; role++) {
            for (boolean before : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                    Photo[] images = mountTile(card, true, TITLE);
                    Photo icon = addSearchIcon(images[role], role, before);
                    if (before) java.util.Collections.swap(card.units, 0, 1);
                    advance(100);
                    assertEquals(List.of("0:47"), card.durations());
                    assertEquals(144, card.badges().get(0).right);

                    commitOnWorker(card, searchCell(OLD, TITLE, ""));
                    images[1 - role].drawable = layerImage(1 - role);
                    icon.drawable = layerImage(role);
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    images[role].drawable = layerImage(role);
                    NativeFeedCard.onShortsImageDraw(images[1 - role]);
                    advance(900);
                    assertEquals(List.of("0:37"), card.durations());
                    assertEquals(List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void onlyInitialSearchMemberRepaintsWhenItsCompanionAndIconArrive() throws Exception {
        for (int first = 0; first < 2; first++) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                Photo[] images = mountTile(card, true, TITLE);
                var absent = card.units.remove(1 - first);
                addSearchIcon(images[first], first, false);
                addSearchIcon(images[1 - first], 1 - first, true);
                advance(2100);
                assertEquals(List.of("0:47"), card.durations());
                card.units.add(1 - first, absent);
                NativeFeedCard.onShortsImageDraw(images[first]);
                advance(600);
                assertEquals(List.of("0:47"), card.durations());
                commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
                images[0].drawable = layerImage(0);
                images[1].drawable = layerImage(1);
                card.bind();
                assertEquals(List.of("1:42"), card.durations());
                assertTrue(Details.requests.isEmpty());
            }
        }
    }

    @Test
    public void unknownEmptyAndCompetingPortraitSiblingsBlockUntilOnlyAnIconRemains() throws Exception {
        for (Rect bounds : new Rect[] {null, new Rect(), new Rect(0, 0, 150, 250), new Rect(8, 0, 40, 55)}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(OLD, TITLE, ""));
                Photo[] pair = mountTile(card, true, TITLE);
                Layer owner = (Layer) pair[1].owner;
                Photo duplicate = new Photo(owner, bounds);
                duplicate.drawable = new SearchOverlay();
                owner.rvxUnits.add(0, duplicate);
                advance(2100);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                owner.rvxUnits.remove(duplicate);
                addSearchIcon(pair[1], 1, true);
                NativeFeedCard.onShortsImageDraw(pair[0]);
                advance(900);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void previouslyMountedPortraitCannotBecomeAnIgnoredIconWhileItsReplacementJoins() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
            Photo[] pair = mountTile(card, true, TITLE);
            advance(100);
            assertEquals(List.of("0:47"), card.durations());
            commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
            Photo replacement = freshLeaf(pair[1], 1);
            Layer upper = (Layer) pair[1].owner;
            upper.rvxUnits.add(0, replacement);
            pair[1].bounds.set(118, 8, 142, 32);
            pair[0].drawable = layerImage(0);
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            upper.rvxUnits.remove(pair[1]);
            NativeFeedCard.onShortsImageDraw(pair[0]);
            advance(600);
            assertEquals(List.of("1:42"), card.durations());
        }
    }

    @Test
    public void recreatedSearchLayersTransferOnlyTheObservedRolesAtTheSameProjection() throws Exception {
        for (boolean sawBoth : new boolean[] {true, false}) {
            for (int retained = 0; retained < 2; retained++) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                    Photo[] old = mountTile(card, true, TITLE);
                    if (!sawBoth) card.units.remove(retained);
                    advance(100);
                    assertEquals(List.of("0:47"), card.durations());
                    commitOnWorker(card, searchCell(OLD, TITLE, ""));
                    card.units.clear();
                    Photo[] current = mountTile(card, true, TITLE);
                    addSearchIcon(current[retained], retained, true);
                    java.util.Collections.swap(card.units, 0, 1);
                    current[retained].drawable = old[retained].drawable;
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    current[retained].drawable = layerImage(retained);
                    NativeFeedCard.onShortsImageDraw(current[retained]);
                    if (!sawBoth) {
                        // A singleton never proved a two-layer projection. The other new owner's first
                        // generation is also quarantined until it changes, not vouched for by its peer.
                        advance(900);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        current[1 - retained].drawable = layerImage(1 - retained);
                        NativeFeedCard.onShortsImageDraw(current[1 - retained]);
                    }
                    advance(900);
                    assertEquals(List.of("0:37"), card.durations());
                    assertEquals(List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void newOwnersWaitForLastMountedLayerAtEitherProjection() throws Exception {
        for (boolean resized : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                Photo[] old = mountTile(card, true, TITLE);
                advance(100);
                assertEquals(List.of("0:47"), card.durations());
                commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
                card.units.clear();
                Photo[] fresh = mountTile(card, true, TITLE);
                addSearchIcon(fresh[1], 1, false);
                if (resized) {
                    for (Photo image : fresh) image.bounds.set(1, 4, 139, 219);
                }
                old[1].bounds.setEmpty();
                card.units.add((Layer) old[1].owner);
                card.bind();
                advance(2100);
                assertTrue(card.durations().isEmpty());
                card.units.remove(old[1].owner);
                NativeFeedCard.onShortsImageDraw(fresh[0]);
                advance(550);
                assertEquals(List.of("1:42"), card.durations());
                assertEquals(resized ? 133 : 144, card.badges().get(0).right);
                assertTrue(Details.requests.isEmpty());
            }
        }
    }

    private static Photo[] remountSearch(Card card, Photo[] old, int mask, Rect target) {
        Photo[] pair = old.clone();
        for (int i = 0; i < pair.length; i++) {
            if ((mask & (1 << i)) == 0) {
                pair[i].bounds.set(target);
                continue;
            }
            card.units.remove(old[i].owner);
            pair[i] = addLayer(card, new Rect(target), old[i].drawable);
            addSearchIcon(pair[i], i, i == 1);
        }
        // Top first, even when the lower owner survived.
        card.units.remove(pair[1].owner);
        card.units.add(0, (Layer) pair[1].owner);
        return pair;
    }

    @Test
    public void replacementOwnersKeepSameVideoPixelsAtTheirNewPosition() throws Exception {
        for (int mask = 1; mask <= 3; mask++) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, searchCell(OLD, TITLE, ""));
                Photo[] old = mountTile(card, true, TITLE);
                advance(900);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(144, card.badges().get(0).right);
                Photo[] pair = remountSearch(card, old, mask, new Rect(1, 4, 139, 219));
                NativeFeedCard.onShortsImageDraw(pair[0]);
                advance(600);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(133, card.badges().get(0).right);
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void resizedOwnersCannotVouchForEitherRetainedGenerationAfterRetries() throws Exception {
        for (int mask = 1; mask <= 3; mask++) {
            for (int retained = 0; retained < 2; retained++) {
                for (boolean split : new boolean[] {false, true}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 150);
                        commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                        Photo[] old = mountTile(card, true, TITLE);
                        advance(100);
                        assertEquals(List.of("0:47"), card.durations());
                        commitOnWorker(card, searchCell(OLD, TITLE, ""));
                        Photo[] pair = remountSearch(card, old, mask, new Rect(1, 4, 139, 219));
                        if (split) pair[retained].bounds.bottom++;
                        pair[1 - retained].drawable = layerImage(1 - retained);
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        pair[retained].drawable = layerImage(retained);
                        if (split) {
                            NativeFeedCard.onShortsImageDraw(pair[retained]);
                            advance(2100);
                            assertTrue(card.durations().isEmpty());
                            assertTrue(Details.requests.isEmpty());
                            pair[retained].bounds.bottom--;
                        }
                        // The member that didn't change is the only one to repaint at realignment.
                        NativeFeedCard.onShortsImageDraw(pair[1 - retained]);
                        advance(900);
                        assertEquals(List.of("0:37"), card.durations());
                        assertEquals(133, card.badges().get(0).right);
                        NativeFeedCard.onShortsImageDraw(pair[retained]);
                        advance(900);
                        assertEquals(List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void separateReplacementColumnsDoNotBecomeOneTileWhenMovedTogether() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
            Photo[] old = mountTile(card, true, TITLE);
            advance(100);
            assertEquals(List.of("0:47"), card.durations());
            commitOnWorker(card, searchCell(OLD, TITLE, ""));
            Photo[] pair = remountSearch(card, old, 3, new Rect(1, 4, 139, 219));
            pair[0].drawable = layerImage(0);
            pair[1].drawable = layerImage(1);
            pair[1].bounds.offset(160, 0);
            card.bind();
            advance(2100);
            pair[1].bounds.set(pair[0].bounds);
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    public void bothNewOwnersKeepTheirSplitEvidenceAcrossAnotherModelChange() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
            Photo[] old = mountTile(card, true, TITLE);
            advance(100);
            assertEquals(List.of("0:47"), card.durations());
            commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
            Photo[] pair = remountSearch(card, old, 3, new Rect(1, 4, 139, 219));
            pair[1].bounds.offset(1, 0);
            pair[0].drawable = layerImage(0);
            pair[1].drawable = layerImage(1);
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            commitOnWorker(card, searchCell(OLD, TITLE, ""));
            pair[0].drawable = layerImage(0);
            pair[1].bounds.set(pair[0].bounds);
            card.bind();
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            pair[1].drawable = layerImage(1);
            NativeFeedCard.onShortsImageDraw(pair[0]);
            advance(900);
            assertEquals(List.of("0:37"), card.durations());
            assertEquals(133, card.badges().get(0).right);
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void loneObservedSearchRoleSurvivesTwoWorkersWithoutAuthorizingItsLateCompanion() throws Exception {
        for (int first = 0; first < 2; first++) {
            for (boolean remount : new boolean[] {false, true}) {
                for (boolean supplied : new boolean[] {true, false}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 150);
                        commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                        Photo[] images = mountTile(card, true, TITLE);
                        advance(100);
                        assertEquals(List.of("0:47"), card.durations());
                        commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
                        int last = 1 - first;
                        card.units.remove(images[last].owner);
                        if (remount) {
                            card.units.remove(images[first].owner);
                            images[first] = addLayer(card, new Rect(1, 4, 139, 219), layerImage(first));
                            addSearchIcon(images[first], first, true);
                        } else images[first].drawable = layerImage(first);
                        NativeFeedCard.onShortsImageDraw(images[first]);
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());

                        // Only the first role ever painted B. Its first distinct C pixels must count,
                        // while the late role may still be showing B and needs its own change.
                        commitOnWorker(card, searchCell(supplied ? RIGHT : OLD, TITLE, supplied ? "0:32" : ""));
                        images[first].drawable = layerImage(first);
                        NativeFeedCard.onShortsImageDraw(images[first]);
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        images[last] = addLayer(card, new Rect(images[first].bounds), layerImage(last));
                        addSearchIcon(images[last], last, false);
                        NativeFeedCard.onShortsImageDraw(images[last]);
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        images[last].drawable = layerImage(last);
                        NativeFeedCard.onShortsImageDraw(images[first]);
                        advance(900);
                        assertEquals(supplied ? List.of("0:32") : List.of("0:37"), card.durations());
                        assertEquals(remount ? 133 : 144, card.badges().get(0).right);
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    private enum InterveningPaint { SKIPPED, RETAINED, UNTRUSTED, CONFIRMED, REPLAYED }

    @Test
    public void onlyObservedInterveningPixelsCanConfirmTheFollowingWorkerGeneration() throws Exception {
        for (InterveningPaint mode : InterveningPaint.values()) {
            for (boolean supplied : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                    Photo[] pair = mountTile(card, true, TITLE);
                    Drawable[] outgoing = {pair[0].drawable, pair[1].drawable};
                    if (mode != InterveningPaint.UNTRUSTED) {
                        card.bind();
                        assertEquals(List.of("0:47"), card.durations());
                    }
                    commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
                    if (mode == InterveningPaint.RETAINED || mode == InterveningPaint.UNTRUSTED) {
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                    }
                    boolean confirmed = mode == InterveningPaint.CONFIRMED || mode == InterveningPaint.REPLAYED;
                    pair[0].drawable = layerImage(0);
                    pair[1].drawable = layerImage(1);
                    if (confirmed) {
                        card.bind();
                        assertEquals(List.of("1:42"), card.durations());
                        if (mode == InterveningPaint.REPLAYED) {
                            pair[0].drawable = outgoing[0];
                            pair[1].drawable = outgoing[1];
                            card.bind();
                            assertTrue(card.durations().isEmpty());
                        }
                    }
                    // The non-confirmed paths install B without a paint between installation and C.
                    commitOnWorker(card, searchCell(supplied ? RIGHT : OLD, TITLE, supplied ? "0:32" : ""));
                    if (confirmed) {
                        pair[0].drawable = layerImage(0);
                        pair[1].drawable = layerImage(1);
                    }
                    card.bind();
                    if (!confirmed) {
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        int first = supplied ? 0 : 1;
                        pair[first].drawable = layerImage(first);
                        NativeFeedCard.onShortsImageDraw(pair[first]);
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        pair[1 - first].drawable = layerImage(1 - first);
                        NativeFeedCard.onShortsImageDraw(pair[first]);
                    }
                    advance(900);
                    assertEquals(supplied ? List.of("0:32") : List.of("0:37"), card.durations());
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void retainedProvisionalPixelsAndAnUnpaintedCompanionEachRequireTheirOwnReplacement() throws Exception {
        for (int first = 0; first < 2; first++) {
            for (boolean supplied : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
                    Photo[] pair = mountTile(card, true, TITLE);
                    advance(100);
                    assertEquals(List.of("0:47"), card.durations());
                    int last = 1 - first;
                    commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
                    card.units.remove(pair[0].owner);
                    card.units.remove(pair[1].owner);
                    pair[first] = addLayer(card, new Rect(1, 4, 139, 219), layerImage(first));
                    NativeFeedCard.onShortsImageDraw(pair[first]);
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    // B's late companion is installed but not observed before C commits.
                    pair[last] = addLayer(card, new Rect(pair[first].bounds), layerImage(last));
                    commitOnWorker(card, searchCell(supplied ? RIGHT : OLD, TITLE, supplied ? "0:32" : ""));
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    pair[last].drawable = layerImage(last);
                    NativeFeedCard.onShortsImageDraw(pair[last]);
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    pair[first].drawable = layerImage(first);
                    NativeFeedCard.onShortsImageDraw(pair[last]);
                    advance(900);
                    assertEquals(supplied ? List.of("0:32") : List.of("0:37"), card.durations());
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void movingOrSiblingOpaqueUnitsRemainConflictsEvenInAKeyedCell() throws Exception {
        Card card = new Card();
        card.layout(0, 0, 310, 260);
        card.load(searchCell(ID, TITLE, "0:47"));
        Photo left = addLayer(card, new Rect(0, 0, 150, 250), new SearchPhoto());
        Photo right = addLayer(card, new Rect(160, 0, 310, 250), new SearchOverlay());
        card.mountTitle(0, TITLE);
        card.bind();
        right.bounds.offset(-160, 0);
        card.bind();
        assertTrue(card.durations().isEmpty());
        card.units.remove(1);
        Layer owner = (Layer) left.owner;
        Photo sibling = new Photo(owner, new Rect(left.bounds));
        sibling.drawable = new SearchOverlay();
        owner.rvxUnits.add(sibling);
        card.bind();
        assertTrue(card.durations().isEmpty());
    }

    @Test
    public void ellipsizedTitlesMustUniquelyIdentifyTheExpectedVideo() throws Exception {
        Card card = new Card();
        card.layout(0, 0, 310, 260);
        String first = "Shared episode title number one";
        String second = "Shared episode title number two";
        card.load(concat(searchCell(ID, first, "0:47"), searchCell(NEXT, second, "1:42")));
        card.mount("Shared episode…", "Shared episode...");
        card.bind();
        assertTrue(card.durations().isEmpty());
        card.mount(first, second);
        card.bind();
        assertEquals(List.of("0:47", "1:42"), card.durations());
        card.mount("Shared episode title number tw…", "Shared episode title number on…");
        card.bind();
        assertTrue(card.durations().isEmpty());
        card.mount("Shared episode title number on…", "Shared episode title number tw...");
        card.bind();
        assertEquals(List.of("0:47", "1:42"), card.durations());
    }

    @Test
    public void searchImageSurvivesNestedScrimsAndExactBitmapCopiesButNotAnotherOpaqueUnit() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(searchCell(ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.replaceBitmap(0);
            Layer layer = new Layer(card, new Rect(3, 7, 150, 260));
            card.units.add(layer);
            Photo overlay = new Photo(layer, new Rect(0, 0, 150, 260));
            layer.rvxUnits.add(overlay);
            overlay.drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[] { Color.TRANSPARENT, 0x99000000 });
            card.bind();
            assertEquals(List.of("0:47"), card.durations());
            overlay.drawable = new ColorDrawable(0x55000000);
            NativeFeedCard.onShortsImageDraw(overlay);
            assertEquals(List.of("0:47"), card.durations());
            Bitmap original = ((BitmapDrawable) card.photo(0).drawable).getBitmap();
            overlay.drawable = new BitmapDrawable(card.getResources(), original);
            NativeFeedCard.onShortsImageDraw(overlay);
            assertEquals(List.of("0:47"), card.durations());
            overlay.drawable = new ColorDrawable(Color.BLUE);
            NativeFeedCard.onShortsImageDraw(overlay);
            advance(2100);
            assertTrue(card.durations().isEmpty());
            overlay.drawable = new ColorDrawable(Color.TRANSPARENT);
            card.paintThumbnail();
            advance(500);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void overlappingUnitsCanSeparateAndRejoinWithoutDuplicatingBadges() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            card.load(concat(lockup(3, ID, "Left", "0:47"), lockup(3, NEXT, "Right", "1:42")));
            card.mount("Left", "Right");
            card.photo(0).drawable = new ColorDrawable(Color.RED);
            Photo right = card.photo(1);
            right.drawable = new ColorDrawable(Color.BLUE);
            Bitmap bitmap = Bitmap.createBitmap(310, 260, Bitmap.Config.ARGB_8888);
            right.bounds.offset(-160, 0);
            card.bind();
            card.paintImages(bitmap);
            advance(2100);
            assertEquals(Color.BLUE, bitmap.getPixel(140, 180));
            assertTrue(card.durations().isEmpty());

            right.bounds.offset(160, 0);
            card.paintImages(bitmap);
            advance(500);
            assertEquals(Color.RED, bitmap.getPixel(140, 180));
            assertEquals(Color.BLUE, bitmap.getPixel(300, 180));
            assertEquals(List.of("0:47", "1:42"), card.durations());
            List<Rect> badges = card.badges();
            assertEquals(144, badges.get(0).right);
            assertEquals(304, badges.get(1).right);
            int settled = card.scans;
            for (int i = 0; i < 5; i++) card.paintImages(bitmap);
            advance(2000);
            assertEquals(settled, card.scans);

            // Both slots were valid. Membership of the rear slot alone does not establish visibility.
            right.bounds.offset(-160, 0);
            card.paintImages(bitmap);
            assertEquals(Color.BLUE, bitmap.getPixel(140, 180));
            assertTrue(card.durations().isEmpty());
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            settled = card.scans;
            advance(2000);
            assertEquals(settled, card.scans);
        }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void knownWatchLeafConfirmsItsNewBitmapBehindAnOverlappingNeighbor() throws Exception {
        for (int changed = 0; changed < 2; changed++) {
            for (boolean supplied : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 310);
                    commitOnWorker(card, watchRow(changed, ID, "0:47"));
                    card.mount(changed == 0 ? TITLE : "Kept", changed == 0 ? "Kept" : TITLE);
                    card.replaceBitmap(changed);
                    Photo replaced = card.photo(changed);
                    Photo neighbor = card.photo(1 - changed);
                    neighbor.drawable = new ColorDrawable(Color.BLUE);
                    card.bind();
                    assertEquals(changed == 0 ? List.of("0:47", "0:52") : List.of("0:52", "0:47"),
                            card.durations());
                    commitOnWorker(card, watchRow(changed, supplied ? NEXT : OLD, supplied ? "1:42" : ""));
                    card.replaceBitmap(changed);
                    ((BitmapDrawable) replaced.drawable).getBitmap().eraseColor(Color.RED);
                    int shift = changed == 0 ? -40 : 40;
                    neighbor.bounds.offset(shift, 0);
                    Bitmap bitmap = Bitmap.createBitmap(310, 260, Bitmap.Config.ARGB_8888);
                    card.paintImages(bitmap);
                    advance(2100);
                    assertEquals(Color.RED, bitmap.getPixel(replaced.bounds.centerX(), 180));
                    assertEquals(Color.BLUE, bitmap.getPixel(neighbor.bounds.centerX(), 180));
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    neighbor.bounds.offset(-shift, 0);
                    // No layout, and only the stationary leaf repaints after the retry budget expired.
                    NativeFeedCard.onShortsImageDraw(replaced);
                    advance(900);
                    String value = supplied ? "1:42" : "0:37";
                    assertEquals(changed == 0 ? List.of(value, "0:52") : List.of("0:52", value), card.durations());
                    assertEquals(144, card.badges().get(0).right);
                    assertEquals(304, card.badges().get(1).right);
                    card.paintImages(bitmap);
                    advance(900);
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void onlyTheGenerationActuallyObservedOnTheOverlappingWatchLeafCanAdvanceOwnership() throws Exception {
        for (int changed = 0; changed < 2; changed++) {
            for (InterveningPaint mode : List.of(InterveningPaint.SKIPPED, InterveningPaint.RETAINED,
                    InterveningPaint.CONFIRMED)) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 310);
                    commitOnWorker(card, watchRow(changed, ID, "0:47"));
                    card.mount(changed == 0 ? TITLE : "Kept", changed == 0 ? "Kept" : TITLE);
                    card.replaceBitmap(changed);
                    Photo image = card.photo(changed);
                    Photo neighbor = card.photo(1 - changed);
                    card.bind();
                    commitOnWorker(card, watchRow(changed, NEXT, "1:42"));
                    Rect original = new Rect(image.bounds);
                    image.bounds.set(neighbor.bounds);
                    if (mode == InterveningPaint.CONFIRMED) card.replaceBitmap(changed);
                    if (mode != InterveningPaint.SKIPPED) {
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        if (mode == InterveningPaint.RETAINED) {
                            image.bounds.set(original);
                            NativeFeedCard.onShortsImageDraw(neighbor);
                            advance(900);
                            assertEquals(List.of("0:52"), card.durations());
                            image.bounds.set(neighbor.bounds);
                        }
                    }
                    if (mode != InterveningPaint.CONFIRMED) card.replaceBitmap(changed);
                    commitOnWorker(card, watchRow(changed, OLD, ""));
                    if (mode == InterveningPaint.CONFIRMED) card.replaceBitmap(changed);
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    assertTrue(Details.requests.isEmpty());
                    image.bounds.set(original);
                    NativeFeedCard.onShortsImageDraw(neighbor);
                    advance(900);
                    if (mode != InterveningPaint.CONFIRMED) {
                        assertEquals(List.of("0:52"), card.durations());
                        assertTrue(Details.requests.isEmpty());
                        card.replaceBitmap(changed);
                        NativeFeedCard.onShortsImageDraw(image);
                        advance(900);
                    }
                    assertEquals(changed == 0 ? List.of("0:37", "0:52") : List.of("0:52", "0:37"),
                            card.durations());
                    assertEquals(List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void aDifferentLeafAtIdenticalBoundsCannotBorrowTheCoveredWatchRolesPredecessor() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            commitOnWorker(card, watchRow(0, ID, "0:47"));
            card.mount(TITLE, "Kept");
            card.replaceBitmap(0);
            card.bind();
            commitOnWorker(card, watchRow(0, OLD, ""));
            card.replaceBitmap(0);
            Photo image = card.photo(0);
            Photo competing = new Photo(card, new Rect(image.bounds));
            competing.drawable = new BitmapDrawable(card.getResources(),
                    Bitmap.createBitmap(24, 32, Bitmap.Config.ARGB_8888));
            card.units.add(0, competing);
            card.bind();
            advance(2100);
            assertEquals(List.of("0:52"), card.durations());
            card.units.remove(image);
            NativeFeedCard.onShortsImageDraw(competing);
            advance(2100);
            assertEquals(List.of("0:52"), card.durations());
            assertTrue(Details.requests.isEmpty());
            card.units.set(0, image);
            NativeFeedCard.onShortsImageDraw(image);
            advance(900);
            assertEquals(List.of("0:37", "0:52"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void partialOverlapRevokesDwellAndRemovalWakesOnlyTheUncoveredImage() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            card.load(concat(lockup(3, OLD, "Left", ""), lockup(3, RIGHT, "Right", "")));
            card.mount("Left", "Right");
            card.photo(0).drawable = new ColorDrawable(Color.RED);
            card.photo(1).drawable = new ColorDrawable(Color.BLUE);
            card.bind();
            Bitmap bitmap = Bitmap.createBitmap(310, 260, Bitmap.Config.ARGB_8888);
            // The two centers are outside each other's bounds, but the front unit covers the rear badge.
            card.photo(1).bounds.offset(-40, 0);
            advance(450); // The dispatch check also protects the gap before the next paint callback.
            assertTrue(Details.requests.isEmpty());
            card.paintImages(bitmap);
            assertEquals(Color.RED, bitmap.getPixel(80, 180));
            assertEquals(Color.BLUE, bitmap.getPixel(140, 180));
            advance(2100);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            card.units.remove(3);
            card.units.remove(2);
            card.paintImages(bitmap);
            card.paintImages(bitmap);
            advance(900);
            assertEquals(Color.RED, bitmap.getPixel(140, 180));
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:37"), card.durations());
            assertEquals(144, card.badges().get(0).right);
            advance(2000);
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void latePaintWakesExhaustedRetryOnceWithoutAnotherLayout() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.replaceBitmap(0);
            card.bind();
            card.loadOnWorker(lockup(3, OLD, TITLE, ""));
            card.bind();
            advance(2300);
            assertTrue(Details.requests.isEmpty());
            assertTrue(card.durations().isEmpty());
            card.replaceBitmap(0);
            card.paintThumbnail();
            card.paintThumbnail();
            advance(900);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:37"), card.durations());
            advance(2000);
            int settled = card.scans;
            for (int i = 0; i < 10; i++) card.paintThumbnail();
            advance(2000);
            assertEquals(settled, card.scans);
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void missingColumnIsIndependentInBothDirectionsAcrossWorkerReplacement() throws Exception {
        for (int missing = 0; missing < 2; missing++) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 310);
                byte[] kept = lockup(3, ID, "Kept", "0:47");
                byte[] outgoing = lockup(3, NEXT, TITLE, "1:42");
                byte[] incoming = lockup(3, OLD, TITLE, "");
                card.load(missing == 0 ? concat(outgoing, kept) : concat(kept, outgoing));
                card.mount(missing == 0 ? TITLE : "Kept", missing == 0 ? "Kept" : TITLE);
                card.replaceBitmap(missing);
                Photo delayed = card.photo(missing);
                var title = card.units.remove(missing * 2 + 1);
                card.units.remove(missing * 2);
                card.paintThumbnail();
                card.bind();
                assertEquals(List.of("0:47"), card.durations());
                card.loadOnWorker(missing == 0 ? concat(incoming, kept) : concat(kept, incoming));
                card.bind();
                advance(600);
                card.units.add(missing * 2, delayed);
                card.units.add(missing * 2 + 1, title);
                NativeFeedCard.onShortsImageDraw(delayed);
                advance(2200);
                assertEquals(List.of("0:47"), card.durations());
                assertTrue(Details.requests.isEmpty());
                card.replaceBitmap(missing);
                NativeFeedCard.onShortsImageDraw(delayed);
                advance(900);
                assertEquals(List.of(OLD), Details.requests);
                assertEquals(missing == 0 ? List.of("0:37", "0:47") : List.of("0:47", "0:37"),
                        card.durations());
            }
            Details.requests.clear();
        }
    }

    @Test
    public void observedColumnsSurviveAGapAndAWorkerPaintCannotWakeTheHost() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            byte[] kept = lockup(3, ID, "Kept", "0:47");
            byte[] a = concat(kept, lockup(3, NEXT, TITLE, "1:42"));
            card.load(a);
            card.mount("Kept", TITLE);
            card.replaceBitmap(1);
            card.bind();
            card.loadOnWorker(concat(kept, lockup(3, OLD, TITLE, "")));
            card.units.remove(3);
            Photo right = (Photo) card.units.remove(2);
            card.bind();
            advance(2100);
            assertEquals(List.of("0:47"), card.durations());
            card.units.add(right);
            card.mountTitle(1, TITLE);
            card.replaceBitmap(1);
            var offMain = new FutureTask<Void>(() -> {
                NativeFeedCard.onShortsImageDraw(right);
                return null;
            });
            new Thread(offMain).start();
            offMain.get(5, TimeUnit.SECONDS);
            advance(650);
            assertTrue(Details.requests.isEmpty());
            NativeFeedCard.onShortsImageDraw(right);
            advance(650);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:47", "0:37"), card.durations());
            card.loadOnWorker(a);
            card.bind();
            NativeFeedCard.onShortsImageDraw(right);
            advance(2100);
            assertEquals(List.of("0:47"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void stalePaintAndQueuedWakeCannotOverrideAnotherModel() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            byte[] a = lockup(3, ID, TITLE, "0:47");
            card.load(a);
            card.mount(TITLE);
            card.bind();
            Photo stale = card.photo(0);
            card.loadOnWorker(lockup(3, OLD, TITLE, ""));
            card.bind();
            advance(2000);
            card.mount(TITLE);
            card.replaceBitmap(0);
            NativeFeedCard.onShortsImageDraw(stale);
            advance(600);
            assertTrue(Details.requests.isEmpty());
            card.paintThumbnail();
            card.loadOnWorker(a);
            card.bind();
            advance(2200);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            card.replaceBitmap(0);
            card.paintThumbnail();
            advance(100);
            assertEquals(List.of("0:47"), card.durations());
        }
    }

    @Test
    public void generationAndMembershipAreCheckedAtDwellAndDrawWithoutPaintNotification() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.bind();
            assertEquals(List.of("0:47"), card.durations());
            card.replaceBitmap(0);
            assertTrue(card.durations().isEmpty());
            card.loadOnWorker(lockup(3, OLD, TITLE, ""));
            card.mount(TITLE);
            card.bind();
            card.mount();
            advance(700);
            assertTrue(Details.requests.isEmpty());
            card.mount(TITLE);
            card.paintThumbnail();
            advance(700);
            assertEquals(List.of(OLD), Details.requests);
            card.mount(TITLE);
            assertTrue(card.durations().isEmpty());
        }
    }

    @Test
    public void thumbnailBeforeTitleCannotAcquireTheNextShortsLookup() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.replaceBitmap(0);
            card.units.remove(1);
            card.bind();
            assertFalse(ShortsDurationPatch.hasBadges(card));

            card.load(lockup(3, OLD, TITLE, ""));
            card.mountTitle(0, TITLE);
            card.bind();
            advance(850);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());

            // No layout, title update or model setter: only the content of B's image unit changes.
            card.replaceBitmap(0);
            advance(650);
            assertEquals(List.of(OLD), Details.requests);
            assertEquals(List.of("0:37"), card.durations());
        }
    }

    @Test
    public void setterSnapshotsBeforeTheFirstScanAndRejectedModelsCannotRelabelTheSamePixels() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.mount(TITLE);
            card.replaceBitmap(0);
            // A never reached its posted binding. The B setter must snapshot A's current image itself.
            card.load(lockup(3, NEXT, TITLE, "1:42"));
            card.bind();
            assertTrue(card.durations().isEmpty());
            card.load(lockup(3, RIGHT, TITLE, ""));
            card.bind();
            advance(850);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());

            // B and C never owned this thumbnail. Returning to A should reuse it without a new mount.
            card.load(lockup(3, ID, TITLE, "0:47"));
            card.bind();
            assertEquals(List.of("0:47"), card.durations());
            advance(900);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    public void retainedWatchClockCanStopVetoingAFreshImageWithoutAnotherLayout() throws Exception {
        for (boolean supplied : new boolean[] {true, false}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 310);
                commitOnWorker(card, watchRow(0, ID, "0:47"));
                card.mount(TITLE, "Kept");
                card.bind();
                commitOnWorker(card, watchRow(0, supplied ? NEXT : OLD, supplied ? "1:42" : ""));
                card.replaceBitmap(0);
                Title clock = new Title(card, new Rect(92, 163, 145, 183), "0:47");
                card.units.add(clock);
                card.bind();
                advance(2100);
                assertEquals(List.of("0:52"), card.durations());
                int settled = card.scans;
                for (int i = 0; i < 5; i++) NativeFeedCard.onShortsTextDraw(clock);
                advance(600);
                assertEquals(settled, card.scans);
                assertTrue(Details.requests.isEmpty());
                clock.value = "Info";
                paintTextOnWorker(clock);
                advance(600);
                assertEquals(List.of("0:52"), card.durations());
                for (int i = 0; i < 4; i++) NativeFeedCard.onShortsTextDraw(clock);
                advance(200);
                assertTrue(Details.requests.isEmpty());
                advance(700);
                assertEquals(List.of(supplied ? "1:42" : "0:37", "0:52"), card.durations());
                settled = card.scans;
                for (int i = 0; i < 5; i++) NativeFeedCard.onShortsTextDraw(clock);
                advance(2100);
                assertEquals(settled, card.scans);
                assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    private enum ClockSnapshot { IMAGE, ADJACENT, MOUNTED, MOVED, ABSENT }

    @Test
    public void retainedClockSurvivesImageOnlySnapshotsUntilItsTextChanges() throws Exception {
        for (ClockSnapshot snapshot : ClockSnapshot.values()) {
            for (boolean supplied : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 310);
                    commitOnWorker(card, watchRow(0, ID, "0:47"));
                    card.mount(TITLE, "Kept");
                    card.bind();
                    commitOnWorker(card, watchRow(0, supplied ? NEXT : OLD, supplied ? "1:42" : ""));
                    card.replaceBitmap(0);
                    Title clock = new Title(card, new Rect(92, 163, 145, 183), "0:47");
                    card.units.add(clock);
                    card.bind();
                    advance(2100);
                    assertEquals(List.of("0:52"), card.durations());
                    Rect neighbor = card.badges().get(0);
                    Photo image = card.photo(0);
                    var binding = NativeFeedCard.currentShorts(card.processor);
                    card.replaceBitmap(0);
                    switch (snapshot) {
                        case IMAGE -> {
                            // Multiple paints before the posted bind and another one after it settles.
                            NativeFeedCard.onShortsImageDraw(image);
                            card.replaceBitmap(0);
                            NativeFeedCard.onShortsImageDraw(image);
                            advance(600);
                            card.replaceBitmap(0);
                            NativeFeedCard.onShortsImageDraw(image);
                        }
                        case ADJACENT -> {
                            card.replaceBitmap(1);
                            NativeFeedCard.onShortsImageDraw(card.photo(1));
                        }
                        case MOUNTED -> ShortsDurationPatch.observeMounted(card, binding);
                        case MOVED -> {
                            image.bounds.offset(4, 0);
                            NativeFeedCard.onShortsImageDraw(image);
                            advance(600);
                            image.bounds.offset(-4, 0);
                            NativeFeedCard.onShortsImageDraw(image);
                        }
                        case ABSENT -> {
                            card.units.remove(image);
                            ShortsDurationPatch.observeMounted(card, binding);
                            advance(2100);
                            assertEquals(List.of("0:52"), card.durations());
                            card.units.add(0, image);
                            ShortsDurationPatch.observeMounted(card, binding);
                        }
                    }
                    advance(2100);
                    assertTrue(Details.requests.isEmpty());
                    assertEquals(List.of("0:52"), card.durations());
                    assertEquals(neighbor, card.badges().get(0));
                    for (int i = 0; i < 4; i++) {
                        NativeFeedCard.onShortsImageDraw(image);
                        NativeFeedCard.onShortsTextDraw(clock);
                    }
                    int settled = card.scans;
                    advance(2100);
                    assertEquals(settled, card.scans);
                    assertTrue(Details.requests.isEmpty());
                    clock.value = "Info";
                    NativeFeedCard.onShortsTextDraw(clock);
                    advance(200);
                    assertTrue(Details.requests.isEmpty());
                    advance(700);
                    assertEquals(List.of(supplied ? "1:42" : "0:37", "0:52"), card.durations());
                    assertEquals(neighbor, card.badges().get(1));
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void aNewOrMovedTimerRevokesDwellAndRemovalRestoresTheCachedPillOnImagePaint() throws Exception {
        for (boolean moved : new boolean[] {true, false}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card, lockup(3, OLD, TITLE, ""));
                card.mount(TITLE);
                Title metadata = new Title(card, new Rect(92, 163, 145, 183), moved ? "0:48" : "Info");
                if (moved) metadata.bounds.offset(160, 0);
                card.units.add(metadata);
                card.bind();
                advance(150);
                metadata.value = "0:48";
                metadata.bounds.set(92, 163, 145, 183);
                // Exercise both the explicit stock paint and dispatch before the first paint.
                if (moved) NativeFeedCard.onShortsTextDraw(metadata);
                advance(2100);
                assertTrue(Details.requests.isEmpty());
                assertTrue(card.durations().isEmpty());
                if (moved) metadata.bounds.offset(160, 0);
                else metadata.value = "";
                NativeFeedCard.onShortsTextDraw(metadata);
                advance(200);
                assertTrue(Details.requests.isEmpty());
                advance(700);
                assertEquals(List.of("0:37"), card.durations());
                metadata.value = "0:48";
                metadata.bounds.set(92, 163, 145, 183);
                // Draw cannot publish stale pixels even before a text callback or a posted rebind.
                assertTrue(card.durations().isEmpty());
                NativeFeedCard.onShortsTextDraw(metadata);
                advance(2100);
                assertTrue(card.durations().isEmpty());
                card.units.remove(metadata);
                NativeFeedCard.onShortsImageDraw(card.photo(0));
                advance(600);
                assertEquals(List.of("0:37"), card.durations());
                assertEquals(List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void aClockShapedTitleMustStillBeMountedAndMustNotBecomeAnEdgeTimer() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            commitOnWorker(card, searchCell(ID, TITLE, "0:47"));
            mountTile(card, true, TITLE);
            card.bind();
            assertEquals(List.of("0:47"), card.durations());
            Title title = (Title) card.units.get(2);
            Rect original = new Rect(title.bounds);
            title.bounds.set(92, 163, 145, 183);
            NativeFeedCard.onShortsTextDraw(title);
            assertTrue(card.durations().isEmpty());
            advance(2100);
            title.bounds.set(original);
            NativeFeedCard.onShortsTextDraw(title);
            advance(550);
            assertEquals(List.of("0:47"), card.durations());
            title.value = "Old model";
            NativeFeedCard.onShortsTextDraw(title);
            advance(2100);
            assertTrue(card.durations().isEmpty());
            title.value = TITLE;
            NativeFeedCard.onShortsTextDraw(title);
            advance(550);
            assertEquals(List.of("0:47"), card.durations());
        }
    }

    @Test
    public void completionCannotPublishOverAnUnpaintedTimerAndAReplacementUnitCanClearIt() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            Details.defer = true;
            commitOnWorker(card, lockup(3, OLD, TITLE, ""));
            card.mount(TITLE);
            card.bind();
            advance(400);
            assertEquals(List.of(OLD), Details.requests);
            Title timer = new Title(card, new Rect(92, 163, 145, 183), "0:48");
            card.units.add(timer);
            Details.pending.onProgress(true);
            advance(600);
            assertTrue(card.durations().isEmpty());
            Title replacement = new Title(card, new Rect(timer.bounds), "Info");
            card.units.set(2, replacement);
            NativeFeedCard.onShortsTextDraw(replacement);
            advance(600);
            assertEquals(List.of("0:37"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void stockTimerDoesNotLeaveAnUnclaimedImageAndAnUnchangedNeighborStaysVisible() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            card.load(concat(lockup(3, ID, TITLE, "0:47"), lockup(3, NEXT, TITLE, "1:03")));
            card.mount(TITLE, TITLE);
            card.units.add(new Title(card, new Rect(92, 163, 145, 183), "0:47"));
            card.bind();
            assertEquals(List.of("1:03"), card.durations());

            card.load(concat(lockup(3, "W09XmNF7D14", TITLE, "2:15"), lockup(3, NEXT, TITLE, "1:03")));
            card.units.remove(4);
            card.bind();
            advance(850);
            assertEquals(List.of("1:03"), card.durations());
            card.replaceBitmap(0);
            advance(300);
            assertEquals(List.of("2:15", "1:03"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    public void partialRowWithNoTitleCannotBeClaimedByANewModel() throws IOException {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            card.load(concat(lockup(3, ID, TITLE, "0:47"), lockup(3, NEXT, "Right", "1:03")));
            card.mount(TITLE);
            card.units.remove(1);
            card.bind();
            card.load(concat(lockup(3, "VbK8rh43wXQ", TITLE, "1:18"), lockup(3, NEXT, "Right", "1:03")));
            card.mountTitle(0, TITLE);
            card.units.add(new Photo(card, new Rect(160, 0, 310, 260)));
            card.mountTitle(1, "Right");
            card.bind();
            advance(550);
            assertEquals(List.of("1:03"), card.durations());
            card.replaceBitmap(0);
            advance(550);
            assertEquals(List.of("1:18", "1:03"), card.durations());
        }
    }

    @Test
    public void queuedSettersPreserveTheFirstTitlelessPredecessorUntilTheUiRuns() throws Exception {
        Card card = new Card();
        card.load(lockup(3, ID, "", "0:47"));
        card.mount(TITLE);
        card.units.remove(1);
        card.replaceBitmap(0);
        card.paintThumbnail(); // The first paint precedes even A's posted badge layout.
        card.loadOnWorker(lockup(3, NEXT, TITLE, "1:42"), lockup(3, "VGdqxy31LH8", TITLE, "2:15"));
        card.mountTitle(0, TITLE);
        card.bind();
        assertTrue(card.durations().isEmpty());
        // The unchanged image is still valid for A when its missing title arrives in a later response.
        card.load(lockup(3, ID, TITLE, "0:47"));
        card.bind();
        assertEquals(List.of("0:47"), card.durations());
    }

    @Test
    public void bitmapMountedBeforeUiDrainBelongsToBAndCannotBeReclaimedByA() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            byte[] a = lockup(3, OLD, TITLE, "");
            card.load(a);
            card.mount(TITLE);
            card.replaceBitmap(0);
            card.bind(); // A has a pending lookup, but its dwell has not elapsed.
            card.loadOnWorker(lockup(3, RIGHT, TITLE, ""));
            card.post(card::bind);
            card.mount(TITLE);
            card.replaceBitmap(0);
            advance(2200);
            assertEquals(List.of(RIGHT), Details.requests);
            assertEquals(List.of("0:37"), card.durations());

            card.loadOnWorker(a);
            card.post(card::bind);
            advance(2200);
            assertTrue(card.durations().isEmpty());
            assertEquals(List.of(RIGHT), Details.requests);
            card.loadOnWorker(lockup(3, RIGHT, TITLE, ""));
            card.post(card::bind);
            advance(2200);
            assertEquals(List.of("0:37"), card.durations());
            assertEquals(List.of(RIGHT), Details.requests);
        }
    }

    @Test
    public void workerSettersDoNotStealNewPixelsPaintedBeforeAnyPostedBind() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            byte[] a = lockup(3, ID, TITLE, "0:47");
            byte[] b = lockup(3, NEXT, TITLE, "1:42");
            card.load(a);
            card.mount(TITLE);
            card.replaceBitmap(0);
            card.paintThumbnail();
            card.loadOnWorker(lockup(3, OLD, TITLE, ""), b);
            card.replaceBitmap(0);
            card.paintThumbnail();
            card.loadOnWorker(a);
            card.bind();
            advance(2200);
            assertTrue(card.durations().isEmpty());
            card.loadOnWorker(b);
            card.bind();
            advance(2200);
            // OLD committed between A and B. The bitmap first seen under B may belong to OLD;
            // returning to B cannot turn that ambiguous observation into proof of ownership.
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            card.replaceBitmap(0);
            card.paintThumbnail();
            advance(550);
            assertEquals(List.of("1:42"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @Test
    public void repeatedWorkerMetadataAndAnObservedIntermediateAllowTheNextPaint() throws Exception {
        for (boolean observedIntermediate : new boolean[] {false, true}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                byte[] a = lockup(3, ID, TITLE, "0:47");
                byte[] b = lockup(3, NEXT, TITLE, "1:42");
                card.load(a);
                card.mount(TITLE);
                card.replaceBitmap(0);
                card.paintThumbnail();
                if (observedIntermediate) {
                    commitOnWorker(card, lockup(3, OLD, TITLE, ""));
                    card.replaceBitmap(0);
                    card.paintThumbnail();
                    commitOnWorker(card, b);
                } else commitOnWorker(card, b, b.clone());
                card.replaceBitmap(0);
                card.paintThumbnail();
                commitOnWorker(card, a);
                card.bind();
                advance(2200);
                assertTrue(card.durations().isEmpty());
                commitOnWorker(card, b);
                card.bind();
                advance(2200);
                assertEquals(List.of("1:42"), card.durations());
                assertTrue(Details.requests.isEmpty());
            }
        }
    }

    private static byte[] watchRow(int changed, String video, String duration) throws IOException {
        byte[] kept = typedCell(false, "VGdqxy31LH8", "Kept", "0:52");
        byte[] item = typedCell(false, video, TITLE, duration);
        return changed == 0 ? concat(item, kept) : concat(kept, item);
    }

    private static void moveWatchTile(Card card, int index, int dx) {
        card.photo(index).bounds.offset(dx, 0);
        card.units.get(index * 2 + 1).rvxBounds().offset(dx, 0);
    }

    @Test
    public void returningConfirmedBitmapAdvancesOnlyItsWatchColumnBeforeTheNextWorker() throws Exception {
        for (int changed = 0; changed < 2; changed++) {
            for (boolean supplied : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 470);
                    byte[] a = watchRow(changed, ID, "0:47");
                    commitOnWorker(card, a);
                    card.mount(changed == 0 ? TITLE : "Kept", changed == 0 ? "Kept" : TITLE);
                    if (changed == 0) moveWatchTile(card, 1, 160);
                    card.replaceBitmap(changed);
                    Photo photo = card.photo(changed);
                    Bitmap original = ((BitmapDrawable) photo.drawable).getBitmap();
                    card.bind();
                    var first = changed == 0 ? List.of("0:47", "0:52") : List.of("0:52", "0:47");
                    assertEquals(first, card.durations());
                    commitOnWorker(card, watchRow(changed, NEXT, "1:42"));
                    card.replaceBitmap(changed);
                    card.bind();
                    assertEquals(changed == 0 ? List.of("1:42", "0:52") : List.of("0:52", "1:42"),
                            card.durations());
                    commitOnWorker(card, a.clone());
                    photo.drawable = new BitmapDrawable(card.getResources(), original);
                    card.bind();
                    assertEquals(first, card.durations());
                    commitOnWorker(card, watchRow(changed, supplied ? RIGHT : OLD, supplied ? "0:32" : ""));
                    // The same physical column can also move beyond its old center during replacement.
                    if (!supplied) moveWatchTile(card, changed, 90);
                    card.replaceBitmap(changed);
                    NativeFeedCard.onShortsImageDraw(photo);
                    advance(900);
                    String duration = supplied ? "0:32" : "0:37";
                    assertEquals(changed == 0 ? List.of(duration, "0:52") : List.of("0:52", duration),
                            card.durations());
                    assertEquals(photo.bounds.right - 6, card.badges().get(changed).right);
                    assertEquals(changed == 0 ? 464 : 144, card.badges().get(1 - changed).right);
                    NativeFeedCard.onShortsImageDraw(photo);
                    advance(2100);
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void searchReturnConfirmsCachedRolesEvenWhenOnlyOneMemberChangedUnderB() throws Exception {
        for (int retained = -1; retained < 2; retained++) {
            for (boolean supplied : new boolean[] {true, false}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 150);
                    byte[] a = searchCell(ID, TITLE, "0:47");
                    commitOnWorker(card, a);
                    Photo[] pair = mountTile(card, true, TITLE);
                    Drawable[] original = {pair[0].drawable, pair[1].drawable};
                    card.bind();
                    assertEquals(List.of("0:47"), card.durations());
                    commitOnWorker(card, searchCell(NEXT, TITLE, "1:42"));
                    for (int i = 0; i < 2; i++) {
                        if (i != retained) pair[i].drawable = layerImage(i);
                    }
                    card.bind();
                    assertEquals(retained < 0 ? List.of("1:42") : List.of(), card.durations());
                    commitOnWorker(card, a.clone());
                    if (!supplied) pair = remountSearch(card, pair, 3, new Rect(1, 4, 139, 219));
                    pair[0].drawable = original[0];
                    pair[1].drawable = original[1];
                    card.bind();
                    assertEquals(List.of("0:47"), card.durations());
                    commitOnWorker(card, searchCell(supplied ? RIGHT : OLD, TITLE, supplied ? "0:32" : ""));
                    pair[0].drawable = layerImage(0);
                    pair[1].drawable = layerImage(1);
                    NativeFeedCard.onShortsImageDraw(pair[0]);
                    advance(900);
                    assertEquals(supplied ? List.of("0:32") : List.of("0:37"), card.durations());
                    assertEquals(supplied ? 144 : 133, card.badges().get(0).right);
                    NativeFeedCard.onShortsImageDraw(pair[1]);
                    advance(2100);
                    assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    private static void paintTextOnWorker(Title title) throws Exception {
        int reads = title.ownerReads;
        var task = new FutureTask<Void>(() -> {
            NativeFeedCard.onShortsTextDraw(title);
            return null;
        });
        new Thread(task).start();
        task.get(5, TimeUnit.SECONDS);
        assertEquals(reads, title.ownerReads);
    }

    @Test
    public void changedWatchTitleAloneResolvesTheSamePartialBitmapAfterRetryExhaustion() throws Exception {
        for (int column = 0; column < 2; column++) {
            for (boolean supplied : new boolean[] {false, true}) {
                for (boolean replace : new boolean[] {false, true}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 310);
                        byte[] a = typedCell(false, ID, "Earlier title", "0:47");
                        byte[] kept = typedCell(false, "VGdqxy31LH8", "Kept", "0:52");
                        commitOnWorker(card, column == 0 ? concat(a, kept) : concat(kept, a));
                        card.mount(column == 0 ? "Earlier title" : "Kept", column == 0 ? "Kept" : "Earlier title");
                        card.bind();
                        commitOnWorker(card, watchRow(column, supplied ? NEXT : OLD, supplied ? "1:42" : ""));
                        card.replaceBitmap(column);
                        Photo image = card.photo(column);
                        Title title = (Title) card.units.get(2 * column + 1);
                        card.units.clear();
                        card.units.add(image);
                        card.units.add(title);
                        card.bind();
                        advance(2100);
                        int scans = card.scans;
                        for (int i = 0; i < 5; i++) NativeFeedCard.onShortsTextDraw(title);
                        advance(600);
                        assertEquals(scans, card.scans);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());

                        if (replace) {
                            title = new Title(card, new Rect(title.bounds), TITLE);
                            card.units.set(1, title);
                        } else title.value = TITLE;
                        paintTextOnWorker(title);
                        advance(600);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        // No image paint, owner count change, layout or model notification.
                        for (int i = 0; i < 5; i++) NativeFeedCard.onShortsTextDraw(title);
                        advance(900);
                        assertEquals(supplied ? List.of("1:42") : List.of("0:37"), card.durations());
                        assertEquals(144 + 160 * column, card.badges().get(0).right);
                        scans = card.scans;
                        int labels = card.labelReads;
                        for (int i = 0; i < 5; i++) NativeFeedCard.onShortsTextDraw(title);
                        advance(2100);
                        assertEquals(scans, card.scans);
                        // The resolved title itself is now guarded against paint-only replacement. No
                        // other label may be parsed, and a stable paint must not queue a new layout.
                        assertTrue(card.labelReads <= labels + 5);
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void aLateWatchTitleCannotAuthorizeRetainedPixels() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            commitOnWorker(card, concat(typedCell(false, ID, "Earlier title", "0:47"),
                    typedCell(false, "VGdqxy31LH8", "Kept", "0:52")));
            card.mount("Earlier title", "Kept");
            card.bind();
            commitOnWorker(card, watchRow(0, OLD, ""));
            card.units.subList(2, 4).clear();
            card.bind();
            advance(2100);
            Title title = (Title) card.units.get(1);
            title.value = TITLE;
            NativeFeedCard.onShortsTextDraw(title);
            advance(900);
            assertTrue(card.durations().isEmpty());
            assertTrue(Details.requests.isEmpty());
            card.replaceBitmap(0);
            NativeFeedCard.onShortsImageDraw(card.photo(0));
            advance(900);
            assertEquals(List.of("0:37"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void lateEllipsizedSearchTitleWakesTheConfirmedPairWithoutAnImagePaint() throws Exception {
        for (boolean supplied : new boolean[] {true, false}) {
            try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                Card card = attachedCard(activity.get(), 150);
                commitOnWorker(card,
                        searchCell(supplied ? NEXT : OLD, "Newly returned result", supplied ? "1:42" : ""));
                mountTile(card, true, "Earlier result");
                card.bind();
                advance(2100);
                Title title = (Title) card.units.get(2);
                NativeFeedCard.onShortsTextDraw(title);
                advance(600);
                assertTrue(card.durations().isEmpty());
                assertTrue(Details.requests.isEmpty());
                title.value = "Newly returned…";
                NativeFeedCard.onShortsTextDraw(title);
                NativeFeedCard.onShortsTextDraw(title);
                advance(900);
                assertEquals(supplied ? List.of("1:42") : List.of("0:37"), card.durations());
                assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
            }
            Details.requests.clear();
        }
    }

    @Test
    public void confirmedWatchLeafCanResolveItsTitlelessPartialImageAfterRetries() throws Exception {
        for (int changed = 0; changed < 2; changed++) {
            for (boolean supplied : new boolean[] {true, false}) {
                for (boolean retained : new boolean[] {false, true}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 310);
                        commitOnWorker(card, watchRow(changed, ID, "0:47"));
                        card.mount(changed == 0 ? TITLE : "Kept", changed == 0 ? "Kept" : TITLE);
                        card.replaceBitmap(changed);
                        Photo image = card.photo(changed);
                        var units = new ArrayList<>(card.units);
                        card.bind();
                        commitOnWorker(card, watchRow(changed, supplied ? NEXT : OLD, supplied ? "1:42" : ""));
                        if (!retained) card.replaceBitmap(changed);
                        card.units.clear();
                        card.units.add(image);
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        card.units.clear();
                        card.units.addAll(units);
                        // For a new image, only the formerly titleless leaf repaints, without a new bitmap.
                        NativeFeedCard.onShortsImageDraw(retained ? card.photo(1 - changed) : image);
                        advance(900);
                        if (retained) {
                            assertEquals(List.of("0:52"), card.durations());
                            assertTrue(Details.requests.isEmpty());
                            card.replaceBitmap(changed);
                            NativeFeedCard.onShortsImageDraw(image);
                            advance(900);
                        }
                        String value = supplied ? "1:42" : "0:37";
                        assertEquals(changed == 0 ? List.of(value, "0:52") : List.of("0:52", value),
                                card.durations());
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void provisionalWatchGenerationDoesNotTransferToAnotherWorkerOrAnotherColumn() throws Exception {
        for (int changed = 0; changed < 2; changed++) {
            for (boolean replace : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 310);
                    commitOnWorker(card, watchRow(changed, ID, "0:47"));
                    card.mount(changed == 0 ? TITLE : "Kept", changed == 0 ? "Kept" : TITLE);
                    card.bind();
                    commitOnWorker(card, watchRow(changed, NEXT, "1:42"));
                    card.replaceBitmap(changed);
                    Photo image = card.photo(changed);
                    var units = new ArrayList<>(card.units);
                    card.units.clear();
                    card.units.add(image);
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    commitOnWorker(card, watchRow(changed, OLD, ""));
                    card.units.clear();
                    card.units.addAll(units);
                    if (replace) card.replaceBitmap(changed);
                    card.bind();
                    advance(900);
                    if (!replace) {
                        assertEquals(List.of("0:52"), card.durations());
                        assertTrue(Details.requests.isEmpty());
                        card.replaceBitmap(changed);
                        NativeFeedCard.onShortsImageDraw(image);
                        advance(900);
                    }
                    assertEquals(changed == 0 ? List.of("0:37", "0:52") : List.of("0:52", "0:37"),
                            card.durations());
                    assertEquals(List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void absentWatchColumnSurvivesBlockersAndNeighborMovementWithoutBorrowingItsPixels() throws Exception {
        for (int missing = 0; missing < 2; missing++) {
            for (boolean supplied : new boolean[] {true, false}) {
                for (boolean retained : new boolean[] {false, true}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 310);
                        commitOnWorker(card, watchRow(missing, ID, "0:47"));
                        card.mount(missing == 0 ? TITLE : "Kept", missing == 0 ? "Kept" : TITLE);
                        card.replaceBitmap(missing);
                        Photo image = card.photo(missing);
                        Photo neighbor = card.photo(1 - missing);
                        card.bind();
                        var title = card.units.remove(missing * 2 + 1);
                        card.units.remove(image);
                        Photo blocker = new Photo(card, new Rect(neighbor.bounds));
                        card.units.add(0, blocker);
                        card.bind();
                        advance(2100);
                        assertTrue(card.durations().isEmpty());
                        assertTrue(Details.requests.isEmpty());
                        // Move the neighbor into the gap while its own role and its blocker are present.
                        int shift = missing == 0 ? -160 : 160;
                        neighbor.bounds.offset(shift, 0);
                        blocker.bounds.set(neighbor.bounds);
                        NativeFeedCard.onShortsImageDraw(neighbor);
                        advance(600);
                        assertTrue(card.durations().isEmpty());
                        neighbor.bounds.offset(-shift, 0);
                        card.units.remove(blocker);
                        commitOnWorker(card, watchRow(missing, supplied ? NEXT : OLD, supplied ? "1:42" : ""));
                        card.bind();
                        advance(2100);
                        assertEquals(List.of("0:52"), card.durations());
                        card.units.add(missing * 2, image);
                        card.units.add(missing * 2 + 1, title);
                        if (!retained) card.replaceBitmap(missing);
                        NativeFeedCard.onShortsImageDraw(image);
                        advance(900);
                        if (retained) {
                            assertEquals(List.of("0:52"), card.durations());
                            assertTrue(Details.requests.isEmpty());
                            card.replaceBitmap(missing);
                            NativeFeedCard.onShortsImageDraw(image);
                            advance(900);
                        }
                        String value = supplied ? "1:42" : "0:37";
                        assertEquals(missing == 0 ? List.of(value, "0:52") : List.of("0:52", value),
                                card.durations());
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void titlelessWatchEvidenceFollowsOnlyItsOwnWorkerRevision() throws Exception {
        for (int changed = 0; changed < 2; changed++) {
            for (boolean skipped : new boolean[] {false, true}) {
                try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                    Card card = attachedCard(activity.get(), 310);
                    commitOnWorker(card, watchRow(changed, ID, "0:47"));
                    card.mount(changed == 0 ? TITLE : "Kept", changed == 0 ? "Kept" : TITLE);
                    card.bind();
                    if (skipped) commitOnWorker(card, watchRow(changed, NEXT, "1:42"));
                    commitOnWorker(card, watchRow(changed, OLD, ""));
                    card.replaceBitmap(changed);
                    Photo image = card.photo(changed);
                    var units = new ArrayList<>(card.units);
                    card.units.clear();
                    card.units.add(image);
                    card.bind();
                    advance(2100);
                    assertTrue(card.durations().isEmpty());
                    byte[] neighbor = typedCell(false, RIGHT, "Kept", "0:32");
                    byte[] item = typedCell(false, OLD, TITLE, "");
                    commitOnWorker(card, changed == 0 ? concat(item, neighbor) : concat(neighbor, item));
                    card.units.clear();
                    card.units.addAll(units);
                    card.replaceBitmap(1 - changed);
                    card.bind();
                    advance(900);
                    if (skipped) {
                        // B was not observed. Its possible bitmap cannot become C's on title arrival.
                        assertEquals(List.of("0:32"), card.durations());
                        assertTrue(Details.requests.isEmpty());
                        card.replaceBitmap(changed);
                        NativeFeedCard.onShortsImageDraw(image);
                        advance(900);
                    }
                    assertEquals(changed == 0 ? List.of("0:37", "0:32") : List.of("0:32", "0:37"),
                            card.durations());
                    assertEquals(List.of(OLD), Details.requests);
                }
                Details.requests.clear();
            }
        }
    }

    @Test
    public void watchShelfRequiresAnAttributedPredecessorInEachPhysicalColumn() throws Exception {
        for (int changed = 0; changed < 2; changed++) {
            for (InterveningPaint mode : InterveningPaint.values()) {
                for (boolean supplied : new boolean[] {true, false}) {
                    try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
                        Card card = attachedCard(activity.get(), 310);
                        commitOnWorker(card, watchRow(changed, ID, "0:47"));
                        card.mount(changed == 0 ? TITLE : "Kept", changed == 0 ? "Kept" : TITLE);
                        card.replaceBitmap(changed);
                        Photo photo = card.photo(changed);
                        Drawable a = photo.drawable;
                        if (mode != InterveningPaint.UNTRUSTED) card.bind();
                        commitOnWorker(card, watchRow(changed, NEXT, "1:42"));
                        if (mode == InterveningPaint.RETAINED || mode == InterveningPaint.UNTRUSTED) {
                            card.bind();
                            advance(2100);
                            assertEquals(List.of("0:52"), card.durations());
                        }
                        card.replaceBitmap(changed);
                        Drawable b = photo.drawable;
                        boolean observed = mode == InterveningPaint.CONFIRMED || mode == InterveningPaint.REPLAYED;
                        if (observed) {
                            card.bind();
                            assertEquals(changed == 0 ? List.of("1:42", "0:52") : List.of("0:52", "1:42"),
                                    card.durations());
                            if (mode == InterveningPaint.REPLAYED) {
                                photo.drawable = a;
                                card.bind();
                                assertEquals(List.of("0:52"), card.durations());
                            }
                        }
                        byte[] c = watchRow(changed, supplied ? RIGHT : OLD, supplied ? "0:32" : "");
                        commitOnWorker(card, c, c.clone());
                        if (observed) card.replaceBitmap(changed);
                        card.bind();
                        if (!observed) {
                            advance(2100);
                            assertEquals(List.of("0:52"), card.durations());
                            assertEquals(changed == 0 ? 304 : 144, card.badges().get(0).right);
                            assertTrue(Details.requests.isEmpty());
                            card.replaceBitmap(changed);
                            NativeFeedCard.onShortsImageDraw(photo);
                        }
                        advance(900);
                        String value = supplied ? "0:32" : "0:37";
                        var expected = changed == 0 ? List.of(value, "0:52") : List.of("0:52", value);
                        assertEquals(expected, card.durations());
                        Drawable confirmed = photo.drawable;
                        photo.drawable = b;
                        card.bind();
                        assertEquals(List.of("0:52"), card.durations());
                        photo.drawable = confirmed;
                        NativeFeedCard.onShortsImageDraw(photo);
                        advance(900);
                        assertEquals(expected, card.durations());
                        assertEquals(supplied ? List.of() : List.of(OLD), Details.requests);
                    }
                    Details.requests.clear();
                }
            }
        }
    }

    @Test
    public void skippedChangesOnTheLeftDoNotInvalidateAnObservedRightAcrossPartialAndUnknownRows() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 310);
            commitOnWorker(card, concat(typedCell(false, ID, TITLE, "0:47"),
                    typedCell(false, RIGHT, "Neighbor", "0:32")));
            card.mount(TITLE, "Neighbor");
            card.bind();
            assertEquals(List.of("0:47", "0:32"), card.durations());
            commitOnWorker(card, typedCell(false, NEXT, TITLE, "1:42"));
            card.replaceBitmap(0);
            var leftTitle = card.units.remove(1);
            Photo left = (Photo) card.units.remove(0);
            commitOnWorker(card, ordinary(), encodeString(1, "unknown"),
                    concat(typedCell(false, OLD, TITLE, ""), typedCell(false, "VGdqxy31LH8", "Neighbor", "0:52")));
            card.replaceBitmap(0); // Only the physical right column is present.
            card.bind();
            advance(2100);
            assertEquals(List.of("0:52"), card.durations());
            assertEquals(304, card.badges().get(0).right);
            card.units.add(0, left);
            card.units.add(1, leftTitle);
            NativeFeedCard.onShortsImageDraw(left);
            advance(2100);
            assertEquals(List.of("0:52"), card.durations());
            assertTrue(Details.requests.isEmpty());
            card.replaceBitmap(0);
            NativeFeedCard.onShortsImageDraw(left);
            advance(900);
            assertEquals(List.of("0:37", "0:52"), card.durations());
            assertEquals(List.of(OLD), Details.requests);
        }
    }

    @Test
    public void unseenFirstGenerationAfterWorkerReplacementIsNotEvidenceForEitherModel() throws Exception {
        try (var activity = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Card card = attachedCard(activity.get(), 150);
            byte[] a = lockup(3, ID, TITLE, "0:47");
            card.load(a);
            card.mount(TITLE);
            card.replaceBitmap(0);
            // Neither model has painted or run a layout. There is no evidence about this bitmap's origin.
            card.loadOnWorker(lockup(3, OLD, TITLE, ""));
            card.bind();
            advance(2200);
            assertTrue(Details.requests.isEmpty());
            assertTrue(card.durations().isEmpty());
            card.loadOnWorker(a);
            card.bind();
            advance(550);
            assertTrue(card.durations().isEmpty());
            card.replaceBitmap(0);
            advance(600);
            assertEquals(List.of("0:47"), card.durations());
            assertTrue(Details.requests.isEmpty());
        }
    }

    @After
    public void drainPostedBinds() {
        // Robolectric discards pending messages between tests but can reuse the same classloader.
        // Let the real coalesced root update release its scheduled flag before the looper is reset.
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        // A queued element from this host must finish registering against this test's cache.
        FeedVideoCardsPatch.awaitElementAnalyses();
    }

    @Before
    public void setup() {
        Details.requests.clear();
        Details.defer = false;
        Details.pending = null;
        Details.queueNext = false;
        Details.queued = null;
        Details.dispatches = 0;
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        Included.elements = new ShortsElements();
    }

    @Test
    public void modelTypeNotTemplateOrThumbnailFilenameControlsTheRecycledNativeCard() throws IOException {
        Card card = new Card();
        card.mount("Original title");
        card.load(lockup(3, ID, "Original title", "0:47"));
        card.bind();
        assertEquals(List.of("0:47"), card.durations());
        assertTrue(ShortsDurationPatch.hasBadges(card));

        // The processor changes first, without a new layout or new paint units.
        card.load(lockup(3, NEXT, TITLE, "2:01"));
        assertTrue(card.durations().isEmpty());
        card.bind();
        assertFalse(ShortsDurationPatch.hasBadges(card));
        card.mount(TITLE);
        card.bind();
        assertEquals(List.of("2:01"), card.durations());

        // The same title cannot confirm the new model while its predecessor's thumbnail is still mounted.
        card.load(lockup(3, "AqWdMv93Q1g", TITLE, "1:54"));
        card.bind();
        assertTrue(card.durations().isEmpty());
        card.mount(TITLE);
        card.bind();
        assertEquals(List.of("1:54"), card.durations());
        card.load(lockup(1, ID, TITLE, "0:47"));
        card.bind();
        assertFalse(ShortsDurationPatch.hasBadges(card));
    }
}
