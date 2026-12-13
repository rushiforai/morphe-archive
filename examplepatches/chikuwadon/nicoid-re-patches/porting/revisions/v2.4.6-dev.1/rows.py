"""Reduce per-bind work in VideoRows191 and VideoCounts without shared state."""
from hashlib import sha256
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory

FORMAT = """.method public static format(J)Ljava/lang/String;
    .registers 6
    invoke-static {p0, p1}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/String;->length()I
    move-result v1
    add-int/lit8 v1, v1, -0x3
    const-wide/16 v2, 0x0
    cmp-long v2, p0, v2
    ushr-int/lit8 v2, v2, 0x1f
    if-le v1, v2, :done

    new-instance v3, Ljava/lang/StringBuilder;
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
    const/16 v0, 0x2c
    :group
    invoke-virtual {v3, v1, v0}, Ljava/lang/StringBuilder;->insert(IC)Ljava/lang/StringBuilder;
    add-int/lit8 v1, v1, -0x3
    if-gt v1, v2, :group
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    :done
    return-object v0
.end method
"""


def apply(root):
    path = root / "helpers.mpe.src/e/e/a/VideoCountRules.smali"
    raw = path.read_text()
    start = raw.index(".method public static format(J)Ljava/lang/String;")
    end = raw.index(".end method\n", start) + len(".end method\n")
    if sha256(raw[start:end].encode()).hexdigest() != "97233af5d326d2fad52633dd9e889c1587a9fda195703f8927fba88dd8eefa65":
        raise ValueError("Unexpected VideoCountRules.format implementation")
    path.write_text(raw[:start] + FORMAT + raw[end:])


# Host-side model, not an Android frame benchmark. Include the sign in the
# stopping boundary without taking abs(Long.MIN_VALUE).
MODEL = """
import java.util.*;
class CountCheck {
    static String format(long x) {
        String s = Long.toString(x);
        int i = s.length() - 3, sign = Long.compare(x, 0) >>> 31;
        if (i <= sign) return s;
        StringBuilder b = new StringBuilder(s);
        do { b.insert(i, ','); i -= 3; } while (i > sign);
        return b.toString();
    }
    static void check(long x) {
        if (!format(x).equals(String.format(Locale.US, "%,d", x)))
            throw new AssertionError(x);
    }
    static volatile int sink;
    static long time(boolean original) {
        int n = 0;
        long t = System.nanoTime();
        for (long x = 0; x < 100000; x++) {
            long value = x * (x % 4 == 0 ? 1001 : 1);
            n += (original ? String.format(Locale.US, "%,d", value) : format(value)).length();
        }
        sink = n;
        return System.nanoTime() - t;
    }
    public static void main(String[] args) {
        check(Long.MAX_VALUE); check(Long.MIN_VALUE);
        for (long x = -10001; x <= 10001; x++) check(x);
        for (long x = 1000; x <= 1000000000000000000L; x *= 1000) {
            for (long y=x-1; y<=x+1; y++) { check(y); check(-y); }
            if (x == 1000000000000000000L) break;
        }
        Random r = new Random(246);
        for (int i=0; i<20000; i++) check(r.nextLong());
        long[] before = new long[5], after = new long[5];
        time(true); time(false);
        for (int i=0; i<5; i++) { before[i]=time(true); after[i]=time(false); }
        Arrays.sort(before); Arrays.sort(after);
        System.out.printf("40041 cases OK. Median host ns/100000: %d -> %d%n", before[2], after[2]);
    }
}
"""

if __name__ == "__main__":
    with TemporaryDirectory() as tmp:
        path = Path(tmp) / "CountCheck.java"
        path.write_text(MODEL)
        run(["java", "-Xmx128m", str(path)], check=True)
