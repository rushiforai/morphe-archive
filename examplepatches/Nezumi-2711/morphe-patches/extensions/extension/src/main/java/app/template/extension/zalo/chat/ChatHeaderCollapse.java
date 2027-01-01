package app.template.extension.zalo.chat;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.view.animation.PathInterpolator;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityEvent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.modernui.ModernChatHeader;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Collapse chat header buttons: hides the chat header's trailing buttons behind a "more" (vertical dots)
 * button that takes the drawer button's place, so the conversation name gets more room.
 *
 * <p>Zalo sets VISIBLE on its header buttons from many places, and the Notes and Mark as read patches add
 * buttons of their own at times that depend on hook order, so no single hook can collapse once and be done.
 * Zalo's visibility stays the source of truth: a collapsed button is squashed to zero width (still VISIBLE), so a
 * button Zalo hides stays hidden on expand and one it re-shows is just squashed again.
 * The state therefore lives in a {@link State} registered as a pre-draw listener of the header bar: every
 * layout pass re-checks the trailing container and only touches a view that is not where it should be, so it
 * settles after one extra pass. The hooks (end of the ChatView's onResume and of the method that clears the
 * trailing buttons) reset the state to collapsed.
 *
 * <p>A tap on a revealed button is observed through an accessibility delegate: {@code View.performClick} reports
 * TYPE_VIEW_CLICKED to it after the button's own click listener ran, so Zalo's listener is neither wrapped nor
 * replaced.
 */
public final class ChatHeaderCollapse {
    private ChatHeaderCollapse() { }

    private static final String TAG = "ChatHeaderCollapse";
    private static final String ACTION_BAR = "com.zing.zalo.zdesign.component.header.ZdsActionBar";
    private static final String HEADER_BUTTON = "com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton";
    /** The ZdsActionBar trailing container; the built app names it actionbar_trailing_container (decompiled layout: trailing_container). */
    private static final String[] TRAILING_IDS = {"actionbar_trailing_container", "trailing_container"};
    private static final String MORE_ICON = "zds_ic_more_vertical_line_24";
    private static final String DRAWER_FIELD = "y4";
    private static final long ANIMATION_MS = 220L;
    private static final int STATE_KEY = 0x7E4E5A32;
    private static final int DELEGATE_KEY = 0x7E4E5A33;
    private static final int SQUASH_KEY = 0x7E4E5A34;

    private static Class<?> scannedType;
    private static Field barField;

    /** Hook after the ChatView's onResume called super. */
    public static void onChatResume(Object chatView) {
        reset(chatView);
    }

    /** Hook at the end of the ChatView method that removed the trailing header buttons. */
    public static void onButtonsReset(Object chatView) {
        reset(chatView);
    }

    private static void reset(Object chatView) {
        try {
            Hits.collapseChatHeaderButtons();
            ViewGroup bar = actionBar(chatView);
            if (bar == null) return;
            State state = bar.getTag(STATE_KEY) instanceof State ? (State) bar.getTag(STATE_KEY) : null;
            if (state == null) {
                state = new State(bar, chatView);
                bar.setTag(STATE_KEY, state);
                bar.getViewTreeObserver().addOnPreDrawListener(state);
            }
            state.chatView = new WeakReference<>(chatView);
            state.resetCollapsed();
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "header collapse failed", failure);
        }
    }

    /** The ChatView's {@code ZdsActionBar}, found by type so no obfuscated field name is needed. */
    private static synchronized ViewGroup actionBar(Object chatView) {
        if (chatView == null) return null;
        try {
            Class<?> type = chatView.getClass();
            if (scannedType != type) {
                scannedType = type;
                barField = null;
                for (Class<?> c = type; c != null && c != Object.class && barField == null; c = c.getSuperclass()) {
                    for (Field field : c.getDeclaredFields()) {
                        if (ACTION_BAR.equals(field.getType().getName())) {
                            field.setAccessible(true);
                            barField = field;
                            break;
                        }
                    }
                }
            }
            Object bar = barField == null ? null : barField.get(chatView);
            return bar instanceof ViewGroup ? (ViewGroup) bar : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "chat header bar unavailable", failure);
            return null;
        }
    }


    private static final class State implements ViewTreeObserver.OnPreDrawListener {
        final ViewGroup bar;
        WeakReference<Object> chatView;
        final Handler handler = new Handler(Looper.getMainLooper());
        View more;
        boolean expanded;
        /** "Never collapse" is chosen; read on every reset, so a change applies on return to the chat. */
        boolean never;
        /** Set by apply() when it touched a view this pass. */
        boolean changed;
        boolean busy;
        boolean drawerFieldMissing;
        Field drawerField;
        int trailingId = -1;
        final Runnable autoCollapse = this::collapse;
        final View.AccessibilityDelegate delegate = new View.AccessibilityDelegate() {
            @Override
            public void sendAccessibilityEvent(View host, int eventType) {
                super.sendAccessibilityEvent(host, eventType);
                if (eventType == AccessibilityEvent.TYPE_VIEW_CLICKED && expanded) {
                    // After the button's own listener ran (performClick calls this last): collapse behind it.
                    handler.post(autoCollapse);
                }
            }
        };

        State(ViewGroup bar, Object chatView) {
            this.bar = bar;
            this.chatView = new WeakReference<>(chatView);
        }

        void resetCollapsed() {
            expanded = false;
            never = ChatOptions.headerAutoCollapseMs(bar.getContext()) == ChatOptions.HEADER_NEVER_COLLAPSE;
            handler.removeCallbacks(autoCollapse);
            apply();
        }

        void collapse() {
            handler.removeCallbacks(autoCollapse);
            if (!expanded) return;
            expanded = false;
            animateNextLayout();
            apply();
        }

        /** The more button's tap: reveal the buttons (the more button itself hides until they collapse again). */
        void toggle() {
            if (expanded) {
                collapse();
                return;
            }
            expanded = true;
            handler.removeCallbacks(autoCollapse);
            // Read on every expand so a change in Nezumi's Settings applies without a restart.
            handler.postDelayed(autoCollapse, ChatOptions.headerAutoCollapseMs(bar.getContext()));
            animateNextLayout();
            apply();
        }

        /**
         * Animates the visibility changes the caller is about to make across the whole header bar: buttons fade
         * while the title, the more button and the remaining buttons slide to their new bounds together. Only the
         * patch's own expand / collapse is animated, never Zalo's rebuilds or resume.
         */
        private void animateNextLayout() {
            try {
                if (!bar.isAttachedToWindow() || !bar.isLaidOut()) return;
                TransitionSet transition = new TransitionSet()
                        .setOrdering(TransitionSet.ORDERING_TOGETHER)
                        .addTransition(new Fade())
                        .addTransition(new ChangeBounds());
                transition.setDuration(ANIMATION_MS);
                transition.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
                TransitionManager.endTransitions(bar);
                TransitionManager.beginDelayedTransition(bar, transition);
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "header animation failed", failure);
            }
        }

        /** Consecutive draws cancelled; caps the cancel loop should anything keep changing. */
        int cancelledDraws;

        /**
         * Runs before every draw of the window: when Zalo (or the Mark as read patch) just added or re-showed a
         * header button, the fix-up happens here and the stale frame is cancelled, so the header never shows a
         * button popping in or the more button jumping left and back.
         */
        @Override
        public boolean onPreDraw() {
            changed = false;
            apply();
            if (changed && cancelledDraws < 3) {
                cancelledDraws++;
                return false;
            }
            cancelledDraws = 0;
            return true;
        }

        private ViewGroup trailing() {
            if (trailingId == -1) {
                trailingId = 0;
                for (String name : TRAILING_IDS) {
                    trailingId = bar.getResources().getIdentifier(name, "id", bar.getContext().getPackageName());
                    if (trailingId != 0) break;
                }
                if (trailingId == 0) NezumiLog.w(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "trailing container id not found");
            }
            View view = trailingId == 0 ? null : bar.findViewById(trailingId);
            return view instanceof ViewGroup ? (ViewGroup) view : null;
        }

        /** The drawer button: the ChatView's drawer field, or (field renamed) the last header button. Null while Zalo rebuilds. */
        private View drawer(ViewGroup trailing) {
            Object owner = chatView.get();
            if (owner == null) return null;
            try {
                if (drawerField == null && !drawerFieldMissing) {
                    try {
                        drawerField = owner.getClass().getField(DRAWER_FIELD);
                    } catch (NoSuchFieldException missing) {
                        drawerFieldMissing = true;
                    }
                }
                if (drawerField != null) {
                    Object value = drawerField.get(owner);
                    return value instanceof View && ((View) value).getParent() == trailing ? (View) value : null;
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "drawer button unavailable", failure);
                return null;
            }
            for (int i = trailing.getChildCount() - 1; i >= 0; i--) {
                View child = trailing.getChildAt(i);
                if (child != more && HEADER_BUTTON.equals(child.getClass().getName())) return child;
            }
            return null;
        }

        /** Idempotent: changes a view only when it is not in its place, so the layout pass it causes changes nothing more. */
        void apply() {
            if (busy) return;
            busy = true;
            try {
                ViewGroup trailing = trailing();
                if (trailing == null) return;
                View drawer = drawer(trailing);
                if (drawer == null) return;

                List<View> candidates = new ArrayList<>();
                for (int i = 0; i < trailing.getChildCount(); i++) {
                    View child = trailing.getChildAt(i);
                    if (child == more) continue;
                    if (child.getVisibility() == View.VISIBLE || child.getTag(SQUASH_KEY) != null) candidates.add(child);
                }
                if (never || candidates.size() <= 1 || ModernChatHeader.floats(bar)) {
                    // Never collapse, nothing worth collapsing, or the floating header has its own menu: as Zalo has it.
                    for (View view : candidates) restore(view);
                    expanded = false;
                    handler.removeCallbacks(autoCollapse);
                    if (more != null && more.getParent() instanceof ViewGroup) {
                        ((ViewGroup) more.getParent()).removeView(more);
                        changed = true;
                    }
                    return;
                }
                if (more == null) more = createMore(trailing.getContext());
                if (more == null) {
                    // No more button to reveal them: never strand the buttons collapsed.
                    for (View view : candidates) restore(view);
                    return;
                }
                for (View view : candidates) {
                    observeClicks(view);
                    if (expanded) restore(view);
                    else squash(view);
                }
                placeMore(trailing, drawer);
                mirrorRedDot(drawer);
            } catch (Throwable failure) {
                NezumiLog.swallowedOnce(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "apply failed", failure);
            } finally {
                busy = false;
            }
        }

        /**
         * Collapses a button with GONE and tags it as ours. Width tricks do not work: ChatViewActionBarButton.onMeasure
         * forces a header-height square whatever its LayoutParams say. A button Zalo hid itself carries no tag and is
         * never revealed; the edge case of Zalo hiding an already-collapsed button is reset by the next header rebuild.
         */
        private void squash(View view) {
            if (view.getTag(SQUASH_KEY) == null) {
                if (view.getVisibility() != View.VISIBLE) return;
                view.setTag(SQUASH_KEY, Boolean.TRUE);
            }
            if (view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
                changed = true;
            }
        }

        private void restore(View view) {
            if (view.getTag(SQUASH_KEY) == null) return;
            view.setTag(SQUASH_KEY, null);
            if (view.getVisibility() != View.VISIBLE) {
                view.setVisibility(View.VISIBLE);
                changed = true;
            }
        }

        /** Installs the click observer unless the view already has a delegate that is not ours (API 29+ can tell). */
        private void observeClicks(View view) {
            if (view.getTag(DELEGATE_KEY) == delegate) return;
            if (Build.VERSION.SDK_INT < 29 || view.getAccessibilityDelegate() != null) return;
            view.setAccessibilityDelegate(delegate);
            view.setTag(DELEGATE_KEY, delegate);
        }

        private void placeMore(ViewGroup trailing, View drawer) {
            if (more == null) more = createMore(trailing.getContext());
            if (more == null) return;
            int moreVisibility = expanded ? View.GONE : View.VISIBLE;
            if (more.getVisibility() != moreVisibility) {
                more.setVisibility(moreVisibility);
                changed = true;
            }
            int drawerIndex = trailing.indexOfChild(drawer);
            if (more.getParent() == trailing && trailing.indexOfChild(more) == drawerIndex - 1) return;
            if (more.getParent() instanceof ViewGroup) ((ViewGroup) more.getParent()).removeView(more);
            trailing.addView(more, trailing.indexOfChild(drawer));
            changed = true;
        }

        /** Zalo's red dot on the hidden drawer button shows on the more button instead. */
        private void mirrorRedDot(View drawer) throws ReflectiveOperationException {
            Class<?> type = more.getClass();
            if (!type.isInstance(drawer)) return;
            Method enabled = type.getMethod("getEnableRedDot");
            Object dot = enabled.invoke(drawer);
            // The setter invalidates: call it only on a change, or every draw would schedule the next.
            if (!dot.equals(enabled.invoke(more))) type.getMethod("setEnableRedDot", boolean.class).invoke(more, dot);
        }

        /** A {@code ChatViewActionBarButton} with the vertical dots icon, built like Zalo builds the other header buttons. */
        private View createMore(Context context) {
            try {
                Class<?> type = Class.forName(HEADER_BUTTON, false, context.getClassLoader());
                Constructor<?> constructor = type.getConstructor(Context.class, android.util.AttributeSet.class);
                View button = (View) constructor.newInstance(context, null);
                int icon = context.getResources().getIdentifier(MORE_ICON, "drawable", context.getPackageName());
                if (icon == 0) {
                    NezumiLog.w(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "icon missing (" + MORE_ICON + ")");
                    return null;
                }
                Method setIcon = type.getMethod("setIconResId", int.class);
                setIcon.invoke(button, icon);
                boolean vi = ZaloEnv.isVietnamese(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, context);
                button.setContentDescription(vi ? "Thêm" : "More");
                button.setOnClickListener(view -> toggle());
                return button;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.COLLAPSE_CHAT_HEADER_BUTTONS, TAG, "more button unavailable", failure);
                return null;
            }
        }
    }
}
