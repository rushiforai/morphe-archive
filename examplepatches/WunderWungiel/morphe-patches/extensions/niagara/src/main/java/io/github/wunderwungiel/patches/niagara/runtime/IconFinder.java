package io.github.wunderwungiel.patches.niagara.runtime;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.Process;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.reflect.Constructor;

/**
 * Asks Niagara where the icon of an app is on the home screen.
 *
 * <p>Niagara's {@code CloseAppAnimationView} looks for the icon of a closing app on every layout pass. This uses
 * a separate instance that is never shown, through {@link IconSearch}. Runs on the main thread.
 */
final class IconFinder {
    private static final String VIEW = "bitpit.launcher.ui.CloseAppAnimationView";

    private final Activity home;
    private final Constructor<?> newView;
    private final Message reply = new Message();
    private IconSearch search;
    private boolean scrolled;

    IconFinder(Activity home) throws ReflectiveOperationException {
        this.home = home;
        newView = Class.forName(VIEW, true, home.getClass().getClassLoader()).getConstructor(Context.class);
        // Niagara answers every search. Nobody needs this answer, but it must have somewhere to go.
        reply.replyTo = new Messenger(new Handler(Looper.getMainLooper()));
        createView();
    }

    private void createView() throws ReflectiveOperationException {
        search = (IconSearch) newView.newInstance(home);
        search.patch_setHome(home);
    }

    /**
     * True if an icon found so far is in a list that is not at its top, such as when the user opened the
     * alphabet. Niagara goes back to the top on the way home, so those positions are not where apps close.
     */
    boolean isScrolled() {
        return scrolled;
    }

    private static boolean isScrolled(View icon) {
        for (ViewParent parent = icon.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (((View) parent).canScrollVertically(-1)) {
                return true;
            }
        }
        return false;
    }

    /** Returns the position on the screen, or null if the icon is not visible. */
    @Nullable
    Rect find(ComponentName app) throws ReflectiveOperationException {
        ImageView found = null;
        search.patch_setClosingApp(app, Process.myUserHandle(), reply);
        try {
            ((ViewTreeObserver.OnGlobalLayoutListener) search).onGlobalLayout();
        } finally {
            search.patch_clearClosingApp();
            // The search hides the icon it finds, because Niagara normally draws a copy of it.
            found = search.patch_getIcon();
            if (found != null) {
                scrolled |= isScrolled(found);
                found.setVisibility(View.VISIBLE);
                search.patch_setIcon(null);
            }
        }
        Rect position = new Rect();
        search.patch_getPosition().round(position);
        if (found != null) {
            // Niagara also draws the icon it found. Without a surface, Android makes the second drawing on the same
            // view wait until 100 ms after the first, on the main thread.
            createView();
        }
        return position.isEmpty() ? null : position;
    }
}
