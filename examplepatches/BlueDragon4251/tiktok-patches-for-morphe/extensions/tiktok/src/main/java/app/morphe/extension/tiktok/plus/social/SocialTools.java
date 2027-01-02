package app.morphe.extension.tiktok.plus.social;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.tiktok.plus.BlueTools;

/** Smart Share History and Account Guard. All mutable UI state belongs to the main thread. */
public final class SocialTools {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final PendingShares PENDING = new PendingShares();
    private static final List<WeakReference<GuardBadge>> BADGES = new ArrayList<>();
    private static final Map<String, Integer> IDS = new HashMap<>();
    private static Context app;
    private static String owner;
    private static SocialOptions options;

    private SocialTools() {}

    public static String videoSummary(Context context) {
        if (!BlueTools.enabled("share")) return "";
        return ShareLedger.summary(context, BlueTools.account(), BlueTools.currentVideo(), System.currentTimeMillis());
    }

    public static void configure(Activity activity) { SocialOptions.show(activity); }

    public static void clear(Context context) {
        ShareLedger.clear(context);
        disable();
    }

    public static void disable() {
        PENDING.reset();
        ShareContacts.clear();
        owner = null;
        app = null;
        resetOptions();
    }

    // Editing preferences does not end a share session. The visible holder may
    // never bind again, and a native success can still be in flight.
    static void optionsChanged() {
        resetOptions();
        BlueTools.scheduleScreen();
    }

    private static void resetOptions() {
        options = null;
        for (WeakReference<GuardBadge> entry : BADGES) {
            GuardBadge badge = entry.get();
            if (badge != null) badge.remove();
        }
        BADGES.clear();
    }

    static void recipientRebound(View row) {
        for (WeakReference<GuardBadge> entry : BADGES) {
            GuardBadge badge = entry.get();
            if (badge != null) badge.recipientRebound(row);
        }
    }

    /** Called only by the installed share patch at verified IMContact bind sites. */
    public static void bindContact(Object holder, Object contact) {
        bindContact(holder, contact, null);
    }

    // Keep the index in the signature for invoke-static/range. Never use an
    // adapter position as a recipient identifier when cells are recycled.
    public static void bindIndexed(Object holder, int index, Object contact, Object model) {
        bindContact(holder, contact, model);
    }

    public static void bindDetailed(Object holder, Object contact, int index, boolean first,
                                    boolean last, Object model) {
        bindContact(holder, contact, model);
    }

    public static void bindContact(Object holder, Object contact, Object model) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper() && (BlueTools.enabled("share") || BlueTools.enabled("guard"))) {
                ShareContacts.bind(holder, contact, model);
                BlueTools.scheduleScreen();
            }
        } catch (RuntimeException | LinkageError ignored) { }
    }

    /** A recipient being selected or a send button being pressed never counts as success. */
    public static void shareResult(Object contact, boolean success) {
        if (!success || contact == null) return;
        try {
            if (Looper.myLooper() != Looper.getMainLooper()) {
                MAIN.post(() -> shareResult(contact, true));
                return;
            }
            if (app == null || !BlueTools.enabled("share") || !owner.equals(BlueTools.account())) return;
            String recipient = ShareContacts.id(contact);
            String video = PENDING.confirmed(contact, owner, recipient, true, SystemClock.uptimeMillis());
            if (video != null) ShareLedger.sent(app, owner, video, recipient, System.currentTimeMillis());
        } catch (RuntimeException | LinkageError ignored) { }
    }

    public static void onScreen(Activity activity, View root) {
        if (!(root instanceof FrameLayout) || activity == null || activity.isFinishing()) return;
        try {
            String account = BlueTools.account();
            boolean history = BlueTools.enabled("share");
            boolean guard = BlueTools.enabled("guard");
            if (!ShareLedger.valid(account) || !(history || guard)) {
                disable();
                return;
            }
            useAccount(activity, account);
            if (history) ShareLedger.prune(app, System.currentTimeMillis());
            Session screen = new Session((FrameLayout) root, history, guard, BlueTools.currentVideo());
            try {
                if (root.isShown() && root.hasWindowFocus()) screen.scan(activity);
            } finally {
                screen.finish();
            }
        } catch (RuntimeException | LinkageError ignored) { }
    }

    static void useAccount(Context context, String account) {
        if (!account.equals(owner)) {
            if (owner != null) disable();
            owner = account;
            app = context.getApplicationContext();
        }
        if (options == null) options = new SocialOptions(context, owner);
    }

    private static int resourceId(View root, String id) {
        Integer rid = IDS.get(id);
        if (rid == null) {
            rid = root.getResources().getIdentifier(id, "id", root.getContext().getPackageName());
            IDS.put(id, rid);
        }
        return rid;
    }

    static boolean hasId(View view, String name) {
        int id = resourceId(view, name);
        return id != 0 && view.getId() == id;
    }

    static View find(View root, String id) {
        if (root == null) return null;
        int rid = resourceId(root, id);
        return rid == 0 ? null : root.findViewById(rid);
    }

    private static boolean visible(View view) {
        return view != null && view.isShown() && view.getAlpha() > .1f && view.getWidth() > 0
                && view.getGlobalVisibleRect(new Rect());
    }

    private static String fixed(View view) {
        if (view == null || view instanceof EditText) return "";
        CharSequence value = view instanceof TextView ? ((TextView) view).getText() : null;
        if (value == null || value.length() == 0) value = view.getContentDescription();
        return value == null || value.length() > 45 ? "" : value.toString().trim().toLowerCase(Locale.ROOT);
    }

    static boolean actionLabel(String label, boolean share) {
        if (label.equals("send") || label.equals("senden") || label.equals("absenden")) return true;
        if (share) return label.equals("share") || label.equals("teilen")
                || label.matches("(send|senden|share|teilen)\\s*\\(?[0-9]+\\)?");
        return label.equals("post") || label.equals("posten") || label.equals("veröffentlichen")
                || label.equals("publish") || label.equals("kommentar senden")
                || label.equals("kommentar posten") || label.equals("post comment")
                || label.equals("send comment");
    }

    static final class Session {
        final FrameLayout root;
        final boolean history, guard;
        final String video;
        final Set<GuardBadge> retained = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<View> rows = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<View> buttons = Collections.newSetFromMap(new IdentityHashMap<>());
        private int budget;
        private View shareTitle;
        private boolean duplicateSelected;

        Session(FrameLayout root, boolean history, boolean guard, String video) {
            this.root = root;
            this.history = history;
            this.guard = guard;
            this.video = video;
        }

        void scan(Activity activity) {
            View sendTo = find(root, "wup");
            View strip = find(root, "x1t");
            View recipients = find(root, "hd5");
            View carousel = find(root, "gar");
            boolean horizontal = visible(sendTo) && visible(strip);
            boolean vertical = visible(carousel) && visible(recipients);
            if (horizontal) {
                shareTitle = sendTo;
                recipients(strip, false);
            }
            if (vertical) {
                shareTitle = find(root, "ybb");
                recipients(recipients, true);
            }
            // Older TikTok releases may rename all resource identifiers. Retain
            // model-bound rows that were provided by a known share holder.
            if (history || guard) {
                for (View row : ShareContacts.rows()) {
                    if (row != null && row.getRootView() == root && visible(row) && !rows.contains(row))
                        recipient(row, find(row, "fgb"), false);
                }
            }
            if (horizontal || vertical || !rows.isEmpty()) {
                // The Friends long-press sheet binds recipients in arbitrary order.
                // Anchor above the whole sheet instead of a recycled contact.
                if (guard && !horizontal && !vertical) {
                    View friends = find(root, "ggy");
                    if (visible(friends) && visible(find(friends, "x02"))
                            && visible(find(friends, "y71"))) shareTitle = friends;
                }
                if (guard && visible(shareTitle)) identity(shareTitle);
                if ((horizontal || !rows.isEmpty()) && !vertical && (guard && options.share || duplicateSelected)) {
                    View panel = find(root, "yau");
                    budget = 220;
                    locateAction(panel == null ? root : panel, true, false, 0);
                }
                return;
            }
            if (!guard || expandedComment()) return;
            View comments = find(root, "ku8");
            View front = null;
            if (comments != null) {
                budget = 180;
                // A separate detail window may have no x36 at all, or the
                // first such host may be the retained feed behind the player.
                front = frontCommentSheet(root, 0);
                if (front != null) comments = front;
            }
            if (visible(comments)) {
                View input = find(comments, "kah");
                if (!visible(input)) input = find(comments, "gxq");
                boolean hasInput = visible(input);
                View column = find(comments, "qb_");
                View pager = find(column, "h0g");
                View title = find(find(column, "h0e"), "yl4");
                if (!visible(title)) title = find(column, "tab_layout");
                // The A56 counter lives in its own full-width yl5 row. The
                // search footer can remain outside the sheet or be clipped.
                // Keep identity placement independent of the send-action scan.
                if (visible(title) && visible(pager)) {
                    View row = title.getParent() instanceof View ? (View) title.getParent() : null;
                    boolean counter = hasId(title, "yl4") && row != null && hasId(row, "yl5")
                            && row.getParent() instanceof View && hasId((View) row.getParent(), "h0d");
                    if (counter || hasInput || front != null) {
                        View anchor = counter ? row : (hasInput ? input : pager);
                        badge(anchor, GuardBadge.IDENTITY, options.alias, owner, title);
                    }
                }
                if (hasInput && options.comment) {
                    budget = 65;
                    locateAction(input, false, false, 0);
                }
            }
            String name = activity.getClass().getSimpleName().toLowerCase(Locale.ROOT);
            if (name.contains("publish") || name.contains("postedit") || name.contains("postvideo")) {
                budget = 320;
                View post = locateAction(root, false, true, 0);
                if (post != null) identity(post);
            }
        }

        // The search player nests its own x36 above the retained feed. The
        // first ku8 in the decor can belong to a hidden or stale feed sheet.
        // Only inspect these hosts and their direct overlay branches.
        private View frontCommentSheet(View host, int depth) {
            if (--budget < 0 || depth > 16 || !(host instanceof ViewGroup)
                    || host.getVisibility() != View.VISIBLE || host.getAlpha() <= .1f) return null;
            if (host instanceof android.webkit.WebView || host.getId() == 0x7f0a1523
                    || host.getId() == 0x7f0a9cf2 || host.getId() == 0x7f0a4c3e) return null;
            ViewGroup group = (ViewGroup) host;
            if (hasId(group, "ku8")) {
                // The inner list repeats ku8 / qb_ but has no pager of its own.
                View column = find(group, "qb_");
                View pager = find(column, "h0g");
                return column != null && column.getParent() == group && visible(pager)
                        && pager.getParent() == column && visible(group) ? group : null;
            }
            boolean player = hasId(group, "x36");
            for (int i = group.getChildCount() - 1; i >= 0 && budget > 0; i--) {
                View child = group.getChildAt(i);
                if (player && !hasId(child, "x36") && !hasId(child, "gz4")) continue;
                View nested = frontCommentSheet(child, depth + 1);
                if (nested != null) return nested;
            }
            return null;
        }

        private View focusedPanel(View field) {
            if (field == null || field.getId() != resourceId(root, "gxs")
                    || !(field.getParent() instanceof View)) return null;
            View parent = (View) field.getParent();
            if (parent.getId() != resourceId(root, "gxq")) return null;
            int panelId = resourceId(root, "k99");
            for (int depth = 0; depth < 14 && parent.getParent() instanceof View; depth++) {
                View host = (View) parent.getParent();
                if (parent.getId() == panelId && host.getId() == resourceId(root, "hdd")) return parent;
                parent = host;
            }
            return null;
        }

        private boolean expandedComment() {
            // The 48.4.2 keyboard composer is a sibling of the comments sheet.
            // Match both branches of the same panel. fgb alone is also a share
            // action, and neither the editor text nor a button label is needed.
            // A recycled or hidden panel can be the first match in the decor.
            View editor = root.findFocus();
            View panel = focusedPanel(editor);
            if (panel == null) {
                panel = find(find(root, "hdd"), "k99");
                editor = find(find(panel, "gxq"), "gxs");
            }
            if (!visible(panel)) return false;
            View toolbar = find(find(panel, "ykk"), "yki");
            if (!visible(editor) || !visible(toolbar)) return false;
            View send = find(toolbar, "fgb");
            badge(panel, GuardBadge.IDENTITY, options.alias, owner,
                    send != null && send.getParent() == toolbar ? toolbar : null);
            if (options.comment && send != null) {
                confirm(send, "comment:" + video, false);
            }
            return true;
        }

        private View locateAction(View view, boolean sharing, boolean post, int depth) {
            if (view == null || depth > 34 || --budget < 0 || view instanceof EditText
                    || view instanceof GuardBadge || rows.contains(view)
                    || view.getVisibility() != View.VISIBLE || view.getAlpha() <= .1f) return null;
            if (view.isClickable() && view.isEnabled() && !buttons.contains(view)
                    && actionLabel(fixed(view), sharing) && visible(view)
                    && (!post || postAction(fixed(view)))) {
                String scope = sharing ? "share:" + video : post ? "post" : "comment";
                if (sharing || !post || options.post) confirm(view, scope, sharing && duplicateSelected);
                return view;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0 && budget > 0; --i) {
                    View hit = locateAction(group.getChildAt(i), sharing, post, depth + 1);
                    if (hit != null) return hit;
                }
            }
            return null;
        }

        private static boolean postAction(String label) {
            return label.equals("publish") || label.equals("post") || label.equals("posten")
                    || label.equals("veröffentlichen");
        }

        private void recipients(View list, boolean postSave) {
            if (!(list instanceof ViewGroup)) return;
            ViewGroup group = (ViewGroup) list;
            for (int i = 0; i < group.getChildCount(); i++) {
                View row = group.getChildAt(i);
                if (!visible(row) || find(row, "rrr") == null) continue;
                recipient(row, postSave ? find(row, "fgb") : null, postSave);
            }
        }

        void recipient(View row, View button, boolean postSave) {
            if (!rows.add(row)) return;
            // Only the post-download list is inherently a video share. The
            // regular share sheet also handles profiles, music and links.
            String video = ShareContacts.video(row, postSave ? this.video : "");
            if (guard && shareTitle == null) shareTitle = row;
            // Guard must track the recipient even without history or a video ID.
            boolean track = history && ShareLedger.valid(video);
            Object model = track || (guard && options.share) ? ShareContacts.bound(row) : null;
            String recipient = ShareContacts.id(model);
            boolean duplicate = false;
            if (track && recipient != null) {
                PENDING.observe(model, owner, video, recipient, SystemClock.uptimeMillis());
                long now = System.currentTimeMillis();
                long when = ShareLedger.last(app, owner, video, recipient, now);
                if (when != 0) {
                    badge(row, GuardBadge.HISTORY, ShareLedger.relative(when, now),
                            video + "/" + recipient);
                    duplicate = options.warn;
                    if (row.isSelected() || row.isActivated()) duplicateSelected |= duplicate;
                }
            }
            if (button != null && visible(button) && button.isEnabled()) {
                buttons.add(button);
                if ((duplicate || (guard && options.share)) && !fixed(button).equals("sent")
                        && !fixed(button).equals("gesendet")) {
                    confirm(button, video + "/" + recipient, duplicate);
                }
            } else if (button == null && (duplicate || (guard && options.share && row.isClickable()))) {
                badge(row, GuardBadge.REPEAT, duplicate ? "Again?" : "Confirm", video + "/" + recipient);
            }
        }

        private void confirm(View action, String scope, boolean repeat) {
            badge(action, GuardBadge.CONFIRM, repeat ? "Again?" : "Confirm", scope);
        }

        private void identity(View anchor) {
            badge(anchor, GuardBadge.IDENTITY, options.alias, owner);
        }

        private void badge(View target, int kind, String label, String scope) {
            badge(target, kind, label, scope, null);
        }

        private void badge(View target, int kind, String label, String scope, View commentBar) {
            for (int i = BADGES.size() - 1; i >= 0; i--) {
                GuardBadge old = BADGES.get(i).get();
                if (old == null || old.getParent() == null) BADGES.remove(i);
                else if (old.target == target && old.getParent() == root && old.commentBar == commentBar
                        && old.matches(kind, label, options.alias, scope, options.color)) {
                    retained.add(old);
                    return;
                }
            }
            GuardBadge badge = new GuardBadge(root.getContext(), target, kind,
                    label, options.alias, owner, scope, options.color, commentBar);
            badge.install(root);
            BADGES.add(new WeakReference<>(badge));
            retained.add(badge);
        }

        void finish() {
            for (int i = BADGES.size() - 1; i >= 0; i--) {
                GuardBadge badge = BADGES.get(i).get();
                if (badge == null || badge.getParent() == null) BADGES.remove(i);
                else if (badge.getParent() == root && !retained.contains(badge)) {
                    badge.remove();
                    BADGES.remove(i);
                }
            }
        }
    }
}
