package dev.coloros17.gboard.extension.runtime;

public final class ClipboardPolicyTest {
    public static void main(String[] args) {
        long now = 1800000000000L;
        int checks = 0;
        for (int sign : new int[]{-1,1}) {
            long original = sign * 3600000L;
            for (int hours : new int[]{0,24,168,720,2160,8760,-1,8761}) {
                for (boolean enabled : new boolean[]{false,true}) {
                    long actual = AquaClipboardRuntime.adjust(original,enabled,hours,now);
                    long cutoff = now - sign * actual;
                    long expected = !enabled || hours < 0 || hours > 8760 ? now-3600000L
                            : hours == 0 ? 0 : now-java.util.concurrent.TimeUnit.HOURS.toMillis(hours);
                    if (cutoff != expected) throw new AssertionError("hours="+hours);
                    checks++;
                }
            }
        }
        if (AquaClipboardRuntime.adjust(5000,true,0,now)!=5000) throw new AssertionError();
        if (AquaClipboardRuntime.expiry(null)!=0) throw new AssertionError();
        System.out.println((checks+2)+" policy checks passed");
    }
}
