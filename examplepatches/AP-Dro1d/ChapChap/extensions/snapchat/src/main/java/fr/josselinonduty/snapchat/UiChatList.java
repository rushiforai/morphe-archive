package fr.josselinonduty.snapchat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

/** Chat feed helpers: hides My AI, Team Snapchat, AI rows, upsell rows and sponsored rows. */
public final class UiChatList {
    private UiChatList() {}

    public static final int MY_AI = 1;
    public static final int TEAM_SNAPCHAT = 2;

    // Bits enabled at patch time; runtime switches in Prefs are OR-ed with these.
    private static volatile int enabled;

    // 14.33 used "feedDisplayName=Name"; 14.37 prints "feedDisplayName: Name" lines.
    private static final String NAME_SEP = "(?:=|:[ \\t]*)";
    private static final Pattern MY_AI_ROW = Pattern.compile(
            "(?i)(?:feedDisplayName|friendDisplayName)" + NAME_SEP + "[^,\\n)]*\\bMy AI\\b[^,\\n)]*");
    private static final Pattern TEAM_ROW = Pattern.compile(
            "(?i)(?:feedDisplayName|friendDisplayName)" + NAME_SEP + "[^,\\n)]*Team Snapchat[^,\\n)]*");
    private static final Pattern AI_ROW = Pattern.compile(
            "(?i)(?:feedDisplayName|friendDisplayName)" + NAME_SEP + "[^,\\n)]*(?:My AI|AI Assistant|AI Chat|AI Bot|Ask AI)[^,\\n)]*");
    private static final Pattern SPONSORED_ROW = Pattern.compile(
            "(?i)(?:feedDisplayName|friendDisplayName)" + NAME_SEP
                    + "[^,\\n)]*(?:Sponsored|Publicité|Publicite|Anzeige|Patrocinado|Sponsorisé)[^,\\n)]*");
    private static final Pattern UPSELL_ROW = Pattern.compile(
            "(?i)(?:feedDisplayName|friendDisplayName)" + NAME_SEP
                    + "[^,\\n)]*(?:Snapchat\\+|Snapchat Plus|Plus Offer|Upgrade to|Free Trial|Limited Time|Subscribe)[^,\\n)]*");

    public static void enable(int mask) {
        enabled |= mask;
    }

    private static final Pattern FEED_NAME = Pattern.compile(
            "(?i)(?:feedDisplayName|friendDisplayName)(?:=|:[ \\t]*)([^,\\n)]*)");
    private static volatile String hiddenRawCache;
    private static volatile java.util.Set<String> hiddenNamesCache = java.util.Collections.emptySet();

    private static java.util.Set<String> hiddenNames() {
        try {
            String raw = Prefs.getString(Prefs.HIDDEN_CHAT_NAMES, "");
            if (raw == null) raw = "";
            if (raw.equals(hiddenRawCache)) return hiddenNamesCache;
            java.util.Set<String> out = new java.util.HashSet<>();
            for (String part : raw.split("[,\\n;]+")) {
                String p = part.trim().toLowerCase(java.util.Locale.US);
                if (p.length() >= 2) out.add(p);
            }
            hiddenRawCache = raw;
            hiddenNamesCache = out;
            return out;
        } catch (Throwable t) {
            return java.util.Collections.emptySet();
        }
    }

    private static boolean matchesHiddenFriend(String text) {
        if (!Prefs.getBool(Prefs.HIDE_FRIEND_FEED, false)) return false;
        java.util.Set<String> hidden = hiddenNames();
        if (hidden.isEmpty()) return false;
        java.util.regex.Matcher m = FEED_NAME.matcher(text);
        while (m.find()) {
            String name = m.group(1) == null ? "" : m.group(1).trim().toLowerCase(java.util.Locale.US);
            if (name.isEmpty()) continue;
            if (hidden.contains(name)) return true;
            for (String h : hidden) {
                if (name.contains(h)) return true;
            }
        }
        return false;
    }

    private static boolean isHidden(Object feedRow) {
        if (feedRow == null) return false;
        int mask = enabled;
        String text = feedRow.toString();
        if (matchesHiddenFriend(text)) return true;
        boolean hideMyAi = ((mask & MY_AI) != 0) || Prefs.getBool(Prefs.HIDE_MY_AI, true);
        if (hideMyAi && MY_AI_ROW.matcher(text).find()) return true;
        boolean hideTeam = ((mask & TEAM_SNAPCHAT) != 0) || Prefs.getBool(Prefs.HIDE_TEAM_SNAPCHAT, false);
        if (hideTeam && TEAM_ROW.matcher(text).find()) return true;
        if ((Prefs.getBool(Prefs.HIDE_AI, true) || Prefs.getBool(Prefs.HIDE_AI_ROWS, false))
                && AI_ROW.matcher(text).find()) return true;
        if ((Prefs.getBool(Prefs.HIDE_UPSELLS, true) || Prefs.getBool(Prefs.HIDE_UPSELL_ROWS, false))
                && UPSELL_ROW.matcher(text).find()) return true;
        if ((Prefs.getBool(Prefs.HIDE_UPSELLS, true) || Prefs.getBool(Prefs.HIDE_SPONSORED_ROWS, false))
                && SPONSORED_ROW.matcher(text).find()) return true;
        return false;
    }

    private static Activity findActivity(Context ctx) {
        Context c = ctx;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            Context base = ((ContextWrapper) c).getBaseContext();
            if (base == null || base == c) break;
            c = base;
        }
        try {
            return ModOverlay.getCurrentActivity();
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object field(Object owner, String name) {
        try {
            Field f = owner.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(owner);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Called on every row bind with the row binder (m0w) and the row model (u0w).
     * Rows are recycled: always restore the non-hidden state.
     */
    private static Object containerOf(Object binder) {
        // 14.37: binder fields are obfuscated differently; its row view is the only
        // FrameLayout-typed field (same anchor used by upstream UiChatList).
        try {
            for (Field f : binder.getClass().getDeclaredFields()) {
                if (f.getType() == FrameLayout.class) {
                    f.setAccessible(true);
                    Object v = f.get(binder);
                    if (v instanceof View) return v;
                }
            }
        } catch (Throwable ignored) {
        }
        Object fallback = field(binder, "n0");
        if (fallback instanceof View) return fallback;
        try {
            for (Field f : binder.getClass().getDeclaredFields()) {
                if (View.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object v = f.get(binder);
                    if (v instanceof View) return v;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static void bind(Object binder, Object model) {
        if (binder == null || model == null) return;

        Object root = containerOf(binder);
        Object feedRow = field(model, "n0");
        if (feedRow == null) feedRow = model;
        if (root instanceof View) {
            apply((View) root, feedRow);
            applyNickname((View) root, conversationHex(feedRow), feedRow);
        }
        try {
            fr.josselinonduty.snapchat.tools.ChatFeedIndex.record(feedRow, conversationHex(feedRow), feedDisplayName(feedRow));
        } catch (Throwable ignored) {
        }
        try {
            if (feedRow != null) {
                fr.josselinonduty.snapchat.tools.MessageVault.recordLiveTitle(feedDisplayName(feedRow), conversationHex(feedRow));
                fr.josselinonduty.snapchat.tools.MessageVault.recordConversation(feedRow);
                fr.josselinonduty.snapchat.tools.AutoStreak.record(feedRow);
            }
        } catch (Throwable ignored) {
        }
        if (root instanceof View && feedRow != null) {
            final String conv = conversationHex(feedRow);
            if (conv != null && !conv.isEmpty()) {
                final View rowView = (View) root;
                rowView.setOnLongClickListener(v -> {
                    try {
                        Activity a = findActivity(v.getContext());
                        if (a != null) {
                            new fr.josselinonduty.snapchat.tools.AutoStreakDialog(a, conv).show();
                            return true;
                        }
                    } catch (Throwable ignored) {
                    }
                    return false;
                });
            }
        }
        if (root instanceof ViewGroup) applyMessagePreview((ViewGroup) root, feedRow);
    }

    private static String feedDisplayName(Object feedRow) {
        if (feedRow == null) return "";
        try {
            java.util.regex.Matcher m = FEED_NAME.matcher(feedRow.toString());
            if (m.find() && m.group(1) != null) return m.group(1).trim();
        } catch (Throwable ignored) {
        }
        return "";
    }

    /** BC31: called before m0w.P(u0w) sets the row's StackDraw title layer. */
    public static void prepareFeedAlias(Object model) {
        try {
            if (model == null) return;
            Object feedRow = field(model, "n0");
            if (feedRow == null) return;
            String original = feedDisplayName(feedRow);
            if (original.isEmpty()) return;
            String conv = conversationHex(feedRow);
            String alias = fr.josselinonduty.snapchat.tools.FriendExtras.nicknameFor(conv, original);
            fr.josselinonduty.snapchat.tools.FriendExtras.noteFeedBind(original, alias);
        } catch (Throwable ignored) {
        }
    }

    private static void applyNickname(final View root, String conv, Object feedRow) {
        try {
            String original = feedDisplayName(feedRow);
            if (original.isEmpty()) return;
            String alias = fr.josselinonduty.snapchat.tools.FriendExtras.nicknameFor(conv, original);
            if (alias == null || alias.isEmpty()) return;
            replaceTitleText(root, original, alias);
        } catch (Throwable ignored) {
        }
    }

    private static void replaceTitleText(View v, String original, String alias) {
        if (v == null) return;
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence cs = tv.getText();
            if (cs != null && original.equals(cs.toString().trim())) tv.setText(alias);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 60);
            for (int i = 0; i < n; i++) replaceTitleText(g.getChildAt(i), original, alias);
        }
    }

    private static final Map<View, TextView> previewBadges = new WeakHashMap<>();
    private static final Map<View, int[]> badgeSpaces = new WeakHashMap<>();
    private static final int BADGE_EXTRA_DP = 22;
    private static final Map<View, ImageView> snapThumbs = new WeakHashMap<>();

    private static void applySnapThumbnail(final ViewGroup row, boolean show) {
        ImageView iv = snapThumbs.get(row);
        if (!show) {
            if (iv != null) {
                try { row.getOverlay().remove(iv); } catch (Throwable ignored) {}
                snapThumbs.remove(row);
            }
            return;
        }
        String uriStr = Prefs.getString("vault_last_image_uri", "");
        if (uriStr == null || uriStr.isEmpty()) {
            if (iv != null) {
                try { row.getOverlay().remove(iv); } catch (Throwable ignored) {}
                snapThumbs.remove(row);
            }
            return;
        }
        final ImageView view;
        if (iv == null) {
            Context c = row.getContext();
            iv = new ImageView(c);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(8 * c.getResources().getDisplayMetrics().density);
            bg.setColor(0xFF1B1E27);
            iv.setBackground(bg);
            iv.setClipToOutline(true);
            iv.setContentDescription(Loc.t("Snap preview"));
            try { row.getOverlay().add(iv); } catch (Throwable ignored) { return; }
            snapThumbs.put(row, iv);
        }
        view = iv;
        if (!uriStr.equals(String.valueOf(view.getTag()))) {
            try {
                Uri uri = Uri.parse(uriStr);
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = 2;
                try (java.io.InputStream in = row.getContext().getContentResolver().openInputStream(uri)) {
                    Bitmap bmp = in == null ? null : BitmapFactory.decodeStream(in, null, opts);
                    if (bmp != null) {
                        view.setImageBitmap(bmp);
                        view.setTag(uriStr);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        row.post(() -> {
            try {
                int w = row.getWidth(), h = row.getHeight();
                if (w <= 0 || h <= 0) return;
                float d = row.getResources().getDisplayMetrics().density;
                int size = (int) (44 * d);
                view.measure(View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY));
                view.layout(0, 0, size, size);
                view.setTranslationX(Math.max(0f, w - size - 64 * d));
                view.setTranslationY(Math.max(0f, (h - size) / 2f));
            } catch (Throwable ignored) {
            }
        });
    }


    private static String conversationHex(Object feedRow) {
        if (feedRow == null) return null;
        try {
            Object feed = feedRow;
            try {
                feedRow.getClass().getMethod("getConversationId");
            } catch (NoSuchMethodException e) {
                Object ugm = field(feedRow, "a");
                if (ugm != null) feed = field(ugm, "a");
            }
            if (feed == null) return null;
            Object uuid = feed.getClass().getMethod("getConversationId").invoke(feed);
            if (uuid == null) return null;
            Object id = uuid.getClass().getMethod("getId").invoke(uuid);
            if (!(id instanceof byte[])) return null;
            byte[] b = (byte[]) id;
            StringBuilder sb = new StringBuilder(b.length * 2);
            for (byte x : b) sb.append(String.format(java.util.Locale.US, "%02x", x & 0xff));
            return sb.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void reserveBadgeSpace(ViewGroup row, boolean reserve) {
        try {
            if (row == null) return;
            if (!reserve) {
                int[] saved = badgeSpaces.remove(row);
                if (saved != null) {
                    row.setPadding(row.getPaddingLeft(), row.getPaddingTop(), row.getPaddingRight(), saved[0]);
                    ViewGroup.LayoutParams lp = row.getLayoutParams();
                    if (lp != null && saved[1] > 0) {
                        int extra = (int) (BADGE_EXTRA_DP * row.getResources().getDisplayMetrics().density);
                        if (lp.height == saved[1] + extra) {
                            lp.height = saved[1];
                            row.setLayoutParams(lp);
                        }
                    }
                }
                return;
            }
            int[] saved = badgeSpaces.get(row);
            if (saved == null) {
                ViewGroup.LayoutParams lp0 = row.getLayoutParams();
                saved = new int[]{row.getPaddingBottom(), lp0 == null ? 0 : lp0.height};
                badgeSpaces.put(row, saved);
            }
            ViewGroup.LayoutParams lp = row.getLayoutParams();
            if (row.getVisibility() != View.VISIBLE || lp == null || lp.height == 0) return;
            int extra = (int) (BADGE_EXTRA_DP * row.getResources().getDisplayMetrics().density);
            int targetPb = saved[0] + extra;
            if (row.getPaddingBottom() != targetPb) {
                row.setPadding(row.getPaddingLeft(), row.getPaddingTop(), row.getPaddingRight(), targetPb);
            }
            if (saved[1] > 0) {
                int targetH = saved[1] + extra;
                if (lp.height != targetH) {
                    lp.height = targetH;
                    row.setLayoutParams(lp);
                }
            } else if (saved[1] == ViewGroup.LayoutParams.MATCH_PARENT && row.getHeight() > 0) {
                int targetH = row.getHeight() + extra;
                if (lp.height != targetH) {
                    lp.height = targetH;
                    row.setLayoutParams(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyMessagePreview(final ViewGroup row, Object feedRow) {
        String conv = conversationHex(feedRow);
        String title = feedDisplayName(feedRow);
        if (title.isEmpty() && conv != null) {
            try { title = fr.josselinonduty.snapchat.tools.MessageVault.titleForConversationHex(conv); } catch (Throwable ignored) {}
        }
        boolean showPreview = Prefs.getBool(Prefs.FRIEND_FEED_PREVIEW, false);
        boolean showNote = fr.josselinonduty.snapchat.tools.ChatFeedTools.noteEnabled(conv, title, Prefs.getBool(Prefs.FRIEND_NOTES, false));
        boolean showIndicators = Prefs.getBool(Prefs.MESSAGE_INDICATORS, false);
        boolean showSnapGlobal = Prefs.getBool(Prefs.SNAP_PREVIEW, false);
        boolean showThumb = fr.josselinonduty.snapchat.tools.ChatFeedTools.thumbEnabled(conv, title, showSnapGlobal);
        boolean show = showPreview || showNote || showIndicators || showSnapGlobal || showThumb;
        TextView badge = previewBadges.get(row);
        if (!show) {
            if (badge != null) {
                try { row.getOverlay().remove(badge); } catch (Throwable ignored) {}
                previewBadges.remove(row);
            }
            reserveBadgeSpace(row, false);
            applySnapThumbnail(row, false);
            return;
        }
        boolean wantPreview = showPreview || showSnapGlobal || showThumb;
        String preview = wantPreview ? fr.josselinonduty.snapchat.tools.MessageVault.latestPreview(conv) : "";
        if (showSnapGlobal || showThumb) {
            boolean isSnap = preview != null && (preview.contains("\uD83D\uDCF7") || preview.contains("\u26A1") || preview.contains("\uD83C\uDF10"));
            applySnapThumbnail(row, showThumb && isSnap);
        }
        String note = "";
        if (showNote) {
            note = fr.josselinonduty.snapchat.tools.FriendNotesDialog.noteFor(conv, title);
        }

        String indicators = showIndicators ? fr.josselinonduty.snapchat.tools.MessageVault.latestIndicators(conv) : "";
        String text;
        if (!note.isEmpty()) {
            text = "\uD83D\uDCDD " + note + (preview == null || preview.isEmpty() ? "" : " \u00B7 " + preview);
        } else {
            text = preview == null ? "" : preview;
        }
        if (!indicators.isEmpty()) {
            text = (text.isEmpty() ? "" : indicators + " \u00B7 ") + text;
            if (text.isEmpty()) text = indicators;
        }
        try {
            text = fr.josselinonduty.snapchat.tools.MessageTools.maskPreview(text);
        } catch (Throwable ignored) {
        }
        if (text.trim().isEmpty()) {
            if (badge != null) {
                try { row.getOverlay().remove(badge); } catch (Throwable ignored) {}
                previewBadges.remove(row);
            }
            reserveBadgeSpace(row, false);
            return;
        }
        reserveBadgeSpace(row, true);
        if (badge == null) {
            Context c = row.getContext();
            float d = c.getResources().getDisplayMetrics().density;
            badge = new TextView(c);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            badge.setTextColor(0xFFBFC4D6);
            badge.setSingleLine(true);
            badge.setEllipsize(android.text.TextUtils.TruncateAt.END);
            badge.setPadding((int) (6 * d), (int) (1 * d), (int) (6 * d), (int) (1 * d));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(7 * d);
            bg.setColor(0x990B0D13);
            badge.setBackground(bg);
            try { row.getOverlay().add(badge); } catch (Throwable ignored) { return; }
            previewBadges.put(row, badge);
        }
        final TextView b = badge;
        final String previewText = text;
        b.setText(previewText);
        b.setContentDescription(Loc.t("Preview: ") + previewText);
        final Runnable place = new Runnable() {
            @Override
            public void run() {
                try {
                    int w = row.getWidth();
                    int h = row.getHeight();
                    if (w <= 0 || h <= 0) {
                        row.postDelayed(this, 80L);
                        return;
                    }
                    int spec = View.MeasureSpec.makeMeasureSpec(Math.max(1, w - (int) (76 * row.getResources().getDisplayMetrics().density)), View.MeasureSpec.AT_MOST);
                    int hspec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
                    b.measure(spec, hspec);
                    int bw = b.getMeasuredWidth();
                    int bh = b.getMeasuredHeight();
                    b.layout(0, 0, bw, bh);
                    float d = row.getResources().getDisplayMetrics().density;
                    b.setTranslationX(60 * d);
                    b.setTranslationY(Math.max(0f, h - bh - 4 * d));
                } catch (Throwable ignored) {
                }
            }
        };
        row.post(place);
    }

    private static final Map<View, Integer> originalHeights = new WeakHashMap<>();

    static void apply(View itemRoot, Object feedRow) {
        if (itemRoot == null) return;
        String conv = conversationHex(feedRow);
        String title = feedDisplayName(feedRow);
        if (title.isEmpty() && conv != null) {
            try { title = fr.josselinonduty.snapchat.tools.MessageVault.titleForConversationHex(conv); } catch (Throwable ignored) {}
        }
        boolean hide = isHidden(feedRow) || fr.josselinonduty.snapchat.tools.ChatFeedTools.hiddenByFavouriteFilter(conv, title);
        ViewGroup.LayoutParams lp = itemRoot.getLayoutParams();
        if (lp != null) {
            if (!originalHeights.containsKey(itemRoot) && itemRoot.getVisibility() != View.GONE) {
                originalHeights.put(itemRoot, lp.height);
            }
            Integer original = originalHeights.get(itemRoot);
            int targetHeight = hide ? 0 : (original == null ? lp.height : original);
            if (lp.height != targetHeight) {
                lp.height = targetHeight;
                itemRoot.setLayoutParams(lp);
            }
        }
        itemRoot.setVisibility(hide ? View.GONE : View.VISIBLE);
        applyStealthBadge(itemRoot);
        applyTextDensity(itemRoot, conv, title);
    }

    private static final Map<TextView, Float> originalTextSizes = new WeakHashMap<>();

    /** CC07: scale row text by the per-chat density override, restoring the original size on default. */
    private static void applyTextDensity(View root, String conv, String title) {
        try {
            float scale = fr.josselinonduty.snapchat.tools.ChatFeedTools.densityScale(conv, title);
            scaleTextSizes(root, scale, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void scaleTextSizes(View v, float scale, int depth) {
        if (v == null || depth > 6) return;
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            Float orig = originalTextSizes.get(tv);
            if (orig == null) {
                orig = tv.getTextSize();
                originalTextSizes.put(tv, orig);
            }
            float target = orig * scale;
            if (Math.abs(tv.getTextSize() - target) > 0.5f) {
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, target);
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 60);
            for (int i = 0; i < n; i++) scaleTextSizes(g.getChildAt(i), scale, depth + 1);
        }
    }

    private static final Map<View, TextView> stealthBadges = new WeakHashMap<>();

    /** Stealth mode indicator: small ghost pill drawn in the row overlay while stealth is active. */
    private static void applyStealthBadge(View itemRoot) {
        if (!(itemRoot instanceof ViewGroup)) return;
        final ViewGroup group = (ViewGroup) itemRoot;
        boolean show = Prefs.getBool(Prefs.STEALTH_INDICATOR, false) && Prefs.isStealth();
        TextView badge = stealthBadges.get(group);
        if (!show) {
            if (badge != null) {
                try {
                    group.getOverlay().remove(badge);
                } catch (Throwable ignored) {
                }
                stealthBadges.remove(group);
            }
            return;
        }
        if (badge == null) {
            Context c = group.getContext();
            float d = c.getResources().getDisplayMetrics().density;
            badge = new TextView(c);
            badge.setText(Loc.t("\uD83D\uDC7B STEALTH"));
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
            badge.setTextColor(0xFFFFFFFF);
            badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            badge.setSingleLine(true);
            badge.setPadding((int) (5 * d), (int) (2 * d), (int) (5 * d), (int) (2 * d));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(9 * d);
            bg.setColor(0xCC1A0D18);
            bg.setStroke(Math.max(1, (int) d), 0xFFFF299B);
            badge.setBackground(bg);
            badge.setContentDescription(Loc.t("Stealth mode active"));
            try {
                group.getOverlay().add(badge);
            } catch (Throwable ignored) {
                return;
            }
            stealthBadges.put(group, badge);
        }
        final TextView b = badge;
        final Runnable place = new Runnable() {
            @Override
            public void run() {
                try {
                    int w = group.getWidth();
                    if (w <= 0) {
                        group.postDelayed(this, 80L);
                        return;
                    }
                    int spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
                    b.measure(spec, spec);
                    int bw = b.getMeasuredWidth();
                    int bh = b.getMeasuredHeight();
                    b.layout(0, 0, bw, bh);
                    float d = group.getResources().getDisplayMetrics().density;
                    b.setTranslationX(Math.max(0f, w - bw - 6 * d));
                    b.setTranslationY(4 * d);
                } catch (Throwable ignored) {
                }
            }
        };
        group.post(place);
    }
}
