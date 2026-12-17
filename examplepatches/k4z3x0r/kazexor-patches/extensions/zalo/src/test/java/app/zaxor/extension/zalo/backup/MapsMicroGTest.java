package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MapsMicroGTest {
    private static byte[] hex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < s.length(); i += 2) {
            out[i / 2] = (byte) Integer.parseInt(s.substring(i, i + 2), 16);
        }
        return out;
    }

    private static byte[] buildSyntheticElf64(long... ptLoadAligns) {
        int phoff = 64;
        int phentsize = 56;
        byte[] buf = new byte[phoff + ptLoadAligns.length * phentsize];
        buf[0] = 0x7F;
        buf[1] = 'E';
        buf[2] = 'L';
        buf[3] = 'F';
        buf[4] = 2; // ELFCLASS64
        buf[5] = 1; // ELFDATA2LSB
        putU64LE(buf, 32, phoff);
        putU16LE(buf, 54, phentsize);
        putU16LE(buf, 56, ptLoadAligns.length);
        for (int i = 0; i < ptLoadAligns.length; i++) {
            int off = phoff + i * phentsize;
            putU32LE(buf, off, 1); // PT_LOAD
            putU64LE(buf, off + 48, ptLoadAligns[i]);
        }
        return buf;
    }

    private static void putU16LE(byte[] b, int off, int v) {
        b[off] = (byte) (v & 0xFF);
        b[off + 1] = (byte) ((v >>> 8) & 0xFF);
    }

    private static void putU32LE(byte[] b, int off, long v) {
        for (int i = 0; i < 4; i++) {
            b[off + i] = (byte) ((v >>> (8 * i)) & 0xFFL);
        }
    }

    private static void putU64LE(byte[] b, int off, long v) {
        for (int i = 0; i < 8; i++) {
            b[off + i] = (byte) ((v >>> (8 * i)) & 0xFFL);
        }
    }

    @Test
    public void pinnedOfficialMicroGCertsPassAndSpoofedFailClosed() {
        // Official ReVanced GmsCore (O=ReVanced)
        assertTrue(MapsMicroG.isTrustedCertDigest(
            hex("d732e4055c97f8d7a43170a6dc737dc71b6f3e0410940e1b3706c6ade1ff3488")));
        // Official MicroG-RE (MorpheApp / WSTxda)
        assertTrue(MapsMicroG.isTrustedCertDigest(
            hex("0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7")));
        // Arbitrary / spoofed / malformed digests must fail closed
        assertFalse(MapsMicroG.isTrustedCertDigest(null));
        assertFalse(MapsMicroG.isTrustedCertDigest(new byte[16]));
        assertFalse(MapsMicroG.isTrustedCertDigest(new byte[32]));
        assertFalse(MapsMicroG.isTrustedCertDigest(
            hex("0000000000000000000000000000000000000000000000000000000000000001")));
    }

    @Test
    public void elf64PageAlignmentPreflightRejects4KbMapboxOn16KbDevices() {
        byte[] elf4k = buildSyntheticElf64(4096L, 4096L, 4096L);
        long min4k = MapsMicroG.parseMinElfLoadAlignment(elf4k);
        assertEquals(4096L, min4k);
        assertTrue(MapsMicroG.isElfAlignmentCompatibleWithPageSize(min4k, 4096L));
        assertFalse(MapsMicroG.isElfAlignmentCompatibleWithPageSize(min4k, 16384L));

        byte[] elf16k = buildSyntheticElf64(16384L, 16384L, 65536L);
        long min16k = MapsMicroG.parseMinElfLoadAlignment(elf16k);
        assertEquals(16384L, min16k);
        assertTrue(MapsMicroG.isElfAlignmentCompatibleWithPageSize(min16k, 4096L));
        assertTrue(MapsMicroG.isElfAlignmentCompatibleWithPageSize(min16k, 16384L));

        // Mixed segments (one 16KB + one 4KB) must report minimum 4096 and fail on 16KB devices.
        byte[] elfMixed = buildSyntheticElf64(16384L, 4096L);
        assertEquals(4096L, MapsMicroG.parseMinElfLoadAlignment(elfMixed));
        assertFalse(MapsMicroG.isElfAlignmentCompatibleWithPageSize(
            MapsMicroG.parseMinElfLoadAlignment(elfMixed), 16384L));

        // Corrupt or non-ELF headers return -1 safely without throwing.
        assertEquals(-1L, MapsMicroG.parseMinElfLoadAlignment(null));
        assertEquals(-1L, MapsMicroG.parseMinElfLoadAlignment(new byte[16]));
        assertEquals(-1L, MapsMicroG.parseMinElfLoadAlignment(new byte[128]));
        assertTrue(MapsMicroG.isElfAlignmentCompatibleWithPageSize(-1L, 16384L));
    }

    @Test
    public void microgVtmTeardownNpeDetectionMatchesOnlyGlThreadBackendMapRace() {
        NullPointerException vtmNpe = new NullPointerException(
            "Attempt to invoke virtual method 'boolean android.os.Handler.post(java.lang.Runnable)' on a null object reference");
        vtmNpe.setStackTrace(new StackTraceElement[] {
            new StackTraceElement("org.microg.gms.maps.vtm.BackendMap$2", "run", "BackendMap.java", 10),
            new StackTraceElement("android.opengl.GLSurfaceView$GLThread", "guardedRun", "GLSurfaceView.java", 1543),
        });
        assertTrue(MapsMicroG.isMicrogVtmTeardownNpe("GLThread 17711", false, vtmNpe));
        assertFalse("Never swallow main-thread crashes",
            MapsMicroG.isMicrogVtmTeardownNpe("main", true, vtmNpe));

        NullPointerException unrelated = new NullPointerException("unrelated null");
        assertFalse(MapsMicroG.isMicrogVtmTeardownNpe("GLThread 17711", false, unrelated));
    }

    @Test
    public void mapboxStyleAssetsPreflightSkipsWhenStylesPresentButAssetOrMapContextMissing() {
        ClassLoader nonMapboxLoader = new ClassLoader(null) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException(name);
            }
        };
        assertTrue(MapsMicroG.verifyMapboxStyleAssetsReady(null, null, nonMapboxLoader, "app.morphe.android.gms"));
        assertFalse(MapsMicroG.hasMapContextAssetsOverride(nonMapboxLoader));

        // When StylesKt is present in the provider classloader, a null/missing AssetManager must fail closed.
        ClassLoader mapboxLoader = new ClassLoader(MapsMicroGTest.class.getClassLoader()) {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("org.microg.gms.maps.mapbox.StylesKt".equals(name)) {
                    return DummyStylesKt.class;
                }
                if ("org.microg.gms.maps.mapbox.MapContext".equals(name)) {
                    return DummyMapContextWithAssets.class;
                }
                return super.loadClass(name);
            }
        };
        assertTrue(MapsMicroG.hasMapContextAssetsOverride(mapboxLoader));
        assertFalse(MapsMicroG.verifyMapboxStyleAssetsReady(null, null, mapboxLoader, "app.revanced.android.gms"));
    }

    private static final class DummyStylesKt { }

    private static final class DummyMapContextWithAssets {
        @SuppressWarnings("unused")
        public Object getAssets() {
            return null;
        }
    }
}
