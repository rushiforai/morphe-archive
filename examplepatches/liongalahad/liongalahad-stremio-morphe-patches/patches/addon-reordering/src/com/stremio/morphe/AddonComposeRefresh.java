package com.stremio.morphe;

import android.util.Log;
import java.lang.reflect.Method;

/** Runs the same addon collection pull as the 1.13.1 Addons view model at startup. */
final class AddonComposeRefresh {
    private AddonComposeRefresh() {}

    static void refresh(Object viewModel) {
        if (viewModel == null || !"r9".equals(viewModel.getClass().getName())) {
            Log.w("MorpheAddons", "Addon list will refresh when reopened");
            return;
        }
        try {
            ClassLoader loader = viewModel.getClass().getClassLoader();
            Object scope = loader.loadClass("qz7").getMethod("a", loader.loadClass("nz7"))
                    .invoke(null, viewModel);
            // Coroutine variant 0 sends PullAddonsFromApi in the view model's scope.
            Object pull = loader.loadClass("q9")
                    .getConstructor(Object.class, loader.loadClass("y11"), int.class)
                    .newInstance(viewModel, null, 0);
            Method launch = loader.loadClass("cy8").getMethod("C", loader.loadClass("x31"),
                    loader.loadClass("o31"), loader.loadClass("a41"), loader.loadClass("bo2"),
                    int.class);
            launch.invoke(null, scope, null, null, pull, 3);
        } catch (ReflectiveOperationException | RuntimeException e) {
            // A completed server save remains valid if the screen has gone away.
            Log.w("MorpheAddons", "Addon list will refresh when reopened");
        }
    }
}
