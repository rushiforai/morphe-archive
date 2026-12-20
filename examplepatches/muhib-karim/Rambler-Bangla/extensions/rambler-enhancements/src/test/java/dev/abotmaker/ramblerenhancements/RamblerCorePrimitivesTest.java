/*
 * Focused tests for Phase 1-2 core primitives: RamblerReflect, RamblerPrefCache,
 * RamblerIo, and GboardRamblerPayloadCodec.ensureNfc.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.os.UserManager;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowUserManager;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerCorePrimitivesTest {
    @Rule public final TemporaryFolder tmp = new TemporaryFolder();
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication(); RamblerReflect.clearCache(); RamblerPrefCache.resetAllForTesting();
        RamblerTestFixtures.clearPrefs(app); Shadows.shadowOf(app.getSystemService(UserManager.class)).setUserUnlocked(true);
    }
    @After public void tearDown() {
        RamblerReflect.clearCache(); RamblerPrefCache.resetAllForTesting();
        RamblerTestFixtures.clearPrefs(app); Shadows.shadowOf(app.getSystemService(UserManager.class)).setUserUnlocked(true);
    }

    @SuppressWarnings("unused") private static class BaseSample {
        private String baseSecret = "base0"; private static int staticTag = 77;
        private String basePing() { return "pong:" + baseSecret; }
    }
    @SuppressWarnings("unused") private static final class ChildSample extends BaseSample {
        private int count = 5;
        private int sum(int a, boolean flag, byte[] bytes) { return count + a + (flag ? 10 : 0) + bytes.length; }
        private String alt(String s) { return "str:" + s; }
        private String alt(String[] arr) { return "arr:" + arr.length; }
        private static String joinStatic(String a, int b) { return a + ":" + b; }
        private void boom() { throw new IllegalStateException("expected boom"); }
    }

    @Test public void ramblerReflectResolvesCachesAndFailsClosed() throws Exception {
        assertSame(ChildSample.class, RamblerReflect.classOrNull(ChildSample.class.getName(), ChildSample.class.getClassLoader()));
        assertSame(String.class, RamblerReflect.classOrNull("java.lang.String", null));
        assertNull(RamblerReflect.classOrNull("", null)); assertNull(RamblerReflect.classOrNull(null, null)); assertNull(RamblerReflect.classOrNull("no.such.MissingClass", null));

        Field baseF = RamblerReflect.findField(ChildSample.class, "baseSecret"); assertNotNull(baseF);
        assertSame(baseF, RamblerReflect.findField(ChildSample.class, "baseSecret"));
        assertNull(RamblerReflect.findField(ChildSample.class, "missingField")); assertNull(RamblerReflect.findField(ChildSample.class, "missingField"));
        assertNull(RamblerReflect.findField(null, "count")); assertNull(RamblerReflect.findField(ChildSample.class, ""));

        ChildSample inst = new ChildSample(); assertEquals("base0", RamblerReflect.getField(inst, "baseSecret"));
        assertEquals(Integer.valueOf(77), RamblerReflect.getStaticField(ChildSample.class, "staticTag"));
        assertTrue(RamblerReflect.setField(inst, "baseSecret", "updated")); assertEquals("updated", RamblerReflect.getField(inst, "baseSecret"));
        assertFalse(RamblerReflect.setField(inst, "count", "wrongType") || RamblerReflect.setField(null, "count", 1) || RamblerReflect.setField(inst, "noSuchField", 1));
        assertNull(RamblerReflect.getField(null, "count")); assertNull(RamblerReflect.getField(inst, "noSuchField"));

        Method mSum = RamblerReflect.findMethod(ChildSample.class, "sum", int.class, boolean.class, byte[].class); assertNotNull(mSum);
        assertSame(mSum, RamblerReflect.findMethod(ChildSample.class, "sum", int.class, boolean.class, byte[].class));
        assertNull(RamblerReflect.findMethod(ChildSample.class, "sum", Integer.class, boolean.class, byte[].class));
        assertNull(RamblerReflect.findMethod(ChildSample.class, "noSuchMethod"));
        Method mStr = RamblerReflect.findMethod(ChildSample.class, "alt", String.class), mArr = RamblerReflect.findMethod(ChildSample.class, "alt", String[].class);
        assertNotNull(mStr); assertNotNull(mArr); assertNotSame(mStr, mArr);
        assertNotNull(RamblerReflect.findZeroArgMethodAny(ChildSample.class, "missing1", "basePing", "missing2"));
        assertNull(RamblerReflect.findZeroArgMethodAny(ChildSample.class, "missing1"));

        assertEquals("pong:updated", RamblerReflect.invoke(inst, "basePing")); assertNull(RamblerReflect.invoke(inst, "boom")); assertNull(RamblerReflect.invoke(null, "basePing"));
        assertEquals(Integer.valueOf(21), RamblerReflect.invokeWith(inst, "sum", new Class<?>[]{int.class, boolean.class, byte[].class}, 3, true, new byte[3]));
        assertEquals("str:hi", RamblerReflect.invokeWith(inst, "alt", new Class<?>[]{String.class}, "hi"));
        assertEquals("arr:2", RamblerReflect.invokeWith(inst, "alt", new Class<?>[]{String[].class}, (Object) new String[]{"x", "y"}));
        assertEquals("k:9", RamblerReflect.invokeStatic(ChildSample.class, "joinStatic", new Class<?>[]{String.class, int.class}, "k", 9));
        assertNull(RamblerReflect.invokeWith(null, "sum", new Class<?>[]{int.class}, 1));
        RamblerReflect.clearCache(); assertNotNull(RamblerReflect.findField(ChildSample.class, "count"));
    }

    @Test public void ramblerPrefCacheCoherenceInvalidationDirectBootAndReset() {
        String fname = "core_prim_pref_test"; RamblerPrefCache.Bucket b1 = RamblerPrefCache.bucket(fname);
        assertSame(b1, RamblerPrefCache.bucket(fname)); assertNotSame(b1, RamblerPrefCache.bucket(fname + "_other"));
        final AtomicInteger prefCalls = new AtomicInteger();
        Context countingCtx = new ContextWrapper(app) {
            private SharedPreferences wrapped;
            @Override public Context getApplicationContext() { return this; }
            @Override public synchronized SharedPreferences getSharedPreferences(String name, int mode) {
                if (wrapped != null && fname.equals(name)) return wrapped;
                final SharedPreferences del = super.getSharedPreferences(name, mode); if (!fname.equals(name)) return del;
                wrapped = (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class}, (p, m, args) -> {
                    String n = m.getName(); if ("getBoolean".equals(n) || "getInt".equals(n) || "getString".equals(n) || "contains".equals(n)) prefCalls.incrementAndGet();
                    return m.invoke(del, args);
                });
                return wrapped;
            }
        };
        SharedPreferences raw = countingCtx.getSharedPreferences(fname, Context.MODE_PRIVATE);
        raw.edit().clear().putBoolean("flag", true).putInt("num", 42).putString("str", "hello").commit();
        assertTrue(b1.getBoolean(countingCtx, "flag", false, false)); assertEquals(42, b1.getInt(countingCtx, "num", 0, false));
        assertEquals("hello", b1.getString(countingCtx, "str", "dflt", false)); assertEquals("dflt", b1.getString(countingCtx, "absent_str", "dflt", false));
        int coldCalls = prefCalls.get(); assertTrue(coldCalls > 0);
        for (int i = 0; i < 10; i++) {
            assertTrue(b1.getBoolean(countingCtx, "flag", false, false)); assertEquals(42, b1.getInt(countingCtx, "num", 0, false));
            assertEquals("hello", b1.getString(countingCtx, "str", "dflt", false)); assertEquals("dflt", b1.getString(countingCtx, "absent_str", "dflt", false));
        }
        assertEquals(coldCalls, prefCalls.get());

        raw.edit().putBoolean("flag", false).putInt("num", 99).putString("absent_str", "now_set").commit();
        assertFalse(b1.getBoolean(countingCtx, "flag", true, false)); assertEquals(99, b1.getInt(countingCtx, "num", 0, false));
        assertEquals("now_set", b1.getString(countingCtx, "absent_str", "dflt", false));

        RamblerTestFixtures.DirectBootCtx dbCtx = new RamblerTestFixtures.DirectBootCtx(app);
        RamblerPrefCache.Bucket dbBucket = RamblerPrefCache.bucket("db_cache_test"); ShadowUserManager sum = Shadows.shadowOf(app.getSystemService(UserManager.class));
        sum.setUserUnlocked(true); assertTrue(RamblerPrefCache.isUserUnlocked(app) && RamblerPrefCache.isUserUnlocked(null));
        SharedPreferences ce = RamblerPrefCache.openPrefs(dbCtx, "db_cache_test", true), de = RamblerPrefCache.openPrefs(dbCtx, "db_cache_test", false);
        assertNotNull(ce); assertNotNull(de); assertNotSame(ce, de);
        assertNull(RamblerPrefCache.openPrefs(null, "x", true)); assertNull(RamblerPrefCache.openPrefs(dbCtx, null, true));
        ce.edit().putString("k", "ce_val").commit(); de.edit().putString("k", "de_val").commit();
        assertEquals("ce_val", dbBucket.getString(dbCtx, "k", "none", false));

        sum.setUserUnlocked(false); assertFalse(RamblerPrefCache.isUserUnlocked(dbCtx)); assertNull(dbBucket.resolve(dbCtx, true));
        assertEquals("fb", dbBucket.getString(dbCtx, "k", "fb", true)); assertEquals("de_val", dbBucket.getString(dbCtx, "k", "none", false));
        sum.setUserUnlocked(true); assertEquals("ce_val", dbBucket.getString(dbCtx, "k", "none", true));
        dbBucket.invalidateKey("k"); dbBucket.invalidateKey(null); RamblerPrefCache.resetAllForTesting();
        assertEquals("ce_val", dbBucket.getString(dbCtx, "k", "none", false));
    }

    @Test public void ramblerIoHexSha256GunzipAtomicUtf8AndCloseQuietly() throws Exception {
        assertEquals("", RamblerIo.toHex(null)); assertEquals("", RamblerIo.toHex(new byte[0]));
        assertEquals("000fff", RamblerIo.toHex(new byte[]{0x00, 0x0f, (byte) 0xff}));
        String emptySha = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", abcSha = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
        assertEquals(emptySha, RamblerIo.sha256Hex((byte[]) null)); assertEquals(emptySha, RamblerIo.sha256Hex(new byte[0]));
        assertEquals(abcSha, RamblerIo.sha256Hex("abc".getBytes(StandardCharsets.UTF_8)));
        assertTrue(RamblerIo.isHexSha256(abcSha) && RamblerIo.isHexSha256("  " + abcSha.toUpperCase(Locale.US) + " "));
        assertFalse(RamblerIo.isHexSha256(null) || RamblerIo.isHexSha256(abcSha.substring(1)) || RamblerIo.isHexSha256(abcSha + "a") || RamblerIo.isHexSha256(abcSha.replace('a', 'g')));

        File dir = tmp.newFolder("io_test"), missing = new File(dir, "missing.txt"), nested = new File(dir, "sub/data.txt");
        assertEquals("", RamblerIo.sha256Hex((File) null)); assertEquals("", RamblerIo.sha256Hex(dir)); assertEquals("", RamblerIo.sha256Hex(missing));
        assertNull(RamblerIo.readUtf8(missing, 1024));
        assertTrue(RamblerIo.writeAtomicUtf8(nested, "abc")); assertEquals("abc", RamblerIo.readUtf8(nested, 1024)); assertEquals(abcSha, RamblerIo.sha256Hex(nested));
        assertFalse(new File(nested.getParentFile(), "data.txt.tmp").exists());
        assertTrue(RamblerIo.writeAtomicUtf8(nested, "বাংলা NFC")); assertEquals("বাংলা NFC", RamblerIo.readUtf8(nested, 1024));
        assertFalse(RamblerIo.writeAtomicUtf8(null, "x"));
        try { RamblerIo.readUtf8(nested, 2); fail("Expected IOException"); } catch (IOException expected) {}

        byte[] rawPayload = "Rambler-Io-Gzip-Payload-বাংলা-12345".getBytes(StandardCharsets.UTF_8), gzBytes = RamblerTestFixtures.gzip(rawPayload);
        File gzOut = new File(dir, "out.bin"); String gotSha = RamblerIo.gunzipToFileWithSha256(new ByteArrayInputStream(gzBytes), gzOut, true);
        assertEquals(RamblerIo.sha256Hex(rawPayload), gotSha); assertEquals(gotSha, RamblerIo.sha256Hex(gzOut)); assertFalse(gzOut.canWrite());
        RamblerIo.deleteQuietly(gzOut); assertFalse(gzOut.exists()); RamblerIo.deleteQuietly(null);
        final boolean[] closed = {false}; RamblerIo.closeQuietly(null); RamblerIo.closeQuietly(() -> { closed[0] = true; throw new IOException("ignored"); }); assertTrue(closed[0]);
    }

    @Test public void ensureNfcFastPathAndBanglaCombiningNormalization() {
        assertNull(GboardRamblerPayloadCodec.ensureNfc(null)); assertEquals("", GboardRamblerPayloadCodec.ensureNfc(""));
        String ascii = new String("hello world 123"), bnNfc = new String("আমি বাংলায় কথা বলি।"), nuktaNfc = new String("বা\u09A1\u09BC\u09BF"), zwjNfc = new String("র\u200D্যা");
        assertSame(ascii, GboardRamblerPayloadCodec.ensureNfc(ascii)); assertSame(bnNfc, GboardRamblerPayloadCodec.ensureNfc(bnNfc));
        assertSame(nuktaNfc, GboardRamblerPayloadCodec.ensureNfc(nuktaNfc)); assertSame(zwjNfc, GboardRamblerPayloadCodec.ensureNfc(zwjNfc));
        for (String[] c : new String[][]{{"\u0995\u09C7\u09BE", "\u0995\u09CB"}, {"\u0995\u09C7\u09D7", "\u0995\u09CC"}, {"\u09DC", "\u09A1\u09BC"},
                {"\u09DD", "\u09A2\u09BC"}, {"\u09DF", "\u09AF\u09BC"}, {"\u0995\u09CD\u09BC", "\u0995\u09BC\u09CD"}, {"cafe\u0301", "caf\u00e9"}}) {
            String out = GboardRamblerPayloadCodec.ensureNfc(c[0]); assertEquals(c[1], out); assertTrue(Normalizer.isNormalized(out, Normalizer.Form.NFC));
        }
        String normOut = GboardRamblerBanglaNormalizer.normalize("বা\u09DC\u09BF ও ভাল\u09C7\u09BE", true);
        assertEquals("বা\u09A1\u09BC\u09BF ও ভাল\u09CB", normOut); assertTrue(Normalizer.isNormalized(normOut, Normalizer.Form.NFC));
    }
}
