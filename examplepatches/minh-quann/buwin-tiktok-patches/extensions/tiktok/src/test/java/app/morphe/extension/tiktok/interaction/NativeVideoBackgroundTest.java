package app.morphe.extension.tiktok.interaction;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.widget.FrameLayout;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.tiktok.settings.Settings;
import app.morphe.extension.tiktok.settings.SettingsStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {30,35}, manifest = Config.NONE)
public class NativeVideoBackgroundTest {
    @org.junit.Before public void useSolidBarForLegacyViewportTests() throws Exception {
        Utils.setContext(org.robolectric.RuntimeEnvironment.getApplication());
        Settings.BOTTOM_BAR_STYLE.save("black");
        resetBarStyle();
    }
    @org.junit.After public void restoreDefaultBarStyle() throws Exception {
        Settings.BOTTOM_BAR_STYLE.resetToDefault();
        resetBarStyle();
    }
    private static void resetBarStyle() throws Exception {
        var reset = app.morphe.extension.tiktok.feed.NativeGlassBar.class.getDeclaredMethod("resetForTests");
        reset.setAccessible(true); reset.invoke(null);
    }
    public static class Video {
        int width = 1080, height = 1080;
        public int getWidth() { return width; }
        public int getHeight() { return height; }
    }
    public static class Post {
        String id = "square";
        Video video = new Video();
        public Video getVideo() { return video; }
        public String getAid() { return id; }
    }
    public static class Component {
        public View LLJLLIL;
        public Object LLLIIL = new Object();
        Post post = new Post();
        int requests;
        public Post Dp() { return post; }
        public void fq() { requests++; }
    }
    public static class Callback {
        public Component LL;
        Callback(Component component) { LL = component; NativeVideoBackground.rememberCover(this); }
    }
    @Test public void nativeCoverPaintsOnlyCurrentCellAndRestoresBackgroundWhenRecycled() {
        try (var controller = Robolectric.buildActivity(com.ss.android.ugc.aweme.main.MainActivity.class).setup()) {
            var activity = controller.get(); Utils.setContext(activity);
            SettingsStatus.videoOverlaysEnabled = true;
            Settings.STATUS_BAR_STYLE.save(Settings.STATUS_BAR_STYLE_SCALE);
            Settings.FIT_VIDEO_TO_SCREEN.save(false);
            FrameLayout cell = new FrameLayout(activity), area = new FrameLayout(activity);
            cell.addView(area, new FrameLayout.LayoutParams(-1,-1)); activity.setContentView(cell);
            cell.measure(View.MeasureSpec.makeMeasureSpec(1320,1073741824), View.MeasureSpec.makeMeasureSpec(2638,1073741824));
            cell.layout(0,0,1320,2638);
            Component component = new Component(); component.LLJLLIL = area;
            ColorDrawable original = new ColorDrawable(Color.BLACK); area.setBackground(original);
            NativeVideoBackground.bind(component); NativeVideoBackground.bind(component);
            assertEquals(1, component.requests);
            Callback current = new Callback(component), stale = new Callback(component);
            Bitmap cover = Bitmap.createBitmap(400,400,Bitmap.Config.ARGB_8888); cover.eraseColor(Color.BLUE);
            assertTrue(NativeVideoBackground.cover(current,cover));
            assertNotSame(original,area.getBackground());
            component.post.id = "portrait"; component.post.video.height = 2160;
            NativeVideoBackground.bind(component);
            assertSame(original,area.getBackground());
            assertTrue(NativeVideoBackground.cover(stale,cover));
            assertSame(original,area.getBackground());
            assertFalse(cover.isRecycled());
            SettingsStatus.videoOverlaysEnabled = false;
        }
    }
    @Test public void blurIsBoundedAndNeverMutatesTheNativeCachedCover() {
        Bitmap source = Bitmap.createBitmap(400,400,Bitmap.Config.ARGB_8888);
        source.eraseColor(Color.RED);
        Bitmap blurred = NativeVideoBackground.blur(source);
        assertEquals(64,blurred.getWidth()); assertEquals(64,blurred.getHeight());
        assertEquals(Color.RED,blurred.getPixel(20,20)); assertFalse(source.isRecycled());
    }
    @Test @Config(sdk = {30,35,37})
    public void nativePagerExpansionRechecksAmbientFillWithoutRebindingThePost() {
        try (var controller = Robolectric.buildActivity(com.ss.android.ugc.aweme.main.MainActivity.class).setup()) {
            var activity = controller.get(); Utils.setContext(activity);
            SettingsStatus.videoOverlaysEnabled = true;
            Settings.STATUS_BAR_STYLE.save(Settings.STATUS_BAR_STYLE_SCALE);
            Settings.FIT_VIDEO_TO_SCREEN.save(false);
            FrameLayout cell = new FrameLayout(activity), area = new FrameLayout(activity);
            cell.addView(area, new FrameLayout.LayoutParams(-1,-1)); activity.setContentView(cell);
            cell.measure(View.MeasureSpec.makeMeasureSpec(1320,1073741824), View.MeasureSpec.makeMeasureSpec(2638,1073741824));
            cell.layout(0,0,1320,2638);
            Component component = new Component(); component.LLJLLIL = area;
            component.post.video.height = 1920;
            NativeVideoBackground.bind(component);
            assertEquals(0, component.requests);
            cell.measure(View.MeasureSpec.makeMeasureSpec(1320,1073741824), View.MeasureSpec.makeMeasureSpec(2868,1073741824));
            cell.layout(0,0,1320,2868);
            assertEquals(1, component.requests);
            NativeVideoBackground.bind(component);
            assertEquals(1, component.requests);
            NativeVideoBackground.release(component);
            cell.layout(0,0,1320,2638); cell.layout(0,0,1320,2868);
            assertEquals(1, component.requests);
            SettingsStatus.videoOverlaysEnabled = false;
        }
    }

    @Test @Config(sdk = {35,37}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void ambientHoldsAcrossMissingCoverThenBlendsWithoutBlackAndClearsLetterbox() {
        try (var controller = Robolectric.buildActivity(android.app.Activity.class).setup()) {
            var activity = controller.get(); Utils.setContext(activity);
            FrameLayout root = new FrameLayout(activity);
            View first = new View(activity), next = new View(activity), bar = new View(activity);
            root.addView(first, new FrameLayout.LayoutParams(400,300));
            root.addView(next, new FrameLayout.LayoutParams(400,300));
            FrameLayout.LayoutParams slot = new FrameLayout.LayoutParams(400,100); slot.topMargin = 300;
            root.addView(bar,slot);
            ((android.view.ViewGroup)activity.getWindow().getDecorView()).addView(root,
                    new android.view.ViewGroup.LayoutParams(400,400));
            root.measure(View.MeasureSpec.makeMeasureSpec(400,1073741824),View.MeasureSpec.makeMeasureSpec(400,1073741824));
            root.layout(0,0,400,400);
            Bitmap red = Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888); red.eraseColor(Color.RED);
            Bitmap blue = Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888); blue.eraseColor(Color.BLUE);
            Bitmap output = Bitmap.createBitmap(400,100,Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output);
            NativeVideoAmbient.cover(first,red); NativeVideoAmbient.select(bar,first);
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            assertTrue(Color.red(output.getPixel(200,20)) > 180);
            NativeVideoAmbient.expect(next,"next"); NativeVideoAmbient.select(bar,next);
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            assertFalse("Holding the visual must not mark the new source's cover ready",NativeVideoAmbient.hasColors(bar));
            assertTrue("A pending cover must not flash black",Color.red(output.getPixel(200,20)) > 180);
            org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(1200));
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            assertTrue("Even a slow cover must not expire through black",Color.red(output.getPixel(200,20)) > 180);
            NativeVideoAmbient.cover(next,blue,"next");
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            assertTrue("Crossfade begins from the visible strip",Color.red(output.getPixel(200,20)) > 180);
            org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(90));
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            int middle = output.getPixel(200,20);
            assertTrue("Intermediate frame blends both videos",Color.red(middle) > 50 && Color.blue(middle) > 50);
            org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(100));
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            assertTrue(Color.blue(output.getPixel(200,20)) > 180);
            assertFalse(NativeVideoAmbient.needsFrame(bar));
            // An incoming player can overlap the bar geometrically while its top is
            // still moving down the pager. It must not erase the held strip with a hole.
            next.layout(0,40,400,400);
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            assertTrue("Transient player bounds must not punch black holes",Color.blue(output.getPixel(200,20)) > 180);
            for (int bottom = 290; bottom >= 270; bottom -= 10) {
                org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(200));
                next.layout(0,40,400,bottom);
                canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
                assertTrue("A moving pager must not expire the held strip",Color.blue(output.getPixel(200,80)) > 100);
            }
            next.layout(0,0,400,150);
            NativeVideoAmbient.drawSmooth(bar,canvas);
            org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(301));
            NativeVideoAmbient.drawSmooth(bar,canvas);
            org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(181));
            canvas.drawColor(Color.BLACK); NativeVideoAmbient.drawSmooth(bar,canvas);
            assertEquals("A settled letterbox must not keep another video's colors",Color.BLACK,output.getPixel(200,20));
            assertFalse(NativeVideoAmbient.needsFrame(bar));
            NativeVideoAmbient.release(bar);
        }
    }

    @Test @Config(sdk = {35,37}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void liveFallbackUsesHiddenFullSizePosterAndIgnoresAvatarArtwork() {
        try (var controller = Robolectric.buildActivity(android.app.Activity.class).setup()) {
            var activity = controller.get();
            FrameLayout root = new FrameLayout(activity);
            View source = new View(activity);
            android.widget.ImageView avatar = new android.widget.ImageView(activity), poster = new android.widget.ImageView(activity);
            Bitmap avatarBitmap = Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888); avatarBitmap.eraseColor(Color.RED);
            Bitmap cover = Bitmap.createBitmap(100,150,Bitmap.Config.ARGB_8888); cover.eraseColor(Color.BLUE);
            avatar.setImageBitmap(avatarBitmap); poster.setImageBitmap(cover);
            root.addView(source,new FrameLayout.LayoutParams(400,600));
            root.addView(avatar,new FrameLayout.LayoutParams(40,40));
            activity.setContentView(root);
            root.measure(View.MeasureSpec.makeMeasureSpec(400,1073741824),View.MeasureSpec.makeMeasureSpec(600,1073741824));
            root.layout(0,0,400,600);
            assertNull("Avatar pixels must never become the video background",NativeVideoAmbient.nativePoster(source));
            root.addView(poster,new FrameLayout.LayoutParams(400,600));
            root.measure(View.MeasureSpec.makeMeasureSpec(400,1073741824),View.MeasureSpec.makeMeasureSpec(600,1073741824));
            root.layout(0,0,400,600); poster.setVisibility(View.GONE);
            android.graphics.Rect oldBounds = poster.getDrawable().copyBounds();
            Bitmap result = NativeVideoAmbient.nativePoster(source);
            assertNotNull("Keep using the native cached poster after the player hides it",result);
            assertEquals(64,result.getWidth()); assertEquals(64,result.getHeight());
            assertEquals(Color.BLUE,result.getPixel(32,32));
            assertEquals(oldBounds,poster.getDrawable().getBounds());
            assertFalse(cover.isRecycled());
        }
    }

    @Test @Config(sdk = {35,37}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void fullyFilledPortraitRequestsBlurOnlyForTabsWithoutReplacingPlayerBackground() throws Exception {
        try (var controller = Robolectric.buildActivity(com.ss.android.ugc.aweme.main.MainActivity.class).setup()) {
            var activity = controller.get(); Utils.setContext(activity);
            SettingsStatus.videoOverlaysEnabled = true;
            Settings.STATUS_BAR_STYLE.save(Settings.STATUS_BAR_STYLE_SCALE);
            Settings.FIT_VIDEO_TO_SCREEN.save(false);
            Settings.BOTTOM_BAR_STYLE.save("glass");
            var reset = app.morphe.extension.tiktok.feed.NativeGlassBar.class.getDeclaredMethod("resetForTests");
            reset.setAccessible(true); reset.invoke(null);
            try {
                FrameLayout cell = new FrameLayout(activity), area = new FrameLayout(activity);
                cell.addView(area, new FrameLayout.LayoutParams(-1,-1)); activity.setContentView(cell);
                cell.measure(View.MeasureSpec.makeMeasureSpec(1320,1073741824), View.MeasureSpec.makeMeasureSpec(2638,1073741824));
                cell.layout(0,0,1320,2638);
                Component component = new Component(); component.LLJLLIL = area;
                component.post.video.height = 2160;
                ColorDrawable original = new ColorDrawable(Color.BLACK); area.setBackground(original);
                NativeVideoBackground.bind(component); NativeVideoBackground.bind(component);
                assertEquals("Filled portraits must request their own native cover once",1,component.requests);
                Bitmap cover = Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888); cover.eraseColor(Color.RED);
                assertTrue(NativeVideoBackground.cover(new Callback(component),cover));
                assertSame("Tabs blur must never replace the filled player's background", original,area.getBackground());
                NativeVideoBackground.release(component);
                assertNotNull("Native unBind must not discard a preloaded cover",NativeVideoAmbient.cached(area,component.post.id));
                NativeVideoBackground.bind(component);
                assertEquals("Rebinding the same post reuses its cached blur",1,component.requests);
                component.post.id = "after-unbind";
                NativeVideoBackground.bind(component);
                Callback afterUnbind = new Callback(component);
                NativeVideoBackground.release(component);
                assertTrue(NativeVideoBackground.cover(afterUnbind,cover));
                assertNotNull("A valid cover arriving after unBind must still be cached",NativeVideoAmbient.cached(area,"after-unbind"));
                // A bitmap may finish on the loader thread, then the cell can recycle
                // before its UI publication. Never publish that old cover on the new post.
                component.post.id = "queued";
                NativeVideoBackground.bind(component);
                Callback queued = new Callback(component);
                Thread loader = new Thread(() -> assertTrue(NativeVideoBackground.cover(queued,cover)));
                loader.start(); loader.join();
                component.post.id = "newer";
                NativeVideoBackground.bind(component);
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
                assertNull("An old queued callback cannot paint a recycled cell",NativeVideoAmbient.cached(area,"newer"));
                int requests = component.requests;
                component.post.id = "landscape"; component.post.video.width = 2160; component.post.video.height = 1080;
                NativeVideoBackground.bind(component);
                assertEquals("Landscape video must not request a tabs cover",requests,component.requests);
                NativeVideoBackground.release(component);
            } finally {
                Settings.BOTTOM_BAR_STYLE.resetToDefault(); reset.invoke(null);
                SettingsStatus.videoOverlaysEnabled = false;
            }
        }
    }

    @Test @Config(sdk = {35,37}) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void ambientUsesCurrentVideoColorsOnlyInTheGapAndReusesUnchangedSamples() {
        try (var controller = Robolectric.buildActivity(android.app.Activity.class).setup()) {
            var activity = controller.get(); Utils.setContext(activity);
            FrameLayout root = new FrameLayout(activity);
            View source = new View(activity), next = new View(activity), bar = new View(activity);
            root.addView(source, new FrameLayout.LayoutParams(400, 300));
            root.addView(next, new FrameLayout.LayoutParams(400, 300));
            FrameLayout.LayoutParams slot = new FrameLayout.LayoutParams(400, 100); slot.topMargin = 300;
            root.addView(bar, slot);
            // Attach at the window's top rather than its default status-bar inset.
            ((android.view.ViewGroup)activity.getWindow().getDecorView()).addView(root,
                    new android.view.ViewGroup.LayoutParams(400,400));
            root.measure(View.MeasureSpec.makeMeasureSpec(400,1073741824), View.MeasureSpec.makeMeasureSpec(400,1073741824));
            root.layout(0,0,400,400);
            Bitmap video = Bitmap.createBitmap(30,20,Bitmap.Config.ARGB_8888);
            for (int y = 0; y < 20; y++) for (int x = 0; x < 30; x++)
                video.setPixel(x,y,x < 10 ? Color.RED : x < 20 ? Color.GREEN : Color.BLUE);
            assertTrue(NativeVideoAmbient.frame(bar,source,video));
            assertFalse("An unchanged sample must not rebuild shaders/redraw", NativeVideoAmbient.frame(bar,source,video));
            Bitmap output = Bitmap.createBitmap(400,100,Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output); canvas.drawColor(Color.MAGENTA);
            NativeVideoAmbient.draw(bar,canvas);
            int left = output.getPixel(10,5), middle = output.getPixel(200,5), right = output.getPixel(390,5);
            assertTrue(Color.red(left) > Color.blue(left));
            assertTrue(Color.green(middle) > Color.red(middle));
            assertTrue(Color.blue(right) > Color.red(right));
            assertTrue("Ambient fades downwards", Color.red(output.getPixel(10,95)) < Color.red(left));
            source.layout(0,0,400,200); // Landscape picture far above the bar, as in the reported screenshot.
            canvas.drawColor(Color.MAGENTA); NativeVideoAmbient.draw(bar,canvas);
            assertFalse(NativeVideoAmbient.reachesBar(bar, source));
            assertEquals("Distant letterbox gaps must remain unchanged",Color.MAGENTA,output.getPixel(10,5));
            source.layout(0,0,400,299);
            assertTrue("A picture at the bar edge may extend its colors",NativeVideoAmbient.reachesBar(bar,source));
            source.layout(0,40,400,300);
            assertFalse("A picture that does not fill status space must leave tabs black",NativeVideoAmbient.reachesBar(bar,source));
            source.layout(0,0,400,400); // The playing picture now covers the complete bar.
            canvas.drawColor(Color.MAGENTA); NativeVideoAmbient.draw(bar,canvas);
            assertEquals("Never paint over real video pixels",Color.MAGENTA,output.getPixel(10,5));
            // Raw player bounds still overlap the bar, but its native parent clips at
            // the seek boundary. The blurred cover must fill this actually empty gap.
            root.removeView(source);
            FrameLayout clipped = new FrameLayout(activity);
            clipped.addView(source,new FrameLayout.LayoutParams(400,400));
            root.addView(clipped,new FrameLayout.LayoutParams(400,300));
            bar.bringToFront();
            root.measure(View.MeasureSpec.makeMeasureSpec(400,1073741824), View.MeasureSpec.makeMeasureSpec(400,1073741824));
            root.layout(0,0,400,400);
            Bitmap blurred = NativeVideoBackground.blur(video);
            NativeVideoAmbient.cover(source,blurred);
            canvas.drawColor(Color.MAGENTA); NativeVideoAmbient.draw(bar,canvas);
            assertNotEquals("Clipped player bounds must not hide the cached blur",Color.MAGENTA,output.getPixel(10,5));
            assertTrue("Blur keeps the current cover's spatial color",Color.red(output.getPixel(10,5)) > Color.blue(output.getPixel(10,5)));
            NativeVideoAmbient.expect(source,"recycled");
            assertFalse("A recycled cell immediately drops its previous colors",NativeVideoAmbient.hasColors(bar));
            Bitmap blue = Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888); blue.eraseColor(Color.BLUE);
            assertFalse("An old cover cannot replace the new post",NativeVideoAmbient.cover(source,blurred,"old"));
            assertTrue(NativeVideoAmbient.cover(source,blue,"recycled"));
            NativeVideoAmbient.select(bar,source);
            canvas.drawColor(Color.MAGENTA); NativeVideoAmbient.draw(bar,canvas);
            assertTrue("Same-cell cover changes refresh the selected background",Color.blue(output.getPixel(10,5)) > Color.red(output.getPixel(10,5)));
            NativeVideoAmbient.expect(source,"live");
            Object liveTicket = NativeVideoAmbient.fallbackTicket(bar,source);
            assertNotNull(liveTicket);
            assertTrue("A LIVE edge can supply the missing native-cover path",NativeVideoAmbient.fallback(bar,source,liveTicket,blue));
            assertFalse("A successful edge is not captured repeatedly",NativeVideoAmbient.fallback(bar,source,liveTicket,blue));
            NativeVideoAmbient.expect(source,"next-live");
            assertFalse("A pending edge cannot paint the next post",NativeVideoAmbient.fallback(bar,source,liveTicket,blue));
            NativeVideoAmbient.select(bar,next);
            canvas.drawColor(Color.MAGENTA); NativeVideoAmbient.draw(bar,canvas);
            assertEquals("Never carry a previous video's palette to a new cell",Color.MAGENTA,output.getPixel(10,5));
            NativeVideoAmbient.release(bar);
            assertFalse(video.isRecycled());
            video.recycle(); output.recycle();
        }
    }
}
