package app.southstar21.extension.instagram;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A crash, Java or native, becomes a failure named "Instagram closed" under the patch its stack points at. */
public class CrashesTest {

    // region A protobuf writer, just enough for a tombstone

    private static final class Proto {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();

        Proto varint(int field, long value) {
            key(field, 0);
            raw(value);
            return this;
        }

        Proto string(int field, String value) {
            return bytes(field, value.getBytes(StandardCharsets.UTF_8));
        }

        Proto message(int field, Proto value) {
            return bytes(field, value.out.toByteArray());
        }

        Proto fixed64(int field) {
            key(field, 1);
            for (int i = 0; i < 8; i++) out.write(0);
            return this;
        }

        private Proto bytes(int field, byte[] b) {
            key(field, 2);
            raw(b.length);
            out.write(b, 0, b.length);
            return this;
        }

        private void key(int field, int wire) {
            raw(((long) field << 3) | wire);
        }

        private void raw(long v) {
            while ((v & ~0x7FL) != 0) {
                out.write((int) ((v & 0x7F) | 0x80));
                v >>>= 7;
            }
            out.write((int) v);
        }

        byte[] build() {
            return out.toByteArray();
        }
    }

    private static Proto frame(String function, long offset, String file) {
        Proto f = new Proto().varint(1, 0x2acab4);
        if (function != null) f.string(4, function).varint(5, offset);
        return f.string(6, file);
    }

    private static Proto thread(String name, Proto... frames) {
        Proto t = new Proto().varint(1, 7).string(2, name);
        for (Proto f : frames) t.message(4, f);
        return t;
    }

    private static byte[] tombstone() {
        Proto other = thread("RenderThread", frame("art::Other", 1, "/apex/libart.so"));
        Proto crashed = thread("stagram.android",
                frame("NterpGetMethod", 292, "/apex/com.android.art/lib64/libart.so"),
                frame(null, 0, "/apex/com.android.art/lib64/libart.so"),
                frame("app.southstar21.extension.instagram.profilepicture.ViewProfilePicturePatch.hdProfilePicInfo", 10,
                        "/data/app/base.vdex"),
                frame("android.view.View.performClick", 416, "/boot.oat"));
        return new Proto()
                .string(2, "samsung/m3q")
                .varint(5, 31435)
                // A field the reader doesn't know, of each kind, in between.
                .fixed64(30)
                .message(16, new Proto().varint(1, 99).message(2, other))
                .message(10, new Proto().varint(1, 11).string(2, "SIGSEGV").varint(3, 1).string(4, "SEGV_MAPERR"))
                .varint(6, 31435)
                .string(14, "")
                .message(16, new Proto().varint(1, 31435).message(2, crashed))
                .build();
    }

    // endregion

    @Test
    public void readsTheCrashingThreadOfATombstone() {
        Tombstone t = Tombstone.parse(tombstone());
        assertNotNull(t);
        assertEquals("SIGSEGV", t.signal);
        assertEquals("SEGV_MAPERR", t.code);
        assertEquals("stagram.android", t.thread);
        assertEquals(4, t.frames.size());
        assertEquals("NterpGetMethod+292 (libart.so)", t.frames.get(0).toString());
        assertEquals("libart.so +0x2acab4", t.frames.get(1).toString());
        assertEquals("app.southstar21.extension.instagram.profilepicture.ViewProfilePicturePatch.hdProfilePicInfo+10 "
                + "(base.vdex)", t.frames.get(2).toString());
    }

    @Test
    public void bytesThatArentATombstoneAreNone() {
        assertNull(Tombstone.parse(new byte[]{(byte) 0xFF, (byte) 0xFF, (byte) 0xFF}));
        assertNull(Tombstone.parse(new byte[0]));
        assertNull(Tombstone.read(null));
    }

    @Test
    public void aNativeCrashPointsAtTheFrameOfOurs() {
        Health.Failure f = Crashes.fromTombstone(Tombstone.parse(tombstone()), 386513439L, 1000L);
        assertEquals(Crashes.FEATURE, f.feature);
        assertEquals("View profile picture", f.patch);
        assertEquals("SIGSEGV (SEGV_MAPERR)", f.typeLine());
        assertNull(f.message);
        assertEquals(386513439L, f.build);
        assertTrue(f.lastSession);
        assertTrue(Crashes.isCrash(f));
    }

    @Test
    public void copyDetailsCarriesWhereItCrashed() {
        Health.Failure f = Crashes.fromTombstone(Tombstone.parse(tombstone()), 386513439L, 1000L);
        assertEquals("Instagram closed (View profile picture), last session\n"
                + "SIGSEGV (SEGV_MAPERR)\n"
                + "  at NterpGetMethod+292 (libart.so)\n"
                + "  at libart.so +0x2acab4\n"
                + "  at app.southstar21.extension.instagram.profilepicture.ViewProfilePicturePatch.hdProfilePicInfo+10 "
                + "(base.vdex)\n"
                + "  at android.view.View.performClick+416 (boot.oat)\n"
                + "Instagram build 386513439", app.southstar21.extension.instagram.community.FailureText.details(f));
    }

    @Test
    public void aNativeCrashsLogHasEveryFrameNumbered() {
        String log = Crashes.nativeTrace(Tombstone.parse(tombstone()), null);
        assertEquals("Signal SIGSEGV, SEGV_MAPERR\n"
                + "Backtrace:\n"
                + "  #00 NterpGetMethod+292 (libart.so)\n"
                + "  #01 libart.so +0x2acab4\n"
                + "  #02 app.southstar21.extension.instagram.profilepicture.ViewProfilePicturePatch.hdProfilePicInfo+10 "
                + "(base.vdex)\n"
                + "  #03 android.view.View.performClick+416 (boot.oat)", log);
        assertTrue(Crashes.nativeTrace(null, "crash").contains("Android's record: crash"));
    }

    @Test
    public void aJavaCrashsLogIsTheWholeStack() {
        Exception e = new IllegalStateException("outer", new NullPointerException("inner"));
        String log = Crashes.javaTrace(e);
        assertTrue(log.startsWith("java.lang.IllegalStateException: outer"));
        assertTrue(log.contains("Caused by: java.lang.NullPointerException: inner"));
    }

    @Test
    public void aNativeCrashWithoutItsTombstoneStillCounts() {
        Health.Failure f = Crashes.fromTombstone(null, 1L, 2L);
        assertEquals("Native crash", f.type);
        assertEquals(Crashes.UNKNOWN_PATCH_TITLE, f.patch);
        assertTrue(f.frames.isEmpty());
    }

    @Test
    public void aJavaCrashKeepsWhereItHappenedAndOurFrames() {
        Exception cause = new IllegalStateException("bad state\nsecond line");
        cause.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("X.04sh", "A0N", "SourceFile", 1),
                new StackTraceElement("X.0LRj", "A01", "SourceFile", 2),
                new StackTraceElement("app.southstar21.extension.instagram.look.PostGlow", "feedImage", "PostGlow.java", 236),
                new StackTraceElement("android.view.View", "draw", "View.java", 3),
                new StackTraceElement("android.view.View", "draw", "View.java", 4),
                new StackTraceElement("android.view.View", "draw", "View.java", 5),
                new StackTraceElement("app.southstar21.extension.instagram.liquidglass.ReelsBlur", "onPreDraw",
                        "ReelsBlur.java", 311),
        });
        RuntimeException outer = new RuntimeException(cause);
        Health.Failure f = Crashes.fromThrowable(outer, 5L, 6L);
        assertEquals("RuntimeException caused by IllegalStateException", f.typeLine());
        assertEquals("bad state", f.message);
        assertEquals("Look", f.patch);
        assertEquals(Arrays.asList(
                "X.04sh.A0N(SourceFile:1)",
                "X.0LRj.A01(SourceFile:2)",
                "app.southstar21.extension.instagram.look.PostGlow.feedImage(PostGlow.java:236)",
                "android.view.View.draw(View.java:3)",
                "...",
                "app.southstar21.extension.instagram.liquidglass.ReelsBlur.onPreDraw(ReelsBlur.java:311)"), f.frames);
    }

    @Test
    public void keepsAtMostTheLimit() {
        List<String> frames = new ArrayList<>();
        for (int i = 0; i < 40; i++) frames.add("app.southstar21.extension.instagram.look.A.m" + i);
        assertEquals(Crashes.MAX_FRAMES, Crashes.keep(frames).size());
    }

    @Test
    public void theGlassIsTheBarOrTheEffectsByItsClass() {
        assertEquals("Liquid Glass", Crashes.patchOf(Arrays.asList(
                "app.southstar21.extension.instagram.liquidglass.ReelsBlur.liftHint(ReelsBlur.java:1)")));
        assertEquals("Navigation bar", Crashes.patchOf(Arrays.asList(
                "app.southstar21.extension.instagram.liquidglass.LiquidGlassLens.onDraw(LiquidGlassLens.java:1)")));
        assertEquals("Settings menu", Crashes.patchOf(Arrays.asList(
                "app.southstar21.extension.instagram.menu.SettingsMenu.open(SettingsMenu.java:1)")));
        assertEquals(Crashes.UNKNOWN_PATCH_TITLE, Crashes.patchOf(Arrays.asList("X.04sh.A0N(SourceFile:1)")));
    }
}
