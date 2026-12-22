package app.polishapps.extension.biedronka;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Makes sure the Shakeomat is played once per view model, even if its screen effect restarts. */
@SuppressWarnings("unused")
public final class AutoShakeomat {

    private static final Set<Object> STARTED = Collections.newSetFromMap(new WeakHashMap<>());

    private AutoShakeomat() {
    }

    /** Returns true the first time it is called for [viewModel]. */
    public static synchronized boolean claim(Object viewModel) {
        return STARTED.add(viewModel);
    }
}
