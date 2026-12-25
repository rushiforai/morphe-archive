package io.github.wunderwungiel.patches.niagara.runtime;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Asks Niagara where the icon of an app is on the home screen.
 *
 * <p>Niagara's {@code CloseAppAnimationView} looks for the icon of a closing app on every layout pass. This uses
 * a separate instance that is never shown. Members are found by type because their names change with every build;
 * the patch checks their shape. Runs on the main thread.
 */
final class IconFinder {
    private static final String VIEW = "bitpit.launcher.ui.CloseAppAnimationView";

    private final Activity home;
    private final Constructor<?> newView;
    private View view;
    private final Object user;
    private final Message reply = new Message();
    private final List<Field> positions = new ArrayList<>();
    private Field activity;
    private Field icon;
    private Field closing;
    private Constructor<?> closingApp;
    private Constructor<?> appKey;
    private boolean scrolled;

    IconFinder(Activity home) throws ReflectiveOperationException {
        this.home = home;
        ClassLoader loader = home.getClass().getClassLoader();
        Class<?> type = Class.forName(VIEW, true, loader);
        newView = type.getConstructor(Context.class);
        // Niagara answers every search. Nobody needs this answer, but it must have somewhere to go.
        reply.replyTo = new Messenger(new Handler(Looper.getMainLooper()));
        user = Class.forName("android.os.Process").getMethod("myUserHandle").invoke(null);
        for (Field field : type.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.getType() == home.getClass()) {
                activity = field;
            } else if (field.getType() == ImageView.class) {
                icon = field;
            } else if (field.getType() == RectF.class) {
                positions.add(field);
            } else {
                findConstructors(field);
            }
        }
        if (activity == null || icon == null || closing == null || positions.isEmpty()) {
            throw new NoSuchFieldException(VIEW);
        }
        createView();
    }

    private void createView() throws ReflectiveOperationException {
        view = (View) newView.newInstance(home);
        activity.set(view, home);
    }

    private void findConstructors(Field field) {
        for (Constructor<?> outer : field.getType().getDeclaredConstructors()) {
            Class<?>[] parameters = outer.getParameterTypes();
            if (parameters.length != 2 || parameters[1] != Message.class) {
                continue;
            }
            for (Constructor<?> inner : parameters[0].getDeclaredConstructors()) {
                Class<?>[] key = inner.getParameterTypes();
                if (key.length == 2 && key[0] == ComponentName.class && key[1].isInstance(user)) {
                    outer.setAccessible(true);
                    inner.setAccessible(true);
                    closing = field;
                    closingApp = outer;
                    appKey = inner;
                }
            }
        }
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
    Rect find(ComponentName app) throws ReflectiveOperationException {
        for (Field field : positions) {
            ((RectF) field.get(view)).setEmpty();
        }
        ImageView found = null;
        closing.set(view, closingApp.newInstance(appKey.newInstance(app, user), reply));
        try {
            ((ViewTreeObserver.OnGlobalLayoutListener) view).onGlobalLayout();
        } finally {
            closing.set(view, null);
            // The search hides the icon it finds, because Niagara normally draws a copy of it.
            found = (ImageView) icon.get(view);
            if (found != null) {
                scrolled |= isScrolled(found);
                found.setVisibility(View.VISIBLE);
                icon.set(view, null);
            }
        }
        Rect position = new Rect();
        ((RectF) positions.get(0).get(view)).round(position);
        if (found != null) {
            // Niagara also draws the icon it found. Without a surface, Android makes the second drawing on the same
            // view wait until 100 ms after the first, on the main thread.
            createView();
        }
        return position.isEmpty() ? null : position;
    }
}
