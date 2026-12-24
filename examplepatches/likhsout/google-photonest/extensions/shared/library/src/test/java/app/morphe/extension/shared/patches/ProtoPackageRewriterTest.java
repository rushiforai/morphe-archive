package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class ProtoPackageRewriterTest {
    private static final String STOCK = "com.google.android.apps.photos", MORPHE = "app.morphe.android.apps.photos";
    private static final String[] FROM = {MORPHE, STOCK};

    private static byte[] lenField(int field, byte[] payload) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        o.write((field << 3) | 2);
        int v = payload.length;
        while ((v & ~0x7f) != 0) { o.write((v & 0x7f) | 0x80); v >>>= 7; }
        o.write(v);
        o.write(payload, 0, payload.length);
        return o.toByteArray();
    }

    private static byte[] cat(byte[]... parts) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : parts) o.write(p, 0, p.length);
        return o.toByteArray();
    }

    private static byte[] str(String s) { return s.getBytes(StandardCharsets.ISO_8859_1); }

    /** outer { 1: varint 7, 2: inner { 1: "<pkg>", 3: "/data/user/0/<pkg>/files/<200 x>" , 5: fixed32 }, 4: "tail" } */
    private static byte[] sample(String pkg) {
        StringBuilder longPath = new StringBuilder("/data/user/0/" + pkg + "/files/");
        for (int i = 0; i < 200; i++) longPath.append('x');
        byte[] inner = cat(lenField(1, str(pkg)), lenField(3, str(longPath.toString())), new byte[]{(5 << 3) | 5, 1, 2, 3, 4});
        return cat(new byte[]{(1 << 3), 7}, lenField(2, inner), lenField(4, str("tail")));
    }

    @Test
    public void rewritesNestedNamesAndEveryLengthPrefix() {
        for (String target : new String[]{"app.likhs.android.apps.photos", "a.b", MORPHE + ".clone", "org.example.a.much.longer.package.name.for.photos"}) {
            assertArrayEquals(target, sample(target), ProtoPackageRewriter.rewrite(sample(STOCK), FROM, target));
            assertArrayEquals(target, sample(target), ProtoPackageRewriter.rewrite(sample(MORPHE), FROM, target));
        }
    }

    @Test
    public void rewritingTwiceChangesNothing() {
        for (String target : new String[]{MORPHE + ".clone", STOCK + ".x", "app.likhs.android.apps.photos"}) {
            byte[] once = ProtoPackageRewriter.rewrite(sample(STOCK), FROM, target);
            assertSame(once, ProtoPackageRewriter.rewrite(once, FROM, target));
        }
    }

    @Test
    public void leavesUnrelatedAndMalformedInputAlone() {
        byte[] other = cat(new byte[]{(1 << 3), 7}, lenField(2, str("nothing to see")));
        assertSame(other, ProtoPackageRewriter.rewrite(other, FROM, "a.b"));
        assertNull(ProtoPackageRewriter.rewrite(new byte[]{(1 << 3) | 2, 50, 1, 2}, FROM, "a.b")); // length runs past the end
        assertNull(ProtoPackageRewriter.rewrite(new byte[]{(1 << 3) | 3}, FROM, "a.b"));          // group wire type
        assertNull(ProtoPackageRewriter.rewrite(null, FROM, "a.b"));
    }

    @Test
    public void replacePackagesSkipsNamesAlreadyInsideTheTarget() {
        String target = MORPHE + ".clone";
        assertEquals(target + "|" + target, ProtoPackageRewriter.replacePackages(target + "|" + MORPHE, FROM, target));
        assertEquals("x" + target, ProtoPackageRewriter.replacePackages("x" + STOCK, FROM, target));
    }
}
