package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.TimePicker;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/**
 * Self-drawn compose page (new tweet / reply / quote) per spec volume 16.
 *
 * Text-only posts go directly through the host GraphQL CreatePost mutation (native reply
 * and quote attachment). Media posts and direct-post failures fall back to the host share
 * intent; if that launch fails the draft text is copied to the clipboard instead of faking
 * success.
 */
final class ComposePage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onComposeClose();

        void onPostPublished(long tweetId);

        default void onPostPublished(long tweetId, String text) {
            onPostPublished(tweetId);
        }

        default void openGifPicker(ComposePage origin) {
        }

        default void openPhotoEditor(ComposePage origin, Uri uri, int mediaIndex) {
        }

        default void openVideoTrim(ComposePage origin, Uri uri, int mediaIndex) {
        }

        default void openMediaPicker(ComposePage origin, int targetThreadIndex) {
        }

        default void switchAccount(long userId) {
        }
    }

    static final int REQUEST_PICK_MEDIA = 4102;
    static final int REQUEST_PICK_THREAD_MEDIA = 4103;

    private static final int MEDIA_IMAGE = 0;
    private static final int MEDIA_GIF = 1;
    private static final int MEDIA_VIDEO = 2;
    private static final int MAX_STD_CHARS = 280;
    private static final int MAX_NOTE_CHARS = 25000;
    private static final int MAX_THREAD_POSTS = 25;

    private static final class ThreadSlot {
        String text = "";
        final List<Uri> mediaUris = new ArrayList<>();
        final List<Integer> mediaKinds = new ArrayList<>();
        final List<String> mediaAltTexts = new ArrayList<>();
        final List<List<String>> mediaSensitiveWarnings = new ArrayList<>();
        final List<List<String>> mediaTaggedUserIds = new ArrayList<>();
        final List<List<String>> mediaTaggedUserNames = new ArrayList<>();
        EditText editor;
        TextView counterView;
        LinearLayout mediaRow;
    }

    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+");
    private static final Pattern MENTION_PATTERN = Pattern.compile("@[A-Za-z0-9_]+");
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#[^\\s#]+");
    private static final Pattern CASHTAG_PATTERN = Pattern.compile(
            "(?<![A-Za-z0-9_$])\\$[A-Za-z][A-Za-z0-9_]{0,14}");
    private static final int MAX_TAGGED_USERS = 10;
    private static final int ALT_TEXT_MAX = 1000;
    private static final int REQUEST_PICK_POLL_IMAGE = 4104;

    private static final int POLL_MIN_CHOICES = 2;
    private static final int POLL_MAX_CHOICES = 4;
    private static final int POLL_DEFAULT_DURATION_MINUTES = 1440;
    private static final int POLL_MIN_DURATION_MINUTES = 5;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final TweetModel parentOrQuote;
    private final boolean isQuote;
    private TweetModel editTargetTweet;
    private CommunityModel targetCommunity;
    private boolean broadcastToFollowers;
    private boolean noteTweetMode;
    private boolean contentPaidPartnership;
    private boolean contentMadeWithAi;
    private String conversationControl = "";
    private BackendTypes.PlaceItem selectedPlace;
    private int pendingThreadPickIndex = -1;
    private int autocompleteSeq;
    private final Handler autocompleteHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingAutocomplete;

    private View rootView;
    private TextView backView;
    private TextView titleView;
    private LinearLayout editorCard;
    private ScrollView editorScroll;
    private LinearLayout activeExtrasRow;
    private HorizontalScrollView activeExtrasScroll;
    private LinearLayout bottomBar;
    private TextView plusButtonView;
    private ImageView propertiesButtonView;
    private FrameLayout avatarView;
    private TextView avatarLetterView;
    private ImageView avatarImageView;
    private TextView authorNameView;
    private TextView authorSubView;
    private boolean destroyed;
    private final HarpyAccount.CurrentUserListener currentUserListener =
            new HarpyAccount.CurrentUserListener() {
                @Override
                public void onCurrentUser(final UserModel user) {
                    if (destroyed) return;
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!destroyed) bindCurrentUser(user);
                        }
                    });
                }
            };
    private EditText editor;
    private LinearLayout autocompleteList;
    private LinearLayout editBannerView;
    private LinearLayout optionsRow;
    private TextView replyControlPill;
    private TextView locationPill;
    private TextView noteTweetPill;
    private TextView addThreadPill;
    private TextView quotePill;
    private TextView parentRemoveView;
    private HarpyDialog[] activeQuoteDialog;
    private LinearLayout threadContainer;
    private ImageView photoIconView;
    private ImageView gifButtonView;
    private TextView atButtonView;
    private TextView hashButtonView;
    private TextView cashtagButtonView;
    private TextView counterView;
    private TextView sendButtonView;
    private TextView saveDraftButtonView;
    private TextView pollButtonView;
    private ImageView scheduleButtonView;
    private LinearLayout pollSummaryRow;
    private TextView pollSummaryView;
    private TextView pollRemoveView;
    private PostTweetDialog postDialog;
    private FrameLayout mediaRoot;
    private LinearLayout mediaGridHolder;
    private FrameLayout clearButtonView;
    private TextView clearGlyphView;
    private TextView parentIconView;
    private ImageView parentIconImageView;
    private TextView parentLabelView;
    private TweetCardView parentCard;
    private LinearLayout parentSection;
    private boolean parentIsQuote;

    private final List<Uri> mediaUris = new ArrayList<>();
    private final List<Integer> mediaKinds = new ArrayList<>();
    private final List<String> mediaAltTexts = new ArrayList<>();
    private final List<List<String>> mediaSensitiveWarnings = new ArrayList<>();
    private final List<List<String>> mediaTaggedUserIds = new ArrayList<>();
    private final List<List<String>> mediaTaggedUserNames = new ArrayList<>();
    private final List<ThreadSlot> threadReplies = new ArrayList<>();
    private final List<Uri> pendingSharedMediaUris = new ArrayList<Uri>();
    private final List<String> pollChoices = new ArrayList<>();
    private final List<Uri> pollChoiceImageUris = new ArrayList<>();
    private final List<Uri> pollDraftImageUris = new ArrayList<>();
    private TextView[] pollDraftImageButtons = new TextView[POLL_MAX_CHOICES];
    private TextView[] pollDraftImageRemoveViews = new TextView[POLL_MAX_CHOICES];
    private int pendingPollImageIndex = -1;
    private boolean pollActive;
    private int pollDurationMinutes = POLL_DEFAULT_DURATION_MINUTES;
    private long currentReplyToId;
    private String currentQuoteUrl = "";
    private String currentLocalDraftId = "";
    private String currentServerDraftId = "";
    private String currentScheduledId = "";
    private long currentScheduledExecuteAtMs;
    private final List<String> currentScheduledMediaIds = new ArrayList<>();
    private String pendingEditorText;
    private boolean applyingHighlights;
    private boolean posting;

    private static final java.util.concurrent.ExecutorService COPY_POOL =
            java.util.concurrent.Executors.newFixedThreadPool(2);

    ComposePage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                TweetModel parentOrQuote, boolean isQuote) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.parentOrQuote = parentOrQuote;
        this.isQuote = isQuote;
        if (isQuote && parentOrQuote != null && parentOrQuote.tweetId > 0) {
            this.currentQuoteUrl = quoteUrlFor(parentOrQuote);
        } else if (!isQuote && parentOrQuote != null && parentOrQuote.tweetId > 0) {
            this.currentReplyToId = parentOrQuote.tweetId;
        }
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.background);
        root.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));

        View topSpacer = new View(activity);
        root.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(buildHeaderRow(), new LinearLayout.LayoutParams(-1, -2));

        if (editTargetTweet != null) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
            blp.leftMargin = dp(16);
            blp.rightMargin = dp(16);
            root.addView(buildEditBanner(), blp);
        }
        if (targetCommunity != null) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
            blp.leftMargin = dp(16);
            blp.rightMargin = dp(16);
            root.addView(buildCommunityBanner(), blp);
        }

        editorCard = buildEditorCard();
        LinearLayout.LayoutParams editorParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        editorParams.leftMargin = dp(12);
        editorParams.rightMargin = dp(12);
        editorParams.topMargin = dp(8);
        editorParams.bottomMargin = dp(6);
        root.addView(editorCard, editorParams);

        bottomBar = buildBottomBar();
        LinearLayout.LayoutParams bottomLp = new LinearLayout.LayoutParams(-1, -2);
        bottomLp.leftMargin = dp(12);
        bottomLp.rightMargin = dp(12);
        bottomLp.bottomMargin = dp(10);
        root.addView(bottomBar, bottomLp);

        if (!pendingSharedMediaUris.isEmpty()) {
            List<Uri> pending = new ArrayList<Uri>(pendingSharedMediaUris);
            pendingSharedMediaUris.clear();
            addPickedMedia(pending);
        }
        rebuildMediaPreview(false);
        updatePollUi();
        updateOptionPills();
        updateCounter();
        updateSendEnabled();

        rootView = root;
        final EditText capturedEditor = editor;
        if (capturedEditor != null) {
            capturedEditor.post(new Runnable() {
                @Override
                public void run() {
                    capturedEditor.requestFocus();
                }
            });
        }
        return rootView;
    }

    private LinearLayout buildHeaderRow() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(2), dp(8), dp(2));
        backView = new TextView(activity);
        backView.setText("\u2039");
        backView.setTextSize(26);
        backView.setTypeface(Fonts.comfortaa(activity, false));
        backView.setTextColor(theme.text);
        backView.setPadding(dp(8), dp(6), dp(12), dp(6));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                host.onComposeClose();
            }
        });
        header.addView(backView);
        titleView = new TextView(activity);
        titleView.setText(editTargetTweet != null
                ? HarpyI18n.t("compose.edit_title", "edit post")
                : (!currentScheduledId.isEmpty()
                        ? HarpyI18n.t("compose.edit_scheduled_title", "edit scheduled post")
                        : HarpyI18n.t("compose.title", "compose")));
        titleView.setTextSize(20);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1f));
        saveDraftButtonView = new TextView(activity);
        saveDraftButtonView.setText(HarpyI18n.t("compose.save_draft", "save draft"));
        saveDraftButtonView.setTextSize(13);
        saveDraftButtonView.setTypeface(Fonts.comfortaa(activity, false));
        saveDraftButtonView.setTextColor(theme.subtext);
        saveDraftButtonView.setGravity(Gravity.CENTER);
        saveDraftButtonView.setPadding(dp(8), dp(6), dp(8), dp(6));
        saveDraftButtonView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveLocalDraft();
            }
        });
        header.addView(saveDraftButtonView);
        return header;
    }

    private LinearLayout buildParentSection() {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        View spacerBefore = new View(activity);
        spacerBefore.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(10)));
        section.addView(spacerBefore);

        LinearLayout labelRow = new LinearLayout(activity);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        parentIconImageView = HarpyIcons.create(activity, HarpyIcons.Icon.REPLY,
                dp(18), theme.text);
        parentIconImageView.setLayoutParams(
                new LinearLayout.LayoutParams(dp(40), dp(18)));
        labelRow.addView(parentIconImageView);
        parentLabelView = new TextView(activity);
        parentLabelView.setText(isQuote
                ? HarpyI18n.t("compose.quoting", "quoting")
                : HarpyI18n.t("compose.replying_to", "replying to"));
        parentLabelView.setTextSize(16);
        parentLabelView.setTypeface(Fonts.comfortaaLight(activity));
        parentLabelView.setTextColor(theme.text);
        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        labelParams.leftMargin = dp(16);
        parentLabelView.setLayoutParams(labelParams);
        labelRow.addView(parentLabelView);
        parentRemoveView = new TextView(activity);
        parentRemoveView.setText("\u2715");
        parentRemoveView.setTextSize(16);
        parentRemoveView.setTextColor(theme.subtext);
        parentRemoveView.setGravity(Gravity.CENTER);
        parentRemoveView.setPadding(dp(10), dp(4), dp(10), dp(4));
        parentRemoveView.setContentDescription(
                HarpyI18n.t("compose.remove_parent", "remove"));
        parentRemoveView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearParentContext();
            }
        });
        labelRow.addView(parentRemoveView, new LinearLayout.LayoutParams(dp(40), dp(40)));
        section.addView(labelRow, new LinearLayout.LayoutParams(-1, -2));

        View spacerAfter = new View(activity);
        spacerAfter.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(12)));
        section.addView(spacerAfter);

        parentCard = new TweetCardView(activity, theme, this);
        parentCard.setDetailMode(false);
        section.addView(parentCard, new LinearLayout.LayoutParams(-1, -2));
        if (parentOrQuote != null) {
            bindParentSection(parentOrQuote, isQuote);
        } else {
            section.setVisibility(View.GONE);
        }
        return section;
    }

    private void bindParentSection(TweetModel target, boolean quote) {
        if (parentSection == null || target == null) return;
        parentIsQuote = quote;
        if (parentLabelView != null) {
            parentLabelView.setText(quote
                    ? HarpyI18n.t("compose.quoting", "quoting")
                    : HarpyI18n.t("compose.replying_to", "replying to"));
        }
        if (parentIconImageView != null) {
            HarpyIcons.setIcon(parentIconImageView,
                    quote ? HarpyIcons.Icon.FEATHER : HarpyIcons.Icon.REPLY,
                    dp(18), theme.text);
        }
        if (parentCard != null) {
            parentCard.setTheme(theme);
            parentCard.bind(target);
        }
        parentSection.setVisibility(View.VISIBLE);
    }

    private void showAccountSelector() {
        if (posting) return;
        final List<UserModel> accounts = HarpyAccount.listAccounts(activity);
        if (accounts == null || accounts.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.no_accounts", "no signed-in accounts"), false);
            return;
        }
        final UserModel current = HarpyAccount.getCurrentUser();
        final String currentId = current != null && current.id != null ? current.id : "";
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];
        for (int i = 0; i < accounts.size(); i++) {
            final UserModel acc = accounts.get(i);
            if (acc == null) continue;
            boolean selected = acc.id != null && !acc.id.isEmpty()
                    && acc.id.equals(currentId);
            String handle = acc.screenName != null && !acc.screenName.isEmpty()
                    ? "@" + acc.screenName : "";
            String name = acc.name != null && !acc.name.isEmpty() ? acc.name : handle;
            TextView row = dialogActionRow(
                    (selected ? "\u2713 " : "") + name
                            + (handle.isEmpty() ? "" : "  " + handle),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            if (acc.id == null || acc.id.isEmpty()
                                    || acc.id.equals(currentId)) {
                                return;
                            }
                            confirmSwitchAccount(acc.id);
                        }
                    });
            if (selected) row.setTextColor(theme.primary);
            list.addView(row);
        }
        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.post_as", "post as"))
                .view(list)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
    }

    private void confirmSwitchAccount(final String userId) {
        long uid;
        try {
            uid = Long.parseLong(userId.trim());
        } catch (Throwable ignored) {
            return;
        }
        if (uid <= 0L) return;
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.switch_account_title", "switch account?"))
                .message(HarpyI18n.t("compose.switch_account_desc",
                        "switching accounts closes this compose screen"))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("compose.switch_account_action", "switch"),
                        false, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                hideKeyboard();
                                host.switchAccount(uid);
                            }
                        })
                .show();
    }

    private void openQuotePickerDialog() {
        if (posting || editTargetTweet != null) return;
        hideKeyboard();
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        boolean hasQuote = currentQuoteUrl != null && !currentQuoteUrl.isEmpty();
        if (hasQuote) {
            TextView remove = dialogActionRow(
                    HarpyI18n.t("compose.remove_quote", "remove quoted post"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            currentQuoteUrl = "";
                            if (parentIsQuote && parentSection != null) {
                                parentSection.setVisibility(View.GONE);
                            }
                            updateOptionPills();
                            HarpyDialog[] hs = activeQuoteDialog;
                            if (hs != null && hs[0] != null) hs[0].dismiss();
                        }
                    });
            remove.setTextColor(theme.error);
            container.addView(remove);
        }
        final EditText search = new EditText(activity);
        search.setSingleLine(true);
        search.setBackground(rounded(theme.alternateCard, 10f));
        search.setPadding(dp(12), dp(10), dp(12), dp(10));
        search.setTextSize(14);
        search.setTextColor(theme.text);
        search.setHintTextColor(theme.subtext);
        search.setHint(HarpyI18n.t("compose.quote_search_hint", "search posts to quote"));
        container.addView(search, new LinearLayout.LayoutParams(-1, -2));

        final LinearLayout results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(8);
        container.addView(results, rlp);

        final HarpyDialog[] holder = new HarpyDialog[1];
        activeQuoteDialog = holder;
        final Runnable[] pending = new Runnable[1];
        final int[] reqSeq = new int[] { 0 };
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (pending[0] != null) autocompleteHandler.removeCallbacks(pending[0]);
                final String q = s != null ? s.toString().trim() : "";
                results.removeAllViews();
                if (q.length() < 2) return;
                final int seq = ++reqSeq[0];
                pending[0] = new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed || !HarpyBackend.isReady()) return;
                        HarpyBackend.get().search().searchTweets(q,
                                BackendServices.SearchProduct.TOP, null,
                                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                                    @Override
                                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                                        if (destroyed || seq != reqSeq[0]) return;
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (destroyed || seq != reqSeq[0]) return;
                                                results.removeAllViews();
                                                if (page == null || page.items == null) return;
                                                int shown = 0;
                                                for (int i = 0; i < page.items.size() && shown < 8; i++) {
                                                    final TweetModel tweet = page.items.get(i);
                                                    if (tweet == null || tweet.tweetId <= 0L) continue;
                                                    String preview = tweet.text != null ? tweet.text : "";
                                                    if (preview.length() > 80) {
                                                        preview = preview.substring(0, 80) + "…";
                                                    }
                                                    String handle = tweet.authorHandle != null
                                                            && !tweet.authorHandle.isEmpty()
                                                            ? "@" + tweet.authorHandle : "";
                                                    TextView row = dialogActionRow(
                                                            handle + "\n" + preview,
                                                            new View.OnClickListener() {
                                                                @Override
                                                                public void onClick(View v) {
                                                                    currentQuoteUrl = quoteUrlFor(tweet);
                                                                    bindParentSection(tweet, true);
                                                                    updateOptionPills();
                                                                    if (holder[0] != null) holder[0].dismiss();
                                                                }
                                                            });
                                                    row.setMaxLines(3);
                                                    row.setEllipsize(TextUtils.TruncateAt.END);
                                                    results.addView(row);
                                                    shown++;
                                                }
                                            }
                                        });
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                    }
                                });
                    }
                };
                autocompleteHandler.postDelayed(pending[0], 350L);
            }
        });
        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.quote_title", "quote post"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
    }

    private void clearParentContext() {
        if (parentIsQuote) {
            currentQuoteUrl = "";
        } else if (parentOrQuote == null || !isQuote) {
            currentReplyToId = 0L;
        } else {
            currentQuoteUrl = "";
        }
        if (parentSection != null) parentSection.setVisibility(View.GONE);
        updateOptionPills();
    }

    private LinearLayout buildEditorCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(12));
        card.setBackground(rounded(theme.card, 16f));

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        avatarView = new FrameLayout(activity);
        avatarView.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        paintAvatar();
        avatarLetterView = new TextView(activity);
        avatarLetterView.setTextSize(18);
        avatarLetterView.setTypeface(Fonts.comfortaa(activity, false));
        avatarLetterView.setTextColor(theme.onPrimary);
        avatarLetterView.setGravity(Gravity.CENTER);
        avatarView.addView(avatarLetterView, new FrameLayout.LayoutParams(-1, -1));
        avatarImageView = new ImageView(activity);
        avatarImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatarImageView.setVisibility(View.GONE);
        if (Build.VERSION.SDK_INT >= 21) {
            avatarImageView.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, android.graphics.Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            avatarImageView.setClipToOutline(true);
        }
        avatarView.addView(avatarImageView, new FrameLayout.LayoutParams(-1, -1));
        topRow.addView(avatarView);
        LinearLayout authorCol = new LinearLayout(activity);
        authorCol.setOrientation(LinearLayout.VERTICAL);
        authorNameView = new TextView(activity);
        authorNameView.setTextSize(16 + theme.fontDelta);
        authorNameView.setTypeface(Fonts.openSans(activity, false));
        authorNameView.setTextColor(theme.text);
        authorNameView.setSingleLine(true);
        authorNameView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAccountSelector();
            }
        });
        authorCol.addView(authorNameView);
        authorSubView = new TextView(activity);
        authorSubView.setTextSize(14 + theme.fontDelta);
        authorSubView.setTypeface(Fonts.openSans(activity, false));
        authorSubView.setTextColor(theme.text);
        authorSubView.setSingleLine(true);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-2, -2);
        subLp.topMargin = dp(4);
        authorCol.addView(authorSubView, subLp);
        bindCurrentUser(HarpyAccount.getCurrentUser());
        HarpyAccount.addCurrentUserListener(currentUserListener);
        LinearLayout.LayoutParams authorLp = new LinearLayout.LayoutParams(0, -2, 1f);
        authorLp.leftMargin = dp(16);
        topRow.addView(authorCol, authorLp);
        avatarView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAccountSelector();
            }
        });

        propertiesButtonView = HarpyIcons.create(activity, HarpyIcons.Icon.MENU,
                dp(22), theme.text);
        propertiesButtonView.setPadding(dp(10), dp(10), dp(10), dp(10));
        propertiesButtonView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(propertiesButtonView,
                HarpyI18n.t("compose.post_options", "post options"));
        propertiesButtonView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (posting) return;
                hideKeyboard();
                showTweetPropertiesDialog();
            }
        });
        topRow.addView(propertiesButtonView, new LinearLayout.LayoutParams(dp(44), dp(44)));
        card.addView(topRow);

        editorScroll = new ScrollView(activity);
        editorScroll.setFillViewport(true);
        editorScroll.setVerticalScrollBarEnabled(false);
        editorScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(4), 0, dp(8));

        parentSection = buildParentSection();
        content.addView(parentSection, new LinearLayout.LayoutParams(-1, -2));

        editor = new EditText(activity);
        editor.setBackground(null);
        editor.setPadding(dp(2), dp(8), dp(2), dp(8));
        int minEditorHeight = Math.max(dp(200), HarpyLayout.windowHeightPx(activity) / 3);
        editor.setMinHeight(minEditorHeight);
        editor.setMinLines(1);
        editor.setSingleLine(false);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        editor.setTextSize(18 + theme.fontDelta);
        editor.setTypeface(Fonts.openSans(activity, false));
        editor.setTextColor(theme.text);
        editor.setHint(parentOrQuote != null && !isQuote
                ? HarpyI18n.t("compose.hint_reply", "tweet your reply")
                : HarpyI18n.t("compose.hint", "what's happening?"));
        editor.setHintTextColor(theme.subtext);
        editor.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateCounter();
                applyHighlights(s);
                updateSendEnabled();
                scheduleAutocomplete(s);
            }
        });
        LinearLayout.LayoutParams editorParams =
                new LinearLayout.LayoutParams(-1, -2);
        editorParams.topMargin = dp(2);
        content.addView(editor, editorParams);

        autocompleteList = new LinearLayout(activity);
        autocompleteList.setOrientation(LinearLayout.VERTICAL);
        autocompleteList.setVisibility(View.GONE);
        LinearLayout.LayoutParams acParams = new LinearLayout.LayoutParams(-1, -2);
        acParams.topMargin = dp(6);
        content.addView(autocompleteList, acParams);

        activeExtrasScroll = new HorizontalScrollView(activity);
        activeExtrasScroll.setHorizontalScrollBarEnabled(false);
        activeExtrasScroll.setClipToPadding(false);
        activeExtrasScroll.setPadding(0, dp(4), 0, dp(2));
        activeExtrasRow = new LinearLayout(activity);
        activeExtrasRow.setOrientation(LinearLayout.HORIZONTAL);
        activeExtrasRow.setGravity(Gravity.CENTER_VERTICAL);
        activeExtrasScroll.addView(activeExtrasRow,
                new HorizontalScrollView.LayoutParams(-2, -2));
        activeExtrasScroll.setVisibility(View.GONE);
        content.addView(activeExtrasScroll, new LinearLayout.LayoutParams(-1, -2));

        mediaRoot = buildMediaRoot();
        LinearLayout.LayoutParams mediaParams =
                new LinearLayout.LayoutParams(-1, -2);
        mediaParams.topMargin = dp(10);
        content.addView(mediaRoot, mediaParams);

        pollSummaryRow = buildPollSummaryRow();
        LinearLayout.LayoutParams pollParams =
                new LinearLayout.LayoutParams(-1, -2);
        pollParams.topMargin = dp(10);
        content.addView(pollSummaryRow, pollParams);

        threadContainer = new LinearLayout(activity);
        threadContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(threadContainer, new LinearLayout.LayoutParams(-1, -2));
        rebuildThreadViews();

        editorScroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        card.addView(editorScroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        applyInitialEditorState();
        return card;
    }

    private LinearLayout buildPollSummaryRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(8), dp(8));
        row.setBackground(rounded(theme.alternateCard, 10f));

        pollSummaryView = new TextView(activity);
        pollSummaryView.setTextSize(13);
        pollSummaryView.setTypeface(Fonts.openSans(activity, false));
        pollSummaryView.setTextColor(theme.text);
        pollSummaryView.setSingleLine(true);
        pollSummaryView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPollDialog();
            }
        });
        row.addView(pollSummaryView, new LinearLayout.LayoutParams(0, -2, 1f));

        pollRemoveView = new TextView(activity);
        pollRemoveView.setText(HarpyI18n.t("compose.poll_remove", "remove"));
        pollRemoveView.setTextSize(13);
        pollRemoveView.setTypeface(Fonts.comfortaa(activity, false));
        pollRemoveView.setTextColor(theme.error);
        pollRemoveView.setPadding(dp(10), dp(4), dp(4), dp(4));
        pollRemoveView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearPoll();
            }
        });
        row.addView(pollRemoveView);
        row.setVisibility(View.GONE);
        return row;
    }

    private FrameLayout buildMediaRoot() {
        FrameLayout root = new FrameLayout(activity);
        makeRounded(root, 12f);
        root.setVisibility(View.GONE);

        mediaGridHolder = new LinearLayout(activity);
        mediaGridHolder.setOrientation(LinearLayout.VERTICAL);
        root.addView(mediaGridHolder, new FrameLayout.LayoutParams(-1, -2));

        clearButtonView = new FrameLayout(activity);
        clearButtonView.setBackground(rounded(theme.card, 12f));
        clearGlyphView = new TextView(activity);
        clearGlyphView.setText("✕");
        clearGlyphView.setTextSize(20);
        clearGlyphView.setTextColor(theme.text);
        clearGlyphView.setGravity(Gravity.CENTER);
        clearButtonView.addView(clearGlyphView, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout.LayoutParams clearParams =
                new FrameLayout.LayoutParams(dp(52), dp(52));
        clearParams.gravity = Gravity.TOP | Gravity.END;
        root.addView(clearButtonView, clearParams);
        clearButtonView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearMedia();
            }
        });
        return root;
    }

    private LinearLayout buildBottomBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(6), dp(8), dp(6));
        bar.setBackground(rounded(theme.card, 24f));

        plusButtonView = new TextView(activity);
        plusButtonView.setText("+");
        plusButtonView.setTextSize(24);
        plusButtonView.setTypeface(Fonts.openSans(activity, true));
        plusButtonView.setTextColor(theme.text);
        plusButtonView.setGravity(Gravity.CENTER);
        plusButtonView.setBackground(HarpyButtons.rippleSurface(activity, theme,
                theme.alternateCard, 0, 0, 22,
                HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        HarpyA11y.button(plusButtonView,
                HarpyI18n.t("compose.add_content", "add to post"));
        plusButtonView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (posting) return;
                hideKeyboard();
                showAddContentSheet();
            }
        });
        bar.addView(plusButtonView, new LinearLayout.LayoutParams(dp(44), dp(44)));

        View spacer = new View(activity);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        counterView = new TextView(activity);
        counterView.setText("0 / 280");
        counterView.setTextSize(14);
        counterView.setTypeface(Fonts.openSans(activity, false));
        counterView.setTextColor(theme.text);
        bar.addView(counterView);

        sendButtonView = new TextView(activity);
        sendButtonView.setText(HarpyI18n.t("compose.send", "post"));
        sendButtonView.setTextSize(14 + theme.fontDelta);
        sendButtonView.setTypeface(Fonts.comfortaa(activity, true));
        sendButtonView.setGravity(Gravity.CENTER);
        sendButtonView.setSingleLine(true);
        sendButtonView.setPadding(dp(18), dp(9), dp(18), dp(9));
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(-2, -2);
        sendLp.leftMargin = dp(10);
        sendButtonView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                send();
            }
        });
        bar.addView(sendButtonView, sendLp);
        updateSendEnabled();
        return bar;
    }

    private LinearLayout sheetActionRow(String title, String subtitle,
                                        boolean enabled, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        row.setClickable(enabled);
        row.setFocusable(enabled);
        row.setAlpha(enabled ? 1f : 0.55f);

        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(15 + theme.fontDelta);
        titleView.setTypeface(Fonts.openSans(activity, false));
        titleView.setTextColor(enabled ? theme.text : theme.subtext);
        row.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(activity);
            subView.setText(subtitle);
            subView.setTextSize(12 + theme.fontDelta);
            subView.setTypeface(Fonts.openSans(activity, false));
            subView.setTextColor(enabled ? theme.subtext : theme.error);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
            slp.topMargin = dp(2);
            row.addView(subView, slp);
        }
        if (enabled && click != null) row.setOnClickListener(click);
        return row;
    }

    private void showAddContentSheet() {
        if (posting) return;
        final boolean editing = editTargetTweet != null;
        final String pollNoMedia = HarpyI18n.t("compose.poll_no_media",
                "polls can't be combined with media");
        final String editDisabled = HarpyI18n.t("compose.edit_no_poll_schedule",
                "polls and scheduling are not available when editing a post");
        final String pollNoSchedule = HarpyI18n.t("compose.poll_no_schedule",
                "polls can't be scheduled");

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];

        boolean mediaEnabled = !pollActive;
        list.addView(sheetActionRow(
                HarpyI18n.t("compose.add_media", "photos & video"),
                mediaEnabled ? null : pollNoMedia,
                mediaEnabled,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        pickMedia();
                    }
                }));

        boolean gifEnabled = !pollActive;
        list.addView(sheetActionRow(
                HarpyI18n.t("compose.add_gif", "GIF"),
                gifEnabled ? null : pollNoMedia,
                gifEnabled,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        host.openGifPicker(ComposePage.this);
                    }
                }));

        boolean pollEnabled = !editing && (pollActive || mediaUris.isEmpty());
        String pollReason = editing ? editDisabled
                : (!mediaUris.isEmpty() ? pollNoMedia : null);
        list.addView(sheetActionRow(
                pollActive
                        ? HarpyI18n.t("compose.edit_poll", "edit poll")
                        : HarpyI18n.t("compose.poll", "poll"),
                pollReason,
                pollEnabled,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        openPollDialog();
                    }
                }));

        boolean quoteEnabled = !editing;
        list.addView(sheetActionRow(
                HarpyI18n.t("compose.add_quote", "quote post"),
                quoteEnabled ? null : editDisabled,
                quoteEnabled,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        openQuotePickerDialog();
                    }
                }));

        boolean threadEnabled = !editing && !pollActive
                && threadReplies.size() + 1 < MAX_THREAD_POSTS;
        String threadReason = editing ? editDisabled
                : (pollActive ? HarpyI18n.t("compose.poll_no_thread",
                        "threads can't be combined with polls")
                : (threadReplies.size() + 1 >= MAX_THREAD_POSTS
                        ? HarpyI18n.t("compose.thread_limit", "thread limit reached")
                        : null));
        list.addView(sheetActionRow(
                HarpyI18n.t("compose.add_thread_post", "+ thread"),
                threadReason,
                threadEnabled,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        addThreadReplySlot();
                        if (editorScroll != null) {
                            editorScroll.post(new Runnable() {
                                @Override
                                public void run() {
                                    editorScroll.fullScroll(View.FOCUS_DOWN);
                                }
                            });
                        }
                    }
                }));

        boolean scheduleEnabled = !editing && !pollActive;
        String scheduleReason = editing ? editDisabled
                : (pollActive ? pollNoSchedule : null);
        list.addView(sheetActionRow(
                HarpyI18n.t("compose.add_schedule", "schedule"),
                scheduleReason,
                scheduleEnabled,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        openScheduleDialog();
                    }
                }));

        list.addView(sheetActionRow(
                HarpyI18n.t("compose.insert_mention", "@ mention"),
                null, editor != null && !posting,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        insertAtCursor("@");
                    }
                }));

        list.addView(sheetActionRow(
                HarpyI18n.t("compose.insert_hashtag", "# hashtag"),
                null, editor != null && !posting,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        insertAtCursor("#");
                    }
                }));

        list.addView(sheetActionRow(
                HarpyI18n.t("compose.insert_cashtag", "$ cashtag"),
                null, editor != null && !posting,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        insertAtCursor("$");
                    }
                }));

        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.add_content", "add to post"))
                .view(list)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
    }

    private void showTweetPropertiesDialog() {
        if (posting) return;
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];

        list.addView(sheetActionRow(
                HarpyI18n.t("compose.who_can_reply", "who can reply?"),
                replyControlLabel(conversationControl),
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        openReplyControlDialog();
                    }
                }));

        list.addView(sheetActionRow(
                HarpyI18n.t("compose.option_long_post", "long post"),
                noteTweetMode
                        ? HarpyI18n.t("compose.option_on", "on")
                        : HarpyI18n.t("compose.option_off", "off"),
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        onNoteTweetPillClicked();
                    }
                }));

        boolean hasPlace = selectedPlace != null && selectedPlace.id != null
                && !selectedPlace.id.isEmpty();
        String placeLabel = hasPlace
                ? (!selectedPlace.name.isEmpty() ? selectedPlace.name : selectedPlace.fullName)
                : HarpyI18n.t("compose.option_off", "off");
        list.addView(sheetActionRow(
                HarpyI18n.t("compose.add_location", "location"),
                placeLabel,
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        openLocationPicker();
                    }
                }));

        list.addView(sheetActionRow(
                HarpyI18n.t("compose.content_disclosures_title", "Content disclosures"),
                contentDisclosureSummary(),
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        showContentDisclosureDialog();
                    }
                }));

        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.post_options", "post options"))
                .view(list)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
    }

    private String contentDisclosureSummary() {
        StringBuilder sb = new StringBuilder();
        if (contentPaidPartnership) {
            sb.append(HarpyI18n.t("compose.content_paid_partnership", "Paid partnership"));
        }
        if (contentMadeWithAi) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(HarpyI18n.t("compose.content_made_with_ai", "Made with AI"));
        }
        if (sb.length() == 0) {
            return HarpyI18n.t("compose.content_disclosures_none", "none");
        }
        return sb.toString();
    }

    private void showContentDisclosureDialog() {
        if (posting) return;
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(4), 0, dp(4));

        final HarpySwitch paidSwitch = new HarpySwitch(activity, theme);
        paidSwitch.setChecked(contentPaidPartnership);
        TextView paidTitle = new TextView(activity);
        paidTitle.setText(HarpyI18n.t("compose.content_paid_partnership", "Paid partnership"));
        paidTitle.setTextSize(15 + theme.fontDelta);
        paidTitle.setTypeface(Fonts.openSans(activity, false));
        paidTitle.setTextColor(theme.text);
        TextView paidSub = new TextView(activity);
        paidSub.setText(HarpyI18n.t("compose.content_paid_partnership_desc",
                "Let others know this post promotes a brand or business."));
        paidSub.setTextSize(12 + theme.fontDelta);
        paidSub.setTypeface(Fonts.openSans(activity, false));
        paidSub.setTextColor(theme.subtext);
        LinearLayout paidRow = new LinearLayout(activity);
        paidRow.setOrientation(LinearLayout.HORIZONTAL);
        paidRow.setGravity(Gravity.CENTER_VERTICAL);
        paidRow.setPadding(dp(4), dp(10), dp(4), dp(10));
        LinearLayout paidCol = new LinearLayout(activity);
        paidCol.setOrientation(LinearLayout.VERTICAL);
        paidCol.addView(paidTitle);
        LinearLayout.LayoutParams paidSubLp = new LinearLayout.LayoutParams(-1, -2);
        paidSubLp.topMargin = dp(2);
        paidCol.addView(paidSub, paidSubLp);
        paidRow.addView(paidCol, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams switchLp = new LinearLayout.LayoutParams(-2, -2);
        switchLp.leftMargin = dp(12);
        paidRow.addView(paidSwitch, switchLp);
        paidRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                paidSwitch.toggle();
            }
        });
        list.addView(paidRow, new LinearLayout.LayoutParams(-1, -2));

        final HarpySwitch aiSwitch = new HarpySwitch(activity, theme);
        aiSwitch.setChecked(contentMadeWithAi);
        TextView aiTitle = new TextView(activity);
        aiTitle.setText(HarpyI18n.t("compose.content_made_with_ai", "Made with AI"));
        aiTitle.setTextSize(15 + theme.fontDelta);
        aiTitle.setTypeface(Fonts.openSans(activity, false));
        aiTitle.setTextColor(theme.text);
        TextView aiSub = new TextView(activity);
        aiSub.setText(HarpyI18n.t("compose.content_made_with_ai_desc",
                "Let others know this post contains synthetically-generated content."));
        aiSub.setTextSize(12 + theme.fontDelta);
        aiSub.setTypeface(Fonts.openSans(activity, false));
        aiSub.setTextColor(theme.subtext);
        LinearLayout aiRow = new LinearLayout(activity);
        aiRow.setOrientation(LinearLayout.HORIZONTAL);
        aiRow.setGravity(Gravity.CENTER_VERTICAL);
        aiRow.setPadding(dp(4), dp(10), dp(4), dp(10));
        LinearLayout aiCol = new LinearLayout(activity);
        aiCol.setOrientation(LinearLayout.VERTICAL);
        aiCol.addView(aiTitle);
        LinearLayout.LayoutParams aiSubLp = new LinearLayout.LayoutParams(-1, -2);
        aiSubLp.topMargin = dp(2);
        aiCol.addView(aiSub, aiSubLp);
        aiRow.addView(aiCol, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams aiSwitchLp = new LinearLayout.LayoutParams(-2, -2);
        aiSwitchLp.leftMargin = dp(12);
        aiRow.addView(aiSwitch, aiSwitchLp);
        aiRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aiSwitch.toggle();
            }
        });
        list.addView(aiRow, new LinearLayout.LayoutParams(-1, -2));

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.content_disclosures_title", "Content disclosures"))
                .view(list)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                contentPaidPartnership = paidSwitch.isChecked();
                                contentMadeWithAi = aiSwitch.isChecked();
                                updateOptionPills();
                            }
                        })
                .show();
    }

    private void refreshActiveExtras() {
        if (activeExtrasRow == null) return;
        activeExtrasRow.removeAllViews();
        int count = 0;
        if (conversationControl != null && !conversationControl.isEmpty()) {
            addActiveChip(HarpyI18n.tf("compose.extras_reply", "reply: %s",
                            replyControlLabel(conversationControl)),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openReplyControlDialog();
                        }
                    },
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            conversationControl = "";
                            updateOptionPills();
                        }
                    });
            count++;
        }
        if (noteTweetMode) {
            addActiveChip(HarpyI18n.t("compose.extras_long_post", "long post"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            onNoteTweetPillClicked();
                        }
                    },
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            noteTweetMode = false;
                            updateCounter();
                            updateSendEnabled();
                            updateOptionPills();
                        }
                    });
            count++;
        }
        if (selectedPlace != null && selectedPlace.id != null
                && !selectedPlace.id.isEmpty()) {
            String name = selectedPlace.name != null && !selectedPlace.name.isEmpty()
                    ? selectedPlace.name
                    : (selectedPlace.fullName != null ? selectedPlace.fullName : "");
            addActiveChip(HarpyI18n.tf("compose.extras_location", "location: %s", name),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openLocationPicker();
                        }
                    },
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            selectedPlace = null;
                            updateOptionPills();
                        }
                    });
            count++;
        }
        if (contentPaidPartnership) {
            addActiveChip(HarpyI18n.t("compose.extras_paid_partnership", "paid partnership"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showContentDisclosureDialog();
                        }
                    },
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            contentPaidPartnership = false;
                            updateOptionPills();
                        }
                    });
            count++;
        }
        if (contentMadeWithAi) {
            addActiveChip(HarpyI18n.t("compose.extras_made_with_ai", "made with AI"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showContentDisclosureDialog();
                        }
                    },
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            contentMadeWithAi = false;
                            updateOptionPills();
                        }
                    });
            count++;
        }
        if (activeExtrasScroll != null) {
            activeExtrasScroll.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void addActiveChip(String label, View.OnClickListener open,
                               View.OnClickListener remove) {
        LinearLayout chip = new LinearLayout(activity);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setBackground(rounded(theme.alternateCard, 14f));

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(12 + theme.fontDelta);
        labelView.setTypeface(Fonts.openSans(activity, false));
        labelView.setTextColor(theme.text);
        labelView.setPadding(dp(10), dp(6), dp(4), dp(6));
        labelView.setOnClickListener(open);
        chip.addView(labelView, new LinearLayout.LayoutParams(-2, -2));

        TextView removeView = new TextView(activity);
        removeView.setText("\u2715");
        removeView.setTextSize(11);
        removeView.setTextColor(theme.subtext);
        removeView.setGravity(Gravity.CENTER);
        removeView.setPadding(dp(6), dp(6), dp(10), dp(6));
        removeView.setOnClickListener(remove);
        chip.addView(removeView, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        if (activeExtrasRow.getChildCount() > 0) lp.leftMargin = dp(8);
        activeExtrasRow.addView(chip, lp);
    }

    private void rebuildMediaPreview(boolean animateFade) {
        if (mediaRoot == null || mediaGridHolder == null) return;
        mediaGridHolder.removeAllViews();
        if (mediaUris.isEmpty()) {
            mediaRoot.setVisibility(View.GONE);
            return;
        }
        mediaGridHolder.addView(buildMediaGrid(), new LinearLayout.LayoutParams(-1, -2));
        mediaRoot.setVisibility(View.VISIBLE);
        if (clearButtonView != null) clearButtonView.bringToFront();
        if (animateFade) {
            mediaRoot.setAlpha(0f);
            mediaRoot.animate().alpha(1f).setDuration(250).start();
        } else {
            mediaRoot.setAlpha(1f);
        }
    }

    private View buildMediaGrid() {
        int count = Math.min(4, mediaUris.size());
        int height = Math.max(dp(90), mediaContentWidth() * 9 / 16);
        LinearLayout grid = new LinearLayout(activity);
        grid.setOrientation(LinearLayout.VERTICAL);

        if (count == 1) {
            grid.addView(mediaSingleView(),
                    new LinearLayout.LayoutParams(-1, -2));
        } else if (count == 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(mediaTile(0), new LinearLayout.LayoutParams(0, height, 1f));
            LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(0, height, 1f);
            second.leftMargin = dp(2);
            row.addView(mediaTile(1), second);
            grid.addView(row, new LinearLayout.LayoutParams(-1, height));
        } else if (count == 3) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(mediaTile(0), new LinearLayout.LayoutParams(0, height, 1f));
            LinearLayout right = new LinearLayout(activity);
            right.setOrientation(LinearLayout.VERTICAL);
            right.addView(mediaTile(1), new LinearLayout.LayoutParams(-1, 0, 1f));
            LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(-1, 0, 1f);
            second.topMargin = dp(2);
            right.addView(mediaTile(2), second);
            LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(0, height, 1f);
            rightParams.leftMargin = dp(2);
            row.addView(right, rightParams);
            grid.addView(row, new LinearLayout.LayoutParams(-1, height));
        } else if (count == 4) {
            int rowHeight = Math.max(dp(45), (height - dp(2)) / 2);
            grid.addView(mediaRow(0, 2), new LinearLayout.LayoutParams(-1, rowHeight));
            LinearLayout.LayoutParams secondRow =
                    new LinearLayout.LayoutParams(-1, rowHeight);
            secondRow.topMargin = dp(2);
            grid.addView(mediaRow(2, 4), secondRow);
        }
        return grid;
    }

    private View mediaSingleView() {
        if (mediaKinds.get(0) != MEDIA_VIDEO) {
            FrameLayout tile = new FrameLayout(activity);
            ImageView image = new ImageView(activity);
            image.setAdjustViewBounds(true);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setMaxHeight((int) (activity.getResources().getDisplayMetrics().heightPixels * 0.8f));
            try {
                image.setImageURI(mediaUris.get(0));
            } catch (Throwable ignored) {
            }
            tile.addView(image, new FrameLayout.LayoutParams(-1, -2));
            addAltButton(tile, 0);
            return tile;
        }
        return mediaTile(0);
    }

    private View mediaRow(int start, int end) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = start; i < end; i++) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1f);
            if (i > start) params.leftMargin = dp(2);
            row.addView(mediaTile(i), params);
        }
        return row;
    }

    private View mediaTile(int index) {
        final FrameLayout tile = new FrameLayout(activity);
        final Uri uri = mediaUris.get(index);
        int kind = mediaKinds.get(index);
        if (kind == MEDIA_VIDEO) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF111418);
            tile.setBackground(bg);
            final TextView play = new TextView(activity);
            play.setText("▶");
            play.setTextSize(24);
            play.setTextColor(Color.WHITE);
            play.setGravity(Gravity.CENTER);
            tile.addView(play, new FrameLayout.LayoutParams(-1, -1));
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final Bitmap frame = videoFrame(uri);
                    if (frame == null) return;
                    tile.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!tile.isAttachedToWindow()) return;
                            ImageView image = new ImageView(activity);
                            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            image.setImageBitmap(frame);
                            tile.addView(image, 0, new FrameLayout.LayoutParams(-1, -1));
                        }
                    });
                }
            }).start();
        } else {
            ImageView image = new ImageView(activity);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            try {
                image.setImageURI(uri);
            } catch (Throwable ignored) {
            }
            tile.addView(image, new FrameLayout.LayoutParams(-1, -1));
        }
        addAltButton(tile, index);
        return tile;
    }

    private void addAltButton(final FrameLayout tile, final int index) {
        LinearLayout badges = new LinearLayout(activity);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setGravity(Gravity.CENTER_VERTICAL);

        String existingAlt = index < mediaAltTexts.size() ? mediaAltTexts.get(index) : "";
        boolean hasAlt = existingAlt != null && !existingAlt.trim().isEmpty();
        badges.addView(mediaBadge(hasAlt ? "ALT ✓" : "ALT",
                hasAlt ? theme.primary : 0x99000000));

        if (index < mediaSensitiveWarnings.size()
                && mediaSensitiveWarnings.get(index) != null
                && !mediaSensitiveWarnings.get(index).isEmpty()) {
            LinearLayout.LayoutParams cwLp = new LinearLayout.LayoutParams(-2, -2);
            cwLp.leftMargin = dp(4);
            badges.addView(mediaBadge("CW", 0xCCBF360C), cwLp);
        }

        if (index < mediaTaggedUserIds.size()
                && mediaTaggedUserIds.get(index) != null
                && !mediaTaggedUserIds.get(index).isEmpty()) {
            LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(-2, -2);
            tagLp.leftMargin = dp(4);
            badges.addView(mediaBadge("@" + mediaTaggedUserIds.get(index).size(),
                    0xCC1E88E5), tagLp);
        }

        View.OnClickListener openActions = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMediaActionsDialog(index);
            }
        };
        tile.setOnClickListener(openActions);
        badges.setOnClickListener(openActions);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2);
        lp.gravity = Gravity.BOTTOM | Gravity.END;
        lp.rightMargin = dp(6);
        lp.bottomMargin = dp(6);
        tile.addView(badges, lp);
        tile.bringChildToFront(badges);
    }

    private TextView mediaBadge(String label, int bgColor) {
        TextView badge = new TextView(activity);
        badge.setText(label);
        badge.setTextSize(10);
        badge.setTypeface(Fonts.openSans(activity, true));
        badge.setTextColor(Color.WHITE);
        badge.setPadding(dp(6), dp(2), dp(6), dp(2));
        badge.setBackground(rounded(bgColor, 6f));
        return badge;
    }

    private void showMediaActionsDialog(final int index) {
        if (index < 0 || index >= mediaUris.size()) return;
        final int kind = index < mediaKinds.size() ? mediaKinds.get(index) : MEDIA_IMAGE;
        final Uri uri = mediaUris.get(index);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];

        list.addView(dialogActionRow(
                HarpyI18n.t("compose.alt_text", "alt text"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        editAltText(index);
                    }
                }));
        list.addView(dialogActionRow(
                HarpyI18n.t("compose.content_warning", "content warning"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        editSensitiveWarnings(index);
                    }
                }));
        if (kind == MEDIA_IMAGE) {
            list.addView(dialogActionRow(
                    HarpyI18n.t("compose.tag_people", "tag people"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            editTaggedUsers(index);
                        }
                    }));
            list.addView(dialogActionRow(
                    HarpyI18n.t("compose.edit_photo", "edit photo"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            hideKeyboard();
                            host.openPhotoEditor(ComposePage.this, uri, index);
                        }
                    }));
        } else if (kind == MEDIA_VIDEO) {
            list.addView(dialogActionRow(
                    HarpyI18n.t("compose.trim_video", "trim video"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            hideKeyboard();
                            host.openVideoTrim(ComposePage.this, uri, index);
                        }
                    }));
        }
        TextView removeRow = dialogActionRow(
                HarpyI18n.t("common.remove", "remove"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        removeMediaAt(index);
                    }
                });
        removeRow.setTextColor(theme.error);
        list.addView(removeRow);

        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.media_options", "media options"))
                .view(list)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
    }

    private TextView dialogActionRow(String label, View.OnClickListener click) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.text);
        tv.setPadding(dp(8), dp(12), dp(8), dp(12));
        tv.setOnClickListener(click);
        return tv;
    }

    private void removeMediaAt(int index) {
        if (index < 0 || index >= mediaUris.size()) return;
        mediaUris.remove(index);
        if (index < mediaKinds.size()) mediaKinds.remove(index);
        if (index < mediaAltTexts.size()) mediaAltTexts.remove(index);
        if (index < mediaSensitiveWarnings.size()) mediaSensitiveWarnings.remove(index);
        if (index < mediaTaggedUserIds.size()) mediaTaggedUserIds.remove(index);
        if (index < mediaTaggedUserNames.size()) mediaTaggedUserNames.remove(index);
        rebuildMediaPreview(false);
        updateSendEnabled();
    }

    private void editSensitiveWarnings(final int index) {
        if (index < 0 || index >= mediaSensitiveWarnings.size()) return;
        final String[] keys = new String[] { "adult_content", "graphic_violence", "other" };
        final String[] labels = new String[] {
                HarpyI18n.t("compose.cw_adult", "nudity / adult content"),
                HarpyI18n.t("compose.cw_violence", "graphic violence"),
                HarpyI18n.t("compose.cw_other", "other sensitive content")
        };
        final List<String> current = new ArrayList<>(mediaSensitiveWarnings.get(index));
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        final HarpySwitch[] switches = new HarpySwitch[keys.length];
        for (int i = 0; i < keys.length; i++) {
            final int kIdx = i;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4), dp(8), dp(4), dp(8));
            TextView lbl = new TextView(activity);
            lbl.setText(labels[i]);
            lbl.setTextSize(14);
            lbl.setTypeface(Fonts.openSans(activity, false));
            lbl.setTextColor(theme.text);
            row.addView(lbl, new LinearLayout.LayoutParams(0, -2, 1f));
            HarpySwitch sw = new HarpySwitch(activity, theme);
            sw.setChecked(current.contains(keys[i]));
            sw.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(HarpySwitch view, boolean checked) {
                    if (checked) {
                        if (!current.contains(keys[kIdx])) current.add(keys[kIdx]);
                    } else {
                        current.remove(keys[kIdx]);
                    }
                }
            });
            switches[i] = sw;
            row.addView(sw);
            box.addView(row);
        }
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.content_warning", "content warning"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                mediaSensitiveWarnings.set(index, current);
                                rebuildMediaPreview(false);
                            }
                        })
                .show();
    }

    private void editTaggedUsers(final int index) {
        if (index < 0 || index >= mediaTaggedUserIds.size()) return;
        final List<String> selectedIds = new ArrayList<>(mediaTaggedUserIds.get(index));
        final List<String> selectedNames = new ArrayList<>(mediaTaggedUserNames.get(index));
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        final TextView selectedSummary = new TextView(activity);
        selectedSummary.setTextSize(12);
        selectedSummary.setTypeface(Fonts.openSans(activity, false));
        selectedSummary.setTextColor(theme.primary);
        selectedSummary.setPadding(dp(4), 0, dp(4), dp(8));
        updateTagSummary(selectedSummary, selectedNames);
        container.addView(selectedSummary);

        final EditText search = new EditText(activity);
        search.setSingleLine(true);
        search.setBackground(rounded(theme.alternateCard, 10f));
        search.setPadding(dp(10), dp(8), dp(10), dp(8));
        search.setTextSize(14);
        search.setTextColor(theme.text);
        search.setHintTextColor(theme.subtext);
        search.setHint(HarpyI18n.t("compose.tag_people_hint", "search people to tag"));
        container.addView(search);

        final LinearLayout results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams resLp = new LinearLayout.LayoutParams(-1, -2);
        resLp.topMargin = dp(8);
        container.addView(results, resLp);

        final int[] reqSeq = new int[] { 0 };
        final Runnable[] pending = new Runnable[1];
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (pending[0] != null) autocompleteHandler.removeCallbacks(pending[0]);
                final String q = s != null ? s.toString().trim() : "";
                if (q.isEmpty()) {
                    results.removeAllViews();
                    return;
                }
                final int seq = ++reqSeq[0];
                pending[0] = new Runnable() {
                    @Override
                    public void run() {
                        HarpyBackend.get().search().searchUsers(q, null,
                                new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                                    @Override
                                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                                        if (destroyed || seq != reqSeq[0]) return;
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (destroyed || seq != reqSeq[0]) return;
                                                results.removeAllViews();
                                                if (page == null || page.items == null) return;
                                                int limit = Math.min(5, page.items.size());
                                                for (int i = 0; i < limit; i++) {
                                                    final UserModel u = page.items.get(i);
                                                    if (u == null || u.id == null || u.id.trim().isEmpty()) continue;
                                                    final String uid = u.id.trim();
                                                    final String label = !u.screenName.isEmpty()
                                                            ? "@" + u.screenName : u.name;
                                                    final TextView row = new TextView(activity);
                                                    row.setText((selectedIds.contains(uid) ? "✓ " : "") + label);
                                                    row.setTextSize(14);
                                                    row.setTextColor(selectedIds.contains(uid)
                                                            ? theme.primary : theme.text);
                                                    row.setPadding(dp(8), dp(8), dp(8), dp(8));
                                                    row.setOnClickListener(new View.OnClickListener() {
                                                        @Override
                                                        public void onClick(View v) {
                                                            int pos = selectedIds.indexOf(uid);
                                                            if (pos >= 0) {
                                                                selectedIds.remove(pos);
                                                                if (pos < selectedNames.size()) {
                                                                    selectedNames.remove(pos);
                                                                }
                                                            } else if (selectedIds.size() < MAX_TAGGED_USERS) {
                                                                selectedIds.add(uid);
                                                                selectedNames.add(label);
                                                            } else {
                                                                HarpyToast.show(activity, theme,
                                                                        HarpyI18n.tf("compose.tag_limit_reached",
                                                                                "you can tag up to %d people",
                                                                                MAX_TAGGED_USERS),
                                                                        false);
                                                            }
                                                            boolean sel = selectedIds.contains(uid);
                                                            row.setText((sel ? "✓ " : "") + label);
                                                            row.setTextColor(sel ? theme.primary : theme.text);
                                                            updateTagSummary(selectedSummary, selectedNames);
                                                        }
                                                    });
                                                    results.addView(row);
                                                }
                                            }
                                        });
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                    }
                                });
                    }
                };
                autocompleteHandler.postDelayed(pending[0], 300L);
            }
        });

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.tag_people", "tag people"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                mediaTaggedUserIds.set(index, selectedIds);
                                mediaTaggedUserNames.set(index, selectedNames);
                                rebuildMediaPreview(false);
                            }
                        })
                .show();
    }

    private static void updateTagSummary(TextView tv, List<String> names) {
        if (tv == null) return;
        int count = names != null ? names.size() : 0;
        int remaining = Math.max(0, MAX_TAGGED_USERS - count);
        String header = HarpyI18n.tf("compose.tag_remaining",
                "%d / %d tagged · %d remaining", count, MAX_TAGGED_USERS, remaining);
        if (names == null || names.isEmpty()) {
            tv.setText(header);
            return;
        }
        StringBuilder sb = new StringBuilder(header);
        sb.append("\n");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(names.get(i));
        }
        tv.setText(sb.toString());
    }

    private void editAltText(final int index) {
        if (index < 0 || index >= mediaUris.size() || index >= mediaAltTexts.size()) return;
        final android.widget.EditText input = new android.widget.EditText(activity);
        input.setBackground(rounded(theme.card, 12f));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setTextSize(15);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.subtext);
        input.setHint(HarpyI18n.t("compose.alt_text_hint", "describe this media"));
        input.setMaxLines(4);
        String existingAlt = mediaAltTexts.get(index) != null ? mediaAltTexts.get(index) : "";
        if (existingAlt.length() > ALT_TEXT_MAX) {
            existingAlt = existingAlt.substring(0, ALT_TEXT_MAX);
        }
        input.setFilters(new android.text.InputFilter[] {
                new android.text.InputFilter.LengthFilter(ALT_TEXT_MAX)
        });
        input.setText(existingAlt);
        input.setSelection(input.getText().length());

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView counter = new TextView(activity);
        counter.setTextSize(12);
        counter.setTypeface(Fonts.openSans(activity, false));
        counter.setTextColor(theme.subtext);
        counter.setText(HarpyI18n.tf("compose.alt_text_counter", "%d / %d",
                existingAlt.length(), ALT_TEXT_MAX));
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int len = s != null ? s.length() : 0;
                counter.setText(HarpyI18n.tf("compose.alt_text_counter", "%d / %d",
                        len, ALT_TEXT_MAX));
                counter.setTextColor(len >= ALT_TEXT_MAX ? theme.error : theme.subtext);
            }
        });
        box.addView(input, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams counterLp = new LinearLayout.LayoutParams(-2, -2);
        counterLp.gravity = Gravity.END;
        counterLp.topMargin = dp(4);
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        TextView help = new TextView(activity);
        help.setText(HarpyI18n.t("compose.alt_text_help", "learn more about alt text"));
        help.setTextSize(12);
        help.setTypeface(Fonts.openSans(activity, false));
        help.setTextColor(theme.primary);
        help.setPadding(dp(2), dp(4), dp(8), dp(4));
        help.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://help.x.com/en/using-x/picture-descriptions")));
                } catch (Throwable ignored) {
                }
            }
        });
        footer.addView(help, new LinearLayout.LayoutParams(0, -2, 1f));
        footer.addView(counter);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(-1, -2);
        footerLp.topMargin = dp(4);
        box.addView(footer, footerLp);

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.alt_text", "alt text"))
                .message(HarpyI18n.t("compose.alt_text_desc",
                        "helps people who cannot see the media"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String value = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                if (value.length() > ALT_TEXT_MAX) {
                                    value = value.substring(0, ALT_TEXT_MAX);
                                }
                                mediaAltTexts.set(index, value);
                                rebuildMediaPreview(false);
                            }
                        })
                .show();
    }

    private Bitmap videoFrame(Uri uri) {
        MediaMetadataRetriever retriever = null;
        try {
            retriever = new MediaMetadataRetriever();
            retriever.setDataSource(activity, uri);
            return retriever.getFrameAtTime(0,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (retriever != null) {
                try {
                    retriever.release();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private int mediaContentWidth() {
        int screen = HarpyLayout.pageContentWidthPx(activity);
        int width = screen - dp(64);
        return width > 0 ? width : dp(320);
    }

    // ---- media picking ----

    private void pickMedia() {
        if (pollActive) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_no_media",
                            "polls can't be combined with media"),
                    true);
            return;
        }
        host.openMediaPicker(this, -1);
    }

    void onMediaPicked(List<Uri> picked, int threadSlotIndex) {
        if (destroyed || picked == null || picked.isEmpty()) return;
        if (pollActive) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_no_media",
                            "polls can't be combined with media"),
                    true);
            return;
        }
        if (threadSlotIndex >= 0) {
            if (threadSlotIndex >= threadReplies.size()) return;
            ThreadSlot slot = threadReplies.get(threadSlotIndex);
            for (Uri uri : picked) {
                if (uri == null || slot.mediaUris.contains(uri)) continue;
                int kind = classifyMedia(uri);
                if (kind == MEDIA_VIDEO && !slot.mediaUris.isEmpty()) continue;
                if (kind == MEDIA_GIF && !slot.mediaUris.isEmpty()) continue;
                if (kind == MEDIA_IMAGE && (slot.mediaKinds.contains(MEDIA_VIDEO)
                        || slot.mediaKinds.contains(MEDIA_GIF) || slot.mediaUris.size() >= 4)) {
                    continue;
                }
                slot.mediaUris.add(uri);
                slot.mediaKinds.add(kind);
                slot.mediaAltTexts.add("");
                slot.mediaSensitiveWarnings.add(new ArrayList<String>());
                slot.mediaTaggedUserIds.add(new ArrayList<String>());
                slot.mediaTaggedUserNames.add(new ArrayList<String>());
            }
            rebuildThreadViews();
            updateSendEnabled();
            return;
        }
        boolean wasEmpty = mediaUris.isEmpty();
        if (addPickedMedia(picked)) {
            rebuildMediaPreview(wasEmpty);
            updateSendEnabled();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_PICK_POLL_IMAGE) {
            int idx = pendingPollImageIndex;
            pendingPollImageIndex = -1;
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null
                    || idx < 0 || idx >= pollDraftImageUris.size()) {
                return;
            }
            Uri uri = data.getData();
            String mime = null;
            try {
                mime = activity.getContentResolver().getType(uri);
            } catch (Throwable ignored) {
            }
            if (mime != null && mime.startsWith("image/")
                    && !"image/gif".equalsIgnoreCase(mime)) {
                pollDraftImageUris.set(idx, uri);
                refreshPollDraftImageUi(idx);
            } else {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("compose.poll_image_invalid",
                                "choose a still image for this choice"),
                        false);
            }
            return;
        }
        if (requestCode == REQUEST_PICK_THREAD_MEDIA) {
            int slotIdx = pendingThreadPickIndex;
            pendingThreadPickIndex = -1;
            if (resultCode != Activity.RESULT_OK || data == null) return;
            if (slotIdx < 0 || slotIdx >= threadReplies.size()) return;
            List<Uri> picked = extractPickedUris(data);
            if (picked.isEmpty()) return;
            ThreadSlot slot = threadReplies.get(slotIdx);
            for (Uri uri : picked) {
                if (uri == null || slot.mediaUris.contains(uri)) continue;
                int kind = classifyMedia(uri);
                if (kind == MEDIA_VIDEO && !slot.mediaUris.isEmpty()) continue;
                if (kind == MEDIA_GIF && !slot.mediaUris.isEmpty()) continue;
                if (kind == MEDIA_IMAGE && (slot.mediaKinds.contains(MEDIA_VIDEO)
                        || slot.mediaKinds.contains(MEDIA_GIF) || slot.mediaUris.size() >= 4)) {
                    continue;
                }
                slot.mediaUris.add(uri);
                slot.mediaKinds.add(kind);
                slot.mediaAltTexts.add("");
                slot.mediaSensitiveWarnings.add(new ArrayList<String>());
                slot.mediaTaggedUserIds.add(new ArrayList<String>());
                slot.mediaTaggedUserNames.add(new ArrayList<String>());
            }
            rebuildThreadViews();
            updateSendEnabled();
            return;
        }
        if (requestCode != REQUEST_PICK_MEDIA) return;
        if (resultCode != Activity.RESULT_OK || data == null) return;

        List<Uri> picked = extractPickedUris(data);
        if (picked.isEmpty()) return;
        if (pollActive) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_no_media",
                            "polls can't be combined with media"),
                    true);
            return;
        }

        boolean wasEmpty = mediaUris.isEmpty();
        if (addPickedMedia(picked)) {
            rebuildMediaPreview(wasEmpty);
            updateSendEnabled();
        }
    }

    private List<Uri> extractPickedUris(Intent data) {
        List<Uri> picked = new ArrayList<>();
        try {
            ClipData clip = data.getClipData();
            if (clip != null) {
                for (int i = 0; i < clip.getItemCount(); i++) {
                    Uri uri = clip.getItemAt(i).getUri();
                    if (uri != null) picked.add(uri);
                }
            } else if (data.getData() != null) {
                picked.add(data.getData());
            }
        } catch (Throwable ignored) {
        }
        return picked;
    }

    private boolean addPickedMedia(List<Uri> picked) {
        if (pollActive) return false;
        boolean changed = false;
        boolean toastedTooMany = false;
        boolean toastedGif = false;
        boolean toastedVideo = false;
        boolean toastedInvalid = false;
        for (Uri uri : picked) {
            if (uri == null || mediaUris.contains(uri)) continue;
            int kind = classifyMedia(uri);
            if (kind == MEDIA_VIDEO) {
                if (!mediaUris.isEmpty()) {
                    if (hasKind(MEDIA_VIDEO)) {
                        if (!toastedVideo) {
                            toastedVideo = true;
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("compose.one_video_only",
                                            "only one video can be attached"),
                                    false);
                        }
                    } else if (!toastedInvalid) {
                        toastedInvalid = true;
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("compose.invalid_selection",
                                        "invalid selection\nadd up to 4 images, 1 gif or 1 video"),
                                true);
                    }
                    continue;
                }
            } else if (kind == MEDIA_GIF) {
                if (hasKind(MEDIA_VIDEO) || hasKind(MEDIA_IMAGE)) {
                    if (!toastedInvalid) {
                        toastedInvalid = true;
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("compose.invalid_selection",
                                        "invalid selection\nadd up to 4 images, 1 gif or 1 video"),
                                true);
                    }
                    continue;
                }
                if (hasKind(MEDIA_GIF)) {
                    if (!toastedGif) {
                        toastedGif = true;
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("compose.one_gif_only",
                                        "only one gif can be attached"),
                                false);
                    }
                    continue;
                }
            } else {
                if (hasKind(MEDIA_VIDEO) || hasKind(MEDIA_GIF)) {
                    if (!toastedInvalid) {
                        toastedInvalid = true;
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("compose.invalid_selection",
                                        "invalid selection\nadd up to 4 images, 1 gif or 1 video"),
                                true);
                    }
                    continue;
                }
                if (countKind(MEDIA_IMAGE) >= 4) {
                    if (!toastedTooMany) {
                        toastedTooMany = true;
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("compose.too_many_images",
                                        "only up to 4 images can be attached"),
                                false);
                    }
                    continue;
                }
            }
            mediaUris.add(uri);
            mediaKinds.add(kind);
            mediaAltTexts.add("");
            mediaSensitiveWarnings.add(new ArrayList<String>());
            mediaTaggedUserIds.add(new ArrayList<String>());
            mediaTaggedUserNames.add(new ArrayList<String>());
            changed = true;
        }
        return changed;
    }

    void addSharedMediaUris(final List<Uri> uris) {
        if (uris == null || uris.isEmpty()) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final List<Uri> copy = new ArrayList<Uri>(uris);
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (!destroyed) addSharedMediaUris(copy);
                }
            });
            return;
        }
        if (rootView == null) {
            for (Uri uri : uris) {
                if (uri != null) pendingSharedMediaUris.add(uri);
            }
            return;
        }
        boolean wasEmpty = mediaUris.isEmpty();
        if (addPickedMedia(uris)) {
            rebuildMediaPreview(wasEmpty);
            updateSendEnabled();
        }
    }

    private int classifyMedia(Uri uri) {
        String mime = null;
        try {
            mime = activity.getContentResolver().getType(uri);
        } catch (Throwable ignored) {
        }
        String path = uri.getPath();
        String lowerPath = path != null ? path.toLowerCase(Locale.US) : "";
        if (mime != null && mime.indexOf('*') < 0) {
            if ("image/gif".equals(mime)) return MEDIA_GIF;
            if (mime.startsWith("video/")) return MEDIA_VIDEO;
            if (mime.startsWith("image/")) return MEDIA_IMAGE;
        }
        if (lowerPath.endsWith(".gif")) return MEDIA_GIF;
        if (lowerPath.endsWith(".mp4") || lowerPath.endsWith(".mov")
                || lowerPath.endsWith(".webm") || lowerPath.endsWith(".3gp")
                || lowerPath.endsWith(".mkv")) {
            return MEDIA_VIDEO;
        }
        return MEDIA_IMAGE;
    }

    private boolean hasKind(int kind) {
        return countKind(kind) > 0;
    }

    private int countKind(int kind) {
        int count = 0;
        for (Integer existing : mediaKinds) {
            if (existing == kind) count++;
        }
        return count;
    }

    private void clearMedia() {
        mediaUris.clear();
        mediaKinds.clear();
        mediaAltTexts.clear();
        mediaSensitiveWarnings.clear();
        mediaTaggedUserIds.clear();
        mediaTaggedUserNames.clear();
        rebuildMediaPreview(false);
        updateSendEnabled();
    }

    private void clearDraft() {
        if (currentLocalDraftId != null && !currentLocalDraftId.isEmpty()) {
            DraftStore.delete(activity, currentLocalDraftId);
        }
        currentLocalDraftId = "";
        currentServerDraftId = "";
        mediaUris.clear();
        mediaKinds.clear();
        mediaAltTexts.clear();
        mediaSensitiveWarnings.clear();
        mediaTaggedUserIds.clear();
        mediaTaggedUserNames.clear();
        threadReplies.clear();
        selectedPlace = null;
        conversationControl = "";
        noteTweetMode = false;
        contentPaidPartnership = false;
        contentMadeWithAi = false;
        resetPollState();
        rebuildMediaPreview(false);
        rebuildThreadViews();
        updatePollUi();
        updateOptionPills();
        if (editor != null) editor.setText("");
        updateSendEnabled();
    }

    // ---- poll ----

    private void openPollDialog() {
        if (posting) return;
        if (editTargetTweet != null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.edit_no_poll_schedule",
                            "polls and scheduling are not available when editing a post"),
                    false);
            return;
        }
        if (!pollActive && !mediaUris.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_no_media",
                            "polls can't be combined with media"),
                    true);
            return;
        }
        hideKeyboard();
        final LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        final EditText[] choiceInputs = new EditText[POLL_MAX_CHOICES];
        pollDraftImageUris.clear();
        for (int i = 0; i < POLL_MAX_CHOICES; i++) {
            Uri existingImage = (pollActive && i < pollChoiceImageUris.size())
                    ? pollChoiceImageUris.get(i) : null;
            pollDraftImageUris.add(existingImage);
        }
        for (int i = 0; i < POLL_MAX_CHOICES; i++) {
            final int choiceIdx = i;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            EditText input = new EditText(activity);
            input.setSingleLine(true);
            input.setBackground(rounded(theme.alternateCard, 10f));
            input.setPadding(dp(12), dp(10), dp(12), dp(10));
            input.setTextSize(15);
            input.setTypeface(Fonts.openSans(activity, false));
            input.setTextColor(theme.text);
            input.setHintTextColor(theme.subtext);
            String fallback = i < POLL_MIN_CHOICES
                    ? "choice " + (i + 1) : "choice " + (i + 1) + " (optional)";
            input.setHint(HarpyI18n.t("compose.poll_choice_" + (i + 1), fallback));
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            if (pollActive && i < pollChoices.size()) {
                input.setText(pollChoices.get(i));
                input.setSelection(input.getText().length());
            }
            row.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));

            final TextView imageBtn = new TextView(activity);
            imageBtn.setTextSize(11);
            imageBtn.setTypeface(Fonts.openSans(activity, true));
            imageBtn.setGravity(Gravity.CENTER);
            imageBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
            imageBtn.setBackground(rounded(theme.alternateCard, 10f));
            imageBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openPollImagePicker(choiceIdx);
                }
            });
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(-2, -2);
            imgLp.leftMargin = dp(6);
            row.addView(imageBtn, imgLp);
            pollDraftImageButtons[i] = imageBtn;

            TextView removeBtn = new TextView(activity);
            removeBtn.setText("\u2715");
            removeBtn.setTextSize(12);
            removeBtn.setTextColor(theme.error);
            removeBtn.setGravity(Gravity.CENTER);
            removeBtn.setPadding(dp(8), dp(8), dp(4), dp(8));
            removeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (choiceIdx < pollDraftImageUris.size()) {
                        pollDraftImageUris.set(choiceIdx, null);
                    }
                    if (pendingPollImageIndex == choiceIdx) pendingPollImageIndex = -1;
                    refreshPollDraftImageUi(choiceIdx);
                }
            });
            row.addView(removeBtn);
            pollDraftImageRemoveViews[i] = removeBtn;
            refreshPollDraftImageUi(i);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(8);
            form.addView(row, lp);
            choiceInputs[i] = input;
        }

        LinearLayout durationRow = new LinearLayout(activity);
        durationRow.setOrientation(LinearLayout.HORIZONTAL);
        durationRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams durationRowParams =
                new LinearLayout.LayoutParams(-1, -2);
        durationRowParams.topMargin = dp(12);
        TextView durationLabel = new TextView(activity);
        durationLabel.setText(HarpyI18n.t("compose.poll_duration",
                "duration (minutes)"));
        durationLabel.setTextSize(13);
        durationLabel.setTypeface(Fonts.openSans(activity, false));
        durationLabel.setTextColor(theme.subtext);
        durationRow.addView(durationLabel, new LinearLayout.LayoutParams(0, -2, 1f));
        final EditText durationInput = new EditText(activity);
        durationInput.setSingleLine(true);
        durationInput.setBackground(rounded(theme.alternateCard, 10f));
        durationInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        durationInput.setTextSize(15);
        durationInput.setTypeface(Fonts.openSans(activity, false));
        durationInput.setTextColor(theme.text);
        durationInput.setHintTextColor(theme.subtext);
        durationInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        durationInput.setText(String.valueOf(pollActive
                ? pollDurationMinutes : POLL_DEFAULT_DURATION_MINUTES));
        durationInput.setSelection(durationInput.getText().length());
        durationRow.addView(durationInput, new LinearLayout.LayoutParams(dp(96), -2));
        form.addView(durationRow, durationRowParams);

        final HarpyDialog[] holder = new HarpyDialog[1];
        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.poll_title", "add poll"))
                .message(HarpyI18n.t("compose.poll_desc",
                        "2-4 choices, duration at least 5 minutes"))
                .view(form)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (!pollActive && !mediaUris.isEmpty()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("compose.poll_no_media",
                                                    "polls can't be combined with media"),
                                            true);
                                    return;
                                }
                                List<String> choices = new ArrayList<>();
                                List<Uri> choiceImages = new ArrayList<>();
                                for (int i = 0; i < choiceInputs.length; i++) {
                                    Editable editable = choiceInputs[i].getText();
                                    String value = editable != null
                                            ? editable.toString().trim() : "";
                                    if (!value.isEmpty()) {
                                        choices.add(value);
                                        choiceImages.add(i < pollDraftImageUris.size()
                                                ? pollDraftImageUris.get(i) : null);
                                    }
                                }
                                if (choices.size() < POLL_MIN_CHOICES) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("compose.poll_min_choices",
                                                    "add at least 2 choices"),
                                            true);
                                    return;
                                }
                                int duration;
                                try {
                                    Editable raw = durationInput.getText();
                                    duration = Integer.parseInt(
                                            raw != null ? raw.toString().trim() : "");
                                } catch (Throwable ignored) {
                                    duration = -1;
                                }
                                if (duration < POLL_MIN_DURATION_MINUTES) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("compose.poll_bad_duration",
                                                    "duration must be at least 5 minutes"),
                                            true);
                                    return;
                                }
                                pollChoices.clear();
                                pollChoices.addAll(choices);
                                pollChoiceImageUris.clear();
                                pollChoiceImageUris.addAll(choiceImages);
                                pollDurationMinutes = duration;
                                pollActive = true;
                                updatePollUi();
                                updateSendEnabled();
                                if (holder[0] != null) holder[0].dismiss();
                            }
                        })
                .autoDismissPositive(false)
                .show();
    }

    private void clearPoll() {
        if (posting) return;
        resetPollState();
        updatePollUi();
        updateSendEnabled();
    }

    private void resetPollState() {
        pollActive = false;
        pollChoices.clear();
        pollChoiceImageUris.clear();
        pollDraftImageUris.clear();
        pendingPollImageIndex = -1;
        pollDurationMinutes = POLL_DEFAULT_DURATION_MINUTES;
    }

    private void openPollImagePicker(int choiceIndex) {
        pendingPollImageIndex = choiceIndex;
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, REQUEST_PICK_POLL_IMAGE);
        } catch (Throwable ignored) {
            pendingPollImageIndex = -1;
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.no_media_picker", "no media picker available"),
                    false);
        }
    }

    private void refreshPollDraftImageUi(int index) {
        if (index < 0 || index >= POLL_MAX_CHOICES) return;
        Uri image = index < pollDraftImageUris.size() ? pollDraftImageUris.get(index) : null;
        TextView btn = pollDraftImageButtons[index];
        if (btn != null) {
            boolean has = image != null;
            btn.setText(has
                    ? HarpyI18n.t("compose.poll_image_set", "image \u2713")
                    : HarpyI18n.t("compose.poll_image_add", "image"));
            btn.setTextColor(has ? theme.onPrimary : theme.subtext);
            btn.setBackground(rounded(has ? theme.primary : theme.alternateCard, 10f));
        }
        TextView remove = pollDraftImageRemoveViews[index];
        if (remove != null) {
            remove.setVisibility(image != null ? View.VISIBLE : View.GONE);
        }
    }

    private List<String> validatedPollChoices() {
        List<String> choices = new ArrayList<>();
        for (String choice : pollChoices) {
            if (choice == null) continue;
            String trimmed = choice.trim();
            if (!trimmed.isEmpty()) choices.add(trimmed);
        }
        if (choices.size() < POLL_MIN_CHOICES || choices.size() > POLL_MAX_CHOICES) {
            return null;
        }
        return choices;
    }

    private void updatePollUi() {
        if (pollSummaryRow != null) {
            if (pollActive) {
                pollSummaryRow.setVisibility(View.VISIBLE);
                pollSummaryRow.setBackground(rounded(theme.alternateCard, 10f));
                if (pollSummaryView != null) {
                    int imageCount = 0;
                    for (Uri uri : pollChoiceImageUris) {
                        if (uri != null) imageCount++;
                    }
                    if (imageCount > 0) {
                        pollSummaryView.setText(HarpyI18n.tf("compose.poll_summary_images",
                                "poll \u00b7 %d choices \u00b7 %d images \u00b7 %d min",
                                pollChoices.size(), imageCount, pollDurationMinutes));
                    } else {
                        pollSummaryView.setText(HarpyI18n.tf("compose.poll_summary",
                                "poll \u00b7 %d choices \u00b7 %d min",
                                pollChoices.size(), pollDurationMinutes));
                    }
                }
                if (pollRemoveView != null) {
                    pollRemoveView.setTextColor(theme.error);
                }
            } else {
                pollSummaryRow.setVisibility(View.GONE);
            }
        }
        if (pollButtonView != null) {
            pollButtonView.setText(pollActive
                    ? HarpyI18n.t("compose.poll_active", "poll ✓")
                    : HarpyI18n.t("compose.poll", "poll"));
            pollButtonView.setTextColor(pollActive ? theme.primary : theme.subtext);
        }
    }

    // ---- scheduling ----

    private void openScheduleDialog() {
        if (editor == null || posting) return;
        if (editTargetTweet != null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.edit_no_poll_schedule",
                            "polls and scheduling are not available when editing a post"),
                    false);
            return;
        }
        if (pollActive) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_no_schedule",
                            "polls can't be scheduled"),
                    true);
            return;
        }
        String text = editor.getText().toString();
        if (mediaUris.isEmpty() && text.trim().isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.nothing_to_post", "nothing to post"),
                    true);
            return;
        }
        if (!app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()
                || !canPostDirectly()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.schedule_needs_backend",
                            "scheduling isn't available right now"),
                    true);
            return;
        }
        hideKeyboard();
        final Calendar now = Calendar.getInstance();
        final Calendar defaultTime = Calendar.getInstance();
        defaultTime.add(Calendar.HOUR_OF_DAY, 1);
        final Calendar selected = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(activity,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        selected.set(Calendar.YEAR, year);
                        selected.set(Calendar.MONTH, month);
                        selected.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        TimePickerDialog timePicker = new TimePickerDialog(activity,
                                new TimePickerDialog.OnTimeSetListener() {
                                    @Override
                                    public void onTimeSet(TimePicker view,
                                                           int hourOfDay, int minute) {
                                        selected.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                        selected.set(Calendar.MINUTE, minute);
                                        selected.set(Calendar.SECOND, 0);
                                        selected.set(Calendar.MILLISECOND, 0);
                                        long executeAtMs = selected.getTimeInMillis();
                                        if (executeAtMs <= System.currentTimeMillis()) {
                                            HarpyToast.show(activity, theme,
                                                    HarpyI18n.t("compose.schedule_future",
                                                            "pick a time in the future"),
                                                    true);
                                            return;
                                        }
                                        schedulePost(executeAtMs);
                                    }
                                },
                                defaultTime.get(Calendar.HOUR_OF_DAY),
                                defaultTime.get(Calendar.MINUTE), true);
                        timePicker.show();
                    }
                },
                now.get(Calendar.YEAR), now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void schedulePost(final long executeAtMs) {
        if (editor == null || posting) return;
        if (pollActive) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_no_schedule",
                            "polls can't be scheduled"),
                    true);
            return;
        }
        String text = editor.getText().toString();
        if (mediaUris.isEmpty() && text.trim().isEmpty()) return;
        if (!app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()
                || !canPostDirectly()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.schedule_needs_backend",
                            "scheduling isn't available right now"),
                    true);
            return;
        }
        hideKeyboard();
        sendScheduledViaHarpyBackend(text, executeAtMs);
    }

    // ---- local drafts ----

    private void saveLocalDraft() {
        if (editor == null || posting) return;
        if (currentServerDraftId != null && !currentServerDraftId.isEmpty()) {
            final String serverId = currentServerDraftId;
            String serverText = editor.getText() != null ? editor.getText().toString() : "";
            HarpyBackend.get().compose().editDraftPost(serverId, serverText,
                    currentReplyToId, currentQuoteUrl, null,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean ok) {
                            if (destroyed) return;
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("compose.draft_saved", "draft saved"), false);
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.tf("compose.draft_save_failed",
                                            "could not save draft: %s",
                                            err != null ? err.message : "error"), true);
                        }
                    });
            return;
        }
        DraftStore.LocalDraft draft = new DraftStore.LocalDraft();
        draft.id = currentLocalDraftId != null ? currentLocalDraftId : "";
        Editable editable = editor.getText();
        draft.text = editable != null ? editable.toString() : "";
        draft.replyToId = currentReplyToId;
        draft.quoteUrl = currentQuoteUrl != null ? currentQuoteUrl : "";
        for (Uri uri : mediaUris) {
            draft.mediaUris.add(uri != null ? uri.toString() : "");
        }
        for (int i = 0; i < mediaUris.size(); i++) {
            String alt = i < mediaAltTexts.size() && mediaAltTexts.get(i) != null
                    ? mediaAltTexts.get(i) : "";
            draft.mediaAltTexts.add(alt);
        }
        draft.conversationControl = conversationControl != null ? conversationControl : "";
        draft.noteTweetMode = noteTweetMode;
        draft.paidPartnership = contentPaidPartnership;
        draft.madeWithAi = contentMadeWithAi;
        if (selectedPlace != null && selectedPlace.id != null && !selectedPlace.id.isEmpty()) {
            draft.placeId = selectedPlace.id;
            draft.placeName = selectedPlace.name != null && !selectedPlace.name.isEmpty()
                    ? selectedPlace.name
                    : (selectedPlace.fullName != null ? selectedPlace.fullName : "");
        } else {
            draft.placeId = "";
            draft.placeName = "";
        }
        for (ThreadSlot slot : threadReplies) {
            if (slot == null) continue;
            String slotText = slot.editor != null && slot.editor.getText() != null
                    ? slot.editor.getText().toString()
                    : (slot.text != null ? slot.text : "");
            slot.text = slotText;
            draft.threadTexts.add(slotText);
        }
        draft.updatedAtMs = System.currentTimeMillis();
        DraftStore.LocalDraft saved = DraftStore.save(activity, draft);
        if (saved != null && saved.id != null) currentLocalDraftId = saved.id;
        HarpyToast.show(activity, theme,
                HarpyI18n.t("compose.draft_saved", "draft saved"), false);
    }

    void loadLocalDraft(DraftStore.LocalDraft draft) {
        if (draft == null) return;
        resetPollState();
        mediaUris.clear();
        mediaKinds.clear();
        mediaAltTexts.clear();
        mediaSensitiveWarnings.clear();
        mediaTaggedUserIds.clear();
        mediaTaggedUserNames.clear();
        if (draft.mediaUris != null) {
            for (int i = 0; i < draft.mediaUris.size() && mediaUris.size() < 4; i++) {
                String raw = draft.mediaUris.get(i);
                if (raw == null || raw.trim().isEmpty()) continue;
                Uri uri;
                try {
                    uri = Uri.parse(raw);
                } catch (Throwable ignored) {
                    continue;
                }
                if (uri == null) continue;
                mediaUris.add(uri);
                mediaKinds.add(classifyMedia(uri));
                String alt = draft.mediaAltTexts != null
                        && i < draft.mediaAltTexts.size()
                        ? draft.mediaAltTexts.get(i) : "";
                mediaAltTexts.add(alt != null ? alt : "");
                mediaSensitiveWarnings.add(new ArrayList<String>());
                mediaTaggedUserIds.add(new ArrayList<String>());
                mediaTaggedUserNames.add(new ArrayList<String>());
            }
        }
        conversationControl = draft.conversationControl != null ? draft.conversationControl : "";
        noteTweetMode = draft.noteTweetMode;
        contentPaidPartnership = draft.paidPartnership;
        contentMadeWithAi = draft.madeWithAi;
        if (draft.placeId != null && !draft.placeId.isEmpty()) {
            BackendTypes.PlaceItem place = new BackendTypes.PlaceItem();
            place.id = draft.placeId;
            String pName = draft.placeName != null ? draft.placeName : "";
            place.name = pName;
            place.fullName = pName;
            selectedPlace = place;
        } else {
            selectedPlace = null;
        }
        threadReplies.clear();
        if (draft.threadTexts != null) {
            for (int i = 0; i < draft.threadTexts.size()
                    && threadReplies.size() + 1 < MAX_THREAD_POSTS; i++) {
                String raw = draft.threadTexts.get(i);
                ThreadSlot slot = new ThreadSlot();
                slot.text = raw != null ? raw : "";
                threadReplies.add(slot);
            }
        }
        currentReplyToId = draft.replyToId;
        currentQuoteUrl = draft.quoteUrl != null ? draft.quoteUrl : "";
        currentLocalDraftId = draft.id != null ? draft.id : "";
        currentServerDraftId = "";
        setEditorText(draft.text != null ? draft.text : "");
        rebuildThreadViews();
        updateOptionPills();
        refreshEditorState();
    }

    void applyExternalDraft(String text, long replyToId, String quoteUrl,
                            String serverDraftId) {
        resetPollState();
        mediaUris.clear();
        mediaKinds.clear();
        mediaAltTexts.clear();
        mediaSensitiveWarnings.clear();
        mediaTaggedUserIds.clear();
        mediaTaggedUserNames.clear();
        currentReplyToId = replyToId;
        currentQuoteUrl = quoteUrl != null ? quoteUrl : "";
        currentLocalDraftId = "";
        currentServerDraftId = serverDraftId != null ? serverDraftId : "";
        contentPaidPartnership = false;
        contentMadeWithAi = false;
        setEditorText(text != null ? text : "");
        refreshEditorState();
    }

    void applyScheduledDraft(String scheduledId, String text, long executeAtMs,
                             List<String> mediaIds, long replyToTweetId, String quoteUrl) {
        resetPollState();
        mediaUris.clear();
        mediaKinds.clear();
        mediaAltTexts.clear();
        mediaSensitiveWarnings.clear();
        mediaTaggedUserIds.clear();
        mediaTaggedUserNames.clear();
        threadReplies.clear();
        currentReplyToId = replyToTweetId > 0L ? replyToTweetId : 0L;
        currentQuoteUrl = quoteUrl != null ? quoteUrl.trim() : "";
        currentLocalDraftId = "";
        currentServerDraftId = "";
        contentPaidPartnership = false;
        contentMadeWithAi = false;
        currentScheduledId = scheduledId != null ? scheduledId.trim() : "";
        currentScheduledExecuteAtMs = executeAtMs > 0L
                ? executeAtMs : System.currentTimeMillis() + 3600000L;
        currentScheduledMediaIds.clear();
        if (mediaIds != null) {
            for (String id : mediaIds) {
                if (id != null && !id.trim().isEmpty()) {
                    currentScheduledMediaIds.add(id.trim());
                }
            }
        }
        setEditorText(text != null ? text : "");
        if (titleView != null) {
            titleView.setText(HarpyI18n.t("compose.edit_scheduled_title",
                    "edit scheduled post"));
        }
        refreshEditorState();
    }

    String getLocalDraftId() {
        return currentLocalDraftId != null ? currentLocalDraftId : "";
    }

    private void setEditorText(String text) {
        if (editor != null) {
            editor.setText(text);
            Editable editable = editor.getText();
            if (editable != null) editor.setSelection(editable.length());
        } else {
            pendingEditorText = text;
        }
    }

    private void applyInitialEditorState() {
        if (editor == null || pendingEditorText == null) return;
        String text = pendingEditorText;
        pendingEditorText = null;
        editor.setText(text);
        Editable editable = editor.getText();
        if (editable != null) editor.setSelection(editable.length());
    }

    private void refreshEditorState() {
        rebuildMediaPreview(false);
        updatePollUi();
        updateCounter();
        if (editor != null) applyHighlights(editor.getText());
        updateSendEnabled();
    }

    // ---- text / counter / highlights ----

    // Weighted count approximates Twitter rules: URLs 23, emoji clusters 2, light chars 1, rest 2 per UTF-16 unit.
    static int weightedCount(String text) {
        if (text == null || text.isEmpty()) return 0;
        int urls = 0;
        Matcher urlMatcher = URL_PATTERN.matcher(text);
        while (urlMatcher.find()) urls++;
        String rest = urlMatcher.replaceAll("");

        int emojis = 0;
        StringBuilder noEmoji = new StringBuilder();
        BreakIterator iterator = BreakIterator.getCharacterInstance(Locale.US);
        iterator.setText(rest);
        int start = iterator.first();
        int end = iterator.next();
        while (end != BreakIterator.DONE) {
            String cluster = rest.substring(start, end);
            if (isEmojiCluster(cluster)) {
                emojis++;
            } else {
                noEmoji.append(cluster);
            }
            start = end;
            end = iterator.next();
        }

        int normal = 0;
        StringBuilder remaining = new StringBuilder();
        String afterEmoji = noEmoji.toString();
        for (int i = 0; i < afterEmoji.length(); i++) {
            char c = afterEmoji.charAt(i);
            if ((c >= 0x0000 && c <= 0x10FF)
                    || (c >= 0x2000 && c <= 0x200D)
                    || (c >= 0x2010 && c <= 0x201F)
                    || (c >= 0x2032 && c <= 0x2037)) {
                normal++;
            } else {
                remaining.append(c);
            }
        }
        return urls * 23 + emojis * 2 + normal + remaining.length() * 2;
    }

    private static boolean isEmojiCluster(String cluster) {
        for (int i = 0; i < cluster.length();) {
            int cp = cluster.codePointAt(i);
            if (cp > 0xFFFF || (cp >= 0x2194 && cp <= 0x2BFF) || cp >= 0x1F000) {
                return true;
            }
            i += Character.charCount(cp);
        }
        return false;
    }

    private void applyHighlights(Editable editable) {
        if (editable == null || applyingHighlights) return;
        applyingHighlights = true;
        try {
            ForegroundColorSpan[] spans = editable.getSpans(0, editable.length(),
                    ForegroundColorSpan.class);
            for (ForegroundColorSpan span : spans) editable.removeSpan(span);
            applyHighlightPattern(editable, MENTION_PATTERN);
            applyHighlightPattern(editable, HASHTAG_PATTERN);
            applyHighlightPattern(editable, CASHTAG_PATTERN);
        } finally {
            applyingHighlights = false;
        }
    }

    private void applyHighlightPattern(Editable editable, Pattern pattern) {
        Matcher matcher = pattern.matcher(editable);
        while (matcher.find()) {
            editable.setSpan(new ForegroundColorSpan(theme.secondary),
                    matcher.start(), matcher.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private void updateCounter() {
        if (counterView == null || editor == null) return;
        int count = weightedCount(editor.getText().toString());
        int limit = noteTweetMode ? MAX_NOTE_CHARS : MAX_STD_CHARS;
        counterView.setText(count + " / " + limit);
        counterView.setTextColor(count <= limit ? theme.text : theme.error);
    }

    private void updateSendEnabled() {
        if (sendButtonView == null || editor == null) return;
        int count = weightedCount(editor.getText().toString());
        int limit = noteTweetMode ? MAX_NOTE_CHARS : MAX_STD_CHARS;
        boolean enabled = !posting && count <= limit && (!mediaUris.isEmpty()
                || !editor.getText().toString().trim().isEmpty()
                || pollActive);
        sendButtonView.setTextColor(enabled ? theme.onPrimary : theme.subtext);
        sendButtonView.setBackground(rounded(
                enabled ? theme.primary : theme.alternateCard, 18f));
        sendButtonView.setAlpha(enabled ? 1f : 0.5f);
        sendButtonView.setEnabled(enabled);
    }

    private void insertAtCursor(String token) {
        if (editor == null) return;
        int length = editor.getText().length();
        int start = editor.getSelectionStart();
        int end = editor.getSelectionEnd();
        if (start < 0 || start > length) start = length;
        if (end < start || end > length) end = start;
        editor.getText().replace(start, end, token);
        editor.setSelection(start + token.length());
        editor.requestFocus();
        try {
            editor.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
        }
    }

    // ---- send ----

    private void send() {
        if (editor == null || posting) return;
        String text = editor.getText().toString();
        if (mediaUris.isEmpty() && text.trim().isEmpty() && !pollActive) return;
        int textCount = weightedCount(text);
        int textLimit = noteTweetMode ? MAX_NOTE_CHARS : MAX_STD_CHARS;
        if (textCount > textLimit) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.tf("compose.over_limit",
                            "character limit reached (%d)", textLimit), true);
            return;
        }
        if (!currentScheduledId.isEmpty()) {
            if (pollActive) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("compose.poll_no_schedule",
                                "polls can't be scheduled"), true);
                return;
            }
            if (!app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()
                    || !canPostDirectly()) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("compose.schedule_needs_backend",
                                "scheduling isn't available right now"), true);
                return;
            }
            hideKeyboard();
            sendScheduledViaHarpyBackend(text, currentScheduledExecuteAtMs);
            return;
        }
        if (pollActive && !mediaUris.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_no_media",
                            "polls can't be combined with media"),
                    true);
            return;
        }
        List<String> activePollChoices = null;
        if (pollActive) {
            activePollChoices = validatedPollChoices();
            if (activePollChoices == null) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("compose.poll_min_choices",
                                "add at least 2 choices"),
                        true);
                return;
            }
        }
        hideKeyboard();

        if (app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled() && canPostDirectly()) {
            if (!threadReplies.isEmpty()) {
                sendThreadViaHarpyBackend(text);
                return;
            }
            sendViaHarpyBackend(text, activePollChoices);
            return;
        }
        if (activePollChoices != null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.poll_needs_backend",
                            "polls can't be posted right now"),
                    true);
            return;
        }

        // Fallback when HarpyBackend is not yet installed.
        if (!currentQuoteUrl.isEmpty()) {
            String quoteUrl = currentQuoteUrl.trim();
            if (!text.contains(quoteUrl)) {
                text = text.trim().isEmpty() ? quoteUrl : text.trim() + "\n" + quoteUrl;
            }
        } else if (currentReplyToId > 0L && parentOrQuote != null
                && parentOrQuote.authorHandle != null && !parentOrQuote.authorHandle.isEmpty()) {
            String mention = "@" + parentOrQuote.authorHandle;
            if (!text.toLowerCase(Locale.ROOT).contains(mention.toLowerCase(Locale.ROOT))) {
                text = mention + " " + text.trim();
            }
        }

        Intent intent;
        if (mediaUris.isEmpty()) {
            intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, text);
        } else if (mediaUris.size() == 1) {
            intent = new Intent(Intent.ACTION_SEND);
            intent.setType(hasKind(MEDIA_VIDEO) ? "video/*" : "image/*");
            intent.putExtra(Intent.EXTRA_TEXT, text);
            intent.putExtra(Intent.EXTRA_STREAM, mediaUris.get(0));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                intent.setClipData(ClipData.newUri(
                        activity.getContentResolver(), "media", mediaUris.get(0)));
            } catch (Throwable ignored) {
            }
        } else {
            intent = new Intent(Intent.ACTION_SEND_MULTIPLE);
            intent.setType(hasKind(MEDIA_VIDEO) ? "video/*" : "image/*");
            intent.putExtra(Intent.EXTRA_TEXT, text);
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM,
                    new ArrayList<>(mediaUris));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                ClipData clip = ClipData.newUri(activity.getContentResolver(),
                        "media", mediaUris.get(0));
                for (int i = 1; i < mediaUris.size(); i++) {
                    clip.addItem(new ClipData.Item(mediaUris.get(i)));
                }
                intent.setClipData(clip);
            } catch (Throwable ignored) {
            }
        }
        intent.setPackage("com.twitter.android");
        try {
            activity.startActivity(intent);
        } catch (Throwable ignored) {
            try {
                ClipboardManager clipboard = (ClipboardManager) activity
                        .getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("tweet text", text));
                }
            } catch (Throwable ignoredClipboard) {
            }
            NavIntents.openComposer(activity);
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.text_copied",
                            "text copied \u2014 paste in X to post"),
                    true);
            return;
        }
        clearDraft();
        host.onComposeClose();
    }

    private void sendViaHarpyBackend(final String text, final List<String> activePollChoices) {
        final long finalReplyId = currentReplyToId;
        final String finalQuoteUrl = currentQuoteUrl != null && !currentQuoteUrl.isEmpty()
                ? currentQuoteUrl : null;
        final List<Uri> urisCopy = new ArrayList<>(mediaUris);
        final List<String> altTextsCopy = new ArrayList<>(mediaAltTexts);
        final List<String> uploadedIds = new ArrayList<>();
        final List<String> pollChoicesCopy = activePollChoices != null
                ? new ArrayList<>(activePollChoices) : null;
        final List<Uri> pollImagesCopy = pollChoicesCopy != null
                ? new ArrayList<>(pollChoiceImageUris) : null;
        final int pollDurationCopy = pollDurationMinutes;

        posting = true;
        updateSendEnabled();
        boolean hasPollImages = false;
        if (pollImagesCopy != null) {
            for (Uri u : pollImagesCopy) {
                if (u != null) {
                    hasPollImages = true;
                    break;
                }
            }
        }
        String initialStage;
        if (pollChoicesCopy != null) {
            initialStage = hasPollImages
                    ? HarpyI18n.t("compose.uploading_poll_images", "uploading poll images...")
                    : HarpyI18n.t("compose.creating_poll", "creating poll...");
        } else if (!urisCopy.isEmpty()) {
            initialStage = HarpyI18n.t("compose.uploading_media", "uploading media...");
        } else {
            initialStage = HarpyI18n.t("compose.posting_stage", "posting tweet...");
        }
        final PostTweetDialog dialog = showPostProgressDialog(initialStage);
        if (pollChoicesCopy != null) {
            List<String> pollMediaIds = new ArrayList<>();
            for (int i = 0; i < pollChoicesCopy.size(); i++) pollMediaIds.add("");
            uploadPollImagesAndPost(0, pollImagesCopy, pollMediaIds, pollChoicesCopy,
                    pollDurationCopy, text, finalReplyId, finalQuoteUrl, dialog);
            return;
        }
        uploadNextAndPost(urisCopy, altTextsCopy, 0, uploadedIds, text,
                finalReplyId, finalQuoteUrl, dialog, null,
                pollDurationCopy, false, 0L);
    }

    private void uploadPollImagesAndPost(final int idx, final List<Uri> imageUris,
                                        final List<String> mediaIds,
                                        final List<String> choices,
                                        final int durationMinutes,
                                        final String text, final long replyToId,
                                        final String quoteUrl, final PostTweetDialog dialog) {
        final app.ra1nify.f4t.extension.twitter.backend.BackendServices.ComposeService compose =
                app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.get().compose();
        if (destroyed) return;
        if (idx >= choices.size()) {
            if (dialog != null) {
                dialog.setProgress(HarpyI18n.t("compose.creating_poll",
                        "creating poll..."), false);
            }
            compose.createPollCard(choices, mediaIds, durationMinutes,
                    new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<String>() {
                        @Override
                        public void onSuccess(String cardUri) {
                            if (destroyed) return;
                            if (cardUri == null || cardUri.trim().isEmpty()) {
                                failPost(dialog, HarpyI18n.t("compose.poll_failed",
                                        "could not create poll"));
                                return;
                            }
                            if (dialog != null) {
                                dialog.setProgress(HarpyI18n.t("compose.posting_stage",
                                        "posting tweet..."), false);
                            }
                            postWithCard(compose, text, replyToId, quoteUrl,
                                    new ArrayList<String>(), cardUri, dialog);
                        }

                        @Override
                        public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                            if (destroyed) return;
                            failPost(dialog, errorDetail(err,
                                    HarpyI18n.t("compose.poll_failed",
                                            "could not create poll")));
                        }
                    });
            return;
        }
        Uri imageUri = idx < imageUris.size() ? imageUris.get(idx) : null;
        if (imageUri == null) {
            mediaIds.set(idx, "");
            uploadPollImagesAndPost(idx + 1, imageUris, mediaIds, choices,
                    durationMinutes, text, replyToId, quoteUrl, dialog);
            return;
        }
        final java.io.File tempFile = copyUriToTempFile(imageUri);
        if (tempFile == null) {
            failPost(dialog, HarpyI18n.t("compose.poll_image_upload_failed",
                    "could not read poll image"));
            return;
        }
        String mime = null;
        try {
            mime = activity.getContentResolver().getType(imageUri);
        } catch (Throwable ignored) {
        }
        if (mime == null || !mime.startsWith("image/")) mime = "image/jpeg";
        final int nextIdx = idx + 1;
        final String finalMime = mime;
        compose.uploadMedia(tempFile, finalMime, "tweet_image", "", null,
                new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                        app.ra1nify.f4t.extension.twitter.backend.BackendTypes.MediaUploadResult>() {
                    @Override
                    public void onSuccess(
                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.MediaUploadResult res) {
                        if (destroyed) return;
                        String mediaId = res != null ? res.mediaId : null;
                        if (mediaId == null || mediaId.trim().isEmpty()) {
                            failPost(dialog, HarpyI18n.t("compose.poll_image_upload_failed",
                                    "could not read poll image"));
                            return;
                        }
                        mediaIds.set(nextIdx - 1, mediaId.trim());
                        uploadPollImagesAndPost(nextIdx, imageUris, mediaIds, choices,
                                durationMinutes, text, replyToId, quoteUrl, dialog);
                    }

                    @Override
                    public void onError(
                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                        if (destroyed) return;
                        failPost(dialog, errorDetail(err,
                                HarpyI18n.t("compose.poll_image_upload_failed",
                                        "could not read poll image")));
                    }
                });
    }

    private void sendScheduledViaHarpyBackend(final String text, final long executeAtMs) {
        final long finalReplyId = currentReplyToId;
        final String finalQuoteUrl = currentQuoteUrl != null && !currentQuoteUrl.isEmpty()
                ? currentQuoteUrl : null;
        final List<Uri> urisCopy = new ArrayList<>(mediaUris);
        final List<String> altTextsCopy = new ArrayList<>(mediaAltTexts);
        final List<String> uploadedIds = new ArrayList<>();
        if (!currentScheduledId.isEmpty() && urisCopy.isEmpty()) {
            uploadedIds.addAll(currentScheduledMediaIds);
        }

        posting = true;
        updateSendEnabled();
        String initialStage = urisCopy.isEmpty()
                ? HarpyI18n.t("compose.scheduling_stage", "scheduling tweet...")
                : HarpyI18n.t("compose.uploading_media", "uploading media...");
        final PostTweetDialog dialog = showPostProgressDialog(initialStage);
        uploadNextAndPost(urisCopy, altTextsCopy, 0, uploadedIds, text,
                finalReplyId, finalQuoteUrl, dialog, null,
                POLL_DEFAULT_DURATION_MINUTES, true, executeAtMs);
    }

    private PostTweetDialog showPostProgressDialog(String initialStage) {
        return PostTweetDialog.show(activity, theme, initialStage, false,
                new PostTweetDialog.Listener() {
                    @Override
                    public void onPostDialogDismissed(boolean succeeded) {
                        posting = false;
                        if (succeeded) {
                            clearDraft();
                            host.onComposeClose();
                        } else {
                            updateSendEnabled();
                        }
                    }
                });
    }

    void setTargetCommunity(CommunityModel community) {
        this.targetCommunity = community;
    }

    private View buildCommunityBanner() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), theme.divider);
        card.setBackground(bg);

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = new TextView(activity);
        String cName = (targetCommunity.name != null && !targetCommunity.name.isEmpty())
                ? targetCommunity.name : targetCommunity.id;
        label.setText(HarpyI18n.tf("communities.posting_to", "posting to %s", cName));
        label.setTextSize(13);
        label.setTypeface(Fonts.openSans(activity, true));
        label.setTextColor(theme.accent);
        top.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        if (!targetCommunity.rules.isEmpty()) {
            TextView rulesBtn = new TextView(activity);
            rulesBtn.setText(HarpyI18n.t("communities.rules", "rules"));
            rulesBtn.setTextSize(12);
            rulesBtn.setTypeface(Fonts.openSans(activity, true));
            rulesBtn.setTextColor(theme.subtext);
            rulesBtn.setPadding(dp(8), dp(2), dp(2), dp(2));
            rulesBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showCommunityRulesDialog();
                }
            });
            top.addView(rulesBtn);
        }
        card.addView(top);

        LinearLayout bRow = new LinearLayout(activity);
        bRow.setOrientation(LinearLayout.HORIZONTAL);
        bRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.topMargin = dp(8);
        TextView bLabel = new TextView(activity);
        bLabel.setText(HarpyI18n.t("communities.broadcast_to_followers",
                "also share with followers"));
        bLabel.setTextSize(12);
        bLabel.setTypeface(Fonts.openSans(activity, false));
        bLabel.setTextColor(theme.subtext);
        bRow.addView(bLabel, new LinearLayout.LayoutParams(0, -2, 1f));
        final HarpySwitch sw = new HarpySwitch(activity, theme);
        sw.setTheme(theme);
        sw.setChecked(broadcastToFollowers);
        sw.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean checked) {
                broadcastToFollowers = checked;
            }
        });
        bRow.addView(sw);
        card.addView(bRow, bp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private void showCommunityRulesDialog() {
        if (targetCommunity == null || targetCommunity.rules.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < targetCommunity.rules.size(); i++) {
            CommunityModel.Rule r = targetCommunity.rules.get(i);
            if (i > 0) sb.append("\n\n");
            sb.append(i + 1).append(". ").append(r.name);
            if (r.description != null && !r.description.isEmpty()) {
                sb.append("\n").append(r.description);
            }
        }
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("communities.rules", "rules"))
                .message(sb.toString())
                .positiveButton(HarpyI18n.t("common.close", "close"), false, null)
                .show();
    }

    private void uploadNextAndPost(final List<Uri> uris, final List<String> altTexts,
                                   final int idx, final List<String> uploadedIds,
                                   final String text, final long replyToId,
                                   final String quoteUrl, final PostTweetDialog dialog,
                                   final List<String> pollChoices,
                                   final int pollDurationMinutes,
                                   final boolean scheduled, final long executeAtMs) {
        final app.ra1nify.f4t.extension.twitter.backend.BackendServices.ComposeService compose =
                app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.get().compose();
        if (idx >= uris.size()) {
            if (scheduled) {
                if (!currentScheduledId.isEmpty()) {
                    compose.editScheduledPost(currentScheduledId, text, replyToId,
                            quoteUrl, uploadedIds, executeAtMs,
                            new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean>() {
                                @Override
                                public void onSuccess(Boolean ok) {
                                    if (destroyed) return;
                                    if (Boolean.FALSE.equals(ok)) {
                                        failPost(dialog, HarpyI18n.t("compose.schedule_failed",
                                                "scheduling failed"));
                                        return;
                                    }
                                    if (dialog != null) {
                                        dialog.setSuccess();
                                        return;
                                    }
                                    posting = false;
                                    currentScheduledId = "";
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("compose.schedule_updated",
                                                    "scheduled post updated"),
                                            false);
                                    host.onComposeClose();
                                }

                                @Override
                                public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                                    if (destroyed) return;
                                    failPost(dialog, errorDetail(err,
                                            HarpyI18n.t("compose.schedule_failed",
                                                    "scheduling failed")));
                                }
                            });
                    return;
                }
                compose.createScheduledPost(text, replyToId, quoteUrl, uploadedIds,
                        executeAtMs,
                        new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<String>() {
                            @Override
                            public void onSuccess(String scheduledId) {
                                if (destroyed) return;
                                if (dialog != null) {
                                    dialog.setSuccess();
                                    return;
                                }
                                posting = false;
                                clearDraft();
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("compose.scheduled", "post scheduled"),
                                        false);
                                host.onComposeClose();
                            }

                            @Override
                            public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                                if (destroyed) return;
                                failPost(dialog, errorDetail(err,
                                        HarpyI18n.t("compose.schedule_failed",
                                                "scheduling failed")));
                            }
                        });
                return;
            }
            if (pollChoices != null && !pollChoices.isEmpty()) {
                if (dialog != null) {
                    dialog.setProgress(HarpyI18n.t("compose.creating_poll",
                            "creating poll..."), false);
                }
                compose.createPollCard(pollChoices, null, pollDurationMinutes,
                        new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<String>() {
                            @Override
                            public void onSuccess(String cardUri) {
                                if (destroyed) return;
                                if (cardUri == null || cardUri.trim().isEmpty()) {
                                    failPost(dialog, HarpyI18n.t("compose.poll_failed",
                                            "could not create poll"));
                                    return;
                                }
                                if (dialog != null) {
                                    dialog.setProgress(HarpyI18n.t("compose.posting_stage",
                                            "posting tweet..."), false);
                                }
                                postWithCard(compose, text, replyToId, quoteUrl,
                                        uploadedIds, cardUri, dialog);
                            }

                            @Override
                            public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                                if (destroyed) return;
                                failPost(dialog, errorDetail(err,
                                        HarpyI18n.t("compose.poll_failed",
                                                "could not create poll")));
                            }
                        });
                return;
            }
            postWithCard(compose, text, replyToId, quoteUrl, uploadedIds, null, dialog);
            return;
        }

        final java.util.List<Uri> urisRef = uris;
        final java.util.List<String> altTextsRef = altTexts;
        final int idxRef = idx;
        final java.util.List<String> uploadedRef = uploadedIds;
        final String textRef = text;
        final long replyToRef = replyToId;
        final String quoteRef = quoteUrl;
        final PostTweetDialog dialogRef = dialog;
        final java.util.List<String> pollRef = pollChoices;
        final int pollDurationRef = pollDurationMinutes;
        final boolean scheduledRef = scheduled;
        final long executeAtRef = executeAtMs;
        COPY_POOL.execute(new Runnable() {
            @Override
            public void run() {
                uploadOneMedia(urisRef, altTextsRef, idxRef, uploadedRef, textRef,
                        replyToRef, quoteRef, dialogRef, pollRef, pollDurationRef,
                        scheduledRef, executeAtRef);
            }
        });
    }

    private void postWithCard(
            final app.ra1nify.f4t.extension.twitter.backend.BackendServices.ComposeService compose,
            final String text, final long replyToId, final String quoteUrl,
            final List<String> uploadedIds, final String cardUri,
            final PostTweetDialog dialog) {
        app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Long> callback =
                new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Long>() {
                    @Override
                    public void onSuccess(Long tweetId) {
                        if (destroyed) return;
                        if (currentServerDraftId != null && !currentServerDraftId.isEmpty()) {
                            java.util.List<String> usedDraft = new java.util.ArrayList<String>();
                            usedDraft.add(currentServerDraftId);
                            compose.deleteDraftPosts(usedDraft, null);
                        }
                        if (tweetId != null && tweetId > 0L) {
                            host.onPostPublished(tweetId, text);
                        }
                        if (dialog != null) {
                            dialog.setSuccess();
                            return;
                        }
                        posting = false;
                        clearDraft();
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("compose.posted", "tweet sent"),
                                false);
                        host.onComposeClose();
                    }

                    @Override
                    public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                        if (destroyed) return;
                        String detail = errorDetail(err,
                                HarpyI18n.t("compose.unknown_error", "unknown error"));
                        if (dialog != null) {
                            dialog.setError(detail);
                            return;
                        }
                        posting = false;
                        updateSendEnabled();
                        HarpyToast.show(activity, theme,
                                HarpyI18n.tf("compose.post_failed",
                                        "post failed: %s", detail),
                                true);
                    }                };
        if (editTargetTweet != null && editTargetTweet.tweetId > 0L) {
            BackendTypes.ComposeRequest req = buildMainComposeRequest(text, replyToId, quoteUrl,
                    uploadedIds, cardUri);
            compose.createPostEx(req, callback);
            return;
        }
        boolean needsEx = noteTweetMode
                || contentPaidPartnership || contentMadeWithAi
                || (conversationControl != null && !conversationControl.isEmpty())
                || (selectedPlace != null && !selectedPlace.id.isEmpty())
                || hasAnyMediaExtras();
        if (needsEx) {
            BackendTypes.ComposeRequest req = buildMainComposeRequest(text, replyToId, quoteUrl,
                    uploadedIds, cardUri);
            compose.createPostEx(req, callback);
        } else if (targetCommunity != null && targetCommunity.id != null
                && !targetCommunity.id.trim().isEmpty()) {
            compose.createPostInCommunity(text, replyToId, quoteUrl, uploadedIds, cardUri,
                    targetCommunity.id.trim(), broadcastToFollowers, callback);
        } else {
            compose.createPost(text, replyToId, quoteUrl, uploadedIds, cardUri, callback);
        }
    }

    private boolean hasAnyMediaExtras() {
        for (int i = 0; i < mediaUris.size(); i++) {
            if (i < mediaTaggedUserIds.size() && mediaTaggedUserIds.get(i) != null
                    && !mediaTaggedUserIds.get(i).isEmpty()) {
                return true;
            }
            if (i < mediaSensitiveWarnings.size() && mediaSensitiveWarnings.get(i) != null
                    && !mediaSensitiveWarnings.get(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private BackendTypes.ComposeRequest buildMainComposeRequest(
            String text, long replyToId, String quoteUrl,
            List<String> uploadedIds, String cardUri) {
        BackendTypes.ComposeRequest req = new BackendTypes.ComposeRequest();
        req.text = text != null ? text : "";
        req.replyToTweetId = replyToId;
        req.quoteUrl = quoteUrl != null ? quoteUrl : "";
        req.cardUri = cardUri != null ? cardUri : "";
        if (targetCommunity != null && targetCommunity.id != null) {
            req.communityId = targetCommunity.id.trim();
            req.broadcastToFollowers = broadcastToFollowers;
        }
        req.conversationControl = conversationControl != null ? conversationControl : "";
        req.isNoteTweet = noteTweetMode || weightedCount(req.text) > MAX_STD_CHARS;
        req.paidPartnership = contentPaidPartnership;
        req.madeWithAi = contentMadeWithAi;
        if (editTargetTweet != null && editTargetTweet.tweetId > 0L) {
            req.editPreviousTweetId = String.valueOf(editTargetTweet.tweetId);
        }
        if (selectedPlace != null && selectedPlace.id != null && !selectedPlace.id.isEmpty()) {
            req.placeId = selectedPlace.id;
        }
        if (uploadedIds != null) {
            for (int i = 0; i < uploadedIds.size(); i++) {
                String mid = uploadedIds.get(i);
                req.mediaIds.add(mid);
                BackendTypes.MediaEntitySpec spec = new BackendTypes.MediaEntitySpec(mid);
                if (i < mediaAltTexts.size() && mediaAltTexts.get(i) != null) {
                    spec.altText = mediaAltTexts.get(i);
                }
                if (i < mediaTaggedUserIds.size() && mediaTaggedUserIds.get(i) != null) {
                    spec.taggedUserIds.addAll(mediaTaggedUserIds.get(i));
                }
                if (i < mediaSensitiveWarnings.size() && mediaSensitiveWarnings.get(i) != null
                        && !mediaSensitiveWarnings.get(i).isEmpty()) {
                    spec.sensitiveWarnings.addAll(mediaSensitiveWarnings.get(i));
                    req.possiblySensitive = true;
                }
                req.mediaEntities.add(spec);
            }
        }
        return req;
    }

    private void sendThreadViaHarpyBackend(final String firstText) {
        final List<ThreadSlot> allSlots = new ArrayList<>();
        ThreadSlot first = new ThreadSlot();
        first.text = firstText != null ? firstText : "";
        first.mediaUris.addAll(mediaUris);
        first.mediaKinds.addAll(mediaKinds);
        first.mediaAltTexts.addAll(mediaAltTexts);
        for (List<String> w : mediaSensitiveWarnings) first.mediaSensitiveWarnings.add(new ArrayList<>(w));
        for (List<String> t : mediaTaggedUserIds) first.mediaTaggedUserIds.add(new ArrayList<>(t));
        allSlots.add(first);

        for (ThreadSlot s : threadReplies) {
            String t = s.editor != null && s.editor.getText() != null
                    ? s.editor.getText().toString() : s.text;
            s.text = t != null ? t : "";
            if (!s.text.trim().isEmpty() || !s.mediaUris.isEmpty()) {
                allSlots.add(s);
            }
        }
        if (allSlots.size() <= 1) {
            sendViaHarpyBackend(firstText, null);
            return;
        }
        posting = true;
        updateSendEnabled();
        final PostTweetDialog dialog = showPostProgressDialog(
                HarpyI18n.t("compose.posting_thread", "posting thread..."));
        final List<BackendTypes.ComposeRequest> built = new ArrayList<>();
        uploadThreadSlot(allSlots, 0, 0, new ArrayList<String>(), built, dialog);
    }

    private void uploadThreadSlot(
            final List<ThreadSlot> slots, final int slotIdx, final int mediaIdx,
            final List<String> uploadedIds, final List<BackendTypes.ComposeRequest> built,
            final PostTweetDialog dialog) {
        final BackendServices.ComposeService compose = HarpyBackend.get().compose();
        if (destroyed) return;
        if (slotIdx >= slots.size()) {
            compose.createThread(built, new BackendTypes.Callback<List<Long>>() {
                @Override
                public void onSuccess(List<Long> ids) {
                    if (destroyed) return;
                    if (ids != null && !ids.isEmpty() && ids.get(0) != null && ids.get(0) > 0L) {
                        String firstText = !built.isEmpty() && built.get(0) != null
                                ? built.get(0).text : null;
                        host.onPostPublished(ids.get(0), firstText);
                    }
                    if (dialog != null) {
                        dialog.setSuccess();
                        return;
                    }
                    posting = false;
                    clearDraft();
                    HarpyToast.show(activity, theme,
                            HarpyI18n.t("compose.thread_posted", "thread sent"), false);
                    host.onComposeClose();
                }

                @Override
                public void onError(BackendTypes.Error err) {
                    if (destroyed) return;
                    failPost(dialog, errorDetail(err,
                            HarpyI18n.t("compose.unknown_error", "unknown error")));
                }
            });
            return;
        }

        final ThreadSlot slot = slots.get(slotIdx);
        if (mediaIdx >= slot.mediaUris.size()) {
            BackendTypes.ComposeRequest req;
            if (slotIdx == 0) {
                req = buildMainComposeRequest(slot.text, currentReplyToId,
                        currentQuoteUrl != null && !currentQuoteUrl.isEmpty() ? currentQuoteUrl : null,
                        uploadedIds, null);
            } else {
                req = new BackendTypes.ComposeRequest();
                req.text = slot.text != null ? slot.text : "";
                req.isNoteTweet = weightedCount(req.text) > MAX_STD_CHARS;
                req.paidPartnership = contentPaidPartnership;
                req.madeWithAi = contentMadeWithAi;
                for (int i = 0; i < uploadedIds.size(); i++) {
                    String mid = uploadedIds.get(i);
                    req.mediaIds.add(mid);
                    BackendTypes.MediaEntitySpec spec = new BackendTypes.MediaEntitySpec(mid);
                    if (i < slot.mediaAltTexts.size()) spec.altText = slot.mediaAltTexts.get(i);
                    if (i < slot.mediaTaggedUserIds.size()) {
                        spec.taggedUserIds.addAll(slot.mediaTaggedUserIds.get(i));
                    }
                    if (i < slot.mediaSensitiveWarnings.size()
                            && !slot.mediaSensitiveWarnings.get(i).isEmpty()) {
                        spec.sensitiveWarnings.addAll(slot.mediaSensitiveWarnings.get(i));
                        req.possiblySensitive = true;
                    }
                    req.mediaEntities.add(spec);
                }
            }
            built.add(req);
            uploadThreadSlot(slots, slotIdx + 1, 0, new ArrayList<String>(), built, dialog);
            return;
        }

        final Uri uri = slot.mediaUris.get(mediaIdx);
        final int kind = mediaIdx < slot.mediaKinds.size() ? slot.mediaKinds.get(mediaIdx) : MEDIA_IMAGE;
        final String alt = mediaIdx < slot.mediaAltTexts.size() ? slot.mediaAltTexts.get(mediaIdx) : null;
        final List<String> warnings = mediaIdx < slot.mediaSensitiveWarnings.size()
                ? slot.mediaSensitiveWarnings.get(mediaIdx) : null;
        COPY_POOL.execute(new Runnable() {
            @Override
            public void run() {
                final java.io.File tempFile = copyUriToTempFile(uri);
                if (tempFile == null) {
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!destroyed) failPost(dialog, "could not read media file");
                        }
                    });
                    return;
                }
                String mime = inferMime(uri, kind);
                compose.uploadMedia(tempFile, mime, null, alt, null,
                        new BackendTypes.Callback<BackendTypes.MediaUploadResult>() {
                            @Override
                            public void onSuccess(BackendTypes.MediaUploadResult res) {
                                try {
                                    tempFile.delete();
                                } catch (Throwable ignored) {
                                }
                                if (destroyed) return;
                                final String mid = res != null && res.mediaId != null
                                        ? res.mediaId : "";
                                if (mid.trim().isEmpty()) {
                                    failPost(dialog, HarpyI18n.t("compose.media_upload_empty_id",
                                            "media upload returned no id; post not sent"));
                                    return;
                                }
                                uploadedIds.add(mid);
                                if (warnings != null && !warnings.isEmpty()) {
                                    compose.attachMediaMetadata(mid, alt, warnings,
                                            new BackendTypes.Callback<Boolean>() {
                                                @Override
                                                public void onSuccess(Boolean result) {
                                                    if (destroyed) return;
                                                    uploadThreadSlot(slots, slotIdx,
                                                            mediaIdx + 1, uploadedIds,
                                                            built, dialog);
                                                }

                                                @Override
                                                public void onError(BackendTypes.Error err) {
                                                    if (destroyed) return;
                                                    failPost(dialog, errorDetail(err,
                                                            HarpyI18n.t("compose.media_metadata_failed",
                                                                    "could not attach media metadata; post not sent")));
                                                }
                                            });
                                    return;
                                }
                                uploadThreadSlot(slots, slotIdx, mediaIdx + 1, uploadedIds, built, dialog);
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                try {
                                    tempFile.delete();
                                } catch (Throwable ignored) {
                                }
                                if (!destroyed) {
                                    failPost(dialog, errorDetail(err, "media upload failed"));
                                }
                            }
                        });
            }
        });
    }

    private String inferMime(Uri uri, int kind) {
        String mime = null;
        try {
            mime = activity.getContentResolver().getType(uri);
        } catch (Throwable ignored) {
        }
        if (mime != null && !mime.isEmpty()) return mime;
        String path = uri != null ? uri.getPath() : null;
        if (path != null && path.toLowerCase(Locale.US).endsWith(".mp4")) return "video/mp4";
        if (kind == MEDIA_VIDEO) return "video/mp4";
        if (kind == MEDIA_GIF) return "image/gif";
        return "image/jpeg";
    }

    void setEditTarget(TweetModel target) {
        this.editTargetTweet = target;
        if (target != null && target.text != null) {
            setEditorText(target.text);
        }
        updateOptionPills();
    }

    void onGifPicked(Uri localUri, String altText) {
        if (localUri == null || pollActive) return;
        if (!mediaUris.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.one_gif_only", "only one gif can be attached"),
                    true);
            return;
        }
        mediaUris.add(localUri);
        mediaKinds.add(MEDIA_GIF);
        mediaAltTexts.add(altText != null ? altText : "");
        mediaSensitiveWarnings.add(new ArrayList<String>());
        mediaTaggedUserIds.add(new ArrayList<String>());
        mediaTaggedUserNames.add(new ArrayList<String>());
        rebuildMediaPreview(true);
        updateSendEnabled();
    }

    void onPhotoEdited(int index, Uri editedUri) {
        if (editedUri == null || index < 0 || index >= mediaUris.size()) return;
        mediaUris.set(index, editedUri);
        rebuildMediaPreview(false);
    }

    void onVideoTrimmed(int index, Uri trimmedUri, Uri coverUri) {
        if (trimmedUri == null || index < 0 || index >= mediaUris.size()) return;
        mediaUris.set(index, trimmedUri);
        rebuildMediaPreview(false);
    }

    private View buildEditBanner() {
        editBannerView = new LinearLayout(activity);
        editBannerView.setOrientation(LinearLayout.HORIZONTAL);
        editBannerView.setGravity(Gravity.CENTER_VERTICAL);
        editBannerView.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(10));
        bg.setStroke(Math.max(1, dp(1)), theme.primary);
        editBannerView.setBackground(bg);

        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.EDIT, dp(16), theme.primary);
        editBannerView.addView(icon, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView lbl = new TextView(activity);
        lbl.setText(HarpyI18n.t("compose.editing_banner", "editing existing post"));
        lbl.setTextSize(12);
        lbl.setTypeface(Fonts.openSans(activity, true));
        lbl.setTextColor(theme.primary);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(8);
        editBannerView.addView(lbl, lp);
        LinearLayout.LayoutParams outerLp = new LinearLayout.LayoutParams(-1, -2);
        outerLp.topMargin = dp(8);
        editBannerView.setLayoutParams(outerLp);
        return editBannerView;
    }

    private TextView makeOptionPill(View.OnClickListener click) {
        TextView tv = new TextView(activity);
        tv.setTextSize(12);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setPadding(dp(10), dp(5), dp(10), dp(5));
        tv.setSingleLine(true);
        tv.setBackground(rounded(theme.alternateCard, 12f));
        tv.setTextColor(theme.subtext);
        tv.setOnClickListener(click);
        return tv;
    }

    private void onNoteTweetPillClicked() {
        if (posting) return;
        if (noteTweetMode) {
            noteTweetMode = false;
            updateOptionPills();
            updateCounter();
            updateSendEnabled();
            return;
        }
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.longer_posts_upsell_title",
                        "Unlock longer posts with Premium"))
                .message(HarpyI18n.t("compose.longer_posts_upsell_body",
                        "Only Premium subscribers have access to longer posts. Upgrade to continue."))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("compose.longer_posts_continue", "continue"),
                        false, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                noteTweetMode = true;
                                updateOptionPills();
                                updateCounter();
                                updateSendEnabled();
                            }
                        })
                .show();
    }

    private void updateOptionPills() {
        if (replyControlPill != null) {
            boolean active = conversationControl != null && !conversationControl.isEmpty();
            replyControlPill.setText(replyControlLabel(conversationControl));
            replyControlPill.setTextColor(active ? theme.onPrimary : theme.subtext);
            replyControlPill.setBackground(rounded(active ? theme.primary : theme.alternateCard, 12f));
        }
        if (locationPill != null) {
            boolean hasPlace = selectedPlace != null && !selectedPlace.id.isEmpty();
            locationPill.setText(hasPlace
                    ? "📍 " + (!selectedPlace.name.isEmpty() ? selectedPlace.name : selectedPlace.fullName)
                    : HarpyI18n.t("compose.add_location", "location"));
            locationPill.setTextColor(hasPlace ? theme.onPrimary : theme.subtext);
            locationPill.setBackground(rounded(hasPlace ? theme.primary : theme.alternateCard, 12f));
        }
        if (noteTweetPill != null) {
            noteTweetPill.setText(noteTweetMode
                    ? HarpyI18n.t("compose.note_active", "long post ✓")
                    : HarpyI18n.t("compose.note_mode", "long post"));
            noteTweetPill.setTextColor(noteTweetMode ? theme.onPrimary : theme.subtext);
            noteTweetPill.setBackground(rounded(noteTweetMode ? theme.primary : theme.alternateCard, 12f));
        }
        if (addThreadPill != null) {
            boolean canThread = editTargetTweet == null && !pollActive
                    && threadReplies.size() + 1 < MAX_THREAD_POSTS;
            addThreadPill.setVisibility(editTargetTweet == null ? View.VISIBLE : View.GONE);
            addThreadPill.setAlpha(canThread ? 1f : 0.45f);
            addThreadPill.setEnabled(canThread);
            addThreadPill.setText(HarpyI18n.t("compose.add_thread_post", "+ thread"));
            addThreadPill.setTextColor(theme.subtext);
            addThreadPill.setBackground(rounded(theme.alternateCard, 12f));
        }
        if (quotePill != null) {
            boolean hasQuote = currentQuoteUrl != null && !currentQuoteUrl.isEmpty();
            quotePill.setVisibility(editTargetTweet == null ? View.VISIBLE : View.GONE);
            quotePill.setText(hasQuote
                    ? HarpyI18n.t("compose.quote_active", "quoted \u2713")
                    : HarpyI18n.t("compose.quote_add", "quote"));
            quotePill.setTextColor(hasQuote ? theme.onPrimary : theme.subtext);
            quotePill.setBackground(rounded(hasQuote ? theme.primary : theme.alternateCard, 12f));
        }
        boolean editing = editTargetTweet != null;
        if (pollButtonView != null) {
            pollButtonView.setAlpha(editing ? 0.4f : 1.0f);
        }
        if (scheduleButtonView != null) {
            scheduleButtonView.setAlpha(editing ? 0.4f : 1.0f);
        }
        refreshActiveExtras();
    }

    private String replyControlLabel(String mode) {
        if ("ByInvitation".equals(mode)) {
            return HarpyI18n.t("compose.reply_mentioned", "mentioned only");
        }
        if ("Followers".equals(mode)) {
            return HarpyI18n.t("compose.reply_followers", "followers only");
        }
        if ("Verified".equals(mode)) {
            return HarpyI18n.t("compose.reply_verified", "verified only");
        }
        if ("Subscribers".equals(mode)) {
            return HarpyI18n.t("compose.reply_subscribers", "subscribers only");
        }
        if ("Community".equals(mode)) {
            return HarpyI18n.t("compose.reply_community", "community only");
        }
        return HarpyI18n.t("compose.reply_everyone", "everyone can reply");
    }

    private void openReplyControlDialog() {
        final String[] modes = new String[] { "", "ByInvitation", "Community", "Verified", "Subscribers" };
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];
        for (int i = 0; i < modes.length; i++) {
            final String mode = modes[i];
            boolean selected = mode.equals(conversationControl != null ? conversationControl : "");
            TextView row = dialogActionRow(
                    (selected ? "✓ " : "") + replyControlLabel(mode),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            conversationControl = mode;
                            updateOptionPills();
                            if (holder[0] != null) holder[0].dismiss();
                        }
                    });
            if (selected) row.setTextColor(theme.primary);
            list.addView(row);
        }
        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.who_can_reply", "who can reply?"))
                .view(list)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
    }

    private void openLocationPicker() {
        hideKeyboard();
        ComposeLocationSheet.show(activity, theme, selectedPlace,
                new ComposeLocationSheet.Listener() {
                    @Override
                    public void onPlaceSelected(BackendTypes.PlaceItem place) {
                        selectedPlace = place;
                        updateOptionPills();
                    }
                });
    }

    private void addThreadReplySlot() {
        if (editTargetTweet != null || pollActive) return;
        if (threadReplies.size() + 1 >= MAX_THREAD_POSTS) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("compose.thread_limit", "thread limit reached"), true);
            return;
        }
        ThreadSlot slot = new ThreadSlot();
        threadReplies.add(slot);
        rebuildThreadViews();
        updateOptionPills();
        if (slot.editor != null) slot.editor.requestFocus();
    }

    private void rebuildThreadViews() {
        if (threadContainer == null) return;
        threadContainer.removeAllViews();
        for (int i = 0; i < threadReplies.size(); i++) {
            final int slotIdx = i;
            final ThreadSlot slot = threadReplies.get(i);

            View connector = new View(activity);
            connector.setBackgroundColor(theme.divider);
            LinearLayout.LayoutParams connLp = new LinearLayout.LayoutParams(dp(2), dp(14));
            connLp.leftMargin = dp(35);
            threadContainer.addView(connector, connLp);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(rounded(theme.card, 12f));

            LinearLayout head = new LinearLayout(activity);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);
            TextView badge = new TextView(activity);
            badge.setText(HarpyI18n.tf("compose.thread_index", "post %d", i + 2));
            badge.setTextSize(12);
            badge.setTypeface(Fonts.openSans(activity, true));
            badge.setTextColor(theme.primary);
            head.addView(badge, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView rm = new TextView(activity);
            rm.setText("✕");
            rm.setTextSize(15);
            rm.setTextColor(theme.subtext);
            rm.setPadding(dp(8), dp(2), dp(4), dp(2));
            rm.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (slotIdx < threadReplies.size()) {
                        threadReplies.remove(slotIdx);
                        rebuildThreadViews();
                        updateOptionPills();
                    }
                }
            });
            head.addView(rm);
            card.addView(head);

            final EditText slotEditor = new EditText(activity);
            slotEditor.setBackground(null);
            slotEditor.setMinHeight(dp(56));
            slotEditor.setGravity(Gravity.TOP | Gravity.START);
            slotEditor.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            slotEditor.setTextSize(14);
            slotEditor.setTypeface(Fonts.openSans(activity, false));
            slotEditor.setTextColor(theme.text);
            slotEditor.setHintTextColor(theme.subtext);
            slotEditor.setHint(HarpyI18n.t("compose.thread_hint", "add another post"));
            slotEditor.setText(slot.text);
            slot.editor = slotEditor;

            final TextView slotCounter = new TextView(activity);
            slotCounter.setTextSize(12);
            slotCounter.setTypeface(Fonts.openSans(activity, false));
            int initCnt = weightedCount(slot.text);
            slotCounter.setText(initCnt + " / " + MAX_STD_CHARS);
            slotCounter.setTextColor(initCnt <= MAX_STD_CHARS ? theme.subtext : theme.error);
            slot.counterView = slotCounter;

            slotEditor.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    slot.text = s != null ? s.toString() : "";
                    int cnt = weightedCount(slot.text);
                    slotCounter.setText(cnt + " / " + MAX_STD_CHARS);
                    slotCounter.setTextColor(cnt <= MAX_STD_CHARS ? theme.subtext : theme.error);
                }
            });
            LinearLayout.LayoutParams seLp = new LinearLayout.LayoutParams(-1, -2);
            seLp.topMargin = dp(6);
            card.addView(slotEditor, seLp);

            if (!slot.mediaUris.isEmpty()) {
                LinearLayout thumbs = new LinearLayout(activity);
                thumbs.setOrientation(LinearLayout.HORIZONTAL);
                for (int m = 0; m < slot.mediaUris.size(); m++) {
                    final int mIdx = m;
                    FrameLayout box = new FrameLayout(activity);
                    ImageView iv = new ImageView(activity);
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    try {
                        iv.setImageURI(slot.mediaUris.get(m));
                    } catch (Throwable ignored) {
                    }
                    box.addView(iv, new FrameLayout.LayoutParams(-1, -1));
                    box.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            slot.mediaUris.remove(mIdx);
                            slot.mediaKinds.remove(mIdx);
                            slot.mediaAltTexts.remove(mIdx);
                            slot.mediaSensitiveWarnings.remove(mIdx);
                            slot.mediaTaggedUserIds.remove(mIdx);
                            slot.mediaTaggedUserNames.remove(mIdx);
                            rebuildThreadViews();
                        }
                    });
                    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(56), dp(56));
                    if (m > 0) bp.leftMargin = dp(6);
                    thumbs.addView(box, bp);
                }
                LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
                tp.topMargin = dp(8);
                card.addView(thumbs, tp);
            }

            LinearLayout bar = new LinearLayout(activity);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            ImageView addPic = HarpyIcons.create(activity, HarpyIcons.Icon.PHOTO, dp(18), theme.subtext);
            addPic.setPadding(dp(4), dp(4), dp(8), dp(4));
            addPic.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pendingThreadPickIndex = slotIdx;
                    host.openMediaPicker(ComposePage.this, slotIdx);
                }
            });
            bar.addView(addPic);
            View sp = new View(activity);
            bar.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
            bar.addView(slotCounter);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(-1, -2);
            barLp.topMargin = dp(8);
            card.addView(bar, barLp);

            threadContainer.addView(card, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private void scheduleAutocomplete(Editable s) {
        if (pendingAutocomplete != null) {
            autocompleteHandler.removeCallbacks(pendingAutocomplete);
            pendingAutocomplete = null;
        }
        if (autocompleteList == null || editor == null || s == null) return;
        int cursor = editor.getSelectionStart();
        if (cursor <= 0 || cursor > s.length()) {
            autocompleteList.setVisibility(View.GONE);
            return;
        }
        String before = s.subSequence(0, cursor).toString();
        int atIdx = before.lastIndexOf('@');
        int hashIdx = before.lastIndexOf('#');
        int cashIdx = before.lastIndexOf('$');
        int idx = Math.max(cashIdx, Math.max(atIdx, hashIdx));
        if (idx < 0 || (idx > 0 && !Character.isWhitespace(before.charAt(idx - 1)))) {
            autocompleteList.setVisibility(View.GONE);
            return;
        }
        final String token = before.substring(idx);
        if (token.length() < 2 || token.indexOf(' ') >= 0 || token.indexOf('\n') >= 0) {
            autocompleteList.setVisibility(View.GONE);
            return;
        }
        if (token.charAt(0) == '#') {
            int space = token.indexOf(' ');
            if (space >= 0) {
                autocompleteList.setVisibility(View.GONE);
                return;
            }
        }
        final int tokenStart = idx;
        final int tokenEnd = cursor;
        final int tokenKind = token.charAt(0) == '@' ? 0
                : (token.charAt(0) == '#' ? 1 : 2);
        final int seq = ++autocompleteSeq;
        pendingAutocomplete = new Runnable() {
            @Override
            public void run() {
                if (destroyed || seq != autocompleteSeq) return;
                HarpyBackend.get().search().suggestTypeahead(token, 6,
                        new BackendTypes.Callback<List<BackendTypes.SearchSuggestion>>() {
                            @Override
                            public void onSuccess(final List<BackendTypes.SearchSuggestion> suggestions) {
                                if (destroyed || seq != autocompleteSeq) return;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (destroyed || seq != autocompleteSeq) return;
                                        showAutocompleteSuggestions(suggestions, tokenKind, tokenStart, tokenEnd);
                                    }
                                });
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                if (destroyed || seq != autocompleteSeq) return;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (autocompleteList != null) {
                                            autocompleteList.setVisibility(View.GONE);
                                        }
                                    }
                                });
                            }
                        });
            }
        };
        autocompleteHandler.postDelayed(pendingAutocomplete, 250L);
    }

    private void showAutocompleteSuggestions(
            List<BackendTypes.SearchSuggestion> suggestions, int tokenKind,
            final int tokenStart, final int tokenEnd) {
        if (autocompleteList == null) return;
        boolean isMention = tokenKind == 0;
        boolean isCashtag = tokenKind == 2;
        autocompleteList.removeAllViews();
        if (suggestions == null || suggestions.isEmpty()) {
            autocompleteList.setVisibility(View.GONE);
            return;
        }
        int shown = 0;
        for (int i = 0; i < suggestions.size() && shown < 5; i++) {
            final BackendTypes.SearchSuggestion item = suggestions.get(i);
            if (item == null) continue;
            final String insertText;
            String displayText;
            if (isMention && item.user != null && !item.user.screenName.isEmpty()) {
                insertText = "@" + item.user.screenName + " ";
                displayText = item.user.name.isEmpty()
                        ? "@" + item.user.screenName
                        : item.user.name + "  @" + item.user.screenName;
            } else if (isCashtag) {
                String raw = item.text != null ? item.text.trim() : "";
                boolean hasSymbol = raw.startsWith("$");
                for (int c = 0; c < raw.length(); c++) {
                    char ch = raw.charAt(c);
                    if (!(Character.isLetterOrDigit(ch) || ch == '_' || ch == '$')) {
                        raw = raw.substring(0, c);
                        break;
                    }
                }
                if (raw.isEmpty() || "$".equals(raw)) continue;
                String clean = hasSymbol ? raw : "$" + raw;
                insertText = clean + " ";
                displayText = clean;
            } else if (!isMention && !item.text.isEmpty()) {
                String clean = item.text.startsWith("#") ? item.text : "#" + item.text;
                clean = clean.replace(" ", "");
                insertText = clean + " ";
                displayText = clean;
            } else {
                continue;
            }
            TextView row = new TextView(activity);
            row.setText(displayText);
            row.setTextSize(13);
            row.setTypeface(Fonts.openSans(activity, false));
            row.setTextColor(theme.text);
            row.setSingleLine(true);
            row.setPadding(dp(10), dp(8), dp(10), dp(8));
            row.setBackground(rounded(theme.alternateCard, 8f));
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    insertAutocompleteToken(tokenStart, tokenEnd, insertText);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (shown > 0) lp.topMargin = dp(4);
            autocompleteList.addView(row, lp);
            shown++;
        }
        autocompleteList.setVisibility(shown > 0 ? View.VISIBLE : View.GONE);
    }

    private void insertAutocompleteToken(int start, int end, String replacement) {
        if (editor == null || editor.getText() == null) return;
        int len = editor.getText().length();
        int s = Math.max(0, Math.min(start, len));
        int e = Math.max(s, Math.min(end, len));
        editor.getText().replace(s, e, replacement);
        editor.setSelection(s + replacement.length());
        if (autocompleteList != null) autocompleteList.setVisibility(View.GONE);
    }

    private void failPost(PostTweetDialog dialog, String detail) {
        if (dialog != null) {
            dialog.setError(detail);
            return;
        }
        posting = false;
        updateSendEnabled();
        HarpyToast.show(activity, theme,
                HarpyI18n.tf("compose.post_failed", "post failed: %s", detail),
                true);
    }

    private String errorDetail(
            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err,
            String fallback) {
        if (err != null && err.message != null && !err.message.trim().isEmpty()) {
            return err.message;
        }
        return fallback;
    }

    private void uploadOneMedia(final java.util.List<Uri> uris, final java.util.List<String> altTexts,
                                final int idx, final java.util.List<String> uploadedIds,
                                final String text, final long replyToId,
                                final String quoteUrl, final PostTweetDialog dialog,
                                final List<String> pollChoices,
                                final int pollDurationMinutes,
                                final boolean scheduled, final long executeAtMs) {
        final app.ra1nify.f4t.extension.twitter.backend.BackendServices.ComposeService compose =
                app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.get().compose();
        if (destroyed) return;
        Uri uri = uris.get(idx);
        final java.io.File tempFile = copyUriToTempFile(uri);
        if (tempFile == null) {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (destroyed) return;
                    String err = "could not read media file";
                    if (dialog != null) dialog.setError(err);
                    else {
                        posting = false;
                        updateSendEnabled();
                    }
                }
            });
            return;
        }
        final int kind = idx < mediaKinds.size() ? mediaKinds.get(idx) : MEDIA_IMAGE;
        String mime = inferMime(uri, kind);
        final String altText = altTexts != null && idx < altTexts.size() ? altTexts.get(idx) : null;
        final List<String> warnings = idx < mediaSensitiveWarnings.size()
                ? mediaSensitiveWarnings.get(idx) : null;
        compose.uploadMedia(tempFile, mime, null, altText, null,
                new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                        app.ra1nify.f4t.extension.twitter.backend.BackendTypes.MediaUploadResult>() {
                    @Override
                    public void onSuccess(
                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.MediaUploadResult res) {
                        try {
                            tempFile.delete();
                        } catch (Throwable ignored) {
                        }
                        if (destroyed) return;
                        if (res == null || res.mediaId == null
                                || res.mediaId.trim().isEmpty()) {
                            failPost(dialog, HarpyI18n.t("compose.media_upload_empty_id",
                                    "media upload returned no id; post not sent"));
                            return;
                        }
                        uploadedIds.add(res.mediaId);
                        if (warnings != null && !warnings.isEmpty()) {
                            compose.attachMediaMetadata(res.mediaId, altText, warnings,
                                    new BackendTypes.Callback<Boolean>() {
                                        @Override
                                        public void onSuccess(Boolean result) {
                                            if (destroyed) return;
                                            uploadNextAndPost(uris, altTexts, idx + 1,
                                                    uploadedIds, text, replyToId, quoteUrl,
                                                    dialog, pollChoices,
                                                    pollDurationMinutes, scheduled, executeAtMs);
                                        }

                                        @Override
                                        public void onError(BackendTypes.Error err) {
                                            if (destroyed) return;
                                            failPost(dialog, errorDetail(err,
                                                    HarpyI18n.t("compose.media_metadata_failed",
                                                            "could not attach media metadata; post not sent")));
                                        }
                                    });
                            return;
                        }
                        uploadNextAndPost(uris, altTexts, idx + 1, uploadedIds, text,
                                replyToId, quoteUrl, dialog, pollChoices,
                                pollDurationMinutes, scheduled, executeAtMs);
                    }

                    @Override
                    public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                        try {
                            tempFile.delete();
                        } catch (Throwable ignored) {
                        }
                        if (destroyed) return;
                        String detail = err != null && !err.message.isEmpty()
                                ? err.message : "media upload failed";
                        if (dialog != null) {
                            dialog.setError(detail);
                        } else {
                            posting = false;
                            updateSendEnabled();
                            HarpyToast.show(activity, theme, detail, true);
                        }
                    }                });
    }

    private java.io.File copyUriToTempFile(Uri uri) {
        if (uri == null) return null;
        java.io.InputStream is = null;
        java.io.FileOutputStream fos = null;
        try {
            is = activity.getContentResolver().openInputStream(uri);
            if (is == null) return null;
            java.io.File out = java.io.File.createTempFile("harpy_upload_", ".bin", activity.getCacheDir());
            fos = new java.io.FileOutputStream(out);
            byte[] buf = new byte[32768];
            int n;
            while ((n = is.read(buf)) > 0) {
                fos.write(buf, 0, n);
            }
            fos.flush();
            return out;
        } catch (Throwable ignored) {
            return null;
        } finally {
            try {
                if (is != null) is.close();
            } catch (Throwable ignored) {
            }
            try {
                if (fos != null) fos.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private boolean canPostDirectly() {
        if (parentOrQuote == null) return true;
        return parentOrQuote.tweetId > 0;
    }

    private static String quoteUrlFor(TweetModel target) {
        return "https://x.com/"
                + (target.authorHandle != null && !target.authorHandle.isEmpty()
                ? target.authorHandle : "i")
                + "/status/" + target.tweetId;
    }

    private void hideKeyboard() {
        if (editor == null) return;
        try {
            InputMethodManager manager = (InputMethodManager) activity
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (manager != null && editor.getWindowToken() != null) {
                manager.hideSoftInputFromWindow(editor.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
        editor.clearFocus();
    }

    @Override
    public boolean onBackPressed() {
        hideKeyboard();
        host.onComposeClose();
        return true;
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        if (destroyed || rootView == null) return;
        rebuildMediaPreview(false);
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (rootView != null) rootView.setBackgroundColor(theme.background);
        if (titleView != null) titleView.setTextColor(theme.text);
        if (backView != null) backView.setTextColor(theme.text);
        if (editorCard != null) editorCard.setBackground(rounded(theme.card, 16f));
        if (bottomBar != null) bottomBar.setBackground(rounded(theme.card, 24f));
        if (plusButtonView != null) {
            plusButtonView.setTextColor(theme.text);
            plusButtonView.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    theme.alternateCard, 0, 0, 22,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        }
        if (propertiesButtonView != null) {
            HarpyIcons.setColor(propertiesButtonView, theme.text);
        }
        if (avatarView != null) paintAvatar();
        if (avatarLetterView != null) avatarLetterView.setTextColor(theme.onPrimary);
        if (editor != null) {
            editor.setTextColor(theme.text);
            editor.setHintTextColor(theme.subtext);
            applyHighlights(editor.getText());
        }
        if (photoIconView != null) HarpyIcons.setColor(photoIconView, theme.subtext);
        if (gifButtonView != null) HarpyIcons.setColor(gifButtonView, theme.subtext);
        if (atButtonView != null) atButtonView.setTextColor(theme.subtext);
        if (hashButtonView != null) hashButtonView.setTextColor(theme.subtext);
        if (cashtagButtonView != null) cashtagButtonView.setTextColor(theme.subtext);
        if (parentRemoveView != null) parentRemoveView.setTextColor(theme.subtext);
        if (saveDraftButtonView != null) saveDraftButtonView.setTextColor(theme.subtext);
        if (scheduleButtonView != null) {
            HarpyIcons.setColor(scheduleButtonView, theme.subtext);
        }
        updatePollUi();
        updateOptionPills();
        if (counterView != null) updateCounter();
        if (sendButtonView != null) {
            updateSendEnabled();
        }
        if (clearButtonView != null) {
            clearButtonView.setBackground(rounded(theme.card, 12f));
        }
        if (clearGlyphView != null) clearGlyphView.setTextColor(theme.text);
        if (parentIconImageView != null) {
            HarpyIcons.setColor(parentIconImageView, theme.text);
        }
        if (parentLabelView != null) parentLabelView.setTextColor(theme.text);
        if (parentCard != null) parentCard.refreshTheme(theme);
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        if (pendingAutocomplete != null) {
            autocompleteHandler.removeCallbacks(pendingAutocomplete);
            pendingAutocomplete = null;
        }
        HarpyAccount.removeCurrentUserListener(currentUserListener);
    }

    private void bindCurrentUser(UserModel me) {
        String authorName = me != null && me.name != null && !me.name.isEmpty()
                ? me.name : (me != null && me.screenName != null && !me.screenName.isEmpty()
                ? me.screenName : HarpyI18n.t("compose.you", "you"));
        String authorHandle = me != null && me.screenName != null && !me.screenName.isEmpty()
                ? "@" + me.screenName : "";
        if (authorNameView != null) authorNameView.setText(authorName);
        if (authorSubView != null) {
            String timeText = HarpyI18n.t("compose.moment_ago", "a moment ago");
            authorSubView.setText(authorHandle.isEmpty() ? timeText
                    : authorHandle + " \u00B7 " + timeText);
        }
        String initial = !authorName.isEmpty()
                ? authorName.substring(0, 1).toUpperCase(Locale.ROOT) : "Y";
        if (avatarLetterView != null) avatarLetterView.setText(initial);
        String avatarUrl = me != null && me.avatarUrl != null ? me.avatarUrl.trim() : "";
        if (avatarImageView != null) {
            if (!avatarUrl.isEmpty()) {
                avatarImageView.setVisibility(View.VISIBLE);
                if (avatarLetterView != null) avatarLetterView.setVisibility(View.GONE);
                ImageLoader.load(avatarUrl, avatarImageView);
            } else {
                avatarImageView.setVisibility(View.GONE);
                if (avatarLetterView != null) avatarLetterView.setVisibility(View.VISIBLE);
            }
        }
    }

    // ---- TweetCardView.Listener: parent card clicks stay neutralized ----

    @Override
    public void onOpenTweet(TweetModel clicked) {
    }

    @Override
    public void onOpenAuthor(TweetModel clicked) {
    }

    @Override
    public void onMediaClick(TweetModel clicked, int index) {
        NavIntents.openMedia(activity, clicked, index);
    }

    @Override
    public void onRetweetMenu(TweetModel clicked, View anchor) {
    }

    @Override
    public void onMediaLongClick(TweetModel clicked, int index) {
        if (clicked != null && index >= 0 && index < clicked.mediaUrls.size()) {
            MediaActionsSheet.show(activity, theme, clicked.mediaUrls.get(index));
        }
    }

    @Override
    public void onLike(TweetModel clicked) {
        if (clicked == null) return;
        clicked.liked = !clicked.liked;
        if (clicked.likeCount >= 0) {
            clicked.likeCount += clicked.liked ? 1 : -1;
            if (clicked.likeCount < 0) clicked.likeCount = 0;
        }
        PostActions.setLiked(clicked, clicked.liked);
        if (parentCard != null) parentCard.refreshTheme(theme);
    }

    @Override
    public void onReply(TweetModel clicked) {
    }

    @Override
    public void onMore(TweetModel clicked) {
    }

    // ---- helpers ----

    @Override
    public void onTranslate(final TweetModel model) {
        if (model == null) return;
        if (!model.translatedText.isEmpty()) {
            model.translatedText = "";
            model.translatedFromLang = "";
            if (parentCard != null) parentCard.refreshTheme(theme);
            return;
        }
        Translator.fetch(model.tweetId, model.text, new BackendTypes.Callback<BackendTypes.TranslationResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.TranslationResult result) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    if (parentCard != null) parentCard.refreshTheme(theme);
                                } else {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("tweet.translate_failed",
                                                    "translation unavailable"),
                                            false);
                                }
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final BackendTypes.TranslationResult result = null;

                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    if (parentCard != null) parentCard.refreshTheme(theme);
                                } else {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("tweet.translate_failed",
                                                    "translation unavailable"),
                                            false);
                                }
                            }
                        });
                    
                    }                });
    }

    private void paintAvatar() {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.accent);
        avatarView.setBackground(bg);
    }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private void makeRounded(final View view, float radiusDp) {
        final int radius = dp(radiusDp);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View target, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(), radius);
            }
        });
        view.setClipToOutline(true);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
