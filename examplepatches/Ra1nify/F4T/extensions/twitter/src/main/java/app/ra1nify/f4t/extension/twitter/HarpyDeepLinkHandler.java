package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Parcelable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Handles incoming intents, share actions, call links, and X URL routing. */
final class HarpyDeepLinkHandler {

    static final String EXTRA_DEEPLINK_CONSUMED = "f4t_deeplink_consumed";
    static final String EXTRA_HOST_DEEP_LINK_INTENT = "com.x.deeplink.EXTRA_DEEP_LINK_INTENT";

    interface Host {
        boolean showsLoginOverlay();

        HarpyTheme getTheme();

        int getTransientTopInsetPx();

        View getRootView();

        void openTransient(HarpyPage page);

        void showTimeline();

        void showSearch();

        void showCommunities();

        void showMentions();

        void showMessages();

        void clearTransientsAndShowMessages();

        void openTweetDetail(TweetModel model);

        void openRetweeters(TweetModel model);

        void openLikers(TweetModel model);

        void openAuthor(TweetModel seed);

        void openAuthorWithTab(TweetModel seed, int tabId);

        void openUserFollowing(String handle);

        void openUserFollowers(String handle);

        void openUserLists(String handle);

        void openListById(String listId);

        void openCommunityById(String communityId);

        void openArticle(String articleId);

        void openExplorePage(String tab);

        void openComposeWithText(String text, long replyToTweetId,
                                 String replyAuthorHandle, String replyAuthorName);

        void openComposer();

        void openSettings();

        void openTweetSearch(String query);

        void openUserSearch(String query);

        void openErrorPage(String detail, String fallbackUrl);

        void openConversation(MessagesModel.Conversation conv);

        TweetModel findTweetById(long tweetId);

        HarpyPage createWebviewPage(String url);

        HarpyPage createComposePage();

        HarpyPage createTweetSearchPage(String query, String suffix, boolean showTabs);

        HarpyPage createListShowPage();

        HarpyPage createBookmarksPage();
    }

    private final Activity activity;
    private final Host host;

    HarpyDeepLinkHandler(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    @SuppressWarnings("deprecation")
    Intent unwrapIncomingIntent(Intent raw) {
        if (raw == null) return null;
        if ((raw.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) {
            return null;
        }
        try {
            Intent nested;
            if (Build.VERSION.SDK_INT >= 33) {
                nested = raw.getParcelableExtra(EXTRA_HOST_DEEP_LINK_INTENT, Intent.class);
            } else {
                Parcelable extra = raw.getParcelableExtra(EXTRA_HOST_DEEP_LINK_INTENT);
                nested = extra instanceof Intent ? (Intent) extra : null;
            }
            if (nested != null) return nested;
        } catch (Throwable ignored) {
        }
        try {
            ClipData clip = raw.getClipData();
            if (clip != null && clip.getItemCount() > 0) {
                Intent clipIntent = clip.getItemAt(0).getIntent();
                if (clipIntent != null) return clipIntent;
            }
        } catch (Throwable ignored) {
        }
        return raw;
    }

    void routeLaunchDeepLink(Intent intent) {
        if (intent == null) return;
        if ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return;
        if (intent.getBooleanExtra(EXTRA_DEEPLINK_CONSUMED, false)) return;
        if (host.showsLoginOverlay()) return;
        Intent effective = unwrapIncomingIntent(intent);
        if (effective == null) return;
        String action = effective.getAction();
        View rootView = host.getRootView();
        if (rootView == null) return;
        if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action)) {
            intent.putExtra(EXTRA_DEEPLINK_CONSUMED, true);
            ComponentName comp = intent.getComponent();
            if (comp == null) comp = effective.getComponent();
            final boolean shareToDm = comp != null && comp.getClassName() != null
                    && comp.getClassName().toLowerCase(Locale.ROOT).contains("xchat");
            final String trimmedText = extractSharedText(effective);
            final List<Uri> sharedUris = extractSharedMediaUris(effective);
            if (!trimmedText.isEmpty() || !sharedUris.isEmpty()) {
                rootView.post(new Runnable() {
                    @Override
                    public void run() {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        if (shareToDm) {
                            showShareToDmDialog(trimmedText, sharedUris);
                            return;
                        }
                        ComposePage cp = (ComposePage) host.createComposePage();
                        if (!trimmedText.isEmpty()) {
                            cp.applyExternalDraft(trimmedText, 0L, "", "");
                        }
                        if (!sharedUris.isEmpty()) {
                            cp.addSharedMediaUris(sharedUris);
                        }
                        host.openTransient(cp);
                    }
                });
            }
            return;
        }
        if (!Intent.ACTION_VIEW.equals(action) || effective.getData() == null) {
            return;
        }
        final String url = effective.getDataString();
        if (url == null || url.isEmpty()) return;
        intent.putExtra(EXTRA_DEEPLINK_CONSUMED, true);
        rootView.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (!openXUrlInternally(url)) {
                    Uri parsed = null;
                    try {
                        parsed = Uri.parse(url);
                    } catch (Throwable ignored) {
                    }
                    String sch = parsed != null ? parsed.getScheme() : null;
                    if ("http".equalsIgnoreCase(sch) || "https".equalsIgnoreCase(sch)) {
                        host.openTransient(host.createWebviewPage(url));
                    }
                }
            }
        });
    }

    @SuppressWarnings("deprecation")
    List<Uri> extractSharedMediaUris(Intent intent) {
        LinkedHashSet<Uri> result = new LinkedHashSet<Uri>();
        if (intent == null) return new ArrayList<Uri>();
        String action = intent.getAction();
        try {
            if (Intent.ACTION_SEND.equals(action)) {
                Uri uri;
                if (Build.VERSION.SDK_INT >= 33) {
                    uri = intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri.class);
                } else {
                    Parcelable extra = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                    uri = extra instanceof Uri ? (Uri) extra : null;
                }
                if (uri != null) {
                    result.add(uri);
                }
            } else if (Intent.ACTION_SEND_MULTIPLE.equals(action)) {
                if (Build.VERSION.SDK_INT >= 33) {
                    ArrayList<Uri> list = intent.getParcelableArrayListExtra(
                            Intent.EXTRA_STREAM, Uri.class);
                    if (list != null) {
                        for (int i = 0; i < list.size(); i++) {
                            Uri uri = list.get(i);
                            if (uri != null) result.add(uri);
                        }
                    }
                } else {
                    ArrayList<Parcelable> raw =
                            intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                    if (raw != null) {
                        for (int i = 0; i < raw.size(); i++) {
                            Parcelable extra = raw.get(i);
                            if (extra instanceof Uri) {
                                result.add((Uri) extra);
                            }
                        }
                    }
                }
            }
            ClipData clip = intent.getClipData();
            if (clip != null) {
                for (int i = 0; i < clip.getItemCount(); i++) {
                    ClipData.Item item = clip.getItemAt(i);
                    if (item != null && item.getUri() != null) {
                        result.add(item.getUri());
                    }
                }
            }
        } catch (Throwable ignored) {
            // Ignore malformed share payloads.
        }
        return new ArrayList<Uri>(result);
    }

    String extractSharedText(Intent intent) {
        if (intent == null) return "";
        String text = "";
        String subject = "";
        try {
            CharSequence extraText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extraText != null) text = extraText.toString().trim();
            if (text.isEmpty()) {
                ClipData clip = intent.getClipData();
                if (clip != null) {
                    for (int i = 0; i < clip.getItemCount(); i++) {
                        ClipData.Item item = clip.getItemAt(i);
                        if (item != null && item.getUri() == null) {
                            CharSequence ct = item.getText();
                            if (ct == null) ct = item.coerceToText(activity);
                            if (ct != null) {
                                String s = ct.toString().trim();
                                if (!s.isEmpty()) {
                                    text = s;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            CharSequence extraSubject = intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT);
            if (extraSubject != null) subject = extraSubject.toString().trim();
        } catch (Throwable ignored) {
        }
        if (!subject.isEmpty() && !text.isEmpty() && !text.contains(subject)) {
            return subject + "\n" + text;
        }
        return !text.isEmpty() ? text : subject;
    }

    private String resolveSharedMime(Uri uri) {
        if (uri == null) return "application/octet-stream";
        try {
            String mime = activity.getContentResolver().getType(uri);
            if (mime != null && !mime.trim().isEmpty()) return mime.trim();
        } catch (Throwable ignored) {
        }
        String path = uri.toString().toLowerCase(Locale.ROOT);
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".webp")) return "image/webp";
        if (path.endsWith(".gif")) return "image/gif";
        if (path.endsWith(".mp4") || path.endsWith(".mov")) return "video/mp4";
        if (path.endsWith(".m4a") || path.endsWith(".mp3") || path.endsWith(".aac")) {
            return "audio/mp4";
        }
        if (path.endsWith(".pdf")) return "application/pdf";
        return "application/octet-stream";
    }

    private void showShareToDmDialog(final String text, final List<Uri> mediaUris) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        final HarpyTheme theme = host.getTheme();
        if (!HarpyBackend.isInstalled()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("chat.send_failed", "failed to send message"), true);
            return;
        }
        final int maxTargets = 5;
        List<MessagesModel.Conversation> convs = HarpyBackend.get().dm().getConversations();
        if (convs == null || convs.isEmpty()) {
            HarpyBackend.get().dm().refresh(activity);
        }

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        StringBuilder previewSb = new StringBuilder();
        if (mediaUris != null && !mediaUris.isEmpty()) {
            previewSb.append(HarpyI18n.tf("share.media_count",
                    "%d attachment(s)", Integer.valueOf(mediaUris.size())));
        }
        if (text != null && !text.isEmpty()) {
            if (previewSb.length() > 0) previewSb.append(" · ");
            String snippet = text.replace('\n', ' ');
            if (snippet.length() > 80) snippet = snippet.substring(0, 80) + "...";
            previewSb.append(snippet);
        }
        if (previewSb.length() > 0) {
            TextView previewTv = new TextView(activity);
            previewTv.setText(previewSb.toString());
            previewTv.setTextSize(12.5f);
            previewTv.setTypeface(Fonts.openSans(activity, false));
            previewTv.setTextColor(theme.text);
            previewTv.setMaxLines(2);
            previewTv.setEllipsize(TextUtils.TruncateAt.END);
            int padH = HarpySpacing.dp(activity, 10);
            int padV = HarpySpacing.dp(activity, 8);
            previewTv.setPadding(padH, padV, padH, padV);
            GradientDrawable pbg = new GradientDrawable();
            pbg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x16));
            pbg.setCornerRadius(HarpySpacing.dp(activity, 10));
            previewTv.setBackground(pbg);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
            plp.bottomMargin = HarpySpacing.dp(activity, 8);
            container.addView(previewTv, plp);
        }

        final TextView counterTv = new TextView(activity);
        counterTv.setTextSize(12);
        counterTv.setTypeface(Fonts.openSans(activity, true));
        counterTv.setTextColor(theme.subtext);
        counterTv.setPadding(HarpySpacing.dp(activity, 4), HarpySpacing.dp(activity, 2),
                HarpySpacing.dp(activity, 4), HarpySpacing.dp(activity, 8));
        counterTv.setText(HarpyI18n.tf("dm.forward_selected_count",
                "selected: %d / %d", Integer.valueOf(0), Integer.valueOf(maxTargets)));
        container.addView(counterTv);

        LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        final LinkedHashSet<String> selectedIds = new LinkedHashSet<String>();
        int count = 0;
        if (convs != null) {
            for (int i = 0; i < convs.size(); i++) {
                final MessagesModel.Conversation target = convs.get(i);
                if (target == null || target.conversationId == null
                        || target.conversationId.isEmpty()) continue;
                final String targetId = target.conversationId;
                final String title = target.title != null && !target.title.isEmpty()
                        ? target.title : targetId;
                final String sub = target.isGroup
                        ? HarpyI18n.t("dm.group_chat", "group chat")
                        : (target.handle != null && !target.handle.isEmpty()
                                ? "@" + target.handle : "");

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                int rPad = HarpySpacing.dp(activity, 10);
                row.setPadding(rPad, rPad, rPad, rPad);
                row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));

                LinearLayout texts = new LinearLayout(activity);
                texts.setOrientation(LinearLayout.VERTICAL);
                TextView titleTv = new TextView(activity);
                titleTv.setText(title);
                titleTv.setTextSize(14 + theme.fontDelta);
                titleTv.setTypeface(Fonts.openSans(activity, false));
                titleTv.setTextColor(theme.text);
                titleTv.setSingleLine(true);
                titleTv.setEllipsize(TextUtils.TruncateAt.END);
                texts.addView(titleTv);
                if (!sub.isEmpty()) {
                    TextView subTv = new TextView(activity);
                    subTv.setText(sub);
                    subTv.setTextSize(11.5f);
                    subTv.setTypeface(Fonts.openSans(activity, false));
                    subTv.setTextColor(theme.subtext);
                    subTv.setSingleLine(true);
                    texts.addView(subTv);
                }
                row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

                final FrameLayout checkWrap = new FrameLayout(activity);
                final GradientDrawable uncheckedBg = new GradientDrawable();
                uncheckedBg.setShape(GradientDrawable.OVAL);
                uncheckedBg.setColor(Color.TRANSPARENT);
                uncheckedBg.setStroke(Math.max(1, HarpySpacing.dp(activity, 1.5f)),
                        HarpyTheme.withAlpha(theme.subtext, 0x88));
                final GradientDrawable checkedBg = new GradientDrawable();
                checkedBg.setShape(GradientDrawable.OVAL);
                checkedBg.setColor(theme.primary);
                final ImageView checkIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CHECK,
                        HarpySpacing.dp(activity, 14), theme.onPrimary);
                checkIcon.setVisibility(View.GONE);
                checkWrap.setBackground(uncheckedBg);
                checkWrap.addView(checkIcon, new FrameLayout.LayoutParams(
                        HarpySpacing.dp(activity, 14),
                        HarpySpacing.dp(activity, 14), Gravity.CENTER));
                LinearLayout.LayoutParams cwp = new LinearLayout.LayoutParams(
                        HarpySpacing.dp(activity, 22), HarpySpacing.dp(activity, 22));
                cwp.leftMargin = HarpySpacing.dp(activity, 10);
                row.addView(checkWrap, cwp);

                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (selectedIds.contains(targetId)) {
                            selectedIds.remove(targetId);
                            checkWrap.setBackground(uncheckedBg);
                            checkIcon.setVisibility(View.GONE);
                        } else {
                            if (selectedIds.size() >= maxTargets) {
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.tf("dm.forward_max_reached",
                                                "you can forward to up to %d conversations",
                                                Integer.valueOf(maxTargets)), true);
                                return;
                            }
                            selectedIds.add(targetId);
                            checkWrap.setBackground(checkedBg);
                            checkIcon.setVisibility(View.VISIBLE);
                        }
                        counterTv.setText(HarpyI18n.tf("dm.forward_selected_count",
                                "selected: %d / %d",
                                Integer.valueOf(selectedIds.size()),
                                Integer.valueOf(maxTargets)));
                    }
                });
                listBox.addView(row, new LinearLayout.LayoutParams(-1, -2));
                count++;
            }
        }
        if (count == 0) {
            TextView emptyTv = new TextView(activity);
            emptyTv.setText(HarpyI18n.t("action.dm_empty", "no recent conversations"));
            emptyTv.setTextSize(13.5f);
            emptyTv.setTypeface(Fonts.openSans(activity, false));
            emptyTv.setTextColor(theme.subtext);
            int ePad = HarpySpacing.dp(activity, 12);
            emptyTv.setPadding(ePad, ePad, ePad, ePad);
            listBox.addView(emptyTv);
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(listBox, new ScrollView.LayoutParams(-1, -2));
        int maxH = Math.min(HarpySpacing.dp(activity, 320),
                Math.max(HarpySpacing.dp(activity, 96), count * HarpySpacing.dp(activity, 58)));
        container.addView(scroll, new LinearLayout.LayoutParams(-1, maxH));

        HarpyDialog.Builder builder = new HarpyDialog.Builder(activity, theme)
                .tag("f4t_share_to_dm_dialog")
                .title(HarpyI18n.t("share.to_dm_title", "share to messages"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null);
        if (count > 0) {
            builder.positiveButton(HarpyI18n.t("share.send_to_dm", "send"), false,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (selectedIds.isEmpty()) {
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("dm.forward_select_one",
                                                "select at least one conversation"), true);
                                return;
                            }
                            dispatchShareToDmTargets(
                                    new ArrayList<String>(selectedIds), text, mediaUris);
                        }
                    });
        } else {
            builder.positiveButton(HarpyI18n.t("drawer.messages", "messages"), false,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.clearTransientsAndShowMessages();
                        }
                    });
        }
        builder.show();
    }

    private void dispatchShareToDmTargets(final List<String> targets,
                                          final String text,
                                          final List<Uri> mediaUris) {
        final HarpyTheme theme = host.getTheme();
        final int targetCount = targets.size();
        final boolean hasMedia = mediaUris != null && !mediaUris.isEmpty();
        final int totalOps = hasMedia ? (targetCount * mediaUris.size()) : targetCount;
        final AtomicInteger remaining = new AtomicInteger(totalOps);
        final AtomicInteger okOps = new AtomicInteger(0);
        final BackendTypes.Callback<Boolean> cb = new BackendTypes.Callback<Boolean>() {
            private void finishOne(boolean ok) {
                if (ok) okOps.incrementAndGet();
                if (remaining.decrementAndGet() == 0) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            if (okOps.get() > 0) {
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.tf("dm.forwarded_count",
                                                "forwarded to %d conversation(s)",
                                                Integer.valueOf(targetCount)), false);
                                HarpyBackend.get().dm().refresh(activity);
                            } else {
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("chat.send_failed",
                                                "failed to send message"), true);
                            }
                        }
                    });
                }
            }

            @Override
            public void onSuccess(Boolean ok) {
                finishOne(Boolean.TRUE.equals(ok) || ok == null);
            }

            @Override
            public void onError(BackendTypes.Error err) {
                finishOne(false);
            }
        };
        for (int t = 0; t < targetCount; t++) {
            String targetId = targets.get(t);
            if (hasMedia) {
                for (int m = 0; m < mediaUris.size(); m++) {
                    Uri uri = mediaUris.get(m);
                    String mime = resolveSharedMime(uri);
                    String caption = (m == 0 && text != null) ? text : "";
                    HarpyBackend.get().dm().sendMedia(
                            activity, targetId, uri, mime, caption, cb);
                }
            } else if (text != null && !text.isEmpty()) {
                HarpyBackend.get().dm().sendText(targetId, text, cb);
            }
        }
    }

    /** Grok has no surface in Harpy; its links (and the standalone app's) land here. */
    private boolean isGrokLink(Uri uri) {
        if (uri == null) return false;
        String hostName = uri.getHost();
        if (hostName != null) {
            String lowerHost = hostName.toLowerCase(Locale.ROOT);
            if ("grok.com".equals(lowerHost) || lowerHost.endsWith(".grok.com")) {
                return true;
            }
        }
        List<String> segs = uri.getPathSegments();
        if (segs == null || segs.isEmpty()) return false;
        if ("grok".equalsIgnoreCase(segs.get(0))) return true;
        return segs.size() >= 2 && "i".equalsIgnoreCase(segs.get(0))
                && "grok".equalsIgnoreCase(segs.get(1));
    }

    private void showGrokStoreDialog() {
        new HarpyDialog.Builder(activity, host.getTheme())
                .title(HarpyI18n.t("grok.removed_title", "Grok is a separate app"))
                .message(HarpyI18n.t("grok.removed_desc",
                        "Grok is no longer part of X. Install the standalone Grok app to use it."))
                .positiveButton(HarpyI18n.t("grok.get_app", "Get the Grok app"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                openGrokStore();
                            }
                        })
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
    }

    private void openGrokStore() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=ai.x.grok"));
            activity.startActivity(intent);
        } catch (Throwable ignored) {
            NavIntents.openUrl(activity,
                    "https://play.google.com/store/apps/details?id=ai.x.grok");
        }
    }

    static String normalizeCallLinkUrl(String rawUrl) {
        if (rawUrl == null) return null;
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return null;
        String candidate = trimmed.contains("://") ? trimmed : "https://" + trimmed;
        Uri uri;
        try {
            uri = Uri.parse(candidate);
        } catch (Throwable ignored) {
            return null;
        }
        String scheme = uri.getScheme();
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
            return null;
        }
        String hostName = uri.getHost();
        if (hostName == null) return null;
        String lowerHost = hostName.toLowerCase(Locale.ROOT);
        List<String> segs = uri.getPathSegments();
        if (segs == null || segs.isEmpty()) return null;
        String slug = null;
        if (("call.x.com".equals(lowerHost) || "www.call.x.com".equals(lowerHost))
                && segs.size() == 1) {
            slug = segs.get(0);
        } else if ("x.com".equals(lowerHost) || "www.x.com".equals(lowerHost)
                || "mobile.x.com".equals(lowerHost) || "m.x.com".equals(lowerHost)
                || "twitter.com".equals(lowerHost) || "www.twitter.com".equals(lowerHost)
                || "mobile.twitter.com".equals(lowerHost) || "m.twitter.com".equals(lowerHost)
                || "chat.x.com".equals(lowerHost)) {
            if (segs.size() == 2 && "call".equalsIgnoreCase(segs.get(0))) {
                slug = segs.get(1);
            } else if (segs.size() == 3 && "i".equalsIgnoreCase(segs.get(0))
                    && "call".equalsIgnoreCase(segs.get(1))) {
                slug = segs.get(2);
            }
        }
        if (slug == null || slug.isEmpty()) return null;
        String lowerSlug = slug.toLowerCase(Locale.ROOT);
        if ("new".equals(lowerSlug) || "link-device".equals(lowerSlug)
                || "book".equals(lowerSlug)) {
            return null;
        }
        for (int i = 0; i < slug.length(); i++) {
            char c = slug.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_';
            if (!ok) return null;
        }
        return "https://call.x.com/" + slug;
    }

    boolean openXUrlInternally(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        Uri uri;
        try {
            uri = Uri.parse(rawUrl);
        } catch (Throwable ignored) {
            return false;
        }
        if (isGrokLink(uri)) {
            showGrokStoreDialog();
            return true;
        }
        String scheme = uri.getScheme();
        if ("twitter".equalsIgnoreCase(scheme) || "x".equalsIgnoreCase(scheme)) {
            return openCustomSchemeUrl(uri);
        }
        final String callLinkUrl = normalizeCallLinkUrl(rawUrl);
        if (callLinkUrl != null && HarpyBackend.isInstalled()) {
            HarpyBackend.get().dm().joinCallLink(callLinkUrl,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean ok) {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            HarpyToast.show(activity, host.getTheme(),
                                    HarpyI18n.t("chat.call_joining", "joining call..."),
                                    false);
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            String msg = err != null && err.message != null
                                    && "calling_navigator_unavailable".equals(err.message)
                                    ? HarpyI18n.t("chat.call_unavailable",
                                            "calling unavailable — open in X to place a call")
                                    : HarpyI18n.t("chat.join_call_failed",
                                            "unable to join call link");
                            HarpyToast.show(activity, host.getTheme(), msg, true);
                        }
                    });
            return true;
        }
        String hostName = uri.getHost();
        if (hostName == null) return false;
        String lowerHost = hostName.toLowerCase(Locale.ROOT);
        if (!"x.com".equals(lowerHost) && !"www.x.com".equals(lowerHost)
                && !"mobile.x.com".equals(lowerHost) && !"m.x.com".equals(lowerHost)
                && !"twitter.com".equals(lowerHost) && !"www.twitter.com".equals(lowerHost)
                && !"mobile.twitter.com".equals(lowerHost) && !"m.twitter.com".equals(lowerHost)) {
            return false;
        }
        List<String> segs = uri.getPathSegments();
        if (segs == null || segs.isEmpty()) {
            host.showTimeline();
            return true;
        }
        if (MessagesPage.parseInviteLink(rawUrl) != null) {
            MessagesPage.showJoinInviteDialog(activity, host.getTheme(), rawUrl,
                    new MessagesPage.JoinInviteCallback() {
                        @Override
                        public void onJoined(MessagesModel.Conversation conv) {
                            if (conv != null && !activity.isFinishing()
                                    && !activity.isDestroyed()) {
                                host.openConversation(conv);
                            }
                        }
                    });
            return true;
        }

        // Tweet status URL: /<user>/status/<id>, /<user>/statuses/<id>, or /i/status/<id>
        for (int i = 0; i < segs.size() - 1; i++) {
            String seg = segs.get(i);
            if ("status".equalsIgnoreCase(seg) || "statuses".equalsIgnoreCase(seg)) {
                try {
                    final long tweetId = Long.parseLong(segs.get(i + 1));
                    if (tweetId > 0) {
                        TweetModel found = host.findTweetById(tweetId);
                        if (found == null) {
                            found = new TweetModel();
                            found.tweetId = tweetId;
                            if (i > 0 && !"i".equals(segs.get(0))) {
                                found.authorHandle = stripAt(segs.get(0));
                            }
                        }
                        if (i + 2 < segs.size()
                                && "retweets".equalsIgnoreCase(segs.get(i + 2))) {
                            host.openRetweeters(found);
                            return true;
                        }
                        if (i + 2 < segs.size()
                                && "likes".equalsIgnoreCase(segs.get(i + 2))) {
                            host.openLikers(found);
                            return true;
                        }
                        host.openTweetDetail(found);
                        return true;
                    }
                } catch (NumberFormatException ignored) {
                    host.openErrorPage(null, rawUrl);
                    return true;
                }
                host.openErrorPage(null, rawUrl);
                return true;
            }
        }

        String first = segs.get(0).toLowerCase(Locale.ROOT);
        if ("hashtag".equals(first) && segs.size() >= 2) {
            host.openTweetSearch("#" + segs.get(1));
            return true;
        }
        if ("search".equals(first)) {
            String q = uri.getQueryParameter("q");
            String f = uri.getQueryParameter("f");
            if (q != null && !q.isEmpty()) {
                if ("user".equals(f)) {
                    host.openUserSearch(q);
                } else {
                    String suffix = "live".equals(f) ? "&f=live" : "";
                    host.openTransient(host.createTweetSearchPage(q, suffix, true));
                }
                return true;
            }
            host.showSearch();
            return true;
        }
        if ("lists".equals(first) || ("i".equals(first) && segs.size() >= 2
                && "lists".equals(segs.get(1)))) {
            String listId = null;
            if ("lists".equals(first) && segs.size() >= 2) listId = segs.get(1);
            if ("i".equals(first) && segs.size() >= 3) listId = segs.get(2);
            if (listId != null && !listId.isEmpty()) {
                host.openListById(listId);
            } else {
                host.openTransient(host.createListShowPage());
            }
            return true;
        }
        if ("i".equals(first) && segs.size() >= 3 && "article".equals(segs.get(1))) {
            host.openArticle(segs.get(2));
            return true;
        }
        if ("i".equals(first) && segs.size() >= 2 && "communities".equals(segs.get(1))) {
            if (segs.size() >= 3 && !segs.get(2).isEmpty()
                    && !"explore".equalsIgnoreCase(segs.get(2))) {
                host.openCommunityById(segs.get(2));
            } else {
                host.showCommunities();
            }
            return true;
        }
        if ("i".equals(first) && segs.size() >= 2 && "bookmarks".equals(segs.get(1))) {
            host.openTransient(host.createBookmarksPage());
            return true;
        }
        if ("home".equals(first)) {
            host.showTimeline();
            return true;
        }
        if ("intent".equals(first) && segs.size() >= 2) {
            String intentKind = segs.get(1).toLowerCase(Locale.ROOT);
            String screenName = uri.getQueryParameter("screen_name");
            if (screenName != null && screenName.isEmpty()) screenName = null;
            if ("user".equals(intentKind) || "follow".equals(intentKind)) {
                if (screenName != null) {
                    TweetModel seed = new TweetModel();
                    seed.authorHandle = stripAt(screenName);
                    host.openAuthor(seed);
                    return true;
                }
                return false;
            }
            if ("tweet".equals(intentKind) || "post".equals(intentKind)) {
                String idParam = uri.getQueryParameter("in_reply_to");
                if (idParam == null || idParam.isEmpty()) {
                    idParam = uri.getQueryParameter("tweet_id");
                }
                long intentTweetId = 0L;
                if (idParam != null && !idParam.isEmpty()) {
                    try {
                        intentTweetId = Long.parseLong(idParam);
                    } catch (NumberFormatException ignored) {
                    }
                }
                String prefill = buildShareIntentText(uri);
                if (!prefill.isEmpty()) {
                    host.openComposeWithText(prefill,
                            intentTweetId > 0L ? intentTweetId : 0L, "", "");
                    return true;
                }
                if (intentTweetId > 0L) {
                    TweetModel found = host.findTweetById(intentTweetId);
                    if (found == null) {
                        found = new TweetModel();
                        found.tweetId = intentTweetId;
                    }
                    host.openTweetDetail(found);
                    return true;
                }
                host.openComposer();
                return true;
            }
            return false;
        }
        if ("share".equals(first)) {
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                host.openComposeWithText(prefill, 0L, "", "");
            } else {
                host.openComposer();
            }
            return true;
        }
        if ("explore".equals(first)) {
            String tab = "";
            if (segs.size() >= 3 && "tabs".equalsIgnoreCase(segs.get(1))) {
                tab = segs.get(2);
            } else if (segs.size() >= 2) {
                tab = segs.get(1);
            }
            host.openExplorePage(tab);
            return true;
        }
        if ("notifications".equals(first)) {
            host.showMentions();
            return true;
        }
        if ("messages".equals(first)) {
            host.showMessages();
            return true;
        }
        if ("compose".equals(first)) {
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                host.openComposeWithText(prefill, 0L, "", "");
            } else {
                host.openComposer();
            }
            return true;
        }
        if ("settings".equals(first)) {
            if (segs.size() == 1) {
                host.openSettings();
                return true;
            }
            return false;
        }

        String handle = stripAt(segs.get(0));
        if (!handle.isEmpty() && !isReservedPathSegment(first)) {
            if (segs.size() >= 2 && "following".equals(segs.get(1))) {
                host.openUserFollowing(handle);
                return true;
            }
            if (segs.size() >= 2 && "followers".equals(segs.get(1))) {
                host.openUserFollowers(handle);
                return true;
            }
            if (segs.size() >= 2 && "media".equalsIgnoreCase(segs.get(1))) {
                TweetModel seed = new TweetModel();
                seed.authorHandle = handle;
                host.openAuthorWithTab(seed, UserProfilePage.TAB_MEDIA);
                return true;
            }
            if (segs.size() >= 2 && "likes".equalsIgnoreCase(segs.get(1))) {
                UserModel current = HarpyAccount.getCurrentUser();
                if (current != null && handle.equalsIgnoreCase(
                        current.screenName != null ? current.screenName : "")) {
                    host.openTransient(host.createBookmarksPage());
                } else {
                    TweetModel seed = new TweetModel();
                    seed.authorHandle = handle;
                    host.openAuthor(seed);
                }
                return true;
            }
            if (segs.size() >= 2 && "lists".equalsIgnoreCase(segs.get(1))) {
                if (segs.size() >= 3 && !segs.get(2).isEmpty()) {
                    host.openListById(segs.get(2));
                } else {
                    host.openUserLists(handle);
                }
                return true;
            }
            TweetModel seed = new TweetModel();
            seed.authorHandle = handle;
            host.openAuthor(seed);
            return true;
        }
        return false;
    }

    private boolean openCustomSchemeUrl(Uri uri) {
        if (uri == null) return false;
        String cmd = uri.getHost();
        List<String> segs = uri.getPathSegments();
        if (cmd == null || cmd.isEmpty()) {
            if (segs != null && !segs.isEmpty()) {
                cmd = segs.get(0);
            } else {
                host.showTimeline();
                return true;
            }
        }
        String lower = cmd.toLowerCase(Locale.ROOT);
        if ("status".equals(lower) || "tweet".equals(lower) || "post".equals(lower)) {
            String idStr = firstNonEmptyParam(uri, "status_id", "id", "tweet_id");
            if (idStr.isEmpty() && segs != null && !segs.isEmpty()) {
                idStr = segs.get(segs.size() - 1);
            }
            if (!idStr.isEmpty()) {
                try {
                    long tweetId = Long.parseLong(idStr);
                    if (tweetId > 0L) {
                        TweetModel found = host.findTweetById(tweetId);
                        if (found == null) {
                            found = new TweetModel();
                            found.tweetId = tweetId;
                        }
                        host.openTweetDetail(found);
                        return true;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                host.openComposeWithText(prefill, 0L, "", "");
                return true;
            }
            if ("post".equals(lower)) {
                host.openComposer();
                return true;
            }
            host.showTimeline();
            return true;
        }
        if ("explore".equals(lower)) {
            host.openExplorePage("");
            return true;
        }
        if ("user".equals(lower) || "profile".equals(lower)) {
            String handle = stripAt(firstNonEmptyParam(uri, "screen_name", "handle"));
            if (!handle.isEmpty()) {
                TweetModel seed = new TweetModel();
                seed.authorHandle = handle;
                host.openAuthor(seed);
                return true;
            }
            String userId = firstNonEmptyParam(uri, "user_id", "id");
            if (!userId.isEmpty()) {
                host.openTransient(host.createWebviewPage(
                        "https://x.com/i/user/" + Uri.encode(userId)));
                return true;
            }
            host.showTimeline();
            return true;
        }
        if ("hashtag".equals(lower)) {
            String tag = firstNonEmptyParam(uri, "tag");
            if (tag.isEmpty() && segs != null && !segs.isEmpty()) {
                tag = segs.get(0);
            }
            tag = tag.trim();
            if (tag.startsWith("#")) tag = tag.substring(1).trim();
            if (!tag.isEmpty()) {
                host.openTweetSearch("#" + tag);
            } else {
                host.showSearch();
            }
            return true;
        }
        if ("search".equals(lower)) {
            String q = firstNonEmptyParam(uri, "query", "q");
            if (!q.isEmpty()) {
                host.openTweetSearch(q);
            } else {
                host.showSearch();
            }
            return true;
        }
        if ("timeline".equals(lower) || "home".equals(lower) || "feed".equals(lower)) {
            host.showTimeline();
            return true;
        }
        if ("mentions".equals(lower) || "notifications".equals(lower) || "connect".equals(lower)) {
            host.showMentions();
            return true;
        }
        if ("messages".equals(lower) || "dm".equals(lower) || "direct_messages".equals(lower)) {
            host.showMessages();
            return true;
        }
        if ("compose".equals(lower) || "intent".equals(lower)) {
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                host.openComposeWithText(prefill, 0L, "", "");
            } else {
                host.openComposer();
            }
            return true;
        }
        if ("lists".equals(lower)) {
            String listId = firstNonEmptyParam(uri, "list_id", "id");
            if (!listId.isEmpty()) {
                host.openListById(listId);
            } else {
                host.openTransient(host.createListShowPage());
            }
            return true;
        }
        host.showTimeline();
        return true;
    }

    private static String firstNonEmptyParam(Uri uri, String... names) {
        if (uri == null || names == null) return "";
        for (int i = 0; i < names.length; i++) {
            String val = uri.getQueryParameter(names[i]);
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }
        return "";
    }

    private static String buildShareIntentText(Uri uri) {
        if (uri == null) return "";
        StringBuilder sb = new StringBuilder();
        String text = firstNonEmptyParam(uri, "text", "message");
        String url = firstNonEmptyParam(uri, "url");
        String hashtags = firstNonEmptyParam(uri, "hashtags");
        if (!text.isEmpty()) {
            sb.append(text);
        }
        if (!url.isEmpty()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(url);
        }
        if (!hashtags.isEmpty()) {
            String[] parts = hashtags.split(",");
            for (int i = 0; i < parts.length; i++) {
                String tag = parts[i] != null ? parts[i].trim() : "";
                if (tag.isEmpty()) continue;
                if (tag.startsWith("#")) tag = tag.substring(1).trim();
                if (tag.isEmpty()) continue;
                if (sb.length() > 0) sb.append(' ');
                sb.append('#').append(tag);
            }
        }
        return sb.toString().trim();
    }

    private static String stripAt(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        return t.startsWith("@") ? t.substring(1) : t;
    }

    private static boolean isReservedPathSegment(String lower) {
        return "home".equals(lower) || "i".equals(lower) || "intent".equals(lower)
                || "tos".equals(lower) || "privacy".equals(lower)
                || "login".equals(lower) || "signup".equals(lower)
                || "download".equals(lower) || "account".equals(lower);
    }
}
