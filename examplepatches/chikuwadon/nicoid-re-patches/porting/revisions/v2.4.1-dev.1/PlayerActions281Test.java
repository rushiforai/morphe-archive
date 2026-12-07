package e.e.a;

import android.content.SharedPreferences;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;

public final class PlayerActions281Test {
    private static SharedPreferences prefs(String saved) {
        return (SharedPreferences) Proxy.newProxyInstance(
                PlayerActions281Test.class.getClassLoader(), new Class<?>[] {SharedPreferences.class},
                (proxy, method, args) -> {
                    if (!"getString".equals(method.getName())) throw new AssertionError(method);
                    return saved == null ? args[1] : saved;
                });
    }

    private static void check(String order, boolean alreadyHidden, boolean expected) {
        Set<String> hidden = new HashSet<>();
        hidden.add("mute");
        if (alreadyHidden) hidden.add("cast");
        PlayerActions281.defaultHidden(prefs(order), hidden, "test_order");
        if (!hidden.contains("mute") || hidden.contains("cast") != expected) {
            throw new AssertionError("Unexpected Cast visibility for saved order " + order);
        }
    }

    public static void main(String[] args) {
        check(null, false, true);
        check("[\"speed\",\"quality\"]", false, true);
        check("[\"speed\",\"cast\"]", false, false);
        check("[\"speed\",\"cast\"]", true, true);
        check("invalid", false, true);
        System.out.println("PASS Cast visibility for fresh, migrated, enabled, disabled and invalid preferences");
    }
}
