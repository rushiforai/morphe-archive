/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Ported & fixed for Melo from crimera/piko#2432 by vippium.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.feed.rounded;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Utils;

public final class RoundedViewWatcher {
    public interface Member {
        boolean preDraw(Activity owner, boolean laidOut);

        default boolean active() {
            return true;
        }
    }

    private static final WeakHashMap<Activity, Session> sessions = new WeakHashMap<>();
    private static final ArrayList<Member> members = new ArrayList<>();
    private static volatile boolean registered;

    private RoundedViewWatcher() {
    }

    public static void register(Member member) {
        synchronized (members) {
            if (!members.contains(member)) members.add(member);
        }
    }

    public static void ensureRegistered() {
        if (registered) return;
        Context context = Utils.getContext();
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        if (!(appContext instanceof Application)) return;
        registered = true;
        ((Application) appContext).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                for (Member member : snapshotMembers()) {
                    if (member.active()) {
                        join(activity, member);
                    } else {
                        leave(activity, member);
                    }
                }
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
                for (Member member : snapshotMembers()) {
                    leave(activity, member);
                }
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                Session removed;
                synchronized (sessions) {
                    removed = sessions.remove(activity);
                }
                if (removed != null) removed.clear();
            }

            @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {}
            @Override public void onActivityStarted(@NonNull Activity activity) {}
            @Override public void onActivityStopped(@NonNull Activity activity) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}
        });
    }

    private static ArrayList<Member> snapshotMembers() {
        synchronized (members) {
            return new ArrayList<>(members);
        }
    }

    public static void join(Activity activity, Member member) {
        Session session;
        synchronized (sessions) {
            session = sessions.get(activity);
            if (session == null) {
                session = new Session(activity);
                sessions.put(activity, session);
            }
        }
        session.add(member);
    }

    public static void joinAll(Activity activity) {
        for (Member member : snapshotMembers()) {
            join(activity, member);
        }
    }

    public static Activity ownerOf(View view) {
        Context context = view.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        return context instanceof Activity ? (Activity) context : null;
    }

    public static void leave(Activity activity, Member member) {
        Session session;
        synchronized (sessions) {
            session = sessions.get(activity);
        }
        if (session != null && session.remove(member)) {
            synchronized (sessions) {
                if (sessions.get(activity) == session) sessions.remove(activity);
            }
        }
    }

    public static boolean joined(Activity activity, Member member) {
        synchronized (sessions) {
            Session session = sessions.get(activity);
            return session != null && session.members.containsKey(member);
        }
    }

    private static final class Session implements
            ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        private final WeakReference<Activity> activity;
        private final Map<Member, Boolean> members = new LinkedHashMap<>();
        private Member[] memberSnapshot = new Member[0];
        private ViewTreeObserver observer;
        private boolean waiting;

        Session(Activity activity) {
            this.activity = new WeakReference<>(activity);
        }

        void add(Member member) {
            Activity owner = activity.get();
            if (owner == null || members.containsKey(member)) return;
            members.put(member, Boolean.TRUE);
            memberSnapshot = members.keySet().toArray(new Member[0]);
            View decor = owner.getWindow().getDecorView();
            if (observer != null) {
                decor.invalidate();
            } else if (!waiting) {
                if (decor.isAttachedToWindow()) {
                    listen(decor);
                } else {
                    waiting = true;
                    decor.addOnAttachStateChangeListener(this);
                }
            }
        }

        boolean remove(Member member) {
            if (members.remove(member) == null) return false;
            memberSnapshot = members.keySet().toArray(new Member[0]);
            if (!members.isEmpty()) return false;
            clear();
            return true;
        }

        void clear() {
            members.clear();
            memberSnapshot = new Member[0];
            ViewTreeObserver tree = observer;
            observer = null;
            if (tree != null && tree.isAlive()) {
                tree.removeOnGlobalLayoutListener(this);
                tree.removeOnPreDrawListener(this);
            }
            Activity owner = activity.get();
            if (waiting && owner != null) {
                owner.getWindow().getDecorView().removeOnAttachStateChangeListener(this);
            }
            waiting = false;
        }

        private void listen(View decor) {
            ViewTreeObserver tree = decor.getViewTreeObserver();
            tree.addOnGlobalLayoutListener(this);
            tree.addOnPreDrawListener(this);
            observer = tree;
            decor.invalidate();
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            if (!waiting) return;
            waiting = false;
            view.removeOnAttachStateChangeListener(this);
            if (observer == null && !members.isEmpty()) listen(view);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
        }

        @Override
        public void onGlobalLayout() {
            for (Map.Entry<Member, Boolean> each : members.entrySet()) each.setValue(Boolean.TRUE);
        }

        @Override
        public boolean onPreDraw() {
            Activity owner = activity.get();
            boolean changed = false;
            Member[] snapshot = memberSnapshot;
            for (int i = 0; i < snapshot.length; i++) {
                Member member = snapshot[i];
                Boolean laidOut = members.get(member);
                if (laidOut == null) continue;
                members.put(member, Boolean.FALSE);
                if (owner == null) {
                    remove(member);
                } else {
                    changed |= member.preDraw(owner, laidOut);
                }
            }
            // Outline and scale updates take effect in this draw pass; returning false
            // cancels frames and causes visible jitter during 120fps scrolling.
            return true;
        }
    }
}
