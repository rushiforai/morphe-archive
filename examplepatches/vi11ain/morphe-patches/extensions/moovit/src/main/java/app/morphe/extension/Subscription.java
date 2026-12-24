package app.morphe.extension;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class Subscription {
    private static final Set<String> LOCAL_PRODUCTS = Collections.singleton("0");

    private Subscription() {}

    public static boolean isInactive(Collection<?> plans) {
        return plans.isEmpty() && LOCAL_PRODUCTS.isEmpty();
    }

    // Kotlin may supply an immutable empty or singleton set. Keep real product IDs intact.
    public static Set<String> withAdFree(Set<String> products) {
        if (products.containsAll(LOCAL_PRODUCTS)) return products;
        Set<String> local = new LinkedHashSet<>(products);
        local.addAll(LOCAL_PRODUCTS);
        return local;
    }
}
