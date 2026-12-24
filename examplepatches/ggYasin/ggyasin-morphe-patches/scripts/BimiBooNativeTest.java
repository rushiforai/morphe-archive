import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;

/** Exercises the compiled production validator on the actual original ELF. */
public class BimiBooNativeTest {
    static Method patch;
    static final int OFFSET = 0x2001a48;
    static final int PACK_OFFSET = 0x200161c;
    static final byte[] NOP = {(byte)0x1f, 0x20, 0x03, (byte)0xd5};
    static int checks;
    static byte[] apply(byte[] data) throws Exception {
        return (byte[]) patch.invoke(null, (Object)data);
    }
    static void pass(boolean condition, String text) {
        if (!condition) throw new AssertionError(text);
        System.out.println("PASS " + text); checks++;
    }
    static void rejects(byte[] data, String reason) throws Exception {
        byte[] before = data.clone();
        try { apply(data); throw new AssertionError("Accepted " + reason); }
        catch (InvocationTargetException e) {
            if (!(e.getCause() instanceof app.morphe.patcher.patch.PatchException)) throw e;
            pass(Arrays.equals(data, before), "Reject " + reason + " before any mutation");
        }
    }
    public static void main(String[] args) throws Exception {
        Class<?> c = Class.forName("app.template.patches.bimiboo.AllCharactersPatchKt");
        patch = c.getDeclaredMethod("patchLibrary", byte[].class); patch.setAccessible(true);
        byte[] stock = Files.readAllBytes(Path.of(args[0]));
        byte[] expected = stock.clone(); System.arraycopy(NOP, 0, expected, OFFSET, NOP.length);
        System.arraycopy(NOP, 0, expected, PACK_OFFSET, NOP.length);
        byte[] result = apply(stock.clone());
        pass(Arrays.equals(expected, result), "Original ELF becomes exactly the two-rule patch (menu and character)");
        pass(Arrays.equals(apply(result.clone()), result), "Repatching is idempotent");
        byte[] changed = stock.clone(); changed[OFFSET] ^= 1; rejects(changed, "unknown site instruction");
        changed = stock.clone(); changed[PACK_OFFSET] ^= 1; rejects(changed, "unknown menu-rule instruction");
        changed = stock.clone(); System.arraycopy(NOP, 0, changed, OFFSET, NOP.length);
        pass(Arrays.equals(expected, apply(changed)), "Upgrade earlier character-only candidate to both rules");
        changed = stock.clone(); System.arraycopy(NOP, 0, changed, PACK_OFFSET, NOP.length);
        pass(Arrays.equals(expected, apply(changed)), "Complete menu-only candidate without reverting edits");
        changed = stock.clone(); changed[0x1000] ^= 1; rejects(changed, "unrelated native mutation");
        changed = result.clone(); changed[0x1000] ^= 1; rejects(changed, "mutated previously patched library");
        rejects(Arrays.copyOf(stock, stock.length-1), "truncated image");
        rejects(new byte[0], "missing native payload");
        System.out.println("RESULT PASS " + checks + " production native checks");
    }
}
