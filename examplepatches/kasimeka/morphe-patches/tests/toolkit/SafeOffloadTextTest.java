import app.morphe.extension.shared.patches.toolkit.SafeOffloadText;

public final class SafeOffloadTextTest {
    public static void main(String[] args) {
        String plain = SafeOffloadText.confirmation(3, "1.0 MB", 0);
        String quota = SafeOffloadText.confirmation(3, "1.0 MB", 2);
        if (!plain.contains("Items: 3 (1.0 MB)\n\nWould you like to start Safe Offload?")) throw new AssertionError(plain);
        if (plain.contains("Quota-consuming")) throw new AssertionError("no quota line without quota items");
        if (!quota.contains("Quota-consuming items: 2\n\nWould you like")) throw new AssertionError(quota);
        if (!quota.startsWith("Safe Offload guarantees zero data loss:")) throw new AssertionError("heading");
        System.out.println("Passed 4 safe offload text checks.");
    }
}
