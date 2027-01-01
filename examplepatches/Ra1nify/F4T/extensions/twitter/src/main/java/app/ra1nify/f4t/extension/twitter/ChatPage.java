package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/** DM conversation page with XChat sync, E2EE media, and message rendering. */
final class ChatPage implements HarpyPage {

    interface Host {
        void onChatBack();

        void openAuthor(TweetModel seed);

        void openTweetById(long tweetId);

        void openLink(String url);

        void openSafetyNumber(MessagesModel.Conversation conversation);

        default void openConversationInfo(MessagesModel.Conversation conversation) {
        }
    }

    private static final int REQUEST_PICK_DM_MEDIA = 4208;
    private static final int REQUEST_RECORD_AUDIO = 4209;
    private static final String ACTIONS_TAG = "f4t_chat_actions_sheet";
    private static final long GROUP_GAP_MS = 30 * 60_000L;
    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"']+");
    private static final Pattern STATUS_ID_PATTERN = Pattern.compile(
            "(?:twitter\\.com|x\\.com)/[^/\\s]+/status/(\\d+)");

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private MessagesModel.Conversation conversation;
    private HarpyTheme theme;
    private boolean destroyed;
    private Runnable inlineBackHandler;

    private final ExecutorService decodePool = Executors.newFixedThreadPool(2);
    private final Map<String, Bitmap> localBitmapCache = new HashMap<>();
    private final Set<String> resolvingMediaKeys = new HashSet<>();

    private Uri stagedMediaUri;
    private String stagedMediaMime = "";
    private String stagedMediaLabel = "";
    private boolean sending;
    private boolean loadingOlderHistory;
    private boolean hasOlderHistory = true;
    private final java.util.Map<Long, TweetModel> sharedPostCache = new java.util.HashMap<>();
    private final java.util.Set<Long> sharedPostLoading = new java.util.HashSet<>();

    private final BackendServices.DmService.ConversationsListener storeListener = new BackendServices.DmService.ConversationsListener() {
        @Override
        public void onConversationsChanged(
                final List<MessagesModel.Conversation> conversations) {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (destroyed || conversations == null) return;
                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                    String id = conversation.conversationId;
                    if (id == null || id.isEmpty()) return;
                    for (MessagesModel.Conversation next : conversations) {
                        if (id.equals(next.conversationId)) {
                            conversation = next;
                            updateMessagesInPlace();
                            if (next.unread) {
                                HarpyBackend.get().dm().markRead(id);
                            }
                            break;
                        }
                    }
                }
            });
        }
    };

    private LinearLayout rootView;
    private LinearLayout requestBanner;
    private LinearLayout searchBar;
    private EditText searchInput;
    private TextView searchCountView;
    private TextView searchDbHint;
    private TextView searchLoadOlderHint;
    private LinearLayout pinnedBar;
    private TextView pinnedBarText;
    private LinearLayout replyComposerBar;
    private TextView replyComposerText;
    private LinearLayout recordingBar;
    private TextView recordingTimerView;
    private VoiceWaveformView recordingWaveformView;
    private TextView recordingHintView;
    private LinearLayout previewPlayBtn;
    private ImageView previewPlayIcon;
    private TextView previewPlayLabel;
    private HarpyPullToRefreshLayout pullRefresh;
    private ListView listView;
    private View emptyStateView;
    private MessageAdapter adapter;
    private LinearLayout stagedPreviewRow;
    private ImageView stagedPreviewThumb;
    private TextView stagedPreviewText;
    private EditText inputField;
    private FrameLayout inputWrap;
    private GradientDrawable unfocusedBg;
    private GradientDrawable focusedBg;
    private FrameLayout sendButton;
    private ImageView sendIcon;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private MessagesModel.Message replyingTo;
    private String searchQuery = "";
    private int lastBubbleWidth;
    private final List<Integer> searchMatchIndices = new ArrayList<>();
    private int searchMatchCursor = -1;
    private String highlightedMessageId = "";

    private MediaRecorder voiceRecorder;
    private File voiceRecordFile;
    private boolean recordingVoice;
    private boolean previewingVoice;
    private long recordStartMs;
    private long recordedDurationSec;
    private float voiceDownY;
    private boolean voiceHoldActive;
    private boolean voiceHoldCancelPending;
    private MediaPlayer previewPlayer;
    private MediaPlayer activeAudioPlayer;
    private String activeAudioKey = "";

    private final Runnable voiceHoldRunnable = new Runnable() {
        @Override
        public void run() {
            if (destroyed || recordingVoice || previewingVoice) return;
            voiceHoldActive = true;
            voiceHoldCancelPending = false;
            startVoiceRecording();
            updateVoiceHoldHint();
        }
    };

    private final Runnable recordTick = new Runnable() {
        @Override
        public void run() {
            if (!recordingVoice || destroyed) return;
            long sec = Math.max(0L, (System.currentTimeMillis() - recordStartMs) / 1000L);
            if (recordingTimerView != null) {
                recordingTimerView.setText(formatCallDuration(sec));
            }
            if (recordingWaveformView != null && voiceRecorder != null) {
                int amp = 0;
                try {
                    amp = voiceRecorder.getMaxAmplitude();
                } catch (Throwable ignored) {
                }
                recordingWaveformView.pushAmplitude(amp);
            }
            uiHandler.postDelayed(this, 100L);
        }
    };

    ChatPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
             MessagesModel.Conversation conversation) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.conversation = conversation != null
                ? conversation : new MessagesModel.Conversation();
        String convId = this.conversation.conversationId;
        if (convId != null && !convId.isEmpty()
                && (this.conversation.messages == null
                        || this.conversation.messages.isEmpty())) {
            try {
                List<MessagesModel.Conversation> cached =
                        HarpyBackend.get().dm().getConversations();
                if (cached != null) {
                    for (MessagesModel.Conversation item : cached) {
                        if (item != null && convId.equals(item.conversationId)) {
                            this.conversation = item;
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        HarpyBackend.get().dm().addConversationsListener(storeListener);
        if (this.conversation.conversationId != null
                && !this.conversation.conversationId.isEmpty()) {
            HarpyBackend.get().dm().markRead(this.conversation.conversationId);
        }
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        rootView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                int width = right - left;
                if (width <= 0 || width == lastBubbleWidth) return;
                int previous = lastBubbleWidth;
                lastBubbleWidth = width;
                if (previous > 0 && adapter != null && !destroyed) {
                    rootView.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!destroyed && adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        }
                    });
                }
            }
        });
        buildContent();
        HarpyBackend.get().dm().triggerSync();
        HarpyBackend.get().dm().refresh(activity);
        return rootView;
    }

    private void buildContent() {
        rootView.removeAllViews();

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, -2));

        requestBanner = buildRequestBanner();
        rootView.addView(requestBanner, new LinearLayout.LayoutParams(-1, -2));

        searchBar = buildSearchBar();
        rootView.addView(searchBar, new LinearLayout.LayoutParams(-1, -2));

        pinnedBar = buildPinnedBar();
        rootView.addView(pinnedBar, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setStackFromBottom(true);
        listView.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(12), dp(16), dp(12));
        adapter = new MessageAdapter();
        adapter.setMessages(conversation.messages);
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(android.widget.AbsListView view, int firstVisibleItem,
                                 int visibleItemCount, int totalItemCount) {
                if (firstVisibleItem == 0 && totalItemCount > 0) {
                    maybeLoadOlderHistory();
                }
            }
        });
        listView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (bottom < oldBottom && adapter != null && adapter.getCount() > 0) {
                    listView.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!destroyed && listView != null && adapter != null
                                    && adapter.getCount() > 0) {
                                listView.setSelection(adapter.getCount() - 1);
                            }
                        }
                    });
                }
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        emptyStateView = buildEmptyState();
        body.addView(emptyStateView, new FrameLayout.LayoutParams(-1, -1));

        pullRefresh = new HarpyPullToRefreshLayout(activity, theme);
        pullRefresh.setTopOffsetPx(0);
        pullRefresh.setScrollTarget(listView);
        pullRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                HarpyBackend.get().dm().triggerSync();
                HarpyBackend.get().dm().refresh(activity);
            }
        });
        pullRefresh.addView(body, new FrameLayout.LayoutParams(-1, -1));
        rootView.addView(pullRefresh, new LinearLayout.LayoutParams(-1, 0, 1f));

        replyComposerBar = buildReplyComposerBar();
        rootView.addView(replyComposerBar, new LinearLayout.LayoutParams(-1, -2));

        recordingBar = buildRecordingBar();
        rootView.addView(recordingBar, new LinearLayout.LayoutParams(-1, -2));

        stagedPreviewRow = buildStagedMediaPreview();
        rootView.addView(stagedPreviewRow, new LinearLayout.LayoutParams(-1, -2));

        rootView.addView(buildInputBar(), new LinearLayout.LayoutParams(-1, -2));
        updateMessagesInPlace();
        updatePinnedBanner();
        updateRequestBanner();
        updateStagedPreview();
        updateRecordingBarUi();
    }

    private void maybeLoadOlderHistory() {
        if (destroyed || loadingOlderHistory || !hasOlderHistory) return;
        if (conversation == null || conversation.conversationId == null
                || conversation.conversationId.isEmpty()
                || conversation.messages == null || conversation.messages.isEmpty()) {
            return;
        }
        if (!HarpyBackend.isInstalled()) return;
        final MessagesModel.Message oldest = conversation.messages.get(0);
        final long oldestTs = oldest.timestampMs;
        final long oldestSeq = oldest.sequenceNumber;
        final int firstVisible = listView != null ? listView.getFirstVisiblePosition() : 0;
        final View firstChild = listView != null ? listView.getChildAt(0) : null;
        final int firstTop = firstChild != null ? firstChild.getTop() : 0;
        loadingOlderHistory = true;
        HarpyBackend.get().dm().loadOlderMessages(activity, conversation.conversationId,
                oldestTs, oldestSeq,
                new BackendTypes.Callback<List<MessagesModel.Message>>() {
                    @Override
                    public void onSuccess(List<MessagesModel.Message> older) {
                        loadingOlderHistory = false;
                        if (destroyed || older == null) return;
                        final java.util.List<MessagesModel.Message> fresh =
                                new java.util.ArrayList<>();
                        for (MessagesModel.Message item : older) {
                            if (item == null) continue;
                            boolean strictlyBefore = item.timestampMs < oldestTs
                                    || (item.timestampMs == oldestTs
                                            && oldestSeq > 0L
                                            && item.sequenceNumber < oldestSeq);
                            if (strictlyBefore) {
                                fresh.add(item);
                            }
                        }
                        if (fresh.isEmpty()) {
                            hasOlderHistory = false;
                            return;
                        }
                        conversation.messages.addAll(0, fresh);
                        if (adapter != null) adapter.setMessages(conversation.messages);
                        if (listView != null) {
                            listView.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (!destroyed && listView != null) {
                                        listView.setSelectionFromTop(
                                                firstVisible + fresh.size(), firstTop);
                                    }
                                }
                            });
                        }
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        loadingOlderHistory = false;
                    }
                });
    }

    private void updateMessagesInPlace() {
        if (adapter != null) {
            adapter.setMessages(conversation.messages);
        }
        boolean empty = conversation.messages.isEmpty();
        if (listView != null) listView.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (emptyStateView != null) emptyStateView.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(6), dp(8), dp(6));

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.accent);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleBackAction();
            }
        });
        header.addView(back);

        LinearLayout titleBox = new LinearLayout(activity);
        titleBox.setOrientation(LinearLayout.HORIZONTAL);
        titleBox.setGravity(Gravity.CENTER_VERTICAL);
        titleBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) {
                    host.openConversationInfo(conversation);
                } else if (!conversation.isGroup && !conversation.handle.isEmpty()) {
                    host.openAuthor(conversation.toSeedTweet());
                }
            }
        });

        int avatarSize = dp(34);
        FrameLayout avatarSlot = new FrameLayout(activity);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
        avatarSlot.setBackground(avatarBg);
        if (conversation.avatarUrl != null && !conversation.avatarUrl.isEmpty()) {
            ImageView avatar = new ImageView(activity);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            avatar.setClipToOutline(true);
            avatarSlot.addView(avatar, new FrameLayout.LayoutParams(avatarSize, avatarSize));
            ImageLoader.load(conversation.avatarUrl, avatar);
        }
        titleBox.addView(avatarSlot, new LinearLayout.LayoutParams(avatarSize, avatarSize));

        LinearLayout names = new LinearLayout(activity);
        names.setOrientation(LinearLayout.VERTICAL);
        TextView nameView = new TextView(activity);
        nameView.setText(conversation.title.isEmpty()
                ? HarpyI18n.t("messages.title", "messages") : conversation.title);
        nameView.setTextSize(17);
        nameView.setTypeface(Fonts.comfortaa(activity, false));
        nameView.setTextColor(theme.text);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        names.addView(nameView);

        if (!conversation.handle.isEmpty()) {
            TextView handleView = new TextView(activity);
            handleView.setText("@" + conversation.handle);
            handleView.setTextSize(12);
            handleView.setTypeface(Fonts.openSans(activity, false));
            handleView.setTextColor(theme.subtext);
            handleView.setSingleLine(true);
            names.addView(handleView);
        }
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, -2, 1f);
        np.leftMargin = dp(10);
        titleBox.addView(names, np);
        header.addView(titleBox, new LinearLayout.LayoutParams(0, -2, 1f));

        if ((conversation.isGroup && !conversation.conversationId.isEmpty())
                || (!conversation.isGroup && !conversation.peerUserId.isEmpty())) {
            ImageView audioBtn = HarpyIcons.create(activity,
                    HarpyIcons.Icon.PHONE, dp(19), theme.text);
            audioBtn.setPadding(dp(9), dp(9), dp(9), dp(9));
            audioBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 19));
            HarpyA11y.button(audioBtn, HarpyI18n.t("chat.audio_call", "audio call"));
            audioBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchCall(true);
                }
            });
            header.addView(audioBtn, new LinearLayout.LayoutParams(dp(38), dp(38)));

            ImageView videoBtn = HarpyIcons.create(activity,
                    HarpyIcons.Icon.VIDEO, dp(19), theme.text);
            videoBtn.setPadding(dp(9), dp(9), dp(9), dp(9));
            videoBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 19));
            HarpyA11y.button(videoBtn, HarpyI18n.t("chat.video_call", "video call"));
            videoBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchCall(false);
                }
            });
            header.addView(videoBtn, new LinearLayout.LayoutParams(dp(38), dp(38)));
        }

        ImageView more = HarpyIcons.create(activity,
                HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), theme.text);
        more.setPadding(dp(10), dp(10), dp(10), dp(10));
        more.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        HarpyA11y.button(more, HarpyI18n.t("chat.more_actions", "more actions"));
        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showActionsSheet();
            }
        });
        header.addView(more);
        return header;
    }

    private void launchCall(final boolean audioOnly) {
        if (!HarpyBackend.isInstalled() || conversation == null) return;
        BackendTypes.Callback<Boolean> cb = new BackendTypes.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean value) {
                if (destroyed) return;
                HarpyToast.show(activity, theme,
                        audioOnly
                                ? HarpyI18n.t("chat.call_starting_audio", "starting audio call...")
                                : HarpyI18n.t("chat.call_starting_video", "starting video call..."),
                        false);
            }

            @Override
            public void onError(BackendTypes.Error error) {
                if (destroyed) return;
                String msg = error != null && error.message != null
                        && "calling_navigator_unavailable".equals(error.message)
                        ? HarpyI18n.t("chat.call_unavailable", "calling unavailable — open in X to place a call")
                        : HarpyI18n.t("chat.call_failed", "unable to start call");
                HarpyToast.show(activity, theme, msg, true);
            }
        };
        if (conversation.isGroup) {
            HarpyBackend.get().dm().startGroupCall(
                    conversation.conversationId, conversation.title, audioOnly, cb);
        } else {
            HarpyBackend.get().dm().startCall(
                    conversation.conversationId, conversation.peerUserId, audioOnly, cb);
        }
    }

    private View buildEmptyState() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(24), dp(24), dp(24));

        TextView msg = new TextView(activity);
        msg.setText(HarpyI18n.t("chat.no_messages", "no messages loaded yet"));
        msg.setTextSize(17);
        msg.setTypeface(Fonts.comfortaaLight(activity));
        msg.setTextColor(theme.subtext);
        msg.setGravity(Gravity.CENTER);
        box.addView(msg);
        return box;
    }

    private LinearLayout buildStagedMediaPreview() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(12), dp(4));
        row.setVisibility(View.GONE);

        LinearLayout chip = new LinearLayout(activity);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(dp(8), dp(6), dp(8), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), theme.divider);
        chip.setBackground(bg);

        stagedPreviewThumb = new ImageView(activity);
        stagedPreviewThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        chip.addView(stagedPreviewThumb, new LinearLayout.LayoutParams(dp(40), dp(40)));

        stagedPreviewText = new TextView(activity);
        stagedPreviewText.setTextSize(13);
        stagedPreviewText.setTypeface(Fonts.openSans(activity, false));
        stagedPreviewText.setTextColor(theme.text);
        stagedPreviewText.setSingleLine(true);
        stagedPreviewText.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(10);
        tp.rightMargin = dp(8);
        chip.addView(stagedPreviewText, tp);

        ImageView clear = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(16), theme.subtext);
        clear.setPadding(dp(8), dp(8), dp(8), dp(8));
        HarpyA11y.button(clear, HarpyI18n.t("chat.clear_staged_media", "remove staged media"));
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearStagedMedia();
            }
        });
        chip.addView(clear, new LinearLayout.LayoutParams(dp(32), dp(32)));

        row.addView(chip, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    private void updateStagedPreview() {
        if (stagedPreviewRow == null) return;
        if (stagedMediaUri == null) {
            stagedPreviewRow.setVisibility(View.GONE);
            updateSendState();
            return;
        }
        stagedPreviewRow.setVisibility(View.VISIBLE);
        if (stagedPreviewText != null) {
            stagedPreviewText.setText(!stagedMediaLabel.isEmpty()
                    ? stagedMediaLabel : HarpyI18n.t("chat.preview_photo", "[media]"));
        }
        if (stagedPreviewThumb != null) {
            final Uri targetUri = stagedMediaUri;
            stagedPreviewThumb.setImageDrawable(null);
            decodePool.execute(new Runnable() {
                @Override
                public void run() {
                    final Bitmap bmp = decodeUriThumbnail(targetUri, dp(48));
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (destroyed || stagedPreviewThumb == null) return;
                            if (targetUri.equals(stagedMediaUri) && bmp != null) {
                                stagedPreviewThumb.setImageBitmap(bmp);
                            }
                        }
                    });
                }
            });
        }
        updateSendState();
    }

    private void clearStagedMedia() {
        stagedMediaUri = null;
        stagedMediaMime = "";
        stagedMediaLabel = "";
        updateStagedPreview();
        updateRecordingBarUi();
    }

    private View buildInputBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(12), dp(8), dp(12), dp(12));

        FrameLayout mediaBtn = new FrameLayout(activity);
        GradientDrawable mediaBg = new GradientDrawable();
        mediaBg.setColor(theme.card);
        mediaBg.setCornerRadius(dp(12));
        mediaBtn.setBackground(mediaBg);
        ImageView photoIcon = HarpyIcons.create(activity,
                HarpyIcons.Icon.PHOTO, dp(20), theme.text);
        FrameLayout.LayoutParams pip = new FrameLayout.LayoutParams(dp(20), dp(20));
        pip.gravity = Gravity.CENTER;
        mediaBtn.addView(photoIcon, pip);
        HarpyA11y.button(mediaBtn, HarpyI18n.t("chat.attach_media", "attach media"));
        mediaBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickMedia();
            }
        });
        bar.addView(mediaBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        FrameLayout voiceBtn = new FrameLayout(activity);
        GradientDrawable voiceBg = new GradientDrawable();
        voiceBg.setColor(theme.card);
        voiceBg.setCornerRadius(dp(12));
        voiceBtn.setBackground(voiceBg);
        ImageView voiceIcon = HarpyIcons.create(activity,
                HarpyIcons.Icon.VOLUME_ON, dp(19), theme.text);
        FrameLayout.LayoutParams vip = new FrameLayout.LayoutParams(dp(19), dp(19));
        vip.gravity = Gravity.CENTER;
        voiceBtn.addView(voiceIcon, vip);
        HarpyA11y.button(voiceBtn, HarpyI18n.t("dm.voice_note", "voice note"));
        voiceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startVoiceRecording();
            }
        });
        voiceBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    voiceDownY = event.getRawY();
                    voiceHoldActive = false;
                    voiceHoldCancelPending = false;
                    if (!recordingVoice && !previewingVoice) {
                        uiHandler.removeCallbacks(voiceHoldRunnable);
                        uiHandler.postDelayed(voiceHoldRunnable, 260L);
                    }
                    return false;
                }
                if (action == MotionEvent.ACTION_MOVE) {
                    if (voiceHoldActive && recordingVoice) {
                        boolean shouldCancel = (voiceDownY - event.getRawY()) > dp(56);
                        if (shouldCancel != voiceHoldCancelPending) {
                            voiceHoldCancelPending = shouldCancel;
                            updateVoiceHoldHint();
                        }
                        return true;
                    }
                    return false;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    uiHandler.removeCallbacks(voiceHoldRunnable);
                    if (voiceHoldActive) {
                        boolean cancel = (action == MotionEvent.ACTION_CANCEL)
                                || voiceHoldCancelPending;
                        voiceHoldActive = false;
                        voiceHoldCancelPending = false;
                        if (cancel) {
                            cancelVoiceRecording();
                        } else {
                            stopAndSendVoiceRecording();
                        }
                        return true;
                    }
                    return false;
                }
                return false;
            }
        });
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(dp(44), dp(44));
        vlp.leftMargin = dp(6);
        bar.addView(voiceBtn, vlp);

        inputWrap = new FrameLayout(activity);
        unfocusedBg = inputBg(1, theme.divider);
        focusedBg = inputBg(2, theme.accent);
        inputWrap.setBackground(unfocusedBg);

        inputField = new EditText(activity);
        inputField.setBackground(null);
        inputField.setHint(HarpyI18n.t("chat.message_hint", "message"));
        inputField.setHintTextColor(theme.subtext);
        inputField.setTextColor(theme.text);
        inputField.setTextSize(15);
        inputField.setTypeface(Fonts.openSans(activity, false));
        inputField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        inputField.setMaxLines(4);
        inputField.setPadding(dp(12), dp(10), dp(12), dp(10));
        inputField.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (inputWrap != null) {
                    inputWrap.setBackground(hasFocus ? focusedBg : unfocusedBg);
                }
            }
        });
        inputField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateSendState();
            }
        });
        inputWrap.addView(inputField, new FrameLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams iwp = new LinearLayout.LayoutParams(0, -2, 1f);
        iwp.leftMargin = dp(8);
        iwp.rightMargin = dp(8);
        bar.addView(inputWrap, iwp);

        sendButton = new FrameLayout(activity);
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setColor(theme.card);
        sendBg.setCornerRadius(dp(12));
        sendButton.setBackground(sendBg);
        sendIcon = HarpyIcons.create(activity, HarpyIcons.Icon.SEND, dp(20),
                DmLocalPrefs.resolveBubbleAccent(activity, conversation.conversationId, theme));
        FrameLayout.LayoutParams sendIconParams = new FrameLayout.LayoutParams(
                dp(20), dp(20), Gravity.CENTER);
        sendButton.addView(sendIcon, sendIconParams);
        HarpyA11y.button(sendButton, HarpyI18n.t("chat.send_message", "send message"));
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCurrentInput();
            }
        });
        bar.addView(sendButton, new LinearLayout.LayoutParams(dp(44), dp(44)));
        updateSendState();
        return bar;
    }

    private void pickMedia() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            activity.startActivityForResult(intent, REQUEST_PICK_DM_MEDIA);
        } catch (Throwable t) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("chat.pick_media_failed", "unable to open media picker"),
                    false);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_PICK_DM_MEDIA) return;
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        String mime = "";
        try {
            String resolved = activity.getContentResolver().getType(uri);
            if (resolved != null) mime = resolved;
        } catch (Throwable ignored) {
        }
        if (mime.isEmpty()) mime = "image/jpeg";
        stagedMediaUri = uri;
        stagedMediaMime = mime;
        if (mime.contains("gif")) {
            stagedMediaLabel = HarpyI18n.t("chat.preview_gif", "[GIF]");
        } else if (mime.startsWith("video/")) {
            stagedMediaLabel = HarpyI18n.t("chat.preview_video", "[video]");
        } else {
            stagedMediaLabel = HarpyI18n.t("chat.preview_photo", "[photo]");
        }
        updateStagedPreview();
        updateRecordingBarUi();
    }

    private void updateSendState() {
        if (sendButton == null || inputField == null) return;
        boolean hasText = !inputField.getText().toString().trim().isEmpty();
        boolean hasMedia = stagedMediaUri != null;
        boolean enabled = !sending && (hasText || hasMedia);
        sendButton.setEnabled(enabled);
        if (sendIcon != null) sendIcon.setAlpha(enabled ? 1f : 0.4f);
    }

    private void sendCurrentInput() {
        if (sending || inputField == null) return;
        final String rawText = inputField.getText().toString().trim();
        final MessagesModel.Message replyTarget = replyingTo;
        final String text = rawText;
        final Uri mediaUri = stagedMediaUri;
        final String mediaMime = stagedMediaMime;
        final String mediaLabel = stagedMediaLabel;
        if (text.isEmpty() && mediaUri == null) return;

        final String convId = conversation.conversationId;
        if (!HarpyBackend.get().dm().isReady() || convId == null || convId.isEmpty()) {
            fallbackSendToHost(text);
            return;
        }

        sending = true;
        inputField.setText("");
        clearReplyTarget();
        clearStagedMedia();
        updateSendState();

        // Append optimistic message.
        MessagesModel.Message optimistic = new MessagesModel.Message();
        optimistic.id = "local_" + System.currentTimeMillis();
        optimistic.text = text;
        if (replyTarget != null) {
            optimistic.replyToText = replyTarget.text != null ? replyTarget.text : "";
            optimistic.replyToSender = replyTarget.senderName != null ? replyTarget.senderName : "";
        }
        optimistic.timestampMs = System.currentTimeMillis();
        optimistic.outgoing = true;
        optimistic.pending = true;
        optimistic.status = HarpyI18n.t("chat.sending", "sending...");
        if (mediaUri != null) {
            MessagesModel.Attachment att = new MessagesModel.Attachment();
            att.kind = MessagesModel.Attachment.KIND_MEDIA;
            att.mediaType = mediaMime.contains("gif")
                    ? "Gif" : (mediaMime.startsWith("video/") ? "Video" : "Image");
            optimistic.attachments.add(att);
        }
        HarpyBackend.get().dm().appendOptimisticMessage(convId, optimistic);

        final BackendTypes.Callback<Boolean> callback =
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        if (destroyed) return;
                        sending = false;
                        updateSendState();
                        HarpyBackend.get().dm().refresh(activity);
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                sending = false;
                                // Restore draft after failed send.
                                if (inputField != null && inputField.getText().length() == 0
                                        && !text.isEmpty()) {
                                    inputField.setText(text);
                                    inputField.setSelection(text.length());
                                }
                                if (stagedMediaUri == null && mediaUri != null) {
                                    stagedMediaUri = mediaUri;
                                    stagedMediaMime = mediaMime != null ? mediaMime : "";
                                    stagedMediaLabel = mediaLabel != null ? mediaLabel : "";
                                    updateStagedPreview();
                                }
                                if (replyingTo == null && replyTarget != null) {
                                    setReplyTarget(replyTarget);
                                }
                                updateSendState();
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("chat.send_failed", "failed to send message"),
                                        false);
                                HarpyBackend.get().dm().refresh(activity);
                            }
                        });
                    }
                };

        if (mediaUri != null) {
            HarpyBackend.get().dm().sendMedia(activity, convId, mediaUri, mediaMime, text, callback);
        } else if (replyTarget != null && replyTarget.sequenceNumber > 0L) {
            HarpyBackend.get().dm().sendReplyText(convId, text, replyTarget, callback);
        } else {
            HarpyBackend.get().dm().sendText(convId, text, callback);
        }
    }

    private void fallbackSendToHost(String text) {
        HarpyToast.show(activity, theme,
                HarpyI18n.t("chat.dm_not_ready", "messages backend is not ready yet"),
                true);
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager cm = (ClipboardManager)
                    activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("dm", text));
            }
        } catch (Throwable ignored) {
        }
    }

    private void handleLinkTap(String url) {
        handleLinkTap(url, false);
    }

    private void handleLinkTap(String url, boolean outgoing) {
        if (url == null || url.isEmpty()) return;
        Matcher m = STATUS_ID_PATTERN.matcher(url);
        if (m.find()) {
            try {
                long postId = Long.parseLong(m.group(1));
                if (postId > 0L) {
                    host.openTweetById(postId);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        openLinkWithSafetyCheck(url, outgoing);
    }

    private void openLinkWithSafetyCheck(final String url, boolean outgoing) {
        if (url == null || url.isEmpty()) return;
        if (!outgoing) {
            long earliestTs = earliestLoadedTimestampMs();
            BackendTypes.DmLinkWarning warning = HarpyBackend.get().dm().checkLinkSafety(
                    activity, conversation.conversationId, conversation.isRequest, earliestTs, url);
            if (warning != null) {
                String safeHost = (warning.host != null && !warning.host.isEmpty())
                        ? warning.host : url;
                String message;
                if (BackendTypes.DmLinkWarning.REASON_LISTED.equals(warning.reason)) {
                    message = HarpyI18n.tf("dm.scam_listed",
                            "this domain (%s) is flagged as potentially dangerous. Open anyway?",
                            safeHost);
                } else if (BackendTypes.DmLinkWarning.REASON_UNRECOGNIZED.equals(warning.reason)) {
                    message = HarpyI18n.tf("dm.scam_unrecognized",
                            "this link host (%s) looks unusual. Open anyway?",
                            safeHost);
                } else {
                    message = HarpyI18n.tf("dm.scam_new_conv",
                            "this link (%s) is from a new or untrusted conversation. Open anyway?",
                            safeHost);
                }
                new HarpyDialog.Builder(activity, theme)
                        .title(HarpyI18n.t("dm.scam_title", "suspicious link"))
                        .message(message)
                        .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                        .positiveButton(HarpyI18n.t("dm.open_anyway", "open anyway"), true,
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        host.openLink(url);
                                    }
                                })
                        .show();
                return;
            }
        }
        host.openLink(url);
    }

    private long earliestLoadedTimestampMs() {
        List<MessagesModel.Message> list = adapter != null
                ? adapter.messages : conversation.messages;
        if (list == null || list.isEmpty()) return 0L;
        long earliest = 0L;
        for (int i = 0; i < list.size(); i++) {
            MessagesModel.Message m = list.get(i);
            if (m != null && m.timestampMs > 0L) {
                if (earliest == 0L || m.timestampMs < earliest) {
                    earliest = m.timestampMs;
                }
            }
        }
        return earliest;
    }

    private void showActionsSheet() {
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(ACTIONS_TAG) != null) return;

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(ACTIONS_TAG);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(12), 0, dp(20));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(16);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        panel.addView(sheetRow(overlay, HarpyIcons.Icon.INFO,
                HarpyI18n.t("dm.conv_info", "conversation info"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.openConversationInfo(conversation);
                    }
                }));
        panel.addView(sheetRow(overlay, HarpyIcons.Icon.SEARCH,
                HarpyI18n.t("dm.search_messages", "search messages"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openSearchBar();
                    }
                }));
        final boolean isPinned = DmLocalPrefs.isConversationPinned(activity, conversation.conversationId);
        panel.addView(sheetRow(overlay, HarpyIcons.Icon.PIN,
                isPinned ? HarpyI18n.t("dm.unpin_conv", "unpin conversation")
                        : HarpyI18n.t("dm.pin_conv", "pin conversation"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean now = DmLocalPrefs.toggleConversationPinned(
                                activity, conversation.conversationId);
                        HarpyToast.show(activity, theme,
                                now ? HarpyI18n.t("dm.conv_pinned", "pinned")
                                        : HarpyI18n.t("dm.conv_unpinned", "unpinned"), false);
                    }
                }));
        final boolean isMuted = DmLocalPrefs.isConversationMuted(activity, conversation.conversationId);
        panel.addView(sheetRow(overlay, isMuted ? HarpyIcons.Icon.VOLUME_ON : HarpyIcons.Icon.VOLUME_OFF,
                isMuted ? HarpyI18n.t("dm.unmute_conv", "unmute conversation")
                        : HarpyI18n.t("dm.mute_conv", "mute conversation"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean now = DmLocalPrefs.toggleConversationMuted(
                                activity, conversation.conversationId);
                        HarpyToast.show(activity, theme,
                                now ? HarpyI18n.t("dm.conv_muted", "muted")
                                        : HarpyI18n.t("dm.conv_unmuted", "unmuted"), false);
                    }
                }));
        if (!conversation.isGroup && !conversation.handle.isEmpty()) {
            panel.addView(sheetRow(overlay, HarpyIcons.Icon.PERSON,
                    HarpyI18n.t("chat.view_profile", "view profile"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.openAuthor(conversation.toSeedTweet());
                        }
                    }));
        }
        if (!conversation.isGroup && !conversation.peerUserId.isEmpty()) {
            panel.addView(sheetRow(overlay, HarpyIcons.Icon.SHIELD,
                    HarpyI18n.t("xchat.safety_title", "safety number"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (host != null) host.openSafetyNumber(conversation);
                        }
                    }));
            panel.addView(sheetRow(overlay, HarpyIcons.Icon.PHONE,
                    HarpyI18n.t("chat.audio_call", "audio call"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            launchCall(true);
                        }
                    }));
            panel.addView(sheetRow(overlay, HarpyIcons.Icon.VIDEO,
                    HarpyI18n.t("chat.video_call", "video call"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            launchCall(false);
                        }
                    }));
        }
        panel.addView(sheetRow(overlay, HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("chat.sync_now", "sync messages"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        HarpyBackend.get().dm().triggerSync();
                        HarpyBackend.get().dm().refresh(activity);
                    }
                }));
        overlay.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        decor.addView(overlay);
    }

    private View sheetRow(final View overlay, HarpyIcons.Icon iconKind,
                          String label, final View.OnClickListener action) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(52)));

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        row.addView(icon, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(16);
        text.setTypeface(Fonts.openSans(activity, false));
        text.setTextColor(theme.text);
        row.addView(text, new LinearLayout.LayoutParams(0, -2, 1f));

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
                action.onClick(v);
            }
        });
        return row;
    }

    private final class MessageAdapter extends BaseAdapter {
        private final List<MessagesModel.Message> messages = new ArrayList<>();
        private Set<String> pinnedMessageIds = new HashSet<>();

        void setMessages(List<MessagesModel.Message> next) {
            messages.clear();
            // Snapshot local preference sets for this pass.
            Set<String> deletedIds = DmLocalPrefs.deletedMessageIdsSnapshot(
                    activity, conversation.conversationId);
            pinnedMessageIds = DmLocalPrefs.pinnedMessageIdsSnapshot(
                    activity, conversation.conversationId);
            if (next != null) {
                for (MessagesModel.Message m : next) {
                    if (m == null) continue;
                    if (deletedIds.contains(m.id)) {
                        continue;
                    }
                    messages.add(m);
                }
            }
            recomputeSearchMatches();
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return messages.size();
        }

        @Override
        public MessagesModel.Message getItem(int position) {
            return messages.get(position);
        }

        @Override
        public long getItemId(int position) {
            MessagesModel.Message msg = messages.get(position);
            return msg.id != null && !msg.id.isEmpty() ? msg.id.hashCode() : position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final MessagesModel.Message msg = messages.get(position);
            LinearLayout item = new LinearLayout(activity);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(0, dp(4), 0, dp(4));

            boolean showTime = position == 0
                    || (msg.timestampMs - messages.get(position - 1).timestampMs) > GROUP_GAP_MS;
            if (showTime && msg.timestampMs > 0) {
                TextView stamp = new TextView(activity);
                stamp.setText(new SimpleDateFormat(theme.use24Hour
                        ? "MMM d \u00B7 HH:mm" : "MMM d \u00B7 h:mm a", Locale.US)
                        .format(new Date(msg.timestampMs)));
                stamp.setTextSize(12);
                stamp.setTypeface(Fonts.openSans(activity, false));
                stamp.setTextColor(theme.subtext);
                stamp.setGravity(Gravity.CENTER);
                stamp.setPadding(0, dp(8), 0, dp(8));
                item.addView(stamp, new LinearLayout.LayoutParams(-1, -2));
            }

            if (msg.isCallEntry()) {
                item.addView(buildCallCard(msg), new LinearLayout.LayoutParams(-1, -2));
                return item;
            }

            LinearLayout bubbleWrap = new LinearLayout(activity);
            bubbleWrap.setOrientation(LinearLayout.VERTICAL);
            bubbleWrap.setGravity(msg.outgoing ? Gravity.END : Gravity.START);

            if (conversation.isGroup && !msg.outgoing && !msg.senderName.isEmpty()) {
                TextView senderLabel = new TextView(activity);
                senderLabel.setText(msg.senderName);
                senderLabel.setTextSize(11);
                senderLabel.setTypeface(Fonts.openSans(activity, false));
                senderLabel.setTextColor(theme.subtext);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
                slp.bottomMargin = dp(2);
                slp.leftMargin = dp(4);
                bubbleWrap.addView(senderLabel, slp);
            }

            LinearLayout bubble = new LinearLayout(activity);
            bubble.setOrientation(LinearLayout.VERTICAL);
            bubble.setPadding(dp(14), dp(10), dp(14), dp(10));
            GradientDrawable bg = new GradientDrawable();
            float r = dp(12);
            float tail = dp(4);
            int bubbleAccent = DmLocalPrefs.resolveBubbleAccent(
                    activity, conversation.conversationId, theme);
            boolean isHighlighted = highlightedMessageId != null
                    && !highlightedMessageId.isEmpty()
                    && highlightedMessageId.equals(msg.id);
            if (msg.outgoing) {
                bg.setColor(HarpyTheme.withAlpha(bubbleAccent, isHighlighted ? 0x55 : 0x33));
                bg.setStroke(Math.max(1, dp(isHighlighted ? 2 : 1)),
                        HarpyTheme.withAlpha(bubbleAccent, isHighlighted ? 0xFF : 0x66));
                bg.setCornerRadii(new float[]{r, r, r, r, tail, tail, r, r});
            } else {
                bg.setColor(isHighlighted
                        ? HarpyTheme.withAlpha(bubbleAccent, 0x26) : theme.card);
                if (isHighlighted) {
                    bg.setStroke(Math.max(1, dp(2)), bubbleAccent);
                }
                bg.setCornerRadii(new float[]{r, r, r, r, r, r, tail, tail});
            }
            bubble.setBackground(bg);
            bubble.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    showMessageActionsDialog(msg);
                    return true;
                }
            });

            int maxW;
            int paneWidth = rootView != null && rootView.getWidth() > 0
                    ? rootView.getWidth()
                    : HarpyLayout.pageContentWidthPx(activity);
            if (paneWidth <= 0) paneWidth = HarpyLayout.windowWidthPx(activity);
            maxW = (int) (paneWidth * 0.78f);

            // 1. Reply-to preview banner
            if (msg.replyToText != null && !msg.replyToText.isEmpty()) {
                LinearLayout replyBox = new LinearLayout(activity);
                replyBox.setOrientation(LinearLayout.HORIZONTAL);
                replyBox.setPadding(dp(8), dp(6), dp(8), dp(6));
                GradientDrawable rbg = new GradientDrawable();
                rbg.setColor(HarpyTheme.withAlpha(theme.text, 0x12));
                rbg.setCornerRadius(dp(8));
                replyBox.setBackground(rbg);

                View barView = new View(activity);
                barView.setBackgroundColor(theme.accent);
                LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(3), -1);
                barLp.rightMargin = dp(8);
                replyBox.addView(barView, barLp);

                TextView replyTv = new TextView(activity);
                replyTv.setText(msg.replyToText);
                replyTv.setTextSize(12 + theme.fontDelta);
                replyTv.setTypeface(Fonts.openSans(activity, false));
                replyTv.setTextColor(theme.subtext);
                replyTv.setMaxLines(2);
                replyTv.setEllipsize(TextUtils.TruncateAt.END);
                replyTv.setMaxWidth(maxW - dp(40));
                replyBox.addView(replyTv, new LinearLayout.LayoutParams(-2, -2));

                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-2, -2);
                rlp.bottomMargin = dp(6);
                bubble.addView(replyBox, rlp);
            }

            // Text body with linkified URLs.
            String editedOverride = DmLocalPrefs.getEditedText(
                    activity, conversation.conversationId, msg.id);
            final String displayText = editedOverride != null ? editedOverride : msg.text;
            if (displayText != null && !displayText.isEmpty()) {
                TextView body = new TextView(activity);
                body.setText(linkifyText(displayText, msg.outgoing));
                body.setMovementMethod(LinkMovementMethod.getInstance());
                body.setHighlightColor(Color.TRANSPARENT);
                body.setTextSize(15 + theme.fontDelta);
                body.setTypeface(Fonts.openSans(activity, false));
                body.setTextColor(theme.text);
                body.setLineSpacing(0f, 1.2f);
                body.setMaxWidth(maxW);
                body.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        showMessageActionsDialog(msg);
                        return true;
                    }
                });
                bubble.addView(body);
            }
            if (editedOverride != null) {
                TextView editedLbl = new TextView(activity);
                editedLbl.setText(HarpyI18n.t("dm.edited", "edited"));
                editedLbl.setTextSize(10);
                editedLbl.setTextColor(theme.subtext);
                bubble.addView(editedLbl);
            }
            if (adapter != null && adapter.pinnedMessageIds.contains(msg.id)) {
                TextView pinLbl = new TextView(activity);
                pinLbl.setText("📌 " + HarpyI18n.t("dm.pinned_label", "pinned"));
                pinLbl.setTextSize(10);
                pinLbl.setTextColor(theme.primary);
                bubble.addView(pinLbl);
            }

            // 3. Structured attachments (Media / Link Card / Shared Post)
            for (int i = 0; i < msg.attachments.size(); i++) {
                final MessagesModel.Attachment att = msg.attachments.get(i);
                View attView = buildAttachmentView(msg, att, maxW);
                if (attView != null) {
                    LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, -2);
                    if (bubble.getChildCount() > 0) ap.topMargin = dp(8);
                    bubble.addView(attView, ap);
                }
            }

            bubble.setMinimumWidth(dp(48));
            bubbleWrap.addView(bubble, new LinearLayout.LayoutParams(-2, -2));

            // 4. Reactions pill row
            if (!msg.reactions.isEmpty()) {
                LinearLayout reactRow = new LinearLayout(activity);
                reactRow.setOrientation(LinearLayout.HORIZONTAL);
                reactRow.setPadding(dp(8), dp(3), dp(8), dp(3));
                GradientDrawable reactBg = new GradientDrawable();
                reactBg.setColor(theme.alternateCard);
                reactBg.setCornerRadius(dp(12));
                reactBg.setStroke(dp(1), theme.divider);
                reactRow.setBackground(reactBg);

                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < msg.reactions.size() && i < 6; i++) {
                    if (i > 0) sb.append(" ");
                    sb.append(msg.reactions.get(i));
                }
                TextView rtv = new TextView(activity);
                rtv.setText(sb.toString());
                rtv.setTextSize(13);
                rtv.setTextColor(theme.text);
                reactRow.addView(rtv);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-2, -2);
                rlp.topMargin = dp(3);
                bubbleWrap.addView(reactRow, rlp);
            }

            // 5. Outgoing status indicator
            if (msg.outgoing && (msg.pending || position == messages.size() - 1)
                    && msg.status != null && !msg.status.isEmpty()) {
                TextView status = new TextView(activity);
                status.setText(msg.status);
                status.setTextSize(11);
                status.setTypeface(Fonts.openSans(activity, false));
                status.setTextColor(theme.subtext);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
                sp.topMargin = dp(3);
                bubbleWrap.addView(status, sp);
            }

            item.addView(bubbleWrap, new LinearLayout.LayoutParams(-1, -2));
            return item;
        }
    }

    private View buildCallCard(final MessagesModel.Message msg) {
        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.HORIZONTAL);
        outer.setGravity(Gravity.CENTER);
        outer.setPadding(0, dp(4), 0, dp(4));

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(10), dp(14), dp(10));
        boolean missed = msg.entryKind == MessagesModel.Message.ENTRY_CALL_MISSED;
        boolean started = msg.entryKind == MessagesModel.Message.ENTRY_CALL_STARTED;
        int accent = missed ? theme.error : (started ? 0xFF2ECC71 : theme.accent);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(14));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(accent, 0x55));
        card.setBackground(bg);

        FrameLayout iconSlot = new FrameLayout(activity);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setShape(GradientDrawable.OVAL);
        ibg.setColor(HarpyTheme.withAlpha(accent, 0x22));
        iconSlot.setBackground(ibg);
        iconSlot.addView(HarpyIcons.create(activity,
                msg.callAudioOnly ? HarpyIcons.Icon.PHONE : HarpyIcons.Icon.VIDEO,
                dp(17), accent),
                new FrameLayout.LayoutParams(dp(17), dp(17), Gravity.CENTER));
        card.addView(iconSlot, new LinearLayout.LayoutParams(dp(34), dp(34)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        String label;
        if (missed) {
            label = HarpyI18n.t(msg.callAudioOnly
                    ? "chat.call_missed_audio" : "chat.call_missed_video",
                    msg.callAudioOnly ? "missed audio call" : "missed video call");
        } else if (started) {
            label = HarpyI18n.t(msg.callAudioOnly
                    ? "chat.call_started_audio" : "chat.call_started_video",
                    msg.callAudioOnly ? "audio call started" : "video call started");
        } else {
            label = HarpyI18n.t(msg.callAudioOnly
                    ? "chat.call_ended_audio" : "chat.call_ended_video",
                    msg.callAudioOnly ? "audio call" : "video call");
        }
        title.setText(label);
        title.setTextSize(13.5f + theme.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, true));
        title.setTextColor(missed ? theme.error : theme.text);
        texts.addView(title);

        if (msg.callDurationSeconds > 0L) {
            TextView dur = new TextView(activity);
            dur.setText(formatCallDuration(msg.callDurationSeconds));
            dur.setTextSize(12);
            dur.setTypeface(Fonts.openSans(activity, false));
            dur.setTextColor(theme.subtext);
            texts.addView(dur);
        }
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.leftMargin = dp(10);
        tlp.rightMargin = dp(12);
        card.addView(texts, tlp);

        if (!conversation.isGroup && !conversation.peerUserId.isEmpty()) {
            TextView action = new TextView(activity);
            action.setText(started
                    ? HarpyI18n.t("chat.call_join", "join")
                    : HarpyI18n.t("chat.call_back", "call back"));
            action.setTextSize(12);
            action.setTypeface(Fonts.comfortaa(activity, true));
            action.setTextColor(accent);
            action.setPadding(dp(10), dp(5), dp(10), dp(5));
            action.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, HarpyTheme.withAlpha(accent, 0x1A),
                    0, 0, 999, HarpyTheme.withAlpha(accent, 0x33)));
            action.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchCall(msg.callAudioOnly);
                }
            });
            card.addView(action, new LinearLayout.LayoutParams(-2, -2));
        }
        outer.addView(card, new LinearLayout.LayoutParams(-2, -2));
        return outer;
    }

    private static String formatCallDuration(long seconds) {
        long h = seconds / 3600L;
        long m = (seconds % 3600L) / 60L;
        long s = seconds % 60L;
        if (h > 0L) {
            return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        }
        return String.format(Locale.US, "%d:%02d", m, s);
    }

    private View buildAttachmentView(final MessagesModel.Message msg,
                                     final MessagesModel.Attachment att, int maxW) {
        if (att == null) return null;
        if (att.kind == MessagesModel.Attachment.KIND_MEDIA) {
            if (att.isAudio()) {
                return buildAudioAttachmentView(msg, att, maxW);
            }
            return buildMediaAttachmentView(msg, att, maxW);
        }
        if (att.kind == MessagesModel.Attachment.KIND_LINK_CARD) {
            return buildLinkCardView(att, maxW, msg.outgoing);
        }
        if (att.kind == MessagesModel.Attachment.KIND_POST) {
            return buildSharedPostView(att, maxW, msg.outgoing);
        }
        return null;
    }

    private View buildMediaAttachmentView(final MessagesModel.Message msg,
                                          final MessagesModel.Attachment att, int maxW) {
        int cardW = Math.min(dp(220), maxW - dp(28));
        int cardH = dp(160);
        FrameLayout frame = new FrameLayout(activity);
        frame.setLayoutParams(new LinearLayout.LayoutParams(cardW, cardH));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.text, 0x14));
        bg.setCornerRadius(dp(10));
        frame.setBackground(bg);
        if (Build.VERSION.SDK_INT >= 21) {
            frame.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(10));
                }
            });
            frame.setClipToOutline(true);
        }

        final ImageView image = new ImageView(activity);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(image, new FrameLayout.LayoutParams(-1, -1));

        final boolean hasLocal = att.localPath != null && !att.localPath.isEmpty()
                && new File(att.localPath).exists();
        final boolean hasRemote = (att.url != null && !att.url.isEmpty())
                || (att.previewUrl != null && !att.previewUrl.isEmpty());

        if (hasLocal) {
            if (att.isGif() && !att.localPath.toLowerCase(Locale.ROOT).endsWith(".mp4")) {
                MediaResolver.loadAnimatedGif(Uri.fromFile(new File(att.localPath)).toString(), image);
            } else {
                loadLocalFileInto(att.localPath, image, cardW);
            }
        } else if (hasRemote) {
            String targetUrl = !att.previewUrl.isEmpty() ? att.previewUrl : att.url;
            if (att.isGif()
                    && MediaResolver.routeForViewer(targetUrl, "gif") == MediaResolver.ViewerRoute.GIF_IMAGE) {
                MediaResolver.loadAnimatedGif(targetUrl, image);
            } else {
                ImageLoader.load(targetUrl, image);
            }
            if (!att.mediaHashKey.isEmpty() && HarpyBackend.get().dm().isReady()) {
                triggerEncryptedMediaDecrypt(msg, att);
            }
        } else if (!att.mediaHashKey.isEmpty() && HarpyBackend.get().dm().isReady()) {
            // Show spinner and request decryption for encrypted media.
            HarpySpinner spinner = new HarpySpinner(activity, theme);
            FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(dp(28), dp(28));
            sp.gravity = Gravity.CENTER;
            frame.addView(spinner, sp);
            triggerEncryptedMediaDecrypt(msg, att);
        } else {
            ImageView ph = HarpyIcons.create(activity, HarpyIcons.Icon.PHOTO, dp(28), theme.subtext);
            FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(dp(28), dp(28));
            pp.gravity = Gravity.CENTER;
            frame.addView(ph, pp);
        }

        if (att.isVideo() || att.isGif()) {
            TextView badge = new TextView(activity);
            badge.setText(att.isGif() ? "GIF" : formatDuration(att.durationMs));
            badge.setTextSize(11);
            badge.setTypeface(Fonts.openSans(activity, true));
            badge.setTextColor(Color.WHITE);
            badge.setPadding(dp(7), dp(3), dp(7), dp(3));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(0x99000000);
            badgeBg.setCornerRadius(dp(6));
            badge.setBackground(badgeBg);
            FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2);
            bp.gravity = Gravity.BOTTOM | Gravity.START;
            bp.leftMargin = dp(8);
            bp.bottomMargin = dp(8);
            frame.addView(badge, bp);
        }

        frame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hasLocal) {
                    String localUrl = Uri.fromFile(new File(att.localPath)).toString();
                    String kind = att.isGif() ? "gif" : att.isVideo() ? "video" : "image";
                    TweetModel temp = new TweetModel();
                    java.util.List<TweetModel.MediaItem> items = new ArrayList<>();
                    items.add(new TweetModel.MediaItem(localUrl, kind, localUrl, att.durationMs, 0f));
                    temp.setMediaItems(items);
                    NavIntents.openMedia(activity, temp, 0);
                } else if (hasRemote) {
                    String remoteUrl = !att.url.isEmpty() ? att.url : att.previewUrl;
                    String kind = att.isGif() ? "gif" : att.isVideo() ? "video" : "image";
                    TweetModel temp = new TweetModel();
                    java.util.List<TweetModel.MediaItem> items = new ArrayList<>();
                    items.add(new TweetModel.MediaItem(remoteUrl, kind, remoteUrl, att.durationMs, 0f));
                    temp.setMediaItems(items);
                    NavIntents.openMedia(activity, temp, 0);
                } else if (!att.mediaHashKey.isEmpty() && HarpyBackend.get().dm().isReady()) {
                    resolvingMediaKeys.remove(msg.id + ":" + att.attachmentId);
                    triggerEncryptedMediaDecrypt(msg, att);
                }
            }
        });
        return frame;
    }

    private void triggerEncryptedMediaDecrypt(final MessagesModel.Message msg,
                                              final MessagesModel.Attachment att) {
        final String key = msg.id + ":" + att.attachmentId;
        if (!resolvingMediaKeys.add(key)) return;
        HarpyBackend.get().dm().resolveEncryptedMedia(activity, conversation.conversationId, msg, att,
                new BackendTypes.Callback<String>() {
                    @Override
                    public void onSuccess(String localPath) {
                        resolvingMediaKeys.remove(key);
                        if (destroyed) return;
                        if (localPath != null && !localPath.isEmpty()) {
                            att.localPath = localPath;
                            if (adapter != null) adapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        resolvingMediaKeys.remove(key);
                        // Render placeholder for unavailable encrypted attachment.
                    }
                });
    }

    private View buildLinkCardView(final MessagesModel.Attachment att, int maxW,
                                   final boolean outgoing) {
        int cardW = Math.min(dp(240), maxW - dp(28));
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutParams(new LinearLayout.LayoutParams(cardW, -2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), theme.divider);
        card.setBackground(bg);

        if (att.previewUrl != null && !att.previewUrl.isEmpty()) {
            ImageView banner = new ImageView(activity);
            banner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            card.addView(banner, new LinearLayout.LayoutParams(-1, dp(110)));
            ImageLoader.load(att.previewUrl, banner);
        }

        LinearLayout meta = new LinearLayout(activity);
        meta.setOrientation(LinearLayout.VERTICAL);
        meta.setPadding(dp(10), dp(8), dp(10), dp(8));

        if (!att.title.isEmpty()) {
            TextView title = new TextView(activity);
            title.setText(att.title);
            title.setTextSize(13 + theme.fontDelta);
            title.setTypeface(Fonts.openSans(activity, true));
            title.setTextColor(theme.text);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            meta.addView(title);
        }

        String hostLabel = !att.hostname.isEmpty() ? att.hostname : att.url;
        if (!hostLabel.isEmpty()) {
            TextView hostTv = new TextView(activity);
            hostTv.setText(hostLabel);
            hostTv.setTextSize(12);
            hostTv.setTypeface(Fonts.openSans(activity, false));
            hostTv.setTextColor(theme.accent);
            hostTv.setSingleLine(true);
            hostTv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
            if (!att.title.isEmpty()) hp.topMargin = dp(3);
            meta.addView(hostTv, hp);
        }
        card.addView(meta);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLinkTap(att.url, outgoing);
            }
        });
        return card;
    }

    private View buildSharedPostView(final MessagesModel.Attachment att, int maxW,
                                     final boolean outgoing) {
        int cardW = Math.min(dp(248), maxW - dp(24));
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setLayoutParams(new LinearLayout.LayoutParams(cardW, -2));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), theme.divider);
        card.setBackground(bg);

        TweetModel preview = att.postId > 0L ? sharedPostCache.get(att.postId) : null;
        if (preview == null && att.postId > 0L) {
            requestSharedPostPreview(att.postId);
        }

        if (preview != null) {
            LinearLayout head = new LinearLayout(activity);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            if (preview.avatarUrl != null && !preview.avatarUrl.isEmpty()) {
                ImageView avatar = new ImageView(activity);
                avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
                if (Build.VERSION.SDK_INT >= 21) {
                    avatar.setOutlineProvider(new ViewOutlineProvider() {
                        @Override
                        public void getOutline(View view, Outline outline) {
                            outline.setOval(0, 0, view.getWidth(), view.getHeight());
                        }
                    });
                    avatar.setClipToOutline(true);
                }
                head.addView(avatar, new LinearLayout.LayoutParams(dp(24), dp(24)));
                ImageLoader.load(preview.avatarUrl, avatar);
            }
            String authorDisplay = !preview.authorName.isEmpty()
                    ? preview.authorName : preview.authorHandle;
            if (!preview.authorHandle.isEmpty() && !preview.authorName.isEmpty()) {
                authorDisplay = preview.authorName + " @" + preview.authorHandle;
            }
            TextView authorView = new TextView(activity);
            authorView.setText(authorDisplay);
            authorView.setTextSize(13 + theme.fontDelta);
            authorView.setTypeface(Fonts.openSans(activity, true));
            authorView.setTextColor(theme.text);
            authorView.setSingleLine(true);
            authorView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, -2, 1f);
            ap.leftMargin = dp(8);
            head.addView(authorView, ap);
            card.addView(head, new LinearLayout.LayoutParams(-1, -2));

            if (preview.text != null && !preview.text.isEmpty()) {
                TextView body = new TextView(activity);
                body.setText(preview.text);
                body.setTextSize(13 + theme.fontDelta);
                body.setTypeface(Fonts.openSans(activity, false));
                body.setTextColor(theme.text);
                body.setMaxLines(4);
                body.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
                bp.topMargin = dp(6);
                card.addView(body, bp);
            }
            if (preview.mediaUrls != null && !preview.mediaUrls.isEmpty()) {
                ImageView thumb = new ImageView(activity);
                thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
                if (Build.VERSION.SDK_INT >= 21) {
                    final int rad = dp(8);
                    thumb.setOutlineProvider(new ViewOutlineProvider() {
                        @Override
                        public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rad);
                        }
                    });
                    thumb.setClipToOutline(true);
                }
                LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(112));
                tp.topMargin = dp(6);
                card.addView(thumb, tp);
                ImageLoader.load(preview.mediaUrls.get(0), thumb, theme);
            }
        } else {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.BUBBLE_LEFT,
                    dp(18), theme.accent);
            row.addView(icon, new LinearLayout.LayoutParams(dp(18), dp(18)));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView label = new TextView(activity);
            label.setText(HarpyI18n.t("chat.shared_post_title", "shared post"));
            label.setTextSize(13 + theme.fontDelta);
            label.setTypeface(Fonts.openSans(activity, true));
            label.setTextColor(theme.text);
            texts.addView(label);

            TextView sub = new TextView(activity);
            sub.setText(HarpyI18n.t("chat.tap_to_view_post", "tap to view tweet"));
            sub.setTextSize(12);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.accent);
            texts.addView(sub);

            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
            tp.leftMargin = dp(10);
            row.addView(texts, tp);
            card.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (att.postId > 0L) {
                    host.openTweetById(att.postId);
                } else if (!att.url.isEmpty()) {
                    handleLinkTap(att.url, outgoing);
                }
            }
        });
        return card;
    }

    private void requestSharedPostPreview(final long postId) {
        if (postId <= 0L || sharedPostCache.containsKey(postId)
                || !sharedPostLoading.add(postId) || !HarpyBackend.isReady()) {
            return;
        }
        HarpyBackend.get().timelines().fetchConversation(postId, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> result) {
                        final java.util.List<TweetModel> items = result.items;

                        if (destroyed) return;
                        TweetModel match = null;
                        if (items != null) {
                            for (TweetModel item : items) {
                                if (item != null && item.tweetId == postId) {
                                    match = item;
                                    break;
                                }
                            }
                            if (match == null && !items.isEmpty()) {
                                match = items.get(0);
                            }
                        }
                        final TweetModel resolved = match;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                sharedPostLoading.remove(postId);
                                if (destroyed || resolved == null) return;
                                sharedPostCache.put(postId, resolved);
                                if (adapter != null) adapter.notifyDataSetChanged();
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final java.util.List<TweetModel> items = java.util.Collections.<TweetModel>emptyList();

                        if (destroyed) return;
                        TweetModel match = null;
                        if (items != null) {
                            for (TweetModel item : items) {
                                if (item != null && item.tweetId == postId) {
                                    match = item;
                                    break;
                                }
                            }
                            if (match == null && !items.isEmpty()) {
                                match = items.get(0);
                            }
                        }
                        final TweetModel resolved = match;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                sharedPostLoading.remove(postId);
                                if (destroyed || resolved == null) return;
                                sharedPostCache.put(postId, resolved);
                                if (adapter != null) adapter.notifyDataSetChanged();
                            }
                        });
                    
                    }
                });
    }

    private CharSequence linkifyText(String text, final boolean outgoing) {
        SpannableString ss = new SpannableString(text);
        Matcher m = URL_PATTERN.matcher(text);
        while (m.find()) {
            final String url = m.group();
            int start = m.start();
            int end = m.end();
            ss.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    handleLinkTap(url, outgoing);
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    ds.setColor(theme.accent);
                    ds.setUnderlineText(true);
                }
            }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return ss;
    }

    private void loadLocalFileInto(final String path, final ImageView target, final int reqWidth) {
        Bitmap cached;
        synchronized (localBitmapCache) {
            cached = localBitmapCache.get(path);
        }
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        target.setTag(path);
        decodePool.execute(new Runnable() {
            @Override
            public void run() {
                final Bitmap bmp = decodeFileSampled(path, Math.max(200, reqWidth));
                if (bmp != null) {
                    synchronized (localBitmapCache) {
                        if (localBitmapCache.size() > 24) localBitmapCache.clear();
                        localBitmapCache.put(path, bmp);
                    }
                }
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed || bmp == null) return;
                        if (path.equals(target.getTag())) {
                            target.setImageBitmap(bmp);
                        }
                    }
                });
            }
        });
    }

    private Bitmap decodeFileSampled(String path, int maxDim) {
        if (path != null && path.toLowerCase(Locale.ROOT).endsWith(".mp4")) {
            android.media.MediaMetadataRetriever mmr = new android.media.MediaMetadataRetriever();
            try {
                mmr.setDataSource(path);
                Bitmap frame = mmr.getFrameAtTime(0);
                if (frame != null) return frame;
            } catch (Throwable ignored) {
            } finally {
                try {
                    mmr.release();
                } catch (Throwable ignored) {
                }
            }
        }
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, opts);
            int sample = 1;
            int maxSide = Math.max(opts.outWidth, opts.outHeight);
            while (maxSide / sample > maxDim * 2) sample *= 2;
            BitmapFactory.Options dec = new BitmapFactory.Options();
            dec.inSampleSize = sample;
            return BitmapFactory.decodeFile(path, dec);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Bitmap decodeUriThumbnail(Uri uri, int maxDim) {
        InputStream in = null;
        try {
            in = activity.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 4;
            Bitmap bmp = BitmapFactory.decodeStream(in, null, opts);
            if (bmp == null) return null;
            return Bitmap.createScaledBitmap(bmp, maxDim, maxDim, true);
        } catch (Throwable ignored) {
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String formatDuration(long ms) {
        if (ms <= 0L) return "VIDEO";
        long totalSec = ms / 1000L;
        long m = totalSec / 60L;
        long s = totalSec % 60L;
        return String.format(Locale.US, "%d:%02d", m, s);
    }

    private GradientDrawable inputBg(int strokeDp, int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(strokeDp)), color);
        return bg;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (rootView == null) return;
        String draft = inputField != null ? inputField.getText().toString() : "";
        buildContent();
        if (inputField != null && !draft.isEmpty()) {
            inputField.setText(draft);
            inputField.setSelection(draft.length());
        }
    }

    MessagesModel.Conversation getConversation() {
        return conversation;
    }

    void setInlineBackHandler(Runnable handler) {
        inlineBackHandler = handler;
    }

    private void handleBackAction() {
        if (inlineBackHandler != null) {
            inlineBackHandler.run();
            return;
        }
        if (host != null) host.onChatBack();
    }

    @Override
    public String routeKey() {
        String id = conversation != null && conversation.conversationId != null
                ? conversation.conversationId.trim() : "";
        return id.isEmpty() ? "" : "chat:" + id;
    }

    @Override
    public boolean onBackPressed() {
        handleBackAction();
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        if (requestCode == REQUEST_RECORD_AUDIO && !destroyed) {
            if (grantResults != null && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startVoiceRecording();
            } else {
                voiceHoldActive = false;
                voiceHoldCancelPending = false;
            }
        }
    }

    @Override
    public void onHide() {
        uiHandler.removeCallbacks(voiceHoldRunnable);
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        uiHandler.removeCallbacks(voiceHoldRunnable);
        uiHandler.removeCallbacks(recordTick);
        stopVoicePreviewPlayer();
        releaseVoiceRecorder(true);
        previewingVoice = false;
        recordedDurationSec = 0L;
        stopActiveAudio();
        HarpyBackend.get().dm().removeConversationsListener(storeListener);
        decodePool.shutdownNow();
    }

    // ---- Advanced DM UI helpers ----

    void openSearchBar() {
        if (searchBar == null) return;
        searchBar.setVisibility(View.VISIBLE);
        if (searchInput != null) searchInput.requestFocus();
    }

    void jumpToMessage(String messageId) {
        if (messageId == null || messageId.isEmpty() || adapter == null || listView == null) return;
        for (int i = 0; i < adapter.messages.size(); i++) {
            MessagesModel.Message m = adapter.messages.get(i);
            if (m != null && messageId.equals(m.id)) {
                highlightedMessageId = messageId;
                final int pos = i;
                adapter.notifyDataSetChanged();
                listView.post(new Runnable() {
                    @Override
                    public void run() {
                        if (!destroyed && listView != null) {
                            listView.setSelection(pos);
                        }
                    }
                });
                return;
            }
        }
        HarpyToast.show(activity, theme,
                HarpyI18n.t("dm.message_not_loaded", "message not loaded yet"), false);
    }

    private LinearLayout buildRequestBanner() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(dp(14), dp(10), dp(14), dp(10));
        bar.setBackgroundColor(HarpyTheme.withAlpha(theme.primary, 0x18));

        TextView msg = new TextView(activity);
        msg.setText(HarpyI18n.t("dm.request_banner", "message request — accept to move to inbox"));
        msg.setTextSize(12);
        msg.setTypeface(Fonts.openSans(activity, false));
        msg.setTextColor(theme.text);
        bar.addView(msg);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(8);

        row.addView(bannerPill(HarpyI18n.t("dm.accept", "accept"), theme.primary, theme.onPrimary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        DmLocalPrefs.markRequestAccepted(activity, conversation.conversationId);
                        updateRequestBanner();
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("dm.request_accepted", "request accepted"), false);
                    }
                }));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-2, -2);
        bLp.leftMargin = dp(8);
        row.addView(bannerPill(HarpyI18n.t("dm.block", "block"),
                HarpyTheme.withAlpha(theme.error, 0x22), theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (conversation.peerUserId != null && !conversation.peerUserId.isEmpty()) {
                            HarpyBackend.get().users().setBlocking(conversation.peerUserId, true, null);
                        }
                        DmLocalPrefs.markRequestBlocked(activity, conversation.conversationId);
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("dm.request_blocked", "blocked & removed"), false);
                        handleBackAction();
                    }
                }), bLp);
        LinearLayout.LayoutParams rpLp = new LinearLayout.LayoutParams(-2, -2);
        rpLp.leftMargin = dp(8);
        row.addView(bannerPill(HarpyI18n.t("dm.report", "report conversation"),
                theme.card, theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        NavIntents.openLink(activity,
                                "https://x.com/i/safety/report_story?source=dm&conversation_id="
                                        + conversation.conversationId);
                    }
                }), rpLp);

        bar.addView(row, rlp);
        bar.setVisibility(View.GONE);
        return bar;
    }

    private TextView bannerPill(String text, int bgColor, int fgColor, View.OnClickListener click) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(12);
        tv.setTypeface(Fonts.openSans(activity, true));
        tv.setTextColor(fgColor);
        tv.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(10));
        tv.setBackground(bg);
        tv.setOnClickListener(click);
        return tv;
    }

    private void updateRequestBanner() {
        if (requestBanner == null) return;
        boolean show = conversation != null && conversation.isRequest
                && !DmLocalPrefs.isRequestAccepted(activity, conversation.conversationId);
        requestBanner.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private LinearLayout buildSearchBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(dp(12), dp(6), dp(12), dp(6));
        bar.setBackgroundColor(theme.card);

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        searchInput = new EditText(activity);
        searchInput.setSingleLine(true);
        searchInput.setBackground(null);
        searchInput.setHint(HarpyI18n.t("dm.search_messages", "search messages"));
        searchInput.setHintTextColor(theme.subtext);
        searchInput.setTextColor(theme.text);
        searchInput.setTextSize(14);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                recomputeSearchMatches();
                if (!searchMatchIndices.isEmpty()) {
                    searchMatchCursor = searchMatchIndices.size() - 1;
                    focusSearchMatch();
                } else {
                    highlightedMessageId = "";
                    if (adapter != null) adapter.notifyDataSetChanged();
                }
            }
        });
        inputRow.addView(searchInput, new LinearLayout.LayoutParams(0, -2, 1f));

        searchCountView = new TextView(activity);
        searchCountView.setTextSize(12);
        searchCountView.setTextColor(theme.subtext);
        searchCountView.setPadding(dp(6), 0, dp(6), 0);
        inputRow.addView(searchCountView);

        String dbLabel = HarpyI18n.t("dm.search_db", "search all saved");
        ImageView dbBtn = HarpyIcons.create(activity, HarpyIcons.Icon.HISTORY, dp(16), theme.accent);
        dbBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        HarpyA11y.button(dbBtn, dbLabel);
        dbBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runDbMessageSearch(searchInput != null ? searchInput.getText().toString() : searchQuery);
            }
        });
        inputRow.addView(dbBtn, new LinearLayout.LayoutParams(dp(28), dp(28)));

        ImageView prevBtn = HarpyIcons.create(activity, HarpyIcons.Icon.ARROW_UP, dp(16), theme.text);
        prevBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        prevBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (searchMatchIndices.isEmpty()) return;
                searchMatchCursor = (searchMatchCursor - 1 + searchMatchIndices.size())
                        % searchMatchIndices.size();
                focusSearchMatch();
            }
        });
        inputRow.addView(prevBtn, new LinearLayout.LayoutParams(dp(28), dp(28)));

        ImageView nextBtn = HarpyIcons.create(activity, HarpyIcons.Icon.CHEVRON_DOWN, dp(16), theme.text);
        nextBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (searchMatchIndices.isEmpty()) return;
                searchMatchCursor = (searchMatchCursor + 1) % searchMatchIndices.size();
                focusSearchMatch();
            }
        });
        inputRow.addView(nextBtn, new LinearLayout.LayoutParams(dp(28), dp(28)));

        ImageView closeBtn = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(16), theme.subtext);
        closeBtn.setPadding(dp(6), dp(6), dp(6), dp(6));
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchQuery = "";
                highlightedMessageId = "";
                if (searchInput != null) searchInput.setText("");
                if (searchDbHint != null) searchDbHint.setVisibility(View.GONE);
                if (searchLoadOlderHint != null) searchLoadOlderHint.setVisibility(View.GONE);
                searchBar.setVisibility(View.GONE);
                if (adapter != null) adapter.notifyDataSetChanged();
            }
        });
        inputRow.addView(closeBtn, new LinearLayout.LayoutParams(dp(28), dp(28)));
        bar.addView(inputRow, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout hintsRow = new LinearLayout(activity);
        hintsRow.setOrientation(LinearLayout.HORIZONTAL);
        hintsRow.setGravity(Gravity.CENTER_VERTICAL);

        searchDbHint = new TextView(activity);
        searchDbHint.setText(dbLabel);
        searchDbHint.setTextSize(12);
        searchDbHint.setTypeface(Fonts.openSans(activity, true));
        searchDbHint.setTextColor(theme.accent);
        searchDbHint.setPadding(dp(2), dp(4), dp(12), dp(2));
        searchDbHint.setVisibility(View.GONE);
        HarpyA11y.button(searchDbHint, dbLabel);
        searchDbHint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runDbMessageSearch(searchInput != null ? searchInput.getText().toString() : searchQuery);
            }
        });
        hintsRow.addView(searchDbHint, new LinearLayout.LayoutParams(-2, -2));

        String olderLabel = HarpyI18n.t("dm.search_load_older", "load older history & search");
        searchLoadOlderHint = new TextView(activity);
        searchLoadOlderHint.setText(olderLabel);
        searchLoadOlderHint.setTextSize(12);
        searchLoadOlderHint.setTypeface(Fonts.openSans(activity, true));
        searchLoadOlderHint.setTextColor(theme.accent);
        searchLoadOlderHint.setPadding(dp(2), dp(4), dp(2), dp(2));
        searchLoadOlderHint.setVisibility(View.GONE);
        HarpyA11y.button(searchLoadOlderHint, olderLabel);
        searchLoadOlderHint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadOlderAndResearch();
            }
        });
        hintsRow.addView(searchLoadOlderHint, new LinearLayout.LayoutParams(-2, -2));

        bar.addView(hintsRow, new LinearLayout.LayoutParams(-1, -2));

        bar.setVisibility(View.GONE);
        return bar;
    }

    private void loadOlderAndResearch() {
        if (destroyed || loadingOlderHistory || !hasOlderHistory) return;
        if (conversation == null || conversation.conversationId == null
                || conversation.conversationId.isEmpty()
                || conversation.messages == null || conversation.messages.isEmpty()) {
            return;
        }
        if (!HarpyBackend.isInstalled()) return;
        final MessagesModel.Message oldest = conversation.messages.get(0);
        final long oldestTs = oldest.timestampMs;
        final long oldestSeq = oldest.sequenceNumber;
        loadingOlderHistory = true;
        if (searchLoadOlderHint != null) {
            searchLoadOlderHint.setEnabled(false);
            searchLoadOlderHint.setText(HarpyI18n.t("common.loading", "loading..."));
        }
        HarpyBackend.get().dm().loadOlderMessages(activity, conversation.conversationId,
                oldestTs, oldestSeq,
                new BackendTypes.Callback<List<MessagesModel.Message>>() {
                    @Override
                    public void onSuccess(final List<MessagesModel.Message> older) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingOlderHistory = false;
                                if (destroyed) return;
                                List<MessagesModel.Message> fresh = new ArrayList<MessagesModel.Message>();
                                if (older != null) {
                                    for (int i = 0; i < older.size(); i++) {
                                        MessagesModel.Message item = older.get(i);
                                        if (item == null) continue;
                                        boolean strictlyBefore = item.timestampMs < oldestTs
                                                || (item.timestampMs == oldestTs
                                                        && oldestSeq > 0L
                                                        && item.sequenceNumber < oldestSeq);
                                        if (strictlyBefore) fresh.add(item);
                                    }
                                }
                                if (fresh.isEmpty()) {
                                    hasOlderHistory = false;
                                    updateSearchCountLabel();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("dm.search_no_more_history",
                                                    "no older messages available"), false);
                                    return;
                                }
                                conversation.messages.addAll(0, fresh);
                                if (adapter != null) adapter.setMessages(conversation.messages);
                                if (searchLoadOlderHint != null) {
                                    searchLoadOlderHint.setEnabled(true);
                                    searchLoadOlderHint.setText(HarpyI18n.t(
                                            "dm.search_load_older",
                                            "load older history & search"));
                                }
                                recomputeSearchMatches();
                                if (!searchMatchIndices.isEmpty()) {
                                    searchMatchCursor = 0;
                                    focusSearchMatch();
                                }
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.tf("dm.search_loaded_more",
                                                "loaded %d older message(s)",
                                                Integer.valueOf(fresh.size())), false);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingOlderHistory = false;
                                if (destroyed) return;
                                if (searchLoadOlderHint != null) {
                                    searchLoadOlderHint.setEnabled(true);
                                    searchLoadOlderHint.setText(HarpyI18n.t(
                                            "dm.search_load_older",
                                            "load older history & search"));
                                }
                                updateSearchCountLabel();
                            }
                        });
                    }
                });
    }

    private void runDbMessageSearch(String rawQuery) {
        final String q = rawQuery != null ? rawQuery.trim() : "";
        if (q.isEmpty()) return;
        HarpyBackend.get().dm().searchMessages(activity, conversation.conversationId, q, 100,
                new BackendTypes.Callback<List<MessagesModel.Message>>() {
                    @Override
                    public void onSuccess(final List<MessagesModel.Message> hits) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (hits == null || hits.isEmpty()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("dm.search_db_empty",
                                                    "no matching messages found"),
                                            false);
                                    return;
                                }
                                showDbSearchResultsDialog(hits);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("dm.search_db_empty",
                                                "no matching messages found"),
                                        false);
                            }
                        });
                    }
                });
    }

    private void showDbSearchResultsDialog(final List<MessagesModel.Message> hits) {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];
        SimpleDateFormat dateFmt = new SimpleDateFormat("MMM d, yyyy HH:mm", Locale.US);

        for (int i = 0; i < hits.size(); i++) {
            final MessagesModel.Message msg = hits.get(i);
            if (msg == null) continue;
            if (i > 0) {
                View div = new View(activity);
                div.setBackgroundColor(HarpyTheme.withAlpha(theme.divider, 0x33));
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
                dlp.topMargin = dp(4);
                dlp.bottomMargin = dp(4);
                list.addView(div, dlp);
            }

            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(6), dp(8), dp(6), dp(8));
            row.setBackground(HarpyButtons.transparentRipple(activity, theme, 8));

            String sender;
            if (msg.outgoing) {
                sender = HarpyI18n.t("dm.you", "you");
            } else if (msg.senderName != null && !msg.senderName.isEmpty()) {
                sender = msg.senderName;
            } else if (msg.senderHandle != null && !msg.senderHandle.isEmpty()) {
                sender = "@" + msg.senderHandle;
            } else {
                sender = conversation.title != null ? conversation.title : "";
            }
            String when = msg.timestampMs > 0L ? dateFmt.format(new Date(msg.timestampMs)) : "";
            String headerText = when.isEmpty() ? sender : (sender.isEmpty() ? when : sender + " · " + when);

            TextView header = new TextView(activity);
            header.setText(headerText);
            header.setTextSize(12);
            header.setTypeface(Fonts.comfortaa(activity, true));
            header.setTextColor(theme.accent);
            header.setSingleLine(true);
            header.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(header);

            final String snippet = msg.text != null ? msg.text : "";
            TextView body = new TextView(activity);
            body.setText(snippet);
            body.setTextSize(13.5f + theme.fontDelta);
            body.setTypeface(Fonts.openSans(activity, false));
            body.setTextColor(theme.text);
            body.setMaxLines(2);
            body.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
            blp.topMargin = dp(2);
            row.addView(body, blp);

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (holder[0] != null) holder[0].dismiss();
                    if (isMessageLoaded(msg.id)) {
                        jumpToMessage(msg.id);
                    } else if (!snippet.isEmpty()) {
                        copyToClipboard(snippet);
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("tweet.copied", "copied"), false);
                    }
                }
            });
            list.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }

        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.search_db", "search all saved") + " (" + hits.size() + ")")
                .view(list)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
    }

    private boolean isMessageLoaded(String messageId) {
        if (messageId == null || messageId.isEmpty() || adapter == null) return false;
        for (int i = 0; i < adapter.messages.size(); i++) {
            MessagesModel.Message m = adapter.messages.get(i);
            if (m != null && messageId.equals(m.id)) return true;
        }
        return false;
    }

    private void recomputeSearchMatches() {
        searchMatchIndices.clear();
        if (searchQuery != null && !searchQuery.isEmpty() && adapter != null) {
            for (int i = 0; i < adapter.messages.size(); i++) {
                MessagesModel.Message m = adapter.messages.get(i);
                if (m == null) continue;
                String edited = DmLocalPrefs.getEditedText(
                        activity, conversation.conversationId, m.id);
                String t = edited != null ? edited : m.text;
                if (t != null && t.toLowerCase(Locale.ROOT).contains(searchQuery)) {
                    searchMatchIndices.add(Integer.valueOf(i));
                }
            }
        }
        updateSearchCountLabel();
    }

    private void updateSearchCountLabel() {
        if (searchCountView != null) {
            if (searchQuery == null || searchQuery.isEmpty()) {
                searchCountView.setText("");
            } else if (searchMatchIndices.isEmpty()) {
                searchCountView.setText("0/0");
            } else {
                searchCountView.setText((searchMatchCursor + 1) + "/" + searchMatchIndices.size());
            }
        }
        if (searchDbHint != null) {
            boolean showDbFallback = searchQuery != null && searchQuery.length() >= 2
                    && searchMatchIndices.isEmpty();
            searchDbHint.setVisibility(showDbFallback ? View.VISIBLE : View.GONE);
        }
        if (searchLoadOlderHint != null) {
            boolean showOlder = searchQuery != null && !searchQuery.isEmpty() && hasOlderHistory;
            searchLoadOlderHint.setVisibility(showOlder ? View.VISIBLE : View.GONE);
        }
    }

    private void focusSearchMatch() {
        if (searchMatchIndices.isEmpty() || adapter == null || listView == null) return;
        int idx = searchMatchIndices.get(searchMatchCursor).intValue();
        if (idx >= 0 && idx < adapter.messages.size()) {
            highlightedMessageId = adapter.messages.get(idx).id;
            adapter.notifyDataSetChanged();
            listView.setSelection(idx);
        }
        updateSearchCountLabel();
    }

    private LinearLayout buildPinnedBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(8), dp(14), dp(8));
        bar.setBackgroundColor(HarpyTheme.withAlpha(theme.alternateCard, 0xE6));
        ImageView pinIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PIN, dp(14), theme.primary);
        bar.addView(pinIcon, new LinearLayout.LayoutParams(dp(14), dp(14)));
        pinnedBarText = new TextView(activity);
        pinnedBarText.setTextSize(12);
        pinnedBarText.setTextColor(theme.text);
        pinnedBarText.setSingleLine(true);
        pinnedBarText.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = dp(8);
        bar.addView(pinnedBarText, tlp);
        bar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<String> ids = DmLocalPrefs.getPinnedMessageIds(
                        activity, conversation.conversationId);
                if (!ids.isEmpty()) {
                    jumpToMessage(ids.get(0));
                }
            }
        });
        bar.setVisibility(View.GONE);
        return bar;
    }

    private void updatePinnedBanner() {
        if (pinnedBar == null || pinnedBarText == null) return;
        List<String> ids = DmLocalPrefs.getPinnedMessageIds(activity, conversation.conversationId);
        if (ids.isEmpty()) {
            pinnedBar.setVisibility(View.GONE);
            return;
        }
        String preview = HarpyI18n.tf("dm.pinned_count", "%d pinned", ids.size());
        if (adapter != null) {
            for (MessagesModel.Message m : adapter.messages) {
                if (m != null && ids.contains(m.id) && m.text != null && !m.text.isEmpty()) {
                    preview = m.text;
                    break;
                }
            }
        }
        pinnedBarText.setText(preview);
        pinnedBar.setVisibility(View.VISIBLE);
    }

    private LinearLayout buildReplyComposerBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(6), dp(10), dp(6));
        bar.setBackgroundColor(theme.card);
        View accent = new View(activity);
        accent.setBackgroundColor(DmLocalPrefs.resolveBubbleAccent(
                activity, conversation.conversationId, theme));
        bar.addView(accent, new LinearLayout.LayoutParams(dp(3), dp(24)));
        replyComposerText = new TextView(activity);
        replyComposerText.setTextSize(12);
        replyComposerText.setTextColor(theme.subtext);
        replyComposerText.setSingleLine(true);
        replyComposerText.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, -2, 1f);
        rlp.leftMargin = dp(8);
        bar.addView(replyComposerText, rlp);
        ImageView close = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(16), theme.subtext);
        close.setPadding(dp(6), dp(6), dp(6), dp(6));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearReplyTarget();
            }
        });
        bar.addView(close, new LinearLayout.LayoutParams(dp(28), dp(28)));
        bar.setVisibility(View.GONE);
        return bar;
    }

    private void setReplyTarget(MessagesModel.Message msg) {
        replyingTo = msg;
        if (replyComposerBar == null || replyComposerText == null) return;
        if (msg == null) {
            replyComposerBar.setVisibility(View.GONE);
            return;
        }
        replyComposerText.setText(HarpyI18n.tf("dm.replying_to", "replying: %s",
                truncateText(msg.text, 60)));
        replyComposerBar.setVisibility(View.VISIBLE);
        if (inputField != null) inputField.requestFocus();
    }

    private void clearReplyTarget() {
        replyingTo = null;
        if (replyComposerBar != null) replyComposerBar.setVisibility(View.GONE);
    }

    private LinearLayout buildRecordingBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(8), dp(14), dp(8));
        bar.setVisibility(View.GONE);
        return bar;
    }

    private static final class VoiceWaveformView extends View {
        private static final int BAR_COUNT = 28;
        private final float[] bars = new float[BAR_COUNT];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        VoiceWaveformView(Context context, int color) {
            super(context);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            reset();
        }

        void setColor(int color) {
            paint.setColor(color);
            invalidate();
        }

        void reset() {
            for (int i = 0; i < BAR_COUNT; i++) bars[i] = 0.12f;
            invalidate();
        }

        void pushAmplitude(int maxAmp) {
            System.arraycopy(bars, 1, bars, 0, BAR_COUNT - 1);
            float norm = (float) Math.sqrt(Math.max(0, maxAmp) / 18000.0);
            if (norm > 1f) norm = 1f;
            if (norm < 0.12f) norm = 0.12f;
            bars[BAR_COUNT - 1] = norm;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float slotW = (float) w / BAR_COUNT;
            float barW = Math.max(2f, slotW * 0.52f);
            float radius = barW * 0.5f;
            float cy = h * 0.5f;
            float maxH = h * 0.88f;
            for (int i = 0; i < BAR_COUNT; i++) {
                float bh = Math.max(barW, maxH * bars[i]);
                float left = i * slotW + (slotW - barW) * 0.5f;
                rect.set(left, cy - bh * 0.5f, left + barW, cy + bh * 0.5f);
                canvas.drawRoundRect(rect, radius, radius, paint);
            }
        }
    }

    private void updateVoiceHoldHint() {
        if (recordingHintView == null) return;
        if (!voiceHoldActive) {
            recordingHintView.setVisibility(View.GONE);
            return;
        }
        recordingHintView.setVisibility(View.VISIBLE);
        if (voiceHoldCancelPending) {
            recordingHintView.setText(HarpyI18n.t("dm.voice_release_cancel", "release to cancel"));
            recordingHintView.setTextColor(theme.error);
            if (recordingWaveformView != null) recordingWaveformView.setColor(theme.subtext);
        } else {
            recordingHintView.setText(HarpyI18n.t("dm.voice_slide_cancel", "slide up to cancel"));
            recordingHintView.setTextColor(theme.subtext);
            if (recordingWaveformView != null) recordingWaveformView.setColor(theme.error);
        }
    }

    private void updateRecordingBarUi() {
        if (recordingBar == null) return;
        recordingBar.removeAllViews();
        recordingTimerView = null;
        recordingWaveformView = null;
        recordingHintView = null;
        previewPlayBtn = null;
        previewPlayIcon = null;
        previewPlayLabel = null;

        if (recordingVoice) {
            recordingBar.setBackgroundColor(HarpyTheme.withAlpha(theme.error, 0x1A));

            View dot = new View(activity);
            GradientDrawable dbg = new GradientDrawable();
            dbg.setShape(GradientDrawable.OVAL);
            dbg.setColor(theme.error);
            dot.setBackground(dbg);
            recordingBar.addView(dot, new LinearLayout.LayoutParams(dp(10), dp(10)));

            recordingTimerView = new TextView(activity);
            long elapsedSec = Math.max(0L, (System.currentTimeMillis() - recordStartMs) / 1000L);
            recordingTimerView.setText(formatCallDuration(elapsedSec));
            recordingTimerView.setTextSize(14);
            recordingTimerView.setTypeface(Fonts.openSans(activity, true));
            recordingTimerView.setTextColor(theme.text);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
            tlp.leftMargin = dp(8);
            recordingBar.addView(recordingTimerView, tlp);

            recordingWaveformView = new VoiceWaveformView(activity, theme.error);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, dp(28), 1f);
            wlp.leftMargin = dp(10);
            wlp.rightMargin = dp(8);
            recordingBar.addView(recordingWaveformView, wlp);

            recordingHintView = new TextView(activity);
            recordingHintView.setTextSize(11);
            recordingHintView.setTypeface(Fonts.openSans(activity, true));
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-2, -2);
            hlp.rightMargin = dp(8);
            recordingBar.addView(recordingHintView, hlp);
            updateVoiceHoldHint();

            recordingBar.addView(bannerPill(HarpyI18n.t("common.cancel", "cancel"),
                    theme.card, theme.subtext, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            cancelVoiceRecording();
                        }
                    }));
            LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(-2, -2);
            stopLp.leftMargin = dp(8);
            recordingBar.addView(bannerPill(HarpyI18n.t("chat.voice_stop", "stop"),
                    theme.error, theme.onPrimary, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            stopVoiceRecordingForPreview();
                        }
                    }), stopLp);
            recordingBar.setVisibility(View.VISIBLE);
        } else if (previewingVoice && voiceRecordFile != null) {
            recordingBar.setBackgroundColor(HarpyTheme.withAlpha(theme.primary, 0x14));

            previewPlayBtn = new LinearLayout(activity);
            previewPlayBtn.setOrientation(LinearLayout.HORIZONTAL);
            previewPlayBtn.setGravity(Gravity.CENTER_VERTICAL);
            previewPlayBtn.setPadding(dp(10), dp(6), dp(12), dp(6));
            GradientDrawable pbg = new GradientDrawable();
            pbg.setColor(theme.card);
            pbg.setCornerRadius(dp(10));
            previewPlayBtn.setBackground(pbg);
            previewPlayIcon = HarpyIcons.create(activity,
                    HarpyIcons.Icon.PLAY, dp(16), theme.primary);
            previewPlayBtn.addView(previewPlayIcon, new LinearLayout.LayoutParams(dp(16), dp(16)));
            previewPlayLabel = new TextView(activity);
            previewPlayLabel.setTextSize(12);
            previewPlayLabel.setTypeface(Fonts.openSans(activity, true));
            previewPlayLabel.setTextColor(theme.primary);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-2, -2);
            plp.leftMargin = dp(6);
            previewPlayBtn.addView(previewPlayLabel, plp);
            previewPlayBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleVoicePreviewPlayback();
                }
            });
            updatePreviewPlayState();
            recordingBar.addView(previewPlayBtn, new LinearLayout.LayoutParams(-2, -2));

            recordingTimerView = new TextView(activity);
            recordingTimerView.setText(formatCallDuration(recordedDurationSec));
            recordingTimerView.setTextSize(14);
            recordingTimerView.setTypeface(Fonts.openSans(activity, true));
            recordingTimerView.setTextColor(theme.text);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
            tlp.leftMargin = dp(10);
            recordingBar.addView(recordingTimerView, tlp);

            recordingBar.addView(bannerPill(HarpyI18n.t("chat.voice_discard", "discard"),
                    theme.card, theme.error, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            cancelVoiceRecording();
                        }
                    }));
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(-2, -2);
            sLp.leftMargin = dp(8);
            recordingBar.addView(bannerPill(HarpyI18n.t("dm.send_voice", "send voice"),
                    theme.primary, theme.onPrimary, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            stopAndSendVoiceRecording();
                        }
                    }), sLp);
            recordingBar.setVisibility(View.VISIBLE);
        } else {
            recordingBar.setVisibility(View.GONE);
        }
    }

    private void updatePreviewPlayState() {
        boolean playing = false;
        if (previewPlayer != null) {
            try {
                playing = previewPlayer.isPlaying();
            } catch (Throwable ignored) {
            }
        }
        String label = playing
                ? HarpyI18n.t("chat.voice_pause", "pause")
                : HarpyI18n.t("chat.voice_play", "play");
        if (previewPlayIcon != null) {
            HarpyIcons.setIcon(previewPlayIcon,
                    playing ? HarpyIcons.Icon.PAUSE : HarpyIcons.Icon.PLAY,
                    dp(16), theme.primary);
        }
        if (previewPlayLabel != null) {
            previewPlayLabel.setText(label);
        }
        if (previewPlayBtn != null) {
            HarpyA11y.button(previewPlayBtn, label);
        }
    }

    private void startVoiceRecording() {
        if (recordingVoice) {
            stopVoiceRecordingForPreview();
            return;
        }
        if (previewingVoice) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && activity.checkSelfPermission(
                android.Manifest.permission.RECORD_AUDIO)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(
                    new String[]{android.Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("dm.mic_permission", "microphone permission required"), true);
            return;
        }
        stopActiveAudio();
        stopVoicePreviewPlayer();
        try {
            voiceRecordFile = new File(activity.getCacheDir(),
                    "harpy_voice_" + System.currentTimeMillis() + ".m4a");
            voiceRecorder = new MediaRecorder();
            voiceRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            voiceRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            voiceRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            voiceRecorder.setAudioEncodingBitRate(64000);
            voiceRecorder.setAudioSamplingRate(44100);
            voiceRecorder.setOutputFile(voiceRecordFile.getAbsolutePath());
            voiceRecorder.prepare();
            voiceRecorder.start();
            recordingVoice = true;
            previewingVoice = false;
            recordStartMs = System.currentTimeMillis();
            recordedDurationSec = 0L;
            updateRecordingBarUi();
            if (recordingWaveformView != null) recordingWaveformView.reset();
            uiHandler.removeCallbacks(recordTick);
            uiHandler.post(recordTick);
        } catch (Throwable t) {
            releaseVoiceRecorder(true);
            previewingVoice = false;
            recordedDurationSec = 0L;
            updateRecordingBarUi();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("dm.voice_record_failed", "could not start recording"), true);
        }
    }

    private void stopVoiceRecordingForPreview() {
        uiHandler.removeCallbacks(recordTick);
        if (!recordingVoice) return;
        recordedDurationSec = Math.max(0L, (System.currentTimeMillis() - recordStartMs) / 1000L);
        releaseVoiceRecorder(false);
        if (voiceRecordFile == null || !voiceRecordFile.isFile()
                || voiceRecordFile.length() <= 1024L) {
            if (voiceRecordFile != null) {
                try {
                    voiceRecordFile.delete();
                } catch (Throwable ignored) {
                }
                voiceRecordFile = null;
            }
            previewingVoice = false;
            recordedDurationSec = 0L;
            updateRecordingBarUi();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("dm.voice_too_short", "recording too short"), true);
            return;
        }
        previewingVoice = true;
        updateRecordingBarUi();
    }

    private void toggleVoicePreviewPlayback() {
        if (!previewingVoice || voiceRecordFile == null || !voiceRecordFile.isFile()) {
            cancelVoiceRecording();
            return;
        }
        stopActiveAudio();
        if (previewPlayer != null) {
            try {
                if (previewPlayer.isPlaying()) {
                    previewPlayer.pause();
                } else {
                    previewPlayer.start();
                }
                updatePreviewPlayState();
                return;
            } catch (Throwable ignored) {
                stopVoicePreviewPlayer();
            }
        }
        try {
            previewPlayer = new MediaPlayer();
            previewPlayer.setDataSource(voiceRecordFile.getAbsolutePath());
            previewPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    stopVoicePreviewPlayer();
                }
            });
            previewPlayer.prepare();
            int durMs = previewPlayer.getDuration();
            if (durMs > 0) {
                recordedDurationSec = Math.max(recordedDurationSec, Math.round(durMs / 1000.0));
                if (recordingTimerView != null) {
                    recordingTimerView.setText(formatCallDuration(recordedDurationSec));
                }
            }
            previewPlayer.start();
            updatePreviewPlayState();
        } catch (Throwable t) {
            stopVoicePreviewPlayer();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("dm.voice_play_failed", "could not play voice note"), true);
        }
    }

    private void stopVoicePreviewPlayer() {
        if (previewPlayer != null) {
            try {
                if (previewPlayer.isPlaying()) previewPlayer.stop();
            } catch (Throwable ignored) {
            }
            try {
                previewPlayer.release();
            } catch (Throwable ignored) {
            }
            previewPlayer = null;
        }
        updatePreviewPlayState();
    }

    private void cancelVoiceRecording() {
        uiHandler.removeCallbacks(recordTick);
        stopVoicePreviewPlayer();
        releaseVoiceRecorder(true);
        previewingVoice = false;
        recordedDurationSec = 0L;
        if (recordingBar != null) recordingBar.setVisibility(View.GONE);
    }

    private void stopAndSendVoiceRecording() {
        uiHandler.removeCallbacks(recordTick);
        stopVoicePreviewPlayer();
        previewingVoice = false;
        recordedDurationSec = 0L;
        if (recordingBar != null) recordingBar.setVisibility(View.GONE);
        File file = voiceRecordFile;
        releaseVoiceRecorder(false);
        voiceRecordFile = null;
        if (file == null || !file.isFile() || file.length() <= 1024L) {
            if (file != null) file.delete();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("dm.voice_too_short", "recording too short"), true);
            return;
        }
        final String convId = conversation.conversationId;
        if (!HarpyBackend.get().dm().isReady() || convId == null || convId.isEmpty()) {
            file.delete();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("chat.send_failed", "failed to send message"), true);
            return;
        }
        final File captured = file;
        HarpyToast.show(activity, theme,
                HarpyI18n.t("dm.sending_voice", "sending voice note..."), false);
        HarpyBackend.get().dm().sendMedia(activity, convId, Uri.fromFile(captured),
                "audio/mp4", "", new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean ok) {
                        captured.delete();
                        if (!destroyed) HarpyBackend.get().dm().refresh(activity);
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        captured.delete();
                        if (!destroyed) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("chat.send_failed", "failed to send message"), true);
                        }
                    }
                });
    }

    private void releaseVoiceRecorder(boolean deleteFile) {
        recordingVoice = false;
        if (voiceRecorder != null) {
            try {
                voiceRecorder.stop();
            } catch (Throwable ignored) {
            }
            try {
                voiceRecorder.release();
            } catch (Throwable ignored) {
            }
            voiceRecorder = null;
        }
        if (deleteFile && voiceRecordFile != null) {
            try {
                voiceRecordFile.delete();
            } catch (Throwable ignored) {
            }
            voiceRecordFile = null;
        }
    }

    private View buildAudioAttachmentView(final MessagesModel.Message msg,
                                          final MessagesModel.Attachment att, int maxW) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10), dp(8), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.text, 0x14));
        bg.setCornerRadius(dp(10));
        card.setBackground(bg);
        final String key = msg.id + ":" + att.attachmentId;
        final boolean isPlaying = key.equals(activeAudioKey) && activeAudioPlayer != null;
        final ImageView playIcon = HarpyIcons.create(activity,
                isPlaying ? HarpyIcons.Icon.PAUSE : HarpyIcons.Icon.PLAY,
                dp(20), theme.primary);
        card.addView(playIcon, new LinearLayout.LayoutParams(dp(28), dp(28)));

        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("dm.voice_note", "voice note")
                + (att.durationMs > 0L ? " · " + formatDuration(att.durationMs) : ""));
        label.setTextSize(13);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(8);
        card.addView(label, lp);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleAudioAttachment(key, msg, att, playIcon);
            }
        });
        return card;
    }

    private void toggleAudioAttachment(String key, MessagesModel.Message msg,
                                       MessagesModel.Attachment att, final ImageView icon) {
        if (key.equals(activeAudioKey) && activeAudioPlayer != null) {
            stopActiveAudio();
            HarpyIcons.setIcon(icon, HarpyIcons.Icon.PLAY, dp(20), theme.primary);
            return;
        }
        stopVoicePreviewPlayer();
        stopActiveAudio();
        String path = att.localPath != null && !att.localPath.isEmpty()
                && new File(att.localPath).exists() ? att.localPath : null;
        if (path == null) {
            if (!att.mediaHashKey.isEmpty() && HarpyBackend.get().dm().isReady()) {
                triggerEncryptedMediaDecrypt(msg, att);
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("dm.voice_loading", "loading voice note..."), false);
            }
            return;
        }
        try {
            activeAudioPlayer = new MediaPlayer();
            activeAudioPlayer.setDataSource(path);
            activeAudioPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    stopActiveAudio();
                    if (!destroyed && adapter != null) adapter.notifyDataSetChanged();
                }
            });
            activeAudioPlayer.prepare();
            activeAudioPlayer.start();
            activeAudioKey = key;
            HarpyIcons.setIcon(icon, HarpyIcons.Icon.PAUSE, dp(20), theme.primary);
        } catch (Throwable t) {
            stopActiveAudio();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("dm.voice_play_failed", "could not play voice note"), true);
        }
    }

    private void stopActiveAudio() {
        activeAudioKey = "";
        if (activeAudioPlayer != null) {
            try {
                activeAudioPlayer.stop();
            } catch (Throwable ignored) {
            }
            try {
                activeAudioPlayer.release();
            } catch (Throwable ignored) {
            }
            activeAudioPlayer = null;
        }
    }

    private void showMessageActionsDialog(final MessagesModel.Message msg) {
        if (msg == null) return;
        final String edited = DmLocalPrefs.getEditedText(
                activity, conversation.conversationId, msg.id);
        final String currentText = edited != null ? edited : (msg.text != null ? msg.text : "");
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];

        if (msg.sequenceNumber > 0L) {
            LinearLayout reactRow = new LinearLayout(activity);
            reactRow.setOrientation(LinearLayout.HORIZONTAL);
            reactRow.setGravity(Gravity.CENTER);
            reactRow.setPadding(dp(4), dp(6), dp(4), dp(8));
            String[] emojis = {"\u2764\uFE0F", "\uD83D\uDC4D", "\uD83D\uDE02",
                    "\uD83D\uDE2E", "\uD83D\uDE22", "\uD83D\uDD25"};
            for (int i = 0; i < emojis.length; i++) {
                final String emoji = emojis[i];
                final boolean already = msg.reactions != null && msg.reactions.contains(emoji);
                TextView btn = new TextView(activity);
                btn.setText(emoji);
                btn.setTextSize(22);
                btn.setGravity(Gravity.CENTER);
                btn.setPadding(dp(8), dp(6), dp(8), dp(6));
                if (already) {
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(HarpyTheme.withAlpha(theme.primary, 0x28));
                    bg.setCornerRadius(999);
                    btn.setBackground(bg);
                }
                btn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        BackendTypes.Callback<Boolean> rcb = new BackendTypes.Callback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean ok) {
                                HarpyBackend.get().dm().refresh(activity);
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("common.failed", "action failed"), false);
                            }
                        };
                        if (already) {
                            HarpyBackend.get().dm().removeReaction(
                                    conversation.conversationId, msg.sequenceNumber, emoji, rcb);
                        } else {
                            HarpyBackend.get().dm().addReaction(
                                    conversation.conversationId, msg.sequenceNumber, emoji, rcb);
                        }
                    }
                });
                reactRow.addView(btn, new LinearLayout.LayoutParams(0, -2, 1f));
            }
            box.addView(reactRow);
        }

        box.addView(msgMenuRow(HarpyI18n.t("dm.reply", "reply"), theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        setReplyTarget(msg);
                    }
                }));
        final MessagesModel.Attachment forwardMedia = findForwardableMedia(msg);
        final boolean hasLocalMedia = forwardMedia != null
                && forwardMedia.localPath != null && !forwardMedia.localPath.isEmpty()
                && new File(forwardMedia.localPath).isFile();
        final String fallbackMediaUrl = (forwardMedia != null
                && forwardMedia.url != null && !forwardMedia.url.isEmpty())
                ? forwardMedia.url
                : (msg.mediaUrl != null ? msg.mediaUrl : "");
        final boolean canForward = !currentText.isEmpty() || hasLocalMedia
                || !fallbackMediaUrl.isEmpty();
        if (canForward) {
            box.addView(msgMenuRow(HarpyI18n.t("dm.forward", "forward"), theme.text,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            showForwardDialog(currentText, forwardMedia, fallbackMediaUrl, msg);
                        }
                    }));
        }
        if (!currentText.isEmpty()) {
            box.addView(msgMenuRow(HarpyI18n.t("common.copy", "copy"), theme.text,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            copyToClipboard(currentText);
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("tweet.copied", "copied"), false);
                        }
                    }));
        }
        final boolean isPinned = DmLocalPrefs.isMessagePinned(
                activity, conversation.conversationId, msg.id);
        box.addView(msgMenuRow(
                isPinned ? HarpyI18n.t("dm.unpin_msg", "unpin message")
                        : HarpyI18n.t("dm.pin_msg", "pin message"),
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        boolean nowPinned = DmLocalPrefs.toggleMessagePinned(
                                activity, conversation.conversationId, msg.id);
                        if (msg.sequenceNumber > 0L) {
                            if (nowPinned) {
                                HarpyBackend.get().dm().pinMessage(
                                        conversation.conversationId, msg.sequenceNumber, false, null);
                            } else {
                                HarpyBackend.get().dm().unpinMessage(
                                        conversation.conversationId, msg.sequenceNumber, null);
                            }
                        }
                        updatePinnedBanner();
                        if (adapter != null) {
                            adapter.pinnedMessageIds = DmLocalPrefs.pinnedMessageIdsSnapshot(
                                    activity, conversation.conversationId);
                            adapter.notifyDataSetChanged();
                        }
                    }
                }));
        if (msg.outgoing && !currentText.isEmpty()) {
            String editLabel = (msg.sequenceNumber > 0L && conversation != null
                    && conversation.conversationId != null
                    && !conversation.conversationId.isEmpty())
                    ? HarpyI18n.t("dm.edit_message", "edit message")
                    : HarpyI18n.t("dm.edit_local", "edit (local)");
            box.addView(msgMenuRow(editLabel, theme.text,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            showEditMessageDialog(msg, currentText);
                        }
                    }));
        }
        if (msg.sequenceNumber > 0L && conversation != null
                && conversation.conversationId != null
                && !conversation.conversationId.isEmpty()) {
            box.addView(msgMenuRow(HarpyI18n.t("dm.delete_for_me", "delete for me"),
                    theme.error, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            performMessageDelete(msg, false);
                        }
                    }));
            if (msg.outgoing) {
                box.addView(msgMenuRow(HarpyI18n.t("dm.delete_for_everyone",
                                "delete for everyone"), theme.error,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (holder[0] != null) holder[0].dismiss();
                                performMessageDelete(msg, true);
                            }
                        }));
            }
        } else {
            box.addView(msgMenuRow(HarpyI18n.t("dm.delete_local", "delete message"), theme.error,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            DmLocalPrefs.markMessageDeleted(
                                    activity, conversation.conversationId, msg.id);
                            updateMessagesInPlace();
                            updatePinnedBanner();
                        }
                    }));
        }
        box.addView(msgMenuRow(HarpyI18n.t("dm.message_details", "message details"), theme.subtext,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        showMessageDetailsDialog(msg);
                    }
                }));

        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.message_actions", "message"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
    }

    private TextView msgMenuRow(String label, int color, View.OnClickListener click) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(color);
        tv.setPadding(dp(8), dp(12), dp(8), dp(12));
        tv.setOnClickListener(click);
        return tv;
    }

    private MessagesModel.Attachment findForwardableMedia(MessagesModel.Message msg) {
        if (msg == null || msg.attachments == null) return null;
        MessagesModel.Attachment remoteCandidate = null;
        for (MessagesModel.Attachment att : msg.attachments) {
            if (att == null || att.kind != MessagesModel.Attachment.KIND_MEDIA) continue;
            if (att.localPath != null && !att.localPath.isEmpty()
                    && new File(att.localPath).isFile()) {
                return att;
            }
            if (remoteCandidate == null && att.url != null && !att.url.isEmpty()) {
                remoteCandidate = att;
            }
        }
        return remoteCandidate;
    }

    private static String inferMimeType(String filename, MessagesModel.Attachment att) {
        String lower = filename != null ? filename.toLowerCase(Locale.ROOT) : "";
        int dot = lower.lastIndexOf('.');
        if (dot >= 0 && dot + 1 < lower.length()) {
            String ext = lower.substring(dot + 1);
            if ("jpg".equals(ext) || "jpeg".equals(ext)) return "image/jpeg";
            if ("png".equals(ext)) return "image/png";
            if ("gif".equals(ext)) return "image/gif";
            if ("webp".equals(ext)) return "image/webp";
            if ("mp4".equals(ext)) return "video/mp4";
            if ("mov".equals(ext)) return "video/quicktime";
            if ("webm".equals(ext)) return "video/webm";
            if ("m4a".equals(ext)) return "audio/mp4";
            if ("aac".equals(ext)) return "audio/aac";
            if ("mp3".equals(ext)) return "audio/mpeg";
            if ("ogg".equals(ext) || "opus".equals(ext)) return "audio/ogg";
            if ("wav".equals(ext)) return "audio/wav";
        }
        if (att != null) {
            if (att.isGif()) return "image/gif";
            if (att.isVideo()) return "video/mp4";
            if (att.isAudio()) return "audio/mp4";
        }
        return "image/jpeg";
    }

    private void showForwardDialog(final String text) {
        showForwardDialog(text, null, "", null);
    }

    private void showForwardDialog(final String text,
                                   final MessagesModel.Attachment mediaAtt,
                                   final String fallbackMediaUrl) {
        showForwardDialog(text, mediaAtt, fallbackMediaUrl, null);
    }

    private void showForwardDialog(final String text,
                                   final MessagesModel.Attachment mediaAtt,
                                   final String fallbackMediaUrl,
                                   final MessagesModel.Message sourceMsg) {
        final int maxTargets = 5;
        List<MessagesModel.Conversation> convs = HarpyBackend.get().dm().getConversations();
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        final TextView counterTv = new TextView(activity);
        counterTv.setTextSize(12);
        counterTv.setTypeface(Fonts.openSans(activity, true));
        counterTv.setTextColor(theme.subtext);
        counterTv.setPadding(dp(4), dp(2), dp(4), dp(8));
        counterTv.setText(HarpyI18n.tf("dm.forward_selected_count",
                "selected: %d / %d", 0, maxTargets));
        container.addView(counterTv);

        LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        final LinkedHashSet<String> selectedIds = new LinkedHashSet<String>();
        int count = 0;
        if (convs != null) {
            for (int i = 0; i < convs.size(); i++) {
                final MessagesModel.Conversation target = convs.get(i);
                if (target == null || target.conversationId == null
                        || target.conversationId.isEmpty()
                        || target.conversationId.equals(conversation.conversationId)) continue;
                final String targetId = target.conversationId;
                final String title = !target.title.isEmpty() ? target.title : targetId;
                final String sub = target.isGroup
                        ? HarpyI18n.t("dm.group_chat", "group chat")
                        : (!target.handle.isEmpty() ? "@" + target.handle : "");

                final LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(10), dp(10), dp(10), dp(10));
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
                uncheckedBg.setStroke(Math.max(1, dp(1.5f)),
                        HarpyTheme.withAlpha(theme.subtext, 0x88));
                final GradientDrawable checkedBg = new GradientDrawable();
                checkedBg.setShape(GradientDrawable.OVAL);
                checkedBg.setColor(theme.primary);
                final ImageView checkIcon = HarpyIcons.create(activity,
                        HarpyIcons.Icon.CHECK, dp(14), theme.onPrimary);
                checkIcon.setVisibility(View.GONE);
                checkWrap.setBackground(uncheckedBg);
                checkWrap.addView(checkIcon,
                        new FrameLayout.LayoutParams(dp(14), dp(14), Gravity.CENTER));
                LinearLayout.LayoutParams cwp = new LinearLayout.LayoutParams(dp(22), dp(22));
                cwp.leftMargin = dp(10);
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
                                                maxTargets), true);
                                return;
                            }
                            selectedIds.add(targetId);
                            checkWrap.setBackground(checkedBg);
                            checkIcon.setVisibility(View.VISIBLE);
                        }
                        counterTv.setText(HarpyI18n.tf("dm.forward_selected_count",
                                "selected: %d / %d", selectedIds.size(), maxTargets));
                    }
                });
                listBox.addView(row, new LinearLayout.LayoutParams(-1, -2));
                count++;
            }
        }
        if (count == 0) {
            listBox.addView(msgMenuRow(HarpyI18n.t("action.dm_empty", "no recent conversations"),
                    theme.subtext, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                        }
                    }));
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(listBox, new ScrollView.LayoutParams(-1, -2));
        int maxListHeight = Math.min(dp(320), Math.max(dp(120), count * dp(58)));
        container.addView(scroll, new LinearLayout.LayoutParams(-1, maxListHeight));

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.forward_to", "forward to"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("dm.forward", "forward"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (selectedIds.isEmpty()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("dm.forward_select_one",
                                                    "select at least one conversation"), true);
                                    return;
                                }
                                final List<String> targets = new ArrayList<String>(selectedIds);
                                final int targetCount = targets.size();
                                MessagesModel.Message msgToForward = sourceMsg;
                                if (msgToForward == null) {
                                    msgToForward = new MessagesModel.Message();
                                    msgToForward.text = text != null ? text : "";
                                    if (mediaAtt != null) {
                                        msgToForward.attachments.add(mediaAtt);
                                    } else if (fallbackMediaUrl != null
                                            && !fallbackMediaUrl.isEmpty()) {
                                        String t = msgToForward.text;
                                        msgToForward.text = t.isEmpty()
                                                ? fallbackMediaUrl
                                                : (t.contains(fallbackMediaUrl)
                                                        ? t : t + "\n" + fallbackMediaUrl);
                                    }
                                }
                                HarpyBackend.get().dm().forwardMessage(
                                        activity, conversation.conversationId, targets,
                                        msgToForward, new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.tf("dm.forwarded_count",
                                                                        "forwarded to %d conversation(s)",
                                                                        targetCount), false);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("chat.send_failed",
                                                                        "failed to send message"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void performMessageDelete(final MessagesModel.Message msg, final boolean forAll) {
        if (msg == null || conversation == null) return;
        final String convId = conversation.conversationId;
        if (convId == null || convId.isEmpty()) return;
        if (msg.sequenceNumber <= 0L) {
            DmLocalPrefs.markMessageDeleted(activity, convId, msg.id);
            updateMessagesInPlace();
            updatePinnedBanner();
            return;
        }
        DmLocalPrefs.markMessageDeleted(activity, convId, msg.id);
        updateMessagesInPlace();
        updatePinnedBanner();
        HarpyBackend.get().dm().deleteMessage(convId, msg.sequenceNumber, forAll,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                HarpyBackend.get().dm().refresh(activity);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("dm.message_deleted", "message deleted"),
                                        false);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                DmLocalPrefs.unmarkMessageDeleted(activity, convId, msg.id);
                                updateMessagesInPlace();
                                updatePinnedBanner();
                                String detail = err != null && err.message != null
                                        && !err.message.isEmpty()
                                        ? err.message
                                        : HarpyI18n.t("common.failed", "action failed");
                                HarpyToast.show(activity, theme, detail, true);
                            }
                        });
                    }
                });
    }

    private void showEditMessageDialog(final MessagesModel.Message msg, final String currentText) {
        final String convId = conversation != null ? conversation.conversationId : "";
        final boolean serverCapable = msg.sequenceNumber > 0L
                && convId != null && !convId.isEmpty();
        final EditText input = new EditText(activity);
        input.setText(currentText);
        input.setSelection(currentText.length());
        input.setTextColor(theme.text);
        input.setBackground(inputBg(1, theme.divider));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        new HarpyDialog.Builder(activity, theme)
                .title(serverCapable
                        ? HarpyI18n.t("dm.edit_message", "edit message")
                        : HarpyI18n.t("dm.edit_local", "edit (local)"))
                .view(input)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                final String next = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                if (next.isEmpty() || next.equals(currentText)) return;
                                if (!serverCapable) {
                                    DmLocalPrefs.setEditedText(activity, convId, msg.id, next);
                                    if (adapter != null) adapter.notifyDataSetChanged();
                                    return;
                                }
                                HarpyBackend.get().dm().editMessage(
                                        convId, msg.sequenceNumber, next,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        DmLocalPrefs.clearEditedText(
                                                                activity, convId, msg.id);
                                                        msg.text = next;
                                                        if (adapter != null) {
                                                            adapter.notifyDataSetChanged();
                                                        }
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.edit_saved",
                                                                        "message updated"), false);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(final BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.edit_failed",
                                                                        "failed to edit message"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();
    }

    private void showMessageDetailsDialog(MessagesModel.Message msg) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        String timeStr = msg.timestampMs > 0L ? fmt.format(new Date(msg.timestampMs)) : "-";
        StringBuilder info = new StringBuilder();
        info.append("Sender: ").append(!msg.senderName.isEmpty() ? msg.senderName : (msg.outgoing ? "You" : "-"));
        if (!msg.senderHandle.isEmpty()) info.append(" (@").append(msg.senderHandle).append(")");
        info.append("\nTime: ").append(timeStr);
        info.append("\nAttachments: ").append(msg.attachments.size());
        if (msg.conversationKeyVersion > 0L) {
            info.append("\nE2EE Key Version: v").append(msg.conversationKeyVersion);
        }
        if (msg.contentsEncryptionVersion > 0) {
            info.append("\nEncryption Version: v").append(msg.contentsEncryptionVersion);
        }
        if (msg.status != null && !msg.status.isEmpty()) {
            info.append("\nStatus: ").append(msg.status);
        }
        final HarpyDialog[] dlgHolder = new HarpyDialog[1];
        dlgHolder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("dm.message_details", "message details"))
                .message(info.toString())
                .positiveButton(HarpyI18n.t("common.ok", "ok"), false, null)
                .show();
        if (msg.sequenceNumber > 0L && conversation != null
                && conversation.conversationId != null && !conversation.conversationId.isEmpty()) {
            final String baseInfo = info.toString();
            HarpyBackend.get().dm().fetchReadReceipts(
                    conversation.conversationId, msg.sequenceNumber,
                    new BackendTypes.Callback<List<BackendTypes.DmReadReceipt>>() {
                        @Override
                        public void onSuccess(List<BackendTypes.DmReadReceipt> receipts) {
                            if (destroyed || receipts == null || receipts.isEmpty()) return;
                            StringBuilder sb = new StringBuilder(baseInfo);
                            sb.append("\n\nSeen by (").append(receipts.size()).append("):");
                            SimpleDateFormat f = new SimpleDateFormat("MM-dd HH:mm", Locale.US);
                            int limit = Math.min(receipts.size(), 10);
                            for (int i = 0; i < limit; i++) {
                                BackendTypes.DmReadReceipt r = receipts.get(i);
                                sb.append("\n- ").append(r.userId);
                                if (r.seenAtMs > 0L) {
                                    sb.append(" (").append(f.format(new Date(r.seenAtMs))).append(")");
                                }
                            }
                            if (dlgHolder[0] != null) dlgHolder[0].dismiss();
                            if (!destroyed) {
                                new HarpyDialog.Builder(activity, theme)
                                        .title(HarpyI18n.t("dm.message_details", "message details"))
                                        .message(sb.toString())
                                        .positiveButton(HarpyI18n.t("common.ok", "ok"), false, null)
                                        .show();
                            }
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                        }
                    });
        }
    }

    private static String truncateText(String s, int max) {
        if (s == null) return "";
        String clean = s.replace('\n', ' ').trim();
        return clean.length() <= max ? clean : clean.substring(0, max) + "...";
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
