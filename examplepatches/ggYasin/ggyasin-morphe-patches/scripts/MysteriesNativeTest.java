import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** Contract checks on the real compiled Mysteries native validator. */
public class MysteriesNativeTest {
    private static Method method;
    private static int checks;
    private static final int OFFSET = 0x1393278;
    private static final byte[] NOP = {(byte)0x1f, 0x20, 0x03, (byte)0xd5};
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        System.out.println("PASS " + message); checks++;
    }
    private static byte[] apply(byte[] data) throws Exception {
        return (byte[])method.invoke(null, (Object)data);
    }
    private static void reject(byte[] data, String reason) throws Exception {
        byte[] before = data.clone();
        try { apply(data); throw new AssertionError("Accepted " + reason); }
        catch (InvocationTargetException e) {
            if (!(e.getCause() instanceof app.morphe.patcher.patch.PatchException)) throw e;
            check(Arrays.equals(data, before), "Reject " + reason + " before mutation");
        }
    }
    public static void main(String[] args) throws Exception {
        Class<?> cls;
        try { cls = Class.forName("app.template.patches.mysteries.AllWorldsPatchKt"); }
        catch (ClassNotFoundException e) { throw new AssertionError("Mysteries world patch is absent from bundle", e); }
        method = cls.getDeclaredMethod("patchMysteriesLibrary", byte[].class); method.setAccessible(true);
        byte[] stock = Files.readAllBytes(Path.of(args[0]));
        byte[] expected = stock.clone(); System.arraycopy(NOP, 0, expected, OFFSET, 4);
        byte[] patched = apply(stock.clone());
        check(Arrays.equals(expected, patched), "Exactly one world-state instruction changes");
        check(Arrays.equals(apply(patched.clone()), patched), "Repatching is idempotent");
        byte[] bad = stock.clone(); bad[OFFSET] ^= 1; reject(bad, "unknown gate instruction");
        bad = stock.clone(); bad[0x1000] ^= 1; reject(bad, "unrelated native mutation");
        bad = patched.clone(); bad[0x1000] ^= 1; reject(bad, "corrupted prior output");
        reject(Arrays.copyOf(stock, stock.length-1), "truncated image");
        reject(new byte[0], "missing native payload");
        if (args.length > 1) reject(Files.readAllBytes(Path.of(args[1])), "Puzzles image at different ABI/build offsets");
        System.out.println("RESULT PASS " + checks + " production checks");
    }
}
