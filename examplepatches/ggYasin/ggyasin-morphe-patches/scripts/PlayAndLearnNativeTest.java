import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Execute the real compiled native validator on the exact publisher library. */
public class PlayAndLearnNativeTest {
    private static Method method;
    private static int checks;
    private static final int[] OFFSETS = {0x28e7dbc, 0x28d7c40, 0x28a423c, 0x28e631c,
                                         0x2887394, 0x2951a94};
    private static final byte[][] STOCK = {hex("400b0036"), hex("20050036"), hex("f303012a"),
                                          hex("a0040036"), hex("a0040036"), hex("a0000036")};
    private static final byte[][] OPEN = {hex("1f2003d5"), hex("29000014"), hex("33008052"),
                                         hex("1f2003d5"), hex("1f2003d5"), hex("1f2003d5")};
    private static byte[] hex(String s) { return java.util.HexFormat.of().parseHex(s); }
    private static void check(boolean yes, String message) {
        if (!yes) throw new AssertionError(message);
        System.out.println("PASS " + message); checks++;
    }
    private static byte[] apply(byte[] data) throws Exception { return (byte[]) method.invoke(null, (Object)data); }
    private static void reject(byte[] data, String reason) throws Exception {
        byte[] before = data.clone();
        try { apply(data); throw new AssertionError("Accepted " + reason); }
        catch (InvocationTargetException e) {
            if (!(e.getCause() instanceof app.morphe.patcher.patch.PatchException)) throw e;
            check(Arrays.equals(data, before), "Rejected " + reason + " before mutation");
        }
    }
    public static void main(String[] args) throws Exception {
        Class<?> cls = Class.forName("app.template.patches.playandlearn.PlayAndLearnPatchKt");
        method = cls.getDeclaredMethod("patchPlayAndLearnLibrary", byte[].class);
        method.setAccessible(true);
        byte[] stock = Files.readAllBytes(Path.of(args[0]));
        byte[] expected = stock.clone();
        for (int i=0;i<OFFSETS.length;i++) {
            check(Arrays.equals(Arrays.copyOfRange(stock, OFFSETS[i], OFFSETS[i]+4), STOCK[i]), "Stock site " + i);
            System.arraycopy(OPEN[i], 0, expected, OFFSETS[i], 4);
        }
        byte[] actual = apply(stock.clone());
        check(Arrays.equals(actual, expected), "Exactly six local consumer edits and no other bytes");
        check(Arrays.equals(apply(actual.clone()), expected), "Idempotent second application");
        byte[] v114 = stock.clone();
        for (int i=0;i<4;i++) System.arraycopy(OPEN[i], 0, v114, OFFSETS[i], 4);
        check(Arrays.equals(apply(v114), expected), "Upgrade existing v1.14 four-site image");
        for (int i=0;i<OFFSETS.length;i++) {
            byte[] partial = stock.clone();
            System.arraycopy(OPEN[i], 0, partial, OFFSETS[i], 4);
            check(Arrays.equals(apply(partial), expected), "Incremental completion from site " + i);
            byte[] bad = stock.clone(); bad[OFFSETS[i]] ^= 1;
            reject(bad, "unknown site " + i);
        }
        byte[] bad = stock.clone(); bad[0x1000] ^= 1; reject(bad, "unrelated mutation");
        bad = expected.clone(); bad[0x1000] ^= 1; reject(bad, "corrupted prior output");
        reject(Arrays.copyOf(stock, stock.length-1), "truncated image");
        reject(new byte[0], "missing native payload");
        if (args.length>1) reject(Files.readAllBytes(Path.of(args[1])), "different app image");
        System.out.println("RESULT PASS " + checks + " production checks");
    }
}
