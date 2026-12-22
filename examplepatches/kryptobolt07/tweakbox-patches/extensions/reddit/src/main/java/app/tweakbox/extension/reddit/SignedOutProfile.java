package app.tweakbox.extension.reddit;

import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Keeps public authorization with the actual profile screen across Back, never with an account-wide name. */
public final class SignedOutProfile {
    private static final WeakHashMap<Object, ProfileRoute> screens = new WeakHashMap<>();
    private static WeakReference<Object> owner = new WeakReference<>(null);
    private static WeakReference<View> root = new WeakReference<>(null);
    private static long generation, deadline;
    private static volatile ProfileRoute current;

    private SignedOutProfile() {}

    public static synchronized void created(Object screen, Bundle arguments) {
        try {
            if (arguments == null || !SignedOutSession.isEnabled()) return;
            String name = arguments.getString("args_username");
            if (name == null || !name.matches("[a-zA-Z0-9_-]{2,30}") || SignedOutEntry.isOwnUsername(name)) return;
            select(screen, name, null, null);
        } catch (RuntimeException | LinkageError failure) {
            Log.w("TweakboxSignedOut", "Profile scope unavailable");
        }
    }

    private static void select(Object screen, String name, String id, View view) {
        if (current != null) current.forget();
        ProfileRoute scope = new ProfileRoute(name, ++generation);
        scope.publicId = id;
        screens.put(screen, scope);
        owner = new WeakReference<>(screen);
        root = new WeakReference<>(view);
        deadline = view == null ? SystemClock.elapsedRealtime() + 10_000L : Long.MAX_VALUE;
        current = scope;
    }

    static synchronized void attach(Object screen, View view) {
        ProfileRoute scope = screens.get(screen);
        if (scope == null || !SignedOutSession.isEnabled()) return;
        if (owner.get() != screen) select(screen, scope.name, scope.publicId, view);
        root = new WeakReference<>(view);
        deadline = Long.MAX_VALUE;
        if (current.publicId != null) badge(current);
    }

    static synchronized void detach(Object screen) {
        if (owner.get() != screen) return;
        if (current != null) current.forget();
        owner.clear();
        root.clear();
        current = null;
    }

    static synchronized void clear() {
        screens.clear();
        detach(owner.get());
    }

    static String route(Object operation) {
        ProfileRoute scope = current;
        return scope != null && operation != null && lookup(scope.generation) != null
                ? scope.classify(operation.toString()) : null;
    }

    static synchronized ProfileRoute lookup(String generation) {
        return current != null && current.generation.equals(generation) && owner.get() != null
                && SystemClock.elapsedRealtime() <= deadline && SignedOutSession.isEnabled() ? current : null;
    }

    static synchronized boolean update(ProfileRoute scope, String id) {
        return update(scope, id, null, null);
    }

    static synchronized boolean update(ProfileRoute scope, String id, byte[] key, String json) {
        if (lookup(scope.generation) != scope) return false;
        scope.remember(key, json, SystemClock.elapsedRealtime());
        if (!java.util.Objects.equals(scope.publicId, id)) {
            scope.publicId = id;
            badge(scope);
        }
        return true;
    }

    private static void badge(ProfileRoute scope) {
        View view = root.get();
        if (view == null) return;
        view.post(() -> {
            try {
                if (current != scope || root.get() != view || !view.isAttachedToWindow()) return;
                if (scope.publicId == null) SignedOutEntry.hideBadge();
                else SignedOutEntry.attachBadge(view);
            } catch (RuntimeException | LinkageError failure) {
                Log.w("TweakboxSignedOut", "Profile badge unavailable");
            }
        });
    }
}
