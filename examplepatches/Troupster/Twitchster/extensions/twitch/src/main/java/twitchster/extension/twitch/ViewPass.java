package twitchster.extension.twitch;

import android.app.Activity;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Hides Twitch views by resource name and answers the mature content warning. The view names
 * are the ones ReTwitch found (GPLv3, see NOTICE):
 *
 * chat_mode_snackbar: container of the chat mode popup ("Changed to Column Chat" / "Next Mode").
 * mature_disclosure: the "intended for certain audiences" label over the player.
 * stop_sign_button_affirmative(_horizontal): "Start watching" on the warning shown before a
 * stream; pressed once as a tap would, and left alone while Twitch asks to verify age instead.
 *
 * Known views are checked on every layout pass, which costs nothing; the view tree is searched
 * for new ones (a theatre is laid out again on rotation) at most a few times a second.
 */
final class ViewPass {
    private static final long SEARCH_INTERVAL_MS = 300;

    private final Activity activity;
    private final View decor;
    private final List<WeakReference<View>> hidden = new ArrayList<>();
    private final Set<View> pressed = Collections.newSetFromMap(new WeakHashMap<>());
    private final ArrayDeque<View> stack = new ArrayDeque<>();
    private long searchedAt;
    private boolean searchPending;

    ViewPass(Activity activity, View decor) {
        this.activity = activity;
        this.decor = decor;
    }

    void pass() {
        for (int i = hidden.size() - 1; i >= 0; i--) {
            View view = hidden.get(i).get();
            if (view == null || !view.isAttachedToWindow()) {
                hidden.remove(i);
            } else if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
            }
        }
        long now = SystemClock.uptimeMillis();
        if (now - searchedAt >= SEARCH_INTERVAL_MS) {
            search(now);
        } else if (!searchPending) {
            searchPending = true;
            decor.postDelayed(() -> {
                searchPending = false;
                try {
                    search(SystemClock.uptimeMillis());
                } catch (Throwable ignored) {
                }
            }, SEARCH_INTERVAL_MS);
        }
    }

    private void search(long now) {
        searchedAt = now;
        int popup = Tweaks.hideChatModePopup && Settings.on(Settings.CHAT_POPUP) ? Tweaks.id(activity, "chat_mode_snackbar") : 0;
        boolean warnings = Tweaks.hideContentWarnings && Settings.on(Settings.WARNINGS);
        int label = warnings ? Tweaks.id(activity, "mature_disclosure") : 0;
        int start = warnings ? Tweaks.id(activity, "stop_sign_button_affirmative") : 0;
        int startWide = warnings ? Tweaks.id(activity, "stop_sign_button_affirmative_horizontal") : 0;
        if (popup == 0 && label == 0 && start == 0 && startWide == 0) return;
        stack.clear();
        stack.push(decor);
        while (!stack.isEmpty()) {
            View view = stack.pop();
            int id = view.getId();
            if (id != View.NO_ID && id != 0) {
                if (id == popup || id == label) {
                    if (view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
                    if (!isHidden(view)) hidden.add(new WeakReference<>(view));
                    continue;
                }
                if (id == start || id == startWide) {
                    answer(view, id == startWide ? "stop_sign_button_age_verify_horizontal" : "stop_sign_button_age_verify");
                    continue;
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) stack.push(group.getChildAt(i));
            }
        }
    }

    private void answer(View button, String ageVerifyName) {
        if (!button.isShown()) {
            pressed.remove(button);
            return;
        }
        if (pressed.contains(button)) return;
        int ageId = Tweaks.id(activity, ageVerifyName);
        View age = ageId != 0 && button.getParent() instanceof View ? ((View) button.getParent()).findViewById(ageId) : null;
        if (age != null && age.isShown()) return;
        View target = clickTarget(button);
        if (target == null) return;
        pressed.add(button);
        target.post(target::performClick);
    }

    /** Twitch's button hands its listener to an inner button; the view that has it. */
    private static View clickTarget(View view) {
        if (view.hasOnClickListeners()) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View target = clickTarget(group.getChildAt(i));
                if (target != null) return target;
            }
        }
        return null;
    }

    private boolean isHidden(View view) {
        for (WeakReference<View> reference : hidden) {
            if (reference.get() == view) return true;
        }
        return false;
    }
}
