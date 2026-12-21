package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import static app.tweakbox.extension.reddit.ChatSearch.HOME_STATE;
import static app.tweakbox.extension.reddit.ChatSearch.logFailure;

import app.tweakbox.extension.reddit.ChatSearch.HomeBinding;
import app.tweakbox.extension.reddit.ChatSearch.GlobalReturnState;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;


/**
 * Full-width launch target aligned to list gutters. Prepares a session snapshot off the UI thread. Restores global results cleanly on Back after a cross-room result jump.
 */
final class ChatHomeLauncher extends FrameLayout {
    static WeakReference<ChatHomeLauncher> active = new WeakReference<>(null);
    private HomeBinding binding;
    /** One global search at a time. It can start before Reddit has built this view again. See {@link #returning}. */
    private static ChatSearchMode mode;
    private static long generation;

    ChatHomeLauncher(Context context) {
        super(context);
        setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setPaddingRelative(dp(context, 16), dp(context, 4), dp(context, 16), dp(context, 8));
        setClickable(true);
        setFocusable(true);
        CharSequence accessible = context.getText(string(context, "home_description"));
        setContentDescription(accessible);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);

        LinearLayout pill = new LinearLayout(context);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinimumHeight(dp(context, 44));
        pill.setPaddingRelative(dp(context, 14), dp(context, 8), dp(context, 14), dp(context, 8));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 22));
        bg.setColor(color(context, "rdt_field_color"));
        pill.setBackground(bg);
        pill.setForeground(context.getDrawable(attribute(context, android.R.attr.selectableItemBackground)));
        pill.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        ImageView glass = new ImageView(context);
        glass.setImageResource(icon(context, "icon_search_24"));
        glass.setImageTintList(ColorStateList.valueOf(color(context, "rdt_hint_text_color")));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(context, 20), dp(context, 20));
        iconParams.setMarginEnd(dp(context, 10));
        pill.addView(glass, iconParams);

        TextView label = text(context, "Body");
        label.setText(string(context, "home_placeholder"));
        label.setTextColor(color(context, "rdt_hint_text_color"));
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        addView(pill, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        setOnClickListener(view -> open(null));
    }

    /**
     * Reddit loads its chat list as Chats home appears, and redraws this row with each change. Search's own work
     * (listing every chat, saving what Reddit has cached) waits until the list has been still for {@link #QUIET_MS},
     * or {@link #LONGEST_MS} at most, so it never competes with that first load. Opening search starts it at once.
     */
    private static final long QUIET_MS = 1500, LONGEST_MS = 8000;
    private long waitingSince;
    private boolean settled;
    private final Runnable settle = () -> {
        waitingSince = 0;
        settled = true;
        startWork();
    };

    void bind(HomeBinding next) {
        binding = next;
        Object activeSession = next == null ? null : next.session();
        if (activeSession != null) {
            HOME_STATE.syncSession(activeSession);
            ChatReadActions.account(activeSession, getContext());
            if (settled) {
                startWork();
            } else {
                long now = android.os.SystemClock.uptimeMillis();
                if (waitingSince == 0) waitingSince = now;
                removeCallbacks(settle);
                postDelayed(settle, Math.max(0, Math.min(QUIET_MS, waitingSince + LONGEST_MS - now)));
            }
        }
        if (mode != null && activeSession != null && !mode.isNavigating() && !mode.isForSession(activeSession)) {
            mode.close(false);
        }
        tryRestoreImmediately();
    }

    private void startWork() {
        Object activeSession = binding == null ? null : binding.session();
        if (activeSession == null || !isAttachedToWindow()) return;
        if (HOME_STATE.directory.snapshot == null) HOME_STATE.directory.prepare(getContext(), activeSession);
        HOME_STATE.directory.attend(this, getWindowVisibility() == VISIBLE, false);
    }

    static boolean shown() {
        ChatHomeLauncher launcher = active.get();
        return launcher != null && launcher.isAttachedToWindow();
    }

    /** Reddit is about to leave a chat that was opened from results. Cover it before Chats home can show. */
    static void returning(View chat) {
        if (mode != null || !chat.isAttachedToWindow()) return;
        HomeBinding home = ChatSearch.latestHomeBinding();
        Object screen = home == null ? null : home.screen.get();
        GlobalReturnState state = HOME_STATE.pendingReturn;
        Object session = state == null ? null : state.session.get();
        if (screen == null || session == null) return;
        HOME_STATE.consumeReturn(session);
        start(chat, session, screen, state);
    }

    void tryRestoreImmediately() {
        if (mode != null || !isAttachedToWindow()) return;
        // Chats home can be in place below a chat that is still open.
        if (HOME_STATE.pendingReturn != null && ChatSearch.inConversation()) return;
        HomeBinding activeBinding = binding != null ? binding : ChatSearch.latestHomeBinding();
        if (activeBinding == null) return;
        Object activeSession = activeBinding.session();
        if (activeSession == null) return;
        if (HOME_STATE.pendingReturn == null || !HOME_STATE.pendingReturn.matches(activeSession)) return;
        binding = activeBinding;
        GlobalReturnState state = HOME_STATE.consumeReturn(activeSession);
        if (state != null) {
            open(state);
        }
    }

    private void open(GlobalReturnState restore) {
        if (mode != null || !isAttachedToWindow()) return;
        Object session = binding == null ? null : binding.session();
        Object screen = binding == null ? null : binding.screen.get();
        if (session == null || screen == null) {
            HomeBinding latest = ChatSearch.latestHomeBinding();
            if (latest == null) return;
            Object next = latest.session();
            if (next == null || session != null && session != next) return;
            screen = latest.screen.get();
            if (screen == null || restore != null && !restore.matches(next)) return;
            binding = latest;
            session = next;
        }
        HOME_STATE.syncSession(session);
        start(this, session, screen, restore);
    }

    private static void start(View anchor, Object session, Object screen, GlobalReturnState restore) {
        try {
            final long owner = ++generation;
            mode = ChatSearchMode.openGlobal(anchor, session, screen, HOME_STATE, restore, () -> {
                if (generation == owner) mode = null;
            });
        } catch (RuntimeException exception) {
            if (mode != null) mode.close(false);
            mode = null;
            logFailure("Could not open global chat search", exception);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (Diagnostics.RECORDING) Diagnostics.watch(this, "chats.launcher");
        active = new WeakReference<>(this);
        tryRestoreImmediately();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (binding != null && settled) HOME_STATE.directory.attend(this, visibility == VISIBLE, false);
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility == VISIBLE) {
            tryRestoreImmediately();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(settle);
        waitingSince = 0;
        settled = false;
        HOME_STATE.directory.attend(this, false, false);
        // A search that started on the way back belongs to the view that comes next.
        if (mode != null && active.get() == this) {
            if (mode.isNavigating()) {
                // Hand ownership to navigatingGlobal so the overlay stays up until the chat draws.
                mode = null;
            } else {
                mode.close(false);
            }
        }
        super.onDetachedFromWindow();
    }
}
